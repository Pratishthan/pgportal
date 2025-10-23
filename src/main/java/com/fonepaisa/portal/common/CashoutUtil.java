package com.fonepaisa.portal.common;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.type.StandardBasicTypes;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.db.core.APSM;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.EMT;
import com.fonepaisa.portal.db.core.EXT_PAYMENT_INFO_FILE;
import com.fonepaisa.portal.db.core.IIT;
import com.fonepaisa.portal.db.core.MerchantBeneTable;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.PropertyFile;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.inquiry.EnquireFundsDTO;
import com.fonepaisa.portal.dto.inquiry.GenEPGTranInqDTO;
import com.fonepaisa.portal.dto.process.CashoutAuthenticationProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutGroupNotifyData;
import com.fonepaisa.portal.dto.process.CashoutGroupedRecordDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.process.CashoutAuthenticationProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutProcessRecordDTO;
import com.fonepaisa.portal.dto.process.CashoutPrtNotifyData;
import com.fonepaisa.portal.dto.process.CashoutRetryDTO;
import com.fonepaisa.portal.dto.process.ConfirmDebitDTO;
import com.fonepaisa.portal.dto.process.RetryCashoutDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.handler.BatchCommonUtil;
import com.fonepaisa.portal.security.MessageSignatory;
import com.fonepaisa.portal.vo.ComputationSetupVO;
import com.fonepaisa.portal.vo.ComputationVO;

public class CashoutUtil {
	static Logger log = Logger.getLogger(CashoutUtil.class.getName());
	public static final String CASHOUT_REMARKS = "Account debit for request: ";
	public static final String GROUPING_REQUIRED = "group_reqd";
	public static final String COMPUTATION_SETUP = "comp_setup";
	public static final String WALLET_DTL = "wallet_dtl";
	public static final String MERCHANT_DTL = "merchant_dtl";
	public static final String NOTIFY_FLAG ="NOTIFY_FLAG";
	public static final String ACCOUNTS_PAYABLE_INSTN = "ap_instn";
	public static final String WEBHOOK_RETRY_FLAG = "WEBHOOK_RETRY_FLAG";
	public static final String BPI_REC = "BPI_REC";
	public static final String RETRY_TAG = "_RETRY";
	public static final String APSM_DATA = "APSM_DATA";
	public static final String RETRY_DEBIT = "GENERATE_HOST_REQUIRED";
	public static final String NOTIF_JSON = "NOTIF_JSON";
	public static final String IIT_TAG = "IIT_TAG";
	public static final String NOTIF_ID = "NOTIF_ID";
    public static final String UPDATE_FLAG ="UPDATE_FLAG";
	
	private static final int CASHOUT_REMARKS_LENGTH = CASHOUT_REMARKS.length();
	public static String processRequest(PortalSession portalSession,
			PRT prt,CommonRequestDTO request,
			String acctPayableInstn,
			String bankAcctId) throws PortalException {
		Date date = new java.sql.Date(System.currentTimeMillis());
		EXT_PAYMENT_INFO_FILE epif = new EXT_PAYMENT_INFO_FILE();
		BPI bpi = new BPI();
		String epif_urn = String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, Constants.MERCHANT_PAYOUT_SEQ));

		String bpi_urn = String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, Constants.MERCHANT_PAYOUT_SEQ));
		log.info("epif urn "+epif_urn);
		//* 1. urn - Use "generate_bpi_urn(void *wrkr_ctx, char *urn)" function to generate the URN
		epif.setUrn(epif_urn);
		bpi.setUrn(bpi_urn);
		bpi.setMerchant_payout_reference(epif_urn);
		//* 2. bank_acct_id - The bank_acct_id for YBL account. I think get get_wallet_details should be able to provide you this detail ...DONE
		epif.setBank_acct_id(bankAcctId);
		bpi.setBank_acct_id(bankAcctId);

		//* 3. instn_id - The merchant id
		bpi.setInstn_id(request.getInstn_id());
		epif.setInstn_id(request.getInstn_id());

		//* 4. opening_bal &  opening_bal_dr_cr_ind- 0 & 'C' respectively
		bpi.setOpening_bal(0.0);
		bpi.setOpening_bal_dr_cr_ind(Constants.CR_IND);
		epif.setOpening_bal(0.0);
		epif.setOpening_bal_dr_cr_ind(Constants.CR_IND);

		//* 5. closing_bal & closing_bal_dr_cr_ind - 0 & 'C' respectively
		bpi.setClosing_bal(0.0);
		bpi.setClosing_bal_dr_cr_ind(Constants.CR_IND);
		epif.setClosing_bal(0.0);
		epif.setClosing_bal_dr_cr_ind(Constants.CR_IND);

		//* 7. ifsc_code - IFSC code of the beneficiary
		// * 8. ben_bank_account_num - Beneficiary account number
		//prt.setPayee_address(rec.getIfsc_code()+Constants.HASH_DELIMITER+rec.getAcct_number());
		//prt.setPayee_addnl_info(rec.getTransfer_type()+Constants.HASH_DELIMITER+rec.getAcct_name());
		String[] payee_dtls 		= prt.getPayee_address().split(Constants.HASH_DELIMITER);
		String[] payee_addnl_dtls 	= prt.getPayee_addnl_info().split(Constants.HASH_DELIMITER);

		epif.setIfsc_code(payee_dtls[0]);
		bpi.setIfsc_code(payee_dtls[0]);
		epif.setBen_bank_account_num(payee_dtls[1]);
		bpi.setBen_bank_account_num(payee_dtls[1]);

		//* 6. transfer_type - N for NEFT or I for IMPS
		// * 9. beneficiary_name - Beneficiary Account name
		epif.setTransfer_type(payee_addnl_dtls[0].charAt(0));
		bpi.setTransfer_type(payee_addnl_dtls[0].charAt(0));
		epif.setBeneficiary_name(payee_addnl_dtls[1]);
		bpi.setBeneficiary_name(payee_addnl_dtls[1]);
		//* 10. payment_amt - Transfer amount
		bpi.setPayment_amt(prt.getTransfer_amount().doubleValue());
		epif.setAmt(prt.getTransfer_amount().doubleValue());

		//* 11. payment_amt_dr_cr_ind - 'C' - in our case
		bpi.setPayment_amt_dr_cr_ind(Constants.CR_IND);
		epif.setDr_cr_ind(Constants.CR_IND);

		//* 1. event_id: CASHOUT
		bpi.setEvent_id(AATMAConstants.CASH_OUT);
		epif.setEvent_id(AATMAConstants.CASH_OUT);

		//* 2. adj_amt & adj_amt_dr_cr_ind - 0 & 'C'
		epif.setAdj_amt_dr_cr_ind(Constants.CR_IND);
		epif.setAdj_amt(0.0);
		bpi.setAdj_amt_dr_cr_ind(Constants.CR_IND);
		bpi.setAdj_amt(0.0);
		epif.setStatus_flg(null);
		epif.setRemarks(CASHOUT_REMARKS + prt.getBatch_id());
		epif.setPayout_for_date(date);
		epif.setMod_count(0);
		epif.setCreated_by(CommonUtil.getCurrentUser(request));
		epif.setCreated_at(date);
		epif.setLast_edited_at(date);
		epif.setLast_edited_by(CommonUtil.getCurrentUser(request));
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,epif,Constants.INSERT);
		
		bpi.setStatus_flg(null);
		bpi.setRemarks(CASHOUT_REMARKS + prt.getBatch_id());
		bpi.setPayout_for_date(date);
		bpi.setMod_count(0);
		bpi.setCreated_by(CommonUtil.getCurrentUser(request));
		bpi.setCreated_at(date);
		bpi.setLast_edited_at(date);
		bpi.setLast_edited_by(CommonUtil.getCurrentUser(request));
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,bpi,Constants.INSERT);
		prt.setPayment_reference(CommonUtil.getPaymentReference());
		
		log.info("CASHOUT: BPI :"+ bpi_urn+" EPIF :"+ epif_urn);
		return bpi_urn;
		
	}

	public static void processGroupRequest(PortalSession portalSession,
			CommonRequestDTO request,CashoutGroupedRecordDTO groupList,String merchant_id) throws PortalException {
		wallet_account_master walletDtl=(wallet_account_master) portalSession.getObject(CashoutUtil.WALLET_DTL);

		Date date = new java.sql.Date(System.currentTimeMillis());
		EXT_PAYMENT_INFO_FILE epif = new EXT_PAYMENT_INFO_FILE();
		BPI bpi = new BPI();
		String epif_urn = String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, Constants.MERCHANT_PAYOUT_SEQ));

		String bpi_urn = String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, Constants.MERCHANT_PAYOUT_SEQ));
		log.info("epif urn "+epif_urn);
		//* 1. urn - Use "generate_bpi_urn(void *wrkr_ctx, char *urn)" function to generate the URN
		epif.setUrn(epif_urn);
		bpi.setUrn(bpi_urn);
		bpi.setMerchant_payout_reference(epif_urn);
		//* 2. bank_acct_id - The bank_acct_id for YBL account. I think get get_wallet_details should be able to provide you this detail ...DONE
		epif.setBank_acct_id(walletDtl.getBank_acct_id());
		bpi.setBank_acct_id(walletDtl.getBank_acct_id());

		//* 3. instn_id - The merchant id
		bpi.setInstn_id(merchant_id);
		epif.setInstn_id(merchant_id);

		//* 4. opening_bal &  opening_bal_dr_cr_ind- 0 & 'C' respectively
		bpi.setOpening_bal(0.0);
		bpi.setOpening_bal_dr_cr_ind(Constants.CR_IND);
		epif.setOpening_bal(0.0);
		epif.setOpening_bal_dr_cr_ind(Constants.CR_IND);

		//* 5. closing_bal & closing_bal_dr_cr_ind - 0 & 'C' respectively
		bpi.setClosing_bal(0.0);
		bpi.setClosing_bal_dr_cr_ind(Constants.CR_IND);
		epif.setClosing_bal(0.0);
		epif.setClosing_bal_dr_cr_ind(Constants.CR_IND);

		//* 7. ifsc_code - IFSC code of the beneficiary
		// * 8. ben_bank_account_num - Beneficiary account number
		epif.setIfsc_code(groupList.getIfsc_code());
		bpi.setIfsc_code(groupList.getIfsc_code());
		epif.setBen_bank_account_num(groupList.getAcct_number());
		bpi.setBen_bank_account_num(groupList.getAcct_number());

		//* 6. transfer_type - N for NEFT or I for IMPS
		// * 9. beneficiary_name - Beneficiary Account name
		epif.setTransfer_type(groupList.getTransfer_type().charAt(0));
		bpi.setTransfer_type(groupList.getTransfer_type().charAt(0));
		epif.setBeneficiary_name(groupList.getAcct_name());
		bpi.setBeneficiary_name(groupList.getAcct_name());
		//* 10. payment_amt - Transfer amount
		bpi.setPayment_amt(groupList.getTotal_amount().doubleValue());
		epif.setAmt(groupList.getTotal_amount().doubleValue());

		//* 11. payment_amt_dr_cr_ind - 'C' - in our case
		bpi.setPayment_amt_dr_cr_ind(Constants.CR_IND);
		epif.setDr_cr_ind(Constants.CR_IND);

		//* 1. event_id: CASHOUT
		bpi.setEvent_id(AATMAConstants.CASH_OUT);
		epif.setEvent_id(AATMAConstants.CASH_OUT);

		//* 2. adj_amt & adj_amt_dr_cr_ind - 0 & 'C'
		epif.setAdj_amt_dr_cr_ind(Constants.CR_IND);
		epif.setAdj_amt(0.0);
		bpi.setAdj_amt_dr_cr_ind(Constants.CR_IND);
		bpi.setAdj_amt(0.0);
		epif.setStatus_flg(null);
		epif.setRemarks(CASHOUT_REMARKS + getReqIdList(groupList));
		epif.setPayout_for_date(date);
		epif.setMod_count(0);
		epif.setCreated_by(CommonUtil.getCurrentUser(request));
		epif.setCreated_at(date);
		epif.setLast_edited_at(date);
		epif.setLast_edited_by(CommonUtil.getCurrentUser(request));
		try {
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,epif,Constants.INSERT);
		}
		catch (PortalException e){
			populateErroMsgToSet(groupList,e.getMessage());
			throw e;
		}
		bpi.setStatus_flg(null);
		bpi.setRemarks(CASHOUT_REMARKS + getReqIdList(groupList));
		bpi.setPayout_for_date(date);
		bpi.setMod_count(0);
		bpi.setCreated_by(CommonUtil.getCurrentUser(request));
		bpi.setCreated_at(date);
		bpi.setLast_edited_at(date);
		bpi.setLast_edited_by(CommonUtil.getCurrentUser(request));
		try {
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,bpi,Constants.INSERT);
		}
		catch (PortalException e){
			populateErroMsgToSet(groupList,e.getMessage());
			throw e;
		}
		String pay_ref = CommonUtil.getPaymentReference();
		populateDetailsToSet(groupList, pay_ref, bpi_urn);
		groupList.setPayment_reference(CommonUtil.getPaymentReference());
		groupList.setUtr_num(bpi_urn);
		log.info("CASHOUT: BPI :"+ bpi_urn+" EPIF :"+ epif_urn+" pay_ref"+pay_ref);
		return;
		
	}

	public static  void populateErroMsgToSet(CashoutGroupedRecordDTO groupList, String e) {
		 for(int i=0;i<groupList.getRequests().size();i++) {
			  if(checkIfRecordInSuccessState(groupList.getRequests().get(i))) {
				  BatchCommonUtil.setErrorDetailsForBatchRecords(groupList.getRequests().get(i), e);
				  groupList.getRequests().get(i).set_status_flg(AATMAConstants.FAILED);
				  groupList.getRequests().get(i).setStatus(AATMAConstants.FAILED);
			  }
		 }
	}

	public static  void populateDetailsToSet(CashoutGroupedRecordDTO groupList, String pay_ref,String bpi_urn) {
		 for(int i=0;i<groupList.getRequests().size();i++) {
			  if(checkIfRecordInSuccessState(groupList.getRequests().get(i))) {
				  groupList.getRequests().get(i).setPayment_reference(CommonUtil.getPaymentReference());
				  groupList.getRequests().get(i).setUtr_num(bpi_urn);
			  }
		 }
	}
	public static  boolean checkIfRecordInSuccessState(CashoutProcessRecordDTO rec) {
			if(!CommonUtil.isSet(rec.getResp_code()) || rec.getResp_code().equals(PortalException.getCode(PortalException.SUCCESSFUL))
					|| rec.getResp_code().equals(PortalException.SUCCESSFUL) || rec.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				log.debug(" record in success state ");
				return true;
			}else {
				log.debug(" record in fail state with err code "+rec.getResp_code());
				return false;
			}
		}
		
	public static String getReqIdList(CashoutGroupedRecordDTO groupList) {
		  StringBuffer  reqIdList = new StringBuffer();
		  for(CashoutProcessRecordDTO req :groupList.getRequests()) {
			  if(checkIfRecordInSuccessState(req)) {
				  CommonUtil.addValueToStringBufferWithDelim(reqIdList, req.getRequest_id(),Constants.COMMA_DELIMITER);
				  if(reqIdList.length()+CASHOUT_REMARKS_LENGTH>=TypeConstants.REMARKS_LENGTH) {
					  return reqIdList.toString().substring(0,TypeConstants.REMARKS_LENGTH-CASHOUT_REMARKS_LENGTH-3)+"...";
				  }
			  }
		  }
		  return reqIdList.toString();
		}

	public static void fetchBankDetailsFromBene(CashoutProcessRecordDTO rec, String merchant_id,
			PortalSession portalSession)  {
		MerchantBeneTable beneDtls = MerchantBeneUtil.fetchMerchantBene(rec.getBene_id(), merchant_id, portalSession);
		if(beneDtls==null) {
			 BatchCommonUtil.setErrorDetailsForBatchRecords(rec,PortalException.BENE_ID_INVALID);
			 rec.set_status_flg(AATMAConstants.FAILED);
		}else {
			rec.setAcct_name(beneDtls.getAccount_name());
			rec.setAcct_number(beneDtls.getAccount_no());
			rec.setIfsc_code(beneDtls.getIfsc_code());
			if(CommonUtil.isSet(beneDtls.getBene_email())){
				rec.setEmail(beneDtls.getBene_email());
			}
			if(CommonUtil.isSet(beneDtls.getBene_mobile_no())){
				rec.setMobile_no(beneDtls.getBene_mobile_no());
			}
		}
	}
	
	public static boolean checkIfGroupingReq(PortalSession portalSession) {
		if(portalSession.hasObject(WEBHOOK_RETRY_FLAG) && 
				(boolean)portalSession.getObject(WEBHOOK_RETRY_FLAG)) {
			log.debug("this is a retry option so by default grouping is on");
			return true;
		}
		JSONObject appData = portalSession.getAppMetaData();
		if(appData!=null && appData.containsKey(GROUPING_REQUIRED) &&
				((String)appData.get(GROUPING_REQUIRED)).equals(Constants.NO)) {
			return false;
		}else {
			return true;
		}
	}
	public static String createGroupByStr(CashoutProcessRecordDTO rec, PortalSession portalSession) {
		if(!CommonUtil.isSet(rec.getTransfer_type())){
			rec.setTransfer_type(AATMAConstants.TRANSFER_TYPE_IMPS.toString());
		}
		if(checkIfGroupingReq(portalSession)) {
			log.debug("created group by str "+rec.getAcct_number()+Constants.HASH_DELIMITER+rec.getIfsc_code()+Constants.HASH_DELIMITER
					+rec.getTransfer_type());
			return rec.getAcct_number()+Constants.HASH_DELIMITER+rec.getIfsc_code()+Constants.HASH_DELIMITER
					+rec.getTransfer_type();
		}else {
			log.debug("created group by str "+rec.getAcct_number()+Constants.HASH_DELIMITER+rec.getIfsc_code()+Constants.HASH_DELIMITER
					+rec.getTransfer_type()+Constants.HASH_DELIMITER+rec.getSrl_num());
			return rec.getAcct_number()+Constants.HASH_DELIMITER+rec.getIfsc_code()+Constants.HASH_DELIMITER
					+rec.getTransfer_type()+Constants.HASH_DELIMITER+rec.getSrl_num();
		}
	}
	
	public static String createGroupStr(CashoutGroupedRecordDTO rec, PortalSession portalSession) {
		if(!CommonUtil.isSet(rec.getTransfer_type())){
			rec.setTransfer_type(AATMAConstants.TRANSFER_TYPE_IMPS.toString());
		}
		if(checkIfGroupingReq(portalSession)) {
			log.debug("created group by str "+rec.getAcct_number()+Constants.HASH_DELIMITER+rec.getIfsc_code()+Constants.HASH_DELIMITER
					+rec.getTransfer_type());
			return rec.getAcct_number()+Constants.HASH_DELIMITER+rec.getIfsc_code()+Constants.HASH_DELIMITER
					+rec.getTransfer_type();
		}else{
			log.debug("created group by str "+rec.getAcct_number()+Constants.HASH_DELIMITER+rec.getIfsc_code()+Constants.HASH_DELIMITER
					+rec.getTransfer_type()+Constants.HASH_DELIMITER+rec.getSrl_num());
			return rec.getAcct_number()+Constants.HASH_DELIMITER+rec.getIfsc_code()+Constants.HASH_DELIMITER
					+rec.getTransfer_type()+Constants.HASH_DELIMITER+rec.getSrl_num();
		}
	}
	
	public static void updateGroupedHasMap(HashMap<String, CashoutGroupedRecordDTO> finalProcessHashMap,
			CashoutProcessRecordDTO rec, PortalSession portalSession) {
		if(finalProcessHashMap.containsKey(createGroupByStr(rec,portalSession))) {
			CashoutGroupedRecordDTO groupedReq = finalProcessHashMap.get(createGroupByStr(rec,portalSession));
			if(!CommonUtil.isSet(groupedReq.getAcct_name()) && CommonUtil.isSet(rec.getAcct_name())) {
				log.debug(" Acc name was not present in first rec so adding");
				groupedReq.setAcct_name(rec.getAcct_name());	
			}
			if(!CommonUtil.isSet(groupedReq.getEmail()) && CommonUtil.isSet(rec.getEmail())) {
				log.debug(" email id was not present in first rec so adding");
				groupedReq.setEmail(rec.getEmail());	
			}
			if(!CommonUtil.isSet(groupedReq.getMobile_no()) && CommonUtil.isSet(rec.getMobile_no())) {
				log.debug(" mobile no was not present in first rec so adding");
				groupedReq.setMobile_no(rec.getMobile_no());	
			}
			groupedReq.getRequests().add(rec);
			log.debug("added to req set "+groupedReq.toString());
			finalProcessHashMap.put(createGroupByStr(rec,portalSession),groupedReq);
		}else {
			CashoutGroupedRecordDTO groupedReq = new CashoutGroupedRecordDTO();
			
			if(CommonUtil.isSet(rec.getAcct_name())) {
				groupedReq.setAcct_name(rec.getAcct_name());	
			}
			groupedReq.setAcct_number(rec.getAcct_number());
			groupedReq.setIfsc_code(rec.getIfsc_code());
			groupedReq.setTransfer_type(rec.getTransfer_type());
			if(CommonUtil.isSet(rec.getEmail())) {
				groupedReq.setEmail(rec.getEmail());	
			}
			if(CommonUtil.isSet(rec.getMobile_no())) {
				groupedReq.setMobile_no(rec.getMobile_no());	
			}
			groupedReq.setSrl_num(rec.getSrl_num());
			ArrayList<CashoutProcessRecordDTO> list = new ArrayList<CashoutProcessRecordDTO>();
			list.add(rec);
			groupedReq.setRequests(list);
			log.debug("created new req set "+groupedReq.toString());
			finalProcessHashMap.put(createGroupByStr(rec,portalSession),groupedReq);
		}		
	}
	
	public static ProcessAcctTxnVo debitWallet(PortalSession portalSession,BigDecimal debitAmt 
			,String remarks,String payeeWalletId, String requestId,String payee_instn_id, AATMAUtil aatmaUtil) throws PortalException {
		java.util.Date date = new java.util.Date();
		ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
		procAcct.setTxn_type(Constants.DR_IND);
		procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
		procAcct.setInstn_id(payee_instn_id);
		procAcct.setAcct_fmt_id(payeeWalletId);
		procAcct.setTran_amt(debitAmt.doubleValue());
		procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_CASHOUT.charAt(0));
		DateFormat dateFormat = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		procAcct.setTran_date(dateFormat.format(CommonUtil.setDateStart(date)));
		procAcct.setRemarks(remarks);
		procAcct.setEvent_id(AATMAConstants.CASH_OUT);
		procAcct.setPayment_reference(requestId);
		procAcct = aatmaUtil.processAcctTrxn(portalSession, procAcct);
		return procAcct;
				
	}

	
	public static ProcessAcctTxnVo creditWallet(PortalSession portalSession,BigDecimal creditAmt 
			,String remarks,String merchantId, String requestId,String accts_payable_id, AATMAUtil aatmaUtil) throws PortalException {
		java.util.Date date = new java.util.Date();
		ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
		procAcct.setTxn_type(Constants.CR_IND);
		procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
		procAcct.setInstn_id(accts_payable_id);
		procAcct.setAcct_fmt_id(merchantId);
		procAcct.setTran_amt(creditAmt.doubleValue());
		procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_CASHOUT.charAt(0));
		DateFormat dateFormat = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		procAcct.setTran_date(dateFormat.format(CommonUtil.setDateStart(date)));
		procAcct.setRemarks(remarks);
		procAcct.setEvent_id(AATMAConstants.CASH_OUT);
		procAcct.setPayment_reference(requestId);
		log.info("CASHOUT: Credit wallet for reveresal :"+procAcct.getRemarks());
		procAcct = aatmaUtil.processAcctTrxn(portalSession, procAcct); 
		return procAcct;	
	}
	
	public static CashoutGroupNotifyData getDataForNotify(ArrayList<PRT> prtList,BPI bpiRec,
			PortalSession portalSession) {
		CashoutGroupNotifyData groupData = new CashoutGroupNotifyData();
		BigDecimal total_tran_amt = CommonUtil.initAmount();
		BigDecimal total_fee_amt = CommonUtil.initAmount();
		BigDecimal total_debit_amt = CommonUtil.initAmount();
		StringBuffer reqIdList = new StringBuffer();
		StringBuffer payRefList = new StringBuffer();
		for(PRT prt : prtList) {
			if(prt.getStatus().equals(Constants.SUCCESS_STATE)) {
				CommonUtil.addValueToStringBufferWithDelim(reqIdList, prt.getReference(), Constants.COMMA_DELIMITER);
				CommonUtil.addValueToStringBufferWithDelim(payRefList, prt.getPayment_reference(), Constants.COMMA_DELIMITER);

				CashoutPrtNotifyData prtData = new CashoutPrtNotifyData();
				prtData.setAcct_name(bpiRec.getBeneficiary_name());
				prtData.setAcct_number(bpiRec.getBen_bank_account_num());
				prtData.setAmount(prt.getTransfer_amount());
				prtData.setEmail(prt.getPayee_email());
				prtData.setMobile_no(prt.getPayee_mobile_no());
				prtData.setFee(prt.getFee());
				prtData.setIfsc_code(bpiRec.getIfsc_code());
				prtData.setPayment_reference(prt.getPayment_reference());
				prtData.setRemarks(prt.getNote());
				prtData.setTotal_debit_amt(prt.getTotal());
				prtData.setMerch_id(prt.getInstn_id());
				prtData.setBatch_id(prt.getBatch_id());
				prtData.setSrl_num(prt.getSerial_num());
				prtData.setStatus(prt.getStatus().toString());
				prtData.setResp_code(prt.getResponse_code());
				prtData.setResp_msg(prt.getResponse_msg());
				prtData.setRequest_id(prt.getReference());
				prtData.setInvoice_date(CommonUtil.convertDateToformat(prt.getInvoice_date(),Constants.DATE_TIME_RESP_FORMAT));
				prtData.setAddnl_info(PaymentRequestUtil.fetchAddnlDataFromExt(portalSession,prt));
				if(prt.getNotify_flg().equals(Constants.YES.charAt(0))) {
					groupData.setNotif_flg(Constants.YES);	
				}
				total_tran_amt =  total_tran_amt.add(prt.getTransfer_amount());
				total_fee_amt  = total_fee_amt.add(prt.getFee());
				total_debit_amt = total_debit_amt.add(prt.getTotal());
				groupData.getRequests().add(prtData);
			}
		}
		groupData.setAcct_name(bpiRec.getBeneficiary_name());
		groupData.setAcct_number(bpiRec.getBen_bank_account_num());
		groupData.setIfsc_code(bpiRec.getIfsc_code());
		groupData.setBank_ref(bpiRec.getBank_reference());
		groupData.setUtr_number(bpiRec.getUrn());
		groupData.setTransfer_type(CommonUtil.fetchTransferType(bpiRec.getTransfer_type().toString()));
		groupData.setTotal_amount(total_tran_amt);
		groupData.setTotal_fee(total_fee_amt);
		groupData.setTotal_debit_amt(total_debit_amt);
		groupData.setPayment_reference_list(payRefList.toString());
		groupData.setReq_id_list(reqIdList.toString());

		groupData.setMerch_id(groupData.getRequests().get(0).getMerch_id());
		groupData.setMerch_name(CommonUtil.getMerchant_Name(groupData.getRequests().get(0).getMerch_id()));
		groupData.setEmail(groupData.getRequests().get(0).getEmail());
		groupData.setMobile_no(groupData.getRequests().get(0).getMobile_no());
		groupData.setRemarks(groupData.getRequests().get(0).getRemarks());
		groupData.setBatch_id(groupData.getRequests().get(0).getBatch_id());
		groupData.setStatus(groupData.getRequests().get(0).getStatus());
		groupData.setResp_code(groupData.getRequests().get(0).getResp_code());
		groupData.setResp_msg(groupData.getRequests().get(0).getResp_msg());
		groupData.setInvoice_date(groupData.getRequests().get(0).getInvoice_date());
		return groupData;
	}
	
	public static void cashoutReverse(PortalSession portalSession,CommonRequestDTO reqMsg, String urn,
			String rev_charges,AATMAUtil aatmaUtil) throws PortalException{
		BPI bpi;
		try{
			if(portalSession.hasObject(BPI_REC+urn)) {
				bpi = (BPI) portalSession.getObject(BPI_REC+urn);
			}else {
				bpi = PayoutUtil.fetchBPIRec(urn, portalSession);
			}
		}catch(Exception e ) {
			throw new PortalException(PortalException.INVALID_REFERENCE_FOR_REVERSE);
		}
		if(!Constants.ALLOWED_STATUSES_FOR_REVERSAL.contains(bpi.getStatus_flg().toString())){
			throw new PortalException(PortalException.INVALID_REFERENCE_FOR_REVERSE);
		}
		ArrayList<PRT> prtList = PaymentRequestUtil.getPaymentRequestForBankPayout(portalSession, bpi.getUrn());
		if(prtList==null || prtList.isEmpty()) {
			throw new PortalException(PortalException.INVALID_REFERENCE_FOR_REVERSE);
		}
		Boolean bpihInsertReq = false;
		String bpiRecTobeInserted = "";
		if(Constants.BPI_PENDING_STATUSES.contains(bpi.getStatus_flg().toString())){
			bpihInsertReq = true;
			bpiRecTobeInserted = CommonUtil.createJsonStrFromObj(bpi);	
		}
		PaymentRequestUtil.acctsPayableReversal(prtList,bpi, portalSession, aatmaUtil,
				CommonUtil.getCurrentUser(reqMsg),rev_charges);
		if(bpihInsertReq) {
			try{
				CommonUtil.insertBPIHeaderRevRecord(portalSession, reqMsg, new BigDecimal(bpi.getPayment_amt()), 1,bpiRecTobeInserted, 
						bpi.getBank_acct_id(), null, bpi.getEvent_id());
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.BANK_ACCOUNT_DEBIT_CONFIRM,
						null,CommonUtil.createJsonObjFromObj(bpi),"Failed to create bpih record", null,
						null, bpi.getUrn(), bpi.getBank_reference(), 
						bpi.getTran_amt(), CommonUtil.getCurrentUser(reqMsg), Constants.MAX_SEVERITY, 
						Constants.OPERATIONS_CATEGORY, null, portalSession);
			}
		}
	}

	public static APSM fetchAPSM(PortalSession portalSession,String epg_id,String epg_error_code) {

		Query query =  (Query) portalSession.getCoreSession().createQuery(" from APSM where "
				+ "	epg_id = :epg_id and epg_err_code = :epg_err_code")
				.setParameter("epg_id", epg_id)
				.setParameter("epg_err_code", epg_error_code);
		return  (APSM) query.uniqueResult();

	}
	
	public static String signDataForRetry(PortalSession portalSession, String urn) throws PortalException {
		MessageSignatory messageSignature = new MessageSignatory();
		try {
			return messageSignature.generateHashForMessage(portalSession, urn+RETRY_TAG);
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	public static boolean verifyDataForRetry(PortalSession portalSession, String urn,String sign) throws PortalException {
		try {
			return MessageSignatory.verify(portalSession, sign, urn+RETRY_TAG);
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	public static void fetchCashoutPreProcessData(PortalSession portalSession, CommonRequestDTO request,
			String merchant_id) throws PortalException {
		log.debug("fetching computation data");
		ComputationSetupVO computationSetup=ComputationUtil.fetchComputationDetail(portalSession,
				AATMAConstants.CASHOUT,merchant_id,null, true);
		portalSession.storeObject(COMPUTATION_SETUP,computationSetup);
		log.debug("fetching merchant data"+merchant_id);
		if(!portalSession.hasObject(MERCHANT_DTL)) {	
			Merchant_Master_Table memt=MerchantUtil.fetchMerchant(portalSession, merchant_id);
			portalSession.storeObject(MERCHANT_DTL, memt);
		}
		Character notifyFlg;
		Merchant_Master_Table memt=(Merchant_Master_Table) portalSession.getObject(MERCHANT_DTL);
		log.debug("fetched merchant data"+CommonUtil.createJsonStrFromObj(memt));
		if(CommonUtil.isSet(memt.getNotify_flg()) == false || memt.getNotify_flg().equalsIgnoreCase(Constants.YES)){
			notifyFlg=Constants.Y;
		}else{
			notifyFlg=Constants.N;
		}
		portalSession.storeObject(NOTIFY_FLAG,notifyFlg);
		log.debug("fetching AP data");
		if(!portalSession.hasObject(ACCOUNTS_PAYABLE_INSTN)) {
			String acctPayableInstn = PropertyImpl.fetchAccountsPayableMerchant(portalSession);
			if (CommonUtil.isSet(acctPayableInstn) == false){
				throw new PortalException(PortalException.NOT_SETUP);
			}
			portalSession.storeObject(ACCOUNTS_PAYABLE_INSTN,acctPayableInstn);
		}
		log.debug("fetching AP wallet data");
		if(!portalSession.hasObject(WALLET_DTL)) {	
			wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,(String) portalSession.getObject(ACCOUNTS_PAYABLE_INSTN)
					,merchant_id);
			if(walletDtl==null){
				throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
			}
			portalSession.storeObject(WALLET_DTL,walletDtl);
		}		

	}

	public static void calculateFeeAndProcessReq(PortalSession portalSession, CashoutProcessRecordDTO rec,
			CashoutGroupedRecordDTO groupList, CommonRequestDTO request,
			String batch_id,String merchant_id) throws PortalException {
		ComputationSetupVO computationSetupVo=(ComputationSetupVO) portalSession.getObject(CashoutUtil.COMPUTATION_SETUP);
		ComputationVO fees= new ComputationVO();
		fees.setSofDmn1(rec.getTransfer_type());
		fees.setAmount(rec.getAmount());
		fees=ComputationUtil.computeAmount(portalSession, computationSetupVo, fees);
		rec.setFee_amount(fees.getCompAmt().add(fees.getTaxAmt()));
		rec.setTotal_amount(fees.getTotalAmt().add(rec.getAmount()));
		rec.setStatus(AATMAConstants.INITIATED);
		log.info("CASHOUT: create paymentRequest: "+ CommonUtil.createJsonStrFromObj(rec));
		PaymentRequestUtil.createGroupCashoutPaymentRequest(portalSession,
				request,groupList, rec,(String) portalSession.getObject(ACCOUNTS_PAYABLE_INSTN), fees, 
				(Character) portalSession.getObject(CashoutUtil.NOTIFY_FLAG),
				batch_id, merchant_id);
	}

	public static void processFailedTransaction(PortalSession portalSession, CommonRequestDTO request, 
			BPI bpi_rec, APSM apsmData,AATMAUtil aatmaUtil) throws PortalException {
		log.debug("request is failed in CSHOT so check the APSM data and take the corresponding actions");
		log.debug("apsm data "+CommonUtil.createJsonStrFromObj(apsmData));
		if(apsmData.getAuto_refund()!=null && apsmData.getAuto_refund().equals(Constants.YES.charAt(0))) {
			if(apsmData.getRefund_charges()==null){
				log.debug("refund charges flag is null so setting no ");
				apsmData.setRefund_charges(Constants.NO.charAt(0));
			}
			portalSession.storeObject(BPI_REC+bpi_rec.getUrn(),bpi_rec);
			log.debug("reverse amount");
			CashoutUtil.cashoutReverse(portalSession, request,
					bpi_rec.getUrn(), apsmData.getRefund_charges().toString(), aatmaUtil);
			log.debug("checking if retry neft is required");
			if(decideIfNeftRetryRequired(portalSession, bpi_rec.getInstn_id(),bpi_rec.getTransfer_type().toString())){
				try {
						PropertyUtil prop = new PropertyUtil();
						String portal_url = prop.getPortalProperty(Constants.PORTAL_URL);
						CashoutRetryDTO req = new CashoutRetryDTO();
						req.setUrn(bpi_rec.getUrn());
						req.setSign(signDataForRetry(portalSession, req.getUrn()));
						HttpRequestHandler.sendAsyncHttpReq(CommonUtil.createJsonStrFromObj(req),
								portal_url+ProcessRequestConstants.CASHOUT_NEFT_RETRY, null, portalSession, request);
				}catch(Exception e) {
					log.error(LoggerUtil.getStackTrace(e));
					ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.BANK_ACCOUNT_DEBIT_CONFIRM,
							null,CommonUtil.createJsonObjFromObj(bpi_rec),"Failed to send retry request", null,
							null, bpi_rec.getUrn(), bpi_rec.getBank_reference(), 
							bpi_rec.getTran_amt(), CommonUtil.getCurrentUser(request), Constants.MAX_SEVERITY, 
							Constants.DEVELOPER_CATEGORY, null, portalSession);
				}
			}
		}
	}

	public static void markGroupRequestsAsFailure(PortalSession portalSession,CashoutGroupedRecordDTO groupReq
			,String excp_code,CommonRequestDTO request,String request_id,String merchant_id) {
		for(CashoutProcessRecordDTO rec : groupReq.getRequests()){
			try{
				BatchCommonUtil.setErrorDetailsForBatchRecords(rec,excp_code);
				PaymentRequestUtil.fetchAndMarkCashoutPaymentRequestFailed(portalSession, request,
						rec,request_id,merchant_id);
			}catch(Exception e1) {
				log.error("failed to update this record "+CommonUtil.createJsonStrFromObj(rec));
			}
		}		
	}

		public static List<PRT> inquireOnPRT(PortalSession portalSession,String startDate,String endDate,
				String[] inclList,String[] exclList,String eventId,String status,
				String merch_id,String request_id,String batch_id,String bpi_status, String last_index,
				Integer max, String client_reference,String bankReference,String urn)
						throws PortalException {
			log.debug("bpi_status"+bpi_status);
			String concat_coloumn = " TO_CHAR(prt.invoice_date,'YYYYMMDDHH24MISS')||prt.batch_id||prt.srl_num||prt.event_id||prt.instn_id " ;
			String sqlQuery = "Select * from (Select prt.*, "+ concat_coloumn +" AS filter_idx ,bpi.status_flg as status_flg,"
					+ "bpi.bank_reference as bank_reference,bpi.bank_resp_msg as bank_resp_msg ,bpi.bank_urn as bank_urn"
					+ " from PRT as prt "
					+ " left outer join BPI as bpi on "
					+ " prt.utr_number = bpi.urn where prt.event_id = :events_id";
	
	
			if(CommonUtil.isSet(startDate)){
				sqlQuery += " and prt.invoice_date >= TO_DATE(:start_date,'YYYY-MM-DD HH24:MI:SS') ";
			}
			if(CommonUtil.isSet(endDate)){
				sqlQuery += " and prt.invoice_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ";
			}
			if(inclList!=null){
				sqlQuery += " and prt.state in (:incl_list) ";
			}
			if(exclList!=null){
				sqlQuery += " and prt.state not in (:excl_list) ";
			}
			if(CommonUtil.isSet(status)){
				sqlQuery += " and prt.state = :status ";
			}
			if(CommonUtil.isSet(merch_id)){
				sqlQuery += " and prt.instn_id = :instn_id ";
			}
			if(CommonUtil.isSet(request_id)){
				sqlQuery += " and prt.reference = :req_id ";
			}
			if(CommonUtil.isSet(batch_id)){
				sqlQuery += " and prt.batch_id = :batch_id ";
			}
	
			if(CommonUtil.isSet(urn)) {
				sqlQuery += " and bpi.bank_urn = :urn ";
			}
			if(CommonUtil.isSet(bankReference)) {
				sqlQuery += " and bpi.bank_reference = :bank_reference ";
			}
			if(CommonUtil.isSet(bpi_status)) {
				if(bpi_status.equals(Constants.PENDING_FLAG)) {
					log.debug("pending");
					sqlQuery  += " and ( bpi.status_flg is null or bpi.status_flg in (:bank_pending_status_list) ) ";
				}else if(bpi_status.equals(Constants.PENDING_WITH_FP)) {
					log.debug("pending with fp");
					sqlQuery  += " and (bpi.status_flg = :bpi_status or bpi.status_flg is null) ";
				}
				else {
					log.debug("not pending");
					sqlQuery  += " and bpi.status_flg = :bpi_status ";
				}
			}
	
			if(CommonUtil.isSet(last_index)) {
				sqlQuery +=" and " +concat_coloumn+ " < :last_index ";
			}
			sqlQuery +=" order by prt.invoice_date desc,prt.batch_id desc,prt.srl_num desc,prt.event_id desc,prt.instn_id desc) ";
			if(max!=null) {
				sqlQuery +=" where ROWNUM<= :number_of_record ";	 
			}
			log.debug(sqlQuery);
			Query query;
	
			query = portalSession.getCoreSession().createSQLQuery(sqlQuery)
					.addEntity("prt",PRT.class)
					.addScalar("filter_idx",StandardBasicTypes.STRING)
					.addScalar("status_flg",StandardBasicTypes.CHARACTER)
					.addScalar("bank_reference",StandardBasicTypes.STRING)
					.addScalar("bank_resp_msg",StandardBasicTypes.STRING)
					.addScalar("bank_urn",StandardBasicTypes.STRING)
					.setParameter("events_id", eventId);
	
			log.info("Query String :"+query.getQueryString());
			if(CommonUtil.isSet(startDate)){
				query.setParameter("start_date", startDate);
			}
			if(CommonUtil.isSet(endDate)){
				query.setParameter("end_date", endDate);
			}
			if(inclList!=null){
				query.setParameterList("incl_list", inclList);
			}
			if(exclList!=null){
				query.setParameterList("excl_list", exclList);
			}
			if(CommonUtil.isSet(status)){
				query.setParameter("status", status);
			}
	
			if(CommonUtil.isSet(merch_id)){
				query.setParameter("instn_id", merch_id);
			}
			if(CommonUtil.isSet(request_id)){
				query.setParameter("req_id", request_id);
			}
			if(CommonUtil.isSet(batch_id)){
				query.setParameter("batch_id", batch_id);
			}
			if(CommonUtil.isSet(urn)) {
				query.setParameter("urn", urn);
			}
			if(CommonUtil.isSet(bankReference)) {
				query.setParameter("bank_reference", bankReference);
			}
			if(CommonUtil.isSet(bpi_status)) {
				if(bpi_status.equals(Constants.PENDING_FLAG)) {
					List<Character> bank_pending_list = CommonUtil.splitStringOnDelimiterAndReturnChar(Constants.BANK_PENDING_STATUSES, Constants.COMMA_DELIMITER);
					query.setParameterList("bank_pending_status_list", bank_pending_list);
				}
				else {
					query.setParameter("bpi_status", bpi_status);
				}
			}
			//	}
			if(max!=null) {
				query.setParameter("number_of_record",max);
			}
			if(CommonUtil.isSet(last_index)) {
				query.setParameter("last_index",last_index );
			}
			log.debug("query built"+query.toString());
			log.info("cashout request so custom handling");
			List<PRT> resList = new ArrayList<PRT>();
			@SuppressWarnings("unchecked")
			List<Object[]> resultList = query.list();
			for(Object row[]:resultList){
				PRT prt = (PRT)row[0];
				log.info("PRT data found "+prt.toString());
				String filter_idx = (String)row[1];
				Character BPI_status = (Character)row[2];
				log.info("BPI status "+BPI_status);
				String bank_reference = (String)row[3];
				log.info("bank reference "+bank_reference);
				String bank_resp_msg = (String)row[4];
				String bank_urn = (String)row[5];
				log.info("bank response Message "+bank_resp_msg);
				if(prt.getStatus().toString().equals(Constants.SUCCESS)){
					log.info("setting BPI status");
					prt.setBpi_status(BPI_status);
					log.info("setting bank_reference in UTR");
					prt.setBank_reference(bank_reference);
					log.info("setting response message");
					prt.setBpi_bank_resp_msg(bank_resp_msg);
					prt.setFilter_idx(filter_idx);
					prt.setBank_urn(bank_urn);
				}else{
					prt.setFilter_idx(filter_idx);
					prt.setBpi_status(null);
				}
				resList.add(prt);
			}
			return resList;
		}
	
		public static BigDecimal calculateTotalTranferredAmount(PortalSession portalSession,EnquireFundsDTO request) throws PortalException{
			String sqlQuery = "Select SUM(transfer_amount)"
					+ " from PRT as prt "
					+ " left outer join BPI as bpi on prt.utr_number = bpi.urn where prt.event_id = :events_id and prt.state ='S'"
					+ " and bpi.status_flg ='S' and prt.invoice_date >= TO_DATE(:start_date,'YYYY-MM-DD HH24:MI:SS')"
					+ " and prt.invoice_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ";
			if(CommonUtil.isSet(request.getMerchant_id())) {
				sqlQuery += " and prt.instn_id =:merch_id ";
			}
			Query query;
			query = portalSession.getCoreSession().createSQLQuery(sqlQuery)
					.setParameter("events_id",request.getEvent_id())
					.setParameter("start_date", request.getFrom_date())
					.setParameter("end_date",request.getTo_date());
			if(CommonUtil.isSet(request.getMerchant_id())) {
				query.setParameter("merch_id", request.getMerchant_id());
			}
			BigDecimal total_amount = (BigDecimal)query.uniqueResult();
			return total_amount;
		}
	
		public static GenEPGTranInqDTO checkBPIStatus(PortalSession portalSession, GenEPGTranInqDTO requestData, String bank_id) throws PortalException{
			log.debug("inside loop");
			String genEPGUrl;
			try {
				genEPGUrl = PropertyImpl.fetchGenEPGURL(portalSession);
			} catch (PortalException e) {
				e.printStackTrace();
				return null;
			}
			log.debug("lalalala"+genEPGUrl);
			String requestMsg = CommonUtil.createJsonStrFromObj(requestData);
			String response = HttpRequestHandler.sendHttpPOSTRequest(
					requestMsg, genEPGUrl+"/"+bank_id+Constants.GEN_EPG_FT_CHK_STATUS_SUB_URL, null);
			log.info("response string " + response);
			GenEPGTranInqDTO responseData = new GenEPGTranInqDTO();
			responseData = (GenEPGTranInqDTO) CommonUtil.createJavaObjectFromJson(response,GenEPGTranInqDTO.class);
			if((CommonUtil.isSet(responseData.getStatus())) && !responseData.getStatus().equals(Constants.SUCCESS)){
				APSM apsm = CashoutUtil.fetchAPSM(portalSession, bank_id, responseData.getErr_code());
				
				if(apsm!=null) {
					log.info("apsm data"+CommonUtil.createJsonStrFromObj(apsm));
					if(apsm.getStatus_flg()!=null) {
						log.info("new status "+apsm.getStatus_flg()+" old status "+ apsm.getStatus_flg());
						responseData.setStatus(apsm.getStatus_flg().toString());
					}else {
						log.info("no flag in apsm so marking pending");
						responseData.setStatus(Constants.PENDING_FLAG);
					}
				}else {
					log.info("no apsm so marking failure");
					responseData.setStatus(Constants.PENDING_FLAG);
				}
			}
			log.info("mapped json " + responseData.toString());
			return responseData;
		}
	
	
		public static GenEPGTranInqDTO checkStatusFromGenEPG(PortalSession portalSession, String urn,BPI bpiRec) throws PortalException{
			String bank_id,cust_id;
			GenEPGTranInqDTO requestData = new GenEPGTranInqDTO();
			BAM bam ;
			if(CommonUtil.isSet(bpiRec.getBank_urn())) {
			requestData.setPg_txn_id(bpiRec.getBank_urn());
			}else {
			requestData.setPg_txn_id(bpiRec.getUrn());	
			}
			try {
				 bam = BAMUtil.fetchParentAcctId(portalSession,bpiRec);
				 bank_id = bam.getBank_id();
				 cust_id = bam.getBank_consumer_id();
			}catch(PortalException e){
				log.error(LoggerUtil.getStackTrace(e));
				throw e;
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
			if(CommonUtil.isSet(cust_id)) {
				requestData.setCust_id(cust_id);
			}
			try { 
				//String requestMsg = CommonUtil.createJsonStrFromObj(requestData);
				requestData = checkBPIStatus(portalSession,requestData,bank_id);
				return requestData;
			}catch(PortalException e){
				log.error(LoggerUtil.getStackTrace(e));
				throw e;
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
	
		}
	
		public static void setBPIStatusToBeNull(PortalSession portalSession, RetryCashoutDTO request,BPI bpiRec) throws PortalException{
			Date date= new Date(0);
			long t = date.getTime();
			java.sql.Date sqlTimestamp = new java.sql.Date(t);
			bpiRec.setLast_edited_by(CommonUtil.getCurrentUser(request));
			bpiRec.setLast_edited_at(sqlTimestamp);
			bpiRec.setStatus_flg(null);
			try {
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, bpiRec, Constants.MODIFY);
				log.info("mod_count"+bpiRec.getMod_count());
			}
			catch(Exception c){ 
				log.error(LoggerUtil.getStackTrace(c, portalSession));
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
	
		}
	public static void copyOldBpiDataToNewAndUpdateOld(PortalSession portalSession, BPI bank_payout_information
			,String event_id) {
		log.debug("copying bpi data"+CommonUtil.createJsonStrFromObj(bank_payout_information));
		String newUrn = CommonUtil.generateBankUrn(bank_payout_information.getUrn(),
				bank_payout_information.getBank_urn());
		BPI newBpi = new BPI();
		newBpi.setUrn(newUrn);
		newBpi.setBank_acct_id(bank_payout_information.getBank_acct_id());
		newBpi.setIfsc_code(bank_payout_information.getIfsc_code());
		newBpi.setBen_bank_account_num(bank_payout_information.getBen_bank_account_num());
		newBpi.setBeneficiary_name(bank_payout_information.getBeneficiary_name());
		newBpi.setTransfer_type(bank_payout_information.getTransfer_type());
		newBpi.setTran_amt_dr_cr_ind(bank_payout_information.getTran_amt_dr_cr_ind());
		newBpi.setTran_amt(bank_payout_information.getTran_amt());
		newBpi.setPayment_amt_dr_cr_ind(bank_payout_information.getPayment_amt_dr_cr_ind());
		newBpi.setPayment_amt(bank_payout_information.getPayment_amt());
		newBpi.setAdj_amt_dr_cr_ind(bank_payout_information.getAdj_amt_dr_cr_ind());
		newBpi.setAdj_amt(bank_payout_information.getAdj_amt());
		newBpi.setEvent_id(bank_payout_information.getEvent_id());
		newBpi.setInstn_id(bank_payout_information.getInstn_id());
		newBpi.setUser_id(bank_payout_information.getUser_id());
		newBpi.setFile_name(bank_payout_information.getFile_name());
		newBpi.setStatus_flg(Constants.FAILED_TO_PROCESS);
		newBpi.setH2h_generation_ts(bank_payout_information.getH2h_generation_ts());
		newBpi.setH2h_response_ts(bank_payout_information.getH2h_response_ts());
		newBpi.setMsg_mode(bank_payout_information.getMsg_mode());
		newBpi.setOpening_bal(bank_payout_information.getOpening_bal());
		newBpi.setOpening_bal_dr_cr_ind(bank_payout_information.getOpening_bal_dr_cr_ind());
		newBpi.setClosing_bal(bank_payout_information.getClosing_bal());
		newBpi.setClosing_bal_dr_cr_ind(bank_payout_information.getClosing_bal_dr_cr_ind());
		newBpi.setBank_consumer_id(bank_payout_information.getBank_consumer_id());
		newBpi.setBank_id(bank_payout_information.getBank_id());
		newBpi.setBank_account_number(bank_payout_information.getBank_account_number());
		newBpi.setBene_code(bank_payout_information.getBene_code());
		newBpi.setRemarks(bank_payout_information.getRemarks());
		newBpi.setPayout_for_date(bank_payout_information.getPayout_for_date());
		newBpi.setMerchant_payout_reference(bank_payout_information.getMerchant_payout_reference());
		newBpi.setBank_reference(bank_payout_information.getBank_reference());
		newBpi.setReference_1(bank_payout_information.getReference_1());
		newBpi.setReference_2(bank_payout_information.getReference_2());
		newBpi.setReference_3(bank_payout_information.getReference_3());
		newBpi.setReference_4(bank_payout_information.getReference_4());
		newBpi.setReference_5(bank_payout_information.getReference_5());
		newBpi.setBank_resp_code(bank_payout_information.getBank_resp_code());
		newBpi.setBank_resp_msg(bank_payout_information.getBank_resp_msg());
		newBpi.setBank_urn(bank_payout_information.getBank_urn());
		newBpi.setRecon_done_flag(bank_payout_information.getRecon_done_flag());
		newBpi.setRecon_details(bank_payout_information.getRecon_details());
		newBpi.setFailure_processing_done(bank_payout_information.getFailure_processing_done());
		newBpi.setFailure_hist_record(Constants.Y);
		newBpi.setPrev_failed_urn(bank_payout_information.getPrev_failed_urn());
		newBpi.setMod_count(0);
		newBpi.setCreated_by(event_id+Constants.AP_WEBHOOK);
		newBpi.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		newBpi.setLast_edited_by(event_id+Constants.AP_WEBHOOK);
		newBpi.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		log.debug("inserting new  bpi data"+CommonUtil.createJsonStrFromObj(newBpi));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, newBpi,
				Constants.INSERT);
		bank_payout_information.setStatus_flg(null);
		bank_payout_information.setBank_urn(newUrn);
		bank_payout_information.setPrev_failed_urn(newUrn);
		log.debug("updating bpi data"+CommonUtil.createJsonStrFromObj(bank_payout_information));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, bank_payout_information,
				Constants.MODIFY);
		
	}

	public static String formErrMsg(String err_code, String err_msg) {
		return err_code+Constants.COLON_DELIMITER+err_msg;
	}

	public static BPI fetchBPIRecordAndUpdateTheResponseData(PortalSession portalSession, ConfirmDebitDTO request) throws PortalException {
		BPI bank_payout_information = PayoutUtil.fetchBPIRecOnBankUrn(request.getReq_id(), portalSession);
		if(bank_payout_information == null){
			throw new PortalException(PortalException.INVALID_URN_NUMBER);
		}
		Character bpi_status = bank_payout_information.getStatus_flg();						
		log.debug("BPI STATUS"+bpi_status);
		bank_payout_information.setBank_resp_msg(request.getErr_msg());
		bank_payout_information.setBank_resp_code(request.getErr_code());
		bank_payout_information.setBank_reference(request.getBank_ref_no());
		bank_payout_information.setReference_1(request.getResp_num());
		bank_payout_information.setLast_edited_by(request.getEvent_id()+Constants.AP_WEBHOOK);
		bank_payout_information.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		portalSession.storeObject(BPI_REC, bank_payout_information);
		return bank_payout_information;
	}

	public static Boolean requestNotFoundProcessing(PortalSession portalSession, ConfirmDebitDTO request, 
			BPI bank_payout_information) throws PortalException {
		try{
			String reqNotFoundErrCodeList 	= PropertyImpl.fetchProperty(portalSession, Constants.ACCOUNT_DEBIT_NOT_FOUND_ERROR_CODE_LIST);
			log.debug("failure Code list "+reqNotFoundErrCodeList);
			if(bank_payout_information.getStatus_flg().equals(Constants.PENDING) 
					&& reqNotFoundErrCodeList.contains(Constants.PIPE_DELIM+request.getErr_code()+Constants.PIPE_DELIM)) {
				log.debug("req not found error");
				Integer reqNotFoundGraceTime = Integer.parseInt(PropertyImpl.fetchProperty(portalSession, 
						Constants.ACCOUNT_DEBIT_NOT_FOUND_GRACE_PERIOD)) *
						CommonUtil.findTheAttemptNumberBySplittingSeq(request.getReq_id());
				java.util.Date currentTime  = DBUtil.getDBDate(portalSession);
				java.util.Date bpiTranTime  = new Date(bank_payout_information.getH2h_generation_ts().getTime());
				java.util.Date minRetryTime = CommonUtil.addSeconds(bpiTranTime, reqNotFoundGraceTime);
				log.debug("curerent time"+currentTime+" bpi tran time"+bpiTranTime+" min Retry time "+minRetryTime);
				if(currentTime.compareTo(minRetryTime)>0) {
					log.debug("after retry max time");
					CashoutUtil.copyOldBpiDataToNewAndUpdateOld(portalSession,bank_payout_information,
							request.getEvent_id());
					String bpiRecTobeInserted = CommonUtil.createJsonStrFromObj(bank_payout_information);
					log.debug("failure record so adding bpih record");
					try{
						CommonUtil.insertBPIHeaderRevRecord(portalSession, request,
								new BigDecimal(bank_payout_information.getPayment_amt()), 1,bpiRecTobeInserted, 
								bank_payout_information.getBank_acct_id(), null, bank_payout_information.getEvent_id());
					}catch(Exception e) {
						log.error(LoggerUtil.getStackTrace(e, portalSession));
						ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.BANK_ACCOUNT_DEBIT_CONFIRM,
								null,CommonUtil.createJsonObjFromObj(bank_payout_information),"Failed to create bpih record", null,
								null, bank_payout_information.getUrn(), bank_payout_information.getBank_reference(), 
								bank_payout_information.getTran_amt(), CommonUtil.getCurrentUser(request), Constants.MAX_SEVERITY, 
								Constants.OPERATIONS_CATEGORY, null, portalSession);
					}
					portalSession.storeObject(BPI_REC, bank_payout_information);
					portalSession.storeObject(RETRY_DEBIT, true);
					return true;
				}else {
					throw new PortalException(PortalException.NO_ACTION_TAKEN);
				}
			}else {
				return false;
			}
		}catch(PortalException e) {
			if(e.getMessage().equals(PortalException.NOT_SETUP)) {
				log.debug("failure records not exists");
				return false;
			}else {
				throw e;
			}
		}
	}

	public static APSM createNewAPSMRecord(PortalSession portalSession, String bank_id, String err_code, String err_msg,
			String requestorData, APSM apsm) {
		apsm = new APSM();
		apsm.setEpg_id(bank_id);
		apsm.setEpg_err_code(err_code);
		apsm.setEpg_err_msg(err_msg);
		apsm.setStatus_flg(Constants.PENDING);
		apsm.setAuto_refund(Constants.NO.charAt(0));
		apsm.setRefund_charges(Constants.NO.charAt(0));
		apsm.setRetry_neft(Constants.NO.charAt(0));
		apsm.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		apsm.setLast_edited_by(requestorData);
		apsm.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		apsm.setCreated_by(requestorData);
		log.debug("inserting apsm record "+CommonUtil.createJsonStrFromObj(apsm));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, 
				apsm, Constants.INSERT);
		return apsm;
	}

	@SuppressWarnings("unchecked")
	public static void prepareNotifDataForAcctConfirm(PortalSession portalSession, ConfirmDebitDTO request,
			ArrayList<PRT> prtList,boolean NAME_UPDATED) {
		JSONObject json 	= new JSONObject();
		if(prtList!=null && prtList.size()==1) {
			PRT prt = prtList.get(0);
			log.debug("preparing notif data for ACFM");
			json.put("instn_id", prt.getInstn_id());
			if(NAME_UPDATED) {
				json.put("acct_name", request.getName_in_ben_bank_acc());
			}else {
				json.put("acct_name", Constants.NA);
			}
			json.put("acct_number", request.getBene_acc_no());
			json.put("ifsc_code",   request.getBene_ifsc());
			json.put("batch_id",    prt.getBatch_id());
			json.put("request_id",  prt.getReference());
			json.put("status", prt.getStatus().toString());
			json.put("resp_code", prt.getResponse_code());
			json.put("resp_msg", prt.getResponse_msg());
			log.debug(" notify data "+json.toString());
			portalSession.storeObject(NOTIFY_FLAG, prt.getNotify_flg().toString());
			portalSession.storeObject(NOTIF_JSON, json);
			portalSession.storeObject(IIT_TAG,Constants.ACFM_TRAN_STATUS_WEBHOOK);
			portalSession.storeObject(CashoutUtil.NOTIF_ID, Constants.ACFM_TRAN_SUCCESS_NOTIF);
		}
	}

	@SuppressWarnings("unchecked")
	public static void sendConsumerNotifOnSuccessfullTransfer(PortalSession portalSession,
			CashoutGroupNotifyData cashoutData, ArrayList<PRT> prtList,String requestor) {
		if(CommonUtil.isSet(cashoutData.getMobile_no()) || CommonUtil.isSet(cashoutData.getEmail())) {
			JSONArray notifCoordinates = new JSONArray();
			if(CommonUtil.isSet(cashoutData.getMobile_no())) {
				NotifierCoordinateDTO coordinate = new NotifierCoordinateDTO();
				coordinate.setType("M");
				coordinate.setId_1(cashoutData.getMobile_no());
				notifCoordinates.add(coordinate.toObj());
			}
			if(CommonUtil.isSet(cashoutData.getEmail())) {
				NotifierCoordinateDTO coordinate = new NotifierCoordinateDTO();
				coordinate.setType("E");
				coordinate.setId_1(cashoutData.getEmail());
				notifCoordinates.add(coordinate.toObj());
			}
			Boolean status = false ;
			status = CommonUtil.sendToNotificationServer(CommonUtil.createJsonObjFromObj(cashoutData),
					notifCoordinates, Constants.FUNDS_TRAN_CONSUMER_SUCCESS_NOTIF, cashoutData.getMerch_id());
			if(status) {
				log.debug("successfully notified consumer");
			}
		}else {
			log.debug("no data to notify consumer");
		}		
	}

	public static boolean decideIfNeftRetryRequired(PortalSession portalSession, 
			String instn_id,String transfer_type) {
		APSM apsm = (APSM) portalSession.getObject(APSM_DATA);
		log.debug("apsm data"+CommonUtil.createJsonStrFromObj(apsm));
		if(transfer_type.equals(Constants.IMPS) 
				&& apsm.getRetry_neft()!=null &&  apsm.getRetry_neft().equals(Constants.YES.charAt(0))) {
			log.debug("retry neft is required so checking if merchant is enabled for it");
			if(CommonUtil.isSet(instn_id)) {
				Merchant_Master_Table memt = MerchantUtil.fetchMerchant(portalSession, instn_id);
				if(memt != null) {
					if(memt.getRetry_neft_allowed() !=null && memt.getRetry_neft_allowed().equals(Constants.YES.charAt(0))) {
						return true;				
					}else{
						log.debug("merchant is not enabled for retry with neft");
					}
				}else {
					log.debug("invalid merchant id");
				}
			}else {
				log.debug("instn id not passed");
			}
		}else {
			log.debug("not a transaction for retry");
		}
		return false;
	}

	@SuppressWarnings("unchecked")
	public static void prepareNotifMessageForCashout(PortalSession portalSession, ArrayList<PRT> prtList,
			BPI bank_payout_information, ConfirmDebitDTO request) {
		CashoutGroupNotifyData cashoutData = CashoutUtil.getDataForNotify(prtList, bank_payout_information, portalSession);
		CashoutUtil.getNotifId(portalSession,prtList,cashoutData,request,
				bank_payout_information);
		JSONObject json 	= new JSONObject();
		if(cashoutData.getRequests() !=null && !cashoutData.getRequests().isEmpty()) {
			json.put("merch_id", cashoutData.getMerch_id());
			json.put("merch_name", cashoutData.getMerch_name());
			json.put("pay_ref", cashoutData.getPayment_reference_list());
			json.put("ref",cashoutData.getReq_id_list());
			json.put("urn", cashoutData.getUtr_number());
			json.put("bank_urn", cashoutData.getBank_ref());
			json.put("bank_resp_msg", cashoutData.getBank_resp_msg());
			json.put("status", bank_payout_information.getStatus_flg().toString());
			JSONArray reqIdList = new JSONArray();
			for(CashoutPrtNotifyData prtNotifyRec : cashoutData.getRequests()) {
				JSONObject reqData = new JSONObject();
				reqData.put("ref", prtNotifyRec.getRequest_id());
				reqData.put("amount", prtNotifyRec.getAmount());
				reqData.put("fee", prtNotifyRec.getFee());
				reqData.put("tot_amt",prtNotifyRec.getTotal_debit_amt());
				reqData.put("addnl_info",prtNotifyRec.getAddnl_info());
				reqIdList.add(reqData);
			}
			json.put("req_data_list",reqIdList);
			json.put("acct_number", cashoutData.getAcct_number());
			json.put("acct_name", cashoutData.getAcct_name());
			json.put("ifsc_code", cashoutData.getIfsc_code());
			json.put("amount", cashoutData.getTotal_amount());
			json.put("fee", cashoutData.getTotal_fee());
			json.put("tot_amt", cashoutData.getTotal_debit_amt());
			json.put("batch_id", cashoutData.getBatch_id());
			json.put("invoice_date", cashoutData.getInvoice_date());
			json.put("transfer_type", cashoutData.getTransfer_type());
			log.debug("notif data for AP "+json.toJSONString());
			portalSession.storeObject(CashoutUtil.NOTIFY_FLAG, cashoutData.getNotif_flg().toString());
			portalSession.storeObject(NOTIF_JSON, json);
			portalSession.storeObject(IIT_TAG,Constants.FUNDS_TRAN_STATUS_WEBHOOK);
		}
	}

	@SuppressWarnings("unchecked")
	public static void notifyAccDebit(PortalSession portalSession, ArrayList<PRT> prtList,String instnId,String requestorData) {
		try{
			JSONObject json 	= (JSONObject) portalSession.getObject(NOTIF_JSON);
			String notifier_id 	= (String) portalSession.getObject(NOTIF_ID);
			String iit_id	 	= (String) portalSession.getObject(NOTIF_ID);
			if(CommonUtil.isSet(notifier_id) && portalSession.hasObject(NOTIFY_FLAG) 
					&&  ((String)portalSession.getObject(NOTIFY_FLAG)).equals(Constants.YES) && !json.isEmpty()){
				JSONArray notifCoordinates = new JSONArray();
				NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
				coordinate1.setType("U");
				coordinate1.setId_1(instnId);
				notifCoordinates.add(coordinate1.toObj());
				IIT iit	 = MerchantUtil.fetchIIT(instnId,instnId+iit_id,portalSession);
				if(iit!=null){
					NotifierCoordinateDTO coordinate2 = new NotifierCoordinateDTO();
					coordinate2.setType("A");
					coordinate2.setId_1(iit.getInstn_id());
					coordinate2.setId_2(iit.getInterface_prog_id());
					notifCoordinates.add(coordinate2.toObj());
				}
				log.debug("coordinated to notifier server "+notifCoordinates.toJSONString());
				Boolean status = false ;
				status = CommonUtil.sendToNotificationServer(json,notifCoordinates, notifier_id, instnId);
				if(status){
					for(PRT prt_rec : prtList) {
						log.debug("before update "+CommonUtil.createJsonStrFromObj(prt_rec));
						prt_rec.setNotify_flg(Constants.PRT_NOTIFY_DONE_FLAG.charAt(0));
						prt_rec.setMod_count(prt_rec.getMod_count()+1);
						prt_rec.setLast_edited_at(new Date(System.currentTimeMillis()));
						prt_rec.setLast_edited_by(requestorData);
						DBUtil.insertOrUpdateRecord(portalSession,
								FrameWorkConstants.CORE_SESSION_FACTORY, prt_rec, Constants.MODIFY);
						log.debug("after update "+CommonUtil.createJsonStrFromObj(prt_rec));
					}
				}else{
					log.error("failed to send to notifier service or dint sent to notifier service");
				}
			}else {
				log.debug("already notified or no notification required");
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
	}

	public static void createEMTIfNotExists(PortalSession portalSession, String bank_id, String formedErrMsg,
			char charAt, String requestorData) {
		try{
			EMT emt =EPGErrorMessageUtil.fetchEMT(portalSession, bank_id, formedErrMsg,Constants.FAILED.charAt(0));
			if(emt == null) {
				EPGErrorMessageUtil.insertEMT(portalSession, bank_id, formedErrMsg,Constants.FAILED.charAt(0), 
						requestorData);
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
		}

	}

	public static boolean processAccountDebitConfirmation(PortalSession portalSession, ConfirmDebitDTO request,
			BPI bank_payout_information) throws PortalException {
		if(request.getStatus().equalsIgnoreCase(Constants.SUCCESS)){
			request.setDerived_status(request.getStatus());
		}else {
			Boolean status = CashoutUtil.requestNotFoundProcessing(portalSession,request, bank_payout_information);
			if(status) {
				return false;
			}
			APSM apsm = CashoutUtil.fetchAPSM(portalSession, request.getBank_id(), request.getErr_code());
			log.debug("apsm data"+CommonUtil.createJsonStrFromObj(apsm));
			if(apsm!=null) {
				request.setDerived_status(apsm.getStatus_flg().toString());
				if(request.getDerived_status().equals(Constants.FAILED)) {
					CashoutUtil.createEMTIfNotExists(portalSession, request.getBank_id(), 
							CashoutUtil.formErrMsg(request.getErr_code(),request.getErr_msg()),Constants.FAILED.charAt(0),
							request.getEvent_id()+Constants.AP_WEBHOOK);
				}
			}else {
				request.setDerived_status(Constants.PENDING.toString());
				apsm = CashoutUtil.createNewAPSMRecord(portalSession,request.getBank_id(),request.getErr_code(),
						request.getErr_msg(),request.getEvent_id()+Constants.AP_WEBHOOK,apsm);
			}
			portalSession.storeObject(CashoutUtil.APSM_DATA, apsm);
		}	
		if(bank_payout_information.getStatus_flg().equals(request.getDerived_status().charAt(0))) {
			return false;
		}else {
			bank_payout_information.setStatus_flg(request.getDerived_status().charAt(0));
		}
		return true;
	}

	public static boolean cashoutDebitProcessingRequired(Character bpi_status) throws PortalException {
		if(bpi_status == null) {
			throw new PortalException(PortalException.NO_ACTION_TAKEN);
		}else if( bpi_status == Constants.SUCCESS_STATE){
			return false;
		}else {
			return true;
		}
	}

	public static void getNotifId(PortalSession portalSession,
			ArrayList<PRT> prtList, CashoutGroupNotifyData cashoutData, ConfirmDebitDTO request, 
			BPI bank_payout_information) {
		if(request.getDerived_status().equalsIgnoreCase(Constants.SUCCESS)){
			portalSession.storeObject(CashoutUtil.NOTIF_ID, Constants.FUNDS_TRAN_SUCCESS_NOTIF);
			CashoutUtil.sendConsumerNotifOnSuccessfullTransfer(portalSession,cashoutData,prtList,request.getEvent_id()+Constants.AP_WEBHOOK);
		}else if(request.getDerived_status().equalsIgnoreCase(Constants.FAILED)){
			if(CashoutUtil.decideIfNeftRetryRequired(portalSession,bank_payout_information.getInstn_id()
					,bank_payout_information.getTransfer_type().toString())) {
				portalSession.storeObject(CashoutUtil.NOTIF_ID,Constants.FUNDS_TRAN_RETRY_REQUESTED_NOTIF);
			}else {
				portalSession.storeObject(CashoutUtil.NOTIF_ID,Constants.FUNDS_TRAN_FAILED_NOTIF);
			}
		}else {
			log.debug("Request not a final state so no further processing required "+CommonUtil.createJsonStrFromObj(request));
			return;
		}

		
	}

	public static boolean checkIfFailureProcessingRequired(PortalSession portalSession, ConfirmDebitDTO request,
			BPI bpi_rec) {
		if(request.getDerived_status().equalsIgnoreCase(Constants.FAILED) && (bpi_rec.getFailure_processing_done() == null
				|| !bpi_rec.getFailure_processing_done().equals(Constants.Y))){
			return true;
		}else {
			return false;
		}
	}
	public static Boolean validateRequestId(PortalSession portalSession,String requestId,String instnId) {
		Query query = portalSession.getCoreSession().createQuery(" from PRT where reference = :reference and instn_id = :instn_id ")
				.setParameter("reference",requestId)
				.setParameter("instn_id",instnId);
		Object rec = query.list();
		if(rec == null) {
			return true;
		}else {	
			return false;
		}
	
	}

	public static boolean checkIfCashoutRequestIdDuplicate(PortalSession portalSession, 
			String merchant_id, String request_id) {
		StringBuffer strBuf = new StringBuffer();
		strBuf.append(" select count(*) as count ");
		strBuf.append(" from PRT left outer join BPI on PRT.utr_number = bpi.urn ");
		strBuf.append(" where (PRT.state = :initated_state");
		strBuf.append(" or (PRT.state = :prt_success and ");
		strBuf.append("( bpi.status_flg is null or bpi.status_flg not in ('R','F')))) ");
		strBuf.append(" and  PRT.reference = :reference and PRT.instn_id = :instn_id and PRT.event_id = :event_id ");
		Query query = portalSession.getCoreSession().createSQLQuery(strBuf.toString())
				.addScalar("count",StandardBasicTypes.BIG_INTEGER)
				.setParameter("initated_state", Constants.INITIATED)
				.setParameter("prt_success", Constants.SUCCESS.charAt(0))
				//.setParameter("fail_statuses", CommonUtil.splitStringOnDelimiterAndReturnChar(Constants.BPI_FINAL_FAILED_STATUSES, Constants.COMMA_DELIMITER))
				.setParameter("reference",request_id)
				.setParameter("instn_id",merchant_id)
				.setParameter("event_id",AATMAConstants.CASH_OUT);
		BigInteger result  = (BigInteger) query.uniqueResult();
		if(result.intValue()>0) {
			return true;
		}else {
			return false;
		}
	}	

}

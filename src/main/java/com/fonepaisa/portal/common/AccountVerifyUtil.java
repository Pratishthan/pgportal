package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.ResultTransformer;
import org.hibernate.type.StandardBasicTypes;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.EXT_PAYMENT_INFO_FILE;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.TokenInformation;
import com.fonepaisa.portal.dto.inquiry.AccountVerifyInquireDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountVerifyDTO;
import com.fonepaisa.portal.dto.process.AccountVerifyBatchProcessDTO;
import com.fonepaisa.portal.dto.process.AccountVerifyProcessRecordDTO;
import com.fonepaisa.portal.dto.process.AcctConfirmProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.inquiry.InquireAccountsVerify;
import com.fonepaisa.portal.vo.ComputationVO;

public class AccountVerifyUtil {
	static Logger log = Logger.getLogger(AccountVerifyUtil.class.getName());
	private static final String ACCOUNT_NAME_GET_REMARKS = "Account name get for request: ";
	
	public static void processRequest(PortalSession portalSession,
			AcctConfirmProcessDTO request, String acctPayableInstn,
			String bankAcctId, BigDecimal invoice_amt, String event_id, String transferType,String acct_name) throws PortalException {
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
		bpi.setInstn_id(request.getMerchant_id());
		epif.setInstn_id(request.getMerchant_id());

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
		epif.setIfsc_code(request.getIfsc_code());
		bpi.setIfsc_code(request.getIfsc_code());
		epif.setBen_bank_account_num(request.getAcct_number());
		bpi.setBen_bank_account_num(request.getAcct_number());

		//* 6. transfer_type - N for NEFT or I for IMPS
		// * 9. beneficiary_name - Beneficiary Account name
		epif.setTransfer_type(transferType.charAt(0));
		bpi.setTransfer_type(transferType.charAt(0));
		epif.setBeneficiary_name(acct_name);
		bpi.setBeneficiary_name(acct_name);
		//* 10. payment_amt - Transfer amount
		bpi.setPayment_amt(invoice_amt.doubleValue());
		epif.setAmt(invoice_amt.doubleValue());

		//* 11. payment_amt_dr_cr_ind - 'C' - in our case
		bpi.setPayment_amt_dr_cr_ind(Constants.CR_IND);
		epif.setDr_cr_ind(Constants.CR_IND);

		//* 1. event_id: CASHOUT
		bpi.setEvent_id(event_id);
		epif.setEvent_id(event_id);

		//* 2. adj_amt & adj_amt_dr_cr_ind - 0 & 'C'
		epif.setAdj_amt_dr_cr_ind(Constants.CR_IND);
		epif.setAdj_amt(0.0);
		bpi.setAdj_amt_dr_cr_ind(Constants.CR_IND);
		bpi.setAdj_amt(0.0);
		epif.setStatus_flg(null);
		epif.setRemarks(ACCOUNT_NAME_GET_REMARKS + request.getRequest_id());
		epif.setPayout_for_date(date);
		epif.setMod_count(0);
		epif.setCreated_by(CommonUtil.getCurrentUser(request));
		epif.setCreated_at(date);
		epif.setLast_edited_at(date);
		epif.setLast_edited_by(CommonUtil.getCurrentUser(request));
		epif.setPayment_reference(CommonUtil.getPaymentReference());
		try {
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,epif,Constants.INSERT);
		}
		catch (PortalException e){
			request.setResp_code(PortalException.getCode(PortalException.PROCESS_FAILED));
			request.setResp_msg(PortalException.getDescription(PortalException.PROCESS_FAILED));
			throw e;
		}
		
		bpi.setStatus_flg(null);
		bpi.setRemarks(ACCOUNT_NAME_GET_REMARKS + request.getRequest_id());
		bpi.setPayout_for_date(date);
		bpi.setMod_count(0);
		bpi.setCreated_by(CommonUtil.getCurrentUser(request));
		bpi.setCreated_at(date);
		bpi.setLast_edited_at(date);
		bpi.setLast_edited_by(CommonUtil.getCurrentUser(request));
		try {
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,bpi,Constants.INSERT);
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
		catch (PortalException e){
			request.setResp_code(PortalException.getCode(PortalException.PROCESS_FAILED));
			request.setResp_msg(PortalException.getDescription(PortalException.PROCESS_FAILED));
			throw e;

		}
		portalSession.storeObject(Constants.UTR_NUMBER + request.getRequest_id(), bpi_urn);
		portalSession.storeObject(request.getRequest_id()+Constants.PAYMENT_REFERENCE, epif.getPayment_reference());
		log.info("CASHOUT: BPI :"+ bpi_urn+" EPIF :"+ epif_urn);
		return;
	}
	public static boolean validateTokenInformation(
			TokenInformation token_information) {
		if(token_information == null){
			return false;
		}else{
			return true;
		}
	}
	public static void markVerifyAccountRequestProcessed(PortalSession portalSession, AcctConfirmProcessDTO request, String batch_id,String payer_pg_reference) throws PortalException {
		
		PRT prt=PaymentRequestUtil.getBatchPaymentRequest(portalSession,Constants.ACCOUNT_NAME_CONFIRMATION,request.getMerchant_id(), batch_id,request.getRequest_id());
		log.info("Verify Account : Mark Payment Request successfully completed"+prt);
		if(prt != null){
			java.sql.Date date= new java.sql.Date(Calendar.getInstance().getTimeInMillis());
			prt.setUtr_number((String)portalSession.getObject(Constants.UTR_NUMBER+request.getRequest_id()));
			prt.setPayer_pg_reference(payer_pg_reference);
			prt.setResponse_code(request.getResp_code());
			prt.setResponse_msg(request.getResp_msg());
			prt.setLast_edited_by(request.getUser_id());
			prt.setLast_edited_at(date);
			prt.setMod_count(prt.getMod_count()+1);
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.MODIFY);
		}
		log.info("Verify Account : Mark Payment Request successfully completed");
		return;
		
	}
	public static void markVerifyAccountRequestSuccessful(
			PortalSession portalSession, AcctConfirmProcessDTO request, String batch_id,String payer_pg_reference) throws PortalException {
		
		PRT prt = PaymentRequestUtil.getBatchPaymentRequest(portalSession,Constants.ACCOUNT_NAME_CONFIRMATION,request.getMerchant_id(), batch_id,request.getRequest_id());
		log.info("Verify Account : Mark Payment Request successfully completed"+prt);
		if(prt != null){
			java.sql.Date date= new java.sql.Date(Calendar.getInstance().getTimeInMillis());
			prt.setStatus(Constants.SUCCESS_STATE);
			prt.setUtr_number((String)portalSession.getObject(Constants.UTR_NUMBER+request.getRequest_id()));
			prt.setPayer_pg_reference(payer_pg_reference);
			prt.setResponse_code(request.getResp_code());
			prt.setResponse_msg(request.getResp_msg());
			prt.setLast_edited_by(request.getUser_id());
			prt.setLast_edited_at(date);
			prt.setMod_count(prt.getMod_count()+1);
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.MODIFY);
		}
		log.info("Verify Account : Mark Payment Request successfully completed");
		return;
	}

	public static void markVerifyAccountRequestFailed(
			PortalSession portalSession, AcctConfirmProcessDTO request, String batch_id,String payer_pg_reference) throws PortalException {
		log.info("Verify Account : Mark Payment Request Failed");
		PRT prt = PaymentRequestUtil.getBatchPaymentRequest(portalSession,Constants.ACCOUNT_NAME_CONFIRMATION,request.getMerchant_id(), batch_id,request.getRequest_id());
		if(prt != null){
			java.sql.Date date= new java.sql.Date(Calendar.getInstance().getTimeInMillis());
			prt.setStatus(Constants.FAILED_TO_PROCESS);
			prt.setPayer_pg_reference(payer_pg_reference);
			prt.setResponse_code(request.getResp_code());
			prt.setResponse_msg(request.getResp_msg());
			prt.setLast_edited_by(request.getUser_id());
			prt.setLast_edited_at(date);
			prt.setMod_count(prt.getMod_count()+1);
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.MODIFY);
		}
		log.info("Verify Account : Mark Payment Request Failed completed");
		return;
		
	}
	public static void markCashoutPaymentRequestSuccessful(
			PortalSession portalSession, AccountVerifyProcessRecordDTO rec,
			AccountVerifyBatchProcessDTO request, String object) {
		// TODO Auto-generated method stub
		
	}

	public static void createAccountVerifyPaymentRequest(PortalSession portalSession,
			AccountVerifyBatchProcessDTO request, CashoutProcessRecordDTO rec,
			String acctsVerifyMerchId, ComputationVO fees, Character notifyFlg) throws PortalException {
		String deviceId=request.getDevice_id();
		if(CommonUtil.isSet(request.getDevice_id())){
			deviceId =  AATMAConstants.PORTAL_DEVICE_TYPE;
		}
		PRT prt= new PRT();
		prt.setBatch_id(request.getRequest_id());
		prt.setTxn_type(AATMAConstants.DIRECT_FUND);
		prt.setEvent_id(AATMAConstants.CASH_OUT);
		prt.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setSerial_num(rec.getSrl_num());
		prt.setInvoice_date(new java.sql.Date(System.currentTimeMillis()));
		prt.setInvoice_amt(rec.getAmount());
		prt.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		prt.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		prt.setOrig_device_id(deviceId);
		prt.setInstn_id(request.getMerchant_id());
		prt.setUser_id(request.getUser_id());
		prt.setFmt_user_id(request.getFmt_user_id());
		prt.setOriginator_entity(acctsVerifyMerchId);
		prt.setTransfer_amount(rec.getAmount());

		prt.setPayee_address_type(AATMAConstants.BANK_ACCOUNT);
		prt.setPayee_address(rec.getIfsc_code()+Constants.HASH_DELIMITER+rec.getAcct_number());
		prt.setPayee_addnl_info(rec.getTransfer_type()+Constants.HASH_DELIMITER+rec.getAcct_name());
		prt.setPayee_amt(rec.getAmount());

		prt.setPayer_instn_id(acctsVerifyMerchId);
		prt.setPayer_address_type(AATMAConstants.MERCHANT_WALLET);
		prt.setPayer_address(request.getMerchant_id());
		prt.setPayer_tran_amt(rec.getAmount());
		prt.setPayer_fee(rec.getFee_amount());
		prt.setPayer_amt(rec.getTotal_amount());;
		prt.setPayer_crncy(Constants.INDIAN_RUPEE);

		prt.setReference(rec.getRequest_id());
		prt.setNote(rec.getRequest_id());
		prt.setFee(rec.getFee_amount());
		prt.setTax_amt(fees.getTaxAmt());
		prt.setTotal(rec.getTotal_amount());
		prt.setDiscount(BigDecimal.ZERO);
		prt.setCrncy(Constants.INDIAN_RUPEE);

		prt.setNotify_flg(notifyFlg);

		Date date= new Date(System.currentTimeMillis());
		prt.setStatus(rec.getStatus());
		prt.setCreated_by(request.getUser_id());
		prt.setCreated_at(date);
		prt.setLast_edited_by(request.getUser_id());
		prt.setLast_edited_at(date);

		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
		return;
	}
	@SuppressWarnings("unchecked")
	public static void inquireForAccountVerify(PortalSession portalSession, InquireAccountVerifyDTO request) {
			String query_str = " select 	" + 
					"		prt.batch_id as batch_id," + 			//0
					"		prt.reference as reference," + 			//1
					"		prt.instn_id as merchant_id," +			//2
					"		prt.fee as fee," +						//3
					"		prt.payee_address as payee_address," +	//4
					"		prt.state as status," + 				//5
					"		prt.response_code as resp_code," + 		//6
					"		prt.response_msg as resp_msg," + 		//7
					"		invoice_date as request_date," + 		//8
					"		tif.* , "+								//9
					"       prt.payment_reference as payment_reference "+ //10
					"       from prt left outer join tif "+	
					"       on prt.addnl_info = tif.token where prt.event_id =:event_id";
			if(CommonUtil.isSet(request.getMerchant_id())) {
				query_str += " and instn_id =:merchant_id ";
			}
			if(CommonUtil.isSet(request.getBatch_id())) {
				query_str += " and batch_id =:batch_id ";
			}
			if(CommonUtil.isSet(request.getRequest_id())) {
				query_str += " and reference =:reference ";
			}
			if(CommonUtil.isSet(request.getStart_date())) {
				query_str += " and invoice_date >= TO_DATE(:start_date,'YYYY-MM-DD HH24:MI:SS') ";
			}
			if(CommonUtil.isSet(request.getEnd_date())) {
				query_str += " and invoice_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ";
			}
			if(CommonUtil.isSet(request.getStatus())) {
				query_str += " and state =:status ";
			}
			SQLQuery query = (SQLQuery) portalSession.getCoreSession()
											.createSQLQuery(query_str)
											.setResultTransformer(new ResultTransformer() {
												private static final long serialVersionUID = 1L;
												@Override
												public Object transformTuple(Object[] tuple, String[] aliases) {
													AccountVerifyInquireDTO obj = new AccountVerifyInquireDTO();
													
													obj.setBatch_id((String) tuple[0]);
													obj.setRequest_id((String) tuple[1]);
													obj.setMerchant_id((String) tuple[2]);
													obj.setFee((BigDecimal) tuple[3]);
													obj.setResp_code((String) tuple[6]);
													obj.setResp_msg((String) tuple[7]);
													obj.setRequest_date((String) tuple[8]);
													obj.setPayment_reference((String) tuple[10]);
													String acct_info = (String) tuple[4];
													obj.setIfsc_code(acct_info.split(Constants.HASH_DELIMITER)[0]);
													obj.setAcct_number(acct_info.split(Constants.HASH_DELIMITER)[1]);
													obj.setMerchant_name(CommonUtil.getMerchant_Name(obj.getMerchant_id()));
													
													String status = (String) tuple[5];
													obj.setStatus(status);
													if(CommonUtil.isNull(tuple[9]) == false && status.equalsIgnoreCase(Constants.SUCCESS)) {
														obj.setAcct_name(CommonUtil.getaccountName((TokenInformation) tuple[9]));
													}else {
														obj.setAcct_name(Constants.NA);
													}
													return obj;
												}
												@Override
												public List transformList(List collection) {
													return collection;
												}
												
											});
			
			query.addScalar("batch_id",StandardBasicTypes.STRING);
			query.addScalar("reference",StandardBasicTypes.STRING);
			query.addScalar("merchant_id",StandardBasicTypes.STRING);
			query.addScalar("fee",StandardBasicTypes.BIG_DECIMAL);
			query.addScalar("payee_address",StandardBasicTypes.STRING);
			query.addScalar("status",StandardBasicTypes.STRING);
			query.addScalar("resp_code",StandardBasicTypes.STRING);
			query.addScalar("resp_msg",StandardBasicTypes.STRING);
			query.addScalar("request_date",StandardBasicTypes.STRING);
			query.addEntity("tif", TokenInformation.class);
			query.addScalar("payment_reference",StandardBasicTypes.STRING);
			
			query.setParameter("event_id", Constants.ACCOUNT_NAME_CONFIRMATION);
			
			
			if(CommonUtil.isSet(request.getMerchant_id())) {
				query.setParameter("merchant_id", request.getMerchant_id());
			}
			if(CommonUtil.isSet(request.getBatch_id())) {
				query.setParameter("batch_id", request.getBatch_id());
			}
			if(CommonUtil.isSet(request.getRequest_id())) {
				query.setParameter("reference", request.getRequest_id());
			}
			if(CommonUtil.isSet(request.getStart_date())) {
				query.setParameter("start_date", request.getStart_date());
			}
			if(CommonUtil.isSet(request.getEnd_date())) {
				query.setParameter("end_date", request.getEnd_date());
			}
			if(CommonUtil.isSet(request.getStatus())) {
				if(request.getStatus().equals(InquireAccountsVerify.SUCCESSFUL)) {
					query.setParameter("status", "S");
				}
				if(request.getStatus().equals(InquireAccountsVerify.PENDING)) {
					query.setParameter("status", "I");
				}
				if(request.getStatus().equals(InquireAccountsVerify.FAILED)) {
					query.setParameter("status", "F");
				}
			}
			request.setRequests( (ArrayList<AccountVerifyInquireDTO>) query.list());
			return;
	}
}

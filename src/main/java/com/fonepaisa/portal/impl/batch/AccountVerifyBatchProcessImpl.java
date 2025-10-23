package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.AccountVerifyUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ComputationUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.IIT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.TokenInformation;
import com.fonepaisa.portal.db.core.TxnEventMasterTbl;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.AccountVerifyBatchProcessDTO;
import com.fonepaisa.portal.dto.process.AccountVerifyProcessRecordDTO;
import com.fonepaisa.portal.dto.process.AcctConfirmProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;
import com.fonepaisa.portal.vo.ComputationSetupVO;
import com.fonepaisa.portal.vo.ComputationVO;
@Service
public class AccountVerifyBatchProcessImpl extends BaseBatchProcessImpl  implements BatchProcessRequestInterface{

	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(AccountVerifyBatchProcessImpl.class.getName());
	private static final String COMPUTATION_SETUP = "comp_setup";
	private static final String ACCOUNTS_VERIFY_INSTN = "av_instn";
	private static final String WALLET_DTL = "wallet_dtl";
	private static final String MERCHANT_DTL = "merchant_dtl";
	private static final String TXN_EVENT = "ACFM";
	private static final String TRANSFER_TYPE = "I";
	private static final String ACFM_AMT = "ACFM_AMT";
	private static final String ACCT_NAME = "TEST";
	public static final String BATCH_ID = "batch_id";//and event_id =:event_id
	private boolean hashDuplicates(PortalSession portalSession, ArrayList<AccountVerifyProcessRecordDTO> arrayList, String merchant_id){
		log.debug("Batch Account Verify :  Has Duplicate");
		List<String> requestIds = new ArrayList<String>();
		int i=0;
		for (AccountVerifyProcessRecordDTO request : arrayList) {
			String token = CommonUtil.encodeToken(request.getAcct_number())+CommonUtil.encodeToken(request.getIfsc_code());
			request.setToken(token);
			//request.setToken(token);
			if(CommonUtil.isSet(request.getRequest_id())){
				if (requestIds.contains(request.getRequest_id())) {
					return true;
				}
				requestIds.add(request.getRequest_id());
			}
			i++;
			request.setSrl_num(String.format("%5s", (new Integer(i)).toString()).replace(' ', '0'));
		}
		return false;
	}
	@Override
	public String getType() {
		return BatchConstants.ACCOUNTS_VERIFY;
	}

	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		log.debug("Batch Account Verify :  Has Duplicate");
		AccountVerifyBatchProcessDTO request = (AccountVerifyBatchProcessDTO) BatchProcessDTO;
		String str = request.getId()+Constants.HASH_DELIMITER + request.getMerchant_id()+Constants.HASH_DELIMITER+request.getRequest_id()+Constants.HASH_DELIMITER;

		for (AccountVerifyProcessRecordDTO rec : request.getRequests()) {
			if(CommonUtil.isNull(rec.getRequest_id()) == true) {
				rec.setRequest_id("");
			}
			if(CommonUtil.isNull(rec.getAcct_number()) == true) {
				rec.setAcct_name("");
			}
			if(CommonUtil.isNull(rec.getIfsc_code()) == true) {
				rec.setIfsc_code("");
			}
			str += rec.getRequest_id()+Constants.PIPE_DELIM+rec.getAcct_number()+Constants.PIPE_DELIM+rec.getIfsc_code()+Constants.HASH_DELIMITER;
		}
		return str;
	}
	public void validateRequestForExecute(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.debug("Batch Account Verify :  Validate Request For Execute");	
		AccountVerifyBatchProcessDTO request = (AccountVerifyBatchProcessDTO)ioMsg;
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			CommonUtil.validateNonMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);
			if(CommonUtil.isSet(request.getMerchant_id())==false){
				request.setMerchant_id(request.getInstn_id());
			}
		} else {
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
			CommonUtil.validateMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);
			if(CommonUtil.isSet(request.getMerchant_id())){
				if( ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
					throw new PortalException(PortalException.INVALID_MERCHANT_ID);
				}
			}
			if(!request.getId().equals(request.getMerchant_id())){
				if (AuthUtil.doesInstnPermissionExist(portalSession,request.getId(),request.getMerchant_id())){
					throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
				}
			}
		}
		if(request.getMerchant_id() == null || ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}


		String accountVerifyInstnId = PropertyImpl.fetchVerifyAccountMerchant(portalSession);
		if (CommonUtil.isSet(accountVerifyInstnId) == false){
			throw new PortalException(PortalException.NOT_SETUP);
		}

		Merchant_Master_Table memt = MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
		if(memt == null){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}

		wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,accountVerifyInstnId,request.getMerchant_id());
		if(walletDtl==null){
			throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
		}
		String acfm_amt_str = PropertyImpl.getInvoiceAmt(portalSession,ACFM_AMT);
		BigDecimal acfm_amt = new BigDecimal(acfm_amt_str);
		log.debug("Invoice amt has been setup for this service is : "+acfm_amt);
		//Fetch transaction information 
		TxnEventMasterTbl txnEventMasterInfo = TxnEventMasterTbl.getTxnEventInformaion(portalSession, TXN_EVENT);
		log.debug("REACHED THIS PLACE"+txnEventMasterInfo);
		if(txnEventMasterInfo == null){
			log.debug("REACHED THIS PLACE");
			throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
		}
		log.debug("Batch ID recieved : " + request.getRequest_id());
		log.debug( CommonUtil.isSet(request.getRequest_id())==false);
		log.debug(CommonUtil.isSet(request.getSign())==false);
		if (CommonUtil.isSet(request.getRequest_id()) == false){
			if (CommonUtil.isSet(request.getSign())==false){
				request.setRequest_id(CommonUtil.generateId(TypeConstants.BATCH_ID_LENGTH));
			} 
		}
		if (PaymentRequestUtil.doesBatchExist(portalSession, request.getMerchant_id(),request.getRequest_id())){
			throw new PortalException(PortalException.DUPLICATE_BATCH_ID);
		}
		//Setup the charges for the requests
		ComputationSetupVO computationSetupVo = ComputationUtil.fetchComputationDetail(portalSession,txnEventMasterInfo.getPayee_chrg_event_id(),request.getMerchant_id(),null, true);
		portalSession.storeObject(COMPUTATION_SETUP,computationSetupVo);
		portalSession.storeObject(ACCOUNTS_VERIFY_INSTN,accountVerifyInstnId);
		portalSession.storeObject(ACFM_AMT,acfm_amt);
		portalSession.storeObject(MERCHANT_DTL, memt);
		portalSession.storeObject(WALLET_DTL,walletDtl);
		portalSession.storeObject(TXN_EVENT , txnEventMasterInfo);
		portalSession.storeObject(BATCH_ID, request.getRequest_id());
		log.debug("Batch Account Verify :  Validate Request For Execute completed");
		return;
	}
	public void setResultSetFromArrayToMsg(HttpServletRequest request,PortalSession portalSession,BatchProcessDTO ioMsg , JSONArray requestsArray ) throws PortalException {
		log.debug("Batch Account Verify :  Fetch Result Set");	

		AccountVerifyBatchProcessDTO accountVerifyBatchProcessDTO = (AccountVerifyBatchProcessDTO)ioMsg;
		log.debug("fetch result upload request");
		ArrayList<AccountVerifyProcessRecordDTO> requests = (ArrayList<AccountVerifyProcessRecordDTO>) CommonUtil.generateArrayListFromJsonArray(requestsArray, AccountVerifyProcessRecordDTO.class, portalSession);
		accountVerifyBatchProcessDTO.setRequests(requests);
		
		return;
	
	}
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		log.debug("Batch Account Verify : Validate record for add");
		AccountVerifyProcessRecordDTO rec = (AccountVerifyProcessRecordDTO) ioMsg;
		log.debug(rec.getRequest_id());
		AccountVerifyBatchProcessDTO request = (AccountVerifyBatchProcessDTO)portalSession.getMesgData();
		if(rec.getIfsc_code() == null || rec.getIfsc_code().trim().isEmpty() || !rec.getIfsc_code().matches(Constants.IFSC_CODE_FORMAT)){
			throw new PortalException(PortalException.INVALID_IFSC_CODE);
		}
		if(rec.getAcct_number() == null || rec.getAcct_number().trim().isEmpty() || !rec.getAcct_number().matches(Constants.ACCT_NUMBER_FORMAT)){
			throw new PortalException(PortalException.INVALID_ACCOUNT_NUMBER);
		}
		CommonUtil.validateNonMandatoryInput(rec.getRequest_id(), TypeConstants.REQ_ID_LENGTH, PortalException.REQEST_ID_INVALID);
		if ( CommonUtil.isSet(rec.getRequest_id()) == false){
			throw new PortalException(PortalException.REQEST_ID_INVALID);
		} else {
			log.debug(PaymentRequestUtil.doesBatchPaymentRequestExist(portalSession,TXN_EVENT,request.getMerchant_id(),null,rec.getRequest_id()));
			if (PaymentRequestUtil.doesBatchPaymentRequestExist(portalSession,TXN_EVENT,request.getMerchant_id(),null,rec.getRequest_id())){
				throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
			}
		}
		BigDecimal invoice_amt = (BigDecimal)portalSession.getObject(ACFM_AMT);
		ComputationSetupVO computationSetupVo=(ComputationSetupVO) portalSession.getAttributes().get(COMPUTATION_SETUP);
		ComputationVO fees= new ComputationVO();
		fees.setAmount(invoice_amt);
		fees=ComputationUtil.computeAmount(portalSession, computationSetupVo, fees);
		rec.setFee(fees.getCompAmt().add(fees.getTaxAmt()));
		rec.setStatus(Constants.INITIATED);
		log.debug(rec.getRequest_id());
		log.debug("Batch Account Verify :  Validate Record for add completed");
		return;
	}
	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		log.debug("Batch Account Verify :  Process Record");
		AccountVerifyProcessRecordDTO rec=(AccountVerifyProcessRecordDTO) ioMsg;
		log.debug(rec.getRequest_id());
		AccountVerifyBatchProcessDTO request=(AccountVerifyBatchProcessDTO)portalSession.getMesgData();
		String acctPayableInstn = (String) portalSession.getObject(ACCOUNTS_VERIFY_INSTN);
		wallet_account_master walletDtl=(wallet_account_master) portalSession.getObject(WALLET_DTL);
		rec.setAcct_name(ACCT_NAME);
		AcctConfirmProcessDTO indiv_rec = CommonUtil.createIndivAccountConfirmRec(request,rec);
		//Get the token
		String token = rec.getToken();
		//Get the token information
		TokenInformation token_information = TokenInformation.getTokenInformaion(portalSession,token);

		if(AccountVerifyUtil.validateTokenInformation(token_information)){
			rec.setAcct_name(CommonUtil.getaccountName(token_information));
			AccountVerifyUtil.markVerifyAccountRequestSuccessful(portalSession, indiv_rec,request.getRequest_id(),(String) portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE));
			rec.setStatus(Constants.INITIATED);
			this.notifyEntity(portalSession, token_information,request.getInstn_id(),request.getRequest_id(),indiv_rec.getRequest_id());
			return;
		} else {
			AccountVerifyUtil.processRequest(portalSession,indiv_rec,acctPayableInstn,walletDtl.getBank_acct_id(),(BigDecimal)portalSession.getObject(ACFM_AMT),TXN_EVENT,TRANSFER_TYPE,ACCT_NAME);
		}
		log.debug("Request "+request.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL)));
		if (request.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL)) == true) {
			AccountVerifyUtil.markVerifyAccountRequestProcessed(portalSession, indiv_rec,request.getRequest_id(),(String) portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE));
		} else {
			AccountVerifyUtil.markVerifyAccountRequestFailed(portalSession, indiv_rec,request.getRequest_id(),(String)portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE));
			request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
		}
		log.debug("Request "+request);
		return;
	}
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO recMsg) throws PortalException {
		log.debug("Batch Account Verify :  Add Record");
		AccountVerifyProcessRecordDTO rec =(AccountVerifyProcessRecordDTO) recMsg;
		log.debug(rec.getRequest_id());
		AccountVerifyBatchProcessDTO request=(AccountVerifyBatchProcessDTO)portalSession.getMesgData();
		String acctsPayableMerchId=(String)portalSession.getObject(ACCOUNTS_VERIFY_INSTN);
		BigDecimal invoice_amt = (BigDecimal)portalSession.getObject(ACFM_AMT);
		ComputationSetupVO computationSetupVo = (ComputationSetupVO) portalSession.getAttributes().get(COMPUTATION_SETUP);
		ComputationVO fees= new ComputationVO();
		fees.setAmount(invoice_amt);
		fees=ComputationUtil.computeAmount(portalSession, computationSetupVo, fees);
		rec.setFee(fees.getCompAmt().add(fees.getTaxAmt()));
		Character notifyFlg;
		Merchant_Master_Table memt=(Merchant_Master_Table) portalSession.getObject(MERCHANT_DTL);
		if (CommonUtil.isSet(memt.getNotify_flg()) == false || memt.getNotify_flg().equalsIgnoreCase(Constants.NO)){
			notifyFlg = Constants.N;
		} else {
			notifyFlg = Constants.Y;
		}
		log.debug("Batch Account Verify :  create paymentRequest: "+ rec.getRequest_id());
		String token = rec.getToken();
		AcctConfirmProcessDTO indiv_rec = CommonUtil.createIndivAccountConfirmRec(request,rec);
		if(CommonUtil.isSet(rec.getAcct_name())) {
			PaymentRequestUtil.createAcctNameGetPaymentRequest(portalSession, indiv_rec, acctsPayableMerchId, fees, notifyFlg,invoice_amt,TRANSFER_TYPE,rec.getSrl_num(),TXN_EVENT,token,rec.getAcct_name());
		}else {
			PaymentRequestUtil.createAcctNameGetPaymentRequest(portalSession, indiv_rec, acctsPayableMerchId, fees, notifyFlg,invoice_amt,TRANSFER_TYPE,rec.getSrl_num(),TXN_EVENT,token,ACCT_NAME);
		}

		rec.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		rec.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		log.debug(rec.getRequest_id());
		log.debug("Batch Account Verify :  Add Record");
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		AccountVerifyBatchProcessDTO accountVerifyBatchProcessDTO = (AccountVerifyBatchProcessDTO)ioMsg;
		
		if(this.hashDuplicates(portalSession,accountVerifyBatchProcessDTO.getRequests(),accountVerifyBatchProcessDTO.getMerchant_id())){
			throw new PortalException(PortalException.DUPLICATE_REQUEST_ID_EXISTS);
		}
		if (accountVerifyBatchProcessDTO.getRequests() == null || accountVerifyBatchProcessDTO.getRequests().size()==0){
			throw new PortalException(PortalException.NO_RECORDS_PROCESSED);
		}
		if (accountVerifyBatchProcessDTO.getRequests().size() > Constants.MAX_PAYMENT_REQUESTS){
			throw new PortalException(PortalException.MAX_PAYMENT_REQUEST_EXCEEDED);
		}

	}

	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.debug("Batch Account Verify :  Pre Process Request");
		AccountVerifyBatchProcessDTO request = (AccountVerifyBatchProcessDTO) batchIOMsg;
		BigDecimal totalDebitAmt=CommonUtil.initAmount();
		boolean is_debit_not_required = true;
		for(AccountVerifyProcessRecordDTO rec : request.getRequests()){
			log.debug("Response Code:"+rec.getResp_code()+" Compared with:"+PortalException.getCode(PortalException.SUCCESSFUL));
			log.debug(CommonUtil.createJsonStrFromObj(rec));
			if (rec.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL))){
				totalDebitAmt=totalDebitAmt.add(rec.getFee());
				is_debit_not_required = false;
			}
			log.debug("Debit wallet by "+totalDebitAmt.doubleValue());
		}
		if(is_debit_not_required) {
			return;
		}
		/*Debit wallet*/
		Date date = new Date();
		ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
		procAcct.setTxn_type(Constants.DR_IND);
		procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
		procAcct.setInstn_id((String) portalSession.getObject(ACCOUNTS_VERIFY_INSTN));
		procAcct.setAcct_fmt_id(request.getMerchant_id());
		procAcct.setTran_amt(totalDebitAmt.doubleValue());
		procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_CASHOUT.charAt(0));
		DateFormat dateFormat = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		procAcct.setTran_date(dateFormat.format(date));
		procAcct.setRemarks(Constants.CASHOUT_BATCH_MSG+request.getRequest_id());
		procAcct.setEvent_id(AATMAConstants.CASH_OUT);
		procAcct.setPayment_reference(request.getRequest_id());
		procAcct = aatmaUtil.processAcctTrxn(portalSession, procAcct);
		portalSession.storeObject(AATMAConstants.PAYER_PG_REFERENCE, procAcct.getTran_id()+Constants.BACKSLASH+procAcct.getPart_tran_id());
		log.debug("Batch Account Verify :  Pre Process Record"+portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE));
		if(procAcct.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
			for(AccountVerifyProcessRecordDTO rec : request.getRequests()){
				if (rec.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL))){
					rec.setResp_code(procAcct.getResponse_code());
					rec.setResp_msg(procAcct.getResponse_display_message());
					AcctConfirmProcessDTO indiv_rec = CommonUtil.createIndivAccountConfirmRec(request,rec);
					AccountVerifyUtil.markVerifyAccountRequestFailed(portalSession, indiv_rec,rec.getSrl_num(),(String)portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE));
				}
			}
			throw new PortalException(PortalException.UNABLE_TO_DEBIT_WALLET);
		}
		log.debug("Batch Account Verify :  Post Process Record");
		return;
	}
	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.debug("Batch Account Verify :  Post Process Request");
		AccountVerifyBatchProcessDTO request = (AccountVerifyBatchProcessDTO) batchIOMsg;
		String urnList = "";
		boolean comma_required=false;
		for(AccountVerifyProcessRecordDTO rec : request.getRequests()){
			log.debug("ANALYSE"+CommonUtil.createJsonStrFromObj(rec));
			if (rec.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL))){	
				String utr_number = ((String)portalSession.getObject(Constants.UTR_NUMBER + rec.getRequest_id()));
				log.debug("UTR NUMBER"+utr_number);
				if(CommonUtil.isSet(utr_number) == false ) {
					continue;
				}
				if( urnList.length() + utr_number.length() > Constants.MAX_INCLUSION_LIST_LENGTH-1){
					aatmaUtil.generateHost(portalSession, urnList);
					urnList = "";
					comma_required = false;
				}
				if(comma_required){
					urnList += ","+utr_number;
				}else{
					urnList += utr_number;
					comma_required = true;
				}
			}
		}
		if(urnList.length()>0){
			aatmaUtil.generateHost(portalSession, urnList);
		}
		log.debug("Batch Account Verify :  Post Process Request ");

	}
	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {

		log.debug("Batch Account Verify :  Post Add Request ");

		return;

	}
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public void validateRequestForProcess(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public void validateRecordForProcess(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}



	public String getUploadEventId(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		return null;
	}


	@Override
	public void preModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}
	@SuppressWarnings("unchecked")
	private void notifyEntity(PortalSession portalSession, TokenInformation token_information, String merchant_id,String batch_id,
			String request_id) {
		JSONObject json 	= new JSONObject();
		try {
			PRT prt_rec = PaymentRequestUtil.getBatchPaymentRequest(portalSession,Constants.ACCOUNT_NAME_CONFIRMATION,merchant_id, batch_id,request_id);
			if(CommonUtil.isNull(prt_rec) == false) {
				String account_holder_name = CommonUtil.getaccountName(token_information);
				json.put("instn_id", merchant_id);
				json.put("ifsc_code", token_information.getAdditional_dtl_1().split(Constants.HASH_DELIMITER)[0]);
				json.put("acct_number", token_information.getAdditional_dtl_1().split(Constants.HASH_DELIMITER)[1]);
				json.put("batch_id", prt_rec.getBatch_id());
				json.put("request_id", prt_rec.getReference());
				json.put("status", prt_rec.getStatus().toString());
				json.put("resp_code", prt_rec.getResponse_code());
				json.put("resp_msg", prt_rec.getResponse_msg());
				if(CommonUtil.isSet(account_holder_name)) {
					json.put("acct_name", account_holder_name);
				}else {
					json.put("acct_name", Constants.NA);
				}

				log.debug("json to be sent to notifier server "+json.toJSONString());

				JSONArray notifCoordinates = new JSONArray();
				NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
				coordinate1.setType("U");
				coordinate1.setId_1(prt_rec.getInstn_id());
				notifCoordinates.add(coordinate1.toObj());
				IIT iit	 = MerchantUtil.fetchIIT(prt_rec.getInstn_id(),prt_rec.getInstn_id()+Constants.ACFM_TRAN_STATUS_WEBHOOK,portalSession);
				if(iit!=null){
					NotifierCoordinateDTO coordinate2 = new NotifierCoordinateDTO();
					coordinate2.setType("A");
					coordinate2.setId_1(iit.getInstn_id());
					coordinate2.setId_2(iit.getInterface_prog_id());
					notifCoordinates.add(coordinate2.toObj());
				}
				log.debug("coordinated to notifier server "+notifCoordinates.toJSONString());
				Boolean status = false ;
				status = CommonUtil.sendToNotificationServer(json,notifCoordinates, Constants.ACFM_TRAN_SUCCESS_NOTIF, prt_rec.getInstn_id());
				if(status){
					log.debug("before update "+prt_rec.toString());
					prt_rec.setNotify_flg(Constants.PRT_NOTIFY_DONE_FLAG.charAt(0));
					prt_rec.setMod_count(prt_rec.getMod_count()+1);
					prt_rec.setLast_edited_at(DBUtil.getSystemDate(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY));
					prt_rec.setLast_edited_by(TXN_EVENT+Constants.WEBHOOK_NOTIF_CRON);
					log.debug("to be updated to "+prt_rec.toString());
					DBUtil.insertOrUpdateRecord(portalSession,
							FrameWorkConstants.CORE_SESSION_FACTORY, prt_rec, Constants.MODIFY);
				} else {
					log.debug("failed to send to notifier service or dint sent to notifier service");
				}
			}
		} catch (PortalException e) {
			e.printStackTrace();
		}
	}
	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(AccountVerifyBatchProcessDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(AccountVerifyProcessRecordDTO.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_COMPLETE);
		return batchProcessMetaVo;
	}
	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((AccountVerifyBatchProcessDTO)batchIOMsg).getRequests();
	}
	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((AccountVerifyBatchProcessDTO)batchIOMsg).getMerchant_id();
	}
}

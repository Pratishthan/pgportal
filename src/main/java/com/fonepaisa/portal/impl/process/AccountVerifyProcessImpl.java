/**
 * 
 */
package com.fonepaisa.portal.impl.process;

import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.AccountInquireUtil;
import com.fonepaisa.portal.common.AccountVerifyUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ComputationUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.TokenInformation;
import com.fonepaisa.portal.db.core.TxnEventMasterTbl;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.AcctConfirmProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ComputationSetupVO;
import com.fonepaisa.portal.vo.ComputationVO;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class AccountVerifyProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static final String ACCOUNT_VERIFY_INSTN = Constants.FP_ACCOUNTS_VERIFY_ID_KEY;
	private static final String MERCHANT_DTL = "merchant_dtl";
	private static final String WALLET_DTL = "waller_dtl";
	private static final String TXN_EVENT = "ACFM";
	private static final String TRANSFER_TYPE = "I";//IMPS
	private static final String ACFM_AMT = "ACFM_AMT";
	private static final String SRL_NUM = "000";
	private static final String TOKEN = "TOKEN";
	private static final String ACCT_NAME = "TEST";
	static Logger log = Logger.getLogger(AccountVerifyProcessImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.BANK_ACCOUNT_VERIFY;
	}
	public String getHash(PortalSession portalSession,
			ProcessDTO processDto) throws PortalException {
		AcctConfirmProcessDTO request =  (AcctConfirmProcessDTO) processDto;
		return 	 request.getId()+Constants.HASH_DELIMITER
				+request.getInstn_id()+Constants.HASH_DELIMITER
				+request.getRequest_id()+Constants.HASH_DELIMITER
				+request.getAcct_number()+Constants.HASH_DELIMITER
				+request.getIfsc_code()+Constants.HASH_DELIMITER;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		log.debug("Bank Account Verify : Validataion started");
		AcctConfirmProcessDTO request =  (AcctConfirmProcessDTO) ioMsg;
		if(CommonUtil.isSet(request.getMerchant_id()) == false){
			request.setMerchant_id(request.getInstn_id());
		}
		if(CommonUtil.isSet(request.getMsg_type()) == false){
			request.setMsg_type(Constants.ORIGINATOR);
		}
		request.setAcct_name("");
		request.setFee(new BigDecimal(0.0));
		
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			if(CommonUtil.isSet(request.getUser_id())){
				CommonUtil.validateNonMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			}else{
				CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
				request.setUser_id(new UserUtil().getUserId(portalSession, request.getInstn_id(),request.getFmt_user_id()));
			}
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			if(CommonUtil.isSet(request.getRequest_id()) == false){
				request.setRequest_id(CommonUtil.getAccountToken());
			}
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
			if(request.getId().equals(request.getMerchant_id()) == false){
				if (AuthUtil.doesInstnPermissionExist(portalSession,request.getInstn_id(),request.getMerchant_id())){
					throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
				}
			}
		}
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);
		CommonUtil.validateMandatoryMsgType(request.getMsg_type(),TypeConstants.MESSAGE_TYPE_LENGTH,PortalException.INVALID_MSG_TYPE);
		CommonUtil.validateBankAcctNumber(request.getAcct_number());
		CommonUtil.validateMandatoryBankIfsc(portalSession, request.getIfsc_code(), PortalException.IFSC_CODE_INVALID);
		
		//Fetch account name institution for this product
		String NameConfirmInstn = PropertyImpl.fetchVerifyAccountMerchant(portalSession);
		if (CommonUtil.isSet(NameConfirmInstn) == false){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		portalSession.storeObject(ACCOUNT_VERIFY_INSTN,NameConfirmInstn);
				
		//Fetch wallet information for the merchant
		wallet_account_master walletDtl = WalletUtil.fetchWallet(portalSession,NameConfirmInstn,request.getMerchant_id());
		if(walletDtl == null){
			throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
		}
		portalSession.storeObject(WALLET_DTL , walletDtl);
		log.debug("Bank Account Verify : Validataion completed");
	}
	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		log.debug("Bank Account Verify : Process started");
		//process the replay flag process
		log.debug("Bank Account Verify : pocessReplayFlag");
		if(this.pocessReplayFlag(portalSession,ioMsg)){
			return;
		}
		log.debug("Bank Account Verify : populateInfo");
		this.populateInfo(portalSession,ioMsg);
		
		//add the request in payment request table
		log.debug("Bank Account Verify : addRecord");
		this.addRecord(portalSession, ioMsg);
		
		// Debit wallet of the merchant
		log.debug("Bank Account Verify : preProcessRequest");
		this.preProcessRequest(portalSession, ioMsg);
		
		//core functionality
		log.debug("Bank Account Verify : processRequest");
		if(this.processRequest(portalSession, ioMsg)){
			return;
		}
		log.debug("Bank Account Verify : Process completed");
		return;
	}
	private boolean pocessReplayFlag(PortalSession portalSession,
			ProcessDTO ioMsg) throws PortalException, NoSuchAlgorithmException {
		log.debug("Bank Account Verify : pocessReplayFlag ");
		AcctConfirmProcessDTO request =  (AcctConfirmProcessDTO) ioMsg;
		if(request.getMsg_type().equalsIgnoreCase(Constants.ORIGINATOR)){
			log.debug("Bank Account Verify : pocessReplayFlag ");
			PRT prt = PaymentRequestUtil.getPaymentRequest(portalSession,request.getMerchant_id(),request.getRequest_id(), TXN_EVENT,SRL_NUM);
			if (prt != null){
				throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
			}
			return false;
		}else if(request.getMsg_type().equalsIgnoreCase(Constants.REPEAT)){
			PRT prt = PaymentRequestUtil.getPaymentRequest(portalSession,request.getMerchant_id(),request.getRequest_id(), TXN_EVENT,SRL_NUM);
			log.debug("Payment request table"+prt);
			if(prt != null ){
				TokenInformation token_information = TokenInformation.getTokenInformaion(portalSession,prt.getAddnl_info());
				log.debug("---------------------------");
				log.debug(prt.getPayee_address());
				log.debug(prt.getPayee_address().equals(request.getIfsc_code()+Constants.HASH_DELIMITER+request.getAcct_number()));
				log.debug("---------------------------");
				if((CommonUtil.isSet(request.getIfsc_code()+request.getAcct_number())) && prt.getPayee_address().equals(request.getIfsc_code()+Constants.HASH_DELIMITER+request.getAcct_number()) == false) {
					request.setResp_code(PortalException.getCode(PortalException.INVALID_ACCOUNT_INFO));
					request.setResp_msg(PortalException.getDescription(PortalException.INVALID_ACCOUNT_INFO));
				}else if(token_information != null){
					request.setAcct_name(CommonUtil.getaccountName(token_information));
					request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
					request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
				}else if(prt.getStatus().equals((Character)Constants.INITIATED)) {
					request.setAcct_name("");
					request.setResp_code(PortalException.getCode(PortalException.REQUEST_PENDING));
					request.setResp_msg(PortalException.getDescription(PortalException.REQUEST_PENDING));
				}else if(prt.getStatus().equals((Character)Constants.FAILED_TO_PROCESS)) {
					request.setAcct_name(Constants.NA);
					request.setResp_code(PortalException.getCode(PortalException.REQUEST_FAILED));
					request.setResp_msg(PortalException.getDescription(PortalException.REQUEST_FAILED));
				}else{
					request.setResp_code(PortalException.getCode(PortalException.NOT_SETUP));
					request.setResp_msg(PortalException.getDescription(PortalException.NOT_SETUP));
				}
				return true;
			}
		}else{
			request.setResp_code(PortalException.getCode(PortalException.INVALID_MSG_TYPE));
			request.setResp_msg(PortalException.getDescription(PortalException.INVALID_MSG_TYPE));
			return true;
		}
		return false;
	}
	private void populateInfo(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException, NoSuchAlgorithmException {
		AcctConfirmProcessDTO request =  (AcctConfirmProcessDTO) ioMsg;
		String invoice_amt_str = PropertyImpl.getInvoiceAmt(portalSession,ACFM_AMT);
		BigDecimal invoice_amt = new BigDecimal(invoice_amt_str);
		log.debug("Invoice amt has been setup for this service is : "+invoice_amt);
		portalSession.storeObject(ACFM_AMT,invoice_amt);
		
		//Fetch merchant information
		Merchant_Master_Table memt = MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
		if(memt == null){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		portalSession.storeObject(MERCHANT_DTL, memt);
		
		//Fetch transaction information 
		TxnEventMasterTbl txnEventMasterInfo = TxnEventMasterTbl.getTxnEventInformaion(portalSession, TXN_EVENT);
		
		log.debug("REACHED THIS PLACE"+txnEventMasterInfo);
		if(txnEventMasterInfo == null){
			log.debug("REACHED THIS PLACE");
			throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
		}
		
		String token = CommonUtil.encodeToken(request.getAcct_number())+CommonUtil.encodeToken(request.getIfsc_code());
		
		portalSession.storeObject(TOKEN,token);
		portalSession.storeObject(TXN_EVENT , txnEventMasterInfo);
		
	}
	public void addRecord(PortalSession portalSession,
			ProcessDTO ioMsg) throws PortalException, NoSuchAlgorithmException {
		log.debug("Get account name : Add Record");
		AcctConfirmProcessDTO request =  (AcctConfirmProcessDTO) ioMsg;
		String acctNameInstn = (String) portalSession.getObject(ACCOUNT_VERIFY_INSTN);
		String token = (String) portalSession.getObject(TOKEN);
		BigDecimal invoice_amt = (BigDecimal)portalSession.getObject(ACFM_AMT);
		TxnEventMasterTbl txnEventMasterInfo = (TxnEventMasterTbl) portalSession.getObject(TXN_EVENT);
		//Get payee charge event id 
		ComputationSetupVO computationSetupVo = ComputationUtil.fetchComputationDetail(portalSession,txnEventMasterInfo.getPayee_chrg_event_id(),request.getMerchant_id(),null, true);
		
		ComputationVO fees= new ComputationVO();
		fees.setAmount(invoice_amt);
		fees=ComputationUtil.computeAmount(portalSession, computationSetupVo, fees);
		request.setFee(fees.getCompAmt().add(fees.getTaxAmt()));
		Character notifyFlg;
		Merchant_Master_Table memt=(Merchant_Master_Table) portalSession.getObject(MERCHANT_DTL);
		if(CommonUtil.isSet(memt.getNotify_flg()) == false || memt.getNotify_flg().equalsIgnoreCase(Constants.NO)){
			notifyFlg=Constants.N;
		}else{
			notifyFlg=Constants.Y;
		}
		log.debug("Get account name : create paymentRequest: "+ request.getRequest_id());
		if(CommonUtil.isSet(request.getAcct_name())) {
			PaymentRequestUtil.createAcctNameGetPaymentRequest(portalSession, request, acctNameInstn, fees, notifyFlg,invoice_amt,TRANSFER_TYPE,SRL_NUM,TXN_EVENT,token,request.getAcct_name());
		} else {
			PaymentRequestUtil.createAcctNameGetPaymentRequest(portalSession, request, acctNameInstn, fees, notifyFlg,invoice_amt,TRANSFER_TYPE,SRL_NUM,TXN_EVENT,token,ACCT_NAME);
		}
		log.debug("Get account name :  Add Record");
		return;
	}
	public void preProcessRequest(PortalSession portalSession,
			ProcessDTO ioMsg) throws PortalException {
		log.debug("Get account name : Pre Process Request");
		AcctConfirmProcessDTO request =  (AcctConfirmProcessDTO) ioMsg;
		String nameCnfmInstn = (String) portalSession.getObject(ACCOUNT_VERIFY_INSTN);
		BigDecimal totalDebitAmt=CommonUtil.initAmount();
		totalDebitAmt=totalDebitAmt.add(request.getFee());
		/*Debit wallet*/
		Date date = new Date();
		ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
		procAcct.setTxn_type(Constants.DR_IND);
		procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
		procAcct.setInstn_id(nameCnfmInstn);
		procAcct.setAcct_fmt_id(request.getMerchant_id());
		procAcct.setTran_amt(totalDebitAmt.doubleValue());
		procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_ACFM.charAt(0));
		DateFormat dateFormat = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		procAcct.setTran_date(dateFormat.format(date));
		procAcct.setRemarks(Constants.ACFM_REQUST_MSG+request.getRequest_id());
		procAcct.setEvent_id(AATMAConstants.ACFM);
		procAcct.setPayment_reference(request.getRequest_id());
		procAcct = aatmaUtil.processAcctTrxn(portalSession, procAcct);
		portalSession.storeObject(AATMAConstants.PAYER_PG_REFERENCE, procAcct.getTran_id()+Constants.BACKSLASH+procAcct.getPart_tran_id());
		if(procAcct.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
			AccountVerifyUtil.markVerifyAccountRequestFailed(portalSession, request,request.getRequest_id(),(String)portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE));
			throw new PortalException(PortalException.UNABLE_TO_DEBIT_WALLET);
		}
		log.debug("Get account name : Pre Process Record");
		return;
	}
	public boolean processRequest(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		AcctConfirmProcessDTO request =  (AcctConfirmProcessDTO) ioMsg;
		wallet_account_master walletDtl = (wallet_account_master) portalSession.getObject(WALLET_DTL);
		String acctNameInstn = (String) portalSession.getObject(ACCOUNT_VERIFY_INSTN);
		BigDecimal invoice_amt = (BigDecimal)portalSession.getObject(ACFM_AMT);
		//Generate the token
		String token = (String) portalSession.getObject(TOKEN);
		//Get the token information
		TokenInformation token_information = TokenInformation.getTokenInformaion(portalSession,token);

		if(AccountVerifyUtil.validateTokenInformation(token_information)){
			request.setAcct_name(CommonUtil.getaccountName(token_information));
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			AccountVerifyUtil.markVerifyAccountRequestSuccessful(portalSession, request,request.getRequest_id(),(String) portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE));
			log.debug("REACHED THIS PLACE");
			return true;
		} else {
			AccountVerifyUtil.processRequest(portalSession,request,acctNameInstn,walletDtl.getBank_acct_id(),invoice_amt,TXN_EVENT,TRANSFER_TYPE,ACCT_NAME);
		}
		log.debug("Request "+request);
		log.debug("Request "+request.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL)));
		if (request.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL)) == true){
			AccountVerifyUtil.markVerifyAccountRequestProcessed(portalSession, request,request.getRequest_id(),(String) portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE));
			return false;
		}else{
			AccountVerifyUtil.markVerifyAccountRequestFailed(portalSession, request,request.getRequest_id(),(String)portalSession.getObject(AATMAConstants.PAYER_PG_REFERENCE));
			request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
			return true;
		}
	}
	public void postProcess(PortalSession portalSession,
			ProcessDTO ioMsg) throws PortalException {
		log.debug("Get account name : Post Process Request Started");
		AcctConfirmProcessDTO request =  (AcctConfirmProcessDTO) ioMsg;
		String utr_number = (String) portalSession.getObject(Constants.UTR_NUMBER + request.getRequest_id());
		if(CommonUtil.isSet(utr_number)==false){
			return;
		}
		aatmaUtil.generateHost(portalSession, utr_number);
		log.debug("Get account name : Post Process Request Completed");
		request.setResp_code(PortalException.getCode(PortalException.REQUEST_PENDING));
		request.setResp_msg(PortalException.getDescription(PortalException.REQUEST_PENDING));
		/*
		long start_time = System.currentTimeMillis();
		Long max_wait_time = PropertyImpl.getMaxWaitTimeForACFM(portalSession) + start_time;
		String bpi_status = null;
		while(max_wait_time >= start_time){
			try {
				Thread.sleep(2000);
				bpi_status = AccountInquireUtil.getBankPayoutStatus(portalSession,utr_number);
				log.debug("Get account name : Post Process Request"+bpi_status);
				if(CommonUtil.isSet(bpi_status) && bpi_status.equalsIgnoreCase("S")){
					break;
				}
				if(CommonUtil.isSet(bpi_status) && bpi_status.equalsIgnoreCase("F")){
					request.setResp_code(PortalException.getCode(PortalException.REQUEST_PENDING));
					request.setResp_msg(PortalException.getDescription(PortalException.REQUEST_PENDING));
					return;
				}
				start_time = System.currentTimeMillis();
			} catch (InterruptedException e) {
				log.debug(e.getMessage());
			}
		}
		if(max_wait_time >= start_time){
			request.setResp_code(PortalException.getCode(PortalException.REQUEST_PENDING));
			request.setResp_msg(PortalException.getDescription(PortalException.REQUEST_PENDING));
			return;
		}
		String token = null;
		try {
			token = CommonUtil.encodeToken(request.getAcct_number())+CommonUtil.encodeToken(request.getIfsc_code());
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		}
		log.debug("TOKEN"+token);
		TokenInformation token_information = TokenInformation.getTokenInformaion(portalSession,token);
		log.debug("TOKEN INFORMATION"+token_information);
		if(token_information != null){
			request.setAcct_name(CommonUtil.getaccountName(token_information));
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}else{
			request.setResp_code(PortalException.getCode(PortalException.REQUEST_PENDING));
			request.setResp_msg(PortalException.getDescription(PortalException.REQUEST_PENDING));
		}
		*/
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("acct_number");
		entityKeys.add("ifsc_code");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(AcctConfirmProcessDTO.class);
		return processMetaVO;
	}
}

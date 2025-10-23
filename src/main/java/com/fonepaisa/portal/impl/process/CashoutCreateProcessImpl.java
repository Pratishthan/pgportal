package com.fonepaisa.portal.impl.process;


import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ComputationUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutCreateProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.handler.BatchCommonUtil;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ComputationSetupVO;
import com.fonepaisa.portal.vo.ComputationVO;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class CashoutCreateProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;

	static Logger log = Logger.getLogger(CashoutCreateProcessImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.ACCOUNT_CASHOUT_CREATE;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		CashoutCreateProcessDTO request =  (CashoutCreateProcessDTO) ioMsg;
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);

			if(CommonUtil.isSet(request.getMerchant_id())==false){
				request.setMerchant_id(request.getInstn_id());
			}
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);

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
		if (request.getRequest() == null ){
			throw new PortalException(PortalException.NO_RECORDS_PROCESSED);
		}

		String acctPayableInstn = PropertyImpl.fetchAccountsPayableMerchant(portalSession);
		if (CommonUtil.isSet(acctPayableInstn) == false){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		
		Merchant_Master_Table memt=MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
		if(memt == null){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		
		wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,acctPayableInstn,request.getMerchant_id());
		if(walletDtl==null){
			throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
		}
		log.info("CASHOUT: Validate Request For add completed");
		if(CommonUtil.isSet(request.getRequest().getIfsc_code())) {
			request.getRequest().setIfsc_code(request.getRequest().getIfsc_code().toUpperCase());
			CommonUtil.validateMandatoryBankIfsc(portalSession, request.getRequest().getIfsc_code(), 
					PortalException.IFSC_CODE_INVALID);
		}else {
			throw new PortalException(PortalException.IFSC_CODE_INVALID);
		}
		if(CommonUtil.isSet(request.getRequest().getTransfer_type())){
			if(!request.getRequest().getTransfer_type().matches(Constants.NEFT+Constants.PIPE_DELIM+Constants.IMPS+Constants.PIPE_DELIM+Constants.RTGS+Constants.PIPE_DELIM)){
				throw new PortalException(PortalException.INVALID_TRANSFER_TYPE);
			}
		}else{
			request.getRequest().setTransfer_type(AATMAConstants.TRANSFER_TYPE_IMPS.toString());
		}
		if(!CommonUtil.isSet(request.getRequest().getAcct_number()) || !request.getRequest().getAcct_number().matches(Constants.ACCT_NUMBER_FORMAT)){
			throw new PortalException(PortalException.INVALID_ACCOUNT_NUMBER);
		}
		if(!CommonUtil.isSet(request.getRequest().getAcct_name())|| 
				CommonUtil.regexValidation(request.getRequest().getAcct_name(),Constants.INVALID_ACC_NAME) ||
				request.getRequest().getAcct_name().length()>TypeConstants.ACCOUNT_NAME_LENGTH){
			throw new PortalException(PortalException.INVALID_ACCOUNT_NAME);
		}
		if(CommonUtil.isSet(request.getRequest().getMobile_no())) {
			if(!CommonUtil.validateMobile(request.getRequest().getMobile_no())) {
				throw new PortalException(PortalException.INVALID_MOBILE_NUMBER);
			}
		}
		if(CommonUtil.isSet(request.getRequest().getEmail())) {
			if(!CommonUtil.validateEmail(request.getRequest().getEmail(), TypeConstants.EMAIL_LENGTH)) {
				throw new PortalException(PortalException.INVALID_EMAIL);
			}
		}

		if(request.getRequest().getAmount()==null){
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		if(request.getRequest().getAmount().floatValue() < 0.0f){
			throw new PortalException(PortalException.NEGATIVE_AMMOUNT);
		}
		if(CommonUtil.getNumberOfDecimalPlaces(request.getRequest().getAmount()) > 2){
			throw new PortalException(PortalException.ALLOWED_TWO_DECIMAL);
		}
		if(request.getRequest().getAmount().longValue() > 9999999999999999l){
			throw new PortalException(PortalException.MAX_AMT);
		}
		CommonUtil.validateNonMandatoryInput(request.getRequest().getRequest_id(), TypeConstants.REQ_ID_LENGTH, PortalException.REQEST_ID_INVALID);
		if(!CommonUtil.isSet(request.getRequest().getRequest_id())) {
			request.getRequest().setRequest_id(CommonUtil.generateId(16));
		}
		if (PaymentRequestUtil.doesBatchExistOnEventId(portalSession,request.getMerchant_id(),
				request.getRequest().getRequest_id(),AATMAConstants.CASH_OUT)){
				throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
		}
	
		return;
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		
		
		CashoutCreateProcessDTO request =  (CashoutCreateProcessDTO) ioMsg;
		Merchant_Master_Table memt=MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
		if(memt == null){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		Character notifyFlg;
		if(CommonUtil.isSet(memt.getNotify_flg()) == false || memt.getNotify_flg().equalsIgnoreCase(Constants.YES)){
			notifyFlg=Constants.Y;
		}else{
			notifyFlg=Constants.N;
		}

		if (PaymentRequestUtil.doesBatchExistOnEventId(portalSession,request.getMerchant_id(),
				request.getRequest().getRequest_id(),AATMAConstants.CASH_OUT)){
			BatchCommonUtil.setErrorDetailsForBatchRecords(request.getRequest(), PortalException.DUPLICATE_REQUEST_ID);
			request.getRequest().set_status_flg(AATMAConstants.FAILED);
			throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
		}
		ComputationSetupVO computationSetup=ComputationUtil.fetchComputationDetail(portalSession,AATMAConstants.CASHOUT,request.getMerchant_id(),null, true);
		
		ComputationVO fees= new ComputationVO();
		fees.setSofDmn1(request.getRequest().getTransfer_type());
		fees.setAmount(request.getRequest().getAmount());
		fees=ComputationUtil.computeAmount(portalSession, computationSetup, fees);
		request.getRequest().setFee_amount(fees.getCompAmt().add(fees.getTaxAmt()));
		request.getRequest().setTotal_amount(fees.getTotalAmt().add(request.getRequest().getAmount()));
		request.getRequest().setStatus(AATMAConstants.INITIATED);
		request.setBatch_id(CommonUtil.generateId(16));
		request.getRequest().setSrl_num(CommonUtil.getPaymentRequestSrlNum(0));
		String acctPayableInstn = PropertyImpl.fetchAccountsPayableMerchant(portalSession);
		log.info("CASHOUT: create paymentRequest: "+ CommonUtil.createJsonStrFromObj(request.getRequest()));
		PaymentRequestUtil.createCashoutPaymentRequest(portalSession, request, request.getRequest(), 
				acctPayableInstn, fees,notifyFlg);
		request.setOtp_req_reqd(Constants.YES);
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("request_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(CashoutCreateProcessDTO.class);
		return processMetaVO;
	}
	
}

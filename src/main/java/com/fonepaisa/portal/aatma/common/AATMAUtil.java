package com.fonepaisa.portal.aatma.common;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dto.GenerateHostfileDTO;
import com.fonepaisa.fpportal.dto.PaymentRefundDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.ActivateUserVO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.aatma.vo.BatchProcessPaymentsVO;
import com.fonepaisa.portal.aatma.vo.BulkWalletCreditVO;
import com.fonepaisa.portal.aatma.vo.GetTranInqVO;
import com.fonepaisa.portal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.portal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.portal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.portal.aatma.vo.ResetUserPasswordVO;
import com.fonepaisa.portal.aatma.vo.TranInfoVO;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TokenUtil;
import com.fonepaisa.portal.db.core.EPT;
import com.fonepaisa.portal.dto.AddWalDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.process.AdviceCreditWalletDTO;
import com.fonepaisa.portal.dto.process.AdviceDebitWalletDTO;
import com.fonepaisa.portal.dto.process.CapturePayData;
import com.fonepaisa.portal.dto.process.CollectPayData;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.dto.process.EditUserForMerch;
import com.fonepaisa.portal.dto.process.HoldTransactionDTO;
import com.fonepaisa.portal.dto.process.ProcessAcctHoldDTO;
import com.fonepaisa.portal.dto.process.ProcessOtpDTO;
import com.fonepaisa.portal.dto.process.ReplayPaymentDTO;
import com.fonepaisa.portal.dto.process.TransResponseData;
import com.fonepaisa.portal.exception.PortalException;
@Service
public class AATMAUtil {
	@Autowired
	AATMARequestImpl aatmaRequestImpl;
	@Autowired
	PropertyUtil propertyUtil;
	private static Logger log = Logger.getLogger(AATMAUtil.class.getName());
	private boolean processAcctRequired(String payment_type) {
		if(payment_type.equalsIgnoreCase(Constants.CREDIT_CARD)){
			return true;
		}
		if(payment_type.equalsIgnoreCase(Constants.DEBIT_CARD)){
			return true;
		}
		if(payment_type.equalsIgnoreCase(Constants.EMI)){
			return true;
		}
		return false;
	}
	
	private String setAddressType(String payment_type) throws PortalException {
		
		if(payment_type.equalsIgnoreCase(Constants.CREDIT_CARD)){
			return AATMAConstants.SOF_CREDIT_CARD;
		}
		if(payment_type.equalsIgnoreCase(Constants.DEBIT_CARD)){
			return AATMAConstants.SOF_DEBIT_CARD;
		}
		if(payment_type.equalsIgnoreCase(Constants.EMI)){
			return AATMAConstants.SOF_EMI;
		}
		if(payment_type.equalsIgnoreCase(Constants.UPI)){
			return AATMAConstants.SOF_UPI;
		}
		if(payment_type.equalsIgnoreCase(Constants.NET_BANKING)){
			return AATMAConstants.SOF_NETBANKING;
		}
		if(payment_type.equalsIgnoreCase(Constants.OTHER_WALLETS)){
			return AATMAConstants.SOF_OTHER_WALLETS;
		}
		
		throw new PortalException(PortalException.INVALID_PAYMENT_TYPE);
	}
	public int authorizeMessage(PortalSession portalSession,
			AuthorizeMessageVO authorizeMessageVO) throws PortalException {
		String authTest = propertyUtil.getAuthTest();
		portalSession.storeObject(Constants.AUTH_TEST, authTest);
		if (authTest.equalsIgnoreCase("N")==true){
			return 0;
		}
		/*Make Payment Request to AATMA Server*/
		JSONArray response= aatmaRequestImpl.processRequest(portalSession,AATMAConstants.AUTH_MSG, authorizeMessageVO); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
			return 0;
		}
		else {
			return 1;
		}
	}
	public int authorizeUploadClientMessage(PortalSession portalSession,
			CommonRequestDTO commonRequestDto) throws PortalException {
		
		String authTest = propertyUtil.getAuthTest();
		if (authTest.equalsIgnoreCase("N")==true){
			return 0;
		}
		AuthorizeMessageVO authMessageVO = new AuthorizeMessageVO();
		if (commonRequestDto.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
		    authMessageVO.setInstnId(commonRequestDto.getId());
		}
		else {
		    authMessageVO.setInstnId(commonRequestDto.getInstn_id());    
		}
		authMessageVO.setUserId(commonRequestDto.getUser_id());
		authMessageVO.setFmtUserId(commonRequestDto.getFmt_user_id());
		authMessageVO.setToken(commonRequestDto.getToken());
		authMessageVO.setMsgHash(commonRequestDto.getSign());
		authMessageVO.setHashInput(commonRequestDto.getHash_input());
		log.info("cmmon req "+commonRequestDto.toString());
		log.info("auth req mid  "+authMessageVO.toString());
		if(commonRequestDto.getDevice_id().length() > FrameWorkConstants.DEVICE_LENGTH){
			log.info("device id length is more ");	
			authMessageVO.setDeviceId(commonRequestDto.getDevice_id());
			authMessageVO.setDeviceType("");
		}
		else {
			log.info("device id length is proper");
			authMessageVO.setDeviceType(commonRequestDto.getDevice_id());
			authMessageVO.setDeviceId("");
		}
		log.info("auth req "+authMessageVO.toString());
		/*Make Payment Request to AATMA Server*/
		JSONArray response= aatmaRequestImpl.processRequest(portalSession,AATMAConstants.AUTH_UPLCNT_MSG, authMessageVO); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
			return 0;
		}
		else {
			return 1;
		}
	}

	public ProcessAcctTxnVo processAcctTrxn(PortalSession portalSession,ProcessAcctTxnVo request) throws PortalException {
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.PROCESS_ACCT_TXN, request);
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		request.setTran_id((String)responseJson.get(AATMAConstants.TRAN_ID));
		request.setPart_tran_id((long)responseJson.get(AATMAConstants.PART_TRAN_ID));
		request.setResponse_code((String)responseJson.get(AATMAConstants.RESPONSE_CODE));
		request.setResponse_display_message((String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE));
		return request;
	}
	public BulkWalletCreditVO processBulkWalletCreditVo(PortalSession portalSession,BulkWalletCreditVO request) throws PortalException {
		aatmaRequestImpl.processRequest(portalSession,AATMAConstants.BULK_WALLET_CREDIT, request);
		return request;
	}
	public void activateUser(PortalSession portalSession,ActivateUserVO request) throws PortalException {
		log.info("activate user");
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.ACTIVATE_USER, request); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		request.setResponseCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		request.setResponseMsg(responseMsg);
		log.info(request.toString());
		return;
	}
	public void resetUserPasswd(PortalSession portalSession,ResetUserPasswordVO request) throws PortalException {
		log.info("reset user passwd");
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.RESET_PWD, request); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		request.setResponseCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		request.setResponseMsg(responseMsg);
		log.info(request.toString());
		return;
	}
	public void processOTP(PortalSession portalSession,ProcessOtpDTO request) throws PortalException {
		log.info("process otp");
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.PROCESS_OTP, request); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		request.setResp_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		request.setResp_msg(responseMsg);
		log.info(CommonUtil.createJsonStrFromObj(request));
		return;
	}
	public void createUserForMerch(PortalSession portalSession,CreateSingleUserForMerchDTO request) throws PortalException {
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.ADD_USER, request); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		request.setRespCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		request.setRespMsg(responseMsg);
		log.info(request.toString());
		return;
	}
	public String getCreateUserCMessage(PortalSession portalSession, CreateSingleUserForMerchDTO request)
			throws PortalException {
		String response = aatmaRequestImpl.getCStructMessage(portalSession, AATMAConstants.ADD_USER, request);
		return response;
	}
	public void holdOrReleaseWalletBalance(PortalSession portalSession, ProcessAcctHoldDTO request)
			throws PortalException {
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.PROCESS_ACCT_HOLD, request); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		request.setResponse_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		request.setResponse_display_message(responseMsg);
		if(request.getTxn_type().equals(Constants.HOLD_BAL)&&responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
		String holdId = (String)responseJson.get(AATMAConstants.HOLD_ID);
		request.setHold_id(holdId);
		}

		log.info(request.toString());
		return;
	}
	public void addWallet(PortalSession portalSession,AddWalDTO request) throws PortalException {
		System.out.println("addWallet called");
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.ADD_WALLET, request); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		request.setResp_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		request.setResp_msg(responseMsg);
		log.info(request.toString());
		return;
	}
	public void editUserForMerch(PortalSession portalSession,EditUserForMerch request) throws PortalException {
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.PROCESS_USER_PROFILE_EDIT, request); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		request.setRespCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		request.setRespMsg(responseMsg);
		if(request.getRespCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
			request.setPrev_wallet_amt(Double.parseDouble((String) responseJson.get(AATMAConstants.PREV_WALLET_AMT)));
			request.setPrev_wallet_amt_dr_cr_ind((String) responseJson.get(AATMAConstants.PREV_WALLET_AMT_DR_CR_IND));
		}
		log.info(request.toString());
		return;
	}

	public void generateHost(PortalSession portalSession,String urnList) throws PortalException{
		try{
			log.debug("Debit Bank Account");
			String hashInput = Constants.DEFAULT_OPERATIONS_ID+Constants.HASH_DELIMITER;
			GenerateHostfileDTO genHost = new GenerateHostfileDTO();
			genHost.setInstn_id(Constants.DEFAULT_OPERATIONS_ID);
			genHost.setIncl_urn_list(urnList);
			genHost.setHash_input(hashInput);
			JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.GENERATE_HOST, genHost);
			JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
			log.debug("Debit Bank Account:"+responseJson.toJSONString());
			genHost.setResponse_code((String)responseJson.get(AATMAConstants.RESPONSE_CODE));
			genHost.setResponse_display_message((String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE));
			if(!genHost.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.ACCOUNTS_CASHOUT, 
						null, responseJson,
						"failed generate host"+urnList+" with error"+genHost.getResponse_display_message(),
						genHost.getResponse_code(), null, null, null,
						null, null,
						Constants.MAX_SEVERITY, Constants.DEVELOPER_CATEGORY,
						null, portalSession);
			}
		} catch(Exception e){
			ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.ACCOUNTS_CASHOUT, 
					"", null,
					"failed generate host"+urnList,
					null, null, null, null,
					null, null,
					Constants.MAX_SEVERITY, Constants.DEVELOPER_CATEGORY,
					null, portalSession);
			log.debug(LoggerUtil.getStackTrace(e));
		}
	}
	public void batchProcessPayments(PortalSession portalSession,BatchProcessPaymentsVO batchProcessPaymentsVO) throws PortalException{
		try{
			log.debug("Batch Process Payments");
			JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.BATCH_PROCESS_PAYMENTS, batchProcessPaymentsVO);
			JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
			log.debug("Batch process Payments:"+responseJson.toJSONString());
			String responseCode=(String)responseJson.get(AATMAConstants.RESPONSE_CODE);
			if (responseCode.equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
				throw new PortalException(PortalException.UNABLE_TO_REQUEST_AATMA_SERVER);
			}
		}catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	public String processDebitAdvice(PortalSession portalSession,
			AdviceDebitWalletDTO request) throws PortalException {
		try{
			log.debug("Process Debit Advice");
			ProcessPaymentVO processPayment = new ProcessPaymentVO(); 
			processPayment.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
			processPayment.setTxnType(AATMAConstants.ADVICE_REFUND);
			JSONObject dateTime = CommonUtil.getDateTime();
			processPayment.setDate(CommonUtil.getValueFromJSONObject(dateTime, Constants.DATE));
			processPayment.setTime(CommonUtil.getValueFromJSONObject(dateTime, Constants.TIME));  
			processPayment.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
			processPayment.setRRN(CommonUtil.getRRN(processPayment.getDate(),processPayment.getTime(),processPayment.getStan()));
			processPayment.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		    processPayment.setInstnId(request.getInstn_id());
		    processPayment.setEventId(AATMAConstants.DEBIT_ADVICE);
		    processPayment.setUserId(request.getUser_id());
		    processPayment.setFmtUserId(request.getFmt_user_id());
		    if(CommonUtil.isSet(request.getRemarks())){
		    	processPayment.setNote(request.getRemarks());
		    }else{
		    	processPayment.setNote(Constants.DEBIT_REQUEST_MESSAGE+request.getRequest_id());
		    }
			processPayment.setTransferAmt(request.getAmount().doubleValue());
			processPayment.setTotal(request.getAmount().doubleValue());
			PayeeDetailsVO payeeDetail = new PayeeDetailsVO(); 
			payeeDetail.setAddressType(AATMAConstants.ADVICE);
			payeeDetail.setPgId(request.getPg_id());
			payeeDetail.setPgReference(request.getRequest_id());
			payeeDetail.setAmt(request.getAmount().doubleValue());
			List<PayeeDetailsVO> payeeList=new ArrayList<PayeeDetailsVO>();
			payeeList.add(payeeDetail);
			processPayment.setPayeeList(payeeList);
			PayerDetailsVO payerDetail = new PayerDetailsVO(); 
			payerDetail.setInstnId(request.getMerchant_id());
			payerDetail.setAddressType(AATMAConstants.WALLET);
			payerDetail.setAddress(request.getWallet_id());
			payerDetail.setAmt(request.getAmount().doubleValue());
			List<PayerDetailsVO> payerList=new ArrayList<PayerDetailsVO>();
			payerList.add(payerDetail);
			processPayment.setPayerList(payerList);
			processPayment.setReference(request.getRequest_id());
			JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.PROCESS_PAYMENT,processPayment);
			JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
			log.debug("Process Debit Advice:"+responseJson.toJSONString());
			String responseCode=(String)responseJson.get(AATMAConstants.RESPONSE_CODE);
			if (responseCode.equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
				if(request.getMerchant_id().equals(Constants.BAGRI)){
					throw new PortalException(PortalException.UNABLE_TO_DEBIT_WALLET_BAGRI);
				}else{
					throw new PortalException(PortalException.UNABLE_TO_DEBIT_WALLET);
				}
			}
			String paymentReference=(String) responseJson.get(AATMAConstants.PAYMENT_REFERENCE);
			return paymentReference;
		}
		catch(PortalException e){
			throw e;
		}
		catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
	}
	
	public String processCreditAdvice(PortalSession portalSession,
			AdviceCreditWalletDTO request) throws PortalException {
		try{
			log.debug("Process Credit Advice");
			ProcessPaymentVO processPayment = new ProcessPaymentVO(); 
			processPayment.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
			processPayment.setTxnType(AATMAConstants.ADVICE_COMMISSION);
			JSONObject dateTime = CommonUtil.getDateTime();
			processPayment.setDate(CommonUtil.getValueFromJSONObject(dateTime, Constants.DATE));
			processPayment.setTime(CommonUtil.getValueFromJSONObject(dateTime, Constants.TIME));  
			processPayment.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
			processPayment.setRRN(CommonUtil.getRRN(processPayment.getDate(),processPayment.getTime(),processPayment.getStan()));
			processPayment.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		    processPayment.setInstnId(request.getInstn_id());
		    processPayment.setEventId(AATMAConstants.CREDIT_ADVICE);
		    processPayment.setUserId(request.getUser_id());
		    processPayment.setFmtUserId(request.getFmt_user_id());
		    if(CommonUtil.isSet(request.getRemarks())){
		    	processPayment.setNote(request.getRemarks());
		    }else{
		    	processPayment.setNote(Constants.CREDIT_REQUEST_MESSAGE+request.getRequest_id());
		    }
			processPayment.setTransferAmt(request.getAmount().doubleValue());
			processPayment.setTotal(request.getAmount().doubleValue());
			PayeeDetailsVO payeeDetail = new PayeeDetailsVO(); 
			payeeDetail.setInstnId(request.getMerchant_id());
			payeeDetail.setAddressType(AATMAConstants.WALLET);
			payeeDetail.setAddress(request.getWallet_id());
			payeeDetail.setAmt(request.getAmount().doubleValue());
			
			List<PayeeDetailsVO> payeeList=new ArrayList<PayeeDetailsVO>();
			payeeList.add(payeeDetail);
			processPayment.setPayeeList(payeeList);
			PayerDetailsVO payerDetail = new PayerDetailsVO(); 
			payerDetail.setAddressType(AATMAConstants.ADVICE);
			payerDetail.setPgId(request.getPg_id());
			payerDetail.setPgReference(request.getRequest_id());
			payerDetail.setAmt(request.getAmount().doubleValue());
			
			List<PayerDetailsVO> payerList=new ArrayList<PayerDetailsVO>();
			payerList.add(payerDetail);
			processPayment.setPayerList(payerList);
			processPayment.setReference(request.getRequest_id());
			JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.PROCESS_PAYMENT,processPayment);
			JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
			log.debug("Process Debit Advice:"+responseJson.toJSONString());
			String responseCode=(String)responseJson.get(AATMAConstants.RESPONSE_CODE);
			if (responseCode.equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
				throw new PortalException(PortalException.UNABLE_TO_CREDIT_WALLET);
			}
			String paymentReference=(String) responseJson.get(AATMAConstants.PAYMENT_REFERENCE);
			return paymentReference;
		}
		catch(PortalException e){
			throw e;
		}
		catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
	}
	
	public void refundPayment(PortalSession portalSession, PaymentRefundDTO request) throws PortalException{
	    try{
	        log.debug("Process Payment");
            ProcessPaymentVO processPayment = new ProcessPaymentVO();
            processPayment.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
            
            processPayment.setTxnType(AATMAConstants.REVERSE_TRANSACTION);
            
            JSONObject dateTime = CommonUtil.getDateTime();
            if(processPayment.getDate().equals("")) {
                processPayment.setDate(CommonUtil.getValueFromJSONObject(dateTime, Constants.DATE));
            }
            if(processPayment.getTime().equals("")) {
                processPayment.setTime(CommonUtil.getValueFromJSONObject(dateTime, Constants.TIME));  
            }
            if(processPayment.getStan().equals("")) {
                processPayment.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
            }
            processPayment.setRRN(CommonUtil.getRRN(processPayment.getDate(),processPayment.getTime(),processPayment.getStan()));
            if(processPayment.getOrigDeviceType().equals("")){
                processPayment.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
            }
            processPayment.setInstnId(request.getId());
            if(CommonUtil.isSet(request.getPayment_reference())){
                processPayment.setPaymentReference(request.getPayment_reference());    
            }
            if(CommonUtil.isSet(request.getInvoice())){
                processPayment.setReference(request.getInvoice());
            }
            if(!CommonUtil.isInvalidPositiveAmount(request.getAmt())){
                processPayment.setRevAmt(request.getAmt());
            }
            if(CommonUtil.isSet(request.getReq_id())){
                processPayment.setReqId(request.getReq_id());    
            }
            JSONArray response= aatmaRequestImpl.processRequest(portalSession, AATMAConstants.PROCESS_PAYMENT, processPayment);
            JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
            
            String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
            
            processPayment.setResponseCode(responseCode);
            String str = response.toJSONString();
            processPayment.setResendMessageData(str);
            if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS) || responseCode.equals(AATMAConstants.RESPONSE_CODE_9000)) {
                processPayment.setDate(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.DATE));
                processPayment.setTime(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.TIME));
                processPayment.setStan(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.STAN));
                processPayment.setRRN(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.RRN));
                processPayment.setOrigDeviceId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.ORIGINATING_DEVICE_ID));
                processPayment.setOrigDeviceType(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.ORIGINATING_DEVICE_TYPE));
                processPayment.setAcquiringDevice(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.ACQUIRING_DEVICE));
                processPayment.setToken(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.TOKEN));
                processPayment.setInstnId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.INSTN_ID));
                processPayment.setEventId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.EVENT_ID));
                processPayment.setUserId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.USER_ID));
                processPayment.setStore_id(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.STORE_ID));
                processPayment.setFmtUserId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.FMT_USER_ID));
                processPayment.setNote(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.NOTE));
                processPayment.setTransferAmt(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.TRANSFER_AMOUNT));
                processPayment.setDiscount(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.DISCOUNT));
                processPayment.setFee(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.FEE));
                processPayment.setTotal(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.TOTAL));
                processPayment.setInvoiceAmt(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.INVOICE_AMOUNT));
                processPayment.setRevdAmt(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.REVD_AMT));
                
                processPayment.setAgentEmail(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.EMAIL));
                processPayment.setSubVent(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.SUBVENT));
                processPayment.setSubvent_amount(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.SUBVENT_AMT));
                
                processPayment.setResponseCode(responseCode);
                String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MSG);
                processPayment.setResponseMsg(responseMsg);
                /*Set Values from process_payment json to processPaymentVO*/
                if (processPayment.getReference() == null || processPayment.getReference().isEmpty()){
                    processPayment.setReference((String)responseJson.get(AATMAConstants.REFERENCE));  
                }
                processPayment.setPaymentReference((String)responseJson.get(AATMAConstants.PAYMENT_REFERENCE));
                processPayment.setRevReference((String)responseJson.get(AATMAConstants.REV_REFERENCE));
                processPayment.setShortPaymentReference((String)responseJson.get(AATMAConstants.PAYMENT_SHORT_CODE));
                String status=(String)responseJson.get(AATMAConstants.STATUS);
                if (status == null || status.isEmpty()) {
                    processPayment.setStatus('\0');
                }
                else {
                    processPayment.setStatus(status.charAt(0));
                }
                
                /* Fetch all the fields in processPaymentVO */
                
                JSONArray payeeListJSON = (JSONArray)responseJson.get(AATMAConstants.PAYEE_LIST);
                ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
                processPayment.setPayeeList(payeeList);
                
                if (payeeListJSON != null ){
                    @SuppressWarnings("unchecked")
                    Iterator <JSONObject> pyeItr=payeeListJSON.iterator();
                    
                    while (pyeItr.hasNext()){
                        PayeeDetailsVO payeeDetail= new PayeeDetailsVO();
                        JSONObject payeeJson = pyeItr.next();
                        payeeDetail.setVirtualAddress(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.VIRTUAL_ADDRESS));
                        payeeDetail.setMobileNo(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.MOBILE_NO));
                        payeeDetail.setEmail(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.EMAIL));
                        payeeDetail.setAddressType(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.ADDRESS_TYPE));
                        payeeDetail.setAddress(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.ADDRESS));
                        payeeDetail.setBankId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.BANK_ID));
                        payeeDetail.setConsumerId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.CUSTOMER_ID));
                        payeeDetail.setFmtConsumerId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.FMT_CUSTOMER_ID));
                        payeeDetail.setNickName(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.NICK_NAME));
                        payeeDetail.setAmt(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.AMT));
                        payeeDetail.setRevAmt(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.REV_AMT));
                        payeeDetail.setRevdAmt(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.REVD_AMT));
                        payeeDetail.setCrncy(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.CRNCY));
                        payeeDetail.setBal(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.BALANCE));
                        payeeDetail.setInstnId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.INSTN_ID));
                        payeeDetail.setPgReference(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.PG_REFERENCE));
                        processPayment.getPayeeList().add(payeeDetail);
                        
                    }
                }
                
                ArrayList<PayerDetailsVO> payerList= new ArrayList<PayerDetailsVO>();
                processPayment.setPayerList(payerList);
                JSONArray payerListJSON = (JSONArray)responseJson.get(AATMAConstants.PAYER_LIST);
                if (payerListJSON != null){
                    @SuppressWarnings("unchecked")
                    Iterator <JSONObject> pyrItr=payerListJSON.iterator();
                    while (pyrItr.hasNext()){
                        JSONObject payerJson = pyrItr.next();
                        PayerDetailsVO payerDetail= new PayerDetailsVO();
                        payerDetail.setVirtualAddress(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.VIRTUAL_ADDRESS));
                        payerDetail.setMobileNo(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.MOBILE_NO));
                        payerDetail.setEmail(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.EMAIL));
                        payerDetail.setAddressType(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.ADDRESS_TYPE));
                        payerDetail.setAddress(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.ADDRESS));
                        payerDetail.setBankId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.BANK_ID));
                        payerDetail.setConsumerId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.CUSTOMER_ID));
                        payerDetail.setFmtConsumerId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.FMT_CUSTOMER_ID));
                        payerDetail.setNickName(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.NICK_NAME));
                        payerDetail.setAmt(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.AMT));
                        payerDetail.setRevAmt(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.REV_AMT));
                        payerDetail.setRevdAmt(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.REVD_AMT));
                        payerDetail.setCrncy(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.CRNCY));
                        payerDetail.setInstnId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.INSTN_ID));
                        payerDetail.setBal(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.BALANCE));
                        payerDetail.setAuthType_1(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_TYPE_1));
                        payerDetail.setAuthDetails_1(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_DETAILS_1));
                        payerDetail.setAuthType_2(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_TYPE_2));
                        payerDetail.setAuthDetails_2(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_DETAILS_2));
                        payerDetail.setAuthType_3(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_TYPE_3));
                        payerDetail.setAuthDetail_3(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_DETAIL_3));
                        payerDetail.setPgId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.PG_ID));
                        payerDetail.setPgReference(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.PG_REFERENCE));
                        payerDetail.setPayment_date(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.PAYMENT_DATE));
                        processPayment.getPayerList().add(payerDetail);
                    }
                }
                
                log.info("__"+processPayment.toString());
                request.setAddnl_detail(processPayment.getAddnlInfo());
                request.setPayment_reference(processPayment.getPaymentReference());
                request.setInvoice(processPayment.getReference());
                request.setPayment_rev_reference(processPayment.getRevReference());
                request.setStatus(processPayment.getStatus());
                request.setAmt(processPayment.getRevAmt());
                request.setRevd_amt(processPayment.getRevdAmt());
                request.setError(processPayment.getResponseCode());
                request.setError_msg(processPayment.getResponseMsg());
                return;
            }
            else {
                String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MSG);
                processPayment.setResponseMsg(responseMsg);
                processPayment.setPaymentReference((String)responseJson.get(AATMAConstants.PAYMENT_REFERENCE));
                return;
            }
	    }
	    catch(PortalException e){
            throw e;
        }
	    catch(Exception e){
	        log.error(LoggerUtil.getStackTrace(e, portalSession));
            throw new PortalException(PortalException.SYSTEM_ERROR);
	    }
	}
	
	
	public void collectPayment(PortalSession portalSession, CollectPayData rec,CommonRequestDTO request) throws PortalException{
	    try{
	        log.debug("Process Payment");
	        
			ProcessPaymentVO processPayment = new ProcessPaymentVO();
			ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
			ArrayList<PayerDetailsVO> payerList= new ArrayList<PayerDetailsVO>();
			processPayment.setPayeeList(payeeList);
			processPayment.setPayerList(payerList);
			PayeeDetailsVO payeeDet = new PayeeDetailsVO();
			PayerDetailsVO payerDet = new PayerDetailsVO();
			
			payeeDet.setAddressType("M");
			payeeDet.setAddress(request.getInstn_id());
			payeeDet.setAmt(rec.getAmount());
			
			payerDet.setMobileNo(rec.getPayer_mobile());
			payerDet.setAmt(rec.getAmount());
			payerDet.setInstnId("FP");
			payerDet.setEmail(rec.getEmail_id());
			if(rec.getConsumer_reference() != null) {
				payerDet.setConsumerId(rec.getConsumer_reference().toUpperCase());
			}
			payerDet.setNickName(rec.getPayer_name());
			
			processPayment.getPayeeList().add(payeeDet);
			processPayment.getPayerList().add(payerDet);
			processPayment.setMsgType("O");
			processPayment.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
	        processPayment.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
	        processPayment.setUserId(request.getUser_id());
	        processPayment.setInstnId(request.getInstn_id());
	        //processPayment.setToken(bulkDTO1.getToken());
	        processPayment.setMobileNum(rec.getAgent_mobile());
	        processPayment.setFmtUserId("");
	        if(rec.getRemarks() != null){
	        	processPayment.setNote(rec.getRemarks());
	        }
	        processPayment.setTotal(rec.getAmount());
	        processPayment.setInvoiceAmt(rec.getAmount());
	        processPayment.setReference(rec.getInvoice_id());
			JSONObject addnlInfo = new JSONObject();
			if(rec.getAddnl_dtl1()!=null && !rec.getAddnl_dtl1().trim().isEmpty()){
				addnlInfo.put(Constants.ADDNL_DTL_STR+"1", rec.getAddnl_dtl1());	
			}
			if(rec.getAddnl_dtl2()!=null && !rec.getAddnl_dtl2().trim().isEmpty()){
				addnlInfo.put(Constants.ADDNL_DTL_STR+"2", rec.getAddnl_dtl2());	
			}
			if(rec.getAddnl_dtl3()!=null && !rec.getAddnl_dtl3().trim().isEmpty()){
				addnlInfo.put(Constants.ADDNL_DTL_STR+"3", rec.getAddnl_dtl3());	
			}
			if(CommonUtil.isSet(addnlInfo.toJSONString())) {
				processPayment.setAddnlInfo(addnlInfo.toJSONString());
			}
			if(CommonUtil.isSet(rec.getExpiry_date())){
		        processPayment.setInvoiceUptoDate(new SimpleDateFormat(Constants.DB_DATE_FORMAT).format(CommonUtil.setDateEnd(
		        		CommonUtil.validateDateFormat(rec.getExpiry_date(), Constants.DATE_TIME_FORMAT,
		        				PortalException.EXPIRY_DATE_INVALID))));
			}
			org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
			String date = (String) DateTime.get((String) Constants.DATE);
			String time = (String) DateTime.get((String) Constants.TIME);
			processPayment.setDate(date);
			processPayment.setTime(time);
			processPayment.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
			processPayment.setRRN(CommonUtil.getRRN(processPayment.getDate(), processPayment.getTime(), processPayment.getStan()));
            processPayment.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
            
            processPayment.setTxnType(AATMAConstants.KOLLECT_PAYMENT);

			log.info("collectPayment, process payment req "+processPayment.toString());
            JSONArray response= aatmaRequestImpl.processRequest(portalSession, AATMAConstants.PROCESS_PAYMENT, processPayment);
            JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
            String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
            processPayment.setResponseCode(responseCode);
            
            log.info("collectPayment, process payment response "+ response.toJSONString());
            if (responseCode.equals(AATMAConstants.RESPONSE_CODE_9000)) {
            	//Set the payment reference back in the request object so that the caller can access it for further processing
                rec.setPayment_reference((String)responseJson.get("payment_reference"));
                
                //Set the expiry date
                rec.setExpiry_date((String)responseJson.get("invoice_upto_date"));
                
            	return;
            }else if(responseCode.equals(AATMAConstants.RESPONSE_CODE_9033)) {
            	throw new PortalException(PortalException.DUPLICATE_INVOICE_ID);
            }else {
            	throw new PortalException(PortalException.SYSTEM_ERROR);
            }
	    }
	    catch(PortalException e){
            throw e;
        }
	    catch(Exception e){
	        log.error(LoggerUtil.getStackTrace(e, portalSession));
            throw new PortalException(PortalException.SYSTEM_ERROR);
	    }
	}
	public void capturePayment(PortalSession portalSession, CapturePayData rec, CommonRequestDTO request) throws PortalException{
	    try{
	        log.debug("capturePayment");
	        
			ProcessPaymentVO processPayment = new ProcessPaymentVO();
			ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
			ArrayList<PayerDetailsVO> payerList= new ArrayList<PayerDetailsVO>();
			processPayment.setPayeeList(payeeList);
			processPayment.setPayerList(payerList);
			PayeeDetailsVO payeeDet = new PayeeDetailsVO();
			PayerDetailsVO payerDet = new PayerDetailsVO();
			
			payeeDet.setAddressType("M");
			payeeDet.setAddress(rec.getInstn_id());
			payeeDet.setAmt(rec.getAmount());
			
			payerDet.setAddressType(rec.getPymt_mode());
			payerDet.setAmt(rec.getAmount());
			payerDet.setAddnlInfo(rec.getPymt_addnl_info());
			payerDet.setConsumerId(rec.getConsumer_reference().toUpperCase());
			
			processPayment.getPayeeList().add(payeeDet);
			processPayment.getPayerList().add(payerDet);
			processPayment.setMsgType("O");
			processPayment.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
	        processPayment.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
	        processPayment.setUserId(request.getUser_id());
	        processPayment.setInstnId(request.getInstn_id());
	        processPayment.setPaymentReference(rec.getPayment_reference());
	        
	        processPayment.setFmtUserId(request.getFmt_user_id());
	        if(rec.getRemarks() != null){
	        	processPayment.setNote(rec.getRemarks());
	        }
	        processPayment.setTotal(rec.getAmount());
	        processPayment.setInvoiceAmt(rec.getAmount());
	        processPayment.setReference(rec.getInvoice_id());
						
			org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
			String date = (String) DateTime.get((String) Constants.DATE);
			String time = (String) DateTime.get((String) Constants.TIME);
			processPayment.setDate(date);
			processPayment.setTime(time);
			processPayment.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
			processPayment.setRRN(CommonUtil.getRRN(processPayment.getDate(), processPayment.getTime(), processPayment.getStan()));
            processPayment.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
            
            processPayment.setTxnType(AATMAConstants.CAPTURE_PAYMENT);

			log.info("capturePayment, process payment req "+processPayment.toString());
            JSONArray response= aatmaRequestImpl.processRequest(portalSession, AATMAConstants.PROCESS_PAYMENT, processPayment);
            JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
            String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
            processPayment.setResponseCode(responseCode);
            log.info("capturePayment, process payment response " + response.toJSONString());
            if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
            	return;
            }else if(responseCode.equals(AATMAConstants.RESPONSE_CODE_9033)) {
            	throw new PortalException(PortalException.DUPLICATE_INVOICE_ID);
            }else {
            	throw new PortalException(PortalException.SYSTEM_ERROR);
            }
	    }
	    catch(PortalException e){
            throw e;
        }
	    catch(Exception e){
	        log.error(LoggerUtil.getStackTrace(e, portalSession));
            throw new PortalException(PortalException.SYSTEM_ERROR);
	    }
	}
	
	public  String replayPayment(PortalSession portalSession,
			EPT eptRec) throws PortalException {
		
		return null;
	}
	public void getWalletDetail(PortalSession portalSession,GetWalletDetailVO getWalletDetailVo) throws PortalException{
		/*Make Payment Request to AATMA Server*/
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.GET_WALLET_DETAIL, getWalletDetailVo); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {

			getWalletDetailVo.setUser_id((String)responseJson.get(AATMAConstants.USER_ID));
			getWalletDetailVo.setWallet_acct_id((String)responseJson.get(AATMAConstants.WALLET_ACCT_ID));
			String avail_bal_str =  (String)responseJson.get(AATMAConstants.AVAIL_BAL);
			getWalletDetailVo.setAvail_bal(new BigDecimal(avail_bal_str));
			getWalletDetailVo.setDr_cr_ind((String)responseJson.get(AATMAConstants.DR_CR_IND));
			String hold_bal_str =  (String)responseJson.get(AATMAConstants.HOLD_BAL);
			getWalletDetailVo.setHold_bal(new BigDecimal(hold_bal_str));
			getWalletDetailVo.setDormant_flg((Character)responseJson.get(AATMAConstants.DORMANT_FLG));
			getWalletDetailVo.setAcct_status((Character)responseJson.get(AATMAConstants.ACCT_STATUS));
			getWalletDetailVo.setAdditional_dtl((String)responseJson.get(AATMAConstants.ADDITIONAL_DTL));
			getWalletDetailVo.setLast_tran_date((String)responseJson.get(AATMAConstants.LAST_TRAN_DATE));
			getWalletDetailVo.setBank_acct_id((String)responseJson.get(AATMAConstants.BANK_ACCT_ID));
			getWalletDetailVo.setResponse_code(responseCode);
			String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
			getWalletDetailVo.setResponse_display_message(responseMsg);
		}else {
			getWalletDetailVo.setResponse_code(responseCode);
			String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
			getWalletDetailVo.setResponse_display_message(responseMsg);
		}
		return;
	}
	
	public void getTranInq(PortalSession portalSession,GetTranInqVO getTranInqVo) throws PortalException{
		/*Make Payment Request to AATMA Server*/

		JSONArray response= aatmaRequestImpl.processRequest(portalSession,AATMAConstants.GET_TRAN_INQ,getTranInqVo ); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		Long tmp=0L;
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
			JSONArray tran_list_json =  (JSONArray)responseJson.get(AATMAConstants.TRAN_LIST);
			if (tran_list_json != null){
				ArrayList<TranInfoVO> tranlist = new ArrayList<TranInfoVO>();
				@SuppressWarnings("unchecked")
				Iterator <JSONObject> tranItr =  tran_list_json.iterator();
				while (tranItr.hasNext()){

					JSONObject tranJson=(JSONObject)tranItr.next();
					TranInfoVO tranInfoVo= new TranInfoVO();
					tranInfoVo.setTran_date((String)tranJson.get(AATMAConstants.TRAN_DATE));
					tranInfoVo.setTran_id((String)tranJson.get(AATMAConstants.TRAN_ID));
					tmp=(Long)tranJson.get(AATMAConstants.PART_TRAN_ID);
					tranInfoVo.setPart_tran_id(tmp.intValue());
					tranInfoVo.setCr_dr_ind((String)tranJson.get(AATMAConstants.CR_DR_IND));
					tranInfoVo.setTran_amt(new BigDecimal((String)tranJson.get(AATMAConstants.TRAN_AMT)));
					tranInfoVo.setRemarks((String)tranJson.get(AATMAConstants.REMARKS));
					tranInfoVo.setOpening_bal(new BigDecimal((String)tranJson.get(AATMAConstants.OPENING_BAL)));
					tranInfoVo.setClosing_bal(new BigDecimal((String)tranJson.get(AATMAConstants.CLOSING_BAL)));
					tranInfoVo.setOpening_bal_dr_cr_ind((String)tranJson.get(AATMAConstants.OPENING_BAL_CR_DR_IND));
					tranInfoVo.setClosing_bal_dr_cr_ind((String)tranJson.get(AATMAConstants.CLOSING_BAL_CR_DR_IND));
					tranInfoVo.setCreated_at((String)tranJson.get(AATMAConstants.CREATED_AT));
					tranInfoVo.setEvent_id((String)tranJson.get(AATMAConstants.EVENT_ID));
					tranInfoVo.setBank_acct_id((String)tranJson.get(AATMAConstants.BANK_ACCT_ID));
					tranInfoVo.setBen_bank_acct_num((String)tranJson.get(AATMAConstants.BEN_BANK_ACCOUNT_NUM));
					tranInfoVo.setBeneficiary_name((String)tranJson.get(AATMAConstants.BENEFICIARY_NAME));
					tranInfoVo.setPayment_reference((String)tranJson.get(AATMAConstants.PAYMENT_REFERENCE));
					tranInfoVo.setMerchant_id((String)tranJson.get(AATMAConstants.MERCHANT_ID));
					tranInfoVo.setMerchant_name((String)tranJson.get(AATMAConstants.MERCHANT_NAME));
					tranInfoVo.setPayout_for_date((String)tranJson.get(AATMAConstants.PAYOUT_FOR_DATE));
					tranInfoVo.setStatus_flg((Character)tranJson.get(AATMAConstants.STATUS_FLAG));
					tranlist.add(tranInfoVo);
				}
				getTranInqVo.setTran_list(tranlist);
			}
			tmp=(Long)responseJson.get(AATMAConstants.START_NUM);
			getTranInqVo.setStart_num(Integer.valueOf(tmp.intValue()));
			tmp=(Long)responseJson.get(AATMAConstants.END_NUM);
			getTranInqVo.setEnd_num(Integer.valueOf(tmp.intValue()));
			tmp=(Long)responseJson.get(AATMAConstants.TOTAL_NUM_REC);
			if(responseJson.containsKey(AATMAConstants.AVAIL_BAL)) {
				getTranInqVo.setAvail_bal(new BigDecimal((String)responseJson.get(AATMAConstants.AVAIL_BAL)));
			}else {
				getTranInqVo.setAvail_bal(CommonUtil.initAmount());
			}
			if(responseJson.containsKey(AATMAConstants.DR_CR_IND)) {
				getTranInqVo.setDr_cr_ind((String)responseJson.get(AATMAConstants.DR_CR_IND));
			}else {
				getTranInqVo.setDr_cr_ind(Constants.CR_IND.toString());
			}
			getTranInqVo.setTotal_num_rec(Integer.valueOf(tmp.intValue()));
			getTranInqVo.setMore_exists((String)responseJson.get(AATMAConstants.MORE_EXISTS));
			getTranInqVo.setResponse_code(responseCode);
			String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
			getTranInqVo.setResponse_display_message(responseMsg);
		}else {
			getTranInqVo.setResponse_code(responseCode);
			String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
			getTranInqVo.setResponse_display_message(responseMsg);
		}
		return;
	}
	public void replayPayment(PortalSession portalSession,
			ReplayPaymentDTO reqMsg) throws PortalException {
		String token=null;
		
		if(processAcctRequired(reqMsg.getPayment_type())){
			token=TokenUtil.saveTokenForReplay(portalSession, reqMsg);
		}
		/* Pos replay payment */
		ProcessPaymentVO processPayment = new ProcessPaymentVO();
		JSONObject dateTime = CommonUtil.getDateTime();
			processPayment.setDate(CommonUtil.getValueFromJSONObject(dateTime, Constants.DATE));
			processPayment.setTime(CommonUtil.getValueFromJSONObject(dateTime, Constants.TIME));  
			processPayment.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
		processPayment.setRRN(CommonUtil.getRRN(processPayment.getDate(),processPayment.getTime(),processPayment.getStan()));
	
		processPayment.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
		processPayment.setTxnType(AATMAConstants.REPLAY_PAYMENT);
		processPayment.setEventId(AATMAConstants.RECONCILE_PAYMENT_EVENT);
		processPayment.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		processPayment.setInstnId(reqMsg.getMerchant_id());
		processPayment.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
		processPayment.setNote(reqMsg.getNote());
		processPayment.setTotal(reqMsg.getAmt().doubleValue());
		processPayment.setCrncy(Constants.INDIAN_RUPEE);
		
		List<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
		PayeeDetailsVO payeeDetailVo = new PayeeDetailsVO();
		payeeDetailVo.setInstnId(reqMsg.getMerchant_id());
		payeeDetailVo.setAddressType(AATMAConstants.MERCHANT_ADDRESS);
		payeeDetailVo.setAddress(reqMsg.getMerchant_id());
		payeeDetailVo.setAmt(reqMsg.getAmt().doubleValue());
		payeeDetailVo.setCrncy(Constants.INDIAN_RUPEE);
		payeeList.add(payeeDetailVo);
		processPayment.setPayeeList(payeeList);
		List<PayerDetailsVO> payerList=new ArrayList<PayerDetailsVO>();
		PayerDetailsVO payerDetailVo = new PayerDetailsVO();
		payerDetailVo.setInstnId(reqMsg.getMerchant_id());
		payerDetailVo.setMobileNo(reqMsg.getConsumer_mobile());
		payerDetailVo.setEmail(reqMsg.getConsumer_email());
		payerDetailVo.setAddressType(setAddressType(reqMsg.getPayment_type()));
		if(CommonUtil.isSet(token)){
			payerDetailVo.setAddress(token);	
		}
		else {
			payerDetailVo.setAddress(reqMsg.getPayment_detail_1());			
		}
		
		payerDetailVo.setPgId(reqMsg.getPg_id());
		payerDetailVo.setPgReference(reqMsg.getAuth_reference());
		payerDetailVo.setTran_amt(reqMsg.getAmt().doubleValue());
		payerDetailVo.setAmt(reqMsg.getAmt().doubleValue());
		payerDetailVo.setCrncy(Constants.INDIAN_RUPEE);
		payerList.add(payerDetailVo);
		processPayment.setPayerList(payerList);
		processPayment.setStatus(Constants.INITIATED);
		processPayment.setReference(reqMsg.getAuth_reference());
		processPayment.setCreatedDate(CommonUtil.convertDateFromInputToDbDateFormat(reqMsg.getTran_date()));
		processPayment.setInvoiceDate(CommonUtil.convertDateFromInputToDbDateFormat(reqMsg.getTran_date()));
		processPayment.setInvoiceAmt(reqMsg.getAmt().doubleValue());
		processPayment.setAddnlInfo(reqMsg.getAddnl_info());
		JSONArray response = aatmaRequestImpl.processRequest(portalSession, AATMAConstants.PROCESS_PAYMENT, processPayment);
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		processPayment.setResponseCode(responseCode);
		log.info("process payment response "+response.toJSONString());
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
			reqMsg.setPayment_reference((String) responseJson.get(AATMAConstants.PAYMENT_REFERENCE));
		}else if(responseCode.equals(AATMAConstants.RESPONSE_CODE_9033)) {
			reqMsg.setPayment_reference((String) responseJson.get(AATMAConstants.PAYMENT_REFERENCE));
			throw new PortalException(PortalException.DUPLICATE_INVOICE_ID);
		}else {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	public void holdOrReleaseTrans(PortalSession portalSession,HoldTransactionDTO request) throws PortalException
	{   log.debug("aatmautil");
	try {
		JSONArray response = aatmaRequestImpl.processRequest(portalSession,AATMAConstants.HOLD_TRANSACTION, request); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		request.setResp_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		request.setResp_msg(responseMsg);
		
		if(request.getResp_code().equals(Constants.SUCCESS_CODE)){
	   	int success_record=((Long)responseJson.get(AATMAConstants.SUCCESS_RECORD)).intValue();
		request.setSuccess_record(success_record);
		int failed_record =((Long)responseJson.get(AATMAConstants.FAILED_RECORD)).intValue();
		request.setFailed_record(failed_record);
		ArrayList<TransResponseData> payment_err_list = new ArrayList<TransResponseData>();
		request.setPayment_err_list(payment_err_list);
        JSONArray errorListJSON = (JSONArray)(responseJson.get(AATMAConstants.PAYMENT_ERR_LIST));
		 if (errorListJSON != null ){
			 @SuppressWarnings("unchecked")
             
             Iterator <JSONObject> pyeItr=errorListJSON.iterator();
             
                 while (pyeItr.hasNext()){
	            	 TransResponseData errorDetail=new TransResponseData();
	            	 JSONObject errorJson = pyeItr.next();
	            	 
	            	 errorDetail.setErr_msg(CommonUtil.getStringValueFromJson(errorJson, AATMAConstants.ERROR_MESSAGE));
	            	 errorDetail.setPayment_reference(CommonUtil.getStringValueFromJson(errorJson,AATMAConstants.PAYMENT_REFERENCE));
	            	 log.debug(errorDetail.toString());
	            	 request.getPayment_err_list().add(errorDetail);
	                 	 
                 }
             }
		}
		
	   // ArrayList<TransResponseData> error_list=(ArrayList<TransResponseData>) responseJson.get(AATMAConstants.PAYMENT_ERR_LIST);
		//request.setPayment_err_list(error_list);
	}
	 	catch(PortalException e){
         throw e;
	 	}
	    catch(Exception e){
	        log.error(LoggerUtil.getStackTrace(e, portalSession));
         throw new PortalException(PortalException.SYSTEM_ERROR);
	    }
	}
	
	public ProcessPaymentVO inquirePaymentStatus(PortalSession portalSession, String reqInstnId, String invoiceId,
			String paymentReference) throws PortalException {
		try {
			ProcessPaymentVO processPaymentVO = new ProcessPaymentVO();
			processPaymentVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
			processPaymentVO.setTxnType(AATMAConstants.INQUIRE_PAYMENT);
			processPaymentVO.setOrigDeviceId("");
			processPaymentVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
			processPaymentVO.setToken("");

			processPaymentVO.setInstnId(reqInstnId);

			if (CommonUtil.isSet(invoiceId)) {
				processPaymentVO.setReference(invoiceId);
			} else {
				processPaymentVO.setReference("");
			}

			if (CommonUtil.isSet(paymentReference)) {
				processPaymentVO.setPaymentReference(paymentReference);
			} else {
				processPaymentVO.setPaymentReference("");
			}

			processPaymentVO.setFmtUserId("");
			processPaymentVO.setNote("");
			processPaymentVO.setTransferAmt(0.00);
			processPaymentVO.setTotal(0.00);
			processPaymentVO.setCrncy(AATMAConstants.HOME_CRNCY);

			processPaymentVO.setResponseCode("");
			processPaymentVO.setResponseMsg("");

			log.info("inquirePaymentStatus, process payment req " + processPaymentVO.toString());
			JSONArray response = aatmaRequestImpl.processRequest(portalSession, AATMAConstants.PROCESS_PAYMENT,
					processPaymentVO);
			copyResponseToProcessPayment(response, processPaymentVO);
			log.info("Transaction Inquire : completed process");
			return processPaymentVO;
		} catch (PortalException e) {
			throw e;
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	private void copyResponseToProcessPayment(JSONArray response, ProcessPaymentVO processPaymentVo) {
		JSONObject responseJson = (JSONObject) response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String) responseJson.get(AATMAConstants.RESPONSE_CODE);

		processPaymentVo.setResponseCode(responseCode);
		String str = response.toJSONString();
		processPaymentVo.setResendMessageData(str);
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)
				|| responseCode.equals(AATMAConstants.RESPONSE_CODE_9000)) {
			processPaymentVo.setDate(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.DATE));
			processPaymentVo.setTime(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.TIME));
			processPaymentVo.setStan(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.STAN));
			processPaymentVo.setRRN(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.RRN));
			processPaymentVo.setOrigDeviceId(
					CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.ORIGINATING_DEVICE_ID));
			processPaymentVo.setOrigDeviceType(
					CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.ORIGINATING_DEVICE_TYPE));
			processPaymentVo.setAcquiringDevice(
					CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.ACQUIRING_DEVICE));
			processPaymentVo.setToken(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.TOKEN));
			processPaymentVo.setInstnId(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.INSTN_ID));
			processPaymentVo.setEventId(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.EVENT_ID));
			processPaymentVo.setUserId(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.USER_ID));
			processPaymentVo.setStore_id(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.STORE_ID));
			processPaymentVo.setFmtUserId(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.FMT_USER_ID));
			processPaymentVo.setNote(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.NOTE));
			processPaymentVo.setAddnlInfo(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.ADDNL_INFO));
			processPaymentVo
					.setTransferAmt(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.TRANSFER_AMOUNT));
			processPaymentVo.setDiscount(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.DISCOUNT));
			processPaymentVo.setFee(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.FEE));
			processPaymentVo.setTotal(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.TOTAL));
			processPaymentVo
					.setInvoiceAmt(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.INVOICE_AMOUNT));
			processPaymentVo.setRevdAmt(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.REVD_AMT));

			processPaymentVo.setAgentEmail(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.EMAIL));
			processPaymentVo.setSubVent(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.SUBVENT));
			processPaymentVo
					.setSubvent_amount(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.SUBVENT_AMT));

			processPaymentVo.setResponseCode(responseCode);
			String responseMsg = (String) responseJson.get(AATMAConstants.RESPONSE_MSG);
			processPaymentVo.setResponseMsg(responseMsg);
			/* Set Values from process_payment json to processPaymentVO */
			if (processPaymentVo.getReference() == null || processPaymentVo.getReference().isEmpty()) {
				processPaymentVo.setReference((String) responseJson.get(AATMAConstants.REFERENCE));
			}
			processPaymentVo.setPaymentReference((String) responseJson.get(AATMAConstants.PAYMENT_REFERENCE));
			processPaymentVo.setRevReference((String) responseJson.get(AATMAConstants.REV_REFERENCE));
			processPaymentVo.setShortPaymentReference((String) responseJson.get(AATMAConstants.PAYMENT_SHORT_CODE));
			String status = (String) responseJson.get(AATMAConstants.STATUS);
			if (status == null || status.isEmpty()) {
				processPaymentVo.setStatus('\0');
			} else {
				processPaymentVo.setStatus(status.charAt(0));
			}

			/* Fetch all the fields in processPaymentVO */

			JSONArray payeeListJSON = (JSONArray) responseJson.get(AATMAConstants.PAYEE_LIST);
			ArrayList<PayeeDetailsVO> payeeList = new ArrayList<PayeeDetailsVO>();
			processPaymentVo.setPayeeList(payeeList);

			if (payeeListJSON != null) {
				@SuppressWarnings("unchecked")
				Iterator<JSONObject> pyeItr = payeeListJSON.iterator();

				while (pyeItr.hasNext()) {
					PayeeDetailsVO payeeDetail = new PayeeDetailsVO();
					JSONObject payeeJson = pyeItr.next();
					payeeDetail.setVirtualAddress(
							CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.VIRTUAL_ADDRESS));
					payeeDetail.setMobileNo(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.MOBILE_NO));
					payeeDetail.setEmail(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.EMAIL));
					payeeDetail
							.setAddressType(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.ADDRESS_TYPE));
					payeeDetail.setAddress(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.ADDRESS));
					payeeDetail.setBankId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.BANK_ID));
					payeeDetail.setConsumerId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.CUSTOMER_ID));
					payeeDetail.setFmtConsumerId(
							CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.FMT_CUSTOMER_ID));
					payeeDetail.setNickName(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.NICK_NAME));
					payeeDetail.setAmt(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.AMT));
					payeeDetail.setRevAmt(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.REV_AMT));
					payeeDetail.setRevdAmt(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.REVD_AMT));
					payeeDetail.setCrncy(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.CRNCY));
					payeeDetail.setBal(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.BALANCE));
					payeeDetail.setInstnId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.INSTN_ID));
					payeeDetail
							.setPgReference(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.PG_REFERENCE));
					processPaymentVo.getPayeeList().add(payeeDetail);

				}
			}

			ArrayList<PayerDetailsVO> payerList = new ArrayList<PayerDetailsVO>();
			processPaymentVo.setPayerList(payerList);
			JSONArray payerListJSON = (JSONArray) responseJson.get(AATMAConstants.PAYER_LIST);
			if (payerListJSON != null) {
				@SuppressWarnings("unchecked")
				Iterator<JSONObject> pyrItr = payerListJSON.iterator();
				while (pyrItr.hasNext()) {
					JSONObject payerJson = pyrItr.next();
					PayerDetailsVO payerDetail = new PayerDetailsVO();
					payerDetail.setVirtualAddress(
							CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.VIRTUAL_ADDRESS));
					payerDetail.setMobileNo(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.MOBILE_NO));
					payerDetail.setEmail(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.EMAIL));
					payerDetail
							.setAddressType(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.ADDRESS_TYPE));
					payerDetail.setAddress(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.ADDRESS));
					payerDetail.setBankId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.BANK_ID));
					payerDetail.setConsumerId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.CUSTOMER_ID));
					payerDetail.setFmtConsumerId(
							CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.FMT_CUSTOMER_ID));
					payerDetail.setNickName(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.NICK_NAME));
					payerDetail.setAmt(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.AMT));
					payerDetail.setRevAmt(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.REV_AMT));
					payerDetail.setRevdAmt(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.REVD_AMT));
					payerDetail.setCrncy(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.CRNCY));
					payerDetail.setInstnId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.INSTN_ID));
					payerDetail.setBal(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.BALANCE));
					payerDetail.setAuthType_1(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_TYPE_1));
					payerDetail.setAuthDetails_1(
							CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_DETAILS_1));
					payerDetail.setAuthType_2(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_TYPE_2));
					payerDetail.setAuthDetails_2(
							CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_DETAILS_2));
					payerDetail.setAuthType_3(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_TYPE_3));
					payerDetail.setAuthDetail_3(
							CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_DETAIL_3));
					payerDetail.setPgId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.PG_ID));
					payerDetail
							.setPgReference(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.PG_REFERENCE));
					payerDetail.setPayment_date(
							CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.PAYMENT_DATE));
					processPaymentVo.getPayerList().add(payerDetail);
				}
			}

			log.info("__" + processPaymentVo.toString());
		} else {
			String responseMsg = (String) responseJson.get(AATMAConstants.RESPONSE_MSG);
			processPaymentVo.setResponseMsg(responseMsg);
			processPaymentVo.setPaymentReference((String) responseJson.get(AATMAConstants.PAYMENT_REFERENCE));
		}
	}
	
}

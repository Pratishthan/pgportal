package com.fonepaisa.fpportal.handler;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.InquirePayeeListDTO;
import com.fonepaisa.fpportal.dto.ReversePaymentsDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.common.InquirePayList;
import com.fonepaisa.portal.exception.PortalException;
@Service("ReversePaymentHandler")
public class ReversePaymentHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	static Logger log = Logger.getLogger(ReversePaymentHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("ReversePayment : Create Auth Object");
		ReversePaymentsDTO request = (ReversePaymentsDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(request.getInstnId());
		authorizeMessageVO.setUserId(request.getUserId());
		authorizeMessageVO.setToken(request.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		ReversePaymentsDTO revData = (ReversePaymentsDTO)ioMessage;
		if(revData.getInstnId() == null || !CommonUtil.validateInput(revData.getInstnId(),TypeConstants.INSTITUTION_LENGTH)){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(revData.getSupId() != null && revData.getSupId().trim().isEmpty() == false){
			if(!CommonUtil.validateInput(revData.getSupId(),TypeConstants.USER_ID_LENGTH)){
				throw new PortalException(PortalException.INVALID_SUPERVISOR_ID);
			}
		}
		if(revData.getSupId() != null && revData.getSupId().trim().isEmpty() == false){
			if(!CommonUtil.validateInput(revData.getSupId(),TypeConstants.PASSWORD_LENGTH)){
				throw new PortalException(PortalException.INVALID_SUPERVISOR_PASSWORD);
			}
		}
		if(revData.getToken() == null || revData.getToken().length() != TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(revData.getUserId() == null || !CommonUtil.validateInput(revData.getUserId(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		for( int j=0;j<revData.getPayeeList().size();j++) {
			InquirePayeeListDTO inq =  revData.getPayeeList().get(j);
			if(inq.getPayment_reference() == null || !CommonUtil.validateInput(inq.getPayment_reference(),TypeConstants.PAYMENT_REF_LENGTH)){
				if(inq.getInvoice_id() == null ){
					throw new PortalException(PortalException.PAYMENT_REFERENCE_MANDATORY);
				}else if (!CommonUtil.validateInput(inq.getInvoice_id(),TypeConstants.INVOICE_ID_LEN)){
					throw new PortalException(PortalException.INVOICE_ID_INVALID);
				}
			}
			if(inq.getRequest_id() != null){
				if(!CommonUtil.validateInput(revData.getUserId(),TypeConstants.INVOICE_ID_LEN)){
					throw new PortalException(PortalException.INVALID_REQUEST_IDS);
				}
			}
			try{
				if(inq.getRev_amt() != null && inq.getInvoice_amt() != null ){
					if(!inq.getInvoice_amt().trim().isEmpty()){
						if(Double.valueOf(inq.getInvoice_amt()) < inq.getRev_amt()){
							throw new PortalException(PortalException.INSUFFICIENT_REFUND_AMOUNT);
						}
					}
				}
			}catch(Exception e){
				e.printStackTrace();
			}
		}
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("ReversePayment : Create Auth Object");
		ReversePaymentsDTO revData = (ReversePaymentsDTO)ioMessage;
		if(uautDAO.check_allowed_split_payment(revData.getInstnId())){
    		revData.setRespCode("7556");
    		revData.setRespMsg("Reversal cannot be performed on this transaction, please contact fonePaisa.");
    		return revData;
    	}
    	revData = (ReversePaymentsDTO)sendReversePayments(revData);
		return revData;
	}
	public ReversePaymentsDTO sendReversePayments(ReversePaymentsDTO reveDTO) throws PortalException{
		ArrayList<ArrayList<String>> successArr = new ArrayList<ArrayList<String>>();
		reveDTO.setSuccessArr(successArr);
		for( int j=0;j<reveDTO.getPayeeList().size();j++) {
			InquirePayeeListDTO inq =  reveDTO.getPayeeList().get(j);
			ProcessPaymentVO paymentVO = new ProcessPaymentVO();
			PayeeDetailsVO payeeDet = new PayeeDetailsVO();
			ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
			ArrayList<PayerDetailsVO> payerList= new ArrayList<PayerDetailsVO>();
			paymentVO.setPayeeList(payeeList);
			paymentVO.setPayerList(payerList);
			PayerDetailsVO payerDet = new PayerDetailsVO();
			paymentVO.setUserId(reveDTO.getUserId());
			paymentVO.setInstnId(reveDTO.getInstnId());
			paymentVO.setToken(reveDTO.getToken());
			
			byte byt[] = reveDTO.getPassword().toString().getBytes();
            MessageDigest mdigest;
			try {
				mdigest = MessageDigest.getInstance("SHA-1");
				for (int i = 0; i < 3; i++) {
	                byt = mdigest.digest(byt);
	            }
			} catch (NoSuchAlgorithmException e) {
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
            String hashedPass = CommonUtil.bytesToHexString(byt);
            payeeDet.setMobileNo(inq.getFmt_operator_id());
			payeeDet.setAmt(Double.parseDouble(inq.getInvoice_amt()));
			payeeDet.setInstnId("FP");
			paymentVO.getPayeeList().add(payeeDet);

			if(CommonUtil.isSet(reveDTO.getPayee_dtls_reqd())){
            	if(reveDTO.getPayee_dtls_reqd().equals(Constants.NO)){
            		paymentVO.setPayeeList(null);
            	}
            }
            
			if(CommonUtil.isSet(reveDTO.getAddress_type())){
				payerDet.setAddressType(reveDTO.getAddress_type());
			}else{
				payerDet.setAddressType("M");
			}
			if(CommonUtil.isSet(reveDTO.getAddress())){
				payerDet.setAddress(reveDTO.getAddress());
			}else{
				payerDet.setAddress(reveDTO.getInstnId());
			}
			
			payerDet.setAmt(Double.parseDouble(inq.getInvoice_amt()));
			if(CommonUtil.isSet(reveDTO.getAuth_type_1())){
				payerDet.setAuthType_1(reveDTO.getAuth_type_1());
			}else{
				payerDet.setAuthType_1("U");
			}
			if(CommonUtil.isSet(reveDTO.getAuth_detail_1())){
				payerDet.setAuthDetails_1(reveDTO.getAuth_detail_1());
			}else{
				payerDet.setAuthDetails_1(reveDTO.getSupId());
				/*
				Uaut_Table uaut = uautDAO.getUserDetailsOnMerch(reveDTO.getSupId(),reveDTO.getInstnId());
				if(uaut != null) {
					payerDet.setAuthDetails_1(uaut.getUser_Id());
				}else {
					payerDet.setAuthDetails_1(reveDTO.getSupId());
				}
			*/
			}
			payerDet.setAuthType_2("P");
			payerDet.setAuthDetails_2(hashedPass);
			if(CommonUtil.isSet(reveDTO.getAuth_type_2_req())){
				if(reveDTO.getAuth_type_2_req().equals(Constants.SUBSIDY_OTP)){
					payerDet.setAuthDetails_2(reveDTO.getInstnId()+Constants.HASH_DELIMITER+
							CommonUtil.decimalString(reveDTO.getRev_amount()));
				}
				
			}
			if(CommonUtil.isSet(reveDTO.getReq_instn_id())){
				payerDet.setInstnId(reveDTO.getReq_instn_id());
			}else{
				payerDet.setInstnId(reveDTO.getInstnId());
			}
			
			paymentVO.getPayerList().add(payerDet);
			
			paymentVO.setPaymentReference(inq.getPayment_reference());
			paymentVO.setTxnType(AATMAConstants.REVERSE_TRANSACTION);
			paymentVO.setCrncy(AATMAConstants.HOME_CRNCY);
			
			paymentVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
			if(CommonUtil.isSet(inq.getRemarks())){
				paymentVO.setNote(inq.getRemarks());
			}
			if(paymentVO.getAcquiringDevice() == null || paymentVO.getAcquiringDevice().trim().isEmpty() == true){
				paymentVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
			}
			if(paymentVO.getOrigDeviceType() == null || paymentVO.getOrigDeviceType().trim().isEmpty() == true){
				paymentVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
			}
			JSONObject DateTime = CommonUtil.getDateTime();
			paymentVO.setDate((String) DateTime.get((String) Constants.DATE));
			paymentVO.setTime((String) DateTime.get((String) Constants.TIME));
			paymentVO.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
			
			paymentVO.setRRN(CommonUtil.getRRN(paymentVO.getDate(), paymentVO.getTime(), paymentVO.getStan()));
			
			if(inq.getRequest_id() == null || inq.getRequest_id().trim().isEmpty() == true){
				paymentVO.setReqId(paymentVO.getRRN());
			}else{
				paymentVO.setReqId(inq.getRequest_id());
			}
			if(inq.getRev_amt() != null && inq.getRev_amt() != 0.0d){
				paymentVO.setRevAmt(inq.getRev_amt());
			}
			aatmaRequestsUtil.processPayment(paymentVO, uautDAO);
			log.info("__" + paymentVO.toString());
			ArrayList<String> arrL = new ArrayList<String>();
			arrL.add(inq.getIndex());
			arrL.add(paymentVO.getResponseCode());
			inq.setResp_code(paymentVO.getResponseCode());
			inq.setResp_msg(paymentVO.getResponseMsg());
			if (paymentVO.getResponseCode().equals("0000")) {
				arrL.add("Reversal Successful");
				arrL.add("hide");
			} else if(paymentVO.getResponseCode().equals("9095")) {
				arrL.add(paymentVO.getResponseMsg());
				arrL.add("reverse");
			} else {
				arrL.add(paymentVO.getResponseMsg());
				arrL.add("reverse");
			}
			reveDTO.getSuccessArr().add(arrL);
		}
		reveDTO.setRespCode("0000");
		reveDTO.setRespMsg("Success");
		return reveDTO;
	}
}

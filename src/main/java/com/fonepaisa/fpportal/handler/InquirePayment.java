package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PaymentDetail;
import com.fonepaisa.fpportal.dto.PaymentInquireDTO;
import com.fonepaisa.fpportal.dto.WalletTranInqDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.fpportal.util.JSONValidator;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("inquirePayment")
public class InquirePayment implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(InquirePayment.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("InquirePayment : Create Auth Object");
		PaymentInquireDTO paymentInquireDto=(PaymentInquireDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		/*
		 * Signature inputs. 
		 * id|merchant_id|invoice|
		 * */
		authorizeMessageVO.setInstnId(paymentInquireDto.getId());
		authorizeMessageVO.setUserId("");
		
		
		String hashInput=paymentInquireDto.getId()+Constants.HASH_DELIMITER;
		hashInput+=paymentInquireDto.getMerchant_id()+Constants.HASH_DELIMITER;
		hashInput+=paymentInquireDto.getInvoice()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setMsgHash(paymentInquireDto.getSign());
		authorizeMessageVO.setHashInput(hashInput);
		log.info("InquirePayment : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("InquirePayment : start validation");
		PaymentInquireDTO paymentInquireDto=(PaymentInquireDTO)ioMessage;
		
		paymentInquireDto.setVer("1.0");
		
		if (paymentInquireDto.getSign()== null || paymentInquireDto.getSign().trim().isEmpty()){
			throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
		}
		if (paymentInquireDto.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
			throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
		}
		if (paymentInquireDto.getId() == null || paymentInquireDto.getId().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (paymentInquireDto.getId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (paymentInquireDto.getPayment_reference() == null){
			paymentInquireDto.setPayment_reference("");
		}
		if (paymentInquireDto.getInvoice() == null){
			paymentInquireDto.setInvoice("");
		}
		if (paymentInquireDto.getPayment_reference().length() > TypeConstants.PAYMENT_REF_LENGTH)	{
			throw new PortalException(PortalException.INVALID_PAYMENT_REFERENCE);
		}
		if(paymentInquireDto.getInvoice().length() > TypeConstants.REFNUM_LENGTH){
			throw new PortalException(PortalException.INVALID_INVOICE);
		}
		if (paymentInquireDto.getPayment_reference().isEmpty() == false && paymentInquireDto.getInvoice().isEmpty()==false){
			throw new PortalException(PortalException.PROVIDE_EITHER_INVOICE_OR_PAYMENT_REFERENCE);
		}
		
		paymentInquireDto.setError("");
		paymentInquireDto.setError_msg("");

		log.info("InquirePayment : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("InquirePayment: start process");
		PaymentInquireDTO paymentInquireDto=(PaymentInquireDTO)ioMessage;
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVO = new ProcessPaymentVO();
		processPaymentVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
		if(paymentInquireDto.getDevice_id() == null || paymentInquireDto.getDevice_id().equals("")) {
			processPaymentVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
		}else{
			processPaymentVO.setAcquiringDevice(paymentInquireDto.getDevice_id().trim());
		}		
		if(paymentInquireDto.getDevice_type() == null || paymentInquireDto.getDevice_type().equals("")) {
			processPaymentVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		}else{
			processPaymentVO.setOrigDeviceType(paymentInquireDto.getDevice_type().trim());
		}
		processPaymentVO.setDate("");
		processPaymentVO.setTime("");
		processPaymentVO.setStan("");
		processPaymentVO.setRRN("");
		processPaymentVO.setResponseCode("");
		processPaymentVO.setResponseMsg("");

		/*Copy from WalletTransfer to Process Payment */
		processPaymentVO.setTxnType(AATMAConstants.INQUIRE_PAYMENT);
		if(CommonUtil.isSet(paymentInquireDto.getMerchant_id())){
			processPaymentVO.setInstnId(paymentInquireDto.getMerchant_id());
		}else{
			processPaymentVO.setInstnId(paymentInquireDto.getId());
		}
		processPaymentVO.setPaymentReference(paymentInquireDto.getPayment_reference());
		processPaymentVO.setReference(paymentInquireDto.getInvoice());
		log.info("__"+processPaymentVO.toString());
		
		aatmaRequestsUtil.processPayment(processPaymentVO, uautDAO);
		paymentInquireDto.setAddnl_detail(processPaymentVO.getAddnlInfo());
		paymentInquireDto.setPayment_reference(processPaymentVO.getPaymentReference());
		paymentInquireDto.setInvoice(processPaymentVO.getReference());
		paymentInquireDto.setPayment_rev_reference(processPaymentVO.getRevReference());
		paymentInquireDto.setError(processPaymentVO.getResponseCode());
		paymentInquireDto.setError_msg(processPaymentVO.getResponseMsg());
		paymentInquireDto.setInvoice_amt(processPaymentVO.getInvoiceAmt());
		paymentInquireDto.setFee(processPaymentVO.getFee());
		paymentInquireDto.setError_msg(processPaymentVO.getResponseMsg());
		paymentInquireDto.setStatus(processPaymentVO.getStatus());
		paymentInquireDto.setAmount(processPaymentVO.getTotal());
		ArrayList<PaymentDetail> payment_details = new ArrayList<PaymentDetail>();
		/*TODO Need to fix the constants */
		log.info("Fetch payment detail"+paymentInquireDto.getStatus());
		if (paymentInquireDto.getStatus() == 'C' || paymentInquireDto.getStatus() == 'N'|| paymentInquireDto.getStatus() == 'P' || paymentInquireDto.getStatus() == 'R'){
			log.info("Fetch payment detail"+paymentInquireDto.getStatus());
			if(processPaymentVO.getPayerList() != null && processPaymentVO.getPayerList().size() > 0 ){
				for(int i=0;i<processPaymentVO.getPayerList().size();i++){
					PayerDetailsVO payer_detail = processPaymentVO.getPayerList().get(i);
					PaymentDetail payment_detail = new PaymentDetail();
					payment_detail.setPayment_amt(payer_detail.getAmt());
					payment_detail.setPayment_type(new JSONValidator().getSourceOfFund(payer_detail.getAddressType()));
					payment_detail.setPayment_detail(payer_detail.getAddress());
					paymentInquireDto.setPayment_date(payer_detail.getPayment_date()); //TODO - Needs refactoring
					payment_details.add(payment_detail);
				}
			}	
		}
		paymentInquireDto.setPayment_details(payment_details);
		log.info("DATA AFTER INQUIRE PAYMENT"+paymentInquireDto);
		log.info("InquirePayment : completed process");
		return paymentInquireDto;
		
	}

}

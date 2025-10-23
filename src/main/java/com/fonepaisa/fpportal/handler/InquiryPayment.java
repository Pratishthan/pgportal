package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PaymentInquiryDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("inquiryPayment")
public class InquiryPayment implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(InquiryPayment.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("InquiryPayment : Create Auth Object");
		PaymentInquiryDTO paymentInquiryDto=(PaymentInquiryDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		/*
		 * Signature inputs. 
		 * id|merchant_id|invoice|
		 * */
		authorizeMessageVO.setInstnId(paymentInquiryDto.getInstnId());
		authorizeMessageVO.setUserId(paymentInquiryDto.getUserId());
		authorizeMessageVO.setToken(paymentInquiryDto.getToken());
		
		
		String hashInput=paymentInquiryDto.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=paymentInquiryDto.getUserId()+Constants.HASH_DELIMITER;
		hashInput+=paymentInquiryDto.getInvoiceAmt();
		authorizeMessageVO.setHashInput(hashInput);
		log.info("InquiryPayment : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("InquiryPayment : start validation");
		PaymentInquiryDTO paymentInquiryDto=(PaymentInquiryDTO)ioMessage;
		
		paymentInquiryDto.setVer("1.0");
		
		if (paymentInquiryDto.getInstnId() == null || paymentInquiryDto.getInstnId().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (paymentInquiryDto.getInstnId() != null && paymentInquiryDto.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (paymentInquiryDto.getPaymentReference() == null){
			paymentInquiryDto.setPaymentReference("");
		}
		if (paymentInquiryDto.getInvoiceAmt() == null){
			paymentInquiryDto.setInvoiceAmt("0.0");
		}
		if (paymentInquiryDto.getPaymentReference() != null && paymentInquiryDto.getPaymentReference().length() > TypeConstants.PAYMENT_REF_LENGTH)	{
			throw new PortalException(PortalException.INVALID_PAYMENT_REFERENCE);
		}
		if(paymentInquiryDto.getInvoiceId() != null && paymentInquiryDto.getInvoiceId().length() > TypeConstants.REFNUM_LENGTH){
			throw new PortalException(PortalException.INVALID_INVOICE);
		}
		paymentInquiryDto.setRespCode("");
		paymentInquiryDto.setRespMsg("");

		log.info("InquiryPayment : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("InquiryPayment: start process");
		PaymentInquiryDTO paymentInquiryDto=(PaymentInquiryDTO)ioMessage;
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVO = new ProcessPaymentVO();
		processPaymentVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
		processPaymentVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
		if(paymentInquiryDto.getDeviceId() == null || paymentInquiryDto.getDeviceId().equals("")) {
				processPaymentVO.setOrigDeviceId("");
		}else{
			processPaymentVO.setOrigDeviceId(paymentInquiryDto.getDeviceId().trim());
		}	
				
		if(paymentInquiryDto.getDeviceType() == null || paymentInquiryDto.getDeviceType().equals("")) {
			processPaymentVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		}else{
			processPaymentVO.setOrigDeviceType(paymentInquiryDto.getDeviceType().trim());
		}
		PayeeDetailsVO payeeDet = new PayeeDetailsVO();
		payeeDet.setAddressType("M");
		payeeDet.setAddress(paymentInquiryDto.getInstnId());
		payeeDet.setAmt(Double.parseDouble(paymentInquiryDto.getInvoiceAmt()));
		if(paymentInquiryDto.getDate() == null || paymentInquiryDto.getDate().equals("")) {
			processPaymentVO.setDate("");
		}else{
			processPaymentVO.setDate(paymentInquiryDto.getDate());
		}
		if(paymentInquiryDto.getTime() == null || paymentInquiryDto.getTime().equals("")) {
			processPaymentVO.setTime("");
		}else{
			processPaymentVO.setTime(paymentInquiryDto.getTime());
		}
		if(paymentInquiryDto.getStan() == null || paymentInquiryDto.getStan().equals("")) {
			processPaymentVO.setStan("");
		}else{
			processPaymentVO.setStan(paymentInquiryDto.getStan());
		}
		if(paymentInquiryDto.getRRN() == null || paymentInquiryDto.getRRN().equals("")) {
			processPaymentVO.setRRN("");
		}else{
			processPaymentVO.setRRN(paymentInquiryDto.getRRN());
		}
		processPaymentVO.setResponseCode("");
		processPaymentVO.setResponseMsg("");

		/*Copy from WalletTransfer to Process Payment */
		processPaymentVO.setTxnType(AATMAConstants.INQUIRE_PAYMENT);
		processPaymentVO.setUserId(paymentInquiryDto.getUserId());
		processPaymentVO.setToken(paymentInquiryDto.getToken());
		processPaymentVO.setInvoiceAmt(Double.parseDouble(paymentInquiryDto.getInvoiceAmt()));
		processPaymentVO.setInstnId(paymentInquiryDto.getInstnId());
		processPaymentVO.setPaymentReference(paymentInquiryDto.getPaymentReference());
		processPaymentVO.setReference(paymentInquiryDto.getInvoiceId());
		log.info("__"+processPaymentVO.toString());
		
		aatmaRequestsUtil.processPayment(processPaymentVO, uautDAO);
		paymentInquiryDto.setInvoice_amt(processPaymentVO.getInvoiceAmt());
		paymentInquiryDto.setFee(processPaymentVO.getFee());
		paymentInquiryDto.setAddnlInfo(processPaymentVO.getAddnlInfo());
		paymentInquiryDto.setPaymentReference(processPaymentVO.getPaymentReference());
		paymentInquiryDto.setInvoiceId(processPaymentVO.getReference());
		paymentInquiryDto.setStatus(processPaymentVO.getStatus());
		paymentInquiryDto.setRespCode(processPaymentVO.getResponseCode());
		paymentInquiryDto.setRespMsg(processPaymentVO.getResponseMsg());
		paymentInquiryDto.setTotal(processPaymentVO.getTotal());
        paymentInquiryDto.setResendMessageData(processPaymentVO.getResendMessageData());
		log.info("InquiryPayment : completed process");
		return paymentInquiryDto;
		
	}

}

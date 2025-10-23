package com.fonepaisa.fpportal.handler;

import java.text.ParseException;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PaymentRefundDTO;
import com.fonepaisa.fpportal.dto.PaymentRefundDTO;
import com.fonepaisa.fpportal.dto.WalletTranInqDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("refundPayment")
public class RefundPayment implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(RefundPayment.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("RefundPayment : Create Auth Object");
		PaymentRefundDTO paymentRefundDto=(PaymentRefundDTO)ioMessage;
		
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		
		/*
		 * Signature inputs. 
		 * id|merchant_id|invoice|
		 * */
		authorizeMessageVO.setInstnId(paymentRefundDto.getId());
		authorizeMessageVO.setUserId("");
		
		String hashInput=paymentRefundDto.getId()+Constants.HASH_DELIMITER;
		hashInput+=paymentRefundDto.getMerchant_id()+Constants.HASH_DELIMITER;
		hashInput+=paymentRefundDto.getInvoice()+Constants.HASH_DELIMITER;
		hashInput+=CommonUtil.decimalString(paymentRefundDto.getAmt())+Constants.HASH_DELIMITER;
		authorizeMessageVO.setMsgHash(paymentRefundDto.getSign());
		authorizeMessageVO.setHashInput(hashInput);
		log.info("RefundPayment : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("RefundPayment : start validation");
		PaymentRefundDTO paymentRefundDto=(PaymentRefundDTO)ioMessage;
		
		paymentRefundDto.setVer("1.0");
		
		if (paymentRefundDto.getSign()== null || paymentRefundDto.getSign().trim().isEmpty()){
			throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
		}
		if (paymentRefundDto.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
			throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
		}
		if (paymentRefundDto.getId() == null || paymentRefundDto.getId().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (paymentRefundDto.getId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (paymentRefundDto.getPayment_reference() == null){
			paymentRefundDto.setPayment_reference("");
		}
		if (paymentRefundDto.getInvoice() == null){
			paymentRefundDto.setInvoice("");
		}
		if (paymentRefundDto.getReq_id() == null || paymentRefundDto.getReq_id().trim().isEmpty()== true){
			throw new PortalException(PortalException.REQUEST_ID_MANDATORY);
		}
		if (paymentRefundDto.getReq_id().length() > TypeConstants.REQ_ID_LENGTH){
			throw new PortalException(PortalException.INVALID_REQUEST_ID);
		}
		if (paymentRefundDto.getPayment_reference().length() > TypeConstants.PAYMENT_REF_LENGTH)	{
			throw new PortalException(PortalException.INVALID_PAYMENT_REFERENCE);
		}
		if(paymentRefundDto.getInvoice().length() > TypeConstants.REFNUM_LENGTH){
			throw new PortalException(PortalException.INVALID_INVOICE);
		}
		if (paymentRefundDto.getPayment_reference().isEmpty() == false && paymentRefundDto.getInvoice().isEmpty()==false){
			throw new PortalException(PortalException.PROVIDE_EITHER_INVOICE_OR_PAYMENT_REFERENCE);
		}
		if (paymentRefundDto.getAmt() <= 0.0 ){
			throw new PortalException(PortalException.REFUND_AMOUNT_IS_MANDATORY);
		}
		
		paymentRefundDto.setError("");
		paymentRefundDto.setError_msg("");

		log.info("RefundPayment : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("RefundPayment: start process");
		PaymentRefundDTO paymentRefundDto=(PaymentRefundDTO)ioMessage;
		
		//This is temporary solution.
		if(uautDAO.check_allowed_split_payment(paymentRefundDto.getId())){
			paymentRefundDto.setError("7556");
			paymentRefundDto.setError_msg("Refund cannot be performed on this transaction, please contact fonePaisa.");
			return paymentRefundDto;
		}
		
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVO = new ProcessPaymentVO();
		processPaymentVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
		if(processPaymentVO.getAcquiringDevice().equals("")) {
			processPaymentVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
		}		
		if(processPaymentVO.getOrigDeviceType().equals("")) {
			processPaymentVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		}
		JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		if(processPaymentVO.getDate().equals("")) {
			processPaymentVO.setDate(date);
		}
		if(processPaymentVO.getTime().equals("")) {
			processPaymentVO.setTime(time);
		}
		if(processPaymentVO.getStan().equals("")) {
			processPaymentVO.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
		}
		processPaymentVO.setRRN(CommonUtil.getRRN(processPaymentVO.getDate(), processPaymentVO.getTime(), processPaymentVO.getStan()));
		processPaymentVO.setResponseCode("");
		processPaymentVO.setResponseMsg("");

		/*Copy from WalletTransfer to Process Payment */
		processPaymentVO.setTxnType(AATMAConstants.REVERSE_TRANSACTION);
		processPaymentVO.setInstnId(paymentRefundDto.getId());
		processPaymentVO.setPaymentReference(paymentRefundDto.getPayment_reference());
		processPaymentVO.setReference(paymentRefundDto.getInvoice());
		processPaymentVO.setRevAmt(paymentRefundDto.getAmt());
		processPaymentVO.setReqId(paymentRefundDto.getReq_id());
		
		log.info("__"+processPaymentVO.toString());
		
		aatmaRequestsUtil.processPayment(processPaymentVO, uautDAO);
		paymentRefundDto.setAddnl_detail(processPaymentVO.getAddnlInfo());
		paymentRefundDto.setPayment_reference(processPaymentVO.getPaymentReference());
		paymentRefundDto.setInvoice(processPaymentVO.getReference());
		paymentRefundDto.setPayment_rev_reference(processPaymentVO.getRevReference());
		paymentRefundDto.setStatus(processPaymentVO.getStatus());
		paymentRefundDto.setAmt(processPaymentVO.getRevAmt());
		paymentRefundDto.setRevd_amt(processPaymentVO.getRevdAmt());
		paymentRefundDto.setError(processPaymentVO.getResponseCode());
		paymentRefundDto.setError_msg(processPaymentVO.getResponseMsg());
		log.info("RefundPayment : completed process");
		return paymentRefundDto;
		
	}

}

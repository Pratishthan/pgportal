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
import com.fonepaisa.fpportal.dto.PaymentCancelDTO;
import com.fonepaisa.fpportal.dto.WalletTranInqDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("cancelPayment")
public class CancelPayment implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(CancelPayment.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("CancelPayment : Create Auth Object");
		PaymentCancelDTO paymentCancelDto=(PaymentCancelDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		/*
		 * Signature inputs. 
		 * id|merchant_id|invoice|
		 * */
		authorizeMessageVO.setInstnId(paymentCancelDto.getId());
		authorizeMessageVO.setUserId("");
		
		
		String hashInput=paymentCancelDto.getId()+Constants.HASH_DELIMITER;
		hashInput+=paymentCancelDto.getMerchant_id()+Constants.HASH_DELIMITER;
		hashInput+=paymentCancelDto.getInvoice()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setMsgHash(paymentCancelDto.getSign());
		authorizeMessageVO.setHashInput(hashInput);
		log.info("CancelPayment : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("CancelPayment : start validation");
		PaymentCancelDTO paymentCancelDto=(PaymentCancelDTO)ioMessage;
		
		paymentCancelDto.setVer("1.0");
		
		if (paymentCancelDto.getSign()== null || paymentCancelDto.getSign().trim().isEmpty()){
			throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
		}
		if (paymentCancelDto.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
			throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
		}
		if (paymentCancelDto.getId() == null || paymentCancelDto.getId().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (paymentCancelDto.getId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (paymentCancelDto.getPayment_reference() == null){
			paymentCancelDto.setPayment_reference("");
		}
		if (paymentCancelDto.getInvoice() == null){
			paymentCancelDto.setInvoice("");
		}
		if (paymentCancelDto.getPayment_reference().length() > TypeConstants.PAYMENT_REF_LENGTH)	{
			throw new PortalException(PortalException.INVALID_PAYMENT_REFERENCE);
		}
		if(paymentCancelDto.getInvoice().length() > TypeConstants.REFNUM_LENGTH){
			throw new PortalException(PortalException.INVALID_INVOICE);
		}
		if (paymentCancelDto.getPayment_reference().isEmpty() == false && paymentCancelDto.getInvoice().isEmpty()==false){
			throw new PortalException(PortalException.PROVIDE_EITHER_INVOICE_OR_PAYMENT_REFERENCE);
		}
		
		paymentCancelDto.setError("");
		paymentCancelDto.setError_msg("");

		log.info("CancelPayment : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("CancelPayment: start process");
		PaymentCancelDTO paymentCancelDto = (PaymentCancelDTO)ioMessage;
		
		//This is temporary 
		if(uautDAO.check_allowed_split_payment(paymentCancelDto.getMerchant_id())){
			paymentCancelDto.setError("7556");
			paymentCancelDto.setError_msg("Cancel cannot be performed on this transaction, please contact fonePaisa.");
			return paymentCancelDto;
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
		processPaymentVO.setInstnId(paymentCancelDto.getId());
		processPaymentVO.setPaymentReference(paymentCancelDto.getPayment_reference());
		processPaymentVO.setReference(paymentCancelDto.getInvoice());
		log.info("__"+processPaymentVO.toString());
		
		aatmaRequestsUtil.processPayment(processPaymentVO, uautDAO);
		paymentCancelDto.setAddnl_detail(processPaymentVO.getAddnlInfo());
		paymentCancelDto.setPayment_reference(processPaymentVO.getPaymentReference());
		paymentCancelDto.setInvoice(processPaymentVO.getReference());
		paymentCancelDto.setPayment_rev_reference(processPaymentVO.getRevReference());
		paymentCancelDto.setStatus(processPaymentVO.getStatus());
		paymentCancelDto.setError(processPaymentVO.getResponseCode());
		paymentCancelDto.setError_msg(processPaymentVO.getResponseMsg());
		log.info("CancelPayment : completed process");
		return paymentCancelDto;
		
	}

}

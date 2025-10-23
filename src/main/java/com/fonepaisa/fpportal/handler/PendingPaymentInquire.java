package com.fonepaisa.fpportal.handler;

import java.security.GeneralSecurityException;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.TransactionInquireDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("pendingPaymentInquire")
public class PendingPaymentInquire implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	private static final String REQ_TYPE_INQUIRY = "inquiry";
	private static final String REQ_TYPE_PAYMENT = "payment";

	static Logger log = Logger.getLogger(PendingPaymentInquire.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		return null;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("PendingPaymentInquire : start validation");

		ProcessPaymentVO processPaymentVO= (ProcessPaymentVO)ioMessage;
		processPaymentVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
		

		if (!CommonUtil.isSet(processPaymentVO.getPaymentReference())){
			if (!CommonUtil.isSet(processPaymentVO.getShortPaymentReference())){
				if (!CommonUtil.isSet(processPaymentVO.getReference())){
					throw new PortalException(PortalException.REFERENCE_FOR_INQUIRE_NOT_PROVIDED);
				}
			}
		}
		// Validate msg type
		// Validate date
		// Validate time
		processPaymentVO.setResponseCode("");
		processPaymentVO.setResponseMsg("");;		
		log.info("PendingPaymentInquire : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Transaction Inquire : start process");
		
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = (ProcessPaymentVO)ioMessage;
		/*Copy from WalletTransfer to Process Payment */
		processPaymentVo.setTxnType(AATMAConstants.INQUIRE_PAYMENT);
		processPaymentVo.setOrigDeviceId("");
		processPaymentVo.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		processPaymentVo.setToken("");
		if(CommonUtil.isSet(processPaymentVo.getReqInstnId())){
			processPaymentVo.setInstnId(processPaymentVo.getReqInstnId());
		}else{
			processPaymentVo.setInstnId("");
		}
		processPaymentVo.setFmtUserId("");
		processPaymentVo.setNote("");	
		processPaymentVo.setTransferAmt(0.00);
		processPaymentVo.setTotal(0.00);
		processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
		
		/*As this functionality is used to enquiry payment status from invoice module, 
		 * adding an extra condition to return the processPaymentVO object if the intent is only to inquire*/
		if(CommonUtil.isSet(processPaymentVo.getReqType()) && REQ_TYPE_INQUIRY.equals(processPaymentVo.getReqType())) {
			return processPaymentVo;
		}
		
		if (processPaymentVo.getStatus() != AATMAConstants.INITIATED){
			throw new PortalException(PortalException.INVALID_PAYMENT_REFERENCE);
		}
		log.info("Transaction Inquire : completed process");
		return processPaymentVo;

	}

}

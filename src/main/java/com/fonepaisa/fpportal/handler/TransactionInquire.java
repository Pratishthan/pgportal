package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.TransactionInquireDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("transactionInquire")
public class TransactionInquire implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(TransactionInquire.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("TransactionInquire : Create Auth Object");
		TransactionInquireDTO transactionInquireDTO= (TransactionInquireDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(transactionInquireDTO.getInstn_id());
		authorizeMessageVO.setUserId(transactionInquireDTO.getUser_id());
		authorizeMessageVO.setDeviceType(transactionInquireDTO.getDevice_type());
		authorizeMessageVO.setDeviceId(transactionInquireDTO.getDevice_id());
		authorizeMessageVO.setToken(transactionInquireDTO.getToken());
		authorizeMessageVO.setMsgHash(transactionInquireDTO.getMsg_hash());

		String hashInput=transactionInquireDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=transactionInquireDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=transactionInquireDTO.getUser_id()+Constants.HASH_DELIMITER;
		hashInput+=transactionInquireDTO.getRef_num()+Constants.HASH_DELIMITER;
		hashInput+=transactionInquireDTO.getFp_ref_num()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setHashInput(hashInput);
		log.info("TransactionInquire : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("TransactionInquire : start validation");

		TransactionInquireDTO transactionInquireDTO= (TransactionInquireDTO)ioMessage;

		transactionInquireDTO.setVer("1.0");

		if (transactionInquireDTO.getMsg_type().length() > TypeConstants.MSG_TYPE_LENGTH){
			throw new PortalException(PortalException.MSG_TYPE_LENGTH_INVALID);
		}

		if (transactionInquireDTO.getToken() == null){
			transactionInquireDTO.setToken("");
		}
		if (transactionInquireDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		} 

		if (transactionInquireDTO.getMsg_hash() == null || transactionInquireDTO.getMsg_hash().trim().isEmpty()){
			throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
		}
		if (transactionInquireDTO.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
			throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
		}
		log.info("Transaction Inquiry : Institution check");
		if (transactionInquireDTO.getInstn_id() == null || transactionInquireDTO.getInstn_id().trim().isEmpty()){
			log.info("Transaction Inquiry : Institution ID IS MANDATORY");
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (transactionInquireDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (transactionInquireDTO.getUser_id() == null ){
			transactionInquireDTO.setUser_id("");
		}
		if (transactionInquireDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (transactionInquireDTO.getDevice_type() == null ){
			transactionInquireDTO.setDevice_type("");
		}
		if (transactionInquireDTO.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (transactionInquireDTO.getDevice_id() == null ){
			transactionInquireDTO.setDevice_id("");
		}
		if (transactionInquireDTO.getDevice_id().length()> TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
		if (transactionInquireDTO.getRef_num() == null || transactionInquireDTO.getRef_num().trim().isEmpty()){
			if (transactionInquireDTO.getFp_ref_num() == null || transactionInquireDTO.getFp_ref_num().trim().isEmpty()){
				if (transactionInquireDTO.getShort_fp_ref_num() == null || transactionInquireDTO.getShort_fp_ref_num().trim().isEmpty()){
					throw new PortalException(PortalException.REFERENCE_FOR_INQUIRE_NOT_PROVIDED);
				}
			}
		}
		// Validate msg type
		// Validate date
		// Validate time
		transactionInquireDTO.setRev_fp_ref_num("");;
		transactionInquireDTO.setResp_code("");
		transactionInquireDTO.setResp_msg("");		
		log.info("Transaction Inquire : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Transaction Inquire : start process");
		TransactionInquireDTO transactionInquireDTO= (TransactionInquireDTO)ioMessage;
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = new ProcessPaymentVO();
		/*Copy from WalletTransfer to Process Payment */
		processPaymentVo.setMsgType(transactionInquireDTO.getMsg_type());
		processPaymentVo.setTxnType(AATMAConstants.INQUIRE_PAYMENT);
		processPaymentVo.setOrigDeviceId(transactionInquireDTO.getDevice_id());
		processPaymentVo.setOrigDeviceType(transactionInquireDTO.getDevice_type());
		processPaymentVo.setToken(transactionInquireDTO.getToken());
		processPaymentVo.setInstnId(transactionInquireDTO.getInstn_id());
		processPaymentVo.setFmtUserId(transactionInquireDTO.getUser_id());
		processPaymentVo.setNote("");	
		processPaymentVo.setTransferAmt(0.00);
		processPaymentVo.setTotal(0.00);
		processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		processPaymentVo.setReference(transactionInquireDTO.getRef_num());
		processPaymentVo.setPaymentReference(transactionInquireDTO.getFp_ref_num());
		processPaymentVo.setShortPaymentReference(transactionInquireDTO.getShort_fp_ref_num());
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);

		
		
		transactionInquireDTO.setRev_fp_ref_num(processPaymentVo.getRevReference());
		transactionInquireDTO.setResp_code(processPaymentVo.getResponseCode());
		transactionInquireDTO.setResp_msg(processPaymentVo.getResponseMsg());
		transactionInquireDTO.setStatus(processPaymentVo.getStatus());
		
		log.info("Transaction Inquire : completed process");
		return transactionInquireDTO;
	}

}

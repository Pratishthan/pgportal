package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PayeeDetailDTO;
import com.fonepaisa.fpportal.dto.PayerDetailDTO;
import com.fonepaisa.fpportal.dto.TransactionReverseDTO;
import com.fonepaisa.fpportal.dto.WalletBalInqDTO;
import com.fonepaisa.fpportal.dto.WalletCashOutDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("transactionReverse")
public class TransactionReverse implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(TransactionReverse.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("TransactionReverse : Create Auth Object");
		TransactionReverseDTO transactionReverseDTO= (TransactionReverseDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(transactionReverseDTO.getInstn_id());
		authorizeMessageVO.setUserId(transactionReverseDTO.getUser_id());
		authorizeMessageVO.setDeviceType(transactionReverseDTO.getDevice_type());
		authorizeMessageVO.setDeviceId(transactionReverseDTO.getDevice_id());
		authorizeMessageVO.setToken(transactionReverseDTO.getToken());
		authorizeMessageVO.setMsgHash(transactionReverseDTO.getMsg_hash());
		
		String hashInput=transactionReverseDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=transactionReverseDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=transactionReverseDTO.getUser_id()+Constants.HASH_DELIMITER;
		hashInput+=transactionReverseDTO.getRef_num()+Constants.HASH_DELIMITER;
		hashInput+=transactionReverseDTO.getFp_ref_num()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setHashInput(hashInput);
		log.info("TransactionReverse : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("TransactionReverse : start validation");
		
		TransactionReverseDTO transactionReverseDTO= (TransactionReverseDTO)ioMessage;
		
		transactionReverseDTO.setVer("1.0");
	
		if (transactionReverseDTO.getMsg_type().length() > TypeConstants.MSG_TYPE_LENGTH){
			throw new PortalException(PortalException.MSG_TYPE_LENGTH_INVALID);
		}
	
		if (transactionReverseDTO.getToken() == null){
			transactionReverseDTO.setToken("");
		}
		if (transactionReverseDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		} 
		if (transactionReverseDTO.getDate() == null || transactionReverseDTO.getDate().trim().isEmpty()){
			throw new PortalException(PortalException.DATE_MANDATORY);
		}
		if (transactionReverseDTO.getDate().length()!=TypeConstants.DATE_LENGTH){
			throw new PortalException(PortalException.DATE_LENGTH_INVALID);
		}
		
		if (transactionReverseDTO.getTime() == null || transactionReverseDTO.getTime().trim().isEmpty()){
			throw new PortalException(PortalException.TIME_MANDATORY);
		}
		if (transactionReverseDTO.getTime().length()!=TypeConstants.TIME_LENGTH){
			throw new PortalException(PortalException.TIME_LENGTH_INVALID);
		}
		if (transactionReverseDTO.getMsg_hash() == null || transactionReverseDTO.getMsg_hash().trim().isEmpty()){
			throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
		}
		if (transactionReverseDTO.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
			throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
		}
		log.info("WalletGetBalance : Institution check");
		if (transactionReverseDTO.getInstn_id() == null || transactionReverseDTO.getInstn_id().trim().isEmpty()){
			log.info("WalletGetBalance : Institution ID IS MANDATORY");
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (transactionReverseDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (transactionReverseDTO.getUser_id() == null ){
			transactionReverseDTO.setUser_id("");
		}
		if (transactionReverseDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (transactionReverseDTO.getDevice_type() == null ){
			transactionReverseDTO.setDevice_type("");
		}
		if (transactionReverseDTO.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (transactionReverseDTO.getDevice_id() == null ){
			transactionReverseDTO.setDevice_id("");
		}
		if (transactionReverseDTO.getDevice_id().length()> TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
		if (transactionReverseDTO.getRef_num() == null || transactionReverseDTO.getRef_num().trim().isEmpty()){
			if (transactionReverseDTO.getFp_ref_num() == null || transactionReverseDTO.getFp_ref_num().trim().isEmpty()){
				throw new PortalException(PortalException.REFERENCE_FOR_REVERESAL_NOT_PROVIDED);
			}
		}
		// Validate msg type
		// Validate date
		// Validate time
		transactionReverseDTO.setRev_fp_ref_num("");;
		transactionReverseDTO.setResp_code("");
		transactionReverseDTO.setResp_msg("");		
		log.info("Transaction Reverse : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Transaction Reverse : start process");
		TransactionReverseDTO transactionReverseDTO= (TransactionReverseDTO)ioMessage;
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = new ProcessPaymentVO();
		/*Copy from WalletTransfer to Process Payment */
		processPaymentVo.setMsgType(transactionReverseDTO.getMsg_type());
		processPaymentVo.setTxnType(AATMAConstants.REVERSE_TRANSACTION);
		processPaymentVo.setDate(transactionReverseDTO.getDate());
		processPaymentVo.setTime(transactionReverseDTO.getTime());
		String stan = uautDAO.getStan();
		String RRN=CommonUtil.getRRN(transactionReverseDTO.getDate(),transactionReverseDTO.getTime(),stan);
		processPaymentVo.setStan(stan);
		processPaymentVo.setRRN(RRN);
		processPaymentVo.setOrigDeviceId(transactionReverseDTO.getDevice_id());
		processPaymentVo.setOrigDeviceType(transactionReverseDTO.getDevice_type());
		processPaymentVo.setToken(transactionReverseDTO.getToken());
		processPaymentVo.setInstnId(transactionReverseDTO.getInstn_id());
		processPaymentVo.setFmtUserId(transactionReverseDTO.getUser_id());
		processPaymentVo.setNote("");	
		processPaymentVo.setTransferAmt(0.00);
		processPaymentVo.setTotal(0.00);
		processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		
		processPaymentVo.setReference(transactionReverseDTO.getRef_num());
		processPaymentVo.setPaymentReference(transactionReverseDTO.getFp_ref_num());

		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
		
		/*Copy from Process Payment to Wallet Transfer*/
		transactionReverseDTO.setRev_fp_ref_num(processPaymentVo.getRevReference());
		transactionReverseDTO.setResp_code(processPaymentVo.getResponseCode());
		transactionReverseDTO.setResp_msg(processPaymentVo.getResponseMsg());
		log.info("Transaction Reverse : completed process");
		return transactionReverseDTO;
	}

}

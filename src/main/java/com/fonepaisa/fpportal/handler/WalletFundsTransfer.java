package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PayeeDetailDTO;
import com.fonepaisa.fpportal.dto.PayerDetailDTO;
import com.fonepaisa.fpportal.dto.WalletTransferDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

public class WalletFundsTransfer implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(WalletFundsTransfer.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("WalletFundsTransfer : Create Auth Object");
		WalletTransferDTO walletTransferDTO= (WalletTransferDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(walletTransferDTO.getInstn_id());
		authorizeMessageVO.setUserId(walletTransferDTO.getUser_id());
		authorizeMessageVO.setDeviceType(walletTransferDTO.getDevice_type());
		authorizeMessageVO.setDeviceId(walletTransferDTO.getDevice_id());
		authorizeMessageVO.setToken(walletTransferDTO.getToken());
		authorizeMessageVO.setMsgHash(walletTransferDTO.getMsg_hash());
		
		String hashInput=walletTransferDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=walletTransferDTO.getMsg_type()+Constants.HASH_DELIMITER;
		hashInput+=walletTransferDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=walletTransferDTO.getUser_id()+Constants.HASH_DELIMITER;
		hashInput+=CommonUtil.decimalString(walletTransferDTO.getTotal_amt())+Constants.HASH_DELIMITER;
		hashInput+=walletTransferDTO.getRef_num()+Constants.HASH_DELIMITER;
		
		Iterator <PayeeDetailDTO> payeeDetailItr=walletTransferDTO.getPayee_list().iterator();
		while(payeeDetailItr.hasNext()){
			PayeeDetailDTO payeeDetailDTO = payeeDetailItr.next();
			hashInput+=payeeDetailDTO.getAccount_id()+Constants.HASH_DELIMITER;
			hashInput+=CommonUtil.decimalString(payeeDetailDTO.getCredit_amt())+Constants.HASH_DELIMITER;
		}
		Iterator <PayerDetailDTO> payerDetailItr=walletTransferDTO.getPayer_list().iterator();
		while(payerDetailItr.hasNext()){
			PayerDetailDTO payerDetailDTO = payerDetailItr.next();
			hashInput+=payerDetailDTO.getAccount_id()+Constants.HASH_DELIMITER;
			hashInput+=CommonUtil.decimalString(payerDetailDTO.getDebit_amt())+Constants.HASH_DELIMITER;
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("WalletFundsTransfer : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("WalletFundsTransfer : start validation");
		WalletTransferDTO walletTransferDTO= (WalletTransferDTO)ioMessage;
		
		
		walletTransferDTO.setVer("1.0");
		if (walletTransferDTO.getMsg_type() == null || walletTransferDTO.getMsg_type().trim().isEmpty()){
			throw new PortalException(PortalException.MSG_TYPE_MANDATORY);
		}
		
		if (walletTransferDTO.getMsg_type().length() > TypeConstants.MSG_TYPE_LENGTH){
			throw new PortalException(PortalException.MSG_TYPE_LENGTH_INVALID);
		}
		
		if (walletTransferDTO.getToken() == null || walletTransferDTO.getToken().trim().isEmpty()){
			if (walletTransferDTO.getMsg_hash() == null || walletTransferDTO.getMsg_hash().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (walletTransferDTO.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
		}else if (walletTransferDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (CommonUtil.containsProhibitedCharacters(walletTransferDTO.getToken())){
			throw new PortalException(PortalException.PROHIBITED_TOKEN);
		}
		if (walletTransferDTO.getDate() == null || walletTransferDTO.getDate().trim().isEmpty()){
			throw new PortalException(PortalException.DATE_MANDATORY);
		}
		if (walletTransferDTO.getDate().length()!=TypeConstants.DATE_LENGTH){
			throw new PortalException(PortalException.DATE_LENGTH_INVALID);
		}
		if (walletTransferDTO.getTime() == null || walletTransferDTO.getTime().trim().isEmpty()){
			throw new PortalException(PortalException.TIME_MANDATORY);
		}
		if (walletTransferDTO.getTime().length()!=TypeConstants.TIME_LENGTH){
			throw new PortalException(PortalException.TIME_LENGTH_INVALID);
		}
		if (walletTransferDTO.getInstn_id() == null || walletTransferDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (walletTransferDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (walletTransferDTO.getUser_id() == null ){
			walletTransferDTO.setUser_id("");
		}
		if (walletTransferDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (walletTransferDTO.getRemarks() == null ){
			walletTransferDTO.setRemarks("");;
		}
		if (walletTransferDTO.getRemarks().length()>TypeConstants.REMARKS_LENGTH){
			throw new PortalException(PortalException.REMARKS_LENGTH_INVALID);
		}
		if (CommonUtil.containsProhibitedCharacters(walletTransferDTO.getRemarks())){
			throw new PortalException(PortalException.PROHIBITED_REMARKS);
		}
		if (CommonUtil.isInvalidPositiveAmount(walletTransferDTO.getTotal_amt()) ){
			throw new PortalException(PortalException.INVALID_TOTAL_AMOUNT);
		}
		if (walletTransferDTO.getDevice_type() == null ){
			walletTransferDTO.setDevice_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		}
		if (walletTransferDTO.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (walletTransferDTO.getDevice_id() == null ){
			walletTransferDTO.setDevice_id(AATMAConstants.PORTAL_DEVICE_TYPE);
		}
		if (walletTransferDTO.getDevice_id().length()>TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
		if (walletTransferDTO.getRef_num() == null || walletTransferDTO.getRef_num().trim().isEmpty()){
			throw new PortalException(PortalException.REF_NUM_MANDATORY);
		}
		if (walletTransferDTO.getRef_num().length()>TypeConstants.REFNUM_LENGTH){
			throw new PortalException(PortalException.REF_NUM_INVALID);
		}
		if (CommonUtil.containsProhibitedCharacters(walletTransferDTO.getRef_num())){
			throw new PortalException(PortalException.PROHIBITED_REF_NUM);
		}
		
		if (walletTransferDTO.getFp_ref_num() == null || walletTransferDTO.getFp_ref_num().trim().isEmpty()){
			walletTransferDTO.setFp_ref_num("");
		}
		if (walletTransferDTO.getFp_ref_num().length()>TypeConstants.PAYMENT_REF_LENGTH){
			throw new PortalException(PortalException.FP_REF_NUM_INVALID);
		}
		if (CommonUtil.containsProhibitedCharacters(walletTransferDTO.getFp_ref_num())){
			throw new PortalException(PortalException.INVALID_FP_REF_NUM);
		}
		if (walletTransferDTO.getResp_code() == null ){
			walletTransferDTO.setResp_code("");
		}
		if (walletTransferDTO.getResp_code().isEmpty() == false){
			throw new PortalException(PortalException.RESP_CODE_LENGTH_INVALID);
		}
		if (walletTransferDTO.getResp_msg() == null ){
			walletTransferDTO.setResp_msg("");
		}
		if (walletTransferDTO.getResp_msg().isEmpty() == false){
			throw new PortalException(PortalException.RESP_MSG_LENGTH_INVALID);
		}
		if (walletTransferDTO.getPayee_list() == null){
			throw new PortalException(PortalException.PAYEE_LIST_MANDATORY);
		}
		if (walletTransferDTO.getPayee_list().size() > Constants.MAX_PAYEES_ALLOWED){
			throw new PortalException(PortalException.MAX_PAYEE_LIST_EXCEEDED);
		}
		Iterator <PayeeDetailDTO> itr=walletTransferDTO.getPayee_list().iterator();
		while(itr.hasNext()){
			PayeeDetailDTO payeeDetailDTO =  itr.next();
			if (payeeDetailDTO.getAccount_id() == null || payeeDetailDTO.getAccount_id().trim().isEmpty()){
				throw new PortalException(PortalException.PAYEE_ACCOUNT_MANDATORY);
			}
			if (payeeDetailDTO.getAccount_id().length()>TypeConstants.ACCOUNT_ID_LENGTH){
				throw new PortalException(PortalException.PAYEE_ACCOUNT_ID_INVALID);
			}
			if (CommonUtil.isInvalidPositiveAmount(payeeDetailDTO.getCredit_amt()) ){
				throw new PortalException(PortalException.INVALID_CREDIT_AMOUNT);
			}
			
	
		}
		if (walletTransferDTO.getPayer_list() == null){
			throw new PortalException(PortalException.PAYER_LIST_MANDATORY);
		}
		if (walletTransferDTO.getPayer_list().size() > Constants.MAX_PAYERS_ALLOWED){
			throw new PortalException(PortalException.MAX_PAYER_LIST_EXCEEDED);
		}
		Iterator <PayerDetailDTO> pyritr=walletTransferDTO.getPayer_list().iterator();
		while(pyritr.hasNext()){
			PayerDetailDTO payerDetailDTO =  pyritr.next();
			if (payerDetailDTO.getAccount_id() == null || payerDetailDTO.getAccount_id().trim().isEmpty()){
				throw new PortalException(PortalException.PAYER_ACCOUNT_MANDATORY);
			}
			if (payerDetailDTO.getAccount_id().length()>TypeConstants.ACCOUNT_ID_LENGTH){
				throw new PortalException(PortalException.PAYER_ACCOUNT_ID_INVALID);
			}
			if (CommonUtil.isInvalidPositiveAmount(payerDetailDTO.getDebit_amt()) ){
				throw new PortalException(PortalException.INVALID_DEBIT_AMOUNT);
			}
			if (payerDetailDTO.getAuth_type() == null || payerDetailDTO.getAuth_type().trim().isEmpty()){
				payerDetailDTO.setAuth_type("");
			}
			if (payerDetailDTO.getAuth_type().length()>TypeConstants.AUTH_TYPE_LENGTH){
				throw new PortalException(PortalException.INVALID_AUTH_TYPE);
			}
			if (payerDetailDTO.getAuth_details() == null || payerDetailDTO.getAuth_details().trim().isEmpty()){
				payerDetailDTO.setAuth_details("");
			}
			if (payerDetailDTO.getAuth_details().length()>TypeConstants.AUTH_DETAILS_LENGTH){
				throw new PortalException(PortalException.INVALID_AUTH_DETAILS);
			}
		}
		walletTransferDTO.setResp_code("");
		walletTransferDTO.setResp_msg("");
		log.info("WalletFundsTransfer : completed validation");
		return;

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("WalletFundsTransfer : start process");
		WalletTransferDTO walletTransferDTO= (WalletTransferDTO)ioMessage;
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = new ProcessPaymentVO();
		AATMARequestsUtil aatmaRequestsUtil = new AATMARequestsUtil();
		/*Copy from WalletTransfer to Process Payment */
		processPaymentVo.setMsgType(walletTransferDTO.getMsg_type());
		processPaymentVo.setTxnType(AATMAConstants.DIRECT_FUND);
		processPaymentVo.setDate(walletTransferDTO.getDate());
		processPaymentVo.setTime(walletTransferDTO.getTime());
		String stan = uautDAO.getStan();
		String RRN=CommonUtil.getRRN(walletTransferDTO.getDate(),walletTransferDTO.getTime(),stan);
		processPaymentVo.setStan(stan);
		processPaymentVo.setRRN(RRN);
		processPaymentVo.setOrigDeviceId(walletTransferDTO.getDevice_id());
		processPaymentVo.setOrigDeviceType(walletTransferDTO.getDevice_type());
		processPaymentVo.setToken(walletTransferDTO.getToken());
		if(CommonUtil.isSet(walletTransferDTO.getReq_instn_id())){
			processPaymentVo.setInstnId(walletTransferDTO.getReq_instn_id());
		}else{
			processPaymentVo.setInstnId(walletTransferDTO.getInstn_id());
		}
		processPaymentVo.setUserId(walletTransferDTO.getUser_id());
		processPaymentVo.setNote(walletTransferDTO.getRemarks());
		processPaymentVo.setTransferAmt(walletTransferDTO.getTotal_amt());
		processPaymentVo.setTotal(walletTransferDTO.getTotal_amt());
		processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		ArrayList <PayeeDetailsVO> payeeList = new ArrayList <PayeeDetailsVO>();
		Iterator <PayeeDetailDTO> pyeItr = walletTransferDTO.getPayee_list().iterator();
		while(pyeItr.hasNext()){
			PayeeDetailDTO payeeDetailDTO= pyeItr.next();
			PayeeDetailsVO payeeDetail = new PayeeDetailsVO();
			payeeDetail.setAddressType(AATMAConstants.WALLET);
			payeeDetail.setAddress(payeeDetailDTO.getAccount_id());
			payeeDetail.setAmt(payeeDetailDTO.getCredit_amt());
			payeeDetail.setCrncy(AATMAConstants.HOME_CRNCY);
			payeeList.add(payeeDetail);
		}
		processPaymentVo.setPayeeList(payeeList);
		ArrayList <PayerDetailsVO> payerList = new ArrayList <PayerDetailsVO>();
		Iterator <PayerDetailDTO> pyrItr = walletTransferDTO.getPayer_list().iterator();
		while(pyrItr.hasNext()){
			PayerDetailDTO payerDetailDTO= pyrItr.next();
			PayerDetailsVO payerDetail = new PayerDetailsVO();
			payerDetail.setAddressType(AATMAConstants.WALLET);
			payerDetail.setAddress(payerDetailDTO.getAccount_id());
			payerDetail.setAmt(payerDetailDTO.getDebit_amt());
			payerDetail.setCrncy(AATMAConstants.HOME_CRNCY);
			payerDetail.setAuthType_1(payerDetailDTO.getAuth_type());
			payerDetail.setAuthDetails_1(payerDetailDTO.getAuth_details());
			payerList.add(payerDetail);
		}
		processPaymentVo.setPayerList(payerList);
		processPaymentVo.setReference(walletTransferDTO.getRef_num());
		processPaymentVo.setPaymentReference(walletTransferDTO.getFp_ref_num());
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
		
		/*Copy from Process Payment to Wallet Transfer*/
		if (processPaymentVo.getPaymentReference() != null) {
			walletTransferDTO.setFp_ref_num(processPaymentVo.getPaymentReference());
		}
		if (processPaymentVo.getResponseCode() != null){
			walletTransferDTO.setResp_code(processPaymentVo.getResponseCode());	
		}
		
		if (processPaymentVo.getResponseMsg() != null){
			walletTransferDTO.setResp_msg(processPaymentVo.getResponseMsg());
		}
		if (processPaymentVo.getPayerList() != null){
			Iterator <PayerDetailsVO> rpyrItr = processPaymentVo.getPayerList().iterator();
			int index=0;
			while(rpyrItr.hasNext()){
			
				PayerDetailsVO payerDetail = rpyrItr.next();
				walletTransferDTO.getPayer_list().get(index).setBalance(payerDetail.getBal());
				if (payerDetail.getBal() >= 0){
					walletTransferDTO.getPayer_list().get(index).setBalance_ind(MessageConstants.CREDIT);
				}
				else {
					payerDetail.setBal(payerDetail.getBal()*(-1));
					walletTransferDTO.getPayer_list().get(index).setBalance_ind(MessageConstants.DEBIT);
				}
			
				index++;
			}
		}
		if (processPaymentVo.getPayeeList() != null){
			Iterator <PayeeDetailsVO> rpyeItr = processPaymentVo.getPayeeList().iterator();
			int index=0;
			while(rpyeItr.hasNext()){
			
				PayeeDetailsVO payeeDetail = rpyeItr.next();
				walletTransferDTO.getPayee_list().get(index).setBalance(payeeDetail.getBal());
				if (payeeDetail.getBal() >= 0){
					walletTransferDTO.getPayee_list().get(index).setBalance_ind(MessageConstants.CREDIT);
				}
				else {
					payeeDetail.setBal(payeeDetail.getBal()*(-1));
					walletTransferDTO.getPayee_list().get(index).setBalance_ind(MessageConstants.DEBIT);
				}
			
				index++;
			}
		}
		log.info("WalletFundsTransfer : completed process");
		return walletTransferDTO;
	}

}

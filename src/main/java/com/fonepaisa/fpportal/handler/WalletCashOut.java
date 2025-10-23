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
import com.fonepaisa.fpportal.dto.WalletCashOutDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("walletCashOut")
public class WalletCashOut implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(WalletCashOut.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("WalletCashOut : Create Auth Object");
		WalletCashOutDTO walletCashOutDTO= (WalletCashOutDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(walletCashOutDTO.getInstn_id());
		authorizeMessageVO.setUserId(walletCashOutDTO.getUser_id());
		authorizeMessageVO.setDeviceType(walletCashOutDTO.getDevice_type());
		authorizeMessageVO.setDeviceId(walletCashOutDTO.getDevice_id());
		authorizeMessageVO.setToken(walletCashOutDTO.getToken());
		authorizeMessageVO.setMsgHash(walletCashOutDTO.getMsg_hash());
		
		String hashInput=walletCashOutDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=walletCashOutDTO.getMsg_type()+Constants.HASH_DELIMITER;
		hashInput+=walletCashOutDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=walletCashOutDTO.getUser_id()+Constants.HASH_DELIMITER;
		hashInput+=CommonUtil.decimalString(walletCashOutDTO.getCashout_amt())+Constants.HASH_DELIMITER;
		hashInput+=walletCashOutDTO.getRef_num()+Constants.HASH_DELIMITER;
		hashInput+=walletCashOutDTO.getAccount_id()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setHashInput(hashInput);
		log.info("WalletFundsTransfer : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("WalletCashOut : start validation");
		
		WalletCashOutDTO walletCashoutDTO= (WalletCashOutDTO)ioMessage;

		walletCashoutDTO.setVer("1.0");
		if (walletCashoutDTO.getMsg_type() == null || walletCashoutDTO.getMsg_type().trim().isEmpty()){
			throw new PortalException(PortalException.MSG_TYPE_MANDATORY);
		}
		
		if (walletCashoutDTO.getMsg_type().length() > TypeConstants.MSG_TYPE_LENGTH){
			throw new PortalException(PortalException.MSG_TYPE_LENGTH_INVALID);
		}
		
		if (walletCashoutDTO.getToken() == null){
			walletCashoutDTO.setToken("");
		}
		if (walletCashoutDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (walletCashoutDTO.getDate() == null || walletCashoutDTO.getDate().trim().isEmpty()){
			throw new PortalException(PortalException.DATE_MANDATORY);
		}
		if (walletCashoutDTO.getDate().length()!=TypeConstants.DATE_LENGTH){
			throw new PortalException(PortalException.DATE_LENGTH_INVALID);
		}
		if (walletCashoutDTO.getTime() == null || walletCashoutDTO.getTime().trim().isEmpty()){
			throw new PortalException(PortalException.TIME_MANDATORY);
		}
		if (walletCashoutDTO.getTime().length()!=TypeConstants.TIME_LENGTH){
			throw new PortalException(PortalException.TIME_LENGTH_INVALID);
		}
		if (walletCashoutDTO.getMsg_hash() == null || walletCashoutDTO.getMsg_hash().trim().isEmpty()){
			throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
		}
		if (walletCashoutDTO.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
			throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
		}
		if (walletCashoutDTO.getInstn_id() == null || walletCashoutDTO.getInstn_id().trim().isEmpty()){
			
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (walletCashoutDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (walletCashoutDTO.getUser_id() == null ){
			walletCashoutDTO.setUser_id("");
		}
		if (walletCashoutDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		log.debug("CashOut Amount:"+walletCashoutDTO.getCashout_amt());
		if (CommonUtil.isInvalidPositiveAmount(walletCashoutDTO.getCashout_amt())){
			throw new PortalException(PortalException.INVALID_CASHOUT_AMT);
		}
		if (walletCashoutDTO.getDevice_type() == null ){
			walletCashoutDTO.setDevice_type("");
		}
		if (walletCashoutDTO.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (walletCashoutDTO.getDevice_id() == null ){
			walletCashoutDTO.setDevice_id("");
		}
		if (walletCashoutDTO.getDevice_id().length()>TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
		if (walletCashoutDTO.getRef_num() == null || walletCashoutDTO.getRef_num().trim().isEmpty()){
			throw new PortalException(PortalException.REF_NUM_MANDATORY);
		}
		if (walletCashoutDTO.getRef_num().length()>TypeConstants.REFNUM_LENGTH){
			throw new PortalException(PortalException.REF_NUM_INVALID);
		}
		if (CommonUtil.containsProhibitedCharacters(walletCashoutDTO.getRef_num())){
			throw new PortalException(PortalException.PROHIBITED_REF_NUM);
		}
		if (walletCashoutDTO.getFp_ref_num() == null || walletCashoutDTO.getFp_ref_num().trim().isEmpty()){
			walletCashoutDTO.setFp_ref_num("");
		}
		if (walletCashoutDTO.getFp_ref_num().length()>TypeConstants.PAYMENT_REF_LENGTH){
			throw new PortalException(PortalException.FP_REF_NUM_INVALID);
		}
		walletCashoutDTO.setResp_code("");
		walletCashoutDTO.setResp_msg("");
		
		if (walletCashoutDTO.getAccount_id() == null || walletCashoutDTO.getAccount_id().trim().isEmpty()){
			throw new PortalException(PortalException.PAYER_ACCOUNT_MANDATORY);
		}
		if (walletCashoutDTO.getAccount_id().length() > TypeConstants.ACCOUNT_ID_LENGTH){
			throw new PortalException(PortalException.PAYER_ACCOUNT_ID_INVALID);
		}
		if (walletCashoutDTO.getAuth_type() == null || walletCashoutDTO.getAuth_type().trim().isEmpty()){
			walletCashoutDTO.setAuth_type("");
		}
		if (walletCashoutDTO.getAuth_type().length()>TypeConstants.AUTH_TYPE_LENGTH){
			throw new PortalException(PortalException.INVALID_AUTH_TYPE);
		}
		if (walletCashoutDTO.getAuth_details() == null || walletCashoutDTO.getAuth_details().trim().isEmpty()){
			walletCashoutDTO.setAuth_details("");
		}
		if (walletCashoutDTO.getAuth_details().length()>TypeConstants.AUTH_DETAILS_LENGTH){
			throw new PortalException(PortalException.INVALID_AUTH_DETAILS);
		}
		log.info("WalletCashOut : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("WalletFundsTransfer : start process");
		WalletCashOutDTO walletCashOutDTO= (WalletCashOutDTO)ioMessage;
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = new ProcessPaymentVO();
		/*Copy from WalletTransfer to Process Payment */
		processPaymentVo.setMsgType(walletCashOutDTO.getMsg_type());
		processPaymentVo.setTxnType(AATMAConstants.DIRECT_FUND);
		processPaymentVo.setDate(walletCashOutDTO.getDate());
		processPaymentVo.setTime(walletCashOutDTO.getTime());
		String stan = uautDAO.getStan();
		String RRN=CommonUtil.getRRN(walletCashOutDTO.getDate(),walletCashOutDTO.getTime(),stan);
		processPaymentVo.setStan(stan);
		processPaymentVo.setRRN(RRN);
		processPaymentVo.setOrigDeviceId(walletCashOutDTO.getDevice_id());
		processPaymentVo.setOrigDeviceType(walletCashOutDTO.getDevice_type());
		processPaymentVo.setToken(walletCashOutDTO.getToken());
		processPaymentVo.setInstnId(walletCashOutDTO.getInstn_id());
		processPaymentVo.setFmtUserId(walletCashOutDTO.getUser_id());
		
		processPaymentVo.setNote("Cash Out:"+ walletCashOutDTO.getAccount_id());
		
		processPaymentVo.setTransferAmt(walletCashOutDTO.getCashout_amt());
		processPaymentVo.setTotal(walletCashOutDTO.getCashout_amt());
		processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		ArrayList <PayeeDetailsVO> payeeList = new ArrayList <PayeeDetailsVO>();
		PayeeDetailsVO payeeDetail = new PayeeDetailsVO();
		payeeDetail.setVirtualAddress(walletCashOutDTO.getAccount_id()+"#"+walletCashOutDTO.getInstn_id()+"#cashout@internal_");;
		payeeDetail.setAddressType("");
		payeeDetail.setAddress("");
		payeeDetail.setAmt(walletCashOutDTO.getCashout_amt());
		payeeDetail.setCrncy(AATMAConstants.HOME_CRNCY);
		payeeList.add(payeeDetail);
		processPaymentVo.setPayeeList(payeeList);
		
		ArrayList <PayerDetailsVO> payerList = new ArrayList <PayerDetailsVO>();
	
	
		PayerDetailsVO payerDetail = new PayerDetailsVO();
		payerDetail.setAddressType(AATMAConstants.WALLET);
		payerDetail.setAddress(walletCashOutDTO.getAccount_id());
		payerDetail.setAmt(walletCashOutDTO.getCashout_amt());
		payerDetail.setCrncy(AATMAConstants.HOME_CRNCY);
		payerDetail.setAuthType_1(walletCashOutDTO.getAuth_type());
		payerDetail.setAuthDetails_1(walletCashOutDTO.getAuth_details());
		payerList.add(payerDetail);
		
		processPaymentVo.setPayerList(payerList);
		
		processPaymentVo.setReference(walletCashOutDTO.getRef_num());
		processPaymentVo.setPaymentReference(walletCashOutDTO.getFp_ref_num());
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
		
		/*Copy from Process Payment to Wallet Transfer*/
		walletCashOutDTO.setFp_ref_num(processPaymentVo.getPaymentReference());
		walletCashOutDTO.setResp_code(processPaymentVo.getResponseCode());
		walletCashOutDTO.setResp_msg(processPaymentVo.getResponseMsg());
		walletCashOutDTO.setBal(processPaymentVo.getPayerList().get(0).getBal());
		if (walletCashOutDTO.getBal() >= 0){
			walletCashOutDTO.setBal_ind(MessageConstants.CREDIT);
		}
		else {
			walletCashOutDTO.setBal(payerDetail.getBal()*(-1));
			walletCashOutDTO.setBal_ind(MessageConstants.DEBIT);
		}
		log.info("WalletCashOut : completed process");
		return walletCashOutDTO;
	}

}

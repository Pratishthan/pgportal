package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.WalletPromoInDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("walletPromoIn")
public class WalletPromoIn implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(WalletPromoIn.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		return null;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("WalletPromoIn : start validation");

		WalletPromoInDTO walletPromoInDTO= (WalletPromoInDTO)ioMessage;
		log.info("WalletPromoIn : start validation__ " + walletPromoInDTO.toString());

		walletPromoInDTO.setVer("1.0");

		if (walletPromoInDTO.getToken() == null){
			walletPromoInDTO.setToken("");
		}
		if (walletPromoInDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (walletPromoInDTO.getDate() == null || walletPromoInDTO.getDate().trim().isEmpty()){
			JSONObject dateTime=CommonUtil.getDateTime();
			walletPromoInDTO.setDate((String)dateTime.get(Constants.DATE));
			walletPromoInDTO.setTime((String)dateTime.get(Constants.TIME));

		}
		else {
			if (walletPromoInDTO.getDate().length()!=TypeConstants.DATE_LENGTH){
				throw new PortalException(PortalException.DATE_LENGTH_INVALID);
			}
			if (walletPromoInDTO.getTime().length()!=TypeConstants.TIME_LENGTH){
				throw new PortalException(PortalException.TIME_LENGTH_INVALID);
			}
		}
		if (walletPromoInDTO.getInstn_id() == null || walletPromoInDTO.getInstn_id().trim().isEmpty()){

			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}

		if (walletPromoInDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (walletPromoInDTO.getUser_id() == null ){
			walletPromoInDTO.setUser_id("");
		}
		if (walletPromoInDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		log.debug("Promotion Amount:"+walletPromoInDTO.getPromoin_amt());
		if (CommonUtil.isInvalidPositiveAmount(walletPromoInDTO.getPromoin_amt())){
			throw new PortalException(PortalException.INVALID_PROMOIN_AMT);
		}

		if (walletPromoInDTO.getRef_num() == null || walletPromoInDTO.getRef_num().trim().isEmpty()){
			throw new PortalException(PortalException.REF_NUM_MANDATORY);
		}
		if (walletPromoInDTO.getRef_num().length()>TypeConstants.REFNUM_LENGTH){
			throw new PortalException(PortalException.REF_NUM_INVALID);
		}
		if (CommonUtil.containsProhibitedCharacters(walletPromoInDTO.getRef_num())){
			throw new PortalException(PortalException.PROHIBITED_REF_NUM);
		}
		if (walletPromoInDTO.getInitiator() == null || walletPromoInDTO.getInitiator().trim().isEmpty()){
			throw new PortalException(PortalException.INITIATOR_MANDATORY);
		}
		if (walletPromoInDTO.getWallet_instn_id().isEmpty()){
			walletPromoInDTO.setWallet_instn_id(walletPromoInDTO.getInstn_id());
		}
		else {
			if (walletPromoInDTO.getWallet_instn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INITIATOR_INVALID);
			}
		}
		if (walletPromoInDTO.getWallet().isEmpty()){
			throw new PortalException(PortalException.ACCOUNT_ID_INVALID);
		}

		if (walletPromoInDTO.getWallet().length()> TypeConstants.ACCOUNT_ID_LENGTH){
			throw new PortalException(PortalException.ACCOUNT_ID_INVALID);
		}

		walletPromoInDTO.setResp_code("");
		walletPromoInDTO.setResp_msg("");
		log.info("WalletPromoIn : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("WalletFundsTransfer : start process");
		WalletPromoInDTO walletPromoInDTO= (WalletPromoInDTO)ioMessage;
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = new ProcessPaymentVO();
		/*Copy from WalletTransfer to Process Payment */
		processPaymentVo.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
		processPaymentVo.setTxnType(AATMAConstants.ADVICE_COMMISSION);
		processPaymentVo.setEventId(AATMAConstants.PROMOIN);
		processPaymentVo.setDate(walletPromoInDTO.getDate());
		processPaymentVo.setTime(walletPromoInDTO.getTime());
		String stan = uautDAO.getStan();
		String RRN=CommonUtil.getRRN(walletPromoInDTO.getDate(),walletPromoInDTO.getTime(),stan);
		processPaymentVo.setStan(stan);
		processPaymentVo.setRRN(RRN);
		processPaymentVo.setOrigDeviceId("");
		processPaymentVo.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		processPaymentVo.setToken(walletPromoInDTO.getToken());
		processPaymentVo.setInstnId(walletPromoInDTO.getInstn_id());
		processPaymentVo.setFmtUserId(walletPromoInDTO.getUser_id());

		processPaymentVo.setNote("Promo In:"+ walletPromoInDTO.getWallet());

		processPaymentVo.setTotal(walletPromoInDTO.getPromoin_amt());
		processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		ArrayList <PayeeDetailsVO> payeeList = new ArrayList <PayeeDetailsVO>();
		PayeeDetailsVO payeeDetail = new PayeeDetailsVO();
		payeeDetail.setAddressType(AATMAConstants.WALLET);
		payeeDetail.setAddress(walletPromoInDTO.getWallet());
		payeeDetail.setInstnId(walletPromoInDTO.getWallet_instn_id());
		payeeDetail.setAmt(walletPromoInDTO.getPromoin_amt());
		payeeDetail.setCrncy(AATMAConstants.HOME_CRNCY);
		payeeList.add(payeeDetail);
		processPaymentVo.setPayeeList(payeeList);

		ArrayList <PayerDetailsVO> payerList = new ArrayList <PayerDetailsVO>();


		PayerDetailsVO payerDetail = new PayerDetailsVO();
		payerDetail.setAddressType(AATMAConstants.ADVICE);
		payerDetail.setAmt(walletPromoInDTO.getPromoin_amt());
		payerDetail.setCrncy(AATMAConstants.HOME_CRNCY);
		payerDetail.setPgId(walletPromoInDTO.getInitiator());
		payerDetail.setPgReference(walletPromoInDTO.getRef_num());
		payerList.add(payerDetail);

		processPaymentVo.setPayerList(payerList);

		processPaymentVo.setReference(walletPromoInDTO.getRef_num());
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);

		/*Copy from Process Payment to Wallet Transfer*/
		walletPromoInDTO.setFp_ref_num(processPaymentVo.getPaymentReference());
		walletPromoInDTO.setResp_code(processPaymentVo.getResponseCode());
		walletPromoInDTO.setResp_msg(processPaymentVo.getResponseMsg());

		log.info("WalletPromoIn : completed process");
		return walletPromoInDTO;
	}

}

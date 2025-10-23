package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.WalletBalInqDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("walletGetBalance")
public class WalletGetBalance implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(WalletGetBalance.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		
		log.info("WalletGetBalance : Create Auth Object");
		WalletBalInqDTO walletBalInqDTO= (WalletBalInqDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(walletBalInqDTO.getInstn_id());
		
		if(walletBalInqDTO.getToken()==null || walletBalInqDTO.getToken().trim().isEmpty()){
			authorizeMessageVO.setMsgHash(walletBalInqDTO.getMsg_hash());
			String hashInput=walletBalInqDTO.getId()+Constants.HASH_DELIMITER;
			hashInput+=walletBalInqDTO.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=walletBalInqDTO.getAccount_id()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
		}else{
			authorizeMessageVO.setUserId(walletBalInqDTO.getUser_id());
			authorizeMessageVO.setDeviceType(walletBalInqDTO.getDevice_type());
			authorizeMessageVO.setDeviceId(walletBalInqDTO.getDevice_id());
			authorizeMessageVO.setToken(walletBalInqDTO.getToken());
		}
		log.info("WalletGetBalance : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		WalletBalInqDTO walletBalInqDTO= (WalletBalInqDTO)ioMessage;
		
		walletBalInqDTO.setVer("1.0");
		if (walletBalInqDTO.getToken() == null || walletBalInqDTO.getToken().trim().isEmpty()){
			if (walletBalInqDTO.getMsg_hash() == null || walletBalInqDTO.getMsg_hash().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (walletBalInqDTO.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (walletBalInqDTO.getId() == null || walletBalInqDTO.getId().trim().isEmpty()){
				log.info("WalletGetBalance : Institution ID IS MANDATORY");
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (walletBalInqDTO.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}
		else if(walletBalInqDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		log.info("WalletGetBalance : Institution check");
		if (walletBalInqDTO.getInstn_id() == null || walletBalInqDTO.getInstn_id().trim().isEmpty()){
			log.info("WalletGetBalance : Institution ID IS MANDATORY");
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (walletBalInqDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (walletBalInqDTO.getUser_id() == null ){
			walletBalInqDTO.setUser_id("");
		}
		if (walletBalInqDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (walletBalInqDTO.getDevice_type() == null ){
			walletBalInqDTO.setDevice_type("");
		}
		if (walletBalInqDTO.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (walletBalInqDTO.getDevice_id() == null ){
			walletBalInqDTO.setDevice_id("");
		}
		if (walletBalInqDTO.getDevice_id().length()> TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
		if (walletBalInqDTO.getAccount_id() == null || walletBalInqDTO.getAccount_id().trim().isEmpty()){
			throw new PortalException(PortalException.ACCOUNT_MANDATORY);
		}
		if (walletBalInqDTO.getAccount_id().length()> TypeConstants.ACCOUNT_ID_LENGTH){
			throw new PortalException(PortalException.ACCOUNT_ID_INVALID);
		}
		walletBalInqDTO.setBal_ind("");
		walletBalInqDTO.setAcct_bal(0.00);
		walletBalInqDTO.setResp_code("");
		walletBalInqDTO.setResp_msg("");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("WalletFundsTransfer : start process");
		WalletBalInqDTO walletBalInqDTO= (WalletBalInqDTO)ioMessage;
		
		/*Prepare Process Payment Message and make AATMA Request*/
		
		 
			GetWalletDetailVO getWalletDetailVo = new GetWalletDetailVO();
			//TODO to be removed
	/*		if(walletBalInqDTO.getToken()!=null && !walletBalInqDTO.getToken().trim().isEmpty()){
			if(walletBalInqDTO.getReq_type() != null && !walletBalInqDTO.getReq_type().trim().isEmpty()){
				if(walletBalInqDTO.getReq_type().equals(Constants.ACCOUNTS_PAYABLE_REQUEST_TYPE)){
					String acctsPayableMerchId = uautDAO.fetch_1(uautDAO, Constants.FP_PAYABLE_MERCHANT_ID_KEY).getValue();
					walletBalInqDTO.setWallet_fmt_id(walletBalInqDTO.getInstn_id());
					walletBalInqDTO.setInstn_id(acctsPayableMerchId);
					walletBalInqDTO.setFmt_user_id("");
					walletBalInqDTO.setUser_id("");
				}
			}
		}*/
		/*Copy from WalletTransfer to Process Payment */
		getWalletDetailVo.setUser_id(walletBalInqDTO.getUser_id());
		//getWalletDetailVo.setFmt_user_id(walletBalInqDTO.getFmt_user_id());
		getWalletDetailVo.setInstn_id(walletBalInqDTO.getInstn_id());
		if(CommonUtil.isSet(walletBalInqDTO.getReq_instn_id())){
			getWalletDetailVo.setInstn_id(walletBalInqDTO.getReq_instn_id());	
		}
		getWalletDetailVo.setWallet_acct_id(walletBalInqDTO.getAccount_id());
		getWalletDetailVo.setWallet_fmt_id(walletBalInqDTO.getWallet_fmt_id());
		getWalletDetailVo.setMsg_hash(walletBalInqDTO.getMsg_hash());
		
		aatmaRequestsUtil.getWalletDetail(getWalletDetailVo, uautDAO);
		walletBalInqDTO.setAcct_bal(getWalletDetailVo.getAvail_bal());
		if (walletBalInqDTO.getAcct_bal() >= 0.00){
			walletBalInqDTO.setBal_ind(MessageConstants.CREDIT);
		}
		else {
			walletBalInqDTO.setBal_ind(MessageConstants.DEBIT);
			walletBalInqDTO.setAcct_bal(getWalletDetailVo.getAvail_bal()*(-1));
		}
		  walletBalInqDTO.setAcct_status(getWalletDetailVo.getAcct_status());
		if (getWalletDetailVo.getResponse_code() !=null){
			walletBalInqDTO.setResp_code(getWalletDetailVo.getResponse_code());
		}
		if (getWalletDetailVo.getResponse_display_message() != null) {
			walletBalInqDTO.setResp_msg(getWalletDetailVo.getResponse_display_message());
		}
		log.info("WalletGetBalance : completed process");
		return walletBalInqDTO;
	}

}

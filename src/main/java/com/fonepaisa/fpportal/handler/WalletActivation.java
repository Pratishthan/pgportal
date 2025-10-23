package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.WalletActivateDTO;
import com.fonepaisa.fpportal.dto.WalletBalInqDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("walletActivation")
public class WalletActivation implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(WalletActivation.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		
		log.info("WalletActivation : Create Auth Object");
		WalletActivateDTO walletActDTO= (WalletActivateDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(walletActDTO.getInstnId());
		authorizeMessageVO.setUserId(walletActDTO.getUserId());
		authorizeMessageVO.setDeviceType(walletActDTO.getDeviceType());
		authorizeMessageVO.setDeviceId(walletActDTO.getDeviceId());
		authorizeMessageVO.setToken(walletActDTO.getToken());
		
		String hashInput=walletActDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=walletActDTO.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=walletActDTO.getUserId();
		
		authorizeMessageVO.setHashInput(hashInput);
		log.info("WalletActivation : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		WalletActivateDTO walletActDTO= (WalletActivateDTO)ioMessage;
		
		walletActDTO.setVer("1.0");
		if (walletActDTO.getToken() == null){
			walletActDTO.setToken("");
		}
		if (walletActDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		} 
		log.info("WalletActivation : Institution check");
		if (walletActDTO.getInstnId() == null || walletActDTO.getInstnId().trim().isEmpty()){
			log.info("WalletActivation : Institution ID IS MANDATORY");
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (walletActDTO.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (walletActDTO.getUserId() == null ){
			walletActDTO.setUserId("");
		}
		if (walletActDTO.getUserId().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (walletActDTO.getDeviceType() == null ){
			walletActDTO.setDeviceType("");
		}
		if (walletActDTO.getDeviceType().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (walletActDTO.getDeviceId() == null ){
			walletActDTO.setDeviceId("");
		}
		if (walletActDTO.getDeviceId().length()> TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
		walletActDTO.setRespCode("");
		walletActDTO.setRespMsg("");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("WalletActivation : start process");
		WalletActivateDTO walletActDTO= (WalletActivateDTO)ioMessage;
		aatmaRequestsUtil.ActivateWallet(walletActDTO, uautDAO);
		
		if (walletActDTO.getRespCode() !=null){
			walletActDTO.setRespCode(walletActDTO.getRespCode());
		}
		if (walletActDTO.getRespMsg() != null) {
			walletActDTO.setRespMsg(walletActDTO.getRespMsg());
		}
		log.info("WalletActivation : completed process");

		return walletActDTO;
	}

}

package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.EPGM;
import com.fonepaisa.fpportal.dto.FetchEpgidDTO;
import com.fonepaisa.fpportal.dto.StoreDTO;
import com.fonepaisa.fpportal.dto.StoreDetailedInfoDTO;
import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("storeDetailedInfoHandler")
public class StoreDetailedInfoHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(ActivateUserHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("StoreDetailedInfoHandler : Create Auth Object");
		StoreDetailedInfoDTO activateDTO= (StoreDetailedInfoDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(activateDTO.getInstnId());
		authorizeMessageVO.setUserId(activateDTO.getUserId());
		authorizeMessageVO.setToken(activateDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		
		String hashInput=activateDTO.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=activateDTO.getInstnId()+Constants.HASH_DELIMITER;
		
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("StoreDetailedInfoHandler : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("StoreDetailedInfoHandler : start validation");
		int flag = 0;
		StoreDetailedInfoDTO storeDetailedInfoDTO= (StoreDetailedInfoDTO)ioMessage;
		if(storeDetailedInfoDTO.getInstnId()==null || storeDetailedInfoDTO.getInstnId().equals("")){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if(storeDetailedInfoDTO.getUserId()==null ||storeDetailedInfoDTO.getUserId().equals("")){
			throw new PortalException(PortalException.USER_ID_MANDATORY);
		}
		if(storeDetailedInfoDTO.getMerchId() == null || storeDetailedInfoDTO.getMerchId().equals("")){
			storeDetailedInfoDTO.setMerchId(storeDetailedInfoDTO.getInstnId());
		}
		
		if(storeDetailedInfoDTO.getToken()==null || storeDetailedInfoDTO.getToken().equals("")){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		log.info("StoreDetailedInfoHandler : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("StoreDetailedInfoDTO : start process");
		  
		StoreDetailedInfoDTO storeDetailedInfoDTO = (StoreDetailedInfoDTO)ioMessage;
		ArrayList<StoreDTO> arr = uautDAO.fetchStoresDetailed(storeDetailedInfoDTO);
		storeDetailedInfoDTO.setStores(arr);
		
		return storeDetailedInfoDTO;

	}

}

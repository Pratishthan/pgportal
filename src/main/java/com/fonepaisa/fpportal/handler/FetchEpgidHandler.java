package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.EPGM;
import com.fonepaisa.fpportal.dto.FetchEpgidDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("fetchEpgid")
public class FetchEpgidHandler implements ServiceRequestHandlerInterface{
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
		log.info("PendingPaymentInquire : Create Auth Object");
		FetchEpgidDTO activateDTO= (FetchEpgidDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(activateDTO.getInstn_id());
		authorizeMessageVO.setUserId(activateDTO.getUser_id());
		authorizeMessageVO.setToken(activateDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		
		String hashInput=activateDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=activateDTO.getInstn_id()+Constants.HASH_DELIMITER;
		
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("Fetch EPGID : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Fetch EPGID : start validation");
		FetchEpgidDTO fetchEpgidDTO= (FetchEpgidDTO)ioMessage;
		if(fetchEpgidDTO.getInstn_id()==null || fetchEpgidDTO.getInstn_id().equals("")){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if(fetchEpgidDTO.getUser_id()==null || fetchEpgidDTO.getUser_id().equals("")){
			throw new PortalException(PortalException.USER_ID_MANDATORY);
		}
		
		if(fetchEpgidDTO.getToken()==null || fetchEpgidDTO.getToken().equals("")){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		log.info("Fetch Epid : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("FetchEpgidDTO : start process");
		  
		FetchEpgidDTO fetchEpgidDTO = (FetchEpgidDTO)ioMessage;
		ArrayList<EPGM> arr = uautDAO.fetchEPGID();
		fetchEpgidDTO.setEpgid(arr);
		
		return fetchEpgidDTO;

	}

}

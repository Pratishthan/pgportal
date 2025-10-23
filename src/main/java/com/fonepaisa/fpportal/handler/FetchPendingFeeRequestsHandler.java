package com.fonepaisa.fpportal.handler;


import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchPendFeeReqAdmDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FMTJoinFCT;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchPendingFeeRequestsHandler")
public class FetchPendingFeeRequestsHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(FetchPendingFeeRequestsHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("fetch pending school fee fpsDTOuests : Create Auth Object");
		FetchPendFeeReqAdmDTO fpsDTO=(FetchPendFeeReqAdmDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(fpsDTO.getInstn_id());
		authorizeMessageVO.setUserId(fpsDTO.getUser_id());
		authorizeMessageVO.setToken(fpsDTO.getToken());
		authorizeMessageVO.setDeviceType(fpsDTO.getDevice_type());
		String hashInput=fpsDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=fpsDTO.getUser_id();
		hashInput+=fpsDTO.getAdmNo();
		authorizeMessageVO.setHashInput(hashInput);
		log.info("fetch pending school fee fpsDTOuests : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("fetch pending school fee fpsDTOuests : start validation");
		FetchPendFeeReqAdmDTO fpsDTO=(FetchPendFeeReqAdmDTO)ioMessage;
		if (fpsDTO.getToken() == null){
			fpsDTO.setToken("");
		}
		if (fpsDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (fpsDTO.getInstn_id() == null || fpsDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (fpsDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (fpsDTO.getUser_id() == null ){
			fpsDTO.setUser_id("");
		}
		if (fpsDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if(fpsDTO.getAdmNo() ==null || fpsDTO.getAdmNo().trim().isEmpty()){
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}
		log.info("fetch pending school fee fpsDTOuests : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("fetch pending school fee fpsDTOuests: start process");
		FetchPendFeeReqAdmDTO fpsDTO=(FetchPendFeeReqAdmDTO)ioMessage;
		
		List<FMTJoinFCT> pendFee = uautDAO.fetchAllPendingFees(fpsDTO.getInstn_id(),fpsDTO.getAdmNo());
        if(pendFee ==null || pendFee.isEmpty()){
        	throw new PortalException(PortalException.NO_SCHOOL_BULK_REQUEST);
        }else{
        	fpsDTO.setPendList((ArrayList<FMTJoinFCT>) pendFee);
        	fpsDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
        	fpsDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
        	return fpsDTO;
        }		
	}

}


package com.fonepaisa.portal.impl;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class CommonImpl {
	
	@Autowired
	private AuthorizeMessageVO authMessageVO;
	@Autowired
	private AATMAUtil aatmaUtil;
	Logger log = Logger.getLogger(CommonImpl.class);
	public void authorize(PortalSession portalSession, CommonRequestDTO commonRequestDto) throws PortalException {
		
		log.info("auth req before  "+authMessageVO.toString());
		if (commonRequestDto.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
		    authMessageVO.setInstnId(commonRequestDto.getId());
		}
		else {
		    authMessageVO.setInstnId(commonRequestDto.getInstn_id());    
		}
		authMessageVO.setUserId(commonRequestDto.getUser_id());
		authMessageVO.setFmtUserId(commonRequestDto.getFmt_user_id());
		authMessageVO.setToken(commonRequestDto.getToken());
		authMessageVO.setMsgHash(commonRequestDto.getSign());
		authMessageVO.setHashInput(commonRequestDto.getHash_input());
		log.info("cmmon req "+commonRequestDto.toString());
		log.info("auth req mid  "+authMessageVO.toString());
		if(commonRequestDto.getDevice_id().length() > FrameWorkConstants.DEVICE_LENGTH){
			log.info("device id length is more ");	
			authMessageVO.setDeviceId(commonRequestDto.getDevice_id());
			authMessageVO.setDeviceType("");
		}
		else {
			log.info("device id length is proper");
			authMessageVO.setDeviceType(commonRequestDto.getDevice_id());
			authMessageVO.setDeviceId("");
		}
		log.info("auth req "+authMessageVO.toString());
		if ( 0 != aatmaUtil.authorizeMessage(portalSession,authMessageVO)){
        	throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
        }
		return ;
	}
	public void setResponseMsg(PortalSession portalSession,
			CommonRequestDTO ioMsg, PortalException e) {
		if(e != null) {
			ioMsg.setResp_code(PortalException.getCode(e.getMessage()));
			ioMsg.setResp_msg(PortalException.getDescription(e.getMessage()));
		}
	}


}

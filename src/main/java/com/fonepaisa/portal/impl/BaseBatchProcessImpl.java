package com.fonepaisa.portal.impl;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.exception.PortalException;

public class BaseBatchProcessImpl extends CommonImpl{
	public void init(PortalSession portalSession, BatchProcessDTO ioMsg)
			throws PortalException {
		// TODO Auto-generated method stub
		
	}
	public void authorize(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		super.authorize(portalSession, (CommonRequestDTO) BatchProcessDTO);
		return;
	}
	public void setResponseMsg(PortalSession portalSession, BatchProcessDTO ioMsg,PortalException e){
		super.setResponseMsg(portalSession, ioMsg, e);
	}
}
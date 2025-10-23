package com.fonepaisa.portal.handler;

import java.sql.Date;

import org.json.simple.parser.ParseException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.AuditUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
@Transactional
public class BaseAuditLogHandler {

	public void create(PortalSession portalSession, String messageName,
			boolean tobeVerified, Character action,Character status,String messageString,ProcessMetaVO processMetaVO, Date date) throws PortalException, ParseException {
		if (tobeVerified){
			AuditUtil.createVerificationRec(portalSession,action,status,messageString,processMetaVO,date);
		}
		else {
			AuditUtil.createAuditRec(portalSession,action,status,messageString,processMetaVO,date);
					
		}
			
		return;
	}

	public void reject(PortalSession portalSession, CommonRequestDTO ioMsg,Date date) throws PortalException {
		AuditUtil.reject(portalSession,date);
	}

	public void verify(PortalSession portalSession, CommonRequestDTO ioMsg, Date date) throws PortalException {
		AuditUtil.verify(portalSession,date);
		
	}

}

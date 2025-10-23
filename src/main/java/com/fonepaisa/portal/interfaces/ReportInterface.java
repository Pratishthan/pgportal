package com.fonepaisa.portal.interfaces;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.hibernate.Session;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.InquireResultRecDTO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.ReportMetaVO;

@Component("ReportInterface")
public interface ReportInterface {
	String getType();
	String getHash(PortalSession portalSession,InquiryRequestDTO processDto) throws PortalException;
	void authorize(PortalSession portalSession,InquiryRequestDTO processDto) throws PortalException;
	void init(PortalSession portalSession, InquiryRequestDTO ioMsg)throws PortalException;
	void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)throws PortalException;
	void setResponseMsg(PortalSession portalSession, InquiryRequestDTO ioMsg,PortalException e);
	ReportMetaVO getMetaInfo(PortalSession portalSession);
	Session getDBSession(PortalSession portalSession);
	InquireResultRecDTO setResultSet(PortalSession fPortalSession, ResultSet rs);
	PreparedStatement fetchPreparedStatment(Connection connection,InquiryRequestDTO fInqMsg) throws PortalException;
	String getEntityId(PortalSession fPortalSession,InquiryRequestDTO ioMsg);
	boolean prepareRecord(PortalSession fPortalSession,InquireResultRecDTO rec, InquiryRequestDTO fInqMsg);

}

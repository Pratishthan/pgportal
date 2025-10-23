package com.fonepaisa.portal.handler;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.QryFactory;
import com.fonepaisa.portal.interfaces.QryInterface;

@Component("qryHandler")
@Transactional(readOnly = true)
public class QryHandler extends BaseProcessHandler{
	public static final String QRY = "qry";
	@Autowired
	private QryFactory queryFactory;
	public static Logger log = Logger.getLogger(QryHandler.class);
	private String prepareResponse(PortalSession portalSession, String msgName,
			String action,String format,QryDTO ioMsg,
			QryInterface queryInterface,HttpServletResponse response){
		if (format.equalsIgnoreCase("json")){
			ObjectMapper mapper = new ObjectMapper();
			try {
				return mapper.writeValueAsString(ioMsg);
			} catch (JsonProcessingException e) {
				log.error(LoggerUtil.getStackTrace(e));
			}	
		}
		JSONObject defaultResponse = new JSONObject(); 
		try {
			defaultResponse.put("error_code","7999");

			defaultResponse.put("error_desc","Unable to respond.");
		}catch (JSONException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
		return defaultResponse.toString();
	}

	private void respond(PortalSession portalSession, String msgName,String action,String format,
			QryDTO ioMsg,QryInterface queryInterface,
			HttpServletResponse response){
		
		String responseString=this.prepareResponse(portalSession, msgName, action, format, ioMsg, queryInterface,response);
		try {
			response.setStatus(HttpServletResponse.SC_OK);
			response.getWriter().write(responseString);
			response.getWriter().flush();
			response.getWriter().close();
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
	}
	public void fetch(String msgName,String format,Object  ioMsg,  HttpServletRequest request, HttpServletResponse response)   {

		try {
			if (format == null){
				format="json";
			}
			QryDTO queryMsg=(QryDTO) ioMsg;
			PortalSession portalSession=init(request.getSession().getId(),msgName,QRY);
			/*Initialize Service */
			queryMsg.initialize(portalSession,request);
			portalSession.setData(queryMsg);
			log.info(LoggerUtil.getEventMessage(LoggerUtil.START, "", portalSession));
			QryInterface queryInterface=getQueryFactory().getService(msgName);
			try {
				if (queryMsg.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)){
					String hashValue=queryInterface.getHash(portalSession,queryMsg);
					queryMsg.setHash_input(hashValue);
				}
				queryInterface.authorize(portalSession,queryMsg);
				log.info(LoggerUtil.getEventMessage(LoggerUtil.INIT, "", portalSession));
				queryInterface.init(portalSession,queryMsg);
				log.info(LoggerUtil.getEventMessage(LoggerUtil.VALIDATE, "", portalSession));
				queryInterface.validate(portalSession,queryMsg);
				log.info(LoggerUtil.getEventMessage(LoggerUtil.FETCH,"", portalSession));
				queryInterface.fetch(portalSession,queryMsg);
			
			} catch (PortalException e) {
				portalSession.setData(ioMsg);
				log.info(LoggerUtil.getErrorMessage(e, portalSession));
				queryInterface.setResponseMsg(portalSession,queryMsg, e);
				respond(portalSession, msgName, QRY, format, queryMsg, queryInterface,response);
				return;
			}
			catch (Exception e){
				portalSession.setData(ioMsg);
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				respond(portalSession, msgName, QRY, format, queryMsg, queryInterface,response);
				return;

			}
			if(!CommonUtil.isSet(queryMsg.getResp_code())){
				queryMsg.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			}
			if(!CommonUtil.isSet(queryMsg.getResp_msg())){
				queryMsg.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}
			if (log.isDebugEnabled()){
				portalSession.setData(ioMsg);	
				log.debug(LoggerUtil.getEventMessage(LoggerUtil.COMPLETED, "", portalSession));
			}	
			respond(portalSession, msgName,QRY, format, queryMsg, queryInterface,response);
		}
		catch (Exception e){
			log.error(LoggerUtil.getStackTrace(e));
		}

		return;
	}
	public QryFactory getQueryFactory() {
		return queryFactory;
	}
	public void setQueryFactory(QryFactory queryFactory) {
		this.queryFactory = queryFactory;
	}

}

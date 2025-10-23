package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.persistence.PropertyHandler;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.inquiry.QrCodeGeneratorDTO;
import com.fonepaisa.portal.dto.process.ClientConfigDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.security.KeyGenerator;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Component
public class ClientConfigGenerateImpl extends ProcessImpl implements ProcessRequestInterface{
	static Logger log = Logger.getLogger(ClientConfigGenerateImpl.class.getName());
	
	@Override
	public String getType() {
		
		return ProcessRequestConstants.CLIENT_CONFIG_GENERATE;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		ClientConfigDTO reqMsg=(ClientConfigDTO) ioMsg;
		if(!reqMsg.getApp_type().equals(UploadConstants.UPLOAD_CLIENT)){
			throw new PortalException(PortalException.INVALID_APP_TYPE);
		}
		if(CommonUtil.isSet(ioMsg.getInstn_id())==false){
			ioMsg.setInstn_id(ioMsg.getId());
		}
		if(CommonUtil.isSet(ioMsg.getInstn_id())==false){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		return;
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		ClientConfigDTO reqMsg=(ClientConfigDTO) ioMsg;
		log.info("Process...... ");
		/*Generate private and Public keys.*/
		JSONObject setupJson=KeyGenerator.generateKeyPair(portalSession, reqMsg.getApp_type(), reqMsg);
		log.info("Process...... "+setupJson.toJSONString());
		
		/*Prepare json data*/
		setupJson.put("id",reqMsg.getInstn_id());
		setupJson.put("url",PropertyImpl.fetchBaseUrl(portalSession));
		reqMsg.setContent(setupJson.toJSONString());
		log.info("Process...... "+setupJson.toJSONString());
		return;
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		entityKeys.add("app_type");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(ClientConfigDTO.class);
		return processMetaVO;
	}

}

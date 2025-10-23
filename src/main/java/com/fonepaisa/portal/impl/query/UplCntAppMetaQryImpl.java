package com.fonepaisa.portal.impl.query;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PdtUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.QryConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.dto.inquiry.AppMetaDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.QryImpl;
import com.fonepaisa.portal.interfaces.QryInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class UplCntAppMetaQryImpl  extends QryImpl implements QryInterface{


	@Autowired
	private AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(UplCntAppMetaQryImpl.class.getName());
	
	@Override
	public String getType() {
		return QryConstants.UPL_CLNT_META_INFO;
	}
	
	@Override
	public String getHash(PortalSession portalSession, QryDTO ioMsg)
			throws PortalException {
		return ioMsg.getId()+"#"+ioMsg.getTime()+"#";
	}
	@Override
	public void authorize(PortalSession portalSession, QryDTO queryDto) throws PortalException {
		aatmaUtil.authorizeUploadClientMessage(portalSession,(CommonRequestDTO)queryDto);
		return; 
	}
	@Override
	public void validate(PortalSession portalSession, QryDTO ioMsg)
			throws PortalException {
		AppMetaDTO request =  (AppMetaDTO) ioMsg;
		CommonUtil.validateMandatoryInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		return;
	}

	@Override
	public void fetch(PortalSession portalSession, QryDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		log.info("upload client");
		AppMetaDTO request =  (AppMetaDTO) ioMsg;
		JSONObject metaData = PdtUtil.getServiceProgramMetaData(portalSession,request.getMerchant_id(), QryConstants.UPL_CLNT_META_INFO);
		request.setMeta_info(metaData.toJSONString());
		return;
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(AppMetaDTO.class);
		return processMetaVO;
	}
		
}

package com.fonepaisa.portal.impl.query;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PdtUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.QryConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.dto.inquiry.FileMetaDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.QryImpl;
import com.fonepaisa.portal.interfaces.QryInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class UploadFileInfoQryImpl  extends QryImpl implements QryInterface{
	static Logger log = Logger.getLogger(UploadFileInfoQryImpl.class.getName());

	@Override
	public String getType() {
		return QryConstants.UPLOAD_FILE_INFO;
	}

	@Override
	public void validate(PortalSession portalSession, QryDTO ioMsg)
			throws PortalException {
		FileMetaDTO request =  (FileMetaDTO) ioMsg;
		log.info("Validation ---start");
		CommonUtil.validateMandatoryInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		log.info("Validation ---start");
		CommonUtil.validateMandatoryInput(request.getFile_name(),TypeConstants.FILE_NAME_LENGTH,PortalException.INVALID_FILE);
		CommonUtil.validateNonMandatoryInput(request.getUrl(),TypeConstants.URI_LENGTH,PortalException.INVALID_URL);
		return;
	}

	@Override
	public void fetch(PortalSession portalSession, QryDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		log.info("upload client");
		FileMetaDTO request =  (FileMetaDTO) ioMsg;
		JSONObject metaData = PdtUtil.getServiceProgramMetaData(portalSession,request.getMerchant_id(), QryConstants.UPL_CLNT_META_INFO);
		/*{ "rules": [ { "pattern": "CollectPay[a-z,A-Z,0-9]*.xls", "url": "portal\/bulk\/collect\/pay", "params":[ { "extract": "[a-z,A-Z]+", "index": 0, "id": "pg_id", "type": "string" }, { "extract": "[0-9]+", "format": "ddMMyy", "index": 0, "id": "settlement_Date", "type": "date" }, { "extract": "", "index": 0, "id": "Name", "type": "default", "value": "Pradosh" } ] }, { "pattern": "CollectPay[a-z,A-Z,0-9]*.csv", "url": "portal\/bulk\/collect\/pay" }, { "pattern": "CollectPay[a-z,A-Z,0-9]*.xlsx", "url": "portal\/bulk\/collect\/pay" }, { "pattern": "AccPayable[a-z,A-Z,0-9]*.csv", "url": "portal\/accounts\/cashout" }, { "pattern": "AccPayable[a-z,A-Z,0-9]*.xls", "url": "portal\/accounts\/cashout" }, { "pattern": "AccPayable[a-z,A-Z,0-9]*.xlsx", "url": "portal\/accounts\/cashout" } ] }*/
		JSONArray rules=(JSONArray) metaData.get(UploadConstants.RULES);
		if(rules != null) {
			for(int i=0; i < rules.size();i++) {
				JSONObject rule=(JSONObject) rules.get(i);
				if(rule == null) { continue;}
				String pattern=(String) rule.get(UploadConstants.PATTERN);
				if(pattern == null) { continue;}
				if (request.getFile_name().matches(pattern)) {
					String url = (String) rule.get(UploadConstants.URL);
					if(CommonUtil.isSet(request.getUrl())) {
						if(url.equalsIgnoreCase(request.getUrl())) {
							JSONObject params = CommonUtil.fetchRequestParams(request.getFile_name(), (JSONArray) rule.get(UploadConstants.PARAMS));
							request.setParam_info(params.toJSONString());
							return;
						}
					}
					else {
						JSONObject params = CommonUtil.fetchRequestParams(request.getFile_name(), (JSONArray) rule.get(UploadConstants.PARAMS));
						request.setParam_info(params.toJSONString());
						request.setUrl(url);
						return;
					}
					

				}
			}
		}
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
		processMetaVO.setMessageClass(FileMetaDTO.class);
		return processMetaVO;
	}

}

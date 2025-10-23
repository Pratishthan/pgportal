package com.fonepaisa.portal.impl.process;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.HttpRequestHandler;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.GENEpgVerifyAddressDTO;
import com.fonepaisa.portal.dto.process.VPADetailsFetchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class VPADetailsFetchIMPL  extends ProcessImpl implements ProcessRequestInterface{


	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(VPADetailsFetchIMPL.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.VPA_DETAILS_FETCH;
	}
	@Override
	public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		VPADetailsFetchDTO request =  (VPADetailsFetchDTO) ioMsg;
		return request.getVpa()+Constants.HASH_DELIMITER+request.getTime()+Constants.HASH_DELIMITER;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		VPADetailsFetchDTO request =  (VPADetailsFetchDTO) ioMsg;
		
		CommonUtil.validateMandatoryInput(request.getVpa(),TypeConstants.VPA_MAX_LENGTH,PortalException.VPA_INVALID);
		if(StringUtils.countOccurrencesOf(request.getVpa(), "@")!=1) {
			throw new PortalException(PortalException.VPA_INVALID);
		}
		CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		if(!CommonUtil.isSet(request.getTime())) {
			throw new PortalException(PortalException.TIME_MANDATORY);
		}
		if(CommonUtil.regexValidation(request.getTime(), Constants.INVALID_NUMBER_REGEX)) {
			throw new PortalException(PortalException.INVALID_TIME_DATA);
		}
		Merchant_Master_Table memt = MerchantUtil.fetchMerchant(portalSession, request.getInstn_id());
		if(memt== null) {
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		return;
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		log.info("subsidy status process");
		VPADetailsFetchDTO request =  (VPADetailsFetchDTO) ioMsg;
		
		String genEPGUrl;
		try {
			genEPGUrl = PropertyImpl.fetchGenEPGURL(portalSession) ;
			genEPGUrl += Constants.VPA_VALIDATE_IBL_SUB_URL;
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e,portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		GENEpgVerifyAddressDTO vpafetch = new GENEpgVerifyAddressDTO();
		vpafetch.setVirtual_address(request.getVpa());
		log.debug(" vpa fetch "+vpafetch.toString());
		String response = "";
		try{
			response = HttpRequestHandler.sendHttpPOSTRequest(CommonUtil.createJsonStrFromObj(vpafetch)
				, genEPGUrl, null);
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e,portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		 ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		try {
			vpafetch = objectMapper.readValue(response,
					GENEpgVerifyAddressDTO.class);
			if(vpafetch.getStatus().equals(Constants.SUCCESS)) {
				request.setStatus(Constants.SUCCESS);
				request.setName(vpafetch.getName());
				return;
			}else if(vpafetch.getStatus().equals(Constants.FAILED)) {
				request.setName(vpafetch.getName());
			}
			throw new PortalException(PortalException.VPA_NOT_AVAILABLE);
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e,portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("vpa");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("vpa");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(VPADetailsFetchDTO.class);
		return processMetaVO;
	}
		
}

package com.fonepaisa.fpportal.handler;

import java.security.NoSuchAlgorithmException;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.StrQrObjFetchDTO;
import com.fonepaisa.portal.security.HashGenerator;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchStrQRObj")
public class FetchStrQRObj  implements ServiceRequestHandlerInterface{
	@Autowired
	UIService uiservice;
	@Autowired
	private UautDAO uautDAO;
	static Logger log = Logger.getLogger(BulkCollectPayment.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info(" fetch str qr  handler: Create Auth Object started");
		StrQrObjFetchDTO strqrObj = (StrQrObjFetchDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		authorizeMessageVO.setFmtUserId(strqrObj.getFmt_user_id());
		authorizeMessageVO.setDeviceId(strqrObj.getDevice_id());
		authorizeMessageVO.setInstnId(strqrObj.getInstn_id());
		authorizeMessageVO.setToken(strqrObj.getToken());
		authorizeMessageVO.setUserId(strqrObj.getUser_id());
		log.info(" fetch str qr handler: Create Auth Object completed");
		return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {

		StrQrObjFetchDTO strqrObj = (StrQrObjFetchDTO)ioMessage;
		log.info(" fetch str qr generate: start validation__ " + strqrObj.toString());

		if (strqrObj.getToken() == null){
			strqrObj.setToken("");
		}
		if (strqrObj.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (strqrObj.getInstn_id() == null || strqrObj.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (strqrObj.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (strqrObj.getUser_id() == null ){
			strqrObj.setUser_id("");
		}
		if (strqrObj.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (strqrObj.getStore_id() == null || strqrObj.getStore_id().trim().isEmpty()){
			throw new PortalException(PortalException.STORE_ID_MANDATORY);
		}
		if (strqrObj.getMerchant_id() == null || strqrObj.getMerchant_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (strqrObj.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		log.info(" fetch str qr generate  : completed validation"+strqrObj);
	}
	@SuppressWarnings("unchecked")
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info(" fetch str qr  detail handler: process started");
		StrQrObjFetchDTO strqrObj = (StrQrObjFetchDTO)ioMessage;
		Merchant_Store_Table mest = uautDAO.fetchMerchantStoreDtls(strqrObj.getMerchant_id(), strqrObj.getStore_id());
		if(mest == null){
			throw new PortalException(PortalException.NOT_SETUP);
		}else{
			JSONObject json = new JSONObject();
			json.put("fpMerch", strqrObj.getMerchant_id());
			json.put("fpStore", strqrObj.getStore_id());
			json.put("fpS_code", mest.getShort_code());
			json.put("qrType", "001");
			String hashInput = strqrObj.getMerchant_id()+"|001|"+Constants.MER_QR_SEED_DATA;
			try {
				log.info("string for hash generation"+hashInput);
				byte[] hashBytes = HashGenerator.generateHash(hashInput.getBytes(), "SHA1");
				json.put("fpTok", CommonUtil.bytesToHexString(hashBytes));
				strqrObj.setQrObj(json.toJSONString());
				strqrObj.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				strqrObj.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
				log.info("fetch str qr detail handler: process completed");
				return strqrObj;
			}catch(NoSuchAlgorithmException e) {
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}
	}
}

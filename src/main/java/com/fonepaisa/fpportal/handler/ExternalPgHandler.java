package com.fonepaisa.fpportal.handler;

import java.util.HashMap;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ExtPgRefDTO;
import com.fonepaisa.fpportal.dto.PaymentInquiryDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("extPgReference")
public class ExternalPgHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(ExternalPgHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("ExtPgRefHandler: Create Auth Object");
		ExtPgRefDTO extPgRefDTO = (ExtPgRefDTO) ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(extPgRefDTO.getInstnId());
		authorizeMessageVO.setUserId(extPgRefDTO.getUserId());
		authorizeMessageVO.setToken(extPgRefDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput = extPgRefDTO.getToken() + Constants.HASH_DELIMITER;
		hashInput += extPgRefDTO.getInstnId() + Constants.HASH_DELIMITER;
		hashInput += extPgRefDTO.getUserId();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput, uautDAO));
		} catch (Exception e) {
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("ExtPgRefHandler : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("ExtPgRefHandler : start validation");

		ExtPgRefDTO extPgRefDTO = (ExtPgRefDTO) ioMessage;
		log.info("ExtPgRefHandler : start validation__ " + extPgRefDTO.toString());

		if (extPgRefDTO.getToken() == null) {
			extPgRefDTO.setToken("");
		}
		if (extPgRefDTO.getToken().length() > TypeConstants.TOKEN_LENGTH) {
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (extPgRefDTO.getInstnId() == null || extPgRefDTO.getInstnId().trim().isEmpty()) {
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (extPgRefDTO.getInstnId().length() > TypeConstants.INSTITUTION_LENGTH) {
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (extPgRefDTO.getInstnId() == null) {
			extPgRefDTO.setUserId("");
		}
		if (extPgRefDTO.getInstnId().length() > TypeConstants.USER_ID_LENGTH) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		extPgRefDTO.setResponseCode("");
		extPgRefDTO.setResponseMsg("");
		log.info("ExtPgRefHandler : completed validation" + extPgRefDTO);
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("ExtPgRefHandler : start process" + ioMessage);
		ExtPgRefDTO extPgRefDTO = (ExtPgRefDTO) ioMessage;
		extPgRefDTO = uautDAO.fetchExternalPgRefDetail(extPgRefDTO);
		if (extPgRefDTO.getResponseData().get("Reference") != null) {
			log.info("ExtPgRefHandler : completed process" + extPgRefDTO);
			log.info("InquiryPayment: start process");
			ProcessPaymentVO processPaymentVO = new ProcessPaymentVO();
			processPaymentVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
			if (processPaymentVO.getAcquiringDevice().equals("")) {
				processPaymentVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
			}
			if (processPaymentVO.getOrigDeviceType().equals("")) {
				processPaymentVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
			}
			PayeeDetailsVO payeeDet = new PayeeDetailsVO();
			payeeDet.setAddressType("M");
			payeeDet.setAddress(extPgRefDTO.getInstnId());
			processPaymentVO.setDate("");
			processPaymentVO.setTime("");
			processPaymentVO.setStan("");
			processPaymentVO.setRRN("");
			processPaymentVO.setResponseCode("");
			processPaymentVO.setResponseMsg("");
			processPaymentVO.setTxnType(AATMAConstants.INQUIRE_PAYMENT);
			processPaymentVO.setUserId(extPgRefDTO.getUserId());
			processPaymentVO.setToken(extPgRefDTO.getToken());
			processPaymentVO.setInstnId(extPgRefDTO.getInstnId());
			processPaymentVO.setPaymentReference(extPgRefDTO.getResponseData().get("Reference"));
			log.info("__" + processPaymentVO.toString());
			aatmaRequestsUtil.processPayment(processPaymentVO, uautDAO);
			HashMap<String, String> hm = extPgRefDTO.getResponseData();
			try {
				JSONParser parser = new JSONParser();
				JSONArray data_json = (JSONArray) parser.parse(processPaymentVO.getResendMessageData());
				JSONObject dataJSON = (JSONObject) data_json.get(1);
				JSONObject firstpayer = null;
				if (processPaymentVO.getResponseCode().contains("0000")) {
					if (((String) dataJSON.get("instn_id")).contains("FP")) {
						hm.put("UserID", null);
					} else {
						hm.put("UserID", (String) dataJSON.get("user_id"));
						hm.put("fmt_user_id", (String) dataJSON.get("fmt_user_id"));
					}
					hm.put("StoreID", (String) dataJSON.get("store_id"));
					hm.put("OriginalStatus", (String) dataJSON.get("status"));
					JSONArray payee_list = (JSONArray) dataJSON.get("payee_list");
					firstpayer = (JSONObject) payee_list.get(0);
					hm.put("InstnId", (String) firstpayer.get("instn_id"));
				} else {
					hm.put("UserID", null);
					// hm.put("InstnId",null);
					hm.put("StoreID", null);
					hm.put("OriginalStatus", null);
				}
				String storeName = uautDAO.getStoreName((String) dataJSON.get("store_id"),
						(String) firstpayer.get("instn_id"));
				String instnName = uautDAO.getInstnName((String) firstpayer.get("instn_id"));
				hm.put("StoreName", storeName);
				hm.put("InstnName", instnName);
			} catch (Exception e) {
				e.getMessage();
			}
			extPgRefDTO.setResponseData(hm);
			extPgRefDTO.setReference(processPaymentVO.getPaymentReference());
			log.info("InquiryPayment : completed process");
		}
		return extPgRefDTO;
	}
}

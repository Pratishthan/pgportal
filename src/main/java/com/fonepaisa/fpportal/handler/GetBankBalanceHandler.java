package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.GetBalanceGenEPGReqDTO;
import com.fonepaisa.fpportal.dto.GetBankBalanceDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.HttpRequestHandler;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.exception.PortalException;

@Service("GetBankBalanceHandler")
public class GetBankBalanceHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(GetBankBalanceHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("Get bank balance  : Create Auth Object");
		GetBankBalanceDTO getBalDTO = (GetBankBalanceDTO) ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(getBalDTO.getInstn_id());
		authorizeMessageVO.setUserId(getBalDTO.getUser_id());
		authorizeMessageVO.setToken(getBalDTO.getToken());
		authorizeMessageVO.setDeviceType(getBalDTO.getDevice_type());
		log.info("Get bank balance  : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Get bank balance  : start validation");
		GetBankBalanceDTO getBalDTO = (GetBankBalanceDTO) ioMessage;
		if (getBalDTO.getToken() == null) {
			getBalDTO.setToken("");
		}
		if (getBalDTO.getToken().length() > TypeConstants.TOKEN_LENGTH) {
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (getBalDTO.getInstn_id() == null
				|| getBalDTO.getInstn_id().trim().isEmpty()) {
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (getBalDTO.getInstn_id().length() > TypeConstants.INSTITUTION_LENGTH) {
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (!uautDAO.isOperations(getBalDTO.getInstn_id())) {
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (getBalDTO.getUser_id() == null) {
			getBalDTO.setUser_id("");
		}
		if (getBalDTO.getUser_id().length() > TypeConstants.USER_ID_LENGTH) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (getBalDTO.getBank_acct_id() == null
				|| getBalDTO.getBank_acct_id().trim().isEmpty()) {
			throw new PortalException(PortalException.BANK_ACCT_ID_MANDATORY);
		}
		log.info("Get bank balance  : completed validation");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Get bank balance : start process");
		GetBankBalanceDTO getBalDTO = (GetBankBalanceDTO) ioMessage;
		BAM result = uautDAO.fetchBAMRec(getBalDTO.getBank_acct_id());
		if (result != null) {
			if (result.getChk_bal_enabled() == 'Y') {
				String genEPGUrl;
				GetBalanceGenEPGReqDTO getBal = new GetBalanceGenEPGReqDTO();
				getBal.setAcc_no(result.getBank_acct_number());
				getBal.setCust_id(result.getBank_consumer_id());
				try {
					genEPGUrl = uautDAO.fetch_1(uautDAO,
							Constants.GEN_EPG_URL_PMP_TAG).getValue();
					log.info("requesting data " + getBal.toString());
					String requestMsg = CommonUtil
							.createJsonStrFromObj(getBal);
					log.info("requesting string " + requestMsg);
					String response = HttpRequestHandler.sendHttpPOSTRequest(
							requestMsg, genEPGUrl + "/" + result.getBank_id()
									+ Constants.GEN_EPG_GET_BAL_SUB_URL, null);
					log.info("response string " + response);
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					getBal = objectMapper.readValue(response,
							GetBalanceGenEPGReqDTO.class);
					log.info("mapped json " + getBal.toString());
					getBalDTO.setResp_code(getBal.getErr_code());
					getBalDTO.setResp_msg(getBal.getErr_msg());
					getBalDTO.setBalance(getBal.getBal_amt());
				} catch (PortalException e) {
					e.printStackTrace();
					throw e;
				} catch (Exception e) {
					e.printStackTrace();
					getBalDTO.setResp_code("7999");
					getBalDTO.setResp_msg("SYSTEM ERROR!!");
				}
			}
		}else{
			throw new PortalException(PortalException.NOT_SETUP);
		}
		return getBalDTO;
	}
}
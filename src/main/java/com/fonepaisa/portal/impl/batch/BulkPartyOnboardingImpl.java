package com.fonepaisa.portal.impl.batch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.BERTUtil;
import com.fonepaisa.portal.common.BETUtil;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.BERT;
import com.fonepaisa.portal.db.core.BET;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.AddUserVO;
import com.fonepaisa.portal.dto.process.BulkPartyOnboardingDTO;
import com.fonepaisa.portal.dto.process.invoice.PartyVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.handler.BaseBatchProcessHandler;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class BulkPartyOnboardingImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface {
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(BulkPartyOnboardingImpl.class);

	@Override
	public String getType() {
		return BatchConstants.BULK_PARTY_ONBOARDING;
	}

	@Override
	public String getHash(PortalSession portalSession, BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void init(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		BulkPartyOnboardingDTO request = (BulkPartyOnboardingDTO) ioMsg;
		log.info("Validate Request for Add");
		CommonUtil.commonValidation(portalSession, request);
		if (CommonUtil.isSet(request.getRequest_id()) == false) {
			Calendar cal = Calendar.getInstance();
			request.setRequest_id(cal.get(Calendar.YEAR) + cal.get(Calendar.MONTH) + cal.get(Calendar.DATE)
					+ cal.get(Calendar.HOUR) + CommonUtil.generateRandomString(4));
		}
		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
		CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,
				PortalException.INSTITUTION_ID_INVALID);
		JSONParser jsonParser = new JSONParser();
		PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getMerchant_id());
		try {
			String merchantParams = PropertyImpl.fetchProperty(portalSession, pym.getReln_code());
			JSONObject json = (JSONObject) jsonParser.parse(merchantParams);
			portalSession.storeObject(InvoiceConstants.DEFAULT_PARTY_TYPE,
					json.get(InvoiceConstants.DEFAULT_PARTY_TYPE));
		} catch (ParseException e) {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		log.info("Validate Request for Add completed");
		return;

	}

	@Override
	public void validateRequestForModify(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		PartyVO rec = (PartyVO) ioMsg;
		log.info("validateRecordForAdd");
		rec.setCountry_code(InvoiceConstants.COUNTRY_CODE);
		BulkPartyOnboardingDTO request = (BulkPartyOnboardingDTO) portalSession.getMesgData();
		rec.setType((String) portalSession.getObject(InvoiceConstants.DEFAULT_PARTY_TYPE));
		if(CommonUtil.isSet(rec.getResp_code())){
			throw new PortalException(rec.getResp_code());
		}
		PartyMasterUtil.validatePartyDetails(portalSession, rec, request.getMerchant_id());
		log.info("validateRecordForAdd completed");
	}

	@Override
	public void addRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		log.info("add record");
		PartyVO rec = (PartyVO) ioMsg;
		BulkPartyOnboardingDTO request = (BulkPartyOnboardingDTO) portalSession.getMesgData();
		PartyMasterUtil.createParty(portalSession, request.getMerchant_id(), rec, request, aatmaUtil);
		PartyMasterUtil.createBulkPartyUser(portalSession, request.getMerchant_id(), rec, request, aatmaUtil);
		log.info("add record completed");
	}

	@Override
	public void validateRecordForModify(PortalSession portalSession, BatchProcessRecordDTO ioMsg)
			throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void modifyRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void setResponseMsg(PortalSession portalSession, BatchProcessDTO ioMsg, PortalException e) {
		// TODO Auto-generated method stub

	}

	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("fetchResultSetFromMsg");
		BulkPartyOnboardingDTO reqMsg = (BulkPartyOnboardingDTO) ioMsg;
		return reqMsg.getRequests();
	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO ioMsg, JSONArray requestsArray) throws PortalException {
		log.debug("fetch result set");
		BulkPartyOnboardingDTO reqMsg = (BulkPartyOnboardingDTO) ioMsg;
		log.debug("fetch result set add request");
		ArrayList<PartyVO> requests = (ArrayList<PartyVO>) CommonUtil.generateArrayListFromJsonArray(requestsArray,
				PartyVO.class, portalSession);
		HashMap<String, Integer> hashmap = new HashMap<>();
		
		for (int i = 0; i < requests.size(); i++) {
			if (CommonUtil.isSet(requests.get(i).getParty_code())) {
				if (hashmap.containsKey(requests.get(i).getParty_code())) {
					log.info("duplicate party code "+ requests.get(i).getParty_code());
					requests.get(i).setResp_code(PortalException.DUPLICATE_EXT_PARTY_ID);
					requests.get(hashmap.get(requests.get(i).getParty_code())).setResp_code(PortalException.DUPLICATE_EXT_PARTY_ID);
				} else {
					hashmap.put(requests.get(i).getParty_code(), i);
				}
			}
		   requests.get(i).setSrl_num(CommonUtil.getPaymentRequestSrlNum(i));
		}
		reqMsg.setRequests(requests);
		return;

	}

	@Override
	public void postAddRequest(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		log.info("postAddRequest");
		BulkPartyOnboardingDTO request = (BulkPartyOnboardingDTO) ioMsg;
		String batch_id = (String) portalSession.getObject(Constants.BATCH_ID);
		String session_id = (String) portalSession.getAttributes().get(PortalSession.LOG_SESSION);
		log.info("bet record insertion started");
		BETUtil.createBETRec(portalSession, request, batch_id, Constants.FDM_BATCH_PROG, AATMAConstants.ADD_USER,
				batch_id, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
				session_id, BatchConstants.CALLBACK_ACTION_POST_PROCESS);
		log.info("bet record created successfully");
		log.info("postAddRequest completed");
		return;
	}

	@Override
	public void postModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request, PortalSession portalSession, BatchProcessDTO ioMsg)
			throws PortalException {
		log.info("fetchEntityFromMsg");
		BulkPartyOnboardingDTO reqMsg = (BulkPartyOnboardingDTO) ioMsg;
		return reqMsg.getMerchant_id();
	}

	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		BatchProcessMetaVO batchProcessMetaVo = new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(BulkPartyOnboardingDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_PROCESS);
		batchProcessMetaVo.setResultSetClass(PartyVO.class);
		return batchProcessMetaVo;
	}

	@Override
	public void validateRequestForProcess(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void validateRequestForExecute(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void preAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
       String batch_id = CommonUtil.getBetBatchID(portalSession);
       portalSession.storeObject(Constants.BATCH_ID, batch_id);
	}

	@Override
	public void preModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void preProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void postProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		log.info("post process is called");
		BulkPartyOnboardingDTO request = (BulkPartyOnboardingDTO) batchIOMsg;
		int totCount = 0;
		int failureCount = 0;
		String session_id = (String) portalSession.getAttributes().get(PortalSession.LOG_SESSION);
		BET bet = BETUtil.fetchBETRec(portalSession, session_id);
		for (PartyVO party : request.getRequests()) {
			log.debug("request id: " + bet.getBatch_id() + " srl_num: " + party.getSrl_num()
					+ " Post process Code Msg - " + " Resp_code: " + party.getResp_code() + " Resp_msg: "
					+ party.getResp_msg() + " status_flg: " + party.get_status_flg());
			if (CommonUtil.hasError(party) == false) {
				totCount = totCount + 1;
				BERT bert = BERTUtil.fetchBERTRec(portalSession, bet.getBatch_id(), party.getSrl_num());
				if (bert == null) {
					party.set_status_flg(BaseBatchProcessHandler.PROCESS_FAILED);
					party.setResp_code(PortalException.getDescription(PortalException.PROCESS_FAILED));
					failureCount = failureCount + 1;
					log.debug("Post process - no bert, request id: " + bet.getBatch_id()+ " srl_num: "
							+ party.getSrl_num() + "-- Failed");
					continue;
				}
				log.debug("bert record fetched - " + CommonUtil.createJsonObjFromObj(bert).toString());
				if (bert.getResp_code().equals(Constants.SUCCESS_CODE)) {
					party.set_status_flg(BaseBatchProcessHandler.PROCESS_SUCCESSFULLY);
					party.setResp_code(PortalException.SUCCESSFUL);
					party.setResp_msg(bert.getResp_msg());
					log.debug("Post process - request id: " + bet.getBatch_id() + " srl_num: "
							+ party.getSrl_num() + "-- Successful");
				} else {
					PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnRelnInstnandExtID(portalSession,
							request.getMerchant_id(), party.getParty_code());
					String operatorUser = pym.getParty_instn_id();
					String operatorRole = Constants.BUYER_USER_OPERATOR_ROLE;
					String excp_reason = "User with user id: " + pym.getParty_instn_id() + " creation failure due to: "
							+ bert.getResp_msg();
					AddUserVO operatorUserData = PartyMasterUtil.getUserData(portalSession, request.getMerchant_id(),
							operatorUser, operatorRole, pym, aatmaUtil, batchIOMsg);
					ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.BULK_PARTY_ONBOARDING, null,
							CommonUtil.createJsonObjFromObj(operatorUserData), excp_reason, bert.getResp_code(), null,
							pym.getParty_instn_id(), null, null, batchIOMsg.getUser_id(), Constants.MAX_SEVERITY,
							Constants.OPERATIONS_CATEGORY, null, portalSession);
					party.set_status_flg(BaseBatchProcessHandler.PROCESS_SUCCESSFULLY);
					party.setResp_code(PortalException.SUCCESSFUL);
					party.setResp_msg(Constants.UPPER_CASE_SUCCESS_STRING);
					failureCount = failureCount + 1;
					log.debug("Post process - user creation failed, request id: " + bet.getBatch_id()
							+ " srl_num: " + party.getSrl_num() + "-- Failed");
				}
				
			}
		}
		if (totCount == failureCount) {
			log.info("Sending notification to seller about user creation failure");
			PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getMerchant_id());
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("party_name", pym.getName());
			CommonUtil.sendNotification(jsonObj,
					InvoiceConstants.NOTIF_USER_FAILURE + InvoiceConstants.SELLER_NOTIF_TAG, pym.getEmail(),
					pym.getMobile_no(), pym.getParty_instn_id(), portalSession);
		}
		return;
	}

	@Override
	public void validateRecordForProcess(PortalSession portalSession, BatchProcessRecordDTO ioMsg)
			throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void processRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}
  
}

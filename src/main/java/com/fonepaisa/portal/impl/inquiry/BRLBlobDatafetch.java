package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.BatchRequestLogUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.process.BankReferenceDetailsObj;
import com.fonepaisa.portal.dto.process.FarmerData;
import com.fonepaisa.portal.dto.process.MerchantData;
import com.fonepaisa.portal.dto.process.SubsidyCreditRecordDTO;
import com.fonepaisa.portal.dto.inquiry.AccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.BRLBlobDataFetchDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountTransfersDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class BRLBlobDatafetch extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(BRLBlobDatafetch.class.getName());
	@Override
	public String getType() {
		return InquireConstants.BRL_BLOB_DATA;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		BRLBlobDataFetchDTO request = (BRLBlobDataFetchDTO)ioMsg;
		if(!CommonUtil.isSet(request.getEvent_id())){
			throw new PortalException(PortalException.EVENT_ID_MANDATORY);
		}
		if(!CommonUtil.isSet(request.getSession_id())){
			throw new PortalException(PortalException.SESSION_ID_MANDATORY);
		}
		if(!CommonUtil.isSet(request.getBatch_id())){
			throw new PortalException(PortalException.BATCH_ID_MANDATORY);
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		BRLBlobDataFetchDTO request = (BRLBlobDataFetchDTO)ioMsg;
		JSONObject json = BatchRequestLogUtil.fetchBlobData(portalSession, request.getSession_id(),
				request.getBatch_id(), request.getEvent_id());
		log.debug("json fetched "+json);
		if(json!=null){
			log.debug("json fetched "+json);
			JSONObject subJson = null;
			if(json.containsKey(BatchConstants.STATUS_POST_PROCESS.toString())){
				subJson = CommonUtil.decompressJSONObject(json.get(BatchConstants.STATUS_POST_PROCESS.toString()));
			}else if(json.containsKey(BatchConstants.STATUS_POST_EDIT.toString())){
				subJson = CommonUtil.decompressJSONObject(json.get(BatchConstants.STATUS_POST_EDIT.toString()));
			}else if(json.containsKey(BatchConstants.STATUS_POST_VALIDATE.toString())){
				subJson = CommonUtil.decompressJSONObject(json.get(BatchConstants.STATUS_POST_VALIDATE.toString()));
			}else{
				throw new PortalException(PortalException.NO_RECORDS);
			}
			if(request.getEvent_id().equals(BatchConstants.FARMER_CREATION)){
				if(subJson.containsKey(BatchConstants.REQUESTS)){
					JSONArray jsonArr = (JSONArray) subJson.get(BatchConstants.REQUESTS);
					request.setRequests(CommonUtil.generateArrayListFromJsonArray(jsonArr, FarmerData.class, portalSession));
				}else{
					throw new PortalException(PortalException.NOT_SETUP);
				}
			}else if(request.getEvent_id().equals(BatchConstants.SUBSIDY_CREDITS) ||request.getEvent_id().equals(BatchConstants.SUBSIDY_LIMITS_RESET)){
				if(subJson.containsKey(BatchConstants.REQUESTS)){
					JSONArray jsonArr = (JSONArray) subJson.get(BatchConstants.REQUESTS);
					request.setRequests(CommonUtil.generateArrayListFromJsonArray(jsonArr, SubsidyCreditRecordDTO.class, portalSession));
				}else{
					throw new PortalException(PortalException.NOT_SETUP);
				}
			}
			else if(request.getEvent_id().equals(BatchConstants.MERCHANT_CREATION)){

				if(subJson.containsKey(BatchConstants.REQUESTS)){
					JSONArray jsonArr = (JSONArray) subJson.get(BatchConstants.REQUESTS);
					request.setRequests(CommonUtil.generateArrayListFromJsonArray(jsonArr, MerchantData.class, portalSession));
				}else{
					throw new PortalException(PortalException.NOT_SETUP);
				}
			
			}
			else if(request.getEvent_id().equals(BatchConstants.BANK_REFERENCE_UPDATE)){
				if(subJson.containsKey(BatchConstants.REQUESTS)){
					JSONArray jsonArr = (JSONArray) subJson.get(BatchConstants.REQUESTS);
					request.setRequests(CommonUtil.generateArrayListFromJsonArray(jsonArr, BankReferenceDetailsObj.class, portalSession));
				}else{
					throw new PortalException(PortalException.NOT_SETUP);
				}
			}else{
				log.debug("no event id setup");
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}else{
			throw new PortalException(PortalException.NOT_SETUP);
		}
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		BRLBlobDataFetchDTO request = (BRLBlobDataFetchDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(null);
		metaVo.setMessageClass(BRLBlobDataFetchDTO.class);
		metaVo.setResultSetField("transaction_list");
		return metaVo;
	}
}

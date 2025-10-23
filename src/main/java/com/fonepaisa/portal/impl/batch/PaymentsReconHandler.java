package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.cloudinary.json.JSONException;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.EPGErrorMessageUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.HttpRequestHandler;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TokenUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.db.core.EPGMT;
import com.fonepaisa.portal.db.core.EPT;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.CollectPayData;
import com.fonepaisa.portal.dto.process.MerchantCreationDTO;
import com.fonepaisa.portal.dto.process.MerchantData;
import com.fonepaisa.portal.dto.process.PaymentsReconDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class PaymentsReconHandler extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(PaymentsReconHandler.class);
	
	@Override
	public String getType() {
		return BatchConstants.PAYMENTS_RECON;
	}

	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		PaymentsReconDTO request=(PaymentsReconDTO)ioMsg;
		CommonUtil.validateMandatoryInput(request.getPg_id(), TypeConstants.PG_ID_LENGTH,PortalException.INVALID_PG_ID);
        
		/*Validate if PG exists in EPGM*/
		
		if(!(CommonUtil.isSet(request.getPg_id())||!(EPGErrorMessageUtil.validateEPGID(request.getPg_id(), portalSession)))){
			throw new PortalException(PortalException.EPG_ID_INVALID);	
        }
		//TODO  check FPOPER merchant because message is linked to table
		if(!PropertyImpl.isOperations(portalSession, request.getInstn_id())){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if (CommonUtil.isSet(request.getRequest_id())==false){
			if(CommonUtil.isSet(request.getSign())==false){
				Calendar cal = Calendar.getInstance();
				request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
			}
			
		}
		/*if((PGUtil.validateUploadAvailableForSelectedPG_ID(portalSession,Constants.BATCH,BatchConstants.PAYMENTS_RECON,request.getPg_id())));
		{
			throw new PortalException(PortalException.UPLOAD_NOT_AVAILABLE);	
		}*/
		
		if(request.getPg_id().equals(Constants.KOTAK)) {
			CommonUtil.validateDateFormat(request.getSettlement_date(), Constants.DATE_TIME_FORMAT, PortalException.INVALID_DATE_FORMAT);
		}
	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
			throws PortalException {
		PaymentsReconDTO reqMsg=(PaymentsReconDTO)ioMsg;
		ArrayList<EPT> requests = (ArrayList<EPT>) CommonUtil.generateArrayListFromJsonArray(requestsArray, EPT.class, portalSession);
		HashMap<String, Integer> hashmap = new HashMap<>();

		for(int i=0;i<requests.size();i++){
			String key =requests.get(i).getPg_txn_id()+Constants.HASHDELIMITER+requests.get(i).getEpg_payment_reference()+Constants.HASHDELIMITER+requests.get(i).getDr_cr_ind();
			if(CommonUtil.isSet(key)) {
				if(hashmap.containsKey(key)){
					requests.get(i).setResp_code(PortalException.DUPLICATE_REQUEST_ID);
					requests.get(hashmap.get(key)).setResp_code(PortalException.DUPLICATE_REQUEST_ID);
				}else{
					hashmap.put(key, i);
				}	
			}
		}
        log.info(requests.toString());
		reqMsg.setRequests(requests);
		return ;
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		EPT rec= (EPT) ioMsg;
		if(CommonUtil.isSet(rec.getResp_code())){
			throw new PortalException(rec.getResp_code());
		}
		log.debug("validate record add "+rec.toString());
	    PaymentsReconDTO request=(PaymentsReconDTO) portalSession.getMesgData();
	    log.debug("epg id "+ request.getPg_id());
		if(request.getPg_id().equals(Constants.KOTAK_REV)){
			rec.setEpg_id(Constants.KOTAK);
		}else {
		rec.setEpg_id(request.getPg_id());
		}
		PGUtil.setMandatoryFieldsIfNotPresent(rec,portalSession,request.getSettlement_date());
		
		CommonUtil.validateMandatoryInput(rec.getPg_txn_id(), TypeConstants.PG_TRAN_REF_LENGTH, PortalException.ATTEMPT_REF_INVALID);
		CommonUtil.validateMandatoryInput(rec.getEpg_payment_reference(),TypeConstants.EPG_REF_MAX_LENGTH, PortalException.EPG_REF_INVALID);
		CommonUtil.validateMandatoryInput(rec.getTransaction_date_str(),TypeConstants.DATE_WITH_TIME_LENGTH, PortalException.INVALID_DATE_FORMAT);
		CommonUtil.validateMandatoryInput(rec.getSettlement_date_str(),TypeConstants.DATE_WITH_TIME_LENGTH, PortalException.INVALID_DATE_FORMAT);
		CommonUtil.validateMandatoryInput(rec.getPayment_type(),TypeConstants.TRANSACTION_TYPE_MAX_LENGTH, PortalException.TRANSACTION_TYPE_IS_INVALID);
		if(rec.getFp_status()==null){
			throw new PortalException(PortalException.STATUS_MANDATORY);
		}
		if(rec.getDr_cr_ind()==null){
			throw new PortalException(PortalException.CR_DR_INVALID);
		}
		if(rec.getTransaction_amt()<=0){
			throw new PortalException(PortalException.AMOUNT_LESS_THAN_ZERO);
		}
		if(rec.getSettlement_amt()<=0){
			throw new PortalException(PortalException.SETLLEMENT_AMOUNT_LESS_THAN_ZERO);
		}
		if(!(PGUtil.checkIfRecordExist(rec,portalSession))){
			throw new PortalException(PortalException.ALREADY_EXIST_IN_TABLE);	
		}
		
		log.debug("validate record add done "+rec.toString());
		
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.info("post process request ");
		   PaymentsReconDTO payRecon = (PaymentsReconDTO) batchIOMsg;
		   if(payRecon.getPg_id().equals(Constants.FPUPI_PG)){
			   for(EPT rec : payRecon.getRequests()) {
				   if (!CommonUtil.hasError(rec)) {
					   String addlnInfo1 = rec.getAddnl_info1();
					   if (CommonUtil.isSet(addlnInfo1)) {
						   String[] addlnInfoArr = addlnInfo1.split("#");
						   if (addlnInfoArr.length >= 2) {
							   String vpaName = addlnInfoArr[2];
							   if (CommonUtil.isSet(vpaName)){
								   TokenUtil.upsertTokenForUPI(portalSession, payRecon, rec.getAddress(), vpaName);
							   }
						   }
					   }
				   }
			   }
			   
			   String genEPGUrl;
				try {
					genEPGUrl = PropertyImpl.fetchGenEPGURL(portalSession);
				} catch (PortalException e) {
					e.printStackTrace();
					return;
				}
				log.info("requesting data " + payRecon.toString());
				String requestMsg = com.fonepaisa.portal.common.CommonUtil
						.createJsonStrFromObj(payRecon);
				log.info("requesting string " + requestMsg);
				String response = HttpRequestHandler.sendHttpPOSTRequest(
						requestMsg, genEPGUrl+"/"+Constants.FPUPI_PG_BANK
						+"/"+Constants.FPUPI_PG_PAYMODE+Constants.GEN_EPG_BULK_RECON, null);
				log.info("response string " + response);
		   }
		
	}
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		EPT rec= (EPT) ioMsg;
		if(rec.getCreate_flag().equals("true"))
		{
			//create payment
			log.debug("create payment");
			aatmaUtil.replayPayment(portalSession,rec);
		}
		
	
		PaymentsReconDTO request=(PaymentsReconDTO) portalSession.getMesgData();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
		try{
			rec.setCreated_At(new java.sql.Date(System.currentTimeMillis()));
			rec.setCreated_By(CommonUtil.getCurrentUser(request));
			rec.setLast_Edited_At(new java.sql.Date(System.currentTimeMillis()));
			rec.setLast_Edited_By(CommonUtil.getCurrentUser(request));
			rec.setBatch_id(request.getRequest_id());
			if(CommonUtil.isSet(rec.getTransaction_date_str())){
				rec.setTransaction_date(new java.sql.Date(sdf.parse(rec.getTransaction_date_str()).getTime()));
			}
			if(CommonUtil.isSet(rec.getSettlement_date_str())){
				rec.setSettlement_date(new java.sql.Date(sdf.parse(rec.getSettlement_date_str()).getTime()));
			}
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, 
				rec, Constants.INSERT);
		}catch(Exception e ){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
		return;
	}


	@Override
	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);		
	}

	@Override
	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRequestForProcess(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		
	}

	@Override
	public void validateRequestForExecute(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}



	@Override
	public void preModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		
	}

	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		
	}

	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		
	}

	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
	}

	@Override
	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		
	}

	@Override
	public void validateRecordForProcess(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		
	}

	@Override
	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		
	}
	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		
		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(PaymentsReconDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(EPT.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		return batchProcessMetaVo;
	}

	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		return ((PaymentsReconDTO)batchIOMsg).getRequests();
	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		return ((PaymentsReconDTO)batchIOMsg).getPg_id();
	}

}

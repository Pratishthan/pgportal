package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.cloudinary.json.JSONException;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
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
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.AcctsPayableReconObj;
import com.fonepaisa.portal.dto.process.AcctsPayableReconReconDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class AcctsPayableReconHandler extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(AcctsPayableReconHandler.class);
	
	@Override
	public String getType() {
		return BatchConstants.ACCOUNTS_PAYABLE_RECON;
	}
	
	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.SYSTEM_ERROR);
		
	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
			throws PortalException {
		AcctsPayableReconReconDTO reqMsg=(AcctsPayableReconReconDTO)ioMsg;
		ArrayList<AcctsPayableReconObj> requests = (ArrayList<AcctsPayableReconObj>) CommonUtil.generateArrayListFromJsonArray(requestsArray, AcctsPayableReconObj.class, portalSession);
		reqMsg.setRequests(requests);
		return;
	}



	@Override
	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		AcctsPayableReconReconDTO request=(AcctsPayableReconReconDTO)ioMsg;
		CommonUtil.validateMandatoryInput(request.getPg_id(), TypeConstants.PG_ID_LENGTH,PortalException.INVALID_PG_ID);

		//TODO  check FPOPER merchant because message is linked to table
		if(!PropertyImpl.isOperations(portalSession, request.getInstn_id())){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if (CommonUtil.isSet(request.getRequest_id())==false){
			if(request.getSign() == null || request.getSign().trim().isEmpty()){
				Calendar cal = Calendar.getInstance();
				request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
			}
		}
	}
	@Override
	public void preModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
	}
	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		
	}


	@Override
	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		AcctsPayableReconObj rec= (AcctsPayableReconObj) ioMsg;
		log.debug("validate record add "+rec.toString());
		try{
			CommonUtil.validateMandatoryInput(rec.getUrn(), TypeConstants.URN_LENGTH, PortalException.INVALID_URN);
			CommonUtil.validateMandatoryInput(rec.getBank_ref(),TypeConstants.BANK_REF_MAX_LENGTH, PortalException.BANK_REF_INVALID);
			CommonUtil.validateMandatoryInput(rec.getBank_resp_num(),TypeConstants.BANK_REF_MAX_LENGTH, PortalException.BANK_REF_INVALID);
			CommonUtil.validateMandatoryInput(rec.getTransaction_date_str(),TypeConstants.DATE_WITH_TIME_LENGTH, PortalException.INVALID_DATE_FORMAT);
			if(rec.getStatus()==null){
				throw new PortalException(PortalException.STATUS_MANDATORY);
			}
			if(rec.getCr_dr()==null){
				throw new PortalException(PortalException.CR_DR_INVALID);
			}
			log.debug("validate record add done "+rec.toString());
		}catch(PortalException e ){
			throw e;
		}
		return;	
	}
	

	@SuppressWarnings("unchecked")
	@Override
	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		AcctsPayableReconObj rec= (AcctsPayableReconObj) ioMsg;
		AcctsPayableReconReconDTO request=(AcctsPayableReconReconDTO) portalSession.getMesgData();
		Boolean bpihInsertReq = false;
		String bpiRecTobeInserted = "";
		try{
			if(request.getPg_id().equals(Constants.YBL_FT) || request.getPg_id().equals(Constants.DUMMY_FT)){
				if(rec.getStatus().equals(Constants.FAILED)){
					Boolean failureRecordFound = false; 
					log.debug("record is failed so checking if we have a coresponding reversal");
					for(int i=0;i<request.getRequests().size();i++){
						if(request.getRequests().get(i).getUrn().equals(rec.getUrn()) && !request.getRequests().get(i).getOrder().equals(rec.getOrder())){
							log.debug("urns match but order doesnt match so comparing the amount");
							Double diff = Math.abs(request.getRequests().get(i).getTransaction_amt()) - Math.abs(rec.getTransaction_amt());
							log.debug("urns match but order doesnt match so comparing the amount and 	diff is "+diff);
							if(diff.compareTo(0.0)==0){
								failureRecordFound =true;
								break;
							}
						}
					}
					log.debug("checking for  coresponding reversal status "+failureRecordFound);
					if(!failureRecordFound){
						log.debug("failure record corresponding entry not found");
						rec.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
						if(rec.getTransaction_amt().doubleValue()>0.0){
							rec.setResp_msg("The following record "+rec.getUrn()+" is failed but there is no corresponding reversal entry");
						}else{
							rec.setResp_msg("The following record "+rec.getUrn()+" is failed and no original entry in the list");
						}
						ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.ACCOUNTS_PAYABLE_RECON,
								null, CommonUtil.createJsonObjFromObj(rec),rec.getResp_msg(), null,
								null, rec.getUrn(), rec.getBank_ref(), rec.getTransaction_amt(),
								CommonUtil.getCurrentUser(request), Constants.MIN_SEVERITY, 
								Constants.OPERATIONS_CATEGORY, null, portalSession);
						throw new PortalException(PortalException.CORRESPONDING_FAILURE_RECORD_NA);
					}
				}
			}
			BPI bpi = PayoutUtil.fetchBPIRec(rec.getUrn(), portalSession); 
			if(bpi.getRecon_done_flag()== null || !bpi.getRecon_done_flag().equals(Constants.RECON_DONE)){
				if(bpi.getPayment_amt().compareTo(Math.abs(rec.getTransaction_amt()))!=0){
					ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.ACCOUNTS_PAYABLE_RECON,
							null, CommonUtil.createJsonObjFromObj(rec),"amount sent and returned dont match", null,
							null, rec.getUrn(), rec.getBank_ref(), rec.getTransaction_amt(),
							CommonUtil.getCurrentUser(request), Constants.MIN_SEVERITY, 
							Constants.OPERATIONS_CATEGORY, null, portalSession);
					throw new PortalException(PortalException.AMOUNT_MISMATCH);
				}else if(!bpi.getBen_bank_account_num().equals(rec.getAcc_no()) || !bpi.getIfsc_code().equals(rec.getAcc_ifsc())) {
					ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.ACCOUNTS_PAYABLE_RECON,
							null, CommonUtil.createJsonObjFromObj(rec),"Account details sent and returned dont match ", null,
							null, rec.getUrn(), rec.getBank_ref(), rec.getTransaction_amt(),
							CommonUtil.getCurrentUser(request), Constants.MAX_SEVERITY, 
							Constants.DEVELOPER_CATEGORY, null, portalSession);
					throw new PortalException(PortalException.ACCOUNTS_MISMATCH);
				} else if(!bpi.getStatus_flg().toString().equals(rec.getStatus().toString())){
				   if(bpi.getStatus_flg().toString().equals(Constants.BPI_REVERSED_STATUS) 
						   && rec.getStatus().toString().equals(Constants.BPI_FAILED_STATUS)) {
							   log.debug("We had reversed entry now we have is failed so its same "+ rec.getStatus());
					   if(!CommonUtil.isSet(bpi.getBank_resp_msg()) && CommonUtil.isSet(rec.getFailure_reason())){
							bpi.setBank_resp_msg(rec.getFailure_reason());
						}
						if(!CommonUtil.isSet(bpi.getBank_reference()) && CommonUtil.isSet(rec.getBank_ref())){
							bpi.setBank_reference(rec.getBank_ref());
						}	   
				    } else if(Constants.BPI_PENDING_STATUSES.contains(bpi.getStatus_flg().toString())){
				    	log.debug("We had pending entry now we have "+ rec.getStatus());
						//TODO check status flags
						if(rec.getStatus().toString().equals(Constants.BPI_FAILED_STATUS)){
							bpihInsertReq = true;
							bpiRecTobeInserted = CommonUtil.createJsonStrFromObj(bpi);
						}
						bpi.setStatus_flg(rec.getStatus().charAt(0));
						if(!CommonUtil.isSet(bpi.getBank_resp_msg()) && CommonUtil.isSet(rec.getFailure_reason())){
							bpi.setBank_resp_msg(rec.getFailure_reason());
						}
						if(!CommonUtil.isSet(bpi.getBank_reference()) && CommonUtil.isSet(rec.getBank_ref())){
							bpi.setBank_reference(rec.getBank_ref());
						}
					}else{
						rec.setResp_code(PortalException.getCode(PortalException.UNEXPECTED_STATUS_CHANGED));
						rec.setResp_msg("Status has been changed from "+bpi.getStatus_flg()+" to"+rec.getStatus()+" so not updating");
						ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.ACCOUNTS_PAYABLE_RECON,
								null, CommonUtil.createJsonObjFromObj(rec),rec.getResp_msg(), null,
								null, rec.getUrn(), rec.getBank_ref(), rec.getTransaction_amt(),
								CommonUtil.getCurrentUser(request), Constants.MAX_SEVERITY, 
								Constants.OPERATIONS_CATEGORY, null, portalSession);
						throw new PortalException(PortalException.UNEXPECTED_STATUS_CHANGED);
					}
				}
				JSONObject json = new JSONObject();
				json.put(Constants.BATCH_ID, request.getRequest_id());
				json.put(Constants.ADDNL_INFO, rec.getAddnl_info1());
				json.put(Constants.BANK_REMARKS, rec.getBank_remarks());
				bpi.setRecon_details(json.toJSONString());
				bpi.setRecon_done_flag(Constants.RECON_DONE);
				bpi.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
				bpi.setLast_edited_by(CommonUtil.getCurrentUser(request));
				DBUtil.insertOrUpdateRecord(portalSession, 
						FrameWorkConstants.CORE_SESSION_FACTORY, bpi, Constants.INSERT);
				if(bpihInsertReq) {
					try {
						CommonUtil.insertBPIHeaderRevRecord(portalSession, request, new BigDecimal(bpi.getPayment_amt()), 1,bpiRecTobeInserted, 
							bpi.getBank_acct_id(), (String)portalSession.getObject(UploadConstants.FILE_NAME), bpi.getEvent_id());
					}catch(Exception e) {
						log.error(LoggerUtil.getStackTrace(e, portalSession));
						ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.BANK_ACCOUNT_DEBIT_CONFIRM,
								null,CommonUtil.createJsonObjFromObj(bpi),"Failed to create bpih record", null,
								null, bpi.getUrn(), bpi.getBank_reference(), 
								bpi.getTran_amt(), CommonUtil.getCurrentUser(request), Constants.MAX_SEVERITY, 
								Constants.OPERATIONS_CATEGORY, null, portalSession);
					}
				}
				return;
			}else{
				throw new PortalException(PortalException.ALREADY_PROCESSED);
			}
		}catch(PortalException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw e;
		}catch(Exception e ){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.info("post process request ");
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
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
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		
	}

	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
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
		batchProcessMetaVo.setMessageClass(AcctsPayableReconReconDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(AcctsPayableReconObj.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		batchProcessMetaVo.setSequential(true);
		return batchProcessMetaVo;
	}
	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		return ((AcctsPayableReconReconDTO)batchIOMsg).getRequests();
	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		return ((AcctsPayableReconReconDTO)batchIOMsg).getPg_id();
	}
}

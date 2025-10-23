package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.BatchProcessPaymentsVO;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.BulkCollectPayDTO;
import com.fonepaisa.portal.dto.process.CollectPayData;
import com.fonepaisa.portal.dto.process.PrtKeyData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.handler.BaseBatchProcessHandler;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class BulkCollectPayImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(BulkCollectPayImpl.class);

	private void batchProcessRequest(PortalSession portalSession,BulkCollectPayDTO request, String startSrlNum, String endSrlNum , String callbackAction) throws PortalException {

		BatchProcessPaymentsVO  batchProcessPaymentsVO= new BatchProcessPaymentsVO();
		batchProcessPaymentsVO.setBatch_id(request.getRequest_id());
		batchProcessPaymentsVO.setInstn_id(request.getInstn_id());
		batchProcessPaymentsVO.setAction(AATMAConstants.COLLECT_PAYMENT);
		batchProcessPaymentsVO.setRetry('N');
		batchProcessPaymentsVO.setMTI('O');
		batchProcessPaymentsVO.setStart_srl_num(startSrlNum);
		batchProcessPaymentsVO.setEnd_srl_num(endSrlNum);
		batchProcessPaymentsVO.setCallback_action(callbackAction);
		batchProcessPaymentsVO.setSession_id((String) portalSession.getAttributes().get(PortalSession.LOG_SESSION));
		aatmaUtil.batchProcessPayments(portalSession, batchProcessPaymentsVO);
		return;
	}
	@Override
	public String getType() {
		return BatchConstants.BULK_COLLECT_PAY;
	}
	@Override
	public String getHash(PortalSession portalSession, BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		BulkCollectPayDTO request=(BulkCollectPayDTO)ioMsg;
		log.info("Validate Request for Add");
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			CommonUtil.validateNonMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);
			if(CommonUtil.isSet(request.getId())==false){
				request.setId(request.getInstn_id());
			}
			if(!request.getId().equals(request.getInstn_id())){
				if(!MerchantUtil.merchantBelongsToAggregator(portalSession,request.getId(),request.getInstn_id())) {
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
			}

		}else{
			CommonUtil.validateMandatoryInput(request.getSign(), TypeConstants.MESSAGE_HASH_LENGTH, PortalException.MESSAGE_HASH_INVALID);
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		}

		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
		if (CommonUtil.isSet(request.getRequest_id())==false){
			Calendar cal = Calendar.getInstance();
			request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
		}

		CommonUtil.validateMandatoryInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		log.info("Validate Request for Add completed");
		return;


	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
					throws PortalException {
		log.debug("fetch result set");
		BulkCollectPayDTO reqMsg=(BulkCollectPayDTO)ioMsg;
		log.debug("fetch result set add request");
		ArrayList<CollectPayData> requests = (ArrayList<CollectPayData>) CommonUtil.generateArrayListFromJsonArray(requestsArray, CollectPayData.class, portalSession);
		HashMap<String, Integer> hashmap = new HashMap<>();

		for(int i=0;i<requests.size();i++){
			if(CommonUtil.isSet(requests.get(i).getInvoice_id())) {
				if(hashmap.containsKey(requests.get(i).getInvoice_id())){
					CollectPayData rec = requests.get(i);
					rec.setResp_code(PortalException.DUPLICATE_INVOICE_ID);
					requests.set(i,rec);
					Integer mainIndex = hashmap.get(requests.get(i).getInvoice_id());
					CollectPayData recMainObj = requests.get(mainIndex);
					recMainObj.setResp_code(PortalException.DUPLICATE_INVOICE_ID);
					requests.set(mainIndex,recMainObj);
				}else{
					hashmap.put(requests.get(i).getInvoice_id(), i);
				}	
			}

			requests.get(i).setSrl_num(CommonUtil.getPaymentRequestSrlNum(i));
		}
		reqMsg.setRequests(requests);
		return;
	}


	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg){
		BulkCollectPayDTO reqMsg=(BulkCollectPayDTO)ioMsg;
		return reqMsg.getRequests();
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		CollectPayData rec= (CollectPayData) ioMsg;
		BulkCollectPayDTO request=(BulkCollectPayDTO) portalSession.getMesgData();
		if(CommonUtil.isSet(rec.getResp_code())){
			throw new PortalException(rec.getResp_code());
		}

		if(CommonUtil.isSet(rec.getPayer_name())) {
			if(rec.getPayer_name().length()>=TypeConstants.PAYER_NAME_LENGTH){
				String payerName = rec.getPayer_name().substring(0, TypeConstants.PAYER_NAME_LENGTH-1);
				rec.setPayer_name(payerName);
				log.debug("updated name "+rec.getPayer_name());
			}
		}
		CommonUtil.validateNonMandatoryInput(rec.getPayer_name(), TypeConstants.PAYER_NAME_LENGTH, PortalException.NAME_INVALID);

		CommonUtil.validateNonMandatoryInput(rec.getPayer_mobile(), TypeConstants.MOBILE_NO_LENGTH, PortalException.INVALID_MOBILE_NUMBER);
		if(CommonUtil.isSet(rec.getPayer_mobile())) {
			if(rec.getPayer_mobile().length()!=TypeConstants.MOBILE_NO_LENGTH) {
				throw new PortalException(PortalException.INVALID_MOBILE_NUMBER);
			}
			if(CommonUtil.regexValidation(rec.getPayer_mobile(), Constants.INVALID_NUMBER_REGEX)) {
				throw new PortalException(PortalException.INVALID_MOBILE_NUMBER);
			}
		}
		CommonUtil.validateNonMandatoryInput(rec.getEmail_id(), TypeConstants.EMAIL_LENGTH, PortalException.INVALID_EMAIL_ID);
		if(CommonUtil.isSet(rec.getEmail_id())) {
			if(!CommonUtil.regexValidation(rec.getEmail_id(), Constants.EMAIL_REGEX)) {
				throw new PortalException(PortalException.INVALID_EMAIL_ID);	
			}
		}
		if(rec.getAmount().doubleValue()<=0.0) {
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		CommonUtil.validateNonMandatoryInput(rec.getRemarks(), TypeConstants.NOTE_LENGTH, PortalException.INVALID_NOTE);
		CommonUtil.validateNonMandatoryInput(rec.getAgent_mobile(), TypeConstants.MOBILE_NO_LENGTH, PortalException.INVALID_AGENT_MOBILE_NUMBER);
		if(CommonUtil.isSet(rec.getAgent_mobile())) {
			if(rec.getAgent_mobile().length()!=TypeConstants.MOBILE_NO_LENGTH) {
				throw new PortalException(PortalException.INVALID_AGENT_MOBILE_NUMBER);
			}
			if(CommonUtil.regexValidation(rec.getAgent_mobile(), Constants.INVALID_NUMBER_REGEX)) {
				throw new PortalException(PortalException.INVALID_AGENT_MOBILE_NUMBER);
			}
		}
		CommonUtil.validateNonMandatoryInput(rec.getConsumer_reference(), TypeConstants.CONSUMER_REF_LENGTH, PortalException.INVALID_CONSUMER_REF);
		Date exp_date = CommonUtil.validateNonMandatoryDateFormat(rec.getExpiry_date(), Constants.DATE_TIME_FORMAT, PortalException.EXPIRY_DATE_INVALID);
		if(exp_date!=null) {
			Date curDate = new Date();
			if(curDate.compareTo(exp_date)>0) {
				throw new PortalException(PortalException.EXPIRY_DATE_INVALID);
			}
		}
		CommonUtil.validateNonMandatoryInput(rec.getInvoice_id(), TypeConstants.INVOICE_ID_LEN, PortalException.INVOICE_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(rec.getAddnl_dtl1(), TypeConstants.ADDNL_DATA_LENGTH_BULK_COLLECT, PortalException.INVALID_ADDNL_DETAIL_1);
		CommonUtil.validateNonMandatoryInput(rec.getAddnl_dtl2(), TypeConstants.ADDNL_DATA_LENGTH_BULK_COLLECT, PortalException.INVALID_ADDNL_DETAIL_2);
		CommonUtil.validateNonMandatoryInput(rec.getAddnl_dtl3(), TypeConstants.ADDNL_DATA_LENGTH_BULK_COLLECT, PortalException.INVALID_ADDNL_DETAIL_3);
		if(CommonUtil.isSet(rec.getInvoice_id())) {
			if (PaymentRequestUtil.doesBatchPaymentRequestExist(portalSession,AATMAConstants.COLLECT_PAYMENT,request.getMerchant_id(),null,rec.getInvoice_id())){
				throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
			}
		}else {
			rec.setInvoice_id(CommonUtil.generateId(25));
		}
		log.debug("validate record add done "+rec.toString());
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.info("pre add request");
		BulkCollectPayDTO request=(BulkCollectPayDTO) batchIOMsg;
		request.setNotify_flg(PropertyImpl.fetchNotifyForCollect(portalSession, request.getMerchant_id()));
		log.info("Notify for merchant "+ request.getMerchant_id()+ "is" + request.getNotify_flg());
		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		BulkCollectPayDTO request=(BulkCollectPayDTO) batchIOMsg;
		ArrayList<CollectPayData> resultSet = request.getRequests();
		int numOfRecords=request.getRequests().size();
		int numberOfParallelProcessing=PropertyImpl.fetchNumberOfParallelPaymentRequests(portalSession);
		int numberOfRecordsPerSet=numOfRecords/numberOfParallelProcessing;
		if (numOfRecords <= numberOfParallelProcessing){
			batchProcessRequest(portalSession,request,"","",BatchConstants.CALLBACK_ACTION_POST_PROCESS);
			return;
		}
		String startSrlNum="";
		String endSrlNum="";
		for (int i =0;;){
			startSrlNum=resultSet.get(i).getSrl_num();
			i=i+ numberOfRecordsPerSet-1;
			if (i < (numOfRecords-1)){
				endSrlNum=resultSet.get(i).getSrl_num();
				batchProcessRequest(portalSession,request,startSrlNum,endSrlNum,"");
				i++;
			}
			else {
				break;
			}

		}
		endSrlNum=resultSet.get(resultSet.size()-1).getSrl_num();
		batchProcessRequest(portalSession,request,startSrlNum,endSrlNum,BatchConstants.CALLBACK_ACTION_POST_PROCESS);
		return;
	}
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		CollectPayData rec= (CollectPayData) ioMsg;
		BulkCollectPayDTO request=(BulkCollectPayDTO) portalSession.getMesgData();		
		//aatmaUtil.collectPayment(portalSession, rec, request);
		PaymentRequestUtil.createCollectPaymentRequest(portalSession, request, rec);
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

	}

	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

	}

	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		BulkCollectPayDTO request=(BulkCollectPayDTO)batchIOMsg;
		PropertyUtil prop = new PropertyUtil();
		String pg_short_url = prop.getPortalProperty(Constants.PG_SHORT_URL);
		HashMap<String, PrtKeyData> prtHashData = PaymentRequestUtil.fetchPRTKeyData(portalSession, request.getInstn_id(),
				request.getRequest_id(), AATMAConstants.COLLECT_PAYMENT);
		for (CollectPayData rec : request.getRequests()){
			log.debug("Rec "+request.getRequest_id()+" - "+ rec.getSrl_num());
			log.debug("Post process Code Msg "+rec.getResp_code()+" - "+ rec.getResp_msg()+" - "+rec.get_status_flg());
			if (CommonUtil.hasError(rec)==false){
				PrtKeyData prt = prtHashData.get(rec.getSrl_num());
				if (prt == null){
					rec.set_status_flg(BaseBatchProcessHandler.PROCESS_FAILED);
					rec.setResp_code(PortalException.getDescription(PortalException.PROCESS_FAILED));
					log.debug("Post process - no prt "+request.getRequest_id()+" - "+ rec.getSrl_num()+"-- Failed");
					continue;
				}
				if (prt.getStatus()==Constants.SUCCESS_STATE){
					rec.set_status_flg(BaseBatchProcessHandler.PROCESS_SUCCESSFULLY);
					rec.setResp_code(PortalException.SUCCESSFUL);

					if(CommonUtil.isSet(prt.getPayment_reference())){
						rec.setPayment_reference(prt.getPayment_reference());
					}
					if(CommonUtil.isSet(prt.getPayment_short_code())) {
						rec.setPayment_url(pg_short_url+prt.getPayment_short_code());
					}
					log.debug("Post process "+request.getRequest_id()+" - "+ rec.getSrl_num()+"-- Successful");
				}
				else {
					rec.set_status_flg(BaseBatchProcessHandler.PROCESS_FAILED);
					rec.setResp_code(prt.getResponse_code());
					log.debug("Post process - failed "+request.getRequest_id()+" - "+ rec.getSrl_num()+"-- Failed");

				}
				rec.setResp_msg(prt.getResponse_msg());
			}
		}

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
		batchProcessMetaVo.setMessageClass(BulkCollectPayDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(CollectPayData.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_PROCESS);
		return batchProcessMetaVo;
	}
	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((BulkCollectPayDTO)batchIOMsg).getMerchant_id();
	}



}

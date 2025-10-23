package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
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
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.POSUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.db.core.EPGMT;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.common.CDMT_POS;
import com.fonepaisa.portal.dto.process.ReplayPosPaymentDTO;
import com.fonepaisa.portal.dto.process.ReplayPosPaymentRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class ReplayPosPayment extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(ReplayPosPayment.class);

	private boolean hashDuplicates(ArrayList<ReplayPosPaymentRecordDTO> recordList){
		log.info("CASHOUT: Has Duplicate");
		List<String> requestIds = new ArrayList<String>();
		int i=0;
		for (ReplayPosPaymentRecordDTO request : recordList) {
			if(CommonUtil.isSet(request.getReference())){
				if (requestIds.contains(request.getReference())) {
					log.info("DUPLICATE REQUEST ===>"+request.getReference());
					return true;
				}
				requestIds.add(request.getReference());
			}
			i++;
			request.setSrl_num(String.format("%3s", (new Integer(i)).toString()).replace(' ', '0'));
		}

		return false;
	}
	@Override
	public String getType() {
		return BatchConstants.POS_PAYMENTS;
	}

	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		ReplayPosPaymentDTO request=(ReplayPosPaymentDTO)ioMsg;

		CommonUtil.validateMandatoryInput(request.getPg_id(), TypeConstants.PG_ID_LENGTH,PortalException.INVALID_PG_ID);
		/*Validate if PG exists in EPGM*/
		EPGMT rec=PGUtil.fetchPGInfo(portalSession,request.getPg_id());
		if(rec == null){
			throw new PortalException(PortalException.INVALID_PG_ID);
		}

		if (CommonUtil.isSet(request.getRequest_id())==false){
			if(request.getSign() == null || request.getSign().trim().isEmpty()){
				Calendar cal = Calendar.getInstance();
				request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
			}
		}

	}

	@SuppressWarnings("unchecked")
	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
					throws PortalException {

		ReplayPosPaymentDTO reqMsg=(ReplayPosPaymentDTO)ioMsg;
		ArrayList<ReplayPosPaymentRecordDTO> requests = (ArrayList<ReplayPosPaymentRecordDTO>) CommonUtil.generateArrayListFromJsonArray(requestsArray, ReplayPosPaymentRecordDTO.class, portalSession);
		reqMsg.setRequests(requests);


		return;
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		ReplayPosPaymentRecordDTO rec= (ReplayPosPaymentRecordDTO) ioMsg;
		ReplayPosPaymentDTO request=(ReplayPosPaymentDTO) portalSession.getMesgData();

		CommonUtil.validateMandatoryInput(rec.getTerminal_id(), TypeConstants.TERMINAL_ID_LENGTH, PortalException.INVALID_TERMINAL_ID);
		CommonUtil.validateMandatoryInput(rec.getTran_date(),TypeConstants.DATE_WITH_TIME_LENGTH, PortalException.INVALID_DATE_FORMAT);
		CommonUtil.validateMandatoryInput(rec.getReference(),TypeConstants.REFNUM_LENGTH, PortalException.INVALID_REFERENCE);
		CommonUtil.validateMandatoryInput(rec.getCard_no(),TypeConstants.CARDNO_LENGTH, PortalException.INVALID_CARDNO);
		if(CommonUtil.maskedCardFormat(rec.getCard_no())==false){
			throw new PortalException(PortalException.INVALID_CARDNO);
		}
		if (rec.getPayee_addnl_info().length() >= TypeConstants.ADDNL_INFO_LENGTH ){
			rec.setPayee_addnl_info(rec.getPayee_addnl_info().substring(0,TypeConstants.ADDNL_INFO_LENGTH-1));	
		}
		int maxlen=TypeConstants.ADDNL_INFO_LENGTH-(1+TypeConstants.CARDNO_LENGTH+1+2+1+6+2+1);
		if ( rec.getPayer_addnl_info().length() >= maxlen ){
			rec.setPayer_addnl_info(rec.getPayer_addnl_info().substring(0,maxlen));

		}
		if (rec.getPayment_addnl_info().length() >= TypeConstants.ADDNL_INFO_LENGTH ){
			rec.setPayment_addnl_info(rec.getPayment_addnl_info().substring(0,TypeConstants.ADDNL_INFO_LENGTH-1));
		}
		if (rec.getAmt().compareTo(CommonUtil.initAmount())<=0){
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		ArrayList <CDMT_POS> deviceList=POSUtil.inquirePosDevice(portalSession,"","","","",rec.getTerminal_id(),"","","","");
		if (deviceList.size()==0 || deviceList.size() > 1 ){
			throw new PortalException(PortalException.INVALID_TERMINAL_ID);
		}
		if (PaymentRequestUtil.doesRequestExist(portalSession,request.getPg_id(),rec.getReference(),AATMAConstants.POS_PAYMENT)){
			throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
		}
		rec.setMerchant_id(deviceList.get(0).getDevice_mgmt_table().getDev_owner_instn_id());
		rec.setStore_id(deviceList.get(0).getDevice_mgmt_table().getStore_id());
		rec.setPos_id(deviceList.get(0).getDevice_mgmt_table().getDev_id());

		String cardInfo;
		if (rec.getCard_type().equalsIgnoreCase("D")){
			cardInfo="DC";
		}
		else if (rec.getCard_type().equalsIgnoreCase("S")){
			cardInfo="CS";
		}
		else {
			cardInfo="CC";
		}
		if (CommonUtil.isSet(rec.getBrand())){
			cardInfo=cardInfo.concat("-"+rec.getBrand());
		}
		if (CommonUtil.isSet(rec.getNetwork())){
			cardInfo=cardInfo.concat("-"+rec.getNetwork());
		}
		rec.setCard_info(cardInfo);
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
	
		ReplayPosPaymentDTO reqMsg=(ReplayPosPaymentDTO)batchIOMsg;
		
		for (int i =0; i < reqMsg.getRequests().size();i++){
			ReplayPosPaymentRecordDTO rec= reqMsg.getRequests().get(i);
			rec.setSrl_num(CommonUtil.getPaymentRequestSrlNum(i));
		}	

		if (hashDuplicates(reqMsg.getRequests())==true){
			throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
		}
		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		ReplayPosPaymentDTO request=(ReplayPosPaymentDTO) batchIOMsg;
		BatchProcessPaymentsVO  batchProcessPaymentsVO= new BatchProcessPaymentsVO();
		batchProcessPaymentsVO.setBatch_id(request.getRequest_id());
		batchProcessPaymentsVO.setInstn_id(request.getPg_id());
		batchProcessPaymentsVO.setAction(AATMAConstants.POS_PAYMENT);
		batchProcessPaymentsVO.setRetry('N');
		batchProcessPaymentsVO.setMTI('O');
		aatmaUtil.batchProcessPayments(portalSession, batchProcessPaymentsVO);
		return;

	}
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		ReplayPosPaymentRecordDTO rec= (ReplayPosPaymentRecordDTO) ioMsg;
		ReplayPosPaymentDTO request=(ReplayPosPaymentDTO) portalSession.getMesgData();
		PaymentRequestUtil.createReplayPosPaymentRequest(portalSession, request, rec);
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
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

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
		batchProcessMetaVo.setMessageClass(ReplayPosPaymentDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(ReplayPosPaymentRecordDTO.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		return batchProcessMetaVo;
	}
	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {

		return ((ReplayPosPaymentDTO)batchIOMsg).getRequests();
	}
	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((ReplayPosPaymentDTO)batchIOMsg).getPg_id();
	}

}

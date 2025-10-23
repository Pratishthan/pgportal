package com.fonepaisa.portal.impl.batch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.invoice.InvoiceTableUtil;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.BulkInvoiceDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class BulkInvoiceImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(BulkInvoiceImpl.class);

	@Override
	public String getType() {
		return BatchConstants.BULK_INVOICE;
	}
	@Override
	public String getHash(PortalSession portalSession, BatchProcessDTO BatchProcessDTO) throws PortalException {
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		BulkInvoiceDTO request=(BulkInvoiceDTO)ioMsg;
		if (CommonUtil.isSet(request.getRequest_id())==false){
			Calendar cal = Calendar.getInstance();
			request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
		}
		CommonUtil.commonValidation(portalSession, request);
	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
					throws PortalException {
		log.debug("fetch result set");
		BulkInvoiceDTO reqMsg=(BulkInvoiceDTO)ioMsg;
		log.debug("fetch result set add request");
		@SuppressWarnings("unchecked")
		ArrayList<InvoiceVO> requests = (ArrayList<InvoiceVO>) CommonUtil.generateArrayListFromJsonArray(requestsArray, InvoiceVO.class, portalSession);
		HashMap<String, Integer> hashmap = new HashMap<>();
		for(int i=0;i<requests.size();i++){
			if(CommonUtil.isSet(requests.get(i).getInv_id())) {
				if(hashmap.containsKey(requests.get(i).getInv_id())){
					requests.get(i).setResp_code(PortalException.DUPLICATE_INVOICE_ID);
					requests.get(hashmap.get(requests.get(i).getInv_id())).setResp_code(PortalException.DUPLICATE_INVOICE_ID);
				}else{
					hashmap.put(requests.get(i).getInv_id(), i);
				}	
			}
		}
		reqMsg.setRequests(requests);
		return;
	}


	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg){
		BulkInvoiceDTO reqMsg=(BulkInvoiceDTO)ioMsg;
		return reqMsg.getRequests();
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		InvoiceVO rec= (InvoiceVO) ioMsg;
		log.debug("validating "+CommonUtil.createJsonStrFromObj(rec));
		if(CommonUtil.isSet(rec.getResp_code())){
			throw new PortalException(rec.getResp_code());
		}
		BulkInvoiceDTO request=(BulkInvoiceDTO) portalSession.getMesgData();
		//TODO this is to handle framework handling. Framework needs to be fixed 
		if(CommonUtil.isSet(rec.getDue_date())) {
			rec.setDue_date(rec.getDue_date().split(" ")[0]);
		}
		if(CommonUtil.isSet(rec.getInv_date())) {
			rec.setInv_date(rec.getInv_date().split(" ")[0]);
		}
		log.debug("modfied  "+CommonUtil.createJsonStrFromObj(rec));
		CommonUtil.validateMandatoryInput(rec.getInv_id(), TypeConstants.INVOICE_ID_LEN, PortalException.INVOICE_ID_INVALID);
		InvoiceTableUtil.validateInvCreateData(rec,request,portalSession);
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.debug("pre add request");
		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.debug("post add request");
		return;
	}
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		InvoiceVO rec= (InvoiceVO) ioMsg;
		log.debug("adding "+CommonUtil.createJsonStrFromObj(rec));
		BulkInvoiceDTO request=(BulkInvoiceDTO) portalSession.getMesgData();
		InvoiceTableUtil.createInvData(rec,portalSession,request);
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
		batchProcessMetaVo.setMessageClass(BulkInvoiceDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		batchProcessMetaVo.setResultSetClass(InvoiceVO.class);
		return batchProcessMetaVo;
	}
	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((BulkInvoiceDTO)batchIOMsg).getInstn_id();
	}



}

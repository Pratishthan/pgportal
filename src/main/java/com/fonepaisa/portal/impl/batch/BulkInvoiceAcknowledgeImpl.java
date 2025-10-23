package com.fonepaisa.portal.impl.batch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceTableUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.InvoiceTable;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.batch.invoice.BulkInvoiceAcknowledgeDTO;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceAcknowledgeVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class BulkInvoiceAcknowledgeImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface {
	
	private static Logger log = Logger.getLogger(BulkInvoiceAcknowledgeImpl.class);
	
	
	@Override
	public String getType() {
		return BatchConstants.INV_ACKNOWLEDGE_BATCH;
	}
	@Override
	public String getHash(PortalSession portalSession, BatchProcessDTO BatchProcessDTO) throws PortalException {
		return null;
	}

	@Override
	public void validateRequestForProcess(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		BulkInvoiceAcknowledgeDTO request = (BulkInvoiceAcknowledgeDTO) ioMsg;
		if (CommonUtil.isSet(request.getRequest_id()) == false) {
			Calendar cal = Calendar.getInstance();
			request.setRequest_id(cal.get(Calendar.YEAR) + cal.get(Calendar.MONTH) + cal.get(Calendar.DATE)
					+ cal.get(Calendar.HOUR) + CommonUtil.generateRandomString(4));
		}
		log.info("batch_id " + request.getRequest_id());
		if (request.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)) {
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		CommonUtil.commonValidation(portalSession, request);
	}
	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO ioMsg, JSONArray requestsArray) throws PortalException {
	}

	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		BulkInvoiceAcknowledgeDTO req = (BulkInvoiceAcknowledgeDTO) ioMsg;
		ArrayList<InvoiceAcknowledgeVO> invAckDataList = new ArrayList<InvoiceAcknowledgeVO>();
		HashMap<String, Integer> hashmap = new HashMap<>();
		for (int i = 0; i < req.getRequests().size(); i++) {
			InvoiceAcknowledgeVO rec = req.getRequests().get(i);
			log.debug("processing req for duplicate data " + CommonUtil.createJsonStrFromObj(rec));
			if (CommonUtil.isSet(rec.getInv_id())) {
				if (hashmap.containsKey(rec.getInv_id())) {
					rec.setResp_code(PortalException.DUPLICATE_INVOICE_ID);
					req.getRequests().get(hashmap.get(rec.getInv_id()))
							.setResp_code(PortalException.DUPLICATE_INVOICE_ID);
				} else {
					hashmap.put(rec.getInv_id(), i);
				}
			}
			invAckDataList.add(rec);
		}
		req.setRequests(invAckDataList);
		return req.getRequests();
	}	
	
	@Override
	public void validateRecordForProcess(PortalSession portalSession, BatchProcessRecordDTO ioMsg)
			throws PortalException {
		InvoiceAcknowledgeVO rec = (InvoiceAcknowledgeVO) ioMsg;
		log.debug("validating " + CommonUtil.createJsonStrFromObj(rec));
		if (CommonUtil.isSet(rec.getResp_code())) {
			throw new PortalException(rec.getResp_code());
		}
		BulkInvoiceAcknowledgeDTO request = (BulkInvoiceAcknowledgeDTO) portalSession.getMesgData();
		CommonUtil.validateMandatoryInput(rec.getInv_id(), TypeConstants.INVOICE_ID_LEN,
				PortalException.INVOICE_ID_INVALID);
		PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getInstn_id());
		log.debug("party master data: " + CommonUtil.createJsonStrFromObj(pym));
		if (!pym.getReln_code().equals(InvoiceConstants.BUYER_RELATION_CODE)) {
			throw new PortalException(PortalException.INVALID_INSTN_ID);
		}
		InvoiceTable invTblData = InvoiceTableUtil.fetchInvoiceByInvIdAndPartyIds(portalSession, rec.getInv_id(),
				pym.getReln_merchant_id(), pym.getParty_instn_id());
		log.debug("invoice table data: " + CommonUtil.createJsonStrFromObj(invTblData));
		if (invTblData.getAck_flag() != null && invTblData.getAck_flag().equals(Constants.Y)) {
			throw new PortalException(PortalException.INVOICE_ID_INVALID);
		}
	}
	
	@Override
	public void processRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		InvoiceAcknowledgeVO rec = (InvoiceAcknowledgeVO) ioMsg;
		log.debug("processRecord called : invoice data - " + CommonUtil.createJsonStrFromObj(rec));
		BulkInvoiceAcknowledgeDTO request = (BulkInvoiceAcknowledgeDTO) portalSession.getMesgData();
		InvoiceTableUtil.invAckData(portalSession, rec, request);
	}
	
	@Override
	public String fetchEntityFromMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		return ((BulkInvoiceAcknowledgeDTO) batchIOMsg).getInstn_id();
	}

	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		BatchProcessMetaVO batchProcessMetaVo = new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(BulkInvoiceAcknowledgeDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		batchProcessMetaVo.setResultSetClass(InvoiceAcknowledgeVO.class);
		return batchProcessMetaVo;
	}
	
	@Override
	public void validateRecordForAdd(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void preAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		return;
	}

	@Override
	public void addRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRecordForModify(PortalSession portalSession, BatchProcessRecordDTO ioMsg)
			throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void modifyRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRequestForModify(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRequestForExecute(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void preModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void postModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void preProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		log.info("preProcessRequest called");
	}

	@Override
	public void postProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}
	
}

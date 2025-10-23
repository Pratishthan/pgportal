package com.fonepaisa.portal.impl.daemon.invoice;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionHeaderTable;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceMatchDTO;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceMatchRecordVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseDaemonImpl;
import com.fonepaisa.portal.interfaces.DaemonRequestInterface;
import com.fonepaisa.portal.vo.DaemonMetaVO;

@Service
public class InvoiceMatchBatch extends BaseDaemonImpl implements DaemonRequestInterface {
	@Autowired
	AATMAUtil aatmaUtil;
	
	private static final Logger log = Logger.getLogger(InvoiceMatchBatch.class);
	
	public static final int DFLT_MAX_NO_OF_DAYS_FOR_BATCH = -90;
	
	@Override
	public String getType() {
		return BatchConstants.INV_INSTRUCTION_MATCH_BATCH;
	}

	@Override
	public void validateRequest(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		InvoiceMatchDTO req = (InvoiceMatchDTO) ioMsg;
		log.info("In validateRequest, req : " + CommonUtil.createJsonStrFromObj(req));
		CommonUtil.commonValidation(portalSession, req);
		
		java.util.Date fromDate = null;
		java.util.Date endDate = null;
		if (CommonUtil.isSet(req.getFrom_date())) {
			fromDate = CommonUtil.validateDateFormat(req.getFrom_date(), Constants.DATE_REQ_FORMAT,
				PortalException.FROM_DATE_INVALID);
		}
		
		if (CommonUtil.isSet(req.getEnd_date())) {
			endDate = CommonUtil.validateDateFormat(req.getEnd_date(), Constants.DATE_REQ_FORMAT,
				PortalException.TO_DATE_INVALID);
		}
		
		if (CommonUtil.isSet(req.getFrom_date()) && CommonUtil.isSet(req.getEnd_date())) {
			if (endDate.compareTo(fromDate) < 0) {
				throw new PortalException(PortalException.FROM_DATE_GREATER_THAN_TO_DATE);
			}
		} else {
			//If date range is not given then, run the daemon for last 3 months
			log.info("date not set so setting the date range as last 3 months");
			Calendar cal = Calendar.getInstance();
			fromDate = new java.sql.Date(cal.getTime().getTime());
			cal.add(Calendar.DATE, DFLT_MAX_NO_OF_DAYS_FOR_BATCH);
			endDate = new java.sql.Date(cal.getTime().getTime());
			log.info("validateRequest, fromDate : " + fromDate + ", toDate : " + endDate);
			
			DateFormat formatter = new SimpleDateFormat(Constants.DATE_REQ_FORMAT);
			
			req.setFrom_date(formatter.format(fromDate));
			req.setEnd_date(formatter.format(endDate));
		}
		
		String sellerInstnId = req.getSeller_instn_id();
		String buyerInstnId = req.getBuyer_instn_id();
		JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, req, sellerInstnId, buyerInstnId,null, null, null, false);
		if (!CommonUtil.isSet(req.getBuyer_instn_id())) {
			req.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
		}
		if (!CommonUtil.isSet(req.getSeller_instn_id())) {
			req.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
		}
		
		boolean lockReqd = false;
		if (CommonUtil.isSet(req.getInstr_id())) {
			CommonUtil.validateMandatoryInput(req.getInstr_id(), TypeConstants.INV_INSTR_ID_MAX_LENGTH,
				PortalException.INVALID_INSTR_ID);
			
			InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession, 
					req.getInstr_id(), lockReqd);
			if (null == instrHdrTbl) {
				throw new PortalException(PortalException.INVALID_INSTR_ID);
			}
			
			if (CommonUtil.isSet(sellerInstnId)) {
				PartyMaster sellerParty = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, 
						instrHdrTbl.getSeller_party_id());
				if (sellerParty.getParty_instn_id().equals(sellerInstnId) == false) {
					throw new PortalException(PortalException.INVALID_INSTR_ID);
				}
			}
			if (CommonUtil.isSet(buyerInstnId)) {
				PartyMaster buyerParty = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, 
						instrHdrTbl.getBuyer_party_id());
				if (buyerParty.getParty_instn_id().equals(buyerInstnId) == false) {
					throw new PortalException(PortalException.INVALID_INSTR_ID);
				}
			}
		}
	}
	
	@Override
	public ArrayList<?> fetchResultSet(HttpServletRequest request, PortalSession portalSession, BatchProcessDTO ioMsg)
			throws PortalException {
		InvoiceMatchDTO req = (InvoiceMatchDTO) ioMsg;
		log.info("In validateRequest, req : " + CommonUtil.createJsonStrFromObj(req));
		
		ArrayList<InvoiceMatchRecordVO> resultSet = InvoiceInstructionUtil.fetchInvInstrForMatch(portalSession, req);
		
		return resultSet;
	}
	
	@Override
	public void preProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}
	
	@Override
	public void processRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		InvoiceMatchRecordVO invMatchRec = (InvoiceMatchRecordVO)ioMsg;
		log.info("In processRecord, invMatchRec : " + CommonUtil.createJsonStrFromObj(invMatchRec));
		InvoiceInstructionUtil.matchBatchInstruction(portalSession, invMatchRec, aatmaUtil);
	}

	@Override
	public void postProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}
	
	@Override
	public DaemonMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		DaemonMetaVO daemonMetaVo = new DaemonMetaVO();
		daemonMetaVo.setMessageClass(InvoiceMatchDTO.class);
		daemonMetaVo.setResultSetClass(InvoiceMatchRecordVO.class);
		daemonMetaVo.setSequential(false);
		return daemonMetaVo;
	}
}

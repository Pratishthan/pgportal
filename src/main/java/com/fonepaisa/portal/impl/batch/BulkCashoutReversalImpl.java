package com.fonepaisa.portal.impl.batch;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.inquiry.GenEPGTranInqDTO;
import com.fonepaisa.portal.dto.process.BulkAddUserDTO;
import com.fonepaisa.portal.dto.process.BulkCashoutReversalDTO;
import com.fonepaisa.portal.dto.process.CashoutReversalData;
import com.fonepaisa.portal.dto.process.PRTJoinBPI;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Service
public class BulkCashoutReversalImpl extends BaseBatchProcessImpl   implements BatchProcessRequestInterface {
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(BulkCashoutReversalImpl.class.getName());

	@Override
	public String getType() {
		// TODO Auto-generated method stub
		return BatchConstants.BULK_CASHOUT_REVERSAL;
	}

	@Override
	public String getHash(PortalSession portalSession, BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void validateRequestForModify(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void validateRequestForProcess(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		BulkCashoutReversalDTO request = (BulkCashoutReversalDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		if (PropertyImpl.isOperations(portalSession, request.getInstn_id())==false){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
	}

	@Override
	public void validateRequestForExecute(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void preAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void postAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void preModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void postModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void preProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void postProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void addRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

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
	public void validateRecordForProcess(PortalSession portalSession, BatchProcessRecordDTO ioMsg)
			throws PortalException {
		CashoutReversalData request = (CashoutReversalData) ioMsg; 
		BPI bpi       = PayoutUtil.fetchBPIRec(request.getUrn(), portalSession);
		if(bpi == null) {
			throw new PortalException(PortalException.INVALID_REFERENCE_FOR_REVERSE);
		}
		else {
			if(bpi.getStatus_flg()!=null) {
				if(!(Constants.ALLOWED_STATUSES_FOR_REVERSAL.contains(bpi.getStatus_flg().toString()))){
					throw new PortalException(PortalException.INVALID_REFERENCE_FOR_REVERSE);
				}
			}
		}
		//check status and if successful don't reverse

		GenEPGTranInqDTO responseData = CashoutUtil.checkStatusFromGenEPG(portalSession,request.getUrn(), bpi);
		if(responseData!=null) {
			log.debug("after checking the status");
			if(responseData.getStatus().equals(Constants.SUCCESS)) {
				log.error("transaction cannot be reversed");
				throw new PortalException(PortalException.TRANSACTION_SUCCESSFUL_ALREADY);
			}
		}

	}

	@Override
	public void processRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		log.debug("process record");
		CashoutReversalData request = (CashoutReversalData) ioMsg;
		BulkCashoutReversalDTO reqMsg = (BulkCashoutReversalDTO)portalSession.getMesgData();
		try {
			CashoutUtil.cashoutReverse(portalSession,reqMsg,request.getUrn(),reqMsg.getRev_charges(),aatmaUtil);
		}catch(PortalException e){
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}

	}

	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		BulkCashoutReversalDTO reqMsg = (BulkCashoutReversalDTO)batchIOMsg;

		return reqMsg.getRequest();
	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO batchIOMsg, JSONArray requestsArray) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(BulkCashoutReversalDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		//batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		batchProcessMetaVo.setResultSetClass(CashoutReversalData.class);
		return batchProcessMetaVo;

	}

}

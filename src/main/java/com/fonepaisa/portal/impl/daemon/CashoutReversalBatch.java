package com.fonepaisa.portal.impl.daemon;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.CashoutReversalReqDTO;
import com.fonepaisa.portal.dto.process.PRTJoinBPI;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseDaemonImpl;
import com.fonepaisa.portal.interfaces.DaemonRequestInterface;
import com.fonepaisa.portal.vo.DaemonMetaVO;

@Service
@Deprecated
public class CashoutReversalBatch extends BaseDaemonImpl   implements DaemonRequestInterface{
	private static final Logger log = Logger.getLogger(CashoutReversalBatch.class);
	private static final String FROM_DATE  = "from_date";
	private static final String END_DATE   = "end_date";
	@Autowired
	private AATMAUtil aatmaUtil;
	@Override
	public String getType() {
		return BatchConstants.ACCOUNTS_CASHOUT_REVERSAL;
	}
	@Override
	public void authorize(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		return;
	}

	@Override
	public void validateRequest(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("CashoutReversal: Validate request for Process");
		CashoutReversalReqDTO reqObj = (CashoutReversalReqDTO) ioMsg;
		java.sql.Date fromDate = new java.sql.Date(System.currentTimeMillis());
		java.sql.Date endDate = null;
		if(reqObj.getFrom_date() != null && !reqObj.getFrom_date().trim().isEmpty()){
			if(reqObj.getFrom_date().length()!=10){
				throw new PortalException(PortalException.FROM_DATE_INVALID);
			}
			fromDate = new java.sql.Date(com.fonepaisa.portal.common.CommonUtil.validateDateFormat
					(reqObj.getFrom_date(), Constants.SCHOOL_BULK_UPLOAD_DF, PortalException.FROM_DATE_INVALID).getTime());
			log.info("from date set to "+fromDate);
		}else{
			Calendar cal = Calendar.getInstance();
			cal.setTime(fromDate);
			cal.add(Calendar.DATE, Constants.MAX_NO_OF_DAYS_IN_CASHOUT_BATCH_JOBS);
			fromDate = new java.sql.Date(cal.getTime().getTime());
			log.info("date  not set so generating as "+fromDate);
		}
		fromDate = new java.sql.Date(CommonUtil.setDateStart(new Date(fromDate.getTime())).getTime());
		if(reqObj.getTo_date() != null && !reqObj.getTo_date().trim().isEmpty()){
			if(reqObj.getTo_date().length()!=10){
				throw new PortalException(PortalException.TO_DATE_INVALID);
			}
			endDate = new java.sql.Date(com.fonepaisa.portal.common.CommonUtil.validateDateFormat
						(reqObj.getTo_date(), Constants.SCHOOL_BULK_UPLOAD_DF, PortalException.TO_DATE_INVALID).getTime());
				
			endDate =  new java.sql.Date(CommonUtil.setDateEnd(new Date(endDate.getTime())).getTime());
		}
		if(fromDate!=null && endDate!=null){
			if(fromDate.after(endDate)){
				throw new PortalException(PortalException.FROM_DATE_GREATER_THAN_TO_DATE);
			}
		}
		portalSession.getAttributes().put(FROM_DATE, fromDate);
		portalSession.getAttributes().put(END_DATE, endDate);
		
	}

	@Override
	public ArrayList<?> fetchResultSet(HttpServletRequest request,PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("CashoutReversal: fetch Result Set");
		CashoutReversalReqDTO reqObj = (CashoutReversalReqDTO) ioMsg;
		java.sql.Date fromDate = (java.sql.Date) portalSession.getAttributes().get(FROM_DATE);
		java.sql.Date endDate  = (java.sql.Date) portalSession.getAttributes().get(END_DATE);
		
		
		ArrayList<PRTJoinBPI> resultList = PaymentRequestUtil.fetchPRTJoinBPIrecs(portalSession,
				Constants.COMPLETED_SUCCESSFULLY, Constants.BPI_FAILED_STATUSES.split(Pattern.quote(",")),
				fromDate,endDate,null,reqObj.getMerchant_ids().split(Pattern.quote(",")),null,null);  
		return resultList;
	}
	@Override
	@Deprecated
	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		PRTJoinBPI prtAndBpiObj = (PRTJoinBPI) ioMsg;
		//PaymentRequestUtil.acctsPayableReversal(prtAndBpiObj, portalSession, aatmaUtil,Constants.CASHOUT_REVERSAL_CRON,null);
	}

	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("CashoutRevresal: Pre Process Request");
		
	}
	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("CashoutRevresal: Post Process Request");
		
	}
	
	@Override
	public DaemonMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		
		DaemonMetaVO daemonMetaVo=new DaemonMetaVO();
		daemonMetaVo.setMessageClass(CashoutReversalReqDTO.class);
		daemonMetaVo.setResultSetClass(PRTJoinBPI.class);
		daemonMetaVo.setSequential(true);
		return daemonMetaVo;
	}
}

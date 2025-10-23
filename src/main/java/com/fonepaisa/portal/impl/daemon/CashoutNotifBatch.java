package com.fonepaisa.portal.impl.daemon;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.IIT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.CashoutNotifReqDTO;
import com.fonepaisa.portal.dto.process.PRTJoinBPI;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseDaemonImpl;
import com.fonepaisa.portal.interfaces.DaemonRequestInterface;
import com.fonepaisa.portal.vo.DaemonMetaVO;

@Service
public class CashoutNotifBatch extends BaseDaemonImpl   implements DaemonRequestInterface{
	private static final Logger log = Logger.getLogger(CashoutNotifBatch.class);
	private static final String FROM_DATE  = "from_date";
	private static final String END_DATE   = "end_date";
	private static final String RESULT_SET = "result_set";

	@Override
	public String getType() {
		return BatchConstants.ACCOUNTS_CASHOUT_NOTIFY;
	}
	@Override
	public void authorize(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		return;
	}

	@Override
	public void validateRequest(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("CashoutNotification: Validate request for Process");
		CashoutNotifReqDTO reqObj = (CashoutNotifReqDTO) ioMsg;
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
		log.info("CashoutNotification: fetch Result Set");
		CashoutNotifReqDTO reqObj = (CashoutNotifReqDTO) ioMsg;
		java.sql.Date fromDate = (java.sql.Date) portalSession.getAttributes().get(FROM_DATE);
		java.sql.Date endDate  = (java.sql.Date) portalSession.getAttributes().get(END_DATE);
		ArrayList<PRTJoinBPI> resultList ;
		if(reqObj.getForce_notif().equals(Constants.FORCE_NOTIF_FLAG)){
			 resultList = PaymentRequestUtil.fetchPRTJoinBPIrecs(portalSession,
					Constants.COMPLETED_SUCCESSFULLY, Constants.BPI_NOTIF_STATUSES_FALGS.split(Pattern.quote(",")),
					fromDate,endDate,null,reqObj.getMerchant_ids().split(Pattern.quote(","))
					,Constants.PRT_DONT_NOTIFY_FLAG,null);  
		}else{
			 resultList = PaymentRequestUtil.fetchPRTJoinBPIrecs(portalSession,
						Constants.COMPLETED_SUCCESSFULLY, Constants.BPI_NOTIF_STATUSES_FALGS.split(Pattern.quote(",")),
						fromDate,endDate,Constants.PRT_NOTIFY_FLAG,
						reqObj.getMerchant_ids().split(Pattern.quote(",")),null,null);  
		}
		portalSession.getAttributes().put(RESULT_SET, resultList);
		return resultList;
	}
	@SuppressWarnings("unchecked")
	@Override
	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		PRTJoinBPI prtAndBpiObj = (PRTJoinBPI) ioMsg;
		Date date = new Date();
		java.sql.Date sqlDate = new java.sql.Date(date.getTime());
		Merchant_Master_Table  memt = MerchantUtil.fetchMerchant(portalSession,prtAndBpiObj.getPrt().getInstn_id());
		JSONObject json = new JSONObject();
		json.put("merch_id", memt.getMerchant_id());
		json.put("merch_name", memt.getName());
		json.put("pay_ref", prtAndBpiObj.getPrt().getPayment_reference());
		json.put("ref", prtAndBpiObj.getPrt().getReference());
		json.put("urn", prtAndBpiObj.getBpi().getUrn());
		json.put("bank_urn", prtAndBpiObj.getBpi().getBank_reference());
		json.put("bank_resp_msg", prtAndBpiObj.getBpi().getBank_resp_msg());
		if(prtAndBpiObj.getBpi().getStatus_flg().toString().equals(Constants.BPI_REVERSED_STATUS))
		{
			json.put("status", Constants.BPI_FAILED_STATUS);
		}else{
			json.put("status", prtAndBpiObj.getBpi().getStatus_flg().toString());
		}
		json.put("amount", prtAndBpiObj.getPrt().getTransfer_amount());
		json.put("fee", prtAndBpiObj.getPrt().getFee());
		json.put("tot_amt", prtAndBpiObj.getPrt().getTransfer_amount());
		json.put("batch_id", prtAndBpiObj.getPrt().getBatch_id());
		json.put("invoice_date", com.fonepaisa.portal.common.CommonUtil.convertDateToformat(prtAndBpiObj.getPrt().getInvoice_date(),Constants.DATE_TIME_RESP_FORMAT));
		log.info("json to be sent to notifier server "+json.toJSONString());
		JSONArray notifCoordinates = new JSONArray();
		NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
        coordinate1.setType("U");
        coordinate1.setId_1(memt.getMerchant_id());
        notifCoordinates.add(coordinate1.toObj());
        IIT iit	 = MerchantUtil.fetchIIT(prtAndBpiObj.getPrt().getInstn_id(),
        		prtAndBpiObj.getPrt().getInstn_id()+Constants.FUNDS_TRAN_STATUS_WEBHOOK,portalSession);
        if(iit!=null){
			NotifierCoordinateDTO coordinate2 = new NotifierCoordinateDTO();
			coordinate2.setType("A");
	        coordinate2.setId_1(prtAndBpiObj.getPrt().getInstn_id());
			coordinate2.setId_2(iit.getInterface_prog_id());
	        notifCoordinates.add(coordinate2.toObj());
		}
        log.info("coordinated to notifier server "+notifCoordinates.toJSONString());
        Boolean status = false ;
		if(prtAndBpiObj.getBpi().getStatus_flg().toString().equals(Constants.BPI_SUCCESS_STATUS)){
			log.info("sending success to notifier server ");
			status = CommonUtil.sendToNotificationServer(json,notifCoordinates, 
						Constants.FUNDS_TRAN_SUCCESS_NOTIF, null);
		}else if(Constants.BPI_FAILED_STATUS.contains(prtAndBpiObj.getBpi().getStatus_flg().toString())){
			log.info("sending failure to notifier service");
			status = CommonUtil.sendToNotificationServer(json,notifCoordinates, 
					Constants.FUNDS_TRAN_FAILED_NOTIF, null);
		}else if(prtAndBpiObj.getBpi().getStatus_flg().toString().equals(Constants.BPI_REVERSED_STATUS)){
			log.info("sending reversed to notifier service");
			status = CommonUtil.sendToNotificationServer(json,notifCoordinates, 
					Constants.FUNDS_TRAN_REVERSED_NOTIF, null);
		}else{
			log.info("No status to send to notifier service");
		}
		if(status){
				PRT prtUpdateRec = prtAndBpiObj.getPrt();
				log.info("before update "+prtUpdateRec.toString());
				
				prtUpdateRec.setNotify_flg(Constants.PRT_NOTIFY_DONE_FLAG.charAt(0));
				prtUpdateRec.setMod_count(prtUpdateRec.getMod_count()+1);
				prtUpdateRec.setLast_edited_at(sqlDate);
				prtUpdateRec.setLast_edited_by(Constants.CASHOUT_NOTIF_CRON);
				log.info("to be updated to "+prtUpdateRec.toString());
				DBUtil.insertOrUpdateRecord(portalSession,
						FrameWorkConstants.CORE_SESSION_FACTORY, prtUpdateRec, Constants.MODIFY);
		}else{
			log.info("failed to send to notifier service or dint sent to notifier service");
		}
	}

	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("CashoutNotification: Pre Process Request");
		return;
	}
	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("CashoutNotification: Post Process Request");
		return;
	}
	
	@Override
	public DaemonMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		
		DaemonMetaVO daemonMetaVo=new DaemonMetaVO();
		daemonMetaVo.setMessageClass(CashoutNotifReqDTO.class);
		daemonMetaVo.setResultSetClass(PRTJoinBPI.class);
		return daemonMetaVo;
	}
}

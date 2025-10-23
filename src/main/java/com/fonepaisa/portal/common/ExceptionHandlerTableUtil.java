package com.fonepaisa.portal.common;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.CommonDTO;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.EHT;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.inquiry.EHTFetchedData;
import com.fonepaisa.portal.exception.PortalException;

public class ExceptionHandlerTableUtil {
	static Logger log = Logger.getLogger(ExceptionHandlerTableUtil.class.getName());
	
	public static String createExceptionRequest(String req_type_data, JSONObject dataJson, 
			String excp_reason, String excp_code, CommonDTO commonDTO, String severity, String category,
			PortalSession portalSession){
		String reqId = createExceptionRequest(req_type_data, null, dataJson, excp_reason, excp_code, null, null, 
				null, null, commonDTO.getUser_id(), severity, category, null, portalSession);
		return reqId;
	}
	
	@SuppressWarnings("unchecked")
	public static String createExceptionRequest(String req_type_data, String req_id, JSONObject dataJson, 
			String excp_reason, String excp_code, String app_type, String fp_ref, String ext_ref,
			Double tran_amt, String user_dtls, String severity, String category,String device_type,
			PortalSession portalSession){
		Date date   =  new Date(System.currentTimeMillis());
		EHT ehtObj = new EHT();
		if(CommonUtil.isSet(req_type_data)){
			ehtObj.setReq_type(req_type_data);
		}else{
			ehtObj.setReq_type(Constants.UNKNOWN);
		}
		if(CommonUtil.isSet(req_id)){
			ehtObj.setReq_id(req_id);
		}else{
			ehtObj.setReq_id(CommonUtil.generateId(20));
		}
		if(dataJson!=null){
			ehtObj.setData(dataJson.toString());
		}
		if(CommonUtil.isSet(excp_reason)){
			ehtObj.setExcp_reason(excp_reason);
		}else{
			ehtObj.setReq_id("Unknown Exception");
		}
		if(CommonUtil.isSet(excp_code)){
			ehtObj.setExcp_code(excp_code);
		}
		ehtObj.setStatus_flg(Constants.EXCEPTION_RAISED);
		if(CommonUtil.isSet(app_type)){
			ehtObj.setApp_type(app_type);
		}else{
			ehtObj.setApp_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		}
		if(CommonUtil.isSet(device_type)){
			ehtObj.setDevice_type(device_type);
		}else{
			ehtObj.setDevice_type("");
		}
		ehtObj.setRaised_on(date);
		if(CommonUtil.isSet(fp_ref)){
			ehtObj.setFp_ref(fp_ref);
		}else{
			ehtObj.setFp_ref("");
		}
		if(CommonUtil.isSet(ext_ref)){
			ehtObj.setExt_ref(ext_ref);
		}else{
			ehtObj.setExt_ref("");
		}
		if(CommonUtil.isSet(category)){
			ehtObj.setCategory(category);
		}else{
			ehtObj.setCategory(Constants.DEVELOPER_CATEGORY);
		}
		if(CommonUtil.isSet(severity)){
			ehtObj.setSeverity(severity);
		}else{
			ehtObj.setSeverity(Constants.MAX_SEVERITY);
		}
		
		ehtObj.setTran_amt(tran_amt);
		ehtObj.setCreated_at(date);
		ehtObj.setLast_edited_at(date);
		ehtObj.setCreated_by(user_dtls);
		ehtObj.setLast_edited_by(user_dtls);
		
		ehtObj.setSeq_no(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, 
				Constants.EXCEPTION_HANDLER_SEQ).toString());
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, 
				ehtObj, Constants.INSERT);
		PropertyUtil prop = new PropertyUtil();
		String email_list = "";
		try{
			if(ehtObj.getCategory().equals(Constants.OPERATIONS_CATEGORY)){
				email_list    = prop.getPortalProperty(Constants.EXCP_OP_EMAIL);
			}else{
				email_list    = prop.getPortalProperty(Constants.EXCP_DEV_EMAIL);
			}
			if(!ehtObj.getApp_type().equals(Constants.NOTIFICATION_APP_TYPE)){
				JSONArray notifCoordinates = new JSONArray();
	            NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
		        coordinate1.setType("E");
		        coordinate1.setId_1(email_list);
		        notifCoordinates.add(coordinate1);
				CommonUtil.sendToNotificationServer(CommonUtil.createJsonObjFromObj(ehtObj), 
						notifCoordinates, Constants.EXCP_RAISE_NOITF, null);
			}else{
				log.error("request from notifier so just adding "+ehtObj.toString());
			}
		}catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession) + ehtObj.toString());
		}
		return ehtObj.getReq_id();
	}
	
	@SuppressWarnings("unchecked")
	public static ArrayList<EHT> fetchEHT(String raisedFromDate, String raisedEndDate,
			String handledFromDate, String handledEndDate, String statusList, 
			String seq_no, String req_type_data, String req_id, String fp_ref, String ext_ref,
			String category,String severity, PortalSession portalSession) throws PortalException{
		
		String hbmquery = " 1=1 ";
		if (CommonUtil.isSet(raisedFromDate)){
			hbmquery+=" and raised_on >= TO_DATE(:raised_from_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(raisedEndDate)){
			hbmquery+=" and raised_on <= TO_DATE(:raised_end_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(handledFromDate)){
			hbmquery+=" and handled_on >= TO_DATE(:handled_from_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(handledEndDate)){
			hbmquery+=" and handled_on <= TO_DATE(:handled_end_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if(CommonUtil.isSet(statusList)){
			hbmquery+=" and status_flg in (:status) ";
		}
		if(CommonUtil.isSet(seq_no)){
			hbmquery+=" and seq_no = :seq_no ";
		}
		if(CommonUtil.isSet(req_type_data)){
			hbmquery+=" and req_type = :req_type ";
		}
		if(CommonUtil.isSet(req_id)){
			hbmquery+=" and req_id = :req_id ";
		}
		if(CommonUtil.isSet(fp_ref)){
			hbmquery+=" and fp_ref = :fp_ref ";
		}
		if(CommonUtil.isSet(ext_ref)){
			hbmquery+=" and ext_ref = :ext_ref ";
		}
		if(CommonUtil.isSet(category)){
			hbmquery+=" and category = :category ";
		}
		if(CommonUtil.isSet(severity)){
			hbmquery+=" and severity = :severity ";
		}
		Query query = portalSession.getCoreSession().createQuery(" from EHT where "+hbmquery+" order by raised_on desc,seq_no desc");
		log.debug("query is "+query.toString());
		if (CommonUtil.isSet(raisedFromDate)){
			query.setParameter("raised_from_date", raisedFromDate);
		}
		if (CommonUtil.isSet(raisedEndDate)){
			query.setParameter("raised_end_date", raisedEndDate);
		}
		if (CommonUtil.isSet(handledFromDate)){
			query.setParameter("handled_from_date", handledFromDate);
			hbmquery+=" and handled_on >= TO_DATE(:handled_from_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(handledEndDate)){
			query.setParameter("handled_end_date", handledEndDate);
		}
		if(CommonUtil.isSet(statusList)){
			query.setParameterList("status", statusList.split(Pattern.quote(",")));
		}
		if(CommonUtil.isSet(seq_no)){
			query.setParameter("seq_no", seq_no);
		}
		if(CommonUtil.isSet(req_type_data)){
			query.setParameter("req_type", req_type_data);
		}
		if(CommonUtil.isSet(req_id)){
			query.setParameter("req_id", req_id);
		}
		if(CommonUtil.isSet(fp_ref)){
			query.setParameter("fp_ref", fp_ref);
		}
		if(CommonUtil.isSet(ext_ref)){
			query.setParameter("ext_ref", ext_ref);
		}
		if(CommonUtil.isSet(category)){
			query.setParameter("category", category);
		}
		if(CommonUtil.isSet(severity)){
			query.setParameter("severity", severity);
		}
		ArrayList<EHT> resultList = (ArrayList<EHT>) query.list();
		if(resultList==null || resultList.size()==0){
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}
		return resultList;
	}

	public static ArrayList<EHTFetchedData> mapFetchData(ArrayList<EHT> ehtReqs, PortalSession portalSession) {
		Iterator<EHT> itr = ehtReqs.iterator();
		ArrayList<EHTFetchedData> mappedData = new ArrayList<EHTFetchedData>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		while(itr.hasNext()){
			EHT eht  = itr.next();
			EHTFetchedData ehtfetchedData = new EHTFetchedData();
			if(CommonUtil.isSet(eht.getSeq_no())){
			    ehtfetchedData.setSeq_no(eht.getSeq_no());
			}
			if(CommonUtil.isSet(eht.getReq_type())){
			    ehtfetchedData.setReq_type_data(eht.getReq_type());
			}
			if(CommonUtil.isSet(eht.getReq_id())){
			    ehtfetchedData.setReq_id(eht.getReq_id());
			}
			if(CommonUtil.isSet(eht.getCategory())){
			    ehtfetchedData.setCategory(eht.getCategory());
			}
			if(CommonUtil.isSet(eht.getData())){
			    ehtfetchedData.setData(eht.getData());
			}
			if(CommonUtil.isSet(eht.getExcp_reason())){
			    ehtfetchedData.setExcp_reason(eht.getExcp_reason());
			}
			if(CommonUtil.isSet(eht.getExcp_code())){
			    ehtfetchedData.setExcp_code(eht.getExcp_code());
			}
			if(CommonUtil.isSet(eht.getStatus_flg())){
			    ehtfetchedData.setStatus_flg(eht.getStatus_flg());
			}
			if(CommonUtil.isSet(eht.getApp_type())){
			    ehtfetchedData.setApp_type(eht.getApp_type());
			}
			if(CommonUtil.isSet(eht.getDevice_type())){
			    ehtfetchedData.setDevice_type(eht.getDevice_type());
			}
			if(CommonUtil.isSet(eht.getHandled_by())){
			    ehtfetchedData.setHandled_by(eht.getHandled_by());
			}
			if(CommonUtil.isSet(eht.getRemarks())){
			    ehtfetchedData.setRemarks(eht.getRemarks());
			}
			if(CommonUtil.isSet(eht.getFp_ref())){
			    ehtfetchedData.setFp_ref(eht.getFp_ref());
			}
			if(CommonUtil.isSet(eht.getExt_ref())){
			    ehtfetchedData.setExt_ref(eht.getExt_ref());
			}
			if(eht.getTran_amt()!=null){
			    ehtfetchedData.setTran_amt(eht.getTran_amt());
			}
			if(CommonUtil.isSet(eht.getSeverity())){
			    ehtfetchedData.setSeverity(eht.getSeverity());
			}
			if(eht.getMod_count()!=null){
			    ehtfetchedData.setMod_count(eht.getMod_count());
			}
			if(CommonUtil.isSet(eht.getCreated_by())){
			    ehtfetchedData.setCreated_by(eht.getCreated_by());
			}
			if(CommonUtil.isSet(eht.getLast_edited_by())){
			    ehtfetchedData.setLast_edited_by(eht.getLast_edited_by());
			}
			if(eht.getCreated_at()!=null){
			    ehtfetchedData.setCreated_at(sdf.format(eht.getCreated_at()));
			};
			if(eht.getLast_edited_at()!=null){
			    ehtfetchedData.setLast_edited_at(sdf.format(eht.getLast_edited_at()));
			};
			if(eht.getRaised_on()!=null){
			    ehtfetchedData.setRaised_on(sdf.format(eht.getRaised_on()));
			};
			if(eht.getHandled_on()!=null){
			    ehtfetchedData.setHandled_on(sdf.format(eht.getHandled_on()));
			};

			mappedData.add(ehtfetchedData);
		}
		return mappedData;
	}

	public static String createExceptionRequest(String req_type_data, JSONObject dataJson, 
			String excp_reason, String excp_code, CommonRequestDTO commonDTO, String severity, String category,
			PortalSession portalSession){
		String reqId = createExceptionRequest(req_type_data, null, dataJson, excp_reason, excp_code, null, null, 
				null, null, commonDTO.getUser_id(), severity, category, null, portalSession);
		return reqId;
	}
}

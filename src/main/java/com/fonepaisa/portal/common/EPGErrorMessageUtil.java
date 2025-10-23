package com.fonepaisa.portal.common;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.type.StandardBasicTypes;
import org.json.simple.parser.ParseException;
import com.fonepaisa.portal.db.core.EMT;
import com.fonepaisa.portal.dto.inquiry.EPGDetailsDTO;
import com.fonepaisa.portal.dto.inquiry.EPGErrReqDto;
import com.fonepaisa.portal.dto.inquiry.EPGErrorDTO;
import com.fonepaisa.portal.dto.inquiry.EPGListDTO;
import com.fonepaisa.portal.dto.inquiry.FPReasonCodeDTO;
import com.fonepaisa.portal.dto.process.MapEPGErrorMessages;
import com.fonepaisa.portal.dto.process.MapErrData;
import com.fonepaisa.portal.exception.PortalException;

public class EPGErrorMessageUtil {
	static Logger log = Logger.getLogger(EPGErrorMessageUtil.class.getName());
	
	public static void fetchEPGid(PortalSession portalSession, EPGListDTO epg_details) throws ParseException, PortalException{
		log.info("executing query");
		Query query = portalSession.getCoreSession().createSQLQuery("Select unique(epg_id), epg_name from EPGM where epg_id is not null");
		List<Object[]> resultSet = query.list();
		if(resultSet == null || resultSet.isEmpty()){
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		ArrayList<EPGDetailsDTO> requests = new ArrayList<EPGDetailsDTO>();
		epg_details.setEpg_details(requests);
		for(Object[] row : resultSet){
			EPGDetailsDTO arr = new EPGDetailsDTO();
			arr.setEpg_id((String)row[0]);
			arr.setEpg_name((String)row[1]);
			epg_details.getEpg_details().add(arr);
			
		}

		
	}

	public static void fetchEPGRecords(PortalSession portalSession, EPGErrorDTO apiDTO) throws PortalException{     
		log.info("executing error query");
		StringBuffer sqlQuery= new StringBuffer(" SELECT e.epg_id AS epg_id, status_flg AS status_flg, e.epg_err_msg AS epg_err_mssg,");
		sqlQuery.append(" e.error_code AS fp_reason_code, m.error_msg AS fp_err_mssg, e.mod_count AS mod_count FROM emt AS e LEFT JOIN met AS m ON e.error_code=m.error_code where ");
		sqlQuery.append("1=1");         
		//if epg_d is all
		Query query;
		if(!CommonUtil.isSet(apiDTO.getEpg_id())){ 
			if(apiDTO.getState() == Constants.MAPPED){
				sqlQuery.append(" and e.error_code is not null");
			}
			else if(apiDTO.getState() == Constants.UNMAPPED){
				sqlQuery.append(" and e.error_code is null");
			}
						
			if(apiDTO.getStatus() != null){   
				sqlQuery.append(" and status_flg =:status_flg ");
			}
		}
		else{
			sqlQuery.append(" and e.epg_id = :epg_id");
			
			if(apiDTO.getState() == Constants.MAPPED){
				sqlQuery.append(" and e.error_code is not null");
			}
			else if(apiDTO.getState() == Constants.UNMAPPED){
				sqlQuery.append(" and e.error_code is null");
			}
			if(apiDTO.getStatus() != null){  
				sqlQuery.append(" and status_flg =:status_flg ");
			}
		}
		query=portalSession.getCoreSession().createSQLQuery(sqlQuery.toString())
				.addScalar("epg_id",StandardBasicTypes.STRING)
				.addScalar("status_flg",StandardBasicTypes.CHARACTER)
				.addScalar("epg_err_mssg",StandardBasicTypes.STRING)
				.addScalar("fp_reason_code",StandardBasicTypes.STRING)
				.addScalar("fp_err_mssg",StandardBasicTypes.STRING)
		        .addScalar("mod_count",StandardBasicTypes.INTEGER);
		if(!CommonUtil.isSet(apiDTO.getEpg_id())){ 
			if(apiDTO.getStatus() != null){   
				query.setParameter("status_flg",apiDTO.getStatus());
			}
		}else{
			if(apiDTO.getStatus() == null){  
				query.setParameter("epg_id",apiDTO.getEpg_id());
			}
			else{   
				sqlQuery.append(" and status_flg =:status_flg ");
				query.setParameter("status_flg",apiDTO.getStatus());
				query.setParameter("epg_id",apiDTO.getEpg_id());
			}
		}
		log.info("query"+query.toString());
		List<Object[]> resultList = query.list();
		if(resultList == null || resultList.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}

		ArrayList<EPGErrReqDto> requests = new ArrayList<EPGErrReqDto>();
		apiDTO.setRequests(requests);
		for(Object[] row : resultList){ 
			EPGErrReqDto err=new EPGErrReqDto();
			err.setEpg_id((String)row[0]);
			err.setStatus((Character)row[1]);
			err.setEpg_error_mssg((String)row[2]);
			err.setFp_reason_code((String)row[3]);
			err.setFp_error_mssg((String)row[4]);
			err.setMod_count((int)row[5]);
			apiDTO.getRequests().add(err);

		}
		log.info("err"+apiDTO);


	}

	public static void fetchReasonCode(PortalSession portalSession, FPReasonCodeDTO request) throws PortalException {
		log.info("fetching fp error");
		Query query = portalSession.getCoreSession().createSQLQuery(
				"SELECT error_code, error_msg FROM MASTER_ERROR_CODE_TABLE where error_code!= :default_code ")
				.setParameter("default_code", Constants.DEFAULT_ERROR_CODE);
		List<Object[]> resultList= query.list();
		if(resultList == null || resultList.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		log.info("query"+query.toString());
		ArrayList<String> arrL = new ArrayList<String>();
		for(Object[] row : resultList){
			arrL.add((String)row[0]+","+(String)row[1]);
		}
		request.setError_code_and_message(arrL);
	}

	public static void mapErrorMessage(PortalSession portalSession, MapErrData req,MapEPGErrorMessages request) throws PortalException  {
		Date date= new Date();
		long t = date.getTime();
		java.sql.Date sqlTimestamp = new java.sql.Date(t);
		 
		log.info("req object before"+req.toString());
		
		    EMT e=fetchRecordFromEMT(req,portalSession);
			e.setError_code(request.getFp_reason_code());
			e.setLast_edited_by(CommonUtil.getCurrentUser(request));
			e.setLast_edited_at(sqlTimestamp);
			try {
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, e, Constants.MODIFY);
				log.info("mod_count"+e.getMod_count());
				/*if(!(e.getError_code().equals(request.getFp_reason_code()))) {
				req.setMod_count(e.getMod_count()+1);
				}*/
			}
			catch(Exception c){ 
				log.error(LoggerUtil.getStackTrace(c, portalSession));
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}
	
	public static boolean validateEPGID(String epg_id,PortalSession portalSession){   
		if(epg_id.equals(""))
	    {
			return true;
	    }
		Query query1 = portalSession.getCoreSession().createSQLQuery("Select unique(epg_id) from EPGM where epg_id= :epg_id")
				.setParameter("epg_id", epg_id);
		Object resultSet= query1.uniqueResult();

		if(resultSet == null ){
			return false;
		}
		else {
			return true;
		}

	}

	public static boolean validateFPReasonCode(String code, PortalSession portalSession){

		Query query1 = portalSession.getCoreSession().createSQLQuery("Select error_code FROM MASTER_ERROR_CODE_TABLE where error_code = :code and error_code != :default_code")
				       .setParameter("code",code)
				       .setParameter("default_code", Constants.DEFAULT_ERROR_CODE);
	    log.debug("query validation "+query1.getQueryString());
		Object resultSet= query1.uniqueResult();
		if(resultSet == null){
			return false;
		}
		else {
			return true;
		}
		
	}
	
	public static boolean validateRecord(MapErrData req, PortalSession portalSession){
		log.debug("validating record "+req.toString());
		
		EMT e=fetchRecordFromEMT(req,portalSession);
		log.info("e"+e);
		if(e==null) {
			return false;
		}
		else { 
			return true;
		}

	}
	public static EMT fetchRecordFromEMT(MapErrData req, PortalSession portalSession)
	{
		Query query=portalSession
				.getCoreSession().createQuery(" from  EMT where"
						+" epg_id= :epg_id and epg_err_msg= :epg_error_msg and status_flg = :status and mod_count = :mod_count")
				.setParameter("epg_id",req.getEpg_id())
				.setParameter("epg_error_msg",req.getEpg_error_msg() )
				.setParameter("status",req.getStatus())
				.setParameter("mod_count", req.getMod_count());
		EMT e=(EMT) query.uniqueResult();
		return e;
	}

	public static void fetchupdatedRecord(MapEPGErrorMessages reqMsg, PortalSession portalSession) {
		// modify the updated mod_count from db
		log.debug("post commit");
		ArrayList <MapErrData> request=reqMsg.getRequest();
		for(MapErrData rec : request)
		{  	if(rec.getResp_code().equals(PortalException.getCode(PortalException.SUCCESSFUL)))
			{
				Query query=portalSession
					.getCoreSession().createSQLQuery("Select mod_count from  EMT where"
							+" epg_id= :epg_id and epg_err_msg= :epg_error_msg and status_flg = :status")
					.addScalar("mod_count",StandardBasicTypes.INTEGER)
					.setParameter("epg_id",rec.getEpg_id())
					.setParameter("epg_error_msg",rec.getEpg_error_msg() )
					.setParameter("status",rec.getStatus());
				int mod_count=(int)query.uniqueResult();
				rec.setMod_count(mod_count);
				log.debug(rec.toString());
			}
		}
	}

	public static EMT fetchEMT(PortalSession portalSession,String epg_id,String epg_error_msg,Character status)
	{
		Query query=portalSession
				.getCoreSession().createQuery(" from  EMT where"
						+" epg_id= :epg_id and epg_err_msg= :epg_error_msg and"
						+ " status_flg = :status ")
				.setParameter("epg_id",epg_id)
				.setParameter("epg_error_msg",epg_error_msg)
				.setParameter("status",status);
		EMT e=(EMT) query.uniqueResult();
		return e;
	}
	
	public static void insertEMT(PortalSession portalSession,String epg_id,String epg_error_msg,
			Character status,String requestorData) {
		EMT emt = new EMT();
		emt.setEpg_id(epg_id);
		emt.setEpg_err_msg(epg_error_msg);
		emt.setStatus_flg(status);
		emt.setMod_count(0);
		emt.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		emt.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		emt.setCreated_by(requestorData);
		emt.setLast_edited_by(requestorData);
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, emt, Constants.INSERT);		
	}
}

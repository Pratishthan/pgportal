package com.fonepaisa.portal.common;

import java.math.BigInteger;
import java.sql.Blob;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Hibernate;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.db.core.SYSDIM;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class DBUtil{
	static Logger log = Logger.getLogger(DBUtil.class.getName());
	public static Integer getSequenceNum(PortalSession portalSession,String schema_name,String sequence_name) {
		Query query = null;
		try{
			if(schema_name.equals(FrameWorkConstants.CORE_SESSION_FACTORY)){
				query = portalSession.getCoreSession().createSQLQuery(
						"select "+sequence_name+".nextval as num from dual").addScalar("num",
								StandardBasicTypes.BIG_INTEGER);
			}else if(schema_name.equals(FrameWorkConstants.LEADS_SESSION_FACTORY)){
				query = portalSession.getLeadsSession().createSQLQuery(
						"select "+sequence_name+".nextval as num from dual").addScalar("num",
								StandardBasicTypes.BIG_INTEGER);
			}else if(schema_name.equals(FrameWorkConstants.DWH_SESSION_FACTORY)){
				query = portalSession.getWarehouseSession().createSQLQuery(
						"select "+sequence_name+".nextval as num from dual").addScalar("num",
								StandardBasicTypes.BIG_INTEGER);
			}else{
				return -1;
			}
			BigInteger nextVal = (BigInteger) query.uniqueResult();
			log.info("seq_num fetched "+nextVal);
			return nextVal.intValue();
		}catch(Exception e){
			e.printStackTrace();
			log.info("seq_num not fetched");
			return -1;
		}
	}
	public static java.util.Date getSystemDate(PortalSession portalSession,String schema_name){
		Query query;
		if(schema_name.equals(FrameWorkConstants.CORE_SESSION_FACTORY)){
			query = portalSession.getCoreSession().createSQLQuery("select sysdate from dual");
		}else if(schema_name.equals(FrameWorkConstants.LEADS_SESSION_FACTORY)){
			query = portalSession.getLeadsSession().createSQLQuery("select sysdate from dual");
		}else if(schema_name.equals(FrameWorkConstants.DWH_SESSION_FACTORY)){
			query = portalSession.getWarehouseSession().createSQLQuery("select sysdate from dual");
		}else{
			return null;
		}
		java.util.Date util_date = null;
		try {
			String date_str = (new PropertyUtil()).getPortalProperty(Constants.SYSDATE);
			util_date = (java.util.Date)new SimpleDateFormat("dd-MM-yyyy").parse(date_str);
			log.info("date from propery :"+util_date);
		} catch (PortalException | ParseException e) {
			log.info("date from portal propery not found:"+e.getMessage());
			java.sql.Timestamp date = (java.sql.Timestamp)query.uniqueResult();
			util_date = new java.util.Date(date.getTime()); 
			log.info("date from DB server "+util_date);
		} 
		return util_date;
	}
	public static Boolean insertOrUpdateRecord(PortalSession portalSession,String schema_name,Object obj,Character status){
		
		Session session = null;
		if(schema_name.equals(FrameWorkConstants.CORE_SESSION_FACTORY)){
			session = portalSession.getCoreSession();
		}else if(schema_name.equals(FrameWorkConstants.LEADS_SESSION_FACTORY)){
			session = portalSession.getLeadsSession();
		}else if(schema_name.equals(FrameWorkConstants.DWH_SESSION_FACTORY)){
			session = portalSession.getWarehouseSession();
		}else{
			return false;
		}
		if(status.equals(Constants.INSERT)){
			log.debug("Insert into table");
			session.save(obj);
			return true;
		}else if(status.equals(Constants.MODIFY)){
			log.debug("modify table");
			session.update(obj);
			return true;
		}else{
			return false;
		}
	}
	public static void processRecord(PortalSession portalSession,String schemaName,Object obj,Character status) throws PortalException{
		try {
			Boolean ret=insertOrUpdateRecord(portalSession,schemaName,obj,status);
			if (ret==false){
				throw new PortalException(PortalException.PROCESS_FAILED);
			}
		}
		catch (Exception e){
			log.fatal(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.PROCESS_FAILED);
		}
	}
	public static Blob createMessageBlob(PortalSession portalSession, String dataString) {
        String message_str = dataString;
        log.debug("STRING TO DB :"+message_str);
        Blob message= Hibernate.getLobCreator(portalSession.getCoreSession()).createBlob(message_str.getBytes());
        return message;
    }
	
	public static Boolean isTestSuiteOn(PortalSession portalSession) {
		try {
			Query query = portalSession.getCoreSession().createQuery("from SYSDIM where dim_name = :dim_name")
					.setParameter("dim_name", Constants.TEST_SUITE_RUNNING);
			List<SYSDIM> resList =  query.list();
			if(resList==null || resList.isEmpty()) {
				log.debug("no record in sysdim");
				return false;
			}else {
				log.debug(" record in sysdim "+resList.size());
				SYSDIM prop = resList.get(0);
				log.debug(" record being used "+prop.getDim_value());
				if(prop.getDim_value().equals(Constants.YES)) {
					log.info("test suite on");
					return true;
				}else {
					log.debug("test suite off");
					return false;
				}
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			return false;
		}
		
	}
	public static Date getDBDate(PortalSession portalSession){
		Date util_date = null;
		try {
			Query query;
			if(isTestSuiteOn(portalSession)) {
				log.debug("test suite on");
				query = portalSession.getCoreSession().createSQLQuery("SELECT "
						+ " CASE WHEN MIN(DIM_VALUE) IS NULL THEN TO_CHAR(SYSDATE,'YYYY-MM-DD HH24:MI:SS') "
						+ " ELSE MIN(DIM_VALUE)||' '||TO_CHAR(SYSDATE,'HH24:MI:SS') END AS SYSTEM_DATE "
						+ " FROM SYSDIM WHERE DIM_NAME = 'SYS_DATE'");
	        }else{
	        	log.debug("test suite off");
	        	query = portalSession.getCoreSession().createSQLQuery("SELECT TO_CHAR(SYSDATE,'YYYY-MM-DD HH24:MI:SS')"
	        			+ " FROM DUAL" );
	        }
			String res_date = (String) query.uniqueResult();
			log.debug(" formed date string "+res_date);
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
			util_date = sdf.parse(res_date);
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			util_date = new Date();
			log.info("date from java util"+util_date);
		}
		return util_date;
	}
	
/*	try {
		String date_str = (new PropertyUtil()).getPortalProperty(Constants.SYSDATE);
		util_date = (Date)new SimpleDateFormat("dd-MM-yyyy").parse(date_str);
		log.info("date from propery :"+util_date);
	} catch (PortalException | ParseException e) {
		log.debug(LoggerUtil.getStackTrace(e, portalSession));
		Query query = portalSession.getCoreSession().createSQLQuery("select sysdate from dual");
		Timestamp date = (Timestamp)query.uniqueResult();
		util_date = new Date(date.getTime()); 
		log.info("date from DB server "+util_date);
	}
*/
}

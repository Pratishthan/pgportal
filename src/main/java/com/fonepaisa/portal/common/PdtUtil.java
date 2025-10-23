package com.fonepaisa.portal.common;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.Session;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.db.core.PDT;

public class PdtUtil {
	static Logger log = Logger.getLogger(PdtUtil.class.getName());

	public static PDT getViewMetadataByMerch(PortalSession portalSession, String instn_id, String event_id) {
		log.debug("getViewMetadataByMerch: instn_id - " +  instn_id + ", event_id - " + event_id);
		return getProgramMetadata(portalSession.getCoreSession(), instn_id, ProgramConstants.VIEW, event_id);
	}
	public static PDT getViewMetadataByMerch(Session session, String instn_id, String event_id) {
		log.debug("getViewMetadataByMerch: instn_id - " +  instn_id + ", event_id - " + event_id);
		return getProgramMetadata(session, instn_id, ProgramConstants.VIEW, event_id);
	}

	public static PDT getInquireMetadataByMerch(PortalSession portalSession, String instn_id, String event_id,String ref_str) {
		log.debug("getInquireMetadataByMerch: instn_id - " +  instn_id + ", event_id - " + event_id+ ", ref str "+ref_str);
		PDT pdt = getProgramMetadata(portalSession.getCoreSession(), instn_id, ProgramConstants.INQUIRE, event_id+Constants.HASH_DELIMITER+ref_str);
		if(pdt==null) {
			pdt = getProgramMetadata(portalSession.getCoreSession(), instn_id, ProgramConstants.INQUIRE, event_id);
		}
		return pdt;
	}
	private static PDT getProgramMetadata(Session session, String instn_id, String prog_id, String event_id) {
		log.debug("getMetadataByMerch: instn_id - " +  instn_id + ", prog_id - " + prog_id + ", event_id - " + event_id);
		Query query = session.createQuery("from PDT where "
				+ "entity_id = :instn_id and prog_id = :prog_id and event_id = :event_id")
				.setParameter("instn_id", instn_id)
				.setParameter("prog_id", prog_id)
				.setParameter("event_id", event_id);
		PDT pdt = (PDT) query.uniqueResult();
		
		if (pdt == null) {
			query = session.createQuery("from PDT where "
				+ "entity_id = :instn_id and prog_id = :prog_id and event_id = :event_id")
				.setParameter("instn_id", ProgramConstants.ALL)
				.setParameter("prog_id", prog_id)
				.setParameter("event_id", event_id);
			pdt = (PDT) query.uniqueResult();
		}
		
		return pdt;
	}
	
	public static JSONObject getBatchProgramMetaData(PortalSession portalSession, String instn_id, String event_id) {
		log.debug("TOBEREMOVED: getBatchMetadataByMerch: instn_id - " +  instn_id + ", event_id - " + event_id);
		PDT pdt= getProgramMetadata(portalSession.getCoreSession(), instn_id, ProgramConstants.BATCH, event_id);
		if (pdt == null){
			log.debug("TOBEREMOVED: no meta information");
			return null;
		}
		return CommonUtil.createJsonObjFromObj(pdt.getMeta_data());
		
	}
	public static JSONObject getReportProgramMetaData(PortalSession portalSession, String instn_id, String event_id) {
		log.debug("TOBEREMOVED: getBatchMetadataByMerch: instn_id - " +  instn_id + ", event_id - " + event_id);
		PDT pdt= getProgramMetadata(portalSession.getCoreSession(), instn_id, ProgramConstants.REPORT, event_id);
		if (pdt == null){
			log.debug("TOBEREMOVED: no meta information");
			return null;
		}
		return CommonUtil.createJsonObjFromObj(pdt.getMeta_data());
		
	}
	public static JSONObject getServiceProgramMetaData(PortalSession portalSession, String instn_id, String event_id) {
		log.debug("TOBEREMOVED: getBatchMetadataByMerch: instn_id - " +  instn_id + ", event_id - " + event_id);
		PDT pdt= getProgramMetadata(portalSession.getCoreSession(), instn_id, ProgramConstants.SERVICE_META, event_id);
		if (pdt == null){
			log.debug("TOBEREMOVED: no meta information");
			return null;
		}
		return CommonUtil.createJsonObjFromObj(pdt.getMeta_data());
		
	}
}

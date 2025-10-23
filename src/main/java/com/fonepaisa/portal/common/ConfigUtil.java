package com.fonepaisa.portal.common;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.hibernate.Query;

import com.fonepaisa.portal.db.core.Reference_Data_Table;

public class ConfigUtil {
	static Logger log = Logger.getLogger(ConfigUtil.class.getName());
	@SuppressWarnings("unchecked")
	public static ArrayList<Reference_Data_Table> getReferenceData(
			PortalSession portalSession, String entity_id, String reference_type) {
		if(entity_id != null ){
			String query_str = "from Reference_Data_Table where entity_id = :fetch_for ";
			if(reference_type != null){
				query_str += " and reference_type = :reference_type";
			}
			Query query = portalSession.getCoreSession().createQuery(query_str);
			
			query.setParameter("fetch_for",entity_id);
			
			if(reference_type != null){
				query.setParameter("reference_type",reference_type);
			}
			return ((ArrayList<Reference_Data_Table>) query.list());
		}else{
			log.info("Please provide entity id");
			return null;
		}
	}

}

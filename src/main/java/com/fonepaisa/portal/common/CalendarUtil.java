package com.fonepaisa.portal.common;

import java.util.ArrayList;

import org.hibernate.Query;

import com.fonepaisa.portal.db.core.HolidayTable;

public class CalendarUtil {
	public static ArrayList<HolidayTable> fetch_calanders(PortalSession portalSession,String entity_id,
			String entity_type, String year) {
		String query_string = "from HolidayTable where 1 = 1 ";
		if(entity_id != null){
			query_string += " and entity_id =:entity_id ";
		}
		if(entity_type != null){
			query_string += " and entity_type =:entity_type ";
		}
		if(year != null ){
			query_string += " and year =:year ";
		}
		Query query = portalSession.getCoreSession().createQuery(query_string);
		if(entity_id != null){
			query.setParameter("entity_id",entity_id);
		}
		if(entity_type != null){
			query.setParameter("entity_type",entity_type);
		}
		if(year != null ){
			query.setParameter("year",year);
		}
		return (ArrayList<HolidayTable>) query.list();
	}
}

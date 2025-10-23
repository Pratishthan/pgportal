package com.fonepaisa.portal.common;

import java.util.List;

import org.hibernate.Query;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.db.core.IEMP;

public class IEMPUtil {
	public static List<IEMP> getIEMPByInstnIdAndEventId(PortalSession portalSession, String instn_id, String event_id) {
		Query query = portalSession.getCoreSession()
				.createQuery(" from IEMP where instn_id = :instn_id and event_id = :event_id")
				.setParameter("instn_id", instn_id).setParameter("event_id", event_id);

		List<IEMP> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			return resultList;
		}
	}
	
	public static JSONObject getVirtualAccountDetails(PortalSession portalSession, IEMP iempTblData) {
		JSONObject virtualAcObj = new JSONObject();
		
		
		
		return virtualAcObj;
	}
}

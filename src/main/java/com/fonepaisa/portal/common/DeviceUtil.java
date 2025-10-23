package com.fonepaisa.portal.common;

import java.util.Iterator;
import java.util.List;

import org.hibernate.Query;

import com.fonepaisa.portal.db.core.CDMT;

public class DeviceUtil {
	public static String getStoreId(PortalSession portalSession , String instnId, String deviceId){
		if(instnId == null || deviceId == null){
			return "";
		}
		Query query = portalSession.getCoreSession().createQuery(
				"from CDMT where dev_owner_instn_id = :dev_owner_instn_id and dev_id = :dev_id");
		query.setParameter("dev_owner_instn_id", instnId);
		query.setParameter("dev_id", instnId);
		@SuppressWarnings("unchecked")
		List<CDMT> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return "";
		}
		Iterator<CDMT> itr = resultList.iterator();
		CDMT device = null;
		if (itr.hasNext()) {
			device = itr.next();
		}
		if (device == null) {
			return "";
		}
		return device.getStore_id();
	}
}

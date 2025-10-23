package com.fonepaisa.portal.common;

import java.sql.Date;

import org.hibernate.Query;

public class SchoolUtil {

	 public static boolean updateGDtlsOnFeeMasterTable(PortalSession portalSession, String g_name,String g_ph_no
			 ,String g_email, Date date, String updId, long ser_no, String merch_id) {

		Query query = portalSession.getLeadsSession().createQuery("update FeeMasterTable set "
				+ " guardian_name = :g_name,guardian_phone_no = :g_ph_no,"
				+ " guardian_email = :g_email,last_edited_by = :upd_id, "
				+ " last_edited_at = :upd_at "
				+ " where  ser_no = :ser_no and school_id = :merch_id ");
		query.setParameter("g_name", g_name);
		query.setParameter("g_ph_no", g_ph_no);
		query.setParameter("g_email", g_email);
		query.setDate("upd_at", date);
		query.setParameter("upd_id", updId);
		query.setParameter("ser_no", ser_no);
		query.setParameter("merch_id", merch_id);
		int result = query.executeUpdate();
		return result == 1 ? true : false;
	}

}

package com.fonepaisa.portal.common;


import org.hibernate.Query;

import com.fonepaisa.portal.db.core.RMP;

public class RMPUtil {
	
	public static String fetchSysRoleFromUdfRole(PortalSession portalSession,String udf_role) {
		
		Query query =  portalSession.getCoreSession().createQuery(" from RMP where "
				+ " udf_role = :udf_role")
				.setParameter("udf_role",udf_role.toUpperCase());
		RMP fetchedRMP = (RMP) query.uniqueResult();
		if(fetchedRMP==null) {
			return null;
		}else {
			return fetchedRMP.getRoles();
		}
	} 

}

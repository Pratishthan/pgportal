package com.fonepaisa.fpportal.persistence;

import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.Session;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.core.SecureStore;
import com.fonepaisa.portal.exception.PortalException;

public class SecureStoreHandler {
	static Logger log = Logger.getLogger(SecureStoreHandler.class.getName());

	private static  SecureStore fetch(String key) throws PortalException {
		
		Session session =  HibernateUtil.getSessionFactory().openSession();
		Query query = session.createQuery("from SecureStore where key = :key ");
		query.setParameter("key",key);
		@SuppressWarnings("unchecked")
		List<SecureStore> resultList=query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			session.close();
			throw e;
		}
		 Iterator<SecureStore> itr=resultList.iterator();  
		 SecureStore SecureStore=null;
		 while(itr.hasNext()){  
	    	 SecureStore=itr.next();  
	    	 log.debug(SecureStore);
	     }  
		 if (SecureStore == null) {
			 PortalException e = new PortalException(PortalException.NOT_SETUP);
			 session.close();
			 throw e;
		 }
		 session.close();
		 return SecureStore;
	}
	
	public String fetchSignKey(UautDAO uautDAO) throws PortalException {
		SecureStore secureStore = uautDAO.fetch(Constants.FONEPAISAWEB); 
		return secureStore.getSignKey();
		
	}
	public String fetchPGSignKey(UautDAO uautDAO) throws PortalException {
		SecureStore secureStore = uautDAO.fetch(Constants.FONEPAISAPG); 
		return secureStore.getSignKey();
		
	}
	public static String fetchDescryptingKey() throws PortalException {
		SecureStore secureStore = SecureStoreHandler.fetch(Constants.FONEPAISAWEB);
		return secureStore.getDecryptingKey();
		
	}
}

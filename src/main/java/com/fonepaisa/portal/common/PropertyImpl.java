package com.fonepaisa.portal.common;

import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.PropertyFile;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.batch.PaymentsReconHandler;

public class PropertyImpl {
	private static Logger log = Logger.getLogger(PropertyImpl.class);
	public static String fetchProperty(PortalSession portalSession,String key) throws PortalException {
		
		Query query = portalSession.getCoreSession().createQuery(
				"from PropertyFile where key = :key ");
		query.setParameter("key", key);
		@SuppressWarnings("unchecked")
		List<PropertyFile> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		Iterator<PropertyFile> itr = resultList.iterator();
		PropertyFile propertyFile = null;
		while (itr.hasNext()) {
			propertyFile = itr.next();
		}
		if (propertyFile == null) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		if (propertyFile.getValue().isEmpty()==true){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		return propertyFile.getValue();

		
	}
public static PropertyFile fetchPropertyFile(PortalSession portalSession,String key) throws PortalException {
		if(CommonUtil.isSet(key) == false) {
			return null;
		}
		Query query = portalSession.getCoreSession().createQuery(
				"from PropertyFile where key = :key ");
		query.setParameter("key", key);
		return (PropertyFile) query.uniqueResult();
}
	public static String fetchAATMAURL(PortalSession portalSession) throws PortalException {
		return fetchProperty(portalSession,Constants.AATMA_URL);
	}
	public static String fetchAccountsPayableMerchant(PortalSession portalSession) throws PortalException {
		return fetchProperty(portalSession,Constants.FP_PAYABLE_MERCHANT_ID_KEY);
	}
	public static boolean isOperations(PortalSession portalSession,String instnId){
		String operations_list = Constants.DEFAULT_OPERATIONS_ID; 
		try{
			operations_list = fetchProperty(portalSession,Constants.OPERATIONS_ID);	
			log.debug("operations list fetched "+operations_list);
		}catch(Exception e){
			log.debug("No Operations id fetched");
		}
		if(operations_list.toUpperCase().contains(instnId.toUpperCase())){
			return true;
		}
		return false;
	}

	public static String fetchVerifyAccountMerchant(PortalSession portalSession) throws PortalException {
		return fetchProperty(portalSession,Constants.FP_VERIFY_ACCOUNT_MERCHANT_ID_KEY);
	}
	public static String getInvoiceAmt(PortalSession portalSession,String input) throws PortalException {
		return fetchProperty(portalSession,input);
	}
	public static Long getMaxWaitTimeForACFM(PortalSession portalSession) throws NumberFormatException, PortalException {
		 return Long.parseLong(fetchProperty(portalSession,Constants.ACFM_MAXIMUM_WAIT_TIME));
	}
	public static String[] getIgnoreEvents(PortalSession portalSession,
			String walletEvents) throws PortalException {
		String str = PropertyImpl.fetchProperty(portalSession, AATMAConstants.WALLET_EVENTS);
		return str.split(",");
		
	}
	public static String fetchGenEPGURL(PortalSession portalSession) throws PortalException {
		return fetchProperty(portalSession,Constants.GEN_EPG_URL_PMP_TAG);
	}
	public static Integer fetchNumberOfParallelPaymentRequests(PortalSession portalSession) throws PortalException {
		try {
			String value = fetchProperty(portalSession,Constants.NUMBER_OF_BATCH_PAYMENT);
			if(value == null || value.isEmpty()){
				return 10;
			}
			return Integer.valueOf(value);
		}
		catch (Exception e){
			return 10;
		}

	}
	public static String fetchNotifyForCollect(PortalSession portalSession, String merchant_id) {
		try {
			String value = fetchProperty(portalSession,merchant_id+Constants.NOTIFY_FLG);
			return value;
		} catch (PortalException e) {
			log.debug("no flag in pmp");
		}
		
		return "Y";
	}
	public static String fetchBaseUrl(PortalSession portalSession) {
		try {
			String value = fetchProperty(portalSession,Constants.BASE_URL);
			return value;
		} catch (PortalException e) {
			log.debug("no flag in pmp");
		}
		
		return null;
	}
}

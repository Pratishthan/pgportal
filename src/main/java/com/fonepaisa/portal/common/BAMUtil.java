package com.fonepaisa.portal.common;

import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;

import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.exception.PortalException;

public class BAMUtil {
	private static Logger log = Logger.getLogger(BAMUtil.class.getName());

	public static BAM fetchBAMByBankIdAndAcNo(PortalSession portalSession, String bank_id, String bank_acct_number)
			throws PortalException {
		log.info("fetchBAMByBankIdAndAcNo, bank_id : " + bank_id + ", bank_acct_number : " + bank_acct_number);
		Query query = portalSession.getCoreSession()
				.createQuery(" from BAM where" + " bank_id = :bank_id and bank_acct_number = :bank_acct_number ")
				.setParameter("bank_id", bank_id).setParameter("bank_acct_number", bank_acct_number);
		@SuppressWarnings("unchecked")
		List<BAM> resultList = query.list();
		log.info("fetchBAMByBankIdAndAcNo, resultList : " + resultList);
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			return resultList.get(0);
		}
	}
	public static BAM fetchParentAcctId(PortalSession portalSession, BPI bpi) throws PortalException{
		String hbmQuery = " from BAM where bank_acct_id = :bank_acct_id ";
		Query query1 = portalSession.getCoreSession().createQuery(hbmQuery)
				.setParameter("bank_acct_id",bpi.getBank_acct_id());
		BAM bamRec = (BAM) query1.uniqueResult();
		log.debug(CommonUtil.createJsonStrFromObj(bamRec));
		if(CommonUtil.isSet(bamRec.getParent_bank_acct_id())) {
			hbmQuery = " from BAM where bank_acct_id = :parent_bank_acct_id ";
			Query query2 = portalSession.getCoreSession().createQuery(hbmQuery)
					.setParameter("parent_bank_acct_id",bamRec.getParent_bank_acct_id());
			BAM bamRec1 = (BAM) query2.uniqueResult();
			log.debug(CommonUtil.createJsonStrFromObj(bamRec1));
			return bamRec1;

		}else {
			return bamRec; 
		}
	}
	public static BAM fetchBankAcctId(PortalSession portalSession,String account_type,String merchant_id) {
	    Character acct_type = account_type.charAt(0);
		String hbmQuery = " from BAM where acct_type = :acct_type AND merchant_id = :merchant_id ";
		Query query = portalSession.getCoreSession().createQuery(hbmQuery)
									.setParameter("acct_type",acct_type)
									.setParameter("merchant_id",merchant_id);
		//is there any possibility of more than one record??
		BAM bamRec = (BAM) query.uniqueResult();
		return bamRec;
		
	}
}

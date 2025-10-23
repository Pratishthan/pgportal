package com.fonepaisa.portal.common;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Query;
import com.fonepaisa.portal.db.core.BAM;


public class BankAccountUtil {
	
	public static ArrayList<BAM> fetchBankAccounts(PortalSession portalSession){
		Query query =  (Query) portalSession.getCoreSession().createQuery("from BAM where "
				+ " parent_bank_acct_id is null or parent_bank_acct_id = :blank")
				.setParameter("blank", "");
		@SuppressWarnings("unchecked")
		List<BAM> resultList = query.list();
		return (ArrayList<BAM>) resultList;
	}

	public static BAM fetchBamForBankAcctId(PortalSession portalSession,String bank_acct_id){
		Query query =  (Query) portalSession.getCoreSession().createQuery("from BAM where "
				+ " bank_acct_id = :bank_acct_id")
				.setParameter("bank_acct_id", bank_acct_id);
		BAM resultList = (BAM) query.uniqueResult();
		return resultList;
	}
	public static BAM fetchBamForMerchantId(PortalSession portalSession,String merchant_id){
		Query query =  (Query) portalSession.getCoreSession().createQuery("from BAM where "
				+ " merchant_id = :merchant_id")
				.setParameter("merchant_id", merchant_id);
		BAM resultList = (BAM) query.uniqueResult();
		return resultList;
	}
	
}

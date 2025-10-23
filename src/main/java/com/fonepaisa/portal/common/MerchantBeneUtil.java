package com.fonepaisa.portal.common;

import org.hibernate.Query;

import com.fonepaisa.portal.db.core.MerchantBeneTable;

public class MerchantBeneUtil {

	public static MerchantBeneTable fetchMerchantBene(String bene_id,String merchant_id,PortalSession portalSession) {
		Query query = portalSession.getCoreSession().createQuery(" from MerchantBeneTable where bene_id = :bene_id "
				+ " and merchant_id = :merch_id")
				.setParameter("bene_id", bene_id)
				.setParameter("merch_id", merchant_id);
		MerchantBeneTable beneDtls = (MerchantBeneTable) query.uniqueResult();
		return beneDtls;
	}
}

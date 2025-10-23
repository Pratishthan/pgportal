package com.fonepaisa.portal.common;

import java.math.BigDecimal;

import org.hibernate.Query;


public class FtrandUtil {

	public static  BigDecimal totlaSumOfBalancesOfWalletForAnEvent(PortalSession portalSession, String evt_id,String wallet_acct_id) {
		
		Query query = portalSession.getCoreSession().createSQLQuery("select nvl(sum(part_tran_amt),0) from ftrand "
				+ " where event_id = :evt_id and account_id = :wallet_act_id")
				.setParameter("evt_id", evt_id)
				.setParameter("wallet_act_id", wallet_acct_id);
		BigDecimal sum = (BigDecimal) query.uniqueResult();
		return sum;
	}
	
	public static  BigDecimal MasterWalletTotalBalance(PortalSession portalSession,String wallet_acct_id) {
		
		Query query = portalSession.getCoreSession().createSQLQuery("select "
				+ " sum(case event_id when 'CRADV' then NVL(part_tran_amt,0) when 'DRADV' then -1*NVL(part_tran_amt,0) end) from ftrand "
				+ " where event_id in ('CRADV','DRADV') and account_id = :wallet_act_id")
				.setParameter("wallet_act_id", wallet_acct_id);
		BigDecimal sum = (BigDecimal) query.uniqueResult();
		return sum;
	}
}

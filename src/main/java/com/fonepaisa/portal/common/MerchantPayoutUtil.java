package com.fonepaisa.portal.common;

import java.sql.Date;
import java.util.Iterator;
import java.util.List;

import org.hibernate.Query;

import com.fonepaisa.portal.db.core.MPT;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.exception.PortalException;

public class MerchantPayoutUtil {

	
	public static MPT fetchMPT(PortalSession portalSession,String merchantId) throws PortalException {
		Query query = portalSession.getCoreSession().createQuery(
				"from MPT where merchant_id = :merchant_id");
		query.setParameter("merchant_id", merchantId);
		@SuppressWarnings("unchecked")
		List<MPT> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		Iterator<MPT> itr = resultList.iterator();
		MPT merchantPayoutTable = null;
		if (itr.hasNext()) {
			merchantPayoutTable = itr.next();
		}
		if (merchantPayoutTable == null) {
			return null;
		}
		return merchantPayoutTable;
	}
	
	public static Boolean blockMerchantPayout(PortalSession portalSession,String merchantId,
			CommonRequestDTO req){
	    	Query query = portalSession.getCoreSession().
	    			createSQLQuery("update MPT set block_payout_flg = :block_flg,block_from_date = :block_date,"
	    					+ " unblock_from_date = null ,"
	    					+ " last_edited_at = :upd_at,last_edited_by = :upd_by,"
	    					+ " mod_count = mod_count+1"
	    					+ " where merchant_id = :merchant_id");
		    query.setParameter("merchant_id", merchantId);
		    query.setParameter("block_flg", Constants.Y);
		    query.setDate("block_date", new Date(DBUtil.getDBDate(portalSession).getTime()));
		    query.setDate("upd_at", new Date(System.currentTimeMillis()));
		    query.setParameter("upd_by",CommonUtil.getCurrentUser(req));
		    int result = query.executeUpdate();
			if (result == 0) {
				return false;
			}else{
				return true;
			}
	}

	public static Boolean releaseMerchantPayout(PortalSession portalSession,String merchantId,
			CommonRequestDTO req){
	    	Query query = portalSession.getCoreSession().
	    			createSQLQuery("update MPT set block_payout_flg = :block_flg,unblock_from_date = :unblock_date "
	    					+ ", block_from_date = null ," 
	    					+ " last_edited_at = :upd_at,last_edited_by = :upd_by,"
	    					+ " mod_count = mod_count+1"
	    					+ " where merchant_id = :merchant_id");
		    query.setParameter("merchant_id", merchantId);
		    query.setParameter("block_flg", Constants.N);
		    query.setDate("unblock_date", new Date(DBUtil.getDBDate(portalSession).getTime()));
		    query.setDate("upd_at", new Date(System.currentTimeMillis()));
		    query.setParameter("upd_by",CommonUtil.getCurrentUser(req));
		    int result = query.executeUpdate();
			if (result == 0) {
				return false;
			}else{
				return true;
			}
	}

}

package com.fonepaisa.portal.impl.rpt.pmt.req;

import com.fonepaisa.portal.common.CommonUtil;

public class RptMerchantPmtReqUtil {
	public static boolean considerSearchCriteria(String note,String addnl_info,String search){
		if (CommonUtil.isSet(note) && note.contains(search)){
			return true;
		}
		if (CommonUtil.isSet(addnl_info) && addnl_info.contains(search)){
			return true;
		}
		return false;
	}
}

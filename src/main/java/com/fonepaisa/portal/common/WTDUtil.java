package com.fonepaisa.portal.common;

import java.math.BigInteger;
import java.sql.Blob;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.type.StandardBasicTypes;
import org.json.JSONObject;

import com.fonepaisa.portal.db.core.WTD;
import com.fonepaisa.portal.dto.inquiry.WTDFetched;
import com.fonepaisa.portal.exception.PortalException;

public class WTDUtil {
	static Logger log = Logger.getLogger(WTDUtil.class);
	
	@SuppressWarnings("unchecked")
	public static List<WTD> fetchWTDTranReqs(PortalSession portalSession,String entityId,
			String merchantId,String walletFmtId,String fromDate,String endDate,String evtIdList) throws PortalException{
		
		String hbmQuery=  "";
		hbmQuery += " 1 = 1 ";
		
		if(CommonUtil.isSet(entityId)){
			hbmQuery += " and instn_id = :entityId ";
		}
		if(CommonUtil.isSet(merchantId)){
			hbmQuery += " and merchant_id = :merchantId ";
		}
		if(CommonUtil.isSet(walletFmtId)){
			hbmQuery += " and fmt_user_id = :walletFmtId ";
		}
		if (CommonUtil.isSet(fromDate)){
			hbmQuery+=" and tran_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(endDate)){
			hbmQuery+=" and tran_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if(CommonUtil.isSet(evtIdList)){
			hbmQuery += " and event_id in (:evtIdList) ";
		}
		Query query =  portalSession.getCoreSession().createQuery(" from WTD where "+hbmQuery
				+" order by instn_id, fmt_user_id ,tran_date asc ,part_tran_id asc");
		
		if(CommonUtil.isSet(entityId)){
			query.setParameter("entityId", entityId);
		}
		if(CommonUtil.isSet(merchantId)){
			query.setParameter("merchantId", merchantId);
		}
		if(CommonUtil.isSet(walletFmtId)){
			query.setParameter("walletFmtId", walletFmtId);
		}
		if (CommonUtil.isSet(fromDate)){
			query.setParameter("from_date", fromDate);
		}
		if (CommonUtil.isSet(endDate)){
			query.setParameter("end_date", endDate);
		}
		if(CommonUtil.isSet(evtIdList)){
			String[] evtListArr = evtIdList.split(Pattern.quote(","));
			query.setParameterList("evtIdList", evtListArr);
		}
		log.info("query "+query.getQueryString());
		List<WTD> resultList = query.list();
		if(resultList == null || resultList.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		return resultList;
	}

	public static ArrayList<WTDFetched> mapFetchData(ArrayList<WTD> wtdReqs, PortalSession portalSession) {
		Iterator<WTD> itr = wtdReqs.iterator();
		ArrayList<WTDFetched> mappedData = new ArrayList<WTDFetched>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_RESP_FORMAT); 
		Integer sr_no =  1;
		while(itr.hasNext()){
			WTD wtd  = itr.next();
			WTDFetched wtdfetchedData = new WTDFetched();
			wtdfetchedData.setSr_no(sr_no++);
			if(wtd.getTran_date()!=null){
			    wtdfetchedData.setTran_date(sdf.format(wtd.getTran_date()));
			}
			if(CommonUtil.isSet(wtd.getTran_id())){
			    wtdfetchedData.setTran_id(wtd.getTran_id());
			}
			if(wtd.getPart_tran_id()!=null){
			    wtdfetchedData.setPart_tran_id(wtd.getPart_tran_id());
			}
			if(CommonUtil.isSet(wtd.getEvent_id())){
			    wtdfetchedData.setEvent_id(wtd.getEvent_id());
			}
			if(wtd.getTran_amt()!=null){
			    wtdfetchedData.setTran_amt(wtd.getTran_amt());
			}
			if(wtd.getRefund_amt()!=null){
			    wtdfetchedData.setRev_amt(wtd.getRefund_amt());
			}
			if(CommonUtil.isSet(wtd.getRemarks())){
			    wtdfetchedData.setRemarks(wtd.getRemarks());
			}
			if(wtd.getBal_before_txn()!=null){
			    wtdfetchedData.setBal_before_txn(wtd.getBal_before_txn());
			}
			if(wtd.getBal_after_txn()!=null){
			    wtdfetchedData.setBal_after_txn(wtd.getBal_after_txn());
			}
			if(wtd.getCurrent_acct_bal()!=null){
			    wtdfetchedData.setCurrent_acct_bal(wtd.getCurrent_acct_bal());
			}
			if(wtd.getAcct_status()!=null){
			    wtdfetchedData.setAcct_status(wtd.getAcct_status());
			}
			if(wtd.getCurrent_limit_amt()!=null){
			    wtdfetchedData.setCurrent_limit_amt(wtd.getCurrent_limit_amt());
			}
			if(CommonUtil.isSet(wtd.getFmt_user_id())){
			    wtdfetchedData.setFmt_user_id(wtd.getFmt_user_id());
			}
			if(CommonUtil.isSet(wtd.getUser_first_name())){
			    wtdfetchedData.setUser_first_name(wtd.getUser_first_name());
			}
			if(CommonUtil.isSet(wtd.getUser_last_name())){
			    wtdfetchedData.setUser_last_name(wtd.getUser_last_name());
			}
			if(CommonUtil.isSet(wtd.getUser_address1())){
			    wtdfetchedData.setUser_address1(wtd.getUser_address1());
			}
			if(CommonUtil.isSet(wtd.getUser_address2())){
			    wtdfetchedData.setUser_address2(wtd.getUser_address2());
			}
			if(CommonUtil.isSet(wtd.getUser_city())){
			    wtdfetchedData.setUser_city(wtd.getUser_city());
			}
			if(CommonUtil.isSet(wtd.getUser_district())){
			    wtdfetchedData.setUser_district(wtd.getUser_district());
			}
			if(CommonUtil.isSet(wtd.getUser_state())){
			    wtdfetchedData.setUser_state(wtd.getUser_state());
			}
			if(CommonUtil.isSet(wtd.getUser_country())){
			    wtdfetchedData.setUser_country(wtd.getUser_country());
			}
			if(CommonUtil.isSet(wtd.getUser_pincode())){
			    wtdfetchedData.setUser_pincode(wtd.getUser_pincode());
			}
			if(CommonUtil.isSet(wtd.getMobile_num())){
			    wtdfetchedData.setMobile_num(wtd.getMobile_num());
			}
			if(CommonUtil.isSet(wtd.getEmail_id())){
			    wtdfetchedData.setEmail_id(wtd.getEmail_id());
			}
			if(wtd.getEnroll_date()!=null){
			    wtdfetchedData.setEnroll_date(sdf.format(wtd.getEnroll_date()));
			}
			if(CommonUtil.isSet(wtd.getUser_category())){
			    wtdfetchedData.setUser_category(wtd.getUser_category());
			}
			if(CommonUtil.isSet(wtd.getUser_category_desc())){
			    wtdfetchedData.setUser_category_desc(wtd.getUser_category_desc());
			}
			if(CommonUtil.isSet(wtd.getAadhaar_no())){
			    wtdfetchedData.setAadhaar_no(wtd.getAadhaar_no());
			}
			if(CommonUtil.isSet(wtd.getBlock_name())){
			    wtdfetchedData.setBlock_name(wtd.getBlock_name());
			}
			if(CommonUtil.isSet(wtd.getPayment_reference())){
			    wtdfetchedData.setPayment_reference(wtd.getPayment_reference());
			}
			if(CommonUtil.isSet(wtd.getInstn_id())){
			    wtdfetchedData.setInstn_id(wtd.getInstn_id());
			}
			if(CommonUtil.isSet(wtd.getMerchant_id())){
			    wtdfetchedData.setMerchant_id(wtd.getMerchant_id());
			}
			if(CommonUtil.isSet(wtd.getMerch_name())){
			    wtdfetchedData.setMerch_name(wtd.getMerch_name());
			}
			if(CommonUtil.isSet(wtd.getMerch_mobile_num())){
			    wtdfetchedData.setMerch_mobile_num(wtd.getMerch_mobile_num());
			}
			if(CommonUtil.isSet(wtd.getMerch_email_id())){
			    wtdfetchedData.setMerch_email_id(wtd.getMerch_email_id());
			}
			if(wtd.getAddnl_info()!=null){
				try {
					JSONObject obj = null;
					Blob blob_data = (Blob)wtd.getAddnl_info();
					byte[] bMessage = blob_data.getBytes(1,(int)blob_data.length());
					log.info(bMessage);
					obj = new JSONObject(new String(bMessage));
					if(obj.has(Constants.JSON_STR_TYPE)){
						if(CommonUtil.isSet((String)obj.get(Constants.JSON_STR_TYPE))){
							wtdfetchedData.setType((String)obj.get(Constants.JSON_STR_TYPE));
						}
					}
					if(obj.has(Constants.JSON_STR_SUB_TYPE)){
						if(CommonUtil.isSet((String)obj.get(Constants.JSON_STR_SUB_TYPE))){
							wtdfetchedData.setSub_type((String)obj.get(Constants.JSON_STR_SUB_TYPE));
						}
					}
					if(obj.has(Constants.JSON_STR_QTY_VAL)){
						if(obj.get(Constants.JSON_STR_QTY_VAL)!=null){
								wtdfetchedData.setQty_val(CommonUtil.getDoubleFromJsonObj(obj.get(Constants.JSON_STR_QTY_VAL)));
						}
					}
					if(obj.has(Constants.JSON_STR_QTY)){
						if((String)obj.get(Constants.JSON_STR_QTY)!=null){
							wtdfetchedData.setQty((String)obj.get(Constants.JSON_STR_QTY));
						}
					}
					if(obj.has(Constants.JSON_STR_MANFUC_NAME)){
						if((String)obj.get(Constants.JSON_STR_MANFUC_NAME)!=null){
							wtdfetchedData.setManfuc_name((String)obj.get(Constants.JSON_STR_MANFUC_NAME));
						}
					}
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			
			if(wtd.getCreated_at()!=null){
			    wtdfetchedData.setCreated_at(sdf.format(wtd.getCreated_at()));
			}
			if(CommonUtil.isSet(wtd.getCreated_by())){
			    wtdfetchedData.setCreated_by(wtd.getCreated_by());
			}
			if(wtd.getLast_edited_at()!=null){
			    wtdfetchedData.setLast_edited_at(sdf.format(wtd.getLast_edited_at()));
			}
			if(CommonUtil.isSet(wtd.getLast_edited_by())){
			    wtdfetchedData.setLast_edited_by(wtd.getLast_edited_by());
			}
			if(wtd.getMod_count()!=null){
			    wtdfetchedData.setMod_count(wtd.getMod_count());
			}
			mappedData.add(wtdfetchedData);
		}
		return mappedData;
	}

	public static Boolean checkIfTranExists(PortalSession portalSession, String pay_ref, 
			String fmt_user_id,	String evt_id, Double amt, Double refund_amt) {
		String hbmQuery=  "";
		hbmQuery += " 1 = 1 ";
		if(CommonUtil.isSet(pay_ref)){
			hbmQuery += " and payment_reference = :pay_ref ";
		}
		if(CommonUtil.isSet(fmt_user_id)){
			hbmQuery += " and fmt_user_id = :fmt_user_id ";
		}
		if(CommonUtil.isSet(evt_id)){
			hbmQuery += " and event_id = :event_id ";
		}
		if(amt!=null){
			hbmQuery += " and tran_amt = :tran_amt ";
		}
		if(refund_amt!=null){
			hbmQuery += " and refund_amt = :refund_amt ";
		}
		Query query =  (Query) portalSession.getCoreSession().createSQLQuery(" "
				+" select count(1) as totCount from wtd where "+hbmQuery)
				.addScalar("totCount",StandardBasicTypes.BIG_INTEGER);
		if(CommonUtil.isSet(pay_ref)){
			query.setParameter("pay_ref", pay_ref);
		}
		if(CommonUtil.isSet(fmt_user_id)){
			query.setParameter("fmt_user_id", fmt_user_id);
		}
		if(CommonUtil.isSet(evt_id)){
			hbmQuery += " and event_id = :event_id ";
			query.setParameter("event_id", evt_id);
		}
		if(amt!=null){
			query.setParameter("tran_amt", amt);
		}
		if(refund_amt!=null){
			query.setParameter("refund_amt", refund_amt);
		}
		BigInteger totCount = (BigInteger) query.uniqueResult();
		if(totCount.intValue()>0){
			return true;	
		}else{
			return false;
		}
		
	}
}

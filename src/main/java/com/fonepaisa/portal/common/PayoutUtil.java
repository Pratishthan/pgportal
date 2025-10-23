package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.type.StandardBasicTypes;
import org.json.simple.JSONArray;

import com.fonepaisa.fpportal.controller.UIController;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.dto.NotifierDTO;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.BPIH;
import com.fonepaisa.portal.db.core.EXT_PAYMENT_INFO_FILE;
import com.fonepaisa.portal.db.core.WTD;
import com.fonepaisa.portal.dto.inquiry.BPIFormattedData;
import com.fonepaisa.portal.dto.inquiry.HostFileListData;
import com.fonepaisa.portal.dto.inquiry.WTDFetched;
import com.fonepaisa.portal.exception.PortalException;
import com.google.gson.JsonArray;

public class PayoutUtil {
	static Logger log = Logger.getLogger(PayoutUtil.class.getName());

	public static BPI fetchBPIRec(String urn, PortalSession portalSession) throws PortalException{
		
		Query query = portalSession.getCoreSession().createQuery("from BPI where urn = :urn")
				.setParameter("urn", urn);
		@SuppressWarnings("unchecked")
		ArrayList<BPI> bpiRecs = (ArrayList<BPI>) query.list();
		log.info("bpi recs "+bpiRecs.toString());
		if(bpiRecs==null || bpiRecs.size()==0){
			throw new PortalException(PortalException.INVALID_BPI_REF_NUMBER);
		}
		BPI bpiRec = bpiRecs.iterator().next();
		log.info("bpi rec"+bpiRec.toString());
		return bpiRec;
	}
	
	public static BPI fetchBPIRecOnBankUrn(String bank_urn, PortalSession portalSession){
		
		Query query = portalSession.getCoreSession().createQuery("from BPI where bank_urn = :bank_urn and "
				+ " ( failure_hist_record is null or failure_hist_record !='Y' )")
				.setParameter("bank_urn", bank_urn);
		@SuppressWarnings("unchecked")
		ArrayList<BPI> bpiRecs = (ArrayList<BPI>) query.list();
		if(bpiRecs==null || bpiRecs.size()==0){
			return null;
		}
		BPI bpiRec = bpiRecs.iterator().next();
		return bpiRec;
	}
	
	public static ArrayList<HostFileListData> hostFileDataFetch(String from_date,
			String end_date, PortalSession portalSession) throws PortalException{
		
		Query query = portalSession.getCoreSession().createSQLQuery("select filename as filename , "
				+ " min(h2h_generation_ts) as h2h_date , LISTAGG(urn, ',') within group (order by urn) as urn_list"
				+ " from BPI where "
				+ " status_flg = 'G' and filename is not null and h2h_generation_ts is not null"
				+ " and h2h_generation_ts >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') "
				+ " and h2h_generation_ts <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') "
				+ " group by  filename"
				+ " order by filename desc")
				.addScalar("filename",StandardBasicTypes.STRING)
				.addScalar("h2h_date",StandardBasicTypes.DATE)
				.addScalar("urn_list",StandardBasicTypes.STRING)
				.setParameter("from_date", from_date)
				.setParameter("end_date", end_date);
		@SuppressWarnings("unchecked")
		List<Object[]> txns =  query.list();
		if(txns == null || txns.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_DATE_RANGE);
		}
		ArrayList<HostFileListData> resultList = new ArrayList<HostFileListData>(); 
        for(Object[] row : txns) {
        	HostFileListData hostFileData = new HostFileListData();
        	if(row[0]!=null){
        		String filePath = (String) row[0];
        		hostFileData.setFile_path(filePath);
        		if(filePath.contains("/")){
        			String[] filePatharr = filePath.split(Pattern.quote("/"));
        			hostFileData.setFile_name(filePatharr[filePatharr.length-1]);
        		}else{
        			hostFileData.setFile_name(filePath);
        		}
        	}
        	if(row[1]!=null){
        		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
        		hostFileData.setFile_created_date(sdf.format((Date)row[1]));
        	}
        	if(row[2]!=null){
        		hostFileData.setUrn_list((String) row[2]);
        	}
        	resultList.add(hostFileData);
        }
		return resultList;
	}

	public static void sendMerchantNotif(BPI bpiRec, PortalSession portalSession) {
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_RESP_FORMAT);
        String date = sdf.format(bpiRec.getPayout_for_date());
		String adj_amount = Double.toString(bpiRec.getAdj_amt());
        String net_amount = "";
        if(bpiRec.getAdj_amt_dr_cr_ind()==Constants.CR_IND){
        	adj_amount = "+"+adj_amount;
        	net_amount = Double.toString(bpiRec.getPayment_amt()+bpiRec.getAdj_amt());
        }else{
        	adj_amount = "-"+adj_amount;
        	net_amount = Double.toString(bpiRec.getPayment_amt()-bpiRec.getAdj_amt());
        }
		 org.json.simple.JSONObject data = new org.json.simple.JSONObject();
         data.put("amount", bpiRec.getPayment_amt());
         data.put("adj_amount", adj_amount);
         data.put("net_amount", net_amount);
         data.put("count", PMETUtil.fetchPayoutCount(bpiRec.getMerchant_payout_reference(),
        		 portalSession));
         data.put("merchant_name", CommonUtil.getMerchant_Name(bpiRec.getInstn_id()));
         data.put("date", date);
         org.json.simple.JSONArray dataArr = new org.json.simple.JSONArray();
         dataArr.add(data);
         JSONArray notifCoordinates = new JSONArray();
         NotifierCoordinateDTO coordinate = new NotifierCoordinateDTO();
         coordinate.setType("U");
         coordinate.setId_1(bpiRec.getInstn_id());
         notifCoordinates.add(coordinate);
         Boolean status=CommonUtil.sendToNotificationServer(data, notifCoordinates, 
        		 Constants.MERCHANT_PAYOUT_NOTIF_ID,null);
         if(status){
        	 log.debug("informed notifier successfully");
         }else{
        	 log.error("informing notifier failed ");
         }
	}
	
	public static BigDecimal getPendingPayoutsUnderMatInstn(PortalSession portalSession, String instnId){
	
			Query query = portalSession.getCoreSession().createSQLQuery("select nvl(sum(bpi.payment_amt),0) as pay_amt ,"
				+ " nvl(sum(case bpi.adj_amt_dr_cr_ind when 'C' then adj_amt when 'D' then -adj_amt end),0) as adj_amt"
				+ " from bpi inner join mat "
				+ " on bpi.instn_id=mat.merchant_id "
				+ " where bpi.status_flg is null and mat.instn_id = :instn_id")
				.addScalar("pay_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("adj_amt",StandardBasicTypes.BIG_DECIMAL)
				.setParameter("instn_id", instnId);
			Object[] resultList = (Object[]) query.uniqueResult();
			BigDecimal payout_amt  = (BigDecimal) resultList[0];
			BigDecimal adj_amt  = (BigDecimal) resultList[1];
			return payout_amt;//.add(adj_amt);
		}
	public static BigDecimal getTotalSumOfSuccessPayoutsUnderMatInstnId(PortalSession portalSession, String instnId){
		Query query = portalSession.getCoreSession().createSQLQuery("select sum(nvl(bpi.payment_amt,0)) as pay_amt ,"
			+ " sum(case bpi.adj_amt_dr_cr_ind when 'D' then -1*nvl(bpi.adj_amt,0)  else nvl(bpi.adj_amt,0) end) as adj_amt"
			+ " from bpi inner join mat "
			+ " on bpi.instn_id=mat.merchant_id "
			+ " where bpi.status_flg = :suc_flg and mat.instn_id = :instn_id")
			.addScalar("pay_amt",StandardBasicTypes.BIG_DECIMAL)
			.addScalar("adj_amt",StandardBasicTypes.BIG_DECIMAL)
			.setParameter("instn_id", instnId)
			.setParameter("suc_flg", Constants.HOST_FILE_GENERATED);
		log.info("query ");
		Object[] resultList = (Object[]) query.uniqueResult();
		BigDecimal payout_amt  = (BigDecimal) resultList[0];
		BigDecimal adj_amt  = (BigDecimal) resultList[1];
		return payout_amt.add(adj_amt);
	}
	public static ArrayList<BPIFormattedData> mapFetchData(ArrayList<BPI> bpiReqs, PortalSession portalSession, BPIH bpihRec) {
		Iterator<BPI> itr = bpiReqs.iterator();
		ArrayList<BPIFormattedData> mappedData = new ArrayList<BPIFormattedData>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		String bpih_tran_date   =  "";
		String bpih_file_name   =  "";
		if(bpihRec!=null) {
			if(bpihRec.getTransfer_date()!=null) {
				bpih_tran_date = sdf.format(bpihRec.getTransfer_date());
			}
			if(CommonUtil.isSet(bpihRec.getFilename())) {
				bpih_file_name =bpihRec.getFilename();
			}
		}
		while(itr.hasNext()){
			BPI bpi  = itr.next();
			BPIFormattedData bpiFormattedData = new BPIFormattedData();
			
			if(CommonUtil.isSet(bpi.getUrn())){
				   bpiFormattedData.setUrn(bpi.getUrn());
				}
				if(CommonUtil.isSet(bpi.getBank_acct_id())){
				   bpiFormattedData.setBank_acct_id(bpi.getBank_acct_id());
				}
				if(CommonUtil.isSet(bpi.getIfsc_code())){
				   bpiFormattedData.setIfsc_code(bpi.getIfsc_code());
				}
				if(CommonUtil.isSet(bpi.getBen_bank_account_num())){
				   bpiFormattedData.setBen_bank_account_num(bpi.getBen_bank_account_num());
				}
				if(CommonUtil.isSet(bpi.getBeneficiary_name())){
				   bpiFormattedData.setBeneficiary_name(bpi.getBeneficiary_name());
				}
				if(bpi.getTransfer_type()!=null){
				   bpiFormattedData.setTransfer_type(bpi.getTransfer_type());
				}
				if(bpi.getTran_amt_dr_cr_ind()!=null){
				   bpiFormattedData.setTran_amt_dr_cr_ind(bpi.getTran_amt_dr_cr_ind());
				}
				if(bpi.getTran_amt()!=null){
				   bpiFormattedData.setTran_amt(bpi.getTran_amt());
				}
				if(bpi.getPayment_amt_dr_cr_ind()!=null){
				   bpiFormattedData.setPayment_amt_dr_cr_ind(bpi.getPayment_amt_dr_cr_ind());
				}
				if(bpi.getPayment_amt()!=null){
				   bpiFormattedData.setPayment_amt(bpi.getPayment_amt());
				}
				if(bpi.getAdj_amt_dr_cr_ind()!=null){
				   bpiFormattedData.setAdj_amt_dr_cr_ind(bpi.getAdj_amt_dr_cr_ind());
				}
				if(bpi.getAdj_amt()!=null){
				   bpiFormattedData.setAdj_amt(bpi.getAdj_amt());
				}
				   bpiFormattedData.setFinal_payout_amt(CommonUtil.getActualPayout(bpi.getPayment_amt(), bpi.getPayment_amt_dr_cr_ind()
						   , bpi.getAdj_amt_dr_cr_ind(),bpi.getAdj_amt()).doubleValue());
				if(CommonUtil.isSet(bpi.getEvent_id())){
				   bpiFormattedData.setEvent_id(bpi.getEvent_id());
				}
				if(CommonUtil.isSet(bpi.getInstn_id())){
				   bpiFormattedData.setInstn_id(bpi.getInstn_id());
				   bpiFormattedData.setInstn_name(CommonUtil.getMerchant_Name(bpi.getInstn_id()));
				}
				if(CommonUtil.isSet(bpi.getUser_id())){
				   bpiFormattedData.setUser_id(bpi.getUser_id());
				}
				if(CommonUtil.isSet(bpi.getFile_name())){
				   bpiFormattedData.setFile_name(bpi.getFile_name());
				}
				if(bpi.getStatus_flg()!=null){
				   bpiFormattedData.setStatus_flg(bpi.getStatus_flg());
				}
				if(bpi.getH2h_generation_ts()!=null){
				   bpiFormattedData.setH2h_generation_ts(sdf.format(bpi.getH2h_generation_ts()));
				}
				if(bpi.getH2h_response_ts()!=null){
				   bpiFormattedData.setH2h_response_ts(sdf.format(bpi.getH2h_response_ts()));
				}
				if(bpi.getMsg_mode()!=null){
				   bpiFormattedData.setMsg_mode(bpi.getMsg_mode());
				}
				if(bpi.getOpening_bal()!=null){
				   bpiFormattedData.setOpening_bal(bpi.getOpening_bal());
				}
				if(bpi.getOpening_bal_dr_cr_ind()!=null){
				   bpiFormattedData.setOpening_bal_dr_cr_ind(bpi.getOpening_bal_dr_cr_ind());
				}
				if(bpi.getClosing_bal()!=null){
				   bpiFormattedData.setClosing_bal(bpi.getClosing_bal());
				}
				if(bpi.getClosing_bal_dr_cr_ind()!=null){
				   bpiFormattedData.setClosing_bal_dr_cr_ind(bpi.getClosing_bal_dr_cr_ind());
				}
				if(CommonUtil.isSet(bpi.getBank_consumer_id())){
				   bpiFormattedData.setBank_consumer_id(bpi.getBank_consumer_id());
				}
				if(CommonUtil.isSet(bpi.getBank_id())){
				   bpiFormattedData.setBank_id(bpi.getBank_id());
				}
				if(CommonUtil.isSet(bpi.getBank_account_number())){
				   bpiFormattedData.setBank_account_number(bpi.getBank_account_number());
				}
				if(CommonUtil.isSet(bpi.getBene_code())){
				   bpiFormattedData.setBene_code(bpi.getBene_code());
				}
				if(CommonUtil.isSet(bpi.getRemarks())){
				   bpiFormattedData.setRemarks(bpi.getRemarks());
				}
				if(bpi.getPayout_for_date()!=null){
				   bpiFormattedData.setPayout_for_date(sdf.format(bpi.getPayout_for_date()));
				}
				if(CommonUtil.isSet(bpi.getMerchant_payout_reference())){
				   bpiFormattedData.setMerchant_payout_reference(bpi.getMerchant_payout_reference());
				}
				if(CommonUtil.isSet(bpi.getBank_reference())){
				   bpiFormattedData.setBank_reference(bpi.getBank_reference());
				}
				if(CommonUtil.isSet(bpi.getReference_1())){
				   bpiFormattedData.setReference_1(bpi.getReference_1());
				}
				if(CommonUtil.isSet(bpi.getReference_2())){
				   bpiFormattedData.setReference_2(bpi.getReference_2());
				}
				if(CommonUtil.isSet(bpi.getReference_3())){
				   bpiFormattedData.setReference_3(bpi.getReference_3());
				}
				if(CommonUtil.isSet(bpi.getReference_4())){
				   bpiFormattedData.setReference_4(bpi.getReference_4());
				}
				if(CommonUtil.isSet(bpi.getReference_5())){
				   bpiFormattedData.setReference_5(bpi.getReference_5());
				}
				if(CommonUtil.isSet(bpi.getBank_resp_code())){
				   bpiFormattedData.setBank_resp_code(bpi.getBank_resp_code());
				}
				if(CommonUtil.isSet(bpi.getBank_resp_msg())){
				   bpiFormattedData.setBank_resp_msg(bpi.getBank_resp_msg());
				}
				if(CommonUtil.isSet(bpi.getBank_urn())){
				   bpiFormattedData.setBank_urn(bpi.getBank_urn());
				}
				if(bpi.getMod_count()!=null){
				   bpiFormattedData.setMod_count(bpi.getMod_count());
				}
				if(CommonUtil.isSet(bpi.getCreated_by())){
				   bpiFormattedData.setCreated_by(bpi.getCreated_by());
				}
				if(bpi.getCreated_at()!=null){
				   bpiFormattedData.setCreated_at(sdf.format(bpi.getCreated_at()));
				}
				if(CommonUtil.isSet(bpi.getLast_edited_by())){
				   bpiFormattedData.setLast_edited_by(bpi.getLast_edited_by());
				}
				if(bpi.getLast_edited_at()!=null){
				   bpiFormattedData.setLast_edited_at(sdf.format(bpi.getLast_edited_at()));
				}
				if(CommonUtil.isSet(bpi.getRecon_done_flag())){
				   bpiFormattedData.setRecon_done_flag(bpi.getRecon_done_flag());
				}
				if(CommonUtil.isSet(bpi.getRecon_details())){
				   bpiFormattedData.setRecon_details(bpi.getRecon_details());
				}
				bpiFormattedData.setBpih_date(bpih_tran_date);
				bpiFormattedData.setBpih_file(bpih_file_name);
			mappedData.add(bpiFormattedData);
		}
		return mappedData;
	}
	
	public static EXT_PAYMENT_INFO_FILE fetchEPIFRec(String urn, PortalSession portalSession) throws PortalException{
		
		Query query = portalSession.getCoreSession().createQuery("from EXT_PAYMENT_INFO_FILE where urn = :urn")
				.setParameter("urn", urn);
		@SuppressWarnings("unchecked")
		ArrayList<EXT_PAYMENT_INFO_FILE> epifRecs = (ArrayList<EXT_PAYMENT_INFO_FILE>) query.list();
		log.info("bpi recs "+epifRecs.toString());
		if(epifRecs==null || epifRecs.size()==0){
			throw new PortalException(PortalException.INVALID_URN);
		}
		EXT_PAYMENT_INFO_FILE epifRec = epifRecs.iterator().next();
		log.info("bpi rec"+epifRec.toString());
		return epifRec;
	}

}

package com.fonepaisa.portal.common;

import java.sql.Blob;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;

import com.fonepaisa.portal.db.core.PMETNew;
import com.fonepaisa.portal.dto.inquiry.HoldReleaseTransactionDTO;
import com.fonepaisa.portal.dto.process.PMETFetchData;
import com.fonepaisa.portal.exception.PortalException;

public class HoldReleaseTransactionUtil {
	static Logger log = Logger.getLogger(HoldReleaseTransactionUtil.class.getName());
	
     
	    public static ArrayList<PMETNew> fetchPayoutTransaction(PortalSession portalSession, 
	    		HoldReleaseTransactionDTO request) throws PortalException {
		List<Character> payout_flag_list = CommonUtil.splitStringOnDelimiterAndReturnChar(Constants.UNSETTLED_FLAG_LIST, Constants.COMMA_DELIMITER);
	  
		
        StringBuffer hbmQuery =  new StringBuffer("from PMETNew where 1=1");
        
        Query query;
        if(CommonUtil.isSet(request.getPayment_reference())){
        	
        	hbmQuery.append(" and payment_reference= :payment_reference");
        }
        if(request.getAmount()!=null){
        	
        	hbmQuery.append(" and invoice_amt >= :amount ");
        }
        if(CommonUtil.isSet(request.getTran_start_date())){      
        	
        	hbmQuery.append(" and payment_date >= TO_DATE(:start_date,'YYYY-MM-DD HH24:MI:SS') ");
        }
        if(CommonUtil.isSet(request.getTran_end_date())) {
        	hbmQuery.append(" and payment_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ");
            
        }
        if(request.getStatus_flg()==Constants.HOLD){
        	
        	hbmQuery.append(" and payout_flg in (:payout_flag_list) ");
        }
        if(request.getStatus_flg()==Constants.RELEASE){
        	
        	hbmQuery.append(" and payout_flg = :hold ");
        }
        if(CommonUtil.isSet(request.getMerch_id())){
        	
        	hbmQuery.append(" and merchant_id = :merch_id ");
        	if (CommonUtil.isSet(request.getLast_index())){
    			hbmQuery.append(" and payment_reference < :last_index ");
    		}
        	hbmQuery.append(" order by payment_reference desc ");
         	
        }
    	
         query=portalSession.getCoreSession().createQuery(hbmQuery.toString());
        
         if(CommonUtil.isSet(request.getMerch_id())) {
        	
        	 query.setParameter("merch_id", request.getMerch_id());
        	 	 // .setParameter("number_of_record",new Long(InquireConstants.MAX_RECORDS_FETCH));
        }
    	 if (CommonUtil.isSet(request.getLast_index())){
    		 query.setParameter("last_index",request.getLast_index());
 		}

        if(request.getStatus_flg()==Constants.HOLD){
        	
        	query.setParameterList("payout_flag_list", payout_flag_list);
        }
        if(request.getStatus_flg()==Constants.RELEASE) {
        	
        	query.setParameter("hold", Constants.HOLD);
        }
        if(CommonUtil.isSet(request.getPayment_reference())) {
        	
        	query.setParameter("payment_reference",request.getPayment_reference());
        }
        if(request.getAmount()!=null){
        	
        	query.setParameter("amount", request.getAmount());
        }
        if(CommonUtil.isSet(request.getTran_start_date())){      
        	
        	query.setParameter("start_date", request.getTran_start_date());
        	  }
        if(CommonUtil.isSet(request.getTran_end_date())) {
        	query.setParameter("end_date", request.getTran_end_date());
            
        }
    	query.setMaxResults(InquireConstants.MAX_RECORDS_FETCH);
    	
		@SuppressWarnings("unchecked")
		List<PMETNew> resultList = query.list();
		request.setMore_exists(Constants.NO);
		if(resultList == null || resultList.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		
		if (resultList != null && resultList.size() > 0){
            
			if (resultList.size() == InquireConstants.MAX_RECORDS_FETCH){
                request.setMore_exists(Constants.YES);
               /* for(int i=0;i<resultList.size();i++){
                	PMETNew pmet=new PMETNew();
                	request.setLast_index(pmet.getPayment_reference());
                }*/
               request.setLast_index(resultList.get(InquireConstants.MAX_RECORDS_FETCH-1).getPayment_reference());
        			   }
          
         }
		log.debug(resultList.toString());
		return (ArrayList<PMETNew>) resultList;
       
		
	}



	public static ArrayList<PMETFetchData> mapFetchData(ArrayList<PMETNew> pmetResult, PortalSession portalSession) {
		Iterator<PMETNew> itr = pmetResult.iterator();
		ArrayList<PMETFetchData> mappedData = new ArrayList<PMETFetchData>();
		
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT); 
		while(itr.hasNext()){
		PMETNew pmet = itr.next();
		PMETFetchData pmetdata =new PMETFetchData();
		Blob blob_data = pmet.getAddnl_info();
		byte bMessage[] = null;
		if(blob_data != null){
			try {
				bMessage = blob_data.getBytes(1,(int)blob_data.length());
			} catch (SQLException e) {
				log.info(LoggerUtil.getStackTrace(e, portalSession));
				e.printStackTrace();
			}
			
			pmetdata.setAddnl_info(new String(bMessage));
			
		}
		if(CommonUtil.isSet(pmet.getConsumer_id())){
			pmetdata.setConsumer_id(pmet.getConsumer_id());
		}
		if(CommonUtil.isSet(pmet.getPayment_reference())){
			pmetdata.setPayment_reference(pmet.getPayment_reference());
		}
		if(CommonUtil.isSet(pmet.getCustomer_ref())){
			pmetdata.setCustomer_ref(pmet.getCustomer_ref());
		}
		if(CommonUtil.isSet(pmet.getCreated_by())){
			pmetdata.setCreated_by(pmet.getCreated_by());
		}
		if(CommonUtil.isSet(pmet.getDev_id())) {
			pmetdata.setDev_id(pmet.getDev_id());
		}
		if(CommonUtil.isSet(pmet.getEscrow_bank_acct())) {
			pmetdata.setEscrow_bank_acct(pmet.getEscrow_bank_acct());
		}
		if(CommonUtil.isSet(pmet.getHold_rel_remarks())) {
			pmetdata.setHold_rel_remarks(pmet.getHold_rel_remarks());
		}
		if(CommonUtil.isSet(pmet.getInstn_id())){
			pmetdata.setInstn_id(pmet.getInstn_id());
		}
		if(CommonUtil.isSet(pmet.getInvoice_id())) {
			pmetdata.setInvoice_id(pmet.getInvoice_id());
		}
		if(CommonUtil.isSet(pmet.getLast_edited_by())) {
			pmetdata.setLast_edited_by(pmet.getLast_edited_by());
		}
		if(CommonUtil.isSet(pmet.getMerchant_id())) {
			pmetdata.setMerchant_id(pmet.getMerchant_id());
		}
		if(CommonUtil.isSet(pmet.getOper_acct_dtl())) {
			pmetdata.setOper_acct_dtl(pmet.getOper_acct_dtl());
		}
		if(CommonUtil.isSet(pmet.getOriginal_reference())) {
			pmetdata.setOriginal_reference(pmet.getOriginal_reference());
		}
		if(pmet.getPayout_done_date()!=null) {
			pmetdata.setPayout_done_date(sdf.format(pmet.getPayout_done_date()));
		}
		if(CommonUtil.isSet(pmet.getPayout_reference())) {
			pmetdata.setPayout_reference(pmet.getPayout_reference());
		}
		if(CommonUtil.isSet(pmet.getRemarks())) {
			pmetdata.setRemarks(pmet.getRemarks());
		}
		if(CommonUtil.isSet(pmet.getStore_id())) {
			pmetdata.setStore_id(pmet.getStore_id());
		}
		if(CommonUtil.isSet(pmet.getTax_amt())) {
			pmetdata.setTax_amt(pmet.getTax_amt());
		}
		if(CommonUtil.isSet(pmet.getTdr())) {
			pmetdata.setTdr(pmet.getTdr());
		}
		if(CommonUtil.isSet(pmet.getUser_id())) {
			pmetdata.setUser_id(pmet.getUser_id());
		}
		if(pmet.getPayment_date()!=null) {
			pmetdata.setPayment_date(sdf.format(pmet.getPayment_date()));
		}
		if(pmet.getChrg_appl_mthd()!=null){
			pmetdata.setChrg_appl_mthd(pmet.getChrg_appl_mthd());
		}
		if(pmet.getCreated_at()!=null) {
			pmetdata.setCreated_at(sdf.format(pmet.getCreated_at()));
		}
		if(pmet.getDr_cr_ind()!=null) {
			pmetdata.setDr_cr_ind(pmet.getDr_cr_ind());
		}
		if(pmet.getLast_edited_at()!=null) {
			pmetdata.setLast_edited_at(sdf.format(pmet.getLast_edited_at()));
		}
		if(pmet.getPayout_flg()!=null) {
			pmetdata.setPayout_flg(pmet.getPayout_flg());
		}
		if(pmet.getInvoice_amt()!=null) {
			pmetdata.setInvoice_amt(pmet.getInvoice_amt());
		}
		if(pmet.getMod_count()!=null) {
			pmetdata.setMod_count(pmet.getMod_count());
		}
		if(pmet.getSubvent_amt()!=null) {
			pmetdata.setSubvent_amt(pmet.getSubvent_amt());
		}
		if(pmet.getOrig_invoice_amt()!=null) {
			pmetdata.setOrig_invoice_amt(pmet.getOrig_invoice_amt());
		}
		if(pmet.getMerchant_payout_amt()!=null) {
			pmetdata.setMerchant_payout_amt(pmet.getMerchant_payout_amt());
		}
		mappedData.add(pmetdata);
		}
		return mappedData;
	}

}

package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Blob;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.JSONObject;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.EEB;
import com.fonepaisa.portal.dto.inquiry.EEBFormattedData;
import com.fonepaisa.portal.exception.PortalException;

public class EEBUtil {
	
	static Logger log = Logger.getLogger(EEBUtil.class);
	
	@SuppressWarnings("unchecked")
	public static List<EEB> fetchEEBTranReqs(PortalSession portalSession,String entityId,
			String entityType,String fromDate,String endDate) throws PortalException{
		
		String hbmQuery=  "";
		hbmQuery += " 1 = 1 ";
		
		if(CommonUtil.isSet(entityId)){
			hbmQuery += " and entity_id = :entityId ";
		}
		if(CommonUtil.isSet(entityType)){
			hbmQuery += " and entity_type = :entityType ";
		}
		if (CommonUtil.isSet(fromDate)){
			hbmQuery+=" and to_date >= TO_DATE(:from_date,'YYYY-MM-DD') ";	
		}
		if (CommonUtil.isSet(endDate)){
			hbmQuery+=" and from_date <= TO_DATE(:end_date,'YYYY-MM-DD') ";	
		}
		Query query =  portalSession.getCoreSession().createQuery(" from EEB where "+hbmQuery
				+" order by from_date asc");
		
		if(CommonUtil.isSet(entityId)){
			query.setParameter("entityId", entityId);
		}
		if(CommonUtil.isSet(entityType)){
			query.setParameter("entityType", entityType.charAt(0));
		}
		if (CommonUtil.isSet(fromDate)){
			query.setParameter("from_date", fromDate);
		}
		if (CommonUtil.isSet(endDate)){
			query.setParameter("end_date", endDate);
		}
		log.info("query "+query.getQueryString());
		List<EEB> resultList = query.list();
		if(resultList == null || resultList.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		return resultList;
	}
	public static ArrayList<EEBFormattedData> mapFetchData(ArrayList<EEB> eebReqs, PortalSession portalSession,
			String fromDate,String endDate) throws PortalException {
		Iterator<EEB> itr = eebReqs.iterator();
		ArrayList<EEBFormattedData> mappedData = new ArrayList<EEBFormattedData>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_RESP_FORMAT);
		DateFormat formatter = new SimpleDateFormat(Constants.DATE_REQ_FORMAT);
		Date fromForDate     = null;
		Date endForDate      = null;
		Double prevClosingBal = 0.0;
		Character prevClosingBalCrDrInd = Constants.CR_IND;
		Calendar cal = Calendar.getInstance();
		if(CommonUtil.isSet(fromDate)) {				
			try{
				fromForDate = formatter.parse(fromDate);
				if(eebReqs.get(0).getFrom_date().compareTo(fromForDate)<0) {
					if(eebReqs.get(0).getClosing_bal()!=null) {
						prevClosingBal        = eebReqs.get(0).getClosing_bal();
					}
					if(eebReqs.get(0).getClosing_bal_dr_cr_ind()!=null) {
						prevClosingBalCrDrInd = eebReqs.get(0).getClosing_bal_dr_cr_ind();
					}
				}else {
					BigDecimal closingBal; 
					if(eebReqs.get(0).getClosing_bal()!=null) {
						closingBal = new BigDecimal(eebReqs.get(0).getClosing_bal());
					}else {
						closingBal = CommonUtil.initAmount();
					}
					if(eebReqs.get(0).getClosing_bal_dr_cr_ind()!=null) {
						if(eebReqs.get(0).getClosing_bal_dr_cr_ind().toString().equals(Constants.DR_IND)){
							closingBal = closingBal.multiply(new BigDecimal(-1));
						}
					}

					BigDecimal cr_amt;
					if(eebReqs.get(0).getTot_cr_amt()!=null) {
						cr_amt = new BigDecimal(eebReqs.get(0).getTot_cr_amt());
					}else {
						cr_amt = CommonUtil.initAmount();
					}
					
					BigDecimal dr_amt;   
					if(eebReqs.get(0).getTot_dr_amt()!=null) {
						dr_amt = new BigDecimal(eebReqs.get(0).getTot_dr_amt());
					}else {
						dr_amt = CommonUtil.initAmount();
					}
					
					BigDecimal openingBal  = closingBal.subtract(cr_amt);
					openingBal 			   = openingBal.add(dr_amt);
					openingBal 			   = openingBal.setScale(2, RoundingMode.HALF_UP);
					log.debug("opening bal after cal"+openingBal);
					if(openingBal.compareTo(CommonUtil.initAmount())<0) {
						prevClosingBal = Math.abs(openingBal.doubleValue());
						prevClosingBalCrDrInd = Constants.DR_IND;
					}else {
						prevClosingBal = openingBal.doubleValue();
						prevClosingBalCrDrInd = Constants.CR_IND;
					}
				}
			}catch(Exception e){
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				throw new PortalException(PortalException.FROM_DATE_INVALID);
			}
		}else {
			log.error("no from date so populating default values");
			fromForDate = eebReqs.get(0).getFrom_date();
		}
		if(CommonUtil.isSet(endDate)) {
			try{
				endForDate = formatter.parse(endDate);
			}catch(Exception e){
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				throw new PortalException(PortalException.FROM_DATE_INVALID);
			}
		}else {
			log.error("no end date so populating default values");
			endForDate = eebReqs.get(eebReqs.size()-1).getTo_date();
		}
		
		while(itr.hasNext()){
			EEB eeb  = itr.next();
			Date objFromDate = eeb.getFrom_date();
			Date objEndDate = eeb.getTo_date();
			Date dateObj    = objFromDate;

			Double payout_amt     = 0.0;
			Double payout_rev_amt = 0.0;
			Double cr_adv_amt 	  = 0.0;
			Double cshin_amt  = 0.0;
			Double dr_adv_amt 	  = 0.0;
			Double adv_diff_amt   = 0.0;
			try{
				JSONObject obj = null;
				Blob blob_data = (Blob)eeb.getAddnl_info();
				byte[] bMessage = blob_data.getBytes(1,(int)blob_data.length());
				log.info(new String(bMessage));
				obj = new JSONObject(new String(bMessage));
				if(obj.has(Constants.PAYOUT_KEY)) {
					payout_amt = CommonUtil.getDoubleFromJsonObj(obj.get(Constants.PAYOUT_KEY));
				}
				if(obj.has(Constants.PAYOUT_REV_KEY)) {
					payout_rev_amt = CommonUtil.getDoubleFromJsonObj(obj.get(Constants.PAYOUT_REV_KEY));
				}
				if(obj.has(Constants.CREDIT_ADVICE_KEY)) {
					cr_adv_amt = CommonUtil.getDoubleFromJsonObj(obj.get(Constants.CREDIT_ADVICE_KEY));
				}
				if(obj.has(AATMAConstants.CASH_IN)) {
					cshin_amt = CommonUtil.getDoubleFromJsonObj(obj.get(AATMAConstants.CASH_IN));
				}
				if(obj.has(Constants.DEBIT_ADVICE_KEY)) {
					dr_adv_amt = CommonUtil.getDoubleFromJsonObj(obj.get(Constants.DEBIT_ADVICE_KEY));
				}
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
			}
			BigDecimal cr_adv = new BigDecimal(cr_adv_amt);
			BigDecimal dr_adv = new BigDecimal(dr_adv_amt);
			BigDecimal cshin = new BigDecimal(cshin_amt);
			BigDecimal tot_crds = cr_adv.add(cshin);
			BigDecimal diff_adv = tot_crds.subtract(dr_adv);
			diff_adv = diff_adv.setScale(2, RoundingMode.HALF_UP);
			adv_diff_amt = diff_adv.doubleValue();

			
			while(dateObj.compareTo(objEndDate)<=0) {
				if(dateObj.compareTo(endForDate)>0) {
					break;
				}
				if(dateObj.compareTo(fromForDate)<0) {
					cal.setTime(dateObj);
					cal.add(Calendar.DATE, 1);
					dateObj = cal.getTime();
					continue;
				}
				EEBFormattedData eebFormattedData = new EEBFormattedData();
				if(CommonUtil.isSet(eeb.getEntity_id())){
					eebFormattedData.setEntity_id(eeb.getEntity_id());
				}
				if(eeb.getEntity_type()!=null){
					eebFormattedData.setEntity_type(eeb.getEntity_type());
				}

				if(objFromDate.compareTo(dateObj)==0) {
					if(eeb.getTot_cr_amt()!=null){
						eebFormattedData.setTot_cr_amt(eeb.getTot_cr_amt());
					}
					if(eeb.getTot_dr_amt()!=null){
						eebFormattedData.setTot_dr_amt(eeb.getTot_dr_amt());
					}
					if(eeb.getClosing_bal()!=null){
						eebFormattedData.setClosing_bal(eeb.getClosing_bal());
					}
					if(eeb.getClosing_bal_dr_cr_ind()!=null){
						eebFormattedData.setClosing_bal_dr_cr_ind(eeb.getClosing_bal_dr_cr_ind());
					}
					eebFormattedData.setOpening_bal(prevClosingBal);
					eebFormattedData.setOpening_bal_dr_cr_ind(prevClosingBalCrDrInd);
					eebFormattedData.setPayout_amt(payout_amt);
					eebFormattedData.setPayout_rev_amt(payout_rev_amt);
					eebFormattedData.setCr_adv_amt(cr_adv_amt);
					eebFormattedData.setDr_adv_amt(dr_adv_amt);
					eebFormattedData.setAdv_diff_amt(adv_diff_amt);
				}else {
					if(eeb.getClosing_bal()!=null){
						eebFormattedData.setClosing_bal(eeb.getClosing_bal());
						eebFormattedData.setOpening_bal(eeb.getClosing_bal());
					}
					if(eeb.getClosing_bal_dr_cr_ind()!=null){
						eebFormattedData.setClosing_bal_dr_cr_ind(eeb.getClosing_bal_dr_cr_ind());
						eebFormattedData.setOpening_bal_dr_cr_ind(eeb.getClosing_bal_dr_cr_ind());
					}
					eebFormattedData.setPayout_amt(0.0);
					eebFormattedData.setPayout_rev_amt(0.0);
					eebFormattedData.setCr_adv_amt(0.0);
					eebFormattedData.setDr_adv_amt(0.0);
					eebFormattedData.setAdv_diff_amt(0.0);
				}
				eebFormattedData.setDate(sdf.format(dateObj));
				if(CommonUtil.isSet(eeb.getCreated_by())){
					eebFormattedData.setCreated_by(eeb.getCreated_by());
				}
				if(CommonUtil.isSet(eeb.getLast_edited_by())){
					eebFormattedData.setLast_edited_by(eeb.getLast_edited_by());
				}
				if(eeb.getCreated_at()!=null) {
					eebFormattedData.setCreated_at(sdf.format(eeb.getCreated_at()));
				}
				if(eeb.getLast_edited_at()!=null) {
					eebFormattedData.setLast_edited_at(sdf.format(eeb.getLast_edited_at()));
				}
				log.debug("data being added "+eebFormattedData.toString());
				mappedData.add(eebFormattedData);
				cal.setTime(dateObj);
				cal.add(Calendar.DATE, 1);
				dateObj = cal.getTime();
			}
			
			if(eeb.getClosing_bal()!=null){
				prevClosingBal    = eeb.getClosing_bal();
	        }else {
	            prevClosingBal 	  =  0.0;
	        }
			if(eeb.getClosing_bal_dr_cr_ind()!=null) {
				prevClosingBalCrDrInd   = eeb.getClosing_bal_dr_cr_ind();
			}else {
				prevClosingBalCrDrInd = Constants.CR_IND;
			}
			
		}
		return mappedData;
	}

}

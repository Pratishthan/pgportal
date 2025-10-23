package com.fonepaisa.portal.impl.inquiry;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FAMPUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PMETUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.AccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.AggMerchantDetailsData;
import com.fonepaisa.portal.dto.inquiry.AggMerchantDetailsFetchDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantOnBoardingDetails;
import com.fonepaisa.portal.dto.inquiry.MerchatTranVolumeData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class AggMerchantDetailsFetchImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(AggMerchantDetailsFetchImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.AGGREGATOR_MERCHANTS_DETAILS;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		AggMerchantDetailsFetchDTO request = (AggMerchantDetailsFetchDTO)ioMsg;
		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
		MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		HashMap<String, MerchantOnBoardingDetails> merchDetailsTempObj = new HashMap<String,MerchantOnBoardingDetails>();
		HashMap<String, AggMerchantDetailsData> merchDetailsFinaLObj = new HashMap<String,AggMerchantDetailsData>();
		AggMerchantDetailsFetchDTO request = (AggMerchantDetailsFetchDTO)ioMsg;
		String merchantIdList = "";
		ArrayList<MerchantOnBoardingDetails> merchList; 
		try {
			log.debug("fetching merchants under "+merchantIdList);
			merchantIdList = MerchantUtil.fetchMerchantsUnderThisAgg(portalSession,request.getMerchant_id());
			String[] merchantListArr = merchantIdList.split(Pattern.quote(Constants.COMMA_DELIMITER));
			for(int i=0;i<merchantListArr.length;i++) {
				merchDetailsTempObj.put(merchantListArr[i], null);
			}
			log.debug("fetching merchants under "+request.getMerchant_id()+" are "+merchantIdList);
			merchList = MerchantUtil.fetchMerchantDetails(portalSession, merchantIdList+Constants.COMMA_DELIMITER+request.getMerchant_id());
		}catch(PortalException e) {
			if(e.getMessage().equals(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA)) {
				merchantIdList = request.getMerchant_id();
				merchList = MerchantUtil.fetchMerchantDetails(portalSession, merchantIdList);
				merchDetailsTempObj.put(merchantIdList, null);
				log.debug("no sub merchants so searching for this merchant itself");
			}else {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				throw e;
			}
		}
		
		log.debug("merchant details populate");
		Iterator<MerchantOnBoardingDetails> itr = merchList.iterator();
		while(itr.hasNext()) {
			MerchantOnBoardingDetails merchOnbObj = itr.next();
			if(merchDetailsTempObj.containsKey(merchOnbObj.getMerchant_id())) {
				merchDetailsTempObj.put(merchOnbObj.getMerchant_id(), merchOnbObj);
			}
			if(merchOnbObj.getMerchant_id().equals(request.getMerchant_id())) {
				request.setName(merchOnbObj.getMerchant_name());
				request.setSales_person(merchOnbObj.getSales_person());
				request.setOnboarding_date(merchOnbObj.getOnboarding_date());
			}
		}
		log.debug("merch details populated");
		log.debug("fetch Todays tran data");

		SimpleDateFormat dbDf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
		Iterator<MerchatTranVolumeData> volItr; 
		Date curDate          = new Date(); 
		
		//if a new product is added a new function for today has to be added 
		ArrayList<MerchatTranVolumeData> todaysPaymentVolume = PMETUtil.fetchPaymentVolumeDataForDateRange(portalSession, merchantIdList, dbDf.format(CommonUtil.setDateStart(curDate)),
				dbDf.format(CommonUtil.setDateEnd(curDate)));
		volItr = todaysPaymentVolume.iterator();
		BigDecimal todaysSum = CommonUtil.initAmount();
		BigDecimal todaysTax = CommonUtil.initAmount();
		BigDecimal todaysTdr = CommonUtil.initAmount();
		BigInteger todaysCount = new BigInteger("0");
		while(volItr.hasNext()) {
			MerchatTranVolumeData merchVolObj = volItr.next();
			if(merchDetailsTempObj.containsKey(merchVolObj.getMerchant_id())) {
				log.debug("merchant details in temp exists so adding in final object for "+merchVolObj.getMerchant_id());
				AggMerchantDetailsData merchDetails = populateMerchdetailsToAggObj(merchDetailsTempObj.get(merchVolObj.getMerchant_id()));
				merchDetails.setTot_cnt_today(merchVolObj.getCount());
				merchDetails.setTot_vol_today(merchVolObj.getSum());
				merchDetails.setTot_tdr_today(merchVolObj.getTdr_sum());
				merchDetails.setTot_tax_today(merchVolObj.getTax_sum());
				merchDetails.setProduct_id(merchVolObj.getProduct_id());
				todaysSum   = todaysSum.add(merchDetails.getTot_vol_today());
				todaysCount = todaysCount.add(merchDetails.getTot_cnt_today());
				todaysTdr   = todaysTdr.add(merchDetails.getTot_tdr_today());
				todaysTax   = todaysTax.add(merchDetails.getTot_tax_today());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else {
				todaysSum   = todaysSum.add(merchVolObj.getSum());
				todaysCount = todaysCount.add(merchVolObj.getCount());
				todaysTdr   = todaysTdr.add(merchVolObj.getTdr_sum());
				todaysTax   = todaysTax.add(merchVolObj.getTax_sum());
				log.error("merchant id"+merchVolObj.getMerchant_id()+" not in the hashmap "+merchDetailsTempObj.toString()+" ");
			}
		}
		ArrayList<MerchatTranVolumeData> todaysAcctsPayableVolume = PaymentRequestUtil.fetchAcctsPayableVolumeDataForDateRange(portalSession, merchantIdList, dbDf.format(CommonUtil.setDateStart(curDate)),
				dbDf.format(CommonUtil.setDateEnd(curDate)));
		volItr = todaysAcctsPayableVolume.iterator();
		while(volItr.hasNext()) {
			MerchatTranVolumeData merchVolObj = volItr.next();
			if(merchDetailsTempObj.containsKey(merchVolObj.getMerchant_id())) {
				log.debug("merchant details in temp exists so adding in final object "+merchVolObj.getMerchant_id());
				AggMerchantDetailsData merchDetails = populateMerchdetailsToAggObj(merchDetailsTempObj.get(merchVolObj.getMerchant_id()));
				merchDetails.setTot_cnt_today(merchVolObj.getCount());
				merchDetails.setTot_vol_today(merchVolObj.getSum());
				merchDetails.setTot_tdr_today(merchVolObj.getTdr_sum());
				merchDetails.setTot_tax_today(merchVolObj.getTax_sum());
				merchDetails.setProduct_id(merchVolObj.getProduct_id());
				todaysSum   = todaysSum.add(merchDetails.getTot_vol_today());
				todaysCount = todaysCount.add(merchDetails.getTot_cnt_today());
				todaysTdr   = todaysTdr.add(merchDetails.getTot_tdr_today());
				todaysTax   = todaysTax.add(merchDetails.getTot_tax_today());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else {
				todaysSum   = todaysSum.add(merchVolObj.getSum());
				todaysCount = todaysCount.add(merchVolObj.getCount());
				todaysTdr   = todaysTdr.add(merchVolObj.getTdr_sum());
				todaysTax   = todaysTax.add(merchVolObj.getTax_sum());
				log.error("merchant id"+merchVolObj.getMerchant_id()+" not in the hashmap "+merchDetailsTempObj.toString()+" ");
			}
		}
		log.debug("final length after day fetch "+merchDetailsFinaLObj.size());

		request.setAg_tot_cnt_today(todaysCount);
		request.setAg_tot_vol_today(todaysSum);
		request.setAg_tot_tdr_today(todaysTdr);
		request.setAg_tot_tax_today(todaysTax);

		log.debug("total sum for today "+todaysSum+" todays count "+todaysCount+" tdr "+todaysTdr+" tax"+todaysTax);
		Calendar cal = Calendar.getInstance();
		
		cal.setTime(curDate);
		cal.add(Calendar.DATE, -1);
		Date prevDate = cal.getTime();
		Long endPeriodId = CommonUtil.getPeriodId(prevDate);
		log.debug("end period id "+endPeriodId);

		cal.setFirstDayOfWeek(Calendar.MONDAY);
		cal.setTime(curDate);
		cal.set(Calendar.DAY_OF_WEEK,cal.getFirstDayOfWeek());
		Date weekStart = cal.getTime();
		Long weekStartPeriodId = CommonUtil.getPeriodId(weekStart);
		log.debug("week start period id "+weekStartPeriodId);

		cal.setTime(curDate);
		cal.set(Calendar.DAY_OF_MONTH,1);
		Date monthStart = cal.getTime();
		Long monthStartPeriodId = CommonUtil.getPeriodId(monthStart);
		log.debug("month start period id "+monthStartPeriodId);
		
		cal.setTime(curDate);
		if(cal.get(Calendar.MONTH)>=Calendar.MARCH) {
			cal.set(Calendar.MONTH,Calendar.MARCH);
		}else {
			cal.set(Calendar.MONTH,Calendar.MARCH);
			cal.add(Calendar.YEAR,-1);
		}
		cal.set(Calendar.DAY_OF_MONTH,1);
		Date yearStart = cal.getTime();
		Long yearStartPeriodId = CommonUtil.getPeriodId(yearStart);
		log.debug("month start period id "+yearStartPeriodId);

		log.debug("week data fetch");
		BigDecimal weeksSum = CommonUtil.initAmount();
		BigInteger weeksCount = new BigInteger("0");
		BigDecimal weeksTax = CommonUtil.initAmount();
		BigDecimal weeksTdr = CommonUtil.initAmount();
		ArrayList<MerchatTranVolumeData> thisWeekVolume = FAMPUtil.fetchVolumeForPeriodRange(portalSession, weekStartPeriodId,
				endPeriodId, null, merchantIdList);
		volItr = thisWeekVolume.iterator();
		while(volItr.hasNext()) {
			MerchatTranVolumeData merchVolObj = volItr.next();
			if(merchDetailsFinaLObj.containsKey(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id())) {
				log.debug("exists in final obj so adding week data "+merchVolObj.getMerchant_id());
				AggMerchantDetailsData merchDetails = merchDetailsFinaLObj.get(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id());
				BigInteger totCnt = merchDetails.getTot_cnt_today().add(merchVolObj.getCount()); 
				BigDecimal sum    = merchDetails.getTot_vol_today().add(merchVolObj.getSum()); 
				BigDecimal tdr_sum= merchDetails.getTot_tdr_today().add(merchVolObj.getTdr_sum()); 
				BigDecimal tax_sum= merchDetails.getTot_tax_today().add(merchVolObj.getTax_sum());
				merchDetails.setTot_tdr_week(tdr_sum);
				merchDetails.setTot_tax_week(tax_sum);
				merchDetails.setTot_cnt_week(totCnt);
				merchDetails.setTot_vol_week(sum);
				weeksSum   = weeksSum.add(merchDetails.getTot_vol_week());
				weeksCount = weeksCount.add(merchDetails.getTot_cnt_week());
				weeksTdr   = weeksTdr.add(merchDetails.getTot_tdr_week());
				weeksTax   = weeksTax.add(merchDetails.getTot_tax_week());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else if(merchDetailsTempObj.containsKey(merchVolObj.getMerchant_id())) {
				log.debug("exists in temp obj so adding week data "+merchVolObj.getMerchant_id());
				AggMerchantDetailsData merchDetails = populateMerchdetailsToAggObj(merchDetailsTempObj.get(merchVolObj.getMerchant_id()));
				merchDetails.setTot_cnt_week(merchVolObj.getCount());
				merchDetails.setTot_vol_week(merchVolObj.getSum());
				merchDetails.setProduct_id(merchVolObj.getProduct_id());
				weeksSum   = weeksSum.add(merchDetails.getTot_vol_week());
				weeksCount = weeksCount.add(merchDetails.getTot_cnt_week());
				weeksTdr   = weeksTdr.add(merchDetails.getTot_tdr_week());
				weeksTax   = weeksTax.add(merchDetails.getTot_tax_week());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else {
				weeksSum   = weeksSum.add(merchVolObj.getSum());
				weeksCount = weeksCount.add(merchVolObj.getCount());
				weeksTdr   = weeksTdr.add(merchVolObj.getTdr_sum());
				weeksTax   = weeksTax.add(merchVolObj.getTax_sum());
				log.error("merchant id"+merchVolObj.getMerchant_id()+" not in the hashmap "+merchDetailsTempObj.toString()+" ");
			}
		}
		request.setAg_tot_cnt_week(weeksCount);
		request.setAg_tot_vol_week(weeksSum);
		request.setAg_tot_tdr_week(weeksTdr);
		request.setAg_tot_tax_week(weeksTax);

		log.debug("total sum for week "+weeksSum+" week count "+weeksCount+" tdr "+weeksTdr+" tax"+weeksTax);

		log.debug("final length after week fetch "+merchDetailsFinaLObj.size());
		
		log.debug("month data fetch");
		BigDecimal monthSum = CommonUtil.initAmount();
		BigInteger monthCount = new BigInteger("0");
		BigDecimal monthTax = CommonUtil.initAmount();
		BigDecimal monthTdr = CommonUtil.initAmount();

		ArrayList<MerchatTranVolumeData> thisMonthVolume = FAMPUtil.fetchVolumeForPeriodRange(portalSession, monthStartPeriodId,
				endPeriodId, null, merchantIdList);
		volItr = thisMonthVolume.iterator();
		while(volItr.hasNext()) {
			MerchatTranVolumeData merchVolObj = volItr.next();
			if(merchDetailsFinaLObj.containsKey(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id())) {
				log.debug("exists in final obj so adding month data "+merchVolObj.getMerchant_id());
				AggMerchantDetailsData merchDetails = merchDetailsFinaLObj.get(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id());
				BigInteger totCnt = merchDetails.getTot_cnt_today().add(merchVolObj.getCount()); 
				BigDecimal sum    = merchDetails.getTot_vol_today().add(merchVolObj.getSum()); 
				BigDecimal tdr_sum= merchDetails.getTot_tdr_today().add(merchVolObj.getTdr_sum()); 
				BigDecimal tax_sum= merchDetails.getTot_tax_today().add(merchVolObj.getTax_sum());
				merchDetails.setTot_cnt_month(totCnt);
				merchDetails.setTot_vol_month(sum);
				merchDetails.setTot_tdr_week(tdr_sum);
				merchDetails.setTot_tax_week(tax_sum);
				monthSum   = monthSum.add(merchDetails.getTot_vol_month());
				monthCount = monthCount.add(merchDetails.getTot_cnt_month());
				monthTdr   = monthTdr.add(merchDetails.getTot_tdr_month());
				monthTax   = monthTax.add(merchDetails.getTot_tax_month());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else if(merchDetailsTempObj.containsKey(merchVolObj.getMerchant_id())) {
				log.debug("exists in temp obj so adding month data "+merchVolObj.getMerchant_id());
				AggMerchantDetailsData merchDetails =populateMerchdetailsToAggObj(merchDetailsTempObj.get(merchVolObj.getMerchant_id()));
				merchDetails.setTot_cnt_month(merchVolObj.getCount());
				merchDetails.setTot_vol_month(merchVolObj.getSum());
				merchDetails.setProduct_id(merchVolObj.getProduct_id());
				monthSum   = monthSum.add(merchDetails.getTot_vol_month());
				monthCount = monthCount.add(merchDetails.getTot_cnt_month());
				monthTdr   = monthTdr.add(merchDetails.getTot_tdr_month());
				monthTax   = monthTax.add(merchDetails.getTot_tax_month());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else {
				monthSum   = monthSum.add(merchVolObj.getSum());
				monthCount = monthCount.add(merchVolObj.getCount());
				monthTdr   = monthTdr.add(merchVolObj.getTdr_sum());
				monthTax   = monthTax.add(merchVolObj.getTax_sum());
				
				log.error("merchant id"+merchVolObj.getMerchant_id()+" not in the hashmap "+merchDetailsTempObj.toString()+" ");
			}
		}
		request.setAg_tot_cnt_month(monthCount);
		request.setAg_tot_vol_month(monthSum);
		request.setAg_tot_tdr_month(monthTdr);
		request.setAg_tot_tax_month(monthTax);

		log.debug("total sum for month "+monthSum+" month count "+monthCount+" tdr "+monthTdr+" tax"+monthTax);
		log.debug("final length after month fetch "+merchDetailsFinaLObj.size());
		log.debug("year data fetch");
		BigDecimal yearSum = CommonUtil.initAmount();
		BigInteger yearCount = new BigInteger("0");
		BigDecimal yearTax = CommonUtil.initAmount();
		BigDecimal yearTdr = CommonUtil.initAmount();


		ArrayList<MerchatTranVolumeData> thisYearVolume = FAMPUtil.fetchVolumeForPeriodRange(portalSession, yearStartPeriodId,
				endPeriodId, null, merchantIdList);
		volItr = thisYearVolume.iterator();
		while(volItr.hasNext()) {
			MerchatTranVolumeData merchVolObj = volItr.next();
			if(merchDetailsFinaLObj.containsKey(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id())) {
				log.debug("exists in final obj so adding year data for "+merchVolObj.getMerchant_id());
				AggMerchantDetailsData merchDetails = merchDetailsFinaLObj.get(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id());
				BigInteger totCnt = merchDetails.getTot_cnt_today().add(merchVolObj.getCount()); 
				BigDecimal sum    = merchDetails.getTot_vol_today().add(merchVolObj.getSum());
				BigDecimal tdr_sum= merchDetails.getTot_tdr_today().add(merchVolObj.getTdr_sum()); 
				BigDecimal tax_sum= merchDetails.getTot_tax_today().add(merchVolObj.getTax_sum());
				merchDetails.setTot_cnt_year(totCnt);
				merchDetails.setTot_vol_year(sum);
				merchDetails.setTot_tdr_year(tdr_sum);
				merchDetails.setTot_tax_year(tax_sum);
				yearSum   = yearSum.add(merchDetails.getTot_vol_year());
				yearCount = yearCount.add(merchDetails.getTot_cnt_year());
				yearTdr   = yearTdr.add(merchDetails.getTot_tdr_year());
				yearTax   = yearTax.add(merchDetails.getTot_tax_year());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else if(merchDetailsTempObj.containsKey(merchVolObj.getMerchant_id())) {
				log.debug("exists in temp obj so adding month data for "+merchVolObj.getMerchant_id());
				AggMerchantDetailsData merchDetails = populateMerchdetailsToAggObj(merchDetailsTempObj.get(merchVolObj.getMerchant_id()));
				merchDetails.setTot_cnt_year(merchVolObj.getCount());
				merchDetails.setTot_vol_year(merchVolObj.getSum());
				merchDetails.setProduct_id(merchVolObj.getProduct_id());
				yearSum   = yearSum.add(merchDetails.getTot_vol_year());
				yearCount = yearCount.add(merchDetails.getTot_cnt_year());
				yearTdr   = yearTdr.add(merchDetails.getTot_tdr_year());
				yearTax   = yearTax.add(merchDetails.getTot_tax_year());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else {
				yearSum   = yearSum.add(merchVolObj.getSum());
				yearCount = yearCount.add(merchVolObj.getCount());
				yearTdr   = yearTdr.add(merchVolObj.getTdr_sum());
				yearTax   = yearTax.add(merchVolObj.getTax_sum());
				log.error("merchant id"+merchVolObj.getMerchant_id()+" not in the hashmap "+merchDetailsTempObj.toString()+" ");
			}
		}
		request.setAg_tot_cnt_year(yearCount);
		request.setAg_tot_vol_year(yearSum);
		request.setAg_tot_tdr_year(yearTdr);
		request.setAg_tot_tax_year(yearTax);

		log.debug("total sum for year "+yearSum+" year count "+yearCount+" tdr "+yearTdr+" tax"+yearTax);
		log.debug("final length after year fetch "+merchDetailsFinaLObj.size());
		log.debug("till now data fetch");
		BigDecimal tillDateSum = CommonUtil.initAmount();
		BigInteger tillDateCount = new BigInteger("0");
		BigDecimal tillDateTax = CommonUtil.initAmount();
		BigDecimal tillDateTdr = CommonUtil.initAmount();


		ArrayList<MerchatTranVolumeData> tillDateVolume = FAMPUtil.fetchVolumeForPeriodRange(portalSession, null,
				endPeriodId, null, merchantIdList);
		volItr = tillDateVolume.iterator();
		while(volItr.hasNext()) {
			MerchatTranVolumeData merchVolObj = volItr.next();
			if(merchDetailsFinaLObj.containsKey(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id())) {
				log.debug("exists in final obj so adding till now data "+merchVolObj.getMerchant_id()+" product id "+merchVolObj.getProduct_id());
				AggMerchantDetailsData merchDetails = merchDetailsFinaLObj.get(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id());
				BigInteger totCnt = merchDetails.getTot_cnt_today().add(merchVolObj.getCount()); 
				BigDecimal sum    = merchDetails.getTot_vol_today().add(merchVolObj.getSum()); 
				BigDecimal tdr_sum= merchDetails.getTot_tdr_today().add(merchVolObj.getTdr_sum()); 
				BigDecimal tax_sum= merchDetails.getTot_vol_today().add(merchVolObj.getTax_sum());
				merchDetails.setTot_cnt_till_date(totCnt);
				merchDetails.setTot_vol_till_date(sum);
				merchDetails.setTot_tdr_till_date(tdr_sum);
				merchDetails.setTot_tax_till_date(tax_sum);
				tillDateSum   = tillDateSum.add(merchDetails.getTot_vol_till_date());
				tillDateCount = tillDateCount.add(merchDetails.getTot_cnt_till_date());
				tillDateTdr   = tillDateTdr.add(merchDetails.getTot_tdr_year());
				tillDateTax   = tillDateTax.add(merchDetails.getTot_tax_year());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else if(merchDetailsTempObj.containsKey(merchVolObj.getMerchant_id())) {
				log.debug("exists in temp obj so adding month data "+merchVolObj.getMerchant_id()+" product id "+merchVolObj.getProduct_id());
				AggMerchantDetailsData merchDetails = populateMerchdetailsToAggObj(merchDetailsTempObj.get(merchVolObj.getMerchant_id()));
				merchDetails.setTot_cnt_till_date(merchVolObj.getCount());
				merchDetails.setTot_vol_till_date(merchVolObj.getSum());
				merchDetails.setProduct_id(merchVolObj.getProduct_id());
				tillDateSum   = tillDateSum.add(merchDetails.getTot_vol_till_date());
				tillDateCount = tillDateCount.add(merchDetails.getTot_cnt_till_date());
				tillDateTdr   = tillDateTdr.add(merchDetails.getTot_tdr_year());
				tillDateTax   = tillDateTax.add(merchDetails.getTot_tax_year());
				merchDetailsFinaLObj.put(merchVolObj.getMerchant_id()+Constants.HASH_DELIMITER+merchVolObj.getProduct_id(), merchDetails);
			}else {
				tillDateSum   = tillDateSum.add(merchVolObj.getSum());
				tillDateCount = tillDateCount.add(merchVolObj.getCount());
				tillDateTdr   = tillDateTdr.add(merchVolObj.getTdr_sum());
				tillDateTax   = tillDateTax.add(merchVolObj.getTax_sum());
				log.error("merchant id"+merchVolObj.getMerchant_id()+" not in the hashmap "+merchDetailsTempObj.toString()+" ");
			}
		}
		request.setAg_tot_cnt_till_date(tillDateCount);
		request.setAg_tot_vol_till_date(tillDateSum);
		request.setAg_tot_tdr_till_date(tillDateTdr);
		request.setAg_tot_tax_till_date(tillDateTax);

		log.debug("total sum for till date "+tillDateSum+" till date count "+tillDateCount+" tdr "+tillDateTdr+" tax"+tillDateTax);

		log.debug("final length before blanks adds "+merchDetailsFinaLObj.size());
		//if a new product is added if condition should validate that also 
		for(String key : merchDetailsTempObj.keySet()) {
			if(!merchDetailsFinaLObj.containsKey(key+Constants.HASH_DELIMITER+Constants.PG_PRODUCT_ID)
					&& !merchDetailsFinaLObj.containsKey(key+Constants.HASH_DELIMITER+Constants.ACCOUNTS_PAYABLE_PROUDCT_ID)) {
				AggMerchantDetailsData merchDetails = populateMerchdetailsToAggObj(merchDetailsTempObj.get(key));
				merchDetailsFinaLObj.put(key, merchDetails);
			}
		}
		ArrayList<AggMerchantDetailsData> resList = new ArrayList<AggMerchantDetailsData>();
		log.debug("final length "+merchDetailsFinaLObj.size());
		for (String key : merchDetailsFinaLObj.keySet()) {
			resList.add(merchDetailsFinaLObj.get(key));
		}
		log.debug("final length sending "+resList.size());
		request.setRequests(resList);
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		AggMerchantDetailsFetchDTO request = (AggMerchantDetailsFetchDTO)ioMsg;
		return request.getRequests();
	}
	
	public AggMerchantDetailsData populateMerchdetailsToAggObj(MerchantOnBoardingDetails merchOnbObj) {
		AggMerchantDetailsData merchDetails = new AggMerchantDetailsData();
		merchDetails.setMerchant_id(merchOnbObj.getMerchant_id());
		merchDetails.setMerchant_name(merchOnbObj.getMerchant_name());
		merchDetails.setAgg_id(merchOnbObj.getAgg_id());
		merchDetails.setAgg_name(merchOnbObj.getAgg_name());
		merchDetails.setOnboarding_date(merchOnbObj.getOnboarding_date());
	    return merchDetails;
	} 	
	
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("merchant_id");
		metaVo.setResultSetClass(AggMerchantDetailsData.class);
		metaVo.setMessageClass(AggMerchantDetailsFetchDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
}

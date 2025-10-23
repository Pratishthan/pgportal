package com.fonepaisa.portal.common;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.db.core.IIT;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.db.core.PropertyFile;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantOnBoardingDetails;
import com.fonepaisa.portal.dto.process.MerchantStoreMaintainanceDTO;
import com.fonepaisa.portal.dto.process.invoice.PartyVO;
import com.fonepaisa.portal.exception.PortalException;
@Component
public class MerchantUtil {
	
	
	@Autowired
	@Qualifier("sessionFactory")
	private static SessionFactory sessionFactory;
	static Logger log = Logger.getLogger(MerchantUtil.class.getName());
	

	public static PartyVO generateMerchantId(PortalSession portalSession, PartyVO gen) throws PortalException {
		log.info("creating merchant sequence id");
		String merch_id="";
		char nextChar;
    	int numericvalue=fetchSequence(portalSession,Constants.NEXT_MERCHANT_ID);
    	merch_id = CommonUtil.generateMerchSequenceId(numericvalue);
		gen.setInstn_id(merch_id);
		return gen;
  
	}
	
	public static  int fetchSequence(PortalSession portalSession , String sequence){
	    int next_merch_id;
		Query query = portalSession.getCoreSession().createSQLQuery("select next_merchant_id.NEXTVAL as seq_no from DUAL")
				.addScalar("seq_no", StandardBasicTypes.INTEGER);
		next_merch_id = (int) ((Integer) query.uniqueResult());
		log.info("fetch sequence"+ next_merch_id);
		return next_merch_id;
	}
	
	public static Merchant_Master_Table fetchMerchant(PortalSession portalSession,String merchantId) {
		Query query = portalSession.getCoreSession().createQuery(
				"from Merchant_Master_Table where merchant_id = :merchant_id");
		query.setParameter("merchant_id", merchantId);
		@SuppressWarnings("unchecked")
		List<Merchant_Master_Table> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		}
		Iterator<Merchant_Master_Table> itr = resultList.iterator();
		Merchant_Master_Table merchant = null;
		if (itr.hasNext()) {
			merchant = itr.next();
		}
		if (merchant == null) {
			return null;
		}
		return merchant;
	}
	public static boolean isExistingMerchant(PortalSession portalSession,String merch_id) {
		Query query = portalSession.getCoreSession().createSQLQuery("select count(*) as cnt from Merchant_Master_Table where merchant_id = :merch_id")
				.addScalar("cnt", StandardBasicTypes.INTEGER)
				.setParameter("merch_id", merch_id);
		int cnt = (Integer) query.uniqueResult();
		return cnt == 0? false: true;
	}
	
	public static boolean isMerchantAggregator(PortalSession portalSession,
			String instnId) {
		INMT institution = fetchInstitution(portalSession,instnId);
		if (institution == null) {
			return false;
		}
		if(institution.getInstn_class().equalsIgnoreCase(Constants.AGGREGATOR_ID)) {
			return true;
		}
		return false;
	}
	
	public static void validateMerchantId(PortalSession portalSession, String merchantId) throws PortalException {
		Merchant_Master_Table merchant = fetchMerchant(portalSession,merchantId);
		
		if (merchant == null) {
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		return;
	}
	
	public static Merchant_Store_Table validateAndFetchStoreId(PortalSession portalSession, String instnId, String storeId) throws PortalException{
		Query query = portalSession.getCoreSession().createQuery(
				"from Merchant_Store_Table where store_id = :store_id and merc_id = :merc_id");
		query.setParameter("store_id", storeId);
		query.setParameter("merc_id", instnId);
		@SuppressWarnings("unchecked")
		List<Merchant_Store_Table> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.STORE_ID_INVALID);
		}
		Iterator<Merchant_Store_Table> itr = resultList.iterator();
		Merchant_Store_Table store = null;
		if (itr.hasNext()) {
			store = itr.next();
		}
		if (store == null) {
			throw new PortalException(PortalException.STORE_ID_INVALID);
		}
		return store;
	}
	public static ArrayList<Merchant_Store_Table> getStoreInfo(PortalSession portalSession, String instnId, String storeId) throws PortalException{
		Criteria criteria = portalSession.getCoreSession().createCriteria(Merchant_Store_Table.class);
		if(CommonUtil.isSet(instnId)){
			criteria.add(Restrictions.eq("merc_id", instnId));
		}else{
			return new ArrayList<Merchant_Store_Table>();
		}
		if(CommonUtil.isSet(storeId)){
			criteria.add(Restrictions.eq("store_id", storeId));
		}else{
			return new ArrayList<Merchant_Store_Table>();
		}
		criteria.setReadOnly(true);
		return (ArrayList<Merchant_Store_Table>) criteria.list();
	}
	public static String getStoreName(PortalSession portalSession, String instnId, String storeId) throws PortalException{
		ArrayList<Merchant_Store_Table> mest_list = MerchantUtil.getStoreInfo(portalSession, instnId, storeId);
		if(mest_list.size() == 1){
			Merchant_Store_Table mest = mest_list.get(0);
			if(mest != null){
				if(CommonUtil.isSet(mest.getStore_name())){
					return mest.getStore_name();
				}else{
					return mest.getStore_id();
				}
			}
		}
		return null;
	}
	public static String populateMerchantId(PortalSession portalSession, CommonRequestDTO inputMsg,String merchantId) throws PortalException{
		boolean isOperation=PropertyImpl.isOperations(portalSession, inputMsg.getInstn_id());
		if (CommonUtil.isSet(merchantId)){
			if(merchantId.equalsIgnoreCase(inputMsg.getInstn_id())==false){
				if (false ==  isOperation ){
					if (MerchantUtil.merchantBelongsToAggregator(portalSession,inputMsg.getInstn_id(),merchantId)){
						//merchant id belongs to the user logged in so going ahead as success
					}else if (MerchantUtil.merchantBelongsToAggregator(portalSession,inputMsg.getId(),merchantId)){
						//request is coming from API and has populated merchant id and belongs to him so going ahead as success  
					}else{
						throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
					}
				}
			}
			return  merchantId;
		}else{
			if (isOperation == true){
				throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
			}else {
				return inputMsg.getInstn_id();
			}
		}
	}
	public static IIT fetchIIT(String merchId,String progId,PortalSession portalSession){
		try{
			Query query = portalSession.getCoreSession().createQuery("from IIT where instn_id = :id "
					+ " and interface_prog_id = :prog_id")
					.setParameter("id", merchId)
					.setParameter("prog_id", progId);;
			IIT iit = (IIT) query.uniqueResult();
			return iit;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	public static String getMerchantNotifFlag(PortalSession portalSession,String merchantId) throws PortalException {
		Merchant_Master_Table memt=MerchantUtil.fetchMerchant(portalSession, merchantId);
		if (memt == null){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		return memt.getNotify_flg();
	}
	public static boolean merchantBelongsToAggregator(PortalSession portalSession,
			String instnId, String merchantId){
		Merchant_Master_Table memt=MerchantUtil.fetchMerchant(portalSession, merchantId);
		if(memt == null){
			return false;
		}
		if(instnId.equalsIgnoreCase(memt.getMerchant_aggregator())){
			return true;
		}
		return false;
	}
	public static INMT fetchInstitution(PortalSession portalSession,String institution_id) {
		if(CommonUtil.isSet(institution_id) == false){
			return null;
		}else{
			Query query = portalSession.getCoreSession().createQuery(
					"from INMT where institution_id = :institution_id");
			query.setParameter("institution_id", institution_id);
			return (INMT) query.uniqueResult();
		}
	}
	public static void processMerchantStoreMaintainance(PortalSession portalSession,FileMaintenanceDTO ioMsg, Character operation) throws PortalException{
		MerchantStoreMaintainanceDTO request = (MerchantStoreMaintainanceDTO)ioMsg;
		Date date = DBUtil.getSystemDate(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY);
		Merchant_Store_Table merchant_store_table = null;
		if(operation.equals(Constants.INSERT)){
			merchant_store_table = new Merchant_Store_Table();
			
			
			merchant_store_table.setMerc_id(request.getMerchant_id());
			merchant_store_table.setStore_id(request.getStore_id());
			
			merchant_store_table.setMod_count(Constants.MOD_START_COUNT);
			merchant_store_table.setCreated_by(CommonUtil.getCurrentUser(request));
			merchant_store_table.setCreated_at(new java.sql.Date(date.getTime()));
			
			try {
				PropertyFile property_file = PropertyImpl.fetchPropertyFile(portalSession, Constants.NEXT_SHORT_CODE);
				GenerateShortCode gsc = new GenerateShortCode();
				merchant_store_table.setShort_code(gsc.generateShortCode(property_file.getValue()));
				property_file.setValue(Integer.toString((Integer.parseInt(property_file.getValue()) + 1)));
				//property_file.update(portalSession,NEXT_SHORT_CODE);
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,property_file,Constants.MODIFY);
				
			}catch(Exception e) {
				e.printStackTrace();
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}
		if(operation.equals(Constants.MODIFY)){
			merchant_store_table = MerchantUtil.validateAndFetchStoreId(portalSession, request.getMerchant_id(), request.getStore_id());
			merchant_store_table.setLast_edited_at(new java.sql.Date(date.getTime()));
			merchant_store_table.setLast_edited_by(CommonUtil.getCurrentUser(request));
			if(merchant_store_table.getMod_count() == null) {
				merchant_store_table.setMod_count(Constants.MOD_START_COUNT);
			}else {
				merchant_store_table.setMod_count(merchant_store_table.getMod_count()+1);
			}
			
		}
		
		merchant_store_table.setStore_name(request.getStore_name());
		merchant_store_table.setStore_addr_line1(request.getStore_addr_line1());
		merchant_store_table.setStore_addr_line2(request.getStore_addr_line2());
		merchant_store_table.setStore_pin(request.getStore_pin());
		merchant_store_table.setStore_phone(request.getStore_phone());
		merchant_store_table.setStore_mobile(request.getStore_mobile());
		merchant_store_table.setStore_email(request.getStore_email());
		merchant_store_table.setStore_city(request.getStore_city());
		merchant_store_table.setStore_state(request.getStore_state_name());
		merchant_store_table.setStore_country(request.getStore_country_name());
		merchant_store_table.setStore_contact_name(request.getStore_contact_name());
		merchant_store_table.setSecondary_contact_mobile(request.getSecondary_contact_mobile());
		merchant_store_table.setSecondary_contact_name(request.getSecondary_contact_name());
		merchant_store_table.setState_code(request.getState_code());
		merchant_store_table.setCountry_code(request.getCountry_code());
		merchant_store_table.setGstin(request.getGstin());
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,merchant_store_table,operation);
	}
	
	public static boolean check_allowed_split_payment(PortalSession portalSession, String merchant_id){
        Query query; 
        query = portalSession.getCoreSession().createSQLQuery("select split_payout_allowed as split_pay_flag from Merchant_Master_Table"
                + " where merchant_id=:merch_id")
                .addScalar("split_pay_flag",StandardBasicTypes.CHARACTER)
                .setParameter("merch_id", merchant_id);
        
        Character ch = null;
        try{
            ch = (Character) query.uniqueResult();
        if(ch != null && ch == 'Y'){
            return true;
        }
        }
        catch(Exception e){
            e.printStackTrace();
        }
        return false;
        
    }

	public static String fetchMerchantsUnderThisAgg(PortalSession portalSession, String merchant_id) throws PortalException {
		Query query = portalSession.getCoreSession().createSQLQuery(" select merchant_id as merchant_id from Merchant_Master_Table where "
				+ " merchant_aggregator = :merch_id")
				.addScalar("merchant_id",StandardBasicTypes.STRING)
				.setParameter("merch_id", merchant_id);
		List<String>  resultSet = query.list();
		if (resultSet == null || resultSet.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		String merchant_list = "";
        for(String row : resultSet) {
        	if(CommonUtil.isSet(merchant_list)){
        		merchant_list += Constants.COMMA_DELIMITER+ row;
         	}else {
         		merchant_list = row;
         	}
        }
        return merchant_list;
	}
	
	public static ArrayList<MerchantOnBoardingDetails> fetchMerchantDetails(PortalSession portalSession, String merchant_id_list) throws PortalException {
		String[] merchantList = merchant_id_list.split(Pattern.quote(Constants.COMMA_DELIMITER));
		Query query = portalSession.getCoreSession().createSQLQuery(" select merchant_id as merchant_id,"
				+ " name as name ,merchant_aggregator as merch_agg , relationship_manager as relation_manager,created_at as created_at"
				+ " from Merchant_Master_Table where "
				+ " merchant_id  in (:merch_id_list)")
				.addScalar("merchant_id",StandardBasicTypes.STRING)
				.addScalar("name",StandardBasicTypes.STRING)
				.addScalar("merch_agg",StandardBasicTypes.STRING)
				.addScalar("relation_manager",StandardBasicTypes.STRING)
				.addScalar("created_at",StandardBasicTypes.DATE)
				.setParameterList("merch_id_list", merchantList);
		List<Object[]>  resultSet = query.list();
		if (resultSet == null || resultSet.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		ArrayList<MerchantOnBoardingDetails> merchantDetailsList = new  ArrayList<MerchantOnBoardingDetails>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
        for(Object[] row : resultSet) {
        	MerchantOnBoardingDetails merchDetails = new MerchantOnBoardingDetails();
        	if(CommonUtil.isSet((String) row[0])) {
        		merchDetails.setMerchant_id((String) row[0]);
        	}
        	if(CommonUtil.isSet((String) row[1])) {
        		merchDetails.setMerchant_name((String) row[1]);
        	}
        	if(CommonUtil.isSet((String) row[2])) {
        		merchDetails.setAgg_id((String) row[2]);
        		merchDetails.setAgg_name(CommonUtil.getMerchant_Name(merchDetails.getAgg_id()));
        	}
        	if(CommonUtil.isSet((String) row[3])) {
        		merchDetails.setSales_person((String) row[3]);
        	}
        	if(row[4]!=null) {
        		Date date = (Date) row[4];
        		merchDetails.setOnboarding_date(sdf.format(date));
        	}
        	merchantDetailsList.add(merchDetails);
        }
        return merchantDetailsList;
	}
	public static boolean isExistingChargeCode(PortalSession portalSession, String code) {
			SQLQuery query = (SQLQuery) portalSession.getCoreSession().
				createSQLQuery("select count(*) as  total from iec where chrg_code=:code")
				.addScalar("total",StandardBasicTypes.INTEGER)
				.setParameter("code", code);
			Integer count = (Integer)query.uniqueResult();
			if(count >= 1){
				return true;
			}else{
				return false;
			}
	}
}

package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.sql.Blob;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.type.StandardBasicTypes;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.PEXT;
import com.fonepaisa.portal.db.core.PSNH;
import com.fonepaisa.portal.db.core.Payment_Consumer_Table;
import com.fonepaisa.portal.db.core.TokenInformation;
import com.fonepaisa.portal.dto.common.AttemptData;
import com.fonepaisa.portal.dto.common.AttemptDetailDTO;
import com.fonepaisa.portal.dto.process.PgAttemptReconcileDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.inquiry.AttemptDetailImpl;

public class AttemptUtil {
	static Logger log = Logger.getLogger(AttemptUtil.class.getName());
	private static final String BANKING_PAYMENT_TYPES="NB|UP|TA|IP";
	private static final String WALLET_PAYMENT_TYPES="WT|OW|MW";
	private static final String CARD_PAYMENT_TYPES="CC|DC|EM|AM";
	private static final String DEBIT_CARD_WITH_ATM="AM";
	private static final String EMI="EM";
	private static final String RECONCILE_STATES="WICFX";
	public static String getOriginatingTranType(PortalSession portalSession,String session_id){
		PSNH payment_session_info = PSNH.getPSNH(portalSession, session_id);
		if(payment_session_info == null){
			return null;
		}else{
			return payment_session_info.getOriginatingTranType();
		}
	}
	public static ArrayList<AttemptData> fetchReplayPaymentAttempt(PortalSession portalSession,
			String reference) {
		ArrayList<AttemptData> attempt_list = new ArrayList<AttemptData>(); 
		Payment_Consumer_Table pcet = Payment_Consumer_Table.get(portalSession, reference);
		if(pcet == null){
			return attempt_list;
		}
		if(CommonUtil.isSet(pcet.getAddress())){
			TokenInformation token_information = TokenInformation.getTokenInformaion(portalSession, pcet.getAddress());
			if(token_information == null){
				return attempt_list;
			}
			PSNH psnh = (PSNH)portalSession.getObject(AttemptDetailImpl.PSNH_SESSION);
			AttemptData attempt_data = new AttemptData();
			attempt_data.setSession_id(pcet.getPg_payment_reference());
			attempt_data.setState(Constants.SUCCESS);
			attempt_data.setAttempt_date(CommonUtil.getFormattedDate(psnh.getCreatedDate(),Constants.DATE_TIME_FORMAT));
			attempt_data.setTotal(psnh.getTotal());
			attempt_data.setPg_id(pcet.getPg_id());
			attempt_data.setAdditional_data("");
			attempt_data.setInstrument_type(token_information.getType());
			attempt_data.setInstrument_detail(token_information.getDisp_name());
			attempt_list.add(attempt_data);
		}
		return attempt_list;
	}
	public static ArrayList<AttemptData> fetchIntimationEscrowAttempt(
			PortalSession portalSession, String reference) {
		ArrayList<AttemptData> attempt_list = new ArrayList<AttemptData>();
		PSNH psnh = (PSNH)portalSession.getObject(AttemptDetailImpl.PSNH_SESSION);
		ArrayList<PEXT> pext_list = PEXT.getPEXT(portalSession, reference); 
		if(pext_list.size() == 0){
			return null;
		}else{
			for(PEXT pext:pext_list){
				AttemptData attempt_data = new AttemptData();
				attempt_data.setSession_id(pext.getEpg_payment_reference());
				attempt_data.setState(Constants.SUCCESS);
				attempt_data.setAttempt_date(CommonUtil.getFormattedDate(psnh.getCreatedDate(),Constants.DATE_TIME_FORMAT));
				attempt_data.setTotal(psnh.getTotal());
				attempt_data.setPg_id(pext.getEpg_id());
				String transfer_type = "";
				if(pext.getEpg_payment_reference() != null){
					transfer_type = pext.getEpg_payment_reference().split("/")[0];
				}
				if(transfer_type != null ){
					transfer_type = transfer_type.trim();
				}
				attempt_data.setInstrument_type(transfer_type);
				if(transfer_type.equalsIgnoreCase(Constants.IMPS_CONSTANTS)){
					attempt_data.setInstrument_detail(pext.getMobile_no());
				}else{
					attempt_data.setInstrument_detail(pext.getAddress().replace('#', '/'));
				}
				attempt_list.add(attempt_data);
			}
			return attempt_list;
		}
	}
	/*
	 * Unit tested
	 * */
	@SuppressWarnings("unchecked")
	public static ArrayList<AttemptData> fetchAttemptDetail(PortalSession portalSession, String reference ) throws PortalException{

		ArrayList<AttemptData> attemptDataList= new ArrayList<AttemptData>();
		Query query = portalSession.getCoreSession().createSQLQuery("select"
				+ " SESSION_ID as session_id,STATE as state,CREATED"
				+ "_AT as created_at,TOTAL as total,PG_ID as pg_id, "
				+ "MESSAGE as message,EPG_ADDITIONAL_DATA AS additi"
				+ "onal_data , meta_data as meta_info, REVD_AMT as "
				+ " reversed_amt from PG_PAYMENT_SESSION_TABLE_SYN where "
				+ " STATE NOT IN('E','A','T') AND PAYMENT_REFERENCE = :reference")
				.addScalar("session_id",StandardBasicTypes.STRING)
				.addScalar("state",StandardBasicTypes.STRING)
				.addScalar("created_at",StandardBasicTypes.STRING)
				.addScalar("total",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("pg_id",StandardBasicTypes.STRING)
				.addScalar("message",StandardBasicTypes.BLOB)
				.addScalar("additional_data",StandardBasicTypes.STRING)
				.addScalar("meta_info",StandardBasicTypes.BLOB)
				.addScalar("reversed_amt",StandardBasicTypes.BIG_DECIMAL)
				.setParameter("reference",reference);
		List<Object[]> txns = null;
		try{
			txns = query.list();
			JSONObject paymentDetail = null;
			for(Object[] row : txns) {
				AttemptData attempt_data = new AttemptData();
				attempt_data.setSession_id(CommonUtil.set((String)row[0]));
				attempt_data.setState(CommonUtil.set((String)row[1]));
				attempt_data.setAttempt_date(CommonUtil.set((String)row[2]));
				attempt_data.setTotal((BigDecimal)row[3]);
				attempt_data.setPg_id(CommonUtil.set((String)row[4]));
				attempt_data.setAdditional_data(CommonUtil.set((String)row[6]));
				attempt_data.setRevd_amt((BigDecimal)row[8]);
				
				if(CommonUtil.isSet(attempt_data.getPg_id()) && attempt_data.getState().equals(Constants.FAILED)) {
					attempt_data.setEpg_id(fetchEPGfromEPGM(portalSession,attempt_data.getPg_id()));
					attempt_data.setFp_err_msg_fp_err_code(fetchFPErrMessage(portalSession,attempt_data));
				}else if(attempt_data.getState().equals(Constants.CANCELED)) {
					attempt_data.setFp_err_msg_fp_err_code(Constants.USER_CANCELED);
				}
				
				log.debug(attempt_data.getFp_err_msg_fp_err_code());
				
				Blob blob_data;
				try{
					//Fetch ip address from meta data
					blob_data = (Blob)row[7];

					if(blob_data != null){
						JSONArray json_array=CommonUtil.fetchJsonArray(blob_data);
						JSONObject header_obj=(JSONObject) json_array.get(0);
						JSONArray header_array=(JSONArray)header_obj.get(Constants.HEADER);
						for(int i=0;i<header_array.size();i++){
							JSONObject indiv_object = (JSONObject) header_array.get(i);
							if(indiv_object.containsKey(Constants.X_REAL_IP)){
								attempt_data.setIp_address((String)indiv_object.get(Constants.X_REAL_IP));
								break;
							}
						}
					}
				}catch(Exception e){
					e.printStackTrace();
				}
				try {
					JSONObject obj = CommonUtil.fetchJsonObject((Blob)row[5]);
					paymentDetail = (JSONObject) obj.get(AATMAConstants.PAYMENT_DETAIL);
					if(paymentDetail == null){
						attemptDataList.add(attempt_data);
						continue;
					}
					String payment_type = (String) paymentDetail.get(AATMAConstants.PAYMENT_TYPE);
					if(payment_type.matches(AttemptUtil.BANKING_PAYMENT_TYPES)){
						attempt_data.setInstrument_detail((new PropertyUtil()).getDescription(Constants.BANKING_TYPE, (String)paymentDetail.get("payment_detail_1"), null));
					}else if(payment_type.matches(AttemptUtil.WALLET_PAYMENT_TYPES)){
						attempt_data.setInstrument_detail((new PropertyUtil()).getDescription(Constants.WALLET_TYPE, (String)paymentDetail.get("payment_detail_1"), null));
					}else if(payment_type.matches(AttemptUtil.CARD_PAYMENT_TYPES)){
						attempt_data.setInstrument_detail((String)paymentDetail.get(AATMAConstants.DISPLAY));
					}else{
						attempt_data.setInstrument_detail("");
					}
					if(payment_type.matches(AttemptUtil.DEBIT_CARD_WITH_ATM)){
						attempt_data.setInstrument_type((new PropertyUtil()).getDescription(Constants.BANKING_TYPE,(String)paymentDetail.get("payment_detail_5"),null));
					}
					if(payment_type.matches(AttemptUtil.EMI)){
						String array_of_field[] = ((String)paymentDetail.get(AATMAConstants.PAYMENT_DETAIL_5)).split("#");
						if(array_of_field != null && array_of_field.length != 0){
							if(array_of_field.length == 6){
								attempt_data.setInstrument_type((new PropertyUtil()).getDescription(Constants.BANKING_TYPE,array_of_field[array_of_field.length-2],null)); 
							}
							else{
								attempt_data.setInstrument_type((new PropertyUtil()).getDescription(Constants.BANKING_TYPE,array_of_field[array_of_field.length-1],null));
							}
						}
					}
					//payment_detail_4
					attempt_data.setCard_holder_name((String)paymentDetail.get("payment_detail_4"));
					attempt_data.setPayment_type(payment_type);
					
				} catch(NullPointerException e){
					e.printStackTrace();
				}
				if(paymentDetail != null){
					attemptDataList.add(attempt_data);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		System.out.println("TESTING"+attemptDataList);
		log.debug("attemptList"+attemptDataList);
		return attemptDataList;
	}
	private static String fetchFPErrMessage(PortalSession portalSession, AttemptData attempt_data) {
		StringBuffer sql=new StringBuffer("select e.error_code AS fp_reason_code, m.error_msg AS fp_err_mssg FROM emt AS e ")
					.append("INNER JOIN met AS m ON e.error_code=m.error_code where ")
				    .append("e.epg_id= :epg_id and e.epg_err_msg= :epg_err_msg and e.status_flg= :status_flg");
		Query query =portalSession.getCoreSession().createSQLQuery(sql.toString())
				.addScalar("fp_err_mssg",StandardBasicTypes.STRING)
				.addScalar("fp_reason_code",StandardBasicTypes.STRING)
				.setParameter("epg_id",attempt_data.getEpg_id())
				.setParameter("epg_err_msg", attempt_data.getAdditional_data())
				.setParameter("status_flg",attempt_data.getState());
		Object[] error_msg= (Object[]) query.uniqueResult();
		
		if(error_msg==null)
		{
			Query query1 = portalSession.getCoreSession().createSQLQuery(
					"SELECT error_code, error_msg FROM MASTER_ERROR_CODE_TABLE where error_code = :default_code ")
					.setParameter("default_code",Constants.DEFAULT_ERROR_CODE);
			Object[] error_msg1= (Object[]) query1.uniqueResult();
			
			return (String)error_msg1[0]+ " : " + (String)error_msg1[1];

		}
		else
		{
			return (String)error_msg[1]+ " : " + (String)error_msg[0];
		}
		
		
	}
	private static String fetchEPGfromEPGM(PortalSession portalSession, String pg_id) {
		StringBuffer sql=new StringBuffer("Select epg_id from EPGM where pg_id = :pg_id");
		Query query =portalSession.getCoreSession().createSQLQuery(sql.toString())
				                   .addScalar("epg_id",StandardBasicTypes.STRING)
				                   .setParameter("pg_id", pg_id);
	   String epgID=query.uniqueResult().toString();
		   
	   log.debug("epgID:"+epgID);
	   
	   return epgID;
	}
	@SuppressWarnings("unchecked")
	public static void fetchReferenceOriginator(PortalSession portalSession,AttemptDetailDTO request) throws PortalException{
		if(request.getReference() != null){
			Query query = portalSession.getCoreSession().createSQLQuery("select "
					+ "ORIGINATING_MESSAGE as originating_message,sub"
					+ "_status as status from ((select psnh.ORIGINATI"
					+ "NG_MESSAGE, psnh.sub_status from psnh where se"
					+ "ssion_id= :ref) union all  (select psn.ORIGINA"
					+ "TING_MESSAGE, psn.sub_status from psn where se"
					+ "ssion_id= :ref))")
					.addScalar("originating_message",StandardBasicTypes.BLOB)
					.addScalar("status",StandardBasicTypes.STRING)
					.setParameter("ref",request.getReference());
			List<Object[]> txns = null;
			Blob originating_msg = null;	
			try{
				txns = query.list();
				for(Object[] row : txns){
					originating_msg = (Blob)row[0];
					request.setTxns_status((String)row[1]);
			         byte[] bMessage = null;
			         bMessage = originating_msg.getBytes(1, (int)originating_msg.length());
			         if(bMessage != null){
				         org.cloudinary.json.JSONArray process_payment_arr = new org.cloudinary.json.JSONArray(new String(bMessage));
				         org.cloudinary.json.JSONObject process_payment = (org.cloudinary.json.JSONObject) process_payment_arr.get(1);
				      //   request.setMerchant_id((String)process_payment.get(AATMAConstants.PAYEE_INSTN_ID));
				         request.setMerchant_id((String)process_payment.getJSONArray("payee_list").getJSONObject(0).get(AATMAConstants.INSTN_ID));
				         request.setStore_id((String)process_payment.get(AATMAConstants.STORE_ID));
				         request.setRuser_id((String)process_payment.get(AATMAConstants.USER_ID));
				         try {
				        	 request.setRuser_id(UserUtil.getFmtUserId(portalSession, request.getMerchant_id(), request.getRuser_id()));
				         }catch(PortalException e) {
				        	 
				         }
			         }
				}
		     }catch(Exception e) {
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}
	}
	/*
	 * Unit tested
	 * */
	public static void requestReconcileToPG(PortalSession portalSession,
			PgAttemptReconcileDTO reqMsg) {
			/*attempts=FPTEST180977742*/
			/*reconcile/attempts*/
		   /*'Content-Type:application/x-www-form-urlencoded*/
			
	}
	public static boolean canReconcile(
			AttemptData attempt) {
		 if (AttemptUtil.RECONCILE_STATES.contains(attempt.getState())&& attempt.getPg_id() != null && attempt.getPg_id().isEmpty()==false){
			 return true;
		 }
		return false;
	}
	
	public static AttemptData fetchAttemptStateFromAttemptRef(
			PortalSession portalSession, String pgTxnId) throws PortalException {
		Query query = portalSession.getCoreSession().createSQLQuery("select"
				+ " SESSION_ID as session_id,STATE as state,CREATED"
				+ "_AT as created_at,TOTAL as total,PG_ID as pg_id, "
				+ "EPG_ADDITIONAL_DATA AS additi"
				+ "onal_data ,  REVD_AMT as "
				+ " reversed_amt from PG_PAYMENT_SESSION_TABLE_SYN where "
				+ " SESSION_ID = :pgTxnId")
				.addScalar("session_id",StandardBasicTypes.STRING)
				.addScalar("state",StandardBasicTypes.STRING)
				.addScalar("created_at",StandardBasicTypes.STRING)
				.addScalar("total",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("pg_id",StandardBasicTypes.STRING)
				.addScalar("additional_data",StandardBasicTypes.STRING)
				.addScalar("reversed_amt",StandardBasicTypes.BIG_DECIMAL)
				.setParameter("pgTxnId",pgTxnId);
		List<Object[]> txns = null;
		try{
			txns = query.list();
			for(Object[] row : txns) {
				AttemptData attempt_data = new AttemptData();
				attempt_data.setSession_id(CommonUtil.set((String)row[0]));
				attempt_data.setState(CommonUtil.set((String)row[1]));
				attempt_data.setAttempt_date(CommonUtil.set((String)row[2]));
				attempt_data.setTotal((BigDecimal)row[3]);
				attempt_data.setPg_id(CommonUtil.set((String)row[4]));
				attempt_data.setAdditional_data(CommonUtil.set((String)row[5]));
				attempt_data.setRevd_amt((BigDecimal)row[6]);
				return attempt_data;
			}
		}
		catch(Exception e){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		return null;
	}
	
}
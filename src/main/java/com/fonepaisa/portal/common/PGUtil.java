package com.fonepaisa.portal.common;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.type.StandardBasicTypes;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.entity.PG_PSN;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.db.core.EMT;
import com.fonepaisa.portal.db.core.EPGMT;
import com.fonepaisa.portal.db.core.EPT;
import com.fonepaisa.portal.db.core.PDT;
import com.fonepaisa.portal.db.core.PEXT;
import com.fonepaisa.portal.db.core.PG_MPM;
import com.fonepaisa.portal.db.core.PG_MPT;
import com.fonepaisa.portal.db.core.PSN;
import com.fonepaisa.portal.db.core.PSNH;
import com.fonepaisa.portal.db.core.Payment_Consumer_Table;
import com.fonepaisa.portal.dto.inquiry.MerchantPgDTO;
import com.fonepaisa.portal.dto.process.KeyEncryptionDTO;
import com.fonepaisa.portal.dto.process.PgAttemptReconcileDTO;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class PGUtil {
	
	static Logger log = Logger.getLogger(PGUtil.class.getName());
	

	public static EPGMT fetchPGInfo(PortalSession portalSession,String pg_id){
		if(!CommonUtil.isSet(pg_id)){
			return null;
		}
		Query query = portalSession.getCoreSession().createQuery(
				"from EPGMT where pg_id =:pg_id");
		query.setParameter("pg_id", pg_id);
		return (EPGMT) query.uniqueResult();
	}
	public static PG_MPT fetchPGMerchantPropery(PortalSession portalSession,String merchant_id){
		if(!CommonUtil.isSet(merchant_id)){
			return null;
		}
		Query query = portalSession.getCoreSession().createQuery(
				"from PG_MPT where id =:merchant_id");
		query.setParameter("merchant_id", merchant_id);
		return (PG_MPT) query.uniqueResult();
	}
	@SuppressWarnings("unchecked")
	public static ArrayList<PG_MPM> fetchMercahntPG(PortalSession portalSession,String pg_id,String merchant_id,String serial_number){
		if(!CommonUtil.isSet(merchant_id) && !CommonUtil.isSet(pg_id)){
			return null;
		}
		String query_string = "from PG_MPM where 1=1 ";
		if(CommonUtil.isSet(merchant_id)){
			query_string += " and merch_dmn =:merchant_id ";
		}
		if(CommonUtil.isSet(pg_id)){
			query_string += " and pg_id =:pg_id ";
		}
		if(CommonUtil.isSet(serial_number)){
			query_string += " and srl_num =:serial_number ";
		}
		Query query = portalSession.getCoreSession().createQuery(query_string);
		if(CommonUtil.isSet(merchant_id)){
			query.setParameter("merchant_id", merchant_id);
		}
		if(CommonUtil.isSet(pg_id)){
			query.setParameter("pg_id", pg_id);
		}
		if(CommonUtil.isSet(serial_number)){
			query.setParameter("serial_number", serial_number);
		}
		return (ArrayList<PG_MPM>) query.list();
	}

	public static String getNextSrlNumOfPG_MPM(PortalSession portalSession,String merch_dimension){
		if(merch_dimension != null){
			try{
				SQLQuery query = (SQLQuery) portalSession.getCoreSession().
						createSQLQuery("select max(srl_num) as next_srl_num  from PG_MPM where merch_dmn =:mer_dmn")
						.addScalar("next_srl_num",StandardBasicTypes.STRING)
						.setParameter("mer_dmn", merch_dimension);
				String str  =(String)query.uniqueResult();
				log.info("DB RETURNS"+str);
				str = String.valueOf(Integer.parseInt(str) + 1);
				log.info("After increaments"+str);
				str = String.format("%3s", str).replace(' ', '0');
				log.info("After padding"+str);
				return str;
			}catch(Exception e){
				e.printStackTrace();
				return new String("000");
			}
		}else{
			return null;
		}
	}
	public static ArrayList<MerchantPgDTO> inquirePgMerchantInfo(
			PortalSession portalSession, String pg_id, String merchant_id) throws PortalException{
		ArrayList<PG_MPM> merchant_pg_list  = PGUtil.fetchMercahntPG(portalSession, pg_id, merchant_id,null);
		ArrayList<MerchantPgDTO> merchant_pg_prop_list = new ArrayList<MerchantPgDTO>();
		if(merchant_pg_list == null ){
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		else if(merchant_pg_list.size() == 0){
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}
		for(PG_MPM indiv_request:merchant_pg_list){
			MerchantPgDTO merchant_pg_property = new MerchantPgDTO();
			merchant_pg_property.setAddnl_params(indiv_request.getAddnl_params());
			merchant_pg_property.setMerchant_id(indiv_request.getMerchant_id());
			merchant_pg_property.setPg_id(indiv_request.getPg_id());
			merchant_pg_property.setPriority(indiv_request.getPriority());
			merchant_pg_property.setSrl_num(indiv_request.getSrl_num());
			merchant_pg_prop_list.add(merchant_pg_property);
		}
		return merchant_pg_prop_list;
	}
	public static String getBaseUrl(PortalSession portalSession) throws PortalException{
		return PropertyImpl.fetchProperty(portalSession,Constants.PG_BASE_URL);
	}
	public static void invokePGKeyGenService(PortalSession portalSession,KeyEncryptionDTO keyEncryptionDto) throws PortalException{
		String base_url=getBaseUrl(portalSession);
		KeyEncryptionDTO responseDTO = new KeyEncryptionDTO();
		try{
			String requestMsg = CommonUtil.createJsonStrFromObj(keyEncryptionDto);
			log.info("requesting string " + requestMsg);
			String response = HttpRequestHandler.sendHttpPOSTRequest(requestMsg, base_url+"/api/key/gen", null);
			log.info("response string " + response);
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			responseDTO = (KeyEncryptionDTO) objectMapper.readValue(response,KeyEncryptionDTO.class);
			if (responseDTO != null && responseDTO.getPublic_key()!= null && (!responseDTO.getPublic_key().isEmpty())){
				keyEncryptionDto.setPublic_key(responseDTO.getPublic_key().replaceAll("\\/","/"));;
			}
			else {
				throw new PortalException(PortalException.UNABLE_TO_GENERATE_KEY);
			}
		} catch (JsonProcessingException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.UNABLE_TO_GENERATE_KEY);
		} catch (IOException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.UNABLE_TO_GENERATE_KEY);
		}
		return;
	}
	public static void invokePGReconService(PortalSession portalSession,String pgTxnId) throws PortalException{
		String base_url=getBaseUrl(portalSession);
		String requestMsg="attempts="+pgTxnId;
		String response = HttpRequestHandler.sendHttpPOSTRequest(requestMsg, base_url+"/reconcile/attempts", null,ContentType.APPLICATION_FORM_URLENCODED);
		log.info("response string " + response);
		try {
			JSONObject responseObj= (JSONObject) (new JSONParser()).parse(response);
			String errorCode=(String) responseObj.get("error");
			if (errorCode.equalsIgnoreCase(Constants.SUCCESS_CODE)== false){
				throw new PortalException(PortalException.PROCESS_FAILED);
			}
		} catch (ParseException e) {
			throw new PortalException(PortalException.PROCESS_FAILED);
		}
		return;
	}
	public static boolean checkIfRecordExist(EPT rec, PortalSession portalSession) {
		// TODO Auto-generated method stub

		Query query=portalSession
				.getCoreSession().createQuery(" from  EPT where"
						+" pg_txn_id= :pg_txn_id and epg_payment_reference= :epg_payment_reference and dr_cr_ind = :dr_cr_ind")
				.setParameter("pg_txn_id",rec.getPg_txn_id())
				.setParameter("epg_payment_reference",rec.getEpg_payment_reference())
				.setParameter("dr_cr_ind",rec.getDr_cr_ind());
				
		EPT e=(EPT) query.uniqueResult();
		if(e==null) {
			return true;
		}
		else { 
			return false;
		}
		
	}
	public static boolean validateUploadAvailableForSelectedPG_ID(PortalSession portalSession,String batch, String paymentsRecon, String pg_id) {
		
		Query query=portalSession
				.getCoreSession().createQuery(" from  PDT where"
						+" prog_id= :prog_id and event_id= :event_id and entity_id=:entity_id")
				.setParameter("prog_id",batch)
				.setParameter("event_id",paymentsRecon)
				.setParameter("entity_id",pg_id);
		
		log.info("query frame"+query);		
		PDT e=(PDT) query.uniqueResult();
		log.info("pdt record"+e);
		if(e==null) {
			log.info("hello");
			return true;
		}
		else { 
			
			return false;
		}
		
	}
	public static void setMandatoryFieldsIfNotPresent(EPT rec, PortalSession portalSession, String settlementDate) 
			throws PortalException{
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
			rec.setTransaction_date(new java.sql.Date(sdf.parse(rec.getTransaction_date_str()).getTime()));
			log.debug("tran date"+sdf.format(rec.getTransaction_date()));
		}catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		if(rec.getEpg_id().equals(Constants.CCAVENUE)) {	
			log.debug(rec.getTransaction_amt()-rec.getTdr_amt()-rec.getService_tax_amt());
			BigDecimal tran_amt  = new BigDecimal(rec.getTransaction_amt());
			BigDecimal tdr_amt  = new BigDecimal(rec.getTdr_amt());
			BigDecimal tax_amt  = new BigDecimal(rec.getService_tax_amt());
			BigDecimal settlement_amt= tran_amt.subtract(tdr_amt).subtract(tax_amt);
			rec.setSettlement_amt(settlement_amt.doubleValue());
		}
		if(!(CommonUtil.isSet(rec.getSettlement_date_str())) && settlementDate!=null) {
			rec.setSettlement_date_str(settlementDate);
		}
		if(rec.getDr_cr_ind()=='D' &&  rec.getSettlement_amt()<0) {
			rec.setSettlement_amt(rec.getSettlement_amt()*-1);
		}

		JSONObject appData = portalSession.getAppMetaData();
		//this is for push transactions
		if(appData!=null && appData.containsKey(Constants.PAYMENT_TYPE)) { 
			if(((String)appData.get(Constants.PAYMENT_TYPE)).equals(Constants.PUSH)){
				Query query = portalSession.getCoreSession()
						.createSQLQuery("SELECT p.epg_payment_reference AS pg_payment_reference FROM  "
								+ " pext AS p INNER JOIN epgm AS e ON p.epg_id=e.pg_id where "
								+ " p.epg_payment_reference = :Epg_payment_reference and e.epg_id = :epg_id ")
						.addScalar("pg_payment_reference",StandardBasicTypes.STRING)
						.setParameter("Epg_payment_reference", rec.getEpg_payment_reference())
						.setParameter("epg_id", rec.getEpg_id());
				Object e=query.uniqueResult();
				if(e==null){
					Query query1 = portalSession.getCoreSession()
							.createSQLQuery("SELECT p.pg_payment_reference AS pg_payment_reference "
									+ " FROM pcet AS p INNER JOIN epgm AS e ON p.pg_id=e.pg_id where " 
									+ " p.pg_payment_reference = :Epg_payment_reference and e.epg_id = :epg_id ")
							.addScalar("pg_payment_reference",StandardBasicTypes.STRING)

							.setParameter("Epg_payment_reference", rec.getEpg_payment_reference())
							.setParameter("epg_id", rec.getEpg_id());
					Object e1=query1.uniqueResult();
					if(e1==null) {
						rec.setCreate_flag("true");
					}
				}	 		
			}else if (((String)appData.get(Constants.PAYMENT_TYPE)).equals(Constants.PULL)){
				if(appData!=null && appData.containsKey(Constants.EPG_REVERSAL_DETAIL_FLAG)) {
					if(((String)appData.get(Constants.EPG_REVERSAL_DETAIL_FLAG)).equals(Constants.NO)&&rec.getDr_cr_ind().equals(Constants.DR_IND)) {
						log.debug("*******Reversal when orig details present*******");
						Query query = portalSession.getCoreSession().createQuery(" from Payment_Consumer_Table where "
								+ "pg_txn_id = :pg_txn_id ")
								.setParameter("pg_txn_id", rec.getPg_txn_id());
						Payment_Consumer_Table pcet = (Payment_Consumer_Table)query.uniqueResult();
						if(pcet!=null) {
							log.debug("PCET RECORD NOT NULL"+pcet.getPayment_reference());
							Query query1 = portalSession.getCoreSession().createSQLQuery(" select p.pg_txn_id as pg_txn_id,p.pg_payment_reference as pg_payment_reference, "
									+ " p.amt as amt, p.payment_date as payment_date from pcet as p inner join pmet as e on p.payment_reference=e.payment_reference where "
									+ " e.original_reference = :original_reference ")
									.addScalar("pg_txn_id",StandardBasicTypes.STRING)
									.addScalar("pg_payment_reference",StandardBasicTypes.STRING)
									.addScalar("amt",StandardBasicTypes.DOUBLE)
									.addScalar("payment_date",StandardBasicTypes.DATE)
									.setParameter("original_reference",pcet.getPayment_reference());
							@SuppressWarnings("unchecked")
							List<Object[]> rev_list = query1.list();
							if(rev_list == null) {
								log.debug("no reversal record is there in pcet");
								throw new PortalException(PortalException.TRANS_NOT_EXIST);
							}
							//date to be added
							log.debug("list"+rev_list.toString()+" "+rev_list.size());
							int count = 0;
							for(Object[] row : rev_list) {
								if(rec.getTransaction_amt()==(double)row[2] && CommonUtil.setDateStart(rec.getTransaction_date()).equals(CommonUtil.setDateStart((Date)row[3]))){
									log.debug("new record"+rec.getPg_txn_id()+" "+rec.getEpg_payment_reference());
									rec.setPg_txn_id((String)row[0]);
									rec.setEpg_payment_reference((String)row[1]);
									rec.setTdr_amt(0);
									rec.setService_tax_amt(0);
									log.debug("new record"+rec.getPg_txn_id()+" "+rec.getEpg_payment_reference());
									count++;
								}
							}
							if(count>1) {
								throw new PortalException(PortalException.MORE_THAN_ONE_REV);
							}
						}else {
							log.debug("no transaction in pcet for that reference");
							throw new PortalException(PortalException.TRANS_NOT_EXIST);
						}

					}else {
						log.debug("*********Original Transaction*******");
						Query query = portalSession.getCoreSession()
								.createSQLQuery(" SELECT p.pg_payment_reference as pg_payment_reference FROM pcet AS p "
										+ " INNER JOIN epgm AS e ON p.pg_id = e.pg_id where " 
										+ " e.epg_id = :epg_id and "
										+ " p.pg_txn_id = :pg_txn_id ")
								.addScalar("pg_payment_reference",StandardBasicTypes.STRING)
								.setParameter("epg_id", rec.getEpg_id())
								.setParameter("pg_txn_id", rec.getPg_txn_id());
						String epg_payment_reference = (String)query.uniqueResult();
						if(!CommonUtil.isSet(epg_payment_reference)) {
							//then it may be a claimed record
							Query query1 = portalSession.getCoreSession().createQuery("from PG_PSN where session_id=:pg_txn_id")
									.setParameter("pg_txn_id",rec.getPg_txn_id());
							log.debug("searching record in pg_psn");
							PG_PSN pg_psn = (PG_PSN) query1.uniqueResult();
							if(pg_psn==null) {
								log.debug("no transaction in pg_psn for that reference");
								throw new PortalException(PortalException.TRANS_NOT_EXIST);
							}else {
								if(pg_psn.getState()=='S') {
									log.debug("searching record in psn for claimed one");
									Query query2 = portalSession.getCoreSession().createQuery("from PSN where session_id="
											+ ":payment_reference")
											.setParameter("payment_reference",pg_psn.getPayReference());
									PSN psn=(PSN)query2.uniqueResult();
									if(psn!=null && psn.getSubStatus()=='N') {
										//it is in to be claimed status
										rec.setPg_txn_id(pg_psn.getSessionId());
										rec.setEpg_payment_reference(psn.getSessionId());
									}else {
										log.debug("no corresponding attempt in psn for that record in pg_psn");
										throw new PortalException(PortalException.TRANS_NOT_EXIST);
									}
								}
							}
						}else {
							rec.setEpg_payment_reference(epg_payment_reference);
						}
					}
				}
			}
		}

		if(rec.getEpg_id().equals(Constants.RAZORPAY)) {
			String payment_type =rec.getPayment_type().split("#")[0].concat(rec.getPayment_type().split("#")[1]);
			log.debug("transaction type"+payment_type);
			switch(payment_type) {
			case "creditcard" :
				rec.setPayment_type(Constants.CREDIT_CARD);
				break;
			case "debitcard" :
				rec.setPayment_type(Constants.DEBIT_CARD);
				break;
			case "creditemi" :
				rec.setPayment_type(Constants.EMI);
				break;
			case "netbanking" :
				rec.setPayment_type(Constants.NET_BANKING);
				break;
			}
		}
	}
	public static void validatePgId(PortalSession portalSession, String pg_id) throws PortalException {
		EPGMT epgmt = fetchPGInfo(portalSession,pg_id);
		if(epgmt == null){
			throw new PortalException(PortalException.INVALID_PG_ID);
		}
		return;
	}
}

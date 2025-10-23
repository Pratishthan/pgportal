package com.fonepaisa.portal.common;

import java.io.IOException;
import java.sql.Blob;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.BPIH;
import com.fonepaisa.portal.dto.inquiry.BPIFormattedData;
import com.fonepaisa.portal.dto.process.BankReferenceDetailsObj;
import com.fonepaisa.portal.exception.PortalException;

public class BPIHUtil {
	static Logger log = Logger.getLogger(BPIHUtil.class);
	
	@SuppressWarnings("unchecked")
	public static List<BPIH> fetchBpihRecs(PortalSession portalSession,
			String fromDate,String endDate,String bankAcctId,Character tranType) throws PortalException{
		String hbmQuery=  "";
		hbmQuery += " 1 = 1 ";
		
		if (CommonUtil.isSet(fromDate)){
			hbmQuery+=" and transfer_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if (CommonUtil.isSet(endDate)){
			hbmQuery+=" and transfer_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ";	
		}
		if(CommonUtil.isSet(bankAcctId)){
			hbmQuery += " and bank_acct_id = :bankAcctId ";
		}
		if(tranType!=null){
			hbmQuery += " and transfer_type = :tranType ";
		}
		Query query =  portalSession.getCoreSession().createQuery(" from BPIH where "+hbmQuery
				+" order by bank_acct_id, transfer_date asc");
		
		if (CommonUtil.isSet(fromDate)){
			query.setParameter("from_date", fromDate);
		}
		if (CommonUtil.isSet(endDate)){
			query.setParameter("end_date", endDate);
		}
		if(CommonUtil.isSet(bankAcctId)){
			query.setParameter("bankAcctId", bankAcctId);
		}
		if(tranType!=null){
			query.setParameter("tranType", tranType);
		}
		log.info("query "+query.getQueryString());
		List<BPIH> resultList = query.list();
		if(resultList == null || resultList.isEmpty()){
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		return resultList;
	}
	
	@SuppressWarnings({ "unused", "unchecked" })
	public static ArrayList<BPIFormattedData> fetchBPIRecsFromBlobAndFormat(PortalSession portalSession, 
			ArrayList<BPIH> bpihRecs) throws PortalException{
		
		ArrayList<BPIFormattedData> bpiFormattedData = new ArrayList<BPIFormattedData>();
		Iterator<BPIH> itr = bpihRecs.iterator();
		ObjectMapper objectMapper= new ObjectMapper();
		objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		while(itr.hasNext()) {
			BPIH bpihRec = itr.next();
			if(bpihRec.getAddnl_info() != null){
				try {
					byte[] bMessage = bpihRec.getAddnl_info().getBytes(1,(int)bpihRec.getAddnl_info().length());
					log.info(bMessage);
					JSONArray jsonArrOfRec = (JSONArray) new JSONParser().parse(new String(bMessage));
					if(jsonArrOfRec==null && jsonArrOfRec.isEmpty()) {
						log.info("No records in json");
					}
					log.debug("json parsed "+jsonArrOfRec.toString());
					ArrayList<BPI> bpiRecs = new ArrayList<BPI>();
					bpiRecs = objectMapper.readValue(jsonArrOfRec.toString(), objectMapper.getTypeFactory().constructCollectionType(List.class, BPI.class));
					bpiFormattedData.addAll(PayoutUtil.mapFetchData(bpiRecs, portalSession,bpihRec));
				} catch (SQLException | ParseException | IOException e) {
					log.error(LoggerUtil.getStackTrace(e));
				}
			}
		}
		if(bpiFormattedData==null && bpiFormattedData.isEmpty()) {
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}else {
			return bpiFormattedData;
		}
	}
}

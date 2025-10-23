package com.fonepaisa.portal.plugins.pos.payments;


import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.plugins.UploadPluginInterface;

public class MRL implements UploadPluginInterface{
	static Logger log = Logger.getLogger(MRL.class);
	private static final String RRN ="RRN";
	private static final String EMI ="EMI";
	private static final String CARDNO = "CARDNO";
	
	private static final String reference ="reference";
	private static final String card_no ="card_no";
	private static final String card_type = "card_type";
	private static final String payment_addnl_info = "payment_addnl_info";
	private static final JSONParser parser = new JSONParser();
	public JSONObject manipulate(JSONArray input_msg,JSONObject record) {
		log.info("Record "+record);
		String str = (String) record.get(card_no);
		if(str == null || str.trim().isEmpty()) {
			return record;
		}
		else if(((str).equalsIgnoreCase(EMI))) {
			return null;
		} else {
			for (int i=0; i < input_msg.size();i++){
				JSONObject input_rec=(JSONObject) input_msg.get(i);
				log.info(input_rec);
				log.info(record);
				if(((String) input_rec.get(RRN)).equalsIgnoreCase((String) record.get(reference)) && ((String) input_rec.get(CARDNO)).equalsIgnoreCase(EMI) == true) {
					log.info("Input Record "+input_rec);
					log.info("Record "+record);
					record.remove(card_type);
					record.put(card_type, "H");
					String addnl_info = (String) record.remove(payment_addnl_info);
					String[] addnl_info_list = addnl_info.split(Constants.HASH_DELIMITER);
					String payment_addnl_info = "";
					
					payment_addnl_info += addnl_info_list[0] + Constants.HASH_DELIMITER;
					payment_addnl_info += addnl_info_list[1] + Constants.HASH_DELIMITER;
					payment_addnl_info += addnl_info_list[2] + Constants.HASH_DELIMITER;
					payment_addnl_info += input_rec.get("MRLMDR") + Constants.HASH_DELIMITER;
					payment_addnl_info += input_rec.get("GST") + Constants.HASH_DELIMITER;
					payment_addnl_info += addnl_info_list[5] + Constants.HASH_DELIMITER;
					record.put(this.payment_addnl_info, payment_addnl_info);
                    break;
                }
			}
			log.info("Record "+record);
			return record;
		}
		/*
		Map<String, Object> map = new HashMap<>();
		JSONArray result  = new JSONArray();
		log.debug("REACHED3"+input_msg);
		for (Object request : input_msg) {
			log.debug("REACHED4"+request);
			JSONObject indiv = (JSONObject) parser.parse(request.toString());
			log.debug("REACHED4"+indiv);
            if(CommonUtil.isSet((String) indiv.get(REFERENCE))){
                 if((((String) indiv.get(CARD_NUMBER)).equalsIgnoreCase(EMI))) {
                     map.put((String) indiv.get(REFERENCE),indiv);
                     continue;
				}
             	log.debug("REACHED4"+indiv);
                result.add(indiv);
            }
		}
		log.debug("REACHED5"+result);
		for(Map.Entry<String, Object> entry:map.entrySet()) {
              String reference = entry.getKey();
              JSONObject reference_value = (JSONObject) entry.getValue();
              log.debug("REACHED6"+reference_value);
              for(Object request : result) {
            	  JSONObject indiv = (JSONObject) request;
            	  log.debug("REACHED6"+indiv);
                  if(((String) indiv.get(REFERENCE)).equalsIgnoreCase(reference) && ((String) indiv.get(CARD_NUMBER)).equalsIgnoreCase("EMI")== false ) {
                	  indiv.remove(CARD_TYPE);
                	  indiv.put(CARD_TYPE, "H");
                      break;
                  }
              }
          }
		log.debug("REACHED7"+result);
		return result;
		*/
	}

}

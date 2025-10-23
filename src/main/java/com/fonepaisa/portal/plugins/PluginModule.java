package com.fonepaisa.portal.plugins;


import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fonepaisa.portal.common.CommonUtil;
@Component
public class PluginModule {
	static Logger log = Logger.getLogger(PluginModule.class);
	public static UploadPluginInterface getExecutorObject(String event,String merchant_id) throws ClassNotFoundException, InstantiationException, IllegalAccessException {
		 log.info("Merchant ID"+merchant_id);
		 log.info("Event ID"+event);
		@SuppressWarnings("rawtypes")
		Class cls = Class.forName("com.fonepaisa.portal.plugins."+CommonUtil.convertExtnToPackage(event)+"."+merchant_id);
		log.info("Class ID "+cls);
		return (UploadPluginInterface)cls.newInstance();
	}
	public static JSONArray performPluginFunctionality(String merchant_id,String event,JSONArray request,JSONObject fileContents) throws JsonProcessingException, ClassNotFoundException, ParseException{
		UploadPluginInterface excuter = null;
		if(CommonUtil.isSet(merchant_id) == false) {
			log.debug("Please provide merchant id");
			return request;
		} else {
				try {
					excuter = PluginModule.getExecutorObject(event,merchant_id);
				} catch (ClassNotFoundException e) {
					throw e;
				} catch (InstantiationException e) {
					log.info(e);
				} catch (IllegalAccessException e) {
					log.info(e);
				}
		}
		return request;
	}
}

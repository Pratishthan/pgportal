package com.fonepaisa.fpportal.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.apache.log4j.Logger;
import org.everit.json.schema.Schema;
import org.everit.json.schema.ValidationException;
import org.everit.json.schema.loader.SchemaLoader;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.json.simple.parser.JSONParser;

import com.fonepaisa.fpportal.handler.CreateMerchantHandler;
import com.fonepaisa.portal.common.Constants;

public class JSONValidator {
	static Logger log = Logger.getLogger(JSONValidator.class.getName());
	public String getSourceOfFund(String source_of_fund){
		JSONParser parser =  new JSONParser();	
		InputStream is = null;
		JSONObject rawSchema = null;
		String source_of_fund1 = source_of_fund;
		try{
		is = getClass().getClassLoader().getResourceAsStream(Constants.SOURCE_OF_FUND);
		String jsonTxt = IOUtils.toString(is);
		org.json.JSONObject jsonObject = new org.json.JSONObject(jsonTxt);
		source_of_fund1 = ((String)jsonObject.get(source_of_fund));
		}
		catch(Exception e){
			log.info(e.getMessage());
		}
		return source_of_fund1; 
	}
	public List<String> validateJson(JSONObject inpObj) throws IOException, JSONException {
		InputStream is = null;
		JSONObject rawSchema = null;
		try  {
			log.info("Validating JSON...");
			  is = getClass().getClassLoader().getResourceAsStream(Constants.MERCHANT_JSON_SCHEMA);
			  String jsonTxt = IOUtils.toString(is);
		      rawSchema = new JSONObject(jsonTxt);
		      //log.info("____ : " + rawSchema.toString());
			  Schema schema = SchemaLoader.load(rawSchema);
			  schema.validate(inpObj);
			  System.out.println("Done. Successful.");
			} catch(ValidationException e) {
				log.info("inside validation exception: " );
				//log.info("____ : " + rawSchema.toString());
				e.printStackTrace();
				List<String> errors = new ArrayList<String>();
				errors.add("Errors found please fix");
		        log.info("before for loop : " + e.getCausingExceptions().size());
		        if(e.getCausingExceptions().size() == 0) {
		        	errors.add(e.getMessage());
		        	return errors;
		        }
				for(ValidationException ve: e.getCausingExceptions()) {
					log.info("inside for loop");
					String s = ve.toString().substring(ve.toString().indexOf(':') + 3, ve.toString().length());
					s = s.substring(1, s.indexOf(":"));
					String[] parts = s.split("/");
					JSONObject jobj = new JSONObject();
					jobj = rawSchema;
					for(String temp: parts) {
						if(jobj.get("type").equals("object")) {
							jobj = (JSONObject) jobj.get("properties");
							jobj = (JSONObject) jobj.get(temp);
						} else if(jobj.get("type").equals("array")) {
							jobj = (JSONObject) jobj.get("items");
						}
					}
					log.info("Error: " + jobj.get("description"));
					errors.add("Error: " + jobj.get("description"));
				}
				log.info("after for loop");
				return errors;
			} catch (JSONException e) {
				log.info("inside JSONException");
				// TODO Auto-generated catch block
				//e.printStackTrace();
			} catch (FileNotFoundException e) {
				log.info("inside FileNotFoundException");
				// TODO Auto-generated catch block
				//e.printStackTrace();
			}
		return null;
	}
}
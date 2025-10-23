package com.fonepaisa.portal.common;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.db.core.PMP;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class PropertyUtil {
	static Logger log = Logger.getLogger(PropertyUtil.class.getName());
	public static final String DFLT_TAX_SETUP="DFLT_TAX_SETUP";
	public static final String TAX_CODE_SUFFIX="_TAXCODE";
	public static String fetchValueForCorePropertyConfiguration(PortalSession portalSession, String name){
		Criteria criteria = portalSession.getCoreSession().createCriteria(PMP.class);
        criteria.add(Restrictions.eq("parameter_name",name));
        PMP rec= (PMP) criteria.uniqueResult();
        if (rec !=null){
			return rec.getParameter_value();
		}
		return "";
		
	}
	private static String fetchDefaultTaxSetupCode(PortalSession portalSession){
		return PropertyUtil.fetchValueForCorePropertyConfiguration(portalSession, DFLT_TAX_SETUP);
	}
	public static String fetchTaxSetupCode(PortalSession portalSession,String eventId){
		String taxCode=PropertyUtil.fetchValueForCorePropertyConfiguration(portalSession, eventId+TAX_CODE_SUFFIX);
		if (CommonUtil.isSet(taxCode)==false){
			return PropertyUtil.fetchDefaultTaxSetupCode(portalSession);	
		}
		return taxCode;
	}
	public  String getAuthTest() throws PortalException {
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    String authTest ="";
	    InputStream inputStream=null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            authTest=prop.getProperty(Constants.AUTH_TEST);
	            log.debug("AUTH Test "+authTest);
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	try {
				if(inputStream != null) inputStream.close();
			} catch (IOException e) {
				log.info(LoggerUtil.getStackTrace(e));
			}
	    }
	    return authTest;
	}
	public String getGodaddyURL() throws PortalException {
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    String authTest ="";
	    InputStream inputStream =null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            authTest=prop.getProperty(Constants.GO_DADDY_URL);
	            log.debug("AUTH Test "+authTest);
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	try {
	    		if(inputStream != null) {
	    			inputStream.close();
	    		}
			} catch (IOException e) {
				log.info(LoggerUtil.getStackTrace(e));
			}
	    }
	    return authTest;
	}
	public  String isAuthManagedInPlugin(String instnId) throws PortalException {
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    String authTest ="";
	    InputStream inputStream=null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            authTest=prop.getProperty(instnId+"_"+Constants.AUTH_INSTN_SPECIFIC);
	            log.error("AUTH Test"+authTest);
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	if(inputStream !=null) {
	    		try {
					inputStream.close();
				} catch (IOException e) {
					log.info(LoggerUtil.getStackTrace(e));
				}
	    	}
	    }
	    return authTest;
	}
	public  String getAuthTest(String instnId) throws PortalException {
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    String authTest ="";
	    InputStream inputStream=null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            authTest=prop.getProperty(instnId+"_"+Constants.AUTH_TEST);
	            log.error("AUTH Test"+authTest);
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	try {
				if(inputStream != null) inputStream.close();
			} catch (IOException e) {
				log.info(LoggerUtil.getStackTrace(e));
			}
	    }
	    
	    return authTest;
	}
	public  String getDownloadLocation() throws PortalException {
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    String filePath ="";
	    InputStream inputStream =null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            filePath=prop.getProperty(Constants.DOWNLOAD_LOCATION);
	            log.error("File Path "+filePath);
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	if(inputStream != null) {
	    		try {
	    			inputStream.close();
	    		} catch (IOException e) {
	    			log.info(LoggerUtil.getStackTrace(e));
	    		}
	    	}
	    }
	    return filePath;
	}
	
	public  String getUploadLocation() throws PortalException {
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    String filePath ="";
	    InputStream inputStream=null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            filePath=prop.getProperty(Constants.UPLOAD_LOCATION);
	            log.error("File Path "+filePath);
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	if(inputStream != null) {
	    		try {
					inputStream.close();
				} catch (IOException e) {
					log.info(LoggerUtil.getStackTrace(e));
				}
	    	}
	    }
	    return filePath;
	}

	
	public String getProperyValue(String const_name) throws PortalException
	{
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    String filePath ="";
	    InputStream inputStream=null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            filePath=prop.getProperty(const_name);
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	if(inputStream !=null) {
	    		try {
					inputStream.close();
				} catch (IOException e) {
					log.info(LoggerUtil.getStackTrace(e));
				}
	    	}
	    }
	    return filePath;
	}

	public JSONObject getGoogleCaptchProps() throws PortalException
	{
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    JSONObject recaptchaDetails = new JSONObject();
	    InputStream inputStream=null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            recaptchaDetails.put("captcha_website",prop.getProperty(Constants.GOOGLE_CAPTCHA_WEBSITE));
	            recaptchaDetails.put("captcha_srever_key",prop.getProperty(Constants.GOOGLE_CAPTCHA_SERVERKEY));
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	if(inputStream !=null) {
	    		try {
					inputStream.close();
				} catch (IOException e) {
					log.info(LoggerUtil.getStackTrace(e));
				}
	    	}
	    }
	    
	    return recaptchaDetails;
	}
	public String getDownloadSMS(String ref_url) throws PortalException
	{
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    String filePath ="";
		InputStream inputStream =null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            if(ref_url.equalsIgnoreCase("")){
	                filePath=prop.getProperty(Constants.DOWNLOAD_APP_SMS);
	            }
	            else{
	                filePath=prop.getProperty(Constants.REFER_APP_SMS);
	            }
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	if(inputStream !=null ) {
	    		try {
					inputStream.close();
				} catch (IOException e) {
					log.info(LoggerUtil.getStackTrace(e));
				}
	    	}
	    }
	    return filePath;
	}
	public JSONObject getCloudinaryKeys() throws PortalException{
	    String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    JSONObject jObj = new JSONObject();
	    InputStream inputStream=null;
	    try{
	        inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	        if(inputStream != null){
	            Properties prop = new Properties();
	            prop.load(inputStream);
	            jObj.put(Constants.CLOUD_NAME, prop.getProperty(Constants.CLOUD_NAME));
                jObj.put(Constants.CLOUD_API_KEY, prop.getProperty(Constants.CLOUD_API_KEY));
                jObj.put(Constants.CLOUD_API_SECRET, prop.getProperty(Constants.CLOUD_API_SECRET));
	        }
	    }catch(Exception e){
	        throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	try {
				if(inputStream !=null) inputStream.close();
			} catch (IOException e) {
				log.info(LoggerUtil.getStackTrace(e));
			}
	    }
	    return jObj;
	}
	public String getPortalProperty(String portal_value) throws PortalException
	{
		String propertyFile = Constants.PORTAL_PROPERTY_FILE;
	    String Prop_value ="";
	    InputStream inputStream=null;
	    try {
		inputStream = getClass().getClassLoader().getResourceAsStream(propertyFile);
	    if (inputStream != null){
	    	log.debug("PROPERTY FILE FOUND");
	    	Properties prop = new Properties();
	            prop.load(inputStream);
	            Prop_value=prop.getProperty(portal_value);
	    }
	    else {
	    	log.error("PROPERTY FILE NOT FOUND");
	    }
	    
	    }
	    catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    finally {
	    	if(inputStream != null) {
	    		try {
					inputStream.close();
				} catch (IOException e) {
					log.info(LoggerUtil.getStackTrace(e));
				}
	    	}
	    }
	    return Prop_value;
	}
	public String getDescription(String type,String code,Properties prop) throws PortalException{
		String description 		= "";
		String descriptionFile 	= Constants.DESCRIPTION_PROPERTIES; 
		if(type != null && code != null){
			code = type + code;
		}
		else{
			return null;
		}
		InputStream inputStream=null;
		try{
			if(prop !=null){
				description = prop.getProperty(code);
			}
			else{
				inputStream = getClass().getClassLoader().getResourceAsStream(descriptionFile);
			    if (inputStream != null){
			    	log.debug("PROPERTY FILE FOUND"+code);
			    	prop = new Properties();
			        prop.load(inputStream);
			        description = prop.getProperty(code);
			    }
			    else {
			    	log.error("PROPERTY FILE NOT FOUND");
			    }
			}
		}
		catch (Exception e){
	    	e.printStackTrace();
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
		finally {
			if(inputStream !=null) {
				try {
					inputStream.close();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
		return description;
	}
	
	public boolean createDir(String baseDir,String subDir){
	    File file = new File(baseDir+subDir);
        
        if(!file.exists()){
            System.out.println("creating directory: "+file);
            boolean result = false;
            
            try{
                file.mkdir();
                result = true;
            }catch(SecurityException e){
                // TODO
                // handle it
                return false;
            }
            if(result){
                System.out.println("Directory created");
                return true;
            }
            return false;
        }else{
            return false;
        }
	}
	
}

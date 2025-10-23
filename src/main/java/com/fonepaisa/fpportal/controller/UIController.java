package com.fonepaisa.fpportal.controller;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.dto.UpdateFeeReqDataDTO;
import com.fonepaisa.fpportal.dto.BeneCreateDTO;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.sql.Clob;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fonepaisa.fpportal.dto.FeeReqsReconcileDTO;
import com.fonepaisa.fpportal.dto.ForgotPasswordDTO;
import com.fonepaisa.fpportal.dto.MerchanListDTO;
import com.fonepaisa.fpportal.dto.ExtPgRefDTO;
import com.fonepaisa.fpportal.dto.FetchAddressTypesReconDTO;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.persistence.criteria.CriteriaBuilder.In;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import javax.servlet.http.Cookie;

import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.orm.hibernate4.HibernateJdbcException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.FileCopyUtils;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;
import org.springframework.web.servlet.ModelAndView;

import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.aatma.vo.VerifyEmailVO;
import com.fonepaisa.fpportal.branch.CsvFileCheck;
import com.fonepaisa.fpportal.branch.TranConvertClass;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.*;
import com.fonepaisa.fpportal.entity.BidderMasterTable;
import com.fonepaisa.fpportal.entity.Intimation_Event_Mapper;
import com.fonepaisa.fpportal.entity.Payment_detail_inq;
import com.fonepaisa.fpportal.entity.SchoolMasterData;
import com.fonepaisa.fpportal.entity.SchoolMasterDataUpdate;
import com.fonepaisa.fpportal.dto.downloadAppDTO;
import com.fonepaisa.fpportal.form.CsvFileForm;
import com.fonepaisa.fpportal.form.FileForm;
import com.fonepaisa.fpportal.form.LoginForm;
import com.fonepaisa.fpportal.handler.AttemptDetailHandler;
import com.fonepaisa.fpportal.handler.FetchAutoSuggestHandler;
import com.fonepaisa.fpportal.handler.HeaderFilterHandler;
import com.fonepaisa.fpportal.handler.ServiceRequestHandler;
import com.fonepaisa.fpportal.handler.WalletPromoIn;
import com.fonepaisa.fpportal.persistence.PropertyHandler;
import com.fonepaisa.fpportal.persistence.SecureStoreHandler;
import com.fonepaisa.portal.security.HashGenerator;
import com.fonepaisa.portal.security.MessageSignatory;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.fpportal.util.Luhn;
import com.fonepaisa.fpportal.util.SchoolCommonFunctions;
import com.fonepaisa.fpportal.vo.ASDConfirmPaymentVO;
import com.fonepaisa.fpportal.vo.ConfirmPaymentVO;
import com.fonepaisa.fpportal.vo.MerchantMapVO;
import com.fonepaisa.fpportal.vo.RequestPaymentMsgVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.Consumer_Master_Table;
import com.fonepaisa.portal.db.core.MerchantTender;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.db.core.PDT;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.merchleads.FMTJoinFCT;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.dto.SIRequestRegisterDTO;
import com.fonepaisa.portal.dto.common.AttemptDetailDTO;
import com.fonepaisa.portal.dto.common.InquirePayList;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.opencsv.CSVParser;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.bean.BeanToCsv;
import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvToBean;

@Controller
public class UIController {
    @Autowired
    UIService uiService;
    @Autowired
    ServiceRequestHandler serviceRequestHandler;
    @Autowired
    HeaderFilterHandler headerFilterHandler;
    @Autowired
    UautDAO uautDao;
    @Autowired
    DBHelperDAO dbHelperDao;
    @Autowired
	AsyncCallerService asyncCallerService;
    @Autowired
    IntimationController intimationController;
    @Autowired
    AttemptDetailHandler attemptDetailHandler;
    Logger logger = Logger.getLogger(UIController.class);
	public static HashMap<String,Object> merchant_hashmap = null;

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public String login(LoginForm loginForm, HttpServletRequest request) {
/*        if(CommonUtil.checkSchoolDomain(request)){
        	return "redirect:/app/schoollogin.html";
        }else{
*/        	return "redirect:/app/login.html";
//        }
    }
    
    
    /**
     * @author Satinjal Y.
     * @deprecated
     */
    @RequestMapping(value = "/cookieChecker", method = RequestMethod.POST)
    public void cookieChecker(HttpServletRequest request, HttpServletResponse response) throws Exception {
        StringBuilder buffer = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        JSONParser jsonParser = new JSONParser();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        while ((line = reader.readLine()) != null) {
            buffer.append(line);
        }
        
        String requestString = buffer.toString();
        JSONObject requestJson = (JSONObject) jsonParser.parse(requestString);
        
        Cookie[] cookies = request.getCookies();
        if(cookies != null) {
            for (int i = 0; i < cookies.length; i++) {
                String cookieName = cookies[i].getName();
                String cookieValue = cookies[i].getValue();
                if(cookieName == "username" && cookieValue == requestJson.get("value")){
                    response.getWriter().write("{\"nextUrl\":\"login.html\"}");
                    return;
                }
            }
            response.getWriter().write("{\"nextUrl\":\"\"}");
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @SuppressWarnings("unchecked")
	@RequestMapping(value = "/submitLogin", method = RequestMethod.POST)
    public void submitLogin(HttpServletRequest request, HttpServletResponse response) throws Exception{
        
        StringBuilder buffer = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line, responseCode = "", token = "";
        JSONArray jArray;
        JSONObject loginObj = new JSONObject();
        JSONParser jsonParser = new JSONParser();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        while ((line = reader.readLine()) != null) {
            buffer.append(line);
        }
        
        String requestString = buffer.toString();
        logger.debug ("Incoming request: login");
        JSONObject requestJson = (JSONObject) jsonParser.parse(requestString);
        if (!StringUtils.isEmpty(requestJson.get("userId")) && !StringUtils.isEmpty(requestJson.get("password")) && !StringUtils.isEmpty(requestJson.get("instnId"))) {
            byte byt[] = requestJson.get("password").toString().getBytes();
            MessageDigest mdigest = MessageDigest.getInstance("SHA-1");
            for (int i = 0; i < 3; i++) {
                byt = mdigest.digest(byt);
            }
            String str = CommonUtil.bytesToHexString(byt);
            org.json.simple.JSONArray jsonArray = uiService.sendLoginRequest(requestJson.get("instnId").toString(),requestJson.get("userId").toString(), str);
            
            try {
                jArray = (JSONArray) jsonParser.parse(jsonArray.toJSONString());
                loginObj = (JSONObject) jArray.get(1);
                responseCode = (String) loginObj.get("response_code");
                token = (String) loginObj.get("token");
                request.getSession().setAttribute("restoken", token);
                request.getSession().setAttribute("userId", requestJson.get("userId").toString());
                request.getSession().setAttribute("password", requestJson.get("password").toString());
                } catch (ParseException e){
               //loginObj.put("nextUrl", "forgot_Password.html");
                e.printStackTrace();
            }
            if (responseCode.endsWith("0000")){
            	if(merchant_hashmap == null){
            		merchant_hashmap = new HashMap<String,Object>();
            		asyncCallerService.generateMerchantInfoHM();
            	}
            	PropertyUtil propertyUtil = new PropertyUtil();
            	String user_category = "";
            	if(loginObj.containsKey(AATMAConstants.USER_CATEGORY)){
            		user_category = (String) loginObj.get(AATMAConstants.USER_CATEGORY);
            	}
            	String role			 = (String) loginObj.get(AATMAConstants.ROLES);
            	if(role.equals(Constants.CONSUMER_ROLE)){
            		if(user_category!=null && !user_category.trim().isEmpty()){
            			String allowed_cat_user_login = propertyUtil.getPortalProperty(Constants.ALLOWED_CAT_USER_LOGIN);
            			if(allowed_cat_user_login.contains(user_category)){
            				logger.info("login allowed so going ahead");
            			}else{
            				loginObj.put("response_code", "7999");
	            			loginObj.put("response_message", "No Login allowed");
	            			response.getWriter().write(loginObj.toString());
            			}
            		}
            	}
        		String secure_flag = propertyUtil.getProperyValue(com.fonepaisa.portal.common.Constants.COOKIE_SECURE_FLAG);
                response.addHeader("SET-COOKIE", "user_id=" + loginObj.get("user_id").toString() + secure_flag);
                response.addHeader("SET-COOKIE", "token=" + loginObj.get("token").toString() + secure_flag);
                response.addHeader("SET-COOKIE", "instn_id=" + loginObj.get("instn_id").toString() + secure_flag);
                response.addHeader("SET-COOKIE", "fmt_user_id=" + loginObj.get("fmt_user_id").toString() + secure_flag);
                response.addHeader("SET-COOKIE", "merch_id=" + loginObj.get("instn_id").toString() + secure_flag);
                response.addHeader("SET-COOKIE", "device_id=" + loginObj.get("device_id").toString() + secure_flag);
                //String instn_class = null;
                String menu_options = "";
                try{
                	menu_options = uautDao.fetchUserMenu(requestJson.get("instnId").toString(),loginObj.get("roles").toString(),response,secure_flag);
                	String instn_class = uautDao.checkInstnClass(requestJson.get("instnId").toString());
                	loginObj.put("instn_class",instn_class);
                	if(Constants.SUB_PARTY_INSTN_CLASSES.contains(instn_class)) {
                			loginObj.put("master_instn",uautDao.fetchMaterPartyInstn(requestJson.get("instnId").toString()));
                	}else {
                		loginObj.put("master_instn",requestJson.get("instnId").toString());
                	}
                	String version = propertyUtil.getProperyValue(com.fonepaisa.portal.common.Constants.VERSION);
                	if(menu_options.contains("?")){
                		menu_options  = menu_options.split(Pattern.quote("?"))[0];
                	}
                	menu_options += Constants.VERSIONING_SUB_STR + version;
                } catch(PortalException e){
                	logger.error("Exception caught: This merchant is not mapped to any html page in databese [See USER_ROLE table for more info]");
                }
                logger.info("__" + menu_options);
                logger.debug("HOST IN HEADER"+request.getHeader("Host").toString());
           		loginObj.put("nextUrl", menu_options);
                response.getWriter().write(loginObj.toString());
                } else {
                response.getWriter().write(loginObj.toString());
            }
        }
    }
//##############################################################################
    /**
     * @author Satinjal Y.
     */
    @CrossOrigin(origins = "https://www.fonepaisa.com")
    @RequestMapping(value = "/get/store_details", method = RequestMethod.POST)
    public @ResponseBody GetStoreDetails getStoreDetails(@RequestBody GetStoreDetails getStoreDTO, HttpServletRequest request)throws Exception{    	

        logger.info("getStoreDTO Request Received");
        logger.info("__ " + getStoreDTO.toString());
        try {
        	getStoreDTO = (GetStoreDetails)headerFilterHandler.process(MessageConstants.GET_STORE_DETAILS, getStoreDTO, request);
        	logger.info("____" + getStoreDTO.toString());
        	GetStoreDetails responseDTO=(GetStoreDetails)serviceRequestHandler.process(MessageConstants.GET_STORE_DETAILS,getStoreDTO);
      		return responseDTO;
        }
        catch(PortalException e){
        	getStoreDTO.setResponseCode(PortalException.getCode(e.getMessage()));
        	getStoreDTO.setResponseMessage(PortalException.getDescription(e.getMessage()));
            logger.info("ChangePassword Request Failed ["+getStoreDTO.getResponseCode()+"]["+getStoreDTO.getResponseMessage()+"]");
            return getStoreDTO;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @CrossOrigin(origins = "https://www.fonepaisa.com")
    @RequestMapping(value = "/shorturl", method = RequestMethod.POST)
    public ModelAndView payByShortURL(@ModelAttribute("SpringWeb") PayUsingShortUrlDTO getStoreDTO, HttpServletRequest request)throws Exception{    	

        logger.info("getStoreDTO Request Received");
        logger.info("__ " + getStoreDTO.toString());
        try {
        	getStoreDTO = (PayUsingShortUrlDTO)headerFilterHandler.process(MessageConstants.SHORT_URL_PAYMENT, getStoreDTO, request);
        	logger.info("____" + getStoreDTO.toString());
        	PayUsingShortUrlDTO responseDTO=(PayUsingShortUrlDTO)serviceRequestHandler.process(MessageConstants.SHORT_URL_PAYMENT,getStoreDTO);
        	PropertyUtil propertyUtil = new PropertyUtil();
      		String paymentTypes = propertyUtil.getProperyValue(com.fonepaisa.portal.common.Constants.SHORTURL_PAYMENT_TYPES);
      		paymentTypes = paymentTypes == null?"":paymentTypes;
        	return this.forwardPaymentRequest(responseDTO.getPaymentReference(),paymentTypes,Constants.PG_FP_CONTEXT);
        }
        catch(PortalException e){
      		return this.forwardPaymentRequest("","",Constants.PG_FP_CONTEXT);
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/change/password", method = RequestMethod.POST)
    public @ResponseBody ChangePasswordDTO changePassword(@RequestBody ChangePasswordDTO changePasswd, HttpServletRequest request)throws Exception{    	

        logger.info("ChangePassword Request Received");
        try {
        	changePasswd = (ChangePasswordDTO)headerFilterHandler.process(MessageConstants.CHANGE_PASSWORD, changePasswd, request);
        	logger.info("____" + changePasswd.toString());
        	ChangePasswordDTO responseDTO=(ChangePasswordDTO)serviceRequestHandler.process(MessageConstants.CHANGE_PASSWORD,changePasswd);
            logger.info("getStoreDTO Request Successful");
            logger.info(responseDTO.toString());
            return responseDTO;
        }
        catch(PortalException e){
        	changePasswd.setResponseCode(PortalException.getCode(e.getMessage()));
        	changePasswd.setResponseMessage(PortalException.getDescription(e.getMessage()));
            logger.info("ChangePassword Request Failed ["+changePasswd.getResponseCode()+"]["+changePasswd.getResponseMessage()+"]");
            return changePasswd;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
	    @RequestMapping(value = "/forgotPassword", method = RequestMethod.POST)
	    public @ResponseBody ForgotPasswordDTO procForgotPassword(@RequestBody ForgotPasswordDTO forgotPassword, HttpServletRequest request)throws Exception{    	

        logger.info("ForgotPassword Request Received");
        try {
        	forgotPassword = (ForgotPasswordDTO)headerFilterHandler.process(MessageConstants.FORGOT_USER_PASSWORD, forgotPassword, request);
        	logger.info("____" + forgotPassword.toString());
        	ForgotPasswordDTO responseDTO=(ForgotPasswordDTO)serviceRequestHandler.process(MessageConstants.FORGOT_USER_PASSWORD,forgotPassword);
            logger.info("ForgotPassword Request Successful");
            logger.info(responseDTO.toString());
            return responseDTO;
        }
        catch(PortalException e){
            forgotPassword.setResponseCode(PortalException.getCode(e.getMessage()));
            forgotPassword.setResponseMessage(PortalException.getDescription(e.getMessage()));
            logger.info("ProcForgotPassword Request Failed ["+forgotPassword.getResponseCode()+"]["+forgotPassword.getResponseMessage()+"]");
            return forgotPassword;
        }
    }
	    @RequestMapping(value = "/file/upload", method = RequestMethod.POST)
	    public @ResponseBody FileUploadDTO fileUpload(HttpServletRequest request, FileUploadDTO file_upload) throws ParseException,
	    PortalException, IOException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
	        logger.info("Request Bulk Upload Recieved__ Data "+file_upload.toString());
	        try {
	        	//file_upload = (FileUploadDTO)headerFilterHandler.process(MessageConstants.FILE_UPLOAD, file_upload, request);
	        	logger.info("____" + file_upload.toString());
	        		//uiService.verifyGoogleCaptcha(file_upload.getCaptch_response());
	            	uiService.file_upload(request, file_upload);
	                file_upload.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
	                file_upload.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
	                logger.info(file_upload.toString());
	            }catch (JSONException e){
	            	file_upload.setResp_code(PortalException.getCode(e.getMessage()));
	            	file_upload.setResp_msg(PortalException.getDescription(e.getMessage()));
	            e.printStackTrace();
	        }
	        catch(Exception e){
	        	file_upload.setResp_code(PortalException.getCode(e.getMessage()));
	        	file_upload.setResp_msg(PortalException.getDescription(e.getMessage()));
	        	logger.info("Request Bulk Upload Failed ["+file_upload.getResp_code()+"] ["+file_upload.getResp_msg()+"]");
	        
	        }
	        return file_upload;
	    }
	    
	    /**
	     * @author Shyamdew K.
	     * @since  15 November,2017
	     * Description: Holiday calendar for maintenaning business days
	     * */  
	    @RequestMapping(value = "/holiday/maintainance", method = RequestMethod.POST)
	    public @ResponseBody HolidayMaintainDTO mantainHoliday(@RequestBody HolidayMaintainDTO holiday_maintain, HttpServletRequest request,HttpServletResponse response) throws
	    PortalException, IOException {
	        logger.info("Request Holiday Maintainance Recieved__ Data "+holiday_maintain.toString());
	        try {
	        	holiday_maintain = (HolidayMaintainDTO)headerFilterHandler.process(MessageConstants.HOLIDAY_MAINTENANCE, holiday_maintain, request);
	        	logger.info("Request Holiday Maintainance read "+holiday_maintain);				
				holiday_maintain = (HolidayMaintainDTO)serviceRequestHandler.process(MessageConstants.HOLIDAY_MAINTENANCE,holiday_maintain);
				logger.info("Request Holiday Maintainance processed "+ holiday_maintain);
	        }catch(PortalException e){
				e.printStackTrace();
				holiday_maintain.setResp_code(PortalException.getCode(e.getMessage()));
				holiday_maintain.setResp_msg(PortalException.getDescription(e.getMessage()));
				logger.info("Request Holiday Maintainance failed  ["+holiday_maintain.getResp_code()+"]["+holiday_maintain.getResp_msg()+"]");
	        }catch(Exception e){
	        	e.printStackTrace();
	        	holiday_maintain.setResp_code(PortalException.getCode(e.getMessage()));
	        	holiday_maintain.setResp_msg(PortalException.getDescription(e.getMessage()));
	        	logger.info("Request Holiday Maintainance Failed ["+holiday_maintain.getResp_code()+"] ["+holiday_maintain.getResp_msg()+"]");
	        }
	        return holiday_maintain;
	    }
	    /**
	     * @author Shyamdew K.
	     * @since  09 October,2017
	     * Description: to update fee status from pg call through notifier
	     * */  
	       
	    @RequestMapping(value = "/fee/status/update" ,method=RequestMethod.POST)
	    public @ResponseBody UpdateFeeReqDataDTO fetchFeeReqData(@RequestBody UpdateFeeReqDataDTO req, HttpServletRequest request,HttpServletResponse response) {
					logger.info("____" + req.toString());
					Date date = new Date();
				    long t = date.getTime();
					java.sql.Date sqldate = new java.sql.Date(t);
				    String update_id= req.getInstn_id()+"__"+req.getUser_id();
					Boolean status = uiService.updateFeeDetailOnPGResponse(req.getStatus(), req.getPay_ref(), sqldate, update_id,req.getMerchant_id(),req.getPay_mode());
					if(status){
						req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
						req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
					}
					return req;
	    }
	    /**
	     * @author Shyamdew K.
	     * @since  05 October,2017
	     * Description: to update fee status from pg call through notifier
	     * */
	    @RequestMapping(value = "/e-tender/{merch_id}", method = RequestMethod.GET)
		  public ModelAndView getBidderPage(@PathVariable("merch_id") final String merchant_id,HttpServletRequest request) throws Exception{
			logger.info("Merchant ID" + merchant_id);
	    	JSONArray tender_array = null;
	    	try{
		    	if(uiService.isMerchantExist(merchant_id)){
			    	List<MerchantTender> tender_list =  uiService.fetchTender(merchant_id);
					ModelAndView responseView = new ModelAndView(Constants.BIDDER_TENDER_PAGE);
					if(tender_list != null && tender_list.size() > 0){
						Iterator<MerchantTender> tenders_itr 	= tender_list.iterator();
						tender_array			= new JSONArray();
						while(tenders_itr.hasNext()){
							MerchantTender tender = tenders_itr.next();
							JSONObject vaObj = new JSONObject();
							vaObj.put(Constants.TENDER_ID, tender.getTender_id().toString());
							vaObj.put(Constants.NAME, tender.getName().toString());
							vaObj.put(Constants.START_DATE, tender.getStart_date().toString());
							vaObj.put(Constants.END_DATE, tender.getEnd_date().toString());
							vaObj.put(Constants.DESCRIPTION, tender.getDescription().toString());
							vaObj.put(Constants.MERCHANT_ID, tender.getMerchant_id().toString());
							if(tender.getFees() != null){
								JSONParser parser = new JSONParser();
								vaObj.put(Constants.FEES, (JSONArray)parser.parse(tender.getFees()));
							}
							tender_array.add(vaObj);
						}
					}
					responseView.addObject(Constants.TENDER_LIST,tender_array);
					return responseView;
		    	}else{
		    		ModelAndView respErrView = new ModelAndView(Constants.ERROR_404);
		    		return respErrView;
		    	}
	    	}
	    	catch(Exception e){
	    		ModelAndView respErrView = new ModelAndView(Constants.ERROR_404);
	    		return respErrView;
	    	}
	    	//ModelAndView responseView=new ModelAndView(Constants.MERCHANT_PG_ERR);
		}
	    /**
	     * @author Shyamdew K.
	     * @since  13 October,2017
	     * Description: to get the check status page for the bidder
	     * */
	    @RequestMapping(value = "/{merch_id}", method = RequestMethod.GET)
		  public ModelAndView get(@PathVariable("merch_id") final String merchant_id,HttpServletRequest request) throws Exception{
	    	
	    	if(uautDao.getInstnName(merchant_id) != null){
	    		return new ModelAndView(Constants.BIDDER_ENTRY_PAGE);
	    	}
			return new ModelAndView(Constants.ERROR_404);
	    }
	    /**
	     * @author Shyamdew K.
	     * @since  13 October,2017
	     * Description: to get the check status page for the bidder
	     * */
	    @RequestMapping(value = "/e-tender/check/{merch_id}", method = RequestMethod.GET)
		  public ModelAndView getStatusPage(@PathVariable("merch_id") final String merchant_id,HttpServletRequest request) throws Exception{
	    	if(uautDao.getInstnName(merchant_id) != null){
	    		return new ModelAndView(Constants.CHECK_STATUS_PAGE);
	    	}
	    	return new ModelAndView(Constants.ERROR_404);
	    }
	    /**
	     * @author Shyamdew K.
	     * @since  13 October,2017
	     * Description: to get the status of the payment
	     * */
	    @RequestMapping(value = "/e-tender/check/{merch_id}/{reference}", method = RequestMethod.GET)
		  public ModelAndView getStatus(@PathVariable("merch_id") final String merchant_id,@PathVariable("reference") final String reference,HttpServletRequest request) throws Exception{
	    	try{
	    		if(uautDao.getInstnName(merchant_id) != null){
			    	ModelAndView responseView = new ModelAndView(Constants.CHECK_STATUS_PAGE);
			    	FMTJoinFCT fee_structure = uiService.getFeeStructure(merchant_id,reference);
		    		ObjectMapper obj_map = new ObjectMapper(); 
		    		responseView = new ModelAndView(Constants.CHECK_STATUS_PAGE);
		    		responseView.addObject(Constants.FEES,obj_map.writeValueAsString(fee_structure));
					return responseView;
		    	}
	    	}catch(Exception e){
	    		return new ModelAndView(Constants.ERROR_404);
	    	}
	    	return new ModelAndView(Constants.ERROR_404);
	    }
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 01-10-2017
		 */
		@RequestMapping(value = "/e-tender/{merch_id}/create/invoice", method = RequestMethod.POST)
		public	@ResponseBody TenderInvoiceDTO createInvoice(@PathVariable("merch_id") final String merchant_id,@RequestBody TenderInvoiceDTO request, HttpServletRequest serv_request){
			logger.info("Create tender invoice initiated "+request);
			logger.info("Creating invoice for "+merchant_id);
			request.setInstn_id(merchant_id);
			try{
				//uiService.verifyGoogleCaptcha(request.getCaptcha_response());
				uiService.creatInvoice(request);
				logger.info("Create Tender processed "+ request.toString());
				request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}
			catch(PortalException e){
				e.printStackTrace();
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Create Tender failed  ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}catch(Exception e){
				e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.NOT_SETUP));
				request.setResp_msg(PortalException.getDescription(PortalException.NOT_SETUP));
	            logger.info("Create Tender failed  ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			logger.info("Create tender invoice failed "+request);
			return request;
		}
		@RequestMapping(value = "/e-tender/{merch_id}/get/MerchantDisclaimer", method = RequestMethod.POST)
		public	@ResponseBody FetchMerchantDisclaimerDTO fetchDisclaimer(@PathVariable("merch_id") final String merchant_id,@RequestBody FetchMerchantDisclaimerDTO request, HttpServletRequest serv_request){
			logger.info("request is :"+request.toString()); 
			String merchnat_id = request.getMerch_id();
			try{
				dbHelperDao.fetchMerchantDisclaimerData(request);
			}
			catch(Exception e){
				e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.NOT_SETUP));
				request.setResp_msg(PortalException.getDescription(PortalException.NOT_SETUP));
	            logger.info("fetch MerchantDisclaimer data failed  ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			return request;
		}
		@RequestMapping(value = "/e-tender/{merch_id}/check/tenderExpiry", method = RequestMethod.POST)
		public	@ResponseBody CheckTenderExpiryDTO checkTenderExpiry(@PathVariable("merch_id") final String merchant_id,@RequestBody CheckTenderExpiryDTO request, HttpServletRequest serv_request){
			logger.info("request is :"+request.toString()); 
			try{
				dbHelperDao.checkTenderExpiryMethod(request);
			}
			catch(Exception e){
				e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.NOT_SETUP));
				request.setResp_msg(PortalException.getDescription(PortalException.NOT_SETUP));
	            logger.info("check tender expiry  failed  ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 01-10-2017
		 */
		@RequestMapping(value = "/enquire/tender", method = RequestMethod.POST)
		public	@ResponseBody  InquireTenderDTO inquireTender(@RequestBody InquireTenderDTO request, HttpServletRequest serv_request){
			logger.info("Funds Enquire request "+request);
			try{
				request = (InquireTenderDTO)headerFilterHandler.process(MessageConstants.ENQUIRE_TENDER, request, serv_request);
				logger.info("Create Tender read "+request);				
				request = (InquireTenderDTO)serviceRequestHandler.process(MessageConstants.ENQUIRE_TENDER,request);
				logger.info("Create Tender processed "+ request.toString());
			}
			catch(PortalException e){
				e.printStackTrace();
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Create Tender failed  ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 01-10-2017
		 */
		@RequestMapping(value = "/modify/tender", method = RequestMethod.POST)
		public	@ResponseBody  ModifyTenderDTO verifyTender(@RequestBody ModifyTenderDTO request, HttpServletRequest serv_request){
			logger.info("Funds Enquire request "+request);
			try{
				request = (ModifyTenderDTO)headerFilterHandler.process(MessageConstants.VERIFY_TENDER, request, serv_request);
				logger.info("Create Tender read "+request);				
				request = (ModifyTenderDTO)serviceRequestHandler.process(MessageConstants.VERIFY_TENDER,request);
				logger.info("Create Tender processed "+ request.toString());
			}
			catch(PortalException e){
				e.printStackTrace();
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Create Tender failed  ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 01-10-2017
		 */
		@RequestMapping(value = "/create/tender", method = RequestMethod.POST)
		public	@ResponseBody  CreateTenderDTO createTender(@RequestBody CreateTenderDTO request, HttpServletRequest serv_request){
			logger.info("Funds Enquire request "+request);
			try{
				request = (CreateTenderDTO)headerFilterHandler.process(MessageConstants.CREATE_TENDER, request, serv_request);
				logger.info("Create Tender read "+request);				
				request = (CreateTenderDTO)serviceRequestHandler.process(MessageConstants.CREATE_TENDER,request);
				logger.info("Create Tender processed "+ request.toString());
			}
			catch(PortalException e){
				e.printStackTrace();
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Create Tender failed  ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 29-08-2017
		 */
		@RequestMapping(value = "/funds/enquire/bkp", method = RequestMethod.POST)
		public	@ResponseBody  InquireFundsDTO inquireFunds(@RequestBody InquireFundsDTO request, HttpServletRequest serv_request){
			logger.info("Funds Enquire request "+request);
			try{
				request = (InquireFundsDTO)headerFilterHandler.process(MessageConstants.FUNDS_INQUIRE, request, serv_request);
				logger.info("Funds Enquire read "+request);				
				request = (InquireFundsDTO)serviceRequestHandler.process(MessageConstants.FUNDS_INQUIRE,request);
				logger.info("Funds Enquire processed "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Funds Enquire failed  ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Enquire failed  ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 29-08-2017
		 * 
		 */
		@RequestMapping(value = "/funds/transfer/bkp", method = RequestMethod.POST)
		public	@ResponseBody  FundTransferDTO confirmCredits(@RequestBody FundTransferDTO request, HttpServletRequest serv_request){
			logger.info("Enable merchant pg request has been recieved "+request);
			try{
				request = (FundTransferDTO)headerFilterHandler.process(MessageConstants.FUND_TRANSFER_PROCESS, request, serv_request);
				logger.info("/funds/transfer request cookie has been set "+request);				
				request = (FundTransferDTO)serviceRequestHandler.process(MessageConstants.FUND_TRANSFER_PROCESS,request);
				logger.info("Enable pg for merchant request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("/funds/transfer Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("/funds/transfer Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 29-08-2017
		 */
		//moved to the new framework
		@Deprecated
		@RequestMapping(value = "/funds/transfer/balance/bkp", method = RequestMethod.POST)
		public	@ResponseBody  FundsTranWalletBalanceDTO getFundsTransferBalance(@RequestBody FundsTranWalletBalanceDTO request, HttpServletRequest serv_request){
			logger.info("/funds/transfer/balance request has been recieved "+request);
			try{
				request = (FundsTranWalletBalanceDTO)headerFilterHandler.process(MessageConstants.FUND_TRANSFER_WALLET_BALANCE, request, serv_request);
				logger.info("/funds/transfer/balance request cookie has been set "+request);				
				request = (FundsTranWalletBalanceDTO)serviceRequestHandler.process(MessageConstants.FUND_TRANSFER_WALLET_BALANCE,request);
				logger.info("/funds/transfer/balance request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("/funds/transfer/balance Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("/funds/transfer/balance Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}

	    /**
	     * 
		 * @author Nischal R.
		 * DATE: 04-09-2017
		 */
		@RequestMapping(value = "/funds/add", method = RequestMethod.POST)
		public	@ResponseBody  FundsAddDTO fundAddReq(@RequestBody FundsAddDTO request, HttpServletRequest serv_request){
			logger.info("Funds Add  request has been recieved "+request);
			try{
				request = (FundsAddDTO)headerFilterHandler.process(MessageConstants.FUNDS_ADD_REQ, request, serv_request);
				logger.info("Funds Add request cookie has been set "+request);
				request = (FundsAddDTO)serviceRequestHandler.process(MessageConstants.FUNDS_ADD_REQ,request);
				logger.info("Funds Add request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Funds Add has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Add Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
	     * 
		 * @author Nischal R.
		 * DATE: 04-09-2017
		 */
		@RequestMapping(value = "/otp/process", method = RequestMethod.POST)
		public	@ResponseBody  ProcessOtpDTO fundAddReq(@RequestBody ProcessOtpDTO request, HttpServletRequest serv_request){
			logger.info("Funds Add  request has been recieved "+request);
			try{
				request = (ProcessOtpDTO)headerFilterHandler.process(MessageConstants.PROCESS_OTP, request, serv_request);
				logger.info("Funds Add request cookie has been set "+request);
				request = (ProcessOtpDTO)serviceRequestHandler.process(MessageConstants.PROCESS_OTP,request);
				logger.info("Funds Add request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Funds Add has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Add Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 04-08-2017
		 */
		@RequestMapping(value = "/merchant/epg/enable", method = RequestMethod.POST)
		public	@ResponseBody  PGEnableDTO enableMerchantPG(@RequestBody PGEnableDTO request, HttpServletRequest serv_request){
			logger.info("Enable merchant pg request has been recieved "+request);
			try{
				request = (PGEnableDTO)headerFilterHandler.process(MessageConstants.ENABLE_MERCHANT_PG, request, serv_request);
				logger.info("Enable pg for merchant request cookie has been set "+request);				
				request = (PGEnableDTO)serviceRequestHandler.process(MessageConstants.ENABLE_MERCHANT_PG,request);
				logger.info("Enable pg for merchant request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Enable pg for merchant Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Add Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 10-07-2017
		 */
		@RequestMapping(value = "/fetch/bin/detail", method = RequestMethod.POST)
		public	@ResponseBody  BinDetailDTO splitPayoutInquireDetail1(@RequestBody BinDetailDTO request, HttpServletRequest serv_request){
			logger.info("Fetch Bin  Detail inquiry request has been recieved "+request);
			try{
				request = (BinDetailDTO)headerFilterHandler.process(MessageConstants.FETCH_BIN_DETAIL, request, serv_request);
				logger.info("Fetch Bin  Detail inquiry request cookie has been set "+request);
				request = (BinDetailDTO)serviceRequestHandler.process(MessageConstants.FETCH_BIN_DETAIL,request);
				logger.info("Fetch Bin  Detail inquiry request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Fetch Bin  Detail inquiry Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Add Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 29-06-2017
		 */
		@RequestMapping(value = "/split/payout/inquire/detail", method = RequestMethod.POST)
		public	@ResponseBody  SplitInqireDetailDTO splitPayoutInquireDetail(@RequestBody SplitInqireDetailDTO request, HttpServletRequest serv_request){
			logger.info("Payout bank Detail inquiry request has been recieved "+request);
			try{
				request = (SplitInqireDetailDTO)headerFilterHandler.process(MessageConstants.SPLIT_PAYOUT_INQUIRE_DETAIL, request, serv_request);
				logger.info("Payout bank Detail inquiry request cookie has been set "+request);
				request = (SplitInqireDetailDTO)serviceRequestHandler.process(MessageConstants.SPLIT_PAYOUT_INQUIRE_DETAIL,request);
				if(request.getTran_list() == null || request.getTran_list().size() == 0){
					request.setResp_code(PortalException.getCode(PortalException.NO_ENTRIES_FOUND));
					request.setResp_msg(PortalException.getDescription(PortalException.NO_ENTRIES_FOUND));
				}
				else{
					request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
					request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
				}
				logger.info("Payout bank Detail inquiry request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Payout bank Detail inquiry Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Add Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 28-06-2017
		 */
		@RequestMapping(value = "/split/payout/inquire", method = RequestMethod.POST)
		public	@ResponseBody  PayoutBankDetailDTO splitPayoutInquire(@RequestBody PayoutBankDetailDTO request, HttpServletRequest serv_request){
			logger.info("Payout bank Detail inquiry request has been recieved "+request);
			try{
				request = (PayoutBankDetailDTO)headerFilterHandler.process(MessageConstants.SPLIT_PAYOUT_INQUIRE, request, serv_request);
				logger.info("Payout bank Detail inquiry request cookie has been set "+request);
				request = (PayoutBankDetailDTO)serviceRequestHandler.process(MessageConstants.SPLIT_PAYOUT_INQUIRE,request);
				if(request.getTran_list() == null || request.getTran_list().size() == 0){
					request.setResp_code(PortalException.getCode(PortalException.NO_ENTRIES_FOUND));
					request.setResp_msg(PortalException.getDescription(PortalException.NO_ENTRIES_FOUND));
				}
				else{
					request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
					request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
				}
				logger.info("Payout bank Detail inquiry request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("Payout bank Detail inquiry Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 13-06-2017
		 */
		@RequestMapping(value = "/split/tran/inquire", method = RequestMethod.POST)
		public	@ResponseBody  SplitTranInquireDTO inquireSplitTransaction(@RequestBody SplitTranInquireDTO request, HttpServletRequest serv_request){
			logger.info("split transaction inquiry request has been recieved "+request);
			try{
				request = (SplitTranInquireDTO)headerFilterHandler.process(MessageConstants.SPLIT_TRAN_INQUIRE, request, serv_request);
				logger.info("split transaction inquiry request cookie has been set "+request);
				request = (SplitTranInquireDTO)serviceRequestHandler.process(MessageConstants.SPLIT_TRAN_INQUIRE,request);
				logger.info("split transaction inquiry request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				e.printStackTrace();
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("split transaction inquiry Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Add Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 09-06-2017
		 */
		@RequestMapping(value = "/autosuggest/detail/fetch", method = RequestMethod.POST)
		public	@ResponseBody  FetchAutoSuggestDTO fetchAttemptDetailsa(@RequestBody FetchAutoSuggestDTO request, HttpServletRequest serv_request)throws PortalException{
			logger.info("autosuggest detail fetch request has been recieved "+request);
			try{
				request = (FetchAutoSuggestDTO)headerFilterHandler.process(MessageConstants.FETCH_AUTO_SUGGEST_DETAIL, request, serv_request);
				logger.info("autosuggest detail fetch request cookie has been set "+request);
				request = (FetchAutoSuggestDTO)serviceRequestHandler.process(MessageConstants.FETCH_AUTO_SUGGEST_DETAIL,request);
				logger.info("autosuggest detail fetch request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("autosuggest detail fetch Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Add Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
	     * 
		 * @author shyamdew k.
		 * DATE: 29-05-2017
		 */
		@RequestMapping(value = "/attempt/details/fetch", method = RequestMethod.POST)
		public	@ResponseBody  AttemptDetailDTO fetchAttemptDetails(@RequestBody AttemptDetailDTO request, HttpServletRequest serv_request)throws PortalException{
			logger.info("feedback messages request has been recieved "+request);
			try{
				request = (AttemptDetailDTO)headerFilterHandler.process(MessageConstants.FETCH_ATTEMPT_DETAIL, request, serv_request);
				logger.info("feedback messages cookie has been set "+request);
				request = (AttemptDetailDTO)serviceRequestHandler.process(MessageConstants.FETCH_ATTEMPT_DETAIL,request);
				logger.info("feedback messages request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("feedback messages Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Add Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
	    /**
		 * @author shyamdew k.
		 * DATE: 24-05-2017
		 */
		@RequestMapping(value = "/feedback/messages", method = RequestMethod.POST)
		public	@ResponseBody  ContactFeedbackDTO fetchContactMesaages(@RequestBody ContactFeedbackDTO request, HttpServletRequest serv_request)throws PortalException{
			logger.info("feedback messages request has been recieved "+request);
			try{
				request = (ContactFeedbackDTO)headerFilterHandler.process(MessageConstants.CONTACT_FEEDBACK_INFO, request, serv_request);
				logger.info("feedback messages cookie has been set "+request);
				request = (ContactFeedbackDTO)serviceRequestHandler.process(MessageConstants.CONTACT_FEEDBACK_INFO,request);
				logger.info("feedback messages request has been processed successfully "+ request.toString());
			}
			catch(PortalException e){
				request.setResp_code(PortalException.getCode(e.getMessage()));
				request.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.info("feedback messages Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
			}
			catch(Exception e){
	        	e.printStackTrace();
				request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
				request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
	            logger.info("Funds Add Request has been failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
	        }
			return request;
		}
    /**
	 * @author shyamdew k.
	 * DATE: 08-05-2017
	 */
	@RequestMapping(value = "/tdr/calc", method = RequestMethod.POST)
	public	@ResponseBody  CalcTdrDTO processCalcTDRRequest(@RequestBody CalcTdrDTO request, HttpServletRequest serv_request)throws PortalException{
		logger.info("TDR calculation request has been recieved "+request);
		try{
			request = (CalcTdrDTO)headerFilterHandler.process(MessageConstants.CALC_TDR, request, serv_request);
			logger.info("TDR calculation cookie has been set "+request);
			request = (CalcTdrDTO)serviceRequestHandler.process(MessageConstants.CALC_TDR,request);
			logger.info("TDR calculation request has been calculated successfully "+ request.toString());
		}
		catch(PortalException e){
			request.setResponse_code(PortalException.getCode(e.getMessage()));
			request.setResponse_message(PortalException.getDescription(e.getMessage()));
            logger.info("TDR calculation Request has been failed ["+request.getResponse_code()+"]["+request.getResponse_message()+"]");
		}
		catch(Exception e){
        	e.printStackTrace();
			request.setResponse_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			request.setResponse_message(PortalException.getDescription(PortalException.SYSTEM_ERROR));
            logger.info("Funds Add Request has been failed ["+request.getResponse_code()+"]["+request.getResponse_message()+"]");
        }
		return request;
	}
	/**
	 * @author shyamdew k.
	 */
	@RequestMapping(value = "/process/reversal", method = RequestMethod.POST)
	public	@ResponseBody  ProcessReversalRequestDTO processReversalRequest(@RequestBody ProcessReversalRequestDTO request, HttpServletRequest serv_request)throws PortalException{
		logger.info("/process/reversal request recieved "+request);
		try{
			request = (ProcessReversalRequestDTO)headerFilterHandler.process(MessageConstants.PROCESS_REVERSAL_REQUEST, request, serv_request);
			logger.info("/process/reversal cookie setted "+request);
			request = (ProcessReversalRequestDTO)serviceRequestHandler.process(MessageConstants.PROCESS_REVERSAL_REQUEST,request);
			logger.info("/process/reversal request successfully "+request.toString());
		}
		catch(PortalException e){
			request.setResp_code(PortalException.getCode(e.getMessage()));
			request.setResp_msg(PortalException.getDescription(e.getMessage()));
            logger.info("/process/reversal Request Failed ["+request.getResp_code()+"]["+request.getResp_msg()+"]");
		}
		catch(Exception e){
        	e.printStackTrace();				
        	request.setResp_code(PortalException.getCode(PortalException.SYSTEM_ERROR));
			request.setResp_msg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
        }
		return request;
	}
	/**
     * @author shyamdew k.
     */
    @RequestMapping(value = "/fetch/external_pg_reference", method = RequestMethod.POST)
    public @ResponseBody ExtPgRefDTO extPgRefDTO(@RequestBody ExtPgRefDTO extPgRefDTO, HttpServletRequest request)throws PortalException{    	
        logger.info("/fetch/external_pg_reference Request Received"+extPgRefDTO);
        try {
        	extPgRefDTO = (ExtPgRefDTO)headerFilterHandler.process(MessageConstants.FETCH_EXTERNAL_PG_REFERENCE, extPgRefDTO, request);
        	logger.info("____" + extPgRefDTO.toString());
        	extPgRefDTO = (ExtPgRefDTO)serviceRequestHandler.process(MessageConstants.FETCH_EXTERNAL_PG_REFERENCE,extPgRefDTO);
            logger.info("/fetch/external_pg_reference Request Successful");
            logger.info(extPgRefDTO.toString());
        }
        catch(PortalException e){
        	extPgRefDTO.setResponseCode(PortalException.getCode(e.getMessage()));
        	extPgRefDTO.setResponseMsg(PortalException.getDescription(e.getMessage()));
            logger.info("/fetch/external_pg_reference Request Failed ["+extPgRefDTO.getResponseCode()+"]["+extPgRefDTO.getResponseMsg()+"]");
        }
        catch(Exception e){
        	e.printStackTrace();
        	extPgRefDTO.setResponseCode(PortalException.getCode(PortalException.SYSTEM_ERROR));
        	extPgRefDTO.setResponseMsg(PortalException.getDescription(PortalException.SYSTEM_ERROR));
        }
        return extPgRefDTO;
    }
    /**
     * @author shyamdew k.
     */
    @RequestMapping(value = "/inquire/reversal", method = RequestMethod.POST)
    public @ResponseBody InquireReversalDTO inquireReversal(@RequestBody InquireReversalDTO requestDTO, HttpServletRequest request)throws Exception{
    	logger.info("/inquire/reversal Request Received"+requestDTO);
    	InquireReversalDTO responceDTO = null;
    	try{
    		responceDTO = (InquireReversalDTO)headerFilterHandler.process(MessageConstants.INQUIRE_REVERSAL, requestDTO, request);
    		logger.info("/inquire/reversal cookie setted successfully"+responceDTO);
    	    responceDTO =(InquireReversalDTO)serviceRequestHandler.process(MessageConstants.INQUIRE_REVERSAL,responceDTO);
    	    logger.info("/inquire/reversal request completed successfully"+responceDTO);
    	}
    	catch(PortalException e){
    		responceDTO.setResp_code(PortalException.getCode(e.getMessage()));
    		responceDTO.setResp_msg(PortalException.getDescription(e.getMessage()));
            logger.info("GetMerchantList Request Failed ["+responceDTO.getResp_code()+"]["+responceDTO.getResp_msg()+"]");
    	}
    	return responceDTO;
    }
    /**
     * @author shyamdew k.
     */
    @RequestMapping(value = "/GetMerchantList", method = RequestMethod.POST)
    public @ResponseBody MerchanListDTO procMerchantList(@RequestBody MerchanListDTO merchantListDTO, HttpServletRequest request)throws Exception{    	
        logger.info("GetMerchantList Request Received");
        try {
        	merchantListDTO = (MerchanListDTO)headerFilterHandler.process(MessageConstants.GET_MERCHANT_LIST, merchantListDTO, request);
        	logger.info("____" + merchantListDTO.toString());
        	MerchanListDTO responceDTO=(MerchanListDTO)serviceRequestHandler.process(MessageConstants.GET_MERCHANT_LIST,merchantListDTO);
            logger.info("GetMerchantList Request Successful");
            responceDTO.setResponseCode("0000");
            return responceDTO;
        }
        catch(PortalException e){
        	merchantListDTO.setResponseCode(PortalException.getCode(e.getMessage()));
        	merchantListDTO.setResponseMessage(PortalException.getDescription(e.getMessage()));
            logger.info("GetMerchantList Request Failed ["+merchantListDTO.getResponseCode()+"]["+merchantListDTO.getResponseMessage()+"]");
            return merchantListDTO;
        }
    }
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/logout", method = RequestMethod.POST)
    public void logout(HttpServletRequest request, HttpServletResponse response) throws Exception{
        StringBuilder buffer = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line, responseCode = "";
        JSONArray jArray;
        JSONParser jsonParser = new JSONParser();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        while ((line = reader.readLine()) != null) {
            buffer.append(line);
        }
        
        String requestString = buffer.toString();
        logger.debug ("Incoming request: " + requestString);
        JSONObject requestJson = (JSONObject) jsonParser.parse(requestString);
        String token="", fmtUserName="", instnId="";;
        
        try{
        	token = requestJson.get("token").toString();
        	fmtUserName = requestJson.get("userId").toString();
            instnId = requestJson.get("instnId").toString();
        } catch(Exception e) {
        	
        }
        Cookie[] ck = request.getCookies();
        if(ck != null){
        	for(int i=0 ; i<ck.length ; i++) {
            	if(ck[i].getName().equals("token")) {
            		token = ck[i].getValue();
            	} else if(ck[i].getName().equals("fmt_user_id")) {
            		fmtUserName = ck[i].getValue();
            	} else if(ck[i].getName().equals("instn_id")) {
            		instnId = ck[i].getValue();
            	}
            }
        }
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                cookie.setValue(null);
                cookie.setMaxAge(0);
                cookie.setPath("/");
                response.addCookie(cookie);
            }
        }
        org.json.simple.JSONArray jsonArray = uiService.sendLogoutRequest(token, fmtUserName, instnId);
        try {
            jsonArray = (JSONArray) jsonParser.parse(jsonArray.toJSONString());
            JSONObject loginObj = (JSONObject) jsonArray.get(1);
            responseCode = (String) loginObj.get("response_code");
            } catch (ParseException e) {
            e.printStackTrace();
        }
        
        if (responseCode.endsWith("0000")) {
             if(CommonUtil.checkSchoolDomain(request)){
             	response.getWriter().write("{\"nextUrl\":\"schoollogin.html\"}");
             }else{
             	response.getWriter().write("{\"nextUrl\":\"login.html\"}");
             }
        }
        return;
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/merchant/payout", method = RequestMethod.POST)
    public @ResponseBody MerchantPayoutDTO merchantPayouts(@RequestBody MerchantPayoutDTO payout, HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + payout.toString());
        try{
        	payout = (MerchantPayoutDTO)headerFilterHandler.process(MessageConstants.MERCHANT_PAYOUT, payout, request);
        	logger.info("____" + payout.toString());
        	MerchantPayoutDTO payoutDTO = (MerchantPayoutDTO)serviceRequestHandler.process(MessageConstants.MERCHANT_PAYOUT, payout);
	        logger.info("merchant payout inquire request successful");
	        return payoutDTO;
        }
        catch(Exception e){
        	payout.setResponse_code(PortalException.getCode(e.getMessage()));
        	payout.setResponse_display_message(PortalException.getDescription(e.getMessage()));
        	logger.info("merchant payout Failed["+payout.getResponse_code()+"]["+payout.getResponse_display_message());
        	return payout;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/sucess/transactions", method = RequestMethod.POST)
    public @ResponseBody SucessTransDTO dashboardTransactions(@RequestBody SucessTransDTO dash, HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + dash.toString());
        try{
        	dash = (SucessTransDTO)headerFilterHandler.process(MessageConstants.GET_SUCESS_TXNS, dash, request);
        	logger.info("____" + dash.toString());
        	SucessTransDTO dashDTO = (SucessTransDTO)serviceRequestHandler.process(MessageConstants.GET_SUCESS_TXNS, dash);
	        logger.info("dashboard transactions inquire request successful");
	        return dashDTO;
        }
        catch(Exception e){
        	dash.setRespCode(PortalException.getCode(e.getMessage()));
        	dash.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("dashboard transactions Failed["+dash.getRespCode()+"]["+dash.getRespMsg());
        	return dash;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/dashboard/transactions", method = RequestMethod.POST)
    public @ResponseBody DashboardTranDTO dashboardTransactions(@RequestBody DashboardTranDTO dash, HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + dash.toString());
        try{
        	dash = (DashboardTranDTO)headerFilterHandler.process(MessageConstants.GET_DASH_TXNS, dash, request);
        	logger.info("____" + dash.toString());
        	DashboardTranDTO dashDTO = (DashboardTranDTO) serviceRequestHandler.process(MessageConstants.GET_DASH_TXNS, dash);
	        logger.info("dashboard transactions inquire request successful");
	        return dashDTO;
        }
        catch(Exception e){
        	dash.setRespCode(PortalException.getCode(e.getMessage()));
        	dash.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("dashboard transactions Failed["+dash.getRespCode()+"]["+dash.getRespMsg());
        	return dash;
        }
    }
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/dashboard/overview", method = RequestMethod.POST)
    public @ResponseBody DashOverviewDTO dashboardTxns(@RequestBody DashOverviewDTO dash
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + dash.toString());
        logger.info("Cookies= " + request.getCookies());
        try{
        	dash = (DashOverviewDTO)headerFilterHandler.process(MessageConstants.GET_DASH_HDR, dash, request);
        	logger.info("____" + dash.toString());
        	DashOverviewDTO dashDTO = (DashOverviewDTO) serviceRequestHandler.process(MessageConstants.GET_DASH_HDR, dash);
	        logger.info("dashboard overview request successful");
	        return dashDTO;
        }
        catch(PortalException e){
        	dash.setRespCode(PortalException.getCode(e.getMessage()));
        	dash.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("dashboard overview Failed["+dash.getRespCode()+"]["+dash.getRespMsg());
        	return dash;
        }catch (Exception e) {
		 e.printStackTrace();
		 return null;
		}
    }
    
    @RequestMapping(value = "/transaction/history", method = RequestMethod.POST)
    public @ResponseBody TransactionHistoryDTO transactionHis(@RequestBody TransactionHistoryDTO trans
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + trans.toString());
        logger.info("Cookies= " + request.getCookies());
        try{
        	trans = (TransactionHistoryDTO)headerFilterHandler.process(MessageConstants.GET_TRANS_HISTORY, trans, request);
        	logger.info("____" + trans.toString());
        	TransactionHistoryDTO transDTO = (TransactionHistoryDTO) serviceRequestHandler.process(MessageConstants.GET_TRANS_HISTORY, trans);
        	transDTO.setRespCode("0000");
        	transDTO.setRespMsg("transaction history details fetched successfully");
	        logger.info("transaction history request successful");
	        return transDTO;
        }
        catch(Exception e){
        	trans.setRespCode(PortalException.getCode(e.getMessage()));
        	trans.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("transaction history Failed["+trans.getRespCode()+"]["+trans.getRespMsg());
        	return trans;
        } 
    }

    /**
     * @author Rajkamal.
     */
       
    @RequestMapping(value = "/user/info", method = RequestMethod.POST)
    public @ResponseBody UserInfoDTO userInfoApi(@RequestBody UserInfoDTO info
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + info.toString());
       // logger.info("Cookies= " + request.getCookies());
       try{
        	info = (UserInfoDTO)headerFilterHandler.process(MessageConstants.GET_USER_INFO, info, request);
        	logger.info("____" + info.toString());
        	logger.info("1st level passed");
        	UserInfoDTO userDTO = (UserInfoDTO) serviceRequestHandler.process(MessageConstants.GET_USER_INFO, info);
        	userDTO.setRespCode("0000");
        	userDTO.setRespMsg("user info fetched successfully");
	        logger.info("user info request successful");
	        return userDTO; 
        }
        catch(Exception e){
        	info.setRespCode(PortalException.getCode(e.getMessage()));
        	info.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("user info Failed["+info.getRespCode()+"]["+info.getRespMsg());
        	return info; 
        }    
    }
    /**
     * @author Rajkamal.
     */
    @RequestMapping(value = "/get/menuList", method = RequestMethod.POST)
    public @ResponseBody MenuListDTO menuListApi(@RequestBody MenuListDTO menu
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + menu.toString());
        try{
        	menu = (MenuListDTO)headerFilterHandler.process(MessageConstants.FETCH_MENU_LIST, menu, request);
        	logger.info("____" + menu.toString());
        	logger.info("first level passed");
        	MenuListDTO menuDTO = (MenuListDTO) serviceRequestHandler.process(MessageConstants.FETCH_MENU_LIST, menu);
        	menuDTO.setRespCode("0000");
        	menuDTO.setRespMsg("menu List fetched successfully");
	        logger.info("get menu list request successful");
	        return menuDTO;
        }
        catch(Exception e){
        	menu.setRespCode(PortalException.getCode(e.getMessage()));
        	menu.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("get menu list Failed["+menu.getRespCode()+"]["+menu.getRespMsg());
        	return menu;
        } 
    }
    /**
     * @author Rajkamal.
     */
    @RequestMapping(value = "/available/enabled/menus", method = RequestMethod.POST)
    public @ResponseBody AvailableEnabledMenusDTO AvailableEnabled(@RequestBody AvailableEnabledMenusDTO avial
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + avial.toString());
        try{
        	avial = (AvailableEnabledMenusDTO)headerFilterHandler.process(MessageConstants.FETCH_AVAILABLE_ENABLED_MENU, avial, request);
        	logger.info("____" + avial.toString());
        	AvailableEnabledMenusDTO avialDTO = (AvailableEnabledMenusDTO) serviceRequestHandler.process(MessageConstants.FETCH_AVAILABLE_ENABLED_MENU, avial);
        	avialDTO.setRespCode("0000");
        	avialDTO.setRespMsg("Available/Enabled menus fetched successfully");
	        logger.info("Available/Enabled menus fetched successfully");
	        return avialDTO;
        }
        catch(Exception e){
        	avial.setRespCode(PortalException.getCode(e.getMessage()));
        	avial.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Available/Enabled menus Failed["+avial.getRespCode()+"]["+avial.getRespMsg());
        	return avial;
        } 
    }
    /**
     * @author Rajkamal.
     */
    @RequestMapping(value = "/updateMenuPermission", method = RequestMethod.POST)
    public @ResponseBody UpdateMenuPermissionDTO updateMenuPermissionApi(@RequestBody UpdateMenuPermissionDTO permit
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + permit.toString());
        try{
        	permit = (UpdateMenuPermissionDTO)headerFilterHandler.process(MessageConstants.UPDATE_MENU_PERMISSION, permit, request);
        	logger.info("____" + permit.toString());
        	UpdateMenuPermissionDTO permitDTO = (UpdateMenuPermissionDTO) serviceRequestHandler.process(MessageConstants.UPDATE_MENU_PERMISSION, permit);
        	permitDTO.setRespCode("0000");
        	permitDTO.setRespMsg("updateMenuPermission executed successfully");
	        logger.info("updateMenuPermission executed successfully");
	        return permitDTO;
        }
        catch(Exception e){
        	permit.setRespCode(PortalException.getCode(e.getMessage()));
        	permit.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("updateMenuPermission Failed["+permit.getRespCode()+"]["+permit.getRespMsg());
        	return permit;
        }    
    }
    
    
    @RequestMapping(value ="/check/saved/charges", method = RequestMethod.POST)
    public @ResponseBody CheckSavedChargesDTO checkSavedChargesAPI(@RequestBody CheckSavedChargesDTO checkSaved
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + checkSaved.toString());
        try{
        	checkSaved = (CheckSavedChargesDTO)headerFilterHandler.process(MessageConstants.CHECK_SAVED_CHARGES, checkSaved, request);
        	logger.info("____" + checkSaved.toString());
        	CheckSavedChargesDTO checkSavedDTO = (CheckSavedChargesDTO) serviceRequestHandler.process(MessageConstants.CHECK_SAVED_CHARGES, checkSaved);
        	checkSavedDTO.setRespCode("0000");
        	checkSavedDTO.setRespMsg("charges saved flag for merch_id fetched successfully");
	        logger.info("charges saved flag for merch_id fetched successfully");
	        return checkSavedDTO;
        }
        catch(Exception e){
        	checkSaved.setRespCode(PortalException.getCode(e.getMessage()));
        	checkSaved.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("CheckSavedChargesDTO Failed["+checkSaved.getRespCode()+"]["+checkSaved.getRespMsg());
        	return checkSaved;
        }    
    }
    @RequestMapping(value ="/charges/swap/validate", method = RequestMethod.POST)
    public @ResponseBody ChargesSwapCheckDTO chargesSwapCheckAPI(@RequestBody ChargesSwapCheckDTO checkCharges
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + checkCharges.toString());
        try{
        	checkCharges = (ChargesSwapCheckDTO)headerFilterHandler.process(MessageConstants.CHECK_CHARGE, checkCharges, request);
        	logger.info("____" + checkCharges.toString());
        	checkCharges = (ChargesSwapCheckDTO) serviceRequestHandler.process(MessageConstants.CHECK_CHARGE, checkCharges);
	        logger.info("charges check for  for merch_id fetched successfully");
	        return checkCharges;
        }
        catch(PortalException e){
        	checkCharges.setRespCode(PortalException.getCode(e.getMessage()));
        	checkCharges.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("ChargesSwapCheckDTO Failed["+checkCharges.getRespCode()+"]["+checkCharges.getRespMsg());
        	return checkCharges;
        }    
    }
    @RequestMapping(value ="/swap/charges", method = RequestMethod.POST)
    public @ResponseBody SwapChargesDTO chargesLinkCheckAPI(@RequestBody SwapChargesDTO swapCharges
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + swapCharges.toString());
        try{
        	swapCharges = (SwapChargesDTO)headerFilterHandler.process(MessageConstants.SWAP_CHARGES, swapCharges, request);
        	logger.info("____" + swapCharges.toString());
        	SwapChargesDTO swapChargesDTO = (SwapChargesDTO) serviceRequestHandler.process(MessageConstants.SWAP_CHARGES, swapCharges);
        	swapChargesDTO.setRespCode("0000");
        	swapChargesDTO.setRespMsg("swapping of charges done successfully");
	        logger.info("swapping of charges done successfully");
	        return swapChargesDTO;
        }
        catch(PortalException e){
        	e.printStackTrace();
        	swapCharges.setRespCode(PortalException.getCode(e.getMessage()));
        	swapCharges.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("SwapChargesDTO Failed["+swapCharges.getRespCode()+"]["+swapCharges.getRespMsg());
        	return swapCharges;
        }catch(Exception e ){
        	e.printStackTrace();
        	swapCharges.setRespCode("7999");
        	swapCharges.setRespMsg("SYSTEM!! ERROR");
        	logger.info("SwapChargesDTO Failed["+swapCharges.getRespCode()+"]["+swapCharges.getRespMsg());
        	return swapCharges;
        }    
    }
    @RequestMapping(value ="/get/empIdNameRecord", method = RequestMethod.POST)
    public @ResponseBody GetEmpIdNameRecordDTO empIdNameRecordAPI(@RequestBody GetEmpIdNameRecordDTO empIdRecord
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + empIdRecord.toString());
        try{
        	empIdRecord = (GetEmpIdNameRecordDTO)headerFilterHandler.process(MessageConstants.EMP_ID, empIdRecord, request);
        	logger.info("____" + empIdRecord.toString());
        	GetEmpIdNameRecordDTO getId = (GetEmpIdNameRecordDTO) serviceRequestHandler.process(MessageConstants.EMP_ID, empIdRecord);
        	getId.setRespCode("0000");
        	getId.setRespMsg("Success");
        	logger.info("data---"+getId.toString());
	        logger.info("Success");
	        return getId;
        }
        catch(PortalException e){
        	e.printStackTrace();
        	empIdRecord.setRespCode(PortalException.getCode(e.getMessage()));
        	empIdRecord.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("SwapChargesDTO Failed["+empIdRecord.getRespCode()+"]["+empIdRecord.getRespMsg());
        	return empIdRecord;
        }catch(Exception e ){
        	e.printStackTrace();
        	empIdRecord.setRespCode("7999");
        	empIdRecord.setRespMsg("SYSTEM!! ERROR");
        	logger.info("SwapChargesDTO Failed["+empIdRecord.getRespCode()+"]["+empIdRecord.getRespMsg());
        	return empIdRecord;
        }    
    }
    @RequestMapping(value ="/add/discliamer", method = RequestMethod.POST)
    public @ResponseBody addDisclaimerDTO empIdNameRecordAPI(@RequestBody addDisclaimerDTO addDisc
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + addDisc.toString());
        try{
        	addDisc = (addDisclaimerDTO)headerFilterHandler.process(MessageConstants.ADD_DISCLAIMER, addDisc, request);
        	logger.info("____" + addDisc.toString());
        	addDisclaimerDTO getId = (addDisclaimerDTO) serviceRequestHandler.process(MessageConstants.ADD_DISCLAIMER, addDisc);
        	 return getId;
        }
        catch(PortalException e){
        	e.printStackTrace();
        	addDisc.setRespCode(PortalException.getCode(e.getMessage()));
        	addDisc.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("addDisclaimerDTO Failed["+addDisc.getRespCode()+"]["+addDisc.getRespMsg());
        	return addDisc;
        }catch(Exception e ){
        	e.printStackTrace();
        	addDisc.setRespCode("7999");
        	addDisc.setRespMsg("SYSTEM!! ERROR");
        	logger.info("addDisclaimerDTO Failed["+addDisc.getRespCode()+"]["+addDisc.getRespMsg());
        	return addDisc;
        }    
    }
    @RequestMapping(value ="/get/charges/formId", method = RequestMethod.POST)
    public @ResponseBody ChargesFormIdDTO GetchargesFormIdAPI(@RequestBody ChargesFormIdDTO chargesForm
    		,HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + chargesForm.toString());
        try{
        	chargesForm = (ChargesFormIdDTO)headerFilterHandler.process(MessageConstants.CHARGES_FORM_ID, chargesForm, request);
        	logger.info("____" + chargesForm.toString());
        	ChargesFormIdDTO chargesFormIdDTO = (ChargesFormIdDTO) serviceRequestHandler.process(MessageConstants.CHARGES_FORM_ID, chargesForm);
        	chargesFormIdDTO.setRespCode("0000");
        	chargesFormIdDTO.setRespMsg("charges form id fetched successfully ");
	        logger.info("charges form id fetched successfully");
	        return chargesFormIdDTO;
        }
        catch(Exception e){
        	chargesForm.setRespCode(PortalException.getCode(e.getMessage()));
        	chargesForm.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("ChargesFormIdDTO Failed["+chargesForm.getRespCode()+"]["+chargesForm.getRespMsg());
        	return chargesForm;
        }    
    }
    
    /**
     * @author Suresh
     */
    
    @RequestMapping(value = "/lastupload/trandate", method = RequestMethod.POST)
    public @ResponseBody LastUplodTranDateDTO lastTranUploadApi (@RequestBody LastUplodTranDateDTO tran
    		,HttpServletRequest request) throws Exception{
    	logger.info("Request recieved data= " + tran.toString());
    	try{
    		tran = (LastUplodTranDateDTO)headerFilterHandler.process(MessageConstants.GET_LAST_TRAN_UPLD_DATE, tran, request);
    		logger.info("____" + tran.toString());
        	logger.info("1st level passed");
        	tran = (LastUplodTranDateDTO) serviceRequestHandler.process(MessageConstants.GET_LAST_TRAN_UPLD_DATE, tran);
    		
    		return tran;
    	}catch(PortalException e){
    		e.printStackTrace();
    		tran.setResp_code(PortalException.getCode(e.getMessage()));
    		tran.setResp_msg(PortalException.getDescription(e.getMessage()));
        	logger.info("Get Last Transtaion date upload is failed"+tran.getResp_code()+"]["+tran.getResp_msg());
        	return tran;
    		
    	}catch(Exception e){
    		e.printStackTrace();
    		tran.setResp_code("7999");
    		tran.setResp_msg("System error");
        	logger.info("Get Last Transtaion date upload is failed"+tran.getResp_code()+"]["+tran.getResp_msg());
        	return tran;

    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    /**
     * @author shyamdew k.
     */
    @RequestMapping(value = "/generate/apikey", method = RequestMethod.POST)
    public @ResponseBody APIKeyDTO genApiKey(@RequestBody APIKeyDTO apiDTO, HttpServletRequest request) throws Exception{
        logger.info("Request Generate API key Recieved__ Data" + apiDTO.toString());
        try{
        	apiDTO = (APIKeyDTO)headerFilterHandler.process(MessageConstants.GEN_API_KEY, apiDTO, request);
        	logger.info("____" + apiDTO.toString());
        	APIKeyDTO outputDTO=(APIKeyDTO)serviceRequestHandler.process(MessageConstants.GEN_API_KEY,apiDTO);
        	logger.info("request completed__");
        	return outputDTO;
        }
        catch(Exception e){
        	apiDTO.setResponse_code(PortalException.getCode(e.getMessage()));
        	apiDTO.setResponse_display_message(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Generate API Failed ["+apiDTO.getResponse_code()+"] ["+apiDTO.getResponse_display_message()+"]");
        	return apiDTO;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/download/decrkey", method = RequestMethod.POST)
	public void downloadFpDecrKey(@ModelAttribute("SpringWeb")KeyPairDTO keyDTO, HttpServletResponse response, HttpServletRequest request) throws Exception {
    	
    	logger.info("request received__" + keyDTO.toString());
    	KeyPairDTO kpDto = new KeyPairDTO();
    	
    	 try{
    		 keyDTO = (KeyPairDTO)headerFilterHandler.process(MessageConstants.GENERATE_KEY_PAIR, keyDTO, request);
         	 logger.info("____" + keyDTO.toString());
             kpDto=(KeyPairDTO)serviceRequestHandler.process(MessageConstants.GENERATE_KEY_PAIR, keyDTO);
             if(kpDto.getResp_code().equals("SUCCESS")) {
            	String decrKey = uiService.getFpDecrKey(kpDto);
         		String mimeType = "application/octet-stream";
         		response.setContentType(mimeType);
         		response.setHeader("Content-Disposition", String.format("inline; filename=fonePaisaPrivateKey.pem\""  + "\""));
         		response.setContentLength((int) decrKey.length());
         		InputStream inputStream = new ByteArrayInputStream(decrKey.getBytes(StandardCharsets.UTF_8));
         		FileCopyUtils.copy(inputStream, response.getOutputStream());
             }
             logger.info("request completed__\n" + kpDto.getPrivate_key());
         }catch(PortalException e){
             kpDto.setResp_code(PortalException.getCode(e.getMessage()));
             kpDto.setResp_msg(PortalException.getDescription(e.getMessage()));
             logger.error("Collect Request Failed ["+kpDto.getResp_code()+"]["+kpDto.getResp_msg()+"]");
         }
	}
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/download/privateKey", method = RequestMethod.POST)
	public void downloadPrivateKey(@ModelAttribute("SpringWeb")KeyPairDTO keyDTO, HttpServletResponse response, HttpServletRequest request) throws Exception {
    	
    	logger.info("request received__" + keyDTO.toString());
    	KeyPairDTO kpDto = new KeyPairDTO();
    	
    	 try{
    		 keyDTO = (KeyPairDTO)headerFilterHandler.process(MessageConstants.GENERATE_KEY_PAIR, keyDTO, request);
         	 logger.info("____" + keyDTO.toString());
             kpDto=(KeyPairDTO)serviceRequestHandler.process(MessageConstants.GENERATE_KEY_PAIR, keyDTO);
             if(kpDto.getResp_code().equals("SUCCESS")) {
         		PropertyUtil propertyUtil = new PropertyUtil();
          		String fileDownloadLoc = propertyUtil.getProperyValue(com.fonepaisa.portal.common.Constants.KEY_PAIR_LOCATION) + File.separator + "myPrivatekey.pem";
         		File file = new File(fileDownloadLoc);
         		String mimeType = URLConnection.guessContentTypeFromName(file.getName());
         		if (mimeType == null) {
         			mimeType = "application/octet-stream";
         		}
         		response.setContentType(mimeType);
         		response.setHeader("Content-Disposition", String.format("inline; filename=\"" + file.getName() + "\""));
         		response.setContentLength((int) file.length());
         		InputStream inputStream = new BufferedInputStream(new FileInputStream(file));
         		FileCopyUtils.copy(inputStream, response.getOutputStream());
             }
             logger.info("request completed__\n" + kpDto.getPrivate_key());
         }catch(PortalException e){
             kpDto.setResp_code(PortalException.getCode(e.getMessage()));
             kpDto.setResp_msg(PortalException.getDescription(e.getMessage()));
             logger.error("Collect Request Failed ["+kpDto.getResp_code()+"]["+kpDto.getResp_msg()+"]");
         }
	}
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/merchant/rsa/keypair", method = RequestMethod.POST)
    public @ResponseBody KeyPairDTO generateKeyPair(@RequestBody KeyPairDTO kp, HttpServletRequest request) throws Exception{
        logger.info("request data__ " + kp.toString());
        KeyPairDTO kpDto = new KeyPairDTO();
        try{
        	kp = (KeyPairDTO)headerFilterHandler.process(MessageConstants.GENERATE_KEY_PAIR, kp, request);
        	 logger.info("____" + kp.toString());
            kpDto=(KeyPairDTO)serviceRequestHandler.process(MessageConstants.GENERATE_KEY_PAIR, kp);
            if(kpDto.getResp_code().equals("SUCCESS")) {
            	uiService.genKeyPair(kpDto);
            }
            logger.info("request completed__\n" + kpDto.getPrivate_key());
            return kpDto;
        }catch(PortalException e){
            kpDto.setResp_code(PortalException.getCode(e.getMessage()));
            kpDto.setResp_msg(PortalException.getDescription(e.getMessage()));
            logger.error("Collect Request Failed ["+kpDto.getResp_code()+"]["+kpDto.getResp_msg()+"]");
            return kpDto;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/get/apikey", method = RequestMethod.POST)
    public @ResponseBody APIKeyDTO getAPIKey(@RequestBody APIKeyDTO apiDTO, HttpServletRequest request) throws Exception{
        logger.info("Request Get API key Recieved__ Data" + apiDTO.toString());
        try{
        	apiDTO = (APIKeyDTO)headerFilterHandler.process(MessageConstants.GET_API_KEY, apiDTO, request);
        	logger.info("____" + apiDTO.toString());
        	APIKeyDTO outputDTO=(APIKeyDTO)serviceRequestHandler.process(MessageConstants.GET_API_KEY,apiDTO);
        	logger.info("request completed__");
        	return outputDTO;
        }
        catch(Exception e){
        	apiDTO.setResponse_code(PortalException.getCode(e.getMessage()));
        	apiDTO.setResponse_display_message(PortalException.getDescription(e.getMessage()));
        	logger.info("Get API key Failed ["+apiDTO.getResponse_code()+"] ["+apiDTO.getResponse_display_message()+"]");
        	return apiDTO;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value="/process/user/profile")
    public  @ResponseBody ProcUserProfileDTO saveUserPreferences(@RequestBody ProcUserProfileDTO ioMessage, HttpServletRequest request){
        /*Create the method in */
            logger.info("ProcUserProfile Request Received data"+ioMessage);
            try {
            	ioMessage = (ProcUserProfileDTO)headerFilterHandler.process(MessageConstants.PROCESS_USER_PROFILE, ioMessage, request);
            	logger.info("____" + ioMessage.toString());
            	ProcUserProfileDTO responseMsg=(ProcUserProfileDTO)serviceRequestHandler.process(MessageConstants.PROCESS_USER_PROFILE,ioMessage);
                logger.info("ProcUserProfile Request Successful");
                return responseMsg;
            }
            catch(PortalException e){
                ioMessage.setResponse_code(PortalException.getCode(e.getMessage()));
                ioMessage.setResponse_message(PortalException.getDescription(e.getMessage()));
                logger.info("ProcUserProfile Request Failed ["+ioMessage.getResponse_code()+"]["+ioMessage.getResponse_message()+"]");
                return ioMessage;
            }
    }
    @RequestMapping(value="ProcessSetStoreId")
    public  @ResponseBody StoreIdDTO processSetStoreId(@RequestBody StoreIdDTO ioMessage, HttpServletRequest request){
            logger.info("ProcSetUserPrefernce Request Received data"+ioMessage);
            try {
            	ioMessage = (StoreIdDTO)headerFilterHandler.process(MessageConstants.SET_USER_PREFERENCE, ioMessage, request);
            	logger.info("____" + ioMessage.toString());
            	StoreIdDTO responseMsg=(StoreIdDTO)serviceRequestHandler.process(MessageConstants.SET_USER_PREFERENCE,ioMessage);
            	responseMsg.setResponse_code("0000");
            	logger.info("ProcSetUserPrefernce Request Successful");
                return responseMsg;
            }
            catch(PortalException e){
                ioMessage.setResponse_code(PortalException.getCode(e.getMessage()));
                ioMessage.setResponse_message(PortalException.getDescription(e.getMessage()));
                logger.info("ProcSetUserPrefernce Request Failed ["+ioMessage.getResponse_code()+"]["+ioMessage.getResponse_message()+"]");
                return ioMessage;
            }
    }    
    @RequestMapping(value="ProcessGetStoreId")
    public  @ResponseBody StoreIdDTO processGetStoreId(@RequestBody StoreIdDTO ioMessage, HttpServletRequest request){
            logger.info("ProcGetUserPrefernce Request Received data"+ioMessage);
            try {
            	ioMessage = (StoreIdDTO)headerFilterHandler.process(MessageConstants.GET_USER_PREFERENCE, ioMessage, request);
            	logger.info("____" + ioMessage.toString());
            	StoreIdDTO responseMsg=(StoreIdDTO)serviceRequestHandler.process(MessageConstants.GET_USER_PREFERENCE,ioMessage);
                logger.info("ProcGetUserPrefernce Request Successful"+responseMsg);
                responseMsg.setResponse_code("0000");
                return responseMsg;
            }
            catch(PortalException e){
                ioMessage.setResponse_code(PortalException.getCode(e.getMessage()));
                ioMessage.setResponse_message(PortalException.getDescription(e.getMessage()));
                logger.info("ProcGetUserPrefernce Request Failed ["+ioMessage.getResponse_code()+"]["+ioMessage.getResponse_message()+"]");
                return ioMessage;
            }
    }    
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value="/payment/inquiry")
    public  @ResponseBody PaymentInquiryDTO inquiryPay(@RequestBody PaymentInquiryDTO ioMessage, HttpServletRequest request){
        /*Create the method in */
            logger.info("Payment:Inquiry Request Received data"+ioMessage);
            try {
            	ioMessage = (PaymentInquiryDTO)headerFilterHandler.process(MessageConstants.PAYMENT_INQUIRY, ioMessage, request);
            	logger.info("____" + ioMessage.toString());
                PaymentInquiryDTO responseMsg =(PaymentInquiryDTO)serviceRequestHandler.process(MessageConstants.PAYMENT_INQUIRY,ioMessage);
                AttemptDetailDTO attemptDetailDTO = new AttemptDetailDTO();
                attemptDetailDTO.setInstn_id(responseMsg.getInstnId());
                attemptDetailDTO.setUser_id(responseMsg.getUserId());
                attemptDetailDTO.setToken(responseMsg.getToken());
                attemptDetailDTO.setReference(responseMsg.getPaymentReference());
                attemptDetailDTO = (AttemptDetailDTO)attemptDetailHandler.process(attemptDetailDTO);
                responseMsg.setAttempts_data(attemptDetailDTO.getAttempts_data());
                logger.info("Payment:Inquiry Request Successful");
                return responseMsg;
            }
            catch(PortalException e){
                ioMessage.setRespCode(PortalException.getCode(e.getMessage()));
                ioMessage.setRespMsg(PortalException.getDescription(e.getMessage()));
                logger.info("Payment:Inquiry Request Failed ["+ioMessage.getRespCode()+"]["+ioMessage.getRespMsg()+"]");
                return ioMessage;
            }

    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/activate/user", method = RequestMethod.POST)
    public @ResponseBody ActivateUserVO activateUser(@RequestBody ActivateUserVO activate, HttpServletRequest request) throws Exception{
    	logger.info("request recieved data__ " + activate.toString());
    	try{
    		activate = (ActivateUserVO)headerFilterHandler.process(MessageConstants.ACTIVATE_USER, activate, request);
        	logger.info("____" + activate.toString());
	    	ActivateUserVO actDTO=(ActivateUserVO)serviceRequestHandler.process(MessageConstants.ACTIVATE_USER,activate);
	        logger.info("request completed__");
	        return actDTO;
    	}
    	catch(Exception e){
    		activate.setResponseCode(PortalException.getCode(e.getMessage()));
    		activate.setResponseMsg(PortalException.getDescription(e.getMessage()));
    		logger.info("User:Activation Request Failed ["+activate.getResponseCode()+"]["+activate.getResponseMsg()+"]");
    	    return activate;
    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/merchant/inquire/payments", method = RequestMethod.POST)
    public @ResponseBody MerchantInquirePayments merchantInquirePayments(@RequestBody MerchantInquirePayments inquiredData, HttpServletRequest request) throws Exception{
        logger.info("Request recieved data= " + inquiredData.toString());
        try{
        	inquiredData = (MerchantInquirePayments)headerFilterHandler.process(MessageConstants.MERCHANT_INQUIRE_PAYMENTS, inquiredData, request);
        	logger.info("____" + inquiredData.toString());
	        MerchantInquirePayments inquiredDTO = (MerchantInquirePayments) serviceRequestHandler.process(MessageConstants.MERCHANT_INQUIRE_PAYMENTS, inquiredData);
	        logger.info("Merchant : Payments inquire request successful");
	        return inquiredDTO;
        }
        catch(Exception e){
        	inquiredData.setResp_code(PortalException.getCode(e.getMessage()));
        	inquiredData.setResp_msg(PortalException.getDescription(e.getMessage()));
        	logger.info("Merchant : Payments inquire Failed["+inquiredData.getResp_code()+"]["+inquiredData.getResp_msg());
        	return inquiredData;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/merchant/collect/payment", method = RequestMethod.POST)
    public @ResponseBody ProcessPaymentVO collectPayment(@RequestBody ProcessPaymentVO collectData, HttpServletRequest request) throws Exception{
        logger.info("request data__ " + collectData.toString());
        ProcessPaymentVO paymentVo = new ProcessPaymentVO();
        try{
        	collectData = (ProcessPaymentVO)headerFilterHandler.process(MessageConstants.MERCHANT_COLLECT_PAYMENT, collectData, request);
        	logger.info("____" + collectData.toString());
            paymentVo=(ProcessPaymentVO)serviceRequestHandler.process(MessageConstants.MERCHANT_COLLECT_PAYMENT,collectData);
            logger.info("request collect payment completed__");
            return paymentVo;
        }catch(PortalException e){
            paymentVo.setResponseCode(PortalException.getCode(e.getMessage()));
            paymentVo.setResponseMsg(PortalException.getDescription(e.getMessage()));
            logger.error("Collect Payment Request Failed ["+paymentVo.getResponseCode()+"]["+paymentVo.getResponseMsg()+"]");
            return paymentVo;
        }
    }

    /**
     * @author Satinjal Y.
     */
	@RequestMapping(value = "/merchant/claim/payments", method = RequestMethod.POST)
    public @ResponseBody ClaimPaymentsDTO claimPayments(@RequestBody ClaimPaymentsDTO claimData, HttpServletRequest request) throws Exception{
    	
		logger.info("request Claim Payments recieved Data"+claimData);
		try{
			claimData = (ClaimPaymentsDTO)headerFilterHandler.process(MessageConstants.MERCHANT_CLAIM_PAYMENT, claimData, request);
        	logger.info("____" + claimData.toString());
			ClaimPaymentsDTO claimDTO=(ClaimPaymentsDTO)uiService.sendClaimPayments(claimData);
	        logger.info("request Claim Payments completed__");
	        return claimDTO;
    	}
    	catch (Exception e){
    		claimData.setRespCode(PortalException.getCode(e.getMessage()));
    		claimData.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("Merchant payment claim Failed ["+claimData.getRespCode()+"]["+claimData.getRespMsg());
    		return claimData;
    	}
    }
    
	/**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/merchant/cancel/payments", method = RequestMethod.POST)
    public @ResponseBody CancelPaymentsDTO cancelPayments(@RequestBody CancelPaymentsDTO cancelData, HttpServletRequest request) throws Exception{
    	logger.info("request Cancel Payment reques recieved__ Data"+cancelData);
    	try{
    		cancelData = (CancelPaymentsDTO)headerFilterHandler.process(MessageConstants.MERCHANT_CANCEL_PAYMENT, cancelData, request);
        	logger.info("____" + cancelData.toString());
	    	CancelPaymentsDTO cancelDTO=(CancelPaymentsDTO)uiService.sendCancelPayments(cancelData);
	        logger.info("request completed__");
	        return cancelDTO;
    	}
    	catch(Exception e){
    		cancelData.setRespCode(PortalException.getCode(e.getMessage()));
    		cancelData.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("Merchant payment claim Failed ["+cancelData.getRespCode()+"]["+cancelData.getRespMsg());
    		return cancelData;
    	}
    }
	
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/merchant/reverse/payments", method = RequestMethod.POST)
    public @ResponseBody ReversePaymentsDTO reversePayments(@RequestBody ReversePaymentsDTO revData, HttpServletRequest request) throws Exception{
    	logger.info("Request Reverse Payments Recieved__ Data"+revData);
    	try{
    		revData = (ReversePaymentsDTO)headerFilterHandler.process(MessageConstants.MERCHANT_REVERSE_PAYMENT, revData, request);
    		logger.info("____" + revData.toString());
    		revData = (ReversePaymentsDTO)serviceRequestHandler.process(MessageConstants.MERCHANT_REVERSE_PAYMENT, revData);
	        logger.info("request completed__");
	        return revData;
    	}
    	catch(PortalException e){
    		revData.setRespCode(PortalException.getCode(e.getMessage()));
    		revData.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.info("Request Reverse Payments Failed ["+revData.getRespCode()+"] ["+revData.getRespMsg()+"]");
    		return revData;
    	}catch(Exception e){
    		e.printStackTrace();
    		return null;
    	}
    }
	
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/merchant/details", method = RequestMethod.POST)
    public @ResponseBody MerchantDetailsDTO getMerchantDetails(@RequestBody MerchantDetailsDTO merchDetails, HttpServletRequest request) throws Exception{
        logger.info("Request Merchant Details Recieved__ Data" + merchDetails.toString());
        try{
        	merchDetails = (MerchantDetailsDTO)headerFilterHandler.process(MessageConstants.GET_MERCHANT_DETAIL, merchDetails, request);
        	logger.info("____" + merchDetails.toString());
	        MerchantDetailsDTO merchantDTO=(MerchantDetailsDTO)serviceRequestHandler.process(MessageConstants.GET_MERCHANT_DETAIL,merchDetails);
	        merchantDTO.setRespCode("0000");
	        merchantDTO.setRespMsg("Successfully fetched merchant detail");
	        logger.info("request completed__");
	        return merchantDTO;
        }
        catch(Exception e){
        	merchDetails.setRespCode(PortalException.getCode(e.getMessage()));
        	merchDetails.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Merchant Details Failed ["+merchDetails.getRespCode()+"] ["+merchDetails.getRespMsg()+"]");
        	return merchDetails;
        }
    }
    /**
     * @author shyamdew k.
     */
    @RequestMapping(value = "/merchant/info", method = RequestMethod.POST)
    public @ResponseBody MerchantInfoDTO getMerchantInfo(@RequestBody MerchantInfoDTO merchInfo, HttpServletRequest request) throws Exception{
        logger.info("Request Merchant Details Recieved__ Data" + merchInfo.toString());
        try{
        	merchInfo = (MerchantInfoDTO) headerFilterHandler.process(MessageConstants.GET_MERCHANT_INFO, merchInfo, request);
        	logger.info("____" + merchInfo.toString());
        	merchInfo = (MerchantInfoDTO)serviceRequestHandler.process(MessageConstants.GET_MERCHANT_INFO,merchInfo);
        	merchInfo.setRespCode("0000");
        	merchInfo.setRespMsg("Successfully fetched merchant info");
	        logger.info("request completed__");
	        return  merchInfo;
        }
        catch(Exception e){
        	merchInfo.setRespCode(PortalException.getCode(e.getMessage()));
        	merchInfo.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Merchant Details Failed ["+merchInfo.getRespCode()+"] ["+merchInfo.getRespMsg()+"]");
        	return merchInfo;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/fetch/legal_entity", method = RequestMethod.POST)
    public @ResponseBody MerchantInfoDTO fetchLegalEntity(@RequestBody MerchantInfoDTO merchInfo, HttpServletRequest request) throws Exception{
        logger.info("Request Merchant Details Recieved__ Data" + merchInfo.toString());
        try{
        	merchInfo = (MerchantInfoDTO) headerFilterHandler.process(MessageConstants.FETCH_LEGAL_ENTITY, merchInfo, request);
        	logger.info("____" + merchInfo.toString());
        	merchInfo = (MerchantInfoDTO)serviceRequestHandler.process(MessageConstants.FETCH_LEGAL_ENTITY,merchInfo);
        	merchInfo.setRespCode("0000");
        	merchInfo.setRespMsg("Successfully fetched merchant info");
	        logger.info("request completed__");
	        return  merchInfo;
        }
        catch(Exception e){
        	merchInfo.setRespCode(PortalException.getCode(e.getMessage()));
        	merchInfo.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Merchant Details Failed ["+merchInfo.getRespCode()+"] ["+merchInfo.getRespMsg()+"]");
        	return merchInfo;
        }
    }
   
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/existing/charge/ids", method = RequestMethod.POST)
    public @ResponseBody ExistingChargesDTO fetchExistingCharges(@RequestBody ExistingChargesDTO existing, HttpServletRequest request) throws Exception{
        logger.info("Request Merchant Details Recieved__ Data" + existing.toString());
        try{
        	existing = (ExistingChargesDTO) headerFilterHandler.process(MessageConstants.EXISTING_CHARGE_ID, existing, request);
        	logger.info("____" + existing.toString());
        	existing = (ExistingChargesDTO)serviceRequestHandler.process(MessageConstants.EXISTING_CHARGE_ID,existing);
        	existing.setRespCode("0000");
        	existing.setRespMsg("Successfully fetched merchant info");
	        logger.info("request completed__");
	        return  existing;
        }
        catch(Exception e){
        	existing.setRespCode(PortalException.getCode(e.getMessage()));
        	existing.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Merchant Details Failed ["+existing.getRespCode()+"] ["+existing.getRespMsg()+"]");
        	return existing;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/apply/existing/charge_code", method = RequestMethod.POST)
    public @ResponseBody ExistingChargesDTO applyExistingCharges(@RequestBody ExistingChargesDTO existing, HttpServletRequest request) throws Exception{
        logger.info("Request Merchant Details Recieved__ Data" + existing.toString());
        try{
        	existing = (ExistingChargesDTO) headerFilterHandler.process(MessageConstants.APPLY_EXISTING_CHARGE, existing, request);
        	logger.info("____" + existing.toString());
        	existing = (ExistingChargesDTO)serviceRequestHandler.process(MessageConstants.APPLY_EXISTING_CHARGE,existing);
	        logger.info("request completed__");
	        return  existing;
        }
        catch(Exception e){
        	existing.setRespCode(PortalException.getCode(e.getMessage()));
        	existing.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Merchant Details Failed ["+existing.getRespCode()+"] ["+existing.getRespMsg()+"]");
        	return existing;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/fetch/form_id", method = RequestMethod.POST)
    public @ResponseBody ExistingChargesDTO fetchFormId(@RequestBody ExistingChargesDTO existing, HttpServletRequest request) throws Exception{
        logger.info("Request Merchant Details Recieved__ Data" + existing.toString());
        try{
        	existing = (ExistingChargesDTO) headerFilterHandler.process(MessageConstants.FETCH_FORM_ID, existing, request);
        	logger.info("____" + existing.toString());
        	existing = (ExistingChargesDTO)serviceRequestHandler.process(MessageConstants.FETCH_FORM_ID, existing);
	        logger.info("request completed__");
	        return  existing;
        }
        catch(Exception e){
        	existing.setRespCode(PortalException.getCode(e.getMessage()));
        	existing.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Merchant Details Failed ["+existing.getRespCode()+"] ["+existing.getRespMsg()+"]");
        	return existing;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/fetch/conv_fee_policy", method = RequestMethod.POST)
    public @ResponseBody FetchConvFeePolDTO fetchConvFeePolicy(@RequestBody FetchConvFeePolDTO convFeePolicy, HttpServletRequest request) throws Exception{
        logger.info("Request Merchant Details Recieved__ Data" + convFeePolicy.toString());
        try{
        	convFeePolicy = (FetchConvFeePolDTO) headerFilterHandler.process(MessageConstants.FETCH_CONV_FEE_POLICY, convFeePolicy, request);
        	logger.info("____" + convFeePolicy.toString());
        	convFeePolicy = (FetchConvFeePolDTO)serviceRequestHandler.process(MessageConstants.FETCH_CONV_FEE_POLICY, convFeePolicy);
        	convFeePolicy.setRespCode("0000");
        	convFeePolicy.setRespMsg("Successfully fetched merchant info");
	        logger.info("request completed__");
	        return  convFeePolicy;
        }
        catch(Exception e){
        	convFeePolicy.setRespCode(PortalException.getCode(e.getMessage()));
        	convFeePolicy.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Merchant Details Failed ["+convFeePolicy.getRespCode()+"] ["+convFeePolicy.getRespMsg()+"]");
        	return convFeePolicy;
        }
    }
    
    /**
     * @author Satinjal Y.
     */
	@RequestMapping(value = "/merchant/jobs/bulkPromoIn", method = RequestMethod.POST)
    public @ResponseBody BulkPromoInDTO bulkPromoIn(@RequestBody BulkPromoInDTO bulkPromo, HttpServletRequest request) throws Exception{
        logger.info("request Job BulkPromoIn Recieved Data " + bulkPromo.toString());
        try{
        	bulkPromo = (BulkPromoInDTO)headerFilterHandler.process(MessageConstants.BULK_PROMO_IN, bulkPromo, request);
        	logger.info("____" + bulkPromo.toString());
	        org.json.JSONObject jObj = (org.json.JSONObject)serviceRequestHandler.process(MessageConstants.BULK_PROMO_IN, bulkPromo);
	        if((boolean) jObj.get("valid")) {
	            uiService.sendBulkPromoInRequest(bulkPromo);
	        }
	        logger.info("request completed__");
	        return bulkPromo;
        }
        catch(Exception e){
        	return bulkPromo;
        }
    }
	
	/**
     * @author Satinjal Y.
     */
	@RequestMapping(value = "/merchant/jobs/bulkCollectPay", method = RequestMethod.POST)
    public @ResponseBody BulkCollectPayDTO bulkCollectPay(@RequestBody BulkCollectPayDTO bulkCollect, HttpServletRequest request) throws Exception{
        logger.info("Request Merchant JobBulkCollectPay recieved__ Data " + bulkCollect.toString());
        try{
        	bulkCollect = (BulkCollectPayDTO)headerFilterHandler.process(MessageConstants.BULK_COLLECT_PAY, bulkCollect, request);
        	logger.info("____" + bulkCollect.toString());
	        org.json.JSONObject jObj = (org.json.JSONObject)serviceRequestHandler.process(MessageConstants.BULK_COLLECT_PAY, bulkCollect);
	        if((boolean) jObj.get("valid")) {
	            uiService.sendBulkCollectRequest(bulkCollect);
	        }
	        logger.info("request completed__" + bulkCollect.toString());
	        return bulkCollect;
        }
        catch(Exception e){
        	bulkCollect.setResponseCode(PortalException.getCode(e.getMessage()));
        	bulkCollect.setResponseMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Merchant Details Failed ["+bulkCollect.getResponseCode()+"] ["+bulkCollect.getResponseMsg()+"]");
        	return bulkCollect;
        }
    }

	/**
     * @author nischal 
     * @DATE : September 14,2017
     */
	@RequestMapping(value = "/bulkreq/process", method = RequestMethod.POST)
    public @ResponseBody BulkProcessRequestsDTO bulkReqsProc(@RequestBody BulkProcessRequestsDTO req, HttpServletRequest request) throws Exception{
        logger.info("Bulk process request  Data " + req.toString());
        try{
        	req = (BulkProcessRequestsDTO)headerFilterHandler.process(MessageConstants.BULK_PROCESS_REQS, req, request);
        	logger.info("____" + req.toString());
	        req = (BulkProcessRequestsDTO)serviceRequestHandler.process(MessageConstants.BULK_PROCESS_REQS, req);
	        logger.info("request completed__" + req.toString());
	        return req;
        }
        catch(Exception e){
        	req.setResp_code(PortalException.getCode(e.getMessage()));
        	req.setResp_msg(PortalException.getDescription(e.getMessage()));
        	logger.info("Bulk process request Failed ["+req.getResp_code()+"] ["+req.getResp_msg()+"]");
        	return req;
        }
    }
	
	/**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/bulkupload", method = RequestMethod.POST)
    public @ResponseBody BulkUploadDTO bulkUpload(HttpServletRequest request, BulkUploadDTO bulk) throws ParseException,
    PortalException, IOException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        logger.info("Request Bulk Upload Recieved__ Data "+bulk.toString());
        try {
        	bulk = (BulkUploadDTO)headerFilterHandler.process(MessageConstants.MERCHANT_BULK_UPLOAD, bulk, request);
        	logger.info("____" + bulk.toString());
            org.json.JSONObject jObj=(org.json.JSONObject)serviceRequestHandler.process(MessageConstants.MERCHANT_BULK_UPLOAD, bulk);
	            if((boolean) jObj.get("valid")) {
	            	uiService.transferCSVFile(request, bulk);
	                uiService.archiveExcel(bulk);
	                uiService.insertBulkUploadDB(bulk);
	                if(bulk.getSuccessCnt() == 0){
		                bulk.setResp_code("9999");
		                bulk.setResp_msg("File could't processed");
	                }else{
		                bulk.setResp_code("0000");
		                bulk.setResp_msg("Requst bulk upload successful");
	                }
	                logger.info(bulk.toString());
	            }
            } catch (JSONException e) {
            	bulk.setResp_code(PortalException.getCode(e.getMessage()));
            	bulk.setResp_msg(PortalException.getDescription(e.getMessage()));
            } catch(Exception e){
            	bulk.setResp_code(PortalException.getCode(e.getMessage()));
            	bulk.setResp_msg(PortalException.getDescription(e.getMessage()));
            	logger.info("Request Bulk Upload Failed ["+bulk.getResp_code()+"] ["+bulk.getResp_msg()+"]");
            }
        bulk.setFileLoc(null);
        return bulk;
    }
    
    
    /**
     * @author Nishal R 
     *
     */
    @RequestMapping(value = "/exclarchvdata/fetch", method = RequestMethod.POST)
    public @ResponseBody FetchfrmExclArchDTO fetchExclArchData(@RequestBody FetchfrmExclArchDTO req, HttpServletRequest request) throws Exception{
    	logger.info("fetch excel data request recieved__ Data"+req);
    	try{
    		req = (FetchfrmExclArchDTO)headerFilterHandler.process(MessageConstants.FETCH_EXCL_ARCH_DATA, req, request);
        	logger.info("____" + req.toString());
        	req =(FetchfrmExclArchDTO)serviceRequestHandler.process(MessageConstants.FETCH_EXCL_ARCH_DATA,req);
	        logger.info("fetch excel data request completed__");
	        return req;
    	}
    	catch(Exception e){
    		req.setResp_code(PortalException.getCode(e.getMessage()));
    		req.setResp_msg(PortalException.getDescription(e.getMessage()));
    		logger.error("fetch excel data Failed ["+req.getResp_code()+"]["+req.getResp_msg()+"]");
    		return req;
    	}
    }
    
    /**
     * @author Nishal R 
     */
    @RequestMapping(value = "/exclarchvdata/statUpd", method = RequestMethod.POST)
    public @ResponseBody UpdateExclArchStatusDTO updateExclArchData(@RequestBody UpdateExclArchStatusDTO req, HttpServletRequest request) throws Exception{
    	logger.info("fetch excel data request recieved__ Data"+req);
    	try{
    		req = (UpdateExclArchStatusDTO)headerFilterHandler.process(MessageConstants.UPDATE_EXCEL_ARCH_STAT, req, request);
        	logger.info("____" + req.toString());
        	req = (UpdateExclArchStatusDTO)serviceRequestHandler.process(MessageConstants.UPDATE_EXCEL_ARCH_STAT,req);
	        logger.info("fetch excel data request completed__");
	        return req;
    	}
    	catch(Exception e){
    		req.setResp_code(PortalException.getCode(e.getMessage()));
    		req.setResp_msg(PortalException.getDescription(e.getMessage()));
    		logger.error("fetch excel data Failed ["+req.getResp_code()+"]["+req.getResp_msg()+"]");
    		return req;
    	}
    }

    @RequestMapping(value = "/post/logerror", method = RequestMethod.POST)
    public @ResponseBody MerchantLoggerDTO errorUpload(HttpServletRequest request, MerchantLoggerDTO bulk) throws ParseException,
    PortalException, IOException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        logger.info("Request Error Log Upload Recieved__ Data "+bulk.toString());
        try {
        	MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
            MultipartFile multipartFile = multipartRequest.getFile("file");
            if(multipartFile == null){
            	throw new PortalException(PortalException.NO_FILE_PRESENT);
            }
            logger.info("multipartFile "+multipartFile);
            //File file = CommonUtil.multipartToFile(multipartFile);
            //File file = uiService.convert(multipartFile);
            /* file validations */
            String mime = multipartFile.getContentType();
            bulk.setFileName(multipartFile.getOriginalFilename());
            if(multipartFile.isEmpty()){
            	throw new PortalException(PortalException.NO_FILE_PRESENT);
            }
            if(!multipartFile.getOriginalFilename().equals("errData.txt"))
            {
            	throw new PortalException(PortalException.INVALID_FILE);
            }
            if(uiService.isAuthEnabled()){
            	logger.info("Auth is enabled || Probably in test or prod environment");
            	bulk.setAuthEnabled("Y");
            	}
            else{
            	logger.info("Auth is Disabled || Probably in Dev environment");
            	bulk.setAuthEnabled("Y");
            }
            bulk.setTheDate();
            logger.info("Hash checking enabled ? "+bulk.getAuthEnabled());
        	bulk = (MerchantLoggerDTO)headerFilterHandler.process(MessageConstants.MERCHANT_LOG_UPLOAD, bulk, request);
        	logger.info("____" + bulk.toString());
            org.json.JSONObject jObj=(org.json.JSONObject)serviceRequestHandler.process(MessageConstants.MERCHANT_LOG_UPLOAD, bulk);
            if((boolean) jObj.get("valid")) {
            	uiService.storeInFileSystem(request, bulk);
                bulk.setResp_code("0000");
                bulk.setResp_msg("Requst bulk upload successful");
                logger.info(bulk.toString());
            }
            } catch (JSONException e) {
            	bulk.setResp_code(PortalException.getCode(e.getMessage()));
            	bulk.setResp_msg(PortalException.getDescription(e.getMessage()));
            	e.printStackTrace();
        }
        
        catch(Exception e){
        	bulk.setResp_code(PortalException.getCode(e.getMessage()));
        	bulk.setResp_msg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Bulk Upload Failed ["+bulk.getResp_code()+"] ["+bulk.getResp_msg()+"]");
        
        }
        return bulk;
    }
    
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/upsert/form", method = RequestMethod.POST)
    public @ResponseBody UpsertFormDTO upsertForm(@RequestBody UpsertFormDTO upsertData, HttpServletRequest request) throws Exception{
    	logger.info("request upsert form request recieved__ Data"+upsertData);
    	try{
    		upsertData = (UpsertFormDTO)headerFilterHandler.process(MessageConstants.UPSERT_FORM, upsertData, request);
        	logger.info("____" + upsertData.toString());
        	UpsertFormDTO upsertDataDTO=(UpsertFormDTO)serviceRequestHandler.process(MessageConstants.UPSERT_FORM,upsertData);
	        logger.info("request completed__");
	        return upsertDataDTO;
    	}
    	catch(Exception e){
    		upsertData.setRespCode(PortalException.getCode(e.getMessage()));
    		upsertData.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("Merchant upsert formFailed ["+upsertData.getRespCode()+"]["+upsertData.getRespMsg());
    		return upsertData;
    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/fetch/existing/merchant", method = RequestMethod.POST)
    public @ResponseBody UpsertFormDTO fetchExistingMerchant(@RequestBody UpsertFormDTO upsertData, HttpServletRequest request) throws Exception{
    	logger.info("fetch existing form request recieved__ Data"+upsertData);
    	try{
    		upsertData = (UpsertFormDTO)headerFilterHandler.process(MessageConstants.FETCH_EXISTING_MERCHANT, upsertData, request);
        	logger.info("____" + upsertData.toString());
        	UpsertFormDTO upsertDataDTO=(UpsertFormDTO)serviceRequestHandler.process(MessageConstants.FETCH_EXISTING_MERCHANT, upsertData);
	        logger.info("request completed__");
	        return upsertDataDTO;
    	}
    	catch(Exception e){
    		upsertData.setRespCode(PortalException.getCode(e.getMessage()));
    		upsertData.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("fetch existing merchant formFailed ["+upsertData.getRespCode()+"]["+upsertData.getRespMsg());
    		return upsertData;
    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/fetch/existing/charge", method = RequestMethod.POST)
    public @ResponseBody UpsertFormDTO fetchExistingCharge(@RequestBody UpsertFormDTO upsertData, HttpServletRequest request) throws Exception{
    	logger.info("fetch existing form request recieved__ Data"+upsertData);
    	try{
    		upsertData = (UpsertFormDTO)headerFilterHandler.process(MessageConstants.FETCH_EXISTING_CHARGE, upsertData, request);
        	logger.info("____" + upsertData.toString());
        	UpsertFormDTO upsertDataDTO=(UpsertFormDTO)serviceRequestHandler.process(MessageConstants.FETCH_EXISTING_CHARGE, upsertData);
	        logger.info("request completed__");
	        upsertDataDTO.setRespCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
	        return upsertDataDTO;
    	}
    	catch(Exception e){
    		upsertData.setRespCode(PortalException.getCode(e.getMessage()));
    		upsertData.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("fetch existing merchant formFailed ["+upsertData.getRespCode()+"]["+upsertData.getRespMsg());
    		return upsertData;
    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/onboarding/dashboard", method = RequestMethod.POST)
    public @ResponseBody OnboardingDashDTO onboardingDashboard(@RequestBody OnboardingDashDTO dashboard, HttpServletRequest request) throws Exception{
    	logger.info("onboarding dashboard request recieved__ Data" + dashboard);
    	try{
    		dashboard = (OnboardingDashDTO)headerFilterHandler.process(MessageConstants.ONBOARDING_DASHBOARD, dashboard, request);
        	logger.info("____" + dashboard.toString());
        	OnboardingDashDTO upsertDataDTO=(OnboardingDashDTO)serviceRequestHandler.process(MessageConstants.ONBOARDING_DASHBOARD, dashboard);
	        logger.info("request completed__");
	        return upsertDataDTO;
    	}
    	catch(Exception e){
    		dashboard.setRespCode(PortalException.getCode(e.getMessage()));
    		dashboard.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("onboarding dashboard Failed ["+dashboard.getRespCode()+"]["+dashboard.getRespMsg());
    		return dashboard;
    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/load/form_ids", method = RequestMethod.POST)
    public @ResponseBody LoadFormIdDTO loadFormIds(@RequestBody LoadFormIdDTO loadFormId, HttpServletRequest request) throws Exception{
    	logger.info("request load form ids request recieved__ Data: " + loadFormId);
    	try{
    		loadFormId = (LoadFormIdDTO)headerFilterHandler.process(MessageConstants.LOAD_FORM_IDS, loadFormId, request);
        	logger.info("____" + loadFormId.toString());
        	LoadFormIdDTO loadIdsDTO=(LoadFormIdDTO)serviceRequestHandler.process(MessageConstants.LOAD_FORM_IDS,loadFormId);
	        logger.info("request completed__");
	        return loadIdsDTO;
    	}
    	catch(Exception e){
    		loadFormId.setRespCode(PortalException.getCode(e.getMessage()));
    		loadFormId.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("Merchant load form ids Failed ["+loadFormId.getRespCode()+"]["+loadFormId.getRespMsg());
    		return loadFormId;
    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/create/merchant", method = RequestMethod.POST)
    public @ResponseBody CreateMerchantDTO createMerchant(@RequestBody CreateMerchantDTO createMerch, HttpServletRequest request) throws Exception{
    	logger.info("request create merchant request recieved__ Data: " + createMerch.toString());
    	try{
    		createMerch = (CreateMerchantDTO)headerFilterHandler.process(MessageConstants.CREATE_MERCHANT, createMerch, request);
        	logger.info("____" + createMerch.toString());
        	CreateMerchantDTO createMerchDTO=(CreateMerchantDTO)serviceRequestHandler.process(MessageConstants.CREATE_MERCHANT, createMerch);
	        logger.info("request completed__");
	        //createMerchDTO.setRespCode("0000");
	        //createMerchDTO.setRespMsg("merchant created and charges set successfully");
	        return createMerchDTO;
    	}
    	catch(Exception e){
    		createMerch.setRespCode(PortalException.getCode(e.getMessage()));
    		createMerch.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("create merchant Failed ["+createMerch.getRespCode()+"]["+createMerch.getRespMsg());
    		return createMerch;
    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/setup/charges", method = RequestMethod.POST)
    public @ResponseBody SetupChargesDTO setupCharges(@RequestBody SetupChargesDTO setupCharges, HttpServletRequest request) throws Exception{
    	logger.info("request create merchant request recieved__ Data: " + setupCharges.toString());
    	try{
    		setupCharges = (SetupChargesDTO)headerFilterHandler.process(MessageConstants.SETUP_CHARGES, setupCharges, request);
        	logger.info("____" + setupCharges.toString());
        	SetupChargesDTO setupChargesDTO=(SetupChargesDTO)serviceRequestHandler.process(MessageConstants.SETUP_CHARGES, setupCharges);
	        logger.info("request completed__");
	        return setupChargesDTO;
    	}
    	catch(Exception e){
    		setupCharges.setRespCode(PortalException.getCode(e.getMessage()));
    		setupCharges.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("create merchant Failed ["+setupCharges.getRespCode()+"]["+setupCharges.getRespMsg());
    		return setupCharges;
    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/generate/merchant_id", method = RequestMethod.POST)
    public @ResponseBody GenerateMerchIdDTO generateMerchId(@RequestBody GenerateMerchIdDTO createMerch, HttpServletRequest request) throws Exception{
    	logger.info("request generate merchant request recieved__ Data: " + createMerch.toString());
    	try{
    		createMerch = (GenerateMerchIdDTO)headerFilterHandler.process(MessageConstants.GEN_MERCH_ID, createMerch, request);
        	logger.info("____" + createMerch.toString());
        	GenerateMerchIdDTO createMerchDTO=(GenerateMerchIdDTO)serviceRequestHandler.process(MessageConstants.GEN_MERCH_ID, createMerch);
	        logger.info("request completed__");
	        return createMerchDTO;
    	}
    	catch(Exception e){
    		createMerch.setRespCode(PortalException.getCode(e.getMessage()));
    		createMerch.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("Merchant generate merch id Failed ["+createMerch.getRespCode()+"]["+createMerch.getRespMsg());
    		return createMerch;
    	}
    }
    
    /**
     * @author Satinjal Y.
     */
    @RequestMapping(value = "/merchant/availability", method = RequestMethod.POST)
    public @ResponseBody MerchantAvailDTO merchantAvailability(@RequestBody MerchantAvailDTO merchAvail, HttpServletRequest request) throws Exception{
    	logger.info("request generate merchant request recieved__ Data: " + merchAvail.toString());
    	try{
    		merchAvail = (MerchantAvailDTO)headerFilterHandler.process(MessageConstants.MERCHANT_AVAILABILITY, merchAvail, request);
        	logger.info("____" + merchAvail.toString());
        	MerchantAvailDTO merchAvailDTO=(MerchantAvailDTO)serviceRequestHandler.process(MessageConstants.MERCHANT_AVAILABILITY, merchAvail);
	        logger.info("request completed__");
	        return merchAvailDTO;
    	}
    	catch(Exception e){
    		merchAvail.setRespCode(PortalException.getCode(e.getMessage()));
    		merchAvail.setRespMsg(PortalException.getDescription(e.getMessage()));
    		logger.error("Merchant generate merch id Failed ["+merchAvail.getRespCode()+"]["+merchAvail.getRespMsg());
    		return merchAvail;
    	}
    }
    
	@RequestMapping(value = "/fileupload", method = RequestMethod.POST)
	public String fileUpload(HttpServletRequest request, @Valid FileForm fileForm, BindingResult result, ModelMap model) throws ParseException,
	PortalException, IOException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
		MultipartFile multipartFile = fileForm.getMultipartFile();
		String fileLocation = uiService.getFileLocation();
		uiService.processFile(fileLocation, multipartFile);
		PrivateKey privateKey = CommonUtil.loadPrivatePublicKeys(uiService.fetchSignKey());
		Signature sign = Signature.getInstance("SHA1withRSA");
		sign.initSign(privateKey);
		String token = (String) request.getSession().getAttribute("restoken");
		sign.update(token.getBytes());
		byte[] signatureBytes = sign.sign();
		return "upload";
	}

	@RequestMapping(value = "/download", method = RequestMethod.POST)
	public void download(HttpServletRequest request, HttpServletResponse response, ModelMap model) throws ParseException, IOException, PortalException {
		String fileDownloadLoc = uiService.getDownloadFileLoc();
		File file = new File(fileDownloadLoc);
		String mimeType = URLConnection.guessContentTypeFromName(file.getName());
		if (mimeType == null) {
			mimeType = "application/octet-stream";
		}
		response.setContentType(mimeType);
		response.setHeader("Content-Disposition", String.format("inline; filename=\"" + file.getName() + "\""));
		response.setContentLength((int) file.length());
		InputStream inputStream = new BufferedInputStream(new FileInputStream(file));
		FileCopyUtils.copy(inputStream, response.getOutputStream());
	}

	@RequestMapping(value = "/uploadcsv", method = RequestMethod.POST)
	public String uploadcsv(HttpServletRequest request, ModelMap model) throws ParseException {
		logger.info("uploadcsv ");
		return "uploadcsv";
	}

	@RequestMapping(value = "/csvfilevalidate", method = RequestMethod.POST)
	public @ResponseBody String csvFileValidate() {
		logger.info("csvfilevalidate ");
		String isFileExists=CsvFileCheck.isFileExists();
		logger.info("isFileExists in controller >>"+isFileExists);
		return isFileExists;
	}
    
	@RequestMapping(value = "/csvfileupload", method = RequestMethod.POST)
	public String csvFileUpload(HttpServletRequest request, @Valid CsvFileForm csvFileForm, BindingResult result, ModelMap model) throws ParseException,
	PortalException, IOException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
		logger.info("csvfileupload ");
		MultipartFile multipartFile = csvFileForm.getMultipartFile();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date date = new Date();
		String time = sdf.format(date);
		String csvFileUploadLocation=uiService.getCSVFileUploadLocation();
		multipartFile.transferTo(new File(csvFileUploadLocation+time+".csv"));
		result.rejectValue("success", "csvFileForm.success", "upload success");
		return "uploadcsv";
	}

	@RequestMapping(value = "/branchDetailsDBInsert", method = RequestMethod.POST)
	public @ResponseBody String branchDetailsDBInsert() throws ParseException,
	PortalException, IOException, JSONException{
		logger.info("branchDetailsDBInsert ");
		logger.info("branchDetailsDBInsertcalled ");
		String status=" ";
		int count_success = 0;
		int count_fail = 0;
		String csvFileUploadLocation=uiService.getCSVFileUploadLocation();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date date = new Date();
		String time = sdf.format(date);
		String fileName=csvFileUploadLocation+time+".csv";
		List<String> l=uiService.getBranchTableKeys();
		ArrayList<String> arrList = new ArrayList<String>(l);
		if(CsvFileCheck.hasRecords(fileName).equals("true"))
		{
			org.json.JSONObject csvJson=TranConvertClass.startRead(fileName);
			logger.info(csvJson);
			Iterator<?> keys = csvJson.keys();
			while( keys.hasNext() ) {
				String key = (String)keys.next();
				if ( csvJson.get(key) instanceof org.json.JSONObject ) {
					org.json.JSONObject dbJson=new org.json.JSONObject();
					dbJson=(org.json.JSONObject) csvJson.get(key);
					if(!arrList.contains(key))
					{
						status=uiService.insertBranchCredits(key, dbJson);
					}
					else
					{
						count_fail++;
					}
					if(status.equals("Success"))
					{
						count_success++;	
					}
				}
			}
			return "Insert status >> "+"\n Success : "+count_success+"\n Fail : "+count_fail;
		}
		else
		{
			status=CsvFileCheck.hasRecords(fileName);
			return status;	
		}			
	}
	@RequestMapping(value = "/ProcessCredits", method = RequestMethod.POST)
	public @ResponseBody String processCredits() throws ParseException,
	PortalException, IOException, JSONException{
		logger.info("ProcessCredits ");
		String status=uiService.processCredits();
		return status;
	}
	@RequestMapping(value = "/insertRcecordsDb", method = RequestMethod.POST)
	public @ResponseBody String getBranchDetails() throws ParseException,
	PortalException, IOException, JSONException{
		logger.info("insertRcecordsDb");
		String status=uiService.insertRcecordsDb();
		return status;
	}
	@RequestMapping(value = "/referralMerchantApp", method = RequestMethod.POST)
    public @ResponseBody ReferralMerchantAppDTO ReferralMerchantApp(@RequestBody ReferralMerchantAppDTO refMerchant){

        logger.info("download app contents "+refMerchant.toString());

        try {
            refMerchant=uiService.validateRefMerchantAppMobile(refMerchant);
            String result = uiService.sendDownloadAppSMS(refMerchant.getMobile_no(),refMerchant.getRef_url());
            if(result.equalsIgnoreCase("SUCCESS")){
                refMerchant.setResp_code("0000");
            }else{
                refMerchant.setResp_code("8000");
            }
        } catch (PortalException e) {
            e.printStackTrace();
            refMerchant.setResp_code("8888");
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return refMerchant;
    }

    @CrossOrigin(origins = "https://www.fonepaisa.com")
	@RequestMapping(value = "/downloadApp", method = RequestMethod.POST)
	public @ResponseBody downloadAppDTO DownloadApp(@RequestBody downloadAppDTO downloadapp){
	  
	     logger.info("download app contents "+downloadapp.toString());
	     
	     try {
            downloadapp=uiService.validateDownloadApp(downloadapp);
            uiService.verifyGoogleCaptcha(downloadapp.getgCaptcha());
            String result = uiService.sendDownloadAppSMS(downloadapp.getMobileNo(),"");
            if(result.equalsIgnoreCase("SUCCESS")){
            	downloadapp.setRespMsg("Download link will be sent shortly");
                return downloadapp;
            }else{
            	downloadapp.setRespMsg("Some error occurred. Please try again");
                return downloadapp;
            }
        } catch (PortalException e) {
            e.printStackTrace();
        	downloadapp.setRespMsg("Cannot send the link. Please try again");
            return downloadapp;
        } catch (JSONException e) {
            downloadapp.setRespMsg("Cannot send the link. Please try again");
            return downloadapp;
        }
	}
    /**
     * @author shyamdew k.
     */
	@RequestMapping(value = "/resend/message", method = RequestMethod.POST)
	 public  @ResponseBody PaymentInquiryDTO resendSms(@RequestBody PaymentInquiryDTO ioMessage, HttpServletRequest request){
        /*Create the method in */
            logger.info("Payment:Inquiry Request Received data"+ioMessage);
            try {
            	//TODO 
            	ioMessage = (PaymentInquiryDTO)headerFilterHandler.process(MessageConstants.PAYMENT_INQUIRY, ioMessage, request);
            	logger.info("____" + ioMessage.toString());
            	if(ioMessage.getBulk_payment_reference_csv() != null && ioMessage.getBulk_payment_reference_csv().trim() != ""){
            		asyncCallerService.sendBulkMessage(ioMessage);
                    ioMessage.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
                    ioMessage.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
            		return ioMessage;
            	}
                PaymentInquiryDTO responseMsg=(PaymentInquiryDTO)serviceRequestHandler.process(MessageConstants.PAYMENT_INQUIRY,ioMessage);
                logger.info("Payment:Inquiry Request Successful");
                responseMsg = uiService.resendMessage(responseMsg);
                logger.info("message resend Request Successful");
            }    
            catch(PortalException e){
                ioMessage.setRespCode(PortalException.getCode(e.getMessage()));
                ioMessage.setRespMsg(PortalException.getDescription(e.getMessage()));
                logger.info("Payment:Inquiry Request Failed ["+ioMessage.getRespCode()+"]["+ioMessage.getRespMsg()+"]");
                return ioMessage;
            }
			return ioMessage;
        }
	@RequestMapping(value = "/fetch/bene/instr", method = RequestMethod.POST)
	public @ResponseBody BeneInstrDTO fetch_bene_detail(@RequestBody BeneInstrDTO requestDTO,HttpServletRequest request) throws ParseException, PortalException {
		logger.info("/fetch/bene/instr:Request recieved"+requestDTO);
		//BeneInstrDTO responseDTO = null;
		try{
			requestDTO = (BeneInstrDTO)headerFilterHandler.process(MessageConstants.BENEF_INSTR_DETAIL, requestDTO, request);
			logger.info("/fetch/bene/instr:Header mapped"+requestDTO);
			requestDTO = (BeneInstrDTO)serviceRequestHandler.process(MessageConstants.BENEF_INSTR_DETAIL,requestDTO);
			logger.info("/fetch/bene/instr:Request processed"+requestDTO);
		}
		catch(PortalException e){
			requestDTO.setResp_code(PortalException.getCode(e.getMessage()));
			requestDTO.setResp_msg(PortalException.getDescription(e.getMessage()));
			logger.info("/fetch/bene/instr:Error found"+requestDTO); 
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return requestDTO;
	}
    @RequestMapping(value = "/request", method = RequestMethod.GET, params = {"CalledNum","CallerNum","sent_date_time"})
    public @ResponseBody String missedCallRequest(
            @RequestParam(value = "CalledNum") String calledNum,
            @RequestParam(value = "CallerNum") String callerNum,
            @RequestParam(value="sent_date_time") String sentDateTime){
        String phoneNo = callerNum.substring(2);
        try {
            Merchant_Store_Table storeDetail = uautDao.fetchStoreDetail(Constants.MOBILE_NO,phoneNo);
            if(storeDetail != null){
                /*
                 * get the last 5 transaction for the merchant 
                 * send the notification
                 */
                JSONObject storeDet = new JSONObject();
                try {
                    CommonUtil.addValueToJsonObject(storeDet, Constants.MOBILE_NO, storeDetail.getStore_mobile());
                    CommonUtil.addValueToJsonObject(storeDet, Constants.STORE_NAME, storeDetail.getStore_name());
                    CommonUtil.addValueToJsonObject(storeDet, Constants.MERCHANT_ID, storeDetail.getMerc_id());
                    CommonUtil.addValueToJsonObject(storeDet, Constants.STORE_ID, storeDetail.getStore_id());
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                JSONArray lastTran = uautDao.fetchLastTran((long) 5,Constants.HELP_TYPE_MERCHANT,storeDetail.getStore_id()+"#"+storeDetail.getMerc_id());
                if(lastTran != null){
                    uiService.sendHelpNotification(Constants.HELP_TYPE_MERCHANT,storeDet,lastTran);
                }
                else{
                    uiService.sendHelpNotification(Constants.HELP_TYPE_MERCHANT,storeDet,null);
                }
            }
            else{
                Consumer_Master_Table consumerDetail = uautDao.fetchConsumerDetail(phoneNo);
                if(consumerDetail != null){
                    /*
                     * get the last 5 transaction for the consumer
                     * send the notification
                     */
                    JSONObject consumerDet = new JSONObject();
                    try {
                        CommonUtil.addValueToJsonObject(consumerDet, Constants.MOBILE_NO, consumerDetail.getMobile_no());
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    JSONArray lastTran = uautDao.fetchLastTran((long) 5, Constants.HELP_TYPE_CONSUMER,consumerDetail.getUser_id());
                    if(lastTran != null){
                        uiService.sendHelpNotification(Constants.HELP_TYPE_CONSUMER,consumerDet,lastTran);
                    }
                    else{
                        uiService.sendHelpNotification(Constants.HELP_TYPE_CONSUMER,consumerDet,null);
                    }
                }
                else{
                    /*
                     * send the download link
                     */
                    uiService.sendDownloadAppSMS(phoneNo,"");
                }
            }
        } catch (PortalException e) {
            e.printStackTrace();
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return "response given success";
    }
    
	@CrossOrigin(origins = "https://www.fonepaisa.com")
	@RequestMapping(value = "/leads/add", method = RequestMethod.POST)
	public  @ResponseBody LeadsMerchantDTO addMerchant(@RequestBody LeadsMerchantDTO LeadsData,HttpServletRequest request){

		logger.info("recieved a request to add the new merchant  details"+LeadsData.toStringadd());
		java.util.Date date = new java.util.Date();
		long t = date.getTime();
		java.sql.Timestamp sqlTimestamp = new java.sql.Timestamp(t);
		LeadsMerchantDTO Response_result_data =new  LeadsMerchantDTO();
		String ipAddress = request.getHeader("X-FORWARDED-FOR");

		LeadsData.setdate_time_stamp(sqlTimestamp); 
		if(ipAddress==null){
			LeadsData.setsrc_ip_address(request.getRemoteAddr().toString());
		}else{
			LeadsData.setsrc_ip_address(ipAddress);
		}

		try{
			LeadsData=uiService.validateLeadsMerchmsg(LeadsData, "addMerchantLeads");
			logger.info("Message validation done");
			logger.info("location"+LeadsData.getlocation());
			if(!LeadsData.getlocation().equalsIgnoreCase("SMS")){
			    uiService.verifyGoogleCaptcha(LeadsData.getgoogle_captcha_response());
			}
			logger.info("Captcha validation done");
			Response_result_data = uiService.insertMerchantLeads(LeadsData);
			return Response_result_data;
		}catch(HibernateJdbcException e){
			LeadsData.setResp_code(PortalException.getCode(PortalException.DB_INSERTIION_ERROR));
			LeadsData.setResp_msg(PortalException.getDescription(PortalException.DB_INSERTIION_ERROR));
			logger.error("Refer Request Failed ["+LeadsData.getResp_code()+"]["+LeadsData.getResp_msg()+"]");
			return LeadsData;			
		}catch(PortalException e){
			LeadsData.setResp_code(PortalException.getCode(e.getMessage()));
			LeadsData.setResp_msg(PortalException.getDescription(e.getMessage()));
			logger.error("Refer Request Failed ["+LeadsData.getResp_code()+"]["+LeadsData.getResp_msg()+"]");
			return LeadsData;
		}		
	}
	@RequestMapping(value = "/leads/refer", method = RequestMethod.POST)
	public  @ResponseBody LeadsMerchantDTO referMerchant(@RequestBody LeadsMerchantDTO LeadsData,HttpServletRequest request){

		logger.info("recieved a request to refer the new merchant  details"+LeadsData.toStringrefer());
		java.util.Date date = new java.util.Date();
		long t = date.getTime();
		java.sql.Timestamp sqlTimestamp = new java.sql.Timestamp(t);
		LeadsMerchantDTO Response_result_data =new  LeadsMerchantDTO();
		String ipAddress = request.getHeader("X-FORWARDED-FOR");

		LeadsData.setdate_time_stamp(sqlTimestamp); 
		if(ipAddress==null){
			LeadsData.setsrc_ip_address(request.getRemoteAddr().toString());
		}else{
			LeadsData.setsrc_ip_address(ipAddress);
		}

		try {
			LeadsData=uiService.validateLeadsMerchmsg(LeadsData, "referMerchant");
			logger.info("Message validation done");
			LeadsData=uiService.getLeadsauthmsg(LeadsData);
			logger.info("Message Authentication done");
			Response_result_data = uiService.insertMerchantLeads(LeadsData);
			return Response_result_data;
		}catch(HibernateJdbcException e){
			LeadsData.setResp_code(PortalException.getCode(PortalException.DB_INSERTIION_ERROR));
			LeadsData.setResp_msg(PortalException.getDescription(PortalException.DB_INSERTIION_ERROR));
			logger.error("Refer Request Failed ["+LeadsData.getResp_code()+"]["+LeadsData.getResp_msg()+"]");
			return LeadsData;			
		}catch (PortalException e) {
			LeadsData.setResp_code(PortalException.getCode(e.getMessage()));
			LeadsData.setResp_msg(PortalException.getDescription(e.getMessage()));
			logger.error("Refer Request Failed ["+LeadsData.getResp_code()+"]["+LeadsData.getResp_msg()+"]");			
			return LeadsData;
		}	
	}
	@RequestMapping(value = "/referral/earnings", method = RequestMethod.POST)
	public  @ResponseBody ReferralEarningsDTO ReferralEarnings(@RequestBody ReferralEarningsDTO referralEarnings)
	{
		try {
			referralEarnings=uiService.validateReferralEarninsgmsg(referralEarnings);
			logger.info("Message validation done");
			referralEarnings=uiService.getReferralEarningsauthmsg(referralEarnings);  
			logger.info("Message Authentication done");
			referralEarnings=uiService.getReferralEarnings(referralEarnings);
			return referralEarnings;
		}catch (PortalException e) {
			referralEarnings.setResp_code(PortalException.getCode(e.getMessage()));
			referralEarnings.setResp_msg(PortalException.getDescription(e.getMessage()));
			logger.error("Refer Request Failed ["+referralEarnings.getResp_code()+"]["+referralEarnings.getResp_msg()+"]");
			referralEarnings.setResp_code("1111");
			referralEarnings.setResp_msg("service not yet fixed");
			return referralEarnings;
		} 
	}
	/*
     * Author : Nischal
     * DATE:June 6,2017
     * Description: to fetch failed bulk requests  
     * */  
       
    @RequestMapping(value = "/failedBulkReq/fetch" ,method=RequestMethod.POST)
    public @ResponseBody FetchBulkFaileMerReq failedBulkReqFetchMer(@RequestBody FetchBulkFaileMerReq req, HttpServletRequest request) {
        logger.info("requested data"+req.toString());
		try {
			req = (FetchBulkFaileMerReq)headerFilterHandler.process(MessageConstants.FETCH_FAILED_BULK_REQ, req, request);
        	logger.info("____" + req.toString());
        	req=(FetchBulkFaileMerReq)serviceRequestHandler.process(MessageConstants.FETCH_FAILED_BULK_REQ,req);
        	return req;
		}catch (PortalException e ) {
			req.setRespCode(PortalException.getCode(e.getMessage()));
			req.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Fetch users Failed["+req.getRespCode()+"]["+req.getRespMsg());
        	return req;
		}
	}
    /*
     * Author : Nischal
     * DATE:June 14,2017
     * Description: to fetch failed bulk requests  
     * */  
       
    @RequestMapping(value = "/bulkTmplt/fetch" ,method=RequestMethod.POST)
    public @ResponseBody FetchBulkUpldTmpltIdDTO bulkTmpltIdFetch(@RequestBody FetchBulkUpldTmpltIdDTO req, HttpServletRequest request) {
        logger.info("requested data"+req.toString());
		try {
			req = (FetchBulkUpldTmpltIdDTO)headerFilterHandler.process(MessageConstants.FETCH_BULK_UPLD_TMPLT_ID, req, request);
        	logger.info("____" + req.toString());
        	req = (FetchBulkUpldTmpltIdDTO)serviceRequestHandler.process(MessageConstants.FETCH_BULK_UPLD_TMPLT_ID,req);
        	return req;
		}catch (PortalException e ) {
			req.setRespCode(PortalException.getCode(e.getMessage()));
			req.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Fetch users Failed["+req.getRespCode()+"]["+req.getRespMsg());
        	return req;
		}
	}
    /*
     * Author : Nischal
     * DATE:January 8,2016
     * Description: to fetch users for particular merchant 
     * */  
       
    @RequestMapping(value = "/fetch/users" ,method=RequestMethod.POST)
    public @ResponseBody FetchUsersForMerchDTO fetchUsers(@RequestBody FetchUsersForMerchDTO req, HttpServletRequest request) {
        logger.info("requested data"+req.toString());
		try {
			req = (FetchUsersForMerchDTO)headerFilterHandler.process(MessageConstants.FETCH_USERS_FOR_MERCHANT, req, request);
        	logger.info("____" + req.toString());
        	req=(FetchUsersForMerchDTO)serviceRequestHandler.process(MessageConstants.FETCH_USERS_FOR_MERCHANT,req);
        	return req;
		}catch (PortalException e ) {
			req.setRespCode(PortalException.getCode(e.getMessage()));
			req.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Fetch users Failed["+req.getRespCode()+"]["+req.getRespMsg());
        	return req;
		}
	}
    /*
     * Author : Nischal
     * DATE:January 8,2016
     * Description: create Single User for a merchant
     * */  
       
    @RequestMapping(value = "/create/singleuser" ,method=RequestMethod.POST)
    public @ResponseBody CreateSingleUserForMerchDTO createSingleUser(@RequestBody CreateSingleUserForMerchDTO req, HttpServletRequest request) {
        logger.info("requested data"+req.toString());
		try {
			req = (CreateSingleUserForMerchDTO)headerFilterHandler.process(MessageConstants.CREATE_SINGLE_USER_FOR_MERCHANT, req, request);
        	logger.info("____" + req.toString());
        	req=(CreateSingleUserForMerchDTO)serviceRequestHandler.process(MessageConstants.CREATE_SINGLE_USER_FOR_MERCHANT,req);
        	return req;
		}catch (PortalException e ) {
			req.setRespCode(PortalException.getCode(e.getMessage()));
			req.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Fetch users Failed["+req.getRespCode()+"]["+req.getRespMsg());
        	return req;
		}
	}
    /*
     * Author : Nischal
     * DATE:January 8,2016
     * Description: Create Bulk users for a merchant  
     * */  
       
    @RequestMapping(value = "/create/bulkcreateusers" ,method=RequestMethod.POST)
    public @ResponseBody BulkCreateUsersDTO createBulkUsers(@RequestBody BulkCreateUsersDTO req, HttpServletRequest request) {
        logger.info("requested data"+req.toString());
		try {
			req = (BulkCreateUsersDTO)headerFilterHandler.process(MessageConstants.BULK_CREATE_USERS, req, request);
        	logger.info("____" + req.toString());
        	req=(BulkCreateUsersDTO)serviceRequestHandler.process(MessageConstants.BULK_CREATE_USERS,req);
        	return req;
		}catch (PortalException e ) {
			req.setRespCode(PortalException.getCode(e.getMessage()));
			req.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Fetch users Failed["+req.getRespCode()+"]["+req.getRespMsg());
        	return req;
		}
	}
    /*
     * Author : Nischal
     * DATE:January 8,2016
     * Description: Create Bulk users for a merchant  
     * */  
    @RequestMapping(value = "/fetch/userbulkrequests", method = RequestMethod.POST)
	public @ResponseBody FetchBulkCreateUserListDTO fetchBulkAddUsersList(@RequestBody FetchBulkCreateUserListDTO req,HttpServletRequest request){
			try {
				logger.info(req.toString());
				req = (FetchBulkCreateUserListDTO)headerFilterHandler.process(MessageConstants.FETCH_BULK_CREATE_USER, req, request);
	          	logger.info("____" + req.toString());
				req = (FetchBulkCreateUserListDTO)serviceRequestHandler.process(MessageConstants.FETCH_BULK_CREATE_USER,req);
				return req;
			}catch(PortalException e){
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("Fetch bulk user list["+req.getRespCode()+"]["+req.getRespMsg());
	          	return req;			
			}
		}
    /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: to download the payout records */  
       
    @RequestMapping(value = "/download/payoutDetail" ,method=RequestMethod.POST)
    public void payoutDetailDownload(PayoutReqDTO req, HttpServletRequest request,HttpServletResponse response) {
		List<Payment_detail_inq> result_list = null;
    	String csvFileName = "Payout_dtl_inq.csv";
    	response.setContentType("text/csv");
		String headerKey = "Content-Disposition";
	    String headerValue = String.format("attachment; filename=\"%s\"",
	                csvFileName);
	    response.setHeader(headerKey, headerValue);
	    logger.info("requested data"+req.toString());
		try {
			req = (PayoutReqDTO)headerFilterHandler.process(MessageConstants.GET_PAYOUT_DETAIL_INQ_DOWNLOAD, req, request);
        	logger.info("____" + req.toString());
			 CSVWriter writer = new CSVWriter(response.getWriter());
			 org.json.JSONObject jObj=(org.json.JSONObject)serviceRequestHandler.process(MessageConstants.GET_PAYOUT_DETAIL_INQ_DOWNLOAD,req);
			if((boolean) jObj.get("valid")) {
					result_list = uiService.checkPayment_detail_inqRecords(req);
					if (result_list == null || result_list.isEmpty()) {
						CommonUtil.writemessage(writer,"No entries in the date range you have selected or the merchant Id you have selected ");
					}else{
						int size = result_list.size();
						for(int i=0;i<size;i++){
							result_list.get(i).setPAYMENT_REFERENCE("'"+result_list.get(i).getPAYMENT_REFERENCE());
							String hashmsgString = "|" + result_list.get(i).getPAYMENT_REFERENCE() + "|" + result_list.get(i).getMERCHANT_ID() ;
							logger.info("hash "+i+" str "+hashmsgString);
							byte[] hashBytes;
							hashBytes = HashGenerator.generateHash(hashmsgString.getBytes(), "md5");
							result_list.get(i).setChecksum(CommonUtil.bytesToHexString(hashBytes));
						}
						ColumnPositionMappingStrategy<Payment_detail_inq> strat = new ColumnPositionMappingStrategy<Payment_detail_inq>();
						strat.setType(Payment_detail_inq.class);
						String[] columns = new String[] {"PAYMENT_REFERENCE","MERCHANT_ID","NAME","PAYMENT_DATE","INVOICE_ID","ORIGINAL_REFERENCE","ADDRESS_TYPE","CALC_SRC","PG_TXN_ID","PG_ID","PG_PAYMENT_REFERENCE","PAYOUT_DATE","SOF_DTLS","SOF_COUNT","CONSUMER_ID","REMARKS","ESCROW_BANK_ACCT","PAYOUT_DONE_DATE","PAYOUT_REFERENCE","STORE_ID","CREATED_BY","CREATED_AT","LAST_EDITED_BY","LAST_EDITED_AT","DR_CR_IND","TRANSACTION_STATUS","NODAL_OR_VIRTUAL","PAYOUT_FLG","INVOICE_AMT","TDR","TAX_AMT","TOTAL_FEE_AMT","MERCHANT_PAYOUT_AMT","CHECKSUM"}; // the fields to bind do in your JavaBean
						strat.setColumnMapping(columns);
						BeanToCsv<Payment_detail_inq> bean = new BeanToCsv<Payment_detail_inq>();
						bean.write(strat, response.getWriter(), result_list);
						logger.info("PMR working fine");
					}
	        }else{
	        	CommonUtil.writemessage(writer,"Session might not be valid please login and logout");
	        }
		} catch (PortalException e ) {
			e.printStackTrace();
			logger.error("failed "+e);
			try {
				CSVWriter writer = new CSVWriter(response.getWriter());
				CommonUtil.writemessage(writer,"Failed to fetch the data please retry");
			} catch (IOException e1) {
				e1.printStackTrace();
			}
		}catch(IOException e){
			e.printStackTrace();
		} catch (JSONException | NoSuchAlgorithmException e) {
			e.printStackTrace();
			try {
				CSVWriter writer = new CSVWriter(response.getWriter());
				CommonUtil.writemessage(writer,"Service failed");
			} catch (IOException e1) {
				e1.printStackTrace();
			}
		} 
    }
    
    /*
     * Author : Nischal
     * DATE:January 6,2016
     * Description: to fetch records from PDI to show TDR
     * */  
       
    @RequestMapping(value = "/fetch/payoutDetail" ,method=RequestMethod.POST)
    public @ResponseBody PayoutReqDTO payoutDetailFetch(@RequestBody PayoutReqDTO req, HttpServletRequest request) {
        logger.info("requested data"+req.toString());
		try {
			req = (PayoutReqDTO)headerFilterHandler.process(MessageConstants.GET_PAYOUT_DETAIL_INQ_DOWNLOAD, req, request);
        	logger.info("____" + req.toString());
			 org.json.JSONObject jObj=(org.json.JSONObject)serviceRequestHandler.process(MessageConstants.GET_PAYOUT_DETAIL_INQ_DOWNLOAD,req);
			if((boolean) jObj.get("valid")) {
				 List<Payment_detail_inq> result_list = uiService.checkPayment_detail_inqRecords(req);
					if (result_list == null || result_list.isEmpty()) {
						req.setRespCode(PortalException.getCode(PortalException.NO_ROWS_FOR_DATE_RANGE));
						req.setRespMsg(PortalException.getDescription(PortalException.NO_ROWS_FOR_DATE_RANGE));
						return req;
					}else{
						ArrayList<Payout_indvidualdetail_list> resultSet1 = new ArrayList<Payout_indvidualdetail_list>();
					 	Iterator<Payment_detail_inq> iterator_resultList=result_list.iterator();
						while(iterator_resultList.hasNext()){
							  	Payment_detail_inq Payment_detail_row = iterator_resultList.next();
						  		resultSet1.add(uiService.formPayoutIndData(Payment_detail_row));
						}
						req.setTran_list(resultSet1);
						req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
						req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
						return req;
					}
	        }else{
	        	req.setRespCode(PortalException.getCode(PortalException.UNAUTHORISED_MESSAGE));
				req.setRespMsg(PortalException.getDescription(PortalException.UNAUTHORISED_MESSAGE));
				return req;
	        }
		} catch (PortalException e ) {
			req.setRespCode(PortalException.getCode(e.getMessage()));
			req.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Payout inquire Failed["+req.getRespCode()+"]["+req.getRespMsg());
        	return req;
		} catch (JSONException e) {
			e.printStackTrace();
			req.setRespCode("7999");
			req.setRespMsg("SYSTEM!!FAILURE");
			return req;
		}
	}
    /*
     * Author : Nischal
     * DATE:January 6,2016
     * Description: to update TDR tax 
     * */  
       
    @RequestMapping(value = "/update/tdrandtax" ,method=RequestMethod.POST)
    public @ResponseBody UpdateTDRandTaxDTO updateTDRAndTax(@RequestBody UpdateTDRandTaxDTO req, HttpServletRequest request) {
        logger.info("requested data"+req.toString());
		try {
			req = (UpdateTDRandTaxDTO)headerFilterHandler.process(MessageConstants.UPDATE_TDR_AND_TAX_AMOUNT, req, request);
        	logger.info("____" + req.toString());
        	req=(UpdateTDRandTaxDTO)serviceRequestHandler.process(MessageConstants.UPDATE_TDR_AND_TAX_AMOUNT,req);
        	return req;
		}catch (PortalException e ) {
			req.setRespCode(PortalException.getCode(e.getMessage()));
			req.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Merchant : Payments inquire Failed["+req.getRespCode()+"]["+req.getRespMsg());
        	return req;
		}
	}
    /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: to upload the payout records after MDR calculation
     * */  
    
	@RequestMapping(value = "/upload/payoutDetailCalculated", method = RequestMethod.POST)
	public @ResponseBody BulkTDRCalcDTO ProcessedPayoutDetail(BulkTDRCalcDTO req,HttpServletRequest request, ModelMap model) throws ParseException,
	PortalException, IOException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
		try {
			req = (BulkTDRCalcDTO)headerFilterHandler.process(MessageConstants.BULK_UPLOAD_TDR_TAX_ADD, req, request);
        	logger.info("____" + req.toString());
				MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
				MultipartFile multipartFile = multipartRequest.getFile("file");
				SimpleDateFormat sdf = new SimpleDateFormat("MM-yyyy-dd-ss-mm");
				Date date = new Date();
				String time = sdf.format(date);
				String csvFileUploadLocation=uiService.getCSVFileUploadLocation();
				logger.info("upload location"+csvFileUploadLocation);
				String fileName=csvFileUploadLocation+time+".csv";
				multipartFile.transferTo(new File(fileName));
				logger.info("done uploading");
				if(CsvFileCheck.hasRecords(fileName).equals("true"))
				{
					ColumnPositionMappingStrategy<payout_detail_inq_upload> strat = new ColumnPositionMappingStrategy<payout_detail_inq_upload>();
				    strat.setType(payout_detail_inq_upload.class);
				    String[] columns = new String[] {"PAYMENT_REFERENCE","MERCHANT_ID","NAME","PAYMENT_DATE","INVOICE_ID","ORIGINAL_REFERENCE","ADDRESS_TYPE","CALC_SRC","PG_TXN_ID","PG_ID","PG_PAYMENT_REFERENCE","PAYOUT_DATE","SOF_DTLS","SOF_COUNT","CONSUMER_ID","REMARKS","ESCROW_BANK_ACCT","PAYOUT_DONE_DATE","PAYOUT_REFERENCE","STORE_ID","CREATED_BY","CREATED_AT","LAST_EDITED_BY","LAST_EDITED_AT","DR_CR_IND","TRANSACTION_STATUS","NODAL_OR_VIRTUAL","PAYOUT_FLG","INVOICE_AMT","TDR","TAX_AMT","TOTAL_FEE_AMT","MERCHANT_PAYOUT_AMT","CHECKSUM"};
				    strat.setColumnMapping(columns);
				    CSVParser parser =new CSVParser();
				    CSVReader csvReader = new CSVReader(new FileReader(fileName),1,parser);
				    CsvToBean<payout_detail_inq_upload> csv = new CsvToBean<payout_detail_inq_upload>();
				    List<payout_detail_inq_upload> list = csv.parse(strat, csvReader);
				    req.setCalc_list((ArrayList<payout_detail_inq_upload>) list);
				    req=(BulkTDRCalcDTO)serviceRequestHandler.process(MessageConstants.BULK_UPLOAD_TDR_TAX_ADD,req);
				    return req;
				}
				req.setRespCode(PortalException.getCode(PortalException.EMPTY_CSV_FILE));
				req.setRespMsg(PortalException.getDescription(PortalException.EMPTY_CSV_FILE));
				return req;
		} catch (IllegalStateException  e) {
			e.printStackTrace();
			req.setRespCode("7999");
			req.setRespMsg("SYSTEM!!FAILURE");
			return req;
		}
	}
    /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: to get all the payout Records 
     * */
	/**
     * @author shyamdew k.
     */
	@RequestMapping(value = {"/Payout/inquireHistory","payout/inquire"}, method = RequestMethod.POST)
	    public @ResponseBody Merchant_inquire_payout Payout_inquire_history(@RequestBody Merchant_inquire_payout req, HttpServletRequest request) {
	    	  logger.info("Request recieved data= " + req.toString());
	          try{
	        	  req = (Merchant_inquire_payout)headerFilterHandler.process(MessageConstants.MERCHANT_PAYOUT_INQUIRE, req, request);
	          	  logger.info("____" + req.toString());
	        	  Merchant_inquire_payout inquiredDTO = (Merchant_inquire_payout) serviceRequestHandler.process(MessageConstants.MERCHANT_PAYOUT_INQUIRE, req);
	        	  logger.info("Merchant : Payments inquire request successful");
	        	  return inquiredDTO;
	          }
	          catch(Exception e){
	        	  req.setResponse_code(PortalException.getCode(e.getMessage()));
	        	  req.setResponse_message(PortalException.getDescription(e.getMessage()));
	          	logger.info("Merchant : Payments inquire Failed["+req.getResponse_code()+"]["+req.getResponse_message());
	          	return req;
	          }
	    }
         /*
          * Author : Nischal
          * DATE:September 16,2016
          * Description: to get the individual records in that payout */
	/**
     * @author shyamdew k.
     */
	    @RequestMapping(value = {"/Payout/indInq","payout/inquire_detail"}, method = RequestMethod.POST)
	    public @ResponseBody Payout_indiv_detail Payout_inquire_ind_detail(@RequestBody Payout_indiv_detail req, HttpServletRequest request) {
	    	  logger.info("Request recieved data= " + req.toString());
	          try{
	        	  req = (Payout_indiv_detail)headerFilterHandler.process(MessageConstants.PAYOUT_IND_DETAIL_INQ, req, request);
	          	  logger.info("____" + req.toString());
	        	  org.json.JSONObject jObj=(org.json.JSONObject) serviceRequestHandler.process(MessageConstants.PAYOUT_IND_DETAIL_INQ, req);
					if((boolean) jObj.get("valid")) {
						logger.info("Merchant : Payments inquire request successful");
						req=uiService.fetchPayoutInd_details(req);
						return req;
					}
				    req.setResponse_code(PortalException.getCode(PortalException.UNAUTHORISED_MESSAGE));
			        req.setResponse_message(PortalException.getDescription(PortalException.UNAUTHORISED_MESSAGE));
					return req;	
	          }
	          catch(JSONException e){
				    req.setResponse_code(PortalException.getCode(PortalException.UNAUTHORISED_MESSAGE));
			        req.setResponse_message(PortalException.getDescription(PortalException.UNAUTHORISED_MESSAGE));
	        	  logger.info(e.getMessage());
	        	  return req;
	          }
	          catch(PortalException e){
	        	  req.setResponse_code(PortalException.getCode(e.getMessage()));
	        	  req.setResponse_message(PortalException.getDescription(e.getMessage()));
	          	 logger.info("Merchant : Payments inquire Failed["+req.getResponse_code()+"]["+req.getResponse_message());
	          	return req;
	          }
	    }
	    /*
	     * Author : Nischal
	     * DATE:March 20,2017
	     * Description: Update EPIF remarks
	     * */  
	       
	    @RequestMapping(value = "/update/EPIFremarks" ,method=RequestMethod.POST)
	    public @ResponseBody UpdateEPIFRecordDTO updateEPIFremarks(@RequestBody UpdateEPIFRecordDTO req, HttpServletRequest request) {
	        logger.info("requested data"+req.toString());
			try {
				req = (UpdateEPIFRecordDTO)headerFilterHandler.process(MessageConstants.UPDATE_EPIF_REAMRKS, req, request);
	        	logger.info("____" + req.toString());
	        	req=(UpdateEPIFRecordDTO)serviceRequestHandler.process(MessageConstants.UPDATE_EPIF_REAMRKS,req);
	        	return req;
			}catch (PortalException e ) {
				req.setRespCode(PortalException.getCode(e.getMessage()));
				req.setRespMsg(PortalException.getDescription(e.getMessage()));
	        	logger.info("Merchant : Payments inquire Failed["+req.getRespCode()+"]["+req.getRespMsg());
	        	return req;
			}
		}
	    /*
	     * Author : Nischal
	     * DATE:March 20,2017
	     * Description: Insert BMI
	     * */  
	       
	    @RequestMapping(value = "/beneficiary/create" ,method=RequestMethod.POST)
	    public @ResponseBody BeneCreateDTO AddBenID(@RequestBody BeneCreateDTO req, HttpServletRequest request) {
	        logger.info("requested data"+req.toString());
			try {
				req = (BeneCreateDTO)headerFilterHandler.process(MessageConstants.ADD_BENE_ID, req, request);
	        	logger.info("____" + req.toString());
	        	req=(BeneCreateDTO)serviceRequestHandler.process(MessageConstants.ADD_BENE_ID,req);
	        	return req;
			}catch (PortalException e ) {
				req.setResp_code(PortalException.getCode(e.getMessage()));
				req.setResp_msg(PortalException.getDescription(e.getMessage()));
	        	logger.info("Created Bene : Failed["+req.getResp_code()+"]["+req.getResp_msg());
	        	return req;
			}
		}
	    /*
	     * Author : Nischal
	     * DATE:March 20,2017
	     * Description: Insert SPI
	     * */  
	       
	    @RequestMapping(value = "/instruction/split" ,method=RequestMethod.POST)
	    public @ResponseBody SplitPayoutInstDTO slitInstruction(@RequestBody SplitPayoutInstDTO req, HttpServletRequest request) {
	        logger.info("requested data"+req.toString());
			try {
				req = (SplitPayoutInstDTO)headerFilterHandler.process(MessageConstants.SPLIT_INSTRUCTION, req, request);
	        	logger.info("____" + req.toString());
	        	req=(SplitPayoutInstDTO)serviceRequestHandler.process(MessageConstants.SPLIT_INSTRUCTION,req);
	        	return req;
			}catch (PortalException e ) {
				req.setResp_code(PortalException.getCode(e.getMessage()));
				req.setResp_msg(PortalException.getDescription(e.getMessage()));
	        	logger.info("Created Bene : Failed["+req.getResp_code()+"]["+req.getResp_msg());
	        	return req;
			}
		}
	    
	    //TODO
	    /**
         *  @author Nischal R 
         * @since October 15,2016
         * Description: This to upload school master data  */
		@RequestMapping(value = "/Schooldata/Upload", method = RequestMethod.POST)
		public @ResponseBody Student_Data_uploadDTO School_Data_upload(Student_Data_uploadDTO req,HttpServletRequest request, ModelMap model) throws ParseException,
		 IOException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
			try {
				req = (Student_Data_uploadDTO)headerFilterHandler.process(MessageConstants.STUDENT_DATA_UPLOAD, req, request);
	          	logger.info("____" + req.toString());
				org.json.JSONObject jObj=(org.json.JSONObject)serviceRequestHandler.process(MessageConstants.STUDENT_DATA_UPLOAD,req);
				if((boolean) jObj.get("valid")) {
					MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
					MultipartFile multipartFile = multipartRequest.getFile("file");
					SimpleDateFormat sdf = new SimpleDateFormat("MM-yyyy-dd-ss-mm");
					Date date = new Date();
					String time = sdf.format(date);
					String csvFileUploadLocation=uiService.getCSVFileUploadLocation();
					logger.info("upload location"+csvFileUploadLocation);
					String fileName=csvFileUploadLocation+"school"+time+".csv";
					multipartFile.transferTo(new File(fileName));
					logger.info("done uploading");
					if(CsvFileCheck.hasRecords(fileName).equals("true"))
					{
						ColumnPositionMappingStrategy<SchoolMasterData> strat = new ColumnPositionMappingStrategy<SchoolMasterData>();
					    strat.setType(SchoolMasterData.class);
					    String[] columns = new String[] {"Admission_No", "Name",  "Roll_No",  "Date_of_birth",  "Year_of_admission",  "Standard", "Section", "Tap_card_No",  "Guardian1_name",  "Guardian2_name",  "Guardian1_Phone_No",  "Guardian2_Phone_No",  "Guardian1_Email",  "Guardian2_Email", "Blood_group"};
					    strat.setColumnMapping(columns);
					    CSVParser parser =new CSVParser();
					    CSVReader csvReader = new CSVReader(new FileReader(fileName),1,parser);
					    CsvToBean<SchoolMasterData> csv    = new CsvToBean<SchoolMasterData>();
					    List<SchoolMasterData> list 	   = csv.parse(strat, csvReader);
					    List<SchoolMasterData> return_data = new ArrayList<SchoolMasterData>();
					    Boolean  status;
						long t							   = date.getTime();
						java.sql.Date sqlTimestamp 		   = new java.sql.Date(t);
						Iterator<SchoolMasterData> iterator_toBeUpdate = list.iterator();
						SimpleDateFormat sdf_dob     	   = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
						SimpleDateFormat sdf_dob_exp 	   = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF.substring(0,Constants.SCHOOL_BULK_UPLOAD_DF.length()-2));
						while(iterator_toBeUpdate.hasNext()){
							 SchoolMasterData Obje_tobeUpd=iterator_toBeUpdate.next();
					    	 try {
					    		  	Obje_tobeUpd.setDate_of_birth(Obje_tobeUpd.getDate_of_birth().replace("-","/"));
					    		  	Obje_tobeUpd.setDate_of_birth(Obje_tobeUpd.getDate_of_birth().replace(".","/"));
					    		  	logger.info("dob3 "+Obje_tobeUpd.getDate_of_birth());
					    		  	if(Obje_tobeUpd.getDate_of_birth().length()<10){
					    		  		logger.info("exception case handling ");
					    		  		Date df_dob =	sdf_dob_exp.parse(Obje_tobeUpd.getDate_of_birth());
						    		 	java.sql.Date sql_dob = new java.sql.Date(df_dob.getTime());
						    		 	Obje_tobeUpd.setStudent_Date_of_birth(sql_dob);
					    		  	}else{
					    		  		logger.info("normal case handling 1 ");
						    		 	Date df_dob =	sdf_dob.parse(Obje_tobeUpd.getDate_of_birth());
						    		 	java.sql.Date sql_dob = new java.sql.Date(df_dob.getTime());
						    		 	Obje_tobeUpd.setStudent_Date_of_birth(sql_dob);
					    		  	}
					    		 	SchoolCommonFunctions.checkStudentData(Obje_tobeUpd);
							}catch(PortalException e){
								req.setRespCode(PortalException.getCode(e.getMessage()));
					        	req.setRespMsg(PortalException.getDescription(e.getMessage())+" "+Obje_tobeUpd.getAdmission_No()+Constants.RENTER_MSG);
					          	logger.info("School data upload Failed["+req.getRespCode()+"]["+req.getRespMsg());
					          	return req;			
							} catch (java.text.ParseException e1) {
								e1.printStackTrace();
								req.setRespCode(PortalException.getCode(PortalException.INVALID_DOB_SCHOOL)); 
								req.setRespMsg(PortalException.getDescription(PortalException.INVALID_DOB_SCHOOL)+" "+Obje_tobeUpd.getAdmission_No()+Constants.RENTER_MSG);
								return req;
							}
						}
					    Iterator<SchoolMasterData> iterator_resultList=list.iterator();
					    while(iterator_resultList.hasNext()){
					    	SchoolMasterData Obje=iterator_resultList.next();
					    	req.setTotal_records(req.getTotal_records()+1);
					    	 Obje.setSchool_id(req.getInstn_id());
					    	 Obje.setPrimary_Contact(Constants.SCHOOL_PRIMARY_CONTANCT);
					    	 Obje.setSection(Obje.getSection().toUpperCase());
					    	 Obje.setStatus_flg(Constants.ACTIVE_STUDENT);
								try{
								    	if(req.getNew_flag().equals("Y")){
									  		  Obje.setCreated_at(sqlTimestamp);
											  Obje.setCreated_by(req.getInstn_id()+"__"+req.getUser_id());
											  Object schoolMasterData_row=Obje;
											  status= uiService.insertOrUpdateRecord(schoolMasterData_row,"I");
											  req.setAdded_records(req.getAdded_records()+1);
											  Obje.setStatus(Constants.SUCCESSFULLY_ADDED);
											  return_data.add(Obje);
								    	}else{
								    		List<SchoolMasterData> output_list  = uiService.fetchstudent_data(Obje.getAdmission_No(),req.getInstn_id());
								    		if (output_list == null || output_list.isEmpty()) {
								    			  Obje.setCreated_at(sqlTimestamp);
												  Obje.setCreated_by(req.getInstn_id()+"__"+req.getUser_id());
												  Object schoolMasterData_row=Obje;
												  status= uiService.insertOrUpdateRecord(schoolMasterData_row,"I");
												  req.setAdded_records(req.getAdded_records()+1);
												  Obje.setStatus(Constants.SUCCESSFULLY_ADDED);
												  return_data.add(Obje);
								    		}else{
								    		 	 SchoolMasterDataUpdate obje_upd = SchoolCommonFunctions.convertToUpdateObject(Obje);
								    		 	 obje_upd.setLast_edited_at(sqlTimestamp);
								    		 	 obje_upd.setLast_edited_by(req.getInstn_id()+"__"+req.getUser_id());
												 status= uiService.insertOrUpdateRecord(obje_upd,"U");
												 req.setUpdated_records(req.getUpdated_records()+1);
												 Obje.setStatus(Constants.SUCCESSFULLY_UPDATED);
												 return_data.add(Obje);
								    		}
								    	}
								    }catch(Exception e){
								    		Obje.setStatus(Constants.DUPLICATE_RECORD);
									  		return_data.add(Obje);
									  		req.setFailedAdmNo(Obje.getAdmission_No());
									  		req.setStudent_data((ArrayList<SchoolMasterData>) return_data);
									  		req.setRespCode(PortalException.getCode(PortalException.DB_INSERTIION_ERROR));
											req.setRespMsg(PortalException.getDescription(PortalException.DB_INSERTIION_ERROR));
											return req;
								    }
								  	if(!status)
								  	{
								  		Obje.setStatus(Constants.FAILED_TO_INSERT);
								  		return_data.add(Obje);
								  		req.setFailedAdmNo(Obje.getAdmission_No());
								  		req.setStudent_data((ArrayList<SchoolMasterData>) return_data);
								  		req.setRespCode(PortalException.getCode(PortalException.DB_INSERTIION_ERROR));
										req.setRespMsg(PortalException.getDescription(PortalException.DB_INSERTIION_ERROR));
										return req;
								  	}
								  	
							  	}
					        req.setStudent_data((ArrayList<SchoolMasterData>) return_data);
					    	req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
							req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
							return req;
					}
					req.setRespCode(PortalException.getCode(PortalException.EMPTY_CSV_FILE));
					req.setRespMsg(PortalException.getDescription(PortalException.EMPTY_CSV_FILE));
					return req;
				}else{
					req.setRespCode(PortalException.getCode(PortalException.UNAUTHORISED_MESSAGE));
					req.setRespMsg(PortalException.getDescription(PortalException.UNAUTHORISED_MESSAGE));
					return req;
				}
			}catch(PortalException e){
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("School data upload Failed["+req.getRespCode()+"]["+req.getRespMsg());
	          	return req;			
	        } catch (IllegalStateException | JSONException e) {
				e.printStackTrace();
				req.setRespCode("7999");
				req.setRespMsg("SYSTEM!!FAILURE");
				return req;
			}
		}
		/**
         *  @author Nischal R 
         * @since October 15,2016
         * Description: This is to fetch Pending School bulk requests */
		@RequestMapping(value = "/fetch/SBulkRequests", method = RequestMethod.POST)
		public @ResponseBody FetchBulkSchoolReq fetchPending_SBulkRequests(@RequestBody FetchBulkSchoolReq req,HttpServletRequest request){
				try {
					logger.info(req.toString());
					req = (FetchBulkSchoolReq)headerFilterHandler.process(MessageConstants.FETCH_PENDING_SCHOOL_BULK, req, request);
		          	logger.info("____" + req.toString());
					req = (FetchBulkSchoolReq)serviceRequestHandler.process(MessageConstants.FETCH_PENDING_SCHOOL_BULK,req);
					return req;
				}catch(PortalException e){
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("Fetch Pending Bulk School Req Failed["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;			
				}
			}
		/**
         *  @author Nischal R 
         * @since April 24,2017
         * Description: This is to update pending fee request  */
		@RequestMapping(value = "/pendFeeData/update", method = RequestMethod.POST)
		public @ResponseBody UpdatePendFeeReqdto PendingFeeReqUpdate(@RequestBody UpdatePendFeeReqdto req,HttpServletRequest request){
				try {
					logger.info(req.toString());
					req = (UpdatePendFeeReqdto)headerFilterHandler.process(MessageConstants.UPDATE_PENDING_FEE_REQ, req, request);
		          	logger.info("____" + req.toString());
					req = (UpdatePendFeeReqdto)serviceRequestHandler.process(MessageConstants.UPDATE_PENDING_FEE_REQ,req);
					return req;
				}catch(PortalException e){
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("Fetch Pending Bulk School Req Failed["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;			
				}
			}
		
		/**
	     * @author Nischal R 
	     * @since October 15,2016
	     * Description: to download the bulk payout records school */  
	       
	    @RequestMapping(value = "/school_pend_list/download" ,method=RequestMethod.POST)
	    public void FetchBulkSchoolReq(FetchBulkSchoolReq req, HttpServletRequest request,HttpServletResponse response) {
	    	String csvFileName = "PendingFeeReq.csv";
	    	response.setContentType("text/csv");
			String headerKey = "Content-Disposition";
		    String headerValue = String.format("attachment; filename=\"%s\"",
		                csvFileName);
		    response.setHeader(headerKey, headerValue);
		    logger.info("requested data"+req.toString());
			try {
				 CSVWriter writer = new CSVWriter(response.getWriter());	 
				 logger.info(req.toString());
					req = (FetchBulkSchoolReq)headerFilterHandler.process(MessageConstants.FETCH_PENDING_SCHOOL_BULK, req, request);
		          	logger.info("____" + req.toString());
					req = (FetchBulkSchoolReq)serviceRequestHandler.process(MessageConstants.FETCH_PENDING_SCHOOL_BULK,req);		         
					ArrayList<FeesComponentTable> outputList = req.getPend_list();
		         if (outputList == null || outputList.isEmpty()) {
		        	 CommonUtil.writemessage(writer,"No Pending entries To be raised");
		         }else{
		        	Iterator<FeesComponentTable> itr = outputList.iterator();
		        	ArrayList<FeesComponentTable> fmt_list = new ArrayList<FeesComponentTable>();
		        	while (itr.hasNext()) {
		        		FeesComponentTable feeData = itr.next();
		        		SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
		        		feeData.setExpiry_date(sdf.format(feeData.getExp_date()));
		        		fmt_list.add(feeData);
					}
						ColumnPositionMappingStrategy<FeesComponentTable> strat = new ColumnPositionMappingStrategy<FeesComponentTable>();
						strat.setType(FeesComponentTable.class);
						String[] columns = new String[] {"Ser_no","Admission_No", "Name", "Fees", "Fee_type", "Expiry_date","Year_of_admission"};
						strat.setColumnMapping(columns);
						BeanToCsv<FeesComponentTable> bean = new BeanToCsv<FeesComponentTable>();
						bean.write(strat, response.getWriter(), fmt_list);
		         }
		    }catch (PortalException e) {
				e.printStackTrace();
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("School bulk add failed["+req.getRespCode()+"]["+req.getRespMsg());
	          	try{
	          		CSVWriter writer = new CSVWriter(response.getWriter());
					CommonUtil.writemessage(writer,req.getRespMsg());
				} catch (IOException e1) {
					e1.printStackTrace();
				}
	        }catch(IOException e){
					e.printStackTrace();
			}  
	    }
		/**
         * @author Nischal R 
         * @since October 15,2016
         * Description: This is to fetch Pending School bulk requests */
		@RequestMapping(value = "/remove/SchoolPBReq", method = RequestMethod.POST)
		public @ResponseBody RemoveSchoolPBreq removeSchoolPBReq(@RequestBody RemoveSchoolPBreq req,HttpServletRequest request){
				try {
					logger.info(req.toString());
					req = (RemoveSchoolPBreq)headerFilterHandler.process(MessageConstants.REMOVE_PENDING_SCHOOL_BULK, req, request);
		          	logger.info("____" + req.toString());
					req = (RemoveSchoolPBreq)serviceRequestHandler.process(MessageConstants.REMOVE_PENDING_SCHOOL_BULK,req);
					return req;
				}catch(PortalException e){
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("Fetch Pending Bulk School Req Failed["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;			
				}
			}
		/**
         *  @author Nischal R 
         * @since October 15,2016
         * Description: This is to fetch school params  */
		@RequestMapping(value = "/fetchFrom/SchoolParams", method = RequestMethod.POST)
		public @ResponseBody FetchSchoolDataDTO fetchStandrds_Sections(@RequestBody FetchSchoolDataDTO req,HttpServletRequest request){
				try {
					logger.info(req.toString());
					req = (FetchSchoolDataDTO)headerFilterHandler.process(MessageConstants.FETCH_SCHOOL_PARAMS, req, request);
		          	logger.info("____" + req.toString());
					req = (FetchSchoolDataDTO)serviceRequestHandler.process(MessageConstants.FETCH_SCHOOL_PARAMS,req);
					return req;
				} catch (PortalException e) {
					e.printStackTrace();
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("School : Fetch Params Failed["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;	
				} 
		}
		/**
         *  @author Nischal R 
         * @since October 15,2016
         * Description: This is to fetch school params  */
		@RequestMapping(value = "/Update/SchoolParams", method = RequestMethod.POST)
		public @ResponseBody UpdateSchoolDataDTO updateSchoolParams(@RequestBody UpdateSchoolDataDTO req,HttpServletRequest request){
				try {
					logger.info(req.toString());
					req = (UpdateSchoolDataDTO)headerFilterHandler.process(MessageConstants.UPDATE_SCHOOL_PARAMS, req, request);
		          	logger.info("____" + req.toString());
		          	req= (UpdateSchoolDataDTO)serviceRequestHandler.process(MessageConstants.UPDATE_SCHOOL_PARAMS,req);
		          	return req;
				} catch (PortalException e) {
					e.printStackTrace();
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("School : Update Params Failed["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;	
				} 
		}

		 /**
	     * @author nischal R
	     * @since October 15,2016
	     * Description: to create the bulk payout records for school fee req*/  
	       
	    @RequestMapping(value = "/create/school_fees_list" ,method=RequestMethod.POST)
	    public @ResponseBody SchoolBulkRaiseDTO createSchoolFeeReq(@RequestBody SchoolBulkRaiseDTO req, HttpServletRequest request,HttpServletResponse response) {
			logger.info("requested data"+req.toString());
				try {
					req = (SchoolBulkRaiseDTO)headerFilterHandler.process(MessageConstants.SCHOOL_BULK_RAISE, req, request);
		          	logger.info("____" + req.toString());
					req = (SchoolBulkRaiseDTO)serviceRequestHandler.process(MessageConstants.SCHOOL_BULK_RAISE,req);
					return req;
				} catch (PortalException e) {
					e.printStackTrace();
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("School bulk add failed["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;
			} 
	    }
	    /**
	     * @author nischal R
	     * @since April 10,2016
	     * Description: fetch school fee data */  
	       
	    @RequestMapping(value = "/fetch/school_fee_data" ,method=RequestMethod.POST)
	    public @ResponseBody FetchSchoolFeeReqDTO fetchSchoolFeeReqData(@RequestBody FetchSchoolFeeReqDTO req, HttpServletRequest request,HttpServletResponse response) {
			logger.info("requested data"+req.toString());
				try {
					req = (FetchSchoolFeeReqDTO)headerFilterHandler.process(MessageConstants.SCHOOL_FEE_DATA, req, request);
		          	logger.info("____" + req.toString());
					req = (FetchSchoolFeeReqDTO)serviceRequestHandler.process(MessageConstants.SCHOOL_FEE_DATA,req);
					return req;
				} catch (PortalException e) {
					e.printStackTrace();
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("School bulk add failed["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;
			} 
	    }
	    /**
	     * @author nischal R
	     * @since April 12,2016
	     * Description: to update fee status from pg call through notifier*/  
	       
	    @RequestMapping(value = "/fee_status/update" ,method=RequestMethod.POST)
	    public @ResponseBody UpdateFeeReqDataDTO fetchSchoolFeeReqData(@RequestBody UpdateFeeReqDataDTO req, HttpServletRequest request,HttpServletResponse response) {
					logger.info("____" + req.toString());
					Date date = new Date();
				    long t = date.getTime();
					java.sql.Date sqldate = new java.sql.Date(t);
				    String update_id= req.getInstn_id()+"__"+req.getUser_id();
					Boolean status = uiService.updateFeeMasterTableOnPGResponse(req.getStatus(), req.getPay_ref(), sqldate, update_id,req.getMerchant_id(),req.getPay_mode());
					if(status){
						req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
						req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
					}
					return req;
	    } 
	    
	    /**
	     * @author Nischal R 
	     * @since October 15,2016
	     * Description: to download the bulk payout records school */  
	       
	    @RequestMapping(value = "/download/school_fees_list" ,method=RequestMethod.POST)
	    public void schoolBulkPayoutRQ(SchoolBulkRaiseDTO req, HttpServletRequest request,HttpServletResponse response) {
	    	String csvFileName = req.getSchool_Standard()+"_"+req.getSchool_Section()+".csv";
	    	response.setContentType("text/csv");
			String headerKey = "Content-Disposition";
		    String headerValue = String.format("attachment; filename=\"%s\"",
		                csvFileName);
		    response.setHeader(headerKey, headerValue);
		    logger.info("requested data"+req.toString());
			try {
				 CSVWriter writer = new CSVWriter(response.getWriter());	 
				 req = (SchoolBulkRaiseDTO)headerFilterHandler.process(MessageConstants.SCHOOL_BULK_RAISE, req, request);
		         logger.info("____" + req.toString());
		         
		         //convert json array into array list because this cant be posted in form post
		         org.json.JSONArray jsonarray = new org.json.JSONArray(req.getFee_list_json());
		         ArrayList<FeeTypesList> feeList = new ArrayList<FeeTypesList>();
		         for (int i = 0; i < jsonarray.length(); i++) {
		        	 FeeTypesList fee = new FeeTypesList();
		        	 org.json.JSONObject jsonobject = jsonarray.getJSONObject(i);
		        	 fee.setFee(jsonobject.getString("fee"));
		        	 fee.setFee_desc(jsonobject.getString("fee_desc"));
		        	 fee.setFee_amt(Double.parseDouble(jsonobject.getString("fee_amt")));
		        	 feeList.add(fee);
		         }		       
		         req.setFee_list(feeList);
		         
		         req = (SchoolBulkRaiseDTO)serviceRequestHandler.process(MessageConstants.SCHOOL_BULK_RAISE,req);
		         ArrayList<FeesComponentTable> outputList = req.getOutput_list(); 
		         if (outputList == null || outputList.isEmpty()) {
		        	 CommonUtil.writemessage(writer,"No entries for the selected class and standard");
		         }else{
						ColumnPositionMappingStrategy<FeesComponentTable> strat = new ColumnPositionMappingStrategy<FeesComponentTable>();
						strat.setType(FeesComponentTable.class);
						String[] columns = new String[] {"Ser_no","Admission_No", "Name", "Fees", "Fee_type", "Expiry_date","Year_of_admission"};
						strat.setColumnMapping(columns);
						BeanToCsv<FeesComponentTable> bean = new BeanToCsv<FeesComponentTable>();
						bean.write(strat, response.getWriter(), outputList);
		         }
		    }catch (PortalException e) {
				e.printStackTrace();
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("School bulk add failed["+req.getRespCode()+"]["+req.getRespMsg());
	          	try{
	          		CSVWriter writer = new CSVWriter(response.getWriter());
					CommonUtil.writemessage(writer,req.getRespMsg());
				} catch (IOException e1) {
					e1.printStackTrace();
				}
	        }catch(IOException e){
					e.printStackTrace();
			} catch (JSONException e) {
				e.printStackTrace();
			}  
	    }
		 /**
	     *  @author Nischal R 
	     * @since  October 15,2016
	     * Description: to raise the bulk request for school fees */  
	    
		@RequestMapping(value = "/school/BulkRaise", method = RequestMethod.POST)
	    public @ResponseBody SchoolBulkCollectPayDTO SchoolbulkCollectPay(@RequestBody SchoolBulkCollectPayDTO bulkCollect, HttpServletRequest request) throws Exception{
	        logger.info("Request School JobBulkCollectPay recieved__ Data " + bulkCollect.toString());
	        try{
	        	bulkCollect = (SchoolBulkCollectPayDTO)headerFilterHandler.process(MessageConstants.SCHOOL_BULK_CPAY, bulkCollect, request);
		        logger.info("____" + bulkCollect.toString());
		        org.json.JSONObject jObj = (org.json.JSONObject)serviceRequestHandler.process(MessageConstants.SCHOOL_BULK_CPAY, bulkCollect);
		        if((boolean) jObj.get("valid")) {
		            uiService.sendSchoolBulkCollectRequest(bulkCollect);
		        }
		        logger.info("request completed__" + bulkCollect.toString());
		        return bulkCollect;
	        }
	        catch(Exception e){
	        	bulkCollect.setResponseCode(PortalException.getCode(e.getMessage()));
	        	bulkCollect.setResponseMsg(PortalException.getDescription(e.getMessage()));
	        	logger.info("Request Merchant Details Failed ["+bulkCollect.getResponseCode()+"] ["+bulkCollect.getResponseMsg()+"]");
	        	return bulkCollect;
	        }
	    }
		
		 /**
	     * @author Nischal R 
	     * @since October 18,2016
	     * Description: to fecth school data based on a criteria*/  
	       
	    @RequestMapping(value = "/fetch/schoolData" ,method=RequestMethod.POST)
	    public @ResponseBody FetchStudentdataDTO GetStudentDataOnClass(@RequestBody FetchStudentdataDTO req, HttpServletRequest request,HttpServletResponse response) {
			  
		    logger.info("requested data"+req.toString());
				try {
					req = (FetchStudentdataDTO)headerFilterHandler.process(MessageConstants.FETCH_STUDENT_DATA, req, request);
			        logger.info("____" + req.toString());
					req = (FetchStudentdataDTO)serviceRequestHandler.process(MessageConstants.FETCH_STUDENT_DATA,req);
					return req;
			} catch (PortalException e) {
					e.printStackTrace();
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("Get Student Data On Class["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;
			}
	    }
	    /**
	     * @author Nischal R 
	     * @since October 18,2016
	     * Description: to fecth school data based on a criteria*/  
	       //TODO
	    @RequestMapping(value = "/update/studentStatus" ,method=RequestMethod.POST)
	    public @ResponseBody UpdateStudentStatusDTO removeStudent(@RequestBody UpdateStudentStatusDTO req,
	    		HttpServletRequest request,HttpServletResponse response) {
			  
		    logger.info("requested data"+req.toString());
				try {
					req = (UpdateStudentStatusDTO)headerFilterHandler.process(MessageConstants.UPDATE_STUDENT_STATUS, req, request);
			        logger.info("____" + req.toString());
					req = (UpdateStudentStatusDTO)serviceRequestHandler.process(MessageConstants.UPDATE_STUDENT_STATUS,req);
					return req;
			} catch (PortalException e) {
					e.printStackTrace();
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("Remove Student Data failure  ["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;
			}
	    }
		 /**
	     *  @author Nischal R
	     *  @since  October 18,2016
	     * Description: to fecth student records 
	     * */  
	       
	    @RequestMapping(value = "/update/studentData" ,method=RequestMethod.POST)
	    public @ResponseBody StudentDataUpdateDTO updateStduentData(@RequestBody StudentDataUpdateDTO req, HttpServletRequest request,HttpServletResponse response) {
			logger.info("requested data"+req.toString());
				try {
					req = (StudentDataUpdateDTO)headerFilterHandler.process(MessageConstants.STUDENT_DATA_UPDATE, req, request);
			        logger.info("____" + req.toString());
					req = (StudentDataUpdateDTO)serviceRequestHandler.process(MessageConstants.STUDENT_DATA_UPDATE,req);
					return req;
				}
				catch (PortalException e) {
					e.printStackTrace();
					req.setRespCode(PortalException.getCode(e.getMessage()));
		        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
		          	logger.info("Student Data update["+req.getRespCode()+"]["+req.getRespMsg());
		          	return req;
				}
	    }
	    /**
	     * @author Nischal R 
	     * @since 8,april 2017
	     * 
	     */
	    @RequestMapping(value = "/school/collect/payment", method = RequestMethod.POST)
	    public @ResponseBody ProcessPaymentVO schoolCollectPayment(@RequestBody ProcessPaymentVO collectData, HttpServletRequest request) throws Exception{
	        logger.info("request data__ " + collectData.toString());
	        ProcessPaymentVO paymentVo = new ProcessPaymentVO();
	        try{
	        	collectData = (ProcessPaymentVO)headerFilterHandler.process(MessageConstants.SCHOOL_COLLECT_PAYMENT, collectData, request);
	        	logger.info("____" + collectData.toString());
	            paymentVo=(ProcessPaymentVO)serviceRequestHandler.process(MessageConstants.SCHOOL_COLLECT_PAYMENT,collectData);
	            logger.info("request collect payment completed__");
	            return paymentVo;
	        }catch(PortalException e){
	            paymentVo.setResponseCode(PortalException.getCode(e.getMessage()));
	            paymentVo.setResponseMsg(PortalException.getDescription(e.getMessage()));
	            logger.error("Collect Payment Request Failed ["+paymentVo.getResponseCode()+"]["+paymentVo.getResponseMsg()+"]");
	            return paymentVo;
	        }
	    }
		 /**
         *  @author Nischal R 
         * @since April 10,2017
         * Description: Resend Fee Req  */
		@RequestMapping(value = "/resend/feeReq", method = RequestMethod.POST)
		 public  @ResponseBody ResendFeeReqDTO resendSms(@RequestBody ResendFeeReqDTO ioMessage, HttpServletRequest request){
	        /*Create the method in */
	            logger.info("resend fee Message"+ioMessage);
	            try {
	            	ioMessage = (ResendFeeReqDTO)headerFilterHandler.process(MessageConstants.RESEND_FEE_REQ, ioMessage, request);
	            	logger.info("____" + ioMessage.toString());
	            	ioMessage=(ResendFeeReqDTO)serviceRequestHandler.process(MessageConstants.RESEND_FEE_REQ,ioMessage);
	                logger.info("Payment:Inquiry Request Successful");
	                return ioMessage;
	            }    
	            catch(PortalException e){
	                ioMessage.setRespCode(PortalException.getCode(e.getMessage()));
	                ioMessage.setRespMsg(PortalException.getDescription(e.getMessage()));
	                logger.info("Payment:Inquiry Request Failed ["+ioMessage.getRespCode()+"]["+ioMessage.getRespMsg()+"]");
	                return ioMessage;
	            }
				
	        }

	    /**
	     * @author Nischal R 
	     * @since 5,may 2017
	     * 
	     */
	    @RequestMapping(value = "/fee/pending", method = RequestMethod.POST)
	    public @ResponseBody FetchPendingSchoolReqDTO pendSchoolFeeReq(@RequestBody FetchPendingSchoolReqDTO req, HttpServletRequest request) throws Exception{
	    	
	    	try {
				req = (FetchPendingSchoolReqDTO)headerFilterHandler.process(MessageConstants.SCHOOL_PENDING_FEE_FETCH, req, request);
		        logger.info("____" + req.toString());
				req = (FetchPendingSchoolReqDTO)serviceRequestHandler.process(MessageConstants.SCHOOL_PENDING_FEE_FETCH,req);
				return req;
			}
			catch (PortalException e) {
				e.printStackTrace();
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("Student Data update["+req.getRespCode()+"]["+req.getRespMsg());
	          	return req;
			}
	    }

	    /**
	     * @author Nischal R 
	     * @since 25,may 2017
	     */
	    @RequestMapping(value = "/reconcileFeeData/fetch", method = RequestMethod.POST)
	    public void fetchReconcilData(FetchFeeReconcileDataDTO req, HttpServletRequest request,HttpServletResponse response) throws Exception{
	    	String csvFileName = "successData.csv";
	    	response.setContentType("text/csv");
			String headerKey = "Content-Disposition";
		    String headerValue = String.format("attachment; filename=\"%s\"",
		                csvFileName);
		    response.setHeader(headerKey, headerValue);
		    logger.info("requested data"+req.toString());
			try {
				 CSVWriter writer = new CSVWriter(response.getWriter());	 
			
				req = (FetchFeeReconcileDataDTO)headerFilterHandler.process(MessageConstants.FETCH_FEE_RECONCILE_DATA, req, request);
		        logger.info("____" + req.toString());
				req = (FetchFeeReconcileDataDTO)serviceRequestHandler.process(MessageConstants.FETCH_FEE_RECONCILE_DATA,req);
		        ArrayList<FeeReqsReconcileDTO> outputList = req.getSuccList();
		         if (outputList == null || outputList.isEmpty()) {
		        	 CommonUtil.writemessage(writer,"No entries for the selected class and standard");
		         }else{
						ColumnPositionMappingStrategy<FeeReqsReconcileDTO> strat = new ColumnPositionMappingStrategy<FeeReqsReconcileDTO>();
						strat.setType(FeeReqsReconcileDTO.class);
						String[] columns = new String[] {"ADMISSION_NO","NAME","STANDARD","SECTION","GUARDIAN_NAME","GUARDIAN_PHONE_NO","GUARDIAN_EMAIL","FEE_TYPE","FEES","YEAR_OF_ADMISSION","PAYMENT_REFERENCE","INVOICE_ID","PAYMENT_DATE","PAYMENT_MODE"};
						strat.setColumnMapping(columns);
						BeanToCsv<FeeReqsReconcileDTO> bean = new BeanToCsv<FeeReqsReconcileDTO>();
						bean.write(strat, response.getWriter(), outputList);
		         }
		    }catch (PortalException e) {
				e.printStackTrace();
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("School bulk add failed["+req.getRespCode()+"]["+req.getRespMsg());
	          	try{
	          		CSVWriter writer = new CSVWriter(response.getWriter());
					CommonUtil.writemessage(writer,req.getRespMsg());
				} catch (IOException e1) {
					e1.printStackTrace();
				}
	        }catch(IOException e){
					e.printStackTrace();
			} 
	    }

	    /**
	     * @author Nischal R 
	     * @since 5,may 2017
	     * 
	     */
	    @RequestMapping(value = "/pendFee/modify", method = RequestMethod.POST)
	    public @ResponseBody ModifyPendFeeReqDTO modifyPendSchoolFeeReq(@RequestBody ModifyPendFeeReqDTO req, HttpServletRequest request) throws Exception{
	    	
	    	try {
				req = (ModifyPendFeeReqDTO)headerFilterHandler.process(MessageConstants.MODIFY_PENDING_FEE_REQ, req, request);
		        logger.info("____" + req.toString());
				req = (ModifyPendFeeReqDTO)serviceRequestHandler.process(MessageConstants.MODIFY_PENDING_FEE_REQ,req);
				return req;
			}
			catch (PortalException e) {
				e.printStackTrace();
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("Student Data update["+req.getRespCode()+"]["+req.getRespMsg());
	          	return req;
			}
	    }
	    
	    /**
	     * @author Nischal R 
	     * @since 5,may 2017
	     * 
	     */
	    @RequestMapping(value = "/pendFee/fetch", method = RequestMethod.POST)
	    public @ResponseBody FetchPendFeeReqAdmDTO fetchPendSchoolFeeReq(@RequestBody FetchPendFeeReqAdmDTO req, HttpServletRequest request) throws Exception{
	    	
	    	try {
				req = (FetchPendFeeReqAdmDTO)headerFilterHandler.process(MessageConstants.FETCH_PENDING_FEE_REQ, req, request);
		        logger.info("____" + req.toString());
				req = (FetchPendFeeReqAdmDTO)serviceRequestHandler.process(MessageConstants.FETCH_PENDING_FEE_REQ,req);
				return req;
			}
			catch (PortalException e) {
				e.printStackTrace();
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("Student Data update["+req.getRespCode()+"]["+req.getRespMsg());
	          	return req;
			}
	    }
	    /**
	     * @author Nischal R 
	     * @since 13,may 2017
	     * to apply late fee 
	     */
	    @RequestMapping(value = "/expiredFee/process", method = RequestMethod.POST)
	    public @ResponseBody LateFeeUpdateDTO LateFeeAddOrUpdate (@RequestBody LateFeeUpdateDTO req, HttpServletRequest request) throws Exception{
	    	try {
	    	  return uiService.checkForExpFee(req);	
			}catch(Exception e ){
				e.printStackTrace();
				return req;
			}
	    }
	    /**
	     * @author Nischal R 
	     * @since 26,september 2017
	     * check pending requests on BPI and check status  
	     */
	    @RequestMapping(value = "/bpistatus/update", method = RequestMethod.POST)
	    public @ResponseBody ChkStatusForBPIRecsDTO checkStatusForPendBPIRecs (@RequestBody ChkStatusForBPIRecsDTO req, HttpServletRequest request) throws Exception{
	    	try {
	    		return uiService.ftechBPIPendRecs(req);	
			}catch(Exception e ){
				e.printStackTrace();
				req.setResp_code("7999");
				req.setResp_msg("SYSTEM Error!!");
				return req;
			}
	    }
	    /**
	     * @author Nischal R 
	     * @since 26,september 2017
	     * mmodify or update BPI records  
	     */
	    @RequestMapping(value = "/bpi/process", method = RequestMethod.POST)
	    public @ResponseBody ProcessBPIRecDTO processBPI(@RequestBody ProcessBPIRecDTO req, HttpServletRequest request) throws Exception{
	    	try {
				req = (ProcessBPIRecDTO)headerFilterHandler.process(MessageConstants.PROCESS_BPI_REC, req, request);
		        logger.info("____" + req.toString());
				req = (ProcessBPIRecDTO)serviceRequestHandler.process(MessageConstants.PROCESS_BPI_REC,req);
				return req;
			}
			catch (PortalException e) {
				e.printStackTrace();
				req.setResp_code(PortalException.getCode(e.getMessage()));
	        	req.setResp_msg(PortalException.getDescription(e.getMessage()));
	          	logger.info("Student Data update["+req.getResp_code()+"]["+req.getResp_msg());
	          	return req;
			}catch(Exception e){
				e.printStackTrace();
				req.setResp_code("7999");
				req.setResp_msg("SYSTEM Error!!");
				return req;
			}
	    }
	    /**
	     * @author Nischal R 
	     * @since 27,June 2017
	     * Description: Virtual account simulation process 
	     */
	    @RequestMapping(value = "/vas/process", method = RequestMethod.POST)
	    public @ResponseBody VirtualAccountSimulationDTO processVasp (@RequestBody VirtualAccountSimulationDTO req, HttpServletRequest request) throws Exception{
	    	logger.info("request Msg "+req);
	    	String xmlMsgReq = "<IECRequest><Transaction>";
	    	xmlMsgReq+="<Client_AccountNo>"+req.getClient_AccountNo()+"</Client_AccountNo>";
	    	xmlMsgReq+="<Credit_Time>"+req.getCredit_Time()+"</Credit_Time>";
	    	xmlMsgReq+="<Remitter_Bank/><Inward_Ref_Num/>";
	    	xmlMsgReq+="<Remitter_UTR>"+req.getRemitter_UTR()+"</Remitter_UTR>";
	    	xmlMsgReq+="<CHALLAN_CODE>"+req.getChallan_CODE()+"</CHALLAN_CODE>";
	    	xmlMsgReq+="<Amount>"+req.getAmount()+"</Amount>";
	    	xmlMsgReq+="<Client_Name/>";
	    	xmlMsgReq+="<Remitter_Name>"+req.getRemitter_Name()+"</Remitter_Name>";
	    	xmlMsgReq+="<Remitter_Branch/><reserve2/><Reserve1/>";
	    	xmlMsgReq+="<Credit_AccountNo>"+req.getCredit_AccountNo()+"</Credit_AccountNo>";
	    	xmlMsgReq+="<reserve3/><reserve4/><Remitter_IFSC/>";
	    	xmlMsgReq+="<Remitter_AccountNo>"+req.getRemitter_AccountNo()+"</Remitter_AccountNo>";
	    	xmlMsgReq+="<Request_ID>"+req.getRequest_ID()+"</Request_ID>";
	    	xmlMsgReq+="<CHALLAN_NO>"+req.getChallan_CODE()+"</CHALLAN_NO>";
	    	xmlMsgReq+="<Pay_Method>"+req.getPay_Method()+"</Pay_Method>";
	    	xmlMsgReq+="<IEC_Status>"+req.getIec_Status()+"</IEC_Status>";
	    	xmlMsgReq+="</Transaction></IECRequest>";
	    	logger.info("XML Request "+xmlMsgReq);
	    	String finalStr = "<InputRequest><EncTran>";
	    	String genString = "4d89g13j4j91j27c582ji693";
	    	String constants = "IBLROCKS";
	    	String encMsg	 = "";
	    	byte[] plainMessage =  xmlMsgReq.getBytes();
			byte[] tdesKeyData = genString.getBytes();
			byte[] tempIv = constants.getBytes();
			try{
				Cipher c3des = Cipher.getInstance("DESede/CBC/PKCS5Padding");
				SecretKeySpec    myKey = new SecretKeySpec(tdesKeyData, "DESede");
				IvParameterSpec ivspec = new IvParameterSpec(tempIv);
				c3des.init(Cipher.ENCRYPT_MODE, myKey, ivspec);
				byte[] cipherText = c3des.doFinal(plainMessage);
				encMsg = Base64.encodeBase64String(cipherText);
				logger.info("enc Msg "+encMsg);
				finalStr += encMsg+"</EncTran><MsgHash>";
				String strSecretKey  = "IBL_$123";
				Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
				SecretKeySpec secret_key = new SecretKeySpec(strSecretKey.getBytes(), "HmacSHA256");
				sha256_HMAC.init(secret_key);
				String hash = Base64.encodeBase64String(sha256_HMAC.doFinal(xmlMsgReq.getBytes()));
				logger.info("hash Msg "+hash);
				finalStr += hash+"</MsgHash></InputRequest>";
				logger.info("req XML "+finalStr);
				String responseFromInt  = intimationController.intimate(finalStr, "IBL");
				logger.info("resp XML "+responseFromInt);
				Pattern EncResp = Pattern.compile("<EncResp>(\\S+)</EncResp>");
		        Matcher ERm = EncResp.matcher(responseFromInt);
		        if (ERm.find()){
		        		logger.info("found parttern to decompile");
		                String fin_out = ERm.group(1);
		                byte[] encData = Base64.decodeBase64(fin_out.getBytes());
		        		Cipher decipher = Cipher.getInstance("DESede/CBC/PKCS5Padding");
		        		decipher.init(Cipher.DECRYPT_MODE, myKey, ivspec);
		        		byte[] plainText = decipher.doFinal(encData);
		        		String decryptedResp = new String(plainText);
		        		logger.info("decrypted text "+decryptedResp);
		        		req.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		        		req.setResp_msg(decryptedResp);
		        }else{
		        		logger.info("failed to find parttern to decompile");
		            	 req.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			        	 req.setResp_msg("failed to find enc msg from the following "+responseFromInt);
		        }
			}
			catch(Throwable e){
				e.printStackTrace();
				req.setResp_code("7999");
        		req.setResp_msg("SYSTEM ERROR!!!!!");
			}
	    	return req;
	    }
	    @RequestMapping(value = "/e-tender/check/status", method = RequestMethod.GET)
		  public ModelAndView getcheckStatusPage(HttpServletRequest request) throws Exception{
			ModelAndView responseView = new ModelAndView(Constants.CHECK_STATUS_PAGE);
			return responseView;
		}
	    /*
	    @RequestMapping(value = "/e-tender/{merch_id}/{tender_id}", method = RequestMethod.GET)
		  public ModelAndView getBidderTenderPage(@PathVariable("merch_id") final String merchant_id,@PathVariable("tender_id") final String tender_id,HttpServletRequest request) throws Exception{
	    	logger.info("Merchant ID" + merchant_id);
	    	logger.info("Tender ID" + tender_id);
	    	JSONArray tender_array = null;
	    	if(uiService.isMerchantExist(merchant_id)){
		    	List<MerchantTender> tender_list =  uiService.fetchTender(merchant_id);
				ModelAndView responseView = new ModelAndView(Constants.BIDDER_TENDER_PAGE);
				if(tender_list != null && tender_list.size() > 0){
					Iterator<MerchantTender> tenders_itr 	= tender_list.iterator();
					tender_array			= new JSONArray();
					while(tenders_itr.hasNext()){
						MerchantTender tender = tenders_itr.next();
						JSONObject vaObj = new JSONObject();
						vaObj.put(Constants.TENDER_ID, tender.getTender_id().toString());
						vaObj.put(Constants.NAME, tender.getName().toString());
						vaObj.put(Constants.START_DATE, tender.getStart_date().toString());
						vaObj.put(Constants.END_DATE, tender.getEnd_date().toString());
						vaObj.put(Constants.DESCRIPTION, tender.getDescription().toString());
						vaObj.put(Constants.MERCHANT_ID, tender.getMerchant_id().toString());
						if(tender.getFees() != null){
							JSONParser parser = new JSONParser();
							vaObj.put(Constants.FEES, (JSONArray)parser.parse(tender.getFees()));
						}
						tender_array.add(vaObj);
					}
				}
				responseView.addObject(Constants.TENDER_LIST,tender_array);
				return responseView;
	    	}else{
	    		//return error jsp page
	    		return null;
	    	}
		}
		*/
	    /**
	     * @author Nischal R 
	     * @since 27,June 2017
	     * Description: Virtual account simulation JSP 
	     */
		@RequestMapping(value = "/vasp/{merch_id}", method = RequestMethod.GET)
		  public ModelAndView getSimulatePage(@PathVariable("merch_id") final String merchant_id,HttpServletRequest request) throws Exception{
				ModelAndView responseView=new ModelAndView(Constants.VIRTIUAL_ACCOUNT_SIMULATE_PAGE);
				List<Intimation_Event_Mapper> iemp =  uiService.fetchIEMPRec(merchant_id,"IBL");
				if(iemp == null || iemp.size()<1){
					responseView.addObject(Constants.IEMP_STATUS_FOUND,"N");					
				}else{
					Iterator<Intimation_Event_Mapper> itr = iemp.iterator();
					JSONArray vaList					  = new JSONArray();
					while(itr.hasNext()){
						Intimation_Event_Mapper iem = itr.next();
						JSONObject vaObj = new JSONObject();
						vaObj.put(Constants.VIRTUAL_STR, iem.getVirtual_str());
						vaObj.put(Constants.VIRTUAL_ID, iem.getVirtual_id());
						vaObj.put(Constants.BANK_ACCOUNT_NUM, iem.getBank_acct_number());
						vaList.add(vaObj);
					}
 					responseView.addObject(Constants.INSTN_ID,merchant_id);
					responseView.addObject(Constants.CREDIT_TIME,new SimpleDateFormat(com.fonepaisa.portal.common.Constants.VA_DATE_FORMAT).format(new Date()));
					responseView.addObject(Constants.REMITTER_UTR,"CORPR92015061921120002");
					responseView.addObject(Constants.REMITTER_NAME,"fonePaisa");
					responseView.addObject(Constants.REQUEST_ID,System.currentTimeMillis());
					responseView.addObject(Constants.CHALLAN_NO,"09632493309");
					responseView.addObject(Constants.REMITTER_ACCOUNTNO,"211201601000471");
					responseView.addObject(Constants.PAY_METHOD,"IMPS");
					responseView.addObject(Constants.IEC_STATUS,"N");
					responseView.addObject(Constants.IEMP_STATUS_FOUND,"Y");
					responseView.addObject(Constants.VIRTUAL_LIST,vaList.toJSONString());
/*					responseView.addObject(Constants.CLIENT_ACCOUNT_NO,iemp.getBank_acct_number());
					responseView.addObject(Constants.CHALLAN_CODE,iemp.getVirtual_str());
					responseView.addObject(Constants.CREDIT_ACCOUNT_NO,"Z"+iemp.getVirtual_str());
*/				}
				return responseView;
		}
		
	    /**
	     * @author Nischal R 
	     * @since 9,May 2017
	     * 
	     */
	    @RequestMapping(value = "/payment/capture", method = RequestMethod.POST)
	    public @ResponseBody ProcessPaymentVO settlePayamentOutside(@RequestBody ProcessPaymentVO collectData, HttpServletRequest request) throws Exception{
	        logger.info("request data__ " + collectData.toString());
	        ProcessPaymentVO paymentVo = new ProcessPaymentVO();
	        try{
	        	collectData = (ProcessPaymentVO)headerFilterHandler.process(MessageConstants.MERCHANT_COLLECT_PAYMENT, collectData, request);
	        	logger.info("____" + collectData.toString());
	            paymentVo=(ProcessPaymentVO)serviceRequestHandler.process(MessageConstants.CAPTURE_PAYMENT_OUTSIDE_SYSTEM,collectData);
	            logger.info("request collect payment completed__");
	            return paymentVo;
	        }catch(PortalException e){
	            paymentVo.setResponseCode(PortalException.getCode(e.getMessage()));
	            paymentVo.setResponseMsg(PortalException.getDescription(e.getMessage()));
	            logger.error("Collect Payment Request Failed ["+paymentVo.getResponseCode()+"]["+paymentVo.getResponseMsg()+"]");
	            return paymentVo;
	        }
	    }
	    /**
	     * @author Nischal R 
	     * @since 9,May 2017
	     * 
	     */
	    @RequestMapping(value = "/strqrobj/get", method = RequestMethod.POST)
	    public @ResponseBody StrQrObjFetchDTO settlePayamentOutside(@RequestBody StrQrObjFetchDTO req, HttpServletRequest request) throws Exception{
	        logger.info("request data__ " + req.toString());
	        try{
	        	req = (StrQrObjFetchDTO)headerFilterHandler.process(MessageConstants.FETCH_STR_QR_OBJ, req, request);
	        	logger.info("____" + req.toString());
	        	req=(StrQrObjFetchDTO)serviceRequestHandler.process(MessageConstants.FETCH_STR_QR_OBJ,req);
	            return req;
	        }catch(PortalException e){
	        	req.setResp_code(PortalException.getCode(e.getMessage()));
	        	req.setResp_msg(PortalException.getDescription(e.getMessage()));
	            logger.error("fetch qr data failed ["+req.getResp_code()+"]["+req.getResp_msg()+"]");
	            return req;
	        }
	    }
	    /**
	     * Author Sumit Chak
	     * @since 28 Aug, 2017
	     * @param req
	     * @param request
	     * @return
	     * @throws Exception
	     */
	    @RequestMapping(value = "/list/merchant/gst/invoice/", method = RequestMethod.POST)
	    public @ResponseBody MerGSTInvDTO merListGSTInv(@RequestBody MerGSTInvDTO req, HttpServletRequest request) throws Exception{
	        logger.info("request data__ " + req.toString());
            try{
                req = (MerGSTInvDTO)headerFilterHandler.process(MessageConstants.MERCHANT_GST_INV_DWNLD, req, request);
                logger.info("____" + req.toString());
                req = (MerGSTInvDTO)serviceRequestHandler.process(MessageConstants.MERCHANT_GST_INV_DWNLD,req);
                req.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
                req.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
                return req;
            }catch(PortalException e){
                req.setResp_code(PortalException.getCode(e.getMessage()));
                req.setResp_msg(PortalException.getDescription(e.getMessage()));
                logger.error("merchant gst invoice download failed ["+req.getResp_code()+"]["+req.getResp_msg()+"]");
                return req;
            }
	    }
	    @RequestMapping(value = "/download/merchant/gst/invoice", method = RequestMethod.POST)
	    public void merDwnldGSTInv(MerGSTInvDTO req, HttpServletRequest request,HttpServletResponse response){
	        logger.info("request data__"+req.toString());
	        try {
                response.setContentType("application/pdf");
                req = (MerGSTInvDTO)headerFilterHandler.process(MessageConstants.MERCHANT_GST_INV_DWNLD, req, request);
                logger.info("____" + req.toString());
                req = (MerGSTInvDTO)serviceRequestHandler.process(MessageConstants.MERCHANT_GST_INV_DWNLD,req);
                PropertyUtil prop        = new PropertyUtil();
                String invDirLoc        = prop.getPortalProperty(Constants.GST_INVOICE_LOCATION)+"/";
                Path file = Paths.get(invDirLoc, req.getFilePath());
                if (Files.exists(file)) 
                {
                    response.setContentType("application/pdf");
                    response.addHeader("Content-Disposition", "attachment; filename="+req.getFilePath());
                    try
                    {
                        Files.copy(file, response.getOutputStream());
                        response.getOutputStream().flush();
                    } 
                    catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
            }catch(PortalException e){
                e.printStackTrace();
            }
	    }
	    /**
	     * @author Nischal R 
	     * @since 5,July 2017
	     * 
	     */
	    @RequestMapping(value = "/custReport/send", method = RequestMethod.POST)
	    public @ResponseBody CustomerReportDTO sendCustReport(@RequestBody CustomerReportDTO custRep){
		  uiService.fetchConsList(custRep);
		  return custRep;
	    }
	    /**
	     * author Sumit Chak
	     * @since 25, Aug 2017
	     * @param gstInvRep
	     * @return
	     */
	    @RequestMapping(value = "/generate/gst/invoice", method = RequestMethod.POST)
	     public @ResponseBody GSTInvReportDTO generateGSTInvReport(@RequestBody GSTInvReportDTO gstInvRep){
	         uiService.fetchGSTInvReport(gstInvRep);
	         return gstInvRep;
	     }
	    /**
	     * @author Nischal R 
	     * @since 5,July 2017
	     * 
	     */
	    @RequestMapping(value = "/customer/txnRep/{hash_code}", method = RequestMethod.GET)
	    public ModelAndView webRedirectionforCustReport(@PathVariable("hash_code") final String hashcode){
	    	ModelAndView responseView	 = new ModelAndView(Constants.CONSUMER_REPORT_DOWNLOAD_PAGE);
	    	try {
	    		  String jsonStr			 = uiService.fetchConsRepData(hashcode);
				  if(jsonStr!=null){
					  JSONParser jsonParser  = new JSONParser();
					  JSONObject json = (JSONObject) jsonParser.parse(jsonStr);
					  responseView.addObject(Constants.FROM_DATE_R   , json.get(Constants.FROM_DATE_R));
					  responseView.addObject(Constants.END_DATE      , json.get(Constants.END_DATE));
					  responseView.addObject(Constants.TOTAL_AMOUNT  , json.get(Constants.TOTAL_AMOUNT));
					  responseView.addObject(Constants.TOTAL_RECORDS , json.get(Constants.TOTAL_RECORDS));
					  responseView.addObject(Constants.HASH_CODE 	, json.get(Constants.HASH_CODE));
					  responseView.addObject(Constants.REPORT_FOUND 	, "Y");
				  }else{
					  responseView.addObject(Constants.REPORT_FOUND 	, "N");	  
				  }
			} catch (ParseException e) {
				e.printStackTrace();
				responseView.addObject(Constants.REPORT_FOUND 	, "N");
			}
	    	return responseView;
	    }
	    /**
	     * @author Nischal R 
	     * @since 18,July 2017
	     * 
	     */
	    @RequestMapping(value = "/customer/txnRepDw/{hash_code}", method = RequestMethod.GET)
	    public void customerRepDownload(@PathVariable("hash_code") final String hashcode,HttpServletResponse response) {
	        try {
		    	response.setContentType("application/pdf");
	        	PropertyUtil prop        = new PropertyUtil();
				String consRepLoc 		 = prop.getPortalProperty(Constants.CONSUMER_REPORT_LOCATION);
		        Path file = Paths.get(consRepLoc, hashcode+".pdf");
		        if (Files.exists(file)) 
		        {
		            response.setContentType("application/pdf");
		            response.addHeader("Content-Disposition", "attachment; filename="+hashcode+".pdf");
		            try
		            {
		                Files.copy(file, response.getOutputStream());
		                response.getOutputStream().flush();
		            } 
		            catch (IOException ex) {
		                ex.printStackTrace();
		            }
		        }
			}catch(PortalException e){
				e.printStackTrace();
			}
	    }
	   /**
         *  @author Nischal R 
         * @since April 10,2017
         * Description: This to upload the data and update tables */
	    @RequestMapping(value = "/update/bulkupload", method = RequestMethod.POST)
	    public @ResponseBody BulkUploadDTO BulkFeeUpdate(HttpServletRequest request, BulkUploadDTO bulk) throws ParseException,
	    PortalException, IOException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
	        logger.info("Request Bulk Upload Recieved__ Data "+bulk.toString());
	        try {
	        	
	        	bulk = (BulkUploadDTO)headerFilterHandler.process(MessageConstants.MERCHANT_BULK_UPLOAD, bulk, request);
	        	logger.info("____" + bulk.toString());
	            org.json.JSONObject jObj=(org.json.JSONObject)serviceRequestHandler.process(MessageConstants.MERCHANT_BULK_UPLOAD, bulk);
				if((boolean) jObj.get("valid")) {
					uiService.transferCSVFile(request, bulk);
	                uiService.archiveExcel(bulk);
	                uiService.updateBulkUpload(bulk);
	                bulk.setResp_code("0000");
	                bulk.setResp_msg("Requst bulk upload successful");
	                logger.info(bulk.toString());
	            }
	            
	            } catch (JSONException e) {
	            	bulk.setResp_code(PortalException.getCode(e.getMessage()));
	            	bulk.setResp_msg(PortalException.getDescription(e.getMessage()));
	            e.printStackTrace();
	        }
	        catch(PortalException e){
	        	bulk.setResp_code(PortalException.getCode(e.getMessage()));
	        	bulk.setResp_msg(PortalException.getDescription(e.getMessage()));
	        	logger.info("Request Bulk Upload Failed ["+bulk.getResp_code()+"] ["+bulk.getResp_msg()+"]");
	        }catch(Exception e){
	        	e.printStackTrace();
	        	bulk.setResp_code("7999");
	        	bulk.setResp_msg("SYSTEM Error!!!");
	        }
	        return bulk;
	  }
	    /**
         * @author Nischal R.
         * @since May 12, 2017
         * Description: To update KYC status of beneficiaries */
		@RequestMapping(value = "/benefs/kycStatusUpdate", method = RequestMethod.POST)
		 public @ResponseBody KYCStatusUpdateofBenefDTO kycStatusUpdate(@RequestBody KYCStatusUpdateofBenefDTO ioMessage, HttpServletRequest request){
	        /*Create the method in */
	            logger.info("KYCStatusUpdateofBenefDTO " + ioMessage);
	            try {
	            	ioMessage = (KYCStatusUpdateofBenefDTO)headerFilterHandler.process(MessageConstants.UPDATE_BENEF_KYC_STATUS, ioMessage, request);
	            	logger.info("____" + ioMessage.toString());
	            	ioMessage = (KYCStatusUpdateofBenefDTO)serviceRequestHandler.process(MessageConstants.UPDATE_BENEF_KYC_STATUS, ioMessage);
	                logger.info("KYCStatusUpdateofBenefDTO Request Successful");
	                return ioMessage;
	            }
	            catch(PortalException e){
	                ioMessage.setRespCode(PortalException.getCode(e.getMessage()));
	                ioMessage.setRespMsg(PortalException.getDescription(e.getMessage()));
	                logger.info("KYCStatusUpdateofBenefDTO Request Failed ["+ioMessage.getRespCode()+"]["+ioMessage.getRespMsg()+"]");
	                return ioMessage;
	            }
	        }
		
		/**
         * @author Satinjal Y.
         * @since April 25, 2017
         * Description: To manage merchant beneficiaries */
		@RequestMapping(value = "/fetch/benefs", method = RequestMethod.POST)
		 public @ResponseBody ManageBenefsDTO fetchBenefDetails(@RequestBody ManageBenefsDTO ioMessage, HttpServletRequest request){
	        /*Create the method in */
	            logger.info("fetch Beneficiaries" + ioMessage);
	            try {
	            	ioMessage = (ManageBenefsDTO)headerFilterHandler.process(MessageConstants.FETCH_BENEFS, ioMessage, request);
	            	logger.info("____" + ioMessage.toString());
	            	ioMessage = (ManageBenefsDTO)serviceRequestHandler.process(MessageConstants.FETCH_BENEFS, ioMessage);
	                logger.info("fetch Beneficiaries Request Successful");
	                return ioMessage;
	            }
	            catch(PortalException e){
	                ioMessage.setRespCode(PortalException.getCode(e.getMessage()));
	                ioMessage.setRespMsg(PortalException.getDescription(e.getMessage()));
	                logger.info("fetch Beneficiaries Request Failed ["+ioMessage.getRespCode()+"]["+ioMessage.getRespMsg()+"]");
	                return ioMessage;
	            }
	        }
	    /**
         *  @author Satinjal Y. 
         * @since April 19,2017
         * Description: Send sms and email to onboarded merchant  */
		@RequestMapping(value = "/notify/new_merchant", method = RequestMethod.POST)
		 public  @ResponseBody NotifyNewMerchantDTO notifyToNewMerchant(@RequestBody NotifyNewMerchantDTO ioMessage, HttpServletRequest request){
	        /*Create the method in */
	            logger.info("Notify newly onboarded merchant" + ioMessage);
	            try {
	            	ioMessage = (NotifyNewMerchantDTO)headerFilterHandler.process(MessageConstants.NOTIFY_NEW_MERCH, ioMessage, request);
	            	logger.info("____" + ioMessage.toString());
	            	ioMessage=(NotifyNewMerchantDTO)serviceRequestHandler.process(MessageConstants.NOTIFY_NEW_MERCH, ioMessage);
	                logger.info("Notify newly onboarded merchant Request Successful");
	                return ioMessage;
	            }    
	            catch(PortalException e){
	                ioMessage.setRespCode(PortalException.getCode(e.getMessage()));
	                ioMessage.setRespMsg(PortalException.getDescription(e.getMessage()));
	                logger.info("Notify newly onboarded merchant Request Failed ["+ioMessage.getRespCode()+"]["+ioMessage.getRespMsg()+"]");
	                return ioMessage;
	            }
				
	        }
		/*
	     * Author : Nischal
	     * DATE:August  14,2017
	     * Description: to fetch failed bulk requests  
	     * */  
	       
	    @RequestMapping(value = "/pendmerchpayoutrec/fetch" ,method=RequestMethod.POST)
	    public @ResponseBody FetchMerchPayoutRecordsDTO fetchMerchPayoutRecords(@RequestBody FetchMerchPayoutRecordsDTO req, HttpServletRequest request) {
	        logger.info("requested data"+req.toString());
			try {
				req = (FetchMerchPayoutRecordsDTO)headerFilterHandler.process(MessageConstants.FETCH_MERCH_PAYOUT_RECS, req, request);
	        	logger.info("____" + req.toString());
	        	req=(FetchMerchPayoutRecordsDTO)serviceRequestHandler.process(MessageConstants.FETCH_MERCH_PAYOUT_RECS,req);
	        	return req;
			}catch (PortalException e ) {
				req.setRespCode(PortalException.getCode(e.getMessage()));
				req.setRespMsg(PortalException.getDescription(e.getMessage()));
	        	logger.info("Fetch users Failed["+req.getRespCode()+"]["+req.getRespMsg());
	        	return req;
			}
		}
	    /*
	     * Author : Nischal
	     * DATE:August  14,2017
	     * Description: to fetch pending payout records  
	     * */  
	       
	    @RequestMapping(value = "/accpayoutdata/fetch" ,method=RequestMethod.POST)
	    public @ResponseBody FetchBankPayoutDtlsDTO fetchBankPayoutDtls(@RequestBody FetchBankPayoutDtlsDTO req, HttpServletRequest request) {
	        logger.info("requested data"+req.toString());
			try {
				req = (FetchBankPayoutDtlsDTO)headerFilterHandler.process(MessageConstants.FETCH_BANK_PAYOUT_DTLS, req, request);
	        	logger.info("____" + req.toString());
	        	req=(FetchBankPayoutDtlsDTO)serviceRequestHandler.process(MessageConstants.FETCH_BANK_PAYOUT_DTLS,req);
	        	return req;
			}catch (PortalException e ) {
				req.setRespCode(PortalException.getCode(e.getMessage()));
				req.setRespMsg(PortalException.getDescription(e.getMessage()));
	        	logger.info("Fetch users Failed["+req.getRespCode()+"]["+req.getRespMsg());
	        	return req;
			}
		}
	    /**
	     * @author Nischal R
	     * @since 3 october 2017
	     * Description : to get the balance of particualr bank account from genepg
	     * 
	     */
	    @RequestMapping(value = "/get/bank/balance", method = RequestMethod.POST)
	    public @ResponseBody GetBankBalanceDTO getBankBalance(@RequestBody GetBankBalanceDTO req, HttpServletRequest request) throws Exception{
	        logger.info("Request recieved data= " + req.toString());
	        try{
	        	req = (GetBankBalanceDTO)headerFilterHandler.process(MessageConstants.GET_BANK_BALANCE, req, request);
	        	logger.info("____" + req.toString());
	        	req = (GetBankBalanceDTO)serviceRequestHandler.process(MessageConstants.GET_BANK_BALANCE, req);
		        logger.info("generate hostfile request successful");
		        return req;
	        }catch(Exception e){
	        	req.setResp_code(PortalException.getCode(e.getMessage()));
	        	req.setResp_msg(PortalException.getDescription(e.getMessage()));
	        	logger.info("generate hostfile Failed["+req.getResp_code()+"]["+req.getResp_msg());
	        	return req;
	        }
	    }
	    /**
	     * @author Satinjal Y.
	     */
	    @RequestMapping(value = "/generate/hostfile", method = RequestMethod.POST)
	    public @ResponseBody GenerateHostfileDTO generateHostFIle(@RequestBody GenerateHostfileDTO host, HttpServletRequest request) throws Exception{
	        logger.info("Request recieved data= " + host.toString());
	        try{
	        	host = (GenerateHostfileDTO)headerFilterHandler.process(MessageConstants.GENERATE_HOSTFILE, host, request);
	        	logger.info("____" + host.toString());
	        	GenerateHostfileDTO hostDTO = (GenerateHostfileDTO)serviceRequestHandler.process(MessageConstants.GENERATE_HOSTFILE, host);
		        logger.info("generate hostfile request successful");
		        return hostDTO;
	        }
	        catch(Exception e){
	        	host.setResponse_code(PortalException.getCode(e.getMessage()));
	        	host.setResponse_display_message(PortalException.getDescription(e.getMessage()));
	        	logger.info("generate hostfile Failed["+host.getResponse_code()+"]["+host.getResponse_display_message());
	        	return host;
	        }
	    }
	    
	    
	@Bean(name = "multipartResolver")
	public CommonsMultipartResolver getResolver() throws IOException {
		CommonsMultipartResolver resolver = new CommonsMultipartResolver();
		resolver.setMaxUploadSizePerFile(5242880);
		return resolver;
	}
	
	@RequestMapping(value = "/verifyEmail/{email_otp}", method = RequestMethod.GET)
	public ModelAndView verifyEmail(@PathVariable("email_otp") final String emailOtp){

        logger.debug("VerifyEmail: Email hash for verify email:");
        VerifyEmailVO verifyEmailVo = new VerifyEmailVO();
	    ModelAndView responseView = null;
	    /* set values in verify email object */
	    verifyEmailVo.setEmail_hash(emailOtp);
	    JSONObject date_time = CommonUtil.getDateTime();
	    String date = CommonUtil.getStringValueFromJson(date_time, com.fonepaisa.portal.common.Constants.DATE);
	    String time = CommonUtil.getStringValueFromJson(date_time, com.fonepaisa.portal.common.Constants.TIME);
	    String stan = uautDao.getStan();
	    verifyEmailVo.setRRN(CommonUtil.getRRN(date, time, stan));
	    VerifyEmailVO responseMsg = new VerifyEmailVO();
	    try {
            responseMsg=(VerifyEmailVO)serviceRequestHandler.process(MessageConstants.VERIFY_CONSUMER_EMAIL,verifyEmailVo);
            String responseCode = responseMsg.getResponse_code();
            logger.debug("Verify Email response code:"+responseCode);
            if(responseCode.equals("0000")){
                responseView = new ModelAndView(Constants.EMAIL_VERIFICATION);
                responseMsg.setResponse_display_message("Your email account has now been verified.");
            }else if(responseCode.equals("1402")){
                responseView = new ModelAndView(Constants.EMAIL_VERIFICATION);
                responseMsg.setResponse_display_message("The link has already expired.Don't worry we have sent you a new link for verification");
            }else if(responseCode.equals("1409")){
                responseView = new ModelAndView(Constants.EMAIL_VERIFICATION);
                responseMsg.setResponse_display_message("Sorry you clicked on the wrong link.Please try again");
            }else{
                responseView = new ModelAndView(Constants.EMAIL_VERIFICATION);
                responseMsg.setResponse_display_message("Some error occured please try again");
            }
	    }
        catch(PortalException e){
        	logger.error("VerifyEmail exception: "+e);
            responseView = new ModelAndView(Constants.EMAIL_VERIFICATION);
            responseMsg.setResponse_display_message("Some error occured.Please try again");
        }
        responseView.addObject(Constants.EMAIL_DISPLAY,responseMsg.getResponse_display_message());
	    return responseView;
	}
	///TODO
	//invoice functions ..just for demo
	 /*
     * Author : Nischal
     * DATE:October 18,2016
     * Description: to Match Invoices */  
       
    @RequestMapping(value = "/match/invoices" ,method=RequestMethod.POST)
    public @ResponseBody Invoice_matching match_invocies(@RequestBody Invoice_matching req, HttpServletRequest request) {
    	logger.info("msg recieved"+req.toString());
    	Date date = new Date();
        SimpleDateFormat sdf_time = new SimpleDateFormat("HHmmss");
        SimpleDateFormat sdf_date = new SimpleDateFormat("MMdd");
	    try{
	    	PropertyUtil propertyUtil = new PropertyUtil();
			String user_data = propertyUtil.getPortalProperty(Constants.USER_DATA);
			String[] user_data_arr = user_data.split(Pattern.quote(","));
			
	    	CancelPaymentsDTO cancelDTO = new CancelPaymentsDTO();
	    	cancelDTO.setDeviceType("7");
	    	cancelDTO.setUserId(user_data_arr[0]);
			cancelDTO.setToken(user_data_arr[1]);
			cancelDTO.setInstnId(req.getInstn_id());
			
			
			ProcessPaymentVO collectData = new ProcessPaymentVO();
			collectData.setMsgType("O");
			collectData.setTime(sdf_time.format(date));
			collectData.setDate(sdf_date.format(date));
			collectData.setStan(uautDao.getStan());
	        collectData.setOrigDeviceType("7");
	        collectData.setUserId(user_data_arr[0]);
	        collectData.setToken(user_data_arr[1]);
	        collectData.setInstnId(req.getInstn_id());
	        collectData.setAcquiringDevice("7");
	        collectData.setStore_id("S1");
	        JSONObject store_dtl = new JSONObject();
	        store_dtl.put("store_name",req.getInstn_id());
	        store_dtl.put("store_id","S1");
	        collectData.setAddnlInfo(store_dtl.toJSONString());
	        
	        ArrayList<Invoice_match_list> inv_match_list = req.getInvoices_to_be_matched();
			for(int i=0;i<inv_match_list.size();i++){
				Invoice_match_list inv_list = inv_match_list.get(i);
				InquirePayList payerList = new InquirePayList();
				payerList.setInvoice_amt(inv_list.getAmount());
				payerList.setPayment_reference(inv_list.getPay_ref());
				ArrayList<InquirePayList> inv_list_array = new ArrayList<InquirePayList>();
				inv_list_array.add(payerList);
				cancelDTO.setPayerList(inv_list_array);
		    	try{
		    		cancelDTO=(CancelPaymentsDTO)uiService.sendCancelPayments(cancelDTO);
			        logger.info("Inv_match request completed__");
		    	}
		    	catch(Exception e){
		    		cancelDTO.setRespCode(PortalException.getCode(e.getMessage()));
		    		cancelDTO.setRespMsg(PortalException.getDescription(e.getMessage()));
		    		logger.error("Inv_match Merchant payment claim Failed ["+cancelDTO.getRespCode()+"]["+cancelDTO.getRespMsg());
		    		throw new PortalException(PortalException.FILE_TOO_BIG);
		    	}
		    	 logger.info("Inv_match Check partial flag "+inv_list.getPartial_flag());
		    	if(inv_list.getPartial_flag().equals("Y")){
		    		double inv_amt     = Double.parseDouble(inv_list.getAmount());
		    		double partial_amt = Double.parseDouble(inv_list.getPartial_amt());
		    		double pending_amt = inv_amt-partial_amt; 
		    		
		    		PayeeDetailsVO payeeList_R = new PayeeDetailsVO();
		    		payeeList_R.setAddress(req.getInstn_id());
		    		payeeList_R.setAddressType("M");
		    		payeeList_R.setAmt(pending_amt);
		    		List<PayeeDetailsVO> payeeList_R_array = new ArrayList<PayeeDetailsVO>();
		    		payeeList_R_array.add(payeeList_R);

					PayerDetailsVO payerList_R = new PayerDetailsVO();
					payerList_R.setInstnId("FP");
					payerList_R.setMobileNo(req.getMobile_no());
					payerList_R.setAmt(pending_amt);
					List<PayerDetailsVO> payerList_R_array = new ArrayList<PayerDetailsVO>();
					payerList_R_array.add(payerList_R);
					collectData.setPayeeList(payeeList_R_array);
					collectData.setPayerList(payerList_R_array);
					collectData.setTotal(pending_amt);
					collectData.setInvoiceAmt(pending_amt);
					collectData.setInvoiceDate(inv_list.getInv_date());
					collectData.setReference(inv_list.getInvoice_id());
		    		try{
		    			collectData=(ProcessPaymentVO)serviceRequestHandler.process(MessageConstants.MERCHANT_COLLECT_PAYMENT,collectData);
			            logger.info("Inv_match request collect payment completed__");
			        }catch(PortalException e){
			        	collectData.setResponseCode(PortalException.getCode(e.getMessage()));
			        	collectData.setResponseMsg(PortalException.getDescription(e.getMessage()));
			            logger.error("Inv_match Collect Payment Request Failed ["+collectData.getResponseCode()+"]["+collectData.getResponseMsg()+"]");
			        }
		    	}
			}
			
			WalletTransferDTO ioMessage = new WalletTransferDTO();
			ioMessage.setMsg_type("O");
	        ioMessage.setTime(sdf_time.format(date));
	        ioMessage.setDate(sdf_date.format(date));
	        ioMessage.setInstn_id(req.getInstn_id());
	        ioMessage.setRemarks("demo matching");
	        ioMessage.setMsg_hash("aa");
	        double amt_to_be_settled = Double.parseDouble(req.getSum_matched()); 
	        ioMessage.setTotal_amt(amt_to_be_settled);
	        ioMessage.setRef_num(Long.toString(date.getTime()));
	        PayeeDetailDTO payeeDtl = new PayeeDetailDTO();
	        PayerDetailDTO payerDtl = new PayerDetailDTO();
	        ArrayList<PayeeDetailDTO> payeeDtl_arr = new ArrayList<PayeeDetailDTO>();
	        ArrayList<PayerDetailDTO> payerDtl_arr = new ArrayList<PayerDetailDTO>();
	        
	        payeeDtl.setAccount_id(req.getInstn_id());
	        payeeDtl.setCredit_amt(amt_to_be_settled);
	        payeeDtl_arr.add(payeeDtl);
	        payerDtl.setAccount_id(req.getMobile_no());
	        payerDtl.setDebit_amt(amt_to_be_settled);
	        payerDtl_arr.add(payerDtl);
	       
	        ioMessage.setPayee_list(payeeDtl_arr);
	        ioMessage.setPayer_list(payerDtl_arr);
	        logger.info("Inv_match msg forr wallet transfer "+ioMessage.toString());
			try {
				WalletTransferDTO responseMsg=(WalletTransferDTO)serviceRequestHandler.process(MessageConstants.WALLET_TRANSFER,ioMessage);
				logger.info("Inv_match Wallet:Transfer Request Successful");
				//return responseMsg;
			}
			catch(PortalException e){
				ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
				ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
				throw new PortalException(PortalException.FILE_TOO_SMALL);
			}
	    }catch(PortalException e){
	    	if(e.getMessage()=="7156"){
	    		req.setResp_code("7999");
	    		req.setResp_msg("matching an invoice failed");
	    		return req;
	    	}else{
	    		req.setResp_code("7997");
	    		req.setResp_msg("amount settlement failed ");
	    		return req;
	    	}
	    }
		req.setResp_code("0000");
		req.setResp_msg("Success");	    
    	return req;
    }
    

	 /*
     * Author : Nischal
     * DATE:January 18,2017
     * Description: invoice matching sample jsp */  
	@RequestMapping(value = "/invoice/match/{merch_id}/{mobile_no}", method = RequestMethod.GET)
    public ModelAndView invoiceMatchingReq(@PathVariable("merch_id") final String merchant_id,
    		@PathVariable("mobile_no") final String mobile_no,HttpServletRequest request) throws Exception{
		
		ModelAndView responseView=new ModelAndView(Constants.INVOICE_MATCHING);
		WalletBalInqDTO ioMessage = new WalletBalInqDTO();
		ioMessage.setMsg_hash("1");
		ioMessage.setInstn_id(merchant_id);
		ioMessage.setAccount_id(mobile_no);
		ioMessage.setId(merchant_id);
		double wallet_bal = 0;
		try {
			WalletBalInqDTO responseMsg=(WalletBalInqDTO)serviceRequestHandler.process(MessageConstants.WALLET_GET_BALANCE,ioMessage);
			logger.info("Wallet:Inquire Balance Request Successful");
			wallet_bal = responseMsg.getAcct_bal();
			//return responseMsg;
		}
		catch(PortalException e){
			ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
			ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
			logger.info("Wallet:Inquire Balance Request Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
			//return ioMessage;
		}
		MerchantInquirePayments inquiredData = new MerchantInquirePayments();
		inquiredData.setInstn_id(merchant_id);
		inquiredData.setUser_id("nishal");
		inquiredData.setFm_user_id("nischal");
		inquiredData.setToken("533ef124d58e44c1ee577567d0a7acee78232a06");
		inquiredData.setStatus('I');
		inquiredData.setFrom_date("2017-01-01 00:00:00");
		inquiredData.setTo_date("2020-12-31 00:00:00");
		inquiredData.setConsumer_id(mobile_no);
		JSONObject json = new JSONObject();
        try{
            MerchantInquirePayments inquiredDTO = (MerchantInquirePayments) serviceRequestHandler.process(MessageConstants.MERCHANT_INQUIRE_PAYMENTS, inquiredData);
	        logger.info("Merchant : Payments inquire request successful");
	        JSONArray json_array = new JSONArray();
	        
	        ArrayList<InquirePayList> pay_list= inquiredDTO.getPay_list();
	        if(pay_list.size()>0){
	        	logger.info("size is greater than 0");
	        	for(int i =0;i<pay_list.size();i++){
		        	JSONObject sub_json = new JSONObject();
		        	InquirePayList data_fetched = pay_list.get(i); 
		        	sub_json.put("invoice_id", data_fetched.getInvoice_id());
		        	sub_json.put("pay_ref", data_fetched.getPayment_reference());
		        	sub_json.put("amount", data_fetched.getInvoice_amt());
		        	sub_json.put("tot_amt", data_fetched.getTotal_amt());
		        	sub_json.put("inv_date", data_fetched.getInvoice_date());
		        	json_array.add(sub_json);
		        }
		        json.put("pend_invoices",json_array);
		    }else{
		    	logger.info("size is 0");
		    	json.put("pend_invoices","null");
		    }
        }
        catch(Exception e){
        	inquiredData.setResp_code(PortalException.getCode(e.getMessage()));
        	inquiredData.setResp_msg(PortalException.getDescription(e.getMessage()));
        	logger.info("Merchant : Payments inquire Failed["+inquiredData.getResp_code()+"]["+inquiredData.getResp_msg());
	        json.put("pend_invoices","null");
        }
        responseView.addObject(Constants.WALLET_BALANCE,wallet_bal);
        responseView.addObject(Constants.PENDING_INVOICES,json.toJSONString());
        responseView.addObject(Constants.ACCT_NO,mobile_no);
        responseView.addObject(Constants.INSTN_ID,merchant_id);
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        responseView.addObject(Constants.DATE,sdf.format(date));
        return responseView;
	}
	
	/*
	* Author : Nischal
	* DATE:January 18,2017
	* Description: load balance JSP */  
	@RequestMapping(value = "/load/balance/{merch_id}/{mobile_no}", method = RequestMethod.GET)
	  public ModelAndView loadBalance(@PathVariable("merch_id") final String merchant_id,
	 	@PathVariable("mobile_no") final String mobile_no,HttpServletRequest request) throws Exception{
		
			ModelAndView responseView=new ModelAndView(Constants.LOAD_BALANCE);
			responseView.addObject(Constants.ACCT_NO,mobile_no);
			responseView.addObject(Constants.INSTN_ID,merchant_id);
			return responseView;
	}
	/*
	* Author : Nischal
	* DATE:January 18,2017
	* Description: list banks to load balance JSP */  
	@RequestMapping(value = "/show/banks_list/{merch_id}/{mobile_no}", method = RequestMethod.GET)
	  public ModelAndView fetchBanksList(@PathVariable("merch_id") final String merchant_id,
	 	@PathVariable("mobile_no") final String mobile_no,HttpServletRequest request) throws Exception{
		
			ModelAndView responseView=new ModelAndView(Constants.SHOW_BANKS);
			responseView.addObject(Constants.ACCT_NO,mobile_no);
			responseView.addObject(Constants.INSTN_ID,merchant_id);
			PropertyUtil propertyUtil = new PropertyUtil();
			String banks_list_str = propertyUtil.getPortalProperty(Constants.BANKS_LIST);
			String bank_urls_str = propertyUtil.getPortalProperty(Constants.BANK_URLS);
			String[] bank_list_arr = banks_list_str.split(Pattern.quote(","));
			String[] bank_urls_arr = bank_urls_str.split(Pattern.quote(","));
			JSONArray banks_list_json_array = new JSONArray();
			JSONObject bank_list = new JSONObject();
			for (int i=0;i <bank_list_arr.length; i++){
				JSONObject sub_json = new JSONObject();
				sub_json.put("name",bank_list_arr[i]);
				sub_json.put("url",bank_urls_arr[i]);
				banks_list_json_array.add(sub_json);
			}
			bank_list.put("banks",banks_list_json_array);
			responseView.addObject(Constants.BANKS_LIST,bank_list.toJSONString());			
			return responseView;
	}
	//invoice functions ..just for demo
		 /*
	     * Author : Nischal
	     * DATE:October 18,2016
	     * Description: to Match Invoices */  
	     @Autowired
	    WalletPromoIn walletPromoHandler;
	    @RequestMapping(value = "/load/balanceF" ,method=RequestMethod.POST)
	    public @ResponseBody LoadBalanceDTO addBalanceToMerch(@RequestBody LoadBalanceDTO req, HttpServletRequest request) {
	    	logger.info("msg recieved"+req.toString());
			WalletPromoInDTO ioMessage = new WalletPromoInDTO();
			Date date = new Date();
	        SimpleDateFormat sdf_time = new SimpleDateFormat("HHmmss");
	        ioMessage.setTime(sdf_time.format(date));
	        SimpleDateFormat sdf_date = new SimpleDateFormat("MMdd");
	        ioMessage.setDate(sdf_date.format(date));
	        ioMessage.setInstn_id(Constants.DEFAULT_OPERATIONS_ID);
	        ioMessage.setPromoin_amt(Double.parseDouble(req.getAmount()));
	        ioMessage.setWallet(req.getMobile_no());
	        ioMessage.setWallet_instn_id(req.getInstn_id());
	        ioMessage.setInitiator("BRANCHIO");
	        SimpleDateFormat sdf_ran_num = new SimpleDateFormat("MMHHmmss");
	        ioMessage.setRef_num(sdf_ran_num.format(date));
	        try {
				ioMessage = (WalletPromoInDTO)walletPromoHandler.process(ioMessage);
				req.setResp_code(ioMessage.getResp_code());
				req.setResp_msg(ioMessage.getResp_msg());
			} catch (PortalException e) {
				e.printStackTrace();
				req.setResp_code("7996");
				req.setResp_msg("Failed To add balance to the wallet");
			}
	    	return req;
	    }
	//invoice functions till now 
		
	@RequestMapping(value = "/pay/success", method = RequestMethod.POST)
	public   ModelAndView confirmSuccessfulPayment(@ModelAttribute("SpringWeb")ConfirmPaymentVO confirmPaymentVo){
		ModelAndView responseView=new ModelAndView(Constants.CONFIRM_SUCCESSFUL_PAY);
		responseView.addObject(Constants.AMOUNT,confirmPaymentVo.getAmount());
		responseView.addObject(Constants.INVOICE,confirmPaymentVo.getInvoice());
		responseView.addObject(Constants.MERCHANT_DISPLAY,confirmPaymentVo.getMerchant_display());
		responseView.addObject(Constants.MERCHANT_ID,confirmPaymentVo.getMerchant_id());
		responseView.addObject(Constants.PAYMENT_REFERENCE,confirmPaymentVo.getPayment_reference());
		responseView.addObject(Constants.QR_TYPE,Constants.QR_TYPE_VAL);
		
		Merchant_Master_Table memt = uiService.fetchMerchantDetails(confirmPaymentVo.getMerchant_id());
		if(memt !=null ){
			if(memt.getCallback_success_url()==null || memt.getCallback_success_url().trim().isEmpty()){
				responseView.addObject(Constants.REDIRECTION_ENABLED,false);
			}else{
				responseView.addObject(Constants.REDIRECTION_ENABLED,true);
				responseView.addObject(Constants.REDIRECTION_URL,memt.getCallback_success_url());
			}
		}else{
			responseView.addObject(Constants.REDIRECTION_ENABLED,false);
		}
		try {
			PropertyUtil propertyUtil = new PropertyUtil();
			String img_url 			  = propertyUtil.getPortalProperty(com.fonepaisa.portal.common.Constants.GODADDY_IMAGE_URL);
			responseView.addObject(Constants.IMAGE_URL,img_url);
		} catch (PortalException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
			responseView.addObject(Constants.IMAGE_URL,"");
		}
		String HashInput = Constants.QR_TYPE_VAL + "|" + confirmPaymentVo.getPayment_reference() + "|" + Constants.INV_QR_SEED_DATA;
		//TODO
		byte[] hashBytes;
		try {
			hashBytes = HashGenerator.generateHash(HashInput.getBytes(), "SHA1");
			responseView.addObject(Constants.FP_TOKEN_QR,CommonUtil.bytesToHexString(hashBytes));
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return responseView;
	}
	@RequestMapping(value = "/pay/failed", method = RequestMethod.POST)
	public ModelAndView confirmFailedPayment(@ModelAttribute("SpringWeb")ConfirmPaymentVO confirmPaymentVo){
		logger.info("received pay failed "+confirmPaymentVo.toString());
		ModelAndView responseView=new ModelAndView(Constants.CONFIRM_FAILED_PAY);
		responseView.addObject(Constants.INPUT,confirmPaymentVo);
		responseView.addObject(Constants.ADDNL_INFO,confirmPaymentVo.getAddnl_info());
		responseView.addObject(Constants.ERROR,confirmPaymentVo.getError());
		responseView.addObject(Constants.MERCHANT_ID,confirmPaymentVo.getMerchant_id());

		try {
			PropertyUtil propertyUtil = new PropertyUtil();
			String img_url 			  = propertyUtil.getPortalProperty(com.fonepaisa.portal.common.Constants.GODADDY_IMAGE_URL);
			responseView.addObject(Constants.IMAGE_URL,img_url);
			String portal_url = propertyUtil.getPortalProperty(Constants.PORTAL_URL);
			if(confirmPaymentVo.getPaymentTypes()=="" || confirmPaymentVo.getPaymentTypes()==null||confirmPaymentVo.getPaymentTypes().trim().isEmpty()){
				responseView.addObject(Constants.RETRY_URL,portal_url+"p/"+confirmPaymentVo.getPayment_reference());
			}else{
				responseView.addObject(Constants.RETRY_URL,portal_url+"pay/"+confirmPaymentVo.getPayment_reference()+"?payment_types="+confirmPaymentVo.getPaymentTypes());
			}
		} catch (PortalException e1) {
			e1.printStackTrace();
			responseView.addObject(Constants.IMAGE_URL,"");
		}
		Merchant_Master_Table memt = uiService.fetchMerchantDetails(confirmPaymentVo.getMerchant_id());
		if(memt !=null ){
			if(memt.getCallback_failure_url()==null || memt.getCallback_failure_url().trim().isEmpty()){
				responseView.addObject(Constants.REDIRECTION_ENABLED,false);
			}else{
				responseView.addObject(Constants.REDIRECTION_ENABLED,true);
				responseView.addObject(Constants.REDIRECTION_URL,memt.getCallback_failure_url());
			}
		}else{
			responseView.addObject(Constants.REDIRECTION_ENABLED,false);
		}
		return responseView;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/ASDPay/success", method = RequestMethod.POST)
	public   ModelAndView ASDconfirmSuccessfulPayment(@ModelAttribute("SpringWeb")ASDConfirmPaymentVO confirmPaymentVo){
		ModelAndView responseView=new ModelAndView(Constants.ASDCONFIRM_PAGE);
		responseView.addObject(Constants.AMOUNT,confirmPaymentVo.getAmount());
		responseView.addObject(Constants.INVOICE,confirmPaymentVo.getInvoice());
		responseView.addObject(Constants.MERCHANT_DISPLAY,confirmPaymentVo.getMerchant_display());
		responseView.addObject(Constants.PAYMENT_REFERENCE,confirmPaymentVo.getPayment_reference());
		JSONObject json = new JSONObject();
		json.put("id",confirmPaymentVo.getId());
		json.put("merchant_id",confirmPaymentVo.getMerchant_id());
		json.put("amount",confirmPaymentVo.getAmount());
		json.put("merchant_display",confirmPaymentVo.getMerchant_display());
		json.put("invoice",confirmPaymentVo.getInvoice());
		json.put("payment_reference",confirmPaymentVo.getPayment_reference());
		json.put("status",confirmPaymentVo.getStatus());
		json.put("addnl_detail",confirmPaymentVo.getAddnl_detail());
		json.put("error",confirmPaymentVo.getError());
		json.put("error_msg",confirmPaymentVo.getError_msg());
		json.put("payment_detail",confirmPaymentVo.getPayment_detail());
		json.put("payment_type",confirmPaymentVo.getPayment_type());
		json.put("sign",confirmPaymentVo.getSign());
		responseView.addObject(Constants.JSON_DATA,json.toJSONString());
		return responseView;
	}

	@RequestMapping(value = "/easypay/success", method = RequestMethod.POST)
	public   ModelAndView confirmEasySuccessfulPayment(@ModelAttribute("SpringWeb")ConfirmPaymentVO confirmPaymentVo) throws ParseException, JSONException{
		ModelAndView responseView=new ModelAndView(Constants.CONFIRM_EASY_SUCCESSFUL_PAY);
		responseView.addObject(Constants.AMOUNT,confirmPaymentVo.getAmount());
		responseView.addObject(Constants.INVOICE,confirmPaymentVo.getInvoice());
		responseView.addObject(Constants.MERCHANT_DISPLAY,confirmPaymentVo.getMerchant_display());
		responseView.addObject(Constants.PAYMENT_REFERENCE,confirmPaymentVo.getPayment_reference());
		responseView.addObject(Constants.ADDNL_INFO,confirmPaymentVo.getAddnl_detail());
	
		JSONParser parser= new JSONParser(); 
		JSONObject json = (JSONObject) parser.parse(confirmPaymentVo.getAddnl_detail());
		
		if(json.containsKey("merchant_email")){
			String merchant_email = (String) json.get("merchant_email");
			if(merchant_email!=null && !merchant_email.trim().isEmpty()){
				asyncCallerService.sendEasyPayNotif(confirmPaymentVo,merchant_email,Constants.CONFIRM_EASYPAY_MERCHANT_NOTIF);		
			}
		}
		String luhn_num= (String) json.get("reference");
		org.json.JSONObject CB_URLS=uiService.fetchEasyPayCBURLs(luhn_num);
		responseView.addObject(Constants.CALLBACK_SUCCESS_URL,CB_URLS.get("success_url"));
		responseView.addObject(Constants.IMAGE_URL,CommonUtil.fetchCloudinaryMerchImgURL(confirmPaymentVo.getMerchant_id()));
		logger.info("resp"+confirmPaymentVo.toString());
		return responseView;
	}
	@RequestMapping(value = "/easypay/failed", method = RequestMethod.POST)
	public   ModelAndView confirmEasyFailedPayment(@ModelAttribute("SpringWeb")ConfirmPaymentVO confirmPaymentVo) throws ParseException, JSONException{
		ModelAndView responseView=new ModelAndView(Constants.CONFIRM_EASY_FAILED_PAY);
		responseView.addObject(Constants.INPUT,confirmPaymentVo);
		responseView.addObject(Constants.AMOUNT,confirmPaymentVo.getAmount());
		responseView.addObject(Constants.INVOICE,confirmPaymentVo.getInvoice());
		responseView.addObject(Constants.MERCHANT_DISPLAY,confirmPaymentVo.getMerchant_display());
		responseView.addObject(Constants.PAYMENT_REFERENCE,confirmPaymentVo.getPayment_reference());
		responseView.addObject(Constants.ADDNL_INFO,confirmPaymentVo.getAddnl_detail());
		JSONParser parser= new JSONParser(); 
		JSONObject json = (JSONObject) parser.parse(confirmPaymentVo.getAddnl_detail());
		if(json.containsKey("merchant_email")){
			String merchant_email = (String) json.get("merchant_email");
			if(merchant_email!=null && !merchant_email.trim().isEmpty()){
				if(confirmPaymentVo.getStatus().equals("X")){
					asyncCallerService.sendEasyPayNotif(confirmPaymentVo,merchant_email,Constants.CANCELLED_EASYPAY_MERCHANT_NOTIF);
				}else{
					asyncCallerService.sendEasyPayNotif(confirmPaymentVo,merchant_email,Constants.FAILED_EASYPAY_MERCHANT_NOTIF);
				}
			}
		}
		String luhn_num= (String) json.get("reference"); 
		org.json.JSONObject CB_URLS=uiService.fetchEasyPayCBURLs(luhn_num);
		responseView.addObject(Constants.CALLBACK_FAILURE_URL,CB_URLS.get("failure_url"));
		responseView.addObject(Constants.IMAGE_URL,CommonUtil.fetchCloudinaryMerchImgURL(confirmPaymentVo.getMerchant_id()));
		logger.info("resp"+confirmPaymentVo.toString());
		return responseView;
	}
	private ModelAndView forwardPaymentRequest(String paymentReference,String paramPaymentTypes,String context){
     /*Create the method in */
		
		logger.info("RequestPayment: Request Payment Against Invoice");
		ProcessPaymentVO ioMessage = new ProcessPaymentVO();
		ModelAndView responseView= null;
		try {
		    RequestPaymentMsgVO requestPaymentVO = new RequestPaymentMsgVO();
		    requestPaymentVO.setId(context);
			if (paymentReference.length() <= Constants.SHORT_CODE_SIZE){
				logger.info("RequestPayment: Request Payment Against Short Session");
				ioMessage.setShortPaymentReference(paymentReference);
			}
			else {
				logger.info("RequestPayment: Request Payment Against Session");
				ioMessage.setPaymentReference(paymentReference);
			}
			
			logger.info("RequestPayment: Fetch Initiated Payment");
			ProcessPaymentVO paymentVo=(ProcessPaymentVO)serviceRequestHandler.process(MessageConstants.PENDING_PAYMENT_INQUIRY,ioMessage);
			logger.info("RequestPayment :Request Payment Against Invoice with a message");
			
			requestPaymentVO.setPaymentVo(paymentVo);
			Merchant_Master_Table merchantDetail=uautDao.fetchMerchantDetail(paymentVo.getPayeeList().get(0).getAddress());
			/*Populate the Data For Forward */
			if (merchantDetail != null){
				requestPaymentVO.setMerchantDisplay(merchantDetail.getName());
				requestPaymentVO.setMerchantId(merchantDetail.getMerchant_id());
			}
			/*Populate Mobile No and eMail Id*/
			if (paymentVo.getPayerList().size() > 0){
				Iterator <PayerDetailsVO> pyrItr=paymentVo.getPayerList().iterator();
				while(pyrItr.hasNext()){
					PayerDetailsVO payerDetailsVO=pyrItr.next();
					requestPaymentVO.setMobileNo(payerDetailsVO.getMobileNo());
					if(payerDetailsVO.getFmtConsumerId() != null && payerDetailsVO.getFmtConsumerId().isEmpty() == false){
					    requestPaymentVO.setConsumerRef(payerDetailsVO.getFmtConsumerId());    
					}else{
					    /*
					     * hack
					     */
					    if(payerDetailsVO.getConsumerId().length() > 12){
					        requestPaymentVO.setConsumerRef(payerDetailsVO.getMobileNo());   
					    }else{
					        requestPaymentVO.setConsumerRef(payerDetailsVO.getConsumerId());    
					    }
					}
					if(CommonUtil.isSet(requestPaymentVO.getConsumerRef())){
						requestPaymentVO.setConsumerInstnId(payerDetailsVO.getInstnId());
					}
					else {
						requestPaymentVO.setConsumerInstnId("");
					}
					requestPaymentVO.seteMail(payerDetailsVO.getEmail());
					break;
				}
				
			}
			/*Populate CallBack Url*/
			requestPaymentVO.setCallBackUrl(PropertyHandler.fetchCallBackURL(uautDao));
			/*Populate CallBack Failure Url*/
			requestPaymentVO.setCallBackFailureUrl(PropertyHandler.fetchCallBackFailureURL(uautDao));
			if (paramPaymentTypes != null && paramPaymentTypes.isEmpty()==false){
				requestPaymentVO.setPaymentTypes(paramPaymentTypes);
			}
			else {
				requestPaymentVO.setPaymentTypes("");
			}
			/*Populate PG Url*/
			requestPaymentVO.setPgUrl(PropertyHandler.fetchPGURL(uautDao));

			/*Populate the Hash For Forward */
			MessageSignatory messageSignatory= new MessageSignatory();
			String inputStr = "";
			SecureStoreHandler secureStoreHandler = new SecureStoreHandler();
			String privKey = secureStoreHandler.fetchPGSignKey(uautDao);
			try {
				String msgHash=messageSignatory.generateSha2HashForMessage(inputStr,privKey);
				requestPaymentVO.setMsgHash(msgHash);
				
				String viewUrl = Constants.FORWARD_PG_JSP;
				String customData = "";
				
				PDT pdt = uautDao.getViewMetadataForCollect(requestPaymentVO.getMerchantId());
				if (pdt != null) {
					String metadataClob = pdt.getMeta_data();
					if (null != metadataClob) {
						JSONObject ioMsgJsonObj = CommonUtil.createJsonObjFromObj(ioMessage);
						
						JSONObject metadataJson = CommonUtil.createJsonObjFromObj(metadataClob);
						if (metadataJson != null) {
							String customViewUrl = CommonUtil.getValueFromJSONObject(metadataJson, "viewUrl");
							logger.debug("RequestPayment: customViewUrl - " + customViewUrl);
							
							if(!customViewUrl.isEmpty()) {
								String details = CommonUtil.getValueFromJSONObject(metadataJson, "details");
								logger.debug("RequestPayment: details (before value replacement) - " + details);
								
								JSONArray detailsObj = null;
								if (details != null) { 
									detailsObj = (JSONArray) new JSONParser().parse(details);
									for(int i=0; i<detailsObj.size(); i++) {
									    JSONObject dataObj = (JSONObject) detailsObj.get(i);
									    String key = (String) dataObj.keySet().iterator().next();
									    JSONObject valueObj = (JSONObject)dataObj.get(key);
									    //String label = (String) valueObj.get("label");
									    String valuePlaceholder = (String)valueObj.get("value");
									    String value = CommonUtil.getValueFromJSONObject(ioMsgJsonObj, valuePlaceholder);
									    valueObj.put("value", value);
									}
									logger.debug("RequestPayment: details (after value replacement) - " + detailsObj.toString());
									
									viewUrl = customViewUrl;
									customData = detailsObj.toString();
								}
							}
						}
					}
				}
				logger.debug("RequestPayment: viewUrl - " + viewUrl + ", customData - " + customData);
				responseView=new ModelAndView(viewUrl);
				responseView.addObject(Constants.INPUT,requestPaymentVO);
				responseView.addObject("custom_data",customData);
				responseView.addObject(Constants.ENVIRONMENT, CommonUtil.getEnvironment());
				return responseView;
			}
			catch (Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}

		}
		catch(PortalException e){
			e.printStackTrace();
			responseView=new ModelAndView(Constants.ERROR_JSP);
			responseView.addObject(Constants.ERROR_DESCRIPTION, PortalException.getDescription(e.getMessage()));
			return responseView;
		}

	}
	/*
	private ModelAndView forwardVirtualPaymentRequest(String paymentReference,String context){
	     /Create the method in 
			logger.info("RequestPayment: Request Payment Against Invoice");
			ModelAndView responseView= null;
			try {
			    RequestPaymentMsgVO requestPaymentVO = new RequestPaymentMsgVO();
			    ProcessPaymentVO ioMessage = new ProcessPaymentVO();
			    requestPaymentVO.setId("FP");
			    /*
				logger.info("RequestPayment: Fetch Initiated Payment");
				ProcessPaymentVO paymentVo =(ProcessPaymentVO)serviceRequestHandler.process(MessageConstants.PENDING_PAYMENT_INQUIRY,ioMessage);
				logger.info("RequestPayment :Request Payment Against Invoice with a message");
				logger.info("TS"+paymentVo);
				*/
				/*Populate the Data For Forward */
				/*Populate Mobile No and eMail Id
				//if(paymentVo.getPayerList().size() > 0){
					Iterator <PayerDetailsVO> pyrItr=paymentVo.getPayerList().iterator();
					while(pyrItr.hasNext()){
						PayerDetailsVO payerDetailsVO=pyrItr.next();
						requestPaymentVO.setMobileNo(payerDetailsVO.getMobileNo());
						requestPaymentVO.seteMail(payerDetailsVO.getEmail());
						break;
					}
				}
				*/
				//Populate CallBack Url
				//requestPaymentVO.setCallBackUrl(PropertyHandler.fetchCallBackURL(uautDao));
				/*Populate CallBack Failure Url
				requestPaymentVO.setCallBackFailureUrl(PropertyHandler.fetchCallBackFailureURL(uautDao));
				/*Populate PG Url
				requestPaymentVO.setPgUrl(PropertyHandler.fetchPGURL(uautDao));

				//Populate the Hash For Forward 
				
				MessageSignatory messageSignatory= new MessageSignatory();
				String inputStr = "";
				SecureStoreHandler secureStoreHandler = new SecureStoreHandler();
				String privKey = secureStoreHandler.fetchPGSignKey(uautDao);
				requestPaymentVO.setPaymentType("VA");
				FMTJoinFCT tender_fee = dbHelperDao.inquireTenderFee(paymentReference);
				BidderMasterTable bmt = dbHelperDao.getBidderInfo(tender_fee.getAdmission_no());
				requestPaymentVO.setMobileNo(bmt.getMobile());
				requestPaymentVO.seteMail(bmt.getEmail());
				requestPaymentVO.setMerchantDisplay(uautDao.getInstnName(bmt.getInstn_id()));
				requestPaymentVO.setMerchantId(bmt.getInstn_id());
				ioMessage.setInvoiceAmt(tender_fee.getFees());
				ioMessage.setReference(tender_fee.getInvoice_id());
				ioMessage.setPaymentReference(tender_fee.getPayment_reference());
				requestPaymentVO.setPaymentVo(ioMessage);
				if(tender_fee != null){
					List<FeesComponentTable> tender_fee_list = tender_fee.getFeeTypesList(); 
					Iterator<FeesComponentTable> itr = tender_fee_list.iterator();
					JSONObject fee = new JSONObject();
					while(itr.hasNext()){
						FeesComponentTable fct = itr.next();
						fee.put(fct.getFee_type(), new Double(fct.getFees()).toString());
					}
					requestPaymentVO.setInvoiceDetail(fee.toJSONString());
				}
				try {
					String msgHash=messageSignatory.generateSha2HashForMessage(inputStr,privKey);
					requestPaymentVO.setMsgHash(msgHash);
					responseView=new ModelAndView(Constants.FORWARD_PG_JSP);
					responseView.addObject(Constants.INPUT,requestPaymentVO);
					return responseView;
				}
				catch (Exception e){
					e.printStackTrace();
					throw new PortalException(PortalException.NOT_SETUP);
				}
			}
			catch(PortalException e){
				e.printStackTrace();
				responseView=new ModelAndView(Constants.ERROR_JSP);
				responseView.addObject(Constants.ERROR_DESCRIPTION, PortalException.getDescription(e.getMessage()));
				return responseView;
			}

		}
	@RequestMapping(value = "/vpay/{vpay_ref}", method = RequestMethod.GET)
	public   ModelAndView requestVirtualPayment(@PathVariable("vpay_ref") final String paymentReference){
		return this.forwardVirtualPaymentRequest(paymentReference, Constant.PG_FPMERCH_CONTEXT);
	}
	*/
	@RequestMapping(value = "/pay/{pay_ref}",params = {"payment_types"}, method = RequestMethod.GET)
	public   ModelAndView requestPayment(@PathVariable("pay_ref") final String paymentReference, 
										@RequestParam(value = "payment_types", required=false, defaultValue = "") String paramPaymentTypes){
		return this.forwardPaymentRequest(paymentReference, paramPaymentTypes,Constants.PG_FPMERCH_CONTEXT);
	}
	@RequestMapping(value = "/p/{pay_ref}", method = RequestMethod.GET)
	public   ModelAndView requestPayment(@PathVariable("pay_ref") final String paymentReference){
		return this.forwardPaymentRequest(paymentReference,"",Constants.PG_FP_CONTEXT);
	}
	
	/**
     * @author Satinjal Y.
     */
	@RequestMapping(value = "/fpsecure/{merch_map_luhn}", method = RequestMethod.GET)
	public ModelAndView payByFonepaisa(@PathVariable("merch_map_luhn") final String number, @ModelAttribute("SpringWeb")MerchantMapVO merchantMap, HttpServletRequest request){
		logger.info("Request Merchant Details Recieved__ Data" + merchantMap.toString());
        try{
        	MerchantMapVO merchantDTO = (MerchantMapVO)serviceRequestHandler.process(MessageConstants.EASY_PAY, merchantMap);
        	if(merchantDTO.getRespCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
        		boolean b = Luhn.validateLuhnValue(number);
        		if(b) {
        			merchantMap.setReferer(request.getHeader("referer"));
        			HttpSession session = request.getSession();
            		ModelAndView responseView=new ModelAndView(Constants.MERCHANT_PG);
            		uiService.fetchMQP(merchantMap, number);
            		PropertyUtil propertyUtil = new PropertyUtil();
            		String portal_url = propertyUtil.getPortalProperty(Constants.PORTAL_URL);
            		merchantMap.setFail_callback(portal_url+"easypay/failed");
            		merchantMap.setSucc_callback(portal_url+"easypay/success");
                    responseView.addObject(Constants.BLOB_DATA, merchantMap.getForm_elements().replace("\n", "").replace("\r", ""));
                    merchantMap.setForm_elements("");
                    responseView.addObject(Constants.INPUT, merchantMap);
            		return responseView;
        		} else {
        			ModelAndView responseView=new ModelAndView(Constants.ERROR_404);
        			responseView.addObject(Constants.INPUT, merchantMap);
        			return responseView;
        		}
        	} else {
        		ModelAndView responseView=new ModelAndView(Constants.ERROR_404);
    			responseView.addObject(Constants.INPUT, merchantMap);
    			return responseView;
        	}
        }
        catch(Exception e){
        	e.printStackTrace();
    		ModelAndView responseView=new ModelAndView(Constants.ERROR_404);
			responseView.addObject(Constants.INPUT, merchantMap);
			return responseView;
        }
	}
	
	@RequestMapping(value = "/si/register", method = RequestMethod.POST)
	public ModelAndView registerSIRequest(SIRequestRegisterDTO siReqRegisterMsg, HttpServletRequest request){
	    logger.info("Request SI Register Recieved__ Data" + siReqRegisterMsg.toString());
	    ModelAndView responseView = null;
	    try{
	        RequestPaymentMsgVO requestPaymentVO = (RequestPaymentMsgVO) serviceRequestHandler.process(MessageConstants.SI_REQUEST_REGISTER, siReqRegisterMsg);
	        responseView=new ModelAndView(Constants.FORWARD_PG_JSP);
            responseView.addObject(Constants.INPUT,requestPaymentVO);
            return responseView;
	    }catch(PortalException e){
            e.printStackTrace();
            responseView=new ModelAndView(Constants.ERROR_JSP);
            responseView.addObject(Constants.ERROR_DESCRIPTION, PortalException.getDescription(e.getMessage()));
            return responseView;
        }catch(Exception e){
	        e.printStackTrace();
	        responseView = new ModelAndView(Constants.ERROR_404);
	        responseView.addObject(Constants.INPUT, siReqRegisterMsg);
	        return responseView;
	    }
	}

	@RequestMapping(value  = "/si/register/confirm", method = RequestMethod.POST)
	public ModelAndView registerSIRequestSuccess(SIRequestRegisterDTO siReqRegisterMsg, HttpServletRequest request){
	    logger.info("Request SI Register Confirm Recieved__ Data for success confirm" + siReqRegisterMsg.toString());
	    ModelAndView responseView = null;
	    try{
	        SIRequestRegisterDTO siReqResponseMsg = (SIRequestRegisterDTO) serviceRequestHandler.process(MessageConstants.SI_REGISTER_CONFIRM, siReqRegisterMsg);
	        logger.info("si response msg "+siReqResponseMsg);
	        responseView = new ModelAndView(Constants.SI_MERCHANT_FORWARD_JSP);
	        responseView.addObject(Constants.INPUT, siReqResponseMsg);
	        return responseView;
	    }catch(PortalException e){
            e.printStackTrace();
            responseView=new ModelAndView(Constants.ERROR_JSP);
            responseView.addObject(Constants.ERROR_DESCRIPTION, PortalException.getDescription(e.getMessage()));
            return responseView;
        }catch(Exception e){
            e.printStackTrace();
            responseView = new ModelAndView(Constants.ERROR_404);
            responseView.addObject(Constants.INPUT, siReqRegisterMsg);
            return responseView;
        }
	}

	/**
     * @author Satinjal Y.
     */
	@RequestMapping(value = "/generateHash", method = RequestMethod.POST)
	public @ResponseBody GenerateHashDTO generateHashForPg(@RequestBody GenerateHashDTO req, HttpServletRequest request) throws PortalException {
		logger.info("Request Generate hash__ Data" + req.toString());
		if(request.getSession(false) == null) {
			return req;
		}
        try{
        	req = (GenerateHashDTO)headerFilterHandler.process(MessageConstants.GENERATE_HASH, req, request);
        	logger.info("____" + req.toString());
        	GenerateHashDTO outputDTO=(GenerateHashDTO)serviceRequestHandler.process(MessageConstants.GENERATE_HASH,req);
        	logger.info("request completed__");
        	return outputDTO;
        }
        catch(Exception e){
        	req.setRespCode(PortalException.getCode(e.getMessage()));
        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
        	logger.info("Request Generate Hash Failed ["+req.getRespCode()+"] ["+req.getRespMsg()+"]");
        	return req;
        }
	}
	@RequestMapping(value = "/EasyPay/{service_type}", method = RequestMethod.POST)
	public @ResponseBody EasyPayAddDTO updateNewEasyPayForm(@PathVariable("service_type") final String service_tpe,@RequestBody EasyPayAddDTO req, HttpServletRequest request) {
		if(service_tpe.equals("view")){
			req.setType(Constants.VIEW);
		}else if(service_tpe.equals("create")){
			req.setType(Constants.CREATE);
		}else if(service_tpe.equals("update")){
			req.setType(Constants.UPDATE);
		}else if(service_tpe.equals("ListForms")){
			req.setType(Constants.LIST);
		}else{
			req.setRespCode("7999");
			req.setRespMsg("Un-supported request type");
			return req;
		}
		try {
				req = (EasyPayAddDTO)headerFilterHandler.process(MessageConstants.EASY_PAY_SERVICE, req, request);
	        	logger.info("____" + req.toString());
	        	req = (EasyPayAddDTO)serviceRequestHandler.process(MessageConstants.EASY_PAY_SERVICE,req);
	        	return req;
		}catch (PortalException e) {
				e.printStackTrace();
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("Easy Pay Form failure["+req.getRespCode()+"]["+req.getRespMsg());
	          	return req;
		}
	}
/*	@RequestMapping(value = "/EasyPay/ListForms", method = RequestMethod.POST)
	public @ResponseBody EasyPayAddDTO viewEasyPayFormsList(@RequestBody EasyPayAddDTO req, HttpServletRequest request) {
		req.setType(Constant.LIST);
		 org.json.JSONObject jObj;
			try {
				req = (EasyPayAddDTO)headerFilterHandler.process(MessageConstants.EASY_PAY_SERVICE, req, request);
	        	logger.info("____" + req.toString());
				jObj = (org.json.JSONObject)serviceRequestHandler.process(MessageConstants.EASY_PAY_SERVICE,req);
				if((boolean) jObj.get("valid")) {
					uiService.ListMQPForms(req);
					return req;
				}else{
		        	req.setRespCode(PortalException.getCode(PortalException.UNAUTHORISED_MESSAGE));
					req.setRespMsg(PortalException.getDescription(PortalException.UNAUTHORISED_MESSAGE));
		        	return req;
		        }
			}catch (PortalException e) {
				e.printStackTrace();
				req.setRespCode(PortalException.getCode(e.getMessage()));
	        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
	          	logger.info("Easy Pay Form failure["+req.getRespCode()+"]["+req.getRespMsg());
	          	return req;
			}  catch (JSONException e) {
				e.printStackTrace();
				req.setRespCode("7999");
				req.setRespMsg("SYSTEM!!FAILURE");
				return req;
			} 
	}
*/	@RequestMapping(value="/uploadMerImg", method=RequestMethod.POST)
	public @ResponseBody UploadMerImgDTO uploadMerImg(UploadMerImgDTO req, HttpServletRequest request) throws PortalException, IllegalStateException, IOException{
	    logger.info("Upload merchant image start");
	    try {
	    	req = (UploadMerImgDTO)headerFilterHandler.process(MessageConstants.GET_UPLOAD_MER_IMG_DOWNLOAD, req, request);
        	logger.info("____" + req.toString());
		    org.json.JSONObject jObj=(org.json.JSONObject)serviceRequestHandler.process(MessageConstants.GET_UPLOAD_MER_IMG_DOWNLOAD,req);
            if((boolean) jObj.get("valid")) {
                MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
                MultipartFile multipartFile = multipartRequest.getFile("file");
                logger.info("multipartFile "+multipartFile);
                //File file = CommonUtil.multipartToFile(multipartFile);
                File file = uiService.convert(multipartFile);
                
                /* file validations */
                String mime = multipartFile.getContentType();
                double fileLength = file.length();
                double fileLengthKb = (fileLength/1024);
                
                if(!mime.equalsIgnoreCase("image/png")){
                    req.setRespCode(PortalException.getCode(PortalException.FILE_TYPE_NOT_SUPPORTED));
                    req.setRespMsg(PortalException.getDescription(PortalException.FILE_TYPE_NOT_SUPPORTED));
                    //FileUtils.deleteQuietly(file);
                    return req;
                }
                req.setMimeType(mime);
                if(!(fileLengthKb>1 && fileLengthKb<500)){
                    if(fileLengthKb<1){
                        req.setRespCode(PortalException.getCode(PortalException.FILE_TOO_SMALL));
                        req.setRespCode(PortalException.getDescription(PortalException.FILE_TOO_SMALL));
                    }else if(fileLengthKb>500){
                        req.setRespCode(PortalException.getCode(PortalException.FILE_TOO_BIG));
                        req.setRespMsg(PortalException.getDescription(PortalException.FILE_TOO_BIG));
                    }
                    return req;
                }
                req.setFileSize(String.valueOf(fileLengthKb));
                String mer_id = req.getMerchantId();
                mer_id        = CommonUtil.getEnvironment()+mer_id;
                boolean u = CommonUtil.uploadImg(file,mer_id);
                if(u){
                    /* keep a backup in db */
                    try{
                        uiService.archiveMerImg(req,multipartFile,"I");
                    }catch(Exception e){
                        uiService.archiveMerImg(req,multipartFile,"U");
                    }
                    req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
                    req.setRespMsg("successfully uploaded the image");
                    //FileUtils.deleteQuietly(file);
                    return req;
                }else{
                    req.setRespCode(PortalException.getCode(PortalException.INVALID_RESPONSE));
                    req.setRespMsg(PortalException.getDescription(PortalException.INVALID_RESPONSE));
                    //FileUtils.deleteQuietly(file);
                    return req;
                }
            }else{
                req.setRespCode(PortalException.getCode(PortalException.UNAUTHORISED_MESSAGE));
                req.setRespMsg(PortalException.getDescription(PortalException.UNAUTHORISED_MESSAGE));
                return req;
            }
        }catch (IllegalStateException | JSONException e) {
            e.printStackTrace();
            req.setRespCode("7999");
            req.setRespMsg("SYSTEM!!FAILURE");
            return req;
        }
	}
	@RequestMapping(value = "/merchant/sendPayoutNotification", method = RequestMethod.POST)
	public @ResponseBody MerchantPayoutNotifDTO sendPayoutNotification(@RequestBody MerchantPayoutNotifDTO req , HttpServletRequest request, HttpServletResponse response){
	    logger.info("starting merchant payout notification "+req.toString());
	    MerchantPayoutNotifDTO jObj;
	    try {
            req = (MerchantPayoutNotifDTO)headerFilterHandler.process(MessageConstants.MERCHANT_PAYOUT_NOTIF, req, request);
            jObj = (MerchantPayoutNotifDTO)serviceRequestHandler.process(MessageConstants.MERCHANT_PAYOUT_NOTIF, req);
            return jObj;
        } catch (PortalException e) {
            e.printStackTrace();
            req.setRespCode(PortalException.getCode(e.getMessage()));
            req.setRespMsg(PortalException.getDescription(e.getMessage()));
            return req;
        }
	}
	
	
    @RequestMapping(value = "/get/recon/epgid", method = RequestMethod.POST)
    public @ResponseBody FetchEpgidDTO getepgid(@RequestBody FetchEpgidDTO fetchEpgidDTO, HttpServletRequest request)throws Exception{    	

        logger.info("fetchEpgidDTO Request Received");
        logger.info("__ " + fetchEpgidDTO.toString());
        try {
        	fetchEpgidDTO = (FetchEpgidDTO)headerFilterHandler.process(MessageConstants.FETCH_EPGID, fetchEpgidDTO, request);
        	logger.info("____" + fetchEpgidDTO.toString());
        	FetchEpgidDTO responseDTO=(FetchEpgidDTO)serviceRequestHandler.process(MessageConstants.FETCH_EPGID,fetchEpgidDTO);

    		fetchEpgidDTO.setResponse_code(PortalException.getCode(PortalException.SUCCESSFUL));
    		fetchEpgidDTO.setResponse_display_message(PortalException.getDescription(PortalException.SUCCESSFUL));
        	
      		return responseDTO;
        }
        catch(PortalException e){
        	fetchEpgidDTO.setResponse_code(PortalException.getCode(e.getMessage()));
        	fetchEpgidDTO.setResponse_display_message(PortalException.getDescription(e.getMessage()));
            logger.info("getEPGID Request Failed ["+fetchEpgidDTO.getResponse_code()+"]["+fetchEpgidDTO.getResponse_display_message()+"]");
            return fetchEpgidDTO;
        }
    }
        
    @RequestMapping(value = "/get/recon/aggrsum", method = RequestMethod.POST)
    public @ResponseBody FetchEpgAggrSumDTO getaggrsum(@RequestBody FetchEpgAggrSumDTO fetchEpgAggrSumDTO, HttpServletRequest request)throws Exception{    	
    	
    	logger.info("fetchEpgAggrSumDTO Request Received");
        logger.info("__ " + fetchEpgAggrSumDTO.toString());
        try {
        	fetchEpgAggrSumDTO = (FetchEpgAggrSumDTO)headerFilterHandler.process(MessageConstants.FETCH_AGGREPGSUM, fetchEpgAggrSumDTO, request);
        	logger.info("____" + fetchEpgAggrSumDTO.toString());
        	fetchEpgAggrSumDTO =(FetchEpgAggrSumDTO)serviceRequestHandler.process(MessageConstants.FETCH_AGGREPGSUM,fetchEpgAggrSumDTO);

        	fetchEpgAggrSumDTO.setResponse_code(PortalException.getCode(PortalException.SUCCESSFUL));
        	fetchEpgAggrSumDTO.setResponse_display_message(PortalException.getDescription(PortalException.SUCCESSFUL));
        	
      		return fetchEpgAggrSumDTO ;
        }
        catch(PortalException e){
        	fetchEpgAggrSumDTO.setResponse_code(PortalException.getCode(e.getMessage()));
        	fetchEpgAggrSumDTO.setResponse_display_message(PortalException.getDescription(e.getMessage()));
            logger.info("fetchEpgAggrSum Request Failed ["+fetchEpgAggrSumDTO.getResponse_code()+"]["+fetchEpgAggrSumDTO.getResponse_display_message()+"]");
            return fetchEpgAggrSumDTO;
        }
    }
     
    @RequestMapping(value = "/get/recon/txnlist", method = RequestMethod.POST)
    public @ResponseBody FetchReconTrxnListDTO gettrxnlist(@RequestBody FetchReconTrxnListDTO fetchReconTrxnListDTO, HttpServletRequest request)throws Exception{    	
    	
    	logger.info("fetchReconTrxnListDTO Request Received");
        logger.info("__ " + fetchReconTrxnListDTO.toString());
        try {
        	fetchReconTrxnListDTO = (FetchReconTrxnListDTO)headerFilterHandler.process(MessageConstants.FETCH_RECON_TRXN, fetchReconTrxnListDTO, request);
        	logger.info("____" + fetchReconTrxnListDTO.toString());
        	fetchReconTrxnListDTO =(FetchReconTrxnListDTO)serviceRequestHandler.process(MessageConstants.FETCH_RECON_TRXN,fetchReconTrxnListDTO);

        	fetchReconTrxnListDTO.setResponse_code(PortalException.getCode(PortalException.SUCCESSFUL));
        	fetchReconTrxnListDTO.setResponse_display_message(PortalException.getDescription(PortalException.SUCCESSFUL));
        	
      		return fetchReconTrxnListDTO ;
        }
        catch(PortalException e){
        	fetchReconTrxnListDTO.setResponse_code(PortalException.getCode(e.getMessage()));
        	fetchReconTrxnListDTO.setResponse_display_message(PortalException.getDescription(e.getMessage()));
            logger.info("fetchReconTrxnListDTO Request Failed ["+fetchReconTrxnListDTO.getResponse_code()+"]["+fetchReconTrxnListDTO.getResponse_display_message()+"]");
            return fetchReconTrxnListDTO;
        }
    }
    

    @RequestMapping(value = "/get/recon/aggrsum/address/", method = RequestMethod.POST)
    public @ResponseBody FetchAddressTypesReconDTO getaggreconaddress(@RequestBody FetchAddressTypesReconDTO fetchAddressTypesReconDTO, HttpServletRequest request)throws Exception{    	
    	
    	logger.info("fetchAddressTypesReconDTO Request Received");
        logger.info("__ " + fetchAddressTypesReconDTO.toString());
        try {
        	fetchAddressTypesReconDTO = (FetchAddressTypesReconDTO)headerFilterHandler.process(MessageConstants.FETCH_RECON_AGGR_ADDRESS_TYPES, fetchAddressTypesReconDTO, request);
        	logger.info("____" + fetchAddressTypesReconDTO.toString());
        	fetchAddressTypesReconDTO =(FetchAddressTypesReconDTO)serviceRequestHandler.process(MessageConstants.FETCH_RECON_AGGR_ADDRESS_TYPES,fetchAddressTypesReconDTO);

        	fetchAddressTypesReconDTO.setResponse_code(PortalException.getCode(PortalException.SUCCESSFUL));
        	fetchAddressTypesReconDTO.setResponse_display_message(PortalException.getDescription(PortalException.SUCCESSFUL));
        	
      		return fetchAddressTypesReconDTO ;
        }
        catch(PortalException e){
        	fetchAddressTypesReconDTO.setResponse_code(PortalException.getCode(e.getMessage()));
        	fetchAddressTypesReconDTO.setResponse_display_message(PortalException.getDescription(e.getMessage()));
            logger.info("fetchAddressTypesReconDTO Request Failed ["+fetchAddressTypesReconDTO.getResponse_code()+"]["+fetchAddressTypesReconDTO.getResponse_display_message()+"]");
            return fetchAddressTypesReconDTO;
        }
    }

    @RequestMapping(value ="get/merchant/info" , method = RequestMethod.POST)
    public @ResponseBody MerchantDetailedInfoDTO getMerchantDetailedInfo(@RequestBody MerchantDetailedInfoDTO merchantDetailedInfoDTO, HttpServletRequest request) throws Exception{
    	logger.info("merchantDetailedInfoDTO request received");
    	logger.info("__ " + merchantDetailedInfoDTO.toString());
    	try {
    		merchantDetailedInfoDTO = (MerchantDetailedInfoDTO)headerFilterHandler.process(MessageConstants.FETCH_MERCH_DETAIL_INFO, merchantDetailedInfoDTO, request);
        	logger.info("____" + merchantDetailedInfoDTO.toString());
        	merchantDetailedInfoDTO =(MerchantDetailedInfoDTO)serviceRequestHandler.process(MessageConstants.FETCH_MERCH_DETAIL_INFO,merchantDetailedInfoDTO);

        	merchantDetailedInfoDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
        	merchantDetailedInfoDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
        	
      		return merchantDetailedInfoDTO ;
        }
        catch(PortalException e){
        	merchantDetailedInfoDTO.setRespCode(PortalException.getCode(e.getMessage()));
        	merchantDetailedInfoDTO.setRespMsg(PortalException.getDescription(e.getMessage()));
            logger.info("merchantDetailedInfoDTO Request Failed ["+merchantDetailedInfoDTO.getRespCode()+"]["+merchantDetailedInfoDTO.getRespMsg()+"]");
            return merchantDetailedInfoDTO;
        }
    }
    
    @RequestMapping(value ="get/store/info" , method = RequestMethod.POST)
    public @ResponseBody StoreDetailedInfoDTO getStoreDetailedInfo(@RequestBody StoreDetailedInfoDTO storeDetailedInfoDTO, HttpServletRequest request) throws Exception{
    	logger.info("storeDetailedInfoDTO request received");
    	logger.info("__ " + storeDetailedInfoDTO.toString());
    	try {
    		storeDetailedInfoDTO = (StoreDetailedInfoDTO)headerFilterHandler.process(MessageConstants.FETCH_STORE_DETAIL_INFO, storeDetailedInfoDTO, request);
        	logger.info("____" + storeDetailedInfoDTO.toString());
        	storeDetailedInfoDTO =(StoreDetailedInfoDTO)serviceRequestHandler.process(MessageConstants.FETCH_STORE_DETAIL_INFO,storeDetailedInfoDTO);

        	storeDetailedInfoDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
        	storeDetailedInfoDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
        	
      		return storeDetailedInfoDTO ;
        }
        catch(PortalException e){
        	storeDetailedInfoDTO.setRespCode(PortalException.getCode(e.getMessage()));
        	storeDetailedInfoDTO.setRespMsg(PortalException.getDescription(e.getMessage()));
            logger.info("merchantDetailedInfoDTO Request Failed ["+storeDetailedInfoDTO.getRespCode()+"]["+storeDetailedInfoDTO.getRespMsg()+"]");
            return storeDetailedInfoDTO;
        }
    }
    
    @RequestMapping(value ="/dumpLog/deviceDetails", method = RequestMethod.POST)
    public void sendDeviceDetailsLogs(@RequestBody deviceDumpDetailsDTO req,HttpServletRequest request, HttpServletResponse response) throws PortalException{
        uiService.sendDeviceDetailsDump(req);
    }
    @RequestMapping(value = "/s/{urn}", method = RequestMethod.GET)
	public   ModelAndView fetchPayments(@PathVariable("urn") final String urn){
    	
    	BPI bpiRec = uiService.fetchBpiRec(urn);
    	if(bpiRec.getStatus_flg()!=null && bpiRec.getStatus_flg().equals(Constants.SUCCESS.charAt(0))) {
    		ModelAndView paymentsDoneViewData = new ModelAndView(Constants.CASHOUT_DONE_PAGE);
    		paymentsDoneViewData.addObject(Constants.BPI_DATA, CommonUtil.createJsonStrFromObj(bpiRec));
    		if(bpiRec.getH2h_generation_ts()!=null) {
    			paymentsDoneViewData.addObject(Constants.TRANSFER_DATE, 
    				CommonUtil.convertDateToformat(bpiRec.getH2h_generation_ts(), Constants.SHORT_DATE_RESP_FORMAT));
    		}else if(bpiRec.getH2h_response_ts()!=null) {
    			paymentsDoneViewData.addObject(Constants.TRANSFER_DATE, 
        				CommonUtil.convertDateToformat(bpiRec.getH2h_response_ts(), Constants.SHORT_DATE_RESP_FORMAT));
    		}else{
    			paymentsDoneViewData.addObject(Constants.TRANSFER_DATE,"");
    		}
    		ArrayList<PRT> prtRecs = uiService.fethPaymentRequests(urn);
    		paymentsDoneViewData.addObject(Constants.PRT_LIST, CommonUtil.createJsonStrFromObj(prtRecs));
    		paymentsDoneViewData.addObject(Constants.MERCHANT_DISPLAY,
    				CommonUtil.getMerchant_Name(bpiRec.getInstn_id()));
    		paymentsDoneViewData.addObject(Constants.IMAGE_URL, 
    				CommonUtil.fetchCloudinaryMerchImgURL(bpiRec.getInstn_id()));
    		
    		return paymentsDoneViewData;
    	}else{
    		return new ModelAndView(Constants.ERROR_404);
    	}
    	
	}
    
    @RequestMapping(value = "/" + Constants.INVOICE_PAY_SUCCESS, method = RequestMethod.POST)
	public   ModelAndView confirmInvoiceSuccessfulPayment(@ModelAttribute("SpringWeb")ConfirmPaymentVO confirmPaymentVo) {
		ModelAndView responseView=new ModelAndView(Constants.CONFIRM_SUCCESSFUL_PAY);
		responseView.addObject(Constants.AMOUNT,confirmPaymentVo.getAmount());
		responseView.addObject(Constants.INVOICE,confirmPaymentVo.getInvoice());
		responseView.addObject(Constants.MERCHANT_DISPLAY,confirmPaymentVo.getMerchant_display());
		responseView.addObject(Constants.MERCHANT_ID,confirmPaymentVo.getMerchant_id());
		responseView.addObject(Constants.PAYMENT_REFERENCE,confirmPaymentVo.getPayment_reference());
		responseView.addObject(Constants.QR_TYPE,Constants.QR_TYPE_VAL);
		responseView.addObject(Constants.REDIRECTION_ENABLED, false);
		responseView.addObject(Constants.AUTO_CLOSE_WIN, true);
		return responseView;
	}
	@RequestMapping(value = "/" + Constants.INVOICE_PAY_FAILED, method = RequestMethod.POST)
	public ModelAndView confirmInvoiceFailedPayment(@ModelAttribute("SpringWeb")ConfirmPaymentVO confirmPaymentVo){
		logger.info("received pay failed "+confirmPaymentVo.toString());
		ModelAndView responseView=new ModelAndView(Constants.CONFIRM_FAILED_PAY);
		responseView.addObject(Constants.INPUT,confirmPaymentVo);
		responseView.addObject(Constants.ADDNL_INFO,confirmPaymentVo.getAddnl_info());
		responseView.addObject(Constants.ERROR,confirmPaymentVo.getError());
		responseView.addObject(Constants.MERCHANT_ID,confirmPaymentVo.getMerchant_id());
		responseView.addObject(Constants.REDIRECTION_ENABLED, false);
		responseView.addObject(Constants.AUTO_CLOSE_WIN, true);
		return responseView;
	}
}

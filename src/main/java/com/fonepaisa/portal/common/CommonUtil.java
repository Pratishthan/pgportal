package com.fonepaisa.portal.common;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Security;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.log4j.Logger;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.hibernate.Hibernate;
import org.hibernate.Query;
import org.json.CDL;
import org.json.JSONException;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.controller.UIController;
import com.fonepaisa.fpportal.dto.Charge;
import com.fonepaisa.fpportal.dto.ChargesAATMADTO;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.dto.NotifierDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.BPIH;
import com.fonepaisa.portal.db.core.HolidayTable;
import com.fonepaisa.portal.db.core.IMT;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.db.core.TokenInformation;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.common.InquirePaymentAuthDetail;
import com.fonepaisa.portal.dto.process.AccountVerifyBatchProcessDTO;
import com.fonepaisa.portal.dto.process.AccountVerifyProcessRecordDTO;
import com.fonepaisa.portal.dto.process.AcctConfirmProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutRequest;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.handler.BaseBatchProcessHandler;
import com.ibm.icu.text.NumberFormat;
import com.opencsv.CSVWriter;



public class CommonUtil {
	static Logger log = Logger.getLogger(CommonUtil.class.getName());
	public static String getRRN(String date, String time, String stan) {
		String rrn = date + time.substring(0, Math.min(time.length(), 2)) + stan;
		return rrn;
	}

	public static boolean validateInput(String str,int length){
		return !(str == "" || str.trim().isEmpty() || str.length() > length
				|| Pattern.compile("[\"';,#]").matcher(str).find());
	}
	public static boolean validateBigString(String str,int length){
		return !(str == "" || str.trim().isEmpty() || str.length() > length
				|| Pattern.compile(Constants.INVALID_BSTR_STARTING_CHARACTER).matcher(str).find());
	}
	public static boolean ValidateMccCode(JSONArray mcc_code,String input_mccCode){
		log.info("mcc code is:"+input_mccCode);
		int flag=1;
		for(int i=0;i<mcc_code.size();i++){
			JSONObject ithMccData=(JSONObject) mcc_code.get(i);
			String x= (String) ithMccData.get("key");
			if(input_mccCode.equals(x)){
				flag=0;
				break;
			}
			else{
			}
		}
		if(flag == 1){
			log.info("Not Found");	
			return false;
		}
		else{
			log.info("Found");
			return true;
		}
	}

	public static String generateRRN() {
		JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		String stan = ""+(long)(Math.floor(Math.random() * 900000) + 100000);
		String rrn = date + time.substring(0, Math.min(time.length(), 2)) + stan;
		return rrn;
	}
	public static int getNumberOfDecimalPlaces(BigDecimal bigDecimal) {
		String string = bigDecimal.stripTrailingZeros().toPlainString();
		int index = string.indexOf(".");
		return index < 0 ? 0 : string.length() - index - 1;
	}

	public static Date getHighDate(){
		Date date = new Date();
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.SECOND, 59);
		cal.set(Calendar.MINUTE, 59);
		cal.set(Calendar.HOUR, 23);
		cal.set(Calendar.DAY_OF_MONTH, 31);
		cal.set(Calendar.MONTH, Calendar.DECEMBER);
		cal.set(Calendar.YEAR, 2099);
		return cal.getTime();
	}

	@SuppressWarnings("unchecked")
	public static String fetchPaymentMode(String addressType){
		JSONObject json = new JSONObject();
		json.put("A", "Debit Card");
		json.put("B", "Virtual Account");
		json.put("C", "Credit Card");
		json.put("D", "Debit Card");
		json.put("E", "fPEasy Wallet");
		json.put("H", "EMI");
		json.put("I", "IMPS");
		json.put("W", "fonePaisa Wallet");
		json.put("V", "fonePaisa Credit");
		json.put("N", "Netbanking");
		json.put("T", "Other Wallet");
		json.put("U", "UPI");
		json.put("M", "fonepaisa Merchant");
		json.put("S", "Cash");
		json.put("R", "Demand Draft");
		json.put("Q", "Cheque");
		json.put("P", "Prepaid Wallet");
		return (String) json.get(addressType);
	}
	@SuppressWarnings("unchecked")
	public static String fetchTransferType(String tranType){
		JSONObject json = new JSONObject();
		json.put("I", "IMPS");
		json.put("N", "NEFT");
		json.put("R", "RTGS");
		return (String) json.get(tranType);
	}
	public static Date setDateStart(Date date){
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		return cal.getTime(); 
	}
	public static Date setDateEnd(Date date){
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, 23);
		cal.set(Calendar.MINUTE, 59);
		cal.set(Calendar.SECOND, 59);
		return cal.getTime(); 
	}

	public static String formatNumberToIndianSystem(BigDecimal amount){
		NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("en", "in"));
		String formattedAmt   = format.format(amount);
		formattedAmt = formattedAmt.substring(2,formattedAmt.length());
		return formattedAmt;
	}

	public static String getFormattedDate(Date date,String format){
		SimpleDateFormat sdf = new SimpleDateFormat(format);
		return sdf.format(date);
	}

	public static void writemessage(CSVWriter writer,String msg) throws IOException{
		String[] entries = msg.split(" ");
		writer.writeNext(entries);
		writer.close();
	}
	public static boolean regexValidation(String str,String regex){
		Pattern p = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
		Matcher m = p.matcher(str.trim());
		return m.find();
	}
	public static boolean regexValidationCaseSensitive(String str,String regex){
		Pattern p = Pattern.compile(regex);
		Matcher m = p.matcher(str.trim());
		return m.find();
	}

	public static Boolean checkSchoolDomain(HttpServletRequest request) {
		System.out.println("Host"+request.getHeader("Host"));  //let this be sysout to see the host  
		try {
			PropertyUtil propertyUtil = new PropertyUtil();
			String School_domain_name = propertyUtil.getPortalProperty(Constants.SCHOOL_DOMAIN_NAME);
			if(School_domain_name!="" && School_domain_name!=null){
				if(request.getHeader("Host").toString().contains(School_domain_name)){
					return true;
				}else{
					return false ;
				}
			}else{
				return false;
			}
		} catch (PortalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		} 
	}


	public static String parseStringAndAddQuotesForInQuery(String reqStr){
		String resp     = "";
		String[] strArr =  reqStr.split(Pattern.quote(","));
		for(int i=0;i<strArr.length;i++){
			resp       += "'";
			resp       += strArr[i]+"'";
			if(i<strArr.length-1){
				resp       += ",";	
			}
		}
		return resp;
	}
	public static JSONArray readJsonArrayString(String jsonString) throws ParseException {
		JSONParser parser = new JSONParser();
		JSONArray outJson = new JSONArray();
		Object obj = parser.parse(jsonString);
		outJson = (JSONArray) obj;
		return outJson;
	}

	public static String decimalString(double amt) {
		DecimalFormat df2 = new DecimalFormat("##################0.00");
		return df2.format(amt);

	}



	public static String bytesToHexString(byte[] bytes) {
		StringBuilder sb = new StringBuilder(bytes.length * 2);

		Formatter formatter = new Formatter(sb);
		for (byte b : bytes) {
			formatter.format("%02x", b);
		}
		formatter.close();
		return sb.toString();
	}

	public static PrivateKey loadPrivatePublicKeys(String inpPrivateKey) throws IOException {
		PrivateKey privateKey;
		String privateKeyStr = inpPrivateKey;

		Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
		@SuppressWarnings("resource")
		PEMParser parser = new PEMParser(new StringReader(privateKeyStr));
		PEMKeyPair pemPair = (PEMKeyPair) parser.readObject();
		KeyPair keyPair = new JcaPEMKeyConverter().setProvider("BC").getKeyPair(pemPair);
		privateKey = keyPair.getPrivate();
		return privateKey;
	}

	public String processFile(String fileLocation, MultipartFile multipartFile) throws IOException {
		File fileLoc = new File(fileLocation);
		File[] listOfFiles = fileLoc.listFiles();
		for (File file : listOfFiles) {
			if (file.isFile()) {
				if (file.getName().contains(".json")) {
					String fileName = file.getName();
					synchronized (this) {
						FileWriter fw = new FileWriter(fileLocation + fileName, true);
						fw.write("add a line \n");
						fw.close();
					}
				}
			}
		}
		return fileLocation;
	}

	public static String getStringValueFromJson(JSONObject responseJson, String key) {
		String value = (String)responseJson.get(key);
		if (value == null){
			value="";
		}
		return value;
	}

	public static double getDoubleValueFromJson(JSONObject responseJson,
			String key) {
		String value = (String)responseJson.get(key);
		if (value == null || value.isEmpty()==true){
			value="0.0";
		}
		return Double.parseDouble(value);
	}
	@SuppressWarnings("unchecked")
	public static JSONObject getDateTime() {
		JSONObject dateTime = new JSONObject();
		Date date = new Date();
		SimpleDateFormat df = new SimpleDateFormat(Constants.DATE_FORMAT);
		SimpleDateFormat tf = new SimpleDateFormat(Constants.TIME_FORMAT);
		String formattedDate = df.format(date);
		String formattedTime = tf.format(date);

		dateTime.put(Constants.DATE, formattedDate);
		dateTime.put(Constants.TIME, formattedTime);
		return dateTime;
	}
	@SuppressWarnings({ "unchecked", "unused" })
	public static JSONObject addValueToJsonObject(JSONObject inpJson, String inpKey,String inpValue) throws ParseException {
		String value=null;
		String [] keylevels=inpKey.split("\\.");

		if (keylevels == null || keylevels.length ==1 ){
			inpJson.put(inpKey,inpValue);           
		}
		else {
			int i=0;
			JSONObject tmpJson=inpJson;
			JSONObject tmp1Json=null;

			for (String key : keylevels){
				i++;
				if ( i== keylevels.length) {
					tmpJson.put(key, inpValue);
				}
				else{
					tmp1Json=(JSONObject)tmpJson.get((String)key);
					if (tmp1Json != null){          
						tmpJson=tmp1Json;
					}
					else {
						tmp1Json = new JSONObject();
						tmpJson.put(key, tmp1Json);
						tmpJson=tmp1Json;
					}
				}   
			}   
		}
		return inpJson;
	}
	public static String getValueFromJSONObject(JSONObject inputData,String key){
		String value=null;

		try {

			JSONObject locInputData=inputData;
			String [] keylevels=key.split("\\.");
			if (keylevels == null || keylevels.length ==1 ){
				if(locInputData.containsKey(key)){
					value = locInputData.get(key).toString();
				}else{
					value = "";
				}
			}
			else {
				for (int i=0;i<keylevels.length;i++){   
					if (locInputData.containsKey(keylevels[i])) {
						if ((i+1)==keylevels.length) {
							if(locInputData.containsKey(keylevels[i])){
								value = locInputData.get(keylevels[i]).toString();
							}
							else{
								value = "";
							}
						}
						else {
							/*
							 * check to see if the key is a number
							 * if yes then parse it as a json array
							 */
							if(keylevels[i+1].matches("\\d+")){
								JSONArray tmp_data = (JSONArray)locInputData.get(keylevels[i]);
								if (tmp_data != null){
									int tmp_key = Integer.parseInt(keylevels[i+1]);
									JSONObject tmpInputData = (JSONObject) tmp_data.get(tmp_key);
									locInputData = tmpInputData;
									i++;
								}
								else {
									 return "";
								}	



							}
							else if(keylevels[i+1].matches("#")){
								String tmp_json = (String)locInputData.get(keylevels[i++]);
								//System.out.println(tmp_json);
								JSONParser parser = new JSONParser();
								JSONObject tmpInputData = new JSONObject();
								Object obj = new Object();
								try {
									obj = parser.parse(tmp_json);
								} catch (ParseException e) {
									e.printStackTrace();
								}      
								tmpInputData = (JSONObject) obj;
								locInputData = tmpInputData;
							}
							else{
								JSONObject tmpInputData=(JSONObject)locInputData.get(keylevels[i]);
								locInputData=tmpInputData;
							}
						}
					}
					else {
						return "";
					}
				}   
			}
		}
		catch(Exception e){
			value="";
			log.info("Unable to fetch data for "+key);
		}
		return value;
	}
	public static boolean uploadImg(File toUpload,String mer_id) throws PortalException, JSONException{
		PropertyUtil prop = new PropertyUtil();
		org.json.JSONObject cloudObj = prop.getCloudinaryKeys();
		Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
				"cloud_name", (String)cloudObj.get(Constants.CLOUD_NAME),
				"api_key", (String)cloudObj.get(Constants.CLOUD_API_KEY),
				"api_secret", (String)cloudObj.get(Constants.CLOUD_API_SECRET)));
		String b ="";
		/*try {
            byte[] a =HashGenerator.generateHash(mer_id.getBytes(), "SHA1");
            b = CommonUtil.bytesToHexString(a);
        } catch (NoSuchAlgorithmException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }*/
		b=String.valueOf(mer_id.hashCode());
		Map uploadResult=null;
		try {
			uploadResult = cloudinary.uploader().upload(toUpload, ObjectUtils.asMap(
					"public_id",b,
					"invalidate","true",
					"tags","mer_id,"+b+""
					));
			return true;
		} catch (IOException e) {
			// TODO Auto-generated catch block
			return false;
		}
	}

	public static String fetchCloudinaryMerchImgURL(String merchID){
		try {
			PropertyUtil propertyUtil = new PropertyUtil();
			String img_url 			  = propertyUtil.getPortalProperty(com.fonepaisa.portal.common.Constants.GODADDY_IMAGE_URL);
			String merchIdWE		  = System.getenv("ENVIRONMENT")+ merchID; 
			img_url					  += merchIdWE.hashCode() + ".png";
			return img_url;
		} catch (PortalException e) {
			e.printStackTrace();
			return "";
		}
	}
	public static File multipartToFile(MultipartFile multipart) throws IllegalStateException, IOException 
	{
		File convFile = new File( multipart.getOriginalFilename());
		multipart.transferTo(convFile);
		return convFile;
	}


	public static String getAmtInWords(Double amt ){
		String amt_str = decimalString(amt);
		String units[] 		= {"","one ","two ","three ","four ","five ","six ","seven ","eight ","nine ","ten ","eleven ","twelve ","thirteen ","fourteen ","fifteen ","sixteen ","seventeen ","eighteen ","nineteen"};
		String tens[] 		= {"","ten ","twenty ","thirty ","forty ","fifty ","sixty ","seventy ","eighty ","ninety "};
		String position[]   = {"hundred ","thousand ","lakh ","crore ","paisa ","rupee(s) "};
		String numArr[]		= amt_str.split(Pattern.quote("."));
		String intData[]    = numArr[0].split("");
		int decNum;	
		String decData[] 	= {"0"} ;
		if(numArr.length == 1){
			decNum   = 0;
			decData[0] = "0";
		}else{
			decNum   = Integer.parseInt(numArr[1]);
			decData  = numArr[1].split("");
		}
		String amtIn		= "";
		for(int i = intData.length-1 ,j=0; i >= 0 ; i--,j++){
			if(i==0){
				amtIn += units[Integer.parseInt(intData[j])];
			}else if(i==1){
				if(intData[j].equals("1")){
					int amount = Integer.parseInt(intData[j] + intData[j+1]);
					amtIn += units[amount];
					break;
				}else{
					amtIn += tens[Integer.parseInt(intData[j])];
				}
			}else if( i==2){
				if(!intData[j].equals("0")){
					amtIn += units[Integer.parseInt(intData[j])]+position[0];
				}
			}else if(i==3){

				amtIn += units[Integer.parseInt(intData[j])]+position[1];
			}else if(i==4){
				if(intData[j].equals("1")){
					int amount  = Integer.parseInt(intData[j] + intData[j+1]);
					amtIn += units[amount]+position[1];
					i--;j++;
				}else if ((intData[j]+intData[j+1]).equals("00")){
					i--;j++;
				}else{
					amtIn += tens[Integer.parseInt(intData[j])];
				}
			}else if (i==5){
				amtIn += units[Integer.parseInt(intData[j])]+position[2];
			}else if(i==6){
				if(intData[j].equals("1")){
					int amount = Integer.parseInt(intData[j] + intData[j+1]);
					amtIn += units[amount]+position[2];
					i--;j++;
				}else if ((intData[j]+intData[j+1]).equals("00")){
					i--;j++;
				}else{
					amtIn += tens[Integer.parseInt(intData[j])];
				}
			}else if (i==7){
				amtIn += units[Integer.parseInt(intData[j])]+position[3];
			}else if(i==8){
				if(intData[j].equals("1")){
					int amount = Integer.parseInt(intData[j] + intData[j+1]);
					amtIn += units[amount]+position[1];
					i--;j++;
				}else if ((intData[j]+intData[j+1]).equals("00")){
					i--;j++;
				}else{
					amtIn += tens[Integer.parseInt(intData[j])];
				}
			}
		}
		amtIn += position[5];
		if(decNum == 0 ){
			amtIn += "";
		}else if(decData.length == 1){
			amtIn += tens[Integer.parseInt(decData[0])] +  position[4]; 
		}else {
			if(decData[0].equals("1")){
				int amount = Integer.parseInt(decData[0] + decData[1]);
				amtIn += units[amount] +  position[4];
			}else{
				amtIn += tens[Integer.parseInt(decData[0])];
				amtIn += units[Integer.parseInt(decData[1])]+  position[4];
			}
		}
		return amtIn.substring(0, 1).toUpperCase() + amtIn.substring(1);
	}

	public static String getStateCodes(String stateName){
		System.out.println("state name "+stateName);
		if(stateName == null || stateName.isEmpty()){
			return "";
		}
		HashMap<String,String> hm = new HashMap<String,String>();
		hm.put("andaman and nicobar islands","AN");
		hm.put("andhra pradesh","AP");
		hm.put("arunachal pradesh","AR");
		hm.put("assam","AS");
		hm.put("bihar","BR");
		hm.put("chandigarh","CH");
		hm.put("chhattisgarh","CT");
		hm.put("dadra and nagar haveli","DN");
		hm.put("daman and diu","DD");
		hm.put("delhi","DL");
		hm.put("goa","GA");
		hm.put("gujarat","GJ");
		hm.put("haryana","HR");
		hm.put("himachal pradesh","HP");
		hm.put("jammu and kashmir","JK");
		hm.put("jharkhand","JH");
		hm.put("karnataka","KA");
		hm.put("kerala","KL");
		hm.put("lakshadweep","LD");
		hm.put("madhya pradesh","MP");
		hm.put("maharashtra","MH");
		hm.put("manipur","MN");
		hm.put("meghalaya","ML");
		hm.put("mizoram","MZ");
		hm.put("nagaland","NL");
		hm.put("odisha","OR");
		hm.put("puducherry","PY");
		hm.put("punjab","PB");
		hm.put("rajasthan","RJ");
		hm.put("sikkim","SK");
		hm.put("tamil nadu","TN");
		hm.put("telangana","TG");
		hm.put("tripura","TR");
		hm.put("uttar pradesh","UP");
		hm.put("uttarakhand","UT");
		hm.put("uttaranchal","UT");
		hm.put("west bengal","WB");

		try{
			String state = hm.get(stateName.toLowerCase());
			if(state == null){
				return "";
			}
			return state; 
		}catch(Exception e){
			return "";
		}

	}
	public static ProcessPaymentVO createProcessPaymentVO(PRT request) throws GeneralSecurityException, IOException, PortalException{

		ProcessPaymentVO processPaymentVo = new ProcessPaymentVO();
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);

		processPaymentVo.setDate(date);
		processPaymentVo.setTime(time);
		processPaymentVo.setStan(stan.toString());
		processPaymentVo.setRRN(CommonUtil.getRRN(date,time,stan.toString()));

		processPaymentVo.setMsgType(AATMAConstants.REQUEST);
		processPaymentVo.setTxnType(request.getTxn_type()); 
		processPaymentVo.setEventId(request.getEvent_id());
		processPaymentVo.setInstnId(request.getInstn_id()); 
		processPaymentVo.setAcquiringDevice(request.getAcquiring_device());
		processPaymentVo.setOrigDeviceId(request.getOrig_device_id());
		processPaymentVo.setOrigDeviceType(request.getOrig_device_type());
		processPaymentVo.setTransferAmt(request.getTransfer_amount().doubleValue());
		if(request.getNote() != null){
			processPaymentVo.setNote(request.getNote());
		}

		if(request.getFee() != null){
			processPaymentVo.setFee(request.getFee().doubleValue());
		}
		if(request.getTotal()!=null){
			processPaymentVo.setTotal(request.getTotal().doubleValue());
		}
		processPaymentVo.setReference(request.getReference());

		processPaymentVo.setPayeeList(new ArrayList<PayeeDetailsVO>());
		PayeeDetailsVO payee = new PayeeDetailsVO();
		payee.setAddressType(request.getPayee_address_type()); 
		payee.setAddress(request.getPayee_address());
		payee.setAmt(request.getPayee_amt().doubleValue());
		payee.setAddnl_info(request.getPayee_addnl_info());
		payee.setInstnId(request.getPayee_instn_id());
		processPaymentVo.getPayeeList().add(payee);

		processPaymentVo.setPayerList(new ArrayList<PayerDetailsVO>());
		PayerDetailsVO payer  = new PayerDetailsVO();
		payer.setInstnId(request.getPayer_instn_id()); 
		payer.setAddressType(request.getPayer_address_type()); 
		payer.setAddress(request.getPayer_address());
		if(request.getPayer_pg_id()!=null){
			payer.setPgId(request.getPayer_pg_id());
		}
		if(request.getPayer_pg_reference()!=null){
			payer.setPgReference(request.getPayer_pg_reference());
		}
		if(request.getPayer_amt() != null){
			payer.setAmt(request.getPayer_amt().doubleValue());
		}
		if(request.getPayer_fee() != null){
			payer.setFee(request.getPayer_fee().doubleValue());
		}
		if(request.getPayer_tran_amt() != null){
			payer.setTran_amt(request.getPayer_tran_amt().doubleValue());
		}
		processPaymentVo.getPayerList().add(payer);
		return processPaymentVo;
	}

	public static CashoutRequest CashOutRequestsValidations(CashoutRequest indiv_request) throws PortalException{
		if(indiv_request.getIfsc_code() == null || indiv_request.getIfsc_code().trim().isEmpty() || !indiv_request.getIfsc_code().matches(Constants.IFSC_CODE_FORMAT)){
			throw new PortalException(PortalException.INVALID_IFSC_CODE);
		}
		if(!(indiv_request.getTransfer_type() == null || indiv_request.getTransfer_type().isEmpty())){
			if(!indiv_request.getTransfer_type().matches(Constants.NEFT+Constants.PIPE_DELIM+Constants.IMPS+Constants.PIPE_DELIM)){
				throw new PortalException(PortalException.INVALID_TRANSFER_TYPE);
			}
		}else{
			indiv_request.setTransfer_type(AATMAConstants.TRANSFER_TYPE_IMPS.toString());
		}
		if(indiv_request.getAcct_number() == null || indiv_request.getAcct_number().trim().isEmpty() || !indiv_request.getAcct_number().matches("[A-Z 0-9]{1,24}")){
			throw new PortalException(PortalException.INVALID_ACCOUNT_NUMBER);
		}
		if(indiv_request.getAcct_name() == null || indiv_request.getAcct_name().trim().isEmpty() || CommonUtil.regexValidation(indiv_request.getAcct_name(),Constants.INVALID_ACC_NAME) ||indiv_request.getAcct_name().length()>TypeConstants.ACCOUNT_NAME_LENGTH){
			throw new PortalException(PortalException.INVALID_ACCOUNT_NAME);
		}
		if(indiv_request.getAmount()==null){
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		if(indiv_request.getAmount().floatValue() < 0.0f){
			throw new PortalException(PortalException.NEGATIVE_AMMOUNT);
		}
		if(CommonUtil.getNumberOfDecimalPlaces(indiv_request.getAmount()) > 2){
			throw new PortalException(PortalException.ALLOWED_TWO_DECIMAL);
		}
		if(indiv_request.getAmount().longValue() > 9999999999999999l){
			throw new PortalException(PortalException.MAX_AMT);
		}
		if(indiv_request.getRequest_id() != null && !indiv_request.getRequest_id().isEmpty()){
			if(!CommonUtil.validateInput(indiv_request.getRequest_id(),TypeConstants.REQ_ID_LENGTH )){
				throw new PortalException(PortalException.REQEST_ID_INVALID);
			}
		}else{
			indiv_request.setRequest_id(((new Double(Math.random()).toString()+(new Double(System.currentTimeMillis())).toString())).substring(5).replace('.', 'T'));
		}
		return indiv_request;
	}
	public static ChargesAATMADTO fetch_charge_object(PRT request){
		ChargesAATMADTO chargesAATMADTO = new ChargesAATMADTO();
		chargesAATMADTO.setDevice_id(AATMAConstants.PORTAL_DEVICE_TYPE);
		chargesAATMADTO.setInstn_id(request.getPayer_address());
		chargesAATMADTO.setEvent_id(AATMAConstants.CASHOUT);
		chargesAATMADTO.setCalc_src(request.getTxn_type());
		chargesAATMADTO.setAmt(request.getTransfer_amount().toString());
		chargesAATMADTO.setMsg_hash("");
		chargesAATMADTO.setUser_id(request.getUser_id());
		log.debug("charges calculation request"+chargesAATMADTO);
		return chargesAATMADTO;
	}
	public static String getEnvironment(){
		String environment = System.getenv("ENVIRONMENT");
		if(environment == null){
			environment = "";
		}
		return environment;
	}
	public static PRT calculate_charges(ChargesAATMADTO chargesAATMADTO,PRT payment_request) {
		if(chargesAATMADTO.getResponce_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS) && 
				chargesAATMADTO.getCharges_list() != null && chargesAATMADTO.getCharges_list().size() > 0){
			Charge charge = chargesAATMADTO.getCharges_list().get(AATMAConstants.INDEX_FIRST);
			BigDecimal fee = charge.getCalc_amt();
			BigDecimal total_payer_amt = payment_request.getTransfer_amount().add(fee);
			payment_request.setFee(fee);
			payment_request.setTotal(total_payer_amt);
			payment_request.setPayer_fee(fee);
			payment_request.setPayer_tran_amt(payment_request.getTransfer_amount());
			payment_request.setPayer_amt(total_payer_amt);
		}else{
			BigDecimal fee = new BigDecimal(0.00);
			BigDecimal tax_amt = new BigDecimal(0.00);
			BigDecimal total_payer_amt = payment_request.getTransfer_amount().add(fee);
			payment_request.setFee(fee);
			payment_request.setTax_amt(tax_amt);
			payment_request.setTotal(total_payer_amt);
			payment_request.setPayer_amt(total_payer_amt);
			payment_request.setPayer_fee(fee);
			payment_request.setPayer_tran_amt(total_payer_amt);
		}
		return payment_request;
	}
	public static boolean validateMultipleEmail(String email, int emailLength) {
		if(!CommonUtil.isSet(email)) {
			return false;
		}
		if(email.length() > emailLength){
			return false;
		}
		if(!regexValidation(email, Constants.MUTIPLE_EMAIL_REGEX)){
			return false;
		}
		return true;
	}
	public static boolean validateEmail(String email, int emailLength) {
		if(!CommonUtil.isSet(email)) {
			return false;
		}
		if(email.length() > emailLength){
			return false;
		}
		if(!regexValidation(email, Constants.EMAIL_REGEX)){
			return false;
		}
		return true;
	}
	public static boolean validateMobile(String mobile){
		if(!CommonUtil.isSet(mobile)) {
			return false;
		}
		if(mobile.length() != TypeConstants.MOBILE_NO_LENGTH){
			return false;
		}
		if(!Pattern.compile("[5-9][0-9]{9}").matcher(mobile).find()){
			return false;
		}
		return true;
	}
	public static boolean validatePanNum(String pan, int panNoLength){
		if(pan == null) {
			return false;
		}
		if(pan.length() > panNoLength){
			return false;
		}
		if(!Pattern.compile("[A-z]{5}[0-9]{4}[A-z]{1}").matcher(pan).find()){
			return false;
		}
		return true;
	}
	public static boolean validateNum(String num, int NumLength){
		if(num == null) {
			return false;
		}
		if(num.length() > NumLength){
			return false;
		}
		if(regexValidation(num, Constants.INVALID_NUMBER_REGEX)){
			return false;
		}
		return true;
	}
	public static boolean validateAlphaChar(String str, int StrLength){
		if(str == null) {
			return false;
		}
		if(str.length() > StrLength){
			return false; 
		}
		if(!Pattern.compile("[a-zA-Z]+").matcher(str).find()){
			return false;
		}
		return true;
	}

	public static String generateId(int length){
		Calendar cal = Calendar.getInstance();
		String year = ""+cal.get(Calendar.YEAR);
		if(length<12){
			log.error("invalid length so generating just a random number without date time");
			return generateRandomString(length);
		}else{
			return  ""+year.substring(2,4)+(cal.get(Calendar.MONTH)+1)+
					cal.get(Calendar.DATE)+cal.get(Calendar.HOUR_OF_DAY)+cal.get(Calendar.MINUTE)+
					cal.get(Calendar.SECOND)+generateRandomString(length-12);
		}
	}
	public static String generateRandomString(int length){
		String arr[] = {"A","B","C","D","E","F","G","H","I","J","K",
				"L","M","N","O","P","Q","R","S","T","U","V","W","X","Y","Z",
				"1","2","3","4","5","6","7","8","9","0"};
		String random_num = "";
		for(int i=0;i<length;i++){
			random_num += arr[(int)(Math.round(Math.random()*35))];
		}
		return random_num;
	}

	public static String genrateRandomNumberString(int length){
		return ""+(long)(Math.floor(Math.random() * 9 *Math.pow(10, length-1)) + Math.pow(10, length-1));
	}
	public static boolean validate_mime_type_of_file(ArrayList<Reference_Data_Table> reference_data_list, String contentType) {
		JSONParser parser = new JSONParser(); 
		for(Reference_Data_Table reference_data:reference_data_list){
			try {
				Clob clob =	reference_data.getReference_value();
				log.info(clob);
				String doc_mime_type = clob.getSubString(1, (int) clob.length());
				log.info(doc_mime_type);
				JSONArray json_array =  (JSONArray) parser.parse(doc_mime_type);
				log.info(json_array);
				for(int i=0;i<json_array.size();i++){
					log.info(json_array.get(i).toString() +"--------"+contentType);
					if(json_array.get(i).toString().equals(contentType)){
						return true;
					}
				}
			} catch (ParseException | SQLException e) {
				e.printStackTrace();
				log.info("Some error has occured");
			}
		}
		return false;
	}

	public static JSONObject createJsonObjFromObj(Object message){
		try {
			String json_str 	= "";
			if(message instanceof String) {
				json_str 	= (String) message;
			}else {
				ObjectMapper mapper = new ObjectMapper();
				json_str 	= mapper.writeValueAsString(message);				
			}
			JSONObject json 	= new JSONObject();
			JSONParser parser   = new JSONParser();
			json = (JSONObject) parser.parse(json_str);
			return json;
		} catch (ParseException e) {
			e.printStackTrace();
			return null;
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			return null;
		}
	}

	public static JSONArray createJsonArrFromObj(Object message){
		try {
			String json_str 	= "";
			if(message instanceof String) {
				json_str 	= (String) message;
			}else {
				ObjectMapper mapper = new ObjectMapper();
				json_str 	= mapper.writeValueAsString(message);				
			}
			JSONArray json 		= new JSONArray();

			JSONParser parser   = new JSONParser();
			json = (JSONArray) parser.parse(json_str);
			return json;
		} catch (ParseException e) {
			e.printStackTrace();
			return null;
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			return null;
		}
	}
	
    public static JSONArray createJsonArrFromArrList(Object message){
        try {
            ObjectMapper mapper = new ObjectMapper();
            String json_str     = mapper.writeValueAsString(message);
            JSONArray json     = new JSONArray();
            JSONParser parser   = new JSONParser();
            json = (JSONArray) parser.parse(json_str);
            return json;
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }
	@SuppressWarnings("unchecked")
	public static Boolean sendToNotificationServer(JSONObject jsonData,
			JSONArray notifCoordinates, String notifId, String contextId) {
		try{
			JSONArray dataArr = new JSONArray();
			dataArr.add(jsonData);
			NotifierDTO notifier = new NotifierDTO();
			notifier.setData(dataArr.toJSONString());
			notifier.setId(notifId);
			notifier.setContext_id(contextId);
			notifier.setCoordinates(notifCoordinates);
			JSONArray notify = new JSONArray();
			notify.add("notify");
			notify.add(createJsonObjFromObj(notifier));
			log.info("notification data to be sent "+notify.toString());
			JSONArray jsonarr_returned = (JSONArray)UIService.SendToNotificationServer(notify.toJSONString());
			JSONObject json_data_ret = (JSONObject) jsonarr_returned.get(1);
			String respCode = (String)json_data_ret.get("resp_code");
			if(respCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				return true;
			}else{
				log.error("informing notifier failed with following data "+jsonarr_returned.toString());
				return false;
			}
		}catch(PortalException e){
			log.error(LoggerUtil.getStackTrace(e));
			return false;
		}
	}
	
	public static void sendNotification(JSONObject jsonData, String event_id, String email, String mobile,
			String context, PortalSession portalSession) {
		try {
			JSONArray notifCoordinates = new JSONArray();
			if (CommonUtil.isSet(email)) {
				NotifierCoordinateDTO emailCoordinate = new NotifierCoordinateDTO();
				emailCoordinate.setType("E");
				emailCoordinate.setId_1(email);
				notifCoordinates.add(emailCoordinate);
			}
			if (CommonUtil.isSet(mobile)) {
				NotifierCoordinateDTO mobileCoordinate = new NotifierCoordinateDTO();
				mobileCoordinate.setType("M");
				mobileCoordinate.setId_1(mobile);
				notifCoordinates.add(mobileCoordinate);
			}

			log.debug("sendNotification, sending notification for " + event_id + ", coordinates : " + notifCoordinates);
			CommonUtil.asyncSendToNotificationServer(jsonData, notifCoordinates, event_id, context);
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
		}
	}
	
	@Async("NotifierExecutor")
	public static void asyncSendToNotificationServer(JSONObject jsonData,
			JSONArray notifCoordinates,String notifId , String contextId) {
		Boolean status = sendToNotificationServer(jsonData, notifCoordinates, notifId, contextId);
		if(status){
			log.info("successfully informed to notifier");
		}else{
			log.error("failed to notify");
		}
	}
	@Async("NotifierExecutor")
	public static void asyncSendOperationEmail(JSONObject jsonData,
			String notifId) {
		Boolean status = sendOperationsEmail(jsonData, notifId);
		if(status){
			log.info("successfully informed to notifier");
		}else{
			log.error("failed to notify");
		}
	}
	public static boolean validatePassword(String password) {
		boolean hasUppercase = !password.equals(password.toLowerCase());
		boolean hasLowercase = !password.equals(password.toUpperCase());
		boolean isAtLeast7   = password.length() >= 7;//Checks for at least 8 characters
		boolean hasSpecial   = !password.matches("[A-Za-z0-9 ]*");//Checks at least one char is not alpha numeric
		boolean hasNumeric   = password.matches(".*\\d+.*");//Checks at least one char is not alpha numeric
		log.debug("uppercase"+hasUppercase+"hasLowerCase"+hasLowercase+"isAtLeast7"+isAtLeast7+"special characters"+hasSpecial+"has numeric"+hasNumeric);
		if (hasUppercase && hasLowercase && isAtLeast7 &&hasSpecial&&hasNumeric){
			return true;
		}
		return false;
	}
	public static boolean isSet(String inp){
		if (inp == null || inp.isEmpty()==true){
			return false;
		}
		return true;
	}
	public static boolean containsProhibitedCharacters(String fieldValue){
		return Pattern.compile(Constants.CHECK_FIELD_PATTERN).matcher(fieldValue).find();
	}

	public static String validateMandatoryInput(String str, int length, String exceptionCode ) throws PortalException{
		str = trim(str);
		if(!CommonUtil.isSet(str)){
			throw new PortalException(exceptionCode);
		}
		else{
			if(!CommonUtil.validateInput(str,length)){
				throw new PortalException(exceptionCode);
			}
		}
		return str;
	}
	
	public static String validateNonMandatoryInput(String str, int length, String exceptionCode ) throws PortalException{
		str = trim(str);
		if(CommonUtil.isSet(str)){
			if(!CommonUtil.validateInput(str,length)){
				throw new PortalException(exceptionCode);
			}
		}
		return str;
	}
	
	public static String validateMandatoryMobile(String mobileNo, String exceptionCode) throws PortalException{
		mobileNo = trim(mobileNo);
		if(!CommonUtil.isSet(mobileNo)){
			throw new PortalException(exceptionCode);
		}
		else{
			if(!CommonUtil.validateMobile(mobileNo)){
				throw new PortalException(exceptionCode);
			}
		}
		return mobileNo;
	}

	public static String validateNonMandatoryBigString(String str, int length, String exceptionCode ) throws PortalException{
		str = trim(str);
		if(CommonUtil.isSet(str)){
			if(!CommonUtil.validateBigString(str,length)){
				throw new PortalException(exceptionCode);
			}
		}
		return str;
	}
	public static String validateNonMandatoryEmail(String email, int emailLength, String exceptionCode) throws PortalException{
		email = trim(email);
		if(CommonUtil.isSet(email)){
			if(!CommonUtil.validateEmail(email,emailLength)){
				throw new PortalException(exceptionCode);
			}
		}
		return email;
	}
	public static String validateNonMandatoryAlphaChar(String str, int length, String exceptionCode) throws PortalException{
		str = trim(str);
		if(CommonUtil.isSet(str)){
			if(!CommonUtil.validateAlphaChar(str,length)){
				throw new PortalException(exceptionCode);
			}
		}
		return str;
	}
	public static String validateNonMandatoryNum(String num, int length, String exceptionCode) throws PortalException{
		num = trim(num);
		if(CommonUtil.isSet(num)){
			if(!CommonUtil.validateNum(num,length)){
				throw new PortalException(exceptionCode);
			}
		}
		return num;
	}
	public static String validateNonMandatoryPanNum(String panNum, int panNumLength, String exceptionCode) throws PortalException{
		panNum = trim(panNum);
		if(CommonUtil.isSet(panNum)){
			if(!CommonUtil.validatePanNum(panNum,panNumLength)){
				throw new PortalException(exceptionCode);
			}
		}
		return panNum;
	}
	
	public static String rTrim(String str) {
	    return StringUtils.stripEnd(str, " ");
	}
	
	public static String trim(String str) {
		if (null == str) {
			return null;
		}
		
	    return str.trim();
	}

	public static String lTrim(String str) {
	    return StringUtils.stripStart(str, /*stripChars*/" ");
	}
	public static void validateYesNoInput(Character device_disable_flag,
			String exceptionCode)  throws PortalException{
		if(device_disable_flag == null){
			throw new PortalException(exceptionCode);
		}else{
			if(!(device_disable_flag == Constants.N  ||  device_disable_flag  == Constants.Y)){
				throw new PortalException(exceptionCode);
			}
		}
	}
	/*	public static String getStan() {
		Session session =  HibernateUtil.getSessionFactory().openSession();
		long nextVal=0L;
		Query query= session.createSQLQuery("select PORTAL_STAN.nextval as num from dual").addScalar("num", StandardBasicTypes.BIG_INTEGER);
		nextVal = ((BigInteger) query.uniqueResult()).longValue();
		session.close();

		return String.format("%06d",nextVal);
	}*/


	public static java.sql.Date getSqlDate(String date) throws java.text.ParseException{

		SimpleDateFormat sdf1 = new SimpleDateFormat("dd-MM-yyyy HH:mm:SS");
		java.util.Date javadate;
		javadate = sdf1.parse(date);
		java.sql.Date sqlDate = new java.sql.Date(javadate.getTime());
		return sqlDate;
	}
	public static java.sql.Date getCustomSqlDate(String format,String date) throws java.text.ParseException{

		SimpleDateFormat sdf1 = new SimpleDateFormat(format);
		java.util.Date javadate;
		javadate = sdf1.parse(date);
		java.sql.Date sqlDate = new java.sql.Date(javadate.getTime());
		return sqlDate;
	}


	public static boolean isInvalidPositiveAmount(double amount){

		if (amount > 99999999.99) {

			return true;
		}
		if ( amount <= 0.0) {
			return true;
		}

		DecimalFormat twoPlaces = new DecimalFormat("0.00");
		String doubleString=twoPlaces.format(amount);
		if (amount== Double.parseDouble(doubleString)){
			return false;
		}
		else {
			return true;
		}

	}

	public static boolean isInvalidZeroAmount(double amount){
		if (amount > 99999999.99) {

			return true;
		}
		DecimalFormat twoPlaces = new DecimalFormat("0.00");
		String doubleString=twoPlaces.format(amount);
		if (amount== Double.parseDouble(doubleString)){
			return false;
		}
		else {
			return true;
		}

	}




	public static String appendHash(String hashMsg, String input) {
		if (input != null && input.isEmpty() == false){
			hashMsg+=input+Constants.HASH_DELIMITER;
		}
		else {
			hashMsg+=Constants.HASH_DELIMITER;
			
		}
		return hashMsg;
	}
	public static boolean contains(JSONObject input, String key, String search){
		try {

			if (((String)input.get(key)).matches(search) == true){
				return true;
			}

		}
		catch (Exception e){
			return false;
		}
		return false;
	}
	public static String convertDateFromDbToInputDateFormat(String inpDate) throws java.text.ParseException {
		//create SimpleDateFormat object with source string date format
		SimpleDateFormat sdfSource = new SimpleDateFormat(Constants.DB_DATE_FORMAT);

		//parse the string into Date object
		Date date = sdfSource.parse(inpDate);

		//create SimpleDateFormat object with desired date format
		SimpleDateFormat sdfDestination = new SimpleDateFormat(Constants.INPUT_DATE_FORMAT);

		//parse the date into another format
		return  sdfDestination.format(date);

	}

	public static String convertDateFromInputToDbDateFormat(String inpDate) throws PortalException  {
		//create SimpleDateFormat object with source string date format
		SimpleDateFormat sdfSource = new SimpleDateFormat(Constants.INPUT_DATE_FORMAT);

		//parse the string into Date object
		Date date;
		try {
			date = sdfSource.parse(inpDate);
		} catch (java.text.ParseException e) {
			throw new PortalException(PortalException.INVALID_DATE_FORMAT);
		}

		//create SimpleDateFormat object with desired date format
		SimpleDateFormat sdfDestination = new SimpleDateFormat(Constants.DB_DATE_FORMAT);

		//parse the date into another format
		return  sdfDestination.format(date);

	}
	public static void validateInputDateFormat(String inpDate) throws java.text.ParseException {
		//create SimpleDateFormat object with source string date format
		SimpleDateFormat sdfSource = new SimpleDateFormat(Constants.INPUT_DATE_FORMAT);

		//parse the string into Date object
		Date date = sdfSource.parse(inpDate);
		return;
	}
	public static void validateDateFormat(String inpDate) throws java.text.ParseException {
		//create SimpleDateFormat object with source string date format
		SimpleDateFormat sdfSource = new SimpleDateFormat(Constants.DB_DATE_FORMAT);

		//parse the string into Date object
		Date date = sdfSource.parse(inpDate);
		return;
	}
	public static String getVirtualAccount(String bankMsgVirtualAcct,
			String string) {
		log.debug("Get Virtual Account from ["+bankMsgVirtualAcct+"] based on ["+string+"]");
		String [] getArray=bankMsgVirtualAcct.split(string);
		String virtualAcct="";

		if (getArray.length > 1){
			virtualAcct=getArray[1];	
		}
		return virtualAcct;

	}

	public static String createJsonStrFromObj(Object message){

		ObjectMapper mapper = new ObjectMapper();
		try {
			return mapper.writeValueAsString(message);
		} catch (JsonProcessingException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}

		return null;

	}

	public static String convertDateToStringWithTime(Date date){
		if(date == null){
			return "";
		}
		SimpleDateFormat sdfDestination = new SimpleDateFormat(Constants.DB_DATE_FORMAT);
		return  sdfDestination.format(date);
	}
	public static String convertDateToformat(Date date,String format) {
		SimpleDateFormat sdfDestination = new SimpleDateFormat(format);
		return  sdfDestination.format(date);
	}

	public static String convertDateToStringWithoutTime(Date date) {
		SimpleDateFormat sdfDestination = new SimpleDateFormat(Constants.INPUT_DATE_FORMAT);

		//parse the date into another format
		return  sdfDestination.format(date);
	}
	public static String set(String inp) {
		if (inp == null){
			return "";
		}
		return inp;
	}
	public static String getCurrentUser(CommonRequestDTO request) {
		return request.getInstn_id()+Constants.HYPHEN+request.getUser_id();
	}

	public static File saveFile(MultipartFile file) throws IOException 
	{

		File convFile = new File(file.getOriginalFilename());
		try {
			convFile.createNewFile();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		FileOutputStream fos = new FileOutputStream(convFile);
		fos.write(file.getBytes());
		fos.close();
		return convFile;

	}
	public static int getNumberOfRecord(){
		return Constants.NUMBER_OF_RECORD;
	}
	public static int getInt(String input) {
		return Integer.getInteger(input);
	}
	public static Date validateNonMandatoryDateFormat(String date_str, String dateFormat,String exceptionCode) throws PortalException {
		Date date = null;
		if(!CommonUtil.isSet(date_str)){
			return date;
		}
		
		if (date_str.length() != dateFormat.length()) {
			throw new PortalException(exceptionCode);
		}
		
		DateFormat formatter = new SimpleDateFormat(dateFormat);
		formatter.setLenient(false);
		try {
			date = formatter.parse(date_str);
		} catch (java.text.ParseException e) {
			throw new PortalException(exceptionCode);
		}
		return date;
	}
	public static Date validateDateFormat(String date_str,String dateFormat, String exceptionCode) throws PortalException{
		if (date_str.length() != dateFormat.length()) {
			throw new PortalException(exceptionCode);
		}
		DateFormat formatter = new SimpleDateFormat(dateFormat);
		formatter.setLenient(false);
		Date date = null;
		try {
			date = formatter.parse(date_str);
		} catch (java.text.ParseException e) {
			throw new PortalException(exceptionCode);
		}
		return date;
	}

	public static BigDecimal roundUp(BigDecimal value, int places) {
		if (places < 0) throw new IllegalArgumentException();
		value=value.setScale(places, RoundingMode.UP);
		return value;
	}
	public static BigDecimal roundDown(BigDecimal value, int places) {
		if (places < 0) throw new IllegalArgumentException();
		value=value.setScale(places, RoundingMode.DOWN);
		return value;
	}
	public static BigDecimal roundNearest(BigDecimal value, int places) {
		if (places < 0) throw new IllegalArgumentException();
		value=value.setScale(places, RoundingMode.HALF_UP);
		return value;
	}
	public static BigDecimal initAmount() {
		BigDecimal value= BigDecimal.ZERO;
		value=value.setScale(2, RoundingMode.HALF_UP);
		return value;
	}
	
	public static BigDecimal maxAmount() {
		BigDecimal value = new BigDecimal(99999999999999999.999);
		value=value.setScale(2, RoundingMode.HALF_UP);
		return value;
	}
	
	public static double roundUp(double value, int places){
		BigDecimal bd = CommonUtil.roundUp(new BigDecimal(Double.toString(value)),places);
		return bd.doubleValue();
	}

	public static double roundDown(double value, int places){
		BigDecimal bd = CommonUtil.roundDown(new BigDecimal(Double.toString(value)),places);
		return bd.doubleValue();
	}

	public static double roundNearest(double value, int places){
		BigDecimal bd = CommonUtil.roundNearest(new BigDecimal(Double.toString(value)),places);
		return bd.doubleValue();
	}
	public static String getPaymentReference() {
		return "7"+(new Long(System.currentTimeMillis())).toString()+new Integer(new Double(Math.random()*100).intValue());

	}

	public static boolean hasError(BatchProcessRecordDTO batchProcessRec) {

		if(batchProcessRec.get_status_flg() !=null){
			if(batchProcessRec.get_status_flg() == BaseBatchProcessHandler.EDITED_FAILED){
				return true;
			}
			if(batchProcessRec.get_status_flg() == BaseBatchProcessHandler.VALIDATION_FAILED){
				return true;
			}
			if(batchProcessRec.get_status_flg() == BaseBatchProcessHandler.PROCESS_FAILED){
				return true;
			}
		}

		if (CommonUtil.isSet(batchProcessRec.getResp_code()) == false || batchProcessRec.getResp_code().equalsIgnoreCase(PortalException.getCode(PortalException.SUCCESSFUL))){
			return false;
		}
		
		return true;
	}

	public static String getMerchant_Name(String merchant_id){
		return (String) UIController.merchant_hashmap.get(merchant_id+Constants.MERCH_NAME_TAG);
	}

	public static String getEvent(String event) {
		String [] levels=event.split("/");
		String output=null;
		for (int i=0;i < levels.length;i++){
			if (levels[i]==null || levels[i].isEmpty()){
				continue;
			}
			if (output==null){
				output=levels[i];
			}
			else {
				output=output.concat("_"+levels[i]);
			}
		}
		return output;
	}
	public static String getPaymentRequestSrlNum(Integer srlNum){
		Character chrArray[]={
				'1','2','3','4','5','6','7','8','9',
				'A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q','R','S','T','U','V','W','X','Y','Z',
				'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r','s','t','u','v','w','x','y','z'

		};
		if (srlNum > Constants.MAX_NUM_RECORDS){
			return null;
		}
		Character[]  srlNumSeq= new Character[3];

		int divisor=chrArray.length;
		int dividend=srlNum;
		int pos=3;
		while(dividend > 0){
			pos --;
			int remainder=dividend%divisor;
			dividend=dividend/divisor;
			srlNumSeq[pos]=chrArray[remainder];
		}
		pos--;
		while (pos >= 0){
			srlNumSeq[pos]='0';
			pos --;
		}
		return srlNumSeq[0]+""+srlNumSeq[1]+""+srlNumSeq[2];
	}

	public static String getAccountToken() {
		Calendar cal = Calendar.getInstance();
		return AATMAConstants.PORTAL_DEVICE_TYPE+Constants.HASHDELIMITER+cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4);
	}	
	public static String encodeToken(String input) {
		MessageDigest md = null;
		try {
			md = MessageDigest.getInstance("MD5");
		} catch (NoSuchAlgorithmException e) {
			log.debug(e);
			e.printStackTrace();
		}
		byte[] array = md.digest(input.getBytes());
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < array.length; ++i) {
			sb.append(Integer.toHexString((array[i] & 0xFF) | 0x100).substring(1,3));
		}
		return sb.toString();
	}
	public static String getValueFromRequest(HttpServletRequest request,
			String name)  {

		String value= (String)request.getAttribute(name);
		if (isSet(value)){
			return value.trim();
		}

		value= request.getParameter(name);
		if (isSet(value)){
			return value.trim();
		}
		return null;
	}
	public static Blob createMessageBlob(PortalSession portalSession,String dataString) {
		String message_str = dataString;
		Blob message= Hibernate.getLobCreator(portalSession.getCoreSession()).createBlob(message_str.getBytes());
		return message;
	}
	public static boolean maskedCardFormat(String input) {
		Pattern MASKEDCARD=Pattern.compile("([0-9]{4})[*,X]+([0-9]{4})"); 
		Matcher matcher = MASKEDCARD.matcher(input);
		if (matcher.find()) {
			return   true;
		}
		return false;
	}
	/*
	 * createMessageString: Converts a blob to Message string which can then set the request Payment
	 * input: Blob
	 * output: The message string.
	 */
	public static String createMessageString(PortalSession portalSession,Blob messageBlob)   {

		byte[] bdata=null;
		try {
			bdata = messageBlob.getBytes(1, (int) messageBlob.length());
		} catch (SQLException e) { 
			return null;
		}
		String message = new String(bdata);
		return message;
	}
	public static void validateBankAcctNumber(String acct_number) throws PortalException {
		if(CommonUtil.isSet(acct_number.trim()) == false || !acct_number.matches(Constants.ACCT_NUMBER_FORMAT)){
			throw new PortalException(PortalException.INVALID_BANK_ACCOUNT);
		}
	}
	public static void validateBankIfscCode(String ifsc_code) throws PortalException {
		if(CommonUtil.isSet(ifsc_code.trim()) == false || !ifsc_code.matches(Constants.IFSC_CODE_FORMAT)){
			throw new PortalException(PortalException.INVALID_IFSC_CODE);
		}
	}
    public static void validateMandatoryBankIfsc(PortalSession portalSession,String ifscCode,String portalException) throws PortalException{
    	validateMandatoryInput(ifscCode, TypeConstants.IFSC_ID_LENGTH, portalException);
    	Query query1 = portalSession.getCoreSession().createQuery("from IMT where ifsc= :ifscCode")
    			.setParameter("ifscCode", ifscCode);
      	List<IMT> IMTList= query1.list();
   	    if(IMTList.size()>0) {
   	    	 return;
   	    }else {
   	    	throw new PortalException(portalException);
   	    }
	}

	public static String getaccountName(TokenInformation token_information){
		String account_name = "";
		if(CommonUtil.isSet(token_information.getAdditional_dtl_2())) {
			account_name += token_information.getAdditional_dtl_2();
		}
		if(CommonUtil.isSet(token_information.getAdditional_dtl_3())) {
			account_name += token_information.getAdditional_dtl_3();
		}
		if(CommonUtil.isSet(token_information.getAdditional_dtl_4())) {
			account_name += token_information.getAdditional_dtl_4();
		}
		if(CommonUtil.isSet(token_information.getAdditional_dtl_5())) {
			account_name += token_information.getAdditional_dtl_5();
		}
		return account_name;
	}

	public static void validateMandatoryMsgType(String msg_type,
			int messageTypeLength, String invalidMsgType) throws PortalException {
		if(msg_type.length() > messageTypeLength 
				|| ( msg_type.equalsIgnoreCase(Constants.ORIGINATOR) == false
				&& msg_type.equalsIgnoreCase(Constants.REPEAT) == false)){
			throw new PortalException(invalidMsgType);
		}
	}
	/*
	 * Cannot test independently*/
	public static JSONObject clobToJson(Clob clob) {
		try {
			if(clob == null) {
				return null;
			}
			JSONParser parser = new JSONParser();
			String jsonStr;
			jsonStr = clob.getSubString(1, (int) clob.length());
			log.debug(jsonStr);
			JSONObject json =  (JSONObject) parser.parse(jsonStr);
			log.debug(json);
			return json;
		} catch (SQLException | ParseException e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
		return null;
	}
	
	/*
	 * Cannot test independently*/
	public static JSONObject fetchJsonObject(Blob messageBlob) {
		byte[] bdata=null;
		try {
			bdata = messageBlob.getBytes(1, (int) messageBlob.length());
		} catch (SQLException e) {
			return null;
		}
		String message = new String(bdata);
		try {
			JSONObject messageArray=(JSONObject) new JSONParser().parse(message);
			return messageArray;
		}
		catch (ParseException e) {
			return null;
		}

	}
	/*
	 * Cannot test independently*/
	public static JSONArray fetchJsonArray(Blob messageBlob) {
		byte[] bdata=null;
		try {
			bdata = messageBlob.getBytes(1, (int) messageBlob.length());
		} catch (SQLException e) {
			return null;
		}
		String message = new String(bdata);
		try {
			JSONArray messageArray=(JSONArray) new JSONParser().parse(message);
			return messageArray;
		}
		catch (ParseException e) {
			return null;
		}

	}

	public static boolean isValidAccountName(String bene_name) {
		if(CommonUtil.isSet(bene_name)) {
			if(bene_name.trim().equals("NA")) {
				return false;
			}else {
				return true;
			}
		}
		return false;
	}

	public static Boolean sendOperationsEmail(JSONObject json, String notifId){
		try {
			JSONArray notifCoordinates = new JSONArray();

			PropertyUtil propertyUtil = new PropertyUtil();
			String fpEmail = propertyUtil.getPortalProperty(Constants.OPERATIONS_EMAIL);
			NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
			coordinate1.setType("E");
			coordinate1.setId_1(fpEmail);
			notifCoordinates.add(coordinate1);

			return sendToNotificationServer(json, notifCoordinates, notifId, null);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	public static ArrayList<?> generateArrayListFromJsonArray(JSONArray arr ,Class<?> ObjectClass,
			PortalSession portalSession) throws PortalException{
		try{
			ObjectMapper objectMapper= new ObjectMapper();
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			ArrayList<?> resultArr = objectMapper.readValue(arr.toString(),
					objectMapper.getTypeFactory().constructCollectionType(List.class, ObjectClass));
			return resultArr;
		}catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	public static String fetchObjectVariables(Class<?> classPassed) throws PortalException{
		try{
			Field[] fieldsArr = classPassed.getDeclaredFields();
			String fields = "";
			for (int i = 0; i < fieldsArr.length; i++) {
				String name = fieldsArr[i].getName();
				fields+= name+",";
			}
			fields = fields.substring(0,fields.length()-1);
			log.debug("fields fetched"+fields);
			return fields;
		}catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	public   String getResourceContentData(String file_name)  
	{
		StringBuffer buf = new StringBuffer();  
		try {
			InputStream inputStream = getClass().getClassLoader().getResourceAsStream(file_name);
			if (inputStream != null){
				log.debug("PROPERTY FILE FOUND ");
				BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
				String line;
				while ((line = reader.readLine()) != null) {
					buf.append(line);
				}
				System.out.println(buf.toString());   //Prints the string content read from input stream
				reader.close();
			}else {
				log.error("PROPERTY FILE NOT FOUND");
			}
		}
		catch (Exception e){
		}
		return buf.toString();
	}
	public static String getSaltString() {
		log.info("here in");
		String SALTCHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
		StringBuilder salt = new StringBuilder();
		Random rnd = new Random();
		while (salt.length() < 18) { // length of the random string.
			int index = (int) (rnd.nextFloat() * SALTCHARS.length());
			salt.append(SALTCHARS.charAt(index));
		}
		String saltStr = salt.toString();
		log.info("char is:"+saltStr);
		return saltStr;
	}

	public static String[] getPasswordPolicyDetails(ArrayList<Reference_Data_Table> rdt_data) {
		String[] regexData = new String[2];
		if(rdt_data!=null & !rdt_data.isEmpty()){
			try {
				JSONParser parser    = new JSONParser();
				Clob clob =	rdt_data.get(0).getReference_value();
				log.info(clob);
				String ref_string = clob.getSubString(1, (int) clob.length());
				log.info(ref_string);
				JSONObject json =  (JSONObject) parser.parse(ref_string);
				if(json.containsKey(Constants.REGEX)){
					regexData[0] = (String) json.get(Constants.REGEX);
					log.debug("regex "+regexData[0]);
					if(json.containsKey(Constants.ERR_MSG)){
						regexData[1] = (String) json.get(Constants.ERR_MSG);
						log.debug("err_msg "+regexData[0]);
						return regexData;
					}else{
						log.error("err_msg element not present");
					}
				}else{
					log.error("regex element not present");
				}
			} catch (ParseException | SQLException e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
		}else{
			log.error("rdt data not available");
		}
		return null;
	}
	public static String baseConverter(String data,int from_base,int to_base) {
		try {
			return Integer.toString(Integer.parseInt(data, from_base), to_base);
		}catch(Exception e) {
			log.fatal(LoggerUtil.getStackTrace(e));
		}
		return "1";
	}
	public static String pad(String str,int number_of_digit) {
		String format = "%"+number_of_digit+"s";
		return String.format(format, str).toUpperCase().replace(' ', '0');
	}
	public static String generateAuthCode(String data) {
		String to_base_str = CommonUtil.baseConverter(data,10,24);
		return pad(to_base_str,6);
	}

	public static boolean isNull(Object input) {
		if(input == null) {
			return true;
		}
		return false;
	}
	public static String createCSVRecordData(JSONArray headers, JSONObject rec){
		StringBuffer sb= new StringBuffer();
		for (int j=0; j < headers.size();j++) {
			if (j > 0) {
                sb.append(',');
            }
			String value= CommonUtil.getStringFromObj(rec.get(headers.get(j)));
			if (value.length() > 0 && (value.indexOf(',') >= 0 ||
                    value.indexOf('\n') >= 0 ||value.indexOf('\r') >= 0 ||
                    value.indexOf(0) >= 0 || value.charAt(0) == '"')) {
                sb.append('"');
                int length = value.length();
                for (int k = 0; k < length; k ++) {
                    char c = value.charAt(k);
                    if (c >= ' ' && c != '"') {
                        sb.append(c);
                    }
                }
                sb.append('"');
            } else {
                sb.append(value);
            }
        }
		sb.append('\n');
		return sb.toString();
	}
	public static StringBuffer createCSVRecordsData(JSONArray headers, JSONArray responseResult) {
		StringBuffer sb= new StringBuffer();
		for (int i = 0; i < responseResult.size(); i ++) {
			JSONObject request = (JSONObject)responseResult.get(i);
			for (int j=0; j < headers.size();j++) {
				if (j > 0) {
	                sb.append(',');
	            }
				String value= CommonUtil.getStringFromObj(request.get(headers.get(j)));
				if (value.length() > 0 && (value.indexOf(',') >= 0 ||
                        value.indexOf('\n') >= 0 ||value.indexOf('\r') >= 0 ||
                        value.indexOf(0) >= 0 || value.charAt(0) == '"')) {
                    sb.append('"');
                    int length = value.length();
                    for (int k = 0; k < length; k ++) {
                        char c = value.charAt(k);
                        if (c >= ' ' && c != '"') {
                            sb.append(c);
                        }
                    }
                    sb.append('"');
                } else {
                    sb.append(value);
                }
            }	
			sb.append('\n');
		}
		return sb;
	}
	
	public static StringBuffer createCSVHeaderData(JSONArray headers) {
		StringBuffer sb= new StringBuffer();
		/*HEader of CSV*/
		for (int i=0; i < headers.size();i++){
			String header = ((String) headers.get(i)).toUpperCase().replaceAll("_"," ");
			if (i > 0) {
                sb.append(',');
            }
		    if (header.length() > 0 && (header.indexOf(',') >= 0 ||
                        header.indexOf('\n') >= 0 || header.indexOf('\r') >= 0 ||
                        header.indexOf(0) >= 0 || header.charAt(0) == '"')) {
                    sb.append('"');
                    int length = header.length();
                    for (int j = 0; j < length; j ++) {
                        char c = header.charAt(j);
                        if (c >= ' ' && c != '"') {
                            sb.append(c);
                        }
                    }
                    sb.append('"');
                } else {
                    sb.append(header);
                }
            }
	    sb.append('\n');
		return sb;
	}
	public static String createCSV(JSONArray headers, JSONArray responseResult) {
		
		StringBuffer sb= new StringBuffer();
		/*HEader of CSV*/
		sb = createCSVHeaderData(headers);
	    /*REcords of CSV*/
		sb.append(createCSVRecordsData(headers, responseResult));
		return sb.toString();
	}

	public static String createCSV(String headerNames, String requestsStr) {
		org.json.JSONArray headers=new org.json.JSONArray(headerNames);
		org.json.JSONArray requests=new org.json.JSONArray(requestsStr);
		org.json.JSONArray columns = new org.json.JSONArray();
		for (int i=0; i < headers.length();i++){
			String header = (String) headers.get(i);
			columns.put(header.toUpperCase().replaceAll("_", " "));
		}
		String finalResult = CDL.rowToString(columns) + CDL.toString(headers,requests);  
		return finalResult;

	}
	public static String getBatchSession(PortalSession portalSession){
		String sessionId=(String) portalSession.getObject(PortalSession.LOG_SESSION);
		if (sessionId!=null){
			return sessionId;
		}
		else {
			return "";
		}
	}

	public static String generateBankUrn(String urn, String bank_urn) {
		if(CommonUtil.isSet(bank_urn)){
			return generateNextIdWithAppendingSeq(bank_urn);
		}
		return urn+Constants.ID_SEQ_GEN_SEPARATOR+"2";
	}
	public static String generateNextIdWithAppendingSeq(String id) {
			String[] idArr = id.split(Pattern.quote(Constants.ID_SEQ_GEN_SEPARATOR));
			if(idArr.length==2){
				Integer attemptNum   = Integer.parseInt(idArr[1]);
				return idArr[0]+Constants.ID_SEQ_GEN_SEPARATOR+(++attemptNum);		
			}else {
				return idArr[0]+Constants.ID_SEQ_GEN_SEPARATOR+"2";
			}
	}
	public static Integer findTheAttemptNumberBySplittingSeq(String id) {
		String[] idArr = id.split(Pattern.quote(Constants.ID_SEQ_GEN_SEPARATOR));
		if(idArr.length==2){
			return Integer.parseInt(idArr[1]);
		}else {
			return 1;
		}
		
	}
	public static  void verifyGoogleCaptcha(String Captcha_response) throws PortalException{
		//TODO: Move the URL to  properties and  Secret key to database
		PropertyUtil propertyUtil = new PropertyUtil();
		org.json.JSONObject reCaptcha_props = propertyUtil.getGoogleCaptchProps();
		String url;
		try {
			url = reCaptcha_props.getString("captcha_website")+"?secret="+reCaptcha_props.getString("captcha_srever_key")+"&response="+Captcha_response;
			HttpClient client = HttpClientBuilder.create().build();
			HttpGet request11 = new HttpGet(url);
			HttpResponse response;
			response = client.execute(request11);
			BufferedReader rd = new BufferedReader(
					new InputStreamReader(response.getEntity().getContent()));
			StringBuffer result = new StringBuffer();
			String line = "";
			while ((line = rd.readLine()) != null) {
				result.append(line);
			}
			log.info("Response string  :"+result);
			JSONParser parser = new JSONParser();
			org.json.simple.JSONObject result_json=(org.json.simple.JSONObject) parser.parse(result.toString());

			if(result_json.get("success").toString()=="true"){
				log.info("google captcha validation successful");
			}else{
				log.debug("reason for captcha failure"+result_json.get("error-codes"));
				throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
			}
		}catch(IOException e1){
			e1.printStackTrace();
			throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
		} catch (ParseException e) {
			e.printStackTrace();
			throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
		} catch (JSONException e) {
			e.printStackTrace();
			throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
		}
	}

	public static AcctConfirmProcessDTO createIndivAccountConfirmRec(AccountVerifyBatchProcessDTO request,
			AccountVerifyProcessRecordDTO rec) {
		AcctConfirmProcessDTO reponse = new AcctConfirmProcessDTO();
		reponse.setDevice_id(request.getDevice_id());
		reponse.setRequest_id(rec.getRequest_id());
		reponse.setAcct_number(rec.getAcct_number());
		reponse.setIfsc_code(rec.getIfsc_code());
		reponse.setMerchant_id(request.getMerchant_id());
		reponse.setUser_id(request.getUser_id());
		reponse.setFmt_user_id(request.getFmt_user_id());
		reponse.setFee(rec.getFee());
		reponse.setAcct_name(rec.getAcct_name());
		return reponse;
	}

	public static void validateNonMandatoryInputLength(String store_addr_line1, int available_length,
			String error) throws PortalException{
		if(CommonUtil.isSet(store_addr_line1)) {
			if(store_addr_line1.length() > available_length) {
				throw new PortalException(error);
			}
		}
	}

	public static String get_country_name(PortalSession portalSession,String store_country_code) {
		ArrayList<Reference_Data_Table> referenceDataList = ConfigUtil.getReferenceData(portalSession,Constants.COUNTRY_CODE, null);
		if(referenceDataList!=null && !referenceDataList.isEmpty()) {
			JSONObject json = clobToJson(referenceDataList.get(0).getReference_value());
			if(json.containsKey(store_country_code)) {
				return (String) json.get(store_country_code);
			}
		}
		return "";
		/*TODO not a valid code should be removed later
		 * JSONParser parser = new JSONParser(); 
		for(Reference_Data_Table reference_data:referenceDataList){
			try {
				Clob clob =	reference_data.getReference_value();
				log.debug(clob);
				String doc_mime_type = clob.getSubString(1, (int) clob.length());
				log.debug(doc_mime_type);
				JSONArray json_array =  (JSONArray) parser.parse(doc_mime_type);
				log.debug(json_array);
				for(int i=0;i<json_array.size();i++){
					log.debug(json_array.get(i).toString() );
					JSONObject obj = (JSONObject)json_array.get(i);
					log.debug(((String)obj.get(Constants.CODE))+"----"+store_country_code);
					log.debug(((String)obj.get(Constants.CODE)).equalsIgnoreCase(store_country_code));
					if(((String)obj.get(Constants.CODE)).equalsIgnoreCase(store_country_code)){
						country_name = (String)obj.get(Constants.NAME);
						log.debug((String)obj.get(Constants.NAME));
						log.debug(country_name);
						break;
					}
				}
			} catch (ParseException | SQLException e) {
				log.info("Some error has occured");
			}
		}
		return country_name;*/
	}
	public static String get_state_name(PortalSession portalSession, String country_code, String state_code) {
		ArrayList<Reference_Data_Table> referenceDataList = ConfigUtil.getReferenceData(portalSession,country_code+Constants.STATE_CODE, null);
		if(referenceDataList!=null && !referenceDataList.isEmpty()) {
			JSONObject json = clobToJson(referenceDataList.get(0).getReference_value());
			if(json.containsKey(state_code)) {
				return (String) json.get(state_code);
			}
		}
		return "";

/*		TODO not a valid code should be removed later
 * String state_name = "";
		JSONParser parser = new JSONParser(); 
		for(Reference_Data_Table reference_data:referenceDataList){
			try {
				Clob clob =	reference_data.getReference_value();
				log.debug(clob);
				String doc_mime_type = clob.getSubString(1, (int) clob.length());
				log.debug(doc_mime_type);
				JSONArray json_array =  (JSONArray) parser.parse(doc_mime_type);
				log.debug(json_array);
				for(int i=0;i<json_array.size();i++){
					log.debug(json_array.get(i).toString() );
					JSONObject obj = (JSONObject)json_array.get(i);
					if(((String)obj.get(Constants.CODE)).equalsIgnoreCase(state_code)){
						state_name = (String)obj.get(Constants.NAME);
						break;
					}
				}
			} catch (ParseException | SQLException e) {
				log.info("Some error has occured");
			}
		}
		return state_name;
*/	}

	public static boolean hasEditError(BatchProcessRecordDTO batchProcessRec) {
		if(batchProcessRec.get_status_flg() !=null){
			if(batchProcessRec.get_status_flg() == BaseBatchProcessHandler.EDITED_FAILED){
				return true;
			}

		}		
		return false;
	}
	public static boolean hasProcessError(BatchProcessRecordDTO batchProcessRec) {
		if(batchProcessRec.get_status_flg() !=null){
			if(batchProcessRec.get_status_flg() == BaseBatchProcessHandler.PROCESS_FAILED){
				return true;
			}

		}		
		return false;
	}

	public static void handleOpenApiHitHashmap(String api_name,String key) throws PortalException {
		log.debug("validate api hit ");
		if(FrameWorkConstants.OPEN_API_HIT_MAPPER.containsKey(api_name+"__"+key)){
			log.debug("key available");
			Long apiCallTime    	  = FrameWorkConstants.OPEN_API_HIT_MAPPER.get(api_name+"__"+key);
			Long minTimeForNextCall   = apiCallTime + FrameWorkConstants.OPEN_API_HIT_TIME_LIMIT_IN_MILLIS ;
			log.debug("api call time "+apiCallTime);
			log.debug("min time "+minTimeForNextCall);
			log.debug("cur time "+System.currentTimeMillis());
			if(minTimeForNextCall>System.currentTimeMillis()){
				log.debug("request is before the next min call time");
				throw new PortalException(PortalException.PLEASE_TRY_AFTER_SOMETIME);
			}
		}
		log.debug("key added");
		FrameWorkConstants.OPEN_API_HIT_MAPPER.put(api_name+"__"+key, System.currentTimeMillis());
	}

	public static String getClientIp(HttpServletRequest request) {
		String x_real_ip = request.getHeader("X-Real-IP");
		if(!CommonUtil.isSet(x_real_ip)){
			String for_ip = request.getHeader("X-FORWARDED-FOR");
			if(!CommonUtil.isSet(for_ip)){
				return request.getRemoteAddr();
			}else{
				return for_ip;
			}
		}else{
			return x_real_ip;
		}
	}

	public static Long getPeriodId(Date date) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		return Long.valueOf(sdf.format(date));
	}
	public static String getPayRefDateFormat(Date date) {
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.PAY_REF_DATE_FORMAT);
		return sdf.format(date);
	}
	public static void insertBPIHeaderRevRecord(PortalSession portalSession,CommonRequestDTO request, BigDecimal failureSum, 
			int count,String jsonString, String bankId,String fileName,String eventId) {

		BPIH bpih      = new BPIH();
		bpih.setBank_acct_id(bankId);
		java.sql.Date date = new java.sql.Date(CommonUtil.setDateStart(DBUtil.getDBDate(portalSession)).getTime());
		bpih.setTransfer_date(date);//set with only date 
		bpih.setTotal_tran_amt(failureSum.doubleValue());
		bpih.setTran_amt_dr_cr_ind(Constants.DR_IND);
		bpih.setTran_count(count);
		bpih.setFilename(fileName);
		bpih.setEvent_id(eventId);
		//TODO TDR and TAX future use 
		bpih.setTot_tdr(0.0);
		bpih.setTot_tax_amt(0.0);
		bpih.setAddnl_info(DBUtil.createMessageBlob(portalSession, jsonString));  
		bpih.setTransfer_type(Constants.REVERSAL_TRAN_TYPE);
		bpih.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		bpih.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		bpih.setCreated_by(CommonUtil.getCurrentUser(request));
		bpih.setLast_edited_by(CommonUtil.getCurrentUser(request));
		bpih.setBatch_id(String.valueOf(DBUtil.getSequenceNum(portalSession,FrameWorkConstants.CORE_SESSION_FACTORY, Constants.PAYOUT_BATCH_ID_SEQ )));
		log.debug("bpih data being inserted "+bpih.toString());
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, bpih, Constants.INSERT);
	}

	public static String generateMerchSequenceId(int numericvalue) throws PortalException {
		log.info("creating merchant sequence id");
		String merch_id="";
		char nextChar;
    	int quetient =numericvalue/10000;
    	int remainder=numericvalue%10000;
    	int newquetient=quetient/26;
    	int newremainder=quetient%26;
    	nextChar=(char)(newremainder+65);
    	String num =String.valueOf(remainder);
    	if(remainder>=1 && remainder<=9){
			num="00"+num;
		}else if(remainder>=10 && remainder<=99){
			num="0"+num;	
		}
    	if(newquetient==0) {
    		merch_id=nextChar+num;
    	}
    	else if(newquetient==1) {
    		merch_id=""+nextChar+nextChar+num;
    	}
    	else if(newquetient==2) {
    		merch_id=""+nextChar+nextChar+nextChar+num;
    	}
    	else if(newquetient==3) {
    		merch_id=""+nextChar+nextChar+nextChar+nextChar+num;
    	}
    	System.out.println("merchId:"+merch_id);
    	log.info("generated merchId:"+merch_id);
		return merch_id;
  
	}
	public static Double getDoubleFromJsonObj(Object data) {
		if(data==null) {
			log.error("data value is null so returning 0");
			return 0.0;
		}else if(data instanceof Double){
			return (Double)data;
		}else if(data instanceof Integer){
			return Double.valueOf((Integer)data);
		}else if(data instanceof Long){
			return Double.valueOf((Long)data);
		}else if(data instanceof BigDecimal){
			return ((BigDecimal)data).doubleValue();
		}else if(data instanceof Float){
			return Double.valueOf((Float)data);
		}else if(data  instanceof String){
			return Double.valueOf((String)data);
		}else {
			log.error("not in the list and the data type is "+data.getClass());
		}
		return 0.0;
	}
	public static String getStringFromObj(Object data) {
		if(data==null) {
			return "";
		}else if(data instanceof Double){
			return String.valueOf((Double)data);
		}else if(data instanceof Integer){
			return String.valueOf((Integer)data);
		}else if(data instanceof Long){
			return String.valueOf((Long)data);
		}else if(data instanceof BigDecimal){
			return String.valueOf((BigDecimal)data);
		}else if(data instanceof Float){
			return String.valueOf((Float)data);
		}else if(data  instanceof String){
			return (String)data;
		}else {
			return data.toString();
		}
	}
	public static String resolveSpecialString(String segment, JSONObject msg) {
		if (segment.contains("__CURRENT_DATE")){
			Date date= new Date();
			SimpleDateFormat cdf = new SimpleDateFormat("dd-MM-yyyy");
			return cdf.format(date);
		}
		else if (segment.contains("__TIME")){
			Date date= new Date();
			SimpleDateFormat cdf = new SimpleDateFormat("dd-MM-yyyy-HH-mm-ss");
			return cdf.format(date);
		}
		else if (segment.contains("__RANDOM")){
			return CommonUtil.generateId(16);
		}
		else {
			String[] fields = segment.split("\\.");
			return resolveFieldInMsg(fields,msg,0);
		}
	}
	public static String resolveFieldInMsg(String[] fields, JSONObject msg,Integer index) {
		try {
			Object obj=msg.get(fields[index]);
			if (obj == null){
				return "";
			}
			if (index >= (fields.length-1)){
				if (obj instanceof String){
					return (String)obj;
				}
				if (obj instanceof Long){
					return String.valueOf((Long)obj);
				}
				if (obj instanceof Double){
					return String.valueOf((Double)obj);
				}
				return String.valueOf(obj);
			}
			else {
				if (obj instanceof JSONObject){
					index=index+1;
					return resolveFieldInMsg(fields,(JSONObject)obj,index);
				}
				else if (obj instanceof JSONArray){
					index=index+1;
					int i=Integer.valueOf(fields[index]);
					JSONObject jsonobj=(JSONObject) ((JSONArray) obj).get(i);
					index=index+1;
					return resolveFieldInMsg(fields,jsonobj,index);
				}
				else {
					return "";
				}
			}
		}
		catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e));
		}

		return "";
	}
	public static BigDecimal getActualPayout(Double payment_amt, Character payment_amt_dr_cr_ind,
			Character adj_amt_dr_cr_ind, Double adj_amt) {
		BigDecimal actualPayout = new BigDecimal(payment_amt, MathContext.DECIMAL64);
		if(payment_amt_dr_cr_ind!=null && payment_amt_dr_cr_ind.equals(Constants.DR_IND)){
			log.info("payout amount is debit so mulitply by -1");
			actualPayout = actualPayout.multiply(new BigDecimal(-1));
		}
		if(adj_amt_dr_cr_ind!=null && adj_amt!=null){
			BigDecimal adjAmt = new BigDecimal(adj_amt, MathContext.DECIMAL64);
			if(adjAmt.compareTo(CommonUtil.initAmount())<=0){
				log.info("adjustment amount 0 so going forward");
			}else{
				if(adj_amt_dr_cr_ind == Constants.DR_IND){
					actualPayout = actualPayout.subtract(adjAmt);
					log.debug("debited from payout amount "+actualPayout.toString());
				}else{
					actualPayout = actualPayout.add(adjAmt);
					log.debug("credited to payout amount "+actualPayout.toString());
				}
			}
		}else{
			log.debug("No adjustment amount ");
		}
		actualPayout = actualPayout.setScale(2, RoundingMode.HALF_UP);
		return actualPayout;
	}

	public static Boolean checkIfDateIsHoliday(HolidayTable holidayData, Date curDate) {
		try{
			Calendar cal = Calendar.getInstance();
			cal.setTime(curDate);
			log.debug("checking for date "+curDate.toString());
			int curDatePos =  (cal.get(Calendar.MONTH)*Constants.NO_OF_DAYS_IN_HOL_CAL_MONTH)+cal.get(Calendar.DATE)-1;
			log.debug("formed date pos  "+curDatePos);
			if(holidayData.getHol_str().charAt(curDatePos) == Constants.HOLIDAY_CHAR) {
				return true;
			}else {
				return false;
			}
		}catch(Exception e) {
			return true;
		}
	}
	public static byte[] compressByteArray(final String str) throws PortalException  {
		if ((str == null) || (str.length() == 0)) {
			return null;
		}
		try {
			ByteArrayOutputStream obj = new ByteArrayOutputStream();
			GZIPOutputStream gzip = new GZIPOutputStream(obj);
			gzip.write(str.getBytes("UTF-8"));
			gzip.flush();
			gzip.close();
			return obj.toByteArray();
		}
		catch(IOException e){
			log.info(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.UNABLE_TO_COMPRESS);
		}
	}
	public static String compress(final String str) throws PortalException  {
		if ((str == null) || (str.length() == 0)) {
			return null;
		}
		try {
			ByteArrayOutputStream obj = new ByteArrayOutputStream();
			GZIPOutputStream gzip = new GZIPOutputStream(obj);
			gzip.write(str.getBytes("UTF-8"));
			gzip.flush();
			gzip.close();
			return Base64.getEncoder().encodeToString(obj.toByteArray());
		}
		catch(IOException e){
			log.info(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.UNABLE_TO_COMPRESS);
		}
	}

	public static String decompress(final String compressedStr) throws PortalException {
		final StringBuilder outStr = new StringBuilder();
		byte [] compressed=Base64.getDecoder().decode(compressedStr);
		if ((compressed == null) || (compressed.length == 0)) {
			return "";
		}
		try {
			if (isCompressed(compressed)) {
				final GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressed));
				final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(gis, "UTF-8"));

				String line;
				while ((line = bufferedReader.readLine()) != null) {
					outStr.append(line);
				}
			} else {
				outStr.append(compressed);
			}
			return outStr.toString();
		}
		catch(Exception e){
			log.info(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.UNABLE_TO_DECOMPRESS);
		}
	}

	public static boolean isCompressed(final byte[] compressed) {
		return (compressed[0] == (byte) (GZIPInputStream.GZIP_MAGIC)) && (compressed[1] == (byte) (GZIPInputStream.GZIP_MAGIC >> 8));
	}
	public static JSONArray decompressJSONArray(final Object compressedObj) throws PortalException{
		try {
			if(compressedObj instanceof String) {
				return (JSONArray) new JSONParser().parse(CommonUtil.decompress((String) compressedObj));
			}else {
				return (JSONArray) compressedObj;
			}
		} 
		catch (ParseException e) {
			log.info(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.UNABLE_TO_DECOMPRESS);

		}
	}
	public static JSONObject decompressJSONObject(final Object compressedObj) throws PortalException{
		try {
			if(compressedObj instanceof String) {
				return (JSONObject) new JSONParser().parse(CommonUtil.decompress((String)compressedObj));
			}else {
				return (JSONObject) compressedObj;
			}
		} 
		catch (ParseException e) {
			log.info(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.UNABLE_TO_DECOMPRESS);

		}
	}
	public static Date subtractDays(Date date, Integer no_of_days) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.DATE,-no_of_days);
		return cal.getTime();
	}
	public static Date addDate(Date date, Integer no_of_days) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.DATE,no_of_days);
		return cal.getTime();
	}
	public static Date addSeconds(Date date, Integer no_of_seconnds) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.SECOND,no_of_seconnds);
		return cal.getTime();
	}
	
	public static String strLeftPad(String str, String appd_str, int length) {
		return StringUtils.leftPad(str, length, appd_str);
	}
	
	public static void commonValidation(PortalSession portalSession, CommonRequestDTO req) throws PortalException {
		log.info("request type" + req.getReq_type());
		if (req.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)) {
			CommonUtil.validateMandatoryInput(req.getSign(), TypeConstants.MESSAGE_HASH_LENGTH,
					PortalException.MESSAGE_HASH_INVALID);
			CommonUtil.validateMandatoryInput(req.getId(), TypeConstants.INSTITUTION_LENGTH,
					PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(req.getInstn_id(), TypeConstants.INSTITUTION_LENGTH,
					PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateNonMandatoryNum(req.getTime(), TypeConstants.TIME_MAX_LENGTH,
					PortalException.INVALID_TIME_DATA);
			if (!req.getId().equals(req.getInstn_id())) {
				if (!MerchantUtil.merchantBelongsToAggregator(portalSession, req.getId(), req.getInstn_id())) {
					throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
				}
			}
			req.setUser_id(Constants.EMPTY_STRING);
			req.setFmt_user_id(Constants.EMPTY_STRING);
			
			//In signature based authentication, reset the value of token even if it is passed.
			req.setToken(Constants.EMPTY_STRING);
		} else {
			String auth_value = portalSession.getObject(Constants.AUTH_TEST).toString();
			log.info("auth value" + auth_value);
			CommonUtil.validateMandatoryInput(req.getToken(), TypeConstants.TOKEN_LENGTH,
					PortalException.TOKEN_LENGTH_INVALID);
			CommonUtil.validateMandatoryInput(req.getInstn_id(), TypeConstants.INSTITUTION_LENGTH,
					PortalException.INSTITUTION_ID_INVALID);
			
			CommonUtil.validateMandatoryInput(req.getUser_id(), TypeConstants.USER_ID_LENGTH,
					PortalException.USER_ID_INVALID);
			CommonUtil.validateNonMandatoryInput(req.getFmt_user_id(), TypeConstants.USER_ID_LENGTH,
					PortalException.INVALID_FMT_USER_ID);
			if (auth_value.equalsIgnoreCase(Constants.NO) == true) {
				Uaut_Table user = UserUtil.getUserDetails(portalSession,  req.getInstn_id(), req.getUser_id());
				if (user == null) {
					throw new PortalException(PortalException.USER_ID_INVALID);
				}
				if (CommonUtil.isSet(req.getFmt_user_id())) {
					if (!user.getFmt_user_id().equals(req.getFmt_user_id())) {
						throw new PortalException(PortalException.INVALID_FMT_USER_ID);
					}
				}
			}
			
			/*In case of token based validation, Id value will not be passed. But the understanding is that
			 *  Id will always be same as instn_id. Hence re-setting the value of Id with instn_id*/
			req.setId(req.getInstn_id());
			
			//Though the attribute is not used at this point of time, validation is being done.
			CommonUtil.validateNonMandatoryNum(req.getTime(), TypeConstants.TIME_MAX_LENGTH,
					PortalException.INVALID_TIME_DATA);
		}
		if (CommonUtil.isSet(req.getId()) == false) {
			req.setId(req.getInstn_id());
		}
		return;
	}
	
	public static boolean checkIfJSONContainsATrueValueForTheKey(Object jsonObj ,String key ) {
		if(jsonObj!=null) {
			JSONObject json = (JSONObject) jsonObj;
			if(json.containsKey(key) && 
					CommonUtil.getStringValueFromJson(json,key).equals(Constants.YES)) {
				return true;
			}
		}
		return false;
	}
	
	public static String getContentType(String file_type) {
		if(file_type.equals("csv")) {
			return "text/csv";
		}else if(file_type.equals("txt")) {
			return "text/plain";
		}else if(file_type.equals("xls")) {
			return "application/ms-excel";
		}else if(file_type.equals("xlsx")) {
			return "application/ms-excel";
		}
		return "text/plain";
	}

	public static void addValueToStringBufferWithDelim(StringBuffer keyString,String elem, String delimiter) {
		if(keyString.length()==0) {
			keyString.append(elem);
		}else {
			keyString.append(delimiter + elem);
		}
	}

	public static String getPaymentSubStatusAbbreviation(String sub_status) {
		if(isSet(sub_status)) {
			switch(sub_status) {
				case "I": return "Initiated";
				case "C" : return "Completed";
				case "P" : return "Partial Pay";
				case "X" : return "Cancelled";
				case "R" : return "Reversed";
				case "E" : return "Reversal";
				case "F" : return "Failed";
				case "N" : return "Pending Confirmation";
				case "J" : return "Rejected";
				case "V" : return "Partial Reversed";
				case "D" : return "Expired";
				case "G" : return "Others";
				default : return "N/A";
			}
		}else {
			return "N/A";
		}
	}
	
	public static String convertJsonToStringForDW(String addnl_info) {
		if(CommonUtil.isSet(addnl_info)) {
			try {
				JSONObject json = createJsonObjFromObj(addnl_info);
				if(json==null) {
					return addnl_info;
				}else {
					if(json.keySet().size()==2 && json.containsKey(Constants.STORE_ID) && json.containsKey(Constants.STORE_NAME) ) {
						return "";	
					}
					StringBuffer resultStr = new StringBuffer();
					@SuppressWarnings("unchecked")
					Iterator<String> itr = json.keySet().iterator();
					while(itr.hasNext()) {
						String key = itr.next();
						String keyValue = key + Constants.JSON_DELIMITTER + getStringFromObj(json.get(key));
						addValueToStringBufferWithDelim(resultStr, keyValue, Constants.COMMA_DELIMITER);
					}
					return resultStr.toString();
				}
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
			return addnl_info;
		}else {
			return "";
		}
	}
	public static String fetchPaymentModesFromPaymentList(ArrayList<InquirePaymentAuthDetail> pay_list) {
		if(pay_list.size()>0) {
			Iterator<InquirePaymentAuthDetail> itr  = pay_list.iterator();
			StringBuffer pay_type_str = new StringBuffer();
			while(itr.hasNext()) {
				InquirePaymentAuthDetail payData = itr.next();
				addValueToStringBufferWithDelim(pay_type_str, fetchPaymentMode(payData.getAddress_type()), Constants.COMMA_DELIMITER);
			}
			return pay_type_str.toString();
		}else {
			return "";
		}
	}
	public static String fetchPayerDtlsFromPaymentList(ArrayList<InquirePaymentAuthDetail> pay_list) {
		if(pay_list.size()>0) {
			Iterator<InquirePaymentAuthDetail> itr  = pay_list.iterator();
			StringBuffer payer_type_str = new StringBuffer();
			while(itr.hasNext()) {
				InquirePaymentAuthDetail payData = itr.next();
				if(payData.getAddress_type().equals("C")||payData.getAddress_type().equals("D")) {
					addValueToStringBufferWithDelim(payer_type_str, payData.getCard_holder_name(), Constants.COMMA_DELIMITER);
				}else if(payData.getAddress_type().equals("U")){
					addValueToStringBufferWithDelim(payer_type_str, payData.getAddress(), Constants.COMMA_DELIMITER);
				}
			}
			return payer_type_str.toString();
		}else {
			return "";
		}
	}

	public static Date getPrevDate(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.DATE, -1);
		return cal.getTime();		
	}
	public static Date getWeekStart(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setFirstDayOfWeek(Calendar.MONDAY);
		cal.setTime(date);
		cal.set(Calendar.DAY_OF_WEEK,cal.getFirstDayOfWeek());
		return cal.getTime();		
	}
	public static Date getWeekEnd(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(getWeekStart(date));
		cal.add(Calendar.DATE, 6);
		return cal.getTime();		
	}
	public static Date getMonthStart(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.DAY_OF_MONTH,1);
		return cal.getTime();
	}
	public static String convertExtnToPackage(String extnUrl){
		StringBuilder stringBuilder=new StringBuilder();
		String[] split = extnUrl.split("\\/");
		boolean addDot=false;
		for(int i=0;i < split.length;i++){
			if (CommonUtil.isSet(split[i])){
				if(addDot==false){
					addDot=true;
				}
				else {
					stringBuilder.append(".");
				}
				stringBuilder.append(split[i]);
			}
		}
		return stringBuilder.toString();
	}
	public static java.sql.Date getCurrentDBDate(PortalSession portalSession) {
		return (new java.sql.Date(CommonUtil.setDateStart(DBUtil.getDBDate(portalSession)).getTime()));
	}
	
	public static java.sql.Date getSqlDateObjFromString(String dateStr, String exceptionCode) throws PortalException {
		java.util.Date dateObj = CommonUtil.validateDateFormat(dateStr, Constants.DATE_REQ_FORMAT, exceptionCode);
		return (new java.sql.Date(dateObj.getTime()));
	}

	public static void validatePaymentType(PortalSession portalSession,	String payment_type) throws PortalException {
		final String paymentTypes="|CC|DC|NB|WT|OW|UP|VA|AM|";
		if(paymentTypes.contains(payment_type)==false){
			throw new PortalException(PortalException.INVALID_PAYMENT_TYPE);
		}
		return;
	}
	public static String[] splitStringOnDelimiter(String list_str,String delim) {
		return list_str.split(Pattern.quote(delim));
	}
	public static String createCSV(JSONObject fileMeta, JSONArray responseResult) {
		StringBuffer sb= new StringBuffer();
		JSONArray sheets=(JSONArray) fileMeta.get(UploadConstants.SHEETS);
		if(sheets != null){
			for ( int i=0; i < sheets.size();i++){
				JSONObject sheetInfo=(JSONObject) sheets.get(i);
				JSONArray headers=(JSONArray) sheetInfo.get(UploadConstants.HEADERS);
				if(headers !=null){
					sb.append(createCSVHeaderDataString(headers));
					/*Records of CSV*/
					sb.append(createCSVRecordsData(headers, responseResult,(long)sheetInfo.get(UploadConstants.START_NUM),(long)sheetInfo.get(UploadConstants.END_NUM)));
				}
			}
		}
		return sb.toString();
	}

	private static String createCSVHeaderDataString(JSONArray headers) {
		StringBuffer sb = createCSVHeaderData(headers);
		return sb.toString();
	}

	private static String createCSVRecordsData(JSONArray headers,
			JSONArray responseResult, long s, long e) {
		StringBuffer sb= new StringBuffer();
		
		for ( int i=(int)s; i <= (int)e; i ++) {
			JSONObject request = (JSONObject)responseResult.get((int)i);
			for (int j=0; j < headers.size();j++) {
				if (j > 0) {
	                sb.append(',');
	            }
				String value= CommonUtil.getStringFromObj(request.get(headers.get(j)));
				if (value.length() > 0 && (value.indexOf(',') >= 0 ||
                        value.indexOf('\n') >= 0 ||value.indexOf('\r') >= 0 ||
                        value.indexOf(0) >= 0 || value.charAt(0) == '"')) {
                    sb.append('"');
                    int length = value.length();
                    for (int k = 0; k < length; k ++) {
                        char c = value.charAt(k);
                        if (c >= ' ' && c != '"') {
                            sb.append(c);
                        }
                    }
                    sb.append('"');
                } else {
                    sb.append(value);
                }
            }	
			sb.append('\n');
		}
		return sb.toString();
	}
	public static List<Character> splitStringOnDelimiterAndReturnChar(String list_str,String delim) {
		String[] str=list_str.split(delim);
		//Character[] list = null ;
		List<Character> char_list=new ArrayList();
		for(int i=0;i<str.length;i++ ) {
			log.debug(str[i]);
		}
		for(int i=0;i<str.length;i++) {
			char_list.add(str[i].charAt(0));
			log.debug(str[i].charAt(0));
			
			//list[i]=str[i].charAt(0);
		}
		
		return char_list;
	}

	public static JSONObject fetchRequestParams(String fileName,JSONArray paramArray) {
		if(paramArray == null ) {
			return null;
		}
		try {
			
			JSONObject requestParams= new JSONObject();
			for (int i=0; i < paramArray.size();i++) {
				JSONObject paramMeta= (JSONObject) paramArray.get(i);
				String id=(String) paramMeta.get(UploadConstants.ID);
				String extractRegex=(String)paramMeta.get(UploadConstants.EXTRACT);
				Long index=(Long) paramMeta.get(UploadConstants.INDEX);
				String type=(String)paramMeta.get(UploadConstants.TYPE);
				String value="";
				String tmpVal="";
				try {
					Pattern pattern = Pattern.compile(extractRegex);
					Matcher matcher = pattern.matcher(fileName);
					for (int j =0; j < index;j++){
						matcher.find();
					}
					if(matcher.find()) {
						tmpVal=matcher.group(0);
					}
				}
				catch(Exception e) {
					e.printStackTrace();
				}
				
				if (type.equalsIgnoreCase(UploadConstants.STRING)){
					value=tmpVal;
				}
				else if (type.equalsIgnoreCase(UploadConstants.MASSAGE)){
					String regex=(String) paramMeta.get(UploadConstants.REGEX);
					String replacement=(String) paramMeta.get(UploadConstants.REPLACEMENT);
					if(CommonUtil.isSet(regex) && CommonUtil.isSet(replacement)){
						value=tmpVal.replaceAll(regex, replacement);
					}
					else {
							value=tmpVal;
					}
				}
				else if (type.equalsIgnoreCase(UploadConstants.DATEWITHTIME)){
					Date date=DateUtil.getDateFromString(tmpVal,(String) paramMeta.get(UploadConstants.FORMAT));
					if(date != null){
						SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
						value=cdf.format(date);
					}
					else {
						value="";
					}
				}
				else if (type.equalsIgnoreCase(UploadConstants.DATE)){
					Date date=DateUtil.getDateFromString(tmpVal,(String) paramMeta.get(UploadConstants.FORMAT));
					if(date != null){
						SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
						value=cdf.format(date);
					}
					else {
						value="";
					}
				}
				else if (type.equalsIgnoreCase(UploadConstants.MAP)){
					JSONObject mapper=(JSONObject) paramMeta.get(UploadConstants.MAP);
					value = (String) mapper.get(tmpVal.toUpperCase());
					if (value == null){
						value=(String) mapper.get(UploadConstants.DEFAULT);
					}
					
				}else if(type.equalsIgnoreCase(UploadConstants.DEFAULT)){
					value=(String) paramMeta.get(UploadConstants.VALUE);
					if (value==null){
						value="";
					}
				}
				requestParams.put(id, value);
			}
			return requestParams;
		
			
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		return null;
		
	}
	
	public static Object createJavaObjectFromJson(String response, Class valueType) throws PortalException{
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		try {
			return objectMapper.readValue(response,valueType);
		} catch (IOException e) {	
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	
	public static String getBetBatchID(PortalSession portalSession) {
		return BatchConstants.BATCH_ID_PREFIX + DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, Constants.BET_SEQ).toString();
	}

	public static boolean checkIfRequestIsSuccess(CommonRequestDTO req) {
		if(req.getResp_code().equals(PortalException.SUCCESSFUL)
				|| req.getResp_code().equals(PortalException.getCode(PortalException.SUCCESSFUL))
				|| req.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
			return true;
		}
		return false;
	}
}

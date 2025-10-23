package com.fonepaisa.portal.common;

import static org.junit.Assert.*;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Calendar;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.junit.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.db.core.TokenInformation;
import com.fonepaisa.portal.dto.common.InvoiceTableData;
import com.fonepaisa.portal.exception.PortalException;

public class CommonUtilTest {
	static Logger log = Logger.getLogger(CommonUtilTest.class.getName());
	@Test
	public void testReplace() {
		String rrn = "Nischal (adhfs)'s";
		System.out.println(rrn);
		System.out.println(rrn.replaceAll("[\\(?\\)?'?]", " "));
	}

	private void checkSuccess(String password){
		if (CommonUtil.validatePassword(password)){
			log.info("Success: "+ password);
		}
		else if (CommonUtil.validatePassword(password)){
			log.info("Failed: "+ password);
			fail("Should have gone thru");
		}
	}
	private void checkFailure(String password){
		if (CommonUtil.validatePassword(password)){
			log.info("Failed: "+ password);
			fail("Should not have gone thru");
		}
		else if (CommonUtil.validatePassword(password)){
			log.info("Success: "+ password);
		}
	}
	@Test
	public void testreplace() {
		String url = "/portal/app/views/add_credits.html";
		System.out.println(url);
		System.out.println(url.replaceAll("\\w+.html","logout.html"));
	}
	@Test
	public void testSuccess() {
		checkSuccess("fonePaisa@123");
	}
	@Test
	public void testSuccess2() {
		checkSuccess("Fonepaisa@123");
	}
	@Test
	public void testNoUpper() {
		checkFailure("fonepaisa@123");
		
	}
	@Test
	public void testNoLower() {
		checkFailure("FONEPAISA@123");
		
	}
	@Test
	public void testNoNumeric() {
		checkFailure("fonePaisa@abc");
			
	}
	@Test
	public void testNoSpecialCharacter() {
		checkFailure("fonePaisa1123");
	} 
	@Test
	public void testLength() {
		checkFailure("Ps@123");
	}
	@Test
	public void testEvent() {
		String output = CommonUtil.getEvent("/pos/payments");
		System.out.println("EVENT "+output);
	}
	@Test
	public void checkEmail() {
		System.out.println("EVENT "+CommonUtil.validateEmail("revoorunischal@gmail.com", TypeConstants.EMAIL_LENGTH));
	}
	@Test
	public void testSrlNum() {
		String output; 
		output= CommonUtil.getPaymentRequestSrlNum(1);
		System.out.println("srlNum 1 -----["+output+"]");
		output= CommonUtil.getPaymentRequestSrlNum(51);
		System.out.println("srlNum 51 -----["+output+"]");
		output = CommonUtil.getPaymentRequestSrlNum(62);
		System.out.println("srlNum 62 -----["+output+"]");
		output = CommonUtil.getPaymentRequestSrlNum(62*62);
		System.out.println("srlNum 62*62 ----["+output+"]");
		output = CommonUtil.getPaymentRequestSrlNum(61*61*60);
		System.out.println("srlNum 61*61*61 ----["+output+"]");
	}
	@Test
	public void testFormatSrlNum() {
		String output;
		int maxlen=61*61*60;
		JSONObject listofSrlNum=new JSONObject();
		for (int i=0; i < maxlen ; i++){
			String srlnum=CommonUtil.getPaymentRequestSrlNum(i);
			String integerStr=(String) listofSrlNum.get(srlnum);
			if (integerStr == null){
				listofSrlNum.put(srlnum, String.valueOf(i));
			}
			else {
				fail(integerStr + "and"+ i +" gave same result. "+srlnum);	
			}
			
		}
	}
	@Test
	public void testMaskedCard(){
		boolean isCard=false;
		if (CommonUtil.maskedCardFormat("512345*******1234")){
			System.out.println("1: is right");
		}
		else {
			System.out.println("1: is wrong");
		}
		
		if (CommonUtil.maskedCardFormat("A5*******1234")){
			System.out.println("2: is wrong");
		}
		else {
			System.out.println("2: is right");
		}
		
		if (CommonUtil.maskedCardFormat("A51234")){
			System.out.println("3: is wrong");
		}
		else {
			System.out.println("3: is right");
		}
		
		if (CommonUtil.maskedCardFormat("512345XXXXXXX1234")){
			System.out.println("4: is right");
		}
		else {
			System.out.println("4: is wrong");
		}
		if (CommonUtil.maskedCardFormat("ABCDEFGHIJKL")){
			System.out.println("4: is wrong");
		}
		else {
			System.out.println("4: is right");
		}
	}
	@Test
	public void encodeToken() throws JsonProcessingException {
		TokenInformation output=TokenUtil.createTokenInformation("123456789012346", "ICIC000002", "ABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZ");
		System.out.println( CommonUtil.isValidAccountName("NAa"));
		ObjectMapper mapper = new ObjectMapper();
		System.out.println(output);
		log.info(mapper.writeValueAsString(output));
	}
	@Test
	public void getAuthCode() {
		System.out.println(CommonUtil.generateAuthCode("99999999"));
		System.out.println(CommonUtil.generateAuthCode("999999"));
		System.out.println(CommonUtil.generateAuthCode("9999"));
		System.out.println(CommonUtil.generateAuthCode("99"));
		System.out.println(CommonUtil.generateAuthCode("00"));
		System.out.println(CommonUtil.generateAuthCode(""));
		
		System.out.println(CommonUtil.generateAuthCode("99999999"));
		System.out.println(CommonUtil.generateAuthCode("999999"));
		System.out.println(CommonUtil.generateAuthCode("9999"));
		System.out.println(CommonUtil.generateAuthCode("99"));
		System.out.println(CommonUtil.generateAuthCode("00"));
		System.out.println(CommonUtil.generateAuthCode(""));
	}
	@Test
	public void compressAndDecomporess() throws IOException, PortalException{
		String outStr;
		String str="{date:0731,payer_list:[{bank_acct:,fee:0.00,mobile_no:,amt:10.00,bal:0.00,instn_id:M0001,notify:,revd_amt:0.00,pg_addnl:,auth_type_2:,auth_type_3:,virtual_address:,bank_id:,auth_type_1:,pg_reference:784369,email:,ver:1,pg_txn_id:,address:7204853405@upi,fee_tax:0.00,address_type:U,auth_details_1:,auth_details_3:,rev_amt:0.00,auth_details_2:,addnl_info:,fmt_customer_id:,nick_name:,name:payer_detail,pg_id:indusupi,tran_amt:10.00,customer_id:,crncy:,status:E}],MTI:S,orig_device_id:,fee:0.00,discount:0.00,RRN:073119291598,revd_amt:0.00,reference:784369,req_id:,acquiring_device:8,invoice_amt:10.00,orig_device_type:r,subvent_amt:0.00,payment_date:,payer_dependent_id:,payment_short_code:,ver:1,fee_tax:0.00,rev_amt:0.00,payment_reference:180731195704w6k,payee_list:[{ver:1,address:M0001,address_type:M,bank_acct:,rev_amt:0.00,addnl_info:,mobile_no:,amt:10.00,fmt_customer_id:,bal:0.00,instn_id:M0001,notify:,revd_amt:0.00,virtual_address:ZZZZ#scollect@internal_,bank_id:,nick_name:,name:payee_detail,pg_id:,pg_reference:,customer_id:,crncy:,email:,status:A}],user_id:,transfer_amount:10.00,name:process_payment,__CONTEXT__:M0001,msg_type:O,crncy:,status:N,note:1-ZZZZ,response_code:0000,mobile_no:,rev_request:,instn_id:IBL,notify:,response_msg:Payment is successful,invoice_date:,total:10.00,trace_flg:,rev_reference:,invoice_type:,subvent:,email:,originator_entity:IBL,store_id:S1,m_app_hdr:{need_response:true,ver:1,cookie:,x_mvk_dev_id:,x_ua_is_cueme:false,http_host:devdc.fonepaisa.com,http_port:8888,content_type:application/json; charset=UTF-8,name:mvk_app_hdr,x_mvk_options:,tracking_id:bf5580cc6d084fb7b2143e96ff541a59,query_string:,url_path:/mvk_ws},invoice_upto_date:,addnl_info:,fmt_user_id:,trace_filename:,token:,event_id:CLLCT,txn_type:IE,msg_hash:416334eb123cfdaebc0eef3d68aa7f0e65be97acb3d6b3ce315b2892ad29130c1927dfeea8df0efc93953ef10d972858232c5b1b9043e04a0a20906ef47621be5776dec90c565c320b594197c71e58ef6bd91b6e0b876c689f7195ed9fb9793a9ce73fd5f3574abaff72d788ba50173b60a3759075eda5664d60e8d7504d1b0f,stan:291598,msg_ver:0.1,time:190700,created_date:2018-07-31 00:00:00} {date:0731,payer_list:[{bank_acct:,fee:0.00,mobile_no:,amt:10.00,bal:0.00,instn_id:M0001,notify:,revd_amt:0.00,pg_addnl:,auth_type_2:,auth_type_3:,virtual_address:,bank_id:,auth_type_1:,pg_reference:784369,email:,ver:1,pg_txn_id:,address:7204853405@upi,fee_tax:0.00,address_type:U,auth_details_1:,auth_details_3:,rev_amt:0.00,auth_details_2:,addnl_info:,fmt_customer_id:,nick_name:,name:payer_detail,pg_id:indusupi,tran_amt:10.00,customer_id:,crncy:,status:E}],MTI:S,orig_device_id:,fee:0.00,discount:0.00,RRN:073119291598,revd_amt:0.00,reference:784369,req_id:,acquiring_device:8,invoice_amt:10.00,orig_device_type:r,subvent_amt:0.00,payment_date:,payer_dependent_id:,payment_short_code:,ver:1,fee_tax:0.00,rev_amt:0.00,payment_reference:180731195704w6k,payee_list:[{ver:1,address:M0001,address_type:M,bank_acct:,rev_amt:0.00,addnl_info:,mobile_no:,amt:10.00,fmt_customer_id:,bal:0.00,instn_id:M0001,notify:,revd_amt:0.00,virtual_address:ZZZZ#scollect@internal_,bank_id:,nick_name:,name:payee_detail,pg_id:,pg_reference:,customer_id:,crncy:,email:,status:A}],user_id:,transfer_amount:10.00,name:process_payment,__CONTEXT__:M0001,msg_type:O,crncy:,status:N,note:1-ZZZZ,response_code:0000,mobile_no:,rev_request:,instn_id:IBL,notify:,response_msg:Payment is successful,invoice_date:,total:10.00,trace_flg:,rev_reference:,invoice_type:,subvent:,email:,originator_entity:IBL,store_id:S1,m_app_hdr:{need_response:true,ver:1,cookie:,x_mvk_dev_id:,x_ua_is_cueme:false,http_host:devdc.fonepaisa.com,http_port:8888,content_type:application/json; charset=UTF-8,name:mvk_app_hdr,x_mvk_options:,tracking_id:bf5580cc6d084fb7b2143e96ff541a59,query_string:,url_path:/mvk_ws},invoice_upto_date:,addnl_info:,fmt_user_id:,trace_filename:,token:,event_id:CLLCT,txn_type:IE,msg_hash:416334eb123cfdaebc0eef3d68aa7f0e65be97acb3d6b3ce315b2892ad29130c1927dfeea8df0efc93953ef10d972858232c5b1b9043e04a0a20906ef47621be5776dec90c565c320b594197c71e58ef6bd91b6e0b876c689f7195ed9fb9793a9ce73fd5f3574abaff72d788ba50173b60a3759075eda5664d60e8d7504d1b0f,stan:291598,msg_ver:0.1,time:190700,created_date:2018-07-31 00:00:00} {date:0731,payer_list:[{bank_acct:,fee:0.00,mobile_no:,amt:10.00,bal:0.00,instn_id:M0001,notify:,revd_amt:0.00,pg_addnl:,auth_type_2:,auth_type_3:,virtual_address:,bank_id:,auth_type_1:,pg_reference:784369,email:,ver:1,pg_txn_id:,address:7204853405@upi,fee_tax:0.00,address_type:U,auth_details_1:,auth_details_3:,rev_amt:0.00,auth_details_2:,addnl_info:,fmt_customer_id:,nick_name:,name:payer_detail,pg_id:indusupi,tran_amt:10.00,customer_id:,crncy:,status:E}],MTI:S,orig_device_id:,fee:0.00,discount:0.00,RRN:073119291598,revd_amt:0.00,reference:784369,req_id:,acquiring_device:8,invoice_amt:10.00,orig_device_type:r,subvent_amt:0.00,payment_date:,payer_dependent_id:,payment_short_code:,ver:1,fee_tax:0.00,rev_amt:0.00,payment_reference:180731195704w6k,payee_list:[{ver:1,address:M0001,address_type:M,bank_acct:,rev_amt:0.00,addnl_info:,mobile_no:,amt:10.00,fmt_customer_id:,bal:0.00,instn_id:M0001,notify:,revd_amt:0.00,virtual_address:ZZZZ#scollect@internal_,bank_id:,nick_name:,name:payee_detail,pg_id:,pg_reference:,customer_id:,crncy:,email:,status:A}],user_id:,transfer_amount:10.00,name:process_payment,__CONTEXT__:M0001,msg_type:O,crncy:,status:N,note:1-ZZZZ,response_code:0000,mobile_no:,rev_request:,instn_id:IBL,notify:,response_msg:Payment is successful,invoice_date:,total:10.00,trace_flg:,rev_reference:,invoice_type:,subvent:,email:,originator_entity:IBL,store_id:S1,m_app_hdr:{need_response:true,ver:1,cookie:,x_mvk_dev_id:,x_ua_is_cueme:false,http_host:devdc.fonepaisa.com,http_port:8888,content_type:application/json; charset=UTF-8,name:mvk_app_hdr,x_mvk_options:,tracking_id:bf5580cc6d084fb7b2143e96ff541a59,query_string:,url_path:/mvk_ws},invoice_upto_date:,addnl_info:,fmt_user_id:,trace_filename:,token:,event_id:CLLCT,txn_type:IE,msg_hash:416334eb123cfdaebc0eef3d68aa7f0e65be97acb3d6b3ce315b2892ad29130c1927dfeea8df0efc93953ef10d972858232c5b1b9043e04a0a20906ef47621be5776dec90c565c320b594197c71e58ef6bd91b6e0b876c689f7195ed9fb9793a9ce73fd5f3574abaff72d788ba50173b60a3759075eda5664d60e8d7504d1b0f,stan:291598,msg_ver:0.1,time:190700,created_date:2018-07-31 00:00:00} {date:0731,payer_list:[{bank_acct:,fee:0.00,mobile_no:,amt:10.00,bal:0.00,instn_id:M0001,notify:,revd_amt:0.00,pg_addnl:,auth_type_2:,auth_type_3:,virtual_address:,bank_id:,auth_type_1:,pg_reference:784369,email:,ver:1,pg_txn_id:,address:7204853405@upi,fee_tax:0.00,address_type:U,auth_details_1:,auth_details_3:,rev_amt:0.00,auth_details_2:,addnl_info:,fmt_customer_id:,nick_name:,name:payer_detail,pg_id:indusupi,tran_amt:10.00,customer_id:,crncy:,status:E}],MTI:S,orig_device_id:,fee:0.00,discount:0.00,RRN:073119291598,revd_amt:0.00,reference:784369,req_id:,acquiring_device:8,invoice_amt:10.00,orig_device_type:r,subvent_amt:0.00,payment_date:,payer_dependent_id:,payment_short_code:,ver:1,fee_tax:0.00,rev_amt:0.00,payment_reference:180731195704w6k,payee_list:[{ver:1,address:M0001,address_type:M,bank_acct:,rev_amt:0.00,addnl_info:,mobile_no:,amt:10.00,fmt_customer_id:,bal:0.00,instn_id:M0001,notify:,revd_amt:0.00,virtual_address:ZZZZ#scollect@internal_,bank_id:,nick_name:,name:payee_detail,pg_id:,pg_reference:,customer_id:,crncy:,email:,status:A}],user_id:,transfer_amount:10.00,name:process_payment,__CONTEXT__:M0001,msg_type:O,crncy:,status:N,note:1-ZZZZ,response_code:0000,mobile_no:,rev_request:,instn_id:IBL,notify:,response_msg:Payment is successful,invoice_date:,total:10.00,trace_flg:,rev_reference:,invoice_type:,subvent:,email:,originator_entity:IBL,store_id:S1,m_app_hdr:{need_response:true,ver:1,cookie:,x_mvk_dev_id:,x_ua_is_cueme:false,http_host:devdc.fonepaisa.com,http_port:8888,content_type:application/json; charset=UTF-8,name:mvk_app_hdr,x_mvk_options:,tracking_id:bf5580cc6d084fb7b2143e96ff541a59,query_string:,url_path:/mvk_ws},invoice_upto_date:,addnl_info:,fmt_user_id:,trace_filename:,token:,event_id:CLLCT,txn_type:IE,msg_hash:416334eb123cfdaebc0eef3d68aa7f0e65be97acb3d6b3ce315b2892ad29130c1927dfeea8df0efc93953ef10d972858232c5b1b9043e04a0a20906ef47621be5776dec90c565c320b594197c71e58ef6bd91b6e0b876c689f7195ed9fb9793a9ce73fd5f3574abaff72d788ba50173b60a3759075eda5664d60e8d7504d1b0f,stan:291598,msg_ver:0.1,time:190700,created_date:2018-07-31 00:00:00}";
		for (int i =0; i < 8 ; i++){
			str=str+str;
		}
		outStr=CommonUtil.compress(str);
		System.out.println("InputLen :"+str.length()+" OutputLen :"+outStr.length() + "Conversion :"+ (str.length()/outStr.length()));
		String retStr=CommonUtil.decompress(outStr);
		System.out.println("RetLen :"+retStr.length()+" OutputLen :"+outStr.length());
		
	
	}
	
	@Test
	public void convertClobToJsonObj() {
		String message = "[{\"name\":\"India\",\"code\":\"IND\"}]";
		//String message = "[{\"name\":\"Andaman and nicobar islands\",\"code\":\"AN\"},{\"name\":\"Andhra pradesh\",\"code\":\"AP\"},{\"name\":\"Arunachal pradesh\",\"code\":\"AR\"},{\"name\":\"Assam\",\"code\":\"AS\"},{\"name\":\"Bihar\",\"code\":\"BR\"},{\"name\":\"Chandigarh\",\"code\":\"CH\"},{\"name\":\"Chhattisgarh\",\"code\":\"CT\"},{\"name\":\"Dadra and nagar haveli\",\"code\":\"DN\"},{\"name\":\"Daman and diu\",\"code\":\"DD\"},{\"name\":\"Delhi\",\"code\":\"DL\"},{\"name\":\"Goa\",\"code\":\"GA\"},{\"name\":\"Gujarat\",\"code\":\"GJ\"},{\"name\":\"Haryana\",\"code\":\"HR\"},{\"name\":\"Himachal pradesh\",\"code\":\"HP\"},{\"name\":\"Jammu and kashmir\",\"code\":\"JK\"},{\"name\":\"Jharkhand\",\"code\":\"JH\"},{\"name\":\"Karnataka\",\"code\":\"KA\"},{\"name\":\"Kerala\",\"code\":\"KL\"},{\"name\":\"Lakshadweep\",\"code\":\"LD\"},{\"name\":\"Madhya pradesh\",\"code\":\"MP\"},{\"name\":\"Maharashtra\",\"code\":\"MH\"},{\"name\":\"Manipur\",\"code\":\"MN\"},{\"name\":\"Meghalaya\",\"code\":\"ML\"},{\"name\":\"Mizoram\",\"code\":\"MZ\"},{\"name\":\"Nagaland\",\"code\":\"NL\"},{\"name\":\"Odisha\",\"code\":\"OR\"},{\"name\":\"Puducherry\",\"code\":\"PY\"},{\"name\":\"Punjab\",\"code\":\"PB\"},{\"name\":\"Rajasthan\",\"code\":\"RJ\"},{\"name\":\"Sikkim\",\"code\":\"SK\"},{\"name\":\"Tamil nadu\",\"code\":\"TN\"},{\"name\":\"Telangana\",\"code\":\"TG\"},{\"name\":\"Tripura\",\"code\":\"TR\"},{\"name\":\"Uttar pradesh\",\"code\":\"UP\"},{\"name\":\"Uttarakhand\",\"code\":\"UT\"},{\"name\":\"Uttaranchal\",\"code\":\"UT\"},{\"name\":\"West bengal\",\"code\":\"WB\"}]";
		System.out.println("input value : " + message);
		JSONObject jsonObj = new JSONObject(); 
		try {
			String json_str = "";
			if(message instanceof String) {
				json_str = (String) message;
			} else {
				ObjectMapper mapper = new ObjectMapper();
				json_str = mapper.writeValueAsString(message);				
			}
			JSONArray jsonArr 	= new JSONArray();
			JSONParser parser   = new JSONParser();
			jsonArr = (JSONArray) parser.parse(json_str);
			
			int jsonArrLen = jsonArr.size();
			
			for(int i = 0; i < jsonArrLen; i++) {
				JSONObject tmpJsonObj = (JSONObject)jsonArr.get(i);
				jsonObj.put(tmpJsonObj.get("code"),tmpJsonObj.get("name"));
			}
			
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		
		System.out.println("return value : " + jsonObj.toJSONString());
	}
	
	@Test
	public void getTimeDiff() {
		String[][] strArr = new String[10][10];
		strArr[0][0] = "2018-09-11 14:06:29|2018-09-11 14:06:34";
		/*
		2018-09-11 16:11:42
		
		2018-09-11 16:11:43|2018-09-11 16:11:48
		*/
	}
	@Test
	public void getsetup() throws FileNotFoundException, IOException, ParseException{
		String setup_file="/Volumes/Data/fpweb/sampletestcase/uplcnt_resp.txt";
		JSONObject jsonObj = (JSONObject) (new JSONParser()).parse(new FileReader(setup_file));

		System.out.println(jsonObj.get("content"));
	}
	@Test
	public void testreplaceAll(){
			String inp="helpdesk.payables@tvscs.co.in;ranevikram390@gmail.com";
			String out=inp.replaceAll(";",",");
			System.out.println("out"+out);
	}	
	
	@Test
	public void testCreateJsonObjFromObj() throws ParseException {
		BigDecimal bigAmt = new BigDecimal(2000000000);
		JSONObject tmpObj = new JSONObject();
		tmpObj.put("amt", bigAmt);
		tmpObj.put("Test", "hello");
		//String json_str = tmpObj.toJSONString();
		String json_str = "{\"inv_reference\":\"42110000000000000000000000000000\",\"inv_cre_date\":\"2018-11-21\",\"buyer_party_id\":\"00006\",\"seller_party_id\":\"00005\",\"inv_id\":\"INV6751627\",\"inv_amt\":500000000.00,\"inv_date\":\"2018-11-21\",\"due_date\":\"2018-12-21\","
				+ "	\"total_inv_amt\":500000000.00,\"inv_item_details\":\"\",\"remarks\":\"\",\"tax_amt1\":0.00,\"tax_amt2\":0.00,\"tds_amt\":0.00,\"chrg_amt\":0,\"chrg_date\":\"2018-11-21\",\"status_flg\":\"A\","
				+ "\"pending_amt\":90000000009.99,\"paid_amt\":0,\"last_status_update_date\":\"2018-11-21\",\"raised_by_user_id\":\"8210000000\",\"raised_by_instn_id\":\"A675\",\"mod_count\":0,\"created_by\":\"A675-8210000000\",\"created_at\":\"2018-11-21\",\"last_edited_by\":\"A675-8210000000\",\"last_edited_at\":\"2018-11-21\"}";
		//String json_str = "\"pending_amt\":90000000009.99";
		System.out.println("json_str : " + json_str);
		JSONParser parser   = new JSONParser();
		JSONObject json = (JSONObject) parser.parse(json_str);
		System.out.println("json : " + json);
	}
	
	@Test
	public void testDueDate() throws PortalException {
		String dueDate = "2018-12-30 00:00:00";
		
		java.sql.Date sqlDate = new java.sql.Date(CommonUtil.setDateStart(
					CommonUtil.validateDateFormat(dueDate, Constants.DATE_REQ_FORMAT, 
					PortalException.INVALID_DUE_DATE)).getTime());
	}
	
	@Test
	public void testCalendarDate() throws PortalException {
		Calendar cal = Calendar.getInstance();
		java.util.Date fromDate = new java.sql.Date(cal.getTime().getTime());
		cal.add(Calendar.DATE, -90);
		java.util.Date toDate = new java.sql.Date(cal.getTime().getTime());
		System.out.println("fromDate : " + fromDate + ", toDate : " + toDate);
	}
}

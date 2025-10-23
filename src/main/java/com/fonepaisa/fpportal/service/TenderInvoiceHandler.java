package com.fonepaisa.fpportal.service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.message.MessageDrawer;

import java.util.Iterator;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.simple.JSONObject;
import org.json.simple.JSONArray;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.TenderInvoiceDTO;
import com.fonepaisa.fpportal.entity.BidderMasterTable;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FMTJoinFCT;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;
@Service("TenderInvoiceHandler")
@Transactional
public class TenderInvoiceHandler {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	DBHelperDAO dbHelperDao;
	protected static Logger log = Logger.getLogger(TenderInvoiceHandler.class);
	public void validate(TenderInvoiceDTO request) throws PortalException, ParseException, JSONException{
		if(request.getApp_number() != null && !request.getApp_number().isEmpty()){
			if(request.getApp_number().trim().isEmpty() || !CommonUtil.validateInput(request.getApp_number(),TypeConstants.APP_NUM_LENGTH)){
				throw new PortalException(PortalException.INVALID_APPLICATION_NUMBER);
			}
			if(dbHelperDao.check_tender_application(request.getApp_number()) == false){
				throw new PortalException(PortalException.INVALID_APPLICATION_NUMBER);
			}
		}else{
			if(request.getName() == null ||request.getName().trim().isEmpty() || request.getName().length() > TypeConstants.ACCOUNT_NAME_LENGTH){
				throw new PortalException(PortalException.INVALID_BIDDER_NAME);
			}
			if(request.getBid_company() == null || request.getBid_company().trim().isEmpty() || request.getBid_company().length() > TypeConstants.ACCOUNT_NAME_LENGTH){
				throw new PortalException(PortalException.INVALID_BIDDER_COMPANY);
			}
			if(request.getAddress() == null || request.getAddress().trim().isEmpty() ||request.getAddress().length() > TypeConstants.ADDRESS_LENGTH){
				throw new PortalException(PortalException.INVALID_BIDDER_ADDRESS);
			}
			if(request.getCity() == null || request.getCity().trim().isEmpty() || request.getCity().length() > TypeConstants.CITY_LENGTH){
				throw new PortalException(PortalException.INVALID_BIDDER_CITY);
			}
			if(request.getPostal_code() == null || request.getPostal_code().trim().isEmpty() ||request.getPostal_code().length() > TypeConstants.PINCODE_MAX_LENGTH){
				throw new PortalException(PortalException.INVALID_POSTAL_CODE);
			}
			if(request.getEmail() == null || request.getEmail().trim().isEmpty() || !CommonUtil.validateEmail(request.getEmail(),TypeConstants.EMAIL_LENGTH)){
				throw new PortalException(PortalException.INVALID_BIDDER_EMAIL);
			}
			if(!CommonUtil.validateMobile(request.getMobile())){
				throw new PortalException(PortalException.INVALID_BIDDER_MOBILE);
			}
		}
		if(request.getFees() == null){
			throw new PortalException(PortalException.INVALID_FEE_DETAIL);
		}else{
			JSONParser parser = new JSONParser();
			JSONArray fee_list = (JSONArray) parser.parse(request.getFees());
			if(fee_list == null || fee_list.isEmpty()){
				throw new PortalException(PortalException.INVALID_FEE_DETAIL);
			}else{
				Iterator<JSONObject> tenders_itr 	= fee_list.iterator();
				while(tenders_itr.hasNext()){
					JSONObject individual_fee  = tenders_itr.next(); 
					if((String)individual_fee.get("code") == null){
						throw new PortalException(PortalException.INVALID_FEE_CODE);
					}
					if((String)individual_fee.get("name") == null){
						throw new PortalException(PortalException.INVALID_FEE_NAME);
					}
					if((String)individual_fee.get("type") == null){
						throw new PortalException(PortalException.INVALID_FEE_TYPE);
					}
					Double amount = Double.parseDouble((String) individual_fee.get("amount"));
					if(amount  == null || amount.doubleValue() < 0){
						throw new PortalException(PortalException.INVALID_FEE_AMOUNT);
					}
				}
			}
		}
	}
	public BidderMasterTable insertBidderInfo(TenderInvoiceDTO request,java.sql.Date date){
		
		BidderMasterTable bidder_info = new BidderMasterTable();
		Calendar cal = Calendar.getInstance();
		bidder_info.setApp_num(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
		bidder_info.setSrl_num(uautDAO.getSequenceNum(Constants.BMT_SEQ));
		bidder_info.setTender_id(request.getTender_id());
		bidder_info.setInstn_id(request.getInstn_id());
		bidder_info.setName(request.getName());
		bidder_info.setBidder_company(request.getBid_company());
		bidder_info.setEmail(request.getEmail());
		bidder_info.setMobile(request.getMobile());
		bidder_info.setAddress(request.getAddress());
		bidder_info.setCity(request.getCity());
		bidder_info.setPostal_code(request.getPostal_code());
		bidder_info.setCreated_at(date);
		return bidder_info;
	}
	public ProcessPaymentVO createProcessPayment(TenderInvoiceDTO request, BidderMasterTable merchant_bidder, FMTJoinFCT fee_structure) {
		
		ProcessPaymentVO process_payment = new ProcessPaymentVO();
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		
		Calendar cal = Calendar.getInstance(); 
		process_payment.setReference(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
		process_payment.setDate(date);
		process_payment.setTime(time);
		process_payment.setStan(stan.toString());
		process_payment.setRRN(CommonUtil.getRRN(date,time,stan.toString()));
		process_payment.setOrigDeviceId(AATMAConstants.PORTAL_DEVICE_TYPE);
		process_payment.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		process_payment.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
		
		
		process_payment.setNote(fee_structure.getFee_list());
		
		process_payment.setInstnId(merchant_bidder.getInstn_id());
		process_payment.setTotal(fee_structure.getFees());
		process_payment.setInvoiceAmt(fee_structure.getFees());
		//{"search":"tender_id","biddr_name":"","city","company":"","mobile_no","app_num":"","tender_id":"","email_id":""}
		JSONObject bidder_info = new JSONObject();
		if(request.getTender_type().equals(Constants.UNKNOWN)){
			bidder_info.put(Constants.SEARCH, Constants.UNKNOWN+Constants.HYPHEN+merchant_bidder.getTender_id());
		}else if(request.getTender_type().equals(Constants.KNOWN)){
			bidder_info.put(Constants.SEARCH, merchant_bidder.getTender_id());
		}
		bidder_info.put(Constants.NAME, merchant_bidder.getName());
		bidder_info.put(Constants.CITY, merchant_bidder.getCity());
		bidder_info.put(Constants.MOBILE_NO,merchant_bidder.getMobile());
		bidder_info.put(Constants.EMAIL,merchant_bidder.getEmail());
		bidder_info.put(Constants.TENDER_ID,merchant_bidder.getTender_id());
		bidder_info.put(Constants.COMPANY_NAME,merchant_bidder.getBidder_company());
		bidder_info.put(Constants.APP_NUMBER,merchant_bidder.getApp_num());
		
		process_payment.setAddnlInfo(bidder_info.toJSONString());
		
		process_payment.setTxnType(AATMAConstants.KOLLECT_PAYMENT);
		process_payment.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);

		PayeeDetailsVO payee_detail = new PayeeDetailsVO();
		
		payee_detail.setAddress(merchant_bidder.getInstn_id());
		payee_detail.setAddressType(com.fonepaisa.portal.common.Constants.TENDER_ADDRESS_TYPE);
		payee_detail.setAmt(fee_structure.getFees());
		payee_detail.setNotify(com.fonepaisa.portal.common.Constants.TENDER_NOTIF_ID);
		process_payment.setPayeeList(new ArrayList<PayeeDetailsVO>());
		process_payment.getPayeeList().add(payee_detail);
		
		PayerDetailsVO payer_detail = new PayerDetailsVO();
		payer_detail.setMobileNo(merchant_bidder.getMobile());
		payer_detail.setEmail(merchant_bidder.getEmail());
		payer_detail.setAmt(fee_structure.getFees());
		payer_detail.setInstnId(AATMAConstants.CLAIM_PAYMENT);
		payer_detail.setNotify(com.fonepaisa.portal.common.Constants.DONT_NOTIFY_PAYER);
		
		process_payment.setPayerList(new ArrayList<PayerDetailsVO>());
		process_payment.getPayerList().add(payer_detail);
		return process_payment;
	}
	public FMTJoinFCT getFeeStructure(TenderInvoiceDTO request, BidderMasterTable merchant_bidder, java.sql.Date date) throws ParseException {
		FMTJoinFCT fee_structure = new FMTJoinFCT(); 
		fee_structure.setSer_no(uautDAO.getSequenceNum2(Constants.FMT_SEQ));
		fee_structure.setType(Constants.TENDER_TYPE);
		fee_structure.setFees(request.getTotal_amount().doubleValue());
		fee_structure.setAdmission_no(merchant_bidder.getApp_num());
		fee_structure.setSchool_id(merchant_bidder.getInstn_id());
		fee_structure.setInstn_id(merchant_bidder.getInstn_id());
		fee_structure.setCreated_at(new java.sql.Date(date.getTime()));
		fee_structure.setCreated_by(merchant_bidder.getName());
		JSONParser parser = new JSONParser();
		org.json.simple.JSONArray fee_list = (org.json.simple.JSONArray) parser.parse(request.getFees());
		Iterator<org.json.simple.JSONObject> tenders_itr 	= fee_list.iterator();
		ArrayList<FeesComponentTable> fee_component_list = new ArrayList<FeesComponentTable>();
		String fmt_code = "|";
		while(tenders_itr.hasNext()){
			org.json.simple.JSONObject individual_fee  = (org.json.simple.JSONObject)tenders_itr.next();
			FeesComponentTable individual_fee_component = new FeesComponentTable();
			individual_fee_component.setSer_no(uautDAO.getSequenceNum2(Constants.FCT_SEQ));
			individual_fee_component.setMser_no(fee_structure.getSer_no());
			individual_fee_component.setAdmission_no(merchant_bidder.getApp_num());
			individual_fee_component.setSchool_id(merchant_bidder.getInstn_id());
			String charge_code = (String) individual_fee.get(AATMAConstants.CODE);
			fmt_code += charge_code+"|";
			individual_fee_component.setFees(Double.parseDouble((String)individual_fee.get(AATMAConstants.AMOUNT)));
			individual_fee_component.setFee_type(charge_code);
			individual_fee_component.setCreated_at(new java.sql.Date(date.getTime()));
			individual_fee_component.setCreated_by(merchant_bidder.getName());
			fee_component_list.add(individual_fee_component);
		}
		fee_structure.setFee_list(fmt_code);
		fee_structure.setFeeTypesList(fee_component_list);
		return fee_structure;
	}
	public void setFileReferences(BidderMasterTable merchant_bidder,
			ArrayList<String> file_references) {
		if(file_references == null || file_references.size() == 0){
			log.info("file not provided");
			return ;
		}
		JSONObject addnl_info;
		JSONArray document_references;
		JSONParser parser = new  JSONParser();
		//check wheather addnl info present or not
		if(merchant_bidder.getAddnl_info() == null || merchant_bidder.getAddnl_info().trim().isEmpty() == true){
			addnl_info = new JSONObject();
			document_references = new JSONArray();
		}else{
			try{
				addnl_info = (JSONObject) parser.parse(merchant_bidder.getAddnl_info());
				//check previous document referencex present or not
				if(addnl_info.containsKey(Constants.DOCUMENT_REFERENCES)){
					document_references = (JSONArray) addnl_info.get(Constants.DOCUMENT_REFERENCES); 
				}else{
					document_references = new JSONArray();
				}
			}catch(ParseException e){
				e.printStackTrace();
				log.info("Parsing has been failed");
				document_references = new JSONArray();
				addnl_info = new JSONObject();
			}
		}
		
		for(String reference:file_references){
			document_references.add(reference);
		}
		addnl_info.put(Constants.DOCUMENT_REFERENCES, document_references);
		merchant_bidder.setAddnl_info(addnl_info.toJSONString());
	}
}

package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.type.StandardBasicTypes;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DeviceUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.PSN;
import com.fonepaisa.portal.db.core.PSNH;
import com.fonepaisa.portal.db.core.TokenInformation;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.common.InquirePaymentAuthDetail;
import com.fonepaisa.portal.dto.common.InquirePaymentRequest;
import com.fonepaisa.portal.dto.inquiry.InquirePaymentRequestsDTO;
import com.fonepaisa.portal.dto.inquiry.SITranDetail;
import com.fonepaisa.portal.dto.inquiry.SITranInquiryDTO;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class PaymentInquiryUtil {

	Logger log = Logger.getLogger(PaymentInquiryUtil.class);
	public static final String FILTER_ALL="all";
	public static final String FILTER_EXPIRED="expired";
	public static final String FILTER_FAILED="failed";
	public static final String FILTER_PENDING="pending";
	public static final String FILTER_REVERSED="reversed";
	public static final String FILTER_SUCCESSFUL="successful";
	public static final String FILTER_UNCLAIMED="unclaimed";
	public static final String FILTER_SUCCESSFUL_PAID="successful_paid";
	public static final String FILTER_SUCCESSFUL_REVERSED="successful_reversed";
	public static final String FILTER_LOGGED="logged";
	public static final String FILTER_ATTEMPTED="attempted";
	private static final String CREDIT_CARD_PAYMENT = "C";
	private static final String DEBIT_CARD_PAYMENT = "D";
	private static final String EMI_PAYMENT = "H";
	private static final Character REVERSAL = 'E';
	private static final Character REVERSED = 'R';

	private static final String INTIMATION_ESCROW = "IE";
	private static final String PG_INITIATED = "NP";
	private static final String KOLLECT_PAYMENT = "KP";
	
	private static final Character INITIATED = 'I';
	private static final Character PARTIALLY_PAID = 'P';
	private static final Character PARTIALLY_REVERSED = 'V';
	private static final String CREDIT = "C";
	private static final String DEBIT = "D";
	private static final String ADDRESS_MOBILE = "O";
	private static final String ADDRESS_EMAIL = "L";
	private static final String CANCELLED = "X";
	private static final String FAILED = "F";
	private static final String EXPIRED = "D";
	private static final Character PAID_OUT = 'P';
	private static final String COMPLETED = "C";
	
	/*
	 * Cannot test independently*/
	private JSONObject fetchMerchantRequest(PSNH paymentSession, String merchantId) {

		JSONArray origRequestArr = (JSONArray)CommonUtil.fetchJsonArray(paymentSession.getOriginatingMessage());
		JSONObject origRequest=null;
		if (origRequestArr != null){
			origRequest=(JSONObject) origRequestArr.get(1);
			if (paymentSession.getOriginatingTranType().equalsIgnoreCase(PG_INITIATED)||paymentSession.getOriginatingTranType().equalsIgnoreCase(KOLLECT_PAYMENT)){
				return origRequest;
			}
			else {
				String instnId=(String) origRequest.get("instn_id");
				if (instnId.equalsIgnoreCase(merchantId)){
					return origRequest;
				}
			}
		}

		JSONArray paymentActivityArr = (JSONArray)CommonUtil.fetchJsonArray(paymentSession.getPaymentActivity());

		if (paymentActivityArr != null){
			try {
				JSONArray paymentActivity = (JSONArray) ((JSONObject)paymentActivityArr.get(1)).get("activity");
				for (int i = 0; i < paymentActivity.size();i++){
					JSONObject paymentObj = (JSONObject) paymentActivity.get(i);
					String instnId=(String) paymentObj.get("instn_id");
					if (instnId.equalsIgnoreCase(merchantId)){
						return paymentObj;
					}
				}
			}
			catch (Exception e){

			}
		}
		return origRequest;
	}

	/*
	 * Unit Tested
	 */
	private PSNH fetchCompletedPaymentSession(PortalSession portalSession,
			String sessionId) {
		String hbmQuery="from PSNH where session_id = :session_id";
		Query query = portalSession.getCoreSession().createQuery(hbmQuery);
		query.setParameter("session_id", sessionId);
		PSNH paymentSession = (PSNH) query.uniqueResult();
		return paymentSession;
	}

	/*
	 * Unit Tested
	 */
	private PSN fetchInProgressPaymentSession(PortalSession portalSession,
			String sessionId) {
		String hbmQuery="from PSN where session_id =:session_id";
		Query query = portalSession.getCoreSession().createQuery(hbmQuery);
		query.setParameter("session_id", sessionId);
		PSN paymentSession = (PSN) query.uniqueResult();
		return paymentSession;
	}

	private ArrayList<PSNH> fetchCompletedPaymentSessionList(PortalSession portalSession,
			String sessionIdList) {
		String hbmQuery="from PSNH where session_id in (:session_id)";
		Query query = portalSession.getCoreSession().createQuery(hbmQuery);
		query.setParameterList("session_id", sessionIdList.split(Pattern.quote(Constants.COMMA_DELIMITER)));
		ArrayList<PSNH> paymentSessionList = (ArrayList<PSNH>) query.list();
		return paymentSessionList;
	}

	private ArrayList<PSN> fetchInProgressPaymentSessionList(PortalSession portalSession,
			String sessionIdList) {
		String hbmQuery="from PSN where session_id in (:session_id) ";
		Query query = portalSession.getCoreSession().createQuery(hbmQuery);
		query.setParameterList("session_id", sessionIdList.split(Pattern.quote(Constants.COMMA_DELIMITER)));
		ArrayList<PSN> paymentSessionList = (ArrayList<PSN>) query.list();
		return paymentSessionList;
	}
	/*
	 * Unit Tested
	 */
	public void validateStatus(PortalSession portalSession,String status) throws PortalException{
		if (status.equalsIgnoreCase(FILTER_ALL)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_EXPIRED)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_FAILED)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_PENDING)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_REVERSED)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_SUCCESSFUL)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_UNCLAIMED)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_LOGGED)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_ATTEMPTED)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_SUCCESSFUL_PAID)){
			return;
		}
		if (status.equalsIgnoreCase(FILTER_SUCCESSFUL_REVERSED)){
			return;
		}
		throw new PortalException(PortalException.INVALID_STATUS);
	}

	private String fetchPayOutFlag(PortalSession portalSession,String paymentReference) {
		Query query = portalSession.getCoreSession().createSQLQuery("select payout_flg"
				+ " from pmet where payment_reference = :payment_reference ")
				.addScalar("payout_flg",StandardBasicTypes.CHARACTER)
				.setParameter("payment_reference",paymentReference);

		try{
			Character payoutFlag = (Character) query.uniqueResult();
			if ( payoutFlag == PaymentInquiryUtil.PAID_OUT) {
				return Constants.YES;
			}
			else {
				return Constants.NO;
			}
		}
		catch(Exception e){
		}
		return "";

	}

	/*
	 * Unit tested
	 * */
	private String fetchCardHolderName(PortalSession portalSession,String address, String token) {
		if (address.equalsIgnoreCase(PaymentInquiryUtil.CREDIT_CARD_PAYMENT)==false && address.equalsIgnoreCase(PaymentInquiryUtil.DEBIT_CARD_PAYMENT) ==false && address.equalsIgnoreCase(PaymentInquiryUtil.EMI_PAYMENT)==false){
			return "";
		}

		Query query = portalSession.getCoreSession().createSQLQuery("select additional_dtl_3 as card_holder_name"
				+ " from tif where token = :token ")
				.addScalar("card_holder_name",StandardBasicTypes.STRING)
				.setParameter("token",token);
		try{
			String cardName = (String) query.uniqueResult();
			return cardName;
		}
		catch(Exception e){
		}

		return "";

	}
	/*
	 * Unit Tested
	 */
	private String fetchRelatedReference(PortalSession portalSession,
			String sessionId) {
		String reference="";
		Query query = portalSession.getCoreSession().createSQLQuery(" select original_reference from pmet where payment_reference = :sessionId ")
				.addScalar("original_reference",StandardBasicTypes.STRING)
				.setParameter("sessionId", sessionId);
		try{
			reference = (String) query.uniqueResult();

		}catch(Exception e) {

			e.printStackTrace();
		}

		return reference;
	}

	/*
	 * Cannot test independently	
	 */
	private void setReference(PortalSession portalSession,
			InquirePaymentRequestsDTO inputMsg,InquirePaymentRequest inquirePaymentRequest,PSN paymentSession){

		if ((paymentSession.getSubStatus()==this.REVERSAL)){
			if(CommonUtil.isSet(paymentSession.getPayeeId())){
				inquirePaymentRequest.setConsumer_id(paymentSession.getPayeeId());
			}
			if(CommonUtil.isSet(paymentSession.getPayeeInstnId())){
				inquirePaymentRequest.setConsumer_instn_id(paymentSession.getPayeeInstnId());
			}
		}
		else{
			if(CommonUtil.isSet(paymentSession.getPayerId())){
				inquirePaymentRequest.setConsumer_id(paymentSession.getPayerId());
			}
			if(CommonUtil.isSet(paymentSession.getPayerInstnId())){
				inquirePaymentRequest.setConsumer_instn_id(paymentSession.getPayerInstnId());
			}
		}
		/* For Backward compatibility*/
		if (CommonUtil.isSet(inquirePaymentRequest.getConsumer_id())==false &&
				paymentSession.getCurrentTranType() != null && paymentSession.getCurrentTranType().equalsIgnoreCase(PaymentInquiryUtil.INTIMATION_ESCROW)){
			if(CommonUtil.isSet(paymentSession.getPayeeId())){
				inquirePaymentRequest.setConsumer_id(paymentSession.getPayeeId());
			}
			if(CommonUtil.isSet(paymentSession.getPayeeInstnId())){
				inquirePaymentRequest.setConsumer_instn_id(paymentSession.getPayeeInstnId());
			}
		}
		if(paymentSession.getOriginatingTranType().equalsIgnoreCase(PaymentInquiryUtil.INTIMATION_ESCROW)){
			inquirePaymentRequest.setInvoice_id("");
		}
		if (CommonUtil.isSet(inquirePaymentRequest.getConsumer_id())){
			try {
				Uaut_Table userDtl=UserUtil.getUserDetails(portalSession, inquirePaymentRequest.getConsumer_instn_id(),inquirePaymentRequest.getConsumer_id());
				inquirePaymentRequest.setConsumer_first_name(userDtl.getUser_first_name());
				inquirePaymentRequest.setConsumer_last_name(userDtl.getUser_last_name());
				inquirePaymentRequest.setFmt_consumer_id(userDtl.getFmt_user_id());
			} catch (PortalException e) {
			}
		}

		return;
	}
	/*
	 * Cannot test independently	
	 */

	private void setReference(PortalSession portalSession,
			InquirePaymentRequestsDTO inputMsg,InquirePaymentRequest inquirePaymentRequest,PSNH paymentSession){

		if (paymentSession.getCurrentTranType() != null && (paymentSession.getSubStatus()==PaymentInquiryUtil.REVERSAL)){
			if(CommonUtil.isSet(paymentSession.getPayeeId())){
				inquirePaymentRequest.setConsumer_id(paymentSession.getPayeeId());
			}
			if(CommonUtil.isSet(paymentSession.getPayeeInstnId())){
				inquirePaymentRequest.setConsumer_instn_id(paymentSession.getPayeeInstnId());
			}
		}
		else{
			if(CommonUtil.isSet(paymentSession.getPayerId())){
				inquirePaymentRequest.setConsumer_id(paymentSession.getPayerId());
			}
			if(CommonUtil.isSet(paymentSession.getPayerInstnId())){
				inquirePaymentRequest.setConsumer_instn_id(paymentSession.getPayerInstnId());
			}
		}
		/* For Backward compatibility*/
		if (CommonUtil.isSet(inquirePaymentRequest.getConsumer_id())==false &&
				paymentSession.getCurrentTranType() != null && paymentSession.getCurrentTranType().equalsIgnoreCase(PaymentInquiryUtil.INTIMATION_ESCROW)){
			if(CommonUtil.isSet(paymentSession.getPayeeId())){
				inquirePaymentRequest.setConsumer_id(paymentSession.getPayeeId());
			}
			if(CommonUtil.isSet(paymentSession.getPayeeInstnId())){
				inquirePaymentRequest.setConsumer_instn_id(paymentSession.getPayeeInstnId());
			}
		}
		if(paymentSession.getOriginatingTranType().equalsIgnoreCase(PaymentInquiryUtil.INTIMATION_ESCROW)){
			inquirePaymentRequest.setInvoice_id("");
		}
		if (CommonUtil.isSet(inquirePaymentRequest.getConsumer_id())){
			try {
				Uaut_Table userDtl=UserUtil.getUserDetails(portalSession, inquirePaymentRequest.getConsumer_instn_id(),inquirePaymentRequest.getConsumer_id());
				inquirePaymentRequest.setConsumer_first_name(userDtl.getUser_first_name());
				inquirePaymentRequest.setConsumer_last_name(userDtl.getUser_last_name());
				inquirePaymentRequest.setFmt_consumer_id(userDtl.getFmt_user_id());
			} catch (PortalException e) {
			}

		}
		else {
			JSONArray inputTransactionArr = (JSONArray)CommonUtil.fetchJsonArray(paymentSession.getInputTransaction());
			if (inputTransactionArr != null){
				JSONObject inputTransaction=(JSONObject) inputTransactionArr.get(1);
				JSONArray payerList=(JSONArray) inputTransaction.get("payer_list");
				if (payerList != null){
					for (int i=0; i < payerList.size() ; i++){
						JSONObject authorization=(JSONObject) payerList.get(i);
						String mobileNo= (String) authorization.get("mobile_no");
						if (CommonUtil.isSet(mobileNo)){
							inquirePaymentRequest.setConsumer_id(mobileNo);
						}
						String eMail= (String) authorization.get("email");
						if (CommonUtil.isSet(eMail)){
							inquirePaymentRequest.setConsumer_id(eMail);
						}
					}	
				}

			}	
		}
		return;
	}

	/*
	 * Cannot test independently	
	 */

	private void setPaymentSessionToMessage(PortalSession portalSession,
			InquirePaymentRequestsDTO inputMsg, PSN paymentSession, JSONObject origPayRequest) {
		InquirePaymentRequest inquirePaymentRequest = new InquirePaymentRequest();
		inquirePaymentRequest.setMerchant_id(paymentSession.getPayeeInstnId());
		inquirePaymentRequest.setMerchant_name(CommonUtil.getMerchant_Name(inquirePaymentRequest.getMerchant_id()));
		inquirePaymentRequest.setPayment_reference(paymentSession.getSessionId());
		if (paymentSession.getSubStatus() == PaymentInquiryUtil.INITIATED || paymentSession.getSubStatus() == PaymentInquiryUtil.PARTIALLY_PAID){
			if (CommonUtil.isSet(paymentSession.getShortSession())){
				inquirePaymentRequest.setShort_code(paymentSession.getShortSession());
			}
		}


		inquirePaymentRequest.setPayment_date(CommonUtil.convertDateToStringWithTime(paymentSession.getCreatedAt()));
		inquirePaymentRequest.setInvoice_date(CommonUtil.convertDateToStringWithTime(paymentSession.getSessionDate()));
		inquirePaymentRequest.setInvoice_id(paymentSession.getReference());
		if (CommonUtil.isSet(paymentSession.getConfirm_id())){
			inquirePaymentRequest.setConfirm_id(paymentSession.getConfirm_id());
			inquirePaymentRequest.setAuth_id(CommonUtil.generateAuthCode(paymentSession.getConfirm_id()));
		}
		String invoiceAmtStr=(String)origPayRequest.get("invoice_amt");
		inquirePaymentRequest.setInvoice_amt(Double.valueOf(invoiceAmtStr));
		Double totalAmt=0.0;
		if (paymentSession.getTotal() != null && paymentSession.getTotal().doubleValue() != 0.0){
			totalAmt=paymentSession.getTotal().doubleValue();
		}
		else {
			String totalAmtStr=(String)origPayRequest.get("total");
			totalAmt=Double.valueOf(totalAmtStr); 
		}

		inquirePaymentRequest.setTotal_amt(totalAmt);
		if (paymentSession.getRevdAmt() != null){
			inquirePaymentRequest.setRevd_amt(paymentSession.getRevdAmt().doubleValue());	
		}
		inquirePaymentRequest.setRemarks((String)origPayRequest.get("note"));
		inquirePaymentRequest.setEvent_id((String)origPayRequest.get("event_id"));	
		inquirePaymentRequest.setCr_dr_ind(PaymentInquiryUtil.CREDIT);
		inquirePaymentRequest.setAddnl_info((String)origPayRequest.get("addnl_info"));
		inquirePaymentRequest.setStore_id((String)origPayRequest.get("store_id"));
		setReference(portalSession,inputMsg,inquirePaymentRequest,paymentSession);
		String deviceId=(String)origPayRequest.get("orig_device_id");
		String instnId=(String)origPayRequest.get("instn_id");
		String userId=(String)origPayRequest.get("user_id");
		String fmtUserId=(String)origPayRequest.get("fmt_user_id");
		if(CommonUtil.isSet(inquirePaymentRequest.getStore_id())==false){
			if(CommonUtil.isSet(deviceId) && CommonUtil.isSet(instnId)){
				String storeId=DeviceUtil.getStoreId(portalSession, instnId, deviceId);
				if(CommonUtil.isSet(storeId)){
					inquirePaymentRequest.setStore_id(storeId);
				}
			}
		}
		inquirePaymentRequest.setOperator_device_id(deviceId);
		if(CommonUtil.isSet(fmtUserId)){
			inquirePaymentRequest.setFmt_operator_id(fmtUserId);
		}
		else if(CommonUtil.isSet(userId)&&CommonUtil.isSet(instnId)){
			try {
				
				Uaut_Table userDtl=UserUtil.getUserDetails(portalSession, instnId, userId);
				inquirePaymentRequest.setFmt_operator_id(userDtl.getFmt_user_id());
			} catch (PortalException e) {
			}

		}
		inquirePaymentRequest.setSub_status(paymentSession.getSubStatus().toString());
		inquirePaymentRequest.setRelated_reference("");
		inquirePaymentRequest.setOrig_txn_type(paymentSession.getOriginatingTranType());
		JSONArray paymentActivityArr = CommonUtil.fetchJsonArray(paymentSession.getPaymentActivity());
		if (paymentActivityArr != null){
			try {
				JSONArray paymentActivity = (JSONArray) ((JSONObject)paymentActivityArr.get(1)).get("activity");

				for (int i = paymentActivity.size()-1; i >=0 ;i--){
					log.debug("Payment activity in loop " + i);
					JSONObject paymentObj = (JSONObject) paymentActivity.get(i);
					JSONArray payerList=(JSONArray) paymentObj.get("payer_list");
					if (payerList == null){
						continue;
					}
					log.debug("Payer list " + payerList.toJSONString());
					for (int j=0; j < payerList.size(); j++){
						log.debug("payList loop");
						setPaymentDetail(portalSession,inquirePaymentRequest,(JSONObject)payerList.get(j));
					}
				}

				/*

	        merchant_inquire_payments_p->pay_list[merchant_inquire_payments_p->pay_list_len].fee=psnRec.getfee();
				 */	
			}
			catch (Exception e){

			}
		}

		if(CommonUtil.isSet(inquirePaymentRequest.getShort_code())){
			try {
				PropertyUtil propertyUtil= new PropertyUtil();
				String pgUrl=propertyUtil.getProperyValue(Constants.PG_SHORT_URL);
				if(CommonUtil.isSet(pgUrl)){
					inquirePaymentRequest.setPg_url_shortcode(pgUrl+inquirePaymentRequest.getShort_code());;
				}
			} catch (PortalException e) {
				e.printStackTrace();
			}

		}
		inputMsg.getRequests().add(inquirePaymentRequest);
		return;

	}
	private void setSIPaymentSessionToMessage(PortalSession portalSession,
            SITranInquiryDTO inputMsg, PSN paymentSession, JSONObject origPayRequest) {
        SITranDetail inquirePaymentRequest = new SITranDetail();
        inquirePaymentRequest.setPayment_reference(paymentSession.getSessionId());
        
        inquirePaymentRequest.setPayment_date(CommonUtil.convertDateToStringWithTime(paymentSession.getCreatedAt()));
        inquirePaymentRequest.setInvoice_date(CommonUtil.convertDateToStringWithTime(paymentSession.getSessionDate()));
        inquirePaymentRequest.setInvoice_id(paymentSession.getReference());
        
        Double totalAmt=0.0;
        if (paymentSession.getTotal() != null && paymentSession.getTotal().doubleValue() != 0.0){
            totalAmt=paymentSession.getTotal().doubleValue();
        }
        else {
            String totalAmtStr=(String)origPayRequest.get("total");
            totalAmt=Double.valueOf(totalAmtStr); 
        }

        inquirePaymentRequest.setAmount(totalAmt);
        if (paymentSession.getRevdAmt() != null){
            inquirePaymentRequest.setRevd_amt(paymentSession.getRevdAmt().doubleValue());   
        }
        inquirePaymentRequest.setAddnl_info((String)origPayRequest.get("addnl_info"));
        //setReference(portalSession,inputMsg,inquirePaymentRequest,paymentSession);
        
        if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_INITIATED)){
            inquirePaymentRequest.setStatus(Constants.INITIATED);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_COMPLETED)){
            inquirePaymentRequest.setStatus(Constants.COMPLETED_SUCCESSFULLY);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.FAILED)){
            inquirePaymentRequest.setStatus(Constants.PAYMENT_FAILED);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_REVERSED)){
            inquirePaymentRequest.setStatus(Constants.REVERSED);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_PARTIAL_REVERSED)){
            inquirePaymentRequest.setStatus(Constants.PARTIAL_REVERSED);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_EXPIRED)){
            inquirePaymentRequest.setStatus(Constants.EXPIRED);
        }else{
            inquirePaymentRequest.setStatus(Constants.PAYMENT_FAILED);
        }
        JSONArray paymentActivityArr = CommonUtil.fetchJsonArray(paymentSession.getPaymentActivity());
        if (paymentActivityArr != null){
            try {
                JSONArray paymentActivity = (JSONArray) ((JSONObject)paymentActivityArr.get(1)).get("activity");

                for (int i = paymentActivity.size()-1; i >=0 ;i--){
                    log.debug("Payment activity in loop " + i);
                    JSONObject paymentObj = (JSONObject) paymentActivity.get(i);
                    JSONArray payerList=(JSONArray) paymentObj.get("payer_list");
                    if (payerList == null){
                        continue;
                    }
                    log.debug("Payer list " + payerList.toJSONString());
                    for (int j=0; j < payerList.size(); j++){
                        log.debug("payList loop");
                        setSIPaymentDetail(portalSession,inquirePaymentRequest,(JSONObject)payerList.get(j));
                    }
                }
            }
            catch (Exception e){

            }
        }

        inputMsg.getSiTranDetail().add(inquirePaymentRequest);
        return;

    }
	private void setSIPaymentSessionToMessage(PortalSession portalSession,
	        SITranInquiryDTO inputMsg, PSNH paymentSession,
            JSONObject origPayRequest) {

	    SITranDetail inquirePaymentRequest = new SITranDetail();
        inquirePaymentRequest.setPayment_reference(paymentSession.getSessionId());
        inquirePaymentRequest.setPayment_date(CommonUtil.convertDateToStringWithTime(paymentSession.getCreatedAt()));
        inquirePaymentRequest.setInvoice_date(CommonUtil.convertDateToStringWithTime(paymentSession.getSessionDate()));
        inquirePaymentRequest.setInvoice_id(paymentSession.getReference());
        
        Double totalAmt=0.0;
        if (paymentSession.getTotal() != null && paymentSession.getTotal().doubleValue() != 0.0){
            totalAmt=paymentSession.getTotal().doubleValue();
        }
        else {
            String totalAmtStr=(String)origPayRequest.get("total");
            totalAmt=Double.valueOf(totalAmtStr); 
        }
        if (paymentSession.getSubStatus()==PaymentInquiryUtil.REVERSAL){
            inquirePaymentRequest.setRev_amt(totalAmt);
        }
        else {
            inquirePaymentRequest.setAmount(totalAmt);   
        }
        if (paymentSession.getRevdAmt() != null){
            inquirePaymentRequest.setRevd_amt(paymentSession.getRevdAmt().doubleValue());   
        }
        
        inquirePaymentRequest.setAddnl_info((String)origPayRequest.get("addnl_info"));
        //setReference(portalSession,inputMsg,inquirePaymentRequest,paymentSession);
        
        if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_INITIATED)){
            inquirePaymentRequest.setStatus(Constants.INITIATED);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_COMPLETED)){
            inquirePaymentRequest.setStatus(Constants.COMPLETED_SUCCESSFULLY);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.FAILED)){
            inquirePaymentRequest.setStatus(Constants.PAYMENT_FAILED);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_REVERSED)){
            inquirePaymentRequest.setStatus(Constants.REVERSED);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_PARTIAL_REVERSED)){
            inquirePaymentRequest.setStatus(Constants.PARTIAL_REVERSED);
        }else if(Character.toString(paymentSession.getSubStatus()).equals(Constants.SI_PAY_EXPIRED)){
            inquirePaymentRequest.setStatus(Constants.EXPIRED);
        }else{
            inquirePaymentRequest.setStatus(Constants.PAYMENT_FAILED);
        }
        JSONArray paymentActivityArr = CommonUtil.fetchJsonArray(paymentSession.getPaymentActivity());

        if (paymentActivityArr != null){
            try {
                JSONArray paymentActivity = (JSONArray) ((JSONObject)paymentActivityArr.get(1)).get("activity");
                for (int i = paymentActivity.size() - 1 ; i >= 0;i--){  
                    JSONObject paymentObj = (JSONObject) paymentActivity.get(i);
                    if (paymentObj == null){
                        continue;
                    }

                    JSONArray payerList=(JSONArray) paymentObj.get("payer_list");
                    if (payerList == null){
                        continue;
                    }
                    for (int j=0; j < payerList.size(); j++){
                        setSIPaymentDetail(portalSession,inquirePaymentRequest,(JSONObject)payerList.get(j));
                    }
                } 
            }
            catch (Exception e){
            }
        }
        else {
        }

        if (Character.toString(inquirePaymentRequest.getStatus()).equalsIgnoreCase(PaymentInquiryUtil.FAILED) || Character.toString(inquirePaymentRequest.getStatus()).equalsIgnoreCase(PaymentInquiryUtil.EXPIRED)){
            if(paymentSession.getCurrentTranType().equals(AATMAConstants.KOLLECT_PAYMENT)){
                JSONArray inputTran = CommonUtil.fetchJsonArray(paymentSession.getInputTransaction());
                inquirePaymentRequest.setError_msg((String) ((JSONObject)inputTran.get(1)).get(AATMAConstants.RESPONSE_MSG));
                
            }else{
                String errorMsg=this.fetchErrorMessage(portalSession, inquirePaymentRequest.getPayment_reference());
                if (CommonUtil.isSet(errorMsg)){
                    inquirePaymentRequest.setError_msg(errorMsg);  
                }
            }
        }

        log.info("Inquire Payment Request"+inquirePaymentRequest);
        inputMsg.getSiTranDetail().add(inquirePaymentRequest);
        return;

    }
	/*
	 * Unit Tested
	 */
	private String fetchErrorMessage(PortalSession portalSession,
			String payment_reference) {
		Query query = portalSession.getCoreSession().createSQLQuery(" SELECT  "
				+ " EPG_ADDITIONAL_DATA AS data1 from "
				+ " PG_PAYMENT_SESSION_TABLE_SYN where "
				+ " PAYMENT_REFERENCE = :ref AND STATE NOT IN('R','V','E','A','T','P') order by created_at desc")
				.addScalar("data1",StandardBasicTypes.STRING)
				.setParameter("ref",payment_reference);
		List<Object[]> txns = null;
		try{
			txns = query.list();
			for(Object row : txns){
				return (String)row;

			}

		}catch(Exception e) {
		}

		return "";
	}
	private void setPaymentDetail(PortalSession portalSession,InquirePaymentRequest inquirePaymentRequest, JSONObject payerObj){
		String addressType=(String) payerObj.get("address_type");
		if (addressType.equalsIgnoreCase(PaymentInquiryUtil.ADDRESS_MOBILE)==false &&addressType.equalsIgnoreCase(PaymentInquiryUtil.ADDRESS_EMAIL)==false ){
			InquirePaymentAuthDetail paymentAuthDetail = new InquirePaymentAuthDetail();
			paymentAuthDetail.setAddress_type(addressType);
			String address=(String) payerObj.get("address");
			paymentAuthDetail.setAddress(address);
			String amt=(String) payerObj.get("amt");
			paymentAuthDetail.setAmt(Double.valueOf(amt));
			fetchCardDetails(portalSession, paymentAuthDetail, addressType, address);
			
			//paymentAuthDetail.setCard_holder_name(fetchCardHolderName(portalSession, addressType,address));

			inquirePaymentRequest.getPayment_list().add(paymentAuthDetail);
			inquirePaymentRequest.setMobile_no((String)payerObj.get("mobile_no"));
			inquirePaymentRequest.setEmail((String)payerObj.get("email"));
		}
		else if (addressType.equalsIgnoreCase(PaymentInquiryUtil.ADDRESS_MOBILE)){
			String address=(String) payerObj.get("address");
			inquirePaymentRequest.setMobile_no(address);
			inquirePaymentRequest.setEmail((String)payerObj.get("email"));
		}
		else if (addressType.equalsIgnoreCase(PaymentInquiryUtil.ADDRESS_EMAIL)){
			String address=(String) payerObj.get("address");
			inquirePaymentRequest.setEmail(address);
			inquirePaymentRequest.setMobile_no((String)payerObj.get("mobile_no"));
		}
		return;
	}
	private void setSIPaymentDetail(PortalSession portalSession,SITranDetail inquirePaymentRequest, JSONObject payerObj){
        String addressType=(String) payerObj.get("address_type");
        if (addressType.equalsIgnoreCase(PaymentInquiryUtil.ADDRESS_MOBILE)==false &&addressType.equalsIgnoreCase(PaymentInquiryUtil.ADDRESS_EMAIL)==false ){
            /*InquirePaymentAuthDetail paymentAuthDetail = new InquirePaymentAuthDetail();
            paymentAuthDetail.setAddress_type(addressType);
            String address=(String) payerObj.get("address");
            paymentAuthDetail.setAddress(address);
            String amt=(String) payerObj.get("amt");
            paymentAuthDetail.setAmt(Double.valueOf(amt));
            fetchCardDetails(portalSession, paymentAuthDetail, addressType, address);
            
            //paymentAuthDetail.setCard_holder_name(fetchCardHolderName(portalSession, addressType,address));

            inquirePaymentRequest.getPayment_list().add(paymentAuthDetail);*/
            
            inquirePaymentRequest.setMobile_no((String)payerObj.get("mobile_no"));
            inquirePaymentRequest.setEmail((String)payerObj.get("email"));
        }
        else if (addressType.equalsIgnoreCase(PaymentInquiryUtil.ADDRESS_MOBILE)){
            String address=(String) payerObj.get("address");
            inquirePaymentRequest.setMobile_no(address);
            inquirePaymentRequest.setEmail((String)payerObj.get("email"));
        }
        else if (addressType.equalsIgnoreCase(PaymentInquiryUtil.ADDRESS_EMAIL)){
            String address=(String) payerObj.get("address");
            inquirePaymentRequest.setEmail(address);
            inquirePaymentRequest.setMobile_no((String)payerObj.get("mobile_no"));
        }
        return;
    }
	private void fetchCardDetails(PortalSession portalSession, InquirePaymentAuthDetail paymentAuthDetail,
			String address_type, String address) {
			if (address_type.equalsIgnoreCase(PaymentInquiryUtil.CREDIT_CARD_PAYMENT)==false && address_type.equalsIgnoreCase(PaymentInquiryUtil.DEBIT_CARD_PAYMENT) ==false && address_type.equalsIgnoreCase(PaymentInquiryUtil.EMI_PAYMENT)==false){
				return ;
			}
			TokenInformation tif = TokenInformation.getTokenInformaion(portalSession, address);
			if(tif != null) {
				paymentAuthDetail.setCard_holder_name(tif.getAdditional_dtl_3());
				paymentAuthDetail.setCard_number(tif.getDisp_name());
				paymentAuthDetail.setCard_info(tif.getAdditional_dtl_5());
			}
	}

	/*
	 * Cannot be tested independently
	 */
	private boolean ignorePaymentSession(PortalSession portalSession,InquirePaymentRequestsDTO inputMsg, 
			JSONObject origPayRequest) {
		if (inputMsg.getSearch().isEmpty()==false){
			if ((CommonUtil.contains(origPayRequest, "note", inputMsg.getSearch())==false) 
					&& (CommonUtil.contains(origPayRequest, "addnl_info", inputMsg.getSearch())==false)){
				log.debug("search string not found:"+inputMsg.getSearch());
				return true;
			}
		}
		String invoiceAmtStr=(String) origPayRequest.get("invoice_amt");
		Double invoiceAmt=Double.valueOf(invoiceAmtStr);
		if (inputMsg.getFrom_amt().doubleValue() != 0){
			if (invoiceAmt < inputMsg.getFrom_amt().doubleValue()){
				log.debug("amount doesn not match" );
				return true;
			}
		}
		if (inputMsg.getTo_amt().doubleValue() != 0){
			if (invoiceAmt > inputMsg.getTo_amt().doubleValue()){
				log.debug("amount does not match" );
				return true;
			}
		}


		if (inputMsg.getStore_id().isEmpty()==false){
			String storeId= (String) origPayRequest.get("store_id");
			if(CommonUtil.isSet(storeId)){
				if(inputMsg.getStore_id().equalsIgnoreCase(storeId)==false){
					log.debug("store is  doesnt match"+inputMsg.getStore_id() );
					return true;
				}	
			}
			else {
				String deviceId=(String) origPayRequest.get("orig_device_id");
				String instnId=(String) origPayRequest.get("instn_id");
				storeId=DeviceUtil.getStoreId(portalSession, instnId, deviceId);
				if(CommonUtil.isSet(storeId)){
					if(inputMsg.getStore_id().equalsIgnoreCase(storeId)==false){
						log.debug("store is  doesnt match"+inputMsg.getStore_id() );
						return true;
					}		
				}
				else {
					log.debug("store is  doesnt match"+inputMsg.getStore_id() );
					return true;
				}
			}
		}
		return false;
	}
	private boolean ignoreSIPaymentSession(PortalSession portalSession,SITranInquiryDTO inputMsg, 
            JSONObject origPayRequest) {
        if (inputMsg.getSearch().isEmpty()==false){
            if ((CommonUtil.contains(origPayRequest, "note", inputMsg.getSearch())==false) 
                    && (CommonUtil.contains(origPayRequest, "addnl_info", inputMsg.getSearch())==false)){
                log.debug("search string not found:"+inputMsg.getSearch());
                return true;
            }
        }
        return false;
    }
	/*
	 * Cannot be tested independently
	 */
	private void setPaymentSessionToMessage(PortalSession portalSession,
			InquirePaymentRequestsDTO inputMsg, PSNH paymentSession,
			JSONObject origPayRequest) {

		InquirePaymentRequest inquirePaymentRequest = new InquirePaymentRequest();
		inquirePaymentRequest.setMerchant_id(paymentSession.getPayeeInstnId());
		inquirePaymentRequest.setMerchant_name(CommonUtil.getMerchant_Name(inquirePaymentRequest.getMerchant_id()));
		inquirePaymentRequest.setPayment_reference(paymentSession.getSessionId());
		if(inquirePaymentRequest.getOrig_txn_type().equalsIgnoreCase(Constants.REPLAY_PAYMENT)){
			inquirePaymentRequest.setPayment_date(CommonUtil.convertDateToStringWithTime(paymentSession.getCreatedDate()));
		}else{
			inquirePaymentRequest.setPayment_date(CommonUtil.convertDateToStringWithTime(paymentSession.getCreatedAt()));
		}
		inquirePaymentRequest.setInvoice_date(CommonUtil.convertDateToStringWithTime(paymentSession.getSessionDate()));
		inquirePaymentRequest.setInvoice_id(paymentSession.getReference());
		if (CommonUtil.isSet(paymentSession.getConfirm_id())){
			inquirePaymentRequest.setConfirm_id(paymentSession.getConfirm_id());
			inquirePaymentRequest.setAuth_id(CommonUtil.generateAuthCode(paymentSession.getConfirm_id()));
		}
		String invoiceAmtStr=(String)origPayRequest.get("invoice_amt");
		inquirePaymentRequest.setInvoice_amt(Double.valueOf(invoiceAmtStr));
		Double totalAmt=0.0;
		if (paymentSession.getTotal() != null && paymentSession.getTotal().doubleValue() != 0.0){
			totalAmt=paymentSession.getTotal().doubleValue();
		}
		else {
			String totalAmtStr=(String)origPayRequest.get("total");
			totalAmt=Double.valueOf(totalAmtStr); 
		}
		if (paymentSession.getSubStatus()==PaymentInquiryUtil.REVERSAL){
			inquirePaymentRequest.setRev_amt(totalAmt);
		}
		else {
			inquirePaymentRequest.setTotal_amt(totalAmt);	
		}
		if (paymentSession.getRevdAmt() != null){
			inquirePaymentRequest.setRevd_amt(paymentSession.getRevdAmt().doubleValue());	
		}
		inquirePaymentRequest.setRemarks((String)origPayRequest.get("note"));
		inquirePaymentRequest.setEvent_id((String)origPayRequest.get("event_id"));	
		if (paymentSession.getSubStatus() == PaymentInquiryUtil.REVERSAL){
			String relatedRef=fetchRelatedReference(portalSession,paymentSession.getSessionId());
			inquirePaymentRequest.setRelated_reference(relatedRef);
			inquirePaymentRequest.setCr_dr_ind(PaymentInquiryUtil.DEBIT);
		}
		else {
			inquirePaymentRequest.setRelated_reference("");
			inquirePaymentRequest.setCr_dr_ind(PaymentInquiryUtil.CREDIT);
		}
		inquirePaymentRequest.setAddnl_info((String)origPayRequest.get("addnl_info"));
		inquirePaymentRequest.setStore_id((String)origPayRequest.get("store_id"));
		setReference(portalSession,inputMsg,inquirePaymentRequest,paymentSession);
		String deviceId=(String)origPayRequest.get("orig_device_id");
		String instnId=(String)origPayRequest.get("instn_id");
		String userId=(String)origPayRequest.get("user_id");
		String fmtUserId=(String)origPayRequest.get("fmt_user_id");
		if(CommonUtil.isSet(inquirePaymentRequest.getStore_id())==false){
			if(CommonUtil.isSet(deviceId) && CommonUtil.isSet(instnId)){
				String storeId=DeviceUtil.getStoreId(portalSession, instnId, deviceId);
				if(CommonUtil.isSet(storeId)){
					inquirePaymentRequest.setStore_id(storeId);
				}
			}
		}
		inquirePaymentRequest.setOperator_device_id(deviceId);
		if(CommonUtil.isSet(fmtUserId)){
			inquirePaymentRequest.setFmt_operator_id(fmtUserId);
		}
		else if(CommonUtil.isSet(userId)&&CommonUtil.isSet(instnId)){
			try {
				Uaut_Table userDtl=UserUtil.getUserDetails(portalSession, instnId, userId);
				inquirePaymentRequest.setFmt_operator_id(userDtl.getFmt_user_id());
			} catch (PortalException e) {
			}

		}
		inquirePaymentRequest.setSub_status(paymentSession.getSubStatus().toString());
		inquirePaymentRequest.setOrig_txn_type(paymentSession.getOriginatingTranType());
		JSONArray paymentActivityArr = CommonUtil.fetchJsonArray(paymentSession.getPaymentActivity());

		if (paymentActivityArr != null){
			try {
				JSONArray paymentActivity = (JSONArray) ((JSONObject)paymentActivityArr.get(1)).get("activity");
				for (int i = paymentActivity.size() - 1 ; i >= 0;i--){	
					JSONObject paymentObj = (JSONObject) paymentActivity.get(i);
					if (paymentObj == null){
						continue;
					}

					JSONArray payerList=(JSONArray) paymentObj.get("payer_list");
					if (payerList == null){
						continue;
					}
					for (int j=0; j < payerList.size(); j++){
						setPaymentDetail(portalSession,inquirePaymentRequest,(JSONObject)payerList.get(j));
					}
				}
				
				/*

	        merchant_inquire_payments_p->pay_list[merchant_inquire_payments_p->pay_list_len].fee=psnRec.getfee();
				 */	
			}
			catch (Exception e){

			}
		}
		else {
		}

		if(inquirePaymentRequest.getSub_status().equals(PaymentInquiryUtil.INITIATED) && CommonUtil.isSet(inquirePaymentRequest.getShort_code())){
			try {
				PropertyUtil propertyUtil= new PropertyUtil();
				String pgUrl=propertyUtil.getProperyValue(Constants.PG_SHORT_URL);
				if(CommonUtil.isSet(pgUrl)){
					inquirePaymentRequest.setPg_url_shortcode(pgUrl+inquirePaymentRequest.getShort_code());;
				}
			} catch (PortalException e) {
				e.printStackTrace();
			}

		}
		
		if (inquirePaymentRequest.getSub_status().equalsIgnoreCase(PaymentInquiryUtil.CANCELLED) || inquirePaymentRequest.getSub_status().equalsIgnoreCase(PaymentInquiryUtil.FAILED) || inquirePaymentRequest.getSub_status().equalsIgnoreCase(PaymentInquiryUtil.EXPIRED)){
			if(paymentSession.getCurrentTranType().equals(AATMAConstants.KOLLECT_PAYMENT)){
				JSONArray inputTran = CommonUtil.fetchJsonArray(paymentSession.getInputTransaction());
				inquirePaymentRequest.setError_desc((String) ((JSONObject)inputTran.get(1)).get(AATMAConstants.RESPONSE_MSG));
				
			}else{
				String errorMsg=this.fetchErrorMessage(portalSession, inquirePaymentRequest.getPayment_reference());
				if (CommonUtil.isSet(errorMsg)){
					inquirePaymentRequest.setError_desc(errorMsg);	
				}
			}
		}

		if(inquirePaymentRequest.getSub_status().equalsIgnoreCase(PaymentInquiryUtil.COMPLETED) 
				|| inquirePaymentRequest.getSub_status().equalsIgnoreCase(String.valueOf(PaymentInquiryUtil.REVERSED)) 
				|| inquirePaymentRequest.getSub_status().equalsIgnoreCase(String.valueOf(PaymentInquiryUtil.PARTIALLY_REVERSED))
				){
			inquirePaymentRequest.setPayout_flag(fetchPayOutFlag(portalSession,inquirePaymentRequest.getPayment_reference()));
		}
		log.info("Inquire Payment Request"+inquirePaymentRequest);
		inputMsg.getRequests().add(inquirePaymentRequest);
		return;

	}

	
	//TODO inquires start
	private void inquireInProgress(PortalSession portalSession,
			InquirePaymentRequestsDTO inputMsg, boolean aggregatorView) throws PortalException {
		String hbmQuery="select psn_alias.* from ( select psn_alia.* from PSN psn_alia where ";
		if (aggregatorView) {
			hbmQuery+="payee_instn_id IN (SELECT merchant_id FROM Merchant_Master_Table where merchant_aggregator = :aggregator_id) ";
		}
		else {
			hbmQuery+=" 1 = 1 ";
		}
		if(CommonUtil.isSet(inputMsg.getMerchant_id())){
			hbmQuery+=" and payee_instn_id = :instn_id ";
		}
		if (inputMsg.getInt_operator_id().isEmpty()==false){
			hbmQuery+=" and (payee_id is null or payee_id = :int_operator_id) ";
		}
		if (inputMsg.getConsumer_id().isEmpty()==false){	
			hbmQuery+=" and ((payer_id = :int_consumer_id and payer_instn_id = :int_consumer_instn_id ) or payer_id = :consumer_id ) ";
		}
		if( CommonUtil.isSet(inputMsg.getConsumer_instn_id()) == true ) {
			hbmQuery+=" AND PAYER_INSTN_ID = :consumer_instn_id ";
		}
		if (inputMsg.getPayment_reference().isEmpty()==false){
			hbmQuery+=" and session_id = :payment_reference ";
		}
		if (inputMsg.getFrom_date().isEmpty()==false){
			hbmQuery+=" and session_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";
		}
		if (inputMsg.getTo_date().isEmpty()==false){
			hbmQuery+=" and session_date <= TO_DATE(:to_date,'YYYY-MM-DD HH24:MI:SS') ";
		}
		if (inputMsg.getStatus().equalsIgnoreCase(FILTER_PENDING)){
			hbmQuery+=" and sub_status = 'I' ";
		}
		else if (inputMsg.getStatus().equalsIgnoreCase(FILTER_UNCLAIMED)){
			hbmQuery+=" and sub_status = 'N' ";
		}
		if (CommonUtil.isSet(inputMsg.getLast_index())){
			hbmQuery+=" and session_id < :last_index ";
		}
		hbmQuery+=" order by session_id desc";
		hbmQuery += " )  psn_alias ";
		hbmQuery += "  where ROWNUM <= :number_of_record";
		SQLQuery query = (SQLQuery)portalSession.getCoreSession()
				.createSQLQuery(hbmQuery)
				.addEntity("psn_alias",PSN.class);
		query.setParameter("number_of_record", new Long(InquireConstants.MAX_RECORDS_FETCH));
		if(aggregatorView){
			if(CommonUtil.isSet(inputMsg.getId())){
				query.setParameter("aggregator_id",inputMsg.getId());
			}
			if(CommonUtil.isSet(inputMsg.getInstn_id())){
				query.setParameter("aggregator_id",inputMsg.getInstn_id());
			}
		}
		if(CommonUtil.isSet(inputMsg.getMerchant_id())){
			query.setParameter("instn_id", inputMsg.getMerchant_id());
		}
		if (inputMsg.getInt_operator_id().isEmpty()==false){
			query.setParameter("int_operator_id",inputMsg.getInt_operator_id() );
		}
		if (inputMsg.getConsumer_id().isEmpty()==false){
			//query.setParameter("consumer_instn_id",inputMsg.getConsumer_instn_id() );
			//query.setParameter("int_consumer_instn_id",inputMsg.getMerchant_id() );
			query.setParameter("consumer_id",inputMsg.getConsumer_id() );
			query.setParameter("int_consumer_id",inputMsg.getInt_consumer_id() );
			query.setParameter("int_consumer_instn_id",inputMsg.getInt_consumer_instn_id() );
		}
		if( CommonUtil.isSet(inputMsg.getConsumer_instn_id()) == true ) {
			query.setParameter("consumer_instn_id",inputMsg.getConsumer_instn_id() );
		}
		if (inputMsg.getPayment_reference().isEmpty()==false){
			query.setParameter("payment_reference",inputMsg.getPayment_reference() );
		}
		if (inputMsg.getFrom_date().isEmpty()==false){
			query.setParameter("from_date",inputMsg.getFrom_date());
		}
		if (inputMsg.getTo_date().isEmpty()==false){
			query.setParameter("to_date",inputMsg.getTo_date());
		}
		if (CommonUtil.isSet(inputMsg.getLast_index())){
			query.setParameter("last_index",inputMsg.getLast_index());
		}
		List<PSN> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		Iterator<PSN> itr = resultList.iterator();
		inputMsg.setRequests(new ArrayList<InquirePaymentRequest>());
		PSN paymentSession = null;

		inputMsg.setMore_exists(Constants.NO);
		if(resultList.size() == InquireConstants.MAX_RECORDS_FETCH){
			inputMsg.setMore_exists(Constants.YES);
		}
		while (itr.hasNext()) {
			paymentSession = itr.next();
			log.debug("Payment Reference : " + paymentSession.getSessionId());
			inputMsg.setLast_index(paymentSession.getSessionId());
			JSONArray origPayRequest=CommonUtil.fetchJsonArray(paymentSession.getOriginatingMessage());
			if (ignorePaymentSession(portalSession,inputMsg,(JSONObject)origPayRequest.get(1))){
				continue;
			}
			setPaymentSessionToMessage(portalSession,inputMsg,paymentSession,(JSONObject)origPayRequest.get(1));
		}
	}
	private void inquireCompleted(PortalSession portalSession,
			InquirePaymentRequestsDTO inputMsg, boolean aggregatorView) throws PortalException {
		String hbmQuery=" select psnh_alias.* from (select psnh_alia.* from PAYMENT_SESSION_HISTORY_TABLE psnh_alia where ";
		inputMsg.setRequests(new ArrayList<InquirePaymentRequest>());;
		if (aggregatorView) {
			hbmQuery+="payee_instn_id IN (SELECT merchant_id FROM Merchant_Master_Table where merchant_aggregator = :aggregator_id) ";
		}
		else {
			hbmQuery+=" 1 = 1 ";
		}
		if(CommonUtil.isSet(inputMsg.getMerchant_id())){
			hbmQuery+=" and payee_instn_id = :instn_id ";
		}
		if (inputMsg.getInt_operator_id().isEmpty()==false){
			hbmQuery+=" and (payee_id is null or payee_id = :int_operator_id )";
		}
		if (inputMsg.getConsumer_id().isEmpty()==false){	
			hbmQuery+=" and ((payer_id = :int_consumer_id and payer_instn_id = :int_consumer_instn_id ) or payer_id = :consumer_id ) ";
					//+ " AND (PAYER_INSTN_ID IS NULL OR PAYER_INSTN_ID = :int_consumer_instn_id OR "
					//+ " PAYER_INSTN_ID = :consumer_instn_id) ";'FP'
					//+ " AND (PAYER_INSTN_ID IS NOT NULL AND PAYER_ID IS NOT NULL) ";
		}
		if( CommonUtil.isSet(inputMsg.getConsumer_instn_id()) == true ) {
			hbmQuery+=" AND PAYER_INSTN_ID = :consumer_instn_id ";
		}
		/*     
		 * 	strcat(qry," WHERE (PAYER_ID = :S OR PAYER_ID = :S) ");
         *	strcat(qry," AND (PAYER_INSTN_ID IS NULL OR PAYER_INSTN_ID = :S OR PAYER_INSTN_ID = :S)  ");
		*/
		if (inputMsg.getPayment_reference().isEmpty() == false){
			hbmQuery+=" and session_id = :payment_reference ";
		}
		if (inputMsg.getFrom_date().isEmpty()==false){
			hbmQuery+=" and session_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";
		}
		if (inputMsg.getTo_date().isEmpty()==false){
			hbmQuery+=" and session_date <= TO_DATE(:to_date,'YYYY-MM-DD HH24:MI:SS') ";
		}
		if (inputMsg.getStatus().equalsIgnoreCase(FILTER_LOGGED)){
			hbmQuery+=" and sub_status = 'G' ";
		}
		else if (inputMsg.getStatus().equalsIgnoreCase(FILTER_EXPIRED)){
			hbmQuery+=" and sub_status = 'D' ";
		}
		else if (inputMsg.getStatus().equalsIgnoreCase(FILTER_FAILED)){
			hbmQuery+=" and sub_status not in ('C','R','V','E','L','G','D') ";
		}
		else if (inputMsg.getStatus().equalsIgnoreCase(FILTER_REVERSED)){
			hbmQuery+=" and sub_status = 'E' ";
		}
		else if (inputMsg.getStatus().equalsIgnoreCase(FILTER_SUCCESSFUL)){
			hbmQuery+=" and sub_status in ('C','R','V') ";
		}
		/* These two modes are implemented, to give the status of the original payments and a split of 
		 * successfully completed payments that are in success status  and  reversed.  
		 * Done based  on Bagri requirement 
		 * */
		else if (inputMsg.getStatus().equalsIgnoreCase(FILTER_SUCCESSFUL_PAID)){
			hbmQuery+=" and sub_status = 'C' ";
		}
		else if (inputMsg.getStatus().equalsIgnoreCase(FILTER_SUCCESSFUL_REVERSED)){
			hbmQuery+=" and sub_status in ('R','V') ";
		}
		if (CommonUtil.isSet(inputMsg.getLast_index())){
			hbmQuery+=" and session_id < :last_index ";
		}
		hbmQuery+=" order by session_id desc";
		hbmQuery += " ) psnh_alias ";
		hbmQuery+= " where ROWNUM <= :number_of_record";
		SQLQuery query = (SQLQuery) portalSession.getCoreSession()
				.createSQLQuery(hbmQuery)
				.addEntity("psnh_alias",PSNH.class);
		query.setParameter("number_of_record",new Long(InquireConstants.MAX_RECORDS_FETCH));
		if(aggregatorView){
			if(CommonUtil.isSet(inputMsg.getId())){
				query.setParameter("aggregator_id",inputMsg.getId());
			}
			if(CommonUtil.isSet(inputMsg.getInstn_id())){
				query.setParameter("aggregator_id",inputMsg.getInstn_id());
			}
		}
		if(CommonUtil.isSet(inputMsg.getMerchant_id())){
			query.setParameter("instn_id", inputMsg.getMerchant_id());
		}
		if (inputMsg.getInt_operator_id().isEmpty()==false){
			query.setParameter("int_operator_id",inputMsg.getInt_operator_id() );
		}
		if (inputMsg.getConsumer_id().isEmpty()==false){
			//query.setParameter("consumer_instn_id",inputMsg.getConsumer_instn_id() );
			//query.setParameter("int_consumer_instn_id",inputMsg.getMerchant_id() );
			query.setParameter("consumer_id",inputMsg.getConsumer_id() );
			query.setParameter("int_consumer_id",inputMsg.getInt_consumer_id() );
			query.setParameter("int_consumer_instn_id",inputMsg.getInt_consumer_instn_id() );
			
		}
		if( CommonUtil.isSet(inputMsg.getConsumer_instn_id()) == true ) {
			query.setParameter("consumer_instn_id",inputMsg.getConsumer_instn_id() );
		}
		if (inputMsg.getPayment_reference().isEmpty()==false){
			query.setParameter("payment_reference",inputMsg.getPayment_reference() );
		}
		if (inputMsg.getFrom_date().isEmpty()==false){
			query.setParameter("from_date",inputMsg.getFrom_date());
		}
		if (inputMsg.getTo_date().isEmpty()==false){
			query.setParameter("to_date",inputMsg.getTo_date());
		}
		if (CommonUtil.isSet(inputMsg.getLast_index())){
			query.setParameter("last_index",inputMsg.getLast_index());
		}
		List<PSNH> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		Iterator<PSNH> itr = resultList.iterator();
		PSNH paymentSession = null;
		inputMsg.setRequests(new ArrayList<InquirePaymentRequest>());
		inputMsg.setMore_exists(Constants.NO);
			if (resultList.size() == InquireConstants.MAX_RECORDS_FETCH){
				inputMsg.setMore_exists(Constants.YES);
			} else {
				inputMsg.setMore_exists(Constants.NO);
			}
		while (itr.hasNext()) {
			paymentSession = itr.next();
			log.debug("Payment Reference:"+paymentSession.getSessionId());
			inputMsg.setLast_index(paymentSession.getSessionId());
			JSONObject merchantRequest=fetchMerchantRequest(paymentSession,paymentSession.getPayeeInstnId());

			if (merchantRequest == null){
				log.debug("Payment Reference:"+paymentSession.getSessionId()+"-----"+"is null");
				continue;
			}
			log.debug("Payment Reference:"+paymentSession.getSessionId()+"-----"+merchantRequest.toJSONString());
			if (ignorePaymentSession(portalSession,inputMsg,merchantRequest)){
				log.debug("Payment Reference:"+paymentSession.getSessionId()+"-----"+"is ignored");
				continue;
			}
			setPaymentSessionToMessage(portalSession,inputMsg,paymentSession,(JSONObject)merchantRequest);
		}
	}
	
	
	private void inquireAll(PortalSession portalSession,
			InquirePaymentRequestsDTO inputMsg, boolean aggregatorView) throws PortalException {
		//outer query to order by
		String hbmQuery  =  "Select * from ( ";
		//outer query to order by 
		hbmQuery  +=  " Select * from ( ";
		//PSN outer query start
		hbmQuery  +=  " Select * from ( ";
		//PSN query start 
		hbmQuery+= " SELECT SESSION_ID,'P' as STATUS from PSN where ";
		if (aggregatorView) {
			hbmQuery+=" payee_instn_id IN (SELECT merchant_id FROM Merchant_Master_Table where merchant_aggregator = :aggregator_id) ";
		}
		else {
			hbmQuery+=" 1 = 1 ";
		}
		if(CommonUtil.isSet(inputMsg.getMerchant_id())){
			hbmQuery+=" and payee_instn_id = :instn_id ";
		}
		if (inputMsg.getInt_operator_id().isEmpty()==false){
			hbmQuery+=" and (payee_id is null or payee_id = :int_operator_id ) ";
		}
		if (inputMsg.getConsumer_id().isEmpty()==false){	
			hbmQuery+=" and ((payer_id = :int_consumer_id and payer_instn_id = :int_consumer_instn_id ) or payer_id = :consumer_id ) ";
					//+ " AND (PAYER_INSTN_ID IS NULL OR PAYER_INSTN_ID = :int_consumer_instn_id OR "
					//+ " PAYER_INSTN_ID = :consumer_instn_id)  ";
					//+ " AND (PAYER_INSTN_ID IS NOT NULL AND PAYER_ID IS NOT NULL) ";
		}
		if( CommonUtil.isSet(inputMsg.getConsumer_instn_id()) == true ) {
			hbmQuery+=" AND PAYER_INSTN_ID = :consumer_instn_id ";
		}
		if (inputMsg.getPayment_reference().isEmpty()==false){
			hbmQuery+=" and session_id = :payment_reference ";
		}
		if (inputMsg.getFrom_date().isEmpty()==false){
			hbmQuery+=" and session_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";
		}
		if (inputMsg.getTo_date().isEmpty()==false){
			hbmQuery+=" and session_date <= TO_DATE(:to_date,'YYYY-MM-DD HH24:MI:SS') ";
		}
		if(inputMsg.getStatus().equalsIgnoreCase(FILTER_ALL)){
			hbmQuery+=" and sub_status not in ('N','E','L') ";
		}
		if(inputMsg.getStatus().equalsIgnoreCase(FILTER_ATTEMPTED)){
			hbmQuery+=" and sub_status not in ('N','E','L','X') ";
		}
		hbmQuery+=" order by session_id desc ) ";
			hbmQuery+= " where ROWNUM <= :number_of_record ";
			if (CommonUtil.isSet(inputMsg.getLast_index())){
				hbmQuery+=" and session_id < :last_index ";
			}
		//PSN Clause end  and union starts
		hbmQuery+=" UNION ALL ";
		//PSNH outer query 
		hbmQuery  +=  " Select * from ( ";
		hbmQuery  += " SELECT SESSION_ID,'C' as STATUS from PSNH where ";
		if (aggregatorView) {
			hbmQuery+=" payee_instn_id IN (SELECT merchant_id FROM Merchant_Master_Table where merchant_aggregator = :aggregator_id) ";
		}
		else {
			hbmQuery+=" 1 = 1 ";
		}
		if(CommonUtil.isSet(inputMsg.getMerchant_id())){
			hbmQuery+=" and payee_instn_id = :instn_id ";
		}
		if (inputMsg.getInt_operator_id().isEmpty()==false){
			hbmQuery+=" and (payee_id is null or payee_id = :int_operator_id ) ";
		}
		if (inputMsg.getConsumer_id().isEmpty()==false){	
			hbmQuery+=" and ((payer_id = :int_consumer_id and payer_instn_id = :int_consumer_instn_id ) or payer_id = :consumer_id ) ";
					//+ " AND (PAYER_INSTN_ID IS NULL OR PAYER_INSTN_ID = :int_consumer_instn_id OR "
					//+ " PAYER_INSTN_ID = :consumer_instn_id) ";
					//+ " AND (PAYER_INSTN_ID IS NOT NULL AND PAYER_ID IS NOT NULL) ";
		}
		if( CommonUtil.isSet(inputMsg.getConsumer_instn_id()) == true ) {
			hbmQuery+=" AND PAYER_INSTN_ID = :consumer_instn_id ";
		}
		if (inputMsg.getPayment_reference().isEmpty()==false){
			hbmQuery+=" and session_id = :payment_reference ";
		}
		if (inputMsg.getFrom_date().isEmpty()==false){
			hbmQuery+=" and session_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";
		}
		if (inputMsg.getTo_date().isEmpty()==false){
			hbmQuery+=" and session_date <= TO_DATE(:to_date,'YYYY-MM-DD HH24:MI:SS') ";
		}
		if(inputMsg.getStatus().equalsIgnoreCase(FILTER_ALL)){
			hbmQuery+=" and sub_status not in ('N','E','L') ";
		}
		if(inputMsg.getStatus().equalsIgnoreCase(FILTER_ATTEMPTED)){
			hbmQuery+=" and sub_status not in ('N','E','L','X') ";
		}
		hbmQuery+=" order by session_id desc ) ";
		//PSNH query end and selecting first 500
		hbmQuery+= " where ROWNUM <= :number_of_record ";
		if (CommonUtil.isSet(inputMsg.getLast_index())){
			hbmQuery+=" and session_id < :last_index ";
		}
		//selecting first 500 from PSN and PSNH
		hbmQuery+=" ) order by session_id desc ) ";
		hbmQuery += " where ROWNUM <= :number_of_record ";
		if (CommonUtil.isSet(inputMsg.getLast_index())){
			hbmQuery+=" and session_id < :last_index ";
		}
		Query query = portalSession.getCoreSession().createSQLQuery(hbmQuery)
				.addScalar("session_id",StandardBasicTypes.STRING)
				.addScalar("status",StandardBasicTypes.STRING);
		
		if(aggregatorView){
			if(CommonUtil.isSet(inputMsg.getId())){
				query.setParameter("aggregator_id",inputMsg.getId());
			}
			if(CommonUtil.isSet(inputMsg.getInstn_id())){
				query.setParameter("aggregator_id",inputMsg.getInstn_id());
			}
		}
		if(CommonUtil.isSet(inputMsg.getMerchant_id())){
			query.setParameter("instn_id", inputMsg.getMerchant_id());
		}
		if (inputMsg.getInt_operator_id().isEmpty()==false){
			query.setParameter("int_operator_id",inputMsg.getInt_operator_id() );
		}
		if (inputMsg.getConsumer_id().isEmpty()==false){
			//query.setParameter("consumer_instn_id",inputMsg.getConsumer_instn_id() );
			//query.setParameter("int_consumer_instn_id",inputMsg.getMerchant_id() );
			query.setParameter("consumer_id",inputMsg.getConsumer_id() );
			query.setParameter("int_consumer_id",inputMsg.getInt_consumer_id() );
			query.setParameter("int_consumer_instn_id",inputMsg.getInt_consumer_instn_id() );
		}
		if( CommonUtil.isSet(inputMsg.getConsumer_instn_id()) == true ) {
			query.setParameter("consumer_instn_id",inputMsg.getConsumer_instn_id() );
		}
		if (inputMsg.getPayment_reference().isEmpty()==false){
			query.setParameter("payment_reference",inputMsg.getPayment_reference());
		}
		if (inputMsg.getFrom_date().isEmpty()==false){
			query.setParameter("from_date",inputMsg.getFrom_date());
		}
		if (inputMsg.getTo_date().isEmpty()==false){
			query.setParameter("to_date",inputMsg.getTo_date());
		}
		query.setParameter("number_of_record",new Long(InquireConstants.MAX_RECORDS_FETCH));
		if (CommonUtil.isSet(inputMsg.getLast_index())){
			query.setParameter("last_index",inputMsg.getLast_index());
		}
		inputMsg.setRequests(new ArrayList<InquirePaymentRequest>());
		List<Object[]> txns = query.list();;
		inputMsg.setMore_exists(Constants.NO);
		if (txns != null && txns.size() > 0){
			if (txns.size() == InquireConstants.MAX_RECORDS_FETCH){
				inputMsg.setMore_exists(Constants.YES);
			}
			StringBuffer psn_list  = new StringBuffer();
			StringBuffer psnh_list = new StringBuffer();
			//parsing through results to find the list 
			for(int i=0;i<txns.size();i++){
				Object[] row =  txns.get(i);
				String sessionId = (String)row[0];
				String status =(String)row[1];
				if (status.equalsIgnoreCase("P")){
					CommonUtil.addValueToStringBufferWithDelim(psn_list,sessionId,Constants.COMMA_DELIMITER);
				}else {
					CommonUtil.addValueToStringBufferWithDelim(psnh_list,sessionId,Constants.COMMA_DELIMITER);
				}
			}
			log.debug("psn  list "+psn_list.toString());
			log.debug("psnh  list "+psnh_list.toString());
			HashMap<String, PSN> psnHashmap = new HashMap<String, PSN>();
			HashMap<String, PSNH> psnhHashmap = new HashMap<String, PSNH>();
			if(psn_list.length()>0) {
				ArrayList<PSN> resList = fetchInProgressPaymentSessionList(portalSession, psn_list.toString());
				Iterator<PSN> itr = resList.iterator();
				while(itr.hasNext()) {
					PSN psn = itr.next();
					psnHashmap.put(psn.getSessionId(), psn);
				}
			}
			if(psnh_list.length()>0) {
				ArrayList<PSNH> resList = fetchCompletedPaymentSessionList(portalSession, psnh_list.toString());
				Iterator<PSNH> itr = resList.iterator();
				while(itr.hasNext()) {
					PSNH psnh = itr.next();
					psnhHashmap.put(psnh.getSessionId(), psnh);
				}
			}
			log.info("found psn and psnh records now adding to message");
			for(int i=0;i<txns.size();i++){
				Object[] row =  txns.get(i);
				String sessionId = (String)row[0];
				String status =(String)row[1];
				if (status.equalsIgnoreCase("P")){
					if(!psnHashmap.containsKey(sessionId)) {
						//TODO we can add a Exception mail using EHT for developer 
						log.error("a record is missing in hashmap");
						continue;
					}
					PSN paymentSession = psnHashmap.get(sessionId);
					log.debug("Payment Reference:"+paymentSession.getSessionId());
					inputMsg.setLast_index(paymentSession.getSessionId());
					JSONArray origPayRequest=CommonUtil.fetchJsonArray(paymentSession.getOriginatingMessage());
					if (ignorePaymentSession(portalSession,inputMsg,(JSONObject)origPayRequest.get(1))){
						continue;
					}
					setPaymentSessionToMessage(portalSession,inputMsg,paymentSession,(JSONObject)origPayRequest.get(1));
				}
				else {
					if(!psnhHashmap.containsKey(sessionId)) {
						log.error("a record is missing in hashmap");
						continue;
					}
					PSNH paymentSession = psnhHashmap.get(sessionId);
					log.debug("Payment Reference:"+paymentSession.getSessionId());
					inputMsg.setLast_index(paymentSession.getSessionId());
					JSONObject merchantRequest=fetchMerchantRequest(paymentSession,inputMsg.getMerchant_id());
					if (merchantRequest == null){
						continue;
					}
					if (ignorePaymentSession(portalSession,inputMsg,merchantRequest)){
						continue;
					}
					setPaymentSessionToMessage(portalSession,inputMsg,paymentSession,(JSONObject)merchantRequest);
				}	
			}
			/*for(int i=0;i<txns.size();i++){
				Object[] row =  txns.get(i);
				String sessionId = (String)row[0];
				String status =(String)row[1];
				if (status.equalsIgnoreCase("P")){
					PSN paymentSession = fetchInProgressPaymentSession(portalSession,sessionId);
					log.debug("Payment Reference:"+paymentSession.getSessionId());
					inputMsg.setLast_index(paymentSession.getSessionId());
					JSONArray origPayRequest=CommonUtil.fetchJsonArray(paymentSession.getOriginatingMessage());
					if (ignorePaymentSession(portalSession,inputMsg,(JSONObject)origPayRequest.get(1))){
						continue;
					}
					setPaymentSessionToMessage(portalSession,inputMsg,paymentSession,(JSONObject)origPayRequest.get(1));
				}
				else {
					PSNH paymentSession = fetchCompletedPaymentSession(portalSession,sessionId);
					log.debug("Payment Reference:"+paymentSession.getSessionId());
					inputMsg.setLast_index(paymentSession.getSessionId());
					JSONObject merchantRequest=fetchMerchantRequest(paymentSession,inputMsg.getMerchant_id());
					if (merchantRequest == null){
						continue;
					}
					if (ignorePaymentSession(portalSession,inputMsg,merchantRequest)){
						continue;
					}
					setPaymentSessionToMessage(portalSession,inputMsg,paymentSession,(JSONObject)merchantRequest);
				}	
			}*/
		}
	}

	public void inquire(PortalSession portalSession,
			InquirePaymentRequestsDTO inputMsg, boolean aggregatorView) throws PortalException {
		String status=inputMsg.getStatus();
		if (status.equalsIgnoreCase(FILTER_ALL)){
			inquireAll(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_EXPIRED)){
			inquireCompleted(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_FAILED)){
			inquireCompleted(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_PENDING)){
			inquireInProgress(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_REVERSED)){
			inquireCompleted(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_SUCCESSFUL)){
			inquireCompleted(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_UNCLAIMED)){
			inquireInProgress(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_LOGGED)){
			inquireCompleted(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_ATTEMPTED)){
			inquireAll(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_SUCCESSFUL_PAID)){
			inquireCompleted(portalSession,inputMsg,aggregatorView);
			return;
		}
		if (status.equalsIgnoreCase(FILTER_SUCCESSFUL_REVERSED)){
			inquireCompleted(portalSession,inputMsg,aggregatorView);
			return;
		}
	}


	public void inquireAllSITran(PortalSession portalSession,
            SITranInquiryDTO inputMsg, boolean aggregatorView) throws PortalException {
        String instnId = "";
        String hbmQuery=  "Select * from ( SELECT PSN.SESSION_ID,'P' as STATUS from SITT,PSN where SITT.invoice_id=PSN.reference and";
        if (aggregatorView) {
            instnId=inputMsg.getInstn_id();
            hbmQuery+=" PSN.payee_instn_id IN (SELECT merchant_id FROM Merchant_Master_Table where merchant_aggregator = :aggregator_id) ";
        }
        else {
            hbmQuery+=" 1 = 1 ";
        }
        if(CommonUtil.isSet(inputMsg.getMerchant_id())){
            hbmQuery+=" and PSN.payee_instn_id = :instn_id ";
        }
        if (inputMsg.getInvoice_id().isEmpty()==false){
            hbmQuery+=" and SITT.invoice_id = :invoice_id"; 
        }
        if (inputMsg.getSi_token().isEmpty()==false){
            hbmQuery+=" and SITT.si_token = :si_token";
        }
        if (inputMsg.getPayment_reference().isEmpty()==false){
            hbmQuery+=" and PSN.session_id = :payment_reference ";
        }
        if (inputMsg.getFrom_date().isEmpty()==false){
            hbmQuery+=" and PSN.session_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";
        }
        if (inputMsg.getTo_date().isEmpty()==false){
            hbmQuery+=" and PSN.session_date <= TO_DATE(:to_date,'YYYY-MM-DD HH24:MI:SS') ";
        }
        hbmQuery+=" UNION ALL SELECT PSNH.SESSION_ID,'C' as STATUS from SITT,PSNH where SITT.invoice_id=PSNH.reference and";
        if (aggregatorView) {
            instnId=inputMsg.getInstn_id();
            hbmQuery+=" PSNH.payee_instn_id IN (SELECT merchant_id FROM Merchant_Master_Table where merchant_aggregator = :aggregator_id) ";
        }
        else {
            hbmQuery+=" 1 = 1 ";
        }
        if(CommonUtil.isSet(inputMsg.getMerchant_id())){
            hbmQuery+=" and PSNH.payee_instn_id = :instn_id ";
        }
        if (inputMsg.getInvoice_id().isEmpty()==false){
            hbmQuery+=" and SITT.invoice_id = :invoice_id"; 
        }
        if (inputMsg.getSi_token().isEmpty()==false){
            hbmQuery+=" and SITT.si_token = :si_token";
        }
        if (inputMsg.getPayment_reference().isEmpty()==false){
            hbmQuery+=" and PSNH.session_id = :payment_reference ";
        }
        if (inputMsg.getFrom_date().isEmpty()==false){
            hbmQuery+=" and PSNH.session_date >= TO_DATE(:from_date,'YYYY-MM-DD HH24:MI:SS') ";
        }
        if (inputMsg.getTo_date().isEmpty()==false){
            hbmQuery+=" and PSNH.session_date <= TO_DATE(:to_date,'YYYY-MM-DD HH24:MI:SS') ";
        }
        hbmQuery+=" order by session_id desc ";
        hbmQuery += " ) where ROWNUM <= :number_of_record ";
        if (CommonUtil.isSet(inputMsg.getLast_index())){
            hbmQuery+=" and session_id < :last_index ";
        }
        Query query = portalSession.getCoreSession().createSQLQuery(hbmQuery)
                .addScalar("session_id",StandardBasicTypes.STRING)
                .addScalar("status",StandardBasicTypes.STRING)
                .setParameter("number_of_record",new Long(InquireConstants.MAX_RECORDS_FETCH));
        if(aggregatorView){
            if(CommonUtil.isSet(inputMsg.getId())){
                query.setParameter("aggregator_id",inputMsg.getId());
            }
            if(CommonUtil.isSet(inputMsg.getInstn_id())){
                query.setParameter("aggregator_id",inputMsg.getInstn_id());
            }
        }
        if(CommonUtil.isSet(inputMsg.getMerchant_id())){
            query.setParameter("instn_id", inputMsg.getMerchant_id());
        }
        if (inputMsg.getInvoice_id().isEmpty()==false){
            query.setParameter("invoice_id",inputMsg.getInvoice_id());
        }
        if (inputMsg.getSi_token().isEmpty()==false){
            query.setParameter("si_token",inputMsg.getSi_token());
        }
        if (inputMsg.getPayment_reference().isEmpty()==false){
            query.setParameter("payment_reference",inputMsg.getPayment_reference());
        }
        if (inputMsg.getFrom_date().isEmpty()==false){
            query.setParameter("from_date",inputMsg.getFrom_date());
        }
        if (inputMsg.getTo_date().isEmpty()==false){
            query.setParameter("to_date",inputMsg.getTo_date());
        }
        if (CommonUtil.isSet(inputMsg.getLast_index())){
            query.setParameter("last_index",inputMsg.getLast_index());
        }
        inputMsg.setSiTranDetail(new ArrayList<SITranDetail>());
        List<Object[]> txns = query.list();
        int curr_rec = 0;
        inputMsg.setMore_exists(Constants.NO);
        if (txns != null && txns.size() > 0){
            if (txns.size() == InquireConstants.MAX_RECORDS_FETCH){
                inputMsg.setMore_exists(Constants.YES);
            }
            for(int i=0;i<txns.size();i++){
                Object[] row =  txns.get(i);
                String sessionId = (String)row[0];
                String status =(String)row[1];
                if (status.equalsIgnoreCase("P")){
                    PSN paymentSession = fetchInProgressPaymentSession(portalSession,sessionId);
                    log.debug("Payment Reference:"+paymentSession.getSessionId());
                    inputMsg.setLast_index(paymentSession.getSessionId());
                    JSONArray origPayRequest=CommonUtil.fetchJsonArray(paymentSession.getOriginatingMessage());
                    if (ignoreSIPaymentSession(portalSession,inputMsg,(JSONObject)origPayRequest.get(1))){
                        continue;
                    }
                    curr_rec++;
                    setSIPaymentSessionToMessage(portalSession,inputMsg,paymentSession,(JSONObject)origPayRequest.get(1));
                }
                else {
                    PSNH paymentSession = fetchCompletedPaymentSession(portalSession,sessionId);
                    log.debug("Payment Reference:"+paymentSession.getSessionId());
                    inputMsg.setLast_index(paymentSession.getSessionId());
                    JSONObject merchantRequest=fetchMerchantRequest(paymentSession,inputMsg.getMerchant_id());
                    if (merchantRequest == null){
                        continue;
                    }
                    if (ignoreSIPaymentSession(portalSession,inputMsg,merchantRequest)){
                        continue;
                    }
                    curr_rec++;
                    setSIPaymentSessionToMessage(portalSession,inputMsg,paymentSession,(JSONObject)merchantRequest);
                }   
            }
        }
    }
	
	
	
}

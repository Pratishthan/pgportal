package com.fonepaisa.fpportal.aatma.handler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.fpportal.aatma.vo.GetTranInqVO;
import com.fonepaisa.fpportal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.aatma.vo.TranInfoVO;
import com.fonepaisa.fpportal.aatma.vo.VerifyEmailVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.APIKeyDTO;
import com.fonepaisa.fpportal.dto.AddWalletDTO;
import com.fonepaisa.fpportal.dto.CalcTdrDTO;
import com.fonepaisa.fpportal.dto.ChangePasswordDTO;
import com.fonepaisa.fpportal.dto.Charge;
import com.fonepaisa.fpportal.dto.ChargesAATMADTO;
import com.fonepaisa.fpportal.dto.ConsumerRegDTO;
import com.fonepaisa.fpportal.dto.ForgotPasswordDTO;
import com.fonepaisa.fpportal.dto.GenerateHostfileDTO;
import com.fonepaisa.fpportal.dto.MerchantDetailsDTO;
import com.fonepaisa.fpportal.dto.MerchantInquirePayments;
import com.fonepaisa.fpportal.dto.MerchantPayoutDTO;
import com.fonepaisa.fpportal.dto.MerchantStoreList;
import com.fonepaisa.fpportal.dto.Merchant_inquire_payout;
import com.fonepaisa.fpportal.dto.PayRequestDTO;
import com.fonepaisa.fpportal.dto.PayoutTranList;
import com.fonepaisa.fpportal.dto.ProcUserProfileDTO;
import com.fonepaisa.fpportal.dto.ProcessOtpDTO;
import com.fonepaisa.fpportal.dto.ProcessReversalRequestDTO;
import com.fonepaisa.fpportal.dto.StoreIdDTO;
import com.fonepaisa.fpportal.dto.TBUTDRList;
import com.fonepaisa.fpportal.dto.TransactionList;
import com.fonepaisa.fpportal.dto.UpdateTDRandTaxDTO;
import com.fonepaisa.fpportal.dto.WalletActivateDTO;
import com.fonepaisa.fpportal.dto.Wallet_disablingDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.db.core.PropertyFile;
import com.fonepaisa.portal.dto.common.InquirePayList;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.exception.PortalException;

public class AATMARequestsUtil {

	static Logger log = Logger.getLogger(AATMARequestsUtil.class.getName());
	public int authorizeMessage(AuthorizeMessageVO authorizeMessageVo, UautDAO uautDAO) throws PortalException{
		PropertyUtil propertyUtil = new PropertyUtil();
		String authTest = propertyUtil.getAuthTest();
		if (authTest.equalsIgnoreCase("N")==true){
			return 0;
		}
		/*Make Payment Request to AATMA Server*/
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.AUTH_MSG, authorizeMessageVo, uautDAO); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
			return 0;
		}
		else {
			return 1;
		}
	}
	public int processPayment(ProcessPaymentVO processPaymentVo, UautDAO uautDAO) throws PortalException{
		/*Make Payment Request to AATMA Server*/
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.PROCESS_PAYMENT,processPaymentVo, uautDAO);
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		
		processPaymentVo.setResponseCode(responseCode);
		String str = response.toJSONString();
		processPaymentVo.setResendMessageData(str);
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS) || responseCode.equals(AATMAConstants.RESPONSE_CODE_9000)) {
			processPaymentVo.setDate(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.DATE));
			processPaymentVo.setTime(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.TIME));
			processPaymentVo.setStan(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.STAN));
			processPaymentVo.setRRN(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.RRN));
			processPaymentVo.setOrigDeviceId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.ORIGINATING_DEVICE_ID));
			processPaymentVo.setOrigDeviceType(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.ORIGINATING_DEVICE_TYPE));
			processPaymentVo.setAcquiringDevice(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.ACQUIRING_DEVICE));
			processPaymentVo.setToken(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.TOKEN));
			processPaymentVo.setInstnId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.INSTN_ID));
			processPaymentVo.setEventId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.EVENT_ID));
			processPaymentVo.setUserId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.USER_ID));
			processPaymentVo.setStore_id(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.STORE_ID));
			processPaymentVo.setFmtUserId(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.FMT_USER_ID));
			processPaymentVo.setNote(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.NOTE));
			processPaymentVo.setAddnlInfo(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.ADDNL_INFO));
			processPaymentVo.setTransferAmt(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.TRANSFER_AMOUNT));
			processPaymentVo.setDiscount(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.DISCOUNT));
			processPaymentVo.setFee(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.FEE));
			processPaymentVo.setTotal(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.TOTAL));
			processPaymentVo.setInvoiceAmt(CommonUtil.getDoubleValueFromJson(responseJson,AATMAConstants.INVOICE_AMOUNT));
			processPaymentVo.setRevdAmt(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.REVD_AMT));
			
			processPaymentVo.setAgentEmail(CommonUtil.getStringValueFromJson(responseJson, AATMAConstants.EMAIL));
			processPaymentVo.setSubVent(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.SUBVENT));
			processPaymentVo.setSubvent_amount(CommonUtil.getDoubleValueFromJson(responseJson, AATMAConstants.SUBVENT_AMT));
			
			processPaymentVo.setResponseCode(responseCode);
			String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MSG);
			processPaymentVo.setResponseMsg(responseMsg);
			/*Set Values from process_payment json to processPaymentVO*/
			if (processPaymentVo.getReference() == null || processPaymentVo.getReference().isEmpty()){
				processPaymentVo.setReference((String)responseJson.get(AATMAConstants.REFERENCE));	
			}
			processPaymentVo.setPaymentReference((String)responseJson.get(AATMAConstants.PAYMENT_REFERENCE));
			processPaymentVo.setRevReference((String)responseJson.get(AATMAConstants.REV_REFERENCE));
			processPaymentVo.setShortPaymentReference((String)responseJson.get(AATMAConstants.PAYMENT_SHORT_CODE));
			String status=(String)responseJson.get(AATMAConstants.STATUS);
			if (status == null || status.isEmpty()) {
				processPaymentVo.setStatus('\0');
			}
			else {
				processPaymentVo.setStatus(status.charAt(0));
			}
			
			/* Fetch all the fields in processPaymentVO */
			
			JSONArray payeeListJSON = (JSONArray)responseJson.get(AATMAConstants.PAYEE_LIST);
			ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
			processPaymentVo.setPayeeList(payeeList);
			
			if (payeeListJSON != null ){
				@SuppressWarnings("unchecked")
				Iterator <JSONObject> pyeItr=payeeListJSON.iterator();
				
				while (pyeItr.hasNext()){
					PayeeDetailsVO payeeDetail= new PayeeDetailsVO();
					JSONObject payeeJson = pyeItr.next();
					payeeDetail.setVirtualAddress(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.VIRTUAL_ADDRESS));
					payeeDetail.setMobileNo(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.MOBILE_NO));
					payeeDetail.setEmail(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.EMAIL));
					payeeDetail.setAddressType(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.ADDRESS_TYPE));
					payeeDetail.setAddress(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.ADDRESS));
					payeeDetail.setBankId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.BANK_ID));
					payeeDetail.setConsumerId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.CUSTOMER_ID));
					payeeDetail.setFmtConsumerId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.FMT_CUSTOMER_ID));
					payeeDetail.setNickName(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.NICK_NAME));
					payeeDetail.setAmt(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.AMT));
					payeeDetail.setRevAmt(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.REV_AMT));
					payeeDetail.setRevdAmt(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.REVD_AMT));
					payeeDetail.setCrncy(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.CRNCY));
					payeeDetail.setBal(CommonUtil.getDoubleValueFromJson(payeeJson, AATMAConstants.BALANCE));
					payeeDetail.setInstnId(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.INSTN_ID));
					payeeDetail.setPgReference(CommonUtil.getStringValueFromJson(payeeJson, AATMAConstants.PG_REFERENCE));
					processPaymentVo.getPayeeList().add(payeeDetail);
					
				}
			}
			
			ArrayList<PayerDetailsVO> payerList= new ArrayList<PayerDetailsVO>();
			processPaymentVo.setPayerList(payerList);
			JSONArray payerListJSON = (JSONArray)responseJson.get(AATMAConstants.PAYER_LIST);
			if (payerListJSON != null){
				@SuppressWarnings("unchecked")
				Iterator <JSONObject> pyrItr=payerListJSON.iterator();
				while (pyrItr.hasNext()){
					JSONObject payerJson = pyrItr.next();
					PayerDetailsVO payerDetail= new PayerDetailsVO();
					payerDetail.setVirtualAddress(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.VIRTUAL_ADDRESS));
					payerDetail.setMobileNo(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.MOBILE_NO));
					payerDetail.setEmail(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.EMAIL));
					payerDetail.setAddressType(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.ADDRESS_TYPE));
					payerDetail.setAddress(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.ADDRESS));
					payerDetail.setBankId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.BANK_ID));
					payerDetail.setConsumerId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.CUSTOMER_ID));
					payerDetail.setFmtConsumerId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.FMT_CUSTOMER_ID));
					payerDetail.setNickName(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.NICK_NAME));
					payerDetail.setAmt(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.AMT));
					payerDetail.setRevAmt(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.REV_AMT));
					payerDetail.setRevdAmt(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.REVD_AMT));
					payerDetail.setCrncy(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.CRNCY));
					payerDetail.setInstnId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.INSTN_ID));
					payerDetail.setBal(CommonUtil.getDoubleValueFromJson(payerJson, AATMAConstants.BALANCE));
					payerDetail.setAuthType_1(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_TYPE_1));
					payerDetail.setAuthDetails_1(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_DETAILS_1));
					payerDetail.setAuthType_2(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_TYPE_2));
					payerDetail.setAuthDetails_2(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_DETAILS_2));
					payerDetail.setAuthType_3(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_TYPE_3));
					payerDetail.setAuthDetail_3(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.AUTH_DETAIL_3));
					payerDetail.setPgId(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.PG_ID));
					payerDetail.setPgReference(CommonUtil.getStringValueFromJson(payerJson, AATMAConstants.PG_REFERENCE));
					payerDetail.setPayment_date(CommonUtil.getStringValueFromJson(responseJson,AATMAConstants.PAYMENT_DATE));
					processPaymentVo.getPayerList().add(payerDetail);
				}
			}
			
			log.info("__"+processPaymentVo.toString());
			return 0;
		}
		else {
			String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MSG);
			processPaymentVo.setResponseMsg(responseMsg);
			processPaymentVo.setPaymentReference((String)responseJson.get(AATMAConstants.PAYMENT_REFERENCE));
			return 1;
		}

	}
	public void getWalletDetail(GetWalletDetailVO getWalletDetailVo, UautDAO uautDAO) throws PortalException{
		/*Make Payment Request to AATMA Server*/
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.GET_WALLET_DETAIL,getWalletDetailVo,uautDAO); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {

			getWalletDetailVo.setUser_id((String)responseJson.get(AATMAConstants.USER_ID));
			getWalletDetailVo.setWallet_acct_id((String)responseJson.get(AATMAConstants.WALLET_ACCT_ID));
			String avail_bal_str =  (String)responseJson.get(AATMAConstants.AVAIL_BAL);
			getWalletDetailVo.setAvail_bal(Double.parseDouble(avail_bal_str));
			String hold_bal_str =  (String)responseJson.get(AATMAConstants.HOLD_BAL);
			getWalletDetailVo.setHold_bal(Double.parseDouble(hold_bal_str));
			getWalletDetailVo.setDormant_flg((String)responseJson.get(AATMAConstants.DORMANT_FLG));
			getWalletDetailVo.setAcct_status((String)responseJson.get(AATMAConstants.ACCT_STATUS));
			getWalletDetailVo.setAdditional_dtl((String)responseJson.get(AATMAConstants.ADDITIONAL_DTL));
			getWalletDetailVo.setLast_tran_date((String)responseJson.get(AATMAConstants.LAST_TRAN_DATE));
			getWalletDetailVo.setBank_acct_id((String)responseJson.get(AATMAConstants.BANK_ACCT_ID));
		}
		getWalletDetailVo.setResponse_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		getWalletDetailVo.setResponse_display_message(responseMsg);


		return;
	}
	
	public void ActivateWallet(WalletActivateDTO walletActDTO, UautDAO uautDAO) throws PortalException{
		/*Make Payment Request to AATMA Server*/
		log.info(walletActDTO.toString());
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.PROCESS_MERCHANT_WALLET,walletActDTO,uautDAO); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		walletActDTO.setRespCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		walletActDTO.setRespMsg(responseMsg);
		return;
	}
	
	public void verifyEmail(VerifyEmailVO verifyEmailVo,UautDAO uautDAO) throws PortalException{
	    /*Make Payment Request to AATMA Server*/
        JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.VERIFY_EMAIL,verifyEmailVo,uautDAO); 
        JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
        String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
	    verifyEmailVo.setResponse_code(responseCode);
        String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
        verifyEmailVo.setResponse_display_message(responseMsg);
	    return;
	}
	public void getTranInq(GetTranInqVO getTranInqVo,  UautDAO uautDAO) throws PortalException{
		/*Make Payment Request to AATMA Server*/

		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.GET_TRAN_INQ,getTranInqVo , uautDAO ); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		Long tmp=0L;
		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
			JSONArray tran_list_json =  (JSONArray)responseJson.get(AATMAConstants.TRAN_LIST);
			if (tran_list_json != null){
				ArrayList<TranInfoVO> tranlist = new ArrayList<TranInfoVO>();
				@SuppressWarnings("unchecked")
				Iterator <JSONObject> tranItr =  tran_list_json.iterator();
				while (tranItr.hasNext()){

					JSONObject tranJson=(JSONObject)tranItr.next();
					TranInfoVO tranInfoVo= new TranInfoVO();
					tranInfoVo.setTran_date((String)tranJson.get(AATMAConstants.TRAN_DATE));
					tranInfoVo.setTran_id((String)tranJson.get(AATMAConstants.TRAN_ID));

					tmp=(Long)tranJson.get(AATMAConstants.PART_TRAN_ID);
					tranInfoVo.setPart_tran_id(tmp.intValue());
					tranInfoVo.setCr_dr_ind((String)tranJson.get(AATMAConstants.CR_DR_IND));
					String tran_Amt_Str = (String)tranJson.get(AATMAConstants.TRAN_AMT);
					tranInfoVo.setTran_amt(Double.parseDouble(tran_Amt_Str));
					tranInfoVo.setRemarks((String)tranJson.get(AATMAConstants.REMARKS));
					tranInfoVo.setOpening_bal(Double.parseDouble((String)tranJson.get(AATMAConstants.OPENING_BAL)));
					tranInfoVo.setClosing_bal(Double.parseDouble((String)tranJson.get(AATMAConstants.CLOSING_BAL)));
					tranInfoVo.setOpening_bal_dr_cr_ind((String)tranJson.get(AATMAConstants.OPENING_BAL_CR_DR_IND));
					tranInfoVo.setClosing_bal_dr_cr_ind((String)tranJson.get(AATMAConstants.CLOSING_BAL_CR_DR_IND));
					tranInfoVo.setCreated_at((String)tranJson.get(AATMAConstants.CREATED_AT));
					tranInfoVo.setEvent_id((String)tranJson.get(AATMAConstants.EVENT_ID));
					tranInfoVo.setBank_acct_id((String)tranJson.get(AATMAConstants.BANK_ACCT_ID));
					tranInfoVo.setBen_bank_acct_num((String)tranJson.get(AATMAConstants.BEN_BANK_ACCOUNT_NUM));
					tranInfoVo.setBeneficiary_name((String)tranJson.get(AATMAConstants.BENEFICIARY_NAME));
					tranInfoVo.setPayment_reference((String)tranJson.get(AATMAConstants.PAYMENT_REFERENCE));
					tranInfoVo.setMerchant_id((String)tranJson.get(AATMAConstants.MERCHANT_ID));
					tranInfoVo.setMerchant_name((String)tranJson.get(AATMAConstants.MERCHANT_NAME));
					tranInfoVo.setPayout_for_date((String)tranJson.get(AATMAConstants.PAYOUT_FOR_DATE));
					tranInfoVo.setStatus_flg((Character)tranJson.get(AATMAConstants.STATUS_FLAG));
					tranlist.add(tranInfoVo);
				}
				getTranInqVo.setTran_list(tranlist);
			}
			tmp=(Long)responseJson.get(AATMAConstants.START_NUM);
			getTranInqVo.setStart_num(Integer.valueOf(tmp.intValue()));
			tmp=(Long)responseJson.get(AATMAConstants.END_NUM);
			getTranInqVo.setEnd_num(Integer.valueOf(tmp.intValue()));
			tmp=(Long)responseJson.get(AATMAConstants.TOTAL_NUM_REC);
			getTranInqVo.setTotal_num_rec(Integer.valueOf(tmp.intValue()));
			getTranInqVo.setMore_exists((String)responseJson.get(AATMAConstants.MORE_EXISTS));
		}
		getTranInqVo.setResponse_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		getTranInqVo.setResponse_display_message(responseMsg);

		return;
	}
	public void processActivateUser(ActivateUserVO activateUser, UautDAO uautDao) throws PortalException {

		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.ACTIVATE_USER,activateUser , uautDao ); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		activateUser.setResponseCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		activateUser.setResponseMsg(responseMsg);
		return;
	}
	public void processTranInquire(MerchantInquirePayments merchInquire, UautDAO uautDao) throws PortalException {

		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.MERCHANT_INQUIRE_PAYMENTS,merchInquire , uautDao ); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		
		ArrayList<InquirePayList> payList= new ArrayList<InquirePayList>();
		merchInquire.setPay_list(payList);
		
		PropertyUtil propertyUtil = new PropertyUtil();
  		String pgShortCodeURL = propertyUtil.getProperyValue(Constants.PG_SHORT_URL);
		JSONArray payListJSON = (JSONArray)responseJson.get(AATMAConstants.PAY_LIST);  
		if (payListJSON != null){
			PropertyFile pmp = uautDao.fetch_1(uautDao,AATMAConstants.WALLET_EVENTS);
			ArrayList<String> event_ids = new ArrayList<String>(Arrays.asList(pmp.getValue().split(",")));
			log.info(payListJSON.toString());
			@SuppressWarnings("unchecked")
			Iterator <JSONObject> pyrItr = payListJSON.iterator();
			while (pyrItr.hasNext()){
				JSONObject payJson = pyrItr.next();
				InquirePayList payDetail= new InquirePayList();
				payDetail.setName(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.NAME));
				payDetail.setVer((long)payJson.get(AATMAConstants.VER));
				payDetail.setPayment_reference(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.PAYMENT_REFERENCE));
				payDetail.setPayment_date(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.PAYMENT_DATE));
				payDetail.setInvoice_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.INVOICE_ID));
				payDetail.setStore_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.STORE_ID));
				payDetail.setOperator_device_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.OPERATOR_DEVICE_ID));
				payDetail.setFmt_operator_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.FMT_OPERATOR_ID));
				payDetail.setCr_dr_ind(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.CR_DR_IND));
				payDetail.setInvoice_amt(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.INVOICE_AMOUNT));
				payDetail.setTotal_amt(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.TOTAL_AMT));
				payDetail.setRevd_amt(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.REVD_AMT));
				payDetail.setRemarks(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.REMARKS));
				payDetail.setSub_status(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.SUB_STATUS));
				payDetail.setRelated_reference(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.RELATED_REFERENCE));
				payDetail.setShort_code(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.SHORT_CODE));
				payDetail.setConsumer_instn_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.CONSUMER_INSTN_ID));
				payDetail.setConsumer_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.CONSUMER_ID));
				payDetail.setFmt_consumer_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.FMT_CONSUMER_ID));
				payDetail.setConsumer_first_name(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.CONSUMER_FIRST_NAME));
				payDetail.setConsumer_last_name(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.CONSUMER_LAST_NAME));
				payDetail.setOrig_txn_type(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.ORIG_TXN_TYPE));
				payDetail.setAddress_type(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.ADDRESS_TYPE));
				payDetail.setAddress(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.ADDRESS));
				payDetail.setInvoice_date(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.INVOICE_DATE));
				payDetail.setAddnl_info(CommonUtil.getStringValueFromJson(payJson,AATMAConstants.ADDNL_INFO));
				payDetail.setEvent_id(CommonUtil.getStringValueFromJson(payJson,AATMAConstants.EVENT_ID));
				payDetail.setMerch_id(CommonUtil.getStringValueFromJson(payJson,AATMAConstants.MERCH_ID));
				if(!(responseJson.get(AATMAConstants.SUB_STATUS).equals("C") || responseJson.get(AATMAConstants.SUB_STATUS).equals("E"))) {
					payDetail.setPg_url_shortcode(pgShortCodeURL + payDetail.getShort_code());
				}
				if(payDetail.getEvent_id() == null || payDetail.getEvent_id().trim().isEmpty() || !event_ids.contains(payDetail.getEvent_id())){
					merchInquire.getPay_list().add(payDetail);
				}
			}
		}
		String moreExists = (String)responseJson.get(AATMAConstants.MORE_EXISTS);
		merchInquire.setMore_exists(moreExists);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		merchInquire.setResp_code(responseCode);
		//String start_num = (String)responseJson.get(AATMAConstants.START_NUM);
		merchInquire.setStart_num((Long) responseJson.get(AATMAConstants.START_NUM));
		//String end_num = (String)responseJson.get(AATMAConstants.END_NUM);
		merchInquire.setEnd_num((Long)responseJson.get(AATMAConstants.END_NUM));
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MSG);
		merchInquire.setResp_msg(responseMsg);
		//log.info(responseJson.get(AATMAConstants.START_NUM)+" "+responseJson.get(AATMAConstants.END_NUM));
		log.info(responseJson.get(AATMAConstants.START_NUM).toString());
		log.info(merchInquire.toString());
		return;
	}

	public void CreateUserForMerch(CreateSingleUserForMerchDTO csufm, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest( AATMAConstants.ADD_USER , csufm , uautDao ); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		csufm.setRespCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		csufm.setRespMsg(responseMsg);
		log.info(csufm.toString());
		return;
	}
	public void ConsumerReg(ConsumerRegDTO ConsReg, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest( AATMAConstants.CONSUMER_REG , ConsReg , uautDao ); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		ConsReg.setResp_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		ConsReg.setResp_msg(responseMsg);
		log.info(ConsReg.toString());
		return;
	}
	public void addWallet(AddWalletDTO addWalDTO, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest( AATMAConstants.ADD_WALLET , addWalDTO , uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		addWalDTO.setResp_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		addWalDTO.setResp_msg(responseMsg);
		log.info(addWalDTO.toString());
		return;
	}
	public void processOTP(ProcessOtpDTO procOTPObj, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest( AATMAConstants.PROCESS_OTP , procOTPObj , uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		procOTPObj.setResp_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		procOTPObj.setResp_msg(responseMsg);
		log.info(procOTPObj.toString());
		return;
	}
	
	public void Wallet_disable_handler(Wallet_disablingDTO ConsReg, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest( AATMAConstants.WALLET_DISABLING , ConsReg , uautDao ); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);

		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		ConsReg.setResponse_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		ConsReg.setResponse_message(responseMsg);
		log.info(ConsReg.toString());
		return;
	}
	public void processmerchPayoutTranInquire(Merchant_inquire_payout merchInquire, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.MERCHANT_INQUIRE_PAYOUT,merchInquire , uautDao ); 
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		
		ArrayList<PayoutTranList> payList= new ArrayList<PayoutTranList>();
		merchInquire.setTran_list(payList);
		ArrayList<TransactionList> transaction_list = new ArrayList<TransactionList>();
		merchInquire.setTransaction_list(transaction_list);
		merchInquire.setTran_list(payList);
		
		JSONArray payListJSON = (JSONArray)responseJson.get(AATMAConstants.TRAN_LIST);
		if (payListJSON != null){
			log.info(payListJSON.toString());
			Iterator <JSONObject> pyrItr = payListJSON.iterator();
			if(merchInquire.getSign() == null || merchInquire.getSign()==""){
				while (pyrItr.hasNext()){
					JSONObject payJson = pyrItr.next();
					PayoutTranList payoutDetail= new PayoutTranList();					
					payoutDetail.setTran_date(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.TRAN_DATE));
					payoutDetail.setTran_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.TRAN_ID));
					payoutDetail.setPart_tran_id((long)payJson.get(AATMAConstants.PART_TRAN_ID));
					payoutDetail.setTran_amt(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.TRAN_AMT));
					payoutDetail.setRemarks(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.REMARKS));
					payoutDetail.setCr_dr_ind(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.CR_DR_IND));
					payoutDetail.setUrn(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.URN));
					payoutDetail.setOpening_bal(CommonUtil.getStringValueFromJson(payJson,AATMAConstants.OPENING_BAL));
					payoutDetail.setClosing_bal(CommonUtil.getStringValueFromJson(payJson,AATMAConstants.CLOSING_BAL));
					payoutDetail.setMsg_mode(CommonUtil.getStringValueFromJson(payJson,AATMAConstants.MSG_MODE));
					payoutDetail.setCreated_at(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.CREATED_AT));
					payoutDetail.setEvent_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.EVENT_ID));
					payoutDetail.setBank_acct_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.BANK_ACCT_ID));
					payoutDetail.setBen_bank_account_num(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.BEN_BANK_ACCOUNT_NUM));
					payoutDetail.setBeneficiary_name(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.BENEFICIARY_NAME));
					payoutDetail.setPayment_reference(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.PAYMENT_REFERENCE));
					payoutDetail.setStatus_flg(CommonUtil.getStringValueFromJson(payJson,AATMAConstants.STATUS_FLAG));
					payoutDetail.setMerchant_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.MERCHANT_ID));
					payoutDetail.setMerchant_name(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.MERCHANT_NAME));
					payoutDetail.setPayout_for_date(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.PAYOUT_FOR_DATE));
					payoutDetail.setOpening_bal_dr_cr_ind(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.OPENING_BAL_CR_DR_IND));
					payoutDetail.setClosing_bal_dr_cr_ind(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.CLOSING_BAL_CR_DR_IND));
					merchInquire.getTran_list().add(payoutDetail);
				}
			}
			else{
				while (pyrItr.hasNext()){
					JSONObject payJson = pyrItr.next();
					TransactionList tranList = new TransactionList();
					tranList.setMerchant_id(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.MERCHANT_ID));
					tranList.setUtr_no(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.URN));
					tranList.setPayout_amt(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.TRAN_AMT));
					tranList.setPayout_date(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.TRAN_DATE));
					tranList.setSettlement_date(CommonUtil.getStringValueFromJson(payJson, AATMAConstants.PAYOUT_FOR_DATE));
					merchInquire.getTransaction_list().add(tranList);
				}
			}
		}
		String moreExists = (String)responseJson.get(AATMAConstants.MORE_EXISTS);
		merchInquire.setMore_exists(moreExists);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		merchInquire.setResponse_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		merchInquire.setResponse_message(responseMsg);
		String service_name = (String)responseJson.get(AATMAConstants.NAME);
		merchInquire.setName(service_name);
		merchInquire.setStart_num((long)responseJson.get(AATMAConstants.START_NUM));
		merchInquire.setEnd_num((long)responseJson.get(AATMAConstants.END_NUM));
		log.info(merchInquire.toString());
		return;
	}
	
	public void processMerchantDetails(MerchantDetailsDTO merchDTO, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.GET_MERCHANT_DETAIL, merchDTO, uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		
		ArrayList<MerchantStoreList> storelist= new ArrayList<MerchantStoreList>();
		merchDTO.setStoreList(storelist);
		JSONArray storeListJson = (JSONArray)responseJson.get(AATMAConstants.STORE_LIST);
		if(storeListJson != null) {
			@SuppressWarnings("unchecked")
			Iterator <JSONObject> storelistItr = storeListJson.iterator();
			while (storelistItr.hasNext()){
				JSONObject listJson = storelistItr.next();
				MerchantStoreList storeList = new MerchantStoreList();
				storeList.setName(CommonUtil.getStringValueFromJson(listJson, AATMAConstants.NAME));
				storeList.setStore_id(CommonUtil.getStringValueFromJson(listJson, AATMAConstants.STORE_ID));
				storeList.setStore_name(CommonUtil.getStringValueFromJson(listJson, AATMAConstants.STORE_NAME));
				storeList.setVer((long)listJson.get(AATMAConstants.VER));
				
				merchDTO.getStoreList().add(storeList);
			}
		}
		
		merchDTO.setAddress1((String)responseJson.get(AATMAConstants.ADDRESS1));
		merchDTO.setAddress2((String)responseJson.get(AATMAConstants.ADDRESS2));
		merchDTO.setCity((String)responseJson.get(AATMAConstants.CITY));
		merchDTO.setCountry((String)responseJson.get(AATMAConstants.COUNTRY));
		merchDTO.setState((String)responseJson.get(AATMAConstants.STATE));
		merchDTO.setPinCode((String)responseJson.get(AATMAConstants.PIN_CODE));
		
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		merchDTO.setRespCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		merchDTO.setRespMsg(responseMsg);
		merchDTO.setConvFee((String)responseJson.get(AATMAConstants.CONV_FEE));
		merchDTO.setSubVent((String)responseJson.get(AATMAConstants.SUBVENT));
		return;
	}
	
	public void processUserProfile(ProcUserProfileDTO savePref, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.PROCESS_USER_PROFILE, savePref, uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		savePref.setResponse_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		savePref.setResponse_message(responseMsg);
		savePref.setPreferences((String)responseJson.get(AATMAConstants.PREFERENCES));
		return;
	}
	
	public void generateApiKey(APIKeyDTO apiDTO, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.GENERATE_API_KEY, apiDTO, uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		apiDTO.setResponse_code((String)responseJson.get(AATMAConstants.RESPONSE_CODE));
		apiDTO.setResponse_display_message((String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE));
		apiDTO.setApi_key((String)responseJson.get(AATMAConstants.API_KEY));
		return;
	}
	
	public void getApiKey(APIKeyDTO apiDTO, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.GET_API_KEY, apiDTO, uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		apiDTO.setResponse_code((String)responseJson.get(AATMAConstants.RESPONSE_CODE));
		apiDTO.setResponse_display_message((String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE));
		apiDTO.setApi_key((String)responseJson.get(AATMAConstants.API_KEY));
		return;
	}
	
	public void processForgotPassword(ForgotPasswordDTO forgotPass, UautDAO uautDao) throws PortalException {
		log.info("INSIDE___  " +forgotPass.toString());
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.RESET_PASSWORD, forgotPass, uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		forgotPass.setResponseCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		forgotPass.setResponseMessage(responseMsg);
		log.info("pass3"+forgotPass.getResponseMessage()+" "+forgotPass.getResponseMessage());
		//forgotPass.setPreferences((String)responseJson.get(AATMAConstants.PREFERENCES));
		return;
	}
	public void processSaveUserPrefernces(StoreIdDTO storeId, UautDAO uautDAO) throws PortalException{
		log.info("INSIDE__"+storeId);
	JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.SAVE_USER_PREFERNCES,storeId,uautDAO);
	JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
	String stId = (String)responseJson.get(AATMAConstants.PREFERENCES);
	storeId.setstore_id(stId);
	String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
	storeId.setResponse_code(responseCode);
	String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
	storeId.setResponse_message(responseMsg);
	log.info("pass3"+storeId.getResponse_code()+" "+storeId.getResponse_code());
	return;		
	}
	public void processGetUserPrefernces(StoreIdDTO storeId, UautDAO uautDAO) throws PortalException{
		log.info("INSIDE__"+storeId);
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.GET_USER_PREFERNCES,storeId,uautDAO);
		log.info(response);
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		log.info(responseJson);
		String stId = (String)responseJson.get(AATMAConstants.STORE_ID);
		storeId.setstore_id(stId);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		storeId.setResponse_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		storeId.setResponse_message(responseMsg);
		log.info("pass3"+storeId.getResponse_code()+" "+storeId.getResponse_code());
		return;		
	}
	public void generateHostFile(GenerateHostfileDTO hostFile, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.GENERATE_HOST, hostFile, uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		hostFile.setResponse_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		hostFile.setResponse_display_message(responseMsg);
		return;
	}
	public void doMerchantPayout(MerchantPayoutDTO merchPay, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.MERCHANT_PAYOUT, merchPay, uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		merchPay.setResponse_code(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE);
		merchPay.setResponse_display_message(responseMsg);
		return;
	}
	
	public void changePassword(ChangePasswordDTO change_pwd, UautDAO uautDao) throws PortalException {
		JSONArray response= AATMARequestHandler.processRequest(AATMAConstants.CHANGE_PWD, change_pwd, uautDao );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		String responseCode = (String)responseJson.get(AATMAConstants.RESPONSE_CODE);
		change_pwd.setResponseCode(responseCode);
		String responseMsg = (String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MESSAGE);
		change_pwd.setResponseMessage(responseMsg);
		return;
	}
	public void processPayRequest(PayRequestDTO payRequestDTO, UautDAO uautDAO) throws PortalException {
		JSONArray response = AATMARequestHandler.processRequest(AATMAConstants.COLLECT_PAY_REQUEST, payRequestDTO, uautDAO );
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		payRequestDTO.setResp_code((String)responseJson.get(AATMAConstants.RESPONSE_CODE));
		payRequestDTO.setPayment_reference((String)responseJson.get(AATMAConstants.PAYMENT_REFERENCE));
		PropertyUtil propertyUtil = new PropertyUtil();
  		String pgShortCodeURL = propertyUtil.getProperyValue(Constants.PG_SHORT_URL);
		payRequestDTO.setPayment_url(pgShortCodeURL+(String)responseJson.get(AATMAConstants.PAYMENT_SHORT_CODE));
		payRequestDTO.setResp_msg((String)responseJson.get(AATMAConstants.RESPONSE_MSG));
		if(((String) responseJson.get(AATMAConstants.RESPONSE_CODE)).contains("9000")){
			payRequestDTO.setStatus('S');
		}
		else{
			payRequestDTO.setStatus('F');
		}	
	}
	public ProcessReversalRequestDTO processReversalRequest(ProcessReversalRequestDTO request, UautDAO uautDAO) throws PortalException {
		JSONArray response = AATMARequestHandler.processRequest(AATMAConstants.PROCESS_REVERSAL_REQUEST, request, uautDAO);
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		request.setResp_code((String)responseJson.get(AATMAConstants.RESPONSE_CODE));
		request.setResp_msg((String)responseJson.get(AATMAConstants.STATUS_MSG));
		return request;
	}
	public CalcTdrDTO processCalcTDR(CalcTdrDTO request, UautDAO uautDAO) throws PortalException {
		JSONArray response = AATMARequestHandler.processRequest(AATMAConstants.CAL_TDR_SRC_REQUEST, request, uautDAO);
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		request.setResponse_code((String)responseJson.get(AATMAConstants.RESPONSE_CODE));
		request.setResponse_message((String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE));
		return request;
	}
	public UpdateTDRandTaxDTO updateTDR(UpdateTDRandTaxDTO  updReq, UautDAO uautDAO) throws PortalException {
		JSONArray response = AATMARequestHandler.processRequest(AATMAConstants.UPDATE_TDR, updReq, uautDAO);
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		updReq.setRespCode((String)responseJson.get(AATMAConstants.RESPONSE_CODE));
		updReq.setRespMsg((String)responseJson.get(AATMAConstants.RESPONSE_MESSAGE));
		updReq.setFailedList((String)responseJson.get(AATMAConstants.ERR_PAYMENT_LIST));
		ArrayList<TBUTDRList> tranList= new ArrayList<TBUTDRList>();
		JSONArray tranListJSON = (JSONArray)responseJson.get(AATMAConstants.TRAN_LIST);
		if (tranListJSON != null){
			@SuppressWarnings("unchecked")
			Iterator <JSONObject> tranItr=tranListJSON.iterator();
			while (tranItr.hasNext()){
				JSONObject tranJson = tranItr.next();
				TBUTDRList tranDtl= new TBUTDRList();
				tranDtl.setPayment_reference((String)tranJson.get(AATMAConstants.PAYMENT_REFERENCE));
				tranDtl.setTax_calc_source((String)tranJson.get(AATMAConstants.TAX_CALC_SRC));
				tranDtl.setTax_applicable(((String)tranJson.get(AATMAConstants.TAX_APPLICABLE)).charAt(0));
				tranDtl.setTdr(Double.parseDouble((String)tranJson.get(AATMAConstants.TDR)));
				tranDtl.setTax_amt(Double.parseDouble((String)tranJson.get(AATMAConstants.TAX_AMT)));
				tranDtl.setMerchant_payout_amt(Double.parseDouble((String)tranJson.get(AATMAConstants.MERCHANT_PAYOUT_AMT)));
				tranList.add(tranDtl);
			}
			updReq.setUpdList(tranList);
		}
		return updReq;
	}
	public ChargesAATMADTO fetchCharges(ChargesAATMADTO chargesAATMADTO, UautDAO uautDAO) throws PortalException {
		JSONArray response = AATMARequestHandler.processRequest(AATMAConstants.FETCH_CHARGE, chargesAATMADTO, uautDAO);
		try{
		JSONObject responseJson = (JSONObject)response.get(AATMAConstants.MSG_INDEX);
		chargesAATMADTO.setResponce_code((String)responseJson.get(AATMAConstants.RESPONSE_CODE));
		chargesAATMADTO.setResponse_display_message((String)responseJson.get(AATMAConstants.RESPONSE_DISPLAY_MSG));
			if(chargesAATMADTO.getResponce_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				JSONArray charges_list = (JSONArray)responseJson.get(AATMAConstants.CHARGES_LIST);
				if(charges_list != null) {
					@SuppressWarnings("unchecked")
					Iterator <JSONObject> storelistItr = charges_list.iterator();
					chargesAATMADTO.setCharges_list(new ArrayList<Charge>());
					while (storelistItr.hasNext()){
						JSONObject listJson = storelistItr.next();
						Charge charge = new Charge();
						charge.setBefore_tax(new BigDecimal((String)listJson.get(AATMAConstants.BEFORE_TAX)));
						charge.setCalc_amt(new BigDecimal((String)listJson.get(AATMAConstants.CALC_AMT)));
						charge.setCalc_src((String)listJson.get(AATMAConstants.CALC_SRC));
						charge.setName((String)listJson.get(AATMAConstants.NAME));
						charge.setTax_amt_1(new BigDecimal((String)listJson.get(AATMAConstants.TAX_AMT_1)));
						charge.setTax_amt_2(new BigDecimal((String)listJson.get(AATMAConstants.TAX_AMT_2)));
						charge.setTax_amt_3(new BigDecimal((String)listJson.get(AATMAConstants.TAX_AMT_3)));
						charge.setTax_amt_4(new BigDecimal((String)listJson.get(AATMAConstants.TAX_AMT_4)));
						charge.setTax_amt_5(new BigDecimal((String)listJson.get(AATMAConstants.TAX_AMT_5)));
						charge.setVer((Long)listJson.get(AATMAConstants.VER));
						chargesAATMADTO.getCharges_list().add(charge);
					}
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		return chargesAATMADTO;
	}
}

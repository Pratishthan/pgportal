package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.type.StandardBasicTypes;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.CommonDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.portal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.PRTE;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.inquiry.MerchatTranVolumeData;
import com.fonepaisa.portal.dto.process.AccountVerifyBatchProcessDTO;
import com.fonepaisa.portal.dto.process.AccountVerifyProcessRecordDTO;
import com.fonepaisa.portal.dto.process.AcctConfirmProcessDTO;
import com.fonepaisa.portal.dto.process.AdviceCreditWalletDTO;
import com.fonepaisa.portal.dto.process.AdviceDebitWalletDTO;
import com.fonepaisa.portal.dto.process.BulkCollectPayDTO;
import com.fonepaisa.portal.dto.process.CashoutBatchProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutCreateProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutGroupedRecordDTO;
import com.fonepaisa.portal.dto.process.CashoutProcessRecordDTO;
import com.fonepaisa.portal.dto.process.CollectPayData;
import com.fonepaisa.portal.dto.process.EAccountCashoutProcessDTO;
import com.fonepaisa.portal.dto.process.PRTJoinBPI;
import com.fonepaisa.portal.dto.process.PrtKeyData;
import com.fonepaisa.portal.dto.process.ReplayPosPaymentDTO;
import com.fonepaisa.portal.dto.process.ReplayPosPaymentRecordDTO;
import com.fonepaisa.portal.dto.process.SubsidyCreditRecordDTO;
import com.fonepaisa.portal.dto.process.SubsidyCreditsBatchProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.batch.AccountVerifyBatchProcessImpl;
import com.fonepaisa.portal.vo.ComputationVO;

public class PaymentRequestUtil {
	static Logger log = Logger.getLogger(PaymentRequestUtil.class.getName());

	public static void fetchAndMarkCashoutPaymentRequestSuccessful(PortalSession portalSession,
			CashoutProcessRecordDTO rec,CommonRequestDTO request,String payer_pg_reference
			,String req_id,String merchant_id) throws PortalException{
		PRT crit = new PRT();
		log.info("Request Id:"+req_id + "Srl Num");
		crit.setBatch_id(req_id);
		crit.setSerial_num(rec.getSrl_num());
		crit.setInstn_id(merchant_id);
		crit.setEvent_id(AATMAConstants.CASH_OUT);
		PRT prt=(PRT)portalSession.getCoreSession().get(PRT.class,crit);
		if(prt != null){
			markCashoutPaymentRequestSuccessful(portalSession, prt, rec.getUtr_num(),
					rec.getPayment_reference(), payer_pg_reference, request);	
		}
	}
	public static void markCashoutPaymentRequestSuccessful(PortalSession portalSession,
			PRT prt,String utr_num,String pay_ref,String payer_pg_reference,
			CommonRequestDTO request) throws PortalException {
		prt.setUtr_number(utr_num);
		prt.setPayment_reference(pay_ref);
		prt.setPayer_pg_reference(payer_pg_reference);
		prt.setStatus(Constants.SUCCESS.charAt(0));
		prt.setPayee_pg_id(AATMAConstants.BANK_PG);
		prt.setPayee_pg_reference(utr_num);
		prt.setLast_edited_by(CommonUtil.getCurrentUser(request));
		prt.setLast_edited_at(new Date());
		prt.setMod_count(prt.getMod_count()+1);
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.MODIFY);
	}
	
	public static boolean markRequestRetried(PortalSession portalSession,
			String orig_urn,String new_batch_id,CommonRequestDTO request,String orig_batch_id) throws PortalException {
		Query query = portalSession.getCoreSession().createSQLQuery(" update PRT set retried_flag = :retried_flag , "
				+ " retried_batch_id = :retried_batch_id , retried_srl_num = srl_num , "
				+ " last_edited_by = :last_edited_by, last_edited_at = sysdate, mod_count = mod_count+1"
				+ " where utr_number = :orig_urn and batch_id = :batch_id")
				.setParameter("retried_flag", Constants.Y)
				.setParameter("retried_batch_id", new_batch_id)
				.setParameter("last_edited_by", CommonUtil.getCurrentUser(request))
				.setParameter("orig_urn", orig_urn)
				.setParameter("batch_id", orig_batch_id);
		int result  = query.executeUpdate();
		if(result<=0) {
			log.debug("udpated 0 for "+query.toString());
			return false;
		}else {
			log.debug("udpated "+result);
			return true;
		}
	}
	
	public static void fetchAndMarkCashoutPaymentRequestFailed(PortalSession portalSession,
			CommonRequestDTO request, CashoutProcessRecordDTO rec,String req_id,String merchant_id) throws PortalException {
		log.info("CASHOUT: Mark Payment Request Failed");
		PRT crit = new PRT();
		crit.setBatch_id(req_id);
		crit.setSerial_num(rec.getSrl_num());
		crit.setInstn_id(merchant_id);
		crit.setEvent_id(AATMAConstants.CASH_OUT);
		PRT prt=(PRT)portalSession.getCoreSession().get(PRT.class,crit);
		if(prt != null){
			markCashoutPaymentRequestFailed(portalSession, prt,
					rec.getResp_code(), rec.getResp_msg(), request);
		}
		log.info("CASHOUT: Mark Payment Request Failed completed");
		return;
	}
	public static void markCashoutPaymentRequestFailed(PortalSession portalSession,
			PRT prt,String resp_code,String resp_msg,CommonRequestDTO request) throws PortalException {
		log.info("CASHOUT: Mark Payment Request Failed");
			java.sql.Date date= new java.sql.Date(Calendar.getInstance().getTimeInMillis());
			prt.setStatus(Constants.FAILED_TO_PROCESS);
			prt.setResponse_code(resp_code);
			prt.setResponse_msg(resp_msg);
			prt.setLast_edited_by(CommonUtil.getCurrentUser(request));
			prt.setLast_edited_at(date);
			prt.setMod_count(prt.getMod_count()+1);
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.MODIFY);
		log.info("CASHOUT: Mark Payment Request Failed completed");
		return;
	}
	public static void createCashoutPaymentRequest(PortalSession portalSession,
			CashoutCreateProcessDTO request,
			CashoutProcessRecordDTO rec, 
			String acctsPayableMerchId,
			ComputationVO fees,
			Character notifyFlg) throws PortalException{
		String deviceId=request.getDevice_id();
		if(CommonUtil.isSet(request.getDevice_id())){
			deviceId =  AATMAConstants.PORTAL_DEVICE_TYPE;
		}
		PRT prt= new PRT();
		prt.setBatch_id(request.getBatch_id());
		prt.setTxn_type(AATMAConstants.DIRECT_FUND);
		prt.setEvent_id(AATMAConstants.CASH_OUT);
		prt.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setSerial_num(rec.getSrl_num());
		prt.setInvoice_date(new java.sql.Date(System.currentTimeMillis()));
		prt.setInvoice_amt(rec.getAmount());
		prt.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		prt.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		prt.setOrig_device_id(deviceId);
		prt.setInstn_id(request.getMerchant_id());
		prt.setUser_id(request.getUser_id());
		prt.setFmt_user_id(request.getFmt_user_id());
		prt.setOriginator_entity(acctsPayableMerchId);
		prt.setTransfer_amount(rec.getAmount());

		prt.setPayee_address_type(AATMAConstants.BANK_ACCOUNT);
		prt.setPayee_address(rec.getIfsc_code()+Constants.HASH_DELIMITER+rec.getAcct_number());
		prt.setPayee_addnl_info(rec.getTransfer_type()+Constants.HASH_DELIMITER+rec.getAcct_name());
		prt.setPayee_mobile_no(rec.getMobile_no());
		prt.setPayee_email(rec.getEmail());
		prt.setPayee_amt(rec.getAmount());

		prt.setPayer_instn_id(acctsPayableMerchId);
		prt.setPayer_address_type(AATMAConstants.MERCHANT_WALLET);
		prt.setPayer_address(request.getMerchant_id());
		prt.setPayer_tran_amt(rec.getAmount());
		prt.setPayer_fee(rec.getFee_amount());
		prt.setPayer_amt(rec.getTotal_amount());;
		prt.setPayer_crncy(Constants.INDIAN_RUPEE);

		prt.setReference(rec.getRequest_id());
		prt.setFee(rec.getFee_amount());
		prt.setTax_amt(fees.getTaxAmt());
		prt.setTotal(rec.getTotal_amount());
		prt.setDiscount(BigDecimal.ZERO);
		prt.setCrncy(Constants.INDIAN_RUPEE);
		prt.setNote(rec.getRemarks());
		
		prt.setNotify_flg(notifyFlg);

		Date date= new Date();
		prt.setStatus(rec.getStatus());
		prt.setCreated_by(request.getUser_id());
		prt.setCreated_at(date);
		prt.setLast_edited_by(request.getUser_id());
		prt.setLast_edited_at(date);

		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
		return;
	}
	
	public static PRT createWalletCashoutPaymentRequest(PortalSession portalSession,
			EAccountCashoutProcessDTO request,
			ComputationVO fees,
			Character notifyFlg) throws PortalException{
		String deviceId=request.getDevice_id();
		if(CommonUtil.isSet(request.getDevice_id())){
			deviceId =  AATMAConstants.PORTAL_DEVICE_TYPE;
		}
		PRT prt= new PRT();
		prt.setBatch_id(request.getOrig_tran_ref());
		prt.setTxn_type(AATMAConstants.DIRECT_FUND);
		prt.setEvent_id(AATMAConstants.CASH_OUT);
		prt.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setSerial_num(CommonUtil.getPaymentRequestSrlNum(0));
		prt.setInvoice_date(new java.sql.Date(System.currentTimeMillis()));
		prt.setInvoice_amt(request.getAmount());
		prt.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		prt.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		prt.setOrig_device_id(deviceId);
		prt.setInstn_id(request.getMerchant_id());
		prt.setUser_id(request.getUser_id());
		prt.setFmt_user_id(request.getFmt_user_id());
		prt.setOriginator_entity(request.getMerchant_id());
		prt.setTransfer_amount(request.getNet_settlement_amt());

		prt.setPayee_address_type(AATMAConstants.BANK_ACCOUNT);
		prt.setPayee_address(request.getIfsc_code()+Constants.HASH_DELIMITER+request.getAccount_number());
		prt.setPayee_addnl_info(request.getTransfer_type()+Constants.HASH_DELIMITER+request.getAccount_name());
		//prt.setPayee_mobile_no(rec.getMobile_no());
		//prt.setPayee_email(rec.getEmail());
		prt.setPayee_amt(request.getNet_settlement_amt());

		prt.setPayer_instn_id(request.getMerchant_id());
		prt.setPayer_address_type(AATMAConstants.MERCHANT_WALLET);
		prt.setPayer_address(request.getE_account_id());
		prt.setPayer_tran_amt(request.getNet_settlement_amt());
		prt.setPayer_fee(request.getChrg_amt().add(request.getChrg_tax_amt()));
		prt.setPayer_amt(request.getAmount());
		prt.setPayer_crncy(Constants.INDIAN_RUPEE);

		prt.setReference(request.getOrig_tran_ref());
		prt.setNote(request.getRemarks());
		prt.setFee(request.getChrg_amt().add(request.getChrg_tax_amt()));
		prt.setTax_amt(fees.getTaxAmt());
		prt.setTotal(request.getAmount());
		prt.setDiscount(BigDecimal.ZERO);
		prt.setCrncy(Constants.INDIAN_RUPEE);
		
		prt.setNotify_flg(notifyFlg);

		Date date= new Date();
		prt.setStatus(Constants.INITIATED);
		prt.setCreated_by(request.getUser_id());
		prt.setCreated_at(date);
		prt.setLast_edited_by(request.getUser_id());
		prt.setLast_edited_at(date);

		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
		return prt;
	}

	public static void createGroupCashoutPaymentRequest(PortalSession portalSession,
		    CommonRequestDTO request,
		    CashoutGroupedRecordDTO groupList, 
		    CashoutProcessRecordDTO rec,
		    String acctsPayableMerchId,
		    ComputationVO fees,
		    Character notifyFlg,
		    String batch_id,
		    String merchant_id) throws PortalException{
		  String deviceId=request.getDevice_id();
		  if(CommonUtil.isSet(request.getDevice_id())){
		    deviceId =  AATMAConstants.PORTAL_DEVICE_TYPE;
		  }
		  PRT prt= new PRT();
		  prt.setBatch_id(batch_id);
		  prt.setTxn_type(AATMAConstants.DIRECT_FUND);
		  prt.setEvent_id(AATMAConstants.CASH_OUT);
		  prt.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		  prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
		  prt.setSerial_num(rec.getSrl_num());
		  prt.setInvoice_date(new java.sql.Date(System.currentTimeMillis()));
		  prt.setInvoice_amt(rec.getAmount());
		  prt.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		  prt.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		  prt.setOrig_device_id(deviceId);
		  prt.setInstn_id(merchant_id);
		  prt.setUser_id(request.getUser_id());
		  prt.setFmt_user_id(request.getFmt_user_id());
		  prt.setOriginator_entity(acctsPayableMerchId);
		  prt.setTransfer_amount(rec.getAmount());

		  prt.setPayee_address_type(AATMAConstants.BANK_ACCOUNT);
		  prt.setPayee_address(groupList.getIfsc_code()+Constants.HASH_DELIMITER+groupList.getAcct_number());
		  prt.setPayee_addnl_info(groupList.getTransfer_type()+Constants.HASH_DELIMITER+groupList.getAcct_name());
		  prt.setPayee_mobile_no(groupList.getMobile_no());
		  prt.setPayee_email(groupList.getEmail());
		  prt.setPayee_amt(rec.getAmount());

		  prt.setPayer_instn_id(acctsPayableMerchId);
		  prt.setPayer_address_type(AATMAConstants.MERCHANT_WALLET);
		  prt.setPayer_address(merchant_id);
		  prt.setPayer_tran_amt(rec.getAmount());
		  prt.setPayer_fee(rec.getFee_amount());
		  prt.setPayer_amt(rec.getTotal_amount());;
		  prt.setPayer_crncy(Constants.INDIAN_RUPEE);

		  prt.setReference(rec.getRequest_id());
		  prt.setNote(rec.getRequest_id());
		  prt.setFee(rec.getFee_amount());
		  prt.setTax_amt(fees.getTaxAmt());
		  prt.setTotal(rec.getTotal_amount());
		  prt.setDiscount(BigDecimal.ZERO);
		  prt.setCrncy(Constants.INDIAN_RUPEE);
		  prt.setNote(rec.getRemarks());
		  prt.setNotify_flg(notifyFlg);

		  Date date= new Date();
		  prt.setStatus(rec.getStatus());
		  prt.setCreated_by(CommonUtil.getCurrentUser(request));
		  prt.setCreated_at(date);
		  prt.setLast_edited_by(CommonUtil.getCurrentUser(request));
		  prt.setLast_edited_at(date);

		  DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
		  if(CommonUtil.isSet(rec.getAddnl_info())){
			  PRTE prte = new PRTE();
			  prte.setBatch_id(prt.getBatch_id());
			  prte.setSerial_num(prt.getSerial_num());
			  prte.setEvent_id(prt.getEvent_id());
			  prte.setInstn_id(prt.getInstn_id());
			  prte.setAddnl_info(rec.getAddnl_info());
			  prte.setCreated_by(CommonUtil.getCurrentUser(request));
			  prte.setCreated_at(date);
			  prte.setLast_edited_by(CommonUtil.getCurrentUser(request));
			  prte.setLast_edited_at(date);
			  DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prte,Constants.INSERT);
		  }
		  return;
		}
	public static boolean doesRequestExist(PortalSession portalSession,
			String merchantId,String requestId,String eventId) {
		Query query = portalSession.getCoreSession().createQuery(
				"from PRT where reference = :requestId and instn_id =:merchantId and event_id =:eventId and state != 'F' ");
		query.setParameter("requestId", requestId);
		query.setParameter("merchantId", merchantId);
		query.setParameter("eventId", eventId);

		@SuppressWarnings("unchecked")
		List<PRT> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return false;
		}
		if (resultList.size() > 0) {
			return true;
		}
		return false;
	}
	public static boolean doesBatchExist(PortalSession portalSession,
			String merchantId, String batchId) {
		Query query = portalSession.getCoreSession().createQuery(
				"from PRT where batch_id = :batchId ");
		query.setParameter("batchId", batchId);
		@SuppressWarnings("unchecked")
		
		List<PRT> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return false;
		}
		if (resultList.size() > 0) {
			return true;
		}
		return false;
	}
	public static boolean doesBatchExistOnEventId(PortalSession portalSession,
			String merchantId, String batchId,String eventId) {
		Query query = portalSession.getCoreSession().createQuery(
				"from PRT where batch_id = :batchId and instn_id = :instnId and event_id = :eventId");
		query.setParameter("batchId", batchId);
		query.setParameter("instnId", merchantId);
		query.setParameter("eventId", eventId);
		@SuppressWarnings("unchecked")
		
		List<PRT> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return false;
		}
		if (resultList.size() > 0) {
			return true;
		}
		return false;
	}
	public static boolean doesBatchPaymentRequestExist(PortalSession portalSession,String event_id,
			String merchant_id, String batch_id,String request_id) throws PortalException {
		PRT prt = getBatchPaymentRequest(portalSession,event_id,merchant_id,batch_id,request_id);
		if(prt == null) {
			return false;
		}
		return true;
	}
	public static PRT getBatchPaymentRequest(PortalSession portalSession,String event_id,
			String merchant_id, String batch_id,String request_id) throws PortalException {
		String query_str = "from PRT where 1 = 1";
		if(CommonUtil.isSet(event_id)) {
			query_str += " and event_id =:event_id ";
		}
		if(CommonUtil.isSet(merchant_id)) {
			query_str += " and payee_instn_id =:merchant_id ";
		}
		if(CommonUtil.isSet(batch_id)) {
			query_str += " and batch_id =:batch_id ";
		}
		if(CommonUtil.isSet(request_id)) {
			query_str += " and reference =:reference ";
		}
		Query query = portalSession.getCoreSession().createQuery(query_str);
		if(CommonUtil.isSet(event_id)) {
			query.setParameter("event_id", event_id);
		}
		if(CommonUtil.isSet(merchant_id)) {
			query.setParameter("merchant_id", merchant_id);
		}
		if(CommonUtil.isSet(batch_id)) {
			query.setParameter("batch_id", batch_id);
		}
		if(CommonUtil.isSet(request_id)) {
			query.setParameter("reference", request_id);
		}
		@SuppressWarnings("unchecked")
		List<PRT> resultList = query.list();
		log.debug(resultList);
		if (resultList == null || resultList.isEmpty()) {
			return null;
		}
		if (resultList.size() == 1 ) {
			return resultList.get(0);
		}
		throw new PortalException(PortalException.SYSTEM_ERROR);
	}
	
	public static PRT getBatchPaymentRequestForInstn(PortalSession portalSession,String event_id,
			String merchant_id, String batch_id) throws PortalException {
		String query_str = "from PRT where 1 = 1";
		if(CommonUtil.isSet(event_id)) {
			query_str += " and event_id =:event_id ";
		}
		if(CommonUtil.isSet(merchant_id)) {
			query_str += " and instn_id =:merchant_id ";
		}
		if(CommonUtil.isSet(batch_id)) {
			query_str += " and batch_id =:batch_id ";
		}
		Query query = portalSession.getCoreSession().createQuery(query_str);
		if(CommonUtil.isSet(event_id)) {
			query.setParameter("event_id", event_id);
		}
		if(CommonUtil.isSet(merchant_id)) {
			query.setParameter("merchant_id", merchant_id);
		}
		if(CommonUtil.isSet(batch_id)) {
			query.setParameter("batch_id", batch_id);
		}
		@SuppressWarnings("unchecked")
		List<PRT> resultList = query.list();
		log.debug(resultList);
		if (resultList == null || resultList.isEmpty()) {
			return null;
		}
		if (resultList.size() == 1 ) {
			return resultList.get(0);
		}
		throw new PortalException(PortalException.SYSTEM_ERROR);
	}
	public static void createReplayPosPaymentRequest(PortalSession portalSession,
			ReplayPosPaymentDTO request,
			ReplayPosPaymentRecordDTO rec 
			) throws PortalException{
	
		PRT prt= new PRT();
		prt.setBatch_id(request.getRequest_id());
		prt.setSerial_num(rec.getSrl_num());		
		prt.setTxn_type(AATMAConstants.REPLAY_PAYMENT);
		prt.setEvent_id(AATMAConstants.POS_PAYMENT);
		prt.setInstn_id(request.getPg_id());
		prt.setStore_id(rec.getStore_id());
		prt.setOrig_device_type("");
		prt.setOrig_device_id(rec.getPos_id());	
		prt.setUser_id("");
		prt.setFmt_user_id("");
		prt.setMobile_no("");
		prt.setOriginator_entity(rec.getMerchant_id());
		prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setNote("");
		prt.setTransfer_amount(CommonUtil.initAmount());
		prt.setDiscount(CommonUtil.initAmount());
		prt.setFee(CommonUtil.initAmount());
		prt.setTotal(rec.getAmt());
		prt.setCrncy(Constants.INDIAN_RUPEE);
		prt.setPayee_instn_id(rec.getMerchant_id());
		prt.setPayee_virtual_address("");
		prt.setPayee_mobile_no("");
		prt.setPayee_email("");
		prt.setPayee_address_type(AATMAConstants.MERCHANT_ADDRESS);
		prt.setPayee_address(rec.getMerchant_id());
		prt.setPayee_bank_id("");
		prt.setPayee_customer_id("");
		prt.setPayee_fmt_customer_id("");
		prt.setPayee_nick_name("");
		prt.setPayee_bank_acct("");
		prt.setPayee_pg_id("");
		prt.setPayee_pg_reference("");
		prt.setPayee_amt(rec.getAmt());
		prt.setPayee_crncy(Constants.INDIAN_RUPEE);
		prt.setPayee_notify("");
		prt.setPayee_addnl_info(rec.getPayee_addnl_info());
		prt.setPayer_instn_id(rec.getMerchant_id());
		prt.setPayer_virtual_address("");
		prt.setPayee_mobile_no("");
		prt.setPayee_email("");
		prt.setPayer_address_type(rec.getCard_type());
		prt.setPayer_address(CommonUtil.getAccountToken());
		prt.setPayer_bank_id("");
		prt.setPayer_customer_id("");
		prt.setPayer_fmt_customer_id("");
		prt.setPayer_nick_name("");
		prt.setPayer_bank_acct("");
		prt.setPayer_pg_txn_id("");
		prt.setPayer_pg_id(request.getPg_id());
		prt.setPayer_pg_reference(rec.getReference());
		prt.setPayer_addnl_info(rec.getCard_no()+Constants.HASHDELIMITER+rec.getCard_info()+Constants.HASHDELIMITER+rec.getPayer_addnl_info());
		prt.setPayer_tran_amt(rec.getAmt());
		prt.setPayer_fee(CommonUtil.initAmount());
		prt.setPayer_amt(rec.getAmt());
		prt.setPayer_crncy(Constants.INDIAN_RUPEE);
		prt.setPayer_dependent_id("");
		prt.setStatus(AATMAConstants.INITIATED);
		prt.setReference(rec.getReference());
		prt.setPayment_reference("");
		prt.setPayment_short_code("");
		prt.setInvoice_type('I');
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date dateWithTime = null;
		Date date= new Date();
		try {
			dateWithTime = sdf.parse(rec.getTran_date());
			
			prt.setPayment_date(dateWithTime);
		} catch (ParseException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
			prt.setPayment_date(date);
		}
		SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
		String dateWithoutTimeStr = rec.getTran_date().substring(0, 10); 
		Date dateWithoutTime = null;
		try {
			dateWithoutTime = sdf1.parse(dateWithoutTimeStr);
			prt.setInvoice_date(dateWithoutTime);
		} catch (ParseException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));
			prt.setInvoice_date(date);
		}
		
		prt.setInvoice_amt(rec.getAmt());
		prt.setAddnl_info(rec.getPayment_addnl_info());
		prt.setCreated_by(request.getUser_id());
		prt.setCreated_at(date);
		prt.setLast_edited_by(request.getUser_id());
		prt.setLast_edited_at(date);
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
		return;
	}
	public static void createCollectPaymentRequest(PortalSession portalSession,
			BulkCollectPayDTO request,
			 CollectPayData rec 
			) throws PortalException{
	
		PRT prt= new PRT();
		prt.setBatch_id(request.getRequest_id());
		prt.setSerial_num(rec.getSrl_num());		
		prt.setTxn_type(AATMAConstants.KOLLECT_PAYMENT);
		prt.setEvent_id(AATMAConstants.COLLECT_PAYMENT);
		prt.setInstn_id(request.getInstn_id());
		prt.setStore_id("");
		prt.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setOrig_device_id("");	
		prt.setUser_id(request.getUser_id());
		prt.setFmt_user_id("");
		prt.setMobile_no(rec.getAgent_mobile());
		prt.setOriginator_entity(request.getInstn_id());
		prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
	    prt.setNote(rec.getRemarks());
		prt.setTransfer_amount(CommonUtil.initAmount());
		prt.setDiscount(CommonUtil.initAmount());
		prt.setFee(CommonUtil.initAmount());
		prt.setTotal(BigDecimal.valueOf(rec.getAmount()));
		prt.setCrncy(Constants.INDIAN_RUPEE);
		prt.setPayee_instn_id(request.getMerchant_id());
		prt.setPayee_virtual_address("");
		prt.setPayee_mobile_no("");
		prt.setPayee_email("");
		prt.setPayee_address_type(AATMAConstants.MERCHANT_ADDRESS);
		prt.setPayee_address(request.getMerchant_id());
		prt.setPayee_bank_id("");
		prt.setPayee_customer_id("");
		prt.setPayee_fmt_customer_id("");
		prt.setPayee_nick_name("");
		prt.setPayee_bank_acct("");
		prt.setPayee_pg_id("");
		prt.setPayee_pg_reference("");
		prt.setPayee_amt(BigDecimal.valueOf(rec.getAmount()));
		prt.setPayee_crncy(Constants.INDIAN_RUPEE);
		prt.setPayee_notify("");
		prt.setPayee_addnl_info("");
		prt.setPayer_instn_id("FP");
		prt.setPayer_virtual_address("");
		prt.setPayer_mobile_no(rec.getPayer_mobile());
		prt.setPayer_email(rec.getEmail_id());
		prt.setPayer_address_type("");
		prt.setPayer_address("");
		prt.setPayer_bank_id("");
		if(rec.getConsumer_reference() != null) {
			prt.setPayer_customer_id(rec.getConsumer_reference().toUpperCase());
		}
		prt.setPayer_fmt_customer_id("");
		prt.setPayer_nick_name(rec.getPayer_name());
		prt.setPayer_bank_acct("");
		prt.setPayer_pg_txn_id("");
		prt.setPayer_pg_id("");
		prt.setPayer_pg_reference("");
		prt.setPayer_addnl_info("");
		prt.setPayer_tran_amt(BigDecimal.valueOf(rec.getAmount()));
		prt.setPayer_fee(CommonUtil.initAmount());
		prt.setPayer_amt(BigDecimal.valueOf(rec.getAmount()));
		prt.setPayer_crncy(Constants.INDIAN_RUPEE);
		prt.setPayer_dependent_id("");
		prt.setStatus(AATMAConstants.INITIATED);
		prt.setReference(rec.getInvoice_id());
		prt.setPayment_reference("");
		prt.setPayment_short_code("");
		prt.setInvoice_type('I');
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date date= new Date();
		prt.setInvoice_date(date);
		prt.setInvoice_amt(BigDecimal.valueOf(rec.getAmount()));
		JSONObject addnlInfo = new JSONObject();
		if(rec.getAddnl_dtl1()!=null && !rec.getAddnl_dtl1().trim().isEmpty()){
			addnlInfo.put(Constants.ADDNL_DTL_STR+"1", rec.getAddnl_dtl1());	
		}
		if(rec.getAddnl_dtl2()!=null && !rec.getAddnl_dtl2().trim().isEmpty()){
			addnlInfo.put(Constants.ADDNL_DTL_STR+"2", rec.getAddnl_dtl2());	
		}
		if(rec.getAddnl_dtl3()!=null && !rec.getAddnl_dtl3().trim().isEmpty()){
			addnlInfo.put(Constants.ADDNL_DTL_STR+"3", rec.getAddnl_dtl3());	
		}
		if(CommonUtil.isSet(addnlInfo.toJSONString())) {
			prt.setAddnl_info(addnlInfo.toJSONString());
		}
		if(CommonUtil.isSet(rec.getExpiry_date())){
	        prt.setInvoice_upto_date( CommonUtil.setDateEnd(
	        		CommonUtil.validateDateFormat(rec.getExpiry_date(), Constants.DATE_TIME_FORMAT,
	        				PortalException.EXPIRY_DATE_INVALID)));
		}

		prt.setCreated_by(request.getUser_id());
		prt.setCreated_at(date);
		prt.setLast_edited_by(request.getUser_id());
		prt.setLast_edited_at(date);
		if(request.getNotify_flg().equals(Constants.NO)) {
			prt.setPayer_notify(Constants.DONT_NOTIFY_PAYER);
			prt.setNotify(Constants.DONT_NOTIFY_PAYER);	
		}
		
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
		return;
	}
	public static void createAcctNameGetPaymentRequest(
			PortalSession portalSession, AcctConfirmProcessDTO request,
			String acctsVerifyMerchId,
			ComputationVO fees, Character notifyFlg, BigDecimal invoice_amt, String transferType, String srlNum, String txnEvent, String token,String acct_name) throws PortalException {
		
		String batch_id = (String) portalSession.getObject(AccountVerifyBatchProcessImpl.BATCH_ID);
		log.debug("BATCH ID : "+batch_id);
		log.debug("Requset Info : "+request);
		String deviceId = request.getDevice_id();
		if(CommonUtil.isSet(request.getDevice_id())){
			deviceId =  AATMAConstants.PORTAL_DEVICE_TYPE;
		}
		PRT prt= new PRT();
		if(CommonUtil.isSet(batch_id)) {
			prt.setBatch_id(batch_id);
		}else {
			prt.setBatch_id(request.getRequest_id());
		}
		prt.setTxn_type(AATMAConstants.DIRECT_FUND);
		prt.setEvent_id(txnEvent);
		prt.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setSerial_num(srlNum);
		prt.setInvoice_date(new java.sql.Date(System.currentTimeMillis()));
		prt.setInvoice_amt(invoice_amt);
		prt.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		prt.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		prt.setOrig_device_id(deviceId);
		prt.setInstn_id(request.getMerchant_id());
		prt.setUser_id(request.getUser_id());
		prt.setFmt_user_id(request.getFmt_user_id());
		prt.setOriginator_entity(acctsVerifyMerchId);
		prt.setTransfer_amount(invoice_amt);

		prt.setPayee_address_type(AATMAConstants.BANK_ACCOUNT);
		prt.setPayee_address(request.getIfsc_code()+Constants.HASH_DELIMITER+request.getAcct_number());
		prt.setPayee_addnl_info(transferType+Constants.HASH_DELIMITER+acct_name);
		prt.setPayee_amt(invoice_amt);
		prt.setPayee_instn_id(request.getMerchant_id());

		prt.setPayer_instn_id(acctsVerifyMerchId);
		prt.setPayer_address_type(AATMAConstants.MERCHANT_WALLET);
		prt.setPayer_address(request.getMerchant_id());
		prt.setPayer_tran_amt(invoice_amt);
		prt.setPayer_fee(request.getFee());
		prt.setPayer_amt(BigDecimal.ZERO);
		prt.setPayer_crncy(Constants.INDIAN_RUPEE);

		prt.setReference(request.getRequest_id());
		prt.setPayment_reference(CommonUtil.getPaymentReference());
		prt.setNote(request.getRequest_id());
		prt.setFee(request.getFee());
		prt.setTax_amt(fees.getTaxAmt());
		prt.setTotal(request.getFee());
		prt.setDiscount(BigDecimal.ZERO);
		prt.setCrncy(Constants.INDIAN_RUPEE);

		prt.setNotify_flg(notifyFlg);

		Date date= new Date();
		prt.setAddnl_info(token);
		prt.setStatus(Constants.INSERT);
		prt.setCreated_by(request.getUser_id());
		prt.setCreated_at(date);
		prt.setLast_edited_by(request.getUser_id());
		prt.setLast_edited_at(date);
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
	}
	public static PRT getPaymentRequest(PortalSession portalSession, String merchant_id,String request_id,
			String event_id,String serial_number) {
		Query query = portalSession.getCoreSession().createQuery(
				"from PRT where reference = :requestId and instn_id =:merchantId and event_id =:eventId and serial_num =:serial_num ");
		query.setParameter("requestId", request_id);
		query.setParameter("merchantId", merchant_id);
		query.setParameter("eventId", event_id);
		query.setParameter("serial_num", serial_number);
		return (PRT) query.uniqueResult();
	}
	public static PRT getPaymentRequest(PortalSession portalSession, String merchant_id,String request_id,
			String event_id) {
		Query query = portalSession.getCoreSession().createQuery(
				"from PRT where reference = :requestId and instn_id =:merchantId and event_id =:eventId and serial_num =:serial_num ");
		query.setParameter("requestId", request_id);
		query.setParameter("merchantId", merchant_id);
		query.setParameter("eventId", event_id);
		return (PRT) query.uniqueResult();
	}
	public static HashMap<String, PrtKeyData> fetchPRTKeyData(PortalSession portalSession, String merchant_id,String batch_id,
			String event_id) {
		Query query = portalSession.getCoreSession().createSQLQuery(
				"select batch_id as batch_id, srl_num as srl_num,payment_reference as payment_reference,"
				+ " payment_short_code as payment_short_code, response_code as response_code,response_msg as response_msg,"
				+ " state as state  from PRT where instn_id =:merchantId and"
				+ " event_id =:eventId and batch_id =:batch_id ")
				.addScalar("batch_id",StandardBasicTypes.STRING)
				.addScalar("srl_num",StandardBasicTypes.STRING)
				.addScalar("payment_reference",StandardBasicTypes.STRING)
				.addScalar("payment_short_code",StandardBasicTypes.STRING)
				.addScalar("response_code",StandardBasicTypes.STRING)
				.addScalar("response_msg",StandardBasicTypes.STRING)
				.addScalar("state",StandardBasicTypes.CHARACTER)
				.setParameter("merchantId", merchant_id)
				.setParameter("eventId", event_id)
				.setParameter("batch_id", batch_id);
		List<Object[]> resList = query.list();
		if(resList==null ||resList.isEmpty()) {
			return null;
		}
		HashMap<String, PrtKeyData> responseList = new HashMap<String, PrtKeyData>();
		for(Object[] row : resList) {
			PrtKeyData prtKeyObj = new PrtKeyData();
			if(CommonUtil.isSet((String)row[0])) {
				prtKeyObj.setBatch_id((String)row[0]);
			}
			if(CommonUtil.isSet((String)row[1])) {
				prtKeyObj.setSrl_num((String)row[1]);
			}
			if(CommonUtil.isSet((String)row[2])) {
				prtKeyObj.setPayment_reference((String)row[2]);
			}
			if(CommonUtil.isSet((String)row[3])) {
				prtKeyObj.setPayment_short_code((String)row[3]);
			}
			if(CommonUtil.isSet((String)row[4])) {
				prtKeyObj.setResponse_code((String)row[4]);
			}
			if(CommonUtil.isSet((String)row[5])) {
				prtKeyObj.setResponse_msg((String)row[5]);
			}
			if(row[6]!=null) {
				prtKeyObj.setStatus((Character)row[6]);
			}
			if(CommonUtil.isSet(prtKeyObj.getSrl_num())) {
				log.debug("fetched prt data "+prtKeyObj.toString());
				responseList.put(prtKeyObj.getSrl_num(), prtKeyObj);
			}else {
				log.error("serail number is empty"+prtKeyObj.toString());
			}
		}
		return responseList;
	}
	@SuppressWarnings("unchecked")
	public static ArrayList<PRT> getPaymentRequestForBankPayout(PortalSession portalSession, String urn){
		if(CommonUtil.isSet(urn)){
			Query query = portalSession.getCoreSession().createQuery("from PRT where utr_number =:urn");
			query.setParameter("urn", urn);
			return (ArrayList<PRT>) query.list();
		}
		return null;
	}
	public static void createSubsidyCreditPaymentRequest(
			PortalSession portalSession, SubsidyCreditsBatchProcessDTO request,
			SubsidyCreditRecordDTO rec,String event_id) throws PortalException {
		PRT prt= new PRT();
		prt.setBatch_id(request.getRequest_id());
		prt.setSerial_num(rec.getSrl_num());		
		prt.setTxn_type(AATMAConstants.DIRECT_FUND);
		prt.setEvent_id(event_id);
		prt.setSub_event(rec.getPurpose());
		prt.setInstn_id(request.getInstn_id());
		prt.setStore_id("");
		prt.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setOrig_device_id("");	
		prt.setUser_id(request.getUser_id());
		prt.setFmt_user_id(request.getFmt_user_id());
		prt.setMobile_no("");
		prt.setOriginator_entity(request.getMerchant_id());
		prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setNote("");
		prt.setTransfer_amount(rec.getSubsidy_approved());
		prt.setDiscount(CommonUtil.initAmount());
		prt.setFee(CommonUtil.initAmount());
		prt.setTotal(rec.getSubsidy_approved());
		prt.setCrncy(Constants.INDIAN_RUPEE);
		prt.setPayee_instn_id(request.getMerchant_id());
		prt.setPayee_virtual_address("");
		prt.setPayee_mobile_no("");
		prt.setPayee_email("");
		prt.setPayee_address_type(AATMAConstants.WALLET);
		prt.setPayee_address(rec.getRegistration_no());
		prt.setPayee_bank_id("");
		prt.setPayee_customer_id("");
		prt.setPayee_fmt_customer_id("");
		prt.setPayee_nick_name("");
		prt.setPayee_bank_acct("");
		prt.setPayee_pg_id("");
		prt.setPayee_pg_reference("");
		prt.setPayee_amt(rec.getSubsidy_approved());
		prt.setPayee_crncy(Constants.INDIAN_RUPEE);
		prt.setPayee_notify("");
		prt.setPayee_addnl_info("");
		prt.setPayer_instn_id(request.getMerchant_id());
		prt.setPayer_virtual_address("");
		prt.setPayee_mobile_no("");
		prt.setPayee_email("");
		prt.setPayer_address_type(AATMAConstants.WALLET);
		prt.setPayer_address(request.getMerchant_id());
		prt.setPayer_bank_id("");
		prt.setPayer_customer_id("");
		prt.setPayer_fmt_customer_id("");
		prt.setPayer_nick_name("");
		prt.setPayer_bank_acct("");
		prt.setPayer_pg_txn_id("");
		prt.setPayer_pg_id("");
		prt.setPayer_pg_reference("");
		prt.setPayer_addnl_info("");
		prt.setPayer_tran_amt(rec.getSubsidy_approved());
		prt.setPayer_fee(CommonUtil.initAmount());
		prt.setPayer_amt(rec.getSubsidy_approved());
		prt.setPayer_crncy(Constants.INDIAN_RUPEE);
		prt.setPayer_dependent_id("");
		prt.setStatus(AATMAConstants.INITIATED);
		prt.setReference(rec.getRequest_id());
		prt.setPayment_reference("");
		prt.setPayment_short_code("");
		prt.setInvoice_type('I');
		Date date= new Date();
		prt.setPayment_date(date);
		prt.setInvoice_date(date);
		prt.setInvoice_amt(CommonUtil.initAmount());
		prt.setAddnl_info("");
		prt.setCreated_by(CommonUtil.getCurrentUser(request));
		prt.setCreated_at(date);
		prt.setLast_edited_by(CommonUtil.getCurrentUser(request));
		prt.setLast_edited_at(date);
		prt.setMod_count(0);
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
		
	}
	public static PRT createDebitAdviceRequest(PortalSession portalSession,
			AdviceDebitWalletDTO request) throws PortalException {
		PRT prt= new PRT();
		prt.setBatch_id(request.getRequest_id());
		prt.setSerial_num("001");		
		prt.setTxn_type(AATMAConstants.ADVICE_REFUND);
		prt.setEvent_id(AATMAConstants.DEBIT_ADVICE);
		prt.setSub_event("");
		prt.setInstn_id(request.getInstn_id());
		prt.setStore_id("");
		prt.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setOrig_device_id("");	
		prt.setUser_id(request.getUser_id());
		prt.setFmt_user_id(request.getFmt_user_id());
		prt.setMobile_no("");
		prt.setOriginator_entity(request.getMerchant_id());
		prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setNote("");
		prt.setTransfer_amount(request.getAmount());
		prt.setDiscount(CommonUtil.initAmount());
		prt.setFee(CommonUtil.initAmount());
		prt.setTotal(request.getAmount());
		prt.setCrncy(Constants.INDIAN_RUPEE);
		
		prt.setPayer_instn_id(request.getMerchant_id());
		prt.setPayer_virtual_address("");
		prt.setPayer_mobile_no("");
		prt.setPayer_email("");
		prt.setPayer_address_type(AATMAConstants.WALLET);
		prt.setPayer_address(request.getWallet_id());
		prt.setPayer_bank_id("");
		prt.setPayer_customer_id("");
		prt.setPayer_fmt_customer_id("");
		prt.setPayer_nick_name("");
		prt.setPayer_bank_acct("");
		prt.setPayer_pg_id("");
		prt.setPayer_pg_reference("");
		prt.setPayer_amt(request.getAmount());
		prt.setPayer_crncy(Constants.INDIAN_RUPEE);
		prt.setPayer_notify("");
		prt.setPayer_addnl_info("");
		prt.setPayer_tran_amt(request.getAmount());
		prt.setPayer_fee(CommonUtil.initAmount());
		prt.setPayer_dependent_id("");
		
		prt.setPayee_instn_id("");
		prt.setPayee_virtual_address("");
		prt.setPayee_mobile_no("");
		prt.setPayee_email("");
		prt.setPayee_address_type(AATMAConstants.ADVICE);
		prt.setPayee_address("");
		prt.setPayee_bank_id("");
		prt.setPayee_customer_id("");
		prt.setPayee_fmt_customer_id("");
		prt.setPayee_nick_name("");
		prt.setPayee_bank_acct("");
		prt.setPayee_pg_id(request.getPg_id());
		prt.setPayee_pg_reference(request.getRequest_id());
		prt.setPayee_addnl_info("");
		prt.setPayee_amt(request.getAmount());
		prt.setPayee_crncy(Constants.INDIAN_RUPEE);
		prt.setStatus(AATMAConstants.INITIATED);
		prt.setReference(request.getRequest_id());
		prt.setPayment_reference("");
		prt.setPayment_short_code("");
		prt.setInvoice_type('I');
		Date date= new Date();
		prt.setPayment_date(date);
		prt.setInvoice_date(date);
		prt.setInvoice_amt(CommonUtil.initAmount());
		prt.setAddnl_info("");
		prt.setCreated_by(CommonUtil.getCurrentUser(request));
		prt.setCreated_at(date);
		prt.setLast_edited_by(CommonUtil.getCurrentUser(request));
		prt.setLast_edited_at(date);
		prt.setMod_count(0);
		prt.setReference(request.getRequest_id());
		prt.setPayment_reference("");
		prt.setStatus(Constants.SUCCESS.charAt(0));
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
		return prt;
	}
	
	public static PRT createCreditAdviceRequest(PortalSession portalSession,
			AdviceCreditWalletDTO request) throws PortalException {
		PRT prt= new PRT();
		prt.setBatch_id(request.getRequest_id());
		prt.setSerial_num("001");		
		prt.setTxn_type(AATMAConstants.ADVICE_COMMISSION);
		prt.setEvent_id(AATMAConstants.CREDIT_ADVICE);
		prt.setSub_event("");
		prt.setInstn_id(request.getInstn_id());
		prt.setStore_id("");
		prt.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setOrig_device_id("");	
		prt.setUser_id(request.getUser_id());
		prt.setFmt_user_id(request.getFmt_user_id());
		prt.setMobile_no("");
		prt.setOriginator_entity(request.getMerchant_id());
		prt.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
		prt.setNote("");
		prt.setTransfer_amount(request.getAmount());
		prt.setDiscount(CommonUtil.initAmount());
		prt.setFee(CommonUtil.initAmount());
		prt.setTotal(request.getAmount());
		prt.setCrncy(Constants.INDIAN_RUPEE);
		
		prt.setPayee_instn_id(request.getMerchant_id());
		prt.setPayee_virtual_address("");
		prt.setPayee_mobile_no("");
		prt.setPayee_email("");
		prt.setPayee_address_type(AATMAConstants.WALLET);
		prt.setPayee_address(request.getWallet_id());
		prt.setPayee_bank_id("");
		prt.setPayee_customer_id("");
		prt.setPayee_fmt_customer_id("");
		prt.setPayee_nick_name("");
		prt.setPayee_bank_acct("");
		prt.setPayee_pg_id("");
		prt.setPayee_pg_reference("");
		prt.setPayee_amt(request.getAmount());
		prt.setPayee_crncy(Constants.INDIAN_RUPEE);
		prt.setPayee_notify("");
		prt.setPayee_addnl_info("");
		
		prt.setPayer_instn_id("");
		prt.setPayer_virtual_address("");
		prt.setPayer_mobile_no("");
		prt.setPayer_email("");
		prt.setPayer_address_type(AATMAConstants.ADVICE);
		prt.setPayer_address("");
		prt.setPayer_bank_id("");
		prt.setPayer_customer_id("");
		prt.setPayee_fmt_customer_id("");
		prt.setPayer_nick_name("");
		prt.setPayer_bank_acct("");
		prt.setPayer_pg_id(request.getPg_id());
		prt.setPayer_pg_reference(request.getRequest_id());
		prt.setPayer_addnl_info("");
		prt.setPayer_amt(request.getAmount());
		prt.setPayer_crncy(Constants.INDIAN_RUPEE);
		prt.setPayer_tran_amt(request.getAmount());
		prt.setPayer_fee(CommonUtil.initAmount());
		prt.setPayer_dependent_id("");
		
		prt.setStatus(AATMAConstants.INITIATED);
		prt.setReference(request.getRequest_id());
		prt.setPayment_reference("");
		prt.setPayment_short_code("");
		prt.setInvoice_type('I');
		Date date= new Date();
		prt.setPayment_date(date);
		prt.setInvoice_date(date);
		prt.setInvoice_amt(CommonUtil.initAmount());
		prt.setAddnl_info("");
		prt.setCreated_by(CommonUtil.getCurrentUser(request));
		prt.setCreated_at(date);
		prt.setLast_edited_by(CommonUtil.getCurrentUser(request));
		prt.setLast_edited_at(date);
		prt.setMod_count(0);
		prt.setReference(request.getRequest_id());
		prt.setPayment_reference("");
		prt.setStatus(Constants.SUCCESS.charAt(0));
		DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.INSERT);
		return prt;
	}
	
	public static void acctsPayableReversal(ArrayList<PRT> prtList,BPI bpi,
			PortalSession portalSession,AATMAUtil aatmaUtil,String doneBy, String rev_charges) throws PortalException{
		Date date = new Date();
		java.sql.Date sqlDate = new java.sql.Date(date.getTime()); 
		ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
		procAcct.setTxn_type(Constants.CR_IND);
		procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
		procAcct.setInstn_id(prtList.get(0).getPayer_instn_id());
		procAcct.setAcct_fmt_id(prtList.get(0).getPayer_address());
		if(CommonUtil.isSet(rev_charges) && rev_charges.equals(Constants.YES)) {
			BigDecimal totalSumToBeReversed = CommonUtil.initAmount();
			totalSumToBeReversed = totalSumToBeReversed.add(new BigDecimal(bpi.getPayment_amt()));
			log.debug("tran tran amt to be revrsed "+totalSumToBeReversed.doubleValue());
			for(PRT prt_rec : prtList) {
				totalSumToBeReversed = totalSumToBeReversed.add(prt_rec.getFee());
			}
			log.debug("tran tran amt plus fee to be revrsed "+totalSumToBeReversed.doubleValue());
			procAcct.setTran_amt(totalSumToBeReversed.doubleValue());
		}else {
			procAcct.setTran_amt(bpi.getPayment_amt());
		}
		log.debug("tran tran amt getting revrsed "+procAcct.getTran_amt());
		procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_CASHOUT.charAt(0));
		procAcct.setRemarks(Constants.CASHOUT_REVERSAL_MSG+prtList.get(0).getBatch_id());
		procAcct.setEvent_id(AATMAConstants.CASH_OUT);
		procAcct.setPayment_reference(bpi.getUrn());
		log.debug("process act data "+procAcct.toString());
		aatmaUtil.processAcctTrxn(portalSession,procAcct);
		log.debug("process act data after process "+procAcct.toString());
		
		if(procAcct.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
			log.info("before update "+CommonUtil.createJsonStrFromObj(bpi));
			bpi.setStatus_flg(Constants.BPI_REVERSED_STATUS.charAt(0));
			bpi.setMod_count(bpi.getMod_count()+1);
			bpi.setLast_edited_at(sqlDate);
			bpi.setLast_edited_by(doneBy);
			log.info("to be updated to "+CommonUtil.createJsonStrFromObj(bpi));
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, bpi, Constants.MODIFY);
		}else{
			log.error("process act data after process "+procAcct.toString());
			throw new PortalException(PortalException.FAILED_TO_REVERSE);
		}
	}
	
	public static ArrayList<PRTJoinBPI> fetchPRTJoinBPIrecs(PortalSession portalSession, char prtState,
			String[] bpiStatuses,Date fromDate,Date endDate,String notifyFlag,String[] merchantIdList,
			String notifyFlagExempted,String urn){
		String whereClause = "";
		if(fromDate!=null){
			whereClause += " and prt.created_at >= :from_date";
		}
		if(endDate!=null){
			whereClause += " and prt.created_at <= :end_date";
		}
		if(notifyFlag!=null && !notifyFlag.trim().isEmpty()){
			whereClause += " and prt.notify_flg = :notif_flag";
		}
		if(notifyFlagExempted!=null && !notifyFlagExempted.trim().isEmpty()){
			whereClause += " and prt.notify_flg <> :notif_flag_exemp";
		}
		if(merchantIdList!=null){
			if(merchantIdList.length>1){
				whereClause += " and prt.instn_id in (:instn_ids)";
			}else if(merchantIdList.length == 1 && !merchantIdList[0].trim().isEmpty()){
				whereClause += " and prt.instn_id = :instn_id";
			}
		}
		if(CommonUtil.isSet(urn)){
			whereClause += " and bpi.urn = :urn";
		}
		SQLQuery query =  (SQLQuery) portalSession.getCoreSession()
				.createSQLQuery("select bpi.*,prt.* from PRT prt INNER JOIN BPI bpi "
				+ " on prt.utr_number = bpi.urn "
				+ " where prt.state = :prt_state "
				+ " and bpi.status_flg in (:bpi_statuses) and prt.event_id = :event_id "+whereClause)
				.addEntity("bpi", BPI.class)
				.addEntity("prt", PRT.class)
				.setParameter("prt_state", prtState)
				.setParameterList("bpi_statuses", bpiStatuses)
				.setParameter("event_id", AATMAConstants.CASH_OUT);
		if(fromDate!=null){
			query.setDate("from_date",fromDate);
		}
		if(endDate!=null){
			query.setDate("end_date",endDate);
		}
		if(notifyFlag!=null && !notifyFlag.trim().isEmpty()){
			query.setParameter("notif_flag",notifyFlag);
		}
		if(notifyFlagExempted!=null && !notifyFlagExempted.trim().isEmpty()){
			query.setParameter("notif_flag_exemp",notifyFlagExempted);
		}
		if(merchantIdList!=null){
			if(merchantIdList.length>1){
				query.setParameterList("instn_ids",merchantIdList);
			}else if(merchantIdList.length == 1 && !merchantIdList[0].trim().isEmpty()){
				query.setParameter("instn_id",merchantIdList[0]);
			}
		}
		if(CommonUtil.isSet(urn)){
			query.setParameter("urn",urn);
		}
		List<Object[]> txns = query.list();
		ArrayList<PRTJoinBPI> resultList = new ArrayList<PRTJoinBPI>();
		for(Object[] row : txns){
			BPI bpi = (BPI) row[0];
			PRT prt = (PRT) row[1];
			PRTJoinBPI joinedObj = new PRTJoinBPI(bpi,prt);
			resultList.add(joinedObj);
		}
		return resultList;
	}
	
	public static ArrayList<MerchatTranVolumeData> fetchAcctsPayableVolumeDataForDateRange(PortalSession portalSession,
			String merchIdList,String fromDate,String endDate){
		Query query =  (Query) portalSession.getCoreSession().createSQLQuery(" select"
				+ " nvl(sum(prt.TRANSFER_AMOUNT),0) as pay_amt ,"
				+ " nvl(count(1),0) as count , prt.payer_address as merch_id"
				+ " from prt inner join bpi on prt.utr_number = bpi.urn"
				+ " where prt.invoice_date >= TO_DATE(:fromdate,'YYYY-MM-DD HH24:MI:SS')  and prt.invoice_date <= TO_DATE(:endDate,'YYYY-MM-DD HH24:MI:SS') "
				+ " and prt.instn_id in (:merchList) and prt.event_id = 'CSHOT' and prt.state = 'S' and bpi.status_flg = 'S' "
				+ " group by prt.payer_address")
				.addScalar("pay_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("count",StandardBasicTypes.BIG_INTEGER)
				.addScalar("merch_id",StandardBasicTypes.STRING)
				.setParameter("fromdate", fromDate)
				.setParameter("endDate", endDate)
				.setParameterList("merchList",merchIdList.split(Pattern.quote(Constants.COMMA_DELIMITER)));
		List<Object[]> resList =  query.list();
	    ArrayList<MerchatTranVolumeData> merchTranVolData = new ArrayList<MerchatTranVolumeData>(); 
	    for(Object[] row :resList) {
	    	MerchatTranVolumeData merchTranVolObj = new MerchatTranVolumeData();
	    	if(row[0]!=null) {
	    		merchTranVolObj.setSum((BigDecimal) row[0]);
	    	}
	    	if(row[1]!=null) {
	    		merchTranVolObj.setCount((BigInteger) row[1]);
	    	}
	    	if(row[2]!=null) {
	    		merchTranVolObj.setMerchant_id((String) row[2]);
	    		
	    	}		    	
	    	
	    	merchTranVolObj.setProduct_id(Constants.ACCOUNTS_PAYABLE_PROUDCT_ID);
	    	merchTranVolData.add(merchTranVolObj);
	    }
	    return merchTranVolData;
  }
  public static String fetchAddnlDataFromExt(PortalSession portalSession, PRT prt) {
		try{
			PRTE prte = PRTE.getPRTE(portalSession, prt.getBatch_id(), prt.getSerial_num(), 
					prt.getEvent_id(), prt.getInstn_id());
			if(prte==null) {
				return  "";
			}else {
				return prte.getAddnl_info();
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			return  "";
		}
  }

  public static void updatePaymentRequstTable(PortalSession portalSession, String utr_number, Character state,String err_msg) {
		ArrayList<PRT> prtList = PaymentRequestUtil.getPaymentRequestForBankPayout(portalSession, utr_number);
		for(PRT prt : prtList) {
			if(prt != null && prt.getStatus() != Constants.SUCCESS_STATE) {
				prt.setStatus(state);
				prt.setResponse_code(PortalException.getCode(err_msg));
				prt.setResponse_msg(PortalException.getDescription(err_msg));
				prt.setMod_count(prt.getMod_count()+1);
				prt.setLast_edited_at(new Date(System.currentTimeMillis()));
				prt.setLast_edited_by(prt.getEvent_id()+Constants.WEBHOOK_NOTIF_CRON);
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, prt,Constants.MODIFY);
			}
		}
	}
}

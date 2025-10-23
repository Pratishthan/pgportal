package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Calendar;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.EXT_PAYMENT_INFO_FILE;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.TokenInformation;
import com.fonepaisa.portal.dto.process.AcctConfirmProcessDTO;
import com.fonepaisa.portal.exception.PortalException;

public class AcctNameUtil {
	static Logger log = Logger.getLogger(AcctNameUtil.class.getName());
	private static final String ACCOUNT_NAME_GET_REMARKS = "Account name get for request: ";
	
	public static void processRequest(PortalSession portalSession,
			AcctConfirmProcessDTO request, String acctPayableInstn,
			String bankAcctId, BigDecimal invoice_amt, String event_id, String transferType,String acct_name) throws PortalException {
		Date date = new java.sql.Date(System.currentTimeMillis());
		EXT_PAYMENT_INFO_FILE epif = new EXT_PAYMENT_INFO_FILE();
		BPI bpi = new BPI();
		String epif_urn = String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, Constants.MERCHANT_PAYOUT_SEQ));

		String bpi_urn = String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, Constants.MERCHANT_PAYOUT_SEQ));
		log.info("epif urn "+epif_urn);
		//* 1. urn - Use "generate_bpi_urn(void *wrkr_ctx, char *urn)" function to generate the URN
		epif.setUrn(epif_urn);
		bpi.setUrn(bpi_urn);
		bpi.setMerchant_payout_reference(epif_urn);
		//* 2. bank_acct_id - The bank_acct_id for YBL account. I think get get_wallet_details should be able to provide you this detail ...DONE
		epif.setBank_acct_id(bankAcctId);
		bpi.setBank_acct_id(bankAcctId);

		//* 3. instn_id - The merchant id
		bpi.setInstn_id(request.getMerchant_id());
		epif.setInstn_id(request.getMerchant_id());

		//* 4. opening_bal &  opening_bal_dr_cr_ind- 0 & 'C' respectively
		bpi.setOpening_bal(0.0);
		bpi.setOpening_bal_dr_cr_ind(Constants.CR_IND);
		epif.setOpening_bal(0.0);
		epif.setOpening_bal_dr_cr_ind(Constants.CR_IND);

		//* 5. closing_bal & closing_bal_dr_cr_ind - 0 & 'C' respectively
		bpi.setClosing_bal(0.0);
		bpi.setClosing_bal_dr_cr_ind(Constants.CR_IND);
		epif.setClosing_bal(0.0);
		epif.setClosing_bal_dr_cr_ind(Constants.CR_IND);

		//* 7. ifsc_code - IFSC code of the beneficiary
		// * 8. ben_bank_account_num - Beneficiary account number
		epif.setIfsc_code(request.getIfsc_code());
		bpi.setIfsc_code(request.getIfsc_code());
		epif.setBen_bank_account_num(request.getAcct_number());
		bpi.setBen_bank_account_num(request.getAcct_number());

		//* 6. transfer_type - N for NEFT or I for IMPS
		// * 9. beneficiary_name - Beneficiary Account name
		epif.setTransfer_type(transferType.charAt(0));
		bpi.setTransfer_type(transferType.charAt(0));
		epif.setBeneficiary_name(acct_name);
		bpi.setBeneficiary_name(acct_name);
		//* 10. payment_amt - Transfer amount
		bpi.setPayment_amt(invoice_amt.doubleValue());
		epif.setAmt(invoice_amt.doubleValue());

		//* 11. payment_amt_dr_cr_ind - 'C' - in our case
		bpi.setPayment_amt_dr_cr_ind(Constants.CR_IND);
		epif.setDr_cr_ind(Constants.CR_IND);

		//* 1. event_id: CASHOUT
		bpi.setEvent_id(event_id);
		epif.setEvent_id(event_id);

		//* 2. adj_amt & adj_amt_dr_cr_ind - 0 & 'C'
		epif.setAdj_amt_dr_cr_ind(Constants.CR_IND);
		epif.setAdj_amt(0.0);
		bpi.setAdj_amt_dr_cr_ind(Constants.CR_IND);
		bpi.setAdj_amt(0.0);
		epif.setStatus_flg(null);
		epif.setRemarks(ACCOUNT_NAME_GET_REMARKS + request.getRequest_id());
		epif.setPayout_for_date(date);
		epif.setMod_count(0);
		epif.setCreated_by(CommonUtil.getCurrentUser(request));
		epif.setCreated_at(date);
		epif.setLast_edited_at(date);
		epif.setLast_edited_by(CommonUtil.getCurrentUser(request));
		try {
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,epif,Constants.INSERT);
		}
		catch (PortalException e){
			request.setResp_code(PortalException.getCode(PortalException.PROCESS_FAILED));
			request.setResp_msg(PortalException.getDescription(PortalException.PROCESS_FAILED));
			throw e;
		}
		
		bpi.setStatus_flg(null);
		bpi.setRemarks(ACCOUNT_NAME_GET_REMARKS + request.getRequest_id());
		bpi.setPayout_for_date(date);
		bpi.setMod_count(0);
		bpi.setCreated_by(CommonUtil.getCurrentUser(request));
		bpi.setCreated_at(date);
		bpi.setLast_edited_at(date);
		bpi.setLast_edited_by(CommonUtil.getCurrentUser(request));
		try {
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,bpi,Constants.INSERT);
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
		catch (PortalException e){
			request.setResp_code(PortalException.getCode(PortalException.PROCESS_FAILED));
			request.setResp_msg(PortalException.getDescription(PortalException.PROCESS_FAILED));
			throw e;

		}
		portalSession.storeObject(Constants.UTR_NUMBER, bpi_urn);
		portalSession.storeObject(Constants.PAYMENT_REFERENCE, CommonUtil.getPaymentReference());
		log.info("CASHOUT: BPI :"+ bpi_urn+" EPIF :"+ epif_urn);
		return;
	}

	/**
	 * @param token_information
	 * @return
	 */
	public static boolean validateTokenInformation(
			TokenInformation token_information) {
		if(token_information == null){
			return false;
		}else{
			return true;
		}
	}
	public static void markGetAcctNameRequestSuccessful(
			PortalSession portalSession, AcctConfirmProcessDTO request, String srlNum,String payer_pg_reference) throws PortalException {
		
		PRT prt=PaymentRequestUtil.getPaymentRequest(portalSession,request.getMerchant_id(),request.getRequest_id(), Constants.ACCOUNT_NAME_CONFIRMATION,srlNum);
		log.info("Acct name get : Mark Payment Request successfully completed"+prt);
		if(prt != null){
			java.sql.Date date= new java.sql.Date(Calendar.getInstance().getTimeInMillis());
			prt.setStatus(Constants.SUCCESS_STATE);
			prt.setUtr_number((String)portalSession.getObject(Constants.UTR_NUMBER));
			prt.setPayer_pg_reference(payer_pg_reference);
			prt.setResponse_code(request.getResp_code());
			prt.setResponse_msg(request.getResp_msg());
			prt.setLast_edited_by(request.getUser_id());
			prt.setLast_edited_at(date);
			prt.setMod_count(prt.getMod_count()+1);
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.MODIFY);
		}
		log.info("Acct name get : Mark Payment Request successfully completed");
		return;
		
	}

	public static void markGetAcctNameRequestFailed(
			PortalSession portalSession, AcctConfirmProcessDTO request, String srlNum) throws PortalException {
		log.info("Acct name get : Mark Payment Request Failed");
		PRT prt=PaymentRequestUtil.getPaymentRequest(portalSession,request.getMerchant_id(),request.getRequest_id(), Constants.ACCOUNT_NAME_CONFIRMATION,srlNum);
		if(prt != null){
			java.sql.Date date= new java.sql.Date(Calendar.getInstance().getTimeInMillis());
			prt.setStatus(Constants.FAILED_TO_PROCESS);
			prt.setResponse_code(request.getResp_code());
			prt.setResponse_msg(request.getResp_msg());
			prt.setLast_edited_by(request.getUser_id());
			prt.setLast_edited_at(date);
			prt.setMod_count(prt.getMod_count()+1);
			DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,prt,Constants.MODIFY);
		}
		log.info("Acct name get : Mark Payment Request Failed completed");
		return;
		
	}
}

package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.common.BAMUtil;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ComputationUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.Consumer_Master_Table;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.EAccountCashoutProcessDTO;
import com.fonepaisa.portal.dto.process.EAccountMasterTransferReqDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ComputationSetupVO;
import com.fonepaisa.portal.vo.ComputationVO;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class EAccountCashoutProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static String RECON_DONE = "RECON_DONE";
	static String PRT_REC = "PRT_REC";
	static String BANK_ACCT_ID = "BANK_ACCT_ID";
	static Logger log = Logger.getLogger(EAccountCashoutProcessImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.E_ACCOUNT_CASHOT;
	}
	public String getHash(PortalSession portalSession,
			ProcessDTO ioMsg) throws PortalException {
		EAccountCashoutProcessDTO request=(EAccountCashoutProcessDTO)ioMsg;
		request.postConstruct();
		return request.getId()+Constants.HASH_DELIMITER+request.getMerchant_id()
		+Constants.HASH_DELIMITER+request.getE_account_id()+Constants.HASH_DELIMITER+CommonUtil.decimalString(request.getAmount().doubleValue())
		+Constants.HASH_DELIMITER+request.getOrig_tran_ref()+Constants.HASH_DELIMITER;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		EAccountCashoutProcessDTO request=(EAccountCashoutProcessDTO)ioMsg;
		if(CommonUtil.isSet(request.getMerchant_id()) && !CommonUtil.isSet(request.getInstn_id())) {
			request.setInstn_id(request.getMerchant_id());
		}
		CommonUtil.commonValidation(portalSession, request);
		if(!CommonUtil.isSet(request.getMerchant_id()) && CommonUtil.isSet(request.getInstn_id())) {
			request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request,
					request.getMerchant_id()));
		}
		CommonUtil.validateMandatoryInput(request.getE_account_id(),TypeConstants.USER_ID_LENGTH, PortalException.E_ACCOUNT_ID_MANDATORY);
		if(WalletUtil.validateEAccountId(portalSession, request.getMerchant_id(),request.getE_account_id())) {
			throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID);
		}
		BAM bam = BAMUtil.fetchBankAcctId(portalSession, Constants.WALLET, request.getMerchant_id());
		if(bam==null) {
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		portalSession.storeObject(BANK_ACCT_ID, bam.getBank_acct_id());
	 	wallet_account_master wam  = WalletUtil.fetchWalletOnBankAcctId(portalSession,
	 			request.getE_account_id(), bam.getBank_acct_id());
	 	if(wam == null) {
	 		throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID);
	 	}
	 	if(!wam.getCshout_allowed_flg().equals(Constants.Y)) {
	 		throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID_FOR_CASHOUT);
	 	}
	 	Consumer_Master_Table csm = Consumer_Master_Table.fetchConsumer(portalSession, request.getMerchant_id(),
	 			wam.getUser_id());
	 	if(csm == null || !CommonUtil.isSet(csm.getCashout_acct_name())
	 			|| !CommonUtil.isSet(csm.getCashout_account_no())
	 			|| !CommonUtil.isSet(csm.getCashout_bank_ifsc_code())) {
	 		throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID_FOR_CASHOUT);
	 	}
	 	
 		request.setAccount_name(csm.getCashout_acct_name());
 		request.setAccount_number(csm.getCashout_account_no());
 		request.setIfsc_code(csm.getCashout_bank_ifsc_code());
 		if(request.getAmount()==null) {
			throw new PortalException(PortalException.AMOUNT_MANDATORY);
		}
		if(CommonUtil.isInvalidPositiveAmount(request.getAmount().doubleValue())) {
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		CommonUtil.validateMandatoryInput(request.getOrig_tran_ref(), TypeConstants.REQUEST_ID_LENGTH,
				PortalException.INVALID_ORIG_TRAN_REFERENCE);
		if (PaymentRequestUtil.doesBatchExistOnEventId(portalSession,request.getMerchant_id(),
				request.getOrig_tran_ref(),AATMAConstants.CASH_OUT)){
			throw new PortalException(PortalException.DUPLICATE_ORIG_TRAN_REFERENCE);
		}
		if(CommonUtil.isSet(request.getTransfer_type())){
			if(!request.getTransfer_type().matches(Constants.NEFT+Constants.PIPE_DELIM+Constants.IMPS+Constants.PIPE_DELIM+Constants.RTGS+Constants.PIPE_DELIM)){
				throw new PortalException(PortalException.INVALID_TRANSFER_TYPE);
			}
		}else{
			request.setTransfer_type(Constants.IMPS);
		}
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		EAccountCashoutProcessDTO request = (EAccountCashoutProcessDTO)ioMsg;
		WalletUtil.validateEAccountId(portalSession, request.getMerchant_id(),request.getE_account_id());
		if (PaymentRequestUtil.doesRequestExist(portalSession,request.getMerchant_id(),
				request.getOrig_tran_ref(),AATMAConstants.CASH_OUT)){
			throw new PortalException(PortalException.DUPLICATE_ORIG_TRAN_REFERENCE);
		}
		Merchant_Master_Table memt=MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
		if(memt == null){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		Character notifyFlg;
		if(CommonUtil.isSet(memt.getNotify_flg()) == false || memt.getNotify_flg().equalsIgnoreCase(Constants.YES)){
			notifyFlg=Constants.Y;
		}else{
			notifyFlg=Constants.N;
		}
		ComputationSetupVO computationSetup=ComputationUtil.fetchComputationDetail(portalSession,
				AATMAConstants.CASHOUT,request.getMerchant_id(),null, true);
		ComputationVO fees= new ComputationVO();
		fees.setSofDmn1(request.getTransfer_type());
		fees.setAmount(request.getAmount());
		fees=ComputationUtil.computeAmount(portalSession, computationSetup, fees);
		request.setChrg_amt(fees.getCompAmt());
		request.setChrg_tax_amt(fees.getTaxAmt());
		request.setNet_settlement_amt(request.getAmount().subtract(fees.getTotalAmt()));
		PRT prt = PaymentRequestUtil.createWalletCashoutPaymentRequest(portalSession, request, fees, notifyFlg);
		portalSession.storeObject(PRT_REC, prt);
		ProcessAcctTxnVo procAcct = CashoutUtil.debitWallet(portalSession, request.getAmount(),
				Constants.CASHOUT_BATCH_MSG+request.getCashout_reference(),
				request.getE_account_id(), 
				request.getCashout_reference(),request.getMerchant_id(), aatmaUtil);	
		if(procAcct.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
			PaymentRequestUtil.markCashoutPaymentRequestFailed(portalSession, prt,
					procAcct.getResponse_code(), procAcct.getResponse_display_message(), request);
			throw new PortalException(PortalException.UNABLE_TO_DEBIT_WALLET);
		}else {
			portalSession.storeObject(RECON_DONE, true);
			String payer_pg_ref =  procAcct.getTran_id()+Constants.BACKSLASH+procAcct.getPart_tran_id();
			try{
				String fp_utr = CashoutUtil.processRequest(portalSession, prt, request,
					request.getMerchant_id(),BAMUtil.fetchBankAcctId(portalSession, Constants.WALLET, 
							request.getMerchant_id()).getBank_acct_id());
				request.setCashout_reference(fp_utr);
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
				PaymentRequestUtil.markCashoutPaymentRequestFailed(portalSession, prt,
						PortalException.getCode(PortalException.PROCESS_FAILED),
						PortalException.getDescription(PortalException.PROCESS_FAILED), request);
				throw new PortalException(PortalException.PROCESS_FAILED);
			}
			PaymentRequestUtil.markCashoutPaymentRequestSuccessful(portalSession, prt, request.getCashout_reference(),
					prt.getPayment_reference(), payer_pg_ref, request);
			return;
		}
	}
	
	public void postProcess(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		EAccountCashoutProcessDTO request = (EAccountCashoutProcessDTO)ioMsg;
		if(request.getResp_code().equals(PortalException.getCode(PortalException.SUCCESSFUL))) {
			aatmaUtil.generateHost(portalSession, request.getCashout_reference());
		}else if(portalSession.hasObject(RECON_DONE) && (boolean)portalSession.getObject(RECON_DONE)){
			PRT prt = (PRT) portalSession.getObject(PRT_REC);
			if(prt!=null) {
				ProcessAcctTxnVo procAcct = CashoutUtil.creditWallet(portalSession, prt.getTotal(),
						Constants.CASHOUT_REVERSAL_MSG+prt.getBatch_id(),
						request.getE_account_id(), request.getOrig_tran_ref(), 
						request.getMerchant_id(),aatmaUtil); 
				if(procAcct.getResponse_code().equalsIgnoreCase(AATMAConstants.RESPONSE_CODE_SUCCESS)==false){
					ExceptionHandlerTableUtil.createExceptionRequest(BatchConstants.ACCOUNTS_CASHOUT, 
							request.getInstn_id(), CommonUtil.createJsonObjFromObj(prt),
							"failed to credit back wallet"+procAcct.getResponse_display_message(),
							procAcct.getResponse_code(), null, null, null,
							prt.getTotal().doubleValue(), CommonUtil.getCurrentUser(request),
							Constants.MAX_SEVERITY, Constants.DEVELOPER_CATEGORY,
							null, portalSession);
					log.info("CASHOUT: Credit wallet failed");
				}else {
							PaymentRequestUtil.markCashoutPaymentRequestFailed(portalSession, prt,
									PortalException.getCode(PortalException.PROCESS_FAILED),
									PortalException.getDescription(PortalException.PROCESS_FAILED), request);
				}
				log.info("CASHOUT: Credit wallet success");
			}
		}
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(EAccountCashoutProcessDTO.class);
		return processMetaVO;
	}
	
}

package com.fonepaisa.portal.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.fonepaisa.fpportal.dto.NotifyNewMerchantDTO;
import com.fonepaisa.fpportal.handler.NotifyNewMerchHandler;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.dto.BatchRequestLogDTO;
import com.fonepaisa.portal.dto.batch.invoice.BulkInvoiceAcknowledgeDTO;
import com.fonepaisa.portal.dto.process.AccountVerifyBatchProcessDTO;
import com.fonepaisa.portal.dto.process.AcctsPayableReconReconDTO;
import com.fonepaisa.portal.dto.process.BankReferenceUpdateDTO;
import com.fonepaisa.portal.dto.process.BulkAddUserDTO;
import com.fonepaisa.portal.dto.process.BulkCashoutReversalDTO;
import com.fonepaisa.portal.dto.process.BulkCollectPayDTO;
import com.fonepaisa.portal.dto.process.BulkEntityMappingDTO;
import com.fonepaisa.portal.dto.process.BulkInvoiceDTO;
import com.fonepaisa.portal.dto.process.BulkPartyOnboardingDTO;
import com.fonepaisa.portal.dto.process.BulkUserActOrDeactDTO;
import com.fonepaisa.portal.dto.process.CashoutBatchProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutNotifReqDTO;
import com.fonepaisa.portal.dto.process.CashoutReversalReqDTO;
import com.fonepaisa.portal.dto.process.ChargesBulkEditDTO;
import com.fonepaisa.portal.dto.process.FarmerCreationDTO;
import com.fonepaisa.portal.dto.process.FarmerSMSResendDTO;
import com.fonepaisa.portal.dto.process.MapEPGErrorMessages;
import com.fonepaisa.portal.dto.process.MerchantCreationDTO;
import com.fonepaisa.portal.dto.process.MerchantData;
import com.fonepaisa.portal.dto.process.PaymentsReconDTO;
import com.fonepaisa.portal.dto.process.ReplayPosPaymentDTO;
import com.fonepaisa.portal.dto.process.SubsidyCreditsBatchProcessDTO;
import com.fonepaisa.portal.dto.process.TestBatchProcessDTO;
import com.fonepaisa.portal.handler.BaseBatchProcessHandler;
import com.fonepaisa.portal.handler.BatchProcessHandler;
import com.fonepaisa.portal.handler.InquiryHandler;

@Controller
public class BatchProcessController {
	Logger log = Logger.getLogger(BatchProcessController.class);
	@Autowired
	BatchProcessHandler batchProcessHandler;
	@Autowired
	NotifyNewMerchHandler notifyNewMerchHandler;
	@RequestMapping(value = "/test/"+"batch/"+"{action}", method = RequestMethod.POST)
	public void posMaintenance(@RequestBody TestBatchProcessDTO testMsg, @PathVariable("action") String action ,HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process("/test/", action,testMsg, request, response);
	}
	
	@RequestMapping(value = {BatchConstants.ACCOUNTS_CASHOUT,BatchConstants.FUNDS_TRANSFER}, method = RequestMethod.POST,consumes= "application/json")
	public void cashOut(@RequestBody CashoutBatchProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.ACCOUNTS_CASHOUT,ActionConstants.EXECUTE,ioMsg, request, response);
	}

	@RequestMapping(value = BatchConstants.ACCOUNTS_CASHOUT, method = RequestMethod.POST)
	public void cashOutWithoutReqBody(CashoutBatchProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.ACCOUNTS_CASHOUT,ActionConstants.EXECUTE,ioMsg, request, response);
	}

	@RequestMapping(value = BatchConstants.POS_PAYMENTS+"/"+"{action}"+"/"+"{pg_id}", method = RequestMethod.POST)
	public void mrlPosReplay(@PathVariable("action") String action, @PathVariable("pg_id") String pg_id, HttpServletRequest request, HttpServletResponse response){
		ReplayPosPaymentDTO ioMsg = new ReplayPosPaymentDTO();
		ioMsg.setPg_id(pg_id);
		batchProcessHandler.process(BatchConstants.POS_PAYMENTS,action, ioMsg, request, response);
	}
	
	@RequestMapping(value = BatchConstants.PAYMENTS_RECON+"/"+"{action}"+"/"+"{pg_id}", method = RequestMethod.POST)
	public void paymentsRecon(@PathVariable("action") String action, @PathVariable("pg_id") String pg_id, 
			HttpServletRequest request, HttpServletResponse response,PaymentsReconDTO ioMsg){
		ioMsg.setPg_id(pg_id);
		batchProcessHandler.process(BatchConstants.PAYMENTS_RECON,action, ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.ACCOUNTS_PAYABLE_RECON+"/"+"{action}"+"/"+"{pg_id}", method = RequestMethod.POST)
	public void acctsPayableRecon(@PathVariable("action") String action, @PathVariable("pg_id") String pg_id, HttpServletRequest request, HttpServletResponse response){
		AcctsPayableReconReconDTO ioMsg = new AcctsPayableReconReconDTO();
		ioMsg.setPg_id(pg_id);
		batchProcessHandler.process(BatchConstants.ACCOUNTS_PAYABLE_RECON,action, ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.FARMER_CREATION+"/"+"{instn_id}", method = RequestMethod.POST)
	public void farmerCreate(@PathVariable("instn_id") String instn_id, HttpServletRequest request, HttpServletResponse response){
		FarmerCreationDTO ioMsg = new FarmerCreationDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.FARMER_CREATION,ActionConstants.ADD,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.FARMER_RESEND_SMS+"/"+"{instn_id}", method = RequestMethod.POST)
	public void farmerSmsResend(@PathVariable("instn_id") String instn_id, HttpServletRequest request, HttpServletResponse response){
		FarmerSMSResendDTO ioMsg = new FarmerSMSResendDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.FARMER_RESEND_SMS,ActionConstants.ADD,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.BULK_USER_ACTVIATE+"/"+"{instn_id}", method = RequestMethod.POST)
	public void bulkUserActivate(@PathVariable("instn_id") String instn_id, HttpServletRequest request, HttpServletResponse response){
		BulkUserActOrDeactDTO ioMsg = new BulkUserActOrDeactDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.BULK_USER_ACTVIATE,ActionConstants.ADD,ioMsg, request, response);
	}	
	@RequestMapping(value = BatchConstants.BULK_USER_DEACTVIATE+"/"+"{instn_id}", method = RequestMethod.POST)
	public void bulkUserDeactivate(@PathVariable("instn_id") String instn_id, HttpServletRequest request, HttpServletResponse response){
		BulkUserActOrDeactDTO ioMsg = new BulkUserActOrDeactDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.BULK_USER_DEACTVIATE,ActionConstants.ADD,ioMsg, request, response);
	}	
	@RequestMapping(value = BatchConstants.SUBSIDY_CREDITS+"/"+"{instn_id}", method = RequestMethod.POST)
	public void creditSubsidy( @PathVariable("instn_id") String instn_id, HttpServletRequest request, HttpServletResponse response){
		SubsidyCreditsBatchProcessDTO ioMsg = new SubsidyCreditsBatchProcessDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.SUBSIDY_CREDITS,ActionConstants.ADD, ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.SUBSIDY_LIMITS_RESET+"/"+"{instn_id}", method = RequestMethod.POST)
	public void subsidyLimitReset( @PathVariable("instn_id") String instn_id, HttpServletRequest request, HttpServletResponse response){
		SubsidyCreditsBatchProcessDTO ioMsg = new SubsidyCreditsBatchProcessDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.SUBSIDY_LIMITS_RESET,ActionConstants.ADD, ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.BANK_REFERENCE_UPDATE+"/"+"{instn_id}", method = RequestMethod.POST)
	public void payoutRefUpdate( @PathVariable("instn_id") String instn_id, HttpServletRequest request, HttpServletResponse response){
		BankReferenceUpdateDTO ioMsg = new BankReferenceUpdateDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.BANK_REFERENCE_UPDATE,ActionConstants.ADD, ioMsg, request, response);
	}
	
	
	@RequestMapping(value = BatchConstants.MERCHANT_CREATION+"/"+"{instn_id}", method = RequestMethod.POST)
	public void merchantCreate(@PathVariable("instn_id") String instn_id, HttpServletRequest request, HttpServletResponse response){
		MerchantCreationDTO ioMsg = new MerchantCreationDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.MERCHANT_CREATION,ActionConstants.ADD,ioMsg, request, response);
    
		log.info("end");
	}
	@RequestMapping(value = BatchConstants.MERCHANT_EDIT+"/"+"{instn_id}", method = RequestMethod.POST)
	public void merchantEdit(@PathVariable("instn_id") String instn_id, HttpServletRequest request, HttpServletResponse response){
		MerchantCreationDTO ioMsg = new MerchantCreationDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.MERCHANT_EDIT,ActionConstants.MODIFY,ioMsg, request, response);
    	log.info("end");
	}
	@RequestMapping(value = BatchConstants.ACCOUNTS_VERIFY, method = RequestMethod.POST)
	public void accountsVerify(@RequestBody AccountVerifyBatchProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.ACCOUNTS_VERIFY,ActionConstants.EXECUTE,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.ACCOUNTS_VERIFY+"/"+"upload"+"/"+"{merchant_id}", method = RequestMethod.POST)
	public void accountsVerify(@PathVariable("merchant_id") String merchant_id, HttpServletRequest request, HttpServletResponse response){
		AccountVerifyBatchProcessDTO ioMsg = new AccountVerifyBatchProcessDTO();
		ioMsg.setMerchant_id(merchant_id);
		batchProcessHandler.process(BatchConstants.ACCOUNTS_VERIFY,ActionConstants.EXECUTE,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.CHARGES_BULK_EDIT+"/"+"{instn_id}", method = RequestMethod.POST)
	public void chargesBulkEdit( @PathVariable("instn_id") String instn_id,HttpServletRequest request, HttpServletResponse response){
		ChargesBulkEditDTO ioMsg = new ChargesBulkEditDTO();
		ioMsg.setMerchant_id(instn_id);
		batchProcessHandler.process(BatchConstants.CHARGES_BULK_EDIT,ActionConstants.MODIFY,ioMsg, request, response);
		
    }
	@RequestMapping(value = BatchConstants.BULK_COLLECT_PAY, method = RequestMethod.POST)
	public void bulkCollectPay(BulkCollectPayDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.BULK_COLLECT_PAY,ActionConstants.ADD,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.UPDATE_ERROR_MESSAGE, method = RequestMethod.POST)
	public void updateEPGError(@RequestBody MapEPGErrorMessages ioMsg, HttpServletRequest request, HttpServletResponse response){
		log.debug("request recieved "+ioMsg.toString());
		batchProcessHandler.process(BatchConstants.UPDATE_ERROR_MESSAGE,ActionConstants.MODIFY,ioMsg, request, response);
		log.info("end update");
    }
	@RequestMapping(value = BatchConstants.BULK_INVOICE+"/"+"{action}", method = RequestMethod.POST)
	public void bulkInvoice(@PathVariable("action") String action,BulkInvoiceDTO ioMsg,
			HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.BULK_INVOICE,action, ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.BULK_ENTITY_MAPPING+"/"+"{module}"+"/"+"{action}", method = RequestMethod.POST)
	public void bulkEntityMappingAdd(@PathVariable("module") String module,@PathVariable("action") String action,
			BulkEntityMappingDTO ioMsg,
			HttpServletRequest request, HttpServletResponse response){
		ioMsg.setModule(module);
		batchProcessHandler.process(BatchConstants.BULK_ENTITY_MAPPING,action,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.BULK_ENTITY_MAPPING+"/"+"{module}"+"/"+"{action}",
			method = RequestMethod.POST,consumes= "application/json")
	public void bulkEntityMappingActivateOrDeactivate(@PathVariable("module") String module,@PathVariable("action") String action,
			@RequestBody BulkEntityMappingDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		ioMsg.setModule(module);
		batchProcessHandler.process(BatchConstants.BULK_ENTITY_MAPPING,action,ioMsg, request, response);
	}
	
	@RequestMapping(value = BatchConstants.BULK_PARTY_ONBOARDING, method = RequestMethod.POST)
	public void bulkPartyOnborading(BulkPartyOnboardingDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.BULK_PARTY_ONBOARDING,ActionConstants.ADD,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.BULK_ADD_USER, method = RequestMethod.POST)
	public void bulkAddUser(BulkAddUserDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.BULK_ADD_USER,ActionConstants.ADD,ioMsg, request, response);
	}
	/*@RequestMapping(value = BatchConstants.ACCOUNTS_CASHOUT_REVERSAL, method = RequestMethod.POST)
	public void cashOutReversal(@RequestBody CashoutReversalReqDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.ACCOUNTS_CASHOUT_REVERSAL,ActionConstants.PROCESS,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.ACCOUNTS_CASHOUT_NOTIFY, method = RequestMethod.POST)
	public void cashOutNotify(@RequestBody CashoutNotifReqDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.ACCOUNTS_CASHOUT_NOTIFY,ActionConstants.PROCESS,ioMsg, request, response);
	}*/
	@RequestMapping(value = BatchConstants.BULK_CASHOUT_REVERSAL, method = RequestMethod.POST)
	public void bulkCashOutReversal(@RequestBody BulkCashoutReversalDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.process(BatchConstants.BULK_CASHOUT_REVERSAL,ActionConstants.PROCESS,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.INV_ACKNOWLEDGE_BATCH, method = RequestMethod.POST)
	public void bulkInvoiceAcknowledge(@RequestBody BulkInvoiceAcknowledgeDTO ioMsg, HttpServletRequest request, HttpServletResponse response) {
		batchProcessHandler.process(BatchConstants.INV_ACKNOWLEDGE_BATCH, ActionConstants.PROCESS, ioMsg, request, response);
	}
}

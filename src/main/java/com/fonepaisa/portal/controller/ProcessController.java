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
import org.springframework.web.bind.annotation.RequestParam;

import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.URLConstants;
import com.fonepaisa.portal.dto.inquiry.QrCodeGeneratorDTO;
import com.fonepaisa.portal.dto.process.AdviceDebitWalletDTO;
import com.fonepaisa.portal.dto.process.BuyerNotifRemindDTO;
import com.fonepaisa.portal.dto.process.CashoutAuthenticationProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutCreateProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutRetryDTO;
import com.fonepaisa.portal.dto.process.CashoutReversalDTO;
import com.fonepaisa.portal.dto.process.ClientConfigDTO;
import com.fonepaisa.portal.dto.process.ConfirmDebitDTO;
import com.fonepaisa.portal.dto.process.CreateWalletUserDTO;
import com.fonepaisa.portal.dto.process.EAccountCashoutProcessDTO;
import com.fonepaisa.portal.dto.process.EAccountMasterTransferReqDTO;
import com.fonepaisa.portal.dto.process.HoldAmountDTO;
import com.fonepaisa.portal.dto.process.InvoiceGenerateHashDTO;
import com.fonepaisa.portal.dto.process.HoldTransactionDTO;
import com.fonepaisa.portal.dto.process.HostFileDownloadDTO;
import com.fonepaisa.portal.dto.process.invoice.BuyerVirtualAddrDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceAgentCollectionInstructionReviewDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceCollectionInstrCreateDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstrAndPymtCreateProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstrCreateAndMatchProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionCancelProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionCreateProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionDeleteProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionMatchProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionReviewDTO;
import com.fonepaisa.portal.dto.process.LegalEntityDataFetchImpl;
import com.fonepaisa.portal.dto.process.MerchantActivateDTO;
import com.fonepaisa.portal.dto.process.MerchantDeactivateDTO;
import com.fonepaisa.portal.dto.process.MerchantPayoutBlockDTO;
import com.fonepaisa.portal.dto.process.MerchantPayoutReleaseDTO;
import com.fonepaisa.portal.dto.process.PGWebhookReqData;
import com.fonepaisa.portal.dto.process.PaymentInquireDTO;
import com.fonepaisa.portal.dto.process.PgAttemptReconcileDTO;
import com.fonepaisa.portal.dto.process.ProcessOtpDTO;
import com.fonepaisa.portal.dto.process.ReplayPaymentDTO;
import com.fonepaisa.portal.dto.process.RequestReconcileDTO;
import com.fonepaisa.portal.dto.process.SIExecuteRequestDTO;
import com.fonepaisa.portal.dto.process.SubsidyStatusDTO;
import com.fonepaisa.portal.dto.process.UserActivateDTO;
import com.fonepaisa.portal.dto.process.UserDeactivateDTO;
import com.fonepaisa.portal.dto.process.VPADetailsFetchDTO;
import com.fonepaisa.portal.dto.process.AcctConfirmProcessDTO;
import com.fonepaisa.portal.dto.process.AddUserProcessDTO;
import com.fonepaisa.portal.dto.process.ResetUserDTO;
import com.fonepaisa.portal.dto.process.RetryCashoutDTO;
import com.fonepaisa.portal.dto.process.AdviceCreditWalletDTO;
import com.fonepaisa.portal.handler.InquiryHandler;
import com.fonepaisa.portal.handler.ProcessRequestHandler;


@Controller
public class ProcessController {


	Logger log = Logger.getLogger(ProcessController.class);
	@Autowired
	ProcessRequestHandler processRequestHandler;
	
	@RequestMapping(value = ProcessRequestConstants.UPI_QR_CODE_GENERATOR+"{qr_type}", method = RequestMethod.POST)
	public void generateQrCode(@RequestBody QrCodeGeneratorDTO processData, 
			@RequestParam(value = "format", required = false) String format,@PathVariable("qr_type") String qr_type,
			HttpServletRequest request,HttpServletResponse response){
		if(qr_type.equals(URLConstants.STORE_BASED_REQUEST)){
			processData.setQr_type(Constants.STORE_BASED_QR);
		}else if(qr_type.equals(URLConstants.CONSUMER_BASED_REQUEST)){
			processData.setQr_type(Constants.CONSUMER_BASED_QR);
		}else if(qr_type.equals(URLConstants.REFERENCE_BASED_REQUEST)){
			processData.setQr_type(Constants.ATTEMPT_REF_BASED_QR);
		}
		processRequestHandler.process(ProcessRequestConstants.UPI_QR_CODE_GENERATOR,InquiryHandler.INQUIRE,format,processData,request,response);			
		return;
	}
	@RequestMapping(value = ProcessRequestConstants.BANK_ACCOUNT_VERIFY, method = RequestMethod.POST)
	public void verifyAccount(@RequestBody AcctConfirmProcessDTO ioMsg,@RequestParam(value = "format", required = false) String format, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.BANK_ACCOUNT_VERIFY,InquiryHandler.EXECUTE,format,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.BANK_ACCOUNT_DEBIT_CONFIRM+"{event_id}/{bank_id}", method = RequestMethod.POST)
	public void debitConfirm(@RequestBody ConfirmDebitDTO ioMsg,@PathVariable("event_id") String event_id,@PathVariable("bank_id") String bank_id, HttpServletRequest request, HttpServletResponse response){
		ioMsg.setEvent_id(event_id);
		ioMsg.setBank_id(bank_id);
		processRequestHandler.process(ProcessRequestConstants.BANK_ACCOUNT_DEBIT_CONFIRM,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	
	@RequestMapping(value = ProcessRequestConstants.ADVICE_WALLET_DEBIT, method = RequestMethod.POST)
	public void debitConfirm(@RequestBody AdviceDebitWalletDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.ADVICE_WALLET_DEBIT,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.ADVICE_WALLET_CREDIT, method = RequestMethod.POST)
	public void creditConfirm(@RequestBody AdviceCreditWalletDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.ADVICE_WALLET_CREDIT,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.USER_ACTVIATE, method = RequestMethod.POST)
	public void userActivate(@RequestBody UserActivateDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.USER_ACTVIATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.USER_DEACTVIATE, method = RequestMethod.POST)
	public void userDeactivate(@RequestBody UserDeactivateDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.USER_DEACTVIATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.HOST_FILE_DOWNLOAD, method = RequestMethod.POST)
	public void fileDownload(HostFileDownloadDTO ioMsg,@RequestParam(value = "format", required = false) String format,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.HOST_FILE_DOWNLOAD,InquiryHandler.INQUIRE,format,ioMsg,request,response);
	}
	
	@RequestMapping(value = ProcessRequestConstants.MERCHANT_ACTIVATE, method = RequestMethod.POST)
	public void merchantActivate(@RequestBody MerchantActivateDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.MERCHANT_ACTIVATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.MERCHANT_DEACTIVATE, method = RequestMethod.POST)
	public void merchantDeactivate(@RequestBody MerchantDeactivateDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.MERCHANT_DEACTIVATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.REFUND_PAYMENTS, method = RequestMethod.POST)
	public void refundPayments(@RequestBody ProcessPaymentVO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.REFUND_PAYMENTS,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.RESET_USER, method = RequestMethod.POST)
	public void resetUser(@RequestBody ResetUserDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		log.debug(request.getHeader("X-Real-IP"));
		log.debug(request.getAttribute("X-Real-IP"));
		log.debug(request.getHeader("X-FORWARDED-FOR"));
		log.debug(request.getRemoteAddr());
	            
		ioMsg.setX_real_ip(CommonUtil.getClientIp(request));
		processRequestHandler.process(ProcessRequestConstants.RESET_USER,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.CASHOUT_REVERSE, method = RequestMethod.POST)
	public void cashoutReverse(@RequestBody CashoutReversalDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.CASHOUT_REVERSE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
    }
	@RequestMapping(value = ProcessRequestConstants.SI_REQUEST_EXECUTE, method = RequestMethod.POST)
	public void executeSIRequest(@RequestBody SIExecuteRequestDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
	    processRequestHandler.process(ProcessRequestConstants.SI_REQUEST_EXECUTE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.GET_SUBSIDY_STATUS, method = RequestMethod.POST)
	public void getSubsidyStatus(@RequestBody SubsidyStatusDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
        processRequestHandler.process(ProcessRequestConstants.GET_SUBSIDY_STATUS,InquiryHandler.EXECUTE,null,ioMsg, request, response);
    }
	@RequestMapping(value = ProcessRequestConstants.VPA_DETAILS_FETCH, method = RequestMethod.POST)
	public void vpaDetailsFetch(@RequestBody VPADetailsFetchDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
        processRequestHandler.process(ProcessRequestConstants.VPA_DETAILS_FETCH,InquiryHandler.EXECUTE,null,ioMsg, request, response);
    }
	@RequestMapping(value = ProcessRequestConstants.MERCHANT_PAYOUT_BLOCK, method = RequestMethod.POST)
	public void merchantPayoutBlock(@RequestBody MerchantPayoutBlockDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.MERCHANT_PAYOUT_BLOCK,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.MERCHANT_PAYOUT_RELEASE, method = RequestMethod.POST)
	public void merchantPayoutRelease(@RequestBody MerchantPayoutReleaseDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.MERCHANT_PAYOUT_RELEASE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.LEGAL_ENTITY_DATA_FETCH, method = RequestMethod.POST)
	public void getLegalEntityData(@RequestBody LegalEntityDataFetchImpl ioMsg, HttpServletRequest request, HttpServletResponse response){
        processRequestHandler.process(ProcessRequestConstants.LEGAL_ENTITY_DATA_FETCH,InquiryHandler.EXECUTE,null,ioMsg, request, response);
    }
	@RequestMapping(value = ProcessRequestConstants.PG_ATTEMPT_RECONCILE, method = RequestMethod.POST)
	public void reconcilePGAttempt(@RequestBody PgAttemptReconcileDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
        processRequestHandler.process(ProcessRequestConstants.PG_ATTEMPT_RECONCILE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
    }
	@RequestMapping(value = ProcessRequestConstants.BUYER_INV_NOTIF_REMIND, method = RequestMethod.POST)
	public void buyerInvNotifRemind(@RequestBody BuyerNotifRemindDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
        processRequestHandler.process(ProcessRequestConstants.BUYER_INV_NOTIF_REMIND,InquiryHandler.EXECUTE,null,ioMsg, request, response);
    }
	@RequestMapping(value = ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM+"/credit", method = RequestMethod.POST)
	public void paymentConfirm(@RequestBody PGWebhookReqData ioMsg, HttpServletRequest request, HttpServletResponse response){
		ioMsg.setDr_cr_ind(Constants.CR_IND);
        processRequestHandler.process(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM,InquiryHandler.EXECUTE,null,ioMsg, request, response);
    }
	@RequestMapping(value = ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM+"/debit", method = RequestMethod.POST)
	public void paymentRevConfirm(@RequestBody PGWebhookReqData ioMsg, HttpServletRequest request, HttpServletResponse response){
		ioMsg.setDr_cr_ind(Constants.DR_IND);
        processRequestHandler.process(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM,InquiryHandler.EXECUTE,null,ioMsg, request, response);
    }

	@RequestMapping(value = ProcessRequestConstants.ACCOUNT_CASHOUT_CREATE, method = RequestMethod.POST)
	public void cashOutCreate(@RequestBody CashoutCreateProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.ACCOUNT_CASHOUT_CREATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.OTP_REQUEST, method = RequestMethod.POST)
	public void otpRequest(@RequestBody ProcessOtpDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.OTP_REQUEST,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.ACCOUNT_CASHOUT_PROCESS, method = RequestMethod.POST)
	public void cashOutProcess(@RequestBody CashoutAuthenticationProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.ACCOUNT_CASHOUT_PROCESS,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.REQUEST_RECONCILE, method = RequestMethod.POST)
	public void reconcilePGAttempt(@RequestBody RequestReconcileDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
        processRequestHandler.process(ProcessRequestConstants.REQUEST_RECONCILE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
    }
	@RequestMapping(value = ProcessRequestConstants.INV_INSTRUCTION_CREATE, method = RequestMethod.POST)
	public void invInstrCreateProcess(@RequestBody InvoiceInstructionCreateProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INV_INSTRUCTION_CREATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	
	@RequestMapping(value = ProcessRequestConstants.INV_INSTRUCTION_DELETE, method = RequestMethod.POST)
	public void invInstrDeleteProcess(@RequestBody InvoiceInstructionDeleteProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INV_INSTRUCTION_DELETE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	
	@RequestMapping(value = ProcessRequestConstants.INV_INSTRUCTION_CANCEL, method = RequestMethod.POST)
	public void invInstrCancelProcess(@RequestBody InvoiceInstructionCancelProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INV_INSTRUCTION_CANCEL,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	
	@RequestMapping(value = ProcessRequestConstants.INV_INSTRUCTION_MATCH, method = RequestMethod.POST)
	public void invInstrMatchProcess(@RequestBody InvoiceInstructionMatchProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INV_INSTRUCTION_MATCH,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	
	@RequestMapping(value = ProcessRequestConstants.INV_PYMT_INSTRUCTION_CREATE, method = RequestMethod.POST)
	public void invPaymentInstrCreateProcess(@RequestBody InvoicePaymentInstructionDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INV_PYMT_INSTRUCTION_CREATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	
	@RequestMapping(value = ProcessRequestConstants.INV_INSTRUCTION_CREATE_AND_PYMNT_CREATE, method = RequestMethod.POST)
	public void invInstrAndPymntReqCreateProcess(@RequestBody InvoiceInstrAndPymtCreateProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INV_INSTRUCTION_CREATE_AND_PYMNT_CREATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}

	@RequestMapping(value = ProcessRequestConstants.INV_INSTRUCTION_CREATE_AND_MATCH, method = RequestMethod.POST)
	public void invInstrCreateAndMatchProcess(@RequestBody InvoiceInstrCreateAndMatchProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INV_INSTRUCTION_CREATE_AND_MATCH,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}

	@RequestMapping(value = ProcessRequestConstants.INV_PYMT_INSTRUCTION_REVIEW + "{action}", method = RequestMethod.POST)
	public void invPaymentInstrReviewProcess(@RequestBody InvoicePaymentInstructionReviewDTO ioMsg, @PathVariable("action") String action, HttpServletRequest request, HttpServletResponse response){
		ioMsg.setAction(action);
		processRequestHandler.process(ProcessRequestConstants.INV_PYMT_INSTRUCTION_REVIEW,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.INV_AGENT_COLL_INSTR_CREATE , method = RequestMethod.POST)
	public void invAgentCollInstrCreate(@RequestBody InvoiceCollectionInstrCreateDTO ioMsg,  HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INV_AGENT_COLL_INSTR_CREATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.INV_AGENT_COLL_INSTR_REVIEW , method = RequestMethod.POST)
	public void invAgentCollInstrReview(@RequestBody InvoiceAgentCollectionInstructionReviewDTO ioMsg,  HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INV_AGENT_COLL_INSTR_REVIEW,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.BUYER_VA_DATA_FETCH, method = RequestMethod.POST)
	public void buyerVirtualAddrDetailsFetch(@RequestBody BuyerVirtualAddrDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.BUYER_VA_DATA_FETCH,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	
	@RequestMapping(value = ProcessRequestConstants.CLIENT_CONFIG_GENERATE, method = RequestMethod.POST)
	public void generateUploadClientConfig(@RequestBody ClientConfigDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.CLIENT_CONFIG_GENERATE,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	
	@RequestMapping(value = ProcessRequestConstants.REPLAY_PAYMENT, method = RequestMethod.POST)
	public void generateUploadClientConfig(@RequestBody ReplayPaymentDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.REPLAY_PAYMENT,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.ADD_USER, method = RequestMethod.POST)
	public void addUser(@RequestBody AddUserProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.ADD_USER,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
		@RequestMapping(value = ProcessRequestConstants.HOLD_RELEASE_TRAN, method = RequestMethod.POST)
	public void holdOrReleaseTranasaction(@RequestBody HoldTransactionDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		log.debug("process controller");
		processRequestHandler.process(ProcessRequestConstants.HOLD_RELEASE_TRAN,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.INVOICE_GENERATE_HASH, method = RequestMethod.POST)
	public void invoiceGenerateHash(@RequestBody InvoiceGenerateHashDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.INVOICE_GENERATE_HASH,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
	@RequestMapping(value = ProcessRequestConstants.CASHOUT_NEFT_RETRY, method = RequestMethod.POST)
	public void cashoutRetry(@RequestBody CashoutRetryDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.CASHOUT_NEFT_RETRY,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
    	@RequestMapping(value = ProcessRequestConstants.REPEAT_CASHOUT, method = RequestMethod.POST)
	public void repeatCashout(@RequestBody RetryCashoutDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.process(ProcessRequestConstants.REPEAT_CASHOUT,InquiryHandler.EXECUTE,null,ioMsg, request, response);
	}
    
    @RequestMapping(value = ProcessRequestConstants.INVOICE_PAYMENT_INQUIRE, method = RequestMethod.POST)
	public void invoicePaymentInquireProcess(@RequestBody PaymentInquireDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
    	processRequestHandler.process(ProcessRequestConstants.INVOICE_PAYMENT_INQUIRE,InquiryHandler.EXECUTE, null, ioMsg, request, response);
	}
    @RequestMapping(value = ProcessRequestConstants.HOLD_AMOUNT, method = RequestMethod.POST)
	public void holdAmount(@RequestBody HoldAmountDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
    	processRequestHandler.process(ProcessRequestConstants.HOLD_AMOUNT,InquiryHandler.EXECUTE, null, ioMsg, request, response);
	}
    @RequestMapping(value = ProcessRequestConstants.RELEASE_AMOUNT, method = RequestMethod.POST)
	public void releaseAmount(@RequestBody HoldAmountDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
    	processRequestHandler.process(ProcessRequestConstants.RELEASE_AMOUNT,InquiryHandler.EXECUTE, null, ioMsg, request, response);
	}
    @RequestMapping(value = ProcessRequestConstants.CREATE_USER, method = RequestMethod.POST)
	public void createSingleUser(@RequestBody CreateWalletUserDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
    	processRequestHandler.process(ProcessRequestConstants.CREATE_USER,InquiryHandler.EXECUTE, null, ioMsg, request, response);
	}
    @RequestMapping(value = ProcessRequestConstants.E_ACCOUNT_MASTER_TRANSFER, method = RequestMethod.POST)
	public void eAccountMasterTransfer(@RequestBody EAccountMasterTransferReqDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
    	processRequestHandler.process(ProcessRequestConstants.E_ACCOUNT_MASTER_TRANSFER,InquiryHandler.EXECUTE, null, ioMsg, request, response);
	}
    @RequestMapping(value = ProcessRequestConstants.E_ACCOUNT_CASHOT, method = RequestMethod.POST)
	public void eAccountCashout(@RequestBody EAccountCashoutProcessDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
    	processRequestHandler.process(ProcessRequestConstants.E_ACCOUNT_CASHOT,InquiryHandler.EXECUTE, null, ioMsg, request, response);
	}

}

package com.fonepaisa.portal.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.dto.RefTypeDTO;
import com.fonepaisa.portal.dto.common.AttemptDetailDTO;
import com.fonepaisa.portal.dto.inquiry.BatchSessionsDTO;
import com.fonepaisa.portal.dto.inquiry.EAccountTranInquiryDTO;
import com.fonepaisa.portal.dto.inquiry.ConsExpectedFundsListDTO;
import com.fonepaisa.portal.dto.inquiry.SubPartyAgentFetchDTO;
import com.fonepaisa.portal.dto.inquiry.EEBListDTO;
import com.fonepaisa.portal.dto.inquiry.AggMerchantDetailsFetchDTO;
import com.fonepaisa.portal.dto.inquiry.BPIHReversalOrigDataDTO;
import com.fonepaisa.portal.dto.inquiry.EHTListDTO;
import com.fonepaisa.portal.dto.inquiry.EPGErrorDTO;
import com.fonepaisa.portal.dto.inquiry.EPGListDTO;
import com.fonepaisa.portal.dto.inquiry.EnquireFundsDTO;
import com.fonepaisa.portal.dto.inquiry.FPReasonCodeDTO;
import com.fonepaisa.portal.dto.inquiry.HoldReleaseTransactionDTO;
import com.fonepaisa.portal.dto.inquiry.HostFileDataListFetchDTO;
import com.fonepaisa.portal.dto.inquiry.InactiveWalletFetchDTO;
import com.fonepaisa.portal.dto.inquiry.IndividualExpectedFundsListDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountVerifyDTO;
import com.fonepaisa.portal.dto.inquiry.BRLListDTO;
import com.fonepaisa.portal.dto.inquiry.BankAccsListDTO;
import com.fonepaisa.portal.dto.inquiry.InquirePOSListDTO;
import com.fonepaisa.portal.dto.inquiry.InquirePaymentRequestsDTO;
import com.fonepaisa.portal.dto.inquiry.InvoiceListDTO;
import com.fonepaisa.portal.dto.inquiry.LoanApplListDTO;
import com.fonepaisa.portal.dto.inquiry.MerchPgInquireDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantsChargesListDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantsListDTO;
import com.fonepaisa.portal.dto.inquiry.PartyAccountDetailsInqDTO;
import com.fonepaisa.portal.dto.inquiry.SITranInquiryDTO;
import com.fonepaisa.portal.dto.inquiry.SubPartyFetchDTO;
import com.fonepaisa.portal.dto.inquiry.UserInboxInqDTO;
import com.fonepaisa.portal.dto.inquiry.UsersListDTO;
import com.fonepaisa.portal.dto.inquiry.VFTListDTO;
import com.fonepaisa.portal.dto.inquiry.WTDListDTO;
import com.fonepaisa.portal.dto.inquiry.AccountTranInqDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceCollectionInstructionListDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceInstructionListDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoicePymtInstructionListDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.SubPartyInvDetailsFetchDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceCollectionInstrCreateDTO;
import com.fonepaisa.portal.handler.InquiryHandler;

@Controller
public class InquiryController {
	Logger log = Logger.getLogger(InquiryController.class);
	@Autowired
	InquiryHandler inquiryRequestHandler;
	
	@RequestMapping(value = InquireConstants.PAYMENT_REQUESTS+InquiryHandler.INQUIRE, method = RequestMethod.POST)
	public void paymentsInquire(@RequestBody InquirePaymentRequestsDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request, HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.PAYMENT_REQUESTS,InquiryHandler.INQUIRE,format,inquiredData,request,response);
		return;
	}
	@RequestMapping(value = InquireConstants.POS+InquiryHandler.LIST, method = RequestMethod.POST)
	public void posInquireList(@RequestBody InquirePOSListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.POS,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.PG_MERCHANT+InquiryHandler.LIST, method = RequestMethod.POST)
	public void pgMerchantInquireList(@RequestBody MerchPgInquireDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.PG_MERCHANT,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.BANK_ACCOUNTS+InquiryHandler.LIST, method = RequestMethod.POST)
	public void bankAccountsInquire(@RequestBody BankAccsListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.BANK_ACCOUNTS,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.ACCOUNT_TRANSFERS+InquiryHandler.INQUIRE, method = RequestMethod.POST)
	public void accountTransferInquire(@RequestBody InquireAccountTransfersDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.ACCOUNT_TRANSFERS,InquiryHandler.INQUIRE,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.BATCH_SESSIONS+InquiryHandler.INQUIRE, method = RequestMethod.POST)
	public void batchSessionsInquire(@RequestBody BatchSessionsDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.BATCH_SESSIONS,InquiryHandler.INQUIRE,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.ATTEMPT_DETAIL+InquiryHandler.INQUIRE, method = RequestMethod.POST)
	public void attempDetailInquire(@RequestBody AttemptDetailDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.ATTEMPT_DETAIL,InquiryHandler.INQUIRE,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.BRL+InquiryHandler.LIST, method = RequestMethod.POST)
	public void brlDataFetch(@RequestBody BRLListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.BRL,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.USERS+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchUsers(@RequestBody UsersListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.USERS,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.USERS_DOWNLOAD+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchUsersForDw(UsersListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.USERS_DOWNLOAD,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	/*@RequestMapping(value = InquireConstants.BRL_BLOB_DATA+InquiryHandler.LIST, method = RequestMethod.POST)
	public void attempDetailInquire(BRLBlobDataFetchDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.BRL_BLOB_DATA,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}*/
	@RequestMapping(value = InquireConstants.HOST_FILE+InquiryHandler.LIST, method = RequestMethod.POST)
	public void hostFileDataFetch(@RequestBody HostFileDataListFetchDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.HOST_FILE,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.VFT+InquiryHandler.LIST, method = RequestMethod.POST)
	public void vftDataFetch(@RequestBody VFTListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.VFT,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.ACCOUNTS_VERIFY+InquiryHandler.INQUIRE, method = RequestMethod.POST)
	public void inquireAccountVerify(@RequestBody InquireAccountVerifyDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.ACCOUNTS_VERIFY,InquiryHandler.INQUIRE,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.MERCHANTS+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchMerchants(@RequestBody MerchantsListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.MERCHANTS,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.MERCHANTS_DOWNLOAD+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchMerchantsForDw(MerchantsListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.MERCHANTS_DOWNLOAD,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	
	@RequestMapping(value = InquireConstants.WALLET_TRANSATION_DATA+InquiryHandler.LIST, method = RequestMethod.POST)
	public void walletTranList(WTDListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.WALLET_TRANSATION_DATA,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.INACTIVE_WALLET_DATA+InquiryHandler.LIST, method = RequestMethod.POST)
	public void inactiveWalletFetch(InactiveWalletFetchDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.INACTIVE_WALLET_DATA,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.SI_REQUEST_INQUIRE+InquiryHandler.INQUIRE, method = RequestMethod.POST)
	public void fetchSITranDetails(@RequestBody SITranInquiryDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
	    inquiryRequestHandler.process(InquireConstants.SI_REQUEST_INQUIRE,InquiryHandler.LIST,format,inquiredData, request, response);
	    return;
	}
	@RequestMapping(value = InquireConstants.MERCHANTS_CHARGES_DOWNLOAD+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchMerchantsCharge(MerchantsChargesListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.MERCHANTS_CHARGES_DOWNLOAD,InquiryHandler.LIST,format,inquiredData,request,response);			
	}
	@RequestMapping(value = InquireConstants.EXCEPTION_HANDLER_TABLE+InquiryHandler.LIST, method = RequestMethod.POST)
	public void vftDataFetch(@RequestBody EHTListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.EXCEPTION_HANDLER_TABLE,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.AGGREGATOR_MERCHANTS_DETAILS+InquiryHandler.LIST, method = RequestMethod.POST)
	public void dsaMerchantDetailsFetch(@RequestBody AggMerchantDetailsFetchDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.AGGREGATOR_MERCHANTS_DETAILS,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.ENTITY_EOD_BALANCE+InquiryHandler.LIST, method = RequestMethod.POST)
	public void entityEODBalListFect(@RequestBody EEBListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.ENTITY_EOD_BALANCE,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.PAYOUT_REVERSAL_DATA+InquiryHandler.LIST, method = RequestMethod.POST)
	public void payoutReversalData(@RequestBody BPIHReversalOrigDataDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.PAYOUT_REVERSAL_DATA,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.USER_INBOX+InquiryHandler.LIST, method = RequestMethod.POST)
	public void payoutReversalData(@RequestBody UserInboxInqDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request
			,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.USER_INBOX,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.EPG_ID_LIST+InquiryHandler.LIST, method = RequestMethod.POST)
	public void epgidFetch(@RequestBody EPGListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.EPG_ID_LIST,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.FP_REASON_CODE+InquiryHandler.LIST, method = RequestMethod.POST)
	public void FPReasonCodeFetch(@RequestBody FPReasonCodeDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.FP_REASON_CODE,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.EPG_ERROR_MAPPING+InquiryHandler.LIST, method = RequestMethod.POST)
	public void EPGMesaageFetch(@RequestBody EPGErrorDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.EPG_ERROR_MAPPING,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = InquireConstants.INVOICE+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchInvoices(@RequestBody InvoiceListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.INVOICE,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.INVOICE_INSTR+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchInvoiceInstruction(@RequestBody InvoiceInstructionListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.INVOICE_INSTR,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.SUB_PARTY+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchSubParties(@RequestBody SubPartyFetchDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.SUB_PARTY,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.INVOICE_PYMT_INSTR+InquiryHandler.LIST, method = RequestMethod.POST)
    public void fetchInvoicePaymentInstructions(@RequestBody InvoicePymtInstructionListDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.INVOICE_PYMT_INSTR,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.REFTYPE+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchReferenceCode(@RequestBody RefTypeDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.REFTYPE,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.PARTY_ACCOUNT_DETAILS+InquiryHandler.LIST, method = RequestMethod.POST)
	public void partyAccountDetailsFetch(@RequestBody PartyAccountDetailsInqDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.PARTY_ACCOUNT_DETAILS,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.SUB_PARTY_AGENT_FETCH + InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchAuthorizedAgentsForSubParty(@RequestBody SubPartyAgentFetchDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.SUB_PARTY_AGENT_FETCH,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.SUB_PARTY_PENDING_INVOICE + InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchSubPartyPendingInv(@RequestBody SubPartyInvDetailsFetchDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.SUB_PARTY_PENDING_INVOICE,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.UNSETTLED_TRANSACTION+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchUnsettledTransaction(@RequestBody HoldReleaseTransactionDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.UNSETTLED_TRANSACTION,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = {InquireConstants.FUNDS_TRANSFER_ENQUIRY+InquiryHandler.LIST,InquireConstants.FUNDS_ENQUIRY}, method = RequestMethod.POST)
	public void enquireFundsTransfer(@RequestBody EnquireFundsDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.FUNDS_TRANSFER_ENQUIRY,InquiryHandler.LIST,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.FUNDS_TRANSFER_ACCT_STATEMENT+InquiryHandler.LIST, method = RequestMethod.POST)
	public void fetchAPWalletDetails(@RequestBody AccountTranInqDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.FUNDS_TRANSFER_ACCT_STATEMENT,InquiryHandler.LIST,format,inquiredData,request,response);
	}

	@RequestMapping(value = InquireConstants.LOAN_REQ+InquiryHandler.LIST, method = RequestMethod.POST)
	public void loanReq(@RequestBody LoanApplListDTO loanApplData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.LOAN_REQ,InquiryHandler.LIST,format,loanApplData,request,response);
	}
	@RequestMapping(value = InquireConstants.EACCOUNT_FUNDS_TRAN_INQUIRY+InquiryHandler.INQUIRE, method = RequestMethod.POST)
	public void fetchEAccountDetails(@RequestBody EAccountTranInquiryDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.EACCOUNT_FUNDS_TRAN_INQUIRY,InquiryHandler.INQUIRE,format,inquiredData,request,response);
	}
	@RequestMapping(value = InquireConstants.CONSOLIDATE_EXPECTED_FUNDS+InquiryHandler.LIST, method = RequestMethod.POST)
	public void consolidatedExpectedFunds(@RequestBody ConsExpectedFundsListDTO consExpectedDTO,
		@RequestParam(value = "format",required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.CONSOLIDATE_EXPECTED_FUNDS,InquiryHandler.LIST,format,consExpectedDTO,request,response);
	}
	@RequestMapping(value = InquireConstants.INDIVIDUAL_EXPECTED_FUNDS+InquiryHandler.LIST, method = RequestMethod.POST)
	public void individualExpectedFunds(@RequestBody IndividualExpectedFundsListDTO indivExpectedDTO, 
		@RequestParam(value = "format",required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.INDIVIDUAL_EXPECTED_FUNDS,InquiryHandler.LIST,format,indivExpectedDTO,request,response);
	}
	@RequestMapping(value = InquireConstants.INVOICE_COLLECTION_INSTR+InquiryHandler.LIST, method = RequestMethod.POST)
	public void invoiceCollectionInstrFetch(@RequestBody InvoiceCollectionInstructionListDTO invCollInstrList, 
		@RequestParam(value = "format",required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.process(InquireConstants.INVOICE_COLLECTION_INSTR,InquiryHandler.LIST,format,invCollInstrList,request,response);
	}
	
}


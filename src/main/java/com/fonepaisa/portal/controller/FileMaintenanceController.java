package com.fonepaisa.portal.controller;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.dto.process.CalendarDTO;
import com.fonepaisa.portal.dto.process.ExceptionHandlerDTO;
import com.fonepaisa.portal.dto.process.FeeMasterDetailsMaintainanceDTO;
import com.fonepaisa.portal.dto.process.FetchPasswordPolicyDTO;
import com.fonepaisa.portal.dto.process.FetchWalletDetailsDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceMaintainanceDTO;
import com.fonepaisa.portal.dto.process.invoice.MerchMaintainanceDTO;
import com.fonepaisa.portal.dto.process.invoice.PartyMaintainanceDTO;
import com.fonepaisa.portal.dto.process.KeyEncryptionDTO;
import com.fonepaisa.portal.dto.process.LoanApplicationReqDTO;
import com.fonepaisa.portal.dto.process.MerchantStoreMaintainanceDTO;
import com.fonepaisa.portal.dto.process.PGMerchantMaintainanceDTO;
import com.fonepaisa.portal.dto.process.ProcessPosDTO;
import com.fonepaisa.portal.dto.process.UserInboxHandlerDTO;
import com.fonepaisa.portal.handler.FileMaintenanceHandler;
import com.fonepaisa.portal.dto.process.FetchNotifTemplateDetailsDTO;

@Controller
public class FileMaintenanceController {
	Logger log = Logger.getLogger(FileMaintenanceController.class);
	@Autowired
	FileMaintenanceHandler fileMaintenanceHandler;
	@RequestMapping(value = FileMaintenanceConstants.POS+"{action}", method = RequestMethod.POST)
	public @ResponseBody ProcessPosDTO posMaintenance(@RequestBody ProcessPosDTO processPos, @PathVariable("action") String action ,HttpServletRequest request){
		log.info("requested data "+processPos.toString());
		return  (ProcessPosDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.POS,action,processPos,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.MERCHANT_PG+"{action}", method = RequestMethod.POST)
	public @ResponseBody PGMerchantMaintainanceDTO merchantPGMaintenance(@RequestBody PGMerchantMaintainanceDTO processMerchantPg, @PathVariable("action") String action ,HttpServletRequest request){
		log.info("requested data "+processMerchantPg.toString());
		return  (PGMerchantMaintainanceDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.MERCHANT_PG,action,processMerchantPg,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.WALLET_DETAILS+"{action}", method = RequestMethod.POST)
	public @ResponseBody FetchWalletDetailsDTO walletDetailsfetch(@RequestBody FetchWalletDetailsDTO walletDetails, @PathVariable("action") String action ,HttpServletRequest request){
		log.info("requested data "+walletDetails.toString());
		return  (FetchWalletDetailsDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.WALLET_DETAILS,action,walletDetails,request);		
	}
	
	@RequestMapping(value = FileMaintenanceConstants.NOTIF_TEMPLATE_DETAILS+"{action}", method = RequestMethod.POST)
	public @ResponseBody FetchNotifTemplateDetailsDTO notifTemplateFetch(@RequestBody FetchNotifTemplateDetailsDTO notifTemplateDetails, @PathVariable("action") String action ,HttpServletRequest request){
		log.info("requested data "+notifTemplateDetails.toString());
		return  (FetchNotifTemplateDetailsDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.NOTIF_TEMPLATE_DETAILS,action,notifTemplateDetails,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.FEE_MASTER_DETAILS+"{action}", method = RequestMethod.POST)
	public @ResponseBody FeeMasterDetailsMaintainanceDTO feeMasterDetailsProcess(@RequestBody FeeMasterDetailsMaintainanceDTO feeReqDetails, @PathVariable("action") String action ,HttpServletRequest request){
		log.info("requested data "+feeReqDetails.toString());
		return  (FeeMasterDetailsMaintainanceDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.FEE_MASTER_DETAILS,action,feeReqDetails,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.PASSWORD_POLICY+"{action}", method = RequestMethod.POST)
	public @ResponseBody FetchPasswordPolicyDTO fetchPasswordPolicy(@RequestBody FetchPasswordPolicyDTO passwordPolicy, @PathVariable("action") String action ,HttpServletRequest request){
		log.info("requested data "+passwordPolicy.toString());
		return  (FetchPasswordPolicyDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.PASSWORD_POLICY,action,passwordPolicy,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.MERCHANT_STORE+"{action}", method = RequestMethod.POST)
	public @ResponseBody MerchantStoreMaintainanceDTO merchantStoreMaintenance(@RequestBody MerchantStoreMaintainanceDTO merchantStoreMaintainance, @PathVariable("action") String action ,HttpServletRequest request){
		return  (MerchantStoreMaintainanceDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.MERCHANT_STORE,action,merchantStoreMaintainance,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.EXCEPTION_HANDLER+"{action}", method = RequestMethod.POST)
	public @ResponseBody ExceptionHandlerDTO excpHandlerProcess(@RequestBody ExceptionHandlerDTO excpHandlerDTO, @PathVariable("action") String action ,HttpServletRequest request){
		return  (ExceptionHandlerDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.EXCEPTION_HANDLER,action,excpHandlerDTO,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.KEY_ENCRYPTION+"{action}", method = RequestMethod.POST)
	public @ResponseBody KeyEncryptionDTO keyEncryptionProcess(@RequestBody KeyEncryptionDTO keyEncryptionDTO, @PathVariable("action") String action ,HttpServletRequest request){
		return  (KeyEncryptionDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.KEY_ENCRYPTION,action,keyEncryptionDTO,request);		
	}
	@RequestMapping(value = InquireConstants.USER_INBOX+"{action}", method = RequestMethod.POST)
	public @ResponseBody UserInboxHandlerDTO userInbox(@RequestBody UserInboxHandlerDTO userInboxHandlerDTO, @PathVariable("action") String action ,HttpServletRequest request){
		return  (UserInboxHandlerDTO) fileMaintenanceHandler.process(InquireConstants.USER_INBOX,action,userInboxHandlerDTO,request);
	}
	
	@RequestMapping(value = FileMaintenanceConstants.INVOICE+"{action}", method = RequestMethod.POST)
	public @ResponseBody InvoiceMaintainanceDTO invoiceMaintainance(@RequestBody InvoiceMaintainanceDTO invoiceMaintainanceDTO, @PathVariable("action") String action ,HttpServletRequest request){
		return  (InvoiceMaintainanceDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.INVOICE,action,invoiceMaintainanceDTO,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.PARTY+"{action}", method = RequestMethod.POST)
	public @ResponseBody PartyMaintainanceDTO partyMaintainance(@RequestBody PartyMaintainanceDTO partyMaintainanceDTO, @PathVariable("action") String action ,HttpServletRequest request){
		return  (PartyMaintainanceDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.PARTY,action,partyMaintainanceDTO,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.SELLER_ONBOARD+"{action}", method = RequestMethod.POST)
	public @ResponseBody MerchMaintainanceDTO merchMaintainance(@RequestBody MerchMaintainanceDTO merchMaintainanceDTO, @PathVariable("action") String action ,HttpServletRequest request){
		return  (MerchMaintainanceDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.SELLER_ONBOARD,action,merchMaintainanceDTO,request);		
	}
	@RequestMapping(value = FileMaintenanceConstants.LOAN_REQ+"{action}", method = RequestMethod.POST)
	public @ResponseBody LoanApplicationReqDTO loanApplicationReqMaintainance(@RequestBody LoanApplicationReqDTO loanApplicationReqdto, @PathVariable("action") String action ,HttpServletRequest request){
		return  (LoanApplicationReqDTO) fileMaintenanceHandler.process(FileMaintenanceConstants.LOAN_REQ,action,loanApplicationReqdto,request);		
	}
}

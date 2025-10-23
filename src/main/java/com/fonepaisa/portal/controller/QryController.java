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

import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.QryConstants;
import com.fonepaisa.portal.dto.inquiry.AppMetaDTO;
import com.fonepaisa.portal.dto.inquiry.CheckBpiStatusDTO;
import com.fonepaisa.portal.dto.inquiry.EAccountBalanceDTO;
import com.fonepaisa.portal.dto.inquiry.FileMetaDTO;
import com.fonepaisa.portal.dto.inquiry.APAccountBalanceDTO;
import com.fonepaisa.portal.dto.inquiry.SubsidyInfoQryDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceInstrCollectionFetchDTO;
import com.fonepaisa.portal.handler.InquiryHandler;
import com.fonepaisa.portal.handler.QryHandler;

@Controller
public class QryController {
	Logger log = Logger.getLogger(QryController.class);
	@Autowired
	QryHandler qryHandler;
	
	@RequestMapping(value = QryConstants.SUBSIDY_INFO+QryHandler.QRY, method = RequestMethod.POST)
	public void fetchSubsidyInfo(@RequestBody SubsidyInfoQryDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		qryHandler.fetch(QryConstants.SUBSIDY_INFO,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = QryConstants.UPL_CLNT_META_INFO+QryHandler.QRY, method = RequestMethod.POST)
	public void fetchUploadClientInfo(@RequestBody AppMetaDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		qryHandler.fetch(QryConstants.UPL_CLNT_META_INFO,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = QryConstants.UPLOAD_FILE_INFO+QryHandler.QRY, method = RequestMethod.POST)
	public void fetchFileMetaInfo(@RequestBody FileMetaDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		qryHandler.fetch(QryConstants.UPLOAD_FILE_INFO,format,inquiredData,request,response);			
		return;
	}
	@RequestMapping(value = QryConstants.CHECK_BPI_STATUS+QryHandler.QRY, method = RequestMethod.POST)
	public void checkBpiStatus(@RequestBody CheckBpiStatusDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		log.debug("process controller");
		qryHandler.fetch(QryConstants.CHECK_BPI_STATUS,format,inquiredData,request,response);
	}
	@RequestMapping(value = QryConstants.AP_WALLET_BALANCE, method = RequestMethod.POST)
	public void getWalletBal(@RequestBody APAccountBalanceDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		log.debug("process controller");
		qryHandler.fetch(QryConstants.AP_WALLET_BALANCE,format,inquiredData,request,response);
	}
	@RequestMapping(value = QryConstants.E_ACCOUNT_BALANCE_INQUIRY, method = RequestMethod.POST)
	public void getEAccountBal(@RequestBody EAccountBalanceDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		log.debug("process controller");
		qryHandler.fetch(QryConstants.E_ACCOUNT_BALANCE_INQUIRY,format,inquiredData,request,response);
	}
	@RequestMapping(value = QryConstants.FETCH_INV_INSTR_COLLECT_DATA, method = RequestMethod.POST)
	public void getEAccountBal(@RequestBody InvoiceInstrCollectionFetchDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		log.debug("process controller");
		qryHandler.fetch(QryConstants.FETCH_INV_INSTR_COLLECT_DATA,format,inquiredData,request,response);
	}
}

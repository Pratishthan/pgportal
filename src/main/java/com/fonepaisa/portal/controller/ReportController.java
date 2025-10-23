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
import com.fonepaisa.portal.common.ReportConstants;
import com.fonepaisa.portal.dto.common.AttemptDetailDTO;
import com.fonepaisa.portal.dto.inquiry.BatchSessionsDTO;
import com.fonepaisa.portal.dto.inquiry.EEBListDTO;
import com.fonepaisa.portal.dto.inquiry.AggMerchantDetailsFetchDTO;
import com.fonepaisa.portal.dto.inquiry.BPIHReversalOrigDataDTO;
import com.fonepaisa.portal.dto.inquiry.EHTListDTO;
import com.fonepaisa.portal.dto.inquiry.EPGErrorDTO;
import com.fonepaisa.portal.dto.inquiry.EPGListDTO;
import com.fonepaisa.portal.dto.inquiry.FPReasonCodeDTO;
import com.fonepaisa.portal.dto.inquiry.HostFileDataListFetchDTO;
import com.fonepaisa.portal.dto.inquiry.InactiveWalletFetchDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountVerifyDTO;
import com.fonepaisa.portal.dto.inquiry.BRLListDTO;
import com.fonepaisa.portal.dto.inquiry.BankAccsListDTO;
import com.fonepaisa.portal.dto.inquiry.InquirePOSListDTO;
import com.fonepaisa.portal.dto.inquiry.InquirePaymentRequestsDTO;
import com.fonepaisa.portal.dto.inquiry.MerchPgInquireDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantsChargesListDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantsListDTO;
import com.fonepaisa.portal.dto.inquiry.SITranInquiryDTO;
import com.fonepaisa.portal.dto.inquiry.UserInboxInqDTO;
import com.fonepaisa.portal.dto.inquiry.UsersListDTO;
import com.fonepaisa.portal.dto.inquiry.VFTListDTO;
import com.fonepaisa.portal.dto.inquiry.WTDListDTO;
import com.fonepaisa.portal.dto.rpt.RptPaymentRequestDTO;
import com.fonepaisa.portal.handler.InquiryHandler;
import com.fonepaisa.portal.handler.ReportHandler;

@Controller
public class ReportController {
	Logger log = Logger.getLogger(ReportController.class);
	@Autowired
	ReportHandler reportHandler;
	
	@RequestMapping(value = ReportConstants.MERCHANT_PEND_PMT_REQUESTS, method = RequestMethod.POST)
	public void paymentsInquire(@RequestBody RptPaymentRequestDTO rptData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request, HttpServletResponse response){
		reportHandler.fetch(ReportConstants.MERCHANT_PEND_PMT_REQUESTS, format, rptData, request, response);
		return;
	}
	
}
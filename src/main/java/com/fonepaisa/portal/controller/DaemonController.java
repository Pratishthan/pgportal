package com.fonepaisa.portal.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceMatchDTO;
import com.fonepaisa.portal.dto.process.CashoutNotifReqDTO;
import com.fonepaisa.portal.dto.process.CashoutReversalReqDTO;
import com.fonepaisa.portal.handler.DaemonHandler;

@Controller
public class DaemonController {
	Logger log = Logger.getLogger(DaemonController.class);
	@Autowired
	DaemonHandler daemonHandler;
	
	
	@RequestMapping(value = BatchConstants.ACCOUNTS_CASHOUT_REVERSAL, method = RequestMethod.POST)
	public void cashOutReversal(@RequestBody CashoutReversalReqDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		daemonHandler.process(BatchConstants.ACCOUNTS_CASHOUT_REVERSAL,ioMsg, request, response);
	}
	@RequestMapping(value = BatchConstants.ACCOUNTS_CASHOUT_NOTIFY, method = RequestMethod.POST)
	public void cashOutNotify(@RequestBody CashoutNotifReqDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		daemonHandler.process(BatchConstants.ACCOUNTS_CASHOUT_NOTIFY,ioMsg, request, response);
	}
	
	/*@RequestMapping(value = BatchConstants.INV_INSTRUCTION_MATCH_BATCH, method = RequestMethod.POST)
	public void invoiceMatch(@RequestBody InvoiceMatchDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		daemonHandler.process(BatchConstants.INV_INSTRUCTION_MATCH_BATCH,ioMsg, request, response);
	}*/
	
}

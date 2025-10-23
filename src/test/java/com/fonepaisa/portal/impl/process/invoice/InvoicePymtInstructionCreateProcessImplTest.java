package com.fonepaisa.portal.impl.process.invoice;

import java.math.BigDecimal;
import java.util.ArrayList;

import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.invoice.InvoicePaymentInstructionTable;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionVO;
import com.fonepaisa.portal.exception.PortalException;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class InvoicePymtInstructionCreateProcessImplTest {
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;
			
	/*@Test
	@Rollback(false)
	public void testInvoiceCreate() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		System.out.println("--------------------");
		
		InvoicePaymentInstructionDTO req = new InvoicePaymentInstructionDTO();
		req.setId("A674");
		req.setInstn_id("A674");
		req.setDevice_id("7");
		req.setFmt_user_id("agent");
		req.setUser_id("5210000000");
		
		InvoicePaymentInstructionVO pymt_instr_data = new InvoicePaymentInstructionVO();
		pymt_instr_data.setInstr_date("2018-10-16");
		pymt_instr_data.setInstr_amt(new BigDecimal(1000.00));
		pymt_instr_data.setInstr_type(InvoiceConstants.PYMT_INSTR_TYPE_OSS);
		pymt_instr_data.setPymt_mode(InvoiceConstants.PYMT_MODE_OSS_CHEQUE);
		pymt_instr_data.setExt_instr_ref("Cheque No 123456. drawn on bank ICICI. IFSC: ICIC0000552");
		pymt_instr_data.setAgent_id("agent");
		pymt_instr_data.setRemarks("some remarks go here");
		
		req.setSeller_instn_id("A674");
		req.setBuyer_instn_id("A675");
		req.setPymt_instr_data(pymt_instr_data);
		
		try {
			InvoicePaymentInstructionUtil.validateInvPymtInstrCreateData(portalSession, req);
			InvoicePaymentInstructionUtil.createPymtInstruction(portalSession, req);
		} catch (PortalException e) {
			e.printStackTrace();
		}
	}*/
	
	/*
	@Test
	public void testInvoicePymtInstrList() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		System.out.println("--------------------");
		
		InvoicePymtInstructionListDTO req = new InvoicePymtInstructionListDTO();
		req.setId("A674");
		req.setInstn_id("A674");
		req.setDevice_id("7");
		req.setFmt_user_id("agent");
		req.setUser_id("5210000000");
		
		req.setSeller_instn_id("A674");
		req.setBuyer_instn_id("A675");
		req.setInstr_from_date("2018-10-18");
		req.setInstr_end_date("2018-10-18");
		//req.setInstr_id("3000000000");
		//req.setInstr_id("");
		req.setInstr_status("all");
		req.setInstr_type("OSS");
		req.setPymt_mode("S");
		req.setAgent_id("agent");
		
		try {
			InvoicePaymentInstructionUtil.validateFetchReq(portalSession, req);
			ArrayList<InvoicePaymentInstructionTable> invoicePymtInstrTableReqs = InvoicePaymentInstructionUtil.fetchInvPymtInstrList(portalSession, req, InquireConstants.MAX_RECORDS_FETCH);
			System.out.println("RESPONSE ------> size : " + invoicePymtInstrTableReqs.size());
			ArrayList<InvoicePymtInstructionListVO> invPymtInstrVOArr = InvoicePaymentInstructionUtil.mapInvPymtInstrTblArrayToInvPymtInstrVOArray(portalSession, invoicePymtInstrTableReqs,
					Constants.DATE_REQ_FORMAT);
		} catch (PortalException e) {
			e.printStackTrace();
		}
	}*/
}
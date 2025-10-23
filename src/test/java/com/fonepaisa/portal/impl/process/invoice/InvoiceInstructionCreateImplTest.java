package com.fonepaisa.portal.impl.process.invoice;

import java.math.BigDecimal;
import java.util.ArrayList;

import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Before;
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
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceTableUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.InvoiceTable;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceMatchDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionCreateProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionVO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.inquiry.invoice.InvoiceListImpl;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class InvoiceInstructionCreateImplTest {
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;

	//@Autowired
	//AATMAUtil aatmaUtil;

	@Before
	public void init (){
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
	}
	
	private static final String INVOICE_ID = "INV0058";
			
	@Test
	@Rollback(false)
	public void testInvoiceCreate() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		System.out.println("--------------------");
		
		CommonRequestDTO req = new CommonRequestDTO();
		req.setId("A674");
		req.setInstn_id("A674");
		req.setDevice_id("7");
		req.setFmt_user_id("agent1");
		req.setUser_id("agent1");
		
		BigDecimal invAmt = new BigDecimal(100.00);
		
		InvoiceVO invData = new InvoiceVO();
		invData.setSeller_instn_id("A674");
		invData.setBuyer_instn_id("A675");
		invData.setInv_id(INVOICE_ID);
		invData.setInv_date("2018-10-06");
		invData.setTax_amt1(new BigDecimal(0));
		invData.setTax_amt2(new BigDecimal(0));
		invData.setTds_amt(new BigDecimal(0));
		invData.setInv_amt(invAmt);
		invData.setTotal_inv_amt(invAmt);
		invData.setDue_date("2018-10-30");
		invData.setRemarks("new invoice");
		invData.setInv_item_details("");
		
		try {
			InvoiceTableUtil.validateInvCreateData(invData, req, portalSession);
			InvoiceTableUtil.createInvData(invData, portalSession, req);
		} catch (PortalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	@Test
	@Rollback(false)
	public void testInvoiceModify() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		System.out.println("--------------------");
		
		CommonRequestDTO req = new CommonRequestDTO();
		req.setId("A674");
		req.setInstn_id("A674");
		req.setDevice_id("7");
		req.setFmt_user_id("agent1");
		req.setUser_id("agent1");
		
		BigDecimal invAmt = new BigDecimal(500.00);
		
		InvoiceVO invData = new InvoiceVO();
		invData.setSeller_instn_id("A674");
		invData.setBuyer_instn_id("A675");
		invData.setInv_id(INVOICE_ID);
		invData.setInv_date("2018-10-06");
		invData.setTax_amt1(new BigDecimal(0));
		invData.setTax_amt2(new BigDecimal(0));
		invData.setTds_amt(new BigDecimal(0));
		invData.setInv_amt(invAmt);
		invData.setTotal_inv_amt(invAmt);
		invData.setDue_date("2018-10-30");
		invData.setRemarks("modified invoice");
		invData.setInv_item_details("");
		
		try {
			InvoiceTableUtil.ModifyInvData(invData, portalSession, req);
		} catch (PortalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	@Test
	@Rollback(false)
	public void testInvoiceList() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		System.out.println("--------------------");
		
		CommonRequestDTO req = new CommonRequestDTO();
		req.setId("A674");
		req.setInstn_id("A674");
		req.setDevice_id("7");
		req.setFmt_user_id("agent1");
		req.setUser_id("agent1");
		
		BigDecimal invAmt = new BigDecimal(500.00);
		
		InvoiceVO invData = new InvoiceVO();
		invData.setSeller_instn_id("A674");
		invData.setBuyer_instn_id("A675");
		invData.setInv_id(INVOICE_ID);
		invData.setInv_date("2018-10-06");
		invData.setTax_amt1(new BigDecimal(0));
		invData.setTax_amt2(new BigDecimal(0));
		invData.setTds_amt(new BigDecimal(0));
		invData.setInv_amt(invAmt);
		invData.setTotal_inv_amt(invAmt);
		invData.setDue_date("2018-10-30");
		invData.setRemarks("modified invoice");
		invData.setInv_item_details("");
		
		try {
		String sellerInstnId = "A674";
		String buyerInstnId = "A675";
		String buyer_party_id  = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, buyerInstnId).getParty_id();
		String seller_party_id = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, sellerInstnId).getParty_id();
		String invState = "unpaid";
		String invFromDate = "2018-10-01";
		String invEndDate = "2018-10-07";
		
		Integer last_index = 0;
		
		/*ArrayList<InvoiceTable> invoiceTableReqs =  (ArrayList<InvoiceTable>) InvoiceTableUtil.fetchInvoices(portalSession,
				buyer_party_id, seller_party_id, InvoiceListImpl.fetchStatusListOnInvState(invState), 
				invFromDate, invEndDate,null,null ,last_index,Constants.NUMBER_OF_RECORD);
		
		System.out.println("invoiceTableReqs : " + invoiceTableReqs + ", no of records : " + invoiceTableReqs.size());*/
		
		} catch (PortalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	@Test
	@Rollback(false)
	public void testInstrCreate() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		System.out.println("--------------------");
		
		BigDecimal instrAmt = new BigDecimal(100.00);
		
		portalSession.storeObject(InvoiceInstructionUtil.TOT_INSTR_AMT, instrAmt);
		portalSession.storeObject(InvoiceInstructionUtil.EXECUTE_FLG, "Y");
		
		portalSession.storeObject(InvoiceInstructionUtil.TRAN_ID, "T000000000000146");
		portalSession.storeObject(InvoiceInstructionUtil.PART_TRAN_ID, Integer.parseInt(String.valueOf(50)));
		portalSession.storeObject(InvoiceInstructionUtil.TRAN_DATE, "2018-10-07");
		
		InvoiceInstructionCreateProcessDTO req = new InvoiceInstructionCreateProcessDTO();
		req.setId("A674");
		req.setInstn_id("A674");
		req.setDevice_id("7");
		req.setFmt_user_id("agent1");
		req.setUser_id("agent1");
		
		req.setSeller_instn_id("A674");
		req.setBuyer_instn_id("A675");
		req.setInstr_date("2018-10-07");
		req.setRemarks("");
		//req.setExecute_flg("Y");
		
		InvoiceInstructionVO data1 = new InvoiceInstructionVO();
		data1.setInvoice_id(INVOICE_ID);
		data1.setInstr_amt(instrAmt);
		data1.setRemarks("");
		//data1.setIs_final_pymt("N");
		
		/*InvoiceInstructionData data2 = new InvoiceInstructionData();
		data2.setInvoice_id("INV035");
		data2.setInstr_amt(instrAmt);
		data2.setRemarks("");
		data2.setIs_final_pymt("N");*/
		
		ArrayList<InvoiceInstructionVO> instr_data = new ArrayList<InvoiceInstructionVO>();
		instr_data.add(data1);
		//instr_data.add(data2);
		req.setInstr_data(instr_data);
		
		try {
			InvoiceInstructionUtil.createInstruction(portalSession, req, req);
			System.out.println("Instruction ID : " + req.getInstr_id());
		} catch (PortalException e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void testInvInstrMatch() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		InvoiceMatchDTO req = new InvoiceMatchDTO();
		
		System.out.println("--------------------");
		
		try {
			InvoiceInstructionUtil.fetchInvInstrForMatch(portalSession, req);
		} catch (PortalException e) {
			e.printStackTrace();
		}
	}
	
}
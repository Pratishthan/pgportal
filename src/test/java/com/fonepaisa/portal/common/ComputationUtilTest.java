package com.fonepaisa.portal.common;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Hashtable;

import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.db.core.IEC;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.ComputationSetupVO;
import com.fonepaisa.portal.vo.ComputationVO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class ComputationUtilTest {
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;


	@Before
	public void init (){
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
	}

	@Test
	public void testChargeCodeForEvent() throws JsonProcessingException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		IEC iec=ComputationUtil.fetchComputeCodeForEvent(portalSession, "CASHOUT", "M0001");
		if (CommonUtil.isSet(iec.getChrg_code())){
			ObjectMapper mapper = new ObjectMapper();
			System.out.println(mapper.writeValueAsString(iec));
		}
		else {
			fail("Record not found");
		}

	}

	@Test
	public void testComputationDetail(){
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		ComputationSetupVO setup;
		try {
			setup = ComputationUtil.fetchComputationDetail(portalSession, "CASHOUT", "M0001",null, true);
			ObjectMapper mapper = new ObjectMapper();
			try {
				System.out.println("OUTPUT--->"+mapper.writeValueAsString(setup));
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				fail("Unable to deserialize");
			}


		} catch (PortalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Test
	public void testComputeAmount(){
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		ComputationSetupVO setup;
		try {
			setup = ComputationUtil.fetchComputationDetail(portalSession, "CASHOUT", "M0001",null, true);
			ObjectMapper mapper = new ObjectMapper();
			try {
				System.out.println("OUTPUT--->"+mapper.writeValueAsString(setup));
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				fail("Unable to deserialize");
			}
			ComputationVO computationVo= new ComputationVO();
			computationVo.setAmount(new BigDecimal(100.00));
			computationVo=ComputationUtil.computeAmount(portalSession, setup,computationVo );
			try {
				System.out.println("OUTPUT--->"+mapper.writeValueAsString(computationVo));
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				fail("Unable to deserialize");
			}

		} catch (PortalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}
	public static void compute(PortalSession portalSession,String note, String eventId, String instnId, Date date, boolean tax, ComputationVO computationVo){
		ComputationSetupVO setup;
		try {
			ObjectMapper mapper = new ObjectMapper();
			if (date != null){
			System.out.println("INPUT: ["+note+"]:"+eventId+","+instnId+","+date.toString()+","+tax);
			}
			else {
				System.out.println("INPUT: ["+note+"]:"+eventId+","+instnId+",null,"+tax);
			}
			try {
				System.out.println("INPUT: ["+note+"]:"+mapper.writeValueAsString(computationVo));
			} catch (JsonProcessingException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			setup = ComputationUtil.fetchComputationDetail(portalSession, eventId, instnId,date,tax);
			
			try {
				System.out.println("SETUP: ["+note+"]:"+mapper.writeValueAsString(setup));
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				fail("Unable to deserialize");
			}

			computationVo=ComputationUtil.computeAmount(portalSession, setup,computationVo );
			
			System.out.println("COMPUTED AMOUNT: ["+note+"]:"+computationVo.getCompAmt().doubleValue()+"---"+computationVo.getTaxAmt().doubleValue()+"----"+computationVo.getTotalAmt().doubleValue());
			

		} catch (PortalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}
	public static void compute(PortalSession portalSession,String note, String eventId, String instnId, Date date, boolean tax, BigDecimal amt){
		ComputationVO computationVo= new ComputationVO();
		computationVo.setAmount(amt);
		compute(portalSession,note, eventId,instnId,date,tax, computationVo);
	}
	public static void compute(PortalSession portalSession,String note, String eventId, String instnId, Date date, boolean tax, BigDecimal amt,String sofDmn1,String sofDmn2){
		ComputationVO computationVo= new ComputationVO();
		computationVo.setAmount(amt);
		computationVo.setSofDmn1(sofDmn1);
		computationVo.setSofDmn2(sofDmn2);
		compute(portalSession,note, eventId,instnId,date,tax, computationVo);
	}
	@Test
	public void testCompute(){
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		ComputationUtilTest.compute(portalSession, "Cashout with Tax", "CASHOUT","M0001",null, true,new BigDecimal(100.0));
		ComputationUtilTest.compute(portalSession, "Cashout without Tax", "CASHOUT","M0001",null, false,new BigDecimal(100.0));
		ComputationUtilTest.compute(portalSession, "Cashout without Tax,Round Off", "CASHOUT","M0001",null, false,new BigDecimal(105.10));
		ComputationUtilTest.compute(portalSession, "Cashout with Tax,Round Off", "CASHOUT","M0001",null, true,new BigDecimal(105.10));
		ComputationUtilTest.compute(portalSession, "Cashout with Tax,Round Off", "CASHOUT","M0001",null, true,new BigDecimal(11105.10),"DC",null);
	}

	


}


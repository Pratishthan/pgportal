package com.fonepaisa.portal.common;

import static org.junit.Assert.*;

import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.aatma.AATMAConstants;
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class PaymentRequestUtilTest {
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;
	
	@Test
	public void testDoesRequestExist() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		boolean exists=PaymentRequestUtil.doesRequestExist(portalSession, "mrl", "735115399802", AATMAConstants.POS_PAYMENT);	
		if (!exists){
			fail("Record exists but not identified");
		}
		else {
			System.out.println("record exists");
		}
	}

}

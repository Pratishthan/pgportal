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

import com.fonepaisa.portal.dto.common.AttemptData;
import com.fonepaisa.portal.exception.PortalException;
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class AttemptUtilTest {
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;
	@Test
	public void testFetchAttemptStateFromAttemptRefInvalid() throws PortalException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		AttemptData attemptData = AttemptUtil.fetchAttemptStateFromAttemptRef(portalSession, "TEST");
		if(attemptData == null){
			System.out.println("Attempt doesnot exist");
		}
	}
	@Test
	public void testFetchAttemptStateFromAttemptRefValid() throws PortalException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		String pgTxnId= "YBL170810120540105";
		AttemptData attemptData = AttemptUtil.fetchAttemptStateFromAttemptRef(portalSession, "M0001180607123529070");
		if(attemptData != null){
			
			System.out.println("Attempt "+ pgTxnId+"exists and state is"+attemptData.getState()+ "canReconcile : "+AttemptUtil.canReconcile(attemptData));
			
		}
	}
}

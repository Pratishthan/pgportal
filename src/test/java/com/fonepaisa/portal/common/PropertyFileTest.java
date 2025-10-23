package com.fonepaisa.portal.common;

import static org.junit.Assert.*;

import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.db.core.BRL;
import com.fonepaisa.portal.db.core.PropertyImplUtil;
import com.fonepaisa.portal.exception.PortalException;
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class PropertyFileTest {
	static Logger log = Logger.getLogger(PropertyFileTest.class);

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
	@Rollback(false)
	public void insert() throws Exception {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		PropertyImplUtil.testInsert(portalSession);	
	}
	@Test
	public void testBatchIdFromFile() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		String batchId=	BatchRequestLogUtil.getBatchIdForUploadedFile(portalSession, "M0001", "CollectPay2018100501.csv-09-10-2018-04-34-20",3);
		System.out.println("BatchId"+batchId);
	
	}

}

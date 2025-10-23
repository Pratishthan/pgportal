package com.fonepaisa.portal.common;

import static org.junit.Assert.*;

import org.apache.log4j.Logger;
import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.db.core.PG_IIT_SYNTest;
import com.fonepaisa.portal.dto.process.KeyEncryptionDTO;
import com.fonepaisa.portal.exception.PortalException;
/*
 * 
public class PG_IIT_SYNTest {
	
	@Test
	public void testSeamlessAllwd() {
		
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class PGUtilTest {
	Logger log = Logger.getLogger(PGUtilTest.class);
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;
	@Test
	public void testBaseUrl() throws PortalException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		String url = PGUtil.getBaseUrl(portalSession);
		log.info("BAse Url"+url);
	}
	@Test
	public void testInvokeService() throws PortalException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		KeyEncryptionDTO keyEncryptionDto= new KeyEncryptionDTO();
		keyEncryptionDto.setId("M0001");
		keyEncryptionDto.setInstn_id("M0001");
		keyEncryptionDto.setDevice_id("7");
		keyEncryptionDto.setUser_id("TESTUSER0001");
		keyEncryptionDto.setToken("00a39e81d9389cd0a38aa3b5c7db3ec7caf1f323");
		keyEncryptionDto.setAction("gen");
		PGUtil.invokePGKeyGenService(portalSession, keyEncryptionDto);
		log.info(CommonUtil.createJsonStrFromObj(keyEncryptionDto));
		
	}
	@Test
	public void testInvokePGReconService() throws PortalException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		PGUtil.invokePGReconService(portalSession, "M0001180607123529070");
		
	}

}

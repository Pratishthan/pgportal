package com.fonepaisa.portal.common;

import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Hashtable;

import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.db.core.TokenInformation;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class PropertyUtilTest {
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;

	@Test
	public void test() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		String value=PropertyUtil.fetchTaxSetupCode(portalSession, "TDR");
		if (CommonUtil.isSet(value)){
			System.out.println(value);
		}
		else {
			fail("Parameter not set");
		}
	}
	@Test
	public void test_1() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		String value=PropertyUtil.fetchTaxSetupCode(portalSession, "JUNK");
		
		if (CommonUtil.isSet(value)){
			System.out.println(value);
		}
		else {
			fail("Parameter not set");
		}
	}
	@Test
	public void encodeToken() throws JsonProcessingException {
		TokenInformation output=TokenUtil.createTokenInformation("123456789012346", "ICIC000002", "ABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZABCDEFGHIKJLMNOPQRSTUVWXYZ");
		ObjectMapper mapper = new ObjectMapper();
		System.out.println(mapper.writeValueAsString(output));
	}
}

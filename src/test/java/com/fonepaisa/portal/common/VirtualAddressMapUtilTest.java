package com.fonepaisa.portal.common;

import java.sql.Date;

import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.dto.common.VirtualAddressMapVO;
import com.fonepaisa.portal.exception.PortalException;	

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class VirtualAddressMapUtilTest {
	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory coreSessionFactory;
	
	private static VirtualAddressMapVO virtualAddrMapVO;
	static {
		//Seller Instn ID : A674
		//Buyer Instn ID: A675
		virtualAddrMapVO = new VirtualAddressMapVO();
		virtualAddrMapVO.setInstn_id("A678");
		virtualAddrMapVO.setVirtual_address("INDB0000032@00006"); //IFSC@buyerPartyId
		virtualAddrMapVO.setUser_id("1");
		virtualAddrMapVO.setType(Constants.VAM_TYPE_C);
		virtualAddrMapVO.setCreated_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO.setCreated_by("A674-6210000000");
		virtualAddrMapVO.setLast_edited_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO.setLast_edited_by("A674-6210000000");
	}
	
	private static VirtualAddressMapUtil vamUtil;
	
	/*@Test
	@Rollback(false)
	public void testInsert() {
		try {
			PortalSession portalSession= new PortalSession();
			portalSession.setAttributes(new JSONObject());
			portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
			
			vamUtil.insert(portalSession, virtualAddrMapVO);
		} catch (PortalException e) {
			e.printStackTrace();
		}
	}*/
	
	@Test
	public void testInvalidInstnId() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		VirtualAddressMapVO virtualAddrMapVO1 = new VirtualAddressMapVO();
		virtualAddrMapVO1.setInstn_id("A678");
		virtualAddrMapVO1.setVirtual_address("INDB0000032@00006"); //IFSC@buyerPartyId
		virtualAddrMapVO1.setUser_id("1");
		virtualAddrMapVO1.setType(Constants.VAM_TYPE_C);
		virtualAddrMapVO1.setCreated_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO1.setCreated_by("A674-6210000000");
		virtualAddrMapVO1.setLast_edited_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO1.setLast_edited_by("A674-6210000000");
			
		try {
			virtualAddrMapVO1.setInstn_id("");
			vamUtil.validate(portalSession, virtualAddrMapVO);
		} catch (PortalException e) {
			Assert.assertEquals(e.getMessage(), PortalException.INVALID_VAM_INSTN_ID);
		}
		
		try {
			virtualAddrMapVO1.setInstn_id("1234567890123456789012345678901234567890");
			vamUtil.validate(portalSession, virtualAddrMapVO);
		} catch (PortalException e) {
			Assert.assertEquals(e.getMessage(), PortalException.INVALID_VAM_INSTN_ID);
		}
	}
	
	@Test
	public void testInvalidVirtualAddr() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		VirtualAddressMapVO virtualAddrMapVO1 = new VirtualAddressMapVO();
		virtualAddrMapVO1.setInstn_id("A678");
		virtualAddrMapVO1.setVirtual_address("INDB0000032@00006"); //IFSC@buyerPartyId
		virtualAddrMapVO1.setUser_id("1");
		virtualAddrMapVO1.setType(Constants.VAM_TYPE_C);
		virtualAddrMapVO1.setCreated_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO1.setCreated_by("A674-6210000000");
		virtualAddrMapVO1.setLast_edited_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO1.setLast_edited_by("A674-6210000000");
			
		try {
			virtualAddrMapVO1.setVirtual_address("");
			vamUtil.validate(portalSession, virtualAddrMapVO);
		} catch (PortalException e) {
			Assert.assertEquals(e.getMessage(), PortalException.INVALID_VAM_VIRTUAL_ADDR);
		}
		
		try {
			virtualAddrMapVO1.setVirtual_address("12345678901234567890");
			vamUtil.validate(portalSession, virtualAddrMapVO);
		} catch (PortalException e) {
			Assert.assertEquals(e.getMessage(), PortalException.INVALID_VAM_VIRTUAL_ADDR);
		}
	}
	
	@Test
	public void testInvalidUserId() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		VirtualAddressMapVO virtualAddrMapVO1 = new VirtualAddressMapVO();
		virtualAddrMapVO1.setInstn_id("A678");
		virtualAddrMapVO1.setVirtual_address("INDB0000032@00006"); //IFSC@buyerPartyId
		virtualAddrMapVO1.setUser_id("1");
		virtualAddrMapVO1.setType(Constants.VAM_TYPE_C);
		virtualAddrMapVO1.setCreated_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO1.setCreated_by("A674-6210000000");
		virtualAddrMapVO1.setLast_edited_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO1.setLast_edited_by("A674-6210000000");
			
		try {
			virtualAddrMapVO1.setUser_id("");
			vamUtil.validate(portalSession, virtualAddrMapVO);
		} catch (PortalException e) {
			Assert.assertEquals(e.getMessage(), PortalException.INVALID_VAM_USER_ID);
		}
		
		try {
			virtualAddrMapVO1.setUser_id("1234567890123456789012345678901234567890");
			vamUtil.validate(portalSession, virtualAddrMapVO);
		} catch (PortalException e) {
			Assert.assertEquals(e.getMessage(), PortalException.INVALID_VAM_USER_ID);
		}
	}
	
	@Test
	public void testInvalidType() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		
		VirtualAddressMapVO virtualAddrMapVO1 = new VirtualAddressMapVO();
		virtualAddrMapVO1.setInstn_id("A678");
		virtualAddrMapVO1.setVirtual_address("INDB0000032@00006"); //IFSC@buyerPartyId
		virtualAddrMapVO1.setUser_id("1");
		virtualAddrMapVO1.setType(Constants.VAM_TYPE_C);
		virtualAddrMapVO1.setCreated_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO1.setCreated_by("A674-6210000000");
		virtualAddrMapVO1.setLast_edited_at(new Date(System.currentTimeMillis()));
		virtualAddrMapVO1.setLast_edited_by("A674-6210000000");
			
		try {
			virtualAddrMapVO1.setType("");
			vamUtil.validate(portalSession, virtualAddrMapVO);
		} catch (PortalException e) {
			Assert.assertEquals(e.getMessage(), PortalException.INVALID_VAM_TYPE);
		}
		
		try {
			virtualAddrMapVO1.setType("12");
			vamUtil.validate(portalSession, virtualAddrMapVO);
		} catch (PortalException e) {
			Assert.assertEquals(e.getMessage(), PortalException.INVALID_VAM_TYPE);
		}
	}
}

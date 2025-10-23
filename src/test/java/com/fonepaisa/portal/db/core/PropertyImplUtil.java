package com.fonepaisa.portal.db.core;



import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.PortalSession;
@Component
@Transactional(propagation=Propagation.REQUIRES_NEW)
public class PropertyImplUtil {

	
	public static void testInsert(PortalSession session) {
		PropertyFile rec1=new PropertyFile();
		rec1.setKey("HIB3");
		rec1.setValue("TESTING-1");
		session.getCoreSession().save(rec1);
		PropertyFile rec2=new PropertyFile();
		rec2.setKey("");
		rec2.setValue("");
		session.getCoreSession().save(rec2);
	
	}
	public static void testInsert1(PortalSession session) {
		PropertyFile rec1=new PropertyFile();
		rec1.setKey("HIB2");
		rec1.setValue("TESTING-1");
		session.getCoreSession().save(rec1);
		
	}
	
	public static  void TestInsert(PortalSession session) {
		PropertyImplUtil.testInsert(session);
	}
}

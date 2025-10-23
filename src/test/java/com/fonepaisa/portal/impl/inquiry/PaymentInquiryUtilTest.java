package com.fonepaisa.portal.impl.inquiry;

import static org.junit.Assert.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Hashtable;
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
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.PSN;
import com.fonepaisa.portal.db.core.PSNH;
import com.fonepaisa.portal.dto.common.AttemptData;
import com.fonepaisa.portal.dto.inquiry.InquirePaymentRequestsDTO;
import com.fonepaisa.portal.exception.PortalException;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"classpath:applicationContext-Hibernate.xml"})
@Transactional
public class PaymentInquiryUtilTest {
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
	public void testValidateStatus() {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);

		PaymentInquiryUtil paymentInquiryUtil =  new PaymentInquiryUtil();
		try{
			paymentInquiryUtil.validateStatus(portalSession, "junk");
			fail("Should have given error");
		}
		catch(PortalException e){
			//it is good;
		}

		try {
			paymentInquiryUtil.validateStatus(portalSession, PaymentInquiryUtil.FILTER_ALL);
			paymentInquiryUtil.validateStatus(portalSession, PaymentInquiryUtil.FILTER_EXPIRED);
			paymentInquiryUtil.validateStatus(portalSession, PaymentInquiryUtil.FILTER_FAILED);
			paymentInquiryUtil.validateStatus(portalSession, PaymentInquiryUtil.FILTER_PENDING);
			paymentInquiryUtil.validateStatus(portalSession, PaymentInquiryUtil.FILTER_REVERSED);
			paymentInquiryUtil.validateStatus(portalSession, PaymentInquiryUtil.FILTER_SUCCESSFUL);
			paymentInquiryUtil.validateStatus(portalSession, PaymentInquiryUtil.FILTER_UNCLAIMED);
		}
		catch(PortalException e){
			fail("Should not have given error");
		}

	}




	@Test
	public void testCardName() throws JsonProcessingException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		/*
		 * Method method = targetClass.getDeclaredMethod(methodName, argClasses);
method.setAccessible(true);
return method.invoke(targetObject, argObjects);
------------
Field field = targetClass.getDeclaredField(fieldName);
field.setAccessible(true);
field.set(object, value);
		 * */
		/*PortalSession portalSession,String address, String token*/
		PaymentInquiryUtil paymentInquiryUtil = new PaymentInquiryUtil();
		Method method = PaymentInquiryUtil.class.getDeclaredMethod("fetchCardHolderName",PortalSession.class,String.class,String.class);
		method.setAccessible(true);
		String cardHolderName=(String) method.invoke(paymentInquiryUtil,portalSession,"C","28f5a1cea84e8839d1aa79b7ef8a56d7eab4ab09d89f2d88f53f651a5d08259f");
		System.out.println("CardHolderName "+cardHolderName);
	}

	@Test
	public void testFetchAttemptDetail() throws JsonProcessingException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		/*
		 * Method method = targetClass.getDeclaredMethod(methodName, argClasses);
method.setAccessible(true);
return method.invoke(targetObject, argObjects);
------------
Field field = targetClass.getDeclaredField(fieldName);
field.setAccessible(true);
field.set(object, value);
		 * */
		/*PortalSession portalSession,String address, String token*/
		PaymentInquiryUtil paymentInquiryUtil = new PaymentInquiryUtil();
		Method method = PaymentInquiryUtil.class.getDeclaredMethod("fetchAttemptDetail",PortalSession.class,String.class);
		method.setAccessible(true);
		ArrayList<AttemptData> attempts=(ArrayList<AttemptData>) method.invoke(paymentInquiryUtil,portalSession,"170709222828qdC");
		ObjectMapper mapper = new ObjectMapper();
		System.out.println("OUTPUT::::"+mapper.writeValueAsString(attempts));

	}
	@Test
	public void testFetchInProgressInSessionSucc() throws JsonProcessingException, IllegalAccessException, Throwable, InvocationTargetException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		/*PortalSession portalSession,String address, String token*/
		PaymentInquiryUtil paymentInquiryUtil = new PaymentInquiryUtil();
		Method method = PaymentInquiryUtil.class.getDeclaredMethod("fetchInProgressPaymentSession",PortalSession.class,String.class);
		method.setAccessible(true);
		PSN paymentSession=(PSN) method.invoke(paymentInquiryUtil,portalSession,"170901170934zz2");

		System.out.println("OUTPUT::::"+paymentSession.getSessionId());
	}
	@Test
	public void testFetchInProgressInSessionFailed() throws JsonProcessingException, IllegalAccessException, Throwable, InvocationTargetException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		/*PortalSession portalSession,String address, String token*/
		PaymentInquiryUtil paymentInquiryUtil = new PaymentInquiryUtil();
		Method method = PaymentInquiryUtil.class.getDeclaredMethod("fetchInProgressPaymentSession",PortalSession.class,String.class);
		method.setAccessible(true);
		PSN paymentSession=(PSN) method.invoke(paymentInquiryUtil,portalSession,"JUNK");
		if (paymentSession != null){
			System.out.println("OUTPUT::::"+paymentSession.getSessionId());
		}
		else {
			fail("Record should not be found");
		}
	}
	@Test
	public void testFetchCompleted() throws JsonProcessingException, IllegalAccessException, Throwable, InvocationTargetException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		/*PortalSession portalSession,String address, String token*/
		PaymentInquiryUtil paymentInquiryUtil = new PaymentInquiryUtil();
		Method method = PaymentInquiryUtil.class.getDeclaredMethod("fetchCompletedPaymentSession",PortalSession.class,String.class);
		method.setAccessible(true);
		PSNH paymentSession=(PSNH) method.invoke(paymentInquiryUtil,portalSession,"171015105338kr8");
		System.out.println("OUTPUT::::"+paymentSession.getSessionId());
	}

	@Test
	public void testFetchAttemptDetails() throws JsonProcessingException, IllegalAccessException, Throwable, InvocationTargetException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		/*PortalSession portalSession,String address, String token*/
		PaymentInquiryUtil paymentInquiryUtil = new PaymentInquiryUtil();
		//ArrayList<AttemptData> attemptData = paymentInquiryUtil.fetchAttemptDetail(portalSession, "170709222828qdC");
		ObjectMapper mapper = new ObjectMapper();
		//System.out.println(mapper.writeValueAsString(attemptData));
	}
	
	@Test
	public void testFetchfetchPayOutFlag() throws JsonProcessingException, IllegalAccessException, Throwable, InvocationTargetException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		/*PortalSession portalSession,String address, String token*/
		PaymentInquiryUtil paymentInquiryUtil = new PaymentInquiryUtil();
		Method method = PaymentInquiryUtil.class.getDeclaredMethod("fetchPayOutFlag",PortalSession.class,String.class);
		method.setAccessible(true);
		String paymentReference="";
		paymentReference="170827165924ngj";
		String payout_flag="";
		payout_flag=(String) method.invoke(paymentInquiryUtil,portalSession,paymentReference);
		System.out.println("OUTPUT::::"+paymentReference+"--------"+payout_flag);
		paymentReference="17101405505274v";
		payout_flag=(String) method.invoke(paymentInquiryUtil,portalSession,paymentReference);
		System.out.println("OUTPUT::::"+paymentReference+"--------"+payout_flag);
	}
	
	@Test
	public void testFetchRelatedReference() throws JsonProcessingException, IllegalAccessException, Throwable, InvocationTargetException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		/*PortalSession portalSession,String address, String token*/
		PaymentInquiryUtil paymentInquiryUtil = new PaymentInquiryUtil();
		Method method = PaymentInquiryUtil.class.getDeclaredMethod("fetchRelatedReference",PortalSession.class,String.class);
		method.setAccessible(true);
		String origReference=(String) method.invoke(paymentInquiryUtil,portalSession,"170816231112r8C");
		System.out.println("OUTPUT::::"+origReference);
	}
	@Test
	public void testFetchErrorMessage() throws JsonProcessingException, IllegalAccessException, Throwable, InvocationTargetException {
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
		/*PortalSession portalSession,String address, String token*/
		PaymentInquiryUtil paymentInquiryUtil = new PaymentInquiryUtil();
		Method method = PaymentInquiryUtil.class.getDeclaredMethod("fetchErrorMessage",PortalSession.class,String.class);
		method.setAccessible(true);
		String errorMsg=(String) method.invoke(paymentInquiryUtil,portalSession,"1707290824582Dq");
		System.out.println("OUTPUT::::"+errorMsg);
	}

	private void inquire(InquirePaymentRequestsDTO inputMsg) throws JsonProcessingException{
		PortalSession portalSession= new PortalSession();
		portalSession.setAttributes(new JSONObject());
		portalSession.getAttributes().put(FrameWorkConstants.CORE_SESSION_FACTORY,coreSessionFactory);
	
		PaymentInquiryUtil paymentInquiryUtil =  new PaymentInquiryUtil();
		try {
			paymentInquiryUtil.inquire(portalSession, inputMsg, false);
			ObjectMapper mapper = new ObjectMapper();
			System.out.println("OUTPUT::::"+mapper.writeValueAsString(inputMsg));
		} catch (PortalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			fail("Got Error Code");
		}

	}
	@Test
	public void testInquireAll() throws JsonProcessingException {
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		inputMsg.setMerchant_id("M0001");
		inputMsg.setStatus("all");
		this.inquire(inputMsg);

	}
	@Test
	public void testInquirePending() throws JsonProcessingException {
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		inputMsg.setMerchant_id("M0001");
		inputMsg.setStatus("pending");
		this.inquire(inputMsg);

	}
	@Test
	public void testInquireExpired() throws JsonProcessingException {
		/*Fetched only expired records*/
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		inputMsg.setMerchant_id("M0001");
		inputMsg.setStatus("expired");
		this.inquire(inputMsg);

	}
	@Test
	public void testInquireFailed() throws JsonProcessingException {
		/*Fetched only cancelled/failed records*/
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		inputMsg.setMerchant_id("M0001");
		inputMsg.setStatus("failed");
		this.inquire(inputMsg);

	}
	@Test
	public void testInquireReversed() throws JsonProcessingException {
		/*Facing issue in related reference*/
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		inputMsg.setMerchant_id("M0001");
	
		inputMsg.setStatus("reversed");
		inputMsg.setFrom_date("2017-08-05 00:00:00");
		inputMsg.setTo_date("2017-09-05 00:00:00");
		this.inquire(inputMsg);

	}
	@Test
	public void testInquireSuccessful() throws JsonProcessingException {
		/*Fetched only successful/reversed records*/
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		inputMsg.setMerchant_id("M0001");
		inputMsg.setStatus("successful");
		this.inquire(inputMsg);

	}
	@Test
	public void testInquireSuccessful_1() throws JsonProcessingException {
		/*Fetched records from 100 to further*/
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		inputMsg.setMerchant_id("M0001");
		inputMsg.setStatus("successful");
	
		this.inquire(inputMsg);

	}
	@Test
	public void testInquireUnclaimed() throws JsonProcessingException {
		/*Fetched only unclaimed records*/
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		inputMsg.setMerchant_id("M0001");
		inputMsg.setStatus("unclaimed");
		this.inquire(inputMsg);

	}
	@Test
	public void testInquireSuccessfulWithAllParameters() throws JsonProcessingException {
		/*Fetched only successful/reversed records*/
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		//inputMsg.setFrom_date("2017-06-05 00:00:00");
		//inputMsg.setTo_date("2017-11-05 00:00:00");
	//	inputMsg.setFrom_amt(100.00);
		//inputMsg.setTo_amt(1000.00);
		//inputMsg.setStore_id("ST00001");
		inputMsg.setMerchant_id("M0001");
		inputMsg.setStatus("successful");
		this.inquire(inputMsg);

	}
	@Test
	public void testInquireSuccessfulWithNote() throws JsonProcessingException {
		/*Fetched only successful/reversed records*/
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		//inputMsg.setFrom_date("2017-06-05 00:00:00");
		//inputMsg.setTo_date("2017-11-05 00:00:00");
		//inputMsg.setFrom_amt(100.00);
		//inputMsg.setTo_amt(1000.00);
		inputMsg.setStore_id("ST00001");
		inputMsg.setMerchant_id("M0001");
		inputMsg.setSearch("BNM");
		inputMsg.setStatus("successful");
		this.inquire(inputMsg);

	}
	@Test
	public void testInquireAllWithAllParameters() throws JsonProcessingException {
		/*Fetched only successful/reversed records*/
		InquirePaymentRequestsDTO inputMsg =  new InquirePaymentRequestsDTO();
		//inputMsg.setFrom_date("2017-06-05 00:00:00");
		//inputMsg.setTo_date("2017-11-05 00:00:00");
		//inputMsg.setFrom_amt(100.00);
		//inputMsg.setTo_amt(1000.00);
		inputMsg.setStore_id("ST00001");
		inputMsg.setMerchant_id("M0001");
		inputMsg.setStatus("all");
		this.inquire(inputMsg);

	}
	

}	

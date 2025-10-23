package com.fonepaisa.fpportal.aatma.handler;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Iterator;
import java.util.Date;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dto.PayRequestDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

public class ProcessCollectPayRequest implements AATMARequestHandlerInterface{

	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {

		PayRequestDTO payRequestDTO = (PayRequestDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		aatmaRequest.add(AATMAConstants.PROCESS_PAYMENT);
		JSONObject paymentMessage = new JSONObject();
		paymentMessage.put(AATMAConstants.NAME,AATMAConstants.PROCESS_PAYMENT);
		paymentMessage.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		paymentMessage.put(AATMAConstants.MSG_TYPE,"O");
		paymentMessage.put(AATMAConstants.TXN_TYPE,"KP");
		paymentMessage.put(AATMAConstants.DATE,date);
		paymentMessage.put(AATMAConstants.TIME,time);
		Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
		paymentMessage.put(AATMAConstants.RRN,CommonUtil.getRRN(date,time,stan.toString()));
		paymentMessage.put(AATMAConstants.STORE_ID,payRequestDTO.getStore_id());
		paymentMessage.put(AATMAConstants.ORIGINATING_DEVICE_ID,"");
		paymentMessage.put(AATMAConstants.ORIGINATING_DEVICE_TYPE,AATMAConstants.PORTAL_DEVICE_TYPE);
		paymentMessage.put(AATMAConstants.ACQUIRING_DEVICE,AATMAConstants.PORTAL_DEVICE_TYPE);
		paymentMessage.put(AATMAConstants.INSTN_ID,payRequestDTO.getMerchant_id());
		paymentMessage.put(AATMAConstants.EVENT_ID,"");
		//paymentMessage.put(AATMAConstants.USER_ID,payRequestDTO.getUser_id());	
		paymentMessage.put(AATMAConstants.ORIGINATOR_ENTITY,payRequestDTO.getId());
		paymentMessage.put(AATMAConstants.NOTE,"");
		paymentMessage.put(AATMAConstants.TRANSFER_AMOUNT,0.0);
		paymentMessage.put(AATMAConstants.DISCOUNT,0.0);
		paymentMessage.put(AATMAConstants.FEE,0.0);
		paymentMessage.put(AATMAConstants.MOBILE_NO,payRequestDTO.getAgent_mob());
		paymentMessage.put(AATMAConstants.EMAIL,payRequestDTO.getAgent_email());
		paymentMessage.put(AATMAConstants.TOTAL,payRequestDTO.getAmount()); //payRequestDTO.getAmount()
		paymentMessage.put(AATMAConstants.INVOICE_AMOUNT,payRequestDTO.getAmount()); //payRequestDTO.getAmount()
		paymentMessage.put(AATMAConstants.ADDNL_INFO,payRequestDTO.getAddnl_info());
		paymentMessage.put(AATMAConstants.REV_AMT,0.0);
		paymentMessage.put(AATMAConstants.REQ_ID,"");
		paymentMessage.put(AATMAConstants.NOTE,"");
		
			JSONArray payeeList=new JSONArray();

				JSONObject payeeAddress = new JSONObject();
				payeeAddress.put(AATMAConstants.VIRTUAL_ADDRESS, "");
				payeeAddress.put(AATMAConstants.MOBILE_NO, "");
				payeeAddress.put(AATMAConstants.EMAIL, "");
				payeeAddress.put(AATMAConstants.ADDRESS_TYPE, "M");
				payeeAddress.put(AATMAConstants.ADDRESS, payRequestDTO.getMerchant_id());
				payeeAddress.put(AATMAConstants.BANK_ID, "");
				payeeAddress.put(AATMAConstants.CUSTOMER_ID, "");
				payeeAddress.put(AATMAConstants.FMT_CUSTOMER_ID, "");
				payeeAddress.put(AATMAConstants.NICK_NAME, "");
				payeeAddress.put(AATMAConstants.AMT,payRequestDTO.getAmount());  //payRequestDTO.getAmount()
				payeeAddress.put(AATMAConstants.CRNCY,"");
				payeeAddress.put(AATMAConstants.INSTN_ID,"");
				payeeList.add(payeeAddress);
			paymentMessage.put(AATMAConstants.PAYEE_LIST,payeeList);
			paymentMessage.put(AATMAConstants.TOKEN,"");
			JSONArray payerList=new JSONArray();
				JSONObject payerAddress = new JSONObject();
				payerAddress.put(AATMAConstants.VIRTUAL_ADDRESS,"");
				payerAddress.put(AATMAConstants.MOBILE_NO,payRequestDTO.getConsumer_mobile());
				payerAddress.put(AATMAConstants.EMAIL,payRequestDTO.getConsumer_email());
				payerAddress.put(AATMAConstants.ADDRESS_TYPE, "");
				payerAddress.put(AATMAConstants.ADDRESS, "");
				payerAddress.put(AATMAConstants.BANK_ID, "");
				payerAddress.put(AATMAConstants.CUSTOMER_ID, "");
				payerAddress.put(AATMAConstants.FMT_CUSTOMER_ID, "");
				payerAddress.put(AATMAConstants.NICK_NAME,"");
				payerAddress.put(AATMAConstants.AMT,payRequestDTO.getAmount()); //payRequestDTO.getAmount()
				payerAddress.put(AATMAConstants.CRNCY,"");
				payerAddress.put(AATMAConstants.AUTH_TYPE_1,"");
				payerAddress.put(AATMAConstants.AUTH_DETAILS_1,"");
				payerAddress.put(AATMAConstants.AUTH_TYPE_2,"");
				payerAddress.put(AATMAConstants.AUTH_DETAILS_2,"");
				payerAddress.put(AATMAConstants.AUTH_TYPE_3,"");
				payerAddress.put(AATMAConstants.AUTH_DETAIL_3,"");
				payerAddress.put(AATMAConstants.PG_ID,"");
				payerAddress.put(AATMAConstants.PG_REFERENCE,"");
				payerAddress.put(AATMAConstants.INSTN_ID,"FP");
				payerAddress.put(AATMAConstants.NOTIFY,payRequestDTO.getNotify());
				payerList.add(payerAddress);
		paymentMessage.put(AATMAConstants.PAYER_LIST,payerList);
		paymentMessage.put(AATMAConstants.REFERENCE,payRequestDTO.getInvoice_id());
		paymentMessage.put(AATMAConstants.INVOICE_DATE,"");
		SimpleDateFormat sd = null;
		Date date2 = null;
		if( payRequestDTO.getValid_for_mins() > 0){
			date2 = new Date(System.currentTimeMillis()+payRequestDTO.getValid_for_mins()*60*1000);
			sd = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			paymentMessage.put(AATMAConstants.INVOICE_UPTO_DATE,sd.format(date2));
			
		}
		else{
			date2 = new Date(System.currentTimeMillis()+24*60*60*1000);
			sd = new SimpleDateFormat("yyyy-MM-dd");
			paymentMessage.put(AATMAConstants.INVOICE_UPTO_DATE,sd.format(date2)+" 23:59:59");
		}
		paymentMessage.put(AATMAConstants.ADDNL_INFO,payRequestDTO.getAddnl_info());//check later
		paymentMessage.put(AATMAConstants.CREATED_DATE,"");
		paymentMessage.put(AATMAConstants.USER_ID,payRequestDTO.getUser_id());
		//paymentMessage.put(AATMAConstants.FMT_USER_ID,payRequestDTO.get);
		paymentMessage.put(AATMAConstants.PAYMENT_REFERENCE,"");
		paymentMessage.put(AATMAConstants.SHORT_PAYMENT_REFERENCE,"");
		paymentMessage.put(AATMAConstants.REV_REFERENCE,"");
		paymentMessage.put(AATMAConstants.MSG_HASH,"");
		paymentMessage.put(AATMAConstants.STAN,stan.toString());
		aatmaRequest.add(paymentMessage);

		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(Object inputObj, JSONArray msgArray) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isHashImplemented(Object msgObject) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public JSONArray setHashToMessage(String signData, JSONArray msgArray) {
		// TODO Auto-generated method stub
		return null;
	}

}

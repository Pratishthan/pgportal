package com.fonepaisa.portal.aatma.service;

import java.util.Iterator;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.portal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.portal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;
@Service
public  class CommonProcessPayment  implements AATMARequestInterface{
	static Logger log = Logger.getLogger(CommonProcessPayment.class.getName());
	@Override
	public String getType() {
		return AATMAConstants.PROCESS_PAYMENT;
	}
	@SuppressWarnings("unchecked")
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj) throws PortalException {
		ProcessPaymentVO processPayment = (ProcessPaymentVO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.PROCESS_PAYMENT);
		JSONObject paymentMessage = new JSONObject();
		paymentMessage.put(AATMAConstants.NAME,AATMAConstants.PROCESS_PAYMENT);
		paymentMessage.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		paymentMessage.put(AATMAConstants.MSG_TYPE,processPayment.getMsgType());
		paymentMessage.put(AATMAConstants.TXN_TYPE,processPayment.getTxnType());
		paymentMessage.put(AATMAConstants.DATE,processPayment.getDate());
		paymentMessage.put(AATMAConstants.TIME,processPayment.getTime());
		paymentMessage.put(AATMAConstants.STAN,processPayment.getStan());
		paymentMessage.put(AATMAConstants.RRN,processPayment.getRRN());
		paymentMessage.put(AATMAConstants.STORE_ID,processPayment.getStore_id());
		paymentMessage.put(AATMAConstants.ORIGINATING_DEVICE_ID,processPayment.getOrigDeviceId());
		paymentMessage.put(AATMAConstants.ORIGINATING_DEVICE_TYPE,processPayment.getOrigDeviceType());
		paymentMessage.put(AATMAConstants.ACQUIRING_DEVICE,AATMAConstants.PORTAL_DEVICE_TYPE);

		paymentMessage.put(AATMAConstants.EMAIL,processPayment.getAgentEmail());
		paymentMessage.put(AATMAConstants.TOKEN,processPayment.getToken());
		paymentMessage.put(AATMAConstants.INSTN_ID,processPayment.getInstnId());
		paymentMessage.put(AATMAConstants.EVENT_ID,processPayment.getEventId());
		paymentMessage.put(AATMAConstants.USER_ID,processPayment.getUserId());
		paymentMessage.put(AATMAConstants.FMT_USER_ID,processPayment.getFmtUserId());
		paymentMessage.put(AATMAConstants.MOBILE_NO,processPayment.getMobileNum());
		paymentMessage.put(AATMAConstants.ORIGINATOR_ENTITY,processPayment.getInstnId());
		paymentMessage.put(AATMAConstants.NOTE,processPayment.getNote());
		paymentMessage.put(AATMAConstants.TRANSFER_AMOUNT,processPayment.getTransferAmt());
		paymentMessage.put(AATMAConstants.DISCOUNT,processPayment.getDiscount());
		paymentMessage.put(AATMAConstants.FEE,processPayment.getFee());
		paymentMessage.put(AATMAConstants.TOTAL,processPayment.getTotal());
		paymentMessage.put(AATMAConstants.INVOICE_AMOUNT,processPayment.getInvoiceAmt());
		paymentMessage.put(AATMAConstants.ADDNL_INFO,processPayment.getAddnlInfo());
		paymentMessage.put(AATMAConstants.REV_AMT,processPayment.getRevAmt());
		paymentMessage.put(AATMAConstants.REQ_ID,processPayment.getReqId());
		paymentMessage.put(AATMAConstants.NOTE,processPayment.getNote());
		paymentMessage.put(AATMAConstants.SUBVENT,processPayment.getSubVent());

		if (processPayment.getPayeeList() != null){
			JSONArray payeeList=new JSONArray();

			Iterator <PayeeDetailsVO>pyeitr =  processPayment.getPayeeList().iterator();
			while (pyeitr.hasNext()){
				PayeeDetailsVO payeeDetail = pyeitr.next();
				JSONObject payeeAddress = new JSONObject();
				payeeAddress.put(AATMAConstants.VIRTUAL_ADDRESS, payeeDetail.getVirtualAddress());
				payeeAddress.put(AATMAConstants.MOBILE_NO, payeeDetail.getMobileNo());
				payeeAddress.put(AATMAConstants.EMAIL, payeeDetail.getEmail());
				payeeAddress.put(AATMAConstants.ADDRESS_TYPE, payeeDetail.getAddressType());
				payeeAddress.put(AATMAConstants.ADDRESS, payeeDetail.getAddress());
				payeeAddress.put(AATMAConstants.BANK_ID, payeeDetail.getBankId());
				payeeAddress.put(AATMAConstants.CUSTOMER_ID, payeeDetail.getConsumerId());
				payeeAddress.put(AATMAConstants.FMT_CUSTOMER_ID, payeeDetail.getFmtConsumerId());
				payeeAddress.put(AATMAConstants.NICK_NAME, payeeDetail.getNickName());
				payeeAddress.put(AATMAConstants.AMT,payeeDetail.getAmt());
				payeeAddress.put(AATMAConstants.CRNCY,payeeDetail.getCrncy());
				payeeAddress.put(AATMAConstants.INSTN_ID,payeeDetail.getInstnId());
				payeeAddress.put(AATMAConstants.ADDNL_INFO,payeeDetail.getAddnl_info());
				payeeAddress.put(AATMAConstants.PG_ID,payeeDetail.getPgId());
				payeeAddress.put(AATMAConstants.PG_REFERENCE,payeeDetail.getPgReference());
				
				if(payeeDetail.getNotify() !="" && payeeDetail.getNotify()!= null){
					payeeAddress.put(AATMAConstants.NOTIFY,payeeDetail.getNotify());
				}
				payeeList.add(payeeAddress);

			}
			paymentMessage.put(AATMAConstants.PAYEE_LIST,payeeList);
		}

		if (processPayment.getPayerList() != null){
			JSONArray payerList=new JSONArray();

			Iterator <PayerDetailsVO>pyritr =  processPayment.getPayerList().iterator();
			while (pyritr.hasNext()){
				PayerDetailsVO payerDetail = pyritr.next();
				JSONObject payerAddress = new JSONObject();
				payerAddress.put(AATMAConstants.VIRTUAL_ADDRESS, payerDetail.getVirtualAddress());
				payerAddress.put(AATMAConstants.MOBILE_NO, payerDetail.getMobileNo());
				payerAddress.put(AATMAConstants.EMAIL, payerDetail.getEmail());
				payerAddress.put(AATMAConstants.ADDRESS_TYPE, payerDetail.getAddressType());
				payerAddress.put(AATMAConstants.ADDRESS, payerDetail.getAddress());
				payerAddress.put(AATMAConstants.BANK_ID, payerDetail.getBankId());
				payerAddress.put(AATMAConstants.CUSTOMER_ID, payerDetail.getConsumerId());
				payerAddress.put(AATMAConstants.FMT_CUSTOMER_ID, payerDetail.getFmtConsumerId());
				payerAddress.put(AATMAConstants.NICK_NAME, payerDetail.getNickName());
				payerAddress.put(AATMAConstants.AMT,payerDetail.getAmt());
				payerAddress.put(AATMAConstants.CRNCY,payerDetail.getCrncy());
				payerAddress.put(AATMAConstants.AUTH_TYPE_1,payerDetail.getAuthType_1());
				payerAddress.put(AATMAConstants.AUTH_DETAILS_1,payerDetail.getAuthDetails_1());
				payerAddress.put(AATMAConstants.AUTH_TYPE_2,payerDetail.getAuthType_2());
				payerAddress.put(AATMAConstants.AUTH_DETAILS_2,payerDetail.getAuthDetails_2());
				payerAddress.put(AATMAConstants.AUTH_TYPE_3,payerDetail.getAuthType_3());
				payerAddress.put(AATMAConstants.AUTH_DETAIL_3,payerDetail.getAuthDetail_3());
				payerAddress.put(AATMAConstants.PG_ID,payerDetail.getPgId());
				payerAddress.put(AATMAConstants.PG_REFERENCE,payerDetail.getPgReference());
				payerAddress.put(AATMAConstants.INSTN_ID,payerDetail.getInstnId());
				payerAddress.put(AATMAConstants.FEE,payerDetail.getFee());
				payerAddress.put(AATMAConstants.TRAN_AMT,payerDetail.getTran_amt());
				if(payerDetail.getNotify() !="" && payerDetail.getNotify()!= null){
					payerAddress.put(AATMAConstants.NOTIFY,payerDetail.getNotify());
				}
				if(CommonUtil.isSet(payerDetail.getAddnlInfo())){
					payerAddress.put(AATMAConstants.ADDNL_INFO,payerDetail.getAddnlInfo());
				}
				payerList.add(payerAddress);

			}
			paymentMessage.put(AATMAConstants.PAYER_LIST,payerList);
		}
		paymentMessage.put(AATMAConstants.REFERENCE,processPayment.getReference());
		paymentMessage.put(AATMAConstants.INVOICE_DATE,processPayment.getInvoiceDate());
		paymentMessage.put(AATMAConstants.INVOICE_UPTO_DATE,processPayment.getInvoiceUptoDate());
		paymentMessage.put(AATMAConstants.CREATED_DATE,processPayment.getCreatedDate());
		paymentMessage.put(AATMAConstants.PAYMENT_REFERENCE,processPayment.getPaymentReference());
		paymentMessage.put(AATMAConstants.SHORT_PAYMENT_REFERENCE,processPayment.getShortPaymentReference());
		paymentMessage.put(AATMAConstants.REV_REFERENCE,processPayment.getRevReference());
		
		
		if(processPayment.getNotify()!=null){
				paymentMessage.put(AATMAConstants.NOTIFY,processPayment.getNotify());
			}
		

		aatmaRequest.add(paymentMessage);

		return aatmaRequest;

	}

	public String prepareHashMessage(PortalSession portalSession,Object inputObj, JSONArray msgArray) {
		ProcessPaymentVO processPayment = (ProcessPaymentVO)inputObj;
		String msgHash="";
		msgHash=CommonUtil.appendHash(msgHash,processPayment.getRRN());
		msgHash=CommonUtil.appendHash(msgHash,processPayment.getDate());
		msgHash=CommonUtil.appendHash(msgHash,processPayment.getUserId());
		msgHash=CommonUtil.appendHash(msgHash,""); //Originator Mobile No not being used
		msgHash=CommonUtil.appendHash(msgHash,processPayment.getOrigDeviceType());
		msgHash=CommonUtil.appendHash(msgHash,processPayment.getOrigDeviceId());
		msgHash=CommonUtil.appendHash(msgHash,String.valueOf(processPayment.getTotal()));
		msgHash=CommonUtil.appendHash(msgHash,processPayment.getReference());
		if ((processPayment.getPayeeList() != null) && (processPayment.getPayeeList().size() > 0 )){
			msgHash=CommonUtil.appendHash(msgHash,processPayment.getPayeeList().get(0).getVirtualAddress());
			msgHash=CommonUtil.appendHash(msgHash,processPayment.getPayeeList().get(0).getMobileNo());
		}
		else {
			msgHash=CommonUtil.appendHash(msgHash,"");
			msgHash=CommonUtil.appendHash(msgHash,"");
		}

		return msgHash;	 
	}

	public boolean isHashImplemented(PortalSession portalSession,Object msgObject) {
		return true;
	}

	@SuppressWarnings("unchecked")
	public JSONArray setHashToMessage(PortalSession portalSession,String signData, JSONArray msgArray) {
		JSONObject msgObject= (JSONObject)msgArray.get(com.fonepaisa.portal.aatma.AATMAConstants.MSG_INDEX);
		msgObject.put(AATMAConstants.MSG_HASH,signData);
		return msgArray;
	}
}

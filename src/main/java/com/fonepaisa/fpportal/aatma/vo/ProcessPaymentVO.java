package com.fonepaisa.fpportal.aatma.vo;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dto.FeeTypesList;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("processPaymentDTO")
public class ProcessPaymentVO implements HeaderFilterInterface {
	private String msgType="";
	private String traceFlg="";
	private String traceFileName="";
	private String txnType="";
	private String eventId="";
	private String date="";
	private String time="";
	private String stan="";
	private String RRN="";
	private String msgHash="";
	private String origDeviceId="";
	private String origDeviceType="";
	private String token="";
	private String instnId="";
	private String userId="";
	private String fmtUserId="";
	private String mobileNum="";
	private String acquiringDevice="";
	private String note="";
	private double transferAmt=0.0;
	private double discount=0.0;
	private double fee=0.0;
	private double total=0.0;
	private double revAmt=0.0;
	private double revdAmt=0.0;
	private String crncy="";
	private String store_id;
	private String subVent;
	private double subvent_amount;
	private List<PayeeDetailsVO> payeeList;
	private List<PayerDetailsVO> payerList;
	private char status;
	private String reference="";
	private String paymentReference="";
	private String shortPaymentReference="";
	private String revReference="";
	private String createdDate="";
	private String invoiceDate="";
	private String invoiceUptoDate="";
	private double invoiceAmt;
	private String responseCode="";
	private String responseMsg="";
	private String addnlInfo="";
	private String reqId="";
	private String ResendMessageData;
	private ArrayList<FeeTypesList> feeList;
	private String notify;
	private String channel;
	private Character lateFeeAppl;
	private String overDueDate;
	private String agentEmail;
	private String reqInstnId;
	private String reqType;
	
	public String getAgentEmail() {
		return agentEmail;
	}
	public void setAgentEmail(String agentEmail) {
		this.agentEmail = agentEmail;
	}
	public String getSubVent() {
		return subVent;
	}
	public void setSubVent(String subVent) {
		this.subVent = subVent;
	}
	public double getSubvent_amount() {
		return subvent_amount;
	}
	public void setSubvent_amount(double subvent_amount) {
		this.subvent_amount = subvent_amount;
	}
	
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getResendMessageData() {
		return ResendMessageData;
	}
	public void setResendMessageData(String ResendMessageData) {
		this.ResendMessageData = ResendMessageData;
	}
	public String getMsgType() {
		return msgType;
	}
	public void setMsgType(String msgType) {
		this.msgType = msgType;
	}
	public String getTraceFlg() {
		return traceFlg;
	}
	public void setTraceFlg(String traceFlg) {
		this.traceFlg = traceFlg;
	}
	public String getTraceFileName() {
		return traceFileName;
	}
	public void setTraceFileName(String traceFileName) {
		this.traceFileName = traceFileName;
	}
	public String getTxnType() {
		return txnType;
	}
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	public String getEventId() {
		return eventId;
	}
	public void setEventId(String eventId) {
		this.eventId = eventId;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public String getStan() {
		return stan;
	}
	public void setStan(String stan) {
		this.stan = stan;
	}
	public String getRRN() {
		return RRN;
	}
	public void setRRN(String RRN) {
		this.RRN = RRN;
	}
	public String getMsgHash() {
		return msgHash;
	}
	public void setMsgHash(String msgHash) {
		this.msgHash = msgHash;
	}
	public String getOrigDeviceId() {
		return origDeviceId;
	}
	public void setOrigDeviceId(String origDeviceId) {
		this.origDeviceId = origDeviceId;
	}
	public String getOrigDeviceType() {
		return origDeviceType;
	}
	public void setOrigDeviceType(String origDeviceType) {
		this.origDeviceType = origDeviceType;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getFmtUserId() {
		return fmtUserId;
	}
	public void setFmtUserId(String fmtUserId) {
		this.fmtUserId = fmtUserId;
	}
	public String getAcquiringDevice() {
		return acquiringDevice;
	}
	public void setAcquiringDevice(String acquiringDevice) {
		this.acquiringDevice = acquiringDevice;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public double getTransferAmt() {
		return transferAmt;
	}
	public void setTransferAmt(double transferAmt) {
		this.transferAmt = transferAmt;
	}
	public double getDiscount() {
		return discount;
	}
	public void setDiscount(double discount) {
		this.discount = discount;
	}
	public double getFee() {
		return fee;
	}
	public void setFee(double fee) {
		this.fee = fee;
	}
	public double getTotal() {
		return total;
	}
	public void setTotal(double total) {
		this.total = total;
	}
	public String getCrncy() {
		return crncy;
	}
	public void setCrncy(String crncy) {
		this.crncy = crncy;
	}
	public List<PayeeDetailsVO> getPayeeList() {
		return payeeList;
	}
	public void setPayeeList(List<PayeeDetailsVO> payeeList) {
		this.payeeList = payeeList;
	}
	public List<PayerDetailsVO> getPayerList() {
		return payerList;
	}
	public void setPayerList(List<PayerDetailsVO> payerList) {
		this.payerList = payerList;
	}
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	public String getReference() {
		return reference;
	}
	public void setReference(String reference) {
		this.reference = reference;
	}
	public String getPaymentReference() {
		return paymentReference;
	}
	public void setPaymentReference(String paymentReference) {
		this.paymentReference = paymentReference;
	}
	public String getRevReference() {
		return revReference;
	}
	public void setRevReference(String revReference) {
		this.revReference = revReference;
	}
	public String getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(String createdDate) {
		this.createdDate = createdDate;
	}
	public String getInvoiceDate() {
		return invoiceDate;
	}
	public void setInvoiceDate(String invoiceDate) {
		this.invoiceDate = invoiceDate;
	}
	public String getInvoiceUptoDate() {
		return invoiceUptoDate;
	}
	public void setInvoiceUptoDate(String invoiceUptoDate) {
		this.invoiceUptoDate = invoiceUptoDate;
	}
	public double getInvoiceAmt() {
		return invoiceAmt;
	}
	public void setInvoiceAmt(double invoiceAmt) {
		this.invoiceAmt = invoiceAmt;
	}
	public String getResponseCode() {
		return responseCode;
	}
	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}
	public String getResponseMsg() {
		return responseMsg;
	}
	public void setResponseMsg(String responseMsg) {
		this.responseMsg = responseMsg;
	}
	public String getShortPaymentReference() {
		return shortPaymentReference;
	}
	public void setShortPaymentReference(String shortPaymentReference) {
		this.shortPaymentReference = shortPaymentReference;
	}
	
	public String getAddnlInfo() {
		return addnlInfo;
	}
	public void setAddnlInfo(String addnlInfo) {
		this.addnlInfo = addnlInfo;
	}
	public String getMobileNum() {
		return mobileNum;
	}
	public void setMobileNum(String mobileNum) {
		this.mobileNum = mobileNum;
	}
	public double getRevAmt() {
		return revAmt;
	}
	public void setRevAmt(double revAmt) {
		this.revAmt = revAmt;
	}
	public String getReqId() {
		return reqId;
	}
	public void setReqId(String reqId) {
		this.reqId = reqId;
	}
	public double getRevdAmt() {
		return revdAmt;
	}
	public void setRevdAmt(double revdAmt) {
		this.revdAmt = revdAmt;
	}
	public ArrayList<FeeTypesList> getFeeList() {
		return feeList;
	}
	public void setFeeList(ArrayList<FeeTypesList> feeList) {
		this.feeList = feeList;
	}
	public String getNotify() {
		return notify;
	}
	public void setNotify(String notify) {
		this.notify = notify;
	}
	public String getChannel() {
		return channel;
	}
	public void setChannel(String channel) {
		this.channel = channel;
	}
	public Character getLateFeeAppl() {
		return lateFeeAppl;
	}
	public void setLateFeeAppl(Character lateFeeAppl) {
		this.lateFeeAppl = lateFeeAppl;
	}
	public String getOverDueDate() {
		return overDueDate;
	}
	public void setOverDueDate(String overDueDate) {
		this.overDueDate = overDueDate;
	}
	public String getReqInstnId() {
		return reqInstnId;
	}
	public void setReqInstnId(String reqInstnId) {
		this.reqInstnId = reqInstnId;
	}	
	public String getReqType() {
		return reqType;
	}
	public void setReqType(String reqType) {
		this.reqType = reqType;
	}
	@Override
	public String toString() {
		return "ProcessPaymentVO [msgType=" + msgType + ", traceFlg=" + traceFlg + ", traceFileName=" + traceFileName
				+ ", txnType=" + txnType + ", eventId=" + eventId + ", date=" + date + ", time=" + time + ", stan="
				+ stan + ", RRN=" + RRN + ", msgHash=" + msgHash + ", origDeviceId=" + origDeviceId
				+ ", origDeviceType=" + origDeviceType + ", token=" + token + ", instnId=" + instnId + ", userId="
				+ userId + ", fmtUserId=" + fmtUserId + ", mobileNum=" + mobileNum + ", acquiringDevice="
				+ acquiringDevice + ", note=" + note + ", transferAmt=" + transferAmt + ", discount=" + discount
				+ ", fee=" + fee + ", total=" + total + ", revAmt=" + revAmt + ", revdAmt=" + revdAmt + ", crncy="
				+ crncy + ", store_id=" + store_id + ", subVent=" + subVent + ", subvent_amount=" + subvent_amount
				+ ", payeeList=" + payeeList + ", payerList=" + payerList + ", status=" + status + ", reference="
				+ reference + ", paymentReference=" + paymentReference + ", shortPaymentReference="
				+ shortPaymentReference + ", revReference=" + revReference + ", createdDate=" + createdDate
				+ ", invoiceDate=" + invoiceDate + ", invoiceUptoDate=" + invoiceUptoDate + ", invoiceAmt=" + invoiceAmt
				+ ", responseCode=" + responseCode + ", responseMsg=" + responseMsg + ", addnlInfo=" + addnlInfo
				+ ", reqId=" + reqId + ", ResendMessageData=" + ResendMessageData + ", feeList=" + feeList + ", notify="
				+ notify + ", channel=" + channel + ", lateFeeAppl=" + lateFeeAppl + ", overDueDate=" + overDueDate
				+ ", agentEmail=" + agentEmail + ", reqInstnId=" + reqInstnId + ", reqType=" + reqType +"]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		ProcessPaymentVO process = (ProcessPaymentVO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			
			switch(cookies[i].getName()) {
			case "user_id" :
				process.userId = cookies[i].getValue();
				break;
			case "instn_id" :
				process.instnId = cookies[i].getValue();
				break;
			case "token" :
				process.token = cookies[i].getValue();
				break;
			case "fmt_user_id" :
				process.fmtUserId = cookies[i].getValue();
				break;
			case "master_instn" :
				process.reqInstnId = cookies[i].getValue();
			default:
				;
			}
		}
		return process;
	}
}

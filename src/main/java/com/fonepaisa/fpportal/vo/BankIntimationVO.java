package com.fonepaisa.fpportal.vo;

import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;

public class BankIntimationVO {
	private ProcessPaymentVO processPaymentVO;
	private String bankId;
	private String bankAcct;
	private String bankMsgVirtualAcct;
	private String crDrInd;
	private String virtualId;
	private String virtual_Acct;
	private String eventId;
	private String instnId;
	private String responseCode;
	private String responseDesc;
	public ProcessPaymentVO getProcessPaymentVO() {
		return processPaymentVO;
	}
	public void setProcessPaymentVO(ProcessPaymentVO processPaymentVO) {
		this.processPaymentVO = processPaymentVO;
	}
	public String getBankId() {
		return bankId;
	}
	public void setBankId(String bankId) {
		this.bankId = bankId;
	}
	public String getBankAcct() {
		return bankAcct;
	}
	public void setBankAcct(String bankAcct) {
		this.bankAcct = bankAcct;
	}
	
	public String getVirtual_Acct() {
		return virtual_Acct;
	}
	public void setVirtual_Acct(String virtualAcct) {
		this.virtual_Acct = virtualAcct;
	}
	public String getVirtualId() {
		return virtualId;
	}
	public void setVirtualId(String virtualId) {
		this.virtualId = virtualId;
	}
	public String getEventId() {
		return eventId;
	}
	public void setEventId(String eventId) {
		this.eventId = eventId;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getCrDrInd() {
		return crDrInd;
	}
	public void setCrDrInd(String crDrInd) {
		this.crDrInd = crDrInd;
	}
	public String getResponseCode() {
		return responseCode;
	}
	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}
	public String getResponseDesc() {
		return responseDesc;
	}
	public void setResponseDesc(String responseDesc) {
		this.responseDesc = responseDesc;
	}
	public String getBankMsgVirtualAcct() {
		return bankMsgVirtualAcct;
	}
	public void setBankMsgVirtualAcct(String bankMsgVirtualAcct) {
		this.bankMsgVirtualAcct = bankMsgVirtualAcct;
	}
	
	
	
}

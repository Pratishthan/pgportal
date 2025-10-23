package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.entity.Institution_Interface_Table;
import com.fonepaisa.fpportal.vo.BankIntimationVO;

public class PaymentIntimationDTO {
	private ArrayList <BankIntimationVO> bankIntimationList;
	private String hashInput;
	private String msgHash;
	private String inputMsg;
	private String outputMsg;
	private String instnId;
	private String response;
	private String responseCode;
	private String msgId;
	private boolean authorize;
	private Institution_Interface_Table instnInterface;
	public String getHashInput() {
		return hashInput;
	}
	public void setHashInput(String hashInput) {
		this.hashInput = hashInput;
	}
	public String getMsgHash() {
		return msgHash;
	}
	public void setMsgHash(String msgHash) {
		this.msgHash = msgHash;
	}
	public String getInputMsg() {
		return inputMsg;
	}
	public void setInputMsg(String inputMsg) {
		this.inputMsg = inputMsg;
	}
	public String getOutputMsg() {
		return outputMsg;
	}
	public void setOutputMsg(String outputMsg) {
		this.outputMsg = outputMsg;
	}
	public ArrayList <BankIntimationVO> getBankIntimationList() {
		return bankIntimationList;
	}
	public void setBankIntimationList(ArrayList <BankIntimationVO> bankIntimationList) {
		this.bankIntimationList = bankIntimationList;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getResponse() {
		return response;
	}
	public void setResponse(String response) {
		this.response = response;
	}
	public String getResponseCode() {
		return responseCode;
	}
	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}
	public String getMsgId() {
		return msgId;
	}
	public void setMsgId(String msgId) {
		this.msgId = msgId;
	}
	public Institution_Interface_Table getInstnInterface() {
		return instnInterface;
	}
	public void setInstnInterface(Institution_Interface_Table instnInterface) {
		this.instnInterface = instnInterface;
	}
	public boolean isAuthorize() {
		return authorize;
	}
	public void setAuthorize(boolean authorize) {
		this.authorize = authorize;
	}
}

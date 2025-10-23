package com.fonepaisa.fpportal.dto;

public class VirtualAccountSimulationDTO {
	
	private String remitter_AccountNo;
	private String client_AccountNo;
	private String credit_AccountNo;
	private Double amount;
	private String iec_Status;
	private String credit_Time;
	private String challan_CODE;
	private String remitter_UTR;
	private String remitter_Name;
	private String request_ID;
	private String challan_NO;
	private String pay_Method;		
	private String resp_code;
	private String resp_msg;
	
	public String getRemitter_AccountNo() {
		return remitter_AccountNo;
	}
	public void setRemitter_AccountNo(String remitter_AccountNo) {
		this.remitter_AccountNo = remitter_AccountNo;
	}
	public String getClient_AccountNo() {
		return client_AccountNo;
	}
	public void setClient_AccountNo(String client_AccountNo) {
		this.client_AccountNo = client_AccountNo;
	}
	public String getCredit_AccountNo() {
		return credit_AccountNo;
	}
	public void setCredit_AccountNo(String credit_AccountNo) {
		this.credit_AccountNo = credit_AccountNo;
	}
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	public String getIec_Status() {
		return iec_Status;
	}
	public void setIec_Status(String iec_Status) {
		this.iec_Status = iec_Status;
	}
	public String getCredit_Time() {
		return credit_Time;
	}
	public void setCredit_Time(String credit_Time) {
		this.credit_Time = credit_Time;
	}
	public String getChallan_CODE() {
		return challan_CODE;
	}
	public void setChallan_CODE(String challan_CODE) {
		this.challan_CODE = challan_CODE;
	}
	public String getRemitter_UTR() {
		return remitter_UTR;
	}
	public void setRemitter_UTR(String remitter_UTR) {
		this.remitter_UTR = remitter_UTR;
	}
	public String getRemitter_Name() {
		return remitter_Name;
	}
	public void setRemitter_Name(String remitter_Name) {
		this.remitter_Name = remitter_Name;
	}
	public String getRequest_ID() {
		return request_ID;
	}
	public void setRequest_ID(String request_ID) {
		this.request_ID = request_ID;
	}
	public String getChallan_NO() {
		return challan_NO;
	}
	public void setChallan_NO(String challan_NO) {
		this.challan_NO = challan_NO;
	}
	public String getPay_Method() {
		return pay_Method;
	}
	public void setPay_Method(String pay_Method) {
		this.pay_Method = pay_Method;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	@Override
	public String toString() {
		return "VirtualAccountSimulationDTO [remitter_AccountNo="
				+ remitter_AccountNo + ", client_AccountNo=" + client_AccountNo
				+ ", credit_AccountNo=" + credit_AccountNo + ", amount="
				+ amount + ", iec_Status=" + iec_Status + ", credit_Time="
				+ credit_Time + ", challan_CODE=" + challan_CODE
				+ ", remitter_UTR=" + remitter_UTR + ", remitter_Name="
				+ remitter_Name + ", request_ID=" + request_ID
				+ ", challan_NO=" + challan_NO + ", pay_Method=" + pay_Method
				+ ", resp_code=" + resp_code + ", resp_msg=" + resp_msg + "]";
	}
		
}

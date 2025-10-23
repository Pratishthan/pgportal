package com.fonepaisa.fpportal.dto;


public class CustomerReportDTO{
	private String mbInclList;
	private String emInclList;
	private String merInclList;
	private String fromDate;
	private String endDate;
	private int totalRecords;
	private String respCode;
	private String respMsg;
	
	public String getMbInclList() {
		return mbInclList;
	}
	public void setMbInclList(String mbInclList) {
		this.mbInclList = mbInclList;
	}
	public String getEmInclList() {
		return emInclList;
	}
	public void setEmInclList(String emInclList) {
		this.emInclList = emInclList;
	}
	public String getMerInclList() {
		return merInclList;
	}
	public void setMerInclList(String merInclList) {
		this.merInclList = merInclList;
	}
	public String getFromDate() {
		return fromDate;
	}
	public void setFromDate(String fromDate) {
		this.fromDate = fromDate;
	}
	public String getEndDate() {
		return endDate;
	}
	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}
	public int getTotalRecords() {
		return totalRecords;
	}
	public void setTotalRecords(int totalRecords) {
		this.totalRecords = totalRecords;
	}
	public String getRespCode() {
		return respCode;
	}
	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	public String getRespMsg() {
		return respMsg;
	}
	public void setRespMsg(String respMsg) {
		this.respMsg = respMsg;
	}
	@Override
	public String toString() {
		return "CustomerMonthlyReportDTO [mbInclList=" + mbInclList
				+ ", emInclList=" + emInclList + ", fromDate=" + fromDate
				+ ", endDate=" + endDate + ", respCode=" + respCode
				+ ", respMsg=" + respMsg + "]";
	}
	
		
}
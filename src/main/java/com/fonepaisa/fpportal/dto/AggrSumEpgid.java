package com.fonepaisa.fpportal.dto;


public class AggrSumEpgid{
	
	private String epgid;
	private String epgname;
	private String date;
	private String amt;
	private String xfer_date;
	public String getEpgid() {
		return epgid;
	}
	public void setEpgid(String epgid) {
		this.epgid = epgid;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getAmt() {
		return amt;
	}
	public void setAmt(String amt) {
		this.amt = amt;
	}
	public String getEpgname() {
		return epgname;
	}
	public void setEpgname(String epgname) {
		this.epgname = epgname;
	}
	public String getXfer_date() {
		return xfer_date;
	}
	public void setXfer_date(String xfer_date) {
		this.xfer_date = xfer_date;
	}
	@Override
	public String toString() {
		return "AggrSumEpgid [epgid=" + epgid + ", epgname=" + epgname
				+ ", date=" + date + ", amt=" + amt + ", xfer_date="
				+ xfer_date + "]";
	}

	
	
}
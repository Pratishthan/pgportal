package com.fonepaisa.fpportal.dto;

import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

public class EPGM{
	
	private String epgid;
	private String pgid;
	private String epgname;
	private Character merchOnbReqd;
	public String getEpgid() {
		return epgid;
	}
	public void setEpgid(String epgid) {
		this.epgid = epgid;
	}
	public String getPgid() {
		return pgid;
	}
	public void setPgid(String pgid) {
		this.pgid = pgid;
	}
	public String getEpgname() {
		return epgname;
	}
	public void setEpgname(String epgname) {
		this.epgname = epgname;
	}
	public Character getMerchOnbReqd() {
		return merchOnbReqd;
	}
	public void setMerchOnbReqd(Character merchOnbReqd) {
		this.merchOnbReqd = merchOnbReqd;
	}
	@Override
	public String toString() {
		return "EPGM [epgid=" + epgid + ", pgid=" + pgid + ", epgname="
				+ epgname + ", merch_onb_reqd=" + merchOnbReqd + "]";
	}
}
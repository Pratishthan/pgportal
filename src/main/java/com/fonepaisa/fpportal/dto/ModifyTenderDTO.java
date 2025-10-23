package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("ModifyTenderDTO")
public class ModifyTenderDTO extends CommonDTO implements HeaderFilterInterface{
	private String tender_id;
	private String status;
	private ArrayList<String> bidder_id_list;
	public String getTender_id() {
		return tender_id;
	}
	public void setTender_id(String tender_id) {
		this.tender_id = tender_id;
	}
	
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	
	public ArrayList<String> getBidder_id_list() {
		return bidder_id_list;
	}
	public void setBidder_id_list(ArrayList<String> bidder_id_list) {
		this.bidder_id_list = bidder_id_list;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "VerifyTenderDTO [ "+super.toString()+" tender_id=" + tender_id + ", status=" + status
				+ ", bidder_id_list=" + bidder_id_list + "]";
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		ModifyTenderDTO process = (ModifyTenderDTO)dto;
		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
		for(int i=0 ; i<cookies.length ; i++) {
			switch(cookies[i].getName()) {
			case "user_id" :
				process.setUser_id(cookies[i].getValue());
				break;
			case "instn_id" :
				process.setInstn_id(cookies[i].getValue());
				break;
			case "token" :
				process.setToken(cookies[i].getValue());
				break;
			case "fmt_user_id" :
				process.setFmt_user_id(cookies[i].getValue());
				break;
			default:
				;
			}
		}
		return process;
	}
}

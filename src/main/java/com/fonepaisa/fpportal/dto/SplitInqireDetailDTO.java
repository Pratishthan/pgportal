package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.entity.SPDI;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("SplitInqireDetailDTO")
public class SplitInqireDetailDTO  extends CommonDTO implements HeaderFilterInterface {
	private ArrayList<SPDI> tran_list;
	private ArrayList<String> merchant_id_list;
	private String has_merchants;
	private String start_date;
	private String end_date;
	private String split_payout_reference;
	private boolean exclude_merchant;
	public ArrayList<SPDI> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<SPDI> tran_list) {
		this.tran_list = tran_list;
	}
	public ArrayList<String> getMerchant_id_list() {
		return merchant_id_list;
	}
	public void setMerchant_id_list(ArrayList<String> merchant_id_list) {
		this.merchant_id_list = merchant_id_list;
	}
	
	public String getHas_merchants() {
		return has_merchants;
	}
	public void setHas_merchants(String has_merchants) {
		this.has_merchants = has_merchants;
	}
	public String getStart_date() {
		return start_date;
	}
	public void setStart_date(String start_date) {
		this.start_date = start_date;
	}
	public String getEnd_date() {
		return end_date;
	}
	public void setEnd_date(String end_date) {
		this.end_date = end_date;
	}
	
	public String getSplit_payout_reference() {
		return split_payout_reference;
	}
	public void setSplit_payout_reference(String split_payout_reference) {
		this.split_payout_reference = split_payout_reference;
	}
	public boolean isExclude_merchant() {
		return exclude_merchant;
	}
	public void setExclude_merchant(boolean exclude_merchant) {
		this.exclude_merchant = exclude_merchant;
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public String toString() {
		return "SplitInqireDetailDTO [tran_list=" + tran_list
				+ ", merchant_id_list=" + merchant_id_list + ", has_merchants="
				+ has_merchants + ", start_date=" + start_date + ", end_date="
				+ end_date + ", split_payout_reference="
				+ split_payout_reference + ", exclude_merchant="
				+ exclude_merchant + "]";
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		SplitInqireDetailDTO process = (SplitInqireDetailDTO)dto;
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
			case "merchant_id_list":
				process.has_merchants = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
}

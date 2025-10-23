package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.exception.PortalException;
@Service("PayoutBankDetailDTO")
public class PayoutBankDetailDTO extends CommonDTO implements HeaderFilterInterface {
	private ArrayList<BPI> tran_list;
	private ArrayList<String> merchant_id_list;
	private String has_merchant;
	private String utr_number;
	private String start_date;
	private String end_date;
	private boolean exclude_merchant;
	private boolean is_explode;
	public boolean isIs_explode() {
		return is_explode;
	}
	public void setIs_explode(boolean is_explode) {
		this.is_explode = is_explode;
	}
	public ArrayList<BPI> getTran_list() {
		return tran_list;
	}
	public void setTran_list(ArrayList<BPI> tran_list) {
		this.tran_list = tran_list;
	}
	
	public ArrayList<String> getMerchant_id_list() {
		return merchant_id_list;
	}
	public void setMerchant_id_list(ArrayList<String> merchant_id_list) {
		this.merchant_id_list = merchant_id_list;
	}
	public String getHas_merchant() {
		return has_merchant;
	}
	public void setHas_merchant(String has_merchant) {
		this.has_merchant = has_merchant;
	}
	public String getUtr_number() {
		return utr_number;
	}
	public void setUtr_number(String utr_number) {
		this.utr_number = utr_number;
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
		return "PayoutBankDetailDTO [tran_list=" + tran_list
				+ ", merchant_id_list=" + merchant_id_list + ", has_merchant="
				+ has_merchant + ", utr_number=" + utr_number + ", start_date="
				+ start_date + ", end_date=" + end_date + ", exclude_merchant="
				+ exclude_merchant + "]";
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		PayoutBankDetailDTO process = (PayoutBankDetailDTO)dto;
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
				process.has_merchant = cookies[i].getValue();
				break;
			default:
				;
			}
		}
		return process;
	}
}

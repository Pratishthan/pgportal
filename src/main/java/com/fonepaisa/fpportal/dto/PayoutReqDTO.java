package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("payoutReqDTO")
public class PayoutReqDTO implements HeaderFilterInterface {

	private String from_date;
	private String to_date;
	private String merchantId;
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_id;
	private String device_type;
	private String token;
	private String fileLoc;
    private Boolean mdr_calculated;
    private String  respCode;
	private String  respMsg;
    private ArrayList<Payout_indvidualdetail_list> tran_list;
    
	
	public Boolean getMdr_calculated() {
		return mdr_calculated;
	}
	public void setMdr_calculated(Boolean mdr_calculated) {
		this.mdr_calculated = mdr_calculated;
	}
	public String getFileLoc() {
		return fileLoc;
	}
	public void setFileLoc(String fileLoc) {
		this.fileLoc = fileLoc;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	
	public String getFrom_date() {
		return from_date;
	}
	public void setFrom_date(String from_date) {
		this.from_date = from_date;
	}
	public String getTo_date() {
		return to_date;
	}
	public void setTo_date(String to_date) {
		this.to_date = to_date;
	}
	public String getMerchantId() {
		return merchantId;
	}
	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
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
		public ArrayList<Payout_indvidualdetail_list> getTran_list() {
			return tran_list;
		}
		public void setTran_list(ArrayList<Payout_indvidualdetail_list> tran_list) {
			this.tran_list = tran_list;
		}

		@Override
		public String toString() {
			return "PayoutReqDTO [from_date=" + from_date + ", to_date="
					+ to_date + ", merchantId=" + merchantId + ", instn_id="
					+ instn_id + ", user_id=" + user_id + ", fmt_user_id="
					+ fmt_user_id + ", device_id=" + device_id
					+ ", device_type=" + device_type + ", token=" + token
					+ ", fileLoc=" + fileLoc + ", mdr_calculated="
					+ mdr_calculated + ", respCode=" + respCode + ", respMsg="
					+ respMsg + ", tran_list=" + tran_list + "]";
		}
		@Override
		public boolean validateHeader(HttpServletRequest request)
				throws PortalException {
			// TODO Auto-generated method stub
			return false;
		}
		@Override
		public Object extractAuthInfo(HttpServletRequest request, Object dto)
				throws PortalException {
			PayoutReqDTO process = (PayoutReqDTO)dto;
			Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
			for(int i=0 ; i<cookies.length ; i++) {
				
				switch(cookies[i].getName()) {
				case "user_id" :
					process.user_id = cookies[i].getValue();
					break;
				case "instn_id" :
					process.instn_id = cookies[i].getValue();
					break;
				case "token" :
					process.token = cookies[i].getValue();
					break;
				case "fmt_user_id" :
					process.fmt_user_id = cookies[i].getValue();
					break;
				default:
					;
				}
			}
			return process;
		}

	
}

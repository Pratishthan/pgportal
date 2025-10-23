package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("SchoolBulkRaiseDTO")
public class SchoolBulkRaiseDTO implements HeaderFilterInterface {
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_id;
	private String device_type;
	private String token;
	private String School_Standard;
	private String School_Section;
	private String amount;
	private ArrayList<FeeTypesList> fee_list;
	private ArrayList<FeesComponentTable> output_list;
	private int total_records;
	private String remarks;
	private String due_date;
    private String  respCode;
	private String  respMsg;
	private String fee_list_json;
	private Character late_Fee_Appl;
	private String over_due_date;
	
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
	public String getSchool_Standard() {
		return School_Standard;
	}
	public void setSchool_Standard(String school_Standard) {
		School_Standard = school_Standard;
	}
	public String getSchool_Section() {
		return School_Section;
	}
	public void setSchool_Section(String school_Section) {
		School_Section = school_Section;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public ArrayList<FeeTypesList> getFee_list() {
		return fee_list;
	}
	public void setFee_list(ArrayList<FeeTypesList> fee_list) {
		this.fee_list = fee_list;
	}
	public ArrayList<FeesComponentTable> getOutput_list() {
		return output_list;
	}
	public void setOutput_list(ArrayList<FeesComponentTable> output_list) {
		this.output_list = output_list;
	}
	public int getTotal_records() {
		return total_records;
	}
	public void setTotal_records(int total_records) {
		this.total_records = total_records;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getDue_date() {
		return due_date;
	}
	public void setDue_date(String due_date) {
		this.due_date = due_date;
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
	public String getFee_list_json() {
		return fee_list_json;
	}
	public void setFee_list_json(String fee_list_json) {
		this.fee_list_json = fee_list_json;
	}
	public Character getLate_Fee_Appl() {
		return late_Fee_Appl;
	}
	public void setLate_Fee_Appl(Character late_Fee_Appl) {
		this.late_Fee_Appl = late_Fee_Appl;
	}
	public String getOver_due_date() {
		return over_due_date;
	}
	public void setOver_due_date(String over_due_date) {
		this.over_due_date = over_due_date;
	}
	@Override
	public String toString() {
		return "SchoolBulkRaiseDTO [instn_id=" + instn_id + ", user_id="
				+ user_id + ", fmt_user_id=" + fmt_user_id + ", device_id="
				+ device_id + ", device_type=" + device_type + ", token="
				+ token + ", School_Standard=" + School_Standard
				+ ", School_Section=" + School_Section + ", amount=" + amount
				+ ", fee_list=" + fee_list + ", output_list=" + output_list
				+ ", total_records=" + total_records + ", remarks=" + remarks
				+ ", due_date=" + due_date + ", respCode=" + respCode
				+ ", respMsg=" + respMsg + ", fee_list_json=" + fee_list_json
				+ ", late_Fee_Appl=" + late_Fee_Appl + ", over_due_date="
				+ over_due_date + "]";
	}
	@Override
	public boolean validateHeader(HttpServletRequest request)
			throws PortalException {
		return false;
	}
	@Override
	public Object extractAuthInfo(HttpServletRequest request, Object dto)
			throws PortalException {
		SchoolBulkRaiseDTO process = (SchoolBulkRaiseDTO)dto;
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

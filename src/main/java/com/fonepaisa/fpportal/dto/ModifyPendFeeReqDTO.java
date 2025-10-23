package com.fonepaisa.fpportal.dto;

import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("ModifyPendFeeReqDTO")
public class ModifyPendFeeReqDTO implements HeaderFilterInterface {
	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_type;
	private String device_id;
	private String token;
	private ArrayList<ModifyPendFeeSubList> feeList;
	private Long serNo;
	private String admNo;
	private String payRef;
	private String std;
	private String sect;
	private String name;
	private String exp_date;
	private String late_Fee_Appl;
	private String over_due_date;
	private String g_name;
	private Double fees;
	private String feeTypesList;
	private String yoa;
	private String satisfyPayment;
	private String newPayRef;
	private String oldInvoiceId;
    private String respCode;
	private String respMsg;
	
	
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
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public ArrayList<ModifyPendFeeSubList> getFeeList() {
		return feeList;
	}
	public void setFeeList(ArrayList<ModifyPendFeeSubList> feeList) {
		this.feeList = feeList;
	}
	public Long getSerNo() {
		return serNo;
	}
	public void setSerNo(Long serNo) {
		this.serNo = serNo;
	}
	public String getAdmNo() {
		return admNo;
	}
	public void setAdmNo(String admNo) {
		this.admNo = admNo;
	}
	public String getPayRef() {
		return payRef;
	}
	public void setPayRef(String payRef) {
		this.payRef = payRef;
	}
	public String getStd() {
		return std;
	}
	public void setStd(String std) {
		this.std = std;
	}
	public String getSect() {
		return sect;
	}
	public void setSect(String sect) {
		this.sect = sect;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getExp_date() {
		return exp_date;
	}
	public void setExp_date(String exp_date) {
		this.exp_date = exp_date;
	}
	public String getLate_Fee_Appl() {
		return late_Fee_Appl;
	}
	public void setLate_Fee_Appl(String late_Fee_Appl) {
		this.late_Fee_Appl = late_Fee_Appl;
	}
	public String getOver_due_date() {
		return over_due_date;
	}
	public void setOver_due_date(String over_due_date) {
		this.over_due_date = over_due_date;
	}
	public String getG_name() {
		return g_name;
	}
	public void setG_name(String g_name) {
		this.g_name = g_name;
	}
	public Double getFees() {
		return fees;
	}
	public void setFees(Double fees) {
		this.fees = fees;
	}
	public String getFeeTypesList() {
		return feeTypesList;
	}
	public void setFeeTypesList(String feeTypesList) {
		this.feeTypesList = feeTypesList;
	}
	public String getYoa() {
		return yoa;
	}
	public void setYoa(String yoa) {
		this.yoa = yoa;
	}
	public String getSatisfyPayment() {
		return satisfyPayment;
	}
	public void setSatisfyPayment(String satisfyPayment) {
		this.satisfyPayment = satisfyPayment;
	}
	public String getNewPayRef() {
		return newPayRef;
	}
	public void setNewPayRef(String newPayRef) {
		this.newPayRef = newPayRef;
	}
	public String getOldInvoiceId() {
		return oldInvoiceId;
	}
	public void setOldInvoiceId(String oldInvoiceId) {
		this.oldInvoiceId = oldInvoiceId;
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
		return "ModifyPendFeeReqDTO [instn_id=" + instn_id + ", user_id="
				+ user_id + ", fmt_user_id=" + fmt_user_id + ", device_type="
				+ device_type + ", device_id=" + device_id + ", token=" + token
				+ ", feeList=" + feeList + ", serNo=" + serNo + ", admNo="
				+ admNo + ", payRef=" + payRef + ", std=" + std + ", sect="
				+ sect + ", name=" + name + ", exp_date=" + exp_date
				+ ", late_Fee_Appl=" + late_Fee_Appl + ", over_due_date="
				+ over_due_date + ", g_name=" + g_name + ", fees=" + fees
				+ ", feeTypesList=" + feeTypesList + ", yoa=" + yoa
				+ ", satisfyPayment=" + satisfyPayment + ", newPayRef="
				+ newPayRef + ", oldInvoiceId=" + oldInvoiceId + ", respCode="
				+ respCode + ", respMsg=" + respMsg + "]";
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
		ModifyPendFeeReqDTO process = (ModifyPendFeeReqDTO)dto;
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

package com.fonepaisa.portal.dto.process;


import com.fonepaisa.portal.dto.FileMaintenanceDTO;

public class ExceptionHandlerDTO extends FileMaintenanceDTO{
	private String seq_no;
	private String req_type_data;
	private String req_id;
	private String dataJson;
	private String excp_reason;
	private String excp_code;
	private String device_type; 
	private String fp_ref;
	private String ext_ref;
	private Double tran_amt;
	private String user_dtls;
	private String remarks;
	private String action;
	private String app_type; 
	private String category;
	private String severity;
	public ExceptionHandlerDTO(){
		super();
		seq_no = "";
		req_type_data = "";
		req_id = "";
		dataJson = "";
		excp_reason = "";
		excp_code = "";
		device_type = "";
		fp_ref = "";
		ext_ref = "";
		tran_amt = 0.0;
		user_dtls = "";
		remarks = "";
		action = "";
		app_type = "";
		category = "";
		severity = "";
	}
	public String getSeq_no() {
		return seq_no;
	}

	public void setSeq_no(String seq_no) {
		this.seq_no = seq_no;
	}
	public String getReq_type_data() {
		return req_type_data;
	}
	public void setReq_type_data(String req_type_data) {
		this.req_type_data = req_type_data;
	}
	public String getReq_id() {
		return req_id;
	}
	public void setReq_id(String req_id) {
		this.req_id = req_id;
	}
	public String getDataJson() {
		return dataJson;
	}
	public void setDataJson(String dataJson) {
		this.dataJson = dataJson;
	}
	public String getExcp_reason() {
		return excp_reason;
	}
	public void setExcp_reason(String excp_reason) {
		this.excp_reason = excp_reason;
	}
	public String getExcp_code() {
		return excp_code;
	}
	public void setExcp_code(String excp_code) {
		this.excp_code = excp_code;
	}
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	public String getFp_ref() {
		return fp_ref;
	}
	public void setFp_ref(String fp_ref) {
		this.fp_ref = fp_ref;
	}
	public String getExt_ref() {
		return ext_ref;
	}
	public void setExt_ref(String ext_ref) {
		this.ext_ref = ext_ref;
	}
	public Double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(Double tran_amt) {
		this.tran_amt = tran_amt;
	}
	public String getUser_dtls() {
		return user_dtls;
	}
	public void setUser_dtls(String user_dtls) {
		this.user_dtls = user_dtls;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}
	public String getApp_type() {
		return app_type;
	}
	public void setApp_type(String app_type) {
		this.app_type = app_type;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public String getSeverity() {
		return severity;
	}
	public void setSeverity(String severity) {
		this.severity = severity;
	}
	
	
	
	
}
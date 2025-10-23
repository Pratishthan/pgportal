package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class EHTListDTO extends InquiryRequestDTO{
	private ArrayList<EHTFetchedData> requests;
	private String raisedFromDate;
	private String raisedEndDate;
	private String handledFromDate;
	private String handledEndDate;
	private String statusList;
	private String seq_no;
	private String req_type_data;
	private String req_id;
	private String fp_ref;
	private String ext_ref;
	private String category;
	private String severity;
	
	public ArrayList<EHTFetchedData> getRequests() {
		return requests;
	}
	public void setRequests(ArrayList<EHTFetchedData> requests) {
		this.requests = requests;
	}
	public String getRaisedFromDate() {
		return raisedFromDate;
	}
	public void setRaisedFromDate(String raisedFromDate) {
		this.raisedFromDate = raisedFromDate;
	}
	public String getRaisedEndDate() {
		return raisedEndDate;
	}
	public void setRaisedEndDate(String raisedEndDate) {
		this.raisedEndDate = raisedEndDate;
	}
	public String getHandledFromDate() {
		return handledFromDate;
	}
	public void setHandledFromDate(String handledFromDate) {
		this.handledFromDate = handledFromDate;
	}
	public String getHandledEndDate() {
		return handledEndDate;
	}
	public void setHandledEndDate(String handledEndDate) {
		this.handledEndDate = handledEndDate;
	}
	public String getStatusList() {
		return statusList;
	}
	public void setStatusList(String statusList) {
		this.statusList = statusList;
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

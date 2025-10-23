package com.fonepaisa.fpportal.dto;

public class CheckTenderExpiryDTO{

private String tender_id;
private Boolean AllowPaymentToTenderFlag;
private String resp_code;
private String resp_msg;
public String getTender_id() {
	return tender_id;
}
public void setTender_id(String tender_id) {
	this.tender_id = tender_id;
}
public Boolean getAllowPaymentToTenderFlag() {
	return AllowPaymentToTenderFlag;
}
public void setAllowPaymentToTenderFlag(Boolean allowPaymentToTenderFlag) {
	AllowPaymentToTenderFlag = allowPaymentToTenderFlag;
}
public String getResp_code() {
	return resp_code;
}
public void setResp_code(String resp_code) {
	this.resp_code = resp_code;
}
public String getResp_msg() {
	return resp_msg;
}
public void setResp_msg(String resp_msg) {
	this.resp_msg = resp_msg;
}
@Override
public String toString() {
	return "CheckTenderExpiryDTO [tender_id=" + tender_id + ", AllowPaymentToTenderFlag=" + AllowPaymentToTenderFlag
			+ ", resp_code=" + resp_code + ", resp_msg=" + resp_msg + "]";
}


}

package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;
import java.util.ArrayList;

public class FetchMerchantDisclaimerDTO{

private String merch_id;
private String diclaimer_data;
private String resp_code;
private String resp_msg;
public String getMerch_id() {
	return merch_id;
}
public void setMerch_id(String merch_id) {
	this.merch_id = merch_id;
}
public String getDiclaimer_data() {
	return diclaimer_data;
}
public void setDiclaimer_data(String diclaimer_data) {
	this.diclaimer_data = diclaimer_data;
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
	return "FetchMerchantDisclaimerDTO [merch_id=" + merch_id + ", diclaimer_data=" + diclaimer_data + ", resp_code="
			+ resp_code + ", resp_msg=" + resp_msg + "]";
}


}

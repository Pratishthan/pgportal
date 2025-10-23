package com.fonepaisa.portal.dto.inquiry;

public class EPGErrReqDto {
	private String epg_id="";
	private String epg_error_mssg="";
	private char status='\0';
	private String fp_reason_code="";
	private String fp_error_mssg="";
	private int mod_count= 0;
	public String getEpg_id() {
		return epg_id;
	}
	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}
	public String getEpg_error_mssg() {
		return epg_error_mssg;
	}
	public void setEpg_error_mssg(String epg_error_mssg) {
		this.epg_error_mssg = epg_error_mssg;
	}
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	public String getFp_reason_code() {
		return fp_reason_code;
	}
	public void setFp_reason_code(String fp_reason_code) {
		this.fp_reason_code = fp_reason_code;
	}
	public String getFp_error_mssg() {
		return fp_error_mssg;
	}
	public void setFp_error_mssg(String fp_error_mssg) {
		this.fp_error_mssg = fp_error_mssg;
	}
	public int getMod_count() {
		return mod_count;
	}

	public void setMod_count(int mod_count) {
		this.mod_count = mod_count;
	}
	@Override
	public String toString() {
		return "EPGErrReqDto [epg_id=" + epg_id + ", epg_error_mssg=" + epg_error_mssg + ", status=" + status
				+ ", fp_reason_code=" + fp_reason_code + ", fp_error_mssg=" + fp_error_mssg + "]";
	}
	
}

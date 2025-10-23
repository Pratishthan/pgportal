package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class MapErrData extends BatchProcessRecordDTO{
	public String epg_id="";
	public String epg_error_msg="";
	public char status='\0';
	public int mod_count =0;
	
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
		this.mod_count = mod_count;
	}
	public String getEpg_id() {
		return epg_id;
	}
	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}
	public String getEpg_error_msg() {
		return epg_error_msg;
	}
	public void setEpg_error_msg(String epg_error_msg) {
		this.epg_error_msg = epg_error_msg;
	}
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	@Override
	public String toString() {
		return "MapErrData [epg_id=" + epg_id + ", epg_error_msg=" + epg_error_msg + ", status=" + status
				+ ", mod_count=" + mod_count + "]";
	}
	
	

}

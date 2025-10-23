package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.BatchProcessDTO;

@Component
public class MapEPGErrorMessages  extends BatchProcessDTO{
	public ArrayList<MapErrData> request;
	public String fp_reason_code="";
	
	
	public ArrayList<MapErrData> getRequest() {
		return request;
	}
	public void setRequest(ArrayList<MapErrData> request) {
		this.request = request;
	}
	public String getFp_reason_code() {
		return fp_reason_code;
	}
	public void setFp_reason_code(String fp_reason_code) {
		this.fp_reason_code = fp_reason_code;
	}
	@Override
	public String toString() {
		return "MapEPGErrorMessages [request=" + request + ", fp_reason_code=" + fp_reason_code + "]";
	}

}

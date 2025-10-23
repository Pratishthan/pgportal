package com.fonepaisa.portal.dto.inquiry;

//import java.util.ArrayList;
import java.util.List;

import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class EPGListDTO extends InquiryRequestDTO{
	private List<EPGDetailsDTO> epg_details;

	public List<EPGDetailsDTO> getEpg_details() {
		return epg_details;
	}

	public void setEpg_details(List<EPGDetailsDTO> epg_details) {
		this.epg_details = epg_details;
	}
}

package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class BankAccsListDTO extends InquiryRequestDTO{
	private ArrayList<BAM> accts_list;

	public ArrayList<BAM> getAccts_list() {
		return accts_list;
	}
	public void setAccts_list(ArrayList<BAM> accts_list) {
		this.accts_list = accts_list;
	}
	
}

package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;

public class TestBatchProcessDTO extends BatchProcessDTO {
	private ArrayList<TestBatchProcessRecordDTO> record_list;

	public ArrayList<TestBatchProcessRecordDTO> getRecord_list() {
		return record_list;
	}

	public void setRecord_list(ArrayList<TestBatchProcessRecordDTO> record_list) {
		this.record_list = record_list;
	} 
}

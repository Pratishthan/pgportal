package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class TestBatchProcessRecordDTO extends BatchProcessRecordDTO{
	private Integer record_num;

	public Integer getRecord_num() {
		return record_num;
	}

	public void setRecord_num(Integer record_num) {
		this.record_num = record_num;
	}
}

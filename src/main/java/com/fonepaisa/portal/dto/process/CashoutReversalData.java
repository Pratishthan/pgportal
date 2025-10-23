package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class CashoutReversalData extends BatchProcessRecordDTO{
String urn ;

public String getUrn() {
	return urn;
}

public void setUrn(String urn) {
	this.urn = urn;
}

}

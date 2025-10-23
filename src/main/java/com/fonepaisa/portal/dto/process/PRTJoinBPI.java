package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class PRTJoinBPI extends BatchProcessRecordDTO {
	private BPI bpi;
	private PRT prt;
	
	public PRTJoinBPI(BPI bpi, PRT prt) {
		this.bpi  = bpi;
		this.prt = prt;
	}


	public BPI getBpi() {
		return bpi;
	}
	public void setBpi(BPI bpi) {
		this.bpi = bpi;
	}
	public PRT getPrt() {
		return prt;
	}
	public void setPrt(PRT prt) {
		this.prt = prt;
	}
	
}

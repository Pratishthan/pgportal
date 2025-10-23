package com.fonepaisa.portal.dto.common;

import com.fonepaisa.portal.db.core.CDMT;
import com.fonepaisa.portal.db.core.POS;

public class CDMT_POS {
	private POS POS_device_table;
	private CDMT device_mgmt_table;
	public CDMT_POS(POS pos, CDMT cdmt) {
		this.POS_device_table  = pos;
		this.device_mgmt_table = cdmt;
	}
	public POS getPOS_device_table() {
		return POS_device_table;
	}
	public void setPOS_device_table(POS pOS_device_table) {
		POS_device_table = pOS_device_table;
	}
	public CDMT getDevice_mgmt_table() {
		return device_mgmt_table;
	}
	public void setDevice_mgmt_table(CDMT device_mgmt_table) {
		this.device_mgmt_table = device_mgmt_table;
	}
	
	
}

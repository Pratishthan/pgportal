package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.FileMaintenanceDTO;

public class FetchNotifTemplateDetailsDTO extends  FileMaintenanceDTO{
	private String merch_id;
	private String notif_data;
	
	public FetchNotifTemplateDetailsDTO(){
		super();
		//merch_id="";
	} 

	public String getMerch_id() {
		return merch_id;
	}

	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
	}

	public String getNotif_data() {
		return notif_data;
	}

	public void setNotif_data(String notif_data) {
		this.notif_data = notif_data;
	}

	@Override
	public String toString() {
		return "FetchNotifTemplateDetailsDTO [merch_id=" + merch_id + ", notif_data=" + notif_data + "]";
	}

	
}

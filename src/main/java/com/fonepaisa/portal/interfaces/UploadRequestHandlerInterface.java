package com.fonepaisa.portal.interfaces;

import com.fonepaisa.portal.exception.PortalException;

public interface UploadRequestHandlerInterface {
	public boolean arrayToTable(String arr[], 
			String dateFormat, String user_id, String instn_id, Long ser_num,String evt_id) 
					throws PortalException;
	
}
package com.fonepaisa.portal.interfaces;

import java.util.List;

import com.fonepaisa.portal.exception.PortalException;

public interface UploadRequestUpdateHandlerInterface {
	public boolean arrayToTable(String arr[], String dateFormat, String user_id, String instn_id, Long ser_num) throws PortalException;
	public String getSelectQuery(Object entity) throws PortalException;
	public Object getUpdateObj(List<Object> fetchedList,Object upldObj,String user_id, String instn_id) throws PortalException;
}
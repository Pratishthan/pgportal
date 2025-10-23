package com.fonepaisa.fpportal.interfaces;

import java.util.List;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.exception.PortalException;

public interface BulkProcessCSVInterface {
	public boolean validate(Object obj);
	public List<?> fetch(Object obj, UautDAO uautDAO) throws java.text.ParseException;
	public void process(Object obj, List<?> lst, UautDAO uautDAO) throws PortalException;
	public Object createRequestObj(Object apiDTO, Object obj);
}
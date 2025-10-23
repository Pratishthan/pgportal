package com.fonepaisa.portal.factory;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.UploadRequestUpdateHandlerInterface;

public class UploadRequestUpdateFactory {

	public static UploadRequestUpdateHandlerInterface getUploadRequestHandler(String msgName) throws PortalException {
		if (msgName.equals(Constants.SCHOOLFEEUPDATE)){
		     return new FeesComponentTable();
		}
		
		throw new PortalException(PortalException.NOT_SETUP);
	}
}

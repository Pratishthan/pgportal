package com.fonepaisa.portal.factory;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.core.EPT;
import com.fonepaisa.portal.db.core.MerchantTender;
import com.fonepaisa.portal.db.merchleads.BranchCreditsDetails;
import com.fonepaisa.portal.db.merchleads.BulkAddConsumers;
import com.fonepaisa.portal.db.merchleads.BulkAddUser;
import com.fonepaisa.portal.db.merchleads.BulkTranCreditTable;
import com.fonepaisa.portal.db.merchleads.CollectPayTable;
import com.fonepaisa.portal.db.merchleads.School_bulk_Collect;
import com.fonepaisa.portal.dto.process.CashoutRequest;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;

public class UploadRequestFactory {

	public static UploadRequestHandlerInterface getUploadRequestHandler(String msgName) throws PortalException {
		
		if (msgName.equals(Constants.COLLECTPAYUPLOAD)){
			return new CollectPayTable();
		}
		if(msgName.equals(Constants.BRANCHIOUPLOAD)) {
			return new BranchCreditsDetails();
		}
		if(msgName.equals(Constants.SCHOOLCOLLECTPAY)) {
			return new School_bulk_Collect();
		}
		if(msgName.equals(Constants.BULK_CREATE_USER)) {
			return new BulkAddUser();
		}
		if(msgName.equals(Constants.BULK_FUNDS_TRAN)) {
			return new CashoutRequest();
		}
		if(msgName.equals(Constants.BULK_TENDER_CREATE)) {
			return new MerchantTender();
		}
		if (msgName.equals(Constants.EPG_UPLOAD)) {
			return new EPT();
		}
		if(msgName.equals(Constants.BULK_TRAN_CREDIT)) {
			return new BulkTranCreditTable();
		}
		if(msgName.equals(Constants.BULK_CREATE_USERS_CONS_ROLE)) {
			return new BulkAddConsumers();
		}
		throw new PortalException(PortalException.NOT_SETUP);
	}
}

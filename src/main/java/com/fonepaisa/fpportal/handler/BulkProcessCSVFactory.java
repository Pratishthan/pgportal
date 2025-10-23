package com.fonepaisa.fpportal.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

@Service("bulkProcessCSV")
public class BulkProcessCSVFactory {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	@Autowired
	private  BulkProcessCollectPay bulkProcessCollectPay;
	@Autowired
	private  SchoolBulkProcessCollectPay schoolbulkProcessCollectPay;
	@Autowired
	private  BulkProcessPromoIn bulkProcessPromoIn;
	@Autowired
	private BulkCreateUsers bulkCreateUsers;
	@Autowired
	private BulkTranCreditProcess bulkTranCreditProcess;
	@Autowired
	private BulkFundsTranReqHandler bulkFundsTranReqHandler;
	
	public  BulkProcessCSVInterface getServiceHandler(String msgName) throws PortalException {
		if(msgName.equals(Constants.BULK_COLLECT_PAY)) {
			return bulkProcessCollectPay;
		}
		if(msgName.equals(Constants.BULK_PROMO_IN)) {
			return bulkProcessPromoIn;
		}
		if(msgName.equals(Constants.SCHOOL_BULK_COLLECT_PAY)) {
			return schoolbulkProcessCollectPay;
		}
		if(msgName.equals(Constants.BULK_CREATE_USER)) {
			return bulkCreateUsers;
		}
		if(msgName.equals(Constants.BULK_TRAN_CREDIT)) {
			return bulkTranCreditProcess;
		}
		if(msgName.equals(Constants.BULK_FUNDS_TRAN)) {
			return bulkFundsTranReqHandler;
		}
		throw new PortalException(PortalException.NOT_SETUP);
	}
}
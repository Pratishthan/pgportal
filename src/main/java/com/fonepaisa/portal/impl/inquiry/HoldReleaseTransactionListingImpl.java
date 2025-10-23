package com.fonepaisa.portal.impl.inquiry;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.HoldReleaseTransactionUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.PMETNew;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.HoldReleaseTransactionDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;
@Service
public class HoldReleaseTransactionListingImpl extends InquiryImpl implements InquiryRequestInterface{
	static Logger log = Logger.getLogger(HoldReleaseTransactionListingImpl.class.getName());
	
	@Override
	public String getType() {
		// TODO Auto-generated method stub
		return InquireConstants.UNSETTLED_TRANSACTION;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		
		//check whether epg_id is valid or not
		HoldReleaseTransactionDTO request=(HoldReleaseTransactionDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
        //validate Date
		Date fromDate=CommonUtil.validateNonMandatoryDateFormat(request.getTran_start_date(), Constants.DATE_TIME_FORMAT, PortalException.FROM_DATE_INVALID);
		Date endDate=CommonUtil.validateNonMandatoryDateFormat(request.getTran_end_date(), Constants.DATE_TIME_FORMAT, PortalException.FROM_DATE_INVALID);
		if(request.getAmount()!=null && request.getAmount()<0){		
			throw new PortalException(PortalException.INVALID_TRAN_AMOUNT);
		}
		if(CommonUtil.isSet(request.getTran_start_date())&&CommonUtil.isSet(request.getTran_end_date())) {
		if (endDate.compareTo(fromDate) < 0) {
			throw new PortalException(PortalException.INVALID_DATE_RANGE);
		}
		}
		if(!(CommonUtil.isSet(request.getMerch_id())||CommonUtil.isSet(request.getPayment_reference()))) {
			throw new PortalException(PortalException.MERCH_ID_OR_PAY_REF_MANDATORY);
		}
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		HoldReleaseTransactionDTO request=(HoldReleaseTransactionDTO)ioMsg;
		ArrayList<PMETNew> pmetResult = new ArrayList<PMETNew>();
		pmetResult = HoldReleaseTransactionUtil.fetchPayoutTransaction(portalSession,request);
		request.setRequests((HoldReleaseTransactionUtil.mapFetchData(pmetResult,portalSession)));
	
		
	}

	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		HoldReleaseTransactionDTO request=(HoldReleaseTransactionDTO)ioMsg;
		return request.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(PMETNew.class);
		metaVo.setMessageClass(HoldReleaseTransactionDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}

}

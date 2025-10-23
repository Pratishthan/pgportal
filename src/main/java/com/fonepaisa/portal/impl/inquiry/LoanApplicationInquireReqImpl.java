package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoanApplicationUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.LAT;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.AccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.LoanApplListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class LoanApplicationInquireReqImpl extends InquiryImpl implements InquiryRequestInterface {
	Logger log = Logger.getLogger(LoanApplicationInquireReqImpl.class);
	@Override
	public String getType() {
		return InquireConstants.LOAN_REQ;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		LoanApplListDTO request = (LoanApplListDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		if(!PropertyImpl.isOperations(portalSession, request.getInstn_id())) {
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE); 
		}
		Date fromDate = CommonUtil.validateNonMandatoryDateFormat(request.getLoan_req_from_date(), Constants.DATE_TIME_FORMAT, PortalException.FROM_DATE_INVALID);
		Date endDate = CommonUtil.validateNonMandatoryDateFormat(request.getLoan_req_end_date(), Constants.DATE_TIME_FORMAT, PortalException.END_DATE_INVALID);
		if (CommonUtil.isSet(request.getLoan_req_from_date()) &&
				CommonUtil.isSet(request.getLoan_req_end_date()) &&
				endDate.compareTo(fromDate) < 0) {
			throw new PortalException(PortalException.FROM_DATE_GREATER_THAN_TO_DATE);
		}
		CommonUtil.validateNonMandatoryInput(request.getLoan_appln_no(), TypeConstants.LOAN_APPL_ID_LENGTH, PortalException.INVALID_LOAN_APPLN_NO);
		CommonUtil.validateNonMandatoryInput(request.getApplicant_id(), TypeConstants.LOAN_APPLICANT_ID_LENGTH, PortalException.INVALID_APPLICANT_ID);
		if(request.getApplicant_type() !=null && !request.getApplicant_type().equals(Constants.PARTY_TYPE)
				&& !request.getApplicant_type().equals(Constants.MERCHANT_TYPE)) {
			throw new PortalException(PortalException.APPLICANT_TYPE_INVALID);
		} 
		if(request.getStatus() !=null && !request.getStatus().equals(LoanApplicationUtil.LOAN_APPROVED)
				&& !request.getStatus().equals(LoanApplicationUtil.LOAN_REQUESTED)
				&& !request.getStatus().equals(LoanApplicationUtil.LOAN_DISBURSED)) {
			throw new PortalException(PortalException.STATUS_INVALID);
		}
			
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		LoanApplListDTO request = (LoanApplListDTO)ioMsg;
		ArrayList<LAT> latList = (ArrayList<LAT>) LoanApplicationUtil.fetchLATRequests(portalSession, request.getApplicant_type(), 
				request.getApplicant_id(),request.getLoan_req_from_date(),request.getLoan_req_end_date(), 
				request.getLoan_appln_no(), request.getStatus(),InquireConstants.MAX_RECORDS_FETCH,request.getLast_index());
		if(latList.size() == InquireConstants.MAX_RECORDS_FETCH) {
			request.setMore_exists(Constants.YES);
			request.setLast_index(latList.get(InquireConstants.MAX_RECORDS_FETCH-1).getLoan_appln_no());
		}
		
		request.setRequests(LoanApplicationUtil.mapFetchData(latList, portalSession));
		return;
	}
	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession,
			InquiryRequestDTO ioMsg) {
		LoanApplListDTO request = (LoanApplListDTO)ioMsg;
		return request.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(AccountTransfersDTO.class);
		metaVo.setMessageClass(LoanApplListDTO.class);
		metaVo.setResultSetField("transaction_list");
		return metaVo;
	}

}

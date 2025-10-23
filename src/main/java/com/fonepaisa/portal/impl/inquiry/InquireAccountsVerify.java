package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.AccountVerifyUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.InactiveWalletData;
import com.fonepaisa.portal.dto.inquiry.InactiveWalletFetchDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountVerifyDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class InquireAccountsVerify extends InquiryImpl implements InquiryRequestInterface {
	public static String dateFormat 	= Constants.DATE_TIME_FORMAT;
	public static String SUCCESSFUL 	= "successful";
	public static String PENDING 		= "pending";
	public static String FAILED 		= "failed";
	public static Logger log = Logger.getLogger(InquireAccountsVerify.class.getName());
	public void validateStatus(PortalSession portalSession,String status) throws PortalException{
		if(CommonUtil.isSet(status) == false) {
			return;
		}
		if (status.equalsIgnoreCase(SUCCESSFUL)){
			return;
		}
		if (status.equalsIgnoreCase(PENDING)){
			return;
		}
		if (status.equalsIgnoreCase(FAILED)){
			return;
		}
		throw new PortalException(PortalException.INVALID_STATUS);
	}
	@Override
	public String getType() {
		return InquireConstants.ACCOUNTS_VERIFY;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		InquireAccountVerifyDTO request = (InquireAccountVerifyDTO)ioMsg;
		this.validateStatus(portalSession, request.getStatus());
		Date start_date = null;
		Date end_date = null;
		if(CommonUtil.isSet(request.getStart_date())) {
			start_date = CommonUtil.validateDateFormat(request.getStart_date(),dateFormat,PortalException.FROM_DATE_INVALID);
		}
		if(CommonUtil.isSet(request.getEnd_date())) {
			end_date 	=  CommonUtil.validateDateFormat(request.getEnd_date(),dateFormat,PortalException.END_DATE_INVALID);
		}
		// Check the date range validation 
		if(start_date != null && end_date != null) {
			if(end_date.compareTo(start_date) == -1){
				throw new PortalException(PortalException.INVALID_DATE_RANGE);
			}
		}
		
		if(CommonUtil.isSet(request.getRequest_id()) == false && CommonUtil.isSet(request.getBatch_id()) == false ) {
			if(start_date  == null && end_date  == null) {
				throw new PortalException(PortalException.START_DATE_MANDATORY);
			}
		}
		
		CommonUtil.validateNonMandatoryInput(request.getBatch_id(), TypeConstants.BATCH_ID_LENGTH, PortalException.INVALID_BATCH_ID);
		CommonUtil.validateNonMandatoryInput(request.getRequest_id(), TypeConstants.REQUEST_ID_LENGTH, PortalException.INVALID_REQUEST_ID);
		
		AuthUtil.authorizeInstn(portalSession,request.getMerchant_id(),request.getId(),request.getInstn_id());
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		InquireAccountVerifyDTO request = (InquireAccountVerifyDTO)ioMsg;
		AccountVerifyUtil.inquireForAccountVerify(portalSession,request);
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		InquireAccountVerifyDTO request = (InquireAccountVerifyDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(InquireAccountVerifyDTO.class);
		metaVo.setMessageClass(InactiveWalletData.class);
		metaVo.setResultSetField("requests");
		return metaVo;

	}
}

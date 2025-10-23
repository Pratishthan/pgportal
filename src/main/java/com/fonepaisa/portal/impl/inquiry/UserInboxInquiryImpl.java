package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserInboxConstants;
import com.fonepaisa.portal.common.UserInboxUtil;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.UIT;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.UserInboxData;
import com.fonepaisa.portal.dto.inquiry.UserInboxInqDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class UserInboxInquiryImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(UserInboxInquiryImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.USER_INBOX;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		UserInboxInqDTO request = (UserInboxInqDTO)ioMsg;
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		if(request.getUser_type()==null) {
			request.setUser_type(UserInboxConstants.INDIVIDUAL_USER_TYPE);
		}
		try {
			request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
		}catch(PortalException e) {
			request.setMerchant_id(request.getMerchant_id());
		}
		if (request.getFrom_date() != null && (request.getFrom_date().trim().isEmpty() ==false )){
			CommonUtil.validateDateFormat(request.getFrom_date(),Constants.DB_DATE_FORMAT,PortalException.START_DATE_FORMAT_IS_INVALID);
		}
	
		if (request.getTo_date() != null && (request.getTo_date().trim().isEmpty() ==false )){
			CommonUtil.validateDateFormat(request.getTo_date(),Constants.DB_DATE_FORMAT,PortalException.END_DATE_FORMAT_IS_INVALID);
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		UserInboxInqDTO request = (UserInboxInqDTO)ioMsg;
		String user_id_for_fetch = "";
		if(request.getUser_type().equals(UserInboxConstants.INDIVIDUAL_USER_TYPE)) {
			if(CommonUtil.isSet(request.getFetch_user_id())) {
				user_id_for_fetch = UserUtil.getUserId(portalSession,  request.getMerchant_id(), request.getFetch_user_id()) ;
			}else {
				user_id_for_fetch = request.getUser_id();
			}
		}else {
			user_id_for_fetch = request.getGroup_id();
		}
		ArrayList<UIT> resList = UserInboxUtil.getReportData(portalSession, user_id_for_fetch,  
					 request.getMerchant_id(), request.getUser_type(),
					 request.getLast_index(),InquireConstants.MAX_RECORDS_FETCH, null,
					 request.getFrom_date(),request.getTo_date());
		
		if(InquireConstants.MAX_RECORDS_FETCH == resList.size()) {
			request.setMore_exists(Constants.YES);
			request.setLast_index(resList.get(InquireConstants.MAX_RECORDS_FETCH-1).getSeq_no());
		}
		request.setRequests(UserInboxUtil.getMappedData(resList, portalSession));
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		UserInboxInqDTO request = (UserInboxInqDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(UserInboxData.class);
		metaVo.setMessageClass(UserInboxInqDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
	
}

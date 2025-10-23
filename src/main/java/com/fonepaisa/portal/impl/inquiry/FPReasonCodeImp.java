package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.EPGErrorMessageUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.EPGListDTO;
import com.fonepaisa.portal.dto.inquiry.FPReasonCodeDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;



@Service
public class FPReasonCodeImp extends InquiryImpl implements InquiryRequestInterface{
	static Logger log = Logger.getLogger(FPReasonCodeImp.class.getName());
	@Override
	public String getType() {
		
		return InquireConstants.FP_REASON_CODE;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		FPReasonCodeDTO request=(FPReasonCodeDTO)ioMsg;
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		
			log.info("going into fp reason code");
		
			FPReasonCodeDTO request=(FPReasonCodeDTO)ioMsg;
			EPGErrorMessageUtil.fetchReasonCode(portalSession,request);
	}

	
	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		FPReasonCodeDTO request=(FPReasonCodeDTO)ioMsg;
		return (ArrayList<?>) request.getError_code_and_message();		
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(FPReasonCodeDTO.class);
		metaVo.setMessageClass(FPReasonCodeDTO.class);
		metaVo.setResultSetField("error_code_and_message");
		return metaVo;
	}

}

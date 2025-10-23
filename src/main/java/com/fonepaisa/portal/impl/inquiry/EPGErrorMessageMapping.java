package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.EPGErrorMessageUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

import com.fonepaisa.portal.dto.inquiry.EPGErrReqDto;
import com.fonepaisa.portal.dto.inquiry.EPGErrorDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class EPGErrorMessageMapping extends InquiryImpl implements InquiryRequestInterface{
	static Logger log = Logger.getLogger(EPGErrorMessageMapping.class.getName());
	@Override
	public String getType() {
		// TODO Auto-generated method stub
		return InquireConstants.EPG_ERROR_MAPPING;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
        EPGErrorDTO request=(EPGErrorDTO)ioMsg;
		/*if(CommonUtil.isSet(request.getEpg_id()))
		{
			throw new PortalException(PortalException.EPG_ID_MANDATORY);

		}*/
		//check whether epg_id is valid or not
        CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
        if(!(EPGErrorMessageUtil.validateEPGID(request.getEpg_id(), portalSession)))
        {
         throw new PortalException(PortalException.EPG_ID_INVALID);	
         
        }
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		log.info("displaying epg records");
		EPGErrorDTO request=(EPGErrorDTO)ioMsg;
		EPGErrorMessageUtil.fetchEPGRecords(portalSession,request);
	}

	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		EPGErrorDTO request=(EPGErrorDTO)ioMsg;
		return (ArrayList<?>) request.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(EPGErrReqDto.class);
		metaVo.setMessageClass(EPGErrorDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}


}

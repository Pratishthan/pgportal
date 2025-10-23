package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.invoice.PartyDetailsVO;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.common.invoice.RefTypeUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.RefCodeDTO;
import com.fonepaisa.portal.dto.RefTypeDTO;
import com.fonepaisa.portal.dto.inquiry.SubPartyFetchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class RefDataFetchImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(RefDataFetchImpl.class.getName());
	
	@Override
	public String getType() {
		return InquireConstants.REFTYPE;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		RefTypeDTO request= (RefTypeDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		RefTypeDTO request= (RefTypeDTO)ioMsg;
		ArrayList<RefCodeDTO> resList;
		if(request.getRef_type().equals(Constants.STATE)) {
			resList = RefTypeUtil.stateCode(portalSession);
		}else {
			resList =  null;
		}
		
		if(resList==null || resList.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}else {
			request.setRequests(resList);
		}
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		RefTypeDTO request = (RefTypeDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("ref_type");
		metaVo.setResultSetClass(RefCodeDTO.class);
		metaVo.setMessageClass(RefTypeDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
	
	
}

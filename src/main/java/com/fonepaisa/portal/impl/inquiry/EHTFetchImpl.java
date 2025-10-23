package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.db.core.EHT;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.BRLFetchData;
import com.fonepaisa.portal.dto.inquiry.BRLListDTO;
import com.fonepaisa.portal.dto.inquiry.EHTFetchedData;
import com.fonepaisa.portal.dto.inquiry.EHTListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class EHTFetchImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(EHTFetchImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.EXCEPTION_HANDLER_TABLE;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		EHTListDTO request = (EHTListDTO)ioMsg;
		if(!PropertyImpl.isOperations(portalSession, request.getInstn_id())) {
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		EHTListDTO request = (EHTListDTO)ioMsg;
		
		ArrayList<EHT> ehtReqs;
			ehtReqs = (ArrayList<EHT>)ExceptionHandlerTableUtil.fetchEHT(request.getRaisedFromDate(), 
					request.getRaisedEndDate(), request.getHandledFromDate(), request.getHandledEndDate(), 
					request.getStatusList(), request.getSeq_no(), request.getReq_type_data(), request.getReq_id(), 
					request.getFp_ref(), request.getExt_ref(),request.getCategory(),request.getSeverity(), 
					portalSession);
			request.setRequests(ExceptionHandlerTableUtil.mapFetchData(ehtReqs, portalSession));
		
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		EHTListDTO request = (EHTListDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(EHTFetchedData.class);
		metaVo.setMessageClass(EHTListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;

	}
}

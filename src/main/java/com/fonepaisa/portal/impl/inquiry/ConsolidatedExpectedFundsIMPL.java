package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.Date;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PCCUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.ConsExpectedFundsListDTO;
import com.fonepaisa.portal.dto.inquiry.ConsolidatedPCCData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class ConsolidatedExpectedFundsIMPL extends InquiryImpl implements InquiryRequestInterface{
	static Logger log = Logger.getLogger(ConsolidatedExpectedFundsIMPL.class.getName());

	@Override
	public String getType() {
		return InquireConstants.CONSOLIDATE_EXPECTED_FUNDS;
	}
	
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		ConsExpectedFundsListDTO request = (ConsExpectedFundsListDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		Date fromDate=CommonUtil.validateNonMandatoryDateFormat(request.getFrom_date(), Constants.DATE_TIME_FORMAT, 
				PortalException.FROM_DATE_INVALID);
		Date endDate=CommonUtil.validateNonMandatoryDateFormat(request.getEnd_date(), Constants.DATE_TIME_FORMAT, 
				PortalException.END_DATE_INVALID);
		if(CommonUtil.isSet(request.getFrom_date()) && CommonUtil.isSet(request.getEnd_date())) {
			if (endDate.compareTo(fromDate) < 0) {
				throw new PortalException(PortalException.INVALID_DATE_RANGE);
			}
		}
		CommonUtil.validateNonMandatoryInput(request.getEpg_id(), TypeConstants.EPG_ID_LENGTH, PortalException.EPG_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(request.getPg_id(), TypeConstants.PG_ID_LENGTH, PortalException.INVALID_PG_ID);
		if(!request.getConsolidate_on_epg().equals(Constants.YES) &&
				!request.getConsolidate_on_epg().equals(Constants.NO)){
			throw new PortalException(PortalException.CONSOLIDATE_ON_EPG_FLAG_IS_INVALID);
		}
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		ConsExpectedFundsListDTO request= (ConsExpectedFundsListDTO)ioMsg;
		boolean consolidatedOnEpg = false;
		if(request.getConsolidate_on_epg().equals(Constants.YES)) {
			consolidatedOnEpg = true;
		}
		ArrayList<ConsolidatedPCCData> consData = PCCUtil.fetchConsolidatedPaymentChargeCalc(portalSession, request.getPg_id(), 
				request.getEpg_id(), request.getFrom_date(), request.getEnd_date(),
				consolidatedOnEpg, InquireConstants.MAX_RECORDS_FETCH, request.getLast_index());
		
		if(consData.size() == InquireConstants.MAX_RECORDS_FETCH) {
			request.setLast_index(consData.get(InquireConstants.MAX_RECORDS_FETCH-1).getKey());
			request.setMore_exists(Constants.YES);
		}else {
			request.setMore_exists(Constants.NO);
		}
		
		request.setRequests(consData);
	}


	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		ConsExpectedFundsListDTO request= (ConsExpectedFundsListDTO)ioMsg;	
		return request.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("pg_id");
		metaVo.setBusinessEntity("epg_id");
		metaVo.setResultSetClass(ConsolidatedPCCData.class);
		metaVo.setMessageClass(ConsExpectedFundsListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}

}

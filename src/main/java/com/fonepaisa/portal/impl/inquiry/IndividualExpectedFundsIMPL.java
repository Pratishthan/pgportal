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
import com.fonepaisa.portal.dto.inquiry.IndividualExpectedFundsListDTO;
import com.fonepaisa.portal.dto.inquiry.PCCData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class IndividualExpectedFundsIMPL extends InquiryImpl implements InquiryRequestInterface{
	static Logger log = Logger.getLogger(IndividualExpectedFundsIMPL.class.getName());

	@Override
	public String getType() {
		return InquireConstants.INDIVIDUAL_EXPECTED_FUNDS;
	}
	
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		IndividualExpectedFundsListDTO request = (IndividualExpectedFundsListDTO)ioMsg;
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
		CommonUtil.validateNonMandatoryInput(request.getEpg_id(), TypeConstants.PG_ID_LENGTH, PortalException.EPG_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(request.getPg_id(), TypeConstants.PG_ID_LENGTH, PortalException.INVALID_PG_ID);
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		IndividualExpectedFundsListDTO request= (IndividualExpectedFundsListDTO)ioMsg;
		ArrayList<PCCData> pccData = PCCUtil.fetchIndividualPaymentChargeCalc(portalSession,
				request.getPg_id(), request.getEpg_id(), request.getFrom_date(), request.getEnd_date(), 
				InquireConstants.MAX_RECORDS_FETCH, request.getLast_index());
		if(pccData.size() == InquireConstants.MAX_RECORDS_FETCH) {
			request.setLast_index(pccData.get(InquireConstants.MAX_RECORDS_FETCH-1).getKey());
			request.setMore_exists(Constants.YES);
		}else {
			request.setMore_exists(Constants.NO);
		}
		request.setRequests(pccData);
	}


	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		IndividualExpectedFundsListDTO request= (IndividualExpectedFundsListDTO)ioMsg;	
		return request.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("pg_id");
		metaVo.setBusinessEntity("epg_id");
		metaVo.setResultSetClass(PCCData.class);
		metaVo.setMessageClass(IndividualExpectedFundsListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}

}

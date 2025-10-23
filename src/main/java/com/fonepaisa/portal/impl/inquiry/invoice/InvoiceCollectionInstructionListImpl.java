package com.fonepaisa.portal.impl.inquiry.invoice;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.common.invoice.InvoiceCollectionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.db.core.invoice.InvoiceAgentCollectionTable;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceAgentCollectionData;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceCollectionInstructionListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class InvoiceCollectionInstructionListImpl extends InquiryImpl implements InquiryRequestInterface {
	private static Logger log = Logger.getLogger(InvoiceCollectionInstructionListImpl.class.getName());

	@Override
	public String getType() {
		return InquireConstants.INVOICE_COLLECTION_INSTR;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InvoiceCollectionInstructionListDTO request = (InvoiceCollectionInstructionListDTO) ioMsg;
		log.info("In validate, req : " + CommonUtil.createJsonStrFromObj(request));
		CommonUtil.commonValidation(portalSession, request);

		PartyMaster partyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getInstn_id());
		if(partyMaster == null) {
			throw new PortalException(PortalException.INVALID_INSTN_ID);
		}
		if(!partyMaster.getParty_instn_id().equals(partyMaster.getReln_merchant_id())
				|| !partyMaster.getReln_code().equals(InvoiceConstants.SELLER_RELATION_CODE)) {
			throw new PortalException(PortalException.INVALID_INSTN_ID);
		}
		if(CommonUtil.isSet(request.getAgent_id())) {
			Uaut_Table uaut = UserUtil.getUserDetailsOnFMTID(portalSession, request.getInstn_id(), 
					request.getAgent_id());
			request.setAgent_user_id(uaut.getUser_Id());
		}
		Date fromDate = null;
		Date endDate = null;
		
		if (CommonUtil.isSet(request.getFrom_date())) {
			fromDate = CommonUtil.validateDateFormat(request.getFrom_date(), Constants.DATE_TIME_FORMAT,
					PortalException.FROM_DATE_INVALID);
		}

		if (CommonUtil.isSet(request.getEnd_date())) {
			endDate = CommonUtil.validateDateFormat(request.getEnd_date(), Constants.DATE_TIME_FORMAT,
					PortalException.INVALID_END_DATE);
		}

		if (null != fromDate && null != endDate && endDate.compareTo(fromDate) < 0) {
			throw new PortalException(PortalException.FROM_DATE_GREATER_THAN_TO_DATE);
		}
		if(CommonUtil.isSet(request.getColl_status())) {
			if(!request.getColl_status().equals(InvoiceConstants.COLL_STATUS_SUBMITTED.toString())
					&& !request.getColl_status().equals(InvoiceConstants.COLL_STATUS_APPROVED.toString())) {
				throw new PortalException(PortalException.COLL_STATUS_INVALID);
			}
		}
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InvoiceCollectionInstructionListDTO req = (InvoiceCollectionInstructionListDTO) ioMsg;
		log.info("In inquire, req : " + CommonUtil.createJsonStrFromObj(req));
		ArrayList<InvoiceAgentCollectionTable> resultList = InvoiceCollectionUtil.fetchAgentCollectionInstrList(portalSession, req.getAgent_user_id(), req.getInstn_id(), 
				req.getColl_ref(), req.getFrom_date(), req.getEnd_date(),req.getColl_status()
				,req.getLast_index(),InquireConstants.MAX_RECORDS_FETCH);
		if(resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}else {
			if(resultList.size() == InquireConstants.MAX_RECORDS_FETCH) {
				req.setLast_index(resultList.get(InquireConstants.MAX_RECORDS_FETCH - 1).getColl_ref());
				req.setMore_exists(Constants.YES);
			}
			ArrayList<InvoiceAgentCollectionData> mappedData = InvoiceCollectionUtil.mapData(portalSession, resultList);
			req.setRequests(mappedData);	
		}
		
	}

	public ArrayList<InvoiceAgentCollectionData> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		InvoiceCollectionInstructionListDTO req = (InvoiceCollectionInstructionListDTO) ioMsg;
		return req.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo = new InquireMetaVO();
		metaVo.setBusinessEntity("instr_id");
		metaVo.setResultSetClass(InvoiceAgentCollectionData.class);
		metaVo.setMessageClass(InvoiceCollectionInstructionListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
}

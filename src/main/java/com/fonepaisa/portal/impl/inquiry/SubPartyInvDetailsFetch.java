package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceTableUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.PartyInvDetail;
import com.fonepaisa.portal.dto.inquiry.invoice.SubPartyInvDetailsFetchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class SubPartyInvDetailsFetch extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(SubPartyInvDetailsFetch.class.getName());
	
	@Override
	public String getType() {
		return InquireConstants.SUB_PARTY_PENDING_INVOICE;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		SubPartyInvDetailsFetchDTO request = (SubPartyInvDetailsFetchDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request,request.getMerchant_id()));
		PartyMaster pm = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getMerchant_id());
		if(pm==null) {
			throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
		}else if (!pm.getReln_merchant_id().equals(pm.getParty_instn_id())) {
			throw new PortalException(PortalException.SUB_PARTY_ID_PASSED);
		}
		if(CommonUtil.isSet(request.getSub_party_id())) {
			PartyMaster subPm = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getSub_party_id());
			if(subPm==null) {
				throw new PortalException(PortalException.INVALID_SUB_PARTY_INSTN_ID);	
			}else if (!subPm.getReln_merchant_id().equals(request.getMerchant_id())) {
				throw new PortalException(PortalException.INVALID_SUB_PARTY_INSTN_ID);
			}
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		SubPartyInvDetailsFetchDTO request = (SubPartyInvDetailsFetchDTO)ioMsg;
		ArrayList<PartyInvDetail> resList = InvoiceTableUtil.fetchConsolidatedPendingTxnDtls(portalSession, 
				request, request.getMerchant_id(), request.getLast_index(), 
				InquireConstants.MAX_RECORDS_FETCH,null,request.getSub_party_id());
		if(resList==null) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}else {
			request.setRequests(resList);
			if(resList.size()== InquireConstants.MAX_RECORDS_FETCH) {
				request.setMore_exists(Constants.YES);
				request.setLast_index(resList.get(InquireConstants.MAX_RECORDS_FETCH-1).getParty_id());
			}
		}
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		SubPartyInvDetailsFetchDTO request = (SubPartyInvDetailsFetchDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(PartyInvDetail.class);
		metaVo.setMessageClass(SubPartyInvDetailsFetchDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
}

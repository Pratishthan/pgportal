package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.invoice.PartyDetailsVO;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.SubPartyFetchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class SubPartyDetailsFetch extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(SubPartyDetailsFetch.class.getName());
	
	@Override
	public String getType() {
		return InquireConstants.SUB_PARTY;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		SubPartyFetchDTO request = (SubPartyFetchDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request,request.getMerchant_id()));
		PartyMaster pm = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getMerchant_id());
		if(pm==null) {
			throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
		}else if (!pm.getReln_merchant_id().equals(pm.getParty_instn_id())) {
			throw new PortalException(PortalException.SUB_PARTY_ID_PASSED);
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		SubPartyFetchDTO request = (SubPartyFetchDTO)ioMsg;
		ArrayList<PartyMaster> resList = PartyMasterUtil.fetchSubParties(portalSession,request.getMerchant_id(),
				request,request.getProcess_type(),request.getFor_mapping());
		if(resList==null) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}else {
			request.setRequests(PartyMasterUtil.mapPartyDetails(portalSession,resList));
		}
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		SubPartyFetchDTO request = (SubPartyFetchDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(PartyDetailsVO.class);
		metaVo.setMessageClass(SubPartyFetchDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
	
	
}

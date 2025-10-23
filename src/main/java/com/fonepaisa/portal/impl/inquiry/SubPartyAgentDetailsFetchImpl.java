package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.EntityAccessConstants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.common.invoice.AgentDetailsVO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.SubPartyAgentFetchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class SubPartyAgentDetailsFetchImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(SubPartyAgentDetailsFetchImpl.class.getName());

	@Override
	public String getType() {
		return InquireConstants.SUB_PARTY_AGENT_FETCH;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		SubPartyAgentFetchDTO req = (SubPartyAgentFetchDTO) ioMsg;
		CommonUtil.commonValidation(portalSession, req);
		
		req.setParty_instn_id(MerchantUtil.populateMerchantId(portalSession, req, req.getParty_instn_id()));
		
		PartyMaster pm = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, req.getParty_instn_id());
		if(pm==null) {
			throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
		}
		if(pm.getReln_merchant_id().equals(pm.getParty_instn_id())) {
			if(CommonUtil.isSet(req.getSub_party_instn_id()) ) {
				if(!req.getSub_party_instn_id().equals(EntityAccessConstants.TO_ALL_ENTITY_ACCESS)) {
					PartyMaster subPm = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, req.getSub_party_instn_id());
					if(subPm == null) {
						throw new PortalException(PortalException.INVALID_SUB_PARTY_INSTN_ID);
					}
					if(!subPm.getReln_merchant_id().equals(pm.getParty_instn_id())) {
						throw new PortalException(PortalException.INVALID_SUB_PARTY_INSTN_ID);
					}
				}
			}else {
				throw new PortalException(PortalException.INVALID_SUB_PARTY_INSTN_ID);
			}
		}else {
			log.debug(" not master party so populate both master and sub from the party data fetched");
			req.setParty_instn_id(pm.getReln_merchant_id());
			req.setSub_party_instn_id(pm.getParty_instn_id());
		}
		if(CommonUtil.isSet(req.getIncl_deactivated())) {
			if(!req.getIncl_deactivated().equals(Constants.YES) 
					&& !req.getIncl_deactivated().equals(Constants.NO)) {
				throw new PortalException(PortalException.SOME_INVALID_DATA);
			}
		}else {
			req.setIncl_deactivated(Constants.NO);
		}
		
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		SubPartyAgentFetchDTO req = (SubPartyAgentFetchDTO) ioMsg;
		ArrayList<AgentDetailsVO> partyDtlsArr = InvoiceUtil.fetchAuthorizedAgents(portalSession,
				req.getParty_instn_id(), req.getSub_party_instn_id(),req.getAccess_level(),req.getIncl_deactivated());
		if (null == partyDtlsArr) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		} else {
			req.setRequests(partyDtlsArr);
		}
	}

	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		SubPartyAgentFetchDTO request = (SubPartyAgentFetchDTO) ioMsg;
		return request.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo = new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(AgentDetailsVO.class);
		metaVo.setMessageClass(SubPartyAgentFetchDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
}

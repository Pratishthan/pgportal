package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.InquirePaymentRequest;
import com.fonepaisa.portal.dto.inquiry.InquirePaymentRequestsDTO;
import com.fonepaisa.portal.dto.inquiry.MerchPgInquireDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;
@Service
public class InquirePGMerchantListImpl extends InquiryImpl implements InquiryRequestInterface {
	@Override
	public String getType() {
		return InquireConstants.PG_MERCHANT;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		MerchPgInquireDTO request = (MerchPgInquireDTO)ioMsg;
		CommonUtil.validateNonMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(request.getPg_id(), TypeConstants.PG_ID_LENGTH,PortalException.SPECIAL_MERCHID);
		if(!CommonUtil.isSet(request.getMerchant_id()) && !CommonUtil.isSet(request.getPg_id())){
			throw new PortalException(PortalException.MERCHANT_ID_OR_PG_ID_MANADATORY);
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		MerchPgInquireDTO request = (MerchPgInquireDTO)ioMsg;
		request.setMerch_dmn_list(PGUtil.inquirePgMerchantInfo(portalSession, request.getPg_id(), request.getMerchant_id()));
	}
	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession,
			InquiryRequestDTO ioMsg) {
		MerchPgInquireDTO request = (MerchPgInquireDTO)ioMsg;
		return request.getMerch_dmn_list();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
			InquireMetaVO metaVo= new InquireMetaVO();
			metaVo.setBusinessEntity("instn_id");
			metaVo.setResultSetClass(InquirePaymentRequest.class);
			metaVo.setMessageClass(MerchPgInquireDTO.class);
			metaVo.setResultSetField("requests");
			return metaVo;
	}
}

package com.fonepaisa.portal.impl.inquiry.invoice;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceTableUtil;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.db.core.InvoiceTable;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionHeaderTable;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionTable;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceInstructionListDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceInstructionListVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class InvoiceInstructionListImpl extends InquiryImpl implements InquiryRequestInterface {
	private static Logger log = Logger.getLogger(InvoiceInstructionListImpl.class.getName());

	@Override
	public String getType() {
		return InquireConstants.INVOICE_INSTR;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InvoiceInstructionListDTO req = (InvoiceInstructionListDTO) ioMsg;
		log.info("In validate, req : " + CommonUtil.createJsonStrFromObj(req));
		CommonUtil.commonValidation(portalSession, req);

		JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, req, req.getSeller_instn_id(),
				req.getBuyer_instn_id(), null, null, null, false);
		if (!CommonUtil.isSet(req.getBuyer_instn_id())) {
			req.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
		}
		if (!CommonUtil.isSet(req.getSeller_instn_id())) {
			req.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
		}

		InvoiceInstructionUtil.validateInvInstrListData(portalSession, req);
		InvoiceUtil.validateLastIndex(portalSession, req.getLast_index());
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InvoiceInstructionListDTO req = (InvoiceInstructionListDTO) ioMsg;
		log.info("In inquire, req : " + CommonUtil.createJsonStrFromObj(req));

		Integer last_index = InvoiceUtil.validateLastIndex(portalSession, req.getLast_index());
		ArrayList<InvoiceInstructionListVO> invInstrVOArr = (ArrayList<InvoiceInstructionListVO>) InvoiceInstructionUtil
				.fetchInvInstrList(portalSession, req, last_index, InquireConstants.MAX_RECORDS_FETCH, Constants.DATE_REQ_FORMAT);

		req.setLast_index(portalSession.getObject(InquireConstants.LAST_INDEX).toString());
		req.setMore_exists(portalSession.getObject(InquireConstants.MORE_EXISTS_FLAG).toString());

		req.setRequests(invInstrVOArr);
		req.setTotal_instr_amt((BigDecimal) portalSession.getObject(InvoiceInstructionUtil.TOT_INSTR_AMT));
	}

	public ArrayList<InvoiceInstructionListVO> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		InvoiceInstructionListDTO req = (InvoiceInstructionListDTO) ioMsg;
		return req.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo = new InquireMetaVO();
		metaVo.setBusinessEntity("instr_id");
		metaVo.setResultSetClass(InvoiceInstructionListVO.class);
		metaVo.setMessageClass(InvoiceInstructionListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
}

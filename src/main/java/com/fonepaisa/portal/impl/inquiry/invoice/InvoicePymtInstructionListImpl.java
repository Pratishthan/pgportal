package com.fonepaisa.portal.impl.inquiry.invoice;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.db.core.invoice.InvoicePaymentInstructionTable;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoicePymtInstructionListVO;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoicePymtInstructionListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class InvoicePymtInstructionListImpl extends InquiryImpl implements InquiryRequestInterface {
	private static Logger log = Logger.getLogger(InvoicePymtInstructionListImpl.class.getName());

	@Override
	public String getType() {
		return InquireConstants.INVOICE_PYMT_INSTR;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InvoicePymtInstructionListDTO req = (InvoicePymtInstructionListDTO) ioMsg;
		log.info("In validate, req : " + CommonUtil.createJsonStrFromObj(req));
		CommonUtil.commonValidation(portalSession, req);
		InvoicePaymentInstructionUtil.validateFetchReq(portalSession, req);
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InvoicePymtInstructionListDTO req = (InvoicePymtInstructionListDTO) ioMsg;
		log.info("In inquire, req : " + CommonUtil.createJsonStrFromObj(req));		
		ArrayList<InvoicePaymentInstructionTable> invoicePymtInstrTableReqs = InvoicePaymentInstructionUtil.fetchInvPymtInstrList(portalSession, req, InquireConstants.MAX_RECORDS_FETCH);
		req.setLast_index(portalSession.getObject(InquireConstants.LAST_INDEX).toString());
		req.setMore_exists(portalSession.getObject(InquireConstants.MORE_EXISTS_FLAG).toString());
		req.setRequests(InvoicePaymentInstructionUtil.mapInvPymtInstrTblArrayToInvPymtInstrVOArray(portalSession, invoicePymtInstrTableReqs,
				Constants.DATE_REQ_FORMAT));
	}

	public ArrayList<InvoicePymtInstructionListVO> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		InvoicePymtInstructionListDTO req = (InvoicePymtInstructionListDTO) ioMsg;
		return req.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo = new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(InvoicePymtInstructionListVO.class);
		metaVo.setMessageClass(InvoicePymtInstructionListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
}

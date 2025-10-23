package com.fonepaisa.portal.impl.process.invoice;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionReviewDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoicePymtInstructionReviewProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	
	private static Logger log = Logger.getLogger(InvoicePymtInstructionReviewProcessImpl.class.getName());
	
	@Override
	public String getType() {
		return ProcessRequestConstants.INV_PYMT_INSTRUCTION_REVIEW;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoicePaymentInstructionReviewDTO req = (InvoicePaymentInstructionReviewDTO) ioMsg;
		log.info("In validate, req : " + req);
		
		String action = req.getAction();
		if (CommonUtil.isSet(action) == false) {
			throw new PortalException(PortalException.INVALID_INV_PYMT_APPROVAL_ACTION);
		}
	
		if (InvoiceConstants.PYMT_INSTR_REQ_ACTION_APPROVE.equals(action) || 
				InvoiceConstants.PYMT_INSTR_REQ_ACTION_REJECT.equals(action)) {
			CommonUtil.commonValidation(portalSession, req);
			InvoicePaymentInstructionUtil.validateInvPymtInstrReviewReq(portalSession, req, req);
		} else {
			throw new PortalException(PortalException.INVALID_INV_PYMT_APPROVAL_ACTION);
		}
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		InvoicePaymentInstructionReviewDTO req = (InvoicePaymentInstructionReviewDTO) ioMsg;
		log.info("In process, req : " + req);
		InvoicePaymentInstructionUtil.reviewPymtInstruction(portalSession, req, aatmaUtil,req);
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instr_id");
		ArrayList<String> entityKeys= new ArrayList<String>();//TODO: Identify which keys to be added to metaInfo
		entityKeys.add("instr_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(InvoicePaymentInstructionReviewDTO.class);
		return processMetaVO;
	}

}

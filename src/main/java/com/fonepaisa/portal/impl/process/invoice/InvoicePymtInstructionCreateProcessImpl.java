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
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoicePymtInstructionCreateProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
		
	private static Logger log = Logger.getLogger(InvoicePymtInstructionCreateProcessImpl.class.getName());
	
	@Override
	public String getType() {
		return ProcessRequestConstants.INV_PYMT_INSTRUCTION_CREATE;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoicePaymentInstructionDTO req = (InvoicePaymentInstructionDTO) ioMsg;
		log.info("In validate, req : " + req);
		
		//CommonUtil.commonValidation(portalSession, req);
		InvoiceUtil.validateCommonReq(portalSession, req);
		InvoicePaymentInstructionUtil.validateInvPymtInstrCreateData(portalSession, req,req);
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		InvoicePaymentInstructionDTO req = (InvoicePaymentInstructionDTO) ioMsg;
		log.info("In process, req : " + req);
		InvoicePaymentInstructionUtil.createPymtInstruction(portalSession, req, req, aatmaUtil);
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instr_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instr_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(InvoicePaymentInstructionDTO.class);
		return processMetaVO;
	}
}

package com.fonepaisa.portal.impl.process.invoice;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionCreateProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoiceInstructionCreateProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	private static Logger log = Logger.getLogger(InvoiceInstructionCreateProcessImpl.class.getName());
	
	@Override
	public String getType() {
		return ProcessRequestConstants.INV_INSTRUCTION_CREATE;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoiceInstructionCreateProcessDTO req = (InvoiceInstructionCreateProcessDTO)ioMsg;
		log.info("In process, req : " + req);
		CommonUtil.commonValidation(portalSession, req);
		InvoiceInstructionUtil.validateInvInstrCreateData(portalSession, req, req);		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		InvoiceInstructionCreateProcessDTO req = (InvoiceInstructionCreateProcessDTO)ioMsg;
		log.info("In process, req : " + req);
		InvoiceInstructionUtil.createInstruction(portalSession, req,req);
		log.info("After creating instruction");
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instr_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instr_id");
		entityKeys.add("instr_srl_num");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(InvoiceInstructionCreateProcessDTO.class);
		return processMetaVO;
	}
}

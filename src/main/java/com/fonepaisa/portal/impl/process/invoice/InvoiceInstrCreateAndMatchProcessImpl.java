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
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionCreateProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionMatchProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstrCreateAndMatchProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoiceInstrCreateAndMatchProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	
	private static Logger log = Logger.getLogger(InvoiceInstrCreateAndMatchProcessImpl.class.getName());
	private static String INV_INSTRUCTION_CREATE_DATA = "INV_INSTRUCTION_CREATE_DATA";
	private static String PYMT_INSTRUCTION_CREATE_DATA = "PYMT_INSTRUCTION_CREATE_DATA";
	
	@Override
	public String getType() {
		return ProcessRequestConstants.INV_INSTRUCTION_CREATE_AND_MATCH;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoiceInstrCreateAndMatchProcessDTO req = (InvoiceInstrCreateAndMatchProcessDTO)ioMsg;
		log.info("In process, req : " + req);
		CommonUtil.commonValidation(portalSession, req);
		
		InvoiceInstructionCreateProcessDTO instCreate = new InvoiceInstructionCreateProcessDTO();
		instCreate.setInstr_data(req.getInstr_data());
		instCreate.setInstr_date(req.getInstr_date());
		instCreate.setBuyer_instn_id(req.getBuyer_instn_id());
		instCreate.setSeller_instn_id(req.getSeller_instn_id());
		InvoiceInstructionUtil.validateInvInstrCreateData(portalSession, instCreate, req);
		if(!CommonUtil.isSet(req.getBuyer_instn_id())) {
			req.setBuyer_instn_id(instCreate.getBuyer_instn_id());
		}
		if(!CommonUtil.isSet(req.getSeller_instn_id())) {
			req.setSeller_instn_id(instCreate.getSeller_instn_id());
		}
		InvoicePaymentInstructionDTO pymtInst = new InvoicePaymentInstructionDTO();
		pymtInst.setPymt_instr_data(req.getPymt_instr_data());
		pymtInst.setBuyer_instn_id(req.getBuyer_instn_id());
		pymtInst.setSeller_instn_id(req.getSeller_instn_id());
		InvoicePaymentInstructionUtil.validateInvPymtInstrCreateData(portalSession, pymtInst,req);
		portalSession.storeObject(PYMT_INSTRUCTION_CREATE_DATA, pymtInst);
		
		portalSession.storeObject(INV_INSTRUCTION_CREATE_DATA, instCreate);
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		InvoiceInstrCreateAndMatchProcessDTO req = (InvoiceInstrCreateAndMatchProcessDTO)ioMsg;
		log.info("In process, req : " + req);
		InvoiceInstructionCreateProcessDTO instCreate = (InvoiceInstructionCreateProcessDTO) 
					portalSession.getObject(INV_INSTRUCTION_CREATE_DATA);
		InvoiceInstructionUtil.createInstruction(portalSession, instCreate, req);
		req.setInstr_id(instCreate.getInstr_id());
		
		InvoicePaymentInstructionDTO pymtInst = (InvoicePaymentInstructionDTO) 
				portalSession.getObject(PYMT_INSTRUCTION_CREATE_DATA);
		
		pymtInst.getPymt_instr_data().setInv_instr_id(instCreate.getInstr_id());
		InvoicePaymentInstructionUtil.createPymtInstruction(portalSession, pymtInst, req, aatmaUtil);
		
		InvoiceInstructionMatchProcessDTO instMatch = new InvoiceInstructionMatchProcessDTO();
		instMatch.setBuyer_instn_id(req.getBuyer_instn_id());
		instMatch.setSeller_instn_id(req.getSeller_instn_id());
		instMatch.setInstr_id(req.getInstr_id());
		InvoiceInstructionUtil.matchInstruction(portalSession, instMatch, req, aatmaUtil);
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
		processMetaVO.setMessageClass(InvoiceInstrCreateAndMatchProcessDTO.class);
		return processMetaVO;
	}
}

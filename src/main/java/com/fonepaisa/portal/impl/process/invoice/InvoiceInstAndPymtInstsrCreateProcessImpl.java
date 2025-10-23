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
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstrAndPymtCreateProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionCreateProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoiceInstAndPymtInstsrCreateProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	
	private static Logger log = Logger.getLogger(InvoiceInstAndPymtInstsrCreateProcessImpl.class.getName());
	
	private static String INV_INSTRUCTION_CREATE_DATA = "INV_INSTRUCTION_CREATE_DATA";
	private static String PYMT_INSTRUCTION_CREATE_DATA = "PYMT_INSTRUCTION_CREATE_DATA";
	
			
	@Override
	public String getType() {
		return ProcessRequestConstants.INV_INSTRUCTION_CREATE_AND_PYMNT_CREATE;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoiceInstrAndPymtCreateProcessDTO req = (InvoiceInstrAndPymtCreateProcessDTO)ioMsg;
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
		portalSession.storeObject(INV_INSTRUCTION_CREATE_DATA, instCreate);
		portalSession.storeObject(PYMT_INSTRUCTION_CREATE_DATA, pymtInst);
		if(req.getPymt_instr_data().getWallet_amt().compareTo(CommonUtil.initAmount())<0) {
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		
		InvoiceInstrAndPymtCreateProcessDTO req = (InvoiceInstrAndPymtCreateProcessDTO)ioMsg;
		log.info("In process, req : " + CommonUtil.createJsonStrFromObj(req));
		InvoicePaymentInstructionUtil.holdWalletBalanceIfReqd(portalSession,req,aatmaUtil);
		InvoiceInstructionCreateProcessDTO instCreate = (InvoiceInstructionCreateProcessDTO) 
					portalSession.getObject(INV_INSTRUCTION_CREATE_DATA);
		if(CommonUtil.isSet(req.getInstr_id())) {
			instCreate.setInstr_id(req.getInstr_id());
		}
		InvoiceInstructionUtil.createInstruction(portalSession, instCreate, req);
		if(!CommonUtil.isSet(req.getInstr_id())) {
			req.setInstr_id(instCreate.getInstr_id());
		}
		
		InvoicePaymentInstructionDTO pymtInst = (InvoicePaymentInstructionDTO) 
				portalSession.getObject(PYMT_INSTRUCTION_CREATE_DATA);
		
		pymtInst.getPymt_instr_data().setInv_instr_id(instCreate.getInstr_id());
		InvoicePaymentInstructionUtil.createPymtInstruction(portalSession, pymtInst, req, aatmaUtil);
		log.info("After creating instruction");
	}

	public void postProcess(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoiceInstrAndPymtCreateProcessDTO req = (InvoiceInstrAndPymtCreateProcessDTO)ioMsg;
		if(!CommonUtil.checkIfRequestIsSuccess(req)) {
			InvoicePaymentInstructionUtil.releaseHoldBalanceIfExists(req.getPymt_instr_data().getWallet_hold_id(),
					req, portalSession, aatmaUtil, req.getBuyer_instn_id(), req.getSeller_instn_id(), 
					req.getInstr_id(), CommonUtil.createJsonObjFromObj(req),
					null);
		}else {
			log.debug("successful txn so need not release hold");
		}
		return;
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
		processMetaVO.setMessageClass(InvoiceInstrAndPymtCreateProcessDTO.class);
		return processMetaVO;
	}
}

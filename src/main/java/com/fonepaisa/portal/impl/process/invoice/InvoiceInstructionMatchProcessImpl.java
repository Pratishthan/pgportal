package com.fonepaisa.portal.impl.process.invoice;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionHeaderTable;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionMatchProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoicePaymentInstructionDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoiceInstructionMatchProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static String PYMT_INSTRUCTION_CREATE_DATA = "PYMT_INSTRUCTION_CREATE_DATA";
	
	private static Logger log = Logger.getLogger(InvoiceInstructionMatchProcessImpl.class.getName());
	
	@Override
	public String getType() {
		return ProcessRequestConstants.INV_INSTRUCTION_MATCH;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoiceInstructionMatchProcessDTO req = (InvoiceInstructionMatchProcessDTO)ioMsg;
		log.info("In process, req : " + req);
		CommonUtil.commonValidation(portalSession, req);
		
		if(PropertyImpl.isOperations(portalSession, req.getInstn_id())) {
			CommonUtil.validateMandatoryInput(req.getSeller_instn_id(), TypeConstants.PARTY_INSTN_ID_MAX_LENGTH,
					PortalException.INVALID_SELLER_INSTN_ID);
			
			CommonUtil.validateMandatoryInput(req.getBuyer_instn_id(), TypeConstants.PARTY_INSTN_ID_MAX_LENGTH,
					PortalException.INVALID_BUYER_INSTN_ID);
		} else {
			JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, req, req.getSeller_instn_id(), req.getBuyer_instn_id(), null, null, null, false);
			if(CommonUtil.isSet(req.getBuyer_instn_id()) == false) {
				req.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
			}
			if(CommonUtil.isSet(req.getSeller_instn_id()) == false) {
				req.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
			}
		}
		
		InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession, 
				req.getSeller_instn_id(), req.getBuyer_instn_id(), req.getInstr_id(), true);
		if(null == instrHdrTbl) {
			throw new PortalException(PortalException.INVALID_INSTR_ID);
		}
		
		//The instruction can be matched only if it is in Initiated status
		if (InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE.equals(instrHdrTbl.getStatus_flg()) == false) {
			throw new PortalException(PortalException.INVOICE_INSTR_CANNOT_BE_MATCHED);
		}
		InvoicePaymentInstructionDTO pymtInst = new InvoicePaymentInstructionDTO();
		pymtInst.setPymt_instr_data(req.getPymt_instr_data());
		pymtInst.setBuyer_instn_id(req.getBuyer_instn_id());
		pymtInst.setSeller_instn_id(req.getSeller_instn_id());
		InvoicePaymentInstructionUtil.validateInvPymtInstrCreateData(portalSession, pymtInst,req);
		portalSession.storeObject(PYMT_INSTRUCTION_CREATE_DATA, pymtInst);
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		InvoiceInstructionMatchProcessDTO req = (InvoiceInstructionMatchProcessDTO)ioMsg;
		InvoicePaymentInstructionDTO pymtInst = (InvoicePaymentInstructionDTO) 
				portalSession.getObject(PYMT_INSTRUCTION_CREATE_DATA);
		
		pymtInst.getPymt_instr_data().setInv_instr_id(req.getInstr_id());
		InvoicePaymentInstructionUtil.createPymtInstruction(portalSession, pymtInst, req, aatmaUtil);
		
		log.info("In process, req : " + req);
		InvoiceInstructionUtil.matchInstruction(portalSession, req, req,aatmaUtil);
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
		processMetaVO.setMessageClass(InvoiceInstructionMatchProcessDTO.class);
		return processMetaVO;
	}
}

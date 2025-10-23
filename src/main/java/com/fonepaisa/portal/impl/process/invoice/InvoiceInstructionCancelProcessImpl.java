package com.fonepaisa.portal.impl.process.invoice;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionHeaderTable;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionCancelProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionDeleteProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoiceInstructionCancelProcessImpl extends ProcessImpl implements ProcessRequestInterface {
	private static Logger log = Logger.getLogger(InvoiceInstructionCancelProcessImpl.class.getName());
	@Autowired
	AATMAUtil aatmaUtil;
	@Override
	public String getType() {
		return ProcessRequestConstants.INV_INSTRUCTION_CANCEL;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoiceInstructionCancelProcessDTO req = (InvoiceInstructionCancelProcessDTO)ioMsg;
		log.info("In validate, req : " + req);
		CommonUtil.commonValidation(portalSession, req);
		
		JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, req, req.getSeller_instn_id(), req.getBuyer_instn_id(), null, null, null, false);
		if(CommonUtil.isSet(req.getBuyer_instn_id()) == false) {
			req.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
		}
		if(CommonUtil.isSet(req.getSeller_instn_id()) == false) {
			req.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
		}
		
		InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession, 
				req.getSeller_instn_id(), req.getBuyer_instn_id(), req.getInstr_id(), true);
		if(null == instrHdrTbl) {
			throw new PortalException(PortalException.INVALID_INSTR_ID);
		}
		
		//The instruction can be cancelled only if it is in Initiated status
		if (InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE.equals(instrHdrTbl.getStatus_flg()) == false) {
			throw new PortalException(PortalException.INVOICE_INSTR_CANNOT_BE_CANCELLED);
		}
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		InvoiceInstructionCancelProcessDTO req = (InvoiceInstructionCancelProcessDTO)ioMsg;
		log.info("In process, req : " + req);
		
		String invInstrId = req.getInstr_id();
		log.info("process, marking invoice instruction as cancelled, invInstrId : " + invInstrId);
		InvoiceInstructionUtil.cancelInstruction(portalSession, req, req.getSeller_instn_id(),
				req.getBuyer_instn_id(), invInstrId, false);
		log.info("process, invoice instruction cancelled, invInstrId : " + invInstrId);
		
		log.info("process, marking payment instruction as cancelled, invInstrId : " + invInstrId);
		InvoicePaymentInstructionUtil.markPymtInstrCancelled(portalSession, req, invInstrId, aatmaUtil);
		log.info("process, paymemt instruction cancelled, invInstrId : " + invInstrId);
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
		processMetaVO.setMessageClass(InvoiceInstructionCancelProcessDTO.class);
		return processMetaVO;
	}
}

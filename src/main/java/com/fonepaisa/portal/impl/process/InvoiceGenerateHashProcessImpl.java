package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionHeaderTable;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.InvoiceGenerateHashDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.sign.Signatory;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoiceGenerateHashProcessImpl extends ProcessImpl implements ProcessRequestInterface {
	@Autowired
	Signatory signatory;

	private static Logger log = Logger.getLogger(InvoiceGenerateHashProcessImpl.class.getName());

	@Override
	public String getType() {
		return ProcessRequestConstants.INVOICE_GENERATE_HASH;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoiceGenerateHashDTO req = (InvoiceGenerateHashDTO) ioMsg;
		log.info("validate : start validation, genHash : " + req);
		
		CommonUtil.commonValidation(portalSession, req);
		
		InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession,
				req.getInstr_id(), false);
		if (null == instrHdrTbl) {
			throw new PortalException(PortalException.INVALID_INSTR_ID);
		}

		// Payment for the instruction can be done only if it is in Initiated status
		if (InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE.equals(instrHdrTbl.getStatus_flg()) == false) {
			throw new PortalException(PortalException.INVOICE_INSTR_CANNOT_BE_MATCHED);
		}
		log.info("validate : completed validation, genHash : " + req);
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		InvoiceGenerateHashDTO req = (InvoiceGenerateHashDTO) ioMsg;
		log.info("In process, req : " + req);
		
		String signData = "";
		try {
			signData = signatory.generateHashForMessage(portalSession, "");
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.UNABLE_TO_SIGN_MESSAGE);
		}

		req.setMsg_hash(signData);

		req.setPg_url(PropertyImpl.fetchProperty(portalSession, Constants.PG_URL));

		PropertyUtil propertyUtil = new PropertyUtil();
		String portal_url = propertyUtil.getPortalProperty(Constants.PORTAL_URL);
		req.setCallback_failure(portal_url + Constants.INVOICE_PAY_FAILED);
		req.setCallback_success(portal_url + Constants.INVOICE_PAY_SUCCESS);

		InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession,
				req.getInstr_id(), false);
		PartyMaster sellerParty = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession,
				instrHdrTbl.getSeller_party_id());
		PartyMaster buyerParty = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession,
				instrHdrTbl.getBuyer_party_id());

		req.setMerchant_name(sellerParty.getName());
		req.setParty_id(buyerParty.getParty_id());
		req.setParty_mobile(CommonUtil.isSet(buyerParty.getMobile_no()) ? buyerParty.getMobile_no() : "");
		req.setParty_email(CommonUtil.isSet(buyerParty.getEmail()) ? buyerParty.getEmail() : "");
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}
}

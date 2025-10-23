package com.fonepaisa.portal.impl.process.invoice;

import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.portal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.invoice.InvoicePaymentInstructionTable;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.PaymentInquireDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoicePaymentInquireProcessImpl extends ProcessImpl implements ProcessRequestInterface {
	@Autowired
	AATMAUtil aatmaUtil;

	private static Logger log = Logger.getLogger(InvoicePaymentInquireProcessImpl.class.getName());

	@Override
	public String getType() {
		return ProcessRequestConstants.INVOICE_PAYMENT_INQUIRE;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		CommonUtil.commonValidation(portalSession, ioMsg);

		PaymentInquireDTO paymentInquireDTO = (PaymentInquireDTO) ioMsg;
		log.info("In validate, req : " + ioMsg);
		String merchantId = paymentInquireDTO.getMerchant_id();
		String invPymtInstrId = paymentInquireDTO.getReference();

		if (CommonUtil.isSet(merchantId) == false && CommonUtil.isSet(invPymtInstrId) == false) {
			throw new PortalException(PortalException.REFERENCE_FOR_INQUIRE_NOT_PROVIDED);
		}

		CommonUtil.validateMandatoryInput(merchantId, TypeConstants.PARTY_INSTN_ID_MAX_LENGTH,
				PortalException.INVALID_MERCHANT_ID);

		CommonUtil.validateMandatoryInput(invPymtInstrId, TypeConstants.INV_INSTR_ID_MAX_LENGTH,
				PortalException.INVALID_REFERENCE);

		PartyMaster partyRaised = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession,
				paymentInquireDTO.getMerchant_id());
		if (null == partyRaised) {
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}

		InvoicePaymentInstructionTable invPymtTblData = InvoicePaymentInstructionUtil
				.fetchInvPymtInstrByInstrId(portalSession, invPymtInstrId);
		if (null == invPymtTblData) {
			throw new PortalException(PortalException.INVALID_REFERENCE);
		}

		paymentInquireDTO.setPayment_ref("");
		paymentInquireDTO.clearResponseFields();
		log.info("InvoicePaymentInquireQryImpl : validation completed");
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		log.info("In process, req : " + ioMsg);
		PaymentInquireDTO paymentInquireDTO = (PaymentInquireDTO) ioMsg;

		String merchantId = paymentInquireDTO.getMerchant_id();
		String invPymtInstrId = paymentInquireDTO.getReference();
		ProcessPaymentVO processPaymentVO = aatmaUtil.inquirePaymentStatus(portalSession, merchantId, invPymtInstrId,
				null);

		log.info("process, processPaymentVO : " + CommonUtil.createJsonStrFromObj(processPaymentVO));

		// Populate the response to be shown on UI
		String responseCode = processPaymentVO.getResponseCode();
		paymentInquireDTO.setResp_code(responseCode);
		paymentInquireDTO.setResp_msg(processPaymentVO.getResponseMsg());

		paymentInquireDTO.setPayment_ref(processPaymentVO.getPaymentReference());
		paymentInquireDTO.setPymt_status(String.valueOf(processPaymentVO.getStatus()));
		paymentInquireDTO.setTotal_amt(BigDecimal.valueOf(processPaymentVO.getTotal()));

		if (responseCode.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)
				|| responseCode.equals(AATMAConstants.RESPONSE_CODE_9000)) {
			if (null != processPaymentVO.getPayerList() && processPaymentVO.getPayerList().size() > 0) {
				PayerDetailsVO payerDetailsVO = processPaymentVO.getPayerList().get(0);

				paymentInquireDTO.setPymt_address(payerDetailsVO.getAddress());
				paymentInquireDTO.setPymt_address_type(payerDetailsVO.getAddressType());
			}
		}
		log.info("process, updated response details. paymentInquireDTO : "
				+ CommonUtil.createJsonStrFromObj(paymentInquireDTO));
		
		// If the payment status is not successful, then do the following:
		// a. cancel the invoice instruction.
		// b. Mark the payment instruction also to X if payment status is F
		String status = paymentInquireDTO.getPymt_status();
		log.info("process, payment status : " + status);
		if (AATMAConstants.PAYMENT_STATUS_COMPLETED.equals(status) == false) {
			log.info("process, going to mark invoice instruction and payment instruction (if it exists) as cancelled");
			InvoicePaymentInstructionTable invPymtTblData = InvoicePaymentInstructionUtil
					.fetchInvPymtInstrByInstrId(portalSession, invPymtInstrId);
			if (null == invPymtTblData) {
				throw new PortalException(PortalException.INVALID_REFERENCE);
			}
			String invInstrId = invPymtTblData.getInv_instr_id();
			PartyMaster sellerParty = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession,
					invPymtTblData.getSeller_party_id());
			PartyMaster buyerParty = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession,
					invPymtTblData.getBuyer_party_id());

			log.info("process, marking invoice instruction as cancelled, invInstrId : " + invInstrId);
			InvoiceInstructionUtil.cancelInstruction(portalSession, paymentInquireDTO, sellerParty.getParty_instn_id(),
					buyerParty.getParty_instn_id(), invInstrId, false);

			if (AATMAConstants.PAYMENT_STATUS_FAILED.equals(status)) {
				log.info("process, marking payment instruction as failed, invInstrId : " + invInstrId);
				InvoicePaymentInstructionUtil.markPymtInstrFailed(portalSession, paymentInquireDTO, invInstrId, aatmaUtil);
			} else {
				log.info("process, marking payment instruction as cancelled, invInstrId : " + invInstrId);
				InvoicePaymentInstructionUtil.markPymtInstrCancelled(portalSession, paymentInquireDTO, invInstrId, aatmaUtil);
			}
		}
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("reference");
		ArrayList<String> entityKeys = new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("reference");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(PaymentInquireDTO.class);
		return processMetaVO;
	}
}

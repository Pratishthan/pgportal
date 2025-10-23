package com.fonepaisa.portal.impl.process.invoice;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Iterator;
import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.BAMUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.IEMPUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.IEMP;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.BuyerVirtualAddrDTO;
import com.fonepaisa.portal.dto.process.invoice.UPIAddressVO;
import com.fonepaisa.portal.dto.process.invoice.VirtualAddressVO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class BuyerVirtualAddrDetailsFetchImpl extends ProcessImpl implements ProcessRequestInterface {
	private static Logger log = Logger.getLogger(BuyerVirtualAddrDetailsFetchImpl.class.getName());

	private static final String IBL = "IBL";
	private static final String IBL_PREFIX = "Z";

	@Override
	public String getType() {
		return ProcessRequestConstants.BUYER_VA_DATA_FETCH;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		BuyerVirtualAddrDTO req = (BuyerVirtualAddrDTO) ioMsg;
		log.info("In validate, req : " + req);
		CommonUtil.commonValidation(portalSession, req);

		JSONObject json = InvoiceUtil.validateReqInstnDetails(portalSession, req, req.getSeller_instn_id(),
				req.getBuyer_instn_id(), null, null, null, false);
		if (!CommonUtil.isSet(req.getBuyer_instn_id())) {
			req.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
		}
		if (!CommonUtil.isSet(req.getSeller_instn_id())) {
			req.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
		}
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		BuyerVirtualAddrDTO req = (BuyerVirtualAddrDTO) ioMsg;
		log.info("In process, req : " + req);
		PartyMaster buyerPartyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession,
				req.getBuyer_instn_id());

		/*
		 * If there are multiple records, get the list and send the Virtual addresses
		 * for all the available IEMP records. Note: In PG, the virtual address handling
		 * is done only on the 1st record from the list. In Invoice module, a conscious
		 * decision is taken to handle the list and not just retrieve the 1st record.
		 */
		ArrayList<IEMP> iempList = (ArrayList<IEMP>) IEMPUtil.getIEMPByInstnIdAndEventId(portalSession,
				req.getSeller_instn_id(), AATMAConstants.COLLECT);
		if (iempList == null) {
			throw new PortalException(PortalException.VIRTUAL_ADDRESS_NOT_FOUND);
		}

		Iterator<IEMP> iempIter = iempList.iterator();
		while (iempIter.hasNext()) {
			IEMP iemp = iempIter.next();
			INMT inmt = MerchantUtil.fetchInstitution(portalSession, req.getSeller_instn_id());
			BAM bam = BAMUtil.fetchBAMByBankIdAndAcNo(portalSession, iemp.getBank_id(), iemp.getBank_acct_number());
			// TODO this code has to be changed
			// upi data should be set based on the 'TYPE' field in the iemp
			if (bam == null) {
				String upi_note = "";
				try {
					upi_note = PropertyImpl.fetchProperty(portalSession, InvoiceConstants.INVOICE_UPI_NOTE);
				} catch (Exception e) {
					log.error(LoggerUtil.getStackTrace(e, portalSession));
				}
				UPIAddressVO upiAddr = new UPIAddressVO();
				String vpa = iemp.getVirtual_str() + buyerPartyMaster.getExt_id() + '@' + iemp.getBank_acct_number();
				upiAddr.setVpa(vpa);
				upiAddr.setIntent_url(Constants.UPI_CODE_START_STRING + vpa + Constants.UPI_CODE_DELIMITER
						+ Constants.UPI_CODE_PAYEE_NAME + upi_note + inmt.getName());
				req.addUpi_addr(upiAddr);
			} else {
				VirtualAddressVO virtualAddr = new VirtualAddressVO();
				virtualAddr.setBank_ifsc(bam.getBank_ifsc_code());
				virtualAddr.setBank_name(bam.getBank_account_name());
				virtualAddr.setBene_name(inmt.getName());
				virtualAddr.setAcct_number(getVirtualAddrData(portalSession, iemp.getBank_id(), iemp.getVirtual_str(),
						buyerPartyMaster.getParty_id()));
				req.addVirtual_addr(virtualAddr);
			}
		}
		log.info("process, generated virtual address data : " + CommonUtil.createJsonStrFromObj(req));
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
		processMetaVO.setMessageClass(BuyerVirtualAddrDTO.class);
		return processMetaVO;
	}

	private static String getVirtualAddrData(PortalSession portalSession, String bankId, String virtualStr,
			String partyId) throws PortalException {
		String virtualAddr = "";
		switch (bankId) {
			case IBL:
				virtualAddr = IBL_PREFIX + virtualStr + partyId;
				break;
			default:
				throw new PortalException(PortalException.VIRTUAL_ADDRESS_NOT_FOUND);
		}
		
		return virtualAddr;
	}
}

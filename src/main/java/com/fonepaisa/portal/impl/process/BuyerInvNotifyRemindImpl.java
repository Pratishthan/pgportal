package com.fonepaisa.portal.impl.process;


import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.invoice.InvoiceTableUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.db.core.InvoiceTable;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.common.InvoiceTableData;
import com.fonepaisa.portal.dto.process.BuyerNotifRemindDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class BuyerInvNotifyRemindImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(BuyerInvNotifyRemindImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.BUYER_INV_NOTIF_REMIND;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		/*BuyerNotifRemindDTO request =  (BuyerNotifRemindDTO) ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		PartyMaster reqPartyMasterData =  PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getInstn_id());
		if(reqPartyMasterData==null) {
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		if(reqPartyMasterData.getReln_code().equals(InvoiceConstants.BUYER_RELATION_CODE)) {
			throw new PortalException(PortalException.INVALID_SELLER_INSTN_ID);
		}
		if(CommonUtil.isSet(request.getInvoice_id())) {
			InvoiceTable invTable = InvoiceTableUtil.fetchInvoice(portalSession, request.getInvoice_id());
			if(!InvoiceConstants.INV_PENDING_STATUSES_TO_NOTIFY.contains(invTable.getStatus_flg().toString())){
				throw new PortalException(PortalException.INVOICE_NOT_PENDING_TO_NOTIFY);
			}
			if(!CommonUtil.isSet(request.getBuyer_instn_id())) {
				request.setBuyer_instn_id(PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession,
						invTable.getBuyer_party_id()).getParty_instn_id());
			}
			try{
				if(!PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, 
							request.getBuyer_instn_id()).getParty_id().equals(invTable.getBuyer_party_id())) {
					throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
				} 
			}catch(PortalException e) {
				if(e.getMessage().equals(PortalException.INVALID_PARTY_INSTN_ID)) {
					throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
				}else {
					throw e;
				}
			}
			
		}else if(CommonUtil.isSet(request.getBuyer_instn_id())){
			PartyMaster pm = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getBuyer_instn_id());
			if(pm==null) {
				throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
			}
		}else {
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}*/
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		/*BuyerNotifRemindDTO request =  (BuyerNotifRemindDTO) ioMsg;
		ArrayList<InvoiceTable> invoiceTableArr = new ArrayList<InvoiceTable>();
		ArrayList<InvoiceTableData> invoiceTableDataArr = new ArrayList<InvoiceTableData>();
		if(CommonUtil.isSet(request.getInvoice_id())) {
			InvoiceTable invTable = InvoiceTableUtil.fetchInvoice(portalSession, request.getInvoice_id());
			if(!InvoiceConstants.INV_PENDING_STATUSES_TO_NOTIFY.contains(invTable.getStatus_flg().toString())){
				throw new PortalException(PortalException.INVOICE_NOT_PENDING_TO_NOTIFY);
			}
			invoiceTableArr.add(invTable);
			invoiceTableDataArr = InvoiceTableUtil.mapInvTblArrayToInvDataArray(portalSession,invoiceTableArr,Constants.DATE_RESP_FORMAT);
		}else{
			try{
				invoiceTableDataArr = (ArrayList<InvoiceTableData>) InvoiceTableUtil.fetchInvoices(portalSession, 
					PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getBuyer_instn_id()).getParty_id(),
					null, InvoiceConstants.INV_PENDING_STATUSES_TO_NOTIFY,null,null,null,null,null,
					InvoiceConstants.MAX_RECORDS_FOR_NOTIFY,Constants.DATE_REQ_FORMAT);
			}catch(PortalException e ) {
				if(e.getMessage().equals(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA)) {
					throw new PortalException(PortalException.NO_PENDING_INVOICES_UNDER_THIS_BUYER);
				}else {
					throw e;
				}
			}
		}
		if(InvoiceTableUtil.buyerNotifyRemind(portalSession,invoiceTableDataArr,
				request.getBuyer_instn_id(),InvoiceConstants.BUYER_INV_REMIND)) {
			return;
		}else {
			throw new PortalException(PortalException.FAILED_TO_NOTIFY);
		}*/
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		entityKeys.add("buyer_instn_id");
		entityKeys.add("invoice_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(BuyerNotifRemindDTO.class);
		return processMetaVO;
	}
	
}

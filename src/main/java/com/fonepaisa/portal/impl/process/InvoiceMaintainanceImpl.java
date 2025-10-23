package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;


import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceTableUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceMaintainanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Service
public class InvoiceMaintainanceImpl extends FileMaintenanceImpl implements FileMaintenanceInterface{
	private static Logger log = Logger.getLogger(InvoiceMaintainanceImpl.class.getName());
	
	@Override
	public String getType() {
		return FileMaintenanceConstants.INVOICE;
	}
	
	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		InvoiceMaintainanceDTO req = (InvoiceMaintainanceDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, req);
		InvoiceTableUtil.validateInvModifyData(req.getInv_data(),req,portalSession);
		return;
	}

	@Override
	public void validateForAdd(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		InvoiceMaintainanceDTO req = (InvoiceMaintainanceDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, req);
        InvoiceTableUtil.validateInvCreateData(req.getInv_data(),ioMsg,portalSession);		
		return;
	}

	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		InvoiceMaintainanceDTO req = (InvoiceMaintainanceDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, req);
		return;
	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		InvoiceMaintainanceDTO req = (InvoiceMaintainanceDTO)ioMsg;
		InvoiceTableUtil.createInvData(req.getInv_data(),portalSession,ioMsg);
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		InvoiceMaintainanceDTO req = (InvoiceMaintainanceDTO)ioMsg;
		InvoiceTableUtil.ModifyInvData(req.getInv_data(),portalSession,ioMsg);
		return;
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		
		return;
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("buyer_instn_id");
		entityKeys.add("seller_instn_id");
		entityKeys.add("inv_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(InvoiceMaintainanceDTO.class);
		return processMetaVO;
	}
	
}

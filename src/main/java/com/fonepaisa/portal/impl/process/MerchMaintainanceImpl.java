package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.invoice.MerchMaintainanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class MerchMaintainanceImpl extends FileMaintenanceImpl implements FileMaintenanceInterface {
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger logger = Logger.getLogger(MerchMaintainanceImpl.class);

	@Override
	public String getType() {
		return FileMaintenanceConstants.SELLER_ONBOARD;
	}

	@Override
	public void validateForModify(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {

		// throw error since its not implemented yet
		/*
		 * MerchMaintainanceDTO req = (MerchMaintainanceDTO)ioMsg;
		 * CommonUtil.commonValidation(portalSession, req);
		 * req.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, req,
		 * req.getMerchant_id()));
		 * MerchMasterUtil.validateMerchantDetails(portalSession, req.getMerchant_id());
		 * return ;
		 */
		throw new PortalException(PortalException.UNAUTHORISED_API_CALL);
	}

	@Override
	public void validateForAdd(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		MerchMaintainanceDTO req = (MerchMaintainanceDTO) ioMsg;
		boolean isOperation = PropertyImpl.isOperations(portalSession, req.getInstn_id());
		if (false == isOperation) {
			throw new PortalException(PortalException.INVALID_INSTN_ID);
		}
		CommonUtil.commonValidation(portalSession, req);
		req.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, req, req.getMerchant_id()));
		PartyMasterUtil.validateMerchantDetails(portalSession, req.getMerchant_id());
		return;
	}

	@Override
	public void validateForFetch(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		/*
		 * MerchMaintainanceDTO req = (MerchMaintainanceDTO)ioMsg;
		 * CommonUtil.commonValidation(portalSession, req);
		 * req.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, req,
		 * req.getMerchant_id())); return;
		 */
		throw new PortalException(PortalException.UNAUTHORISED_API_CALL);
	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		MerchMaintainanceDTO req = (MerchMaintainanceDTO) ioMsg;
		PartyMasterUtil.createMerchant(portalSession, req.getMerchant_id(), req, aatmaUtil);
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		MerchMaintainanceDTO req = (MerchMaintainanceDTO) ioMsg;
		// InvoiceTableUtil.ModifyInvData(req.getInv_data(),portalSession,ioMsg);
		return;
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {

		return;
	}

	@Override
	public void postProcess(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		logger.info("in merchant postProcess, ioMsg : " + ioMsg);
		MerchMaintainanceDTO req = (MerchMaintainanceDTO) ioMsg;
		if (portalSession.getAction().equalsIgnoreCase(ActionConstants.ADD)) {
			PartyMasterUtil.createMerchWAM(portalSession, req.getMerchant_id(), req, aatmaUtil);
			logger.info("creating Merchant user");
			PartyMasterUtil.createMerchantUser(portalSession, req.getMerchant_id(), req, aatmaUtil);
		}
		return;
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys = new ArrayList<String>();
		entityKeys.add("merchant_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(MerchMaintainanceDTO.class);
		return processMetaVO;
	}

}

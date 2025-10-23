package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;


import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.LoanApplicationUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.LoanApplicationReqDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Service
public class LoanApplicationMaintainceImpl extends FileMaintenanceImpl implements FileMaintenanceInterface{
	private static Logger log = Logger.getLogger(LoanApplicationMaintainceImpl.class.getName());
	
	@Override
	public String getType() {
		return FileMaintenanceConstants.LOAN_REQ;
	}
	
	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		LoanApplicationReqDTO req = (LoanApplicationReqDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, req);
		LoanApplicationUtil.validateLoanApplicationDataForModfify(portalSession, req);
		log.debug("request validated");
		return;
	}

	@Override
	public void validateForAdd(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		LoanApplicationReqDTO req = (LoanApplicationReqDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, req);
		LoanApplicationUtil.validateLoanApplicationDataForCreate(portalSession, req);
		log.debug("request validated");
		return;
	}

	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		LoanApplicationReqDTO req = (LoanApplicationReqDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, req);
		LoanApplicationUtil.validateLoanApplicationDataForFetch(portalSession, req);
		log.debug("request validated");
		return;
	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		LoanApplicationReqDTO req = (LoanApplicationReqDTO)ioMsg;
		LoanApplicationUtil.createLoanApplication(portalSession, req);
		log.debug("request processed");
		return;
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		LoanApplicationReqDTO req = (LoanApplicationReqDTO)ioMsg;
		LoanApplicationUtil.modifyLoanApplication(portalSession, req);
		log.debug("request processed");
		return;
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		LoanApplicationReqDTO req = (LoanApplicationReqDTO)ioMsg;
		LoanApplicationUtil.fetchLoanApplication(portalSession, req);
		log.debug("request processed");
		return;
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("applicant_type");
		entityKeys.add("applicant_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(LoanApplicationReqDTO.class);
		return processMetaVO;
	}
	
}

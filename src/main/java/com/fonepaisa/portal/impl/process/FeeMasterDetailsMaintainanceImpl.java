package com.fonepaisa.portal.impl.process;

import java.sql.Date;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.SchoolUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.FeeMasterDetailsMaintainanceDTO;
import com.fonepaisa.portal.dto.process.MerchantActivateDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class FeeMasterDetailsMaintainanceImpl extends FileMaintenanceImpl implements FileMaintenanceInterface {

	@Override
	public String getType() {
		return FileMaintenanceConstants.FEE_MASTER_DETAILS;
	}

	@Override
	public void validateForModify(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		FeeMasterDetailsMaintainanceDTO feeDetails = (FeeMasterDetailsMaintainanceDTO) ioMsg;
		if(feeDetails.getSer_no() <=0){
			throw new PortalException(PortalException.SERIAL_NO_MANDATORY);
		}
		CommonUtil.validateMandatoryInput(feeDetails.getGuardian_name(), 
				TypeConstants.GUARDIAN_NAME_MAX_LENGTH, PortalException.GUARDIAN_NAME_INVALID);
		CommonUtil.validateMandatoryInput(feeDetails.getGuardian_mobile_no(), 
				TypeConstants.MOBILE_NO_LENGTH, PortalException.GUARDIAN_MOBILE_NUM_INVALID);
		if(!CommonUtil.isSet(feeDetails.getGuardian_email())){
			throw new PortalException(PortalException.GUARDIAN_EMAIL_INVALID);
		}
		if(feeDetails.getGuardian_email().length()>TypeConstants.EMAIL_LENGTH){
			throw new PortalException(PortalException.GUARDIAN_EMAIL_INVALID);
		}
		if(CommonUtil.regexValidation(feeDetails.getGuardian_name(), Constants.INVALID_NAME_REGEX)){
			throw new PortalException(PortalException.GUARDIAN_NAME_INVALID);
		}
		if(!CommonUtil.regexValidation(feeDetails.getGuardian_email(), Constants.MUTIPLE_EMAIL_REGEX)){
			throw new PortalException(PortalException.GUARDIAN_EMAIL_INVALID);
		}
		if(CommonUtil.regexValidation(feeDetails.getGuardian_mobile_no(), Constants.INVALID_NUMBER_REGEX)){
			throw new PortalException(PortalException.GUARDIAN_MOBILE_NUM_INVALID);
		}
	}

	@Override
	public void validateForAdd(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void validateForFetch(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		FeeMasterDetailsMaintainanceDTO feeDetails = (FeeMasterDetailsMaintainanceDTO) ioMsg;
		Date updAt = new Date(System.currentTimeMillis());
		Boolean status =SchoolUtil.updateGDtlsOnFeeMasterTable(portalSession, feeDetails.getGuardian_name()
				, feeDetails.getGuardian_mobile_no(), feeDetails.getGuardian_email(), updAt, 
				feeDetails.getUser_id()+"__"+feeDetails.getInstn_id(),feeDetails.getSer_no(),
				feeDetails.getInstn_id());
		if(status){
			feeDetails.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			feeDetails.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			return;
		}else {
			throw new PortalException(PortalException.FAILED_TO_UPDATE_FEE_DATA);
		}
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("ser_no");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(FeeMasterDetailsMaintainanceDTO.class);
		return processMetaVO;
	}

	

}


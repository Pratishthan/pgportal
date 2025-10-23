package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ConfigUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.FetchPasswordPolicyDTO;
import com.fonepaisa.portal.dto.process.MerchantStoreMaintainanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class PasswordPolicyFetchImpl extends FileMaintenanceImpl implements FileMaintenanceInterface {
	static Logger log = Logger.getLogger(PasswordPolicyFetchImpl.class.getName());
	@Override
	public String getType() {
		return FileMaintenanceConstants.PASSWORD_POLICY;
	}
	@Override
	public void authorize(PortalSession portalSession, FileMaintenanceDTO inquiryDto) throws PortalException {
		return; 
	}
	@Override
	public void validateForModify(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		
	}

	@Override
	public void validateForAdd(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void validateForFetch(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		FetchPasswordPolicyDTO request = (FetchPasswordPolicyDTO) ioMsg;
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			if(CommonUtil.isSet(request.getId())==false){
				request.setId(request.getInstn_id());
			}
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
		}
		return;
	}

	

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
	
	
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		FetchPasswordPolicyDTO feeDetails = (FetchPasswordPolicyDTO) ioMsg;
		try{
			String password_policy_key		      = PropertyImpl.fetchProperty(portalSession, Constants.PASSWORD_POLICY);
			if(CommonUtil.isSet(password_policy_key)){
				ArrayList<Reference_Data_Table> rdt_data = ConfigUtil.getReferenceData(portalSession, Constants.PASSWORD_POLICY, password_policy_key);
				String[] policyDetails = CommonUtil.getPasswordPolicyDetails(rdt_data);
				if(policyDetails!=null && policyDetails.length==2){
					feeDetails.setRegex(policyDetails[0]);
					feeDetails.setErr_msg(policyDetails[1]);
					return;
				}else{
					throw new PortalException(PortalException.NOT_SETUP);
				}
			}else{
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}catch(PortalException e){
			throw e;
		}catch(Exception e){
			log.error(LoggerUtil.getStackTrace(e,portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(FetchPasswordPolicyDTO.class);
		return processMetaVO;
	}
}


package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserInboxConstants;
import com.fonepaisa.portal.common.UserInboxUtil;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.UIT;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.UserInboxHandlerDTO;
import com.fonepaisa.portal.dto.process.FeeMasterDetailsMaintainanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class UserInboxHandlerImpl extends FileMaintenanceImpl implements FileMaintenanceInterface{
	private static final Logger log = Logger.getLogger(UserInboxHandlerImpl.class);
	
	@Override
	public String getType() {
		return InquireConstants.USER_INBOX;
	}
	@Override
	public void authorize(PortalSession portalSession, FileMaintenanceDTO inquiryDto) throws PortalException {
		return; 
	}

	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		UserInboxHandlerDTO request = (UserInboxHandlerDTO)ioMsg;
		log.debug("request for modify");
		//TODO
	}

	@Override
	public void validateForAdd(PortalSession portalSession,FileMaintenanceDTO ioMsg) throws PortalException {
		UserInboxHandlerDTO request = (UserInboxHandlerDTO)ioMsg;
		//TODO
		return;
	}

	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		UserInboxHandlerDTO request = (UserInboxHandlerDTO)ioMsg;
		CommonUtil.validateMandatoryInput(request.getIbx_seq_no(),TypeConstants.USER_IBX_LENGTH_SEQ,PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		if(request.getUser_type()==null) {
			request.setUser_type(UserInboxConstants.INDIVIDUAL_USER_TYPE);
		}
		try {
			request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
		}catch(PortalException e) {
			request.setMerchant_id(request.getMerchant_id());
		}

	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		UserInboxHandlerDTO request = (UserInboxHandlerDTO)ioMsg;
		//TODO
		return;
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		//TODO
		
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		UserInboxHandlerDTO request = (UserInboxHandlerDTO)ioMsg;
		String user_id_for_fetch = "";
		
		if(request.getUser_type().equals(UserInboxConstants.INDIVIDUAL_USER_TYPE)) {
			if(CommonUtil.isSet(request.getFetch_user_id())) {
				user_id_for_fetch = UserUtil.getUserId(portalSession,  request.getMerchant_id(), request.getFetch_user_id()) ;
			}else {
				user_id_for_fetch = request.getUser_id();
			}
		}else {
			user_id_for_fetch = request.getGroup_id();
		}
		
		ArrayList<UIT> resList = UserInboxUtil.getReportData(portalSession, user_id_for_fetch, 
				 request.getMerchant_id(), request.getUser_type(),
				 "",null, request.getIbx_seq_no(),"","");
		request.setInbox_data(UserInboxUtil.getMappedData(resList, portalSession).get(0));
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("app_type");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("seq_no");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(FeeMasterDetailsMaintainanceDTO.class);
		return processMetaVO;
	}
}

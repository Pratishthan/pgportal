package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.AddUserProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class AddUserProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(AddUserProcessImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.ADD_USER;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		AddUserProcessDTO request=(AddUserProcessDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		UserUtil.validateAddUserData(portalSession, request.getUser_data(), request);
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		AddUserProcessDTO request=(AddUserProcessDTO)ioMsg;
		UserUtil.addUser(portalSession, request.getUser_data(), request, aatmaUtil);
		return;
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(AddUserProcessDTO.class);
		return processMetaVO;
	}
	
}

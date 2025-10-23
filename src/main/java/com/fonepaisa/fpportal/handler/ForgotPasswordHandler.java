package com.fonepaisa.fpportal.handler;

import java.security.MessageDigest;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ForgotPasswordDTO;
import com.fonepaisa.fpportal.dto.ProcUserProfileDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.exception.PortalException;

@Service("forgotUserPassword")
public class ForgotPasswordHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(ForgotPasswordHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
         return null;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("processForgotPassword : start validation");

		ForgotPasswordDTO forgotPasswordDTO= (ForgotPasswordDTO)ioMessage;
		log.info("processForgotPassword : start validation__ " + forgotPasswordDTO.toString());

		if (forgotPasswordDTO.getInstitutionID() == null){
			throw new PortalException(PortalException.INVALID_SUPERVISOR_ID);
		}
     
		if (forgotPasswordDTO.getSupervisorID() == null){
			throw new PortalException(PortalException.INVALID_SUPERVISOR_ID);
		}
		if (forgotPasswordDTO.getSupervisorPassword() == null){
			throw new PortalException(PortalException.INVALID_SUPERVISOR_PASSWORD);
		}		
		if (forgotPasswordDTO.getUserID() == null ){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (forgotPasswordDTO.getUserID().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (forgotPasswordDTO.getPassword()==null){
			throw new PortalException(PortalException.INVLID_PASSWORD);
		} else {
			try{
				byte byt[] = forgotPasswordDTO.getPassword().getBytes();
	            MessageDigest mdigest = MessageDigest.getInstance("SHA-1");
	            for (int i = 0; i < 3; i++) {
	                byt = mdigest.digest(byt);
	            }
	            String str = CommonUtil.bytesToHexString(byt);
	            forgotPasswordDTO.setPassword(str);

			} catch(Exception e) {
				throw new PortalException(PortalException.INVLID_PASSWORD);
			}
		}
		if (forgotPasswordDTO.getSupervisorPassword()==null){
			throw new PortalException(PortalException.INVLID_PASSWORD);
		} else {
			try{
				byte byt[] = forgotPasswordDTO.getSupervisorPassword().getBytes();
	            MessageDigest mdigest = MessageDigest.getInstance("SHA-1");
	            for (int i = 0; i < 3; i++) {
	                byt = mdigest.digest(byt);
	            }
	            String str = CommonUtil.bytesToHexString(byt);
	            forgotPasswordDTO.setSupervisorPassword(str);

			} catch(Exception e) {
				throw new PortalException(PortalException.INVLID_PASSWORD);
			}
		}
		forgotPasswordDTO.setResponseCode("");
		forgotPasswordDTO.setResponseMessage("");
		log.info("processForgotPassword : completed validation");
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("forgotPassword : start process");
		ForgotPasswordDTO forgotPassword= (ForgotPasswordDTO)ioMessage;	 
		log.info("INSIDE___  " +forgotPassword.toString());
		Uaut_Table uaut = uautDAO.getUserDetailsfromFMTUserId(forgotPassword.getSupervisorID(), forgotPassword.getInstitutionID());
		if(uaut != null) {
			forgotPassword.setIntSupervisorID(uaut.getUser_Id());
		}
        aatmaRequestsUtil.processForgotPassword(forgotPassword,uautDAO);

		log.info("process forgot Password : completed process");
		return forgotPassword;
	}
}

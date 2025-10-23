package com.fonepaisa.fpportal.handler;

import java.security.MessageDigest;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ChangePasswordDTO;
import com.fonepaisa.fpportal.dto.ProcUserProfileDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ConfigUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.exception.PortalException;

@Service("changePassword")
public class ChangePasswordHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(ChangePasswordHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		return null;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("changePassword : start validation");

		ChangePasswordDTO changeDTO= (ChangePasswordDTO)ioMessage;
		log.info("changePassword : start validation__ " + changeDTO.toString());

		if (changeDTO.getToken() == null){
			changeDTO.setToken("");
		}
		if (changeDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (changeDTO.getInstnId() == null || changeDTO.getInstnId().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (changeDTO.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (changeDTO.getUserId() == null ){
			changeDTO.setUserId("");
		}
		if (changeDTO.getUserId().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (changeDTO.getCurrPassword()==null){
			throw new PortalException(PortalException.INVLID_PASSWORD);
		} else {
			try{
				byte byt[] = changeDTO.getCurrPassword().getBytes();
	            MessageDigest mdigest = MessageDigest.getInstance("SHA-1");
	            for (int i = 0; i < 3; i++) {
	                byt = mdigest.digest(byt);
	            }
	            String str = CommonUtil.bytesToHexString(byt);
	            changeDTO.setCurrPassword(str);

			} catch(Exception e) {
				throw new PortalException(PortalException.INVLID_PASSWORD);
			}
		}
		if (changeDTO.getNewPassword()==null){
			throw new PortalException(PortalException.INVLID_PASSWORD);
		} else {
			/*String pci_policy_flag  = Constants.YES;
			try{
				pci_policy_flag = uautDAO.fetch_1(uautDAO, Constants.PCI_POLICY_FLAG).getValue();
			}catch(Exception e){
				log.error(LoggerUtil.getStackTrace(e));
			}
			if(!pci_policy_flag.equals(Constants.NO)){
				if(CommonUtil.validatePassword(changeDTO.getNewPassword())==false){
					throw new PortalException(PortalException.INVLID_PASSWORD);
				}
			}*/
			Boolean pass_validated = false;
			try{
				String password_policy_key = uautDAO.fetch_1(uautDAO, Constants.PASSWORD_POLICY).getValue(); 
				ArrayList<Reference_Data_Table> rdt_data = uautDAO.getReferenceData( Constants.PASSWORD_POLICY, password_policy_key);
				String[] policyDetails = CommonUtil.getPasswordPolicyDetails(rdt_data);
				if(policyDetails!=null && policyDetails.length==2){
					if(CommonUtil.regexValidationCaseSensitive(changeDTO.getNewPassword(), policyDetails[0])){
						log.debug("password valid");
						pass_validated =true;
					}else{
						log.debug("password invalid");
						throw new PortalException(PortalException.INVLID_PASSWORD);

					}
				}else{
					log.debug("No data setup");
				}

			}catch(Exception e){
				log.error("exception in fetching password policy from db");
				log.debug(LoggerUtil.getStackTrace(e));
			}
			if(!pass_validated){
				if(CommonUtil.validatePassword(changeDTO.getNewPassword())==false){
					throw new PortalException(PortalException.INVLID_PASSWORD);
				}
			}
			try{
				byte byt[] = changeDTO.getNewPassword().getBytes();
	            MessageDigest mdigest = MessageDigest.getInstance("SHA-1");
	            for (int i = 0; i < 3; i++) {
	                byt = mdigest.digest(byt);
	            }
	            String str = CommonUtil.bytesToHexString(byt);
	            changeDTO.setNewPassword(str);

			} catch(Exception e) {
				throw new PortalException(PortalException.INVLID_PASSWORD);
			}
		}
		changeDTO.setResponseCode("");
		changeDTO.setResponseMessage("");
		log.info("changePassword : completed validation"+changeDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("changePassword : start process"+ioMessage);
		ChangePasswordDTO changeDTO= (ChangePasswordDTO)ioMessage;		
		aatmaRequestsUtil.changePassword(changeDTO, uautDAO);
		log.info("changePassword : completed process"+changeDTO);
		return changeDTO;
	}
}

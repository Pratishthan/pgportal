package com.fonepaisa.fpportal.handler;

import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.RemoveSchoolPBreq;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("RemoveSchoolPendReq")
public class RemoveSchoolPendReq implements ServiceRequestHandlerInterface {
			@Autowired
			private UautDAO uautDAO;
			@Autowired
			private ServiceRequestHandler serviceRequestHandler;
			@Autowired
			private AATMARequestsUtil aatmaRequestsUtil;

			static Logger log = Logger.getLogger(Get_PDI_download.class.getName());
			@Override
			public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
				log.info("Student data upload handler : Create Auth Object");
			    RemoveSchoolPBreq sduDTO= (RemoveSchoolPBreq)ioMessage;
				AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
				authorizeMessageVO.setInstnId(sduDTO.getInstn_id());
				authorizeMessageVO.setUserId(sduDTO.getUser_id());
				authorizeMessageVO.setToken(sduDTO.getToken());
				authorizeMessageVO.setDeviceType(sduDTO.getDevice_type());
				String hashInput=sduDTO.getToken()+Constants.HASH_DELIMITER;
				hashInput+=sduDTO.getInstn_id()+Constants.HASH_DELIMITER;
				hashInput+=sduDTO.getUser_id();
				authorizeMessageVO.setHashInput(hashInput);
				log.info("Student data upload : Create Auth Object completed");
				return authorizeMessageVO;

			}

			@Override
			public void validate(Object ioMessage) throws PortalException {
				log.info("Student data upload : start validation");

				RemoveSchoolPBreq sduDTO= (RemoveSchoolPBreq)ioMessage;
				log.info("Student data upload : start validation__ " + sduDTO.toString());
				if (sduDTO.getToken() == null){
					sduDTO.setToken("");
				}
				if (sduDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
					throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
				}
				if (sduDTO.getInstn_id() == null || sduDTO.getInstn_id().trim().isEmpty()){
					throw new PortalException(PortalException.INSTN_ID_MANDATORY);
				}
				if (sduDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
				if (sduDTO.getUser_id() == null ){
					sduDTO.setUser_id("");
				}
				if (sduDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
					throw new PortalException(PortalException.USER_ID_INVALID);
				}
				log.info("Student data upload : completed validation");
			}
			@Override
			public Object process(Object ioMessage) throws PortalException {
				RemoveSchoolPBreq sduDTO	  = (RemoveSchoolPBreq)ioMessage;
	    	    Date date 					  = new Date();
	    	    long t 						  = date.getTime();
	    		java.sql.Date sqldate 		  = new java.sql.Date(t);
				String Update_id			  = sduDTO.getInstn_id()+"__"+sduDTO.getUser_id();
				Boolean status = uautDAO.SetDSchoolCollectPayReq("D",sqldate,Update_id,Constants.REMOVE_BULK_RECORD_MSG,sduDTO.getSerNo(),sduDTO.getInstn_id());
				if(status){
					sduDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
					sduDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
				}else{
				 throw new PortalException(PortalException.FAILED_TO_REMOVE_S_B_R);	
				}
				return sduDTO;
			}
	}

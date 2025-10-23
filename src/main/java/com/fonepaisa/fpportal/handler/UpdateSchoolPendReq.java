package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.UpdatePendFeeReqdto;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("UpdateSchoolPendReq")
public class UpdateSchoolPendReq implements ServiceRequestHandlerInterface {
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
			    UpdatePendFeeReqdto sduDTO= (UpdatePendFeeReqdto)ioMessage;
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

				UpdatePendFeeReqdto sduDTO= (UpdatePendFeeReqdto)ioMessage;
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
				UpdatePendFeeReqdto sduDTO	  = (UpdatePendFeeReqdto)ioMessage;
	    	    Date date 					  = new Date();
	    	    long t 						  = date.getTime();
	    		java.sql.Date sqldate 		  = new java.sql.Date(t);
				String Update_id			  = sduDTO.getInstn_id()+"__"+sduDTO.getUser_id();
				SimpleDateFormat sdf_dob = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
				try {
	    		 	java.sql.Date sql_exp 	   = new java.sql.Date(sdf_dob.parse(sduDTO.getExp_date()).getTime());
	    		 	java.sql.Date sql_over_due = new java.sql.Date(sdf_dob.parse(sduDTO.getOver_due_date()).getTime());
	    		 	Boolean status = uautDAO.updatePendFeeData(sqldate,Update_id,sduDTO.getSer_no(),sduDTO.getInstn_id(),sduDTO.getFees(),sql_exp,sql_over_due);
					if(status){
						sduDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
						sduDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
					}else{
					 throw new PortalException(PortalException.FAILED_TO_UPDATE_FEE_DATA);	
					}
	    		}catch (java.text.ParseException e1) {
					throw new PortalException(PortalException.INVALID_DOB_SCHOOL); 
				}
				
				return sduDTO;
			}
	}

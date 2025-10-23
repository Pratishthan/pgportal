package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.UpdateStudentStatusDTO;
import com.fonepaisa.fpportal.entity.SchoolMasterData;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("UpdateStudentStatusHandler")
public class UpdateStudentStatusHandler  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;

		static Logger log = Logger.getLogger(UpdateStudentStatusHandler.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
			log.info("school fee generate : Create Auth Object");
			UpdateStudentStatusDTO sch_DTO= (UpdateStudentStatusDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(sch_DTO.getInstn_id());
			authorizeMessageVO.setUserId(sch_DTO.getUser_id());
			authorizeMessageVO.setToken(sch_DTO.getToken());
			authorizeMessageVO.setDeviceType(sch_DTO.getDevice_type());
			String hashInput=sch_DTO.getId()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getAdmission_no()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			log.info("school fee generate : Create Auth Object completed");
			return authorizeMessageVO;

		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("school fee generate : start validation");

			UpdateStudentStatusDTO sch_DTO= (UpdateStudentStatusDTO)ioMessage;
			log.info("school fee generate: start validation__ " + sch_DTO.toString());

			if (sch_DTO.getToken() == null){
				sch_DTO.setToken("");
			}
			if (sch_DTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (sch_DTO.getInstn_id() == null || sch_DTO.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (sch_DTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (sch_DTO.getUser_id() == null ){
				sch_DTO.setUser_id("");
			}
			if (sch_DTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if(sch_DTO.getAdmission_no() == null || sch_DTO.getAdmission_no().trim().isEmpty()){
				throw new PortalException(PortalException.ADMISSION_NUMBER_MANDATORY);
			}
			log.info("school fee generate  : completed validation"+sch_DTO);
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			UpdateStudentStatusDTO sch_DTO= (UpdateStudentStatusDTO)ioMessage;
			Date date = new Date();
			java.sql.Date sqlDate = new java.sql.Date(date.getTime());
			
			int result = uautDAO.updateStudentStatus(sch_DTO.getAdmission_no(), 
					sch_DTO.getInstn_id(), sch_DTO.getStatus(),
					sch_DTO.getInstn_id()+"__"+sch_DTO.getUser_id(), sqlDate);
			if(result>0){
				sch_DTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
				sch_DTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}else{
				sch_DTO.setRespCode(PortalException.getCode(PortalException.NOT_SETUP));
				sch_DTO.setRespMsg(PortalException.getDescription(PortalException.NOT_SETUP));
			}
			return sch_DTO;
		}
	}


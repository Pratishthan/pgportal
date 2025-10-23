package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchStudentdataDTO;
import com.fonepaisa.fpportal.entity.SchoolMasterData;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchStudentData")
public class FetchStudentData  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;

		static Logger log = Logger.getLogger(FetchStudentData.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
			log.info("school fee generate : Create Auth Object");
			FetchStudentdataDTO sch_DTO= (FetchStudentdataDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(sch_DTO.getInstn_id());
			authorizeMessageVO.setUserId(sch_DTO.getUser_id());
			authorizeMessageVO.setToken(sch_DTO.getToken());
			authorizeMessageVO.setDeviceType(sch_DTO.getDevice_type());
			String hashInput=sch_DTO.getToken()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getUser_id();
			MessageSignatory signatory = new MessageSignatory();
			try {
				authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
			}
			catch (Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
			authorizeMessageVO.setHashInput(hashInput);
			log.info("school fee generate : Create Auth Object completed");
			return authorizeMessageVO;

		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("school fee generate : start validation");

			FetchStudentdataDTO sch_DTO= (FetchStudentdataDTO)ioMessage;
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
				/*if (sch_DTO.getSchool_Section() == null || sch_DTO.getSchool_Section().trim().isEmpty()){
					throw new PortalException(PortalException.SECTION_MANDATORY);
				}*/
				if (sch_DTO.getSchool_Standard() == null || sch_DTO.getSchool_Standard().trim().isEmpty()){
					throw new PortalException(PortalException.STANDARD_MANDATORY);
				}
			}
			log.info("school fee generate  : completed validation"+sch_DTO);
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			FetchStudentdataDTO sch_DTO= (FetchStudentdataDTO)ioMessage;
			List<SchoolMasterData> output_list;
			log.info("adm No "+sch_DTO.getAdmission_no());
			if(sch_DTO.getAdmission_no() == null || sch_DTO.getAdmission_no().trim().isEmpty()){
				output_list =uautDAO.getschool_bulkDW(sch_DTO.getSchool_Standard(),sch_DTO.getSchool_Section(),sch_DTO.getInstn_id());
			}else{
				output_list = uautDAO.fetchStudentData(sch_DTO.getAdmission_no(),sch_DTO.getInstn_id());
			}
			if (output_list == null || output_list.isEmpty()) {
				sch_DTO.setRespCode(PortalException.getCode(PortalException.NO_RECORDS));
				sch_DTO.setRespMsg(PortalException.getDescription(PortalException.NO_RECORDS));
				return sch_DTO;
			}else{
				sch_DTO.setStudent_data((ArrayList<SchoolMasterData>)output_list);
				sch_DTO.setTotal_records(output_list.size());
				sch_DTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
				sch_DTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
				return sch_DTO;
			}
		}
	}


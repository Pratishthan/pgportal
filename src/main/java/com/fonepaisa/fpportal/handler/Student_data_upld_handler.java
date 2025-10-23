package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.Student_Data_uploadDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("Student_data_upld_handler")
public class Student_data_upld_handler implements ServiceRequestHandlerInterface {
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
		    Student_Data_uploadDTO SduDTO= (Student_Data_uploadDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(SduDTO.getInstn_id());
			authorizeMessageVO.setUserId(SduDTO.getUser_id());
			authorizeMessageVO.setToken(SduDTO.getToken());
			authorizeMessageVO.setDeviceType(SduDTO.getDevice_type());
			String hashInput=SduDTO.getToken()+Constants.HASH_DELIMITER;
			hashInput+=SduDTO.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=SduDTO.getUser_id();
			MessageSignatory signatory = new MessageSignatory();
			try {
				authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
			}
			catch (Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
			authorizeMessageVO.setHashInput(hashInput);
			log.info("Student data upload : Create Auth Object completed");
			return authorizeMessageVO;

		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("Student data upload : start validation");

			 Student_Data_uploadDTO SduDTO= (Student_Data_uploadDTO)ioMessage;
			log.info("Student data upload : start validation__ " + SduDTO.toString());

			if (SduDTO.getToken() == null){
				SduDTO.setToken("");
			}
			if (SduDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (SduDTO.getInstn_id() == null || SduDTO.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (SduDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (SduDTO.getUser_id() == null ){
				SduDTO.setUser_id("");
			}
			if (SduDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			log.info("Student data upload : completed validation");
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			JSONObject jObj = new JSONObject();
			try {
				jObj.put("valid", new Boolean(true));
			} catch (JSONException e) {
				e.printStackTrace();
			}
			return jObj;
		}
}

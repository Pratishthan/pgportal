package com.fonepaisa.fpportal.handler;

import java.sql.SQLException;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchSchoolDataDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("Fetch_school_parms")
public class FetchSchoolParmsHandler implements ServiceRequestHandlerInterface {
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
			    FetchSchoolDataDTO sduDTO= (FetchSchoolDataDTO)ioMessage;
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

				FetchSchoolDataDTO sduDTO= (FetchSchoolDataDTO)ioMessage;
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
				FetchSchoolDataDTO sduDTO= (FetchSchoolDataDTO)ioMessage;
				try{
					
					String[] requested_Columns  = sduDTO.getColumns_needed().split(Pattern.quote("|"));
					log.info(requested_Columns);
					JSONObject fetched_values = new JSONObject();
					for(int i=0;i<requested_Columns.length;i++){
						log.info("fetching_column"+requested_Columns[i]);
						fetched_values.put(requested_Columns[i],uautDAO.fDFSchool_parms(sduDTO.getInstn_id(), requested_Columns[i]));
					}
					sduDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
					sduDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
					sduDTO.setValuesInString(fetched_values.toString());
					return sduDTO;
				}catch(JSONException | SQLException e){
					e.printStackTrace();
					sduDTO.setRespCode("7999");
					sduDTO.setRespMsg("SYSTEM!!FAILURE");
					return sduDTO;
				}
			}
	}

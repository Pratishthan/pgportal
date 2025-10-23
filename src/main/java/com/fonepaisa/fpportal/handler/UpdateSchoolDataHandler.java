package com.fonepaisa.fpportal.handler;

import java.sql.Clob;
import java.sql.SQLException;
import java.util.Date;
import java.util.Iterator;

import javax.sql.rowset.serial.SerialException;

import oracle.sql.CLOB;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.SchoolParamList;
import com.fonepaisa.fpportal.dto.UpdateSchoolDataDTO;
import com.fonepaisa.fpportal.entity.SchoolParamTable;
import com.fonepaisa.fpportal.entity.SchoolParamTableUpdate;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("UpdateSchoolDataHandler")
public class UpdateSchoolDataHandler implements ServiceRequestHandlerInterface {
			@Autowired
			private UautDAO uautDAO;
			@Autowired
			private ServiceRequestHandler serviceRequestHandler;
			@Autowired
			private AATMARequestsUtil aatmaRequestsUtil;

			static Logger log = Logger.getLogger(UpdateSchoolDataHandler.class.getName());
			@Override
			public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
				log.info("Student data upload handler : Create Auth Object");
			    UpdateSchoolDataDTO updateDTO= (UpdateSchoolDataDTO)ioMessage;
				AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
				authorizeMessageVO.setInstnId(updateDTO.getInstn_id());
				authorizeMessageVO.setUserId(updateDTO.getUser_id());
				authorizeMessageVO.setToken(updateDTO.getToken());
				authorizeMessageVO.setDeviceType(updateDTO.getDevice_type());
				String hashInput=updateDTO.getToken()+Constants.HASH_DELIMITER;
				hashInput+=updateDTO.getInstn_id()+Constants.HASH_DELIMITER;
				hashInput+=updateDTO.getUser_id();
				authorizeMessageVO.setHashInput(hashInput);
				log.info("Student data upload : Create Auth Object completed");
				return authorizeMessageVO;

			}

			@Override
			public void validate(Object ioMessage) throws PortalException {
				log.info("Student data upload : start validation");

				UpdateSchoolDataDTO updateDTO= (UpdateSchoolDataDTO)ioMessage;
				log.info("Student data upload : start validation__ " + updateDTO.toString());

				if (updateDTO.getToken() == null){
					updateDTO.setToken("");
				}
				if (updateDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
					throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
				}
				if (updateDTO.getInstn_id() == null || updateDTO.getInstn_id().trim().isEmpty()){
					throw new PortalException(PortalException.INSTN_ID_MANDATORY);
				}
				if (updateDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
				if (updateDTO.getUser_id() == null ){
					updateDTO.setUser_id("");
				}
				if (updateDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
					throw new PortalException(PortalException.USER_ID_INVALID);
				}
				log.info("Student data upload : completed validation");
			}
			@Override
			public Object process(Object ioMessage) throws PortalException {
				UpdateSchoolDataDTO updateDTO= (UpdateSchoolDataDTO)ioMessage;
				updateDTO.setTotal_records(updateDTO.getParam_list().size());
				Iterator<SchoolParamList> itr = updateDTO.getParam_list().iterator();
				try{
					while(itr.hasNext()){
						SchoolParamList param = itr.next();
						Date date= new Date();
						long t = date.getTime();
						java.sql.Date sqlTimestamp = new java.sql.Date(t);
					    Boolean  status;
						Long count=uautDAO.fetchSchoolCustomParamCount(updateDTO.getInstn_id(), param.getKey());
						if(count==0){
							SchoolParamTable spt = new SchoolParamTable();
							spt.setSCHOOL_ID(updateDTO.getInstn_id());
							spt.setCOLUMN_ID(param.getKey());
							JSONObject json = new JSONObject();
							json.put(Constants.SCHOOL_PARAM_VALUE,param.getValues());
							json.put(Constants.SCHOOL_PARAM_DESCRIPTION,"Default "+param.getKey());
							//Clob clob= new javax.sql.rowset.serial.SerialClob(json.toString().toCharArray());
							spt.setCOLUMN_VALUES(json.toString());							
							spt.setCreated_at(sqlTimestamp);
							spt.setCreated_by(updateDTO.getInstn_id()+"__"+updateDTO.getUser_id());
							status= uautDAO.insertOrUpdateRecord(spt,"I");
							updateDTO.setAdded_records(updateDTO.getAdded_records()+1);							
						}else{							
							SchoolParamTableUpdate spt = new SchoolParamTableUpdate();
							spt.setSCHOOL_ID(updateDTO.getInstn_id());
							spt.setCOLUMN_ID(param.getKey());
							JSONObject json = new JSONObject();
							json.put(Constants.SCHOOL_PARAM_VALUE,param.getValues());
							json.put(Constants.SCHOOL_PARAM_DESCRIPTION,"custom "+param.getKey());
							//Clob clob= new javax.sql.rowset.serial.SerialClob(json.toString().toCharArray());
							spt.setCOLUMN_VALUES(json.toString());							
							spt.setLast_edited_at(sqlTimestamp);
							spt.setLast_edited_by(updateDTO.getInstn_id()+"__"+updateDTO.getUser_id());
							status= uautDAO.insertOrUpdateRecord(spt,"U");
						    updateDTO.setUpdated_records(updateDTO.getUpdated_records()+1);
						}
					}
					updateDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
					updateDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
					return updateDTO;
				}catch (JSONException  e1) {
					e1.printStackTrace();
					updateDTO.setRespCode("7999");
					updateDTO.setRespMsg("SYSTEM!!FAILURE");
					return updateDTO;
				}
			}
	}

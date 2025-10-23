package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchBulkCreateUserListDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.BulkAddUser;
import com.fonepaisa.portal.exception.PortalException;
@Service("FetchBulkCreateUserListHandler")
public class FetchBulkCreateUserListHandler implements ServiceRequestHandlerInterface {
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
			    FetchBulkCreateUserListDTO fetchListDTO= (FetchBulkCreateUserListDTO)ioMessage;
				AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
				authorizeMessageVO.setInstnId(fetchListDTO.getInstn_id());
				authorizeMessageVO.setUserId(fetchListDTO.getUser_id());
				authorizeMessageVO.setToken(fetchListDTO.getToken());
				authorizeMessageVO.setDeviceType(fetchListDTO.getDevice_type());
				String hashInput=fetchListDTO.getToken()+Constants.HASH_DELIMITER;
				hashInput+=fetchListDTO.getInstn_id()+Constants.HASH_DELIMITER;
				hashInput+=fetchListDTO.getUser_id();
				authorizeMessageVO.setHashInput(hashInput);
				log.info("Student data upload : Create Auth Object completed");
				return authorizeMessageVO;

			}

			@Override
			public void validate(Object ioMessage) throws PortalException {
				log.info("Student data upload : start validation");

				FetchBulkCreateUserListDTO fetchListDTO= (FetchBulkCreateUserListDTO)ioMessage;
				log.info("Student data upload : start validation__ " + fetchListDTO.toString());

				if (fetchListDTO.getToken() == null){
					fetchListDTO.setToken("");
				}
				if (fetchListDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
					throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
				}
				if (fetchListDTO.getInstn_id() == null || fetchListDTO.getInstn_id().trim().isEmpty()){
					throw new PortalException(PortalException.INSTN_ID_MANDATORY);
				}
				if (fetchListDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
				if (fetchListDTO.getUser_id() == null ){
					fetchListDTO.setUser_id("");
				}
				if (fetchListDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
					throw new PortalException(PortalException.USER_ID_INVALID);
				}
				if (fetchListDTO.getStatus() == null || fetchListDTO.getStatus().isEmpty()){
					throw new PortalException(PortalException.SCHOOL_BULK_REQ_STATUS_MANDATORY);
				}
				if(!fetchListDTO.getStatus().equals("N")){
					if (fetchListDTO.getFrom_date() == null || fetchListDTO.getFrom_date().isEmpty()){
						throw new PortalException(PortalException.FROM_DATE_MANDATORY);
					}
					if (fetchListDTO.getTo_date() == null || fetchListDTO.getTo_date().isEmpty()){
						throw new PortalException(PortalException.FROM_DATE_MANDATORY);
					}
				}
				SimpleDateFormat sdf_fetch = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
				if (fetchListDTO.getFrom_date() != null && !fetchListDTO.getFrom_date().isEmpty()){
					try{
						sdf_fetch.parse(fetchListDTO.getFrom_date()); 
					}catch (java.text.ParseException e1) {
						throw new PortalException(PortalException.FROM_DATE_INVALID);
					}
				}else{
					fetchListDTO.setFrom_date(null);	
				}
				if (fetchListDTO.getTo_date() != null && !fetchListDTO.getTo_date().isEmpty()){
					try{
						 sdf_fetch.parse(fetchListDTO.getTo_date()); 
					}catch (java.text.ParseException e1) {
						throw new PortalException(PortalException.TO_DATE_INVALID);
					}
				}else{
					fetchListDTO.setTo_date(null);
				}
				log.info("Student data upload : completed validation");
			}
			@Override
			public Object process(Object ioMessage) throws PortalException {
				FetchBulkCreateUserListDTO fetchListDTO	  = (FetchBulkCreateUserListDTO)ioMessage;
				List<BulkAddUser> result_list = uautDAO.fetchBulkAddUsers(fetchListDTO);					
				if (result_list == null || result_list.isEmpty()) {
					throw new PortalException(PortalException.NO_SCHOOL_BULK_REQUEST);
				}else{
					fetchListDTO.setUser_list((ArrayList<BulkAddUser>)result_list);
					fetchListDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
					fetchListDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
				}
				return fetchListDTO;
			}
	}

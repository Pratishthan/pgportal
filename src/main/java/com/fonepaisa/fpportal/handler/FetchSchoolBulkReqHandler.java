package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchBulkSchoolReq;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;
@Service("FetchSchoolBulkReqHandler")
public class FetchSchoolBulkReqHandler implements ServiceRequestHandlerInterface {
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
			    FetchBulkSchoolReq sduDTO= (FetchBulkSchoolReq)ioMessage;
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

				FetchBulkSchoolReq sduDTO= (FetchBulkSchoolReq)ioMessage;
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
				if (sduDTO.getStatus() == null || sduDTO.getStatus().isEmpty()){
					throw new PortalException(PortalException.SCHOOL_BULK_REQ_STATUS_MANDATORY);
				}
				if(!sduDTO.getStatus().equals("N")){
					if (sduDTO.getFrom_date() == null || sduDTO.getFrom_date().isEmpty()){
						throw new PortalException(PortalException.FROM_DATE_MANDATORY);
					}
					if (sduDTO.getTo_date() == null || sduDTO.getTo_date().isEmpty()){
						throw new PortalException(PortalException.FROM_DATE_MANDATORY);
					}
				}
				SimpleDateFormat sdf_fetch = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
				if (sduDTO.getFrom_date() != null && !sduDTO.getFrom_date().isEmpty()){
					try{
						sdf_fetch.parse(sduDTO.getFrom_date()); 
					}catch (java.text.ParseException e1) {
						throw new PortalException(PortalException.FROM_DATE_INVALID);
					}
				}else{
					sduDTO.setFrom_date(null);	
				}
				if (sduDTO.getTo_date() != null && !sduDTO.getTo_date().isEmpty()){
					try{
						 sdf_fetch.parse(sduDTO.getTo_date()); 
					}catch (java.text.ParseException e1) {
						throw new PortalException(PortalException.TO_DATE_INVALID);
					}
				}else{
					sduDTO.setTo_date(null);
				}
				log.info("Student data upload : completed validation");
			}
			@Override
			public Object process(Object ioMessage) throws PortalException {
				FetchBulkSchoolReq sduDTO	  = (FetchBulkSchoolReq)ioMessage;
				String whereClause = "";
					if(sduDTO.getStandard() == null || sduDTO.getStandard().trim().isEmpty()){
						log.info("No std");
					}else {
						whereClause += " and standard = '"+sduDTO.getStandard() + "'";
					}
					if(sduDTO.getSection() == null || sduDTO.getSection().trim().isEmpty()){
						log.info("No sect");
					}else{
						whereClause += " and  section = '"+sduDTO.getSection() + "'";
					}
					if(sduDTO.getFrom_date() == null || sduDTO.getFrom_date().trim().isEmpty()){
						log.info("No from Date");
					}else{
						if(sduDTO.getStatus().equals("N")){
							whereClause += " and created_at >= to_date('" + sduDTO.getFrom_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') ";
						}else{
							whereClause += " and Last_edited_at >= to_date('" + sduDTO.getFrom_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') ";
						}
						if(sduDTO.getTo_date() == null || sduDTO.getTo_date().trim().isEmpty()){
							log.info("No to Date");
						}else{
							if(sduDTO.getStatus().equals("N")){ 
								whereClause += " and created_at < to_date('" + sduDTO.getTo_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') ";
							}else{
								whereClause += " and Last_edited_at < to_date('" + sduDTO.getTo_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') ";
							}
						}
					}
					List<FeesComponentTable> result_list = uautDAO.fetchSchoolBR(sduDTO.getInstn_id(),sduDTO.getStatus(),whereClause);					
					if (result_list == null || result_list.isEmpty()) {
						throw new PortalException(PortalException.NO_SCHOOL_BULK_REQUEST);
					}else{
						sduDTO.setPend_list((ArrayList<FeesComponentTable>)result_list);
						sduDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
						sduDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
					}
			    return sduDTO;
			}
	}

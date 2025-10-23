package com.fonepaisa.fpportal.handler;

import java.util.Date;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.EPIFRecordUpdateList;
import com.fonepaisa.fpportal.dto.UpdateEPIFRecordDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("UpdateEPIFReamarks")
public class UpdateEPIFReamarks implements ServiceRequestHandlerInterface {
			@Autowired
			private UautDAO uautDAO;
			@Autowired
			private ServiceRequestHandler serviceRequestHandler;
			@Autowired
			private AATMARequestsUtil aatmaRequestsUtil;

			static Logger log = Logger.getLogger(UpdateEPIFReamarks.class.getName());
			@Override
			public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
				log.info("Update EPIF remarks  : Create Auth Object");
			    UpdateEPIFRecordDTO updateDTO= (UpdateEPIFRecordDTO)ioMessage;
				AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
				authorizeMessageVO.setInstnId(updateDTO.getInstn_id());
				authorizeMessageVO.setUserId(updateDTO.getUser_id());
				authorizeMessageVO.setToken(updateDTO.getToken());
				authorizeMessageVO.setDeviceType(updateDTO.getDevice_type());
				String hashInput=updateDTO.getToken()+Constants.HASH_DELIMITER;
				hashInput+=updateDTO.getInstn_id()+Constants.HASH_DELIMITER;
				hashInput+=updateDTO.getUser_id();
				authorizeMessageVO.setHashInput(hashInput);
				log.info("Update EPIF remarks : Create Auth Object completed");
				return authorizeMessageVO;

			}

			@Override
			public void validate(Object ioMessage) throws PortalException {
				log.info("Update EPIF remarks  : start validation");

				UpdateEPIFRecordDTO updateDTO= (UpdateEPIFRecordDTO)ioMessage;
				log.info("Update EPIF remarks  : start validation__ " + updateDTO.toString());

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
				if(updateDTO.getUpdate_data()==null){
					throw new PortalException(PortalException.NO_RECORDS_TO_BE_UPDATED);
				}
				if(updateDTO.getUpdate_data().size()==0){
					throw new PortalException(PortalException.NO_RECORDS_TO_BE_UPDATED);
				}
				Iterator<EPIFRecordUpdateList> itr = updateDTO.getUpdate_data().iterator();
				while(itr.hasNext()){
					EPIFRecordUpdateList param = itr.next();
					if(param.getRemarks().length()>TypeConstants.NOTE_LENGTH){
						throw new PortalException(PortalException.REMARKS_TOO_LONG);
					}
				}
				log.info("Student data upload : completed validation");
			}
			@Override
			public Object process(Object ioMessage) throws PortalException {
				UpdateEPIFRecordDTO updateDTO= (UpdateEPIFRecordDTO)ioMessage;
				updateDTO.setTotal_records(updateDTO.getUpdate_data().size());
				Iterator<EPIFRecordUpdateList> itr = updateDTO.getUpdate_data().iterator();
					while(itr.hasNext()){
						EPIFRecordUpdateList param = itr.next();
						Date date= new Date();
						long t = date.getTime();
						java.sql.Date sqlTimestamp = new java.sql.Date(t);
						String Upd_id = updateDTO.getInstn_id()+"__"+updateDTO.getUser_id();
						int status=uautDAO.updateEPIFRemarks(param.getRemarks(), param.getMerchant_id(),param.getUrn(), Upd_id, sqlTimestamp);
						if(status>0){
							updateDTO.setUpdated_records(updateDTO.getUpdated_records()+1);
						}
					}
					updateDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
					updateDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
					return updateDTO;
			}
	}

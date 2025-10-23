package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.StudentDataUpdateDTO;
import com.fonepaisa.fpportal.entity.SchoolMasterData;
import com.fonepaisa.fpportal.entity.SchoolMasterDataUpdate;
import com.fonepaisa.fpportal.util.SchoolCommonFunctions;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("StudentDataUpdate")
public class StudentDataUpdate  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;

		static Logger log = Logger.getLogger(StudentDataUpdate.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
			log.info("StudentDataUpdate : Create Auth Object");
			StudentDataUpdateDTO sch_DTO= (StudentDataUpdateDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(sch_DTO.getInstn_id());
			authorizeMessageVO.setUserId(sch_DTO.getUser_id());
			authorizeMessageVO.setToken(sch_DTO.getToken());
			authorizeMessageVO.setDeviceType(sch_DTO.getDevice_type());
			String hashInput=sch_DTO.getToken()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getUser_id();
			authorizeMessageVO.setHashInput(hashInput);
			log.info("StudentDataUpdate : Create Auth Object completed");
			return authorizeMessageVO;

		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("StudentDataUpdate : start validation");

			StudentDataUpdateDTO sch_DTO= (StudentDataUpdateDTO)ioMessage;
			log.info("StudentDataUpdate " + sch_DTO.toString());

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
			if(!(sch_DTO.getStudent_data().size()>0)|| sch_DTO.getStudent_data()==null){
				throw new PortalException(PortalException.NO_STUDENT_DATA_TO_UPDATE);
			}
			
			log.info("school fee generate  : completed validation"+sch_DTO);
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			
			StudentDataUpdateDTO sch_DTO = (StudentDataUpdateDTO)ioMessage;
			List<SchoolMasterData> list = sch_DTO.getStudent_data();
			Iterator<SchoolMasterData> iterator_toBeUpdate=list.iterator();
			while(iterator_toBeUpdate.hasNext()){
				 SchoolMasterData Obje_tobeUpd=iterator_toBeUpdate.next();
				 SimpleDateFormat sdf_dob = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
		    	 try {
		    		 	Date df_dob =	sdf_dob.parse(Obje_tobeUpd.getDate_of_birth());
		    		 	java.sql.Date sql_dob = new java.sql.Date(df_dob.getTime());
		    		 	Obje_tobeUpd.setStudent_Date_of_birth(sql_dob);
		    		 	SchoolCommonFunctions.checkStudentData(Obje_tobeUpd);
					}catch(PortalException e){
						sch_DTO.setRespCode(PortalException.getCode(e.getMessage()));
						sch_DTO.setRespMsg(PortalException.getDescription(e.getMessage())+Obje_tobeUpd.getAdmission_No()+Constants.RENTER_MSG);
			          	return sch_DTO;
					} catch (java.text.ParseException e1) {
						sch_DTO.setRespCode(PortalException.getCode(PortalException.INVALID_DOB_SCHOOL)); 
						sch_DTO.setRespMsg(PortalException.getDescription(PortalException.INVALID_DOB_SCHOOL)+" "+Obje_tobeUpd.getAdmission_No()+Constants.RENTER_MSG);
						return sch_DTO;
					}
			}
			Iterator<SchoolMasterData> iterator_resultList=list.iterator();
			List<SchoolMasterData> return_data  =new ArrayList<SchoolMasterData>();
		    Boolean  status;
		    Date date= new Date();
			long t = date.getTime();
			java.sql.Date sqlTimestamp = new java.sql.Date(t);
			    while(iterator_resultList.hasNext()){
			    	SchoolMasterData Obje=iterator_resultList.next();
			    	sch_DTO.setTotal_records(sch_DTO.getTotal_records()+1);
			    	 Obje.setSchool_id(sch_DTO.getInstn_id());
			    	 Obje.setPrimary_Contact(Constants.SCHOOL_PRIMARY_CONTANCT);
			    	 Obje.setSection(Obje.getSection().toUpperCase());
			    	 if(sch_DTO.getNew_flag().equals("Y")){
			    		  Obje.setCreated_at(sqlTimestamp);
						  Obje.setCreated_by(sch_DTO.getInstn_id()+"__"+sch_DTO.getUser_id());
						  status= uautDAO.insertOrUpdateRecord(Obje,"I");
						  sch_DTO.setAdded_records(sch_DTO.getAdded_records()+1);
						  Obje.setStatus(Constants.SUCCESSFULLY_ADDED);
			    	 }else{
			    		 	 SchoolMasterDataUpdate obje_upd = SchoolCommonFunctions.convertToUpdateObject(Obje);
			    		 	 obje_upd.setLast_edited_at(sqlTimestamp);
			    		 	 obje_upd.setLast_edited_by(sch_DTO.getInstn_id()+"__"+sch_DTO.getUser_id());
							 status= uautDAO.insertOrUpdateRecord(obje_upd,"U");
							 sch_DTO.setUpdated_records(sch_DTO.getUpdated_records()+1);
							 Obje.setStatus(Constants.SUCCESSFULLY_UPDATED);
					 }
					 if(!status){
						 Obje.setStatus(Constants.FAILED_TO_UPDATE);
						 return_data.add(Obje);
						 sch_DTO.setFailedAdmNo(Obje.getAdmission_No());
						 sch_DTO.setStudent_data((ArrayList<SchoolMasterData>) return_data);
						 sch_DTO.setRespCode(PortalException.getCode(PortalException.DB_INSERTIION_ERROR));
						 sch_DTO.setRespMsg(PortalException.getDescription(PortalException.DB_INSERTIION_ERROR));
						return sch_DTO;
					 }
				     return_data.add(Obje);
			     }
			    sch_DTO.setStudent_data((ArrayList<SchoolMasterData>) return_data);
			    sch_DTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
			    sch_DTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
				return sch_DTO;
			}			
}


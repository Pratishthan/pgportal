package com.fonepaisa.fpportal.handler;

import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FeeTypesList;
import com.fonepaisa.fpportal.dto.SchoolBulkRaiseDTO;
import com.fonepaisa.fpportal.entity.SchoolMasterData;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("SchoolBulkFeeReq")
public class SchoolBulkFeeReq  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;

		static Logger log = Logger.getLogger(SchoolBulkFeeReq.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
			log.info("school fee generate : Create Auth Object");
			SchoolBulkRaiseDTO sch_DTO= (SchoolBulkRaiseDTO)ioMessage;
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

			SchoolBulkRaiseDTO sch_DTO= (SchoolBulkRaiseDTO)ioMessage;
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
			/*if (sch_DTO.getSchool_Section() == null || sch_DTO.getSchool_Section().trim().isEmpty()){
				throw new PortalException(PortalException.SECTION_MANDATORY);
			}*/
			if (sch_DTO.getSchool_Standard() == null || sch_DTO.getSchool_Standard().trim().isEmpty()){
				throw new PortalException(PortalException.STANDARD_MANDATORY);
			}
			if (sch_DTO.getDue_date() == null || sch_DTO.getDue_date().trim().isEmpty()){
					throw new PortalException(PortalException.DUE_DATE_MANDATORY);
			}
			try{
				DateFormat df = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
		    	new java.sql.Date(df.parse(sch_DTO.getDue_date()).getTime());
			}catch(ParseException e){
				throw new PortalException(PortalException.INVALID_DATE_FORMAT);
			}
			log.info("school fee generate  : completed validation"+sch_DTO);
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			SchoolBulkRaiseDTO sch_DTO= (SchoolBulkRaiseDTO)ioMessage;
			try{
				List<SchoolMasterData> result_list = uautDAO.getschool_bulkDW(sch_DTO.getSchool_Standard(),sch_DTO.getSchool_Section(),sch_DTO.getInstn_id());
				if (result_list == null || result_list.isEmpty()) {
					sch_DTO.setRespCode(PortalException.getCode(PortalException.NO_RECORDS));
					sch_DTO.setRespMsg(PortalException.getDescription(PortalException.NO_RECORDS));
					return sch_DTO;	
				}
				log.info("got list "+ result_list.get(0));
				List<FeesComponentTable> output_list = new ArrayList<FeesComponentTable>(); 
		        Iterator<SchoolMasterData> schoolDataList = result_list.iterator();
		        
		        DateFormat df 				= new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
		        java.util.Date expDateJava  = new java.util.Date(df.parse(sch_DTO.getDue_date()).getTime());
		        Calendar cal 				=  Calendar.getInstance();
		        cal.setTime(expDateJava);
		        cal.set(Calendar.HOUR_OF_DAY, 23);  
		        cal.set(Calendar.MINUTE, 59);  
		        cal.set(Calendar.SECOND, 59); 
		        expDateJava = cal.getTime();
		    	Date exp_date 			 	= new Date(expDateJava.getTime());
				String created_by 			= sch_DTO.getInstn_id()+"__"+sch_DTO.getUser_id();
				java.util.Date java_date	= new java.util.Date();
				Date created_at				= new Date(java_date.getTime());
				Date over_due_date 			= null; 
				if(sch_DTO.getLate_Fee_Appl().equals(Constants.LATE_FEE_APPLICABLE)){
					java.util.Date oveDueDateJava  = new java.util.Date(df.parse(sch_DTO.getOver_due_date()).getTime());
					cal.setTime(oveDueDateJava);
			        cal.set(Calendar.HOUR_OF_DAY, 23);  
			        cal.set(Calendar.MINUTE, 59);  
			        cal.set(Calendar.SECOND, 59); 
			        oveDueDateJava 				   = cal.getTime();
					over_due_date 				   = new java.sql.Date(oveDueDateJava.getTime());	
				}
				while(schoolDataList.hasNext()){
		        	SchoolMasterData fetched_row 			= schoolDataList.next();
		        	log.info("std data"+fetched_row.toString());
		        	ArrayList<FeeTypesList> feeList 		= sch_DTO.getFee_list();
			    	Iterator<FeeTypesList> feeListIterator  = feeList.iterator();
		        	while(feeListIterator.hasNext()){
		        		FeeTypesList feeTypes 				= feeListIterator.next();
		        		FeesComponentTable insertion_row 	= new FeesComponentTable();
			        	insertion_row.setAdmission_no(fetched_row.getAdmission_No());
			        	insertion_row.setName(fetched_row.getName());
			        	insertion_row.setExp_date(exp_date);
			        	insertion_row.setExpiry_date(sch_DTO.getDue_date());
			        	insertion_row.setOver_due_date(over_due_date);
			        	insertion_row.setLate_fee_appl_flag(sch_DTO.getLate_Fee_Appl());
			        	insertion_row.setYear_of_admission(fetched_row.getYear_of_admission());
			        	insertion_row.setCreated_at(created_at);
			        	insertion_row.setCreated_by(created_by);
			        	insertion_row.setStatus(Constants.NOT_RAISED_FEE);
			        	insertion_row.setSchool_id(sch_DTO.getInstn_id());
			        	insertion_row.setSection(fetched_row.getSection());
			        	insertion_row.setStandard(fetched_row.getStandard());
		        		insertion_row.setFee_type(feeTypes.getFee());
		        		insertion_row.setFees(feeTypes.getFee_amt());
		        		insertion_row.setSer_no(uautDAO.getSequenceNum2(Constants.FCT_SEQ));
		        		uautDAO.insertOrUpdateRecordS2(insertion_row, "I");
		        		insertion_row.setFee_type(feeTypes.getFee_desc());
		        		output_list.add(insertion_row);
		        	}	
		        }
		    	sch_DTO.setOutput_list((ArrayList<FeesComponentTable>) output_list);
		    	sch_DTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
			    sch_DTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
		    	return sch_DTO;
			}catch(ParseException e){
				e.printStackTrace();
				sch_DTO.setRespCode("7999");
				sch_DTO.setRespMsg("Incorrect Date format");
				return sch_DTO;
			}
		}
	}


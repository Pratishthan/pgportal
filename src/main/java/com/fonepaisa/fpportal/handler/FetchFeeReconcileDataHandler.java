package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FeeReqsReconcileDTO;
import com.fonepaisa.fpportal.dto.FetchFeeReconcileDataDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FMTJoinFCT;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchFeeReconcileDataHandler")
public class FetchFeeReconcileDataHandler implements ServiceRequestHandlerInterface {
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
				FetchFeeReconcileDataDTO sduDTO= (FetchFeeReconcileDataDTO)ioMessage;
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

				FetchFeeReconcileDataDTO sduDTO= (FetchFeeReconcileDataDTO)ioMessage;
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
				if (sduDTO.getFrom_date() == null || sduDTO.getFrom_date().isEmpty()){
					throw new PortalException(PortalException.FROM_DATE_MANDATORY);
				}
				if (sduDTO.getTo_date() == null || sduDTO.getTo_date().isEmpty()){
					throw new PortalException(PortalException.FROM_DATE_MANDATORY);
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
				FetchFeeReconcileDataDTO sduDTO	  				   = (FetchFeeReconcileDataDTO)ioMessage;
				try{
					SimpleDateFormat sdf_dob   = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
					Date fromDate  			   = sdf_dob.parse(sduDTO.getFrom_date());
					Calendar cal 			   = Calendar.getInstance();
					cal.setTime(fromDate);
					cal.set(Calendar.HOUR_OF_DAY, 00);  
				    cal.set(Calendar.MINUTE, 00);  
				    cal.set(Calendar.SECOND, 00);
				    fromDate 				   = cal.getTime(); 
	    		 	java.sql.Date fromDateSQL  = new java.sql.Date(fromDate.getTime());
	    		 	Date toDate  			   = sdf_dob.parse(sduDTO.getTo_date());
	    		 	cal.setTime(toDate);
					cal.set(Calendar.HOUR_OF_DAY, 23);  
				    cal.set(Calendar.MINUTE, 59);  
				    cal.set(Calendar.SECOND, 59);
				    toDate	 				   = cal.getTime();
				    java.sql.Date toDateSQL    = new java.sql.Date(toDate.getTime());
				    String 	statusList		   = Constants.FEE_COMPLETED_OR_PAID +","+Constants.FEE_CAPTURED;
					ArrayList<FMTJoinFCT> resultList 				   = (ArrayList<FMTJoinFCT>)uautDAO.fetchAllCompletedFees(fromDateSQL,toDateSQL,sduDTO.getInstn_id(),statusList);
					if(resultList ==  null || resultList.isEmpty()){
						throw new PortalException(PortalException.NO_ENTRIES_FOR_DATE_RANGE);
					}else{
						Iterator<FMTJoinFCT> itrJoinedItr 			   = resultList.iterator();
						ArrayList<FeeReqsReconcileDTO> responseList    = new ArrayList<FeeReqsReconcileDTO>();
						while(itrJoinedItr.hasNext()){
							FMTJoinFCT joinedObj 					   = itrJoinedItr.next();
							SimpleDateFormat sdf 					   = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
							Iterator<FeesComponentTable> itr		   = joinedObj.getFeeTypesList().iterator();
							while(itr.hasNext()){
								FeesComponentTable  fetchedfeeDtlObj   = itr.next();
								FeeReqsReconcileDTO responseObj 	   = new  FeeReqsReconcileDTO();
								if(fetchedfeeDtlObj.getFees() != 0 ){
										responseObj.setAdmission_no(joinedObj.getAdmission_no());
										responseObj.setFee_type(fetchedfeeDtlObj.getFee_type());
										responseObj.setFees(fetchedfeeDtlObj.getFees());
										responseObj.setGuardian_email(joinedObj.getGuardian_email());
										responseObj.setGuardian_phone_no(joinedObj.getGuardian_phone_no());
										responseObj.setGuardian_name(joinedObj.getGuardian_name());
										responseObj.setInvoice_id(joinedObj.getInvoice_id());
										responseObj.setPayment_reference(joinedObj.getPayment_reference());
										responseObj.setName(joinedObj.getName());
										responseObj.setPayment_date(sdf.format(joinedObj.getPayment_date()));
										responseObj.setPayment_mode(CommonUtil.fetchPaymentMode(joinedObj.getPay_mode()));
										responseObj.setSection(joinedObj.getSection());
										responseObj.setStandard(joinedObj.getStandard());
										responseObj.setYear_of_admission(joinedObj.getYear_of_admission());
										responseList.add(responseObj);
								}else{
									log.info("fee type "+fetchedfeeDtlObj.getFee_type()+"has 0 fee amount");
								}
							}
						}
						sduDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
						sduDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
						sduDTO.setSuccList(responseList);
						return sduDTO;
					}
				}catch(Exception e){
					e.printStackTrace();
					sduDTO.setRespCode("7999");
					sduDTO.setRespMsg("SYSTEM ERROR!!!");
					return sduDTO;
				}
			}
	}

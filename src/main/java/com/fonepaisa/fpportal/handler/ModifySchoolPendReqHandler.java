package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ModifyPendFeeReqDTO;
import com.fonepaisa.fpportal.dto.ModifyPendFeeSubList;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("ModifySchoolPendReqHandler")
public class ModifySchoolPendReqHandler implements ServiceRequestHandlerInterface {
			@Autowired
			private UautDAO uautDAO;
			@Autowired
			private ServiceRequestHandler serviceRequestHandler;
			@Autowired
			private AATMARequestsUtil aatmaRequestsUtil;
			@Autowired
			AsyncCallerService asyncCallerService;

			static Logger log = Logger.getLogger(ModifySchoolPendReqHandler.class.getName());
			@Override
			public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
				log.info("ModifySchoolPendReqHandler handler : Create Auth Object");
			    ModifyPendFeeReqDTO sduDTO= (ModifyPendFeeReqDTO)ioMessage;
				AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
				authorizeMessageVO.setInstnId(sduDTO.getInstn_id());
				authorizeMessageVO.setUserId(sduDTO.getUser_id());
				authorizeMessageVO.setToken(sduDTO.getToken());
				authorizeMessageVO.setDeviceType(sduDTO.getDevice_type());
				String hashInput=sduDTO.getToken()+Constants.HASH_DELIMITER;
				hashInput+=sduDTO.getInstn_id()+Constants.HASH_DELIMITER;
				hashInput+=sduDTO.getUser_id();
				authorizeMessageVO.setHashInput(hashInput);
				log.info("ModifySchoolPendReqHandler upload : Create Auth Object completed");
				return authorizeMessageVO;

			}

			@Override
			public void validate(Object ioMessage) throws PortalException {
				log.info("ModifySchoolPendReqHandler upload : start validation");

				ModifyPendFeeReqDTO sduDTO= (ModifyPendFeeReqDTO)ioMessage;
				log.info("ModifySchoolPendReqHandler upload : start validation__ " + sduDTO.toString());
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
				if(sduDTO.getSatisfyPayment()==null || sduDTO.getSatisfyPayment().trim().isEmpty()){
					sduDTO.setSatisfyPayment("N");
				}
				log.info("ModifySchoolPendReqHandler upload : completed validation");
			}
			@SuppressWarnings("unchecked")
			@Override
			public Object process(Object ioMessage) throws PortalException {
				ModifyPendFeeReqDTO sduDTO	  = (ModifyPendFeeReqDTO)ioMessage;
	    	    Date date 					  = new Date();
	    	    long t 						  = date.getTime();
	    		java.sql.Date sqldate 		  = new java.sql.Date(t);
				String update_id			  = sduDTO.getInstn_id()+"__"+sduDTO.getUser_id();
				SimpleDateFormat sdf_dob = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
				try {
					Date exp_date  			   = sdf_dob.parse(sduDTO.getExp_date());
					Calendar cal 			   = Calendar.getInstance();
					cal.setTime(exp_date);
					cal.set(Calendar.HOUR_OF_DAY, 23);  
				    cal.set(Calendar.MINUTE, 59);  
				    cal.set(Calendar.SECOND, 59);
				    exp_date 				   = cal.getTime(); 
	    		 	java.sql.Date sql_exp 	   = new java.sql.Date(exp_date.getTime());
	    		 	java.sql.Date sql_over_due = null;
	    		 	if(sduDTO.getLate_Fee_Appl().equals("Y")){
		    		 	Date over_due_date  	   = sdf_dob.parse(sduDTO.getOver_due_date());
		    		 	cal.setTime(over_due_date);
						cal.set(Calendar.HOUR_OF_DAY, 23);  
					    cal.set(Calendar.MINUTE, 59);  
					    cal.set(Calendar.SECOND, 59);
					    over_due_date			   = cal.getTime();
					    sql_over_due = new java.sql.Date(over_due_date.getTime());
	    		 	}
	    		 	
	    		 	org.json.simple.JSONObject addnlInfo	  = new org.json.simple.JSONObject();
					addnlInfo.put("name",sduDTO.getName());
					addnlInfo.put("Adm_no",sduDTO.getAdmNo());
					addnlInfo.put("std",sduDTO.getStd());
					addnlInfo.put("sect",sduDTO.getSect());
					addnlInfo.put("G_name",sduDTO.getG_name());
					addnlInfo.put("search",sduDTO.getAdmNo()+"-"+sduDTO.getStd()+"-"+sduDTO.getSect()+"-"+sduDTO.getFeeTypesList());
	    		 	
	    		 	ProcessPaymentVO payVO =new ProcessPaymentVO();
					org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
					String dateStr = (String) DateTime.get((String) Constants.DATE);
					String time = (String) DateTime.get((String) Constants.TIME);
					payVO.setDate(dateStr);
					payVO.setTime(time);
					payVO.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
					payVO.setRRN(CommonUtil.getRRN(payVO.getDate(), payVO.getTime(), payVO.getStan()));
					payVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
					payVO.setOrigDeviceId(AATMAConstants.PORTAL_DEVICE_TYPE);
					payVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
					payVO.setNote(sduDTO.getFeeTypesList());
					payVO.setInstnId(sduDTO.getInstn_id());
					payVO.setTotal(sduDTO.getFees());
					payVO.setInvoiceAmt(sduDTO.getFees());
					
					payVO.setInvoiceUptoDate(new SimpleDateFormat(Constants.DB_DATE_FORMAT).format(sql_exp));
					payVO.setAddnlInfo(addnlInfo.toJSONString());
					log.info("updating fee req"+payVO);
					if(sduDTO.getSatisfyPayment().equals("Y")){
						payVO.setPaymentReference(sduDTO.getNewPayRef());
						payVO.setReference(sduDTO.getOldInvoiceId());
						payVO.setUserId(sduDTO.getUser_id());
						//payVO.setToken(sduDTO.getToken());
						payVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
						payVO.setTxnType(AATMAConstants.CLAIM_PAYMENT);
						aatmaRequestsUtil.processPayment(payVO, uautDAO);
					}else{
						payVO.setPaymentReference(sduDTO.getPayRef());
						payVO.setMsgType(AATMAConstants.REPEAT_MESSAGE);
						payVO.setTxnType(AATMAConstants.RENEW_REQUEST);
						aatmaRequestsUtil.processPayment(payVO, uautDAO);
						log.info("updated fee req"+payVO);
					}
					if(payVO.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
						if(sduDTO.getSatisfyPayment().equals("Y")){
							uautDAO.modifyFeesData(Constants.FEE_COMPLETED_OR_PAID, sduDTO.getFees(), sduDTO.getFeeTypesList(),sql_exp , sql_over_due, sduDTO.getPayRef(), sqldate , update_id, sduDTO.getInstn_id(), sduDTO.getSerNo());
						}else{
							uautDAO.modifyFeesData(Constants.RAISED_FEE, sduDTO.getFees(), sduDTO.getFeeTypesList(),sql_exp , sql_over_due, sduDTO.getPayRef(), sqldate , update_id, sduDTO.getInstn_id(), sduDTO.getSerNo());
						}
						Iterator<ModifyPendFeeSubList> itr  = sduDTO.getFeeList().iterator();
						while (itr.hasNext()){
							ModifyPendFeeSubList subFee     = itr.next();
							if(subFee.getNewFlag().equals("N")){
								if(sduDTO.getSatisfyPayment().equals("Y")){
									uautDAO.modifyFeeData(Constants.FEE_COMPLETED_OR_PAID, subFee.getFees(), sql_exp, sql_over_due, sqldate, update_id, sduDTO.getInstn_id(), subFee.getSerNo());
								}else{
									uautDAO.modifyFeeData(Constants.RAISED_FEE, subFee.getFees(), sql_exp, sql_over_due, sqldate, update_id, sduDTO.getInstn_id(), subFee.getSerNo());
								}
								
							}else{
								FeesComponentTable subFeeData 				= new FeesComponentTable();
								subFeeData.setAdmission_no(sduDTO.getAdmNo());
								subFeeData.setName(sduDTO.getName());
								subFeeData.setExp_date(sql_exp);
								subFeeData.setOver_due_date(sql_over_due);
								subFeeData.setYear_of_admission(sduDTO.getYoa());
								subFeeData.setCreated_at(sqldate);
								subFeeData.setCreated_by(update_id);
								if(sduDTO.getSatisfyPayment().equals("Y")){
									subFeeData.setStatus(Constants.FEE_COMPLETED_OR_PAID);									
								}else{
									subFeeData.setStatus(Constants.RAISED_FEE);
								}
								subFeeData.setSchool_id(sduDTO.getInstn_id());
								subFeeData.setMser_no(sduDTO.getSerNo());
				        		subFeeData.setFee_type(subFee.getFeeType());
				        		subFeeData.setFees(subFee.getFees());
				        		subFeeData.setLate_fee_appl_flag(sduDTO.getLate_Fee_Appl().charAt(0));
				        		subFeeData.setSer_no(uautDAO.getSequenceNum2(Constants.FCT_SEQ));
				        		log.info("creating new FCT"+subFeeData);
				        		uautDAO.insertOrUpdateRecordS2(subFeeData, "I");
							}
						}
						if(sduDTO.getSatisfyPayment().equals("Y")){
							log.info("payment satisfied "+sduDTO.getNewPayRef());
						}else{
							asyncCallerService.fetchFeeReqAndSendNotif(sduDTO.getPayRef(), sduDTO.getInstn_id(), Constants.FEE_REQ_NOTIF_ID);
						}
						
						sduDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
						sduDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
					}else{
						throw new PortalException(PortalException.FAILED_TO_UPDATE_FEE_DATA);	
					}
	    		}catch (java.text.ParseException e1) {
					throw new PortalException(PortalException.INVALID_DOB_SCHOOL); 
				}
				
				return sduDTO;
			}
	}

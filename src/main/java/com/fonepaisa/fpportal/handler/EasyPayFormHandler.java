package com.fonepaisa.fpportal.handler;


import java.io.UnsupportedEncodingException;
import java.sql.Blob;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.EasyPayAddDTO;
import com.fonepaisa.fpportal.dto.EasyPayFormListData;
import com.fonepaisa.fpportal.entity1.Portal_MQP;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.fpportal.util.Luhn;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("EasyPayFormHandler")
public class EasyPayFormHandler implements ServiceRequestHandlerInterface {
			@Autowired
			private UautDAO uautDAO;
			@Autowired
			private ServiceRequestHandler serviceRequestHandler;
			@Autowired
			private AATMARequestsUtil aatmaRequestsUtil;

			static Logger log = Logger.getLogger(EasyPayFormHandler.class.getName());
			@Override
			public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
				log.info("EasyPayAddFormHandler : Create Auth Object");
				EasyPayAddDTO easyPayObj= (EasyPayAddDTO)ioMessage;
				AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
				authorizeMessageVO.setInstnId(easyPayObj.getInstn_id());
				authorizeMessageVO.setUserId(easyPayObj.getUser_id());
				authorizeMessageVO.setToken(easyPayObj.getToken());
				authorizeMessageVO.setDeviceType(easyPayObj.getDevice_type());
				if(authorizeMessageVO.getToken() == null || authorizeMessageVO.getToken().trim().isEmpty()){
					String hashInput=easyPayObj.getId()+Constants.HASH_DELIMITER;
					hashInput+=easyPayObj.getInstn_id()+Constants.HASH_DELIMITER;
					hashInput+=easyPayObj.getForm_id()+Constants.HASH_DELIMITER;
					authorizeMessageVO.setHashInput(hashInput);
					authorizeMessageVO.setMsgHash(easyPayObj.getSign_msg());
				}
				log.info("EasyPayAddFormHandler : Create Auth Object completed");
				return authorizeMessageVO;
			}

			@Override
			public void validate(Object ioMessage) throws PortalException {
				log.info("school fee generate : start validation");

				EasyPayAddDTO easyPayObj= (EasyPayAddDTO)ioMessage;
				log.info("EasyPayAddFormHandler: start validation__ " + easyPayObj.toString());

				if (easyPayObj.getToken()== null || easyPayObj.getToken().trim().isEmpty()){
					if (easyPayObj.getSign_msg()== null || easyPayObj.getSign_msg().trim().isEmpty()){
						throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
					}
					if (easyPayObj.getSign_msg().length()>TypeConstants.MESSAGE_HASH_LENGTH){
						throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
					}
					if (easyPayObj.getId() == null || easyPayObj.getId().trim().isEmpty()){
						throw new PortalException(PortalException.INSTN_ID_MANDATORY);
					}
					if (easyPayObj.getId().length()>TypeConstants.INSTITUTION_LENGTH ||CommonUtil.regexValidation(easyPayObj.getId(),Constants.INVALID_ALPHA_NUMERIC)){
						throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
					}
				}else if (easyPayObj.getToken().length() > TypeConstants.TOKEN_LENGTH){
					throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
				}
				if (easyPayObj.getInstn_id() == null || easyPayObj.getInstn_id().trim().isEmpty()){
					throw new PortalException(PortalException.INSTN_ID_MANDATORY);
				}
				if (easyPayObj.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
				if (easyPayObj.getUser_id() == null||easyPayObj.getUser_id().trim().isEmpty() ){
					easyPayObj.setUser_id("");
				}
				if (easyPayObj.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
					throw new PortalException(PortalException.USER_ID_INVALID);
				}
				if(easyPayObj.getType()==Constants.CREATE||easyPayObj.getType()==Constants.UPDATE){
					if (easyPayObj.getCallback_failure_url()==null|| easyPayObj.getCallback_failure_url().trim().isEmpty()){
						throw new PortalException(PortalException.CALLBACK_FAILURE_MANDATORY);
					}
					if (easyPayObj.getCallback_success_url()==null|| easyPayObj.getCallback_success_url().trim().isEmpty()){
						throw new PortalException(PortalException.CALLBACK_SUCCESS_MANDATORY);
					}
					if (easyPayObj.getForm_elements()==null|| easyPayObj.getForm_elements().trim().isEmpty()){
						throw new PortalException(PortalException.FORM_ELEMENTS_MANDATORY);
					}
					if (easyPayObj.getDescription()==null|| easyPayObj.getDescription().trim().isEmpty()){
						throw new PortalException(PortalException.DESCRIPTION_MANDATORY);
					}
					if (easyPayObj.getMerch_disp_name()==null|| easyPayObj.getMerch_disp_name().trim().isEmpty()){
						throw new PortalException(PortalException.DISPLAY_NAME_MANDATORY);
					}
				}
				if(easyPayObj.getType()==Constants.UPDATE||easyPayObj.getType()==Constants.VIEW){
					if (easyPayObj.getForm_id()==null|| easyPayObj.getForm_id().trim().isEmpty()){
						throw new PortalException(PortalException.LUHN_NUMBER_MANDATORY);
					}
				}
				log.info("EasyPayAddFormHandler  : completed validation"+easyPayObj);
			}
			@Override
			public Object process(Object ioMessage) throws PortalException {
				EasyPayAddDTO easyPayObj = (EasyPayAddDTO)ioMessage;
				try{
					if(easyPayObj.getType()==Constants.LIST){
						List<Portal_MQP>result_list = uautDAO.fetchMQPFormsOnID(easyPayObj.getInstn_id());
						if (result_list == null || result_list.isEmpty()) {
							easyPayObj.setRespCode(PortalException.getCode(PortalException.NO_ENTRIES_IN_DB_FOR_ID));
							easyPayObj.setRespMsg(PortalException.getDescription(PortalException.NO_ENTRIES_IN_DB_FOR_ID));
							return easyPayObj;
						} else {
							 Iterator<Portal_MQP> iterator_resultList=result_list.iterator();
							 ArrayList<EasyPayFormListData> resultSet= new ArrayList<EasyPayFormListData>();
							  while(iterator_resultList.hasNext()){
								  Portal_MQP portal_MQP_row=iterator_resultList.next();
								  EasyPayFormListData EasyPayFormListData_row= new EasyPayFormListData();
								  if(portal_MQP_row.getDescription()!=null){
									  EasyPayFormListData_row.setDescription(portal_MQP_row.getDescription());	
								  }
								  if(portal_MQP_row.getMerch_form_id()!=null){
									  EasyPayFormListData_row.setForm_id(portal_MQP_row.getMerch_form_id());	
								  }
								  resultSet.add(EasyPayFormListData_row);
							  }
							  easyPayObj.setForm_list(resultSet);
							  easyPayObj.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
							  easyPayObj.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
						}
						return easyPayObj;
					}
					Boolean status=false;
					if(easyPayObj.getType()== Constants.VIEW){
						List<Portal_MQP>result_list = uautDAO.fetchMQPDetailsOnID(easyPayObj.getForm_id(),easyPayObj.getInstn_id());
						if (result_list == null || result_list.isEmpty()) {
							easyPayObj.setRespCode(PortalException.getCode(PortalException.NO_ENTRIES_IN_DB_FOR_ID));
							easyPayObj.setRespMsg(PortalException.getDescription(PortalException.NO_ENTRIES_IN_DB_FOR_ID));
							return easyPayObj;
						} else {
							if(result_list.size()>1){
								easyPayObj.setRespCode(PortalException.getCode(PortalException.MORE_ENTRIES_FOR_ID));
								easyPayObj.setRespMsg(PortalException.getDescription(PortalException.MORE_ENTRIES_FOR_ID));
								return easyPayObj;
							}else{
								Portal_MQP portal_MQP_row = result_list.get(0);
									  if(portal_MQP_row.getDescription()!=null){
										  easyPayObj.setDescription(portal_MQP_row.getDescription());	
									  }
									  if(portal_MQP_row.getCallback_success()!=null){
										  easyPayObj.setCallback_success_url(portal_MQP_row.getCallback_success());	
									  }
									  if(portal_MQP_row.getCallback_failure()!=null){
										  easyPayObj.setCallback_failure_url(portal_MQP_row.getCallback_failure());	
									  }
									  if(portal_MQP_row.getDisplay_name()!=null){
										  easyPayObj.setMerch_disp_name(portal_MQP_row.getDisplay_name());	
									  }
									  if(portal_MQP_row.getReferer()!=null){
										  easyPayObj.setReferringDomain(portal_MQP_row.getReferer());	
									  }
									  if(portal_MQP_row.getForm_elements()!=null){
										  byte[] bdata;
										  bdata = portal_MQP_row.getForm_elements().getBytes(1, (int) portal_MQP_row.getForm_elements().length());
										  easyPayObj.setForm_elements(new String(bdata));
									  }
									  status=true;
								  }
							}
					}else{
						Portal_MQP merch_easy_pay= new Portal_MQP();
						merch_easy_pay.setMerchId(easyPayObj.getInstn_id());
						merch_easy_pay.setOrig_entity(Constants.FONEPAISA);
						merch_easy_pay.setDescription(easyPayObj.getDescription());
						merch_easy_pay.setCallback_success(easyPayObj.getCallback_success_url());
						merch_easy_pay.setCallback_failure(easyPayObj.getCallback_failure_url());
						merch_easy_pay.setReferer(easyPayObj.getReferringDomain());
						merch_easy_pay.setDisplay_name(easyPayObj.getMerch_disp_name());
						byte[] byteData = easyPayObj.getForm_elements().getBytes("UTF-8");
						Blob blobData;
						blobData = new javax.sql.rowset.serial.SerialBlob(byteData);
						merch_easy_pay.setForm_elements(blobData);
						Date date=new Date();
						long t = date.getTime();
						java.sql.Date sqlTimestamp = new java.sql.Date(t);
						if(easyPayObj.getType()==Constants.CREATE){
							int seq_no=uautDAO.getSequenceNum2(Constants.PORTAL_MQP);
							merch_easy_pay.setMerch_form_id(Luhn.generateLuhnValue(seq_no));
							merch_easy_pay.setCreated_at(sqlTimestamp);
							merch_easy_pay.setCreated_by(easyPayObj.getInstn_id()+"__"+easyPayObj.getUser_id());
							log.info(merch_easy_pay.toString());
							Object merch_easy_pay_obj=merch_easy_pay;
							status = uautDAO.insertOrUpdateRecordS2(merch_easy_pay_obj,"I");
							easyPayObj.setForm_id(merch_easy_pay.getMerch_form_id());
						}else if(easyPayObj.getType()==Constants.UPDATE){
							merch_easy_pay.setMerch_form_id(easyPayObj.getForm_id());
							merch_easy_pay.setLast_edited_at(sqlTimestamp);
					    	merch_easy_pay.setCreated_by(easyPayObj.getInstn_id()+"__"+easyPayObj.getUser_id());
					    	log.info(merch_easy_pay.toString());
					    	Object merch_easy_pay_obj=merch_easy_pay;
					    	status = uautDAO.insertOrUpdateRecordS2(merch_easy_pay_obj,"U");
						}else{
							return easyPayObj;
						}
						if(!status){
					  		easyPayObj.setRespCode(PortalException.getCode(PortalException.DB_INSERTIION_ERROR));
							easyPayObj.setRespMsg(PortalException.getDescription(PortalException.DB_INSERTIION_ERROR));
							return easyPayObj;
					  	}
					}
					if(status){
						easyPayObj.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
				  		easyPayObj.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
				  		PropertyUtil propertyUtil = new PropertyUtil();
			    		String portal_url = propertyUtil.getPortalProperty(Constants.PORTAL_URL);
			    		easyPayObj.setFinal_url(portal_url+"fpsecure/"+easyPayObj.getForm_id());
					  	}
					return easyPayObj;
			} catch (UnsupportedEncodingException|SQLException e) {
				e.printStackTrace();
				easyPayObj.setRespCode("7999");
				easyPayObj.setRespMsg("SYSTEM!!FAILURE");
				return easyPayObj;
			}
		}
}

package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ProcessOtpDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.exception.PortalException;

@Service("ProcessOTPHandler")
public class ProcessOTPHandler  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;
		
		static Logger log = Logger.getLogger(WalletTranInquiry.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
				throws PortalException {
			log.info("add wallet : Create Auth Object");
			ProcessOtpDTO procOTPObj= (ProcessOtpDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(procOTPObj.getInstn_id());
			authorizeMessageVO.setUserId(procOTPObj.getUser_id());
			authorizeMessageVO.setToken(procOTPObj.getToken());
			authorizeMessageVO.setMsgHash(procOTPObj.getMsg_hash());
			String hashInput=procOTPObj.getId()+Constants.HASH_DELIMITER;
			hashInput+=procOTPObj.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=procOTPObj.getEntity_type()+Constants.HASH_DELIMITER;
			hashInput+=procOTPObj.getTxn_type()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			log.info("Consumer Registatrion : Create Auth Object completed");
			return authorizeMessageVO;
		}

		@SuppressWarnings("unchecked")
		@Override
		public void validate(Object ioMessage) throws PortalException {
			
			ProcessOtpDTO procOTPObj= (ProcessOtpDTO)ioMessage;
			
			if (procOTPObj.getToken() == null || procOTPObj.getToken().trim().isEmpty()){
				if (procOTPObj.getMsg_hash() == null || procOTPObj.getMsg_hash().trim().isEmpty()){
					throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
				}
				if (procOTPObj.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
					throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
				}
				if (procOTPObj.getId() == null || procOTPObj.getId().trim().isEmpty()){
					throw new PortalException(PortalException.INSTN_ID_MANDATORY);
				}
				if (procOTPObj.getId().length()>TypeConstants.INSTITUTION_LENGTH){
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
			}
			else if(procOTPObj.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			} 
			if (procOTPObj.getInstn_id() == null || procOTPObj.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (procOTPObj.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (procOTPObj.getUser_id() == null ){
				procOTPObj.setUser_id("");
			}
			if (procOTPObj.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if (procOTPObj.getDevice_type() == null ){
				procOTPObj.setDevice_type("");
			}
			if (procOTPObj.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
				throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
			}
			if (procOTPObj.getDevice_id() == null ){
				procOTPObj.setDevice_id("");
			}
			if (procOTPObj.getDevice_id().length()> TypeConstants.DEVICE_ID_LENGTH){
				throw new PortalException(PortalException.DEVICE_ID_INVALID);
			}
			if (procOTPObj.getEntity_type() == null || procOTPObj.getEntity_type().trim().isEmpty()){
				throw new PortalException(PortalException.ENTITY_MANDATORY);
			}
			if (procOTPObj.getEntity_type().length()>TypeConstants.ENTITY_TYPE_MAX_LENGTH ||CommonUtil.regexValidation(procOTPObj.getEntity_type(),Constants.INVALID_ALPHA)){
				throw new PortalException(PortalException.TXN_TYPE_INVALID);
			}
			if (procOTPObj.getTxn_type() == null || procOTPObj.getTxn_type().trim().isEmpty()){
				throw new PortalException(PortalException.TXN_TYPE_MANDATORY);
			}
			if (procOTPObj.getTxn_type().length()>TypeConstants.ENTITY_TYPE_MAX_LENGTH ||CommonUtil.regexValidation(procOTPObj.getTxn_type(),Constants.INVALID_ALPHA)){
				throw new PortalException(PortalException.TXN_TYPE_INVALID);
			}
			if(procOTPObj.getEntity_type().equals(Constants.MOBILE_VALIDATION)){
				Merchant_Master_Table memt = uautDAO.fetchMerchantDetail(procOTPObj.getInstn_id());
				if(memt.getBusiness_contact_mobile2()!=null && !memt.getBusiness_contact_mobile2().trim().isEmpty()){
					procOTPObj.setField_1(memt.getBusiness_contact_mobile2());
				}else if(memt.getBusiness_contact_mobile()!=null && !memt.getBusiness_contact_mobile().trim().isEmpty()){
					procOTPObj.setField_1(memt.getBusiness_contact_mobile());
				}else {
					throw new PortalException(PortalException.NOT_SETUP);
				}
				procOTPObj.setField_3(String.valueOf(procOTPObj.getUser_id().hashCode()).substring(3));
				JSONObject jsonData = new JSONObject();
				jsonData.put("user_id", procOTPObj.getUser_id());
				procOTPObj.setAddnl_notif_data(jsonData.toJSONString());
			}
		}

		@Override
		public Object process(Object ioMessage) throws PortalException {
			log.info("add wallet : start process");
			
			/*Prepare Process Payment Message and make AATMA Request*/
			ProcessOtpDTO procOTPObj= (ProcessOtpDTO)ioMessage;
			if(CommonUtil.isSet(procOTPObj.getReq_type()) &&
					procOTPObj.getReq_type().equals(Constants.SUBSIDY_OTP)){
				procOTPObj.setValidation_ctx(procOTPObj.getInstn_id()+Constants.HASH_DELIMITER+
						CommonUtil.decimalString(procOTPObj.getAmount()));
			}
			
			aatmaRequestsUtil.processOTP(procOTPObj, uautDAO);
			log.info("add wallet : completed process");
			return procOTPObj;
		}

	}


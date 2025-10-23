package com.fonepaisa.fpportal.handler;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.exception.PortalException;

@Service("CreateSingleUserFMHandler")
public class CreateSingleUserFMHandler  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;
		@Autowired
		private AsyncCallerService asyncCallerService;
		
		static Logger log = Logger.getLogger(WalletTranInquiry.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
				throws PortalException {
			log.info("CreateSingleUserFMHandler : Create Auth Object");

			CreateSingleUserForMerchDTO csufm= (CreateSingleUserForMerchDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(csufm.getInstn_id());
			authorizeMessageVO.setUserId(csufm.getUser_id());
			authorizeMessageVO.setToken(csufm.getToken());
			String hashInput=csufm.getId()+Constants.HASH_DELIMITER;
			hashInput+=csufm.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=csufm.getUser_id_TBC()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			if(csufm.getMsg_hash()!=null && !csufm.getMsg_hash().trim().isEmpty()){
				authorizeMessageVO.setMsgHash(csufm.getMsg_hash());
			}
			log.info("CreateSingleUserFMHandler : Create Auth Object completed");
			return authorizeMessageVO;
		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			
			CreateSingleUserForMerchDTO csufm= (CreateSingleUserForMerchDTO)ioMessage;
			
			if (csufm.getToken() == null){
				csufm.setToken("");
			}
			if (csufm.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			} 
			if (csufm.getInstn_id() == null || csufm.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (csufm.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (csufm.getUser_id() == null ){
				csufm.setUser_id("");
			}
			if (csufm.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if (csufm.getUser_id_TBC() == null || csufm.getUser_id_TBC().trim().isEmpty() ){
				throw new PortalException(PortalException.USER_ID_MANDATORY);
			}
			if (csufm.getRole_TBC() == null || csufm.getRole_TBC().trim().isEmpty() ){
				throw new PortalException(PortalException.ROLE_TBC_MANDATORY);
			}
			if (csufm.getUser_id_TBC().length()>TypeConstants.USER_ID_LENGTH ||CommonUtil.regexValidation(csufm.getUser_id_TBC(),Constants.INVALID_USER_NAME)){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if(CommonUtil.isSet(csufm.getAadhaar_no())){
				if(CommonUtil.regexValidation(csufm.getAadhaar_no(),Constants.INVALID_ALPHA_NUMERIC)||
						csufm.getAadhaar_no().length()>TypeConstants.AADHAR_LENGTH){
					throw new PortalException(PortalException.AADHAAR_NO_INVALID);
				}
			}
			if(CommonUtil.isSet(csufm.getMobileNo_TBC())){
				if(CommonUtil.regexValidation(csufm.getMobileNo_TBC(),Constants.INVALID_NUMBER_REGEX)||
						csufm.getMobileNo_TBC().length()>TypeConstants.MOBILE_NO_LENGTH){
					throw new PortalException(PortalException.MOBILENUMBER_INVALID);
				}
			}
			if(uautDAO.isOperations(csufm.getInstn_id())){
				if(csufm.getMerchantId_TBC()== null || csufm.getMerchantId_TBC().trim().isEmpty() ){
					throw new PortalException(PortalException.MERCHANT_ID_TBC_MANDATORY);
				}
			}else{
				csufm.setMerchantId_TBC(csufm.getInstn_id());
			}
			if(CommonUtil.isSet(csufm.getPassword_TBC())){
				Boolean pass_validated = false;
				try{
					String password_policy_key = uautDAO.fetch_1(uautDAO, Constants.PASSWORD_POLICY).getValue(); 
					ArrayList<Reference_Data_Table> rdt_data = uautDAO.getReferenceData( Constants.PASSWORD_POLICY, password_policy_key);
					String[] policyDetails = CommonUtil.getPasswordPolicyDetails(rdt_data);
					if(policyDetails!=null && policyDetails.length==2){
						if(CommonUtil.regexValidationCaseSensitive(csufm.getPassword_TBC(), policyDetails[0])){
							log.debug("password valid");
							pass_validated =true;
						}else{
							log.debug("password invalid");
							throw new PortalException(PortalException.INVLID_PASSWORD);

						}
					}else{
						log.debug("No data setup");
					}

				}catch(Exception e){
					log.error("exception in fetching password policy from db");
					log.debug(LoggerUtil.getStackTrace(e));
				}
				if(!pass_validated){
					if(CommonUtil.validatePassword(csufm.getPassword_TBC())==false){
						throw new PortalException(PortalException.INVLID_PASSWORD);
					}
				}
			}
		}
		@SuppressWarnings("unchecked")
		@Override
		public Object process(Object ioMessage) throws PortalException {
			log.info("CreateSingleUserFMHandler : start process");
			CreateSingleUserForMerchDTO csufm= (CreateSingleUserForMerchDTO)ioMessage;
			PropertyUtil prop = new PropertyUtil();
			try {
				String allowed_cat_user_login="";
				String password="";
				if(csufm.getPassword_TBC()==null || !csufm.getPassword_TBC().trim().isEmpty()){
					if(csufm.getRole_TBC().equals(Constants.CONSUMER_ROLE)){
						if(csufm.getUser_category()!=null && !csufm.getUser_category().trim().isEmpty()){
							
							allowed_cat_user_login = prop.getPortalProperty(Constants.ALLOWED_CAT_USER_LOGIN); 
							if(allowed_cat_user_login.contains(csufm.getUser_category())){
								csufm.setPassword_TBC(CommonUtil.genrateRandomNumberString(6));
								csufm.setWallet_cshout_allowed_flg("Y");
							}else{
								csufm.setWallet_cshout_allowed_flg("N");
							}
							if(csufm.getUser_category().equals(Constants.FERT_MERCHANT_USER_CATEGORY)){
								csufm.setUser_category_desc(Constants.FERT_MERCHANT_CATEGORY_DESCRIPTION);
							}else if (csufm.getUser_category().equals(Constants.FARMERS_USER_CATEGORY)){
								csufm.setUser_category_desc(Constants.FARMERS_USER_CATEGORY_DESCRIPTION);
							}
						}
					}
				}
				if(csufm.getPassword_TBC()!=null && !csufm.getPassword_TBC().trim().isEmpty()){
					password = csufm.getPassword_TBC().toString();
					byte byt[] = csufm.getPassword_TBC().toString().getBytes();
		            MessageDigest mdigest;
					mdigest = MessageDigest.getInstance("SHA-1");
					for (int i = 0; i < 3; i++) {
			             byt = mdigest.digest(byt);
					}
			        String str = CommonUtil.bytesToHexString(byt);
			        csufm.setPassword_TBC(str);
				}
				
				aatmaRequestsUtil.CreateUserForMerch(csufm, uautDAO);
				if(csufm.getRespCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
					if(csufm.getRole_TBC().equals(Constants.CONSUMER_ROLE)){
						if(csufm.getUser_category() !=null && !csufm.getUser_category().trim().isEmpty()){
							Merchant_Master_Table  memt = uautDAO.fetchMerchantDetail(csufm.getMerchantId_TBC());
							JSONObject json = new JSONObject();
							json.put("merch_id", csufm.getMerchantId_TBC());
							json.put("merch_name", memt.getName());
							json.put("user_id", csufm.getUser_id_TBC());
							json.put("role", csufm.getRole_TBC());
							json.put("category", csufm.getUser_category());
							json.put("password", password);
							json.put("name", csufm.getName_TBC());
							json.put("mobile",csufm.getMobileNo_TBC());
							json.put("email", csufm.getEmail_TBC());
							json.put("aadhaar_no", csufm.getAadhaar_no());
							JSONArray notifCoordinates = new JSONArray();
							if(csufm.getMobileNo_TBC() !=null && !csufm.getMobileNo_TBC().trim().isEmpty()){
								NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
						        coordinate1.setType("M");
						        coordinate1.setId_1(csufm.getMobileNo_TBC());
						        notifCoordinates.add(coordinate1.toObj());
							}
							if(csufm.getEmail_TBC() !=null && !csufm.getEmail_TBC().trim().isEmpty()){
								NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
						        coordinate1.setType("E");
						        coordinate1.setId_1(csufm.getEmail_TBC());
						        notifCoordinates.add(coordinate1.toObj());
							}
							if(notifCoordinates.size()>0){
								if(allowed_cat_user_login.contains(csufm.getUser_category())){
									asyncCallerService.sendToNotifierService(json,notifCoordinates, 
											Constants.LOGIN_ALLOWED_USER_NOTIF, null);
								}else{
									asyncCallerService.sendToNotifierService(json,notifCoordinates, 
											Constants.LOGIN_NOT_ALLOWED_USER_NOTIF, null);
								}
							}else{
								log.error("No email or mobile number to send to notifier");
							}	
						}
					}
				}
				csufm.setPassword_TBC("");
				log.info("Consumer Registatrion : completed process");
				return csufm;
			} catch (NoSuchAlgorithmException e) {
				e.printStackTrace();
				csufm.setRespCode("7999");
				csufm.setRespMsg("SYSTEM!!FAILURE");
				return csufm;
			}
		}
	}
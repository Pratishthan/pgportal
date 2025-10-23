package com.fonepaisa.fpportal.handler;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.Payout_indiv_detail;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
	
	@Service("payout_ind_dtl_handler")
	public class payout_ind_dtl_handler implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;

		static Logger log = Logger.getLogger(Get_PDI_download.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
			log.info("payout_ind_dtl_handler : Create Auth Object");

			Payout_indiv_detail PayoutindivDTO = (Payout_indiv_detail)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			if(PayoutindivDTO.getSign() == null || PayoutindivDTO.getSign() == ""){
				authorizeMessageVO.setInstnId(PayoutindivDTO.getInstn_id());
				authorizeMessageVO.setUserId(PayoutindivDTO.getUser_id());
				authorizeMessageVO.setToken(PayoutindivDTO.getToken());
				authorizeMessageVO.setDeviceType(PayoutindivDTO.getDevice_type());
				String hashInput=PayoutindivDTO.getToken()+Constants.HASH_DELIMITER;
				hashInput+=PayoutindivDTO.getInstn_id()+Constants.HASH_DELIMITER;
				hashInput+=PayoutindivDTO.getUser_id();
				MessageSignatory signatory = new MessageSignatory();
				try {
					authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
				}
				catch (Exception e){
					e.printStackTrace();
					throw new PortalException(PortalException.NOT_SETUP);
				}
				authorizeMessageVO.setHashInput(hashInput);
				log.info("payout_ind_dtl_handler : Create Auth Object completed");
				return authorizeMessageVO;
			}
			else{
				authorizeMessageVO.setInstnId(PayoutindivDTO.getId());
				authorizeMessageVO.setMsgHash(PayoutindivDTO.getSign());
				String hashInput = PayoutindivDTO.getId()+Constants.HASH_DELIMITER;
				authorizeMessageVO.setHashInput(hashInput);
				log.info("payout_ind_dtl_handler : Create Auth Object completed");
				return authorizeMessageVO;
			}

		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("payout_ind_dtl_handler : start validation");

			Payout_indiv_detail PayoutindivDTO = (Payout_indiv_detail)ioMessage;
			log.info("payout_ind_dtl_handler : start validation__ " + PayoutindivDTO.toString());
			boolean test = (PayoutindivDTO.getPayout_start_date() == null || PayoutindivDTO.getPayout_start_date() == "") || (PayoutindivDTO.getPayout_end_date()==null || PayoutindivDTO.getPayout_end_date()== "");
			if(PayoutindivDTO.getPayout_start_date() == ""){
				throw new PortalException(PortalException.INVALID_PAYOUT_START_DATE);
			}
			if(PayoutindivDTO.getPayout_end_date() == ""){
				throw new PortalException(PortalException.INVALID_PAYOUT_END_DATE);
			}
			if(!test){
				DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				 dateFormat.setLenient(false);
				    Date start_date = null;
				    Date end_date = null;
				    try{
				    	start_date = dateFormat.parse(PayoutindivDTO.getPayout_start_date().trim());
				    }
				    catch(Exception e){
				    	throw new PortalException(PortalException.INVALID_PAYOUT_START_DATE);
				    }
				    try {
				    	end_date 	= dateFormat.parse(PayoutindivDTO.getPayout_end_date().trim());
				    } catch (ParseException e) {
				    	throw new PortalException(PortalException.INVALID_PAYOUT_END_DATE);
				    }
				    long diff = end_date.getTime() - start_date.getTime();
				    long x = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
				    log.info("Number of days"+x);
				    if(end_date.compareTo(start_date) == -1){
						throw new PortalException(PortalException.INVALID_PAYOUT_DATE_RANGE);
					}

			}
			boolean test2 = PayoutindivDTO.getUtr_num() == null || PayoutindivDTO.getUtr_num() == "";
			if(test && test2){
				throw new PortalException(PortalException.INVALID_MANDATORY_FIELD);
			}
			if(PayoutindivDTO.getSign() == null || PayoutindivDTO.getSign() == ""){
				if (PayoutindivDTO.getToken() == null){
					PayoutindivDTO.setToken("");
				}
				if (PayoutindivDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
					throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
				}
				if (PayoutindivDTO.getInstn_id() == null || PayoutindivDTO.getInstn_id().trim().isEmpty()){
					throw new PortalException(PortalException.INSTN_ID_MANDATORY);
				}
				if (PayoutindivDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
				if (PayoutindivDTO.getUser_id() == null ){
					PayoutindivDTO.setUser_id("");
				}
				if (PayoutindivDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
					throw new PortalException(PortalException.USER_ID_INVALID);
				}
			}
			else{
				if (PayoutindivDTO.getId() == null ||PayoutindivDTO.getId() == "" || PayoutindivDTO.getId().length() > TypeConstants.INSTITUTION_LENGTH || Pattern.compile("[\"';,#]").matcher(PayoutindivDTO.getId()).find()){
					throw new PortalException(PortalException.INVALID_PROG_ID);
				}
				//log.info("LENGTH"+PayoutindivDTO.getMerchant_list().length());
				if(PayoutindivDTO.getMerchant_list() != null){
					String str1 = PayoutindivDTO.getMerchant_list().toString();
					if(str1.length() > 2000){
						throw new PortalException(PortalException.MERCHANT_LIST_LENGTH);
					}
					ArrayList<String> str = PayoutindivDTO.getMerchant_list();
					for(int i=0;i<str.size();i++){
						if(str.get(i).length() > TypeConstants.INSTITUTION_LENGTH || str.get(i)==null || str.get(i)== "" || Pattern.compile("[\"';,#]").matcher(PayoutindivDTO.getId()).find()){
							throw 	new PortalException(PortalException.INVALID_MERCHANT_ID_LIST);
						}
					}
				}
			}
			log.info("payout_ind_dtl_handler : completed validation"+PayoutindivDTO);
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			JSONObject jObj = new JSONObject();
			try {
				jObj.put("valid", new Boolean(true));
			} catch (JSONException e) {
				e.printStackTrace();
			}
			return jObj;
		}
}

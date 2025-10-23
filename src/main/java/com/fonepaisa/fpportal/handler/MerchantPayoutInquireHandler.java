package com.fonepaisa.fpportal.handler;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.Merchant_inquire_payout;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("merchantPayoutInquire")
public class MerchantPayoutInquireHandler implements ServiceRequestHandlerInterface{
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;

		static Logger log = Logger.getLogger(MerchantPayoutInquireHandler.class.getName());

		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
				throws PortalException {
				log.info("MerchantPayoutInquire : Create Auth Object");
				Merchant_inquire_payout inquire = (Merchant_inquire_payout)ioMessage;
				AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
				if(inquire.getSign() == null || inquire.getSign() == ""){
					authorizeMessageVO.setInstnId(inquire.getInstn_id());
					authorizeMessageVO.setUserId(inquire.getUser_id());
					authorizeMessageVO.setToken(inquire.getToken());
					authorizeMessageVO.setDeviceType(inquire.getDevice_type());
					String hashInput=inquire.getInstn_id()+Constants.HASH_DELIMITER;
					hashInput+=inquire.getFmt_user_id();
					
					MessageSignatory signatory = new MessageSignatory();
					try {
						log.info("MerchantPayoutInquire :authorizing");
						authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
					}
					catch (Exception e){
						e.printStackTrace();
						throw new PortalException(PortalException.NOT_SETUP);
					}
					authorizeMessageVO.setHashInput(hashInput);
					log.info("MerchantPayoutInquire : Create Auth Object completed");
					return authorizeMessageVO;
			}
			else{
					authorizeMessageVO.setInstnId(inquire.getId());
					authorizeMessageVO.setUserId("");
					authorizeMessageVO.setMsgHash(inquire.getSign());
					String hashInput=inquire.getId()+Constants.HASH_DELIMITER;
					authorizeMessageVO.setHashInput(hashInput);
					log.info("MerchantPayoutInquire : Create Auth Object completed");
					return authorizeMessageVO;				
			}			
		}
		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("MerchantPayoutInquire : validation required");
			Merchant_inquire_payout inquireDTO = (Merchant_inquire_payout)ioMessage;
			if(inquireDTO.getUrn() == null || inquireDTO.getUrn().trim() == ""){
				if(inquireDTO.getPayout_start_date() == null || inquireDTO.getPayout_start_date() == ""){
					throw new PortalException(PortalException.INVALID_PAYOUT_START_DATE);
				}
				if(inquireDTO.getPayout_end_date() == null || inquireDTO.getPayout_end_date() == "" ){
					throw new PortalException(PortalException.INVALID_PAYOUT_END_DATE);
				}
			}
			boolean test = (inquireDTO.getPayout_start_date() == null || inquireDTO.getPayout_start_date() == "") || (inquireDTO.getPayout_end_date()==null || inquireDTO.getPayout_end_date()== "");
			if(!test){
				 DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				 dateFormat.setLenient(false);
				    Date start_date = null;
				    Date end_date = null;
				    try{
				    	start_date = dateFormat.parse(inquireDTO.getPayout_start_date().trim());
				    }
				    catch(Exception e){
				    	throw new PortalException(PortalException.INVALID_PAYOUT_START_DATE);
				    }
				    try {
				    	end_date 	= dateFormat.parse(inquireDTO.getPayout_end_date().trim());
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
		    if(inquireDTO.getSign() != null && inquireDTO.getSign() != ""){
		    	if(inquireDTO.getId() == null || inquireDTO.getId() == "" || inquireDTO.getId().length() > TypeConstants.INSTITUTION_LENGTH || Pattern.compile("[\"';,#]").matcher(inquireDTO.getId()).find()){
		    		throw 	new PortalException(PortalException.INVALID_PROG_ID);
		    	}
				if(inquireDTO.getMerchant_id_list() != null){
					String str1 = inquireDTO.getMerchant_id_list().toString();
					if(str1.length() > 2000){
						throw new PortalException(PortalException.MERCHANT_LIST_LENGTH);
					}
					ArrayList<String> str = inquireDTO.getMerchant_id_list();
					for(int i=0;i<str.size();i++){
						if(str.get(i).length() > TypeConstants.INSTITUTION_LENGTH || str.get(i) == null || str.get(i) == " " || Pattern.compile("[\"';,#]").matcher(str.get(i)).find()){
							throw 	new PortalException(PortalException.INVALID_MERCHANT_ID_LIST);
						}
					}
				}
		    }
		    else{
		    	if(inquireDTO.getDevice_type() == null||inquireDTO.getDevice_type()==""){
		    		throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		    	}
		    	if(inquireDTO.getFmt_user_id()==null||inquireDTO.getFmt_user_id()==""){
		    		throw new PortalException(PortalException.FMT_ID_MANDATORY);
		    	}
		    	if(inquireDTO.getInstn_id()==null||inquireDTO.getInstn_id() == ""){
		    		throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		    	}
		    }
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			log.info("Merchant Payout Inquire : start process");
			/*Prepare Process Payment Message and make AATMA Request*/
			Merchant_inquire_payout inquireDTO = (Merchant_inquire_payout)ioMessage;
			aatmaRequestsUtil.processmerchPayoutTranInquire(inquireDTO, uautDAO);
			log.info("Merchant Payout Inquire : completed process");
			return inquireDTO;
		}
	}

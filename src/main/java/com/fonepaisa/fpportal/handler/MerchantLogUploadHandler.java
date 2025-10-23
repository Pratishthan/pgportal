package com.fonepaisa.fpportal.handler;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkUploadDTO;
import com.fonepaisa.fpportal.dto.MerchantLoggerDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("MerchantLogUpload")
public class MerchantLogUploadHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(MerchantLogUploadHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
		throws PortalException {
		return null;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("MerchantLogUpload : Validation started !");
		Pattern pattern = Pattern.compile("[a-zA-Z0-9]*");
		Matcher matcher;
		
		
		//Check all the fields Neccessary and valid 
		MerchantLoggerDTO mLD = (MerchantLoggerDTO) ioMessage;
		
		matcher = pattern.matcher(mLD.getMerchId());
		if(mLD.getMerchId().isEmpty()
				|| !matcher.matches() ){
			log.info("Empty or Invalid fields provided");
			throw new PortalException(PortalException.FIELDS_NOT_PROVIDED); 
		}
		
		matcher = pattern.matcher(mLD.getInstnId());
		if(mLD.getInstnId().isEmpty()
				|| !matcher.matches() ){
			log.info("Empty or Invalid fields provided");
			throw new PortalException(PortalException.FIELDS_NOT_PROVIDED); 
		}

		if(mLD.getFileName().isEmpty()){
			log.info("Empty or Invalid fields provided");
			throw new PortalException(PortalException.FIELDS_NOT_PROVIDED); 
		}
		if(mLD.getRrn().isEmpty() ){
			log.info("Invalid RRN");
			throw new PortalException(PortalException.RRN_MENDATORY);
		}

		matcher = pattern.matcher(mLD.getRrn());
		if(mLD.getRrn().length() != 12 || !matcher.matches()){
			log.info("Invalid RRN");
			throw new PortalException(PortalException.RRN_INVALID);
		}
//		if(mLD.getStan().isEmpty()){
//			log.info("Invalid STAN");
//			throw new PortalException(PortalException.STAN_MENDATORY);
//		}
//		if(mLD.getStan().length() != 6){
//
//			log.info("Invalid STAN");
//			throw new PortalException(PortalException.STAN_INVALID);
//		}
		
		if(mLD.getAuthEnabled().equals("Y")){
			log.info("Msg Hash Checking is Enabled");
			if(mLD.getMsgHash().isEmpty()){
				log.info("Msg Hash Checking is Enabled but msgHash is empty");
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY); 
			}
			try{
				String str = new String(MessageSignatory.custom_hasher(mLD.getRrn()+mLD.getMerchId()+mLD.getFileName(),Constants.FP_MERCH_SECRET));
			if(!mLD.getMsgHash().equals(str)){
				log.info("Msg Hash Checking is Enabled but invalid hash found");
				throw new PortalException(PortalException.INVALID_MSG_HASH);
		}
			}catch(Exception e){
				log.info("Portal Exception !!");
				throw new PortalException(PortalException.INVALID_MSG_HASH);
			}
			
		}else{
			log.info("Msg Hash Checking is Enabled");
		}
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		JSONObject jObj = new JSONObject();
		try {

			log.info("Valid JSON");
			jObj.put("valid", new Boolean(true));
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return jObj;
	}

}

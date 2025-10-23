package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.hibernate.SQLQuery;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PGEnableDTO;
import com.fonepaisa.fpportal.dto.PGEnableRequest;
import com.fonepaisa.fpportal.entity.PG_CBRM;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("PGEnableHandler")
public class PGEnableHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	static Logger log = Logger.getLogger(PGEnableHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("PGEnableHandler:crating Auth object started");
		PGEnableDTO request = (PGEnableDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(request.getInstn_id());
		authorizeMessageVO.setUserId(request.getUser_id());
		authorizeMessageVO.setToken(request.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		authorizeMessageVO.setFmtUserId(request.getFmt_user_id());
		log.info("PGEnableHandler:crating Auth object completed");
		return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("PGEnableHandler:Validation Started");
		PGEnableDTO request = (PGEnableDTO)ioMessage;
		if(request.getInstn_id() == null || ! CommonUtil.validateInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH )){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(request.getUser_id() == null || ! CommonUtil.validateInput(request.getUser_id(),TypeConstants.USER_ID_LENGTH )){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if( request.getFmt_user_id() == null || ! CommonUtil.validateInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH )){
			throw new PortalException(PortalException.FMT_ID_MANDATORY);
		}
		if(request.getToken() == null ||   request.getToken().length() != TypeConstants.TOKEN_LENGTH ){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(!uautDAO.isOperations(request.getInstn_id())){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(request.getRequests() != null){
			for(PGEnableRequest indiv_request:request.getRequests()){
				indiv_request.setResp_code(null);
				indiv_request.setResp_msg(null);
				if(indiv_request.getMerchant_id() == null || ! CommonUtil.validateInput(indiv_request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH ) || !uautDAO.isPgAvailable(indiv_request.getPg_id())){
					indiv_request.setResp_code(PortalException.getCode(PortalException.SPECIAL_MERCHID));
					indiv_request.setResp_msg(PortalException.getDescription(PortalException.SPECIAL_MERCHID));
				}
				if(indiv_request.getPg_id() == null || ! CommonUtil.validateInput(indiv_request.getPg_id(),TypeConstants.PG_ID_LENGTH ) || !uautDAO.isMerchantAvailable(indiv_request.getMerchant_id())){
					indiv_request.setResp_code(PortalException.getCode(PortalException.SPECIAL_MERCHID));
					indiv_request.setResp_msg(PortalException.getDescription(PortalException.SPECIAL_MERCHID));
				}
				/* for cost reason priority is not get considered.
				if(indiv_request.getPriority() == null || (indiv_request.getPriority() < 0 || indiv_request.getPriority() > 10 )){
					throw new PortalException(PortalException.INVALID_PRIORITY);
				}
				*/
				if(indiv_request.getPriority() == null){
					indiv_request.setPriority(0);
				}
			}
		}else{
			throw new PortalException(PortalException.REQUESTS_NOT_FOUND);
		}
		log.info("PGEnableHandler:Validation Completed");
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("PGEnableHandler:Process Started"); 
		PGEnableDTO request = (PGEnableDTO)ioMessage; 
		//process individual request 
		for(PGEnableRequest indiv_request:request.getRequests()){
			if(indiv_request.getResp_code() == null){
				try{
					
					//fetch available instn class for requested PG
					String instn_classes  = uautDAO.fetch_available_pg_classes(indiv_request.getPg_id());
					log.info(indiv_request.getMerchant_id()+" merchant has : "+instn_classes+" institution class");
					
					//fetch instn class for merchant 
					String merhcant_instn_class = uautDAO.fetch_instn_class_from_pg_mpt(indiv_request.getMerchant_id());
					log.info(indiv_request.getPg_id() +" is available for "+merhcant_instn_class+"institution classes");
					
					if(check_enablity(instn_classes, merhcant_instn_class)){
						//String merchant_dimension = merhcant_instn_class.trim()+"-"+indiv_request.getMerchant_id().trim();
						uautDAO.update_merchant_dimension_for_epg(indiv_request.getMerchant_id().trim(),request.getFmt_user_id(),indiv_request.getPg_id(),indiv_request.getPriority());
						//uautDAO.auditTheRequest(request,indiv_request);
						indiv_request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
						indiv_request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
					}else{
						throw new PortalException(PortalException.PG_ID_SETUP_ERROR);
					}
				}catch(PortalException e){
					indiv_request.setResp_code(PortalException.getCode(e.getMessage()));
					indiv_request.setResp_msg(PortalException.getDescription(e.getMessage()));
				}catch(Exception e){
					e.printStackTrace();
					indiv_request.setResp_code(PortalException.getCode(PortalException.NOT_SETUP));
					indiv_request.setResp_msg(PortalException.getDescription(PortalException.NOT_SETUP));
				}
			}
		}
		request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		log.info("PGEnableHandler:Process Completed");
		return request;
	}
	private boolean check_enablity(String available_instn_class,String  merchant_instn_class) throws PortalException {
		if(merchant_instn_class == null){
			log.info("Request cannot be taken because merchant does't belongs to any instn class");
			throw new PortalException(PortalException.MERCHANT_INSTN_CLASS_ERROR);
		}
		if(available_instn_class == null){
			if(merchant_instn_class.contains(AATMAConstants.INSTN_CLASS_FOR_ALL_INSTN)){
				return true;
			}
			log.info("Request cannot be taken because pg does't have any institution class");
			throw new PortalException(PortalException.AVAILABLE_INSTN_CLASS_ERROR);
		}
		if(available_instn_class.contains(merchant_instn_class) || available_instn_class.contains(AATMAConstants.INSTN_CLASS_FOR_ALL_INSTN)){
			log.info("Available instn class in PG and Merchant instn matches with each other.");
			return true;
		}
		log.info("Available instn class in PG and Merchant instn class does't matches with each other.");
		return false;
	}
}

package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.KYCStatusUpdateofBenefDTO;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.MerchantBeneTable;
import com.fonepaisa.portal.exception.PortalException;


@Service("UpdateBenefsKYC")
public class UpdateBenefsKYC implements ServiceRequestHandlerInterface {

	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	@Autowired
    AsyncCallerService asyncCaller;

	static Logger log = Logger.getLogger(UpdateBenefsKYC.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		
		log.info("fetchBenefshandler : Create Auth Object");
		KYCStatusUpdateofBenefDTO apiDTO= (KYCStatusUpdateofBenefDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(apiDTO.getId());
		authorizeMessageVO.setUserId(apiDTO.getUserId());
		authorizeMessageVO.setToken(apiDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		if(apiDTO.getToken() ==null || apiDTO.getToken().trim().isEmpty()){
			String hashInput=apiDTO.getId()+Constants.HASH_DELIMITER;
			hashInput+=apiDTO.getMerchant_id()+Constants.HASH_DELIMITER;
			hashInput+=apiDTO.getBene_id()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			authorizeMessageVO.setMsgHash(apiDTO.getMsg_hash());
		}
		log.info("fetchBenefshandler : Create Auth Object completed");
		return authorizeMessageVO;
	
		
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		
		log.info("inside validate method");
		log.info("fetchBenefshandler : start validation");

		KYCStatusUpdateofBenefDTO apiDTO= (KYCStatusUpdateofBenefDTO)ioMessage;
		log.info("fetchBenefshandler : start validation__ " + apiDTO.toString());

		if (apiDTO.getToken() == null){
			apiDTO.setToken("");
		}
		if (apiDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (apiDTO.getId() == null || apiDTO.getId().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (apiDTO.getId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(!uautDAO.isOperations(apiDTO.getId())){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (apiDTO.getMerchant_id() == null || apiDTO.getMerchant_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (apiDTO.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (apiDTO.getUserId() == null ){
			apiDTO.setUserId("");;
		}
		if (apiDTO.getUserId().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		log.info("fetchBenefshandler : completed validation"+apiDTO);
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("fetchBenefshandler : start process"+ioMessage);
		KYCStatusUpdateofBenefDTO apiDTO = (KYCStatusUpdateofBenefDTO)ioMessage;
		
		Boolean status =uautDAO.updateKYCInMBT(apiDTO.getBene_id(), apiDTO.getMerchant_id(), apiDTO.getKyc_status(),apiDTO.getMod_count());
		if(status){
			if(apiDTO.getKyc_status().equals("Y")){
				MerchantBeneTable bene_dtls =  uautDAO.fetchBeneficiariy(apiDTO.getMerchant_id(), apiDTO.getBene_id());
				if(bene_dtls!=null){
					asyncCaller.notifyOnMBTChange(bene_dtls, Constants.BENE_CONFIRMATION);
				}else{
					//Exceptional case 
					log.error("No beneficiary found  ");
				}
			}
			apiDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
			apiDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}else{
			throw new PortalException(PortalException.FAILED_TO_UPDATE);
		}
		log.info("fetchBenefshandler : completed process"+apiDTO);
		return apiDTO;
	
		
	}

}

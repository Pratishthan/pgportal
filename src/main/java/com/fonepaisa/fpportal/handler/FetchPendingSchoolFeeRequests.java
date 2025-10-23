package com.fonepaisa.fpportal.handler;


import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchPendingSchoolReqDTO;
import com.fonepaisa.fpportal.dto.PendFeeList;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchPendingSchoolFeeRequests")
public class FetchPendingSchoolFeeRequests implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(FetchPendingSchoolFeeRequests.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("fetch pending school fee fetchPendSchoolFeeDTOuests : Create Auth Object");
		FetchPendingSchoolReqDTO fetchPendSchoolFeeDTO=(FetchPendingSchoolReqDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		/*
		 * Signature inputs. 
		 * merchant_id|
		 * */
		authorizeMessageVO.setInstnId(fetchPendSchoolFeeDTO.getMerchant_id());
		if(fetchPendSchoolFeeDTO.getSign_msg() == null ||fetchPendSchoolFeeDTO.getSign_msg().trim().isEmpty() ){
			authorizeMessageVO.setUserId(fetchPendSchoolFeeDTO.getUser_id());
			authorizeMessageVO.setToken(fetchPendSchoolFeeDTO.getToken());
			authorizeMessageVO.setDeviceId(fetchPendSchoolFeeDTO.getDevice_id());
		}else{
			String hashInput=fetchPendSchoolFeeDTO.getMerchant_id()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setMsgHash(fetchPendSchoolFeeDTO.getSign_msg());
			authorizeMessageVO.setHashInput(hashInput);
		}
		log.info("fetch pending school fee fetchPendSchoolFeeDTOuests : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("fetch pending school fee fetchPendSchoolFeeDTOuests : start validation");
		FetchPendingSchoolReqDTO fetchPendSchoolFeeDTO=(FetchPendingSchoolReqDTO)ioMessage;
		
		if (fetchPendSchoolFeeDTO.getMerchant_id() == null || fetchPendSchoolFeeDTO.getMerchant_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (fetchPendSchoolFeeDTO.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH||CommonUtil.regexValidation(fetchPendSchoolFeeDTO.getMerchant_id(),Constants.INVALID_ALPHA_NUMERIC)){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (fetchPendSchoolFeeDTO.getToken()== null || fetchPendSchoolFeeDTO.getToken().trim().isEmpty()){
			if (fetchPendSchoolFeeDTO.getSign_msg()== null || fetchPendSchoolFeeDTO.getSign_msg().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (fetchPendSchoolFeeDTO.getSign_msg().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
		}else{
			//user validation checks need to be added 
		}
		if(fetchPendSchoolFeeDTO.getAdmission_no() ==null || fetchPendSchoolFeeDTO.getAdmission_no().trim().isEmpty()){
			if(fetchPendSchoolFeeDTO.getName() == null || fetchPendSchoolFeeDTO.getName().trim().isEmpty()){
				if(fetchPendSchoolFeeDTO.getGuardian_phone_no() == null || fetchPendSchoolFeeDTO.getGuardian_phone_no().trim().isEmpty()){
					throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
				}
			}
		}
		log.info("fetch pending school fee fetchPendSchoolFeeDTOuests : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("fetch pending school fee fetchPendSchoolFeeDTOuests: start process");
		FetchPendingSchoolReqDTO fetchPendSchoolFeeDTO=(FetchPendingSchoolReqDTO)ioMessage;
		
		List<FeeMasterTable> pendFee = uautDAO.fetchPendFeeData(fetchPendSchoolFeeDTO.getAdmission_no(), fetchPendSchoolFeeDTO.getMerchant_id(), fetchPendSchoolFeeDTO.getName(),fetchPendSchoolFeeDTO.getGuardian_phone_no());
        if(pendFee ==null || pendFee.isEmpty()){
        	fetchPendSchoolFeeDTO.setRespCode(PortalException.getCode(PortalException.NO_SCHOOL_BULK_REQUEST));
        	fetchPendSchoolFeeDTO.setRespCode(PortalException.getDescription(PortalException.NO_SCHOOL_BULK_REQUEST));
        	log.info("failed  data__ " + fetchPendSchoolFeeDTO.toString());
        	return fetchPendSchoolFeeDTO;
        	
        }else{
        	Iterator<FeeMasterTable> itr = pendFee.iterator();
        	PropertyUtil prop			 = new PropertyUtil();
        	String portal_url 			 = prop.getPortalProperty(com.fonepaisa.portal.common.Constants.PG_SHORT_URL);
        	List<PendFeeList> pend_list	 = new ArrayList<PendFeeList>(); 
        	while(itr.hasNext()){
        		FeeMasterTable feeData 	 = itr.next();
        		log.info("fetched  data__ " + feeData.toString());
        		PendFeeList pendData	 = new PendFeeList();
        		pendData.setAdmission_no(feeData.getAdmission_no());
        		pendData.setFees(feeData.getFees());
        		pendData.setName(feeData.getName());
        		pendData.setGuardian_name(feeData.getGuardian_name());
        		pendData.setGuardian_phone_no(feeData.getGuardian_phone_no());
        		pendData.setUrl(portal_url+feeData.getShort_url());
        		pend_list.add(pendData);
        	}
        	fetchPendSchoolFeeDTO.setPend_list((ArrayList<PendFeeList>) pend_list);
        	fetchPendSchoolFeeDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
        	fetchPendSchoolFeeDTO.setRespCode(PortalException.getDescription(PortalException.SUCCESSFUL));
        	log.info("success  data__ " + fetchPendSchoolFeeDTO.toString());
        	return fetchPendSchoolFeeDTO;
        }		
	}

}

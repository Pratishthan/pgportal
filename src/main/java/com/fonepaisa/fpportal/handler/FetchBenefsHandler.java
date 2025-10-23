package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ManageBenefsDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.MerchantBeneTable;
import com.fonepaisa.portal.exception.PortalException;


@Service("fetchBenefs")
public class FetchBenefsHandler implements ServiceRequestHandlerInterface {

	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(FetchBenefsHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		
		log.info("fetchBenefshandler : Create Auth Object");
		ManageBenefsDTO apiDTO= (ManageBenefsDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(apiDTO.getId());
		authorizeMessageVO.setUserId(apiDTO.getUserId());
		authorizeMessageVO.setToken(apiDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		if(apiDTO.getToken() ==null || apiDTO.getToken().trim().isEmpty()){
			String hashInput=apiDTO.getId()+Constants.HASH_DELIMITER;
			hashInput+=apiDTO.getMerchant_id()+Constants.HASH_DELIMITER;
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

		ManageBenefsDTO apiDTO= (ManageBenefsDTO)ioMessage;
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
		if(apiDTO.getToken() == null || apiDTO.getToken().trim().isEmpty()){
			if (apiDTO.getMerchant_id() == null || apiDTO.getMerchant_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (apiDTO.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (apiDTO.getMsg_hash() == null || apiDTO.getMsg_hash().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (apiDTO.getMsg_hash().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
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
		ManageBenefsDTO apiDTO = (ManageBenefsDTO)ioMessage;
		if(!apiDTO.getId().equals(apiDTO.getMerchant_id()) && !uautDAO.isOperations(apiDTO.getId())){
			Boolean status = uautDAO.checkMerchantBelongsToAgg(apiDTO.getId(), apiDTO.getMerchant_id());
			if(!status){
				throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
			}
		}
		ArrayList<MerchantBeneTable> beneList = uautDAO.fetchBeneficiariesHQL(apiDTO.getInclVerified(),apiDTO.getMerchant_id());
		if(beneList ==null || beneList.isEmpty()){
			throw new PortalException(PortalException.NO_ENTRIES_IN_MBT);
		}else{
			apiDTO.setBenefs(beneList);
			apiDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
			apiDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
		log.info("fetchBenefshandler : completed process"+apiDTO);
		return apiDTO;
	
		
	}

}

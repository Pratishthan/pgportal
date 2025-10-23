package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchBulkUpldTmpltIdDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.exception.PortalException;


@Service("FetchBulkUpldTmpltIDHandler")
public class FetchBulkUpldTmpltIDHandler implements ServiceRequestHandlerInterface {

	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(FetchBulkUpldTmpltIDHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		
		log.info("FetchBulkUpldTmpltIDHandler : Create Auth Object");
		FetchBulkUpldTmpltIdDTO apiDTO= (FetchBulkUpldTmpltIdDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(apiDTO.getInstn_id());
		authorizeMessageVO.setUserId(apiDTO.getUser_id());
		authorizeMessageVO.setToken(apiDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		log.info("FetchBulkUpldTmpltIDHandler : Create Auth Object completed");
		return authorizeMessageVO;
	
		
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		
		log.info("FetchBulkUpldTmpltIDHandler : start validation");

		FetchBulkUpldTmpltIdDTO apiDTO= (FetchBulkUpldTmpltIdDTO)ioMessage;
		log.info("FetchBulkUpldTmpltIDHandler : start validation__ " + apiDTO.toString());

		if (apiDTO.getToken() == null){
			apiDTO.setToken("");
		}
		if (apiDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (apiDTO.getInstn_id() == null || apiDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (apiDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (apiDTO.getUser_id() == null ){
			apiDTO.setUser_id("");;
		}
		if (apiDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		apiDTO.setRespCode("");
		apiDTO.setRespMsg("");
		log.info("FetchBulkUpldTmpltIDHandler : completed validation"+apiDTO);
	
		
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("FetchBulkUpldTmpltIDHandler : start process"+ioMessage);
		FetchBulkUpldTmpltIdDTO apiDTO= (FetchBulkUpldTmpltIdDTO)ioMessage;
		Merchant_Master_Table memt = uautDAO.fetchMerchantDetail(apiDTO.getInstn_id());
		if(memt.getBulk_tmplt_id()==null || memt.getBulk_tmplt_id().trim().isEmpty()){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		apiDTO.setTmplt_id(memt.getBulk_tmplt_id());
		apiDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
		apiDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
		log.info("FetchBulkUpldTmpltIDHandler : completed process"+apiDTO);
		return apiDTO;
	
		
	}

}

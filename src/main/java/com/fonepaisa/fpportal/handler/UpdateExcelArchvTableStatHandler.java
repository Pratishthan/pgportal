package com.fonepaisa.fpportal.handler;



import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.UpdateExclArchStatusDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("UpdateExcelArchvTableStatHandler")
public class UpdateExcelArchvTableStatHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(UpdateExcelArchvTableStatHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("UpdateExcelArchvTableStatHandler uEatDtouests : Create Auth Object");
		UpdateExclArchStatusDTO uEatDto=(UpdateExclArchStatusDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(uEatDto.getInstnId());
		authorizeMessageVO.setUserId(uEatDto.getUserId());
		authorizeMessageVO.setToken(uEatDto.getToken());
		authorizeMessageVO.setDeviceType(uEatDto.getDeviceType());
		String hashInput=uEatDto.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=uEatDto.getUserId()+Constants.HASH_DELIMITER;
		hashInput+=uEatDto.getEventId()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setMsgHash(uEatDto.getSign());
		authorizeMessageVO.setHashInput(hashInput);
		log.info("UpdateExcelArchvTableStatHandler uEatDtouests : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("UpdateExcelArchvTableStatHandler uEatDtouests : start validation");
		UpdateExclArchStatusDTO uEatDto=(UpdateExclArchStatusDTO)ioMessage;
		if (uEatDto.getToken()== null || uEatDto.getToken().trim().isEmpty()){
			if (uEatDto.getSign()== null || uEatDto.getSign().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (uEatDto.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (uEatDto.getId() == null || uEatDto.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (uEatDto.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}else{
			if (uEatDto.getToken() == null){
				uEatDto.setToken("");
			}
			if (uEatDto.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (uEatDto.getInstnId() == null || uEatDto.getInstnId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (uEatDto.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (uEatDto.getUserId() == null ){
				uEatDto.setUserId("");
			}
			if (uEatDto.getUserId().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
		}
		if(uEatDto.getId() == null || uEatDto.getId().trim().isEmpty()){
			uEatDto.setId(uEatDto.getInstnId());
		}
		if(uEatDto.getEventId() == null || uEatDto.getEventId().trim().isEmpty() ){
			throw new PortalException(PortalException.EVENT_ID_MANDATORY);
		}
		if(!uEatDto.getId().equals(uEatDto.getInstnId())){
			if(!uautDAO.checkMerchantBelongsToAgg(uEatDto.getId(),uEatDto.getInstnId())){
				throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
			}
		}
		if(uEatDto.getSerNo() == null || uEatDto.getSerNo().trim().isEmpty()){
			throw new PortalException(PortalException.SERIAL_NO_MANDATORY);
		}
		if(uEatDto.getStatus() == null || uEatDto.getStatus().trim().isEmpty()){
			throw new PortalException(PortalException.STATUS_MANDATORY);
		}
		if(!uEatDto.getStatus().equals(Constants.EXCEL_ARCHIVE_STAT_REJECTED) && !uEatDto.getStatus().equals(Constants.EXCEL_ARCHIVE_STAT_PROCESSED)){
			throw new PortalException(PortalException.STATUS_INVALID);
		}
		log.info("UpdateExcelArchvTableStatHandler uEatDtouests : completed validation");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("UpdateExcelArchvTableStatHandler uEatDtouests: start process");
		UpdateExclArchStatusDTO uEatDto=(UpdateExclArchStatusDTO)ioMessage;
		Boolean stat = uautDAO.updateExcelUploadStatus(uEatDto.getStatus(), uEatDto.getInstnId(), 
				uEatDto.getSerNo(), uEatDto.getEventId(), 0, 0,uEatDto.getUserId());
		if(stat){
        	uEatDto.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
        	uEatDto.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
        	return uEatDto;
		}else{
		     throw new PortalException(PortalException.FAILED_TO_UPDATE);	
		}
	}

}


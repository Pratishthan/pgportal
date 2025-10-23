package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BinDetailDTO;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("BinDetailHandler")
public class BinDetailHandler  implements ServiceRequestHandlerInterface{
	@Autowired
	UIService uiservice;
	@Autowired
	private UautDAO uautDAO;
	static Logger log = Logger.getLogger(BulkCollectPayment.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info(" fetch bin detail handler: Create Auth Object started");
		BinDetailDTO binDetailDTO = (BinDetailDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		authorizeMessageVO.setFmtUserId(binDetailDTO.getFmt_user_id());
		authorizeMessageVO.setDeviceId(binDetailDTO.getDevice_id());
		authorizeMessageVO.setInstnId(binDetailDTO.getInstn_id());
		authorizeMessageVO.setToken(binDetailDTO.getToken());
		authorizeMessageVO.setUserId(binDetailDTO.getUser_id());
		log.info(" fetch bin  detail handler: Create Auth Object completed");
		return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info(" fetch bin  detail handler: validation started");
		BinDetailDTO request = (BinDetailDTO)ioMessage;
		if(request.getInstn_id() == null || !CommonUtil.validateInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(request.getToken() == null || request.getToken().length() != TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(request.getUser_id() == null || !CommonUtil.validateInput(request.getUser_id(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if(request.getFmt_user_id() == null || !CommonUtil.validateInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.FMT_ID_MANDATORY);
		}
		log.info(" fetch bin  detail handler: validation completed");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info(" fetch bin  detail handler: process started");
		BinDetailDTO binDetailDTO = (BinDetailDTO)ioMessage;
		uautDAO.fetch_bin_detail(binDetailDTO,binDetailDTO.getReference());
		log.info(" fetch bin  detail handler: process completed");
		return binDetailDTO;
	}

}

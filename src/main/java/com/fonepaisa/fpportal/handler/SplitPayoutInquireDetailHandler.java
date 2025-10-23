package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.SplitInqireDetailDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("SplitPayoutInquireDetailHandler")
public class SplitPayoutInquireDetailHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	static Logger log = Logger.getLogger(SplitPayoutInquireDetailHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("payout bank detail handler: Create Auth Object started");
		SplitInqireDetailDTO splitInqireDetailDTO = (SplitInqireDetailDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		authorizeMessageVO.setFmtUserId(splitInqireDetailDTO.getFmt_user_id());
		authorizeMessageVO.setDeviceId(splitInqireDetailDTO.getDevice_id());
		authorizeMessageVO.setInstnId(splitInqireDetailDTO.getInstn_id());
		authorizeMessageVO.setToken(splitInqireDetailDTO.getToken());
		authorizeMessageVO.setUserId(splitInqireDetailDTO.getUser_id());
		log.info("payout bank detail handler: Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("payout bank detail handler: Validation started");
		SplitInqireDetailDTO splitInqireDetailDTO = (SplitInqireDetailDTO)ioMessage;
		if(splitInqireDetailDTO.getInstn_id() == null || !CommonUtil.validateInput(splitInqireDetailDTO.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(splitInqireDetailDTO.getToken() == null || splitInqireDetailDTO.getToken().length() != TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(splitInqireDetailDTO.getUser_id() == null || !CommonUtil.validateInput(splitInqireDetailDTO.getUser_id(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if(splitInqireDetailDTO.getFmt_user_id() == null || !CommonUtil.validateInput(splitInqireDetailDTO.getFmt_user_id(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.FMT_ID_MANDATORY);
		}
		if(splitInqireDetailDTO.getMerchant_id() != null){
			if( !CommonUtil.validateInput(splitInqireDetailDTO.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
				throw new PortalException(PortalException.MERCHANT_ID_INVALID);
			}
		}
		if(splitInqireDetailDTO.getMerchant_id_list() != null && splitInqireDetailDTO.getMerchant_id_list().size() > TypeConstants.INSTITUTION_LENGTH){
			if(splitInqireDetailDTO.getMerchant_id_list().toString().length() >TypeConstants.MERCHANT_LIST_LENGTH){
				throw new PortalException(PortalException.MERCHANT_LIST_LENGTH);
			}
			for(String str : splitInqireDetailDTO.getMerchant_id_list()){
				if( str == null && !CommonUtil.validateInput(str,TypeConstants.INSTITUTION_LENGTH)){
					throw new PortalException(PortalException.INVALID_MERCHANT_ID_LIST);
				}
			}
		}
		log.info("payout bank detail handler: Validation completed");
		
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("payout bank detail handler: Validation started");
		SplitInqireDetailDTO splitInqireDetailDTO = (SplitInqireDetailDTO)ioMessage;
		uautDAO.getSplitInquireDetail(splitInqireDetailDTO);
		log.info("payout bank detail handler: Validation completed");
		return splitInqireDetailDTO;
	}

}

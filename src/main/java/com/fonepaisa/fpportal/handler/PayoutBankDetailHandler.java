package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PayoutBankDetailDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("PayoutBankDetailHandler")
public class PayoutBankDetailHandler  implements ServiceRequestHandlerInterface {
	static Logger log = Logger.getLogger(ProcUserProfileHandler.class.getName());
	@Autowired
	private UautDAO uautDAO;
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("payout bank detail handler: Create Auth Object started");
		PayoutBankDetailDTO bene_instr_dto = (PayoutBankDetailDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		authorizeMessageVO.setFmtUserId(bene_instr_dto.getFmt_user_id());
		authorizeMessageVO.setDeviceId(bene_instr_dto.getDevice_id());
		authorizeMessageVO.setInstnId(bene_instr_dto.getInstn_id());
		authorizeMessageVO.setToken(bene_instr_dto.getToken());
		authorizeMessageVO.setUserId(bene_instr_dto.getUser_id());
		log.info("payout bank detail handler: Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("payout bank detail handler: Validation started");
		PayoutBankDetailDTO bene_instr_dto = (PayoutBankDetailDTO)ioMessage;
		if(bene_instr_dto.getInstn_id() == null || !CommonUtil.validateInput(bene_instr_dto.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(bene_instr_dto.getToken() == null || bene_instr_dto.getToken().length() != TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(bene_instr_dto.getUser_id() == null || !CommonUtil.validateInput(bene_instr_dto.getUser_id(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if(bene_instr_dto.getFmt_user_id() == null || !CommonUtil.validateInput(bene_instr_dto.getFmt_user_id(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.FMT_ID_MANDATORY);
		}
		if(bene_instr_dto.getMerchant_id() != null){
			if( !CommonUtil.validateInput(bene_instr_dto.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
				throw new PortalException(PortalException.MERCHANT_ID_INVALID);
			}
		}
		if(bene_instr_dto.getMerchant_id_list() != null && bene_instr_dto.getMerchant_id_list().size() > TypeConstants.INSTITUTION_LENGTH){
			if(bene_instr_dto.getMerchant_id_list().toString().length() >TypeConstants.MERCHANT_LIST_LENGTH){
				throw new PortalException(PortalException.MERCHANT_LIST_LENGTH);
			}
			for(String str : bene_instr_dto.getMerchant_id_list()){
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
		PayoutBankDetailDTO bene_instr_dto = (PayoutBankDetailDTO)ioMessage;
		uautDAO.getPayoutBankDetail(bene_instr_dto);
		log.info("payout bank detail handler: Validation completed");
		return bene_instr_dto;
	}

}

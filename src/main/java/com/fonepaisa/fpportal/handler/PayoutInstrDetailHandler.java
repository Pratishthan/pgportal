package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BeneInstrDTO;
import com.fonepaisa.fpportal.dto.BulkCreateUsersDTO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("PayoutInstrDetailHandler")
public class PayoutInstrDetailHandler implements ServiceRequestHandlerInterface{
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;
		@Autowired
		private BulkProcessCSVFactory bulkProcessCSV;
		@Autowired
	    AsyncCallerService asyncCaller;		

		static Logger log = Logger.getLogger(PayoutInstrDetailHandler.class.getName());

		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
				throws PortalException {
			log.info("beneficiary instruction detail : Create Auth Object");
			BeneInstrDTO bene_instr_dto = (BeneInstrDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			if(bene_instr_dto.getSign() != null && bene_instr_dto.getSign() != ""){
				//For sign validation
				authorizeMessageVO.setInstnId(bene_instr_dto.getId());
				authorizeMessageVO.setUserId("");
				authorizeMessageVO.setMsgHash(bene_instr_dto.getSign());
				String hashInput=bene_instr_dto.getId()+Constants.HASH_DELIMITER;
				authorizeMessageVO.setHashInput(hashInput);
				log.info("beneficiary instruction detail  :Sign validation");
			}
			else{
				//For token validation 
				authorizeMessageVO.setInstnId(bene_instr_dto.getInstn_id());
				authorizeMessageVO.setUserId(bene_instr_dto.getUser_id());
				authorizeMessageVO.setToken(bene_instr_dto.getToken());
				authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
				String hashInput= bene_instr_dto.getInstn_id()+Constants.HASH_DELIMITER;
				hashInput+=bene_instr_dto.getUser_id();
				authorizeMessageVO.setHashInput(hashInput);
				log.info("beneficiary instruction detail  :Token validation");
			}
			log.info("beneficiary instruction detail  : Create Auth Object completed");
			return authorizeMessageVO;
		}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("beneficiary instruction detail : start validation");
		BeneInstrDTO bene_instr_dto = (BeneInstrDTO) ioMessage;
		if(bene_instr_dto.getMerchant_id() == null ||
				! CommonUtil.validateInput( bene_instr_dto.getFmt_user_id(),TypeConstants.INSTITUTION_LENGTH )){
				throw new PortalException(PortalException.SPECIAL_MERCHID);
		}
		if(bene_instr_dto.getSign() != null && bene_instr_dto.getSign() != ""){
			if(bene_instr_dto.getId() == null ||
					! CommonUtil.validateInput( bene_instr_dto.getId(),TypeConstants.INSTITUTION_LENGTH)){
				throw new PortalException(PortalException.INVALID_PROG_ID);
			}
		}
		else{
			if (bene_instr_dto.getPayment_reference() == null || 
					! CommonUtil.validateInput( bene_instr_dto.getPayment_reference(),TypeConstants.PAYMENT_REF_LENGTH)){
					throw new PortalException(PortalException.PAYMENT_REFERENCE_MANDATORY);
				}
				if (bene_instr_dto.getInstn_id() == null || 
						! CommonUtil.validateInput( bene_instr_dto.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
						throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
				if(bene_instr_dto.getToken() == null || bene_instr_dto.getToken().length() != TypeConstants.TOKEN_LENGTH ){
						throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
				}
				if(bene_instr_dto.getUser_id() == null || 
						! CommonUtil.validateInput( bene_instr_dto.getUser_id(),TypeConstants.USER_ID_LENGTH )){
						throw new PortalException(PortalException.USER_ID_INVALID);
				}
				if(bene_instr_dto.getFmt_user_id() == null || 
						! CommonUtil.validateInput( bene_instr_dto.getFmt_user_id(),TypeConstants.USER_ID_LENGTH )){
						throw new PortalException(PortalException.FMT_ID_MANDATORY);
				}
		}
	log.info("beneficiary instruction detail : end validation");
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
			BeneInstrDTO bene_instr_dto = (BeneInstrDTO) ioMessage;
			log.info("beneficiary instruction detail : start process");
			bene_instr_dto = uautDAO.getBeneInstrOnRefernce(bene_instr_dto);
			log.info("beneficiary instruction detail : end process");
			return bene_instr_dto;
	}
}


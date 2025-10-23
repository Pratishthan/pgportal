package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ConsumerRegDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("ConsumerRegistration")
public class ConsumerRegistration  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;
		
		static Logger log = Logger.getLogger(WalletTranInquiry.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
				throws PortalException {
			log.info("ConsumerRegistatrion : Create Auth Object");
			ConsumerRegDTO consumerRegDTO= (ConsumerRegDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(consumerRegDTO.getInstn_id());
			authorizeMessageVO.setUserId(consumerRegDTO.getLogin_user_id());
			authorizeMessageVO.setToken(consumerRegDTO.getToken());
			authorizeMessageVO.setMsgHash(consumerRegDTO.getMsg_hash());
			String hashInput=consumerRegDTO.getToken()+Constants.HASH_DELIMITER;
			hashInput+=consumerRegDTO.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=consumerRegDTO.getLogin_user_id()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			log.info("Consumer Registatrion : Create Auth Object completed");
			return authorizeMessageVO;
		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			
			ConsumerRegDTO consumerRegDTO= (ConsumerRegDTO)ioMessage;
			
			consumerRegDTO.setVer("1.0");
			if (consumerRegDTO.getToken() == null){
				consumerRegDTO.setToken("");
			}
			if (consumerRegDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			} 
			//TODO might have to change based on the discussion
			if (consumerRegDTO.getMsg_hash() == null || consumerRegDTO.getMsg_hash().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (consumerRegDTO.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (consumerRegDTO.getInstn_id() == null || consumerRegDTO.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (consumerRegDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (consumerRegDTO.getLogin_user_id() == null ){
				consumerRegDTO.setLogin_user_id("");
			}
			if (consumerRegDTO.getLogin_user_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			
			if (consumerRegDTO.getDate() == null || consumerRegDTO.getDate().trim().isEmpty()){
				throw new PortalException(PortalException.DATE_MANDATORY);
			}
			if (consumerRegDTO.getDate().length()>TypeConstants.DATE_LENGTH){
				throw new PortalException(PortalException.DATE_LENGTH_INVALID);
			}
			if (consumerRegDTO.getTime() == null || consumerRegDTO.getTime().trim().isEmpty() ){
				throw new PortalException(PortalException.TIME_MANDATORY);
			}
			if (consumerRegDTO.getTime().length()>TypeConstants.TIME_LENGTH){
				throw new PortalException(PortalException.TIME_LENGTH_INVALID);
			}
			
			if (consumerRegDTO.getFmt_user_id_TBC() == null || consumerRegDTO.getFmt_user_id_TBC().trim().isEmpty()){
				throw new PortalException(PortalException.FMT_ID_TBC_MANDATORY);
			}
			if (consumerRegDTO.getMobile_no_TBC() == null || consumerRegDTO.getMobile_no_TBC().trim().isEmpty()){
				throw new PortalException(PortalException.MOBILE_NO_TBC_MANDATORY);
			}
			if (consumerRegDTO.getMobile_no_TBC().length()>TypeConstants.MOBILE_NO_LENGTH){
				throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			}
			if (consumerRegDTO.getEmail_TBC() == null || consumerRegDTO.getEmail_TBC().trim().isEmpty() ){
				throw new PortalException(PortalException.EMAIL_INVALID);
			}
			if (consumerRegDTO.getWallet_fmt_id_TBC() == null || consumerRegDTO.getWallet_fmt_id_TBC().trim().isEmpty() ){
				consumerRegDTO.setWallet_fmt_id_TBC(consumerRegDTO.getFmt_user_id_TBC());
			}
			
		}

		@Override
		public Object process(Object ioMessage) throws PortalException {
			log.info("ConsumerRegistatrion : start process");
			
			/*Prepare Process Payment Message and make AATMA Request*/
			ConsumerRegDTO CGRDTO = (ConsumerRegDTO)ioMessage;
			aatmaRequestsUtil.ConsumerReg(CGRDTO, uautDAO);
			CGRDTO.setPassword_TBC("");
			log.info("Consumer Registatrion : completed process");
			return CGRDTO;
		}

	}


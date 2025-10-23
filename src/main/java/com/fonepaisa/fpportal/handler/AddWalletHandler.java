package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.AddWalletDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("AddWalletHandler")
public class AddWalletHandler  implements ServiceRequestHandlerInterface {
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
			log.info("add wallet : Create Auth Object");
			AddWalletDTO addWalReq= (AddWalletDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(addWalReq.getInstn_id());
			authorizeMessageVO.setUserId(addWalReq.getUser_id());
			authorizeMessageVO.setToken(addWalReq.getToken());
			authorizeMessageVO.setMsgHash(addWalReq.getMsg_hash());
			String hashInput=addWalReq.getId()+Constants.HASH_DELIMITER;
			hashInput+=addWalReq.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=addWalReq.getWallet_fmt_id()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			log.info("Consumer Registatrion : Create Auth Object completed");
			return authorizeMessageVO;
		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			
			AddWalletDTO addWalReq= (AddWalletDTO)ioMessage;
			
			if (addWalReq.getToken() == null || addWalReq.getToken().trim().isEmpty()){
				if (addWalReq.getMsg_hash() == null || addWalReq.getMsg_hash().trim().isEmpty()){
					throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
				}
				if (addWalReq.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
					throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
				}
				if (addWalReq.getId() == null || addWalReq.getId().trim().isEmpty()){
					throw new PortalException(PortalException.INSTN_ID_MANDATORY);
				}
				if (addWalReq.getId().length()>TypeConstants.INSTITUTION_LENGTH){
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
			}
			else if(addWalReq.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			} 
			if (addWalReq.getInstn_id() == null || addWalReq.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (addWalReq.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (addWalReq.getUser_id() == null ){
				addWalReq.setUser_id("");
			}
			if (addWalReq.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if (addWalReq.getDevice_type() == null ){
				addWalReq.setDevice_type("");
			}
			if (addWalReq.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
				throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
			}
			if (addWalReq.getDevice_id() == null ){
				addWalReq.setDevice_id("");
			}
			if (addWalReq.getDevice_id().length()> TypeConstants.DEVICE_ID_LENGTH){
				throw new PortalException(PortalException.DEVICE_ID_INVALID);
			}
			if(!uautDAO.isOperations(addWalReq.getInstn_id())){
				addWalReq.setWallet_inst_id(addWalReq.getInstn_id());
			}
			if (addWalReq.getWallet_inst_id() == null || addWalReq.getWallet_inst_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (addWalReq.getWallet_inst_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}

		@Override
		public Object process(Object ioMessage) throws PortalException {
			log.info("add wallet : start process");
			
			/*Prepare Process Payment Message and make AATMA Request*/
			AddWalletDTO addWalReq= (AddWalletDTO)ioMessage;
			aatmaRequestsUtil.addWallet(addWalReq, uautDAO);
			log.info("add wallet : completed process");
			return addWalReq;
		}

	}


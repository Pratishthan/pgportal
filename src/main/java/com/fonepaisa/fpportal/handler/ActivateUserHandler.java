package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("activateUser")
public class ActivateUserHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(ActivateUserHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("PendingPaymentInquire : Create Auth Object");
		ActivateUserVO activateDTO= (ActivateUserVO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(activateDTO.getInstnId());
		authorizeMessageVO.setUserId(activateDTO.getUserId());
		authorizeMessageVO.setToken(activateDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		
		String hashInput=activateDTO.getTxnType()+Constants.HASH_DELIMITER;
		hashInput+=activateDTO.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=activateDTO.getFmtUserId()+Constants.HASH_DELIMITER;
		hashInput+=activateDTO.getActInstnId();
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("TransactionInquire : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Activate user : start validation");

		ActivateUserVO activateDTO= (ActivateUserVO)ioMessage;

		/*if (activateDTO.getPaymentReference() == null || activateDTO.getPaymentReference().trim().isEmpty()){
				if (activateDTO.getShortPaymentReference() == null || activateDTO.getShortPaymentReference().trim().isEmpty()){
					throw new PortalException(PortalException.REFERENCE_FOR_INQUIRE_NOT_PROVIDED);
				}
			}
		Validate msg type
		Validate date
		Validate time */
		activateDTO.setResponseCode("");
		activateDTO.setResponseMsg("");
		log.info("PendingPaymentInquire : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Transaction Inquire : start process");
		
		/*Prepare Process Payment Message and make AATMA Request*/
		ActivateUserVO activateUser = (ActivateUserVO)ioMessage;
		activateUser.setTxnType(AATMAConstants.ACTIVATE_USER_TXN);
		log.info(activateUser.toString());
		aatmaRequestsUtil.processActivateUser(activateUser, uautDAO);
		log.info("Transaction Inquire : completed process");
		return activateUser;

	}

}

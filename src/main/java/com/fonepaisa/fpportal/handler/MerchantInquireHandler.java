package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.MerchantInquirePayments;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.core.PropertyFile;
import com.fonepaisa.portal.exception.PortalException;
@Service("merchantInquire")
public class MerchantInquireHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(MerchantInquireHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("MerchantInquirePayments : Create Auth Object");
		MerchantInquirePayments inquire = (MerchantInquirePayments)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(inquire.getInstn_id());
		authorizeMessageVO.setUserId(inquire.getUser_id());
		authorizeMessageVO.setToken(inquire.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		
		String hashInput=inquire.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=inquire.getFmt_user_id();
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("MerchantInquirePayments : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("MerchantInquirePayments : validation required");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Transaction Inquire : start process");
		
		/*Prepare Process Payment Message and make AATMA Request*/
		MerchantInquirePayments inquireDTO = (MerchantInquirePayments)ioMessage;
		aatmaRequestsUtil.processTranInquire(inquireDTO, uautDAO);
		if(inquireDTO.getStatus()=='F'){
        	uautDAO.fetchFailDetail(inquireDTO);
        }
        if(inquireDTO.getStatus()=='C'){
        	uautDAO.fetchCardHolderName(inquireDTO);
        }
		log.info("Transaction Inquire : completed process");
		return inquireDTO;
	}

}

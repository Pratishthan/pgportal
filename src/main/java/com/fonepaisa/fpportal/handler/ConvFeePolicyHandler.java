package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchConvFeePolDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("convFeePolicy")
public class ConvFeePolicyHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	static Logger log = Logger.getLogger(ConvFeePolicyHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("fetch conv fee : Create Auth Object");
		FetchConvFeePolDTO merch = (FetchConvFeePolDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(merch.getInstnId());
		authorizeMessageVO.setUserId(merch.getUserId());
		authorizeMessageVO.setToken(merch.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		
		String hashInput=merch.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=merch.getFmtUserId();
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("fetch conv fee: Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("fetch conv fee : validation required");
		FetchConvFeePolDTO merch = (FetchConvFeePolDTO)ioMessage;
		if(merch.getSearchType() == 'N')
		if(merch.getMerchantId()==""||merch.getMerchantId()==null || merch.getMerchantId().length()>32|| merch.getMerchantId().contains("%") || merch.getMerchantId().contains("_")){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		else if(merch.getSearchType() == 'I')
			if(merch.getMerchantName() ==""||merch.getMerchantName()==null || merch.getMerchantName().length()>32 || merch.getMerchantName().contains("%")||merch.getMerchantName().contains("_")){
				
				throw new PortalException(PortalException.MERCHANT_NAME_INVALID);
			}
		if(merch.getMerchantName() != null && (merch.getMerchantName().contains("%") || merch.getMerchantName().contains("_"))){
			System.out.println(merch.getMerchantName());
			throw new PortalException(PortalException.MERCHANT_NAME_INVALID);
		}
		if(merch.getMerchantId() != null && (merch.getMerchantId().contains("%") || merch.getMerchantId().contains("_"))){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("fetch conv fee : start process");
		
		/*Prepare Message and make AATMA Request*/
		FetchConvFeePolDTO merch = (FetchConvFeePolDTO)ioMessage;
		merch = uautDAO.fetchConvFeePolicy(merch, uautDAO);
		log.info("Get Merchant Info : completed process");
		return merch;
	}

}

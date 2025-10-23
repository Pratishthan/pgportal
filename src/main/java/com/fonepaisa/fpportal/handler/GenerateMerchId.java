package com.fonepaisa.fpportal.handler;


import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.GenerateMerchIdDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("generateMerchId")
public class GenerateMerchId implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(GenerateMerchId.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("generate merch ID : Create Auth Object");
		GenerateMerchIdDTO genMerchDTO= (GenerateMerchIdDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(genMerchDTO.getInstn_id());
		authorizeMessageVO.setUserId(genMerchDTO.getUser_id());
		authorizeMessageVO.setToken(genMerchDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=genMerchDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=genMerchDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=genMerchDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("generate merch ID : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("generate merch ID: start validation");

		GenerateMerchIdDTO genMerchDTO= (GenerateMerchIdDTO)ioMessage;
		log.info("generate merch ID : start validation__ " + genMerchDTO.toString());

		if (genMerchDTO.getToken() == null){
			genMerchDTO.setToken("");
		}
		if (genMerchDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (genMerchDTO.getInstn_id() == null || genMerchDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (genMerchDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (genMerchDTO.getUser_id() == null ){
			genMerchDTO.setUser_id("");
		}
		if (genMerchDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		genMerchDTO.setRespCode("");
		genMerchDTO.setRespMsg("");
		log.info("generate merch ID : completed validation"+genMerchDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("generate merch ID: start process"+ioMessage);
		GenerateMerchIdDTO genMerchDTO = (GenerateMerchIdDTO)ioMessage;		
		try{
			genMerchDTO = uautDAO.generateMerchantId(genMerchDTO, uautDAO);
		}catch(Exception e){
			e.printStackTrace();
		}
		log.info("generate merch ID : completed process"+genMerchDTO);
		return genMerchDTO;
	}
}

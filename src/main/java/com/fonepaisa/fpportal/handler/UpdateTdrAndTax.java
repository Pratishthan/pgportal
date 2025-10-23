package com.fonepaisa.fpportal.handler;


import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.UpdateTDRandTaxDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("UpdateTdrAndTax")
public class UpdateTdrAndTax implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(UpdateTdrAndTax.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("UpdateTdrAndTax : Create Auth Object");
		UpdateTDRandTaxDTO updateTandTDTO= (UpdateTDRandTaxDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(updateTandTDTO.getInstn_id());
		authorizeMessageVO.setUserId(updateTandTDTO.getUser_id());
		authorizeMessageVO.setToken(updateTandTDTO.getToken());
		authorizeMessageVO.setDeviceType(updateTandTDTO.getDevice_type());
		String hashInput=updateTandTDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=updateTandTDTO.getUser_id();
		authorizeMessageVO.setHashInput(hashInput);
		log.info("UpdateTdrAndTax : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("UpdateTdrAndTax : start validation");

		UpdateTDRandTaxDTO updateTandTDTO= (UpdateTDRandTaxDTO)ioMessage;
		log.info("UpdateTdrAndTax : start validation__ " + updateTandTDTO.toString());

		if (updateTandTDTO.getToken() == null){
			updateTandTDTO.setToken("");
		}
		if (updateTandTDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (updateTandTDTO.getInstn_id() == null || updateTandTDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (updateTandTDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(!uautDAO.isOperations(updateTandTDTO.getInstn_id())){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (updateTandTDTO.getUser_id() == null ){
			updateTandTDTO.setUser_id("");
		}
		if (updateTandTDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		String stan = uautDAO.getStan();
		String RRN=CommonUtil.getRRN(date,time,stan);
		updateTandTDTO.setStan(stan);
		updateTandTDTO.setRrn(RRN);
		log.info("UpdateTdrAndTax : completed validation"+updateTandTDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("UpdateTdrAndTax : Process started");
		UpdateTDRandTaxDTO updateTandTDTO= (UpdateTDRandTaxDTO)ioMessage;
		return aatmaRequestsUtil.updateTDR(updateTandTDTO, uautDAO);
	}
}

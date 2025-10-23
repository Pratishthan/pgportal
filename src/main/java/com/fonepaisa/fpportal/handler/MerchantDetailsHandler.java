package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.MerchantDetailsDTO;
import com.fonepaisa.fpportal.dto.MerchantInquirePayments;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

@Service("merchantDetails")
public class MerchantDetailsHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(MerchantDetailsHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("Get MerchantDetails : Create Auth Object");
		MerchantDetailsDTO merch = (MerchantDetailsDTO)ioMessage;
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
		log.info("Get MerchantDetails : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Get MerchantDetails : validation required");
		MerchantDetailsDTO merchDet = (MerchantDetailsDTO)ioMessage;
		JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		merchDet.setDate(date);
		merchDet.setTime(time);
		merchDet.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
		merchDet.setRrn(CommonUtil.getRRN(merchDet.getDate(), merchDet.getTime(), merchDet.getStan()));
		ioMessage = merchDet;
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Get merchant details : start process");
		/*Prepare Message and make AATMA Request*/
		MerchantDetailsDTO merchDet = (MerchantDetailsDTO)ioMessage;
		//aatmaRequestsUtil.processMerchantDetails(merchDet, uautDAO);
		uautDAO.fetchStores(merchDet, uautDAO);
		uautDAO.fetchMerchantDetails(merchDet, uautDAO);
		log.info("Get Merchant Details : completed process");
		return merchDet;
	}

}

package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkPromoInDTO;
import com.fonepaisa.fpportal.dto.BulkUploadDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("bulkPromoIn")
public class BulkPromoIn implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(BulkPromoIn.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("BulkPromoIn : Create Auth Object");
		BulkPromoInDTO bulkPromo= (BulkPromoInDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(bulkPromo.getInstnId());
		authorizeMessageVO.setUserId(bulkPromo.getUserId());
		authorizeMessageVO.setToken(bulkPromo.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		
		String hashInput=bulkPromo.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=bulkPromo.getUserId();
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("BulkPromoIn : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("BulkUpload : No validation required");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		JSONObject jObj = new JSONObject();
		try {
			jObj.put("valid", new Boolean(true));
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return jObj;
	}

}

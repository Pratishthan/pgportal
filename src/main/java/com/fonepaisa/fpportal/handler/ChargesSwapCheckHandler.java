package com.fonepaisa.fpportal.handler;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ChargesSwapCheckDTO;
import com.fonepaisa.fpportal.entity.Mof;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.IEC;
import com.fonepaisa.portal.exception.PortalException;


@Service("ChargesSwapCheckHandler")
public class ChargesSwapCheckHandler implements ServiceRequestHandlerInterface {

	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(ChargesSwapCheckHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("ChargesSwapCheckHandler : Create Auth Object");
		ChargesSwapCheckDTO apiDTO= (ChargesSwapCheckDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(apiDTO.getInstnId());
		authorizeMessageVO.setUserId(apiDTO.getUserId());
		authorizeMessageVO.setToken(apiDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=apiDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=apiDTO.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=apiDTO.getUserId();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("ChargesSwapCheckHandler : Create Auth Object completed");
		return authorizeMessageVO;
	
		
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		
		log.info("inside validate method");
		log.info("ChargesSwapCheckHandler : start validation");

		ChargesSwapCheckDTO apiDTO= (ChargesSwapCheckDTO)ioMessage;
		log.info("ChargesSwapCheckHandler : start validation__ " + apiDTO.toString());

		if (apiDTO.getToken() == null){
			apiDTO.setToken("");
		}
		if (apiDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (apiDTO.getInstnId() == null || apiDTO.getInstnId().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (apiDTO.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (apiDTO.getUserId() == null ){
			apiDTO.setUserId("");;
		}
		if (apiDTO.getUserId().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		apiDTO.setRespCode("");
		apiDTO.setRespMsg("");
		log.info("ChargesSwapCheckHandler : completed validation"+apiDTO);
	
		
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("ChargesSwapCheckHandler : start process"+ioMessage);
		ChargesSwapCheckDTO apiDTO= (ChargesSwapCheckDTO)ioMessage;
		List<IEC> iecRecs = uautDAO.fetchIEC(apiDTO.getMerch_id());
			if(iecRecs != null && iecRecs.size()>0){
				log.info("Only one swap allowed in a day");
				throw new PortalException(PortalException.SWAP_DONE_TODAY);	
                
			}else{
				log.info("You can swap now.Checking if it is linked to multiple merchants");
			    List<Object[]> activeChargeCode = uautDAO.fetchActiveChargeCode(apiDTO.getMerch_id());
			    if(activeChargeCode.size()>1)
			    throw new PortalException(PortalException.MORE_THAN_ONE_ACTIVE_CHARGE_CODE);	
				log.info("value:"+activeChargeCode.toString());
				String chargeCode = (String) activeChargeCode.get(0)[1];
				String eventId    = (String) activeChargeCode.get(0)[0];
			 	if(eventId.equals("CONVFEE") || eventId.equals("TDR")){
				log.info("chargeCode:"+chargeCode);
				log.info("eventId:"+eventId);
				apiDTO.setChargeType(eventId);
				 List count=uautDAO.chkLinkedMerchantToChargeCode(chargeCode);	
				    List<Mof> mofRes=uautDAO.getFormIdAndModCount(apiDTO.getMerch_id());
				    log.info("----"+mofRes.size());
				    if(mofRes.size()>0){
				    log.info(mofRes.get(0).getForm_id());
				    log.info(mofRes.get(0).getMod_count());
					apiDTO.setFormId(mofRes.get(0).getForm_id());
				    apiDTO.setModCount(mofRes.get(0).getMod_count());
				    }
				    if(count.size()>1)
				    throw new PortalException(PortalException.MORE_THAN_ONE_LINKED_MERCHANT); 
					apiDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
					apiDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
			 	}else{
			 		throw new PortalException(PortalException.INVALID_SWAP_DATA);
			 	}
			  
			}
		log.info("ChargesSwapCheckHandler : completed process"+apiDTO);
		return apiDTO;
	}

}

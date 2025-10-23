package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.dto.common.AttemptData;
import com.fonepaisa.portal.dto.common.AttemptDetailDTO;
import com.fonepaisa.fpportal.dto.BinDetailDTO;
import com.fonepaisa.fpportal.dto.ContactFeedbackDTO;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("attemptDetailHandler")
public class AttemptDetailHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	@Autowired
	UIService uiService;
	static Logger log = Logger.getLogger(AttemptDetailHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("AttemptDetailHandler: Create Auth Object");
		AttemptDetailDTO request = (AttemptDetailDTO)ioMessage;
        AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
        authorizeMessageVO.setInstnId(request.getInstn_id());
        authorizeMessageVO.setUserId(request.getUser_id());
        authorizeMessageVO.setToken(request.getToken());
        authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
        log.info("AttemptDetailHandler : Create Auth Object completed");
        return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("AttemptDetailHandler: Create Auth Object");
		AttemptDetailDTO request = (AttemptDetailDTO)ioMessage;
		if(request.getInstn_id() == null || ! CommonUtil.validateInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH )){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(request.getUser_id() == null || ! CommonUtil.validateInput(request.getUser_id(),TypeConstants.USER_ID_LENGTH )){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if( request.getFmt_user_id() == null || ! CommonUtil.validateInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH )){
			throw new PortalException(PortalException.FMT_ID_MANDATORY);
		}
		if(request.getToken() == null ||   request.getToken().length() != TypeConstants.TOKEN_LENGTH ){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(request.getReference() == null || ! CommonUtil.validateInput(request.getReference(),TypeConstants.PAYMENT_REF_LENGTH )){
			//throw new PortalException(PortalException.);
		}
		log.info("AttemptDetailHandler : Create Auth Object completed");
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
			log.info("AttemptDetailHandler: process started"+ioMessage);
			AttemptDetailDTO request = (AttemptDetailDTO)ioMessage;
			uautDAO.fetchAttemptDetail(request);
			uautDAO.fetchReferenceOriginator(request);
			if(request.getMerchant_id() != null){
				request.setMerchant_name(uautDAO.getInstnName(request.getMerchant_id()));
				request.setStore_name(uautDAO.getStoreName(request.getStore_id(),request.getMerchant_id()));
			}
			if(request.getAttempts_data() != null){
				for(AttemptData attempt_data:request.getAttempts_data()){
					if(attempt_data.getInstrument_detail() != null && attempt_data.getPayment_type() != null)
					if(attempt_data.getPayment_type().matches("CC|DC|EM|AM") &&  attempt_data.getInstrument_detail().length() > 6){
						BinDetailDTO binDetailDTO = new BinDetailDTO();
						binDetailDTO.setBin(attempt_data.getInstrument_detail().substring(0,6));
						binDetailDTO = uautDAO.fetch_bin_detail(binDetailDTO,request.getReference());//binDetailDTO
						attempt_data.setBank(binDetailDTO.getBank());
						attempt_data.setBrand(binDetailDTO.getBrand());
						attempt_data.setCard_type(binDetailDTO.getCard_type());
						attempt_data.setCard_holder_name(binDetailDTO.getCard_holder_name());
						attempt_data.setInternational(binDetailDTO.getInternational());
						attempt_data.setType(binDetailDTO.getType());
					}
				}
			}
			log.info("AttemptDetailHandler : process completed"+request);
			return request;
	}
}

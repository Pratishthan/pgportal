package com.fonepaisa.fpportal.handler;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.CalcTdrDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("calcTDRHandler")
public class CalcTDRHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(CalcTDRHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)throws PortalException {
		log.info("calcTDRHandler : Create Auth Object");
		CalcTdrDTO request = (CalcTdrDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(request.getInstn_id());
		authorizeMessageVO.setUserId(request.getUser_id());
		authorizeMessageVO.setToken(request.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput= request.getInstn_id() + Constants.HASH_DELIMITER;
		hashInput += request.getUser_id() + Constants.HASH_DELIMITER;
		hashInput += request.getFmt_user_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		request.setHash_input(hashInput);
		log.info("calcTDRHandler : Create Auth Object completed");
		return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("calcTDRHandler : validation started");
		CalcTdrDTO request = (CalcTdrDTO)ioMessage;
		if(request.getInstn_id() == null || request.getInstn_id().trim().isEmpty()||request.getInstn_id().length() >TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if(!uautDAO.isOperations(request.getInstn_id())){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		} 
		if(request.getPayout_date() == null || request.getPayout_date().trim().isEmpty() || request.getPayout_date().length() != TypeConstants.DATESIZE_WITHOUT_TIMESTAMP){
			throw new PortalException(PortalException.INVALID_PAYOUT_DATE);
		}
		DateFormat formatter = new SimpleDateFormat(Constants.CALC_TDR_DF); 
		formatter.setLenient(false);  
		try {
			Date date= formatter.parse(request.getPayout_date());
		}catch (ParseException e) {
			log.info(e.getMessage());
			throw new PortalException(PortalException.INVALID_PAYOUT_DATE);
		} 
		if(!(request.getIncl_already_calc().equals(Constants.YES) || request.getIncl_already_calc().equals(Constants.NO))){
			throw new PortalException(PortalException.MAND_ALREADY_CALC);
		}
		if(request.getMerchant_list() != null && !request.getMerchant_list().trim().isEmpty()){
			String str1 = request.getMerchant_list().toString();
			if(str1.length() > TypeConstants.MERCHANT_LIST_LENGTH){
				throw new PortalException(PortalException.MERCHANT_LIST_LENGTH);
			}
			String[] str = request.getMerchant_list().split(Pattern.quote(","));
			for(int i=0;i<str.length;i++){
				if(str[i] == null || ! CommonUtil.validateInput(str[i],TypeConstants.INSTITUTION_LENGTH)){
					throw 	new PortalException(PortalException.INVALID_MERCHANT_ID_LIST);
				}
			}
		}
		log.info("calcTDRHandler : validation completed");
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("calcTDRHandler : process started");
		CalcTdrDTO request = (CalcTdrDTO)ioMessage;
		aatmaRequestsUtil.processCalcTDR(request, uautDAO);
		log.info("calcTDRHandler : process complered");
		return request;
	}

}

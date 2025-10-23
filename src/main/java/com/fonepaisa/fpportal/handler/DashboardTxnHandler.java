package com.fonepaisa.fpportal.handler;

import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.DashOverviewDTO;
import com.fonepaisa.fpportal.dto.DashboardTranDTO;
import com.fonepaisa.fpportal.dto.DashboardTxnDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("dashboardTxnHandler")
public class DashboardTxnHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(DashboardTxnHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("dashboardTxnHandler : Create Auth Object");
		DashboardTranDTO apiDTO= (DashboardTranDTO)ioMessage;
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
		log.info("dashboardHandler : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("dashboardHandler : start validation");

		DashboardTranDTO apiDTO= (DashboardTranDTO)ioMessage;
		log.info("dashboardTxnHandler : start validation__ " + apiDTO.toString());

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
			apiDTO.setUserId("");
		}
		if (apiDTO.getUserId().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		apiDTO.setRespCode("");
		apiDTO.setRespMsg("");
		log.info("dashboardHandler : completed validation"+apiDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("dashboardHandler : start process"+ioMessage);
		DashboardTranDTO apiDTO = (DashboardTranDTO)ioMessage;
		if(apiDTO.getClass_type() != null && apiDTO.getClass_type().equals(new String("FP"))){
			log.info("starting fetch for fpoper");
			java.util.Date date = uautDAO.getDBDate();
			java.util.Date to_date = new java.util.Date(date.getTime() + (1000 * 60 * 60 * 24));
			SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
			String to_date_f = sdf.format(to_date);
			Calendar calendar = new GregorianCalendar();
			String till_today = sdf.format(calendar.getTime());
			uautDAO.fetchDashSuccessTxns(apiDTO, till_today, to_date_f, "TODAY", "('S')");
			uautDAO.fetchDashSuccessTxnsfromdwh(apiDTO);
			log.info("ending fetch for fpoper");
			}
			else{
				uautDAO.fetchDashTxnsWrapper(apiDTO);
			}
		apiDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
		apiDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
		log.info("dashboardHandler : completed process"+apiDTO);
		return apiDTO;
	}
}

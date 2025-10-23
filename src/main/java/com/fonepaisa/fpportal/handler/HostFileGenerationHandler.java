package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.GenerateHostfileDTO;
import com.fonepaisa.fpportal.dto.ProcUserProfileDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.HolidayTable;
import com.fonepaisa.portal.exception.PortalException;
import com.ibm.icu.text.SimpleDateFormat;

@Service("hostFIleGeneration")
public class HostFileGenerationHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(HostFileGenerationHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("hostFIleGeneration : Create Auth Object");
		GenerateHostfileDTO genHost= (GenerateHostfileDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(genHost.getInstn_id());
		authorizeMessageVO.setUserId(genHost.getUser_id());
		authorizeMessageVO.setToken(genHost.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		String hashInput=genHost.getToken()+Constants.HASH_DELIMITER;
		hashInput+=genHost.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=genHost.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("hostFIleGeneration : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("hostFIleGeneration : start validation");

		GenerateHostfileDTO genHost= (GenerateHostfileDTO)ioMessage;
		log.info("hostFIleGeneration : start validation__ " + genHost.toString());
		if (genHost.getToken() == null){
			genHost.setToken("");
		}
		if (genHost.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (genHost.getInstn_id() == null || genHost.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (genHost.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (genHost.getUser_id() == null ){
			genHost.setUser_id("");
		}
		if (genHost.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		SimpleDateFormat cDateFor = new SimpleDateFormat(Constants.DB_DATE_FORMAT);
		if (genHost.getFrom_date() != null && !genHost.getFrom_date().trim().isEmpty()){
			if(genHost.getFrom_date().length()!=10){
				throw new PortalException(PortalException.FROM_DATE_INVALID);
			}
			try {
				SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
				Date date = sdf.parse(genHost.getFrom_date());
				date      = CommonUtil.setDateStart(date);
				genHost.setFrom_date(cDateFor.format(date));
			} catch (ParseException e) {
				e.printStackTrace();
				throw new PortalException(PortalException.FROM_DATE_INVALID);
			}
		}else{
			genHost.setFrom_date("");
		}
		if (genHost.getTo_date() != null && !genHost.getTo_date().trim().isEmpty()){
			if(genHost.getTo_date().length()!=10){
				throw new PortalException(PortalException.TO_DATE_INVALID);
			}
			try {
				SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
				Date date = sdf.parse(genHost.getTo_date());
				date      = CommonUtil.setDateEnd(date);
				genHost.setTo_date(cDateFor.format(date));
			} catch (ParseException e) {
				e.printStackTrace();
				throw new PortalException(PortalException.TO_DATE_INVALID);
			}
		}else{
			genHost.setTo_date("");
		}
		if(!genHost.getInstn_id().equals(Constants.DEFAULT_OPERATIONS_ID)) {
			try {
				log.debug("not fpoper so no validations required ");
				java.util.Date curDate =  uautDAO.getDBDate();
				Calendar cal = Calendar.getInstance();
				cal.setTime(curDate);
				HolidayTable holidayData = uautDAO.fetchHolidayStr(Constants.PAYOUT_ENTITY_TYPE,Constants.FONEPAISA,
						cal.get(Calendar.YEAR));
				log.debug("holiday str found"+holidayData.getHol_str());
				if(CommonUtil.checkIfDateIsHoliday(holidayData,curDate)) {
					throw new PortalException(PortalException.HOLIDAY_AND_SERVICE_NA);	
				}else{
					log.debug("not a holiday so going ahead");
				}
				
			}catch(PortalException e) {
				if(e.getMessage().equals(PortalException.HOLIDAY_AND_SERVICE_NA)) {
					throw e;
				}else{
					log.error(LoggerUtil.getStackTrace(e));
				}
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
		}else {
			log.debug("fp oper so no validations required ");
		}
		
		genHost.setResponse_code("");
		genHost.setResponse_display_message("");;
		log.info("hostFIleGeneration : completed validation"+genHost);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("hostFIleGeneration : start process"+ioMessage);
		GenerateHostfileDTO genHost= (GenerateHostfileDTO)ioMessage;		
		aatmaRequestsUtil.generateHostFile(genHost, uautDAO);
		log.info("hostFIleGeneration : completed process"+genHost);
		return genHost;
	}
}

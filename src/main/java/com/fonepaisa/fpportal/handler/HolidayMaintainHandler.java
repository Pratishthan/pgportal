package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.HolidayMaintainDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.HolidayTable;
import com.fonepaisa.portal.exception.PortalException;
@Service("HolidayMaintainHandler")
public class HolidayMaintainHandler implements ServiceRequestHandlerInterface {
    @Autowired
    private UautDAO uautDAO;
    @Autowired
    private DBHelperDAO dbHelperDAO;
    @Autowired
    private ServiceRequestHandler serviceRequestHandler;
    @Autowired
    private AATMARequestsUtil aatmaRequestsUtil;
	static Logger log = Logger.getLogger(CreateTenderHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("Holiday maintainance Handler: Create Auth Object"+ioMessage);
		HolidayMaintainDTO request = (HolidayMaintainDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		if(request.getSign()!=null && !request.getSign().trim().isEmpty()){
			log.info("Inquire funds request has signb so creating different auth object");		
			String hashInput=request.getId()+Constants.HASH_DELIMITER;
			hashInput+=request.getMerchant_id()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			authorizeMessageVO.setInstnId(request.getId());
			authorizeMessageVO.setMsgHash(request.getSign());
		}else{
			authorizeMessageVO.setInstnId(request.getInstn_id());
			authorizeMessageVO.setUserId(request.getUser_id());
			authorizeMessageVO.setFmtUserId(request.getFmt_user_id());
			authorizeMessageVO.setToken(request.getToken());
		}
		log.info("Holiday maintainance Handler : End Auth Object"+authorizeMessageVO);
		return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Holiday maintainance Handler : start validation"+ioMessage);
		HolidayMaintainDTO request = (HolidayMaintainDTO)ioMessage;
		if(request.getToken()== null || request.getToken().trim().isEmpty()){
			if (request.getSign()== null || request.getSign().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (request.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (request.getId() == null || request.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (request.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (request.getMerchant_id() == null || request.getMerchant_id().trim().isEmpty()){
				throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
			}
			if (request.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.MERCHANT_ID_INVALID);
			}
			request.setInstn_id(request.getMerchant_id());
		}else{
			if (request.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (request.getInstn_id() == null || request.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
			}
			if (request.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (request.getUser_id() == null ){
				request.setUser_id("");
			}
			if (request.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if((request.getMerchant_id() == null || request.getMerchant_id().trim().isEmpty()) && !uautDAO.isOperations(request.getInstn_id())){
				request.setMerchant_id(request.getInstn_id());
			}
		}
		if(request.getId() == null || request.getId().trim().isEmpty()){
			request.setId(request.getInstn_id());
		}
		if(request.getInstn_id() != null && !uautDAO.isOperations(request.getInstn_id())){
			 request.setMerchant_id(request.getInstn_id());
		}else if(request.getMerchant_id() == null || request.getMerchant_id().trim().isEmpty()){
			request.setMerchant_id(null);
		}
		if(request.getEntity_type() == null || !CommonUtil.validateInput(request.getEntity_type(),TypeConstants.ENTITY_TYPE_LENGTH)){
			throw new PortalException(PortalException.INVALID_ENTITY_TYPE);
		}
		if(request.getOperation_type() == null || !CommonUtil.validateInput(request.getOperation_type().toString(),TypeConstants.STATUS_LENGTH)){
			throw new PortalException(PortalException.INVALID_OPERATION_TYPE);
		}
		if(request.getOperation_type() != Constants.FETCH && request.getOperation_type() != Constants.INSERT){
			throw new PortalException(PortalException.INVALID_OPERATION_TYPE);
		}
		if(request.getOperation_type() == Constants.INSERT){
			if(request.getHoliday_str() == null  || request.getHoliday_str().trim().isEmpty() ||request.getHoliday_str().length() != TypeConstants.HOLIDAY_STR_LENGTH){
				throw new PortalException(PortalException.INVALID_HOLIDAY_STRING);
			}
		}
		log.info("Holiday maintainance Handler : end validation"+request);
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		HolidayMaintainDTO holiday_maintain = (HolidayMaintainDTO)ioMessage;
		log.info("Holiday maintainance Handler : start process"+holiday_maintain);
		//main processing
		ArrayList<HolidayTable> holiday_table_list = dbHelperDAO.fetch_holiday_calander(holiday_maintain.getEntity_id(),holiday_maintain.getEntity_type(),holiday_maintain.getYear());
		if(holiday_table_list == null||holiday_table_list.size()>1){
			if(holiday_maintain.getOperation_type().equals(Constants.INSERT) && holiday_table_list == null){
				
			}else{
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}
		log.info("HOLIDAY TABLE LIST DATA"+holiday_table_list);
		HolidayTable holiday_table = null;
		if(holiday_table_list != null && holiday_table_list.size() == 1){
			holiday_table = holiday_table_list.get(0);
		}
		if(holiday_maintain.getOperation_type() == Constants.INSERT){
			Date db_date = uautDAO.getDBDate();
			//Insert or update into Holiday table;
			if(holiday_table == null){
				//Insert
				holiday_table = new HolidayTable();
				holiday_table.setEntity_id(holiday_maintain.getEntity_id());
				holiday_table.setEntity_type(holiday_maintain.getEntity_type());
				holiday_table.setYear(holiday_maintain.getYear());
				holiday_table.setHol_str(holiday_maintain.getHoliday_str());
				holiday_table.setRemarks(holiday_maintain.getRemarks());
				holiday_table.setMod_count(0);
				holiday_table.setCreated_at(db_date);
				holiday_table.setCreated_by(holiday_maintain.getInstn_id()+"-"+holiday_maintain.getUser_id());
				uautDAO.insertOrUpdateRecord(holiday_table, AATMAConstants.INSERT);
			} else {
				//Update
				holiday_table.setMod_count(holiday_table.getMod_count()+1);
				holiday_table.setHol_str(holiday_maintain.getHoliday_str());
				holiday_table.setRemarks(holiday_maintain.getRemarks());
				holiday_table.setLast_edited_at(db_date);
				holiday_table.setLast_edited_by(holiday_maintain.getInstn_id()+"-"+holiday_maintain.getUser_id());
				uautDAO.insertOrUpdateRecord(holiday_table, AATMAConstants.UPDATE);
			}
			holiday_maintain.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			holiday_maintain.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}else if(holiday_maintain.getOperation_type() == Constants.FETCH){
			//fetch holiday table;
			if(holiday_table == null){
				throw new PortalException(PortalException.NO_ENTRIES_FOUND);
			}else{
				holiday_maintain.setRemarks(holiday_table.getRemarks());
				holiday_maintain.setHoliday_str(holiday_table.getHol_str());
				holiday_maintain.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				holiday_maintain.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}
		}else{
			throw new PortalException(PortalException.INVALID_OPERATION_TYPE);
		}
		log.info("Holiday maintainance Handler : end process"+holiday_maintain);
		return holiday_maintain;
	}
}

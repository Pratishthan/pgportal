package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CalendarUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.HolidayTable;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.CalendarDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Service
public class CalendarMaintenanceImpl extends FileMaintenanceImpl implements FileMaintenanceInterface{
	static Logger log = Logger.getLogger(CalendarMaintenanceImpl.class.getName());

	private  void commonValidation(PortalSession portalSession, CalendarDTO calendarDto) throws PortalException{
		if(CommonUtil.isSet(calendarDto.getToken())){
			CommonUtil.validateMandatoryInput(calendarDto.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			if (CommonUtil.isSet(calendarDto.getInstn_id())==false){
				throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
			}
			CommonUtil.validateMandatoryInput(calendarDto.getInstn_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(calendarDto.getUser_id(),TypeConstants.USER_ID_LENGTH,PortalException.USER_ID_INVALID);
		
		}else{
			CommonUtil.validateMandatoryInput(calendarDto.getSign(), TypeConstants.MESSAGE_HASH_LENGTH, PortalException.MESSAGE_HASH_INVALID);
			CommonUtil.validateMandatoryInput(calendarDto.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(calendarDto.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.MERCHANT_ID_INVALID);
			calendarDto.setInstn_id(calendarDto.getMerchant_id());
			
			
		}
		if(CommonUtil.isSet(calendarDto.getId())==false){
			calendarDto.setId(calendarDto.getInstn_id());
		}
		
		if (CommonUtil.isSet(calendarDto.getMerchant_id())==false){
			if (PropertyImpl.isOperations(portalSession, calendarDto.getInstn_id())==false){
				calendarDto.setMerchant_id(calendarDto.getInstn_id());
			}
		}
		CommonUtil.validateMandatoryInput(calendarDto.getEntity_type(), TypeConstants.ENTITY_TYPE_LENGTH, PortalException.INVALID_ENTITY_TYPE);
		return;
	}
	@Override
	public String getType() {
		return FileMaintenanceConstants.CALENDAR;
	}
	
	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		CalendarDTO calendarDto = (CalendarDTO)ioMsg;
		this.commonValidation(portalSession, calendarDto);
		CommonUtil.validateMandatoryInput(calendarDto.getCalendar_dtl(), TypeConstants.HOLIDAY_STR_LENGTH, PortalException.INVALID_HOLIDAY_STRING);
		return;
	}

	@Override
	public void validateForAdd(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		CalendarDTO calendarDto = (CalendarDTO)ioMsg;
		this.commonValidation(portalSession, calendarDto);
		CommonUtil.validateMandatoryInput(calendarDto.getCalendar_dtl(), TypeConstants.HOLIDAY_STR_LENGTH, PortalException.INVALID_HOLIDAY_STRING);
		
		return;
	}

	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		CalendarDTO calendarDto = (CalendarDTO)ioMsg;
		this.commonValidation(portalSession, calendarDto);
		return;
	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		CalendarDTO calendarDto = (CalendarDTO)ioMsg;
		ArrayList<HolidayTable> calendarlist = CalendarUtil.fetch_calanders(portalSession, calendarDto.getEntity_id(), calendarDto.getEntity_type(),calendarDto.getYear());
		if (calendarlist != null && calendarlist.size() > 0 ){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		
		Date date= new Date();
		HolidayTable  holiday_table = new HolidayTable();
		holiday_table.setEntity_id(calendarDto.getEntity_id());
		holiday_table.setEntity_type(calendarDto.getEntity_type());
		holiday_table.setYear(calendarDto.getYear());
		holiday_table.setHol_str(calendarDto.getCalendar_dtl());
		holiday_table.setRemarks(calendarDto.getRemarks());
		holiday_table.setMod_count(0);
		holiday_table.setCreated_at(date);
		holiday_table.setCreated_by(CommonUtil.getCurrentUser(calendarDto));
		holiday_table.setLast_edited_at(date);
		holiday_table.setLast_edited_by(CommonUtil.getCurrentUser(calendarDto));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,holiday_table,Constants.INSERT);
		
		return;
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		CalendarDTO calendarDto = (CalendarDTO)ioMsg;
		log.info("HOLT KEY"+calendarDto.getEntity_id()+"-"+calendarDto.getEntity_type()+"-"+calendarDto.getYear());
		ArrayList<HolidayTable> calendarlist = CalendarUtil.fetch_calanders(portalSession, calendarDto.getEntity_id(), calendarDto.getEntity_type(),calendarDto.getYear());
		if (calendarlist == null || calendarlist.size() > 1 ){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		Date date= new Date();
		HolidayTable  holiday_table = calendarlist.get(0);
		holiday_table.setEntity_id(calendarDto.getEntity_id());
		holiday_table.setEntity_type(calendarDto.getEntity_type());
		holiday_table.setYear(calendarDto.getYear());
		holiday_table.setHol_str(calendarDto.getCalendar_dtl());
		holiday_table.setRemarks(calendarDto.getRemarks());
		holiday_table.setMod_count(holiday_table.getMod_count()+1);
		holiday_table.setLast_edited_at(date);
		holiday_table.setLast_edited_by(CommonUtil.getCurrentUser(calendarDto));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,holiday_table,Constants.MODIFY);
		return;
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		CalendarDTO calendarDto = (CalendarDTO)ioMsg;
		ArrayList<HolidayTable> calendarlist = CalendarUtil.fetch_calanders(portalSession, calendarDto.getEntity_id(), calendarDto.getEntity_type(),calendarDto.getYear());
		if (calendarlist == null  ){
			throw new PortalException(PortalException.NO_RECORDS);
		}
		HolidayTable  holiday_table = calendarlist.get(0);
		calendarDto.setRemarks(holiday_table.getRemarks());
		calendarDto.setCalendar_dtl(holiday_table.getHol_str());
		calendarDto.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		calendarDto.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		return;
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO= new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("entity_type");
		entityKeys.add("entity_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(CalendarDTO.class);
		return processMetaVO;
	}
	
}

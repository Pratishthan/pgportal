package com.fonepaisa.portal.impl.inquiry;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.AuditUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.VFT;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.UsersListDTO;
import com.fonepaisa.portal.dto.inquiry.VFTFetchedData;
import com.fonepaisa.portal.dto.inquiry.VFTListDTO;
import com.fonepaisa.portal.dto.process.UserDetailsObj;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class VFTListImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(VFTListImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.VFT;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		VFTListDTO request = (VFTListDTO)ioMsg;
		if(!CommonUtil.isSet(request.getEvent_id())){
			throw new PortalException(PortalException.EVENT_ID_MANDATORY);
		}
		DateFormat formatter = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
		if(CommonUtil.isSet(request.getFrom_date())){
			if(request.getFrom_date().length() != Constants.DATE_TIME_FORMAT.length()){
				throw new PortalException(PortalException.FROM_DATE_INVALID);
			}else{
				try{
					formatter.parse(request.getFrom_date());
				}catch(Exception e){
					log.error(LoggerUtil.getStackTrace(e, portalSession));
					throw new PortalException(PortalException.FROM_DATE_INVALID);
				}
			}
		}
		if(CommonUtil.isSet(request.getEnd_date())){
			if(request.getEnd_date().length() != Constants.DATE_TIME_FORMAT.length()){
				throw new PortalException(PortalException.END_DATE_INVALID);
			}else{
				try{
					formatter.parse(request.getEnd_date());
				}catch(Exception e){
					log.error(LoggerUtil.getStackTrace(e, portalSession));
					throw new PortalException(PortalException.END_DATE_INVALID);
				}
			}
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		VFTListDTO request = (VFTListDTO)ioMsg;
		
		ArrayList<VFT> brlReqs;
		try {
			brlReqs = (ArrayList<VFT>) AuditUtil.vfyList(portalSession,
					request.getCur_user(), request.getSession_id(),request.getEvent_id(), 
					request.getBatch_id(),request.getInstn_id(), request.getUser_id(), 
					 request.getVerify_flag(),	request.getMerchant_id()
					,request.getFrom_date(), request.getEnd_date(), 
					request.getChecked_by_instn_id(), request.getChecked_by());
			request.setRequests(AuditUtil.mapFetchData(brlReqs, portalSession));
		} catch (org.json.simple.parser.ParseException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		VFTListDTO request = (VFTListDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(VFTFetchedData.class);
		metaVo.setMessageClass(VFTListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
	
}

package com.fonepaisa.portal.impl.inquiry;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.BatchRequestLogUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.BRL;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.BRLBlobDataFetchDTO;
import com.fonepaisa.portal.dto.inquiry.BRLFetchData;
import com.fonepaisa.portal.dto.inquiry.BRLListDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountTransfersDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.BatchProcessRequestFactory;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class BRLList extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(BRLList.class.getName());
	@Autowired
	private BatchProcessRequestFactory batchProcessRequestFactory;
	
	@Override
	public String getType() {
		return InquireConstants.BRL;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		BRLListDTO request = (BRLListDTO)ioMsg;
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
		BRLListDTO request = (BRLListDTO)ioMsg;

		ArrayList<BRL> brlReqs;
		try {
			brlReqs = (ArrayList<BRL>) BatchRequestLogUtil.list(portalSession,
					request.getCur_user(), request.getSession_id(),request.getEvent_id(), 
					request.getBatch_id(),request.getInstn_id(), request.getUser_id(), 
					request.getStatus_flag(), request.getVerify_flag(),	request.getMerchant_id()
					,request.getFrom_date(), request.getEnd_date(), request.getChecked_by_instn_id(), 
					request.getChecked_by(),request.getAction_flag(),request.getUpload_flag());
			request.setRequests(BatchRequestLogUtil.mapFetchData(brlReqs,request, portalSession));
			BatchProcessRequestInterface batchRequestInterface= getBatchProcessRequestFactory().getService(request.getEvent_id());
			request.setFinal_status(batchRequestInterface.getMetaInfo(portalSession).getFinalStatus());
		} catch (org.json.simple.parser.ParseException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}

	}
	public BatchProcessRequestFactory getBatchProcessRequestFactory() {
		return batchProcessRequestFactory;
	}

	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		BRLListDTO request = (BRLListDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(BRLFetchData.class);
		metaVo.setMessageClass(BRLListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}

}

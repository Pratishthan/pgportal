package com.fonepaisa.portal.impl.inquiry;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.WTDUtil;
import com.fonepaisa.portal.db.core.WTD;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.WTDFetched;
import com.fonepaisa.portal.dto.inquiry.WTDListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class WTDListImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(WTDListImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.WALLET_TRANSATION_DATA;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		WTDListDTO request = (WTDListDTO)ioMsg;
		DateFormat formatter = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
		if(!CommonUtil.isSet(request.getFrom_date()) && !CommonUtil.isSet(request.getEnd_date())){
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}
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
		WTDListDTO request = (WTDListDTO)ioMsg;
		
		ArrayList<WTD> wtdReqs;
		try {
			wtdReqs = (ArrayList<WTD>)WTDUtil.fetchWTDTranReqs(portalSession, request.getEntity_id(), 
					request.getMerchant_id(), request.getReq_user_id(), request.getFrom_date(), 
					request.getEnd_date(), request.getEvt_id_list());
			request.setRequests(WTDUtil.mapFetchData(wtdReqs, portalSession));
		} catch(PortalException e){
			throw e;
		}catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		WTDListDTO request = (WTDListDTO)ioMsg;
		return request.getRequests();
	}
	
	@Override
	public String[] fetchResultSetKeysAndHeaders(PortalSession portalSession, InquiryRequestDTO ioMsg){
		WTDListDTO request = (WTDListDTO)ioMsg;
		if(request.getEntity_id().equals(Constants.BAGRI)){
			String[] resultArr = {Constants.FARMER_TRAN_STAT_KEYS_FOR_DOWNLOAD,
					Constants.FARMER_TRAN_STAT_HEADERS_FOR_DOWNLOAD};
			return resultArr;
		}else{
			//TODO to be modified and reduce elements
			return null;
		}
		
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("entity_id");
		metaVo.setResultSetClass(WTDFetched.class);
		metaVo.setMessageClass(WTDListDTO.class);
		metaVo.setRefType(Constants.WALLET_TRAN_DOWNLOAD_INQ_REF_TYPE);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
}

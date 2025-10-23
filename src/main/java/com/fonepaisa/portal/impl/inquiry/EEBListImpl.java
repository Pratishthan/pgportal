package com.fonepaisa.portal.impl.inquiry;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.BankAccountUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.EEBUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.EEB;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.EEBFormattedData;
import com.fonepaisa.portal.dto.inquiry.EEBListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class EEBListImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(EEBListImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.ENTITY_EOD_BALANCE;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		EEBListDTO request = (EEBListDTO)ioMsg;
		DateFormat formatter = new SimpleDateFormat(Constants.DATE_REQ_FORMAT);
		if(CommonUtil.isSet(request.getFrom_date())){
			if(request.getFrom_date().length() != Constants.DATE_REQ_FORMAT.length()){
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
			if(request.getEnd_date().length() != Constants.DATE_REQ_FORMAT.length()){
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
		if(!CommonUtil.isSet(request.getEntity_type())) {
			throw new PortalException(PortalException.INVALID_ENTITY_TYPE);
		}
		if(!CommonUtil.isSet(request.getEntity_id())){
			if(CommonUtil.isSet(request.getMerchant_id())) {
				if(request.getEntity_type().equals(Constants.ACCOUNT_ENITYT_TYPE)) {
					BAM bam = BankAccountUtil.fetchBamForMerchantId(portalSession, request.getMerchant_id());
					if(bam==null) {
						throw new PortalException(PortalException.MERCHANT_ID_INVALID);
					}
					if(CommonUtil.isSet(bam.getParent_bank_acct_id())) {
						request.setEntity_id(bam.getParent_bank_acct_id());
					}else {
						request.setEntity_id(bam.getBank_acct_id());
					}
				}
			}else {
				throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
			}
		}
			
		
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		EEBListDTO request = (EEBListDTO)ioMsg;
		ArrayList<EEB> eebReqs;
			eebReqs = (ArrayList<EEB>) EEBUtil.fetchEEBTranReqs(portalSession, request.getEntity_id(), request.getEntity_type(), 
					         request.getFrom_date(),request.getEnd_date());
			request.setRequests(EEBUtil.mapFetchData(eebReqs, portalSession, request.getFrom_date(),request.getEnd_date()));
		
		
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		EEBListDTO request = (EEBListDTO)ioMsg;
		return request.getRequests();
	}
	
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("merchant_id");
		metaVo.setResultSetClass(EEBFormattedData.class);
		metaVo.setMessageClass(EEBListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
	
}

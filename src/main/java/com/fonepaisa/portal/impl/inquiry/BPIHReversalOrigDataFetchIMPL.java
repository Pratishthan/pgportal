package com.fonepaisa.portal.impl.inquiry;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.BPIHUtil;
import com.fonepaisa.portal.common.BankAccountUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.BPIH;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.BPIFormattedData;
import com.fonepaisa.portal.dto.inquiry.BPIHReversalOrigDataDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class BPIHReversalOrigDataFetchIMPL extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(BPIHReversalOrigDataFetchIMPL.class.getName());
	@Override
	public String getType() {
		return InquireConstants.PAYOUT_REVERSAL_DATA;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		BPIHReversalOrigDataDTO request = (BPIHReversalOrigDataDTO)ioMsg;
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
		if(!CommonUtil.isSet(request.getBank_acct_id())){
			if(CommonUtil.isSet(request.getMerchant_id())) {
					BAM bam = BankAccountUtil.fetchBamForMerchantId(portalSession, request.getMerchant_id());
					if(bam==null) {
						throw new PortalException(PortalException.MERCHANT_ID_INVALID);
					}
					request.setBank_acct_id(bam.getBank_acct_id());
			}else {
				throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
			}
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		BPIHReversalOrigDataDTO request = (BPIHReversalOrigDataDTO)ioMsg;
		ArrayList<BPIH> bpihRecs;
		try {
			bpihRecs = (ArrayList<BPIH>) BPIHUtil.fetchBpihRecs(portalSession,
					request.getFrom_date(), request.getEnd_date(), request.getBank_acct_id(), Constants.REVERSAL_TRAN_TYPE);
			request.setRequests(BPIHUtil.fetchBPIRecsFromBlobAndFormat(portalSession, bpihRecs));
		} catch(PortalException e){
			throw e;
		}catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		BPIHReversalOrigDataDTO request = (BPIHReversalOrigDataDTO)ioMsg;
		return request.getRequests();
	}
	
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("merchant_id");
		metaVo.setResultSetClass(BPIFormattedData.class);
		metaVo.setMessageClass(BPIHReversalOrigDataDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
	
}

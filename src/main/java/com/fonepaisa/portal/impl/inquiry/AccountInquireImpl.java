package com.fonepaisa.portal.impl.inquiry;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.AccountInquireUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.AccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountTransfersDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;
import com.fonepaisa.portal.vo.InquireMetaVO;
@Service
public class AccountInquireImpl extends InquiryImpl implements InquiryRequestInterface {
	Logger log = Logger.getLogger(AccountInquireImpl.class);
	static String dateFormat = "yyyy-MM-dd";
	static DateFormat formatter = new SimpleDateFormat(dateFormat);
	@Override
	public String getType() {
		return InquireConstants.ACCOUNT_TRANSFERS;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		InquireAccountTransfersDTO request = (InquireAccountTransfersDTO)ioMsg;
		if(!CommonUtil.isSet(request.getPayout_end_date())){
			request.setPayout_end_date(CommonUtil.getFormattedDate(new Date(), dateFormat));
		}
		if(!CommonUtil.isSet(request.getPayout_start_date())){
			throw new PortalException(PortalException.FROM_DATE_MANDATORY);
		}
	    Date start_date = CommonUtil.validateDateFormat(request.getPayout_start_date(),dateFormat,PortalException.FROM_DATE_INVALID);
	    Date end_date 	=  CommonUtil.validateDateFormat(request.getPayout_end_date(),dateFormat,PortalException.END_DATE_INVALID);
	    CommonUtil.validateNonMandatoryInput(request.getUrn(), TypeConstants.URN_LENGTH, PortalException.INVALID_URN);
	    CommonUtil.validateNonMandatoryInput(request.getAggregator_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_AGGREGATOR_ID);
	    if(end_date.compareTo(start_date) == -1){
			throw new PortalException(PortalException.INVALID_DATE_RANGE);
		}
	    long diff = end_date.getTime() - start_date.getTime();
	    long number_of_days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
	    log.info("Number of days"+number_of_days);
	    if(CommonUtil.isSet(request.getAggregator_id()) || (request.getMerchant_id_list() != null && request.getMerchant_id_list().size() > 0) ){
	    	if(number_of_days > Constants.DAY_OF_YEAR){
	    		throw new PortalException(PortalException.DATE_RANGE_WITHIN_YEAR);
	    	}
	    }else{
	    	if(number_of_days > Constants.DAY_OF_WEEK){
	    		throw new PortalException(PortalException.DATE_RANGE_WITHIN_WEEK);
	    	}
	    }
		if(request.getMerchant_id_list() != null && request.getMerchant_id_list().size() > 0 ){
			if(request.getMerchant_id_list().toString().length() > TypeConstants.MERCHANT_LIST_LENGTH){
				throw new PortalException(PortalException.INVALID_MERCHANT_ID_LIST_SIZE);
			}
			for(String merchant_id:request.getMerchant_id_list()){
				CommonUtil.validateMandatoryInput(merchant_id, TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_MERCHANT_ID_LIST);
			}
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		InquireAccountTransfersDTO request = (InquireAccountTransfersDTO)ioMsg;
		AccountInquireUtil.inquirePayout(portalSession, request);
	}
	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession,
			InquiryRequestDTO ioMsg) {
		InquireAccountTransfersDTO request = (InquireAccountTransfersDTO)ioMsg;
		return request.getTransaction_list();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(AccountTransfersDTO.class);
		metaVo.setMessageClass(InquireAccountTransfersDTO.class);
		metaVo.setResultSetField("transaction_list");
		return metaVo;
	}

}

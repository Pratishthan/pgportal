package com.fonepaisa.fpportal.handler;


import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchMerchPayoutRecordsDTO;
import com.fonepaisa.fpportal.dto.MerchPayoutList;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
import com.ibm.icu.text.SimpleDateFormat;

@Service("FetchMerchPayoutRecs")
public class FetchMerchPayoutRecs implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(FetchMerchPayoutRecs.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("fetch merchant payout records  fpsDTOuests : Create Auth Object");
		FetchMerchPayoutRecordsDTO fpsDTO=(FetchMerchPayoutRecordsDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(fpsDTO.getInstn_id());
		authorizeMessageVO.setUserId(fpsDTO.getUser_id());
		authorizeMessageVO.setToken(fpsDTO.getToken());
		authorizeMessageVO.setDeviceType(fpsDTO.getDevice_type());
		log.info("fetch merchant payout records  fpsDTOuests : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("fetch merchant payout records  fpsDTOuests : start validation");
		FetchMerchPayoutRecordsDTO fpsDTO=(FetchMerchPayoutRecordsDTO)ioMessage;
		if (fpsDTO.getToken() == null){
			fpsDTO.setToken("");
		}
		if (fpsDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (fpsDTO.getInstn_id() == null || fpsDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (fpsDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (!uautDAO.isOperations(fpsDTO.getInstn_id())){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (fpsDTO.getUser_id() == null ){
			fpsDTO.setUser_id("");
		}
		if (fpsDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (fpsDTO.getPayoutForDateStart() != null && !fpsDTO.getPayoutForDateStart().trim().isEmpty()){
			if(fpsDTO.getPayoutForDateStart().length()!=10){
				throw new PortalException(PortalException.PAYOUT_FOR_DATE_INVALID);
			}
			try {
				SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
				Date date = sdf.parse(fpsDTO.getPayoutForDateStart());
			} catch (ParseException e) {
				e.printStackTrace();
				throw new PortalException(PortalException.PAYOUT_FOR_DATE_INVALID);
			}
		}else{
			log.info("no payout date start so setting null");
			fpsDTO.setPayoutForDateStart(null);
		}
		if (fpsDTO.getPayoutForDateEnd() != null && !fpsDTO.getPayoutForDateEnd().trim().isEmpty()){
			if(fpsDTO.getPayoutForDateEnd().length()!=10){
				throw new PortalException(PortalException.PAYOUT_FOR_DATE_INVALID);
			}
			try {
				SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
				Date date = sdf.parse(fpsDTO.getPayoutForDateEnd());
			} catch (ParseException e) {
				e.printStackTrace();
				throw new PortalException(PortalException.PAYOUT_FOR_DATE_INVALID);
			}
		}else{
			log.info("no payout date end so setting null");
			fpsDTO.setPayoutForDateEnd(null);
		}
		if (fpsDTO.getPayoutForDateStart() == null && fpsDTO.getPayoutForDateEnd() == null){
			throw new PortalException(PortalException.PAYOUT_FOR_DATE_MANDATORY);
		}
		if (fpsDTO.getBankAcctId() == null || fpsDTO.getBankAcctId().trim().isEmpty()){
			fpsDTO.setBankAcctId(null);
		}
		log.info("fetch merchant payout records  fpsDTOuests : completed validation");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("fetch merchant payout records  fpsDTOuests: start process");
		FetchMerchPayoutRecordsDTO fpsDTO=(FetchMerchPayoutRecordsDTO)ioMessage;
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
			java.sql.Date startDate  = null;
			java.sql.Date endDate  	 = null;
			if(fpsDTO.getPayoutForDateStart() != null){
				Date startDateJava = sdf.parse(fpsDTO.getPayoutForDateStart());
				startDateJava      = CommonUtil.setDateStart(startDateJava);
				startDate 		   = new java.sql.Date(startDateJava.getTime());
				log.info("payout start date is "+startDate.toString());
			}
			if(fpsDTO.getPayoutForDateEnd() != null){
				Date endDateJava = sdf.parse(fpsDTO.getPayoutForDateEnd());
				endDateJava      = CommonUtil.setDateEnd(endDateJava);
				endDate 		 = new java.sql.Date(endDateJava.getTime());
				log.info("payout end date is "+endDate.toString());
			}
			log.info("payout start date is "+startDate.toString());
			log.info("payout end date is "+endDate.toString());
			ArrayList<MerchPayoutList> payoutList = (ArrayList<MerchPayoutList>) uautDAO.fetchPendMercPayoutRecs(startDate,endDate,fpsDTO.getBankAcctId());
	        if(payoutList ==null || payoutList.isEmpty()){
	        	throw new PortalException(PortalException.NO_PENDING_RECORDS_FOR_PAYOUT);
	        }else{
	        	fpsDTO.setPayoutList(payoutList);
	        	fpsDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
	        	fpsDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
	        	return fpsDTO;
	        }	
        } catch (ParseException e) {
			e.printStackTrace();
			throw new PortalException(PortalException.PAYOUT_FOR_DATE_INVALID);
		}	
	}

}


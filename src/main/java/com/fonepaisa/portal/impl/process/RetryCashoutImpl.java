package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.inquiry.CheckBpiStatusDTO;
import com.fonepaisa.portal.dto.inquiry.GenEPGTranInqDTO;
import com.fonepaisa.portal.dto.process.ResetUserDTO;
import com.fonepaisa.portal.dto.process.RetryCashoutDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.impl.query.CheckBpiStatusFromGenEPG;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class RetryCashoutImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(RetryCashoutImpl.class.getName());
	//static Boolean set_null = false;
	@Override
	public String getType() {
		return ProcessRequestConstants.REPEAT_CASHOUT;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		RetryCashoutDTO request = (RetryCashoutDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		BPI rec =  PayoutUtil.fetchBPIRec(request.getUrn(), portalSession);
		if(rec == null) {
			throw new PortalException(PortalException.INVALID_URN_NUMBER);
		}	
		if(!PropertyImpl.isOperations(portalSession,request.getInstn_id())) {
			throw new PortalException(PortalException.INVALID_INSTN_ID);
		}
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		RetryCashoutDTO request = (RetryCashoutDTO)ioMsg;
		portalSession.storeObject(CashoutUtil.UPDATE_FLAG, false);
		BPI bpiRec = PayoutUtil.fetchBPIRec(request.getUrn(), portalSession);
		try {
			Integer reqNotFoundGraceTime = Integer.parseInt(PropertyImpl.fetchProperty(portalSession, Constants.ACCOUNT_DEBIT_NOT_FOUND_GRACE_PERIOD));
			Date currentTime  			 = DBUtil.getDBDate(portalSession);
			Date bpiTranTime 			 = null;
			if(bpiRec.getStatus_flg() == null || bpiRec.getStatus_flg() == ' ') {
				bpiTranTime = new Date(bpiRec.getCreated_at().getTime());
			}else {
				bpiTranTime  = new Date(bpiRec.getH2h_generation_ts().getTime());
			}
			Date minRetryTime       = CommonUtil.addSeconds(bpiTranTime, reqNotFoundGraceTime);
			log.debug("curerent time"+currentTime+" bpi tran time"+bpiTranTime+" min Retry time "+minRetryTime);
			if(currentTime.compareTo(minRetryTime)>0) {
				try {
					GenEPGTranInqDTO responseData = CashoutUtil.checkStatusFromGenEPG(portalSession,request.getUrn(),bpiRec);
					if(responseData!=null) {
						if(CommonUtil.isSet(responseData.getErr_code())) {
							request.setBank_err_code(responseData.getErr_code());
						}
						if(CommonUtil.isSet(responseData.getErr_msg())) {
							request.setBank_err_msg(responseData.getErr_msg());
						}
						if(CommonUtil.isSet(responseData.getStatus())) {
							request.setStatus(responseData.getStatus());

						}
						if(request.getBank_err_code().equals(Constants.GENEPG_REQUEST_NOT_FOUND)) {
							log.debug("request not found");
							CashoutUtil.setBPIStatusToBeNull(portalSession,request,bpiRec);
							portalSession.storeObject(CashoutUtil.UPDATE_FLAG, true);
						}
					}else {
						throw new PortalException(PortalException.SYSTEM_ERROR);
					}
				}catch(PortalException e){
					log.error(LoggerUtil.getStackTrace(e));
					throw e;
				}catch(Exception e) {
					log.error(LoggerUtil.getStackTrace(e));
					throw new PortalException(PortalException.SYSTEM_ERROR);
				}
			}else {
				throw new PortalException(PortalException.NO_ACTION_TAKEN);
			}
		}catch(PortalException e){
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys = new ArrayList<String>();
		entityKeys.add("urn");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(RetryCashoutDTO.class);
		return processMetaVO;
	}
	@Override
	public void postProcess(PortalSession portalSession, ProcessDTO inquiryDto) throws PortalException {
		RetryCashoutDTO request = (RetryCashoutDTO)inquiryDto;
		if((Boolean)portalSession.getObject(CashoutUtil.UPDATE_FLAG) == true && request.getBank_err_code().equals(Constants.GENEPG_REQUEST_NOT_FOUND)) {
			aatmaUtil.generateHost(portalSession,request.getUrn());
		}
	}

}

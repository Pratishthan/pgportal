package com.fonepaisa.portal.impl.query;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.QryConstants;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.dto.inquiry.CheckBpiStatusDTO;
import com.fonepaisa.portal.dto.inquiry.GenEPGTranInqDTO;
import com.fonepaisa.portal.dto.process.RetryCashoutDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.QryImpl;

import com.fonepaisa.portal.interfaces.QryInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class CheckBpiStatusFromGenEPG extends QryImpl implements QryInterface{
	static Logger log = Logger.getLogger(CheckBpiStatusFromGenEPG.class.getName());

	@Override
	public String getType() {
		return QryConstants.CHECK_BPI_STATUS;
	}

	@Override
	public void validate(PortalSession portalSession, QryDTO ioMsg) throws PortalException {
		CheckBpiStatusDTO request = (CheckBpiStatusDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		BPI rec = PayoutUtil.fetchBPIRec(request.getUrn(), portalSession);

		if(rec == null) {
			throw new PortalException(PortalException.INVALID_URN_NUMBER);
		}


	}
	@Override
	public void fetch(PortalSession portalSession, QryDTO ioMsg) throws PortalException, NoSuchAlgorithmException {
		CheckBpiStatusDTO request = (CheckBpiStatusDTO)ioMsg;
		BPI bpiRec = PayoutUtil.fetchBPIRec(request.getUrn(), portalSession);
		try {
			GenEPGTranInqDTO responseData = CashoutUtil.checkStatusFromGenEPG(portalSession,request.getUrn(), bpiRec);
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

	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("urn");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(RetryCashoutDTO.class);
		return processMetaVO;
	}

}

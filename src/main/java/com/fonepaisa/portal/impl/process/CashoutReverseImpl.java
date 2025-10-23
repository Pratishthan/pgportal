package com.fonepaisa.portal.impl.process;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.CashoutReversalDTO;
import com.fonepaisa.portal.dto.process.PRTJoinBPI;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class CashoutReverseImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(CashoutReverseImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.CASHOUT_REVERSE;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		CashoutReversalDTO request =  (CashoutReversalDTO) ioMsg;
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		//check if user is authorized
		if (PropertyImpl.isOperations(portalSession, request.getInstn_id())==false){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		// Remarks non mandatory
		/*Validate if PG exists in EPGM*/
		BPI bpi       = PayoutUtil.fetchBPIRec(request.getUrn(), portalSession);
		if(!(Constants.ALLOWED_STATUSES_FOR_REVERSAL.contains(bpi.getStatus_flg().toString()))){
			throw new PortalException(PortalException.INVALID_REFERENCE_FOR_REVERSE);
		}
			
		return;
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		CashoutReversalDTO request =  (CashoutReversalDTO) ioMsg;
		try {
			CashoutUtil.cashoutReverse(portalSession,request,request.getUrn(),request.getRev_charges(),aatmaUtil);
			}
			catch(PortalException e){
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
		processMetaVO.setBusinessEntity("urn");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("urn");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(CashoutReversalDTO.class);
		return processMetaVO;
	}
	
}

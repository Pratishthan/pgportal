package com.fonepaisa.portal.impl.query.invoice;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.QryConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.common.invoice.InvoiceCollectionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.ConsolidatedInstrCollectedSums;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceInstrCollectionData;
import com.fonepaisa.portal.dto.inquiry.invoice.InvoiceInstrCollectionFetchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.QryImpl;
import com.fonepaisa.portal.interfaces.QryInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class FetchInvoiceInstrCollectionIMPL  extends QryImpl implements QryInterface{

	static Logger log = Logger.getLogger(FetchInvoiceInstrCollectionIMPL.class.getName());
	
	@Override
	public String getType() {
		return QryConstants.FETCH_INV_INSTR_COLLECT_DATA;
	}
	
	@Override
	public void validate(PortalSession portalSession, QryDTO ioMsg)
			throws PortalException {
		InvoiceInstrCollectionFetchDTO request =  (InvoiceInstrCollectionFetchDTO) ioMsg;
		
		CommonUtil.commonValidation(portalSession, request);

		PartyMaster partyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getInstn_id());
		if(partyMaster == null) {
			throw new PortalException(PortalException.INVALID_INSTN_ID);
		}
		if(!partyMaster.getParty_instn_id().equals(partyMaster.getReln_merchant_id())
				|| !partyMaster.getReln_code().equals(InvoiceConstants.SELLER_RELATION_CODE)) {
			throw new PortalException(PortalException.INVALID_INSTN_ID);
		}
		if(CommonUtil.isSet(request.getAgent_id())) {
			Uaut_Table uaut = UserUtil.getUserDetailsOnFMTID(portalSession, request.getInstn_id(), 
					request.getAgent_id());
			request.setAgent_user_id(uaut.getUser_Id());
		}else if(CommonUtil.isSet(request.getUser_id())) {
			Uaut_Table uaut = UserUtil.getUserDetails(portalSession, request.getInstn_id(), 
					request.getUser_id());
			if(uaut.getRoles().equals(Constants.OPERATOR_ROLE)) {
				request.setAgent_id(uaut.getFmt_user_id());
				request.setAgent_user_id(uaut.getUser_Id());
			}else {
				throw new PortalException(PortalException.INVALID_AGENT_ID);
			}
		}else if(!CommonUtil.isSet(request.getColl_ref())){
			throw new PortalException(PortalException.INVALID_AGENT_ID);
		}
		Date fromDate = CommonUtil.validateNonMandatoryDateFormat(request.getFrom_date(),
				Constants.DATE_TIME_FORMAT, PortalException.FROM_DATE_INVALID);
		Date endDate = CommonUtil.validateNonMandatoryDateFormat(request.getEnd_date(), Constants.DATE_TIME_FORMAT,
				PortalException.INVALID_END_DATE);
		if (CommonUtil.isSet(request.getFrom_date()) && CommonUtil.isSet(request.getEnd_date())
				&& endDate.compareTo(fromDate) < 0) {
			throw new PortalException(PortalException.FROM_DATE_GREATER_THAN_TO_DATE);
		}
		if(!CommonUtil.isSet(request.getColl_ref())
				&& !CommonUtil.isSet(request.getFrom_date())
				&& !CommonUtil.isSet(request.getFrom_date())) {
			Date startDate = CommonUtil.subtractDays(new Date(), InvoiceConstants.DEFAULT_DATE_START_FOR_COLLECTION);
			request.setFrom_date(CommonUtil.convertDateToformat(CommonUtil.setDateStart(startDate), Constants.DATE_TIME_FORMAT));
		}
		return;
	}

	@Override
	public void fetch(PortalSession portalSession, QryDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		log.info("subsidy status process");
		InvoiceInstrCollectionFetchDTO request  =  (InvoiceInstrCollectionFetchDTO) ioMsg;
		ArrayList<InvoiceInstrCollectionData> resultList = InvoiceCollectionUtil.fetchCollectionInstrList(portalSession, 
				request.getAgent_user_id(), request.getInstn_id(), request.getColl_ref(), request.getFrom_date(), request.getEnd_date());
		if(resultList !=null) {
			ConsolidatedInstrCollectedSums consAmts = InvoiceCollectionUtil.fetchConsolidatedSums(portalSession, 
					request.getAgent_user_id(), request.getInstn_id(), request.getColl_ref(),
					request.getFrom_date(), request.getEnd_date(),null);
			request.setRequests(resultList);
			request.setCons_amts(consAmts);
		}else {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		return;
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		entityKeys.add("agent_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(InvoiceInstrCollectionFetchDTO.class);
		return processMetaVO;
	}
		
}

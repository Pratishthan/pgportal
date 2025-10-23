package com.fonepaisa.portal.impl.process.invoice;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.invoice.InvoiceCollectionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.invoice.InvoiceAgentCollectionTable;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.inquiry.invoice.ConsolidatedInstrCollectedSums;
import com.fonepaisa.portal.dto.process.invoice.CashDenominations;
import com.fonepaisa.portal.dto.process.invoice.InvoiceCollectionInstrCreateDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoiceCollectionInstrIMPL extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	public static String CONSOLIDATED_AMTS = "CONSOLIDATED_AMTS";
	public static String CONSOLIDATED_DENOMINATION_CLLCT_AMT = "CONSOLIDATED_DENOMINATION_CLLCT_AMT";
	static Logger log = Logger.getLogger(InvoiceCollectionInstrIMPL.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.INV_AGENT_COLL_INSTR_CREATE;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		InvoiceCollectionInstrCreateDTO request=(InvoiceCollectionInstrCreateDTO)ioMsg;
		
		CommonUtil.commonValidation(portalSession, request);
		PartyMaster partyMaster = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getInstn_id());
		if(partyMaster == null) {
			throw new PortalException(PortalException.INVALID_INSTN_ID);
		}
		if(!partyMaster.getParty_instn_id().equals(partyMaster.getReln_merchant_id())
				|| !partyMaster.getReln_code().equals(InvoiceConstants.SELLER_RELATION_CODE)) {
			throw new PortalException(PortalException.INVALID_INSTN_ID);
		}
		ConsolidatedInstrCollectedSums consAmts = InvoiceCollectionUtil.fetchConsolidatedSums(portalSession, 
				request.getUser_id(), request.getInstn_id(), "",
				"","",request.getPmt_instr_list());
		if(consAmts.getPymt_instr_count().intValue() != request.getPmt_instr_list().size()) {
			throw new PortalException(PortalException.INVALID_REQUEST);	
		}
		if(consAmts.getTotal_cash_amt().compareTo(CommonUtil.initAmount()) >0) {
			if(request.getCash_denom().size()<1) {
				throw new PortalException(PortalException.INVALID_REQUEST);
			}
			Iterator<CashDenominations> itr =  request.getCash_denom().iterator();
			BigInteger cashDeominationAmtEntered = new BigInteger("0");
			while(itr.hasNext()) {
				CashDenominations cashDenom = itr.next();
				if(cashDenom.getDenom() == null || cashDenom.getDenom().compareTo(new BigInteger("0"))<0){
					cashDenom.setDenom(new BigInteger("0"));
				} 
				if(cashDenom.getValue() == null || cashDenom.getValue().compareTo(new BigInteger("0"))<0){
					cashDenom.setValue(new BigInteger("0"));
				}
				cashDeominationAmtEntered = cashDeominationAmtEntered.add(cashDenom.getDenom().multiply(cashDenom.getValue()));  
			}
			BigDecimal cashDeominationAmtEnteredBD = new BigDecimal(cashDeominationAmtEntered);
			log.debug("cash submitted "+cashDeominationAmtEntered.intValue());
			if(cashDeominationAmtEnteredBD.compareTo(consAmts.getTotal_cash_amt()) < 0 
					&& request.getForce_flag().equals(Constants.NO)) {
				throw new PortalException(PortalException.CASH_DENOMINATION_LESS_THAN_INSTR_AMOUNT);
			}
			portalSession.storeObject(CONSOLIDATED_DENOMINATION_CLLCT_AMT, cashDeominationAmtEnteredBD);
		}
		request.setColl_ref("");
		portalSession.storeObject(CONSOLIDATED_AMTS, consAmts);
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		ConsolidatedInstrCollectedSums consAmts =  (ConsolidatedInstrCollectedSums) portalSession.getObject(CONSOLIDATED_AMTS);
		InvoiceCollectionInstrCreateDTO request = (InvoiceCollectionInstrCreateDTO)ioMsg;
		InvoiceAgentCollectionTable invAgentColl = new InvoiceAgentCollectionTable();
		if(portalSession.hasObject(CONSOLIDATED_DENOMINATION_CLLCT_AMT) 
				&& portalSession.getObject(CONSOLIDATED_DENOMINATION_CLLCT_AMT) !=null) {
			invAgentColl.setCash_amt_collected((BigDecimal) portalSession.getObject(CONSOLIDATED_DENOMINATION_CLLCT_AMT));
		}else {
			log.debug(" no cash amt to be deposioted");
		}
		invAgentColl.setCash_amt_tobe_collected(consAmts.getTotal_cash_amt());
		invAgentColl.setChq_amt(consAmts.getTotal_cheque_amt());
		invAgentColl.setPg_amt(consAmts.getTotal_pg_amt());
		invAgentColl.setAccount_amt(consAmts.getTotal_account_amt());
		invAgentColl.setCash_deno_submitted(CommonUtil.createJsonStrFromObj(request.getCash_denom()));
		invAgentColl.setAgent_instn_id(request.getInstn_id());
		invAgentColl.setAgent_user_id(request.getUser_id());
		invAgentColl.setSubmission_date(DBUtil.getDBDate(portalSession));
		invAgentColl.setSubmission_remarks(request.getRemarks());
		invAgentColl.setStatus_flg(InvoiceConstants.COLL_STATUS_SUBMITTED);
		invAgentColl.setCreated_at(new Date());
		invAgentColl.setCreated_by(CommonUtil.getCurrentUser(request));
		invAgentColl.setLast_edited_at(new Date());
		invAgentColl.setLast_edited_by(CommonUtil.getCurrentUser(request));
		String genSeq = DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, 
				InvoiceConstants.AGENT_COLLECTION_SEQ).toString();
		String seqStr = StringUtils.reverse(CommonUtil.strLeftPad(genSeq, InvoiceConstants.APPEND_ZERO, 
				TypeConstants.COLL_REF_MAX_LENGTH - 1));
		invAgentColl.setColl_ref(seqStr);
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, invAgentColl, Constants.INSERT);
		request.setColl_ref(seqStr);
		InvoicePaymentInstructionUtil.updateCollRefForPymtInstructions(portalSession, request.getPmt_instr_list(),
				seqStr, request);
		return;
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(InvoiceCollectionInstrCreateDTO.class);
		return processMetaVO;
	}
	
}

package com.fonepaisa.portal.impl.process.invoice;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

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
import com.fonepaisa.portal.db.core.invoice.InvoiceAgentCollectionTable;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.invoice.CashDenominations;
import com.fonepaisa.portal.dto.process.invoice.InvoiceAgentCollectionInstructionReviewDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class InvoiceAgentCollectInstructionReviewProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static String COLLECTION_OBJECT = "COLLECTION_OBJECT";
	public static String CONSOLIDATED_DENOMINATION_CLLCT_AMT = "CONSOLIDATED_DENOMINATION_CLLCT_AMT";
	
	private static Logger log = Logger.getLogger(InvoiceAgentCollectInstructionReviewProcessImpl.class.getName());
	
	@Override
	public String getType() {
		return ProcessRequestConstants.INV_AGENT_COLL_INSTR_REVIEW;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		InvoiceAgentCollectionInstructionReviewDTO req = (InvoiceAgentCollectionInstructionReviewDTO) ioMsg;
		log.info("In validate, req : " + req);
		String action = req.getAction();
		if (CommonUtil.isSet(action) == false) {
			req.setAction(InvoiceConstants.COLL_STATUS_APPROVED.toString());
			action = InvoiceConstants.COLL_STATUS_APPROVED.toString();
		}
	
		CommonUtil.validateMandatoryInput(req.getColl_ref(),TypeConstants.COLL_REF_MAX_LENGTH, PortalException.COLL_REF_INVALID);
		CommonUtil.validateNonMandatoryInput(req.getRemarks(),TypeConstants.REMARKS_LENGTH, PortalException.REMARKS_INVALID);
		if (InvoiceConstants.COLL_STATUS_APPROVED.toString().equals(action) ) {
			CommonUtil.commonValidation(portalSession, req);
			ArrayList<InvoiceAgentCollectionTable> arrList = InvoiceCollectionUtil.fetchAgentCollectionInstrList(portalSession, 
					null, req.getInstn_id(),req.getColl_ref(), null, null, null, null, null);
			if(arrList == null ||  arrList.size() != 1 
					|| !arrList.get(0).getStatus_flg().equals(InvoiceConstants.COLL_STATUS_SUBMITTED)) {
				throw new PortalException(PortalException.COLL_REF_INVALID);
			}else {
				InvoiceAgentCollectionTable collectionData = (InvoiceAgentCollectionTable) arrList.get(0);
				if(collectionData.getCash_amt_collected().compareTo(CommonUtil.initAmount())>0) {
					if(req.getCash_denom().size()<1) {
						throw new PortalException(PortalException.INVALID_REQUEST);
					}
					Iterator<CashDenominations> itr =  req.getCash_denom().iterator();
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
					
					portalSession.storeObject(CONSOLIDATED_DENOMINATION_CLLCT_AMT, cashDeominationAmtEnteredBD);
					if(req.getCash_appr_amount().compareTo(CommonUtil.initAmount())<0) {
						throw new PortalException(PortalException.AMOUNT_MANDATORY);
					}
				}
				portalSession.storeObject(COLLECTION_OBJECT, collectionData);
			}
			
		} else {
			throw new PortalException(PortalException.INVALID_REQUEST);
		}
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		InvoiceAgentCollectionInstructionReviewDTO req = (InvoiceAgentCollectionInstructionReviewDTO) ioMsg;
		log.info("In process, req : " + req);
		InvoiceAgentCollectionTable collectionTable = (InvoiceAgentCollectionTable) portalSession.getObject(COLLECTION_OBJECT);
		if(portalSession.hasObject(CONSOLIDATED_DENOMINATION_CLLCT_AMT) 
				&& portalSession.getObject(CONSOLIDATED_DENOMINATION_CLLCT_AMT) !=null) {
			collectionTable.setCash_amt_verified((BigDecimal) portalSession.getObject(CONSOLIDATED_DENOMINATION_CLLCT_AMT));
		}
		collectionTable.setCash_deno_verified(CommonUtil.createJsonStrFromObj(req.getCash_denom()));
		collectionTable.setVerification_date(DBUtil.getDBDate(portalSession));
		collectionTable.setVer_remarks(req.getRemarks());
		collectionTable.setVer_user_id(req.getUser_id());
		collectionTable.setVer_instn_id(req.getInstn_id());
		collectionTable.setStatus_flg(InvoiceConstants.COLL_STATUS_APPROVED);
		collectionTable.setLast_edited_at(new Date());
		collectionTable.setLast_edited_by(CommonUtil.getCurrentUser(req));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, collectionTable, Constants.MODIFY);
		InvoicePaymentInstructionUtil.approvePymtInstructionsOnCollAppr(portalSession, req.getColl_ref(), req, aatmaUtil);
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instr_id");
		ArrayList<String> entityKeys= new ArrayList<String>();//TODO: Identify which keys to be added to metaInfo
		entityKeys.add("instr_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(InvoiceAgentCollectionInstructionReviewDTO.class);
		return processMetaVO;
	}

}

package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;
import java.util.Iterator;
import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExceptionHandlerTableUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.common.invoice.InvoiceInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoicePaymentInstructionUtil;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.db.core.invoice.InvoiceInstructionHeaderTable;
import com.fonepaisa.portal.db.core.invoice.InvoicePaymentInstructionTable;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceMatchDTO;
import com.fonepaisa.portal.dto.batch.invoice.InvoiceMatchRecordVO;
import com.fonepaisa.portal.dto.process.PGWebhookReqData;
import com.fonepaisa.portal.dto.process.invoice.InvoiceInstructionMatchProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class PGInvModPmtnConfirmImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static String WALLET_ID = "wallet_id";
	static Logger log = Logger.getLogger(PGInvModPmtnConfirmImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM;
	}
	@Override
	public void authorize(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		return;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		PGWebhookReqData request =  (PGWebhookReqData) ioMsg;
		
		log.debug("validate, request : " + CommonUtil.createJsonStrFromObj(request));
		
		if(CommonUtil.isSet(request.getMerchant_id())) {
			try {
				String fp_inv_id = PropertyImpl.fetchProperty(portalSession, InvoiceConstants.FP_INVOICE_MERCHANT_ID);
				if(request.getMerchant_id().equals(fp_inv_id)) {
					log.debug("instn id is fp inv merchant id is so going forward");
				}else {
					log.debug("instn id is not fp inv merchant id is so checking party master table");
					PartyMaster pM = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession,
							request.getMerchant_id());
					if(pM==null) {
						throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
					}
				}
			}catch(PortalException e){
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				if(e.getMessage().equals(PortalException.INVALID_PARTY_INSTN_ID)) {
					ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
							CommonUtil.createJsonObjFromObj(request),
							"Instn id is not a valid party instn", null, null, request.getPayment_reference(), request.getInvoice(), 
							request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
							Constants.DEVELOPER_CATEGORY, null, portalSession);
					throw new PortalException(PortalException.INSTN_ID_MANDATORY);
				}else {
					ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
							CommonUtil.createJsonObjFromObj(request),
							PortalException.getCode(e.getMessage()), null, null, request.getPayment_reference(), request.getInvoice(), 
							request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
							Constants.DEVELOPER_CATEGORY, null, portalSession);
				}
			}
		}else {
			ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
					CommonUtil.createJsonObjFromObj(request),
					"Instn id is not there", null, null, request.getPayment_reference(), request.getInvoice(), 
					request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
					Constants.DEVELOPER_CATEGORY, null, portalSession);
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if(request.getPayment_details()==null || request.getPayment_details().isEmpty()) {
			ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
					CommonUtil.createJsonObjFromObj(request),
					"payment details and consumer details not present", null, null, request.getPayment_reference(), request.getInvoice(), 
					request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
					Constants.DEVELOPER_CATEGORY, null, portalSession);
			throw new PortalException(PortalException.PAY_METHOD_NOT_AVAILABLE);
		}
		if(CommonUtil.isSet(request.getPayment_details().get(0).getConsumer_ref())) {
			PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnRelnInstnandExtID(portalSession, request.getMerchant_id(),request.getPayment_details().get(0).getConsumer_ref());
			if(pym==null) {
				pym = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, request.getPayment_details().get(0).getConsumer_ref());
				if(pym == null) {
					wallet_account_master wam = WalletUtil.fetchWallet(portalSession, request.getMerchant_id(), request.getPayment_details().get(0).getConsumer_ref());
					
					if(wam==null) {
						ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
								CommonUtil.createJsonObjFromObj(request),
								"Invalid Consumer reference to credit wallet", null, null, request.getPayment_reference(), request.getInvoice(), 
								request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
								Constants.DEVELOPER_CATEGORY, null, portalSession);
						throw new PortalException(PortalException.CONSUMER_ID_INVALID);
					}else {
						portalSession.storeObject(WALLET_ID, wam.getWallet_fmt_id());
					}
				}
			}
			if(pym!=null) {
				wallet_account_master wam = WalletUtil.fetchWallet(portalSession, request.getMerchant_id(), pym.getParty_instn_id());
				if(wam==null) {
					ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
							CommonUtil.createJsonObjFromObj(request),
							"The party doesnt have a valid wallet to cerdit", null, null, request.getPayment_reference(), request.getInvoice(), 
							request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
							Constants.DEVELOPER_CATEGORY, null, portalSession);
					throw new PortalException(PortalException.CONSUMER_ID_INVALID);
				}else {
					portalSession.storeObject(WALLET_ID, wam.getWallet_fmt_id());
				}
			}
		}else {
			ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
					CommonUtil.createJsonObjFromObj(request),
					"Consumer reference not passed to credit wallet", null, null, request.getPayment_reference(), request.getInvoice(), 
					request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
					Constants.DEVELOPER_CATEGORY, null, portalSession);
			throw new PortalException(PortalException.CONSUMER_ID_INVALID);
		}
		if(CommonUtil.isSet(request.getStatus())) {
			if (!(request.getStatus().equals(Constants.COMPLETED.toString()) || 
					request.getStatus().equals(Constants.REVERSED.toString()) ||
					request.getStatus().equals(Constants.CAPTURED.toString()))) {
				ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
						CommonUtil.createJsonObjFromObj(request),
						"Invalid status", null, null, request.getPayment_reference(), request.getInvoice(), 
						request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
						Constants.DEVELOPER_CATEGORY, null, portalSession);
				throw new PortalException(PortalException.INVALID_STATUS);
			}
		}
		if(request.getDr_cr_ind()==null || (!request.getDr_cr_ind().equals(Constants.DR_IND) 
				&& !request.getDr_cr_ind().equals(Constants.CR_IND)) ) {
				ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
						CommonUtil.createJsonObjFromObj(request),
						"Cr Dr ind is not provided or invalid is passed", null, null, request.getPayment_reference(), request.getInvoice(), 
						request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
						Constants.DEVELOPER_CATEGORY, null, portalSession);
				throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		PGWebhookReqData request =  (PGWebhookReqData) ioMsg;
		log.debug("process, request : " + CommonUtil.createJsonStrFromObj(request));
		
		ProcessAcctTxnVo procAcct = new ProcessAcctTxnVo();
		procAcct.setTxn_type(request.getDr_cr_ind());
		if(request.getDr_cr_ind().equals(Constants.DR_IND)) {
			procAcct.setForce_flg(Constants.YES.charAt(0));
		}
		procAcct.setAcct_type(AATMAConstants.WALLET.charAt(0));
		procAcct.setInstn_id(request.getMerchant_id());
		
		/*PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, request.getPayment_details().get(0).getConsumer_ref());
		if(pym == null) {
			procAcct.setAcct_fmt_id(request.getPayment_details().get(0).getConsumer_ref());
		}else {
			procAcct.setAcct_fmt_id(pym.getParty_instn_id());
		}*/
		procAcct.setAcct_fmt_id((String)portalSession.getObject(WALLET_ID));
		procAcct.setTran_amt(request.getInvoice_amt());
		procAcct.setTrial_flg(AATMAConstants.TRIAL_FLAG_CASHOUT.charAt(0));
		if(request.getStatus().equals(Constants.CAPTURED.toString())) {
			procAcct.setRemarks(CommonUtil.fetchPaymentMode(request.getPayment_details().get(0).getPayment_type())
					+Constants.DEPOSIT_MSG);
		}else {
			procAcct.setRemarks(InvoiceConstants.INVOICE_WALLET_TXN+request.getPayment_reference());
		}
		procAcct.setEvent_id(AATMAConstants.CREDIT_ADVICE);
		procAcct.setPayment_reference(request.getPayment_reference());
		log.debug("process act data " + CommonUtil.createJsonObjFromObj(procAcct));
		aatmaUtil.processAcctTrxn(portalSession,procAcct);
		log.debug("process act data after process "+ CommonUtil.createJsonObjFromObj(procAcct));
		if(procAcct.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
			log.info("Successfully transacted");
			
			//Note: The code is handled only for the scenario where Seller is the merchant.
			String pymtMode = request.getPayment_details().get(0).getPayment_type();
			String reqInstnId = request.getInstn_id();
			String sellerInstnId = request.getMerchant_id();
			String buyerInstnId = (String)portalSession.getObject(WALLET_ID);
			String invPymtInstrId = request.getInvoice();
			log.debug("process, After wallet credit, pymtMode : " + pymtMode + ", sellerInstnId : " + sellerInstnId 
					+ ", buyerInstnId : " + buyerInstnId + ", instrId : " + invPymtInstrId + ", reqInstnId : " + reqInstnId);
			
			//Send out notification for wallet credit
			JSONObject jsonData = CommonUtil.createJsonObjFromObj(procAcct);
			InvoiceUtil.sendNotification(jsonData, InvoiceConstants.NOTIF_INVOICE_WALLET_CREDIT, 
					buyerInstnId, sellerInstnId, sellerInstnId, portalSession);
			log.debug("process, after sending wallet credit notification");
			
			//Match Instruction
			try {
				log.debug("process, going to search for Payment Instruction. Instr ID : " + invPymtInstrId);
				InvoicePaymentInstructionTable invPymtTblData = InvoicePaymentInstructionUtil.fetchInvPymtInstrByInstrId(portalSession, invPymtInstrId);
				
				if (null != invPymtTblData) {
					log.debug("process, Found record matching to Payment Instruction ID : " + invPymtInstrId);
					
					String pymtInstrType = invPymtTblData.getInstr_type();
					log.debug("process, pymtInstrType : " + pymtInstrType);
					
					String pymtInstrPaymentMode = invPymtTblData.getPymt_mode();
					log.debug("process, pymtInstrPaymentMode : " + pymtInstrPaymentMode);
					
					String walletHoldId = invPymtTblData.getHold_id();
					log.debug("process, walletHoldId : " + walletHoldId);
					
					String instrId = invPymtTblData.getInv_instr_id();
					log.debug("process, instrId : " + instrId);
					
					if (CommonUtil.isSet(instrId)) {
						//Match the instruction.
						invokeMatchInstruction(portalSession, request, sellerInstnId, buyerInstnId, instrId, walletHoldId, aatmaUtil);
					}
				} else {
					log.error("process, Did not find any record matching to Payment Instruction ID : " + invPymtInstrId);
				}
			} catch(PortalException e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
						CommonUtil.createJsonObjFromObj(request),
						e.getMessage(), null, null, request.getPayment_reference(), request.getInvoice(), 
						request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
						Constants.DEVELOPER_CATEGORY, null, portalSession);
			}
		} else {
			ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.PG_INV_MOD_PAYMENT_CONFIRM, null,
					CommonUtil.createJsonObjFromObj(procAcct),
					"Process acct trxn failed", null, null, request.getPayment_reference(), request.getInvoice(), 
					request.getInvoice_amt(), null, Constants.MAX_SEVERITY, 
					Constants.OPERATIONS_CATEGORY, null, portalSession);
			throw new PortalException(PortalException.FAILED_TO_DEBIT_WALLET);
		}
	}
	
	private static void invokeMatchInstruction(PortalSession portalSession, CommonRequestDTO request, 
			String sellerInstnId, String buyerInstnId, String instrId, String walletHoldId, AATMAUtil aatmaUtil) throws PortalException {
		log.debug("invokeMatchInstruction, sellerInstnId : " + sellerInstnId + ", buyerInstnId : " + buyerInstnId + ", instrId : " + instrId);
		
		InvoiceInstructionHeaderTable instrHdrTbl = InvoiceInstructionUtil.fetchInstrHdrByInstrId(portalSession,
                sellerInstnId, buyerInstnId, instrId, false);
        if (null == instrHdrTbl) {
        	log.debug("invokeMatchInstruction, data based on instrId not found. Not going to match any instruction");
        	/*log.debug("invokeMatchInstruction, data based on instrId not found. Going to match all pending instructions");
			InvoiceMatchDTO req = new InvoiceMatchDTO();
			req.setSeller_instn_id(sellerInstnId);
			req.setBuyer_instn_id(buyerInstnId);
			req.setInstn_id(request.getInstn_id());
			req.setUser_id(request.getUser_id());
			
			ArrayList<InvoiceMatchRecordVO> resultSet = InvoiceInstructionUtil.fetchInvInstrForMatch(portalSession, req);
			log.debug("invokeMatchInstruction, resultSet : " + resultSet);
			Iterator<InvoiceMatchRecordVO> iter = resultSet.iterator();
			while (iter.hasNext()) {
				InvoiceMatchRecordVO invMatchRec = iter.next();
				log.debug("invokeMatchInstruction, before batch instruction match, invMatchRec : " + CommonUtil.createJsonStrFromObj(invMatchRec));
				InvoiceInstructionUtil.matchBatchInstruction(portalSession, invMatchRec, aatmaUtil);
				log.debug("invokeMatchInstruction, after batch instruction match, invMatchRec : " + CommonUtil.createJsonStrFromObj(invMatchRec));
			}*/
        } else {
			log.debug("invokeMatchInstruction, data based on instrId found. Going to match specific instruction");
			InvoiceInstructionMatchProcessDTO req = new InvoiceInstructionMatchProcessDTO();
			req.setSeller_instn_id(sellerInstnId);
			req.setBuyer_instn_id(buyerInstnId);
			req.setInstr_id(instrId);
			req.setInstn_id(sellerInstnId);
			request.setInstn_id(sellerInstnId);
			req.setUser_id(request.getUser_id());
			req.setHold_id(walletHoldId);
			
			log.debug("invokeMatchInstruction, before instruction match : " + CommonUtil.createJsonStrFromObj(req));
			InvoiceInstructionUtil.matchInstruction(portalSession, req, request,aatmaUtil);
			log.debug("invokeMatchInstruction, after instruction match : " + CommonUtil.createJsonStrFromObj(req));
		}
	} 
		
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		entityKeys.add("buyer_instn_id");
		entityKeys.add("invoice_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(PGWebhookReqData.class);
		return processMetaVO;
	}
	
}

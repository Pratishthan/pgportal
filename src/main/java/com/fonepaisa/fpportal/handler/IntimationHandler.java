package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PayeeDetailDTO;
import com.fonepaisa.fpportal.dto.PayerDetailDTO;
import com.fonepaisa.fpportal.dto.PaymentIntimationDTO;
import com.fonepaisa.fpportal.plugin.IBL.util.IBLUtil;
import com.fonepaisa.fpportal.vo.BankIntimationVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("intimation")
public class IntimationHandler {
	@Autowired
	private UautDAO uautDAO;
	
	static Logger log = Logger.getLogger(IntimationHandler.class.getName());
	
	public void validateCreditIntimation(BankIntimationVO bankIntimationVO) throws PortalException{
		
		log.info("Credit Intimation : start validation");
		if (bankIntimationVO.getProcessPaymentVO().getDate() == null || bankIntimationVO.getProcessPaymentVO().getDate().trim().isEmpty()){
			throw new PortalException(PortalException.DATE_MANDATORY);
		}
		if (bankIntimationVO.getProcessPaymentVO().getDate().length()!=TypeConstants.DATE_LENGTH){
			throw new PortalException(PortalException.DATE_LENGTH_INVALID);
		}
		if (bankIntimationVO.getProcessPaymentVO().getTime() == null || bankIntimationVO.getProcessPaymentVO().getTime().trim().isEmpty()){
			throw new PortalException(PortalException.TIME_MANDATORY);
		}
		if (bankIntimationVO.getProcessPaymentVO().getTime().length()!=TypeConstants.TIME_LENGTH){
			throw new PortalException(PortalException.TIME_LENGTH_INVALID);
		}
		if (CommonUtil.isInvalidPositiveAmount(bankIntimationVO.getProcessPaymentVO().getTotal()) ){
			throw new PortalException(PortalException.INVALID_TRAN_AMOUNT);
		}
		if (bankIntimationVO.getBankAcct()==null || bankIntimationVO.getBankAcct().isEmpty() == true) {
			throw new PortalException(PortalException.INVALID_BANK_ACCOUNT);
		}
		if (bankIntimationVO.getVirtualId()==null || bankIntimationVO.getVirtualId().isEmpty() == true) {
			throw new PortalException(PortalException.VIRTUAL_ID_NOT_PROVIDED);
		}
		if (bankIntimationVO.getBankMsgVirtualAcct()==null || bankIntimationVO.getBankMsgVirtualAcct().isEmpty() == true) {
			throw new PortalException(PortalException.VIRTUAL_ACCOUNT_NOT_PROVIDED);
		}
		if ((bankIntimationVO.getProcessPaymentVO().getPayerList() == null) || bankIntimationVO.getProcessPaymentVO().getPayerList().size() == 0 ){
			throw new PortalException(PortalException.PAYER_DETAILS_NOT_PROVIDED);
		}
		
		Iterator <PayerDetailsVO> itr=bankIntimationVO.getProcessPaymentVO().getPayerList().iterator();
		while(itr.hasNext()){
			PayerDetailsVO payerDetailsVO = itr.next();
			if ((payerDetailsVO.getAddress() == null) || (payerDetailsVO.getAddress().isEmpty() == true)) {
				throw new PortalException(PortalException.PAYER_ACCT_DETAIL_NOT_AVAILABLE);
			}
			if (CommonUtil.containsProhibitedCharacters(payerDetailsVO.getAddress())){
				throw new PortalException(PortalException.PAYER_ACCT_DETAIL_PROHIBITED_CHARACTERS);
			}
			if ((payerDetailsVO.getPgReference() == null) || (payerDetailsVO.getPgReference().isEmpty() == true)) {
				throw new PortalException(PortalException.PAY_METHOD_NOT_AVAILABLE);
			}
			if (CommonUtil.containsProhibitedCharacters(payerDetailsVO.getPgReference())){
				throw new PortalException(PortalException.PAY_METHOD_PROHIBITED_CHARACTERS);
			}	
		}
		
		if (bankIntimationVO.getProcessPaymentVO().getReference() == null || bankIntimationVO.getProcessPaymentVO().getReference().trim().isEmpty()){
			throw new PortalException(PortalException.REF_NUM_MANDATORY);
		}
		if (bankIntimationVO.getProcessPaymentVO().getReference().length()>TypeConstants.REFNUM_LENGTH){
			throw new PortalException(PortalException.REF_NUM_INVALID);
		}
		if (CommonUtil.containsProhibitedCharacters(bankIntimationVO.getProcessPaymentVO().getReference())){
			throw new PortalException(PortalException.PROHIBITED_REF_NUM);
		}
			log.info("Credit Intimation : completed validation");
		return;
	}
	public void processCreditIntimation(PaymentIntimationDTO paymentIntimationDTO) {
		AATMARequestsUtil aatmaRequestsUtil =  new AATMARequestsUtil();
			
		/* Authorize the Message 
		AuthorizeMessageVO authorizeMessageVO=new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(paymentIntimationDTO.getInstnId());
		authorizeMessageVO.setUserId("");
		authorizeMessageVO.setDeviceType("");
		authorizeMessageVO.setDeviceId("");
		authorizeMessageVO.setToken("");
		authorizeMessageVO.setMsgHash(paymentIntimationDTO.getMsgHash());
		authorizeMessageVO.setHashInput(paymentIntimationDTO.getHashInput());
		
		if ( 0 != aatmaRequestsUtil.authorizeMessage(authorizeMessageVO, uautDAO)){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}	
		*/
		
		/* For Each Payment record in the list */
		Iterator <BankIntimationVO> bankIterator = paymentIntimationDTO.getBankIntimationList().iterator();
		while(bankIterator.hasNext()){
			BankIntimationVO bankIntimationVO=bankIterator.next();
			try {
				log.info("Bank Intimation: credit intimation ");
				validateCreditIntimation(bankIntimationVO);
				bankIntimationVO.setCrDrInd(Constants.CREDIT_INTIMATION);
				bankIntimationVO.getProcessPaymentVO().setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
				bankIntimationVO.getProcessPaymentVO().setTxnType(AATMAConstants.INTIMATION_ESCROW);
				bankIntimationVO.getProcessPaymentVO().setDate(bankIntimationVO.getProcessPaymentVO().getDate());
				bankIntimationVO.getProcessPaymentVO().setTime(bankIntimationVO.getProcessPaymentVO().getTime());
				String stan = uautDAO.getStan();
				String RRN=CommonUtil.getRRN(bankIntimationVO.getProcessPaymentVO().getDate(),bankIntimationVO.getProcessPaymentVO().getTime(),stan);
				bankIntimationVO.getProcessPaymentVO().setStan(stan);
				bankIntimationVO.getProcessPaymentVO().setRRN(RRN);
				bankIntimationVO.getProcessPaymentVO().setOrigDeviceId("");
				bankIntimationVO.getProcessPaymentVO().setOrigDeviceType(AATMAConstants.BANK_INTERFACE);
				bankIntimationVO.getProcessPaymentVO().setToken("");
				bankIntimationVO.getProcessPaymentVO().setFmtUserId("");	
				/*uautDAO.fetchDataFromEventMapper(bankIntimationVO);
				if (bankIntimationVO.getVirtual_Acct() == null || bankIntimationVO.getVirtual_Acct().isEmpty()){
					//Virtual Account is empty then set the payment as collect and reference as the key
					bankIntimationVO.setVirtual_Acct(bankIntimationVO.getProcessPaymentVO().getReference());
					//TODO COMMENTED DONE BY NISCHAL
					//bankIntimationVO.setEventId(AATMAConstants.COLLECT);
				}
				//TODO COMMENTED DONE BY NISCHAL
				//bankIntimationVO.getProcessPaymentVO().setEventId(bankIntimationVO.getEventId());*/
				bankIntimationVO.getProcessPaymentVO().setCrncy(AATMAConstants.HOME_CRNCY);
				ArrayList <PayeeDetailsVO> payeeList = new ArrayList <PayeeDetailsVO>();
				PayeeDetailsVO payeeDetail = new PayeeDetailsVO();
				payeeDetail.setVirtualAddress(this.setVirtualAddress(bankIntimationVO));
				payeeDetail.setAddressType("");
				payeeDetail.setAddress("");
				payeeDetail.setBankId(bankIntimationVO.getBankId());
				payeeDetail.setAmt(bankIntimationVO.getProcessPaymentVO().getTotal());
				payeeDetail.setCrncy(bankIntimationVO.getProcessPaymentVO().getCrncy());
				payeeList.add(payeeDetail);
				bankIntimationVO.getProcessPaymentVO().setPayeeList(payeeList);
				aatmaRequestsUtil.processPayment(bankIntimationVO.getProcessPaymentVO(), uautDAO);
				log.info("Bank Intimation: credit intimation completed");
				
			}
			catch(PortalException e){
				log.error("Bank Intimation: credit intimation failed with error: Message "+e.getMessage()+" response code:"+PortalException.getCode(e.getMessage())+" response description:"+ PortalException.getDescription(e.getMessage()));
				bankIntimationVO.setResponseCode(PortalException.getCode(e.getMessage()));
				bankIntimationVO.setResponseDesc(PortalException.getDescription(e.getMessage()));
			}
			catch(Exception e){
				log.error("Bank Intimation: credit intimation failed with error: Message "+e.getMessage()+" response code:"+PortalException.getCode(e.getMessage())+" response description:"+ PortalException.getDescription(e.getMessage()));
				e.printStackTrace();
				bankIntimationVO.setResponseCode("7099");
				bankIntimationVO.setResponseDesc("SYSTEM ERROR");
			}
		}
		
		return;
	}

	private String setVirtualAddress(BankIntimationVO bankIntimationVO) throws PortalException {
		
		//if(!CommonUtil.isSet(bankIntimationVO.getEventId()) || bankIntimationVO.getEventId().equalsIgnoreCase(AATMAConstants.BANK_INTIMATION)){
			StringBuffer str = new StringBuffer();
			CommonUtil.addValueToStringBufferWithDelim(str,bankIntimationVO.getBankAcct(), Constants.HASH_DELIMITER);
			CommonUtil.addValueToStringBufferWithDelim(str,bankIntimationVO.getBankMsgVirtualAcct().substring(1), Constants.HASH_DELIMITER);
			CommonUtil.addValueToStringBufferWithDelim(str,bankIntimationVO.getVirtualId(), Constants.HASH_DELIMITER);
			str.append("@bi_");
			log.debug("generated virtual string"+str.toString());
			return str.toString();
		/*}else if (bankIntimationVO.getEventId().equalsIgnoreCase(AATMAConstants.CASHIN)){
			return bankIntimationVO.getVirtual_Acct()+"#"+bankIntimationVO.getInstnId()+"#"+bankIntimationVO.getBankAcct()+"#cashin@internal_";
		}
		if (bankIntimationVO.getEventId().equalsIgnoreCase(AATMAConstants.COLLECT)){
			return bankIntimationVO.getVirtual_Acct()+"#"+bankIntimationVO.getInstnId()+"#"+bankIntimationVO.getBankAcct()+"#collect@internal_";
		}
		throw new PortalException(PortalException.NOT_SETUP);*/
		
	}

}

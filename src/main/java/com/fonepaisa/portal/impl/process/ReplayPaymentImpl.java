package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.ReplayPaymentDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Component
public class ReplayPaymentImpl extends ProcessImpl implements
ProcessRequestInterface {
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(ReplayPaymentImpl.class);

	private void validatePaymentDetail(PortalSession portalSession,
			String payment_type, String payment_detail_1,
			String payment_detail_2, String payment_detail_3,
			String payment_detail_4) throws PortalException {
		if(payment_type.equalsIgnoreCase(Constants.CREDIT_CARD)){
			CommonUtil.validateMandatoryInput(payment_detail_1, TypeConstants.CARDNO_LENGTH,PortalException.INVALID_CARDNO);
			CommonUtil.validateMandatoryInput(payment_detail_3, TypeConstants.PAYMENT_DETAIL_LENGTH, PortalException.INVALID_PAYMENT_DETAIL);		

		}
		else if(payment_type.equalsIgnoreCase(Constants.DEBIT_CARD)){
			CommonUtil.validateMandatoryInput(payment_detail_1, TypeConstants.CARDNO_LENGTH,PortalException.INVALID_CARDNO);
			CommonUtil.validateMandatoryInput(payment_detail_3, TypeConstants.PAYMENT_DETAIL_LENGTH, PortalException.INVALID_PAYMENT_DETAIL);
		}
		else if(payment_type.equalsIgnoreCase(Constants.EMI)){
			CommonUtil.validateMandatoryInput(payment_detail_1, TypeConstants.CARDNO_LENGTH,PortalException.INVALID_CARDNO);
			CommonUtil.validateMandatoryInput(payment_detail_3, TypeConstants.PAYMENT_DETAIL_LENGTH, PortalException.INVALID_PAYMENT_DETAIL);
		}
		else if(payment_type.equalsIgnoreCase(Constants.UPI)){
			CommonUtil.validateMandatoryInput(payment_detail_1, TypeConstants.PAYMENT_DETAIL_LENGTH, PortalException.INVALID_PAYMENT_DETAIL);
		}
		else if(payment_type.equalsIgnoreCase(Constants.NET_BANKING)){
			CommonUtil.validateMandatoryInput(payment_detail_1, TypeConstants.PAYMENT_DETAIL_LENGTH, PortalException.INVALID_PAYMENT_DETAIL);
		}
		else if(payment_type.equalsIgnoreCase(Constants.OTHER_WALLETS)){
			CommonUtil.validateMandatoryInput(payment_detail_1, TypeConstants.PAYMENT_DETAIL_LENGTH, PortalException.INVALID_PAYMENT_DETAIL);
		}
		else{
			throw new PortalException(PortalException.INVALID_PAYMENT_TYPE);

		}
		return;
	}

	@Override
	public String getType() {
		return ProcessRequestConstants.REPLAY_PAYMENT;
	}

	@Override
	public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		ReplayPaymentDTO reqMsg = (ReplayPaymentDTO) ioMsg;
		StringBuilder builder= new StringBuilder();
		builder.append(reqMsg.getId());
		builder.append("#");
		builder.append(reqMsg.getMerchant_id());
		builder.append("#");
		builder.append(reqMsg.getAuth_reference());
		builder.append("#");
		builder.append(CommonUtil.decimalString(reqMsg.getAmt().doubleValue()));
		builder.append("#");
		builder.append(reqMsg.getPayment_type());
		builder.append("#");
		builder.append(reqMsg.getPayment_detail_1());
		return builder.toString();

	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		ReplayPaymentDTO request = (ReplayPaymentDTO) ioMsg;
		/**/
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			CommonUtil.validateMandatoryInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.MERCHANT_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getPg_id(),TypeConstants.PG_ID_LENGTH,PortalException.INVALID_PG_ID);
			if (request.getInstn_id().equalsIgnoreCase(request.getMerchant_id())){
				throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
			}
			if (PropertyImpl.isOperations(portalSession,request.getInstn_id())){
				throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
			}
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
			CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_MERCHANT_ID);
			request.setPg_id(request.getId());
			request.setInstn_id(request.getPg_id());
		}
		CommonUtil.validateMandatoryInput(request.getAuth_reference(),TypeConstants.PG_TRAN_REF_LENGTH,PortalException.INVALID_REFERENCE);
		CommonUtil.validateMandatoryInput(request.getPayment_type(),TypeConstants.PAYMENT_TYPE_LENGTH,PortalException.INVALID_PAYMENT_TYPE);
		if(request.getAmt().compareTo(CommonUtil.initAmount())<=0){
			throw new PortalException(PortalException.AMOUNT_LESS_THAN_ZERO);
		}
		/*Validate Merchant Id*/
		MerchantUtil.validateMerchantId(portalSession, request.getMerchant_id());
		/* Validate Pg Id*/
		PGUtil.validatePgId(portalSession,request.getPg_id());
		CommonUtil.validatePaymentType(portalSession,request.getPayment_type());
		validatePaymentDetail(portalSession, request.getPayment_type(),request.getPayment_detail_1(),request.getPayment_detail_2(),request.getPayment_detail_3(),request.getPayment_detail_4());
		CommonUtil.validateNonMandatoryInput(request.getConsumer_mobile(),TypeConstants.MOBILE_NO_LENGTH, PortalException.INVALID_MOBILE_NUMBER);
		CommonUtil.validateNonMandatoryInput(request.getConsumer_email(),TypeConstants.EMAIL_LENGTH, PortalException.INVALID_EMAIL);
		CommonUtil.validateNonMandatoryInput(request.getConsumer_ref(),TypeConstants.CONSUMER_REF_LENGTH, PortalException.INVALID_CONSUMER_REF);
		CommonUtil.validateNonMandatoryInput(request.getNote(),TypeConstants.NOTE_LENGTH, PortalException.INVALID_NOTE);
		CommonUtil.validateNonMandatoryInput(request.getNote(),TypeConstants.ADDNL_INFO_LENGTH, PortalException.INVALID_ADDNL_INFO);
		CommonUtil.validateDateFormat(request.getTran_date(), Constants.INPUT_DATE_FORMAT, PortalException.INVALID_DATE_FORMAT);
		CommonUtil.validateDateFormat(request.getSettlement_date(), Constants.INPUT_DATE_FORMAT, PortalException.INVALID_DATE_FORMAT);		

	}



	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		ReplayPaymentDTO reqMsg = (ReplayPaymentDTO) ioMsg; 
		aatmaUtil.replayPayment(portalSession, reqMsg);
		return;
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("pg_id");
		entityKeys.add("pg_reference");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(ReplayPaymentDTO.class);
		return processMetaVO;
	}

}

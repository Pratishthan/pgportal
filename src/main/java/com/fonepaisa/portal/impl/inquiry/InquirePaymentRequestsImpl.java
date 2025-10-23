package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.InquirePaymentRequest;
import com.fonepaisa.portal.dto.inquiry.InquirePaymentRequestsDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service

public  class InquirePaymentRequestsImpl extends InquiryImpl implements InquiryRequestInterface {
	Logger log = Logger.getLogger(InquirePaymentRequestsImpl.class);

	@Autowired
	UserUtil userUtil;

	@Autowired
	PaymentInquiryUtil paymentInquiryUtil;

	boolean aggregatorView;
	
	@Override
	public String getType() {
		return InquireConstants.PAYMENT_REQUESTS;
	}
	
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InquirePaymentRequestsDTO inputMsg = (InquirePaymentRequestsDTO)ioMsg; 
		
		/* Status should be payment failed/in progress/all */
		paymentInquiryUtil.validateStatus(portalSession, inputMsg.getStatus());

		/* fromDate,toDate,reference is mandatory*/
		if (inputMsg.getPayment_reference().isEmpty()){
			if (inputMsg.getFrom_date().isEmpty()){
				throw new PortalException(PortalException.FROM_DATE_MANDATORY);
			}
		}

		/* operator id is entered, get internal user id*/
		if (inputMsg.getOperator_id().isEmpty()==false){
			inputMsg.setInt_operator_id(userUtil.getUserId(portalSession,inputMsg.getInstn_id(), inputMsg.getOperator_id()));
		}
		
		/* consumer id is entered , get internal, validate user id*/
		if (inputMsg.getConsumer_id().isEmpty()==false){
			try {
				if(CommonUtil.isSet(inputMsg.getConsumer_instn_id())){
					inputMsg.setInt_consumer_instn_id(inputMsg.getConsumer_instn_id());
				}else{
					inputMsg.setInt_consumer_instn_id(Constants.FONEPAISA);
				}
				inputMsg.setInt_consumer_id(userUtil.getUserId(portalSession,
						inputMsg.getInt_consumer_instn_id(), inputMsg.getConsumer_id()));
			}catch(Exception e) {

			}
		}
		
		aggregatorView = false;
		if(CommonUtil.isSet(inputMsg.getMerchant_id())){
			if(CommonUtil.isSet(inputMsg.getInstn_id())){
				if(inputMsg.getMerchant_id().equalsIgnoreCase(inputMsg.getInstn_id())==false){
					if (AuthUtil.doesInstnPermissionExist(portalSession,inputMsg.getInstn_id(),inputMsg.getMerchant_id()) == false){
						throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
					}
				}
			}
			if(CommonUtil.isSet(inputMsg.getId())){
				if(inputMsg.getMerchant_id().equalsIgnoreCase(inputMsg.getId())==false){
					if (AuthUtil.doesInstnPermissionExist(portalSession,inputMsg.getId(),inputMsg.getMerchant_id()) == false){
						throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
					}
				}
			}
		}else{
			if(CommonUtil.isSet(inputMsg.getId())){
				if(MerchantUtil.isMerchantAggregator(portalSession, inputMsg.getId())){
					aggregatorView = true;
				}else if(PropertyImpl.isOperations(portalSession, inputMsg.getId()) == false){
					inputMsg.setMerchant_id(inputMsg.getId());
				}
			}
			if(CommonUtil.isSet(inputMsg.getInstn_id())){
				if(MerchantUtil.isMerchantAggregator(portalSession, inputMsg.getInstn_id())){
					aggregatorView = true;
				}else if(PropertyImpl.isOperations(portalSession, inputMsg.getInstn_id()) == false){
					inputMsg.setMerchant_id(inputMsg.getInstn_id());
				}
			}
		}
		
		
		/* store id is entered, validate store id */
		if (inputMsg.getStore_id().isEmpty()==false){
			MerchantUtil.validateAndFetchStoreId(portalSession, inputMsg.getMerchant_id(), inputMsg.getStore_id());
		}

		/* from amount cannot be greater than to amount*/
		if ((inputMsg.getFrom_amt().doubleValue() != 0.0) && (inputMsg.getTo_amt().doubleValue() != 0.0)){
			if (inputMsg.getFrom_amt().compareTo(inputMsg.getTo_amt()) > 0){
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
		}
		/* Check date format */
		if (inputMsg.getFrom_date() != null && (inputMsg.getFrom_date().trim().isEmpty() ==false )){
			Date from_date= CommonUtil.validateDateFormat(inputMsg.getFrom_date(),Constants.DB_DATE_FORMAT,PortalException.START_DATE_FORMAT_IS_INVALID);
			inputMsg.setFrom_date_id(CommonUtil.getPayRefDateFormat(from_date)+Constants.PAY_REF_RANGE_START_STRING);
		}
	
		if (inputMsg.getTo_date() != null && (inputMsg.getTo_date().trim().isEmpty() ==false )){
			Date to_date=  CommonUtil.validateDateFormat(inputMsg.getTo_date(),Constants.DB_DATE_FORMAT,PortalException.END_DATE_FORMAT_IS_INVALID);
			inputMsg.setTo_date_id(CommonUtil.getPayRefDateFormat(to_date)+Constants.PAY_REF_RANGE_END_STRING);
		}
	}
	@Override
	public void setDownloadParams(PortalSession portalSession, InquiryRequestDTO inquiryDto) {
		InquirePaymentRequestsDTO inputMsg = (InquirePaymentRequestsDTO)inquiryDto;
		String instn_class = "";
		if(CommonUtil.isSet(inputMsg.getId())) {
			instn_class = MerchantUtil.fetchInstitution(portalSession, inputMsg.getId()).getInstn_class();
		}else {
			instn_class = MerchantUtil.fetchInstitution(portalSession, inputMsg.getInstn_id()).getInstn_class();
		}
		inquiryDto.setDownload_ref_str(instn_class+Constants.HASH_DELIMITER+inputMsg.getStatus());
		inquiryDto.setDownload_subject(inputMsg.getStatus().substring(0,1).toUpperCase()+inputMsg.getStatus().substring(1) + " transactions");
		
	}
	@Override	
	public void massageResultSetForDownload(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		InquirePaymentRequestsDTO inputMsg = (InquirePaymentRequestsDTO)ioMsg;
		if(inputMsg.getRequests().size()>0) {
			for(int i=0;i<inputMsg.getRequests().size();i++) {
				inputMsg.getRequests().get(i).setSub_status_dw(CommonUtil.getPaymentSubStatusAbbreviation(inputMsg.getRequests().get(i).getSub_status()));
				inputMsg.getRequests().get(i).setAddnl_info_dw(CommonUtil.convertJsonToStringForDW(inputMsg.getRequests().get(i).getAddnl_info()));
				inputMsg.getRequests().get(i).setPay_type_dw(CommonUtil.fetchPaymentModesFromPaymentList(inputMsg.getRequests().get(i).getPayment_list()));
				inputMsg.getRequests().get(i).setPayer_dtl_dw(CommonUtil.fetchPayerDtlsFromPaymentList(inputMsg.getRequests().get(i).getPayment_list()));
			}
		}
		return;
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InquirePaymentRequestsDTO inputMsg = (InquirePaymentRequestsDTO)ioMsg;
		int total_iteration = Constants.MAX_ITERTION;
		while(total_iteration-- != 0) {
			paymentInquiryUtil.inquire(portalSession,inputMsg,aggregatorView);
			if(inputMsg.getMore_exists().equalsIgnoreCase(Constants.YES)) {
				if( inputMsg.getRequests().size() >= InquireConstants.MAX_RECORDS_FETCH) {
					break;
				}
				continue;
			} else {
				break;
			}
		}
		return;
	

	}

	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession,
			InquiryRequestDTO ioMsg) {
		InquirePaymentRequestsDTO inputMsg = (InquirePaymentRequestsDTO)ioMsg; 
		return inputMsg.getRequests();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
			InquireMetaVO metaVo= new InquireMetaVO();
			metaVo.setBusinessEntity("instn_id");
			metaVo.setResultSetClass(InquirePaymentRequest.class);
			metaVo.setMessageClass(InquirePaymentRequestsDTO.class);
			metaVo.setResultSetField("requests");
			return metaVo;
	}

	public void clearResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		InquirePaymentRequestsDTO inputMsg = (InquirePaymentRequestsDTO)ioMsg;
		inputMsg.setRequests(new ArrayList<InquirePaymentRequest>());
		return;
	}

}

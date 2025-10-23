package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.Date;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.CashoutUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.EnquireFundsDTO;
import com.fonepaisa.portal.dto.process.CashoutRequest;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class EnquireFundsTransferImpl extends InquiryImpl implements InquiryRequestInterface{
	static Logger log = Logger.getLogger(EnquireFundsTransferImpl.class.getName());

	@Override
	public String getType() {
		return InquireConstants.FUNDS_TRANSFER_ENQUIRY;
	}
	@Override
	public String getHash(PortalSession portalSession,
			InquiryRequestDTO inquireDto) throws PortalException {
		EnquireFundsDTO inquire = (EnquireFundsDTO) inquireDto;
		return inquire.getId()+Constants.HASH_DELIMITER+inquire.getMerchant_id()+Constants.HASH_DELIMITER
				+inquire.getEvent_id()+Constants.HASH_DELIMITER;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		EnquireFundsDTO request = (EnquireFundsDTO) ioMsg;
		if(request.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)) {
			CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.MERCHANT_ID_INVALID);
			request.setInstn_id(request.getMerchant_id());
		}
		CommonUtil.commonValidation(portalSession, request);
		if(!PropertyImpl.isOperations(portalSession,request.getInstn_id())) {
			request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
		}
		if(!PropertyImpl.isOperations(portalSession,request.getInstn_id())) {
			if(!CommonUtil.isSet(request.getFrom_date()) &&! CommonUtil.isSet(request.getTo_date())
					&& !CommonUtil.isSet(request.getRequest_id()) && !CommonUtil.isSet(request.getBatch_id())) {
				throw new PortalException(PortalException.ONE_OF_THEM_MANDATORY);
			}
		}
		CommonUtil.validateNonMandatoryInput(request.getBatch_id(), TypeConstants.BATCH_ID_LENGTH , PortalException.INVALID_BATCH_ID);
		
		if(CommonUtil.isSet(request.getEvent_id())) {
			if(!request.getEvent_id().equals(AATMAConstants.CASH_OUT)){
				throw new PortalException(PortalException.EVENT_ID_INVALID);			
			}	
		}else {
			request.setEvent_id(AATMAConstants.CASH_OUT);
		}
		CommonUtil.validateNonMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
		CommonUtil.validateNonMandatoryInput(request.getRequest_id(), TypeConstants.REQ_ID_LENGTH, PortalException.REQEST_ID_INVALID);
		if(CommonUtil.isSet(request.getRequest_id())){
			request.setFrom_date("");
			request.setTo_date("");
		}
		if(CommonUtil.isSet(request.getRequest_id()) && PropertyImpl.isOperations(portalSession,request.getInstn_id())) {
			if(!CommonUtil.isSet(request.getMerchant_id())) {
				throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);	
			}
		}
		if(CommonUtil.isSet(request.getRequest_id())){
			log.debug("validate request id");
			if(CashoutUtil.validateRequestId(portalSession, request.getRequest_id(),request.getMerchant_id())) {
				throw new PortalException(PortalException.INVALID_CLIENT_REFERENCE);
			}
			
		}
		if(CommonUtil.isSet(request.getFrom_date())&&request.getFrom_date().length() == Constants.DATE_REQ_FORMAT.length()){
			request.setFrom_date(request.getFrom_date() + Constants.START_TIME_CONSTRAINT);
		}
		if(CommonUtil.isSet(request.getTo_date())&&request.getTo_date().length() == Constants.DATE_REQ_FORMAT.length()){
			request.setTo_date(request.getTo_date() + Constants.END_TIME_CONSTRAINT);
		}
		Date fromDate=CommonUtil.validateNonMandatoryDateFormat(request.getFrom_date(), Constants.DATE_TIME_FORMAT, PortalException.FROM_DATE_INVALID);
		Date endDate=CommonUtil.validateNonMandatoryDateFormat(request.getTo_date(), Constants.DATE_TIME_FORMAT, PortalException.TO_DATE_INVALID);
		if(CommonUtil.isSet(request.getFrom_date())&&CommonUtil.isSet(request.getTo_date())) {
			if (endDate.compareTo(fromDate) < 0) {
				throw new PortalException(PortalException.INVALID_DATE_RANGE);
			}
		}
		
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		EnquireFundsDTO request = (EnquireFundsDTO) ioMsg;
		String[] inclList          = null;
		String[] exclList          = null;
		if(request.getIncl_status_list() != null && !request.getIncl_status_list().trim().isEmpty()){
			inclList = CommonUtil.splitStringOnDelimiter(request.getIncl_status_list(), Constants.COMMA_DELIMITER); 
		}
		if(request.getExcl_status_list() != null && !request.getExcl_status_list().trim().isEmpty()){
			exclList = CommonUtil.splitStringOnDelimiter(request.getExcl_status_list(), Constants.COMMA_DELIMITER);
		}
		log.info("querying data for the data passed "+ request.toString());
		try {
			log.debug(request.getStatus()+request.getBpi_status()+request.getLast_index());
			if(!CommonUtil.isSet(request.getStatus())||( CommonUtil.isSet(request.getBpi_status()) && request.getBpi_status().equals(Constants.SUCCESS))) {
				log.debug("loop 1");
				if(!CommonUtil.isSet(request.getLast_index())){
					log.debug("loop 2");
					if(CommonUtil.isSet(request.getFrom_date()) && CommonUtil.isSet(request.getTo_date())) {
						log.debug("total transfer");
						request.setTotal_transfer_amount(CashoutUtil.calculateTotalTranferredAmount(portalSession,request));
					}
				}
			}
		}catch(PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		ArrayList<PRT> tranList=null;
		try {	
			tranList = (ArrayList<PRT>) CashoutUtil.inquireOnPRT(portalSession,request.getFrom_date(), 
					request.getTo_date(),inclList, exclList, request.getEvent_id(), request.getStatus(),
					request.getMerchant_id(),request.getRequest_id(),request.getBatch_id(),request.getBpi_status(),
					request.getLast_index(),InquireConstants.MAX_RECORDS_FETCH,request.getRequest_id(),
					request.getBank_reference(),request.getUrn());
			request.setMore_exists(Constants.NO);
			if (tranList.size() == InquireConstants.MAX_RECORDS_FETCH){
				request.setMore_exists(Constants.YES);	
				request.setLast_index(tranList.get(InquireConstants.MAX_RECORDS_FETCH-1).getFilter_idx());
			}
			log.info("data fetched "+tranList);
			//request.getStatus()==""||request.getBpi_status().equals(Constants.SUCCESS)||
		}catch(PortalException e){
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		if(CommonUtil.isSet(request.getSign())){
			ArrayList<CashoutRequest> custom_list = new ArrayList<CashoutRequest>();
			for(PRT prt:tranList){
				CashoutRequest indiv_request = new CashoutRequest();
				if(prt.getPayee_addnl_info() != null){
					indiv_request.setAcct_name(prt.getPayee_addnl_info().split("#")[1]);
					indiv_request.setTransfer_type(prt.getPayee_addnl_info().split("#")[0]);
				}
				if(prt.getPayee_address() != null){
					indiv_request.setIfsc_code(prt.getPayee_address().split("#")[0]);
					indiv_request.setAcct_number(prt.getPayee_address().split("#")[1]);
				}
				indiv_request.setPayment_reference(prt.getPayment_reference());
				indiv_request.setRequest_id(prt.getReference());
				if(prt.getBpi_status()==null){
					indiv_request.setStatus(prt.getStatus());
				}else if(prt.getBpi_status()==Constants.BLOCKED){
					indiv_request.setStatus(Constants.PENDING);
				}else if(prt.getBpi_status()==Constants.REVERSED && prt.getRetried_flag()==Constants.Y) {
					indiv_request.setStatus(Constants.RETRIED_WITH_NEFT);
				}
				else{
					indiv_request.setStatus(prt.getBpi_status());
				}
				indiv_request.setAmount(prt.getTransfer_amount());
				indiv_request.setFee_amount(prt.getFee());
				indiv_request.setTotal_amount(prt.getTotal());
				indiv_request.setRequest_date(CommonUtil.convertDateToStringWithTime(prt.getInvoice_date()));
				if( prt.getBank_reference()!=null && !prt.getBank_reference().trim().isEmpty()){
					indiv_request.setUtr_num(prt.getBank_reference());
				}else{
					indiv_request.setUtr_num(prt.getUtr_number());
				}
				if(prt.getBpi_bank_resp_msg() == null || prt.getBpi_bank_resp_msg().trim().isEmpty()){
					indiv_request.setResp_msg(prt.getResponse_msg());
				}else{
					indiv_request.setResp_msg(prt.getBpi_bank_resp_msg());
				}
				indiv_request.setResp_code(prt.getResponse_code());
				custom_list.add(indiv_request);
			}
			request.setTran_list(custom_list);
		}else{
			ArrayList<PRT> tranListParsed = new ArrayList<PRT>();
			for(PRT prt:tranList){
				PRT tran = prt; 
				tran.setInvoice_date_str(CommonUtil.convertDateToStringWithTime(prt.getInvoice_date()));
				tranListParsed.add(tran);
			}
			request.setTran_list(tranListParsed);
		}
		if(request.getTran_list()!=null && !request.getTran_list().isEmpty()){
			request.setResp_code(AATMAConstants.RESPONSE_CODE_SUCCESS);
			request.setResp_msg("SUCCESS");
		}else{
			throw new PortalException(PortalException.NO_ENTRIES_FOR_DATE_RANGE);
		}
		log.info("Inquire funds request : End processing");

	}

	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		EnquireFundsDTO request = (EnquireFundsDTO) ioMsg;
		return request.getTran_list();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(PRT.class);
		metaVo.setMessageClass(EnquireFundsDTO.class);
		metaVo.setResultSetField("tran_list");
		return metaVo;
	}

}

package com.fonepaisa.fpportal.handler;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.InquireFundsDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.dto.process.CashoutRequest;
import com.fonepaisa.portal.exception.PortalException;

@Service("InquireFundsHandler")
public class InquireFundsHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(InquireFundsHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("Inquire funds request : Create Auth Object");
		InquireFundsDTO inquire = (InquireFundsDTO) ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(inquire.getInstn_id());
			authorizeMessageVO.setUserId(inquire.getUser_id());
			authorizeMessageVO.setFmtUserId(inquire.getFmt_user_id());
			authorizeMessageVO.setToken(inquire.getToken());
			if(inquire.getSign()!=null && !inquire.getSign().trim().isEmpty()){
				log.info("Inquire funds request has signb so creating different auth object");		
				String hashInput=inquire.getId()+Constants.HASH_DELIMITER;
				hashInput+=inquire.getMerchant_id()+Constants.HASH_DELIMITER;
				hashInput+=inquire.getEvent_id()+Constants.HASH_DELIMITER;
				authorizeMessageVO.setHashInput(hashInput);
				authorizeMessageVO.setInstnId(inquire.getId());
				authorizeMessageVO.setMsgHash(inquire.getSign());
			}
			log.info("Inquire funds request : Create Auth Object completed " +authorizeMessageVO.toString());
			return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Inquire funds request : Start validation");
		InquireFundsDTO request = (InquireFundsDTO) ioMessage;
		if (request.getToken()== null || request.getToken().trim().isEmpty()){
			if (request.getSign()== null || request.getSign().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (request.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (request.getId() == null || request.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (request.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (request.getMerchant_id() == null || request.getMerchant_id().trim().isEmpty()){
				throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
			}
			if (request.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.MERCHANT_ID_INVALID);
			}
			request.setInstn_id(request.getMerchant_id());
		}else{
			if (request.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (request.getInstn_id() == null || request.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
			}
			if (request.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (request.getUser_id() == null ){
				request.setUser_id("");
			}
			if (request.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if((request.getMerchant_id() == null || request.getMerchant_id().trim().isEmpty()) && !uautDAO.isOperations(request.getInstn_id())){
				request.setMerchant_id(request.getInstn_id());
			}
		}
		
		if(request.getId() == null || request.getId().trim().isEmpty()){
			request.setId(request.getInstn_id());
		}
		if(request.getBatch_id() != null && request.getBatch_id().isEmpty() == false){
			if(!CommonUtil.validateInput(request.getBatch_id(),TypeConstants.BATCH_ID_LENGTH )){
				throw new PortalException(PortalException.INVALID_BATCH_ID);
			}
		}
		if(request.getInstn_id() != null && !uautDAO.isOperations(request.getInstn_id())){
			 request.setMerchant_id(request.getInstn_id());
		}else if(request.getMerchant_id() == null || request.getMerchant_id().trim().isEmpty()){
			request.setMerchant_id(null);
		}
		if(request.getEvent_id() == null || request.getEvent_id().trim().isEmpty() ){
			throw new PortalException(PortalException.EVENT_ID_MANDATORY);
		}
		if(!request.getEvent_id().equals(AATMAConstants.CASH_IN) && !request.getEvent_id().equals(AATMAConstants.CASH_OUT)){
			throw new PortalException(PortalException.EVENT_ID_INVALID);			
		}
		if(request.getId() == null || !CommonUtil.validateInput(request.getId(),TypeConstants.INSTITUTION_LENGTH )){
			throw new PortalException(PortalException.INVALID_PROG_ID);
		}
		if(request.getMerchant_id() != null){
			if(!CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
				throw new PortalException(PortalException.INVALID_MERCHANT_ID);
			}
		}
		if(!request.getId().equals(request.getInstn_id())){
			if(!uautDAO.checkMerchantBelongsToAgg(request.getId(),request.getInstn_id())){
				throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
			}
		}
		if(request.getStatus() == null || request.getStatus().trim().isEmpty() ){
			request.setStatus(null);
		}
		if(request.getRequest_id() != null && !request.getRequest_id().isEmpty()){
			if(!CommonUtil.validateInput(request.getRequest_id(),TypeConstants.REQ_ID_LENGTH )){
				throw new PortalException(PortalException.REQEST_ID_INVALID);
			}
		}else{
			request.setRequest_id(null);
		}

		if(request.getRequest_id() == null || request.getRequest_id().trim().isEmpty()){
			request.setRequest_id(null);
		}
		Date startDateJava = null;
		Date endDateJava = null;
		DateFormat dateFormat = new SimpleDateFormat(Constants.CALC_TDR_DF);
		if(request.getFrom_date() != null && !request.getFrom_date().isEmpty()){
			if(request.getFrom_date().length() != Constants.CALC_TDR_DF.length()){
				throw new PortalException(PortalException.FROM_DATE_INVALID);
			}
			
			dateFormat.setLenient(false);
		    try{
		    	startDateJava = dateFormat.parse(request.getFrom_date().trim());
		    }
		    catch(Exception e){
		    	throw new PortalException(PortalException.FROM_DATE_INVALID);
		    }
		}
		if(request.getTo_date() != null && !request.getTo_date().isEmpty()){
			if(request.getTo_date().length() != Constants.CALC_TDR_DF.length()){
				throw new PortalException(PortalException.TO_DATE_INVALID);
			}
			dateFormat.setLenient(false);
		    try{
		    	endDateJava = dateFormat.parse(request.getTo_date().trim());
		    }
		    catch(Exception e){
		    	throw new PortalException(PortalException.TO_DATE_INVALID);
		    }
		}
		if(startDateJava!=null && endDateJava!=null){
			    long diff = startDateJava.getTime() - endDateJava.getTime();
			    long x = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
			    log.info("Number of days"+x);
			    if(endDateJava.compareTo(startDateJava) == -1){
					throw new PortalException(PortalException.INVALID_DATE_RANGE);
				}
		} 
		if(startDateJava == null && endDateJava == null && request.getRequest_id() == null && !uautDAO.isOperations(request.getInstn_id())){
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}
		if(request.getRequest_id()!=null){
			request.setFrom_date(null);
			request.setTo_date(null);
		}
		log.info("Inquire funds request : end validation");
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Inquire funds request : Start processing");
		InquireFundsDTO request = (InquireFundsDTO) ioMessage;
		java.sql.Date startDateSql = null;
		java.sql.Date endDateSql   = null;
		String[] inclList          = null;
		String[] exclList          = null;
		if(request.getFrom_date() != null && !request.getFrom_date().isEmpty()){
			DateFormat dateFormat = new SimpleDateFormat(Constants.CALC_TDR_DF);
			dateFormat.setLenient(false);
		    try{	
		    	Date startDateJava = dateFormat.parse(request.getFrom_date().trim());
		    	startDateSql = new java.sql.Date(CommonUtil.setDateStart(startDateJava).getTime());
		    }
		    catch(Exception e){
		    	throw new PortalException(PortalException.START_DATE_INVALID);
		    }
		}
		if(request.getTo_date() != null && !request.getTo_date().isEmpty()){
			DateFormat dateFormat = new SimpleDateFormat(Constants.CALC_TDR_DF);
			dateFormat.setLenient(false);
		    try{	
		    	Date endDateJava = dateFormat.parse(request.getTo_date().trim());
		    	endDateSql = new java.sql.Date(CommonUtil.setDateEnd(endDateJava).getTime());		    	
		    }
		    catch(Exception e){
		    	throw new PortalException(PortalException.END_DATE_INVALID);
		    }
		}
		if(request.getIncl_status_list() != null && !request.getIncl_status_list().trim().isEmpty()){
			inclList = request.getIncl_status_list().split(Pattern.quote(",")); 
		}
		if(request.getExcl_status_list() != null && !request.getExcl_status_list().trim().isEmpty()){
			exclList = request.getExcl_status_list().split(Pattern.quote(",")); 
		}
		log.info("querying data for the data passed "+ request.toString());
		ArrayList<PRT> tranList = (ArrayList<PRT>) uautDAO.inquireOnPRT(startDateSql, endDateSql,
				inclList, exclList, request.getEvent_id(), request.getStatus(),request.getMerchant_id(),
				request.getRequest_id(),request.getBatch_id());
		log.info("data fetched "+tranList);
		
		if(request.getSign() != null && request.getSign().trim().isEmpty() == false){
			if(request.getEvent_id().equals(AATMAConstants.CASH_OUT)){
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
					}else{
						indiv_request.setStatus(prt.getBpi_status());
					}
					indiv_request.setAmount(prt.getTransfer_amount());
					indiv_request.setFee_amount(prt.getFee());
					indiv_request.setTotal_amount(prt.getTotal());
					indiv_request.setRequest_date(com.fonepaisa.portal.common.CommonUtil.convertDateToStringWithTime(prt.getInvoice_date()));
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
				request.setTran_list(tranList);
			}
		}else{
			ArrayList<PRT> tranListParsed = new ArrayList<PRT>();
			for(PRT prt:tranList){
				PRT tran = prt; 
				tran.setInvoice_date_str(com.fonepaisa.portal.common.CommonUtil.convertDateToStringWithTime(prt.getInvoice_date()));
				tranListParsed.add(tran);
			}
			request.setTran_list(tranListParsed);
		}
		if(request.getTran_list()!=null && !request.getTran_list().isEmpty()){
			request.setResp_code(AATMAConstants.RESPONSE_CODE_SUCCESS);
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}else{
			throw new PortalException(PortalException.NO_ENTRIES_FOR_DATE_RANGE);
		}
		log.info("Inquire funds request : End processing");
		return request;
	}
}

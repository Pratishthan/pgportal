package com.fonepaisa.fpportal.handler;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FundsAddDTO;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.exception.PortalException;

@Service("FundsAddHandler")
public class FundsAddHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	@Autowired
	AsyncCallerService asyncCallerService;

	static Logger log = Logger.getLogger(FundsAddHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("fundsAddObj funds request : Create Auth Object");
		FundsAddDTO fundsAddObj = (FundsAddDTO) ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(fundsAddObj.getInstn_id());
			authorizeMessageVO.setUserId(fundsAddObj.getUser_id());
			authorizeMessageVO.setFmtUserId(fundsAddObj.getFmt_user_id());
			authorizeMessageVO.setToken(fundsAddObj.getToken());
			if(fundsAddObj.getSign()!=null && fundsAddObj.getSign().trim().isEmpty()){
				log.info("fundsAddObj funds request has signb so creating different auth object");		
				String hashInput=fundsAddObj.getId()+Constants.HASH_DELIMITER;
				hashInput+=fundsAddObj.getInstn_id();
				hashInput+=fundsAddObj.getUrn();
				authorizeMessageVO.setHashInput(hashInput);
				authorizeMessageVO.setInstnId(fundsAddObj.getId());
				authorizeMessageVO.setMsgHash(fundsAddObj.getSign());
			}
			log.info("fundsAddObj funds request : Create Auth Object completed " +authorizeMessageVO.toString());
			return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("fundsAddObj funds request : Start validation");
		FundsAddDTO request = (FundsAddDTO) ioMessage;
		Date payDateJava = null; 
		if(request.getPayment_date() != null && !request.getPayment_date().isEmpty()){
			DateFormat dateFormat = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
			dateFormat.setLenient(false);
		    try{
		    	payDateJava = dateFormat.parse(request.getPayment_date().trim());
		    }
		    catch(Exception e){
		    	e.printStackTrace();
		    	throw new PortalException(PortalException.PAYMENT_DATE_INVALID);
		    }
		}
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
		}else{
			if (request.getToken() == null){
				request.setToken("");
			}
			if (request.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (request.getInstn_id() == null || request.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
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
		}
		if(request.getId() == null || request.getId().trim().isEmpty()){
			request.setId(request.getInstn_id());
		}
		if(!request.getId().equals(request.getInstn_id())){
			uautDAO.checkMerchantBelongsToAgg(request.getId(),request.getInstn_id());
		}
		if(!uautDAO.isOperations(request.getInstn_id())){
			request.setMerchant_id(request.getInstn_id());
		}else if(request.getMerchant_id() == null || request.getMerchant_id().trim().isEmpty()){
			throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
		}
		if(request.getStatus() == null || request.getStatus().trim().isEmpty() ){
			throw new PortalException(PortalException.STATUS_MANDATORY);
		}
		if(request.getStatus().equals(Constants.FUNDS_ADD_APPROVED)
				|| request.getStatus().equals(Constants.FUNDS_ADD_REJECTED)){
			if(!uautDAO.isOperations(request.getInstn_id())){
				throw new PortalException(PortalException.MERCHANT_NOT_ALLOWED_FOR_THIS_REQUEST);
			}
		}else if(request.getStatus().equals(Constants.FUNDS_ADD_REQUEST)){
			if(payDateJava == null){
				throw new PortalException(PortalException.PAYMENT_DATE_MANDATORY);
			}
		}else{
			throw new PortalException(PortalException.STATUS_INVALID);
		}
		if(request.getUrn() != null && !request.getUrn().isEmpty()){
			if(!CommonUtil.validateInput(request.getUrn(),TypeConstants.REQ_ID_LENGTH )){
				throw new PortalException(PortalException.INVALID_REQUEST_ID);
			}
		}else{
			throw new PortalException(PortalException.URN_MANDATORY);
		}
		log.info("fundsAddObj funds request : end validation");
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("fundsAddObj funds request : Start process");
		FundsAddDTO request = (FundsAddDTO) ioMessage;
		if(request.getStatus().equals(Constants.FUNDS_ADD_REQUEST)){
			
			String acctsPayableMerchId = "";
			if(CommonUtil.isSet(request.getRequest_instn_id())){
				//TODO to be modified later only for immediate golive fro Bagri
				acctsPayableMerchId = request.getRequest_instn_id();
			}else{
				acctsPayableMerchId = uautDAO.fetch_1(uautDAO, Constants.FP_PAYABLE_MERCHANT_ID_KEY).getValue();
			
			}
			Calendar cal = Calendar.getInstance();
			String batch_id = cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4);
			String device_id 	= request.getDevice_id();
			BigDecimal amt 		= new BigDecimal(request.getAmount());
			if(request.getDevice_id()==null || request.getDevice_id().trim().isEmpty()){
				device_id =  AATMAConstants.PORTAL_DEVICE_TYPE;
			}
			String orignator_entity;
			if(request.getSign() == null || request.getSign().trim().isEmpty()){
				orignator_entity = request.getInstn_id(); 
			}else{
				orignator_entity = request.getId();
			}
			java.sql.Date payDateSql = null;
			DateFormat dateFormat = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
			dateFormat.setLenient(false);
		    try{
		    	Date payDateJava = dateFormat.parse(request.getPayment_date().trim());
		    	payDateSql 		 = new java.sql.Date(payDateJava.getTime());
		    }
		    catch(Exception e){
		    	e.printStackTrace();
		    	throw new PortalException(PortalException.PAYMENT_DATE_INVALID);
		    }
			if(!uautDAO.check_request_id_exist(request.getMerchant_id(),request.getUrn(),AATMAConstants.CASH_IN)){
				PRT prtObj = new PRT();
				prtObj.setTxn_type(AATMAConstants.ADVICE_COMMISSION);
				prtObj.setEvent_id(AATMAConstants.CASH_IN);
				prtObj.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
				prtObj.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
				
				prtObj.setBatch_id(batch_id);
				prtObj.setSerial_num(String.format("%3s", (new Integer(0)).toString()).replace(' ', '0'));
				prtObj.setOrig_device_id(device_id);
				prtObj.setInstn_id(request.getMerchant_id());
				prtObj.setStore_id(request.getStore_id());
				prtObj.setUser_id(request.getUser_id());
				prtObj.setFmt_user_id(request.getFmt_user_id());
				prtObj.setTransfer_amount(amt);
				prtObj.setReference(request.getUrn());
				prtObj.setInvoice_amt(amt);
				prtObj.setFee(new BigDecimal(0));
				prtObj.setTotal(amt);
				prtObj.setInvoice_date(payDateSql);
				prtObj.setNote(request.getUrn());
				
				prtObj.setPayee_instn_id(acctsPayableMerchId);
				prtObj.setPayee_address_type(AATMAConstants.MERCHANT_WALLET);
				prtObj.setPayee_address(request.getMerchant_id());
				prtObj.setPayee_amt(amt);
				
				prtObj.setPayer_address_type(AATMAConstants.ADVICE);
				prtObj.setPayer_pg_id(AATMAConstants.YBL_ID);
				prtObj.setPayer_pg_reference(request.getUrn());
				prtObj.setPayer_amt(amt);
				
				prtObj.setStatus(request.getStatus().charAt(0));
				uautDAO.insertOrUpdateRecord(prtObj, AATMAConstants.INSERT);
				request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
				asyncCallerService.sendNotifForPRT(prtObj, Constants.FUNDS_ADD_REQ_NOTIF);
			}else{
				throw new PortalException(PortalException.DUPLICATE_URN);
			}
		}else if(request.getStatus().equals(Constants.FUNDS_ADD_APPROVED) 
				|| request.getStatus().equals(Constants.FUNDS_ADD_REJECTED)){
			try{
				List<PRT> resList 		= uautDAO.inquireOnPRT(null, null, null, null, AATMAConstants.CASH_IN, Constants.FUNDS_ADD_REQUEST, request.getMerchant_id(), request.getUrn(),null);
				if(resList != null && !resList.isEmpty()){
						PRT prtObj = resList.get(0);
						if(request.getStatus().equals(Constants.FUNDS_ADD_APPROVED)){
							ProcessPaymentVO payVo  = CommonUtil.createProcessPaymentVO(prtObj);
							payVo.setInstnId(request.getInstn_id());
							payVo.setUserId(request.getUser_id());
							payVo.setToken(request.getToken());
							payVo.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
							aatmaRequestsUtil.processPayment(payVo,uautDAO);
							request.setResp_code(payVo.getResponseCode());
							request.setResp_msg(payVo.getResponseMsg());
							request.setPay_ref(payVo.getPaymentReference());
							if(payVo.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
								prtObj.setPayment_reference(request.getPay_ref());
								prtObj.setStatus(request.getStatus().charAt(0));
								prtObj.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
								prtObj.setLast_edited_by(request.getInstn_id()+"__"+request.getUser_id());
								uautDAO.insertOrUpdateRecord(prtObj, "U");
								asyncCallerService.sendNotifForPRT(resList.get(0), Constants.FUNDS_ADD_APPR_NOTIF);	
							}
						}else{
							request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
							request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
							prtObj.setStatus(request.getStatus().charAt(0));
							prtObj.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
							prtObj.setLast_edited_by(request.getInstn_id()+"__"+request.getUser_id());
							uautDAO.insertOrUpdateRecord(prtObj, "U");
						}
				}else{
					throw new PortalException(PortalException.INVALID_URN);	
				}
			}catch(Exception e ){
				e.printStackTrace();
				request.setResp_code("7999");
				request.setResp_msg("System ERROR!!!");
			}		
		}
		return request;
	}
	
}

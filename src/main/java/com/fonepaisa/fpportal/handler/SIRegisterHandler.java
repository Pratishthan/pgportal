package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.persistence.PropertyHandler;
import com.fonepaisa.fpportal.vo.RequestPaymentMsgVO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.SizeConstants;
import com.fonepaisa.portal.dto.SIRequestRegisterDTO;
import com.fonepaisa.portal.exception.PortalException;

@Service("siRegister")
public class SIRegisterHandler implements ServiceRequestHandlerInterface{
    @Autowired
    private UautDAO uautDAO;
    
    static Logger log = Logger.getLogger(SIRegisterHandler.class.getName());
    
    @Override
    public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
        log.info("starting si register auth");
        SIRequestRegisterDTO siReqRegDTO = (SIRequestRegisterDTO) ioMessage;
        AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
        authorizeMessageVO.setInstnId(siReqRegDTO.getId());
        authorizeMessageVO.setUserId("");
        authorizeMessageVO.setToken("");
        authorizeMessageVO.setMsgHash(siReqRegDTO.getSign());
        
        String hashInput="";
        hashInput+=siReqRegDTO.getId()+Constants.HASH_DELIMITER;
        hashInput+=siReqRegDTO.getMerchant_id()+Constants.HASHDELIMITER;
        hashInput+=siReqRegDTO.getInvoice_id()+Constants.HASHDELIMITER;
        hashInput+=CommonUtil.decimalString(siReqRegDTO.getAmount())+Constants.HASHDELIMITER;
        
        authorizeMessageVO.setHashInput(hashInput);
        log.info("si register Auth Object completed");
        return authorizeMessageVO;
    }

    @Override
    public void validate(Object ioMessage) throws PortalException {
        log.info("starting si register validation");
        SIRequestRegisterDTO siReqRegDTO = (SIRequestRegisterDTO) ioMessage;
        
        if(!CommonUtil.isSet(siReqRegDTO.getId())){
            throw new PortalException(PortalException.ID_MANDATORY);
        }
        if(CommonUtil.regexValidation(siReqRegDTO.getId(),Constants.INVALID_ALPHA_NUMERIC)){
            throw new PortalException(PortalException.ID_INVALID);
        }
        if(!CommonUtil.isSet(siReqRegDTO.getMerchant_id())){
            throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
        }
        if(CommonUtil.regexValidation(siReqRegDTO.getMerchant_id(),Constants.INVALID_ALPHA_NUMERIC)){
            throw new PortalException(PortalException.MERCHANT_ID_INVALID);
        }
        if(!CommonUtil.isSet(siReqRegDTO.getInvoice_id())){
            throw new PortalException(PortalException.INVOICE_ID_MANDATORY);
        }
        if(CommonUtil.regexValidation(siReqRegDTO.getInvoice_id(),Constants.PROHIBITED_CHARACTERS)){
            throw new PortalException(PortalException.INVOICE_ID_INVALID);
        }
        if(!CommonUtil.isSet(siReqRegDTO.getCallback_url().trim())){
            throw new PortalException(PortalException.CALLBACK_SUCCESS_MANDATORY);
        }
        if(!CommonUtil.isSet(siReqRegDTO.getCallback_failure_url().trim())){
            throw new PortalException(PortalException.CALLBACK_FAILURE_MANDATORY);
        }
        if(siReqRegDTO.getAmount()==null){
            throw new PortalException(PortalException.AMOUNT_MANDATORY);
        }
        if(siReqRegDTO.getAmount()!= null && siReqRegDTO.getAmount()<=0){
            throw new PortalException(PortalException.AMOUNT_LESS_THAN_ZERO);
        }
        if(siReqRegDTO.getNote() != null && (siReqRegDTO.getNote()).trim().isEmpty() == false &&
                CommonUtil.regexValidation((siReqRegDTO.getNote()).trim(),Constants.PROHIBITED_CHARACTERS)){
            throw new PortalException(PortalException.INVALID_NOTE);
        }
        if(siReqRegDTO.getConsumer_reference()!=null && (siReqRegDTO.getConsumer_reference()).trim().isEmpty() == false &&
                CommonUtil.regexValidation((siReqRegDTO.getConsumer_reference()).trim(),Constants.PROHIBITED_CHARACTERS)){
            throw new PortalException(PortalException.CONSUMER_ID_INVALID);
        }
        validateSizes(siReqRegDTO);
        
        log.info("ending si register validation");
    
    }

    public void validateSizes(SIRequestRegisterDTO siReq) throws PortalException {
        if (siReq.getId().length() > SizeConstants.ID_SIZE) {
            throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
        }
        if (siReq.getInvoice_id().length() > SizeConstants.INVOICE_SIZE) {
            throw new PortalException(PortalException.INVALID_INVOICE);
        }
        if (siReq.getMerchant_id().length() > SizeConstants.MERCHANT_SIZE) {
            throw new PortalException(PortalException.MERCHANT_ID_INVALID);
        }
        if (siReq.getSign().length() > SizeConstants.SIGN_SIZE) {
            throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
        }
        if (siReq.getNote().length() > SizeConstants.NOTE_SIZE) {
            throw new PortalException(PortalException.INVALID_NOTE);
        }
        if (siReq.getMobile_no() != null
                && siReq.getMobile_no().length() > SizeConstants.MOBILENO_SIZE) {
            throw new PortalException(PortalException.MOBILENUMBER_INVALID);
        }
        if (siReq.getEmail() != null
                && siReq.getEmail().length() > SizeConstants.EMAIL_SIZE) {
            throw new PortalException(PortalException.INVALID_EMAIL);
        }
        if (siReq.getAddnl_info() != null
                && siReq.getAddnl_info().length() > SizeConstants.ADDITIONAL_DETAIL_SIZE) {
            throw new PortalException(
                    PortalException.INVALID_ADDNL_INFO);
        }
        return;

    }
    @Override
    public Object process(Object ioMessage) throws PortalException {
        log.info("starting si register process");
        SIRequestRegisterDTO siReqRegDTO = (SIRequestRegisterDTO) ioMessage;
        
        if(!uautDAO.doesExistsSIForInvoice(siReqRegDTO.getMerchant_id(), siReqRegDTO.getInvoice_id())){
            throw new PortalException(PortalException.SI_FOR_THIS_INVOICE_ALREADY_EXISTS);
        }
        siReqRegDTO.setStatus("");
        siReqRegDTO.setSi_token(uautDAO.registerSIRequest(siReqRegDTO, null, true));
        RequestPaymentMsgVO requestPaymentMsg = new RequestPaymentMsgVO();
        
        if(uautDAO.registerSITranRequest(siReqRegDTO, null, true)==true){
            
            requestPaymentMsg.setId(siReqRegDTO.getId());
            requestPaymentMsg.setMerchantId(siReqRegDTO.getMerchant_id());
            requestPaymentMsg.setMerchantDisplay(siReqRegDTO.getMerchant_display());
            
            ProcessPaymentVO paymentVo = new ProcessPaymentVO();
            paymentVo.setInvoiceAmt(siReqRegDTO.getAmount());
            paymentVo.setTotal(siReqRegDTO.getAmount());
            paymentVo.setReference(siReqRegDTO.getInvoice_id());
            paymentVo.setNote(siReqRegDTO.getNote());

            requestPaymentMsg.setPaymentVo(paymentVo);
            requestPaymentMsg.setCallBackFailureUrl(PropertyHandler.fetchSICallBackFailureURL(uautDAO));
            requestPaymentMsg.setCallBackUrl(PropertyHandler.fetchSICallBackURL(uautDAO));
            requestPaymentMsg.setConsumerRef(siReqRegDTO.getConsumer_reference());
            requestPaymentMsg.setMobileNo(siReqRegDTO.getMobile_no());
            requestPaymentMsg.seteMail(siReqRegDTO.getEmail());
            requestPaymentMsg.setSign(siReqRegDTO.getSign());
            requestPaymentMsg.setMsgHash(siReqRegDTO.getSign());
            JSONObject addnl_info = new JSONObject();
            try {
                CommonUtil.addValueToJsonObject(addnl_info, Constants.SI_VALUE, siReqRegDTO.getSi_token());
            } catch (ParseException e1) {
                e1.printStackTrace();
            }
            requestPaymentMsg.setAddnl_info(addnl_info.toJSONString());
            requestPaymentMsg.setPgUrl(PropertyHandler.fetchSIURL(uautDAO));
        }else{
            throw new PortalException(PortalException.SYSTEM_ERROR);
        }
        log.info("ending si register process");
        return requestPaymentMsg;
    }

}

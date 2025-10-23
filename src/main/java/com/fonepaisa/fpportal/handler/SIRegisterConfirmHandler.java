package com.fonepaisa.fpportal.handler;

import java.io.IOException;
import java.security.GeneralSecurityException;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.core.SIMT;
import com.fonepaisa.portal.db.core.SITT;
import com.fonepaisa.portal.dto.SIRequestRegisterDTO;
import com.fonepaisa.portal.exception.PortalException;

@Service("siRegisterConfirm")
public class SIRegisterConfirmHandler implements ServiceRequestHandlerInterface {
    @Autowired
    private UautDAO uautDAO;
    
    static Logger log = Logger.getLogger(SIRegisterConfirmHandler.class.getName());
    
    @Override
    public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
        log.info("starting si register confirm auth");
        SIRequestRegisterDTO siReqRegDTO = (SIRequestRegisterDTO) ioMessage;
        
        String hashInput=Constants.HASHDELIMITER;
        hashInput+=siReqRegDTO.getInvoice_id()+Constants.HASHDELIMITER;
        hashInput+=siReqRegDTO.getPayment_reference()+Constants.HASHDELIMITER;
        
        try {
            if(uautDAO.verifySign(siReqRegDTO.getSign(), hashInput)){
                log.debug("Request has been authorised successfully");
            }else{
                throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
            }
        } catch (GeneralSecurityException | IOException e) {
            throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
        }
        log.info("si register confirm Auth Object completed");
        return null;
    }

    @Override
    public void validate(Object ioMessage) throws PortalException {
        log.info("starting si register confirm validation");
        SIRequestRegisterDTO siReqRegDTO = (SIRequestRegisterDTO) ioMessage;
        
        if(!CommonUtil.isSet(siReqRegDTO.getId())){
            throw new PortalException(PortalException.INSTN_ID_MANDATORY);
        }
        if(!CommonUtil.isSet(siReqRegDTO.getMerchant_id())){
            throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
        }
        if(!CommonUtil.isSet(siReqRegDTO.getInvoice_id())){
            throw new PortalException(PortalException.INVOICE_ID_MANDATORY);
        }
        if(!CommonUtil.isSet(siReqRegDTO.getPayment_reference())){
            throw new PortalException(PortalException.PAYMENT_REFERENCE_MANDATORY);
        }
        if(!CommonUtil.isSet(siReqRegDTO.getSign())){
            throw new PortalException(PortalException.INVALID_SIGN);
        }
        if(!CommonUtil.isSet(siReqRegDTO.getStatus())){
            throw new PortalException(PortalException.STATUS_MANDATORY);
        }
        if(siReqRegDTO.getAmount()<=0){
            throw new PortalException(PortalException.AMOUNT_LESS_THAN_ZERO);
        }
        log.info("ending si register confirm validation");
    }

    @Override
    public Object process(Object ioMessage) throws PortalException {
        log.info("starting si register confirm process");
        SIRequestRegisterDTO siReqRegDTO = (SIRequestRegisterDTO) ioMessage;
        
        if(!uautDAO.doesExistsSIForInvoice(siReqRegDTO.getMerchant_id(), siReqRegDTO.getInvoice_id())){
            SITT sittRec = uautDAO.fetchSITranForInvoice(siReqRegDTO.getInvoice_id());
            log.info("sitt rec "+sittRec.toString());
            uautDAO.registerSITranRequest(siReqRegDTO, sittRec, false);
            
            SIMT simtRec = uautDAO.fetchSIForInvoice(siReqRegDTO.getMerchant_id(), siReqRegDTO.getInvoice_id());
            log.info("simt rec "+simtRec.toString());
            if(siReqRegDTO.getStatus().equalsIgnoreCase(Constants.SUCCESS)){
                siReqRegDTO.setCallback_url(simtRec.getCallback_url());
                siReqRegDTO.setStatus(Character.toString(Constants.SI_RECORD_ACTIVE));
            }else{
                siReqRegDTO.setCallback_url(simtRec.getCallback_failure_url());
                siReqRegDTO.setCallback_url(simtRec.getCallback_failure_url());
                siReqRegDTO.setStatus(Character.toString(Constants.SI_RECORD_DISABLE));
            }
            //siReqRegDTO.setSi_token(simtRec.getSi_token());
            siReqRegDTO.setAddnl_info(uautDAO.createMessageString(simtRec.getAddnl_info()));
            uautDAO.registerSIRequest(siReqRegDTO, simtRec, false);
            if(siReqRegDTO.getStatus().equalsIgnoreCase(Character.toString(Constants.SI_RECORD_ACTIVE))){
                siReqRegDTO.setStatus(Constants.SUCCESS);
                siReqRegDTO.setSi_token(simtRec.getSi_token());
            }else{
                siReqRegDTO.setStatus(Constants.FAILED);
                siReqRegDTO.setSi_token("");
            }
            
            siReqRegDTO.setCard_display("");
            siReqRegDTO.setCard_addnl_detail("");
        }
        log.info("ending si register process");
        return siReqRegDTO;
    }

}

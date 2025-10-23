package com.fonepaisa.portal.impl.process;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.HttpRequestHandler;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.SizeConstants;
import com.fonepaisa.portal.common.StandingInstructionUtil;
import com.fonepaisa.portal.db.core.SIMT;
import com.fonepaisa.portal.db.core.SITT;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.RequestPaymentMessageDTO;
import com.fonepaisa.portal.dto.process.SIExecuteRequestDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class SIExecuteRequestProcessImpl extends ProcessImpl implements ProcessRequestInterface {
    static Logger log = Logger.getLogger(SIExecuteRequestProcessImpl.class.getName());
    
    @Override
    public String getType() {
        return ProcessRequestConstants.SI_REQUEST_EXECUTE;
    }
    @Override
    public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
            throws PortalException {
        SIExecuteRequestDTO siReqRegDTO =  (SIExecuteRequestDTO) ioMsg;
        String hashInput="";
        hashInput+=siReqRegDTO.getId()+Constants.HASH_DELIMITER;
        hashInput+=siReqRegDTO.getMerchant_id()+Constants.HASHDELIMITER;
        hashInput+=siReqRegDTO.getInvoice_id()+Constants.HASHDELIMITER;
        hashInput+=CommonUtil.decimalString(siReqRegDTO.getAmount())+Constants.HASHDELIMITER;
        hashInput+=siReqRegDTO.getSi_token()+Constants.HASHDELIMITER;
        return hashInput;
    }
    @Override
    public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
        SIExecuteRequestDTO processDTO = (SIExecuteRequestDTO) ioMsg;
        
        StandingInstructionUtil.commonValidations(processDTO);
        
        if(!CommonUtil.isSet((processDTO.getInvoice_id()).trim())){
            throw new PortalException(PortalException.INVOICE_ID_MANDATORY);
        }
        if(CommonUtil.regexValidation(processDTO.getInvoice_id(),Constants.PROHIBITED_CHARACTERS)){
            throw new PortalException(PortalException.INVOICE_ID_INVALID);
        }
        if(!CommonUtil.isSet(processDTO.getSign())){
            throw new PortalException(PortalException.INVALID_SIGN);
        }
        StandingInstructionUtil.validateSizes(processDTO);
        
        return;
    }

    @Override
    public void process(PortalSession portalSession, ProcessDTO ioMsg)
            throws PortalException, NoSuchAlgorithmException {
        SIExecuteRequestDTO processDTO = (SIExecuteRequestDTO) ioMsg;
        
        SIMT simtRec = StandingInstructionUtil.fetchSIForToken(portalSession, processDTO.getSi_token()); 
        
        if(simtRec != null){
            if((simtRec.getSi_enable_flg() !=null && simtRec.getSi_enable_flg().equals(Constants.SI_RECORD_ENABLE)) &&
                    (simtRec.getStatus_flg() !=null && simtRec.getStatus_flg().equals(Constants.SI_RECORD_ACTIVE))){
                log.debug("simt rec "+simtRec.toString());
                // insert a sitt record for the execute si  
                SITT sittRec = StandingInstructionUtil.fetchSITranForInvoice(portalSession, processDTO.getInvoice_id());
                if(sittRec == null){
                    
                    //StandingInstructionUtil.processSIExecuteRequest(portalSession, processDTO, null, Constants.INSERT);
                    RequestPaymentMessageDTO requestPaymentMsg = new RequestPaymentMessageDTO();
                    requestPaymentMsg.setId(simtRec.getId());
                    requestPaymentMsg.setMerchant_id(simtRec.getMerchant_id());
                    requestPaymentMsg.setMerchant_display(simtRec.getMerchant_display());
                    requestPaymentMsg.setConsumer_ref(simtRec.getConsumer_reference());
                    requestPaymentMsg.setMobileNo(simtRec.getMobile_no());
                    requestPaymentMsg.setEmail(simtRec.getEmail());
                    requestPaymentMsg.setInvoiceAmount(processDTO.getAmount());
                    requestPaymentMsg.setAmount(processDTO.getAmount());
                    requestPaymentMsg.setInvoice(processDTO.getInvoice_id());
                    requestPaymentMsg.setNote(processDTO.getNote());
    
                    requestPaymentMsg.setSave(Constants.SAVED_CARD_EXISTS);
                    requestPaymentMsg.setExecute_txn_id(simtRec.getTxn_id());
                    requestPaymentMsg.setSign(processDTO.getSign());
                    
                    JSONObject addnl_info = new JSONObject();
                    try {
                        CommonUtil.addValueToJsonObject(addnl_info, Constants.SI_VALUE, processDTO.getSi_token());
                    } catch (ParseException e1) {
                        e1.printStackTrace();
                    }
                    requestPaymentMsg.setAddnl_info(addnl_info.toJSONString());
                    
                    String siUrl = PropertyImpl.fetchProperty(portalSession, Constants.SI_API_URL);
                    
                    try{
                        log.debug("request message "+requestPaymentMsg.toString());
                        String requestMsg = CommonUtil.createJsonStrFromObj(requestPaymentMsg);
                        log.debug("requesting string " + requestMsg);
                        String response = HttpRequestHandler.sendHttpPOSTRequest(requestMsg, siUrl, null);
                        log.info("response string " + response);
                        SIExecuteRequestDTO responseDTO = new SIExecuteRequestDTO();
                        ObjectMapper objectMapper = new ObjectMapper();
                        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                        
                        responseDTO = objectMapper.readValue(response,SIExecuteRequestDTO.class);
                        
                        processDTO.setPayment_date(responseDTO.getPayment_date());
                        processDTO.setPayment_reference(responseDTO.getPayment_reference());
                        processDTO.setPayment_type(responseDTO.getPayment_type());
                        processDTO.setStatus(responseDTO.getStatus());
                        processDTO.setTxn_id(responseDTO.getTxn_id());
                        
                        StandingInstructionUtil.processSIExecuteRequest(portalSession, processDTO, sittRec, Constants.INSERT);

                        processDTO.setCard_display(simtRec.getCard_display());
                        processDTO.setMerchant_display(simtRec.getMerchant_display());
                        processDTO.setMobile_no(simtRec.getMobile_no());
                        processDTO.setEmail(simtRec.getEmail());
                        processDTO.setConsumer_reference(simtRec.getConsumer_reference());
                        processDTO.setCard_addnl_detail(simtRec.getCard_addnl_detail());
                        processDTO.setSign(responseDTO.getSign());
                        processDTO.setError(responseDTO.getError());
                        processDTO.setError_msg(responseDTO.getError_msg());
                        
                    } catch (JsonProcessingException e) {
                        e.printStackTrace();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }else{
                    processDTO.setError(PortalException.getCode(PortalException.SI_FOR_THIS_INVOICE_ALREADY_EXISTS));
                    processDTO.setError_msg(PortalException.getDescription(PortalException.SI_FOR_THIS_INVOICE_ALREADY_EXISTS));
                }
            }else{
                processDTO.setError(PortalException.getCode(PortalException.SI_FOR_TOKEN_NOT_ACTIVE));
                processDTO.setError_msg(PortalException.getDescription(PortalException.SI_FOR_TOKEN_NOT_ACTIVE));
            }
        }else{
            processDTO.setError(PortalException.getCode(PortalException.SI_FOR_THIS_TOKEN_NOT_EXISTS));
            processDTO.setError_msg(PortalException.getDescription(PortalException.SI_FOR_THIS_TOKEN_NOT_EXISTS));
        }
        
    }

    @Override
    public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
        return null;
    }
    
}

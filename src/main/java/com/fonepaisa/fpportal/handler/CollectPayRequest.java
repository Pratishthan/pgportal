package com.fonepaisa.fpportal.handler;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.jasypt.commons.CommonUtils;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PayRequestDTO;
import com.fonepaisa.fpportal.dto.PaymentCancelDTO;
import com.fonepaisa.fpportal.dto.TransactionInquireDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.exception.PortalException;
@Service("collectPayRequest")
public class CollectPayRequest implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
    @Autowired
    UIService uiService;

	static Logger log = Logger.getLogger(CollectPayRequest.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)throws PortalException {
		log.info("CollectPayment : Create Auth Object");
		PayRequestDTO paymentRequestDto=(PayRequestDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		/*
		 * Signature inputs. 
		 * id|merchant_id|invoice|
		 * */
		authorizeMessageVO.setInstnId(paymentRequestDto.getId());
		authorizeMessageVO.setUserId("");
		authorizeMessageVO.setMsgHash(paymentRequestDto.getSign());
		String hashInput=paymentRequestDto.getId()+Constants.HASH_DELIMITER;
		hashInput+=paymentRequestDto.getMerchant_id()+Constants.HASH_DELIMITER;
		hashInput+=paymentRequestDto.getInvoice_id()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setHashInput(hashInput);
		log.info("CollectPayment : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("CollectPayment : start validation");

		PayRequestDTO payRequestDTO = (PayRequestDTO)ioMessage;
		try{
			if(payRequestDTO.getAmount() == -9999999990f){
				throw 	new PortalException(PortalException.INVOICE_AMT_MANDATORY);	
			}
		if(((float)Math.round(payRequestDTO.getAmount()*100))/100 <= (float)0.00){
			throw 	new PortalException(PortalException.INVALID_AMOUNT);
		}
		log.info(payRequestDTO.getNotify() != null);
		if(payRequestDTO.getNotify() != null){
			if(payRequestDTO.getNotify().length() > TypeConstants.NOTIFY_LENGTH || Pattern.compile("[\"';,#]").matcher(payRequestDTO.getNotify()).find()){
				throw 	new PortalException(PortalException.INVALID_NOTIFY);
			}
		}
		if(payRequestDTO.getInvoice_id() == null){
			throw 	new PortalException(PortalException.INVOICE_ID_MANDATORY);
		}
		if(payRequestDTO.getInvoice_id().trim().isEmpty() || Pattern.compile("[\"';,#]").matcher(payRequestDTO.getInvoice_id()).find() || payRequestDTO.getInvoice_id().length() > 32){
		  throw 	new PortalException(PortalException.INVALID_INVOICE);
		}
		if((payRequestDTO.getConsumer_email()==null && payRequestDTO.getConsumer_mobile()==null)||(payRequestDTO.getConsumer_email()=="" && payRequestDTO.getConsumer_mobile()=="")||(payRequestDTO.getConsumer_email()==""&&payRequestDTO.getConsumer_mobile()==null)||(payRequestDTO.getConsumer_email()==null&&payRequestDTO.getConsumer_mobile()== "")){
			throw 	new PortalException(PortalException.CONSUMER_MOB_EMAIL_INVALID);
		}
		if(payRequestDTO.getConsumer_email()!= null && payRequestDTO.getConsumer_email().length() > TypeConstants.EMAIL_LENGTH ){
			throw 	new PortalException(PortalException.INVALID_EMAIL_ID);
		}
		if(payRequestDTO.getId() == null || payRequestDTO.getId().trim().isEmpty() || payRequestDTO.getId().length() > 16|| Pattern.compile("[\"';,#]").matcher(payRequestDTO.getId()).find()){
			throw 	new PortalException(PortalException.INVALID_PROG_ID);
		}
		if(payRequestDTO.getValid_for_mins() != -9999999990l)
		if(payRequestDTO.getValid_for_mins() <= 0){
			throw 	new PortalException(PortalException.INVALID_MINUTE);
		}
		if(payRequestDTO.getUser_id() != null && payRequestDTO.getUser_id() != "")
			if( payRequestDTO.getUser_id().trim().isEmpty() == true || payRequestDTO.getUser_id().length() > 32){
				throw 	new PortalException(PortalException.USER_ID_INVALID);
			}
		if(payRequestDTO.getStore_id() != null && payRequestDTO.getStore_id() != "")
	        if(payRequestDTO.getStore_id().trim().isEmpty() == true || payRequestDTO.getStore_id().length() > 16){
	        	throw 	new PortalException(PortalException.STORE_ID_INVALID);
			}
        if(payRequestDTO.getMerchant_id() == null ||payRequestDTO.getMerchant_id()==""|| payRequestDTO.getMerchant_id().length() > 16){
        	throw 	new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
        if(payRequestDTO.getConsumer_mobile() != null){
        	if( payRequestDTO.getConsumer_mobile() != ""){
                if(payRequestDTO.getConsumer_mobile().length() == TypeConstants.MOBILE_NO_LENGTH){
                	
                }
                else if (payRequestDTO.getConsumer_mobile().length() == 12 && payRequestDTO.getConsumer_mobile().startsWith("91")){//91
                	payRequestDTO.setConsumer_mobile(payRequestDTO.getConsumer_mobile().substring(2));
                }else if (payRequestDTO.getConsumer_mobile().length() == 13 && payRequestDTO.getConsumer_mobile().startsWith("+91")){
                	payRequestDTO.setConsumer_mobile(payRequestDTO.getConsumer_mobile().substring(3));
                }
            }
        }
        boolean flag = false;
        if(payRequestDTO.getConsumer_mobile() != null){
        	if(( payRequestDTO.getConsumer_mobile() != "") && Pattern.compile("^[789]\\d{9}$").matcher(payRequestDTO.getConsumer_mobile()).find() == true){
            	flag = true;
            }
        	if(!flag){
            	if(payRequestDTO.getConsumer_mobile() != null && payRequestDTO.getConsumer_mobile() != "")
            	throw new PortalException(PortalException.MOBILENUMBER_INVALID);
            }
        }
        if(payRequestDTO.getConsumer_email() != null){
            if(( payRequestDTO.getConsumer_email()!="") && !(payRequestDTO.getConsumer_email().contains(".") && payRequestDTO.getConsumer_email().contains("@"))){
        		throw 	new PortalException(PortalException.INVALID_EMAIL_ID);
        		}
            if(payRequestDTO.getConsumer_email().length() > TypeConstants.EMAIL_LENGTH){
            	throw 	new PortalException(PortalException.INVALID_EMAIL_ID);
            }
        }
        if(payRequestDTO.getAgent_email() != null){
                if(payRequestDTO.getAgent_email().length() > 0 && !(payRequestDTO.getAgent_email().contains(".") && payRequestDTO.getAgent_email().contains("@"))){
            		throw 	new PortalException(PortalException.INVALID_EMAIL_ID);
            		}
                if(payRequestDTO.getAgent_email().length() > TypeConstants.EMAIL_LENGTH ){
                	throw 	new PortalException(PortalException.INVALID_EMAIL_ID);
                }
        }
        flag = false;
        if(payRequestDTO.getAgent_mob() != null){
            if (payRequestDTO.getAgent_mob().startsWith("91")){
            	payRequestDTO.setAgent_mob(payRequestDTO.getAgent_mob().substring(2));
            }else if (payRequestDTO.getAgent_mob().startsWith("+91")){
            	payRequestDTO.setAgent_mob(payRequestDTO.getAgent_mob().substring(3));
            }
            if( Pattern.compile("^[789]\\d{9}$").matcher(payRequestDTO.getAgent_mob()).find()==true){
            	flag = true;
            }
            if(!flag){
            	if(!(payRequestDTO.getAgent_mob() == null || payRequestDTO.getAgent_mob() == "")){
            	throw new PortalException(PortalException.MOBILENUMBER_INVALID);
            		}
             	}
        	}
       }
		
		catch(PortalException p){
			payRequestDTO.setResp_code("0001");
			payRequestDTO.setResp_msg("Invalid Request Body.");
			throw p;
		}
		payRequestDTO.setResp_code("");
		payRequestDTO.setResp_msg("");
		log.info("CollectPayment : completed validation");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Transaction Inquire : start process");
		
		/*Prepare Process Payment Message and make AATMA Request*/
		PayRequestDTO payRequestDTO = (PayRequestDTO)ioMessage;
		/*Copy from WalletTransfer to Process Payment */
		//payRequestDTO.se(AATMAConstants.KOLLECT_PAYMENT);
		//processPaymentVo.setRRN(CommonUtil.getRRN(processPaymentVo.getDate(),processPaymentVo.getTime(),processPaymentVo.getStan()));
		//processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		log.info("__"+payRequestDTO.toString());
		aatmaRequestsUtil.processPayRequest(payRequestDTO, uautDAO);
		log.info("Transaction Inquire : completed process");
		return payRequestDTO;
	}


}

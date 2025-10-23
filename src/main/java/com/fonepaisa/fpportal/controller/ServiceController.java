package com.fonepaisa.fpportal.controller;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dto.AddWalletDTO;
import com.fonepaisa.fpportal.dto.ConsumerRegDTO;
import com.fonepaisa.fpportal.dto.FetchCard_ListonStatus;
import com.fonepaisa.fpportal.dto.PayRequestDTO;
import com.fonepaisa.fpportal.dto.PaymentCancelDTO;
import com.fonepaisa.fpportal.dto.PaymentInquireDTO;
import com.fonepaisa.fpportal.dto.PaymentRefundDTO;
import com.fonepaisa.fpportal.dto.TransactionReverseDTO;
import com.fonepaisa.fpportal.dto.WalletActivateDTO;
import com.fonepaisa.fpportal.dto.WalletBalInqDTO;
import com.fonepaisa.fpportal.dto.WalletCashOutDTO;
import com.fonepaisa.fpportal.dto.WalletTranInqDTO;
import com.fonepaisa.fpportal.dto.WalletTransferDTO;
import com.fonepaisa.fpportal.dto.Wallet_disablingDTO;
import com.fonepaisa.fpportal.handler.HeaderFilterHandler;
import com.fonepaisa.fpportal.handler.ServiceRequestHandler;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.exception.PortalException;

@Controller
public class ServiceController {
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	HeaderFilterHandler headerFilterHandler;
	
	@RequestMapping(value="wallet/activate")
	public  @ResponseBody WalletActivateDTO activate(@RequestBody WalletActivateDTO ioMessage,HttpServletRequest request){
	    /*Create the method in */
		log.info("Wallet:Activate Request Received");
		try {
			ioMessage = (WalletActivateDTO)headerFilterHandler.process(MessageConstants.WALLET_ACTIVATE, ioMessage, request);
			ioMessage = (WalletActivateDTO)serviceRequestHandler.process(MessageConstants.WALLET_ACTIVATE, ioMessage);
			log.info("Wallet:Activate Request Successful");
			return ioMessage;
		}
		catch(PortalException e){
			ioMessage.setRespCode(PortalException.getCode(e.getMessage()));
			ioMessage.setRespMsg(PortalException.getDescription(e.getMessage()));
			log.info("Wallet:Activate Request Failed ["+ioMessage.getRespCode()+"]["+ioMessage.getRespMsg()+"]");
			return ioMessage;
		}
	}
	
	static Logger log = Logger.getLogger(ServiceController.class.getName());
	
	@RequestMapping(value="wallet/transfer")
	public  @ResponseBody WalletTransferDTO transfer(@RequestBody WalletTransferDTO ioMessage, HttpServletRequest request){
	    /*Create the method in */
		log.info("Wallet:Transfer Request Received");
		try {
			ioMessage = (WalletTransferDTO)headerFilterHandler.process(MessageConstants.WALLET_TRANSFER, ioMessage, request);
        	log.info("____" + ioMessage.toString());
			WalletTransferDTO responseMsg=(WalletTransferDTO)serviceRequestHandler.process(MessageConstants.WALLET_TRANSFER,ioMessage);
			log.info("Wallet:Transfer Request Successful");
			return responseMsg;
		}
		catch(PortalException e){
			ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
			ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Wallet:Transfer Request Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
			return ioMessage;
		}
	}
	
	@RequestMapping(value="wallet/cashout")
	public  @ResponseBody WalletCashOutDTO cashout(@RequestBody WalletCashOutDTO ioMessage){
	    /*Create the method in */
		log.info("Wallet:CashOut Request Received");
		
		try {
			WalletCashOutDTO responseMsg=(WalletCashOutDTO)serviceRequestHandler.process(MessageConstants.WALLET_CASHOUT,ioMessage);
			log.info("Wallet:CashOut Request Successful");
			return responseMsg;
		}
		catch(PortalException e){
			ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
			ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Wallet:CashOut Request Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
			return ioMessage;
		}

	}
	@RequestMapping(value="wallet/getbalance")
	public  @ResponseBody WalletBalInqDTO balance(@RequestBody WalletBalInqDTO ioMessage, HttpServletRequest request){
	    /*Create the method in */
		log.info("Wallet:Inquire Balance Request Received");
		try {
			ioMessage = (WalletBalInqDTO)headerFilterHandler.process(MessageConstants.WALLET_GET_BALANCE, ioMessage, request);
        	log.info("____" + ioMessage.toString());
			WalletBalInqDTO responseMsg=(WalletBalInqDTO)serviceRequestHandler.process(MessageConstants.WALLET_GET_BALANCE,ioMessage);
			log.info("Wallet:Inquire Balance Request Successful");
			return responseMsg;
		}
		catch(PortalException e){
			ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
			ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Wallet:Inquire Balance Request Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
			return ioMessage;
		}
		
	}
	@RequestMapping(value="wallet/inqtran")
	public  @ResponseBody WalletTranInqDTO tranInq(@RequestBody WalletTranInqDTO ioMessage, HttpServletRequest request){
	    /*Create the method in */
		log.info("Wallet:Transaction Inquiry Request Received");
		try {		
			ioMessage = (WalletTranInqDTO)headerFilterHandler.process(MessageConstants.WALLET_TRAN_INQUIRY, ioMessage, request);
			log.info("____" + ioMessage.toString());
			WalletTranInqDTO responseMsg=(WalletTranInqDTO)serviceRequestHandler.process(MessageConstants.WALLET_TRAN_INQUIRY,ioMessage);
			log.info("Wallet:Transaction Inquire Request Successful");
			return responseMsg;
		}
		catch(PortalException e){
			ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
			ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Wallet:Transaction Inquire Request Request Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
			return ioMessage;
		}
		
		

	}
/*	@RequestMapping(value="wallet/promoin")
	public  @ResponseBody WalletPromoInDTO promoIn(@RequestBody WalletPromoInDTO ioMessage){
	    Create the method in 
		log.info("Promotion:Credit promotion to wallet");
		try {
			WalletPromoInDTO responseMsg=(WalletPromoInDTO)serviceRequestHandler.process(MessageConstants.WALLET_PROMOIN,ioMessage);
			log.info("Promotion:Credit promotion to wallet successful");
			return responseMsg;
		}
		catch(PortalException e){
			ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
			ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Promotion:Credit promotion to wallet Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
			return ioMessage;
		}
		
		

	}
*/
	@RequestMapping(value="transaction/reverse")
	public  @ResponseBody TransactionReverseDTO reverseTran(@RequestBody TransactionReverseDTO ioMessage){
	    /*Create the method in */
		log.info("Transaction:Reversal Request Received");
		
		try {
			TransactionReverseDTO responseMsg=(TransactionReverseDTO)serviceRequestHandler.process(MessageConstants.TRANSACTION_REVERSE,ioMessage);
			log.info("Transaction:Reversal Request Successful");
			return responseMsg;
		}
		catch(PortalException e){
			ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
			ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Transaction:Reversal Request Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
			return ioMessage;
		}

	}
	 @RequestMapping(value="payment/cancel")
     public  @ResponseBody PaymentCancelDTO cancelPay(@RequestBody PaymentCancelDTO ioMessage){
         /*Create the method in */
             log.info("Payment:Cancel Request Received");

             try {
                     PaymentCancelDTO responseMsg=(PaymentCancelDTO)serviceRequestHandler.process(MessageConstants.PAYMENT_CANCEL,ioMessage);
                     log.info("Payment:Cancel Request Successful");
                     return responseMsg;
             }
             catch(PortalException e){
                     ioMessage.setError(PortalException.getCode(e.getMessage()));
                     ioMessage.setError_msg(PortalException.getDescription(e.getMessage()));
                     log.info("Payment:Cancel Request Failed ["+ioMessage.getError()+"]["+ioMessage.getError_msg()+"]");
                     return ioMessage;
             }

     }
     @RequestMapping(value={"payment/inquire","si/payment/inquire"})
     public  @ResponseBody PaymentInquireDTO inquirePay(@RequestBody PaymentInquireDTO ioMessage){
         /*Create the method in */
             log.info("Payment:Inquire Request Received");

             try {
                     PaymentInquireDTO responseMsg=(PaymentInquireDTO)serviceRequestHandler.process(MessageConstants.PAYMENT_INQUIRE,ioMessage);
                     log.info("Payment:Inquire Request Successful");
                     return responseMsg;
             }
             catch(PortalException e){
                     ioMessage.setError(PortalException.getCode(e.getMessage()));
                     ioMessage.setError_msg(PortalException.getDescription(e.getMessage()));
                     log.info("Payment:Inquire Request Failed ["+ioMessage.getError()+"]["+ioMessage.getError_msg()+"]");
                     return ioMessage;
             }

     }
     @RequestMapping(value={"payment/refund","si/payment/refund"})
     public  @ResponseBody PaymentRefundDTO refund(@RequestBody PaymentRefundDTO ioMessage){
         /*Create the method in */
             log.info("Payment:Refund Request Received");

             try {
                     PaymentRefundDTO responseMsg=(PaymentRefundDTO)serviceRequestHandler.process(MessageConstants.PAYMENT_REFUND,ioMessage);
                     log.info("Payment:Refund Request Successful");
                     return responseMsg;
             }
             catch(PortalException e){
                     ioMessage.setError(PortalException.getCode(e.getMessage()));
                     ioMessage.setError_msg(PortalException.getDescription(e.getMessage()));
                     log.info("Payment:Refund Request Failed ["+ioMessage.getError()+"]["+ioMessage.getError_msg()+"]");
                     return ioMessage;
             }

     }
     /*
      * Author : Nischal
      * DATE: August 31,2017
      * Description: service to create wallet */
     @RequestMapping(value="wallet/add")
     public  @ResponseBody AddWalletDTO addWallet(@RequestBody AddWalletDTO ioMessage){
             log.info("Wallet add: Request Received"+ioMessage.toString());
             try {
            	 	 ioMessage=(AddWalletDTO)serviceRequestHandler.process(MessageConstants.ADD_WALLET,ioMessage);
                     log.info("Wallet add: Request Successful"+ioMessage.toString());
                     return ioMessage;
             }
             catch(PortalException e){
                     ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
                     ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
                     log.info("Wallet add: Request Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
                     return ioMessage;
             }

     }

     /*
      * Author : Nischal
      * DATE:September 16,2016
      * Description: demo service to create wallet */
     @Deprecated
     @RequestMapping(value="wallet/create")
     public  @ResponseBody ConsumerRegDTO registration(@RequestBody ConsumerRegDTO ioMessage){
             log.info("Wallet create: Request Received");

             try {
            	 	 ConsumerRegDTO responseMsg=(ConsumerRegDTO)serviceRequestHandler.process(MessageConstants.CONSUMER_REG,ioMessage);
                     log.info("Wallet create: Request Successful");
                     return responseMsg;
             }
             catch(PortalException e){
                     ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
                     ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
                     log.info("Wallet create: Request Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
                     return ioMessage;
             }

     }
     /*
      * Author : Nischal
      * DATE:September 16,2016
      * Description: demo service to disable wallet */
     @RequestMapping(value="wallet/disable")
     public  @ResponseBody Wallet_disablingDTO wallet_disable(@RequestBody Wallet_disablingDTO ioMessage){
             log.info("Wallet Disable: Request Received");

             try {
            	 Wallet_disablingDTO responseMsg=(Wallet_disablingDTO)serviceRequestHandler.process(MessageConstants.WALLET_DISABLE,ioMessage);
                     log.info("Wallet Disable: Request Successful");
                     return responseMsg;
             }
             catch(PortalException e){
                     ioMessage.setResponse_code(PortalException.getCode(e.getMessage()));
                     ioMessage.setResponse_message(PortalException.getDescription(e.getMessage()));
                     log.info("Wallet Disable: Request Failed ["+ioMessage.getResponse_code()+"]["+ioMessage.getResponse_message()+"]");
                     return ioMessage;
             }

     }
     /*
      * Author : Nischal
      * DATE:September 16,2016
      * Description: demo service to fetch cards list */
     @RequestMapping(value="wallet/FetchCardsList")
     public  @ResponseBody FetchCard_ListonStatus Fetch_CardsList_onstatus(@RequestBody FetchCard_ListonStatus ioMessage){
             log.info("Wallet Disable: Request Received"+ioMessage.toString());

             try {
            	 FetchCard_ListonStatus responseMsg=(FetchCard_ListonStatus)serviceRequestHandler.process(MessageConstants.FETCH_WALLET_LIST,ioMessage);
                     log.info("Wallet Disable: Request Successful");
                     return responseMsg;
             }
             catch(PortalException e){
                     ioMessage.setResponse_code(PortalException.getCode(e.getMessage()));
                     ioMessage.setResponse_message(PortalException.getDescription(e.getMessage()));
                     log.info("Wallet Disable: Request Failed ["+ioMessage.getResponse_code()+"]["+ioMessage.getResponse_message()+"]");
                     return ioMessage;
             }

     }
     /**
      * @author shyamdew k.
      */
     @RequestMapping(value="payment/request")
     public @ResponseBody PayRequestDTO collectPayRequest(@RequestBody PayRequestDTO ioMessage){
    	 log.info("Collect Pay :Request Received"+ioMessage.toString());
         try{
        	 PayRequestDTO responseMsg=(PayRequestDTO)serviceRequestHandler.process(MessageConstants.COLLECT_PAY_REQUEST,ioMessage);
                 log.info("Collect Pay : Request Successful");
                 return responseMsg;
         }
         catch(PortalException e){
                 ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
                 ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
                 log.info("Collect Pay: Request Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
                 return ioMessage;
         }
     }
     
}

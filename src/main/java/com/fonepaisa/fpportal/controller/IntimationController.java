package com.fonepaisa.fpportal.controller;

import java.lang.reflect.InvocationTargetException;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.PaymentIntimationDTO;
import com.fonepaisa.fpportal.handler.IntimationHandler;
import com.fonepaisa.fpportal.interfaces.BankInterface;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.exception.PortalException;

@Controller
public class IntimationController {
	@Autowired
	private IntimationHandler intimationHandler;	
	@Autowired
	private UautDAO uautDAO;
	
	static Logger log = Logger.getLogger(IntimationController.class.getName());
	
	 @RequestMapping(value = "/intimation/{bank_id}/credit",method = RequestMethod.POST, produces={"application/json", "application/xml"})
	 public  @ResponseBody String intimate(@RequestBody String iMessage,@PathVariable("bank_id") final String bankId){
		log.info("Bank Credit Intimation: Intimation from :"+ bankId);
		
        String bankInterfaceName = Constants.PORTAL_PLUGIN_PACKAGE+"."+bankId.toUpperCase()+"."+bankId.toUpperCase()+Constants.BANK_INTIMATION_CLASS_NAME;
        BankInterface bankIntimation;
		try {
			
			log.debug("Bank Interface : "+bankInterfaceName);
			bankIntimation = (BankInterface)Class.forName(bankInterfaceName).getConstructor(new Class []{}).newInstance(new Object []{});
			if (bankIntimation == null) {
				log.error("Bank Credit Intimation: Not Setup");
				throw new PortalException(PortalException.NOT_SETUP);
			}
			
			PropertyUtil propertyUtil = new PropertyUtil();
			PaymentIntimationDTO paymentIntimationDTO = new PaymentIntimationDTO();
			String msgId="";
			if ( propertyUtil.isAuthManagedInPlugin(bankId).equalsIgnoreCase(Constants.YES) == true) {
					paymentIntimationDTO.setInputMsg(iMessage);
					paymentIntimationDTO.setInstnInterface(uautDAO.fetchIntimationInterface(bankId.toUpperCase()));
					if (propertyUtil.getAuthTest(bankId).equalsIgnoreCase(Constants.YES)==true){
						paymentIntimationDTO.setAuthorize(true);
					}
					else {
						paymentIntimationDTO.setAuthorize(false);
					}
					
					log.info("Bank Credit Intimation: Store the request message");
					msgId=uautDAO.storeOriginatingMessage(AATMAConstants.BANK_INTERFACE+"#"+bankId,AATMAConstants.PORTAL_DEVICE_TYPE,Constants.INITIATED, iMessage);
					
					log.info("Bank Credit Intimation: Prepare Credit Request for Processing");
					int prepareStatus=bankIntimation.prepareCreditRequestForProcessing(paymentIntimationDTO);
					if (prepareStatus != 0){
						return paymentIntimationDTO.getResponse();
					}
			}
			else {
				log.error("Bank Credit Intimation: Authorized not managed.");
				throw new PortalException(PortalException.NOT_SETUP);
			}
			
			log.info("Bank Credit Intimation: Process Credit Intimation");
	        intimationHandler.processCreditIntimation(paymentIntimationDTO);
	        
	    	log.info("Bank Credit Intimation: Prepare Credit Response");
	        bankIntimation.prepareCreditResponsePostProcessing(paymentIntimationDTO);
	        
	        log.info("Bank Credit Intimation: Store the response message");
	        uautDAO.storeRespondingMessage(msgId, Constants.COMPLETED_SUCCESSFULLY, paymentIntimationDTO.getOutputMsg());
	        return paymentIntimationDTO.getOutputMsg();
	        
		
		} 
		catch (Exception e) {
		 	e.printStackTrace();
			throw new HttpMessageNotReadableException(e.getMessage());
		} 

	}
}

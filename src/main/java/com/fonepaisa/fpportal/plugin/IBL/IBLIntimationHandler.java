package com.fonepaisa.fpportal.plugin.IBL;

import org.apache.log4j.Logger;

import com.fonepaisa.fpportal.dto.PaymentIntimationDTO;
import com.fonepaisa.fpportal.interfaces.BankInterface;
import com.fonepaisa.fpportal.plugin.IBL.util.IBLUtil;

public class IBLIntimationHandler implements BankInterface {
	Logger logger = Logger.getLogger(IBLIntimationHandler.class);
	@Override
	public int prepareCreditRequestForProcessing(PaymentIntimationDTO paymentIntimationDTO) throws Exception {
		logger.info("Bank Credit Intimation: Prepare Credit Request for Processing");
		IBLUtil.convertRequestMsgToPaymentIntimationDTO(paymentIntimationDTO);
		logger.info("Bank Credit Intimation: Prepared Credit Request for Processing");
		return 0;
	}

	@Override
	public int prepareCreditResponsePostProcessing(PaymentIntimationDTO paymentIntimationDTO) throws Exception {
		logger.info("Bank Credit Intimation: Prepare Credit Response for Processing");	
		IBLUtil.convertPaymentIntimationDTOToResponseMsg(paymentIntimationDTO);
		logger.info("Bank Credit Intimation: Prepared Credit Response for Processing");	
		return 0;
	}

	@Override
	public int prepareDebitRequestForProcessing(PaymentIntimationDTO paymentIntimationDTO) throws Exception {
		logger.info("Bank Credit Intimation: Prepare Debit Request for Processing");
		return 0;
	}

	@Override
	public int prepareDebitResponsePostProcessing(
			PaymentIntimationDTO paymentIntimation) throws Exception {
		logger.info("Bank Credit Intimation: Prepare Debit Response for Processing");
		return 0;
	}

	

}

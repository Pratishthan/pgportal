package com.fonepaisa.fpportal.interfaces;


import com.fonepaisa.fpportal.dto.PaymentIntimationDTO;

public interface BankInterface {
	int prepareCreditRequestForProcessing(PaymentIntimationDTO paymentIntimationDTO) throws Exception;
	int prepareCreditResponsePostProcessing(PaymentIntimationDTO paymentIntimation) throws Exception;
	int prepareDebitRequestForProcessing(PaymentIntimationDTO paymentIntimationDTO) throws Exception;
	int prepareDebitResponsePostProcessing(PaymentIntimationDTO paymentIntimation)throws Exception;
}

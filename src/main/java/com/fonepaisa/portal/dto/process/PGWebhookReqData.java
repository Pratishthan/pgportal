package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.ProcessDTO;

@Component
public class PGWebhookReqData extends ProcessDTO{
	private Double invoice_amt;
	private String merchant_id;
	private String invoice;
	private String payment_reference;
	private String status;
	private String error;
	private String error_msg;
	private Character dr_cr_ind;
	private ArrayList<ConfirmPaymentDetail> payment_details;
	public PGWebhookReqData() {
		super();
		invoice_amt  		= 0.0;
		merchant_id         = "";
		invoice     		= "";
		payment_reference 	= "";
		status   			= "";
		error  				= "";
		error_msg 			= "";
		payment_details     = new ArrayList<ConfirmPaymentDetail>();
	}

	
	public Double getInvoice_amt() {
		return invoice_amt;
	}

	public void setInvoice_amt(Double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}



	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getInvoice() {
		return invoice;
	}

	public void setInvoice(String invoice) {
		this.invoice = invoice;
	}

	public String getPayment_reference() {
		return payment_reference;
	}

	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public String getError_msg() {
		return error_msg;
	}

	public void setError_msg(String error_msg) {
		this.error_msg = error_msg;
	}

	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}

	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}


	public ArrayList<ConfirmPaymentDetail> getPayment_details() {
		return payment_details;
	}


	public void setPayment_details(ArrayList<ConfirmPaymentDetail> payment_details) {
		this.payment_details = payment_details;
	}

	
	
}

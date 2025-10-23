package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.ProcessDTO;

public class HoldTransactionDTO extends ProcessDTO{
	private String txn_type;
	private ArrayList<TranRequestData> payment_list;
	private ArrayList<TransResponseData> payment_err_list;
	private int success_record;
	private int failed_record;
	
	public HoldTransactionDTO() {
		super();
		this.txn_type = "";
		this.payment_list = new ArrayList<TranRequestData>();
		this.payment_err_list = new ArrayList<TransResponseData>();
		this.success_record = 0;
		this.failed_record = 0;
	}
	public String getTxn_type() {
		return txn_type;
	}
	public void setTxn_type(String txn_type) {
		this.txn_type = txn_type;
	}
	public ArrayList<TranRequestData> getPayment_list() {
		return payment_list;
	}
	public void setPayment_list(ArrayList<TranRequestData> payment_list) {
		this.payment_list = payment_list;
	}
	public ArrayList<TransResponseData> getPayment_err_list() {
		return payment_err_list;
	}
	public void setPayment_err_list(ArrayList<TransResponseData> payment_err_list) {
		this.payment_err_list = payment_err_list;
	}
	public int getSuccess_record() {
		return success_record;
	}
	public void setSuccess_record(int success_record) {
		this.success_record = success_record;
	}
	public int getFailed_record() {
		return failed_record;
	}
	public void setFailed_record(int failed_record) {
		this.failed_record = failed_record;
	}

}

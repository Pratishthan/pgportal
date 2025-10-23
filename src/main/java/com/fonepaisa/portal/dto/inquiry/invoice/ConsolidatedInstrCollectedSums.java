package com.fonepaisa.portal.dto.inquiry.invoice;

import java.math.BigDecimal;
import java.math.BigInteger;

import com.fonepaisa.portal.common.CommonUtil;

public class ConsolidatedInstrCollectedSums {

	private BigDecimal total_cash_amt;
	private BigDecimal total_cheque_amt;
	private BigDecimal total_pg_amt;
	private BigDecimal total_account_amt;
	private BigDecimal total_inv_instr_amt;
	private BigDecimal total_pymt_instr_amt;
	private BigInteger pymt_instr_count;

	public ConsolidatedInstrCollectedSums() {
		total_cash_amt = CommonUtil.initAmount();
		total_cheque_amt = CommonUtil.initAmount();
		total_pg_amt = CommonUtil.initAmount();
		total_account_amt = CommonUtil.initAmount();
		total_inv_instr_amt = CommonUtil.initAmount();
		total_pymt_instr_amt = CommonUtil.initAmount();
		pymt_instr_count     = new BigInteger("0");
	}

	public BigDecimal getTotal_cash_amt() {
		return total_cash_amt;
	}

	public void setTotal_cash_amt(BigDecimal total_cash_amt) {
		this.total_cash_amt = total_cash_amt;
	}

	public BigDecimal getTotal_cheque_amt() {
		return total_cheque_amt;
	}

	public void setTotal_cheque_amt(BigDecimal total_cheque_amt) {
		this.total_cheque_amt = total_cheque_amt;
	}

	public BigDecimal getTotal_pg_amt() {
		return total_pg_amt;
	}

	public void setTotal_pg_amt(BigDecimal total_pg_amt) {
		this.total_pg_amt = total_pg_amt;
	}

	public BigDecimal getTotal_account_amt() {
		return total_account_amt;
	}

	public void setTotal_account_amt(BigDecimal total_account_amt) {
		this.total_account_amt = total_account_amt;
	}

	public BigDecimal getTotal_inv_instr_amt() {
		return total_inv_instr_amt;
	}

	public void setTotal_inv_instr_amt(BigDecimal total_inv_instr_amt) {
		this.total_inv_instr_amt = total_inv_instr_amt;
	}

	public BigDecimal getTotal_pymt_instr_amt() {
		return total_pymt_instr_amt;
	}

	public void setTotal_pymt_instr_amt(BigDecimal total_pymt_instr_amt) {
		this.total_pymt_instr_amt = total_pymt_instr_amt;
	}

	public BigInteger getPymt_instr_count() {
		return pymt_instr_count;
	}

	public void setPymt_instr_count(BigInteger pymt_instr_count) {
		this.pymt_instr_count = pymt_instr_count;
	}
	
	
}

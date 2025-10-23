package com.fonepaisa.portal.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.db.core.CCD;
/*Common object for computation */
@Component
public class ComputationVO implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 4114196204314954902L;
	private String sofDmn1;
	private String sofDmn2;
	private String sofDmn3;
	private BigDecimal amount;
	private BigDecimal compAmt;//computed amount
	private BigDecimal taxAmt;//tax if applicable
	private BigDecimal totalAmt;//total
	
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public BigDecimal getCompAmt() {
		return compAmt;
	}
	public void setCompAmt(BigDecimal compAmt) {
		this.compAmt = compAmt;
	}
	public BigDecimal getTaxAmt() {
		return taxAmt;
	}
	public void setTaxAmt(BigDecimal taxAmt) {
		this.taxAmt = taxAmt;
	}
	public BigDecimal getTotalAmt() {
		return totalAmt;
	}
	public void setTotalAmt(BigDecimal totalAmt) {
		this.totalAmt = totalAmt;
	}
	public String getSofDmn1() {
		return sofDmn1;
	}
	public void setSofDmn1(String sofDmn1) {
		this.sofDmn1 = sofDmn1;
	}
	public String getSofDmn2() {
		return sofDmn2;
	}
	public void setSofDmn2(String sofDmn2) {
		this.sofDmn2 = sofDmn2;
	}
	public String getSofDmn3() {
		return sofDmn3;
	}
	public void setSofDmn3(String sofDmn3) {
		this.sofDmn3 = sofDmn3;
	}
			
}

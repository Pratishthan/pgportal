package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;

public class Charge {
	/*
	 * {
                "name": "charge_info",
                "ver": 1,
                "calc_src": "AA",
                "before_tax": "20.00",
                "tax_amt_1": "0.00",
                "tax_amt_2": "0.00",
                "tax_amt_3": "0.00",
                "tax_amt_4": "0.00",
                "tax_amt_5": "0.00",
                "calc_amt": "20.00"
            }
	 */
	private String name;
	private Long ver;
	private String calc_src;
	private BigDecimal before_tax;
	private BigDecimal tax_amt_1;
	private BigDecimal tax_amt_2;
	private BigDecimal tax_amt_3;
	private BigDecimal tax_amt_4;
	private BigDecimal tax_amt_5;
	private BigDecimal calc_amt;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Long getVer() {
		return ver;
	}
	public void setVer(Long ver) {
		this.ver = ver;
	}
	public String getCalc_src() {
		return calc_src;
	}
	public void setCalc_src(String calc_src) {
		this.calc_src = calc_src;
	}
	public BigDecimal getBefore_tax() {
		return before_tax;
	}
	public void setBefore_tax(BigDecimal before_tax) {
		this.before_tax = before_tax;
	}
	public BigDecimal getTax_amt_1() {
		return tax_amt_1;
	}
	public void setTax_amt_1(BigDecimal tax_amt_1) {
		this.tax_amt_1 = tax_amt_1;
	}
	public BigDecimal getTax_amt_2() {
		return tax_amt_2;
	}
	public void setTax_amt_2(BigDecimal tax_amt_2) {
		this.tax_amt_2 = tax_amt_2;
	}
	public BigDecimal getTax_amt_3() {
		return tax_amt_3;
	}
	public void setTax_amt_3(BigDecimal tax_amt_3) {
		this.tax_amt_3 = tax_amt_3;
	}
	public BigDecimal getTax_amt_4() {
		return tax_amt_4;
	}
	public void setTax_amt_4(BigDecimal tax_amt_4) {
		this.tax_amt_4 = tax_amt_4;
	}
	public BigDecimal getTax_amt_5() {
		return tax_amt_5;
	}
	public void setTax_amt_5(BigDecimal tax_amt_5) {
		this.tax_amt_5 = tax_amt_5;
	}
	public BigDecimal getCalc_amt() {
		return calc_amt;
	}
	public void setCalc_amt(BigDecimal calc_amt) {
		this.calc_amt = calc_amt;
	}
	
	
}

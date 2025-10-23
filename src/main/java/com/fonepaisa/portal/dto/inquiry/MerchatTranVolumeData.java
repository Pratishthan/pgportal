package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;
import java.math.BigInteger;

import com.fonepaisa.portal.common.CommonUtil;

public class MerchatTranVolumeData {
	
	private BigDecimal sum;
	private BigInteger count;
	private BigDecimal tdr_sum;
	private BigDecimal tax_sum;
	private String merchant_id;
	private String product_id;
	
	public MerchatTranVolumeData() {
		sum         = CommonUtil.initAmount();
		count       = new BigInteger("0");
		tdr_sum     = CommonUtil.initAmount();
		tax_sum     = CommonUtil.initAmount();
		merchant_id = "";
		product_id  = "";
	}

	public BigDecimal getSum() {
		return sum;
	}

	public void setSum(BigDecimal sum) {
		this.sum = sum;
	}

	public BigInteger getCount() {
		return count;
	}

	public void setCount(BigInteger count) {
		this.count = count;
	}

	public BigDecimal getTdr_sum() {
		return tdr_sum;
	}

	public void setTdr_sum(BigDecimal tdr_sum) {
		this.tdr_sum = tdr_sum;
	}

	public BigDecimal getTax_sum() {
		return tax_sum;
	}

	public void setTax_sum(BigDecimal tax_sum) {
		this.tax_sum = tax_sum;
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public String getProduct_id() {
		return product_id;
	}

	public void setProduct_id(String product_id) {
		this.product_id = product_id;
	}
	
	

}

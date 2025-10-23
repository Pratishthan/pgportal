package com.fonepaisa.portal.dto.inquiry;

import java.math.BigDecimal;

import com.fonepaisa.portal.dto.QryDTO;

public class APAccountBalanceDTO extends QryDTO{
BigDecimal balance;
String merchant_id;

public String getMerchant_id() {
	return merchant_id;
}

public void setMerchant_id(String merchant_id) {
	this.merchant_id = merchant_id;
}

public BigDecimal getBalance() {
	return balance;
}

public void setBalance(BigDecimal balance) {
	this.balance = balance;
}

}

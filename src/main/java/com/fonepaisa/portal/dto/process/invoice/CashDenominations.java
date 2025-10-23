package com.fonepaisa.portal.dto.process.invoice;

import java.math.BigInteger;

public class CashDenominations {

	private BigInteger denom;
	private BigInteger value;
	
	public CashDenominations() {
		denom = new BigInteger("0");
		value = new BigInteger("0");
	}

	public BigInteger getDenom() {
		return denom;
	}

	public void setDenom(BigInteger denom) {
		this.denom = denom;
	}

	public BigInteger getValue() {
		return value;
	}

	public void setValue(BigInteger value) {
		this.value = value;
	}

	
}

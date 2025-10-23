package com.fonepaisa.fpportal.dto;

import org.springframework.stereotype.Component;

@Component("chargesDTO")
public class ChargesDTO {
	private String fundSrc;
	private String rangeStart;
	private String rangeEnd;
	private String calcSrc;
	private String percentage;
	private String fixedCharge;
	private String minAmt;
	private String maxAmt;

	public String getFundSrc() {
		return fundSrc;
	}
	public void setFundSrc(String fundSrc) {
		this.fundSrc = fundSrc;
	}
	public String getRangeStart() {
		return rangeStart;
	}
	public void setRangeStart(String rangeStart) {
		this.rangeStart = rangeStart;
	}
	public String getRangeEnd() {
		return rangeEnd;
	}
	public void setRangeEnd(String rangeEnd) {
		this.rangeEnd = rangeEnd;
	}
	public String getCalcSrc() {
		return calcSrc;
	}
	public void setCalcSrc(String calcSrc) {
		this.calcSrc = calcSrc;
	}
	public String getPercentage() {
		return percentage;
	}
	public void setPercentage(String percentage) {
		this.percentage = percentage;
	}
	public String getFixedCharge() {
		return fixedCharge;
	}
	public void setFixedCharge(String fixedCharge) {
		this.fixedCharge = fixedCharge;
	}
	public String getMinAmt() {
		return minAmt;
	}
	public void setMinAmt(String minAmt) {
		this.minAmt = minAmt;
	}
	public String getMaxAmt() {
		return maxAmt;
	}
	public void setMaxAmt(String maxAmt) {
		this.maxAmt = maxAmt;
	}





}
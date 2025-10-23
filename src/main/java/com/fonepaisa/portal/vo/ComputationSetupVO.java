package com.fonepaisa.portal.vo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.db.core.CCD;
/*Common object for computation */
@Component
public class ComputationSetupVO implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -8900727007528165982L;
	private String eventId;
	private String instnId;
	private String chargeCode;
	private String taxCode;
	private String roundOffInd;
	private Integer roundOff;
	private List <CCD> chargeList;
	private List <CCD> taxSlabList;
	private String taxRoundOffInd;
	private Integer taxRoundOff;
	private Date date;
	public String getEventId() {
		return eventId;
	}
	public void setEventId(String eventId) {
		this.eventId = eventId;
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getChargeCode() {
		return chargeCode;
	}
	public void setChargeCode(String chargeCode) {
		this.chargeCode = chargeCode;
	}
	
	public String getTaxCode() {
		return taxCode;
	}
	public void setTaxCode(String taxCode) {
		this.taxCode = taxCode;
	}
	public String getRoundOffInd() {
		return roundOffInd;
	}
	public void setRoundOffInd(String roundOffInd) {
		this.roundOffInd = roundOffInd;
	}
	public Integer getRoundOff() {
		return roundOff;
	}
	public void setRoundOff(Integer roundOff) {
		this.roundOff = roundOff;
	}
	public List<CCD> getChargeList() {
		return chargeList;
	}
	public void setChargeList(List<CCD> chargeList) {
		this.chargeList = chargeList;
	}
	public Date getDate() {
		return date;
	}
	public void setDate(Date date) {
		this.date = date;
	}
	public List <CCD> getTaxSlabList() {
		return taxSlabList;
	}
	public void setTaxSlabList(List <CCD> taxSlabList) {
		this.taxSlabList = taxSlabList;
	}
	public String getTaxRoundOffInd() {
		return taxRoundOffInd;
	}
	public void setTaxRoundOffInd(String taxRoundOffInd) {
		this.taxRoundOffInd = taxRoundOffInd;
	}
	public Integer getTaxRoundOff() {
		return taxRoundOff;
	}
	public void setTaxRoundOff(Integer taxRoundOff) {
		this.taxRoundOff = taxRoundOff;
	}
			

}

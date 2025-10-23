package com.fonepaisa.fpportal.entity;


import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import oracle.sql.DATE;

@Entity
@Table(name = "PG_PAYMENT_SESSION_TABLE_SYN")
public class PG_PSN implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 6794121314349480952L;
	private String sessionId;
	private String instnId;
	private String reference;
	private String pgId;
	private String pgReference;
	private String payReference;
	private char state;
	private Date expiryDate;
	private String createdBy;
	private Date createdAt;
	private String lastEditedBy;
	private Date lastEditedAt;
	private BigDecimal amt;
	private BigDecimal discount;
	private BigDecimal fee;
	private BigDecimal total;
	
	@Id
	@Column(name = "SESSION_ID")
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	@Column(name = "INSTN_ID")
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	@Column(name = "REFERENCE")
	public String getReference() {
		return reference;
	}
	public void setReference(String reference) {
		this.reference = reference;
	}
	@Column(name = "PG_ID")
	public String getPgId() {
		return pgId;
	}
	public void setPgId(String pgId) {
		this.pgId = pgId;
	}
	@Column(name = "PG_REFERENCE")
	public String getPgReference() {
		return pgReference;
	}
	public void setPgReference(String pgReference) {
		this.pgReference = pgReference;
	}
	@Column(name = "PAYMENT_REFERENCE")
	public String getPayReference() {
		return payReference;
	}
	public void setPayReference(String payReference) {
		this.payReference = payReference;
	}
	@Column(name = "STATE")
	public char getState() {
		return state;
	}
	public void setState(char state) {
		this.state = state;
	}
	@Column(name = "EXPIRY_DATE")
	public Date getExpiryDate() {
		return expiryDate;
	}
	public void setExpiryDate(Date expiryDate) {
		this.expiryDate = expiryDate;
	}
	@Column(name = "CREATED_BY")
	public String getCreatedBy() {
		return createdBy;
	}
	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}
	@Column(name = "CREATED_AT")
	public Date getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}
	@Column(name = "LAST_EDITED_BY")
	public String getLastEditedBy() {
		return lastEditedBy;
	}
	public void setLastEditedBy(String lastEditedBy) {
		this.lastEditedBy = lastEditedBy;
	}
	@Column(name = "LAST_EDITED_AT")
	public Date getLastEditedAt() {
		return lastEditedAt;
	}
	public void setLastEditedAt(Date lastEditedAt) {
		this.lastEditedAt = lastEditedAt;
	}
	@Column(name = "AMT")
	public BigDecimal getAmt() {
		return amt;
	}
	public void setAmt(BigDecimal amt) {
		this.amt = amt;
	}
	@Column(name = "DISCOUNT")
	public BigDecimal getDiscount() {
		return discount;
	}
	public void setDiscount(BigDecimal discount) {
		this.discount = discount;
	}
	@Column(name = "FEE")
	public BigDecimal getFee() {
		return fee;
	}
	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}
	@Column(name = "TOTAL")
	public BigDecimal getTotal() {
		return total;
	}
	public void setTotal(BigDecimal total) {
		this.total = total;
	}
	
	
}

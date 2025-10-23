package com.fonepaisa.fpportal.dto;

import java.sql.Timestamp;

public class Referral_credits {
	private String branchEventKey;
	private String branchEventId;
	private Timestamp transactionDate;
	private String eventType;
	private String eventMetadata;
	private String userId;
	private String userCredits;
	private String referType;	
	private String extraInfo;
	private String processedStatus;
	public String getBranchEventKey() {
		return branchEventKey;
	}
	public void setBranchEventKey(String branchEventKey) {
		this.branchEventKey = branchEventKey;
	}
	public String getBranchEventId() {
		return branchEventId;
	}
	public void setBranchEventId(String branchEventId) {
		this.branchEventId = branchEventId;
	}
	

	public Timestamp getTransactionDate() {
		return transactionDate;
	}
	public void setTransactionDate(Timestamp transactionDate) {
		this.transactionDate = transactionDate;
	}
	public String getEventType() {
		return eventType;
	}
	public void setEventType(String eventType) {
		this.eventType = eventType;
	}
	public String getEventMetadata() {
		return eventMetadata;
	}
	public void setEventMetadata(String eventMetadata) {
		this.eventMetadata = eventMetadata;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	
	public String getUserCredits() {
		return userCredits;
	}
	public void setUserCredits(String userCredits) {
		this.userCredits = userCredits;
	}
	public String getReferType() {
		return referType;
	}
	public void setReferType(String referType) {
		this.referType = referType;
	}
	public String getExtraInfo() {
		return extraInfo;
	}
	public void setExtraInfo(String extraInfo) {
		this.extraInfo = extraInfo;
	}
	public String getProcessedStatus() {
		return processedStatus;
	}
	public void setProcessedStatus(String processedStatus) {
		this.processedStatus = processedStatus;
	}

}

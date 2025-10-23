package com.fonepaisa.fpportal.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "branch_credits")
public class Branch_Credits_Details implements Serializable {
	private static final long serialVersionUID = -8004147856145372010L;
	private String branchEventKey;
	private String branchEventId;
	private String transactionDate;
	private String eventType;
	private String eventMetadata;
	private String userId;
	private String userCredits;
	private String referType;	
	private String extraInfo;
	private String processedStatus;

	
	@Id
	@Column(name = "EVENT_KEY")
	public String getbranchEventKey() {
		return branchEventKey;
	}
	public void setbranchEventKey(String branchEventKey) {
		this.branchEventKey = branchEventKey;
	}	
	
		@Column(name = "EVENT_ID")
		public String getbranchEventId() {
			return branchEventId;
		}
		public void setbranchEventId(String branchEventId) {
			this.branchEventId = branchEventId;
		}
	
		
		@Column(name = "TRANSACTION_DATE")
		public String gettransactionDate() {
			return transactionDate;
		}
		public void settransactionDate(String transactionDate) {
			this.transactionDate = transactionDate;
		}
		
		@Column(name = "EVENT_TYPE")
		public String geteventType() {
			return eventType;
		}
		public void seteventType(String eventType) {
			this.eventType = eventType;
		}
		
		@Column(name = "EVENT_METADATA")
		public String geteventMetadata() {
			return eventMetadata;
		}
		public void seteventMetadata(String eventMetadata) {
			this.eventMetadata =eventMetadata;
		}
		
		@Column(name = "USER_ID")
		public String getuserId() {
			return userId;
		}
		public void setuserId(String userId) {
			this.userId = userId;
		}
		
		@Column(name = "USER_CREDITS")
		public String getuserCredits() {
			return userCredits;
		}
		public void setuserCredits(String userCredits) {
			this.userCredits = userCredits;
		}

		@Column(name = "REFER_TYPE")
		public String getreferType() {
			return referType;
		}
		public void setreferType(String referType) {
			this.referType = referType;
		}

		@Column(name = "EXTRA_INFO")
		public String getextraInfo() {
			return extraInfo;
		}
		public void setextraInfo(String extraInfo) {
			this.extraInfo = extraInfo;
		}

		@Column(name = "PROCESSED_STATUS")
		public String getprocessedStatus() {
			return processedStatus;
		}
		public void setprocessedStatus(String processedStatus) {
			this.processedStatus = processedStatus;
		}
}

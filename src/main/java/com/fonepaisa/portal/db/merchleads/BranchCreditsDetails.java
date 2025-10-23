package com.fonepaisa.portal.db.merchleads;

import java.io.Serializable;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;

@Entity
@Table(name = "branch_credits")
public class BranchCreditsDetails implements Serializable, UploadRequestHandlerInterface {
	/**
	 * 
	 */
	private static final long serialVersionUID = -8004147856145372010L;
	private String branchEventKey;
	private String branchEventId;
	private Timestamp transactionDate;
	private String eventType;
	private String eventMetadata;
	private String mobileNo;
	private double userCredits;
	private String referType;
	private String processedStatus;
	private String userInstnId;
	private String extraInfo;

	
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
	public Timestamp gettransactionDate() {
		return transactionDate;
	}
	public void settransactionDate(Timestamp transactionDate) {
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

	@Column(name = "MOBILE_NO")
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	
	@Column(name = "USER_CREDITS")
	public double getuserCredits() {
		return userCredits;
	}
	public void setuserCredits(double userCredits) {
		this.userCredits = userCredits;
	}

	@Column(name = "REFER_TYPE")
	public String getreferType() {
		return referType;
	}
	public void setreferType(String referType) {
		this.referType = referType;
	}

	@Column(name = "PROCESSED_STATUS")
	public String getprocessedStatus() {
		return processedStatus;
	}
	public void setprocessedStatus(String processedStatus) {
		this.processedStatus = processedStatus;
	}
	
	@Column(name = "USER_INSTN_ID")
	public String getUserInstnId() {
		return userInstnId;
	}
	public void setUserInstnId(String userInstnId) {
		this.userInstnId = userInstnId;
	}

	@Column(name = "EXTRA_INFO")
	public String getextraInfo() {
		return extraInfo;
	}
	public void setextraInfo(String extraInfo) {
		this.extraInfo = extraInfo;
	}
	
	@Override
	public boolean arrayToTable(String[] arr, String dateFormat,
			String user_id, String instn_id, Long ser_num,String evt_id)
			throws PortalException {
		this.branchEventKey = arr[0];
		this.branchEventId = arr[1];
		DateFormat df = new SimpleDateFormat(Constants.BRANCH_DATE_FORMAT_CSV);
		try {
			this.transactionDate = new Timestamp(df.parse(arr[2]).getTime());
		} catch (java.text.ParseException e) {
			df = new SimpleDateFormat(Constants.BRANCH_DATE_FORMAT);
			try {
				this.transactionDate = new Timestamp(df.parse(arr[2]).getTime());
			} catch (java.text.ParseException e1) {
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}
		this.eventType = arr[3];
		this.eventMetadata = arr[4];
		this.mobileNo = arr[5];
		try{
			this.userCredits = Double.parseDouble(arr[6] != null ? arr[6]:"0.0");
		}catch(NumberFormatException e) {
			throw new PortalException(PortalException.INVALID_CREDIT_FLOAT);
		}
		this.referType = arr[7];
		this.processedStatus = "N";
		this.userInstnId = "FP";
		this.extraInfo = "";
		return true;
	}
}

package com.fonepaisa.portal.db.merchleads;

import java.io.Serializable;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.*;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;

@Entity
@Table(name = "COLLECT_PAY")
public class CollectPayTable implements Serializable, UploadRequestHandlerInterface {
	Logger logger = Logger.getLogger(CollectPayTable.class);
	/**
	 * 
	 */
	private static final long serialVersionUID = -7315768046623917206L;
	private long serNo;
	private String payerName;
	private String payerMobNo;
	private String emailId;
	private double amount;
	private Timestamp dueDate;
	private String due_date;
	private String remarks;
	private String status;
	private String paymentReference;
	private String agentMobile;
	private String consumerReference;
	private Timestamp expiryDate;
	private String exp_date;
	private String invoiceID;
	private Long fileSerNum;
	private String merchantId;
	private String userId;
	private String failure_reason;
	private String addnl_dtl1;
	private String addnl_dtl2;
	private String addnl_dtl3;
	private String created_by; 
	private Date created_at;
	private String Last_edited_by; 
	private Date Last_edited_at;

	
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="collect_pay_seq")
	@SequenceGenerator(
		name="collect_pay_seq",
		sequenceName="collect_pay_seq",
		allocationSize = 1,
		initialValue= 1
	)
	@Column(name = "SER_NO")
	public long getSerNo() {
		return serNo;
	}
	public void setSerNo(long serNo) {
		this.serNo = serNo;
	}
	@Size(max=50, message="Payer name can not be longer than 50 characters")
	@Column(name = "PAYER_NAME")
	public String getPayerName() {
		return payerName;
	}
	public void setPayerName(String payerName) {
		this.payerName = payerName;
	}
	@NotNull(message="Mobile number can not be null")
	@Size(max=15, message="Invalid mobile number")
	@Column(name = "PAYER_MOBILE")
	public String getPayerMobNo() {
		return payerMobNo;
	}
	public void setPayerMobNo(String payerMobNo) {
		this.payerMobNo = payerMobNo;
	}
	@Size(max=50, message="Email id length can not exceed 50 characters")
	@Column(name = "EMAIL_ID")
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	@NotNull(message="Amount can not be null")
	@Min(value=0, message="Amount can not be less than zero")
	@Max(value=999999999, message="Too much amount")
	@Column(name = "AMOUNT")
	public double getAmount() {
		return amount;
	}
	public void setAmount(double amount) {
		this.amount = amount;
	}
	
	@Column(name = "DUE_DATE")
	public Timestamp getDueDate() {
		return dueDate;
	}
	public void setDueDate(Timestamp dueDate) {
		this.dueDate = dueDate;
	}
	@Column(name = "REMARKS")
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	
	@Column(name = "STATUS")
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	@Column(name = "PAYMENT_REFERENCE")
	public String getPaymentReference() {
		return paymentReference;
	}
	public void setPaymentReference(String paymentReference) {
		this.paymentReference = paymentReference;
	}
	@Column(name = "AGENT_MOBILE")
	public String getAgentMobile() {
		return agentMobile;
	}
	public void setAgentMobile(String agentMobile) {
		this.agentMobile = agentMobile;
	}
	@Column(name = "CONSUMER_REFERENCE")
	public String getConsumerReference() {
		return consumerReference;
	}
	public void setConsumerReference(String consumerReference) {
		this.consumerReference = consumerReference;
	}
	@Column(name = "EXPIRY_DATE")
	public Timestamp getExpiryDate() {
		return expiryDate;
	}
	public void setExpiryDate(Timestamp expiryDate) {
		this.expiryDate = expiryDate;
	}
	@Column(name = "INVOICE_ID")
	public String getInvoiceID() {
		return invoiceID;
	}
	public void setInvoiceID(String invoiceID) {
		this.invoiceID = invoiceID;
	}
	@Column(name = "file_ser_num")
	public Long getFileSerNum() {
		return fileSerNum;
	}
	public void setFileSerNum(Long fileSerNum) {
		this.fileSerNum = fileSerNum;
	}
	@Column(name = "MERCHANT_ID")
	public String getMerchantId() {
		return merchantId;
	}
	public void setMerchantId(String merchatId) {
		this.merchantId = merchatId;
	}
	@Column(name = "USER_ID")
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	@Column(name = "failure_reason")
	public String getFailure_reason() {
		return failure_reason;
	}
	public void setFailure_reason(String failure_reason) {
		this.failure_reason = failure_reason;
	}
	@Column(name = "created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "Last_edited_by") 
	public String getLast_edited_by() {
		return Last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		Last_edited_by = last_edited_by;
	}
	@Column(name = "Last_edited_at") 
	public Date getLast_edited_at() {
		return Last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		Last_edited_at = last_edited_at;
	}
	@Transient
	public String getDue_date() {
		return due_date;
	}
	public void setDue_date(String due_date) {
		this.due_date = due_date;
	}
	@Transient
	public String getExp_date() {
		return exp_date;
	}
	public void setExp_date(String exp_date) {
		this.exp_date = exp_date;
	}
	@Column(name = "addnl_dtl1") 
	public String getAddnl_dtl1() {
		return addnl_dtl1;
	}
	public void setAddnl_dtl1(String addnl_dtl1) {
		this.addnl_dtl1 = addnl_dtl1;
	}
	@Column(name = "addnl_dtl2") 
	public String getAddnl_dtl2() {
		return addnl_dtl2;
	}
	public void setAddnl_dtl2(String addnl_dtl2) {
		this.addnl_dtl2 = addnl_dtl2;
	}
	@Column(name = "addnl_dtl3")
	public String getAddnl_dtl3() {
		return addnl_dtl3;
	}
	public void setAddnl_dtl3(String addnl_dtl3) {
		this.addnl_dtl3 = addnl_dtl3;
	}
	public boolean arrayToTable(String arr[], String dateFormat, 
			String user_id, String merchant_id, Long file_serial,String evt_id) throws NumberFormatException {
		try{
			Date dt = new Date();
			Calendar c = Calendar.getInstance(); 
			c.setTime(dt); 
			c.add(Calendar.DATE, 1);
			dt = c.getTime();
			for(int i=0 ;i < arr.length ;i++) {
				logger.info("index= " + i +"String= " + arr[i] +" ");
			}
			logger.info("\n\n" + dateFormat + "\n\n");
			this.payerName = arr[0];
			this.payerMobNo = arr[1];
			this.emailId = arr[2];
			this.amount = Double.parseDouble(arr[3]);
			DateFormat df = new SimpleDateFormat(dateFormat);
			/*if(arr[4] != null && !arr[4].isEmpty()){
				this.dueDate = new Timestamp(df.parse(arr[4]).getTime());
			} else {
				this.dueDate = new Timestamp(dt.getTime());
			}*/
			this.remarks = arr[5];
			this.status = "N";
			this.agentMobile = arr[8];
			this.consumerReference = arr[9];
			logger.info("date format parsing "+dateFormat);
			DateFormat df1 = new SimpleDateFormat(dateFormat);
			
			if(arr[10] != null && !arr[10].isEmpty()) {
				String expDateStr = arr[10].replace("/", "-");
				expDateStr = expDateStr.replace(".", "-");
				logger.info("Date to be parsed "+expDateStr);
				if(expDateStr.length() <10){
					logger.info("excptional case handling of yy format");
					DateFormat sdf = new SimpleDateFormat(dateFormat.substring(0,dateFormat.length()-3));
					this.expiryDate = new Timestamp(sdf.parse(expDateStr).getTime());
				}else{
					this.expiryDate =new Timestamp(df.parse(expDateStr).getTime());
				}
				logger.info("\n\n parsed expiry date" + this.expiryDate);
			} 
			this.invoiceID = arr[11];
			if(arr.length >11){
				if(arr[12]!=null && !arr[12].trim().isEmpty()){
					this.addnl_dtl1 = arr[12];
				}
				if(arr[13]!=null && !arr[13].trim().isEmpty()){
					this.addnl_dtl2 = arr[13];
				}
				if(arr[14]!=null && !arr[14].trim().isEmpty()){
					this.addnl_dtl3 = arr[14];
				}
			}
			this.fileSerNum = file_serial; // TODO select MY_SEQ_NAME.currval from DUAL
			this.merchantId = merchant_id;
			this.userId = user_id;
			this.created_by = merchant_id + "__" +user_id;
			Date createdAt  = new Date();
			this.created_at = createdAt;
		}catch(Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	@Override
	public String toString() {
		return "CollectPayTable [logger=" + logger + ", serNo=" + serNo
				+ ", payerName=" + payerName + ", payerMobNo=" + payerMobNo
				+ ", emailId=" + emailId + ", amount=" + amount + ", dueDate="
				+ dueDate + ", due_date=" + due_date + ", remarks=" + remarks
				+ ", status=" + status + ", paymentReference="
				+ paymentReference + ", agentMobile=" + agentMobile
				+ ", consumerReference=" + consumerReference + ", expiryDate="
				+ expiryDate + ", exp_date=" + exp_date + ", invoiceID="
				+ invoiceID + ", fileSerNum=" + fileSerNum + ", merchantId="
				+ merchantId + ", userId=" + userId + ", failure_reason="
				+ failure_reason + ", addnl_dtl1=" + addnl_dtl1
				+ ", addnl_dtl2=" + addnl_dtl2 + ", addnl_dtl3=" + addnl_dtl3
				+ ", created_by=" + created_by + ", created_at=" + created_at
				+ ", Last_edited_by=" + Last_edited_by + ", Last_edited_at="
				+ Last_edited_at + "]";
	}
}

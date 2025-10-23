package com.fonepaisa.portal.db.merchleads;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;

@Entity
@Table(name = "BULK_TRANSFER_CREDIT")
public class BulkTranCreditTable implements Serializable, UploadRequestHandlerInterface {
	Logger logger = Logger.getLogger(BulkTranCreditTable.class);
	
	 
	private static final long serialVersionUID = -7315768046623917206L;
	private long ser_no;
	private String farmer_id;
	private double amount;
	private String remarks;
	private String status;
	private String payment_reference;
	private Long file_ser_no;
	private String merchant_id;
	private String failure_reason;
	private String created_by; 
	private Date created_at;
	private String Last_edited_by; 
	private Date Last_edited_at;

	
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="bulk_tran_credit_seq")
	@SequenceGenerator(
		name="bulk_tran_credit_seq",
		sequenceName="bulk_tran_credit_seq",
		allocationSize = 1,
		initialValue= 1
	)
	@Column(name = "SER_NO")
	public long getSer_no() {
		return ser_no;
	}
	public void setSer_no(long ser_no) {
		this.ser_no = ser_no;
	}
	@Column(name = "farmer_id") 
	public String getFarmer_id() {
		return farmer_id;
	}

	public void setFarmer_id(String farmer_id) {
		this.farmer_id = farmer_id;
	}
	@Column(name = "amount") 
	public double getAmount() {
		return amount;
	}
	public void setAmount(double amount) {
		this.amount = amount;
	}
	@Column(name = "remarks") 
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	@Column(name = "status") 
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	@Column(name = "payment_reference") 
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	@Column(name = "file_ser_no") 
	public Long getFile_ser_no() {
		return file_ser_no;
	}
	public void setFile_ser_no(Long file_ser_no) {
		this.file_ser_no = file_ser_no;
	}
	@Column(name = "merchant_id") 
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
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
	
	public boolean arrayToTable(String arr[], String dateFormat, 
			String user_id, String merchant_id, Long file_serial,String event_id) throws NumberFormatException {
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
			if(arr[0] == null || arr[0].trim().isEmpty()){
				logger.error("farmer id null so returning ");
				return false;
			}else{
				this.farmer_id = arr[0];	
			}
			if(arr[1] == null || arr[1].trim().isEmpty()  ||CommonUtil.regexValidation(arr[0],Constants.INVALID_NUMBER_REGEX)){
				logger.error("amount is null so returning ");
				return false;
			}else{
				this.amount = Double.parseDouble(arr[1]);
			}
			if(arr[2] == null || arr[2].trim().isEmpty()){
				logger.info("remarks null");
			}else{
				this.remarks = arr[2];
			}
			this.status = Constants.NOT_RAISED_FEE;
			this.file_ser_no = file_serial;
			this.merchant_id = merchant_id;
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
		return "BulkTranCreditTable [logger=" + logger + ", serNo=" + ser_no
				+ ", farmer_id=" + farmer_id + ", amount=" + amount
				+ ", remarks=" + remarks + ", status=" + status
				+ ", payment_reference=" + payment_reference + ", file_ser_no="
				+ file_ser_no + ", merchant_id=" + merchant_id
				+ ", failure_reason=" + failure_reason + ", created_by="
				+ created_by + ", created_at=" + created_at
				+ ", Last_edited_by=" + Last_edited_by + ", Last_edited_at="
				+ Last_edited_at + "]";
	}
}

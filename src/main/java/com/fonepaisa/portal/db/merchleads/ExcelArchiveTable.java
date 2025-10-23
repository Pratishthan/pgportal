package com.fonepaisa.portal.db.merchleads;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Arrays;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;


@Entity
@Table(name = "EXCEL_ARCHIVE")
public class ExcelArchiveTable {
	private long serNo               = 0;
	private String merchId           = "";
	private String instnId           = "";
	private Timestamp uploadTime;
	private Timestamp lastModified;
	private int recordCount          = 0;
	private int successCount         = 0;
	private int failureCount         = 0;
	private String status            = "";
	private String fileName          = "";
	private String delFlag           = "";
	private String tmpltId           = "";
	private String evtTId            = "";
	private String userId            = "";
	private byte[] origExcelFile;
	private byte[] errorFile;
	private int processSucCnt        = 0;
	private int processFailCnt       = 0;
	private String csv_values;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private String created_at_for;
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="excel_arch_seq")
	@SequenceGenerator(
		name="excel_arch_seq",
		sequenceName="excel_arch_seq",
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
	
	@Size(max=15, message="Merchant ID can not be longer than 15 characters")
	@NotNull(message="Merchant ID can't be null")
	@Column(name = "MERCH_ID")
	public String getMerchId() {
		return merchId;
	}
	public void setMerchId(String merchId) {
		this.merchId = merchId;
	}
	@Size(max=15, message="Institution ID can not be longer than 10 characters")
	@Column(name = "INSTN_ID")
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	@Column(name = "UPLOAD_TIME")
	public Timestamp getUploadTime() {
		return uploadTime;
	}
	public void setUploadTime(Timestamp uploadTime) {
		this.uploadTime = uploadTime;
	}
	
	@Column(name = "LAST_MODIFIED")
	public Timestamp getLastModified() {
		return lastModified;
	}
	public void setLastModified(Timestamp lastModified) {
		this.lastModified = lastModified;
	}
	@Min(value=0, message="Record count can not be less than zero")
	@Max(value=999999999, message="Too many records")
	@Column(name = "RECORD_CNT")
	public int getRecordCount() {
		return recordCount;
	}
	public void setRecordCount(int recordCount) {
		this.recordCount = recordCount;
	}
	@Min(value=0, message="Success count can not be less than zero")
	@Max(value=999999999, message="Too many success records")
	@Column(name = "SUCCESS_CNT")
	public int getSuccessCount() {
		return successCount;
	}
	public void setSuccessCount(int successCount) {
		this.successCount = successCount;
	}
	@Min(value=0, message="Failure count can not be less than zero")
	@Max(value=999999999, message="Too many failure records")
	@Column(name = "FAILURE_CNT")
	public int getFailureCount() {
		return failureCount;
	}
	public void setFailureCount(int failureCount) {
		this.failureCount = failureCount;
	}
	@Column(name = "STATUS")
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	@Column(name = "FILE_NAME")
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	@Column(name = "DEL_FLAG")
	public String getDelFlag() {
		return delFlag;
	}
	public void setDelFlag(String delFlag) {
		this.delFlag = delFlag;
	}
	@Column(name = "TMPLT_ID")
	public String getTmpltId() {
		return tmpltId;
	}
	public void setTmpltId(String tmpltId) {
		this.tmpltId = tmpltId;
	}
	@Column(name = "EVT_ID")
	public String getEvtTId() {
		return evtTId;
	}
	public void setEvtTId(String evtTId) {
		this.evtTId = evtTId;
	}
	@Column(name = "ORIG_EXCEL_FILE")
	public byte[] getOrigExcelFile() {
		return origExcelFile;
	}
	public void setOrigExcelFile(byte[] origExcelFile) {
		this.origExcelFile = origExcelFile;
	}
	@Column(name = "ERROR_FILE")
	public byte[] getErrorFile() {
		return errorFile;
	}
	public void setErrorFile(byte[] errorFile) {
		this.errorFile = errorFile;
	}
	@Column(name = "USER_ID")
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	@Column(name = "process_suc_cnt")
	public int getProcessSucCnt() {
		return processSucCnt;
	}
	public void setProcessSucCnt(int processSucCnt) {
		this.processSucCnt = processSucCnt;
	}
	@Column(name = "process_fail_cnt")
	public int getProcessFailCnt() {
		return processFailCnt;
	}
	public void setProcessFailCnt(int processFailCnt) {
		this.processFailCnt = processFailCnt;
	}
	@Lob
	@Column(name = "csv_values") 
	public String getCsv_values() {
		return csv_values;
	}
	public void setCsv_values(String csv_values) {
		this.csv_values = csv_values;
	}
	@Column(name = "mod_count") 
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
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
	@Column(name = "last_edited_by") 
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "last_edited_at") 
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Transient
	public String getCreated_at_for() {
		return created_at_for;
	}
	public void setCreated_at_for(String created_at_for) {
		this.created_at_for = created_at_for;
	}
	@Override
	public String toString() {
		return "ExcelArchiveTable [serNo=" + serNo + ", merchId=" + merchId
				+ ", instnId=" + instnId + ", uploadTime=" + uploadTime
				+ ", lastModified=" + lastModified + ", recordCount="
				+ recordCount + ", successCount=" + successCount
				+ ", failureCount=" + failureCount + ", status=" + status
				+ ", fileName=" + fileName + ", delFlag=" + delFlag
				+ ", tmpltId=" + tmpltId + ", evtTId=" + evtTId + ", userId="
				+ userId + ", origExcelFile=" + Arrays.toString(origExcelFile)
				+ ", errorFile=" + Arrays.toString(errorFile)
				+ ", processSucCnt=" + processSucCnt + ", processFailCnt="
				+ processFailCnt + ", csv_values=" + csv_values
				+ ", mod_count=" + mod_count + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", last_edited_by="
				+ last_edited_by + ", last_edited_at=" + last_edited_at
				+ ", created_at_for=" + created_at_for + "]";
	}
	
	
}

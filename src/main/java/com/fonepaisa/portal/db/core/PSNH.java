package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import com.fonepaisa.portal.common.PortalSession;

@Entity
@Table(name = "PAYMENT_SESSION_HISTORY_TABLE")
public class PSNH implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 4614939137542553115L;
	private String sessionId;
	private String shortSession;
	private Date createdDate;	
	private String originatingTranType;
	private String currentTranType;
	private Character traceFlg;
	private String traceFileName;
	private Character subStatus;
	private String instnId;
	private String payeeInstnId;
	private String payeeId;
	private String payerInstnId;
	private String payerId;
	private String reference;
	private Integer timeout;
	private Integer snoozeTimeOut;
	private Integer noOfAttempts;
	private Blob originatingMessage;
	private Blob inputTransaction;
	private Blob outputTransaction;
	private Date sessionDate;
	private Date sessionUptoDate;
	private String payeeDevId;
	private String payerDevId;
	private Blob paymentActivity;
	private String reqId;
	private BigDecimal amt;
	private BigDecimal discount;
	private BigDecimal fee;
	private BigDecimal total;
	private BigDecimal revdAmt;
	private String createdBy;
	private Date createdAt;
	private String lastEditedBy;
	private Date lastEditedAt;
	private Integer modCount;
	private String confirm_id;
	@Id
	@Column(name = "SESSION_ID")
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	@Column(name = "SHORT_SESSION")
	public String getShortSession() {
		return shortSession;
	}
	public void setShortSession(String shortSession) {
		this.shortSession = shortSession;
	}
	@Column(name = "ORIGINATING_TRAN_TYPE")
	public String getOriginatingTranType() {
		return originatingTranType;
	}
	public void setOriginatingTranType(String originatingTranType) {
		this.originatingTranType = originatingTranType;
	}
	@Column(name = "CURRENT_TRAN_TYPE")
	public String getCurrentTranType() {
		return currentTranType;
	}
	public void setCurrentTranType(String currentTranType) {
		this.currentTranType = currentTranType;
	}
	@Column(name = "TRACE_FLG")
	public Character getTraceFlg() {
		return traceFlg;
	}
	public void setTraceFlg(Character traceFlg) {
		this.traceFlg = traceFlg;
	}
	@Column(name = "TRACE_FILENAME")
	public String getTraceFileName() {
		return traceFileName;
	}
	public void setTraceFileName(String traceFileName) {
		this.traceFileName = traceFileName;
	}
	@Column(name = "SUB_STATUS")
	public Character getSubStatus() {
		return subStatus;
	}
	public void setSubStatus(Character subStatus) {
		this.subStatus = subStatus;
	}
	@Column(name = "INSTN_ID")
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	@Column(name = "PAYEE_INSTN_ID")
	public String getPayeeInstnId() {
		return payeeInstnId;
	}
	public void setPayeeInstnId(String payeeInstnId) {
		this.payeeInstnId = payeeInstnId;
	}
	@Column(name = "PAYEE_ID")
	public String getPayeeId() {
		return payeeId;
	}
	public void setPayeeId(String payeeId) {
		this.payeeId = payeeId;
	}
	@Column(name = "PAYER_INSTN_ID")
	public String getPayerInstnId() {
		return payerInstnId;
	}
	public void setPayerInstnId(String payerInstnId) {
		this.payerInstnId = payerInstnId;
	}
	@Column(name = "PAYER_ID")
	public String getPayerId() {
		return payerId;
	}
	public void setPayerId(String payerId) {
		this.payerId = payerId;
	}
	@Column(name = "REFERENCE")
	public String getReference() {
		return reference;
	}
	public void setReference(String reference) {
		this.reference = reference;
	}
	@Column(name = "TIMEOUT")
	public Integer getTimeout() {
		return timeout;
	}
	public void setTimeout(Integer timeout) {
		this.timeout = timeout;
	}
	@Column(name = "SNOOZE_TIMEOUT")
	public Integer getSnoozeTimeOut() {
		return snoozeTimeOut;
	}
	public void setSnoozeTimeOut(Integer snoozeTimeOut) {
		this.snoozeTimeOut = snoozeTimeOut;
	}
	@Column(name = "NO_OF_ATTEMPTS")
	public Integer getNoOfAttempts() {
		return noOfAttempts;
	}
	public void setNoOfAttempts(Integer noOfAttempts) {
		this.noOfAttempts = noOfAttempts;
	}
	@Column(name = "ORIGINATING_MESSAGE")
	public Blob getOriginatingMessage() {
		return originatingMessage;
	}
	public void setOriginatingMessage(Blob originatingMessage) {
		this.originatingMessage = originatingMessage;
	}
	@Column(name = "INPUT_TRANSACTION")
	public Blob getInputTransaction() {
		return inputTransaction;
	}
	public void setInputTransaction(Blob inputTransaction) {
		this.inputTransaction = inputTransaction;
	}
	@Column(name = "OUTPUT_TRANSACTION")
	public Blob getOutputTransaction() {
		return outputTransaction;
	}
	public void setOutputTransaction(Blob outputTransaction) {
		this.outputTransaction = outputTransaction;
	}
	@Column(name = "SESSION_DATE")
	public Date getSessionDate() {
		return sessionDate;
	}
	public void setSessionDate(Date sessionDate) {
		this.sessionDate = sessionDate;
	}
	@Column(name = "SESSION_UPTO_DATE")
	public Date getSessionUptoDate() {
		return sessionUptoDate;
	}
	public void setSessionUptoDate(Date sessionUptoDate) {
		this.sessionUptoDate = sessionUptoDate;
	}
	@Column(name = "PAYEE_DEV_ID")
	public String getPayeeDevId() {
		return payeeDevId;
	}
	public void setPayeeDevId(String payeeDevId) {
		this.payeeDevId = payeeDevId;
	}
	@Column(name = "PAYER_DEV_ID")
	public String getPayerDevId() {
		return payerDevId;
	}
	public void setPayerDevId(String payerDevId) {
		this.payerDevId = payerDevId;
	}
	@Column(name = "PAYMENT_ACTIVITY")
	public Blob getPaymentActivity() {
		return paymentActivity;
	}
	public void setPaymentActivity(Blob paymentActivity) {
		this.paymentActivity = paymentActivity;
	}
	@Column(name = "REQ_ID")
	public String getReqId() {
		return reqId;
	}
	public void setReqId(String reqId) {
		this.reqId = reqId;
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
	@Column(name = "REVD_AMT")
	public BigDecimal getRevdAmt() {
		return revdAmt;
	}
	public void setRevdAmt(BigDecimal revdAmt) {
		this.revdAmt = revdAmt;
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
	@Column(name = "MOD_COUNT")
	public Integer getModCount() {
		return modCount;
	}
	public void setModCount(Integer modCount) {
		this.modCount = modCount;
	}
	@Column(name = "CREATED_DATE")
	public Date getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}
	@Column(name = "CONFIRM_ID")
	public String getConfirm_id() {
		return confirm_id;
	}
	public void setConfirm_id(String confirm_id) {
		this.confirm_id = confirm_id;
	}
	public static PSNH getPSNH(PortalSession portalSession,String session_id) {
		Criteria criteria = portalSession.getCoreSession().createCriteria(PSNH.class);
		criteria.add(Restrictions.eq("sessionId", session_id));
		return (PSNH) criteria.uniqueResult();
	}
}

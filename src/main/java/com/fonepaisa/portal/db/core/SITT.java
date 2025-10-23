package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "STANDING_INSTRUCTION_TRANSACTION_TABLE")
public class SITT implements Serializable {
    /**
     * 
     */
    private static final long serialVersionUID = 6794121314349480952L;

    private String session_id;
    private String si_token;
    private String invoice_id;
    private double amount;
    private String payment_reference;
    private Character status_flg;
    private String payment_date;
    private String payment_method;
    private String txn_id;
    private String txn_type;
    private Blob addnl_info;
    private String note;
    private Integer mod_count;
    private String createdBy;
    private Date createdAt;
    private String lastEditedBy;
    private Date lastEditedAt;
    
    @Id
    @Column(name = "SESSION_ID")
    public String getSession_id() {
        return session_id;
    }
    public void setSession_id(String session_id) {
        this.session_id = session_id;
    }
    
    @Column(name = "SI_TOKEN")
    public String getSi_token() {
        return si_token;
    }
    public void setSi_token(String si_token) {
        this.si_token = si_token;
    }
    
    @Column(name = "INVOICE_ID")
    public String getInvoice_id() {
        return invoice_id;
    }
    public void setInvoice_id(String invoice_id) {
        this.invoice_id = invoice_id;
    }

    @Column(name = "AMOUNT")
    public double getAmount() {
        return amount;
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }

    @Column(name = "PAYMENT_REFERENCE")
    public String getPayment_reference() {
        return payment_reference;
    }
    public void setPayment_reference(String payment_reference) {
        this.payment_reference = payment_reference;
    }

    @Column(name = "STATUS_FLAG")
    public Character getStatus_flg() {
        return status_flg;
    }
    public void setStatus_flg(Character status_flg) {
        this.status_flg = status_flg;
    }

    @Column(name = "PAYMENT_DATE")
    public String getPayment_date() {
        return payment_date;
    }
    public void setPayment_date(String payment_date) {
        this.payment_date = payment_date;
    }
    
    @Column(name = "PAYMENT_METHOD")
    public String getPayment_method() {
        return payment_method;
    }
    public void setPayment_method(String payment_method) {
        this.payment_method = payment_method;
    }
    
    @Column(name = "ADDNL_INFO")
    public Blob getAddnl_info() {
        return addnl_info;
    }
    public void setAddnl_info(Blob addnl_info) {
        this.addnl_info = addnl_info;
    }
    
    @Column(name = "NOTE")
    public String getNote() {
        return note;
    }
    public void setNote(String note) {
        this.note = note;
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
    @Column(name = "TXN_TYPE")
    public String getTxn_type() {
        return txn_type;
    }
    public void setTxn_type(String txn_type) {
        this.txn_type = txn_type;
    }
    @Override
    public String toString() {
        return "SITT [session_id=" + session_id + ", si_token=" + si_token + ", invoice_id=" + invoice_id + ", amount="
                + amount + ", payment_reference=" + payment_reference + ", status_flg=" + status_flg + ", payment_date="
                + payment_date + ", payment_method=" + payment_method + ", txn_id=" + txn_id + ", txn_type=" + txn_type
                + ", addnl_info=" + addnl_info + ", note=" + note + ", mod_count=" + mod_count + ", createdBy="
                + createdBy + ", createdAt=" + createdAt + ", lastEditedBy=" + lastEditedBy + ", lastEditedAt="
                + lastEditedAt + "]";
    }
    @Column(name = "MOD_COUNT")
    public Integer getMod_count() {
        return mod_count;
    }
    public void setMod_count(Integer mod_count) {
        this.mod_count = mod_count;
    }
	@Column(name = "CARD_TOKEN")
    public String getTxn_id() {
        return txn_id;
    }
    public void setTxn_id(String txn_id) {
        this.txn_id = txn_id;
    }
    
}

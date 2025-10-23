package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "STANDING_INSTRUCTION_REFUND_TABLE")
public class SIRT  implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 6794121314349480952L;

    private String rev_payment_reference;
    private String payment_reference;
    private String si_token;
    private String invoice_id;
    private String rev_reference;
    private double amount;
    private double rev_amount;
    private String note;
    private Integer mod_count;
    private String createdBy;
    private Date createdAt;
    private String lastEditedBy;
    private Date lastEditedAt;
    
    @Id
    @Column(name = "REV_PAYMENT_REFERENCE")
    public String getRev_payment_reference() {
        return rev_payment_reference;
    }
    public void setRev_payment_reference(String rev_payment_reference) {
        this.rev_payment_reference = rev_payment_reference;
    }
    @Column(name = "PAYMENT_REFERENCE")
    public String getPayment_reference() {
        return payment_reference;
    }
    public void setPayment_reference(String payment_reference) {
        this.payment_reference = payment_reference;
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
    @Column(name = "REV_REFERENCE")
    public String getRev_reference() {
        return rev_reference;
    }
    public void setRev_reference(String rev_reference) {
        this.rev_reference = rev_reference;
    }
    @Column(name = "AMOUNT")
    public double getAmount() {
        return amount;
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }
    @Column(name = "REV_AMOUNT")
    public double getRev_amount() {
        return rev_amount;
    }
    public void setRev_amount(double rev_amount) {
        this.rev_amount = rev_amount;
    }
    @Column(name = "NOTE")
    public String getNote() {
        return note;
    }
    public void setNote(String note) {
        this.note = note;
    }
    @Column(name = "MOD_COUNT")
    public Integer getMod_count() {
        return mod_count;
    }
    public void setMod_count(Integer mod_count) {
        this.mod_count = mod_count;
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
    @Override
    public String toString() {
        return "SIRT [rev_payment_reference=" + rev_payment_reference + ", payment_reference=" + payment_reference
                + ", si_token=" + si_token + ", invoice_id=" + invoice_id + ", rev_reference=" + rev_reference
                + ", amount=" + amount + ", rev_amount=" + rev_amount + ", note=" + note + ", mod_count=" + mod_count
                + ", createdBy=" + createdBy + ", createdAt=" + createdAt + ", lastEditedBy=" + lastEditedBy
                + ", lastEditedAt=" + lastEditedAt + "]";
    }
    
}

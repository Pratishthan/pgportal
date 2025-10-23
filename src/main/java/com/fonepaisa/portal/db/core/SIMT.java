package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "STANDING_INSTRUCTION_MANAGEMENT_TABLE")
public class SIMT implements Serializable {
    /**
     * 
     */
    private static final long serialVersionUID = 6794121314349480952L;
    
    private String si_token;
    private String id;
    private String merchant_id;
    private String merchant_display;
    private String invoice_id;
    private double amount;
    private Character si_status_flg;
    private Character si_enable_flg;
    private String mobile_no;
    private String email;
    private String consumer_reference;
    private String callback_url;
    private String callback_failure_url;
    private Blob addnl_info;
    private String txn_id;
    private String card_display;
    private String card_addnl_detail;
    private Integer mod_count;
    private String createdBy;
    private Date createdAt;
    private String lastEditedBy;
    private Date lastEditedAt;
    
    @Id
    @Column(name = "SI_TOKEN")
    public String getSi_token() {
        return si_token;
    }
    public void setSi_token(String si_token) {
        this.si_token = si_token;
    }
    
    @Column(name = "ID")
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    
    @Column(name = "MERCHANT_ID")
    public String getMerchant_id() {
        return merchant_id;
    }
    public void setMerchant_id(String merchant_id) {
        this.merchant_id = merchant_id;
    }
    
    @Column(name = "MERCHANT_DISPLAY_NAME")
    public String getMerchant_display() {
        return merchant_display;
    }
    public void setMerchant_display(String merchant_display) {
        this.merchant_display = merchant_display;
    }
    
    @Column(name = "REG_INVOICE_ID")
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
    
    @Column(name = "SI_STATUS_FLAG")
    public Character getStatus_flg() {
        return si_status_flg;
    }
    public void setStatus_flg(Character status_flg) {
        this.si_status_flg = status_flg;
    }
    
    @Column(name = "MOBILE_NO")
    public String getMobile_no() {
        return mobile_no;
    }
    public void setMobile_no(String mobile_no) {
        this.mobile_no = mobile_no;
    }
    
    @Column(name = "EMAIL")
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    
    @Column(name = "CONSUMER_REFERENCE")
    public String getConsumer_reference() {
        return consumer_reference;
    }
    public void setConsumer_reference(String consumer_reference) {
        this.consumer_reference = consumer_reference;
    }
    
    @Column(name = "CALLBACK_URL")
    public String getCallback_url() {
        return callback_url;
    }
    public void setCallback_url(String callback_url) {
        this.callback_url = callback_url;
    }
    
    @Column(name = "CALLBACK_FAILURE_URL")
    public String getCallback_failure_url() {
        return callback_failure_url;
    }
    public void setCallback_failure_url(String callback_failure_url) {
        this.callback_failure_url = callback_failure_url;
    }
    
    @Column(name = "ADDNL_INFO")
    public Blob getAddnl_info() {
        return addnl_info;
    }
    public void setAddnl_info(Blob addnl_info) {
        this.addnl_info = addnl_info;
    }
    
    @Column(name = "CARD_DISPLAY")
    public String getCard_display() {
        return card_display;
    }
    public void setCard_display(String card_display) {
        this.card_display = card_display;
    }

    @Column(name = "CARD_ADDNL_DETAIL")
    public String getCard_addnl_detail() {
        return card_addnl_detail;
    }
    public void setCard_addnl_detail(String card_addnl_detail) {
        this.card_addnl_detail = card_addnl_detail;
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
        return "SIMT [si_token=" + si_token + ", id=" + id + ", merchant_id=" + merchant_id + ", merchant_display="
                + merchant_display + ", invoice_id=" + invoice_id + ", amount=" + amount + ", si_status_flg="
                + si_status_flg + ", si_enable_flg=" + si_enable_flg + ", mobile_no=" + mobile_no + ", email=" + email
                + ", consumer_reference=" + consumer_reference + ", callback_url=" + callback_url
                + ", callback_failure_url=" + callback_failure_url + ", addnl_info=" + addnl_info + ", txn_id=" + txn_id
                + ", card_display=" + card_display + ", card_addnl_detail=" + card_addnl_detail + ", mod_count="
                + mod_count + ", createdBy=" + createdBy + ", createdAt=" + createdAt + ", lastEditedBy=" + lastEditedBy
                + ", lastEditedAt=" + lastEditedAt + "]";
    }
    @Column(name = "MOD_COUNT")
    public Integer getMod_count() {
        return mod_count;
    }
    public void setMod_count(Integer mod_count) {
        this.mod_count = mod_count;
    }
    @Column(name = "SI_ENABLE_FLAG")
    public Character getSi_enable_flg() {
        return si_enable_flg;
    }
    public void setSi_enable_flg(Character si_enable_flg) {
        this.si_enable_flg = si_enable_flg;
    }
	@Column(name = "CARD_TOKEN")
    public String getTxn_id() {
        return txn_id;
    }
    public void setTxn_id(String txn_id) {
        this.txn_id = txn_id;
    }
    
}

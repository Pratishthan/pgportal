package com.fonepaisa.fpportal.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "PAYMENT_MERCHANT_TABLE")
public class Payment_Merchant_Table {

    @Id
    @Column(name = "payment_reference")
    private String payment_ref;
    @Column(name = "dr_cr_ind")
    private String amount_ind;
    @Column(name = "invoice_amt")
    private String amount;
    @Column(name = "invoice_id")
    private String invoice_id;
    @Column(name = "payment_date")
    private String payment_date;
    @Column(name = "store_id")
    private String store_id;
    @Column(name = "consumer_id")
    private String consumer_id;
    @Column(name = "created_at")
    private String created_at;
    @Column(name = "instn_id")
    private String instn_id;
    @Column(name = "payout_reference")
    private String payout_reference;
    
    public String getPayout_reference() {
        return payout_reference;
    }
    public void setPayout_reference(String payout_reference) {
        this.payout_reference = payout_reference;
    }
    public String getInstn_id() {
        return instn_id;
    }
    public void setInstn_id(String instn_id) {
        this.instn_id = instn_id;
    }
    public String getCreated_at() {
        return created_at;
    }
    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }
    public String getConsumer_id() {
        return consumer_id;
    }
    public void setConsumer_id(String consumer_id) {
        this.consumer_id = consumer_id;
    }
    public String getStore_id() {
        return store_id;
    }
    public void setStore_id(String store_id) {
        this.store_id = store_id;
    }
    public String getPayment_date() {
        return payment_date;
    }
    public void setPayment_date(String payment_date) {
        this.payment_date = payment_date;
    }
    public String getPayment_ref() {
        return payment_ref;
    }
    public void setPayment_ref(String payment_ref) {
        this.payment_ref = payment_ref;
    }
    public String getAmount_ind() {
        return amount_ind;
    }
    public void setAmount_ind(String amount_ind) {
        this.amount_ind = amount_ind;
    }
    public String getAmount() {
        return amount;
    }
    public void setAmount(String amount) {
        this.amount = amount;
    }
    public String getInvoice_id() {
        return invoice_id;
    }
    public void setInvoice_id(String invoice_id) {
        this.invoice_id = invoice_id;
    }
}

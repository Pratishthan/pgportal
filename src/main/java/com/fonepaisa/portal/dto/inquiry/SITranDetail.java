package com.fonepaisa.portal.dto.inquiry;

public class SITranDetail {

    private Character status;
    private String payment_reference;
    private Double amount;
    private Double revd_amt;
    private Double rev_amt;
    private String payment_date;
    private String invoice_date;
    private String invoice_id;
    private String error;
    private String error_msg;
    private String addnl_info;
    private String mobile_no;
    private String email;
    
    public SITranDetail(){
        payment_reference = "";
        setAmount(0.00);
        setRevd_amt(0.00);
        setRev_amt(0.00);
        payment_date = "";
        invoice_date = "";
        invoice_id = "";
        error = "";
        error_msg = "";
        addnl_info = "";
        mobile_no = "";
        email = "";
    }
    public Character getStatus() {
        return status;
    }
    public void setStatus(Character status) {
        this.status = status;
    }
    public String getPayment_reference() {
        return payment_reference;
    }
    public void setPayment_reference(String payment_reference) {
        this.payment_reference = payment_reference;
    }
    public Double getAmount() {
        return amount;
    }
    public void setAmount(Double amount) {
        this.amount = amount;
    }
    public String getPayment_date() {
        return payment_date;
    }
    public void setPayment_date(String payment_date) {
        this.payment_date = payment_date;
    }
    public String getInvoice_id() {
        return invoice_id;
    }
    public void setInvoice_id(String invoice_id) {
        this.invoice_id = invoice_id;
    }
    public String getError() {
        return error;
    }
    public void setError(String error) {
        this.error = error;
    }
    public String getError_msg() {
        return error_msg;
    }
    public void setError_msg(String error_msg) {
        this.error_msg = error_msg;
    }
    @Override
    public String toString() {
        return "SITranDetail [status=" + status + ", payment_reference=" + payment_reference + ", amount=" + amount
                + ", revd_amt=" + revd_amt + ", payment_date=" + payment_date + ", invoice_date=" + invoice_date
                + ", invoice_id=" + invoice_id + ", error=" + error + ", error_msg=" + error_msg + ", addnl_info="
                + addnl_info + ", mobile_no=" + mobile_no + ", email=" + email + "]";
    }
    public String getInvoice_date() {
        return invoice_date;
    }
    public void setInvoice_date(String invoice_date) {
        this.invoice_date = invoice_date;
    }
    public Double getRevd_amt() {
        return revd_amt;
    }
    public void setRevd_amt(Double revd_amt) {
        this.revd_amt = revd_amt;
    }
    public String getAddnl_info() {
        return addnl_info;
    }
    public void setAddnl_info(String addnl_info) {
        this.addnl_info = addnl_info;
    }

    public String getMobile_no() {
        return mobile_no;
    }

    public void setMobile_no(String mobile_no) {
        this.mobile_no = mobile_no;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    public Double getRev_amt() {
        return rev_amt;
    }
    public void setRev_amt(Double rev_amt) {
        this.rev_amt = rev_amt;
    }
    
}

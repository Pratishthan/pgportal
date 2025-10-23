package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.ProcessDTO;

public class SIExecuteRequestDTO extends ProcessDTO{
    
    private String merchant_id;
    private String merchant_display;
    /*TODO
     * have to merge the below 2 fields 
     */
    private String invoice_id; // is given to outer world in api 
    private String invoice; // is sent by pg
    private String req_id; // unique request against which refund will be done
    private String payment_rev_reference;
    private String mobile_no;
    private String email;
    private String note;
    private Double amount;
    private Double revd_amt;
    private String sign;
    private String consumer_reference;
    
    private String si_token;
    private String addnl_info;
    private String payment_reference;
    private String status;
    private String error;
    private String error_msg;
    private String payment_type;
    private String payment_detail;
    private String payment_date;
    private String txn_id;
    private String card_display;
    private String card_addnl_detail;
    
    public SIExecuteRequestDTO(){
        super();
        this.merchant_id = "";
        this.merchant_display = "";
        this.invoice_id = "";
        this.req_id = "";
        this.mobile_no = "";
        this.email = "";
        this.note = "";
        this.amount = 0.00;
        this.sign = "";
        this.consumer_reference = "";
        
        this.si_token = "";
        this.addnl_info = "";
        this.payment_reference = "";
        this.status = "";
        this.error = "";
        this.error_msg = "";
        this.payment_type = "";
        this.payment_detail = "";
        this.payment_date = "";
        this.txn_id = "";
        this.card_display = "";
        this.card_addnl_detail = "";
    }
    
    public String getCard_display() {
        return card_display;
    }
    public void setCard_display(String card_display) {
        this.card_display = card_display;
    }
    public String getCard_addnl_detail() {
        return card_addnl_detail;
    }
    public void setCard_addnl_detail(String card_addnl_detail) {
        this.card_addnl_detail = card_addnl_detail;
    }
    
    public String getMerchant_id() {
        return merchant_id;
    }
    public void setMerchant_id(String merchant_id) {
        this.merchant_id = merchant_id;
    }
    public String getMerchant_display() {
        return merchant_display;
    }
    public void setMerchant_display(String merchant_display) {
        this.merchant_display = merchant_display;
    }
    public String getInvoice_id() {
        return invoice_id;
    }
    public void setInvoice_id(String invoice_id) {
        this.invoice_id = invoice_id;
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
    public String getNote() {
        return note;
    }
    public void setNote(String note) {
        this.note = note;
    }
    public Double getAmount() {
        return amount;
    }
    public void setAmount(Double amount) {
        this.amount = amount;
    }
    public String getSign() {
        return sign;
    }
    public void setSign(String sign) {
        this.sign = sign;
    }
    public String getSi_token() {
        return si_token;
    }
    public void setSi_token(String si_token) {
        this.si_token = si_token;
    }
    public String getAddnl_info() {
        return addnl_info;
    }
    public void setAddnl_info(String addnl_info) {
        this.addnl_info = addnl_info;
    }
    public String getPayment_reference() {
        return payment_reference;
    }
    public void setPayment_reference(String payment_reference) {
        this.payment_reference = payment_reference;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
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
    public String getPayment_type() {
        return payment_type;
    }
    public void setPayment_type(String payment_type) {
        this.payment_type = payment_type;
    }
    public String getPayment_detail() {
        return payment_detail;
    }
    public void setPayment_detail(String payment_detail) {
        this.payment_detail = payment_detail;
    }
    public String getPayment_date() {
        return payment_date;
    }
    public void setPayment_date(String payment_date) {
        this.payment_date = payment_date;
    }
    @Override
    public String toString() {
        return "SIExecuteRequestDTO [merchant_id=" + merchant_id + ", merchant_display=" + merchant_display
                + ", invoice_id=" + invoice_id + ", invoice=" + invoice + ", req_id=" + req_id + ", mobile_no="
                + mobile_no + ", email=" + email + ", note=" + note + ", amount=" + amount + ", sign=" + sign
                + ", consumer_reference=" + consumer_reference + ", si_token=" + si_token + ", addnl_info=" + addnl_info
                + ", payment_reference=" + payment_reference + ", status=" + status + ", error=" + error
                + ", error_msg=" + error_msg + ", payment_type=" + payment_type + ", payment_detail=" + payment_detail
                + ", payment_date=" + payment_date + ", txn_id=" + txn_id + ", card_display=" + card_display
                + ", card_addnl_detail=" + card_addnl_detail + "]";
    }
    public String getConsumer_reference() {
        return consumer_reference;
    }
    public void setConsumer_reference(String consumer_reference) {
        this.consumer_reference = consumer_reference;
    }

    public String getInvoice() {
        return invoice;
    }

    public void setInvoice(String invoice) {
        this.invoice = invoice;
    }

    public String getTxn_id() {
        return txn_id;
    }

    public void setTxn_id(String txn_id) {
        this.txn_id = txn_id;
    }

    public String getReq_id() {
        return req_id;
    }

    public void setReq_id(String req_id) {
        this.req_id = req_id;
    }

    public String getPayment_rev_reference() {
        return payment_rev_reference;
    }

    public void setPayment_rev_reference(String payment_rev_reference) {
        this.payment_rev_reference = payment_rev_reference;
    }

    public Double getRevd_amt() {
        return revd_amt;
    }

    public void setRevd_amt(Double revd_amt) {
        this.revd_amt = revd_amt;
    }
    
}

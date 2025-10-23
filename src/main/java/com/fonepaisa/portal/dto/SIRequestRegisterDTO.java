package com.fonepaisa.portal.dto;


public class SIRequestRegisterDTO {

    private String id;
    private String merchant_id;
    private String merchant_display;
    private String invoice_id;
    private String mobile_no;
    private String email;
    private String note;
    private String callback_url;
    private String callback_failure_url;
    private Double amount;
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
    
    public SIRequestRegisterDTO(){
        super();
        this.id="";
        this.merchant_id="";
        this.merchant_display="";
        this.invoice_id="";
        this.mobile_no="";
        this.email="";
        this.note="";
        this.callback_url="";
        this.callback_failure_url="";
        this.amount=0.00;
        this.sign="";
        this.consumer_reference="";
        
        this.si_token="";
        this.addnl_info="";
        this.payment_reference="";
        this.status="";
        this.error="";
        this.error_msg="";
        this.payment_type="";
        this.payment_detail="";
        this.payment_date="";
        this.txn_id="";
        this.card_display="";
        this.card_addnl_detail="";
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
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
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
    public String getCallback_url() {
        return callback_url;
    }
    public void setCallback_url(String callback_url) {
        this.callback_url = callback_url;
    }
    public String getCallback_failure_url() {
        return callback_failure_url;
    }
    public void setCallback_failure_url(String callback_failure_url) {
        this.callback_failure_url = callback_failure_url;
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
        return "SIRequestRegisterDTO [id=" + id + ", merchant_id=" + merchant_id + ", merchant_display="
                + merchant_display + ", invoice_id=" + invoice_id + ", mobile_no=" + mobile_no + ", email=" + email
                + ", note=" + note + ", callback_url=" + callback_url + ", callback_failure_url=" + callback_failure_url
                + ", amount=" + amount + ", sign=" + sign + ", consumer_reference=" + consumer_reference + ", si_token="
                + si_token + ", addnl_info=" + addnl_info + ", payment_reference=" + payment_reference + ", status="
                + status + ", error=" + error + ", error_msg=" + error_msg + ", payment_type=" + payment_type
                + ", payment_detail=" + payment_detail + ", payment_date=" + payment_date + ", txn_id=" + txn_id
                + ", card_display=" + card_display + ", card_addnl_detail=" + card_addnl_detail + "]";
    }
    public String getConsumer_reference() {
        return consumer_reference;
    }
    public void setConsumer_reference(String consumer_reference) {
        this.consumer_reference = consumer_reference;
    }
    public String getTxn_id() {
        return txn_id;
    }
    public void setTxn_id(String txn_id) {
        this.txn_id = txn_id;
    }
    
}

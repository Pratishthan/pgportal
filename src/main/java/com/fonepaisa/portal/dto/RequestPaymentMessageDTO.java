package com.fonepaisa.portal.dto;


public class RequestPaymentMessageDTO {
    private String id;
    private String invoice;
    private String req_id;
    private Double amount = 0.00;
    private Double amt = 0.00; //used to send amount to refund api
    private String merchant_id;
    private String merchant_display;
    private String sign;
    private String payment_type;
    private Double invoiceAmount = 0.00;
    private String mobileNo;
    private String email;
    private String addnl_info;
    private String consumer_ref;
    private String note;
    private String execute_txn_id;

    private String save;
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getInvoice() {
        return invoice;
    }
    public void setInvoice(String invoice) {
        this.invoice = invoice;
    }
    public Double getAmount() {
        return amount;
    }
    public void setAmount(Double amount) {
        this.amount = amount;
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
    public String getSign() {
        return sign;
    }
    public void setSign(String sign) {
        this.sign = sign;
    }
    public String getPayment_type() {
        return payment_type;
    }
    public void setPayment_type(String payment_type) {
        this.payment_type = payment_type;
    }
    public Double getInvoiceAmount() {
        return invoiceAmount;
    }
    public void setInvoiceAmount(Double invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
    }
    public String getMobileNo() {
        return mobileNo;
    }
    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getAddnl_info() {
        return addnl_info;
    }
    public void setAddnl_info(String addnl_info) {
        this.addnl_info = addnl_info;
    }
    public String getConsumer_ref() {
        return consumer_ref;
    }
    public void setConsumer_ref(String consumer_ref) {
        this.consumer_ref = consumer_ref;
    }
    public String getNote() {
        return note;
    }
    public void setNote(String note) {
        this.note = note;
    }
    public String getSave() {
        return save;
    }
    public void setSave(String save) {
        this.save = save;
    }
    @Override
    public String toString() {
        return "RequestPaymentMessageDTO [id=" + id + ", invoice=" + invoice + ", req_id=" + req_id + ", amount="
                + amount + ", amt=" + amt + ", merchant_id=" + merchant_id + ", merchant_display=" + merchant_display
                + ", sign=" + sign + ", payment_type=" + payment_type + ", invoiceAmount=" + invoiceAmount
                + ", mobileNo=" + mobileNo + ", email=" + email + ", addnl_info=" + addnl_info + ", consumer_ref="
                + consumer_ref + ", note=" + note + ", execute_txn_id=" + execute_txn_id + ", save=" + save + "]";
    }
    public String getExecute_txn_id() {
        return execute_txn_id;
    }
    public void setExecute_txn_id(String execute_txn_id) {
        this.execute_txn_id = execute_txn_id;
    }
    public String getReq_id() {
        return req_id;
    }
    public void setReq_id(String req_id) {
        this.req_id = req_id;
    }
    public Double getAmt() {
        return amt;
    }
    public void setAmt(Double amt) {
        this.amt = amt;
    }
    
    
}

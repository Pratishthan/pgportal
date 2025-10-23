package com.fonepaisa.portal.dto.inquiry;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.dto.InquiryRequestDTO;

public class SITranInquiryDTO extends InquiryRequestDTO {

    private String merchant_id;
    private String merchant_display;
    private String invoice_id;
    private String si_token;
    private String sign;
    private String error;
    private String error_msg;
    private String from_date;
    private String to_date;
    private Character active_flg;
    private String payment_reference;
    private String search;
    private ArrayList<SITranDetail> siTranDetail;
	@JsonIgnore
	private String from_date_id;
	@JsonIgnore
	private String to_date_id;
    
    public SITranInquiryDTO(){
        super();
        merchant_id = "";
        merchant_display = "";
        invoice_id = "";
        si_token = "";
        sign = "";
        error = "";
        error_msg = "";
        from_date = "";
        to_date = "";
        payment_reference = "";
        search = "";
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
    public String getSi_token() {
        return si_token;
    }
    public void setSi_token(String si_token) {
        this.si_token = si_token;
    }
    public String getSign() {
        return sign;
    }
    public void setSign(String sign) {
        this.sign = sign;
    }
    @Override
    public String toString() {
        return "SITranInquiryDTO [merchant_id=" + merchant_id + ", merchant_display=" + merchant_display
                + ", invoice_id=" + invoice_id + ", si_token=" + si_token + ", sign=" + sign + ", error=" + error
                + ", error_msg=" + error_msg + ", from_date=" + from_date + ", to_date=" + to_date + ", active_flg="
                + active_flg + ", payment_reference=" + payment_reference + ", search=" + search + ", siTranDetail="
                + siTranDetail + "]";
    }
    public Character getActive_flg() {
        return active_flg;
    }
    public void setActive_flg(Character active_flg) {
        this.active_flg = active_flg;
    }

    public ArrayList<SITranDetail> getSiTranDetail() {
        return siTranDetail;
    }

    public void setSiTranDetail(ArrayList<SITranDetail> siTranDetail) {
        this.siTranDetail = siTranDetail;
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

    public String getTo_date() {
        return to_date;
    }

    public void setTo_date(String to_date) {
        this.to_date = to_date;
    }

    public String getFrom_date() {
        return from_date;
    }

    public void setFrom_date(String from_date) {
        this.from_date = from_date;
    }

    public String getPayment_reference() {
        return payment_reference;
    }

    public void setPayment_reference(String payment_reference) {
        this.payment_reference = payment_reference;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }
	public String getFrom_date_id() {
		return from_date_id;
	}
	public void setFrom_date_id(String from_date_id) {
		this.from_date_id = from_date_id;
	}
	public String getTo_date_id() {
		return to_date_id;
	}
	public void setTo_date_id(String to_date_id) {
		this.to_date_id = to_date_id;
	}
}

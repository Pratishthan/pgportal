package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;

public class GSTInvReportViewList {
   
    private String institution_id;
    private String bene_id;
    private BigDecimal period_id;
    private String address1;
    private String address2;
    private String city;
    private String state;
    private String country;
    private String pincode;
    private String pan_no;
    private String email;
    private Character gst_flag;
    private BigDecimal tdr;
    private BigDecimal tax;
    private BigDecimal invoice_amt;
    private String invoice_num;
    private String entity_name;
    private String gstin;
    
    public String getInstitution_id() {
        return institution_id;
    }
    public void setInstitution_id(String institution_id) {
        this.institution_id = institution_id;
    }
    public String getBene_id() {
        return bene_id;
    }
    public void setBene_id(String bene_id) {
        this.bene_id = bene_id;
    }
    public BigDecimal getPeriod_id() {
        return period_id;
    }
    public void setPeriod_id(BigDecimal period_id) {
        this.period_id = period_id;
    }
    public String getAddress1() {
        return address1;
    }
    public void setAddress1(String address1) {
        this.address1 = address1;
    }
    public String getAddress2() {
        return address2;
    }
    public void setAddress2(String address2) {
        this.address2 = address2;
    }
    public String getCity() {
        return city;
    }
    public void setCity(String city) {
        this.city = city;
    }
    public String getState() {
        return state;
    }
    public void setState(String state) {
        this.state = state;
    }
    public String getCountry() {
        return country;
    }
    public void setCountry(String country) {
        this.country = country;
    }
    public String getPincode() {
        return pincode;
    }
    public void setPincode(String pincode) {
        this.pincode = pincode;
    }
    public String getPan_no() {
        return pan_no;
    }
    public void setPan_no(String pan_no) {
        this.pan_no = pan_no;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public Character getGst_flag() {
        return gst_flag;
    }
    public void setGst_flag(Character gst_flag) {
        this.gst_flag = gst_flag;
    }
    public BigDecimal getTdr() {
        return tdr;
    }
    public void setTdr(BigDecimal tdr) {
        this.tdr = tdr;
    }
    public BigDecimal getTax() {
        return tax;
    }
    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }
    public BigDecimal getInvoice_amt() {
        return invoice_amt;
    }
    public void setInvoice_amt(BigDecimal invoice_amt) {
        this.invoice_amt = invoice_amt;
    }
    public String getInvoice_num() {
        return invoice_num;
    }
    public void setInvoice_num(String invoice_num) {
        this.invoice_num = invoice_num;
    }
    public String getEntity_name() {
        return entity_name;
    }
    public void setEntity_name(String entity_name) {
        this.entity_name = entity_name;
    }
    public String getGstin() {
        return gstin;
    }
    public void setGstin(String gstin) {
        this.gstin = gstin;
    }
    
    @Override
    public String toString() {
        return "GSTInvReportViewList [institution_id=" + institution_id + ", bene_id=" + bene_id + ", period_id="
                + period_id + ", address1=" + address1 + ", address2=" + address2 + ", city=" + city + ", state="
                + state + ", country=" + country + ", pincode=" + pincode + ", pan_no=" + pan_no + ", email=" + email
                + ", gst_flag=" + gst_flag + ", tdr=" + tdr + ", tax=" + tax + ", invoice_amt=" + invoice_amt
                + ", invoice_num=" + invoice_num + ", entity_name=" + entity_name + ", gstin=" + gstin + "]";
    }
    
}

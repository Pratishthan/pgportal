package com.fonepaisa.fpportal.dto;

import java.sql.Date;

public class GSTInvReportDTO {
    
    private String merchantId;
    private String beneId;
    private String invoiceGeneratedDate;
    private String regenerate;
    private int totalRecords;
    private String respCode;
    private String respMsg;
    
    public String getMerchantId() {
        return merchantId;
    }
    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }
    public String getBeneId() {
        return beneId;
    }
    public void setBeneId(String beneId) {
        this.beneId = beneId;
    }
    public int getTotalRecords() {
        return totalRecords;
    }
    public void setTotalRecords(int totalRecords) {
        this.totalRecords = totalRecords;
    }
    public String getRespCode() {
        return respCode;
    }
    public void setRespCode(String respCode) {
        this.respCode = respCode;
    }
    public String getRespMsg() {
        return respMsg;
    }
    public void setRespMsg(String respMsg) {
        this.respMsg = respMsg;
    }
    public String getInvoiceGeneratedDate() {
        return invoiceGeneratedDate;
    }
    public void setInvoiceGeneratedDate(String invoiceGeneratedDate) {
        this.invoiceGeneratedDate = invoiceGeneratedDate;
    }
    public String getRegenerate() {
        return regenerate;
    }
    public void setRegenerate(String regenerate) {
        this.regenerate = regenerate;
    }
    @Override
    public String toString() {
        return "GSTInvReportDTO [merchantId=" + merchantId + ", beneId=" + beneId + ", invoiceGeneratedDate="
                + invoiceGeneratedDate + ", regenerate=" + regenerate + ", totalRecords=" + totalRecords + ", respCode="
                + respCode + ", respMsg=" + respMsg + "]";
    } 
    
}

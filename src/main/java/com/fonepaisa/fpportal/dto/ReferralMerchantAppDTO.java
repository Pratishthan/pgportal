package com.fonepaisa.fpportal.dto;

public class ReferralMerchantAppDTO {
    
    private String mobile_no;
    private String ref_url;
    private String resp_code;
    
    public String getMobile_no() {
        return mobile_no;
    }
    public void setMobile_no(String mobile_no) {
        this.mobile_no = mobile_no;
    }
    public String getRef_url() {
        return ref_url;
    }
    public void setRef_url(String ref_url) {
        this.ref_url = ref_url;
    }
    public String getResp_code() {
        return resp_code;
    }
    public void setResp_code(String resp_code) {
        this.resp_code = resp_code;
    }

}

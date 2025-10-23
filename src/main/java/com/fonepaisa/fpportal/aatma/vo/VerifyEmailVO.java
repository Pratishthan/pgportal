package com.fonepaisa.fpportal.aatma.vo;

public class VerifyEmailVO {
    private String name;
    private String msg_ver;
    private String MTI;
    private String RRN;
    private String msg_hash;
    private String email_hash;
    private String response_code;
    private String response_display_message;
    
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getMsg_ver() {
        return msg_ver;
    }
    public void setMsg_ver(String msg_ver) {
        this.msg_ver = msg_ver;
    }
    public String getMTI() {
        return MTI;
    }
    public void setMTI(String mTI) {
        MTI = mTI;
    }
    public String getRRN() {
        return RRN;
    }
    public void setRRN(String rRN) {
        RRN = rRN;
    }
    public String getMsg_hash() {
        return msg_hash;
    }
    public void setMsg_hash(String msg_hash) {
        this.msg_hash = msg_hash;
    }
    public String getEmail_hash() {
        return email_hash;
    }
    public void setEmail_hash(String email_hash) {
        this.email_hash = email_hash;
    }
    public String getResponse_code() {
        return response_code;
    }
    public void setResponse_code(String response_code) {
        this.response_code = response_code;
    }
    public String getResponse_display_message() {
        return response_display_message;
    }
    public void setResponse_display_message(String response_display_message) {
        this.response_display_message = response_display_message;
    }
}

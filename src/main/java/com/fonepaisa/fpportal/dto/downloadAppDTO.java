package com.fonepaisa.fpportal.dto;

public class downloadAppDTO {

    private String mobileNo;
    private String gCaptcha;
    private String respMsg;
    
    public String getRespMsg() {
		return respMsg;
	}
	public void setRespMsg(String respMsg) {
		this.respMsg = respMsg;
	}
	public String getMobileNo() {
        return mobileNo;
    }
    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }
    public String getgCaptcha() {
        return gCaptcha;
    }
    public void setgCaptcha(String gCaptcha) {
        this.gCaptcha = gCaptcha;
    }
    
}

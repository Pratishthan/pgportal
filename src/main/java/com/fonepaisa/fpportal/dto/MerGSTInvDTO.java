package com.fonepaisa.fpportal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.json.simple.JSONArray;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;
@Service("MerGSTInvDTO")
public class MerGSTInvDTO extends CommonDTO implements HeaderFilterInterface {

    private String instn_id;
    private String device_id;
    private String user_id;
    private String fmt_user_id;
    private String token;
    private String merchant_id;
    private String filePath;
    private JSONArray fileArray;
    private String resp_code;
    private String resp_msg;
    private String sendFlg;
    
    public String getInstn_id() {
        return instn_id;
    }

    public void setInstn_id(String instn_id) {
        this.instn_id = instn_id;
    }

    public String getDevice_id() {
        return device_id;
    }

    public void setDevice_id(String device_id) {
        this.device_id = device_id;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getFmt_user_id() {
        return fmt_user_id;
    }

    public void setFmt_user_id(String fmt_user_id) {
        this.fmt_user_id = fmt_user_id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getMerchant_id() {
        return merchant_id;
    }

    public void setMerchant_id(String merchant_id) {
        this.merchant_id = merchant_id;
    }

    public JSONArray getFileArray() {
        return fileArray;
    }

    public void setFileArray(JSONArray fileArray) {
        this.fileArray = fileArray;
    }

    public String getResp_code() {
        return resp_code;
    }

    public void setResp_code(String resp_code) {
        this.resp_code = resp_code;
    }

    public String getResp_msg() {
        return resp_msg;
    }

    public void setResp_msg(String resp_msg) {
        this.resp_msg = resp_msg;
    }

    @Override
    public String toString() {
        return "MerGSTInvDTO [instn_id=" + instn_id + ", device_id=" + device_id + ", user_id=" + user_id
                + ", fmt_user_id=" + fmt_user_id + ", token=" + token + ", merchant_id=" + merchant_id + ", filePath="
                + filePath + ", fileArray=" + fileArray + ", resp_code=" + resp_code + ", resp_msg=" + resp_msg
                + ", sendFlg=" + sendFlg + "]";
    }

    @Override
    public boolean validateHeader(HttpServletRequest request) throws PortalException {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public Object extractAuthInfo(HttpServletRequest request, Object dto) throws PortalException {
        MerGSTInvDTO process = (MerGSTInvDTO) dto;
        Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
        for(int i=0 ; i<cookies.length ; i++) {
            switch(cookies[i].getName()) {
            case "user_id" :
                process.setUser_id(cookies[i].getValue());
                break;
            case "instn_id" :
                process.setInstn_id(cookies[i].getValue());
                break;
            case "token" :
                process.setToken(cookies[i].getValue());
                break;
            case "fmt_user_id" :
                process.setFmt_user_id(cookies[i].getValue());
                break;
            default:
                ;
            }
        }
        return process;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getSendFlg() {
        return sendFlg;
    }

    public void setSendFlg(String sendFlg) {
        this.sendFlg = sendFlg;
    }

}

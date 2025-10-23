package com.fonepaisa.fpportal.dto;

import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

@Service("deviceDumpDetailsDTO")
public class deviceDumpDetailsDTO {
    
    private String body_font;
    private String media_query;
    private JSONObject mydevice_io;
    public String getBody_font() {
        return body_font;
    }
    public void setBody_font(String body_font) {
        this.body_font = body_font;
    }
    public String getMedia_query() {
        return media_query;
    }
    public void setMedia_query(String media_query) {
        this.media_query = media_query;
    }
    public JSONObject getMydevice_io() {
        return mydevice_io;
    }
    public void setMydevice_io(JSONObject mydevice_io) {
        this.mydevice_io = mydevice_io;
    }
    
}

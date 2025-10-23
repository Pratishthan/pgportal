package com.fonepaisa.fpportal.dto;

import org.json.simple.JSONObject;

public class NotifierCoordinateDTO {

    private String type="";
    private String id_1="";
    private String id_2="";
    private String id_3="";
    private String id_4="";
    
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public String getId_1() {
        return id_1;
    }
    public void setId_1(String id_1) {
        this.id_1 = id_1;
    }
    public String getId_2() {
        return id_2;
    }
    public void setId_2(String id_2) {
        this.id_2 = id_2;
    }
    public String getId_3() {
        return id_3;
    }
    public void setId_3(String id_3) {
        this.id_3 = id_3;
    }
    public String getId_4() {
        return id_4;
    }
    public void setId_4(String id_4) {
        this.id_4 = id_4;
    }
    
    public JSONObject toObj(){
        JSONObject a = new JSONObject();
        a.put("type", type);
        a.put("id_1", id_1);
        a.put("id_2", id_2);
        a.put("id_3", id_3);
        a.put("id_4", id_4);
        return a;
    }
}

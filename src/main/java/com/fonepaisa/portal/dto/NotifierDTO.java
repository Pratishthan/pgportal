package com.fonepaisa.portal.dto;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class NotifierDTO {
    
    private String id;
    private String context_id;
    private String name="notify";
    private String device="9";
    private String data;
    private JSONArray coordinates = new JSONArray();
    
    
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDevice() {
        return device;
    }
    public void setDevice(String device) {
        this.device = device;
    }
    public String getData() {
        return data;
    }
    public void setData(String data) {
        this.data = data;
    }
    public JSONArray getCoordinates() {
        return coordinates;
    }
    public void setCoordinates(JSONArray coordinate) {
        this.coordinates = coordinate;
    }
    public String getContext_id() {
		return context_id;
	}
	public void setContext_id(String context_id) {
		this.context_id = context_id;
	}
	@Override
	public String toString() {
		return "NotifierDTO [id=" + id + ", context_id=" + context_id
				+ ", name=" + name + ", device=" + device + ", data=" + data
				+ ", coordinates=" + coordinates + "]";
	}
	@SuppressWarnings("unchecked")
    public void addCoordinate(JSONObject coordinateObj){
        this.coordinates.add(coordinateObj);
    }
    @SuppressWarnings("unchecked")
    public JSONObject toObj(){
        JSONObject a = new JSONObject();
        a.put("id", id);
        a.put("context_id", context_id);
        a.put("name", name);
        a.put("data", data);
        a.put("device", device);
        a.put("coordinates",coordinates);
        return a;
    }
}
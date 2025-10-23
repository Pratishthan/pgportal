package com.fonepaisa.portal.plugins;


import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
public  interface UploadPluginInterface {
	JSONObject manipulate(JSONArray input_msg,JSONObject fileContents) ;
}

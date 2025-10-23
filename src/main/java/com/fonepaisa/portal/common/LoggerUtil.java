package com.fonepaisa.portal.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.exception.PortalException;

public class LoggerUtil {
	
	public static final String START = "start";
	public static final String INIT = "init";
	public static final String VALIDATE = "validate";
	public static final String PROCESS = "process";
	public static final String FETCH = "fetch";
	public static final String PROCESS_ERROR = "error";
	public static final String SYSTEM_ERROR = "system_err";
	public static final String POST_PROCESS = "post_process";
	public static final String POST_PROCESS_COMMIT = "post_proc_commit";
	public static final String POST_PROCESS_ROLLBACK = "post_proc_rollback";
	public static final String POST_SYSTEM_ERROR = "post_system_err";
	public static final String STACK_TRACE = "stack_trace";
	private static final String PORTAL = "portal";
	private static final String FATAL = "fatal";
	private static final String EVENT = "event";
	private static final String CSERVICE = "cservice";
	public static final String INTERNAL = "internal";
	public static final String EXTERNAL = "external";
	public static final String PROCESS_WARN = "warning";
	public static final String COMPLETED = "completed";
	public static final String START_VERIFY = "start_verify";
	public static final String VERIFICATION = "to_verify";
	@SuppressWarnings("unchecked")
	private static String getMessage(String type,String id, String msg){
		
		JSONArray message = new JSONArray();

		message.put(LoggerUtil.PORTAL);
		message.put(type);
		message.put(id);
		message.put(msg);
		return message.toString();
	}
	@SuppressWarnings("unchecked")
	private static String getMessage(String type,String id, String msg, PortalSession portalSession){
		ObjectMapper objectMapper = new ObjectMapper();
		
		JSONArray message = new JSONArray();
		message.put(LoggerUtil.PORTAL);
		message.put(type);
		message.put(id);
		message.put(msg);
		Object ioMsg=portalSession.getMesgData();
		try {
			JSONObject data= new JSONObject();
			data.put(PortalSession.HTTP_SESSION,(String)portalSession.getAttributes().get(PortalSession.HTTP_SESSION));
			data.put(PortalSession.MESSAGE_NAME,(String)portalSession.getAttributes().get(PortalSession.MESSAGE_NAME));
			data.put(PortalSession.DATA, objectMapper.writeValueAsString(ioMsg));
			message.put(data);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return message.toString();
	}
	@SuppressWarnings("unchecked")
	private static String getLeanMessage(String type,String id, String msg, PortalSession portalSession){
		ObjectMapper objectMapper = new ObjectMapper();
		
		JSONArray message = new JSONArray();
		message.put(LoggerUtil.PORTAL);
		message.put(type);
		message.put(id);
		message.put(msg);
		Object ioMsg=portalSession.getMesgData();
		try {
			JSONObject data= new JSONObject();
			data.put(PortalSession.HTTP_SESSION,(String)portalSession.getAttributes().get(PortalSession.HTTP_SESSION));
			data.put(PortalSession.MESSAGE_NAME,(String)portalSession.getAttributes().get(PortalSession.MESSAGE_NAME));
			message.put(data);
		
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return message.toString();
	}
	@SuppressWarnings("unchecked")
	public static String getEventMessage(String id, String msg, PortalSession portalSession){
		return getMessage(LoggerUtil.EVENT,id,msg,portalSession);
	}
	@SuppressWarnings("unchecked")
	public static String getLeanEventMessage(String id, String msg, PortalSession portalSession){
		return getLeanMessage(LoggerUtil.EVENT,id,msg,portalSession);
	}
	@SuppressWarnings("unchecked")
	public static String getErrorMessage(PortalException e, PortalSession portalSession){
		if (PortalException.isCritical(e.getMessage())){
			return LoggerUtil.getEventMessage(LoggerUtil.PROCESS_ERROR,PortalException.getCode(e.getMessage())+":"+PortalException.getDescription(e.getMessage()), portalSession);
		}
		else {
			return LoggerUtil.getEventMessage(LoggerUtil.PROCESS_WARN,PortalException.getCode(e.getMessage())+":"+PortalException.getDescription(e.getMessage()), portalSession);
		}
	}
	
	@SuppressWarnings("unchecked")
	public static String getServerMessage(String id, String msg, PortalSession portalSession){
		return getMessage(LoggerUtil.CSERVICE,id,msg,portalSession);
	}
	
	@SuppressWarnings("unchecked")
	public static String getStackTrace(Exception e, PortalSession portalSession){
		StringWriter sw = new StringWriter();
		e.printStackTrace(new PrintWriter(sw));
		return getMessage(LoggerUtil.FATAL,LoggerUtil.FATAL,e.getMessage()+sw.toString(),portalSession);
	}

	public static String getFailedHTTPResponseMessage(String internal2,
			HttpResponse response, PortalSession portalSession) {
		HttpEntity body = response.getEntity();
		InputStream is = null;
		String message="";
		try {
			is = body.getContent();
		} catch (UnsupportedOperationException e) {
			message=e.getMessage();
		} catch (IOException e) {
			message=e.getMessage();
		}
		BufferedReader br = new BufferedReader(new InputStreamReader(is,Charset.forName(Constants.UTF8)));
		String line;
		StringBuilder sb = new StringBuilder();
		try {
			while ((line = br.readLine()) != null) {
				sb.append(line);
			}
			message=sb.toString();
		} catch (IOException e) {
			message=e.getMessage();
		}
		return getMessage(LoggerUtil.FATAL,LoggerUtil.FATAL,message,portalSession);
	}

	public static String getStackTrace(Exception e) {
		StringWriter sw = new StringWriter();
		e.printStackTrace(new PrintWriter(sw));
		return getMessage(LoggerUtil.FATAL,LoggerUtil.FATAL,e.getMessage()+sw.toString());
	}
	
	
}

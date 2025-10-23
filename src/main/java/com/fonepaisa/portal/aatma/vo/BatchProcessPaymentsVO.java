package com.fonepaisa.portal.aatma.vo;

public class BatchProcessPaymentsVO {
	private String msg_ver;
	private char MTI;
	private String instn_id;
    private String device_id;
    private String batch_id;
    private String request_id;
    private String action;
    private String session_id;
    private String callback_action;
    private String start_srl_num;
    private String end_srl_num;
    private char retry;
    private String msg_hash;
    private String response_code;
    private String response_msg;
   
    public BatchProcessPaymentsVO(){
    	msg_ver="1.0";
    	MTI='\0';
    	instn_id="";
        device_id="";
        batch_id="";
        request_id="";
        action="";
        retry='\0';
        msg_hash="";
        response_code="";
        response_msg="";
        start_srl_num="";
        end_srl_num="";
        setSession_id("");
        setCallback_action("");
        return;	
    }
	public String getMsg_ver() {
		return msg_ver;
	}
	public void setMsg_ver(String msg_ver) {
		this.msg_ver = msg_ver;
	}
	public char getMTI() {
		return MTI;
	}
	public void setMTI(char mTI) {
		MTI = mTI;
	}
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
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public String getRequest_id() {
		return request_id;
	}
	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}
	public char getRetry() {
		return retry;
	}
	public void setRetry(char retry) {
		this.retry = retry;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	public String getResponse_code() {
		return response_code;
	}
	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}
	public String getResponse_msg() {
		return response_msg;
	}
	public void setResponse_msg(String response_msg) {
		this.response_msg = response_msg;
	}
	public String getSession_id() {
		return session_id;
	}
	public void setSession_id(String session_id) {
		this.session_id = session_id;
	}
	public String getCallback_action() {
		return callback_action;
	}
	public void setCallback_action(String callback_action) {
		this.callback_action = callback_action;
	}
	public String getStart_srl_num() {
		return start_srl_num;
	}
	public void setStart_srl_num(String start_srl_num) {
		this.start_srl_num = start_srl_num;
	}
	public String getEnd_srl_num() {
		return end_srl_num;
	}
	public void setEnd_srl_num(String end_srl_num) {
		this.end_srl_num = end_srl_num;
	}

}

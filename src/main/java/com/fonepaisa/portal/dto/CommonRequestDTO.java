package com.fonepaisa.portal.dto;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

public class CommonRequestDTO {
	Logger log = Logger.getLogger(CommonRequestDTO.class);
	private String ver;
	private String id;
	private String instn_id;
	private String device_id;
	private String token;
	private String sign;
	private String fmt_user_id;
	private String user_id;
	private String time;
	private String resp_code;
	private String resp_msg;

	@JsonIgnore
	private String req_type;
	@JsonIgnore
	private String hash_input;

	public CommonRequestDTO(){
		ver="1.0";
		id="";
		instn_id="";
		device_id="";
		token="";
		sign="";
		fmt_user_id="";
		user_id="";
		time="";
		req_type="";
		hash_input="";
		setResp_code("");
		setResp_msg("");

	}
	public void validate(PortalSession portalSession) throws PortalException{
	//  common validation for all incoming request
		// id,instn_id,device_id,token,sign,fmt_user_id,user_id;
		CommonUtil.validateNonMandatoryInput(this.getInstn_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(this.getId(), TypeConstants.INSTITUTION_LENGTH,PortalException.INVALID_PROG_ID);

		CommonUtil.validateNonMandatoryInput(this.getToken(), TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		CommonUtil.validateNonMandatoryInput(this.getSign(), TypeConstants.SIGN_LENGTH,PortalException.INVALID_SIGN);

		CommonUtil.validateNonMandatoryInput(this.getFmt_user_id(), TypeConstants.USER_ID_LENGTH, PortalException.INVALID_FMT_USER_ID);
		CommonUtil.validateNonMandatoryInput(this.getUser_id(), TypeConstants.USER_ID_LENGTH, PortalException.USER_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(this.getDevice_id(), TypeConstants.DEVICE_ID_LENGTH, PortalException.DEVICE_ID_INVALID);

	}
	public static String getParameterValue(HttpServletRequest request,String name)  {
		
		String value= (String)request.getAttribute(name);
		if (value != null && value.isEmpty() == false ){
			return value;
		}

		value= request.getParameter(name);
		if (value == null){
			value="";

		}
		return value.trim();
	}
	public void initialize(PortalSession portalSession,HttpServletRequest request) throws PortalException {
		
		log.info("common req before setting "+toString());
		String userId="";
		String fmtUserId="";
		String instnId="";
		String token="";
		String id="";
		String sign="";

		Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();

		for(int i=0 ; i<cookies.length ; i++) {
			switch(cookies[i].getName()) {
			case "fmt_user_id" :
				fmtUserId=cookies[i].getValue();
				break;
			case "user_id" :
				userId=cookies[i].getValue();
				break;
			case "instn_id" :
				instnId=cookies[i].getValue();
				break;
			case "token" :
				token=cookies[i].getValue();
				break;
			case "sign" :
				sign=cookies[i].getValue();
				break;
			case "id" :
				id=cookies[i].getValue();
				break;
			default:
				;
			}
		}
		
		log.info("after cookies before setting "+toString());
		if (token.isEmpty()==false){
			this.setToken(token);
			
		}
		else if(!CommonUtil.isSet(this.getToken())){
			this.setToken(getParameterValue(request,"token"));
		}

		if (fmtUserId.isEmpty()==false){
			this.setFmt_user_id(fmtUserId);
		}
		else if(!CommonUtil.isSet(this.getFmt_user_id())){
			this.setFmt_user_id(getParameterValue(request,"fmt_user_id"));
		}

		if (userId.isEmpty()==false){
			this.setUser_id(userId);
		}
		else if(!CommonUtil.isSet(this.getUser_id())){
			this.setUser_id(getParameterValue(request,"user_id"));
		}

		if (instnId.isEmpty()==false){
			this.setInstn_id(instnId);;
		}
		else if(!CommonUtil.isSet(this.getInstn_id())){
			this.setInstn_id(getParameterValue(request,"instn_id"));
		}

		if (sign.isEmpty()==false){
			this.setSign(sign);
		}
		else if(!CommonUtil.isSet(this.getSign())){
			this.setSign(getParameterValue(request,"sign"));
		}
		if (id.isEmpty()==false){
			this.setId(id);
		}
		else if(!CommonUtil.isSet(this.getId())){
			this.setId(getParameterValue(request,"id"));
		}
		
		if (CommonUtil.isSet(this.getToken()))	{
			this.setReq_type(FrameWorkConstants.TOKEN_BASED);
		}
		else if (CommonUtil.isSet(this.getSign())){
			this.setReq_type(FrameWorkConstants.SIGNATURE_BASED);
		}

		if (this.getDevice_id().isEmpty()){
			this.setDevice_id(Constants.DEVICE_ID_V);
		}
		setResp_code("");
		setResp_msg("");
		log.info("after all checks "+toString());
		this.validate(portalSession);
		log.info("after validations "+toString());
		return;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getSign() {
		return sign;
	}
	public void setSign(String sign) {
		this.sign = sign;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public String getHash_input() {
		return hash_input;
	}
	public void setHash_input(String hash_input) {
		this.hash_input = hash_input;
	}
	public String getReq_type() {
		return req_type;
	}
	public void setReq_type(String req_type) {
		this.req_type = req_type;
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
		return "CommonRequestDTO [id=" + id + ", instn_id=" + instn_id
				+ ", device_id=" + device_id + ", token=" + token + ", sign="
				+ sign + ", fmt_user_id=" + fmt_user_id + ", user_id="
				+ user_id + ", time=" + time + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + ", req_type=" + req_type
				+ ", hash_input=" + hash_input + "]";
	}
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
	}
	
}

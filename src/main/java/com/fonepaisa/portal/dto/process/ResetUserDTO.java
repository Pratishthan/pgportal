package com.fonepaisa.portal.dto.process;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.ProcessDTO;
@Component
public class ResetUserDTO extends ProcessDTO{
	private String g_captcha;
	private String x_real_ip;
	private String re_user_id;
	private String re_instn_id;
	private String re_fmt_user_id;
	public ResetUserDTO(){
			g_captcha = "";
			x_real_ip =  "";
	}
	public String getG_captcha() {
		return g_captcha;
	}
	public void setG_captcha(String g_captcha) {
		this.g_captcha = g_captcha;
	}

	public String getX_real_ip() {
		return x_real_ip;
	}
	public void setX_real_ip(String x_real_ip) {
		this.x_real_ip = x_real_ip;
	}
	public String getRe_user_id() {
		return re_user_id;
	}
	public void setRe_user_id(String re_user_id) {
		this.re_user_id = re_user_id;
	}
	public String getRe_instn_id() {
		return re_instn_id;
	}
	public void setRe_instn_id(String re_instn_id) {
		this.re_instn_id = re_instn_id;
	}
	public String getRe_fmt_user_id() {
		return re_fmt_user_id;
	}
	public void setRe_fmt_user_id(String re_fmt_user_id) {
		this.re_fmt_user_id = re_fmt_user_id;
	}
	

}

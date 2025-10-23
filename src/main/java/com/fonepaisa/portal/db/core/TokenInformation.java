package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import com.fonepaisa.portal.common.PortalSession;
@Entity
@Table(name = "TOKEN_INFORMATION")
public class TokenInformation implements Serializable{
	private static final long serialVersionUID = 8858832923375517335L;
	private String token;
	private String type;
	private String disp_name;
	private String additional_dtl_1;
	private String additional_dtl_2;
	private String additional_dtl_3;
	private String additional_dtl_4;
	private String additional_dtl_5;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	@Id
	@Column(name = "token")
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	@Column(name = "type")
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	@Column(name = "disp_name")
	public String getDisp_name() {
		return disp_name;
	}
	public void setDisp_name(String disp_name) {
		this.disp_name = disp_name;
	}
	@Column(name = "additional_dtl_1")
	public String getAdditional_dtl_1() {
		return additional_dtl_1;
	}
	public void setAdditional_dtl_1(String additional_dtl_1) {
		this.additional_dtl_1 = additional_dtl_1;
	}
	@Column(name = "additional_dtl_2")
	public String getAdditional_dtl_2() {
		return additional_dtl_2;
	}
	public void setAdditional_dtl_2(String additional_dtl_2) {
		this.additional_dtl_2 = additional_dtl_2;
	}
	@Column(name = "additional_dtl_3")
	public String getAdditional_dtl_3() {
		return additional_dtl_3;
	}
	public void setAdditional_dtl_3(String additional_dtl_3) {
		this.additional_dtl_3 = additional_dtl_3;
	}
	@Column(name = "additional_dtl_4")
	public String getAdditional_dtl_4() {
		return additional_dtl_4;
	}
	public void setAdditional_dtl_4(String additional_dtl_4) {
		this.additional_dtl_4 = additional_dtl_4;
	}
	@Column(name = "additional_dtl_5")
	public String getAdditional_dtl_5() {
		return additional_dtl_5;
	}
	public void setAdditional_dtl_5(String additional_dtl_5) {
		this.additional_dtl_5 = additional_dtl_5;
	}
	@Column(name = "created_by")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "last_edited_by")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "last_edited_at")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	public static TokenInformation getTokenInformaion(PortalSession portalSession,String token) {
		Criteria criteria = portalSession.getCoreSession().createCriteria(TokenInformation.class);
		criteria.add(Restrictions.eq("token", token));
		return (TokenInformation) criteria.uniqueResult();
	}
}

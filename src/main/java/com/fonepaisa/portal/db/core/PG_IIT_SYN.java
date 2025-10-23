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
@Table(name = "PG_IIT_SYN")
public class PG_IIT_SYN implements Serializable{
	private static final long serialVersionUID = 9053256272451649088L;
	private String instn_id;
	private String permitted_msg;
	private String prtmitted_payment_types;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private Character seamless_allwd;
	@Id
	@Column(name = "INSTN_ID")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	
	@Column(name = "PERMITTED_MESSAGES")
	public String getPermitted_msg() {
		return permitted_msg;
	}
	public void setPermitted_msg(String permitted_msg) {
		this.permitted_msg = permitted_msg;
	}

	@Column(name = "PERMITTED_PAYMENT_TYPES")
	public String getPrtmitted_payment_types() {
		return prtmitted_payment_types;
	}
	public void setPrtmitted_payment_types(String prtmitted_payment_types) {
		this.prtmitted_payment_types = prtmitted_payment_types;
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
	@Column(name = "seamless_allwd")
	public Character getSeamless_allwd() {
		return seamless_allwd;
	}
	public void setSeamless_allwd(Character seamless_allwd) {
		this.seamless_allwd = seamless_allwd;
	}	
	public static PG_IIT_SYN getPg_InstitutionInterface(PortalSession portalSession,String instnId) {
		Criteria criteria = portalSession.getCoreSession().createCriteria(PG_IIT_SYN.class);
		criteria.add(Restrictions.eq("instn_id", instnId));
		return (PG_IIT_SYN) criteria.uniqueResult();
	}	

}

package com.fonepaisa.portal.db.core;
import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.Query;

import com.fonepaisa.portal.common.PortalSession;

@Entity
@Table(name = "INSTITUTION_INTERFACE_TABLE")
public class IIT  implements Serializable{
	private static final long serialVersionUID = 9053256272451649088L;
	private String instn_id;
	private String interface_prog_id;
	private String interface_public_key;
	private Date key_expiry_date;
	private Integer mod_count = 0;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	
	@Id
	@Column(name = "INSTITUTION_ID")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Id
	@Column(name = "INTERFACE_PROG_ID")
	public String getInterface_prog_id() {
		return interface_prog_id;
	}
	public void setInterface_prog_id(String interface_prog_id) {
		this.interface_prog_id = interface_prog_id;
	}
	@Column(name = "INTERFACE_PUBLIC_KEY")
	public String getInterface_public_key() {
		return interface_public_key;
	}
	public void setInterface_public_key(String interface_public_key) {
		this.interface_public_key = interface_public_key;
	}
	@Column(name = "KEY_EXPIRY_DATE")
	public Date getKey_expiry_date() {
		return key_expiry_date;
	}
	public void setKey_expiry_date(Date key_expiry_date) {
		this.key_expiry_date = key_expiry_date;
	}
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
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
	public static IIT fetchRec(PortalSession portalSession,String merchId,String progId){
		try{
			Query query = portalSession.getCoreSessionFactory().getCurrentSession().createQuery("from IIT where instn_id = :id and"
					+ " interface_prog_id = :prog_id")
					.setParameter("id", merchId)
					.setParameter("prog_id", progId);;
			IIT iit = (IIT) query.uniqueResult();
			return iit;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
}

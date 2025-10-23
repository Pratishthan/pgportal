package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import com.fonepaisa.portal.common.PortalSession;

@Entity
@Table(name = "ENTITY_ACCESS_TABLE")
public class EntityAccessTable implements Serializable {
	private static final long serialVersionUID = 4298409780019757459L;

	@Id
	@Column(name = "from_instn_id")
	private String from_instn_id;
	
	@Id
	@Column(name = "from_entity_id")
	private String from_entity_id;
	
	@Id
	@Column(name = "to_instn_id")
	private String to_instn_id;
	
	@Id
	@Column(name = "to_entity_id")
	private String to_entity_id;
	
	@Id
	@Column(name = "resource_type")
	private String resource_type;
	
	@Id
	@Column(name = "access_level")
	private String access_level;
	
	@Column(name = "disable_flg")
	private String disable_flg;
	
	@Column(name = "disable_date")
	private Date disable_date;
	@Version
	@Column(name = "mod_count")
	private Integer mod_count;

	@Column(name = "created_by")
	private String created_by;

	@Column(name = "created_at")
	private Date created_at;

	@Column(name = "last_edited_by")
	private String last_edited_by;

	@Column(name = "last_edited_at")
	private Date last_edited_at;

	public EntityAccessTable() {
		from_instn_id = "";
		from_entity_id = "";
		to_instn_id = "";
		to_entity_id = "";
		resource_type = "";
		access_level = "";
		disable_flg = "";

		mod_count = 0;
		created_by = "";
		last_edited_by = "";
		created_at = new Date(System.currentTimeMillis());
		last_edited_at = new Date(System.currentTimeMillis());
	}

	public String getFrom_instn_id() {
		return from_instn_id;
	}

	public void setFrom_instn_id(String from_instn_id) {
		this.from_instn_id = from_instn_id;
	}

	public String getFrom_entity_id() {
		return from_entity_id;
	}

	public void setFrom_entity_id(String from_entity_id) {
		this.from_entity_id = from_entity_id;
	}

	public String getTo_instn_id() {
		return to_instn_id;
	}

	public void setTo_instn_id(String to_instn_id) {
		this.to_instn_id = to_instn_id;
	}

	public String getTo_entity_id() {
		return to_entity_id;
	}

	public void setTo_entity_id(String to_entity_id) {
		this.to_entity_id = to_entity_id;
	}

	public String getResource_type() {
		return resource_type;
	}

	public void setResource_type(String resource_type) {
		this.resource_type = resource_type;
	}

	public String getAccess_level() {
		return access_level;
	}

	public void setAccess_level(String access_level) {
		this.access_level = access_level;
	}

	public String getDisable_flg() {
		return disable_flg;
	}

	public void setDisable_flg(String disable_flg) {
		this.disable_flg = disable_flg;
	}

	public Date getDisable_date() {
		return disable_date;
	}

	public void setDisable_date(Date disable_date) {
		this.disable_date = disable_date;
	}

	public Integer getMod_count() {
		return mod_count;
	}

	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}

	public String getCreated_by() {
		return created_by;
	}

	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}

	public Date getCreated_at() {
		return created_at;
	}

	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}

	public String getLast_edited_by() {
		return last_edited_by;
	}

	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}

	public Date getLast_edited_at() {
		return last_edited_at;
	}

	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	public static EntityAccessTable getEAT(PortalSession portalSession,String resource_type,String from_entity_id
			,String from_instn_id,String to_entity_id,String to_instn_id,String access_level) {
		
		Criteria criteria = portalSession.getCoreSession().createCriteria(EntityAccessTable.class);
		criteria.add(Restrictions.eq("from_instn_id", from_instn_id));
		criteria.add(Restrictions.eq("from_entity_id", from_entity_id));
		criteria.add(Restrictions.eq("to_instn_id", to_instn_id));
		criteria.add(Restrictions.eq("to_entity_id", to_entity_id));
		criteria.add(Restrictions.eq("resource_type", resource_type));
		criteria.add(Restrictions.eq("access_level", access_level));
		return (EntityAccessTable) criteria.uniqueResult();
	}
}

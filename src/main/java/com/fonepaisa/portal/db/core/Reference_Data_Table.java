package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Clob;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;


@Entity
@Table(name = "reference_data_table")
public class Reference_Data_Table  implements Serializable {
	private static final long serialVersionUID = -745651533798191979L;
	@Id
	@Column(name = "entity_id")
	private String entity_id;
	@Id
	@Column(name = "reference_type")
	private String reference_type;
	@Column(name = "reference_description")
	private String reference_description;
	@Column(name = "reference_value")
	private Clob reference_value;
	public String getEntity_id() {
		return entity_id;
	}
	@Column(name = "serialVersionUID") 
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public void setEntity_id(String entity_id) {
		this.entity_id = entity_id;
	}
	public String getReference_type() {
		return reference_type;
	}
	public void setReference_type(String reference_type) {
		this.reference_type = reference_type;
	}
	public String getReference_description() {
		return reference_description;
	}
	public void setReference_description(String reference_description) {
		this.reference_description = reference_description;
	}
	public Clob getReference_value() {
		return reference_value;
	}
	public void setReference_value(Clob reference_value) {
		this.reference_value = reference_value;
	}
}

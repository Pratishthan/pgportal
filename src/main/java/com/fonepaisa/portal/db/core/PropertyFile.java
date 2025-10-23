package com.fonepaisa.portal.db.core;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "PORTAL_PROPERTY_MAP")
public class PropertyFile {
	
	private String key;
	private String value;
	
	@Id
	@Column(name = "KEY")	
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}

	@Column(name = "VALUE")	
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
}

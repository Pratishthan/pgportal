package com.fonepaisa.portal.db.core;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "SYSDIM")
public class SYSDIM {
	
	private String dim_name;
	private String dim_value;
	
	@Id
	@Column(name = "dim_name")
	public String getDim_name() {
		return dim_name;
	}
	public void setDim_name(String dim_name) {
		this.dim_name = dim_name;
	}
	@Column(name = "dim_value")
	public String getDim_value() {
		return dim_value;
	}
	public void setDim_value(String dim_value) {
		this.dim_value = dim_value;
	}
	
	
	
}

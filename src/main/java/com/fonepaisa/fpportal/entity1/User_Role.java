package com.fonepaisa.fpportal.entity1;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "USER_ROLE")
public class User_Role implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -745651533798291979L;
	private String instn_class;
	private String usr_role;
	private String menu_items;
	
	@Id
	@Column(name = "INSTN_CLASS")
	public String getInstn_class() {
		return instn_class;
	}
	public void setInstn_class(String instn_class) {
		this.instn_class = instn_class;
	}
	@Column(name = "USR_ROLE")
	public String getUsr_role() {
		return usr_role;
	}
	public void setUsr_role(String usr_role) {
		this.usr_role = usr_role;
	}
	@Column(name = "MENU_ITEMS")
	public String getMenu_items() {
		return menu_items;
	}
	public void setMenu_items(String menu_items) {
		this.menu_items = menu_items;
	}
	
}

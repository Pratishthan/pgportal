package com.fonepaisa.fpportal.entity;
import java.io.Serializable;

import javax.persistence.Column;  
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "ROLE_MENU")
public class Role_menu_master implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -745641533798191979L;
	private String instnClass;
	private String role;
	private String menuId;
	private String defFlg;
	private String seqId;
	
	@Id
	@Column(name = "INSTN_CLASS")
	public String getInstnClass() {
		return instnClass;
	}
	public void setInstnClass(String instnClass) {
		this.instnClass = instnClass;
	}
	@Id
	@Column(name = "ROLE")
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
	@Id
	@Column(name = "MENU_ID")
	public String getMenuId() {
		return menuId;
	}
	public void setMenuId(String menuId) {
		this.menuId = menuId;
	}
	@Column(name = "DEF_FLG")
	public String getDefFlg() {
		return defFlg;
	}
	public void setDefFlg(String defFlg) {
		this.defFlg = defFlg;
	}
	@Column(name = "SEQ_ID")
	public String getSeqId() {
		return seqId;
	}
	public void setSeqId(String seqId) {
		this.seqId = seqId;
	}
	
}

package com.fonepaisa.fpportal.entity;
import java.io.Serializable;

import javax.persistence.Column;  
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "USER_MENU")
public class User_menu implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -745641533498191979L;
	private String instnId;
	private String userId;
	private String menuId;
	private String statusDate;
	private String givenBy;
	private Integer seqId;
	
	@Id
	@Column(name = "INSTN_ID")
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	@Id
	@Column(name = "USER_ID")
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	@Id
	@Column(name = "MENU_ID")
	public String getMenuId() {
		return menuId;
	}
	public void setMenuId(String menuId) {
		this.menuId = menuId;
	}
	@Column(name = "STATUS_DATE")
	public String getStatusDate() {
		return statusDate;
	}
	public void setStatusDate(String statusDate) {
		this.statusDate = statusDate;
	}
	@Column(name = "GIVEN_BY")
	public String getGivenBy() {
		return givenBy;
	}
	public void setGivenBy(String givenBy) {
		this.givenBy = givenBy;
	}
	
	@Column(name = "SEQ_ID")
	public Integer getSeqId() {
		return seqId;
	}
	public void setSeqId(Integer seqId) {
		this.seqId = seqId;
	}
	
	
	
}

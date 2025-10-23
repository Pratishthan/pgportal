package com.fonepaisa.fpportal.dto;

import java.math.BigDecimal;
import java.math.BigInteger;

public class UpdateMenuPermissionHeadDTO {
	private String menuId;
	private Integer seqId;
	private String panelId;
	
	public String getMenuId() {
		return menuId;
	}
	public void setMenuId(String menuId) {
		this.menuId = menuId;
	}
	public Integer getSeqId() {
		return seqId;
	}
	public void setSeqId(Integer seqId) {
		this.seqId = seqId;
	}
	public String getPanelId() {
		return panelId;
	}
	public void setPanelId(String panelId) {
		this.panelId = panelId;
	}
	
}
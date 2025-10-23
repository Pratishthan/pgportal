package com.fonepaisa.portal.vo;

import java.util.ArrayList;

public class ProcessMetaVO extends CommonMetaVO {
	private boolean toAudit;
	private String businessEntity;
	private ArrayList<String> entityKeyFields;
	public String getBusinessEntity() {
		return businessEntity;
	}
	public void setBusinessEntity(String businessEntity) {
		this.businessEntity = businessEntity;
	}
	public ArrayList<String> getEntityKeyFields() {
		return entityKeyFields;
	}
	public void setEntityKeyFields(ArrayList<String> entityKeyFields) {
		this.entityKeyFields = entityKeyFields;
	}
	public boolean isToAudit() {
		return toAudit;
	}
	public void setToAudit(boolean toAudit) {
		this.toAudit = toAudit;
	}
}

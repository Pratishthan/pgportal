package com.fonepaisa.portal.vo;

public class InquireMetaVO extends CommonMetaVO{
	private Class<?>resultSetClass;
	private String resultSetField;
	private String businessEntity;
	private String refType;
	public Class<?> getResultSetClass() {
		return resultSetClass;
	}
	public void setResultSetClass(Class<?> resultSetClass) {
		this.resultSetClass = resultSetClass;
	}
	public String getBusinessEntity() {
		return businessEntity;
	}
	public void setBusinessEntity(String businessEntity) {
		this.businessEntity = businessEntity;
	}
	public String getResultSetField() {
		return resultSetField;
	}
	public void setResultSetField(String resultSetField) {
		this.resultSetField = resultSetField;
	}
	public String getRefType() {
		return refType;
	}
	public void setRefType(String refType) {
		this.refType = refType;
	}
}

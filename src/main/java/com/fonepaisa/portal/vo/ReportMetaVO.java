package com.fonepaisa.portal.vo;

public class ReportMetaVO extends CommonMetaVO{
	private Class<?>resultSetClass;
	private String businessEntity;
	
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
}

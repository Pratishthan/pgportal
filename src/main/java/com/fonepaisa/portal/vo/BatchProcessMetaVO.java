package com.fonepaisa.portal.vo;

public class BatchProcessMetaVO extends CommonMetaVO {
	private Class<?>resultSetClass;
	private String requestField;
	private Character finalStatus;
	private boolean sequential;
	
	public BatchProcessMetaVO(){
		sequential=false;
	}
	public Class<?> getResultSetClass() {
		return resultSetClass;
	}
	public void setResultSetClass(Class<?> resultSetClass) {
		this.resultSetClass = resultSetClass;
	}
	public String getRequestField() {
		return requestField;
	}
	public void setRequestField(String requestField) {
		this.requestField = requestField;
	}
	public Character getFinalStatus() {
		return finalStatus;
	}
	public void setFinalStatus(Character finalStatus) {
		this.finalStatus = finalStatus;
	}
	public boolean isSequential() {
		return sequential;
	}
	public void setSequential(boolean sequential) {
		this.sequential = sequential;
	}
	
}

package com.fonepaisa.portal.vo;

public class DaemonMetaVO extends CommonMetaVO {
	private Class<?>resultSetClass;
	private boolean sequential;
	
	public DaemonMetaVO(){
		sequential=false;
	}
	public Class<?> getResultSetClass() {
		return resultSetClass;
	}
	public void setResultSetClass(Class<?> resultSetClass) {
		this.resultSetClass = resultSetClass;
	}
	public boolean isSequential() {
		return sequential;
	}
	public void setSequential(boolean sequential) {
		this.sequential = sequential;
	}
	
}

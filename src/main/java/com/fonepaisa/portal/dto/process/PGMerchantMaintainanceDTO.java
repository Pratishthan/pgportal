package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.FileMaintenanceDTO;

public class PGMerchantMaintainanceDTO extends FileMaintenanceDTO{
	private String pg_id;
	private Integer priority;
	private String merchant_id;
	private String relation_id;
	public PGMerchantMaintainanceDTO(){
		super();
		this.pg_id 			= "";
		this.priority 		= 0;
		this.relation_id	= "";
		this.merchant_id 	= "";
	}
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	public Integer getPriority() {
		return priority;
	}
	public void setPriority(Integer priority) {
		this.priority = priority;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getRelation_id() {
		return relation_id;
	}
	public void setRelation_id(String relation_id) {
		this.relation_id = relation_id;
	}
}

package com.fonepaisa.portal.db.merchleads;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

@Entity
@Table(name = "TEMPLATE_MASTER")
public class TemplateMasterTable {
	private String serNo;
	private String tmpltId;
	private String tmpltDesc;
	private String fieldOrder;
	private String dateFormat;
	
	@Column(name = "SER_NO")
	public String getSerNo() {
		return serNo;
	}
	public void setSerNo(String serNo) {
		this.serNo = serNo;
	}
	@Id
	@Column(name = "TMPLT_ID")
	public String getTmpltId() {
		return tmpltId;
	}
	public void setTmpltId(String tmpltId) {
		this.tmpltId = tmpltId;
	}
	@Lob
	@Column(name = "TMPLT_DESC")
	public String getTmpltDesc() {
		return tmpltDesc;
	}
	public void setTmpltDesc(String tmpltDesc) {
		this.tmpltDesc = tmpltDesc;
	}
	@Lob
	@Column(name = "FIELD_ORDER")
	public String getFieldOrder() {
		return fieldOrder;
	}
	public void setFieldOrder(String fieldOrder) {
		this.fieldOrder = fieldOrder;
	}
	@Column(name = "DATE_FORMAT")
	public String getDateFormat() {
		return dateFormat;
	}
	public void setDateFormat(String dateFormat) {
		this.dateFormat = dateFormat;
	}
	@Override
	public String toString() {
		return "TemplateMasterTable [serNo=" + serNo + ", tmpltId=" + tmpltId
				+ ", tmpltDesc=" + tmpltDesc + ", fieldOrder=" + fieldOrder
				+ ", dateFormat=" + dateFormat + "]";
	}
	
}

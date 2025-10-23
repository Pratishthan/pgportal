package com.fonepaisa.portal.db.merchleads;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "EVTS_DEF")
public class EventsDefinition{
	
	private String serNo;
	private String evtId;
	private String evtField;
	private String fieldType;

	@Column(name = "SER_NO")
	public String getSerNo() {
		return serNo;
	}
	public void setSerNo(String serNo) {
		this.serNo = serNo;
	}
	@Id
	@Column(name = "EVT_ID")
	public String getEvtId() {
		return evtId;
	}
	public void setEvtId(String evtId) {
		this.evtId = evtId;
	}
	@Column(name = "EVT_FIELDS")
	public String getEvtField() {
		return evtField;
	}
	public void setEvtField(String evtField) {
		this.evtField = evtField;
	}
	@Column(name = "FIELD_TYPES")
	public String getFieldType() {
		return fieldType;
	}
	public void setFieldType(String fieldType) {
		this.fieldType = fieldType;
	}
}

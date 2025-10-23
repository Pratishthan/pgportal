package com.fonepaisa.portal.dto.common;

import com.fonepaisa.portal.common.EntityAccessConstants;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;

public class EntityMappingData extends BatchProcessRecordDTO {
	private String from_instn_id;
	private String from_entity_id;
	private String from_entity_fmt_id;
	private String to_instn_id;
	private String to_entity_fmt_id;
	private String to_entity_id;
	private String access;
	private String action;
	
	public EntityMappingData () {
		super();
		from_instn_id = "";
		from_entity_fmt_id ="";
		from_entity_id = "";
		to_instn_id = "";
		to_entity_fmt_id = "";
		to_entity_id = "";
		access = EntityAccessConstants.ACCESS_LVL_ALL;
		action = "";
	}

	public String getFrom_instn_id() {
		return from_instn_id;
	}

	public void setFrom_instn_id(String from_instn_id) {
		this.from_instn_id = from_instn_id;
	}

	public String getFrom_entity_id() {
		return from_entity_id;
	}

	public void setFrom_entity_id(String from_entity_id) {
		this.from_entity_id = from_entity_id;
	}

	public String getFrom_entity_fmt_id() {
		return from_entity_fmt_id;
	}

	public void setFrom_entity_fmt_id(String from_entity_fmt_id) {
		this.from_entity_fmt_id = from_entity_fmt_id;
	}

	public String getTo_instn_id() {
		return to_instn_id;
	}

	public void setTo_instn_id(String to_instn_id) {
		this.to_instn_id = to_instn_id;
	}

	public String getTo_entity_fmt_id() {
		return to_entity_fmt_id;
	}

	public void setTo_entity_fmt_id(String to_entity_fmt_id) {
		this.to_entity_fmt_id = to_entity_fmt_id;
	}

	public String getTo_entity_id() {
		return to_entity_id;
	}

	public void setTo_entity_id(String to_entity_id) {
		this.to_entity_id = to_entity_id;
	}

	public String getAccess() {
		return access;
	}

	public void setAccess(String access) {
		this.access = access;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	
}

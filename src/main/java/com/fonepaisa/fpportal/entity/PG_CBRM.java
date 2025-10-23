package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
@Entity(name="PG_COST_ROUTE_MATRIX")
public class PG_CBRM implements Serializable{
	private static final long serialVersionUID = -3019355666570772424L;
	private String merch_dmn ;
	private String sof_dmn;
	private String srl_num;
	private Date start_date;
	private Date end_date;
	private Double range_start_value;
	private Double range_end_value;
	private String pgid;
	private Integer priority ;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private String insert_type;
	public PG_CBRM(){
		
	}
	public PG_CBRM(String merch_dimension,String sof_dmn,String pg_id,String created_by,Integer priority){
		this.sof_dmn 		= 	sof_dmn;
		this.merch_dmn 		=	merch_dimension;
		this.pgid 			= 	pg_id;
		this.created_by 	= 	created_by;
		this.last_edited_by = 	created_by;
		this.last_edited_at = 	new Date(System.currentTimeMillis());
		this.created_at 	= 	this.last_edited_at;
		this.priority 		=	priority;
		this.insert_type 	= 	"M";//Represents manual entries
		this.start_date 	= 	new Date(978287400000l);//01-JAN-2001
		this.end_date		= 	new Date(4102338600000l);//01-DEC-2099
		this.range_start_value	= 0d;
		this.range_end_value 	= 999999999999d;
	}
	@Id
	@Column(name = "merch_dmn") 
	public String getMerch_dmn() {
		return merch_dmn;
	}
	public void setMerch_dmn(String merch_dmn) {
		this.merch_dmn = merch_dmn;
	}
	@Id
	@Column(name = "sof_dmn") 
	public String getSof_dmn() {
		return sof_dmn;
	}
	public void setSof_dmn(String sof_dmn) {
		this.sof_dmn = sof_dmn;
	}
	@Id
	@Column(name = "srl_num") 
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	@Column(name = "start_date") 
	public Date getStart_date() {
		return start_date;
	}
	public void setStart_date(Date start_date) {
		this.start_date = start_date;
	}
	@Column(name = "end_date") 
	public Date getEnd_date() {
		return end_date;
	}
	public void setEnd_date(Date end_date) {
		this.end_date = end_date;
	}
	@Column(name = "range_start_value") 
	public Double getRange_start_value() {
		return range_start_value;
	}
	public void setRange_start_value(Double range_start_value) {
		this.range_start_value = range_start_value;
	}
	@Column(name = "range_end_value") 
	public Double getRange_end_value() {
		return range_end_value;
	}
	public void setRange_end_value(Double range_end_value) {
		this.range_end_value = range_end_value;
	}
	@Column(name = "pgid") 
	public String getPgid() {
		return pgid;
	}
	public void setPgid(String pgid) {
		this.pgid = pgid;
	}
	@Column(name = "priority") 
	public Integer getPriority() {
		return priority;
	}
	public void setPriority(Integer priority) {
		this.priority = priority;
	}
	@Column(name = "created_by") 
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at") 
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "last_edited_by") 
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name = "last_edited_at") 
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "insert_type") 
	public String getInsert_type() {
		return insert_type;
	}
	public void setInsert_type(String insert_type) {
		this.insert_type = insert_type;
	}
	@Override
	public String toString() {
		return "PG_CBRM [merch_dmn=" + merch_dmn + ", sof_dmn=" + sof_dmn
				+ ", srl_num=" + srl_num + ", start_date=" + start_date
				+ ", end_date=" + end_date + ", range_start_value="
				+ range_start_value + ", range_end_value=" + range_end_value
				+ ", pgid=" + pgid + ", priority=" + priority + ", created_by="
				+ created_by + ", created_at=" + created_at
				+ ", last_edited_by=" + last_edited_by + ", last_edited_at="
				+ last_edited_at + ", insert_type=" + insert_type + "]";
	}
}

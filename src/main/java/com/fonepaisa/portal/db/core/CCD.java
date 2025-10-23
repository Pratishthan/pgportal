package com.fonepaisa.portal.db.core;
import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "CHARGE_CODE_DEFINITION_TABLE")
public class CCD  implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -3478951799096729652L;
	private String code;
	private String calc_src;
	private String ver;
	private String srl_num;
	private Date start_date;
	private Date end_date;
	private Double range_start_value;
	private Double range_end_value;
	private String calc_type;
	private Double pct_val;
	private Double fix_val;
	private Double min_amt;
	private Double max_amt;
	private String fixed_diff_flag;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	@Column(name = "code")
	@Id
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	@Id
	@Column(name = "calc_src")
	public String getCalc_src() {
		return calc_src;
	}
	public void setCalc_src(String calc_src) {
		this.calc_src = calc_src;
	}
	@Id
	@Column(name = "ver")
	public String getVer() {
		return ver;
	}
	public void setVer(String ver) {
		this.ver = ver;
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
	@Column(name = "calc_type")
	public String getCalc_type() {
		return calc_type;
	}
	public void setCalc_type(String calc_type) {
		this.calc_type = calc_type;
	}
	@Column(name = "pct_val")
	public Double getPct_val() {
		return pct_val;
	}
	public void setPct_val(Double pct_val) {
		this.pct_val = pct_val;
	}
	@Column(name = "fix_val")
	public Double getFix_val() {
		return fix_val;
	}
	public void setFix_val(Double fix_val) {
		this.fix_val = fix_val;
	}
	@Column(name = "min_amt")
	public Double getMin_amt() {
		return min_amt;
	}
	public void setMin_amt(Double min_amt) {
		this.min_amt = min_amt;
	}
	@Column(name = "max_amt")
	public Double getMax_amt() {
		return max_amt;
	}
	public void setMax_amt(Double max_amt) {
		this.max_amt = max_amt;
	}
	@Column(name = "fixed_diff_flag")
	public String getFixed_diff_flag() {
		return fixed_diff_flag;
	}
	public void setFixed_diff_flag(String fixed_diff_flag) {
		this.fixed_diff_flag = fixed_diff_flag;
	}
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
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
}

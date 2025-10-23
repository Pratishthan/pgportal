package com.fonepaisa.portal.db.core.invoice;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "INVOICE_INSTRUCTION_HDR")
public class InvoiceInstructionHeaderTable implements Serializable {
	private static final long serialVersionUID = 8481321398690340149L;

	@Id
	@Column(name = "instr_id")
	private String instr_id;

	@Column(name = "instr_date")
	private Date instr_date;

	@Column(name = "total_instr_amt")
	private Double total_instr_amt;

	@Column(name = "dr_cr_ind")
	private String dr_cr_ind;

	@Column(name = "pymt_instr_ref")
	private String pymt_instr_ref;

	@Column(name = "status_flg")
	private String status_flg;

	@Column(name = "remarks")
	private String remarks;

	@Column(name = "seller_party_id")
	private String seller_party_id;

	@Column(name = "buyer_party_id")
	private String buyer_party_id;

	@Column(name = "instr_execution_date")
	private Date instr_execution_date;

	@Column(name = "event_id")
	private String event_id;

	@Column(name = "total_tax_amt1")
	private Double total_tax_amt1;

	@Column(name = "total_tax_amt2")
	private Double total_tax_amt2;

	@Column(name = "total_tds_amt")
	private Double total_tds_amt;

	@Column(name = "total_chrg_amt")
	private Double total_chrg_amt;

	@Column(name = "chrg_date")
	private Date chrg_date;
	
	@Column(name = "instr_exp_date")
	private Date instr_exp_date;

	@Version
	@Column(name = "mod_count")
	private Integer mod_count;

	@Column(name = "created_by")
	private String created_by;

	@Column(name = "created_at")
	private Date created_at;

	@Column(name = "last_edited_by")
	private String last_edited_by;

	@Column(name = "last_edited_at")
	private Date last_edited_at;

	public InvoiceInstructionHeaderTable() {
		instr_id = "";
		instr_date = new Date(System.currentTimeMillis());
		total_instr_amt = 0.0;
		dr_cr_ind = "";
		pymt_instr_ref = "";
		status_flg = "";
		remarks = "";
		seller_party_id = "";
		buyer_party_id = "";
		event_id = "";
		total_tax_amt1 = 0.0;
		total_tax_amt2 = 0.0;
		total_tds_amt = 0.0;
		total_chrg_amt = 0.0;
		
		mod_count = 0;
		created_by = "";
		last_edited_by = "";
		created_at = new Date(System.currentTimeMillis());
		last_edited_at = new Date(System.currentTimeMillis());
	}
	
	public String getInstr_id() {
		return instr_id;
	}

	public void setInstr_id(String instr_id) {
		this.instr_id = instr_id;
	}

	public Date getInstr_date() {
		return instr_date;
	}

	public void setInstr_date(Date instr_date) {
		this.instr_date = instr_date;
	}

	public Double getTotal_instr_amt() {
		return total_instr_amt;
	}

	public void setTotal_instr_amt(Double total_instr_amt) {
		this.total_instr_amt = total_instr_amt;
	}

	public String getDr_cr_ind() {
		return dr_cr_ind;
	}

	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}

	public String getPymt_instr_ref() {
		return pymt_instr_ref;
	}

	public void setPymt_instr_ref(String pymt_instr_ref) {
		this.pymt_instr_ref = pymt_instr_ref;
	}

	public String getStatus_flg() {
		return status_flg;
	}

	public void setStatus_flg(String status_flg) {
		this.status_flg = status_flg;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getSeller_party_id() {
		return seller_party_id;
	}

	public void setSeller_party_id(String seller_party_id) {
		this.seller_party_id = seller_party_id;
	}

	public String getBuyer_party_id() {
		return buyer_party_id;
	}

	public void setBuyer_party_id(String buyer_party_id) {
		this.buyer_party_id = buyer_party_id;
	}

	public Date getInstr_execution_date() {
		return instr_execution_date;
	}

	public void setInstr_execution_date(Date instr_execution_date) {
		this.instr_execution_date = instr_execution_date;
	}

	public String getEvent_id() {
		return event_id;
	}

	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}

	public Double getTotal_tax_amt1() {
		return total_tax_amt1;
	}

	public void setTotal_tax_amt1(Double total_tax_amt1) {
		this.total_tax_amt1 = total_tax_amt1;
	}

	public Double getTotal_tax_amt2() {
		return total_tax_amt2;
	}

	public void setTotal_tax_amt2(Double total_tax_amt2) {
		this.total_tax_amt2 = total_tax_amt2;
	}

	public Double getTotal_tds_amt() {
		return total_tds_amt;
	}

	public void setTotal_tds_amt(Double total_tds_amt) {
		this.total_tds_amt = total_tds_amt;
	}

	public Double getTotal_chrg_amt() {
		return total_chrg_amt;
	}

	public void setTotal_chrg_amt(Double total_chrg_amt) {
		this.total_chrg_amt = total_chrg_amt;
	}

	public Date getChrg_date() {
		return chrg_date;
	}

	public void setChrg_date(Date chrg_date) {
		this.chrg_date = chrg_date;
	}
	
	public Date getInstr_exp_date() {
		return instr_exp_date;
	}

	public void setInstr_exp_date(Date instr_exp_date) {
		this.instr_exp_date = instr_exp_date;
	}

	public Integer getMod_count() {
		return mod_count;
	}

	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}

	public String getCreated_by() {
		return created_by;
	}

	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}

	public Date getCreated_at() {
		return created_at;
	}

	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}

	public String getLast_edited_by() {
		return last_edited_by;
	}

	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}

	public Date getLast_edited_at() {
		return last_edited_at;
	}

	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
}

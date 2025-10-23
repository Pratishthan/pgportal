package com.fonepaisa.portal.db.core.invoice;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "INVOICE_INSTRUCTION")
public class InvoiceInstructionTable implements Serializable {
	private static final long serialVersionUID = 6278157872278616300L;
	
	@Id
	@Column(name = "instr_id")
	private String instr_id;
	@Id
	@Column(name = "instr_srl_num")
	private String instr_srl_num;
	@Column(name = "instr_date")
	private Date instr_date;
	@Column(name = "inv_reference")
	private String inv_reference;
	@Column(name = "instr_amt")
	private Double instr_amt;
	@Column(name = "dr_cr_ind")
	private String dr_cr_ind;
	@Column(name = "tran_date")
	private Date tran_date;
	@Column(name = "tran_id")
	private String tran_id;
	@Column(name = "part_tran_id")
	private Integer part_tran_id;
	@Column(name = "payout_reference")
	private String payout_reference;
	@Column(name = "pymt_instr_ref")
	private String pymt_instr_ref;
	@Column(name = "status_flg")
	private String status_flg;
	@Column(name = "is_final_payment")
	private String is_final_payment;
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
	@Column(name = "tax_amt1")
	private Double tax_amt1;
	@Column(name = "tax_amt2")
	private Double tax_amt2;
	@Column(name = "tds_amt")
	private Double tds_amt;
	@Column(name = "chrg_amt")
	private Double chrg_amt;
	@Column(name = "chrg_date")
	private Date chrg_date;
	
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
	
	public InvoiceInstructionTable() {
		instr_id = "";
		instr_srl_num = "";
		instr_date = new Date(System.currentTimeMillis());
		inv_reference = "";
		instr_amt = 0.0;
		dr_cr_ind = "";
		tran_id = "";
		part_tran_id = 0;
		payout_reference = "";
		pymt_instr_ref = "";
		status_flg = "";
		is_final_payment = "";
		remarks = "";
		seller_party_id = "";
		buyer_party_id = "";
		event_id = "";
		tax_amt1 = 0.0;
		tax_amt2 = 0.0;
		tds_amt = 0.0;
		chrg_amt = 0.0;
		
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

	public String getInstr_srl_num() {
		return instr_srl_num;
	}

	public void setInstr_srl_num(String instr_srl_num) {
		this.instr_srl_num = instr_srl_num;
	}

	public Date getInstr_date() {
		return instr_date;
	}

	public void setInstr_date(Date instr_date) {
		this.instr_date = instr_date;
	}

	public String getInv_reference() {
		return inv_reference;
	}

	public void setInv_reference(String inv_reference) {
		this.inv_reference = inv_reference;
	}

	public Double getInstr_amt() {
		return instr_amt;
	}

	public void setInstr_amt(Double instr_amt) {
		this.instr_amt = instr_amt;
	}

	public String getDr_cr_ind() {
		return dr_cr_ind;
	}

	public void setDr_cr_ind(String dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}

	public Date getTran_date() {
		return tran_date;
	}

	public void setTran_date(Date tran_date) {
		this.tran_date = tran_date;
	}

	public String getTran_id() {
		return tran_id;
	}

	public void setTran_id(String tran_id) {
		this.tran_id = tran_id;
	}

	public Integer getPart_tran_id() {
		return part_tran_id;
	}

	public void setPart_tran_id(Integer part_tran_id) {
		this.part_tran_id = part_tran_id;
	}

	public String getPayout_reference() {
		return payout_reference;
	}

	public void setPayout_reference(String payout_reference) {
		this.payout_reference = payout_reference;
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

	public String getIs_final_payment() {
		return is_final_payment;
	}

	public void setIs_final_payment(String is_final_payment) {
		this.is_final_payment = is_final_payment;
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

	public Double getTax_amt1() {
		return tax_amt1;
	}

	public void setTax_amt1(Double tax_amt1) {
		this.tax_amt1 = tax_amt1;
	}

	public Double getTax_amt2() {
		return tax_amt2;
	}

	public void setTax_amt2(Double tax_amt2) {
		this.tax_amt2 = tax_amt2;
	}

	public Double getTds_amt() {
		return tds_amt;
	}

	public void setTds_amt(Double tds_amt) {
		this.tds_amt = tds_amt;
	}

	public Double getChrg_amt() {
		return chrg_amt;
	}

	public void setChrg_amt(Double chrg_amt) {
		this.chrg_amt = chrg_amt;
	}

	public Date getChrg_date() {
		return chrg_date;
	}

	public void setChrg_date(Date chrg_date) {
		this.chrg_date = chrg_date;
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

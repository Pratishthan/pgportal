package com.fonepaisa.fpportal.entity;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.fonepaisa.portal.db.core.Merchant_Master_Table;

@Entity
@Table(name="SPLIT_PAYOUT_DTL_INSTR")
public class SPDI implements java.io.Serializable {
	private static final long serialVersionUID = 5562130663117998481L;
	private String bene_id;
	private String merchant_id;
	private String srl_num;
	private String name;
	private String payment_reference;
	private Date payment_date;
	private String invoice_id;
	private Character dr_cr_ind;
	private Double invoice_amt;
	private String transaction_status;
	private String original_reference;
	private Character nodal_or_virtual;
	private String address_type;
	private String pg_txn_id;
	private String pg_id;
	private String pg_payment_reference;
	private Date payout_date;
	private Date payout_done_date;
	private Double tdr; 
	private Double tax_amt;
	private Double payout_amt;
	private Integer total_fee_amt;
	private Integer total_tdr;
	private Integer total_tax_amt;
	private Integer sof_count;
	private String sof_dtls;
	private String calc_src;
	private String merchant_aggregator;
	private String consumer_id;
	private String remarks;
	private String escrow_bank_acct;
	private Character status_flg;
	private String payout_reference;
	private String store_id;
	private String customer_ref;
	private String orig_invoice_amt;
	private String created_by;
	private String created_at;
	private String last_edited_by;
	private String last_edited_at;
	private String event_id;
	private String split_payout_reference;
	public Merchant_Master_Table merchant_master_table;
    @OneToOne(targetEntity = Merchant_Master_Table.class,fetch = FetchType.EAGER)
	@JoinColumn(updatable=false,insertable=false,name="merchant_id",referencedColumnName="merchant_id")
    @Fetch(FetchMode.JOIN) 
	public Merchant_Master_Table getMerchant_master_table() {
		return merchant_master_table;
	}
	public void setMerchant_master_table(Merchant_Master_Table merchant_master_table) {
		this.merchant_master_table = merchant_master_table;
	}
	@Column(name = "bene_id") 
	public String getBene_id() {
		return bene_id;
	}
	public void setBene_id(String bene_id) {
		this.bene_id = bene_id;
	}
	@Column(name = "merchant_id") 
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Id
	@Column(name = "srl_num") 
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
	}
	@Column(name = "name") 
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Id
	@Column(name = "payment_reference") 
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	@Column(name = "payment_date") 
	public Date getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(Date payment_date) {
		this.payment_date = payment_date;
	}
	@Column(name = "invoice_id") 
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	@Column(name = "dr_cr_ind") 
	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	@Column(name = "invoice_amt") 
	public Double getInvoice_amt() {
		return invoice_amt;
	}
	public void setInvoice_amt(Double invoice_amt) {
		this.invoice_amt = invoice_amt;
	}
	@Column(name = "transaction_status") 
	public String getTransaction_status() {
		return transaction_status;
	}
	public void setTransaction_status(String transaction_status) {
		this.transaction_status = transaction_status;
	}
	@Column(name = "original_reference") 
	public String getOriginal_reference() {
		return original_reference;
	}
	public void setOriginal_reference(String original_reference) {
		this.original_reference = original_reference;
	}
	@Column(name = "nodal_or_virtual") 
	public Character getNodal_or_virtual() {
		return nodal_or_virtual;
	}
	public void setNodal_or_virtual(Character nodal_or_virtual) {
		this.nodal_or_virtual = nodal_or_virtual;
	}
	@Column(name = "address_type") 
	public String getAddress_type() {
		return address_type;
	}
	public void setAddress_type(String address_type) {
		this.address_type = address_type;
	}
	@Column(name = "pg_txn_id") 
	public String getPg_txn_id() {
		return pg_txn_id;
	}
	public void setPg_txn_id(String pg_txn_id) {
		this.pg_txn_id = pg_txn_id;
	}
	@Column(name = "pg_id") 
	public String getPg_id() {
		return pg_id;
	}
	public void setPg_id(String pg_id) {
		this.pg_id = pg_id;
	}
	@Column(name = "pg_payment_reference") 
	public String getPg_payment_reference() {
		return pg_payment_reference;
	}
	public void setPg_payment_reference(String pg_payment_reference) {
		this.pg_payment_reference = pg_payment_reference;
	}
	@Column(name = "payout_date") 
	public Date getPayout_date() {
		return payout_date;
	}
	public void setPayout_date(Date payout_date) {
		this.payout_date = payout_date;
	}
	@Column(name = "payout_done_date")
	public Date getPayout_done_date() {
		return payout_done_date;
	}
	public void setPayout_done_date(Date payout_done_date) {
		this.payout_done_date = payout_done_date;
	}
	@Column(name = "tdr") 
	public Double getTdr() {
		return tdr;
	}
	public void setTdr(Double tdr) {
		this.tdr = tdr;
	}
	@Column(name = "tax_amt") 
	public Double getTax_amt() {
		return tax_amt;
	}
	public void setTax_amt(Double tax_amt) {
		this.tax_amt = tax_amt;
	}
	@Column(name = "payout_amt") 
	public Double getPayout_amt() {
		return payout_amt;
	}
	public void setPayout_amt(Double payout_amt) {
		this.payout_amt = payout_amt;
	}
	@Column(name = "total_fee_amt") 
	public Integer getTotal_fee_amt() {
		return total_fee_amt;
	}
	public void setTotal_fee_amt(Integer total_fee_amt) {
		this.total_fee_amt = total_fee_amt;
	}
	@Column(name = "total_tdr") 
	public Integer getTotal_tdr() {
		return total_tdr;
	}
	public void setTotal_tdr(Integer total_tdr) {
		this.total_tdr = total_tdr;
	}
	@Column(name = "total_tax_amt") 
	public Integer getTotal_tax_amt() {
		return total_tax_amt;
	}
	public void setTotal_tax_amt(Integer total_tax_amt) {
		this.total_tax_amt = total_tax_amt;
	}
	@Column(name = "sof_count") 
	public Integer getSof_count() {
		return sof_count;
	}
	public void setSof_count(Integer sof_count) {
		this.sof_count = sof_count;
	}
	@Column(name = "sof_dtls") 
	public String getSof_dtls() {
		return sof_dtls;
	}
	public void setSof_dtls(String sof_dtls) {
		this.sof_dtls = sof_dtls;
	}
	@Column(name = "calc_src") 
	public String getCalc_src() {
		return calc_src;
	}
	public void setCalc_src(String calc_src) {
		this.calc_src = calc_src;
	}
	@Column(name = "merchant_aggregator") 
	public String getMerchant_aggregator() {
		return merchant_aggregator;
	}
	public void setMerchant_aggregator(String merchant_aggregator) {
		this.merchant_aggregator = merchant_aggregator;
	}
	@Column(name = "consumer_id") 
	public String getConsumer_id() {
		return consumer_id;
	}
	public void setConsumer_id(String consumer_id) {
		this.consumer_id = consumer_id;
	}
	@Column(name = "remarks") 
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	@Column(name = "escrow_bank_acct") 
	public String getEscrow_bank_acct() {
		return escrow_bank_acct;
	}
	public void setEscrow_bank_acct(String escrow_bank_acct) {
		this.escrow_bank_acct = escrow_bank_acct;
	}
	@Column(name = "status_flg") 
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	@Column(name = "payout_reference") 
	public String getPayout_reference() {
		return payout_reference;
	}
	public void setPayout_reference(String payout_reference) {
		this.payout_reference = payout_reference;
	}
	@Column(name = "store_id") 
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	@Column(name = "customer_ref") 
	public String getCustomer_ref() {
		return customer_ref;
	}
	public void setCustomer_ref(String customer_ref) {
		this.customer_ref = customer_ref;
	}
	@Column(name = "orig_invoice_amt") 
	public String getOrig_invoice_amt() {
		return orig_invoice_amt;
	}
	public void setOrig_invoice_amt(String orig_invoice_amt) {
		this.orig_invoice_amt = orig_invoice_amt;
	}
	@Column(name = "created_by") 
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at") 
	public String getCreated_at() {
		return created_at;
	}
	public void setCreated_at(String created_at) {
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
	public String getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(String last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "EVENT_ID")
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	@Column(name = "SPLIT_PAYOUT_REFERENCE")
	public String getSplit_payout_reference() {
		return split_payout_reference;
	}
	public void setSplit_payout_reference(String split_payout_reference) {
		this.split_payout_reference = split_payout_reference;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "SPDI [bene_id=" + bene_id + ", merchant_id=" + merchant_id
				+ ", srl_num=" + srl_num + ", name=" + name
				+ ", payment_reference=" + payment_reference
				+ ", payment_date=" + payment_date + ", invoice_id="
				+ invoice_id + ", dr_cr_ind=" + dr_cr_ind + ", invoice_amt="
				+ invoice_amt + ", transaction_status=" + transaction_status
				+ ", original_reference=" + original_reference
				+ ", nodal_or_virtual=" + nodal_or_virtual + ", address_type="
				+ address_type + ", pg_txn_id=" + pg_txn_id + ", pg_id="
				+ pg_id + ", pg_payment_reference=" + pg_payment_reference
				+ ", payout_date=" + payout_date + ", tdr=" + tdr
				+ ", tax_amt=" + tax_amt + ", payout_amt=" + payout_amt
				+ ", total_fee_amt=" + total_fee_amt + ", total_tdr="
				+ total_tdr + ", total_tax_amt=" + total_tax_amt
				+ ", sof_count=" + sof_count + ", sof_dtls=" + sof_dtls
				+ ", calc_src=" + calc_src + ", merchant_aggregator="
				+ merchant_aggregator + ", consumer_id=" + consumer_id
				+ ", remarks=" + remarks + ", escrow_bank_acct="
				+ escrow_bank_acct + ", status_flg=" + status_flg
				+ ", payout_reference=" + payout_reference + ", store_id="
				+ store_id + ", customer_ref=" + customer_ref
				+ ", orig_invoice_amt=" + orig_invoice_amt + ", created_by="
				+ created_by + ", created_at=" + created_at
				+ ", last_edited_by=" + last_edited_by + ", last_edited_at="
				+ last_edited_at + "]";
	}
	
}

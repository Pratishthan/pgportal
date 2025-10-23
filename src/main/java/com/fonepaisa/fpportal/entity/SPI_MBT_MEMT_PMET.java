package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import com.fonepaisa.portal.db.core.MerchantBeneTable;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;


@Entity
@Table(name="SPI")
public class SPI_MBT_MEMT_PMET implements Serializable{
	private static final long serialVersionUID = 1L;
	private String payment_reference;
	private String srl_num ;
	private String bene_id ;
	private String merchant_id ;
	private Date payment_date;
	private Date payout_date;
	private Character dr_cr_ind;
	private Double split_invoice_amt;
	private String split_payout_reference ;
	private String payout_reference ;
	private Double payout_amt;
	private Double tdr ;
	private Double tax_amt; 
	private Character status_flg;
	private int mod_count; 
    private String created_by; 
    private Date created_at;
    private String Last_edited_by; 
    private Date Last_edited_at;
    @Id
    @Column(name = "payment_reference")
    public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
    @Id
	@Column(name = "srl_num") 
	public String getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(String srl_num) {
		this.srl_num = srl_num;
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
    public Merchant_Master_Table merchant_master_table;
    @OneToOne(targetEntity = Merchant_Master_Table.class,fetch = FetchType.EAGER)
	@JoinColumn(updatable=false,insertable=false,name="merchant_id")
	public Merchant_Master_Table getMerchant_master_table() {
		return merchant_master_table;
	}
	public void setMerchant_master_table(Merchant_Master_Table merchant_master_table) {
		this.merchant_master_table = merchant_master_table;
	}
	
	private PMET payment_merchant_table; 
	@OneToOne(targetEntity = PMET.class,cascade = CascadeType.ALL,fetch = FetchType.EAGER)
	@JoinColumn(updatable=false,insertable=false,name="Payment_Reference",referencedColumnName="payment_reference")
	public PMET getPayment_merchant_table() {
		return payment_merchant_table;
	}
	public void setPayment_merchant_table(
			PMET payment_merchant_table) {
		this.payment_merchant_table = payment_merchant_table;
	}
	private MerchantBeneTable mbt;
	@OneToOne(optional = false,fetch = FetchType.EAGER)
	@JoinColumns({
		@JoinColumn(updatable=false,insertable=false,name="merchant_id",referencedColumnName="merchant_id"),
		@JoinColumn(updatable=false,insertable=false,name="bene_id",referencedColumnName="bene_id") 
		
	})
	@NotFound(action=NotFoundAction.IGNORE)
    public MerchantBeneTable getMbt() {
		return mbt;
	}
	public void setMbt(MerchantBeneTable mbt) {
		this.mbt = mbt;
	}
	@Column(name = "payment_date") 
	public Date getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(Date payment_date) {
		this.payment_date = payment_date;
	}
	@Column(name = "payout_date") 
	public Date getPayout_date() {
		return payout_date;
	}
	public void setPayout_date(Date payout_date) {
		this.payout_date = payout_date;
	}
	@Column(name = "dr_cr_ind") 
	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	@Column(name = "split_invoice_amt") 
	public Double getSplit_invoice_amt() {
		return split_invoice_amt;
	}
	public void setSplit_invoice_amt(Double split_invoice_amt) {
		this.split_invoice_amt = split_invoice_amt;
	}
	@Column(name = "split_payout_reference") 
	public String getSplit_payout_reference() {
		return split_payout_reference;
	}
	public void setSplit_payout_reference(String split_payout_reference) {
		this.split_payout_reference = split_payout_reference;
	}
	@Column(name = "payout_reference") 
	public String getPayout_reference() {
		return payout_reference;
	}
	public void setPayout_reference(String payout_reference) {
		this.payout_reference = payout_reference;
	}
	@Column(name = "payout_amt") 
	public Double getPayout_amt() {
		return payout_amt;
	}
	public void setPayout_amt(Double payout_amt) {
		this.payout_amt = payout_amt;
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
	@Column(name = "status_flg") 
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}
	@Column(name = "mod_count") 
	public int getMod_count() {
		return mod_count;
	}
	public void setMod_count(int mod_count) {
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
	@Column(name = "Last_edited_by") 
	public String getLast_edited_by() {
		return Last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		Last_edited_by = last_edited_by;
	}
	@Column(name = "Last_edited_at") 
	public Date getLast_edited_at() {
		return Last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		Last_edited_at = last_edited_at;
	}
	@Override
	public String toString() {
		return "SPI_MBT_MEMT_PMET [payment_reference=" + payment_reference
				+ ", srl_num=" + srl_num + ", bene_id=" + bene_id
				+ ", merchant_id=" + merchant_id + ", payment_date="
				+ payment_date + ", payout_date=" + payout_date
				+ ", dr_cr_ind=" + dr_cr_ind + ", split_invoice_amt="
				+ split_invoice_amt + ", split_payout_reference="
				+ split_payout_reference + ", payout_reference="
				+ payout_reference + ", payout_amt=" + payout_amt + ", tdr="
				+ tdr + ", tax_amt=" + tax_amt + ", status_flg=" + status_flg
				+ ", mod_count=" + mod_count + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", Last_edited_by="
				+ Last_edited_by + ", Last_edited_at=" + Last_edited_at
				+ ", merchant_master_table=" + merchant_master_table
				+ ", payment_merchant_table=" + payment_merchant_table
				+ ", mbt=" + mbt + "]";
	}
	
	
	
}

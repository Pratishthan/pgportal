package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import com.fonepaisa.portal.common.PortalSession;

@Entity
@Table(name = "PAYMENT_EXTERNAL_TABLE")
public class PEXT implements Serializable{
    private static final long serialVersionUID = -879469011539363185L;
	private String payment_reference;
	private String srl_num;
	private Date payment_date;
	private String instn_id;
	private String mobile_no;
	private String email;
	private String virtual_address;
	private String address_type;
	private String address;
	private Character dr_cr_ind;
	private BigDecimal amt;
	private String remarks;
	private String event_id;
	private String escrow_bank_acct;
	private String epg_id;
	private String epg_payment_reference;
	private String customer_id;
	private Long mod_count;
	private String created_by; 
	private Date created_at;
	private String last_edited_by; 
	private Date last_edited_at;
	private BigDecimal tdr;
	private BigDecimal tax_amt;
	private BigDecimal fee;
	private BigDecimal tran_amt;
	private String payin_bank_acct_id; 
	private String xfer_urn;
	private Character xfer_status;
	private Date xfer_date;
	private Character chrg_appl_mthd;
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
	
	@Column(name = "payment_date") 
	 
	public Date getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(Date payment_date) {
		this.payment_date = payment_date;
	}
	
	@Column(name = "instn_id") 
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	
	@Column(name = "mobile_no") 
	 
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	
	@Column(name = "email") 
	 
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	
	@Column(name = "virtual_address") 
	 
	public String getVirtual_address() {
		return virtual_address;
	}
	public void setVirtual_address(String virtual_address) {
		this.virtual_address = virtual_address;
	}
	
	@Column(name = "address_type") 
	 
	public String getAddress_type() {
		return address_type;
	}
	public void setAddress_type(String address_type) {
		this.address_type = address_type;
	}
	
	@Column(name = "address") 
	 
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	
	@Column(name = "dr_cr_ind") 
	 
	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}
	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	
	@Column(name = "amt") 
	 
	public BigDecimal getAmt() {
		return amt;
	}
	public void setAmt(BigDecimal amt) {
		this.amt = amt;
	}
	
	@Column(name = "remarks") 
	 
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	
	@Column(name = "event_id") 
	 
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	
	@Column(name = "escrow_bank_acct") 
	 
	public String getEscrow_bank_acct() {
		return escrow_bank_acct;
	}
	public void setEscrow_bank_acct(String escrow_bank_acct) {
		this.escrow_bank_acct = escrow_bank_acct;
	}
	
	@Column(name = "epg_id") 
	 
	public String getEpg_id() {
		return epg_id;
	}
	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}
	
	@Column(name = "epg_payment_reference") 
	 
	public String getEpg_payment_reference() {
		return epg_payment_reference;
	}
	public void setEpg_payment_reference(String epg_payment_reference) {
		this.epg_payment_reference = epg_payment_reference;
	}
	
	@Column(name = "customer_id") 
	 
	public String getCustomer_id() {
		return customer_id;
	}
	public void setCustomer_id(String customer_id) {
		this.customer_id = customer_id;
	}
	
	@Column(name = "mod_count") 
	 
	public Long getMod_count() {
		return mod_count;
	}
	public void setMod_count(Long mod_count) {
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
	
	@Column(name = "tdr") 
	 
	public BigDecimal getTdr() {
		return tdr;
	}
	public void setTdr(BigDecimal tdr) {
		this.tdr = tdr;
	}
	
	@Column(name = "tax_amt") 
	 
	public BigDecimal getTax_amt() {
		return tax_amt;
	}
	public void setTax_amt(BigDecimal tax_amt) {
		this.tax_amt = tax_amt;
	}
	
	@Column(name = "fee") 
	 
	public BigDecimal getFee() {
		return fee;
	}
	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}
	
	@Column(name = "tran_amt") 
	 
	public BigDecimal getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(BigDecimal tran_amt) {
		this.tran_amt = tran_amt;
	}
	
	@Column(name = "payin_bank_acct_id") 
	 
	public String getPaying_bank_acct_id() {
		return payin_bank_acct_id;
	}
	public void setPaying_bank_acct_id(String paying_bank_acct_id) {
		this.payin_bank_acct_id = paying_bank_acct_id;
	}
	
	@Column(name = "xfer_urn") 
	 
	public String getXfer_urn() {
		return xfer_urn;
	}
	public void setXfer_urn(String xfer_urn) {
		this.xfer_urn = xfer_urn;
	}
	
	@Column(name = "xfer_status") 
	 
	public Character getXfer_status() {
		return xfer_status;
	}
	public void setXfer_status(Character xfer_status) {
		this.xfer_status = xfer_status;
	}
	
	@Column(name = "xfer_date") 
	 
	public Date getXfer_date() {
		return xfer_date;
	}
	public void setXfer_date(Date xfer_date) {
		this.xfer_date = xfer_date;
	}
	
	@Column(name = "chrg_appl_mthd") 
	public Character getChrg_appl_mthd() {
		return chrg_appl_mthd;
	}
	public void setChrg_appl_mthd(Character chrg_appl_mthd) {
		this.chrg_appl_mthd = chrg_appl_mthd;
	}
	@SuppressWarnings("unchecked")
	public static ArrayList<PEXT> getPEXT(PortalSession portalSession,String session_id) {
		Criteria criteria = portalSession.getCoreSession().createCriteria(PEXT.class);
		criteria.add(Restrictions.eq("payment_reference", session_id));
		return (ArrayList<PEXT>) criteria.list();
	}
}

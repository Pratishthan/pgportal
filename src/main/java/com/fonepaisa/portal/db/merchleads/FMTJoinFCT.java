package com.fonepaisa.portal.db.merchleads;

import java.io.Serializable;
import java.sql.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity
@Table(name="FMT")
public class FMTJoinFCT implements Serializable{
	private static final long serialVersionUID = 1L;
	private long ser_no;
	private String admission_no;
	private Character type;
	private String name;
	private String standard;
	private String section;
	private String guardian_name;
	private String guardian_phone_no;
	private String guardian_email;
	private double fees;
	private String fee_list;
	private String year_of_admission;
	private String invoice_id;
	private String status;
	private String failure_reason;
	private String payment_reference;
	private String short_url;
	private Date expiry_date;
	private String school_id;
	private String addnl_info;
	private String pay_mode;
	private Character late_fee_appl_flag;
	private Date over_due_date;
	private Date payment_date;
    private String created_by; 
    private Date created_at;
    private String Last_edited_by; 
    private Date Last_edited_at;
    private String instn_id;
    private String payer_details;
	private List<FeesComponentTable> feeTypesList ;
	@OneToMany(targetEntity = FeesComponentTable.class,cascade = CascadeType.ALL)	
	@JoinColumn(updatable=false,insertable=false,name="mser_no")
	@Fetch(FetchMode.JOIN) 
	public List<FeesComponentTable> getFeeTypesList() {
		return feeTypesList;
	}
	public void setFeeTypesList(List<FeesComponentTable> feeTypesList) {
		this.feeTypesList = feeTypesList;
	}
    @Id
	@Column(name = "ser_no") 
	public long getSer_no() {
		return ser_no;
	}
	public void setSer_no(long ser_no) {
		this.ser_no = ser_no;
	}
	@Column(name = "admission_no") 
	public String getAdmission_no() {
		return admission_no;
	}
	public void setAdmission_no(String admission_no) {
		this.admission_no = admission_no;
	}
	@Column(name = "type")
	public Character getType() {
		return type;
	}
	public void setType(Character type) {
		this.type = type;
	}
	@Column(name = "name") 
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Column(name = "standard") 
	public String getStandard() {
		return standard;
	}
	public void setStandard(String standard) {
		this.standard = standard;
	}
	@Column(name = "section") 
	public String getSection() {
		return section;
	}
	public void setSection(String section) {
		this.section = section;
	}
	@Column(name = "guardian_name") 
	public String getGuardian_name() {
		return guardian_name;
	}
	public void setGuardian_name(String guardian_name) {
		this.guardian_name = guardian_name;
	}
	@Column(name = "guardian_phone_no") 
	public String getGuardian_phone_no() {
		return guardian_phone_no;
	}
	public void setGuardian_phone_no(String guardian_phone_no) {
		this.guardian_phone_no = guardian_phone_no;
	}
	@Column(name = "guardian_email") 
	public String getGuardian_email() {
		return guardian_email;
	}
	public void setGuardian_email(String guardian_email) {
		this.guardian_email = guardian_email;
	}
	@Column(name = "fees") 
	public double getFees() {
		return fees;
	}
	public void setFees(double fees) {
		this.fees = fees;
	}
	@Column(name = "fee_list") 
	public String getFee_list() {
		return fee_list;
	}
	public void setFee_list(String fee_list) {
		this.fee_list = fee_list;
	}
	@Column(name = "year_of_admission") 
	public String getYear_of_admission() {
		return year_of_admission;
	}
	public void setYear_of_admission(String year_of_admission) {
		this.year_of_admission = year_of_admission;
	}
	@Column(name = "invoice_id") 
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	@Column(name = "status") 
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	@Column(name = "failure_reason") 
	public String getFailure_reason() {
		return failure_reason;
	}
	public void setFailure_reason(String failure_reason) {
		this.failure_reason = failure_reason;
	}
	@Column(name = "payment_reference") 
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	@Column(name = "short_url")
	public String getShort_url() {
		return short_url;
	}
	public void setShort_url(String short_url) {
		this.short_url = short_url;
	}
	@Column(name = "expiry_date") 
	public Date getExpiry_date() {
		return expiry_date;
	}
	public void setExpiry_date(Date expiry_date) {
		this.expiry_date = expiry_date;
	}
	@Column(name = "school_Id")
	public String getSchool_id() {
		return school_id;
	}
	public void setSchool_id(String school_Id) {
		this.school_id = school_Id;
	}
	@Column(name = "addnl_info")
	@Lob
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	@Column(name = "pay_mode") 
	public String getPay_mode() {
		return pay_mode;
	}
	public void setPay_mode(String pay_mode) {
		this.pay_mode = pay_mode;
	}
	@Column(name = "late_fee_appl_flag") 
	public Character getLate_fee_appl_flag() {
		return late_fee_appl_flag;
	}
	public void setLate_fee_appl_flag(Character late_fee_appl_flag) {
		this.late_fee_appl_flag = late_fee_appl_flag;
	}
	@Column(name = "over_due_date") 
	public Date getOver_due_date() {
		return over_due_date;
	}
	public void setOver_due_date(Date over_due_date) {
		this.over_due_date = over_due_date;
	}
	@Column(name = "payment_date") 
	public Date getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(Date payment_date) {
		this.payment_date = payment_date;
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
	
	@Column(name = "instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Column(name = "payer_details")
	public String getPayer_details() {
		return payer_details;
	}
	public void setPayer_details(String payer_details) {
		this.payer_details = payer_details;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "FMTJoinFCT [ser_no=" + ser_no + ", admission_no="
				+ admission_no + ", type=" + type + ", name=" + name
				+ ", standard=" + standard + ", section=" + section
				+ ", guardian_name=" + guardian_name + ", guardian_phone_no="
				+ guardian_phone_no + ", guardian_email=" + guardian_email
				+ ", fees=" + fees + ", fee_list=" + fee_list
				+ ", year_of_admission=" + year_of_admission + ", invoice_id="
				+ invoice_id + ", status=" + status + ", failure_reason="
				+ failure_reason + ", payment_reference=" + payment_reference
				+ ", short_url=" + short_url + ", expiry_date=" + expiry_date
				+ ", school_id=" + school_id + ", addnl_info=" + addnl_info
				+ ", pay_mode=" + pay_mode + ", late_fee_appl_flag="
				+ late_fee_appl_flag + ", over_due_date=" + over_due_date
				+ ", payment_date=" + payment_date + ", created_by="
				+ created_by + ", created_at=" + created_at
				+ ", Last_edited_by=" + Last_edited_by + ", Last_edited_at="
				+ Last_edited_at + ", instn_id=" + instn_id
				+ ", payer_details=" + payer_details + ", feeTypesList="
				+ feeTypesList + "]";
	}
}

package com.fonepaisa.fpportal.dto;


public class FeeReqsReconcileDTO {
	private String ser_no;
	private String admission_no;
	private String name;
	private String standard;
	private String section;
	private String guardian_name;
	private String guardian_phone_no;
	private String guardian_email;
	private String fee_type;
	private double fees;
	private String year_of_admission;
	private String payment_reference;
	private String invoice_id;
	private String payment_date;
	private String payment_mode;
	
	
	public String getSer_no() {
		return ser_no;
	}
	public void setSer_no(String ser_no) {
		this.ser_no = ser_no;
	}
	public String getAdmission_no() {
		return admission_no;
	}
	public void setAdmission_no(String admission_no) {
		this.admission_no = admission_no;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getStandard() {
		return standard;
	}
	public void setStandard(String standard) {
		this.standard = standard;
	}
	public String getSection() {
		return section;
	}
	public void setSection(String section) {
		this.section = section;
	}
	public String getGuardian_name() {
		return guardian_name;
	}
	public void setGuardian_name(String guardian_name) {
		this.guardian_name = guardian_name;
	}
	public String getGuardian_phone_no() {
		return guardian_phone_no;
	}
	public void setGuardian_phone_no(String guardian_phone_no) {
		this.guardian_phone_no = guardian_phone_no;
	}
	public String getGuardian_email() {
		return guardian_email;
	}
	public void setGuardian_email(String guardian_email) {
		this.guardian_email = guardian_email;
	}
	public double getFees() {
		return fees;
	}
	public void setFees(double fees) {
		this.fees = fees;
	}
	public String getYear_of_admission() {
		return year_of_admission;
	}
	public void setYear_of_admission(String year_of_admission) {
		this.year_of_admission = year_of_admission;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(String payment_date) {
		this.payment_date = payment_date;
	}
	public String getFee_type() {
		return fee_type;
	}
	public void setFee_type(String fee_type) {
		this.fee_type = fee_type;
	}
	public String getInvoice_id() {
		return invoice_id;
	}
	public void setInvoice_id(String invoice_id) {
		this.invoice_id = invoice_id;
	}
	public String getPayment_mode() {
		return payment_mode;
	}
	public void setPayment_mode(String payment_mode) {
		this.payment_mode = payment_mode;
	}
	@Override
	public String toString() {
		return "FeeReqsReconcileDTO [ser_no=" + ser_no + ", admission_no="
				+ admission_no + ", name=" + name + ", standard=" + standard
				+ ", section=" + section + ", guardian_name=" + guardian_name
				+ ", guardian_phone_no=" + guardian_phone_no
				+ ", guardian_email=" + guardian_email + ", fee_type="
				+ fee_type + ", fees=" + fees + ", year_of_admission="
				+ year_of_admission + ", payment_reference="
				+ payment_reference + ", invoice_id=" + invoice_id
				+ ", payment_date=" + payment_date + ", payment_mode="
				+ payment_mode + "]";
	}
	
}

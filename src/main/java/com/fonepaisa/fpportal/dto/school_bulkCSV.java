package com.fonepaisa.fpportal.dto;

import java.io.Serializable;

public class school_bulkCSV implements Serializable {
	
    /**
	 * 
	 */
	private static final long serialVersionUID =1L;
    private  String Admission_No;
    private  String Name; 
    private  String Standard;
    private  String Section;
    private  String Guardian_name; 
    private  String Guardian_Phone_No; 
    private  String Guardian_Email; 
    private  String Fees_Amt;
    private  String Remarks;
    private  String Due_Date;
    private  String Invoice_ID;
    private  String Year_of_admission;
    

	public String getAdmission_No() {
		return Admission_No;
	}
	public void setAdmission_No(String admission_No) {
		Admission_No = admission_No;
	}
	public String getName() {
		return Name;
	}
	public void setName(String name) {
		Name = name;
	}
	public String getStandard() {
		return Standard;
	}
	public void setStandard(String standard) {
		Standard = standard;
	}
	public String getSection() {
		return Section;
	}
	public void setSection(String section) {
		Section = section;
	}
	public String getGuardian_name() {
		return Guardian_name;
	}
	public void setGuardian_name(String guardian_name) {
		Guardian_name = guardian_name;
	}
	public String getGuardian_Phone_No() {
		return Guardian_Phone_No;
	}
	public void setGuardian_Phone_No(String guardian_Phone_No) {
		Guardian_Phone_No = guardian_Phone_No;
	}
	public String getGuardian_Email() {
		return Guardian_Email;
	}
	public void setGuardian_Email(String guardian_Email) {
		Guardian_Email = guardian_Email;
	}
	public String getFees_Amt() {
		return Fees_Amt;
	}
	public void setFees_Amt(String fees_Amt) {
		Fees_Amt = fees_Amt;
	}
	public String getRemarks() {
		return Remarks;
	}
	public void setRemarks(String remarks) {
		Remarks = remarks;
	}
	public String getDue_Date() {
		return Due_Date;
	}
	public void setDue_Date(String due_Date) {
		Due_Date = due_Date;
	}

	public String getInvoice_ID() {
		return Invoice_ID;
	}
	public void setInvoice_ID(String invoice_ID) {
		Invoice_ID = invoice_ID;
	}
	public String getYear_of_admission() {
		return Year_of_admission;
	}
	public void setYear_of_admission(String year_of_admission) {
		Year_of_admission = year_of_admission;
	}
	@Override
	public String toString() {
		return "school_bulkCSV [Admission_No=" + Admission_No + ", Name="
				+ Name + ", Standard=" + Standard + ", Section=" + Section
				+ ", Guardian_name=" + Guardian_name + ", Guardian_Phone_No="
				+ Guardian_Phone_No + ", Guardian_Email=" + Guardian_Email
				+ ", Fees_Amt=" + Fees_Amt + ", Remarks=" + Remarks
				+ ", Due_Date=" + Due_Date + ", Invoice_ID=" + Invoice_ID
				+ ", Year_of_admission=" + Year_of_admission + "]";
	}

}

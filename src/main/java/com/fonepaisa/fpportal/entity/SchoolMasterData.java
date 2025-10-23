package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.sql.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "SCHOOL_MASTER_TABLE")
public class SchoolMasterData  implements Serializable {
	
	 
	
	private static final long serialVersionUID =1L;
	private  String School_id;
    private  String Admission_No;
    private  String Name; 
    private  String Roll_No; 
    private  Date Student_Date_of_birth; 
    private  String date_of_birth;
	private  String Year_of_admission; 
    private  String Standard;
    private  String Section;
    private  String Tap_card_No; 
    private  String Guardian1_name; 
    private  String Guardian2_name; 
    private  String Guardian1_Phone_No; 
    private  String Guardian2_Phone_No; 
    private  String Guardian1_Email; 
    private  String Guardian2_Email; 
    private  String Primary_Contact;
    private  String Blood_group;
    private  String created_by; 
    private  Date created_at;
    private  String Last_edited_by; 
    private  Date Last_edited_at;
    private String Status;
    private Character status_flg;
    
	@Transient
	public String getStatus() {
		return Status;
	}
	public void setStatus(String status) {
		Status = status;
	}
	@Id
	@Column(name = "admission_No")
	public  String getAdmission_No() {
		return Admission_No;
	}
	public  void setAdmission_No(String admission_No) {
		Admission_No = admission_No;
	}
	@Id
    @Column(name = "school_id")
	public  String getSchool_id() {
		return School_id;
	}
	public  void setSchool_id(String school_id) {
		School_id = school_id;
	}
	

	
	 @Column(name = "name")
	public  String getName() {
		return Name;
	}
	public  void setName(String name) {
		Name = name;
	}
	
	 @Column(name = "roll_No")
	public  String getRoll_No() {
		return Roll_No;
	}
	public  void setRoll_No(String roll_No) {
		Roll_No = roll_No;
	}
	
	 @Column(name = "student_Date_of_birth")
	public  Date getStudent_Date_of_birth() {
		return Student_Date_of_birth;
	}
	public  void setStudent_Date_of_birth(Date student_Date_of_birth) {
		Student_Date_of_birth = student_Date_of_birth;
	}
	
    
    @Transient
    public String getDate_of_birth() {
		return date_of_birth;
	}
	public void setDate_of_birth(String date_of_birth) {
		this.date_of_birth = date_of_birth;
	}
	
	 @Column(name = "year_of_admission")
	public  String getYear_of_admission() {
		return Year_of_admission;
	}
	public  void setYear_of_admission(String year_of_admission) {
		Year_of_admission = year_of_admission;
	}
	
	 @Column(name = "standard")
	public  String getStandard() {
		return Standard;
	}
	public  void setStandard(String standard) {
		Standard = standard;
	}
	
	 @Column(name = "section")
	public  String getSection() {
		return Section;
	}
	public  void setSection(String section) {
		Section = section;
	}
	
	 @Column(name = "tap_card_No")
	public  String getTap_card_No() {
		return Tap_card_No;
	}
	public  void setTap_card_No(String tap_card_No) {
		Tap_card_No = tap_card_No;
	}
	
	
	
	 @Column(name = "Guardian1_name") 
	public String getGuardian1_name() {
		return Guardian1_name;
	}
	public void setGuardian1_name(String guardian1_name) {
		Guardian1_name = guardian1_name;
	}
	@Column(name = "Guardian2_name") 
	public String getGuardian2_name() {
		return Guardian2_name;
	}
	public void setGuardian2_name(String guardian2_name) {
		Guardian2_name = guardian2_name;
	}
	@Column(name = "Guardian1_Phone_No") 
	public String getGuardian1_Phone_No() {
		return Guardian1_Phone_No;
	}
	public void setGuardian1_Phone_No(String guardian1_Phone_No) {
		Guardian1_Phone_No = guardian1_Phone_No;
	}
	@Column(name = "Guardian2_Phone_No") 
	public String getGuardian2_Phone_No() {
		return Guardian2_Phone_No;
	}
	public void setGuardian2_Phone_No(String guardian2_Phone_No) {
		Guardian2_Phone_No = guardian2_Phone_No;
	}
	@Column(name = "Guardian1_Email") 
	public String getGuardian1_Email() {
		return Guardian1_Email;
	}
	public void setGuardian1_Email(String guardian1_Email) {
		Guardian1_Email = guardian1_Email;
	}
	@Column(name = "Guardian2_Email") 
	public String getGuardian2_Email() {
		return Guardian2_Email;
	}
	public void setGuardian2_Email(String guardian2_Email) {
		Guardian2_Email = guardian2_Email;
	}
	@Column(name = "serialVersionUID") 
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	@Column(name = "primary_Contact")
	public  String getPrimary_Contact() {
		return Primary_Contact;
	}
	public  void setPrimary_Contact(String primary_Contact) {
		Primary_Contact = primary_Contact;
	}
	 @Column(name = "blood_group")
	public  String getBlood_group() {
		return Blood_group;
	}
	public  void setBlood_group(String blood_group) {
		Blood_group = blood_group;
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
	public void setCreated_at(Date sqlTimestamp) {
		this.created_at = sqlTimestamp;
	}	
	
	@Column(name = "last_edited_by") 
	public String getLast_edited_by() {
		return Last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		Last_edited_by = last_edited_by;
	}
	@Column(name = "last_edited_at") 
	public Date getLast_edited_at() {
		return Last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		Last_edited_at = last_edited_at;
	}
	@Column(name = "status_flg")
	public Character getStatus_flg() {
		return status_flg;
	}
	public void setStatus_flg(Character status_flg) {
		this.status_flg = status_flg;
	}

	@Override
	public String toString() {
		return "SchoolMasterData [School_id=" + School_id + ", Admission_No="
				+ Admission_No + ", Name=" + Name + ", Roll_No=" + Roll_No
				+ ", Student_Date_of_birth=" + Student_Date_of_birth
				+ ", date_of_birth=" + date_of_birth + ", Year_of_admission="
				+ Year_of_admission + ", Standard=" + Standard + ", Section="
				+ Section + ", Tap_card_No=" + Tap_card_No
				+ ", Guardian1_name=" + Guardian1_name + ", Guardian2_name="
				+ Guardian2_name + ", Guardian1_Phone_No=" + Guardian1_Phone_No
				+ ", Guardian2_Phone_No=" + Guardian2_Phone_No
				+ ", Guardian1_Email=" + Guardian1_Email + ", Guardian2_Email="
				+ Guardian2_Email + ", Primary_Contact=" + Primary_Contact
				+ ", Blood_group=" + Blood_group + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", Last_edited_by="
				+ Last_edited_by + ", Last_edited_at=" + Last_edited_at
				+ ", Status=" + Status + ", status_flg=" + status_flg + "]";
	}
}

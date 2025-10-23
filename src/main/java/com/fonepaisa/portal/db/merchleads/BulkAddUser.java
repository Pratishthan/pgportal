package com.fonepaisa.portal.db.merchleads;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;

@Entity
@Table(name="BULK_ADD_USER")
public class BulkAddUser implements Serializable, UploadRequestHandlerInterface {
	
	Logger logger = Logger.getLogger(BulkAddUser.class);
	
	private static final long serialVersionUID = 1L;
	private long ser_no;
	private String user_id;
	private String role;
	private String name;
	private String email;
	private String password;
	private String merch_id;
	private String status;
	private String failure_reason;
	private String mobile_no;
	private String cashout_account_no;
	private String cashout_ifsc_code;
	private Long file_seq_no;
	private String user_category;
	private String aadhaar_no;
    private String created_by; 
    private Date created_at;
    private String Last_edited_by; 
    private Date Last_edited_at;
    

	
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="bulk_add_user_seq")
	@SequenceGenerator(
		name="bulk_add_user_seq",
		sequenceName="bulk_add_user_seq",
		allocationSize = 1,
		initialValue= 1
	)
	public long getSer_no() {
		return ser_no;
	}
	public void setSer_no(long ser_no) {
		this.ser_no = ser_no;
	}

	@NotNull(message="user_id  can not be null")
	@Size(max=32, message="Invalid User Id")
	@Column(name = "user_id") 
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	
	@NotNull(message="role  can not be null")
	@Size(max=20, message="Invalid role")
	@Column(name = "role") 
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}

	@Size(max=100, message="Invalid name")
	@Column(name = "name") 
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	@Size(max=128, message="Invalid email")
	@Column(name = "email") 
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}

	@Size(max=64, message="Invalid password")
	@Column(name = "password") 
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	
	@NotNull(message="merch_id can not be null")
	@Size(max=16, message="Invalid merch_id")
	@Column(name = "merch_id") 
	public String getMerch_id() {
		return merch_id;
	}
	public void setMerch_id(String merch_id) {
		this.merch_id = merch_id;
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
	@Column(name = "mobile_no") 
	@Size(max=10, message="Invalid mobile no")
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	@Column(name="cashout_account_no")
	public String getCashout_account_no() {
		return cashout_account_no;
	}
	public void setCashout_account_no(String cashout_account_no) {
		this.cashout_account_no = cashout_account_no;
	}
	@Column(name="cashout_ifsc_code")
	public String getCashout_ifsc_code() {
		return cashout_ifsc_code;
	}
	public void setCashout_ifsc_code(String cashout_ifsc_code) {
		this.cashout_ifsc_code = cashout_ifsc_code;
	}
	@Column(name="file_seq_no")
	public Long getFile_seq_no() {
		return file_seq_no;
	}
	public void setFile_seq_no(Long file_seq_no) {
		this.file_seq_no = file_seq_no;
	}
	@Column(name="user_category")
	public String getUser_category() {
		return user_category;
	}
	public void setUser_category(String user_category) {
		this.user_category = user_category;
	}
	@Column(name="aadhaar_no")
	public String getAadhaar_no() {
		return aadhaar_no;
	}
	public void setAadhaar_no(String aadhaar_no) {
		this.aadhaar_no = aadhaar_no;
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
	public boolean arrayToTable(String[] arr, String dateFormat, String user_id, String instn_id, 
			Long ser_num,String evt_id)
			throws PortalException {
			try{

			for(int i=0 ;i < arr.length ;i++) {
				logger.info("index= " + i +"String= " + arr[i] +" ");
			}
			logger.info("\n\n" + dateFormat + "\n\n");
			this.user_id = arr[0];
			if(arr[1].equalsIgnoreCase(Constants.SUPERVISIOR)){
				this.role = Constants.SUPERVISIOR_ROLE;
			}else if(arr[1].equalsIgnoreCase(Constants.ADMIN)){
				this.role = Constants.ADMIN_ROLE;
			}else if(arr[1].equalsIgnoreCase(Constants.OPERATOR)){
				this.role = Constants.OPERATOR_ROLE;
			}else if(arr[1].equalsIgnoreCase(Constants.CONSUMER)){
				this.role = Constants.CONSUMER_ROLE;
			}else{
				this.role = arr[1];
			}
			if(arr[2]!="" && arr[2]!=null){
				this.name = arr[2];
			}
			if(arr[3]!="" && arr[3]!=null){
				this.email = arr[3];
			}
			this.password = arr[4];
			logger.info("instn id "+instn_id);
			UautDAO uautDAO = new UautDAO();
			if(uautDAO.isOperations(instn_id)){
				if(arr[5]!=null){
					this.merch_id =arr[5];
				}else{
					this.merch_id =instn_id;
				}
			}else{
				this.merch_id = instn_id;
			}
			if(CommonUtil.isSet(arr[6])){
				this.aadhaar_no = arr[6];
			}
			this.status = "N";
			this.file_seq_no = ser_num;
			this.created_by = instn_id+"__"+user_id;
			java.util.Date java_date= new java.util.Date();
			Date date = new Date(java_date.getTime());
			this.created_at = date;
		}catch(Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	@Override
	public String toString() {
		return "BulkAddUser [logger=" + logger + ", ser_no=" + ser_no + ", user_id=" + user_id + ", role=" + role
				+ ", name=" + name + ", email=" + email + ", password=" + password + ", merch_id=" + merch_id
				+ ", status=" + status + ", failure_reason=" + failure_reason + ", mobile_no=" + mobile_no
				+ ", cashout_account_no=" + cashout_account_no + ", cashout_ifsc_code=" + cashout_ifsc_code
				+ ", file_seq_no=" + file_seq_no + ", user_category=" + user_category + ", aadhaar_no=" + aadhaar_no
				+ ", created_by=" + created_by + ", created_at=" + created_at + ", Last_edited_by=" + Last_edited_by
				+ ", Last_edited_at=" + Last_edited_at + "]";
	}
	
}

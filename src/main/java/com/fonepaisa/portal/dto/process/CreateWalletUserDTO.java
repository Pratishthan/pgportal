package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.ProcessDTO;

public class CreateWalletUserDTO extends ProcessDTO{
	private String merchant_id;
	private String consumer_id;
	private String e_account_id;
	private String mobile_no;
	private String email_id;
	private String account_no;
	private String bank_ifsc_code;
	private String bank_acct_name;
	private String first_name;
	private String role;
	private String sys_role;
	private String password;
	private String add_wallet;
	public CreateWalletUserDTO() {
		super();
		this.merchant_id = "";
		this.consumer_id = "";
		this.e_account_id = "";
		this.mobile_no = "";
		this.email_id = "";
		this.account_no = "";
		this.bank_ifsc_code = "";
		this.bank_acct_name = "";
		this.first_name = "";
		this.role = "";
		this.sys_role= "";
		this.password= "";
		this.add_wallet = "";
	}
	public void postConstruct() {
		if(this.merchant_id == null){
			this.merchant_id = "";
		}
		if(this.consumer_id == null){
			this.consumer_id = "";
		}
		if(this.e_account_id == null){
			this.e_account_id = "";
		}
		if(this.mobile_no == null){
			this.mobile_no = "";
		}
		if(this.email_id == null){
			this.email_id = "";
		}
		if(this.account_no == null){
			this.account_no = "";
		}
		if(this.bank_ifsc_code == null){
			this.bank_ifsc_code = "";
		}
		if(this.bank_acct_name == null){
			this.bank_acct_name = "";
		}
		if(this.first_name == null){
			this.first_name = "";
		}
		if(this.role == null){
			this.role = "";
		}
		if(this.sys_role== null){
			this.sys_role= "";
		}
		if(this.password== null){
			this.password= "";
		}
		if(this.add_wallet == null){
			this.add_wallet = "";
		}

	}
	
	public String getAdd_wallet() {
		return add_wallet;
	}

	public void setAdd_wallet(String add_wallet) {
		this.add_wallet = add_wallet;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		password = password;
	}

	public String getSys_role() {
		return sys_role;
	}

	public void setSys_role(String sys_role) {
		this.sys_role = sys_role;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getBank_ifsc_code() {
		return bank_ifsc_code;
	}
	public void setBank_ifsc_code(String bank_ifsc_code) {
		this.bank_ifsc_code = bank_ifsc_code;
	}
	public String getBank_acct_name() {
		return bank_acct_name;
	}
	public void setBank_acct_name(String bank_acct_name) {
		this.bank_acct_name = bank_acct_name;
	}
	public String getFirst_name() {
		return first_name;
	}
	public void setFirst_name(String first_name) {
		this.first_name = first_name;
	}
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	public String getConsumer_id() {
		return consumer_id;
	}
	public void setConsumer_id(String consumer_id) {
		this.consumer_id = consumer_id;
	}
	public String getE_account_id() {
		return e_account_id;
	}
	public void setE_account_id(String e_account_id) {
		this.e_account_id = e_account_id;
	}
	public String getMobile_no() {
		return mobile_no;
	}
	public void setMobile_no(String mobile_no) {
		this.mobile_no = mobile_no;
	}
	public String getEmail_id() {
		return email_id;
	}
	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}
	public String getAccount_no() {
		return account_no;
	}
	public void setAccount_no(String account_no) {
		this.account_no = account_no;
	}
	
	

}

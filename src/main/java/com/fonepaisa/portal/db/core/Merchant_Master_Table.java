package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.Iterator;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.Query;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Entity
@Table(name = "MERCHANT_MASTER_TABLE")
public class Merchant_Master_Table implements Serializable {

	private static final long serialVersionUID = -3793744249990274661L;
	private String merchant_id;
	private String legal_entity;
	private String name;
	private String address1;
	private String address2;
	private String city;
	private String state;
	private String country;
	private String pincode;
	private String business_contact_first_name;
	private String business_contact_last_name;
	private String business_contact_mobile;
	private String business_contact_landline;
	private String business_contact_email;
	private String technical_contact_first_name;
	private String technical_contact_last_name;
	private String technical_contact_mobile;
	private String technical_contact_landline;
	private String technical_contact_email;
	private String security_deposit_currency;
	private Double security_deposit_with_mvp;
	private Date security_deposit_return_date;
	private String merchant_category_code;
	private String stmt_file_format;
	private Date stmt_upto_date;
	private String stmt_freq;
	private Double bal_asof_stmt_date;
	private Date last_txn_purge_date;
	private String recon_report_file_format;
	private String owner_user_id;
	private String pub_cert;
	private String pub_key;
	private Date key_expiry_date;
	private String last_pub_cert;
	private String last_pub_key;
	private Date last_key_expiry_date;
	private String hash_implemented;
	private Double pos_rental_charge;
	private Date pos_rental_appl_from;
	private Double pos_hw_amc_charge;
	private Date pos_hw_amc_appl_from;
	private Double pos_sw_amc_charge;
	private Date pos_sw_amc_appl_from;
	private Integer no_of_postype1_lic_purchased;
	private Integer no_of_postype2_lic_purchased;
	private Integer no_of_postype3_lic_purchased;
	private Integer no_of_postype1_lic_utilised;
	private Integer no_of_postype2_lic_utilised;
	private Integer no_of_postype3_lic_utilised;
	private String bank_id;
	private String bank_branch_name;
	private String account_no;
	private String bank_ifsc_code;
	private String bank_rtgs_code;
	private String custom_menu;
	private String disable_flg;
	private Date active_from_date;
	private Date inactive_from_date;
	private String settlement_term;
	private String fp_wallet_exist;
	private String type;
	private String notify_flg;
	private String merchant_app_id;
	private Date lastPayoutDate;
	private BigDecimal lastPayoutAmt;
	private Double last_wallet_payout_amt;
	private String payout_bank_acct_id;
	private String payout_freq_type;
	private Integer payout_freq_day;
	private Integer payout_freq_offset;
	private String payout_to_wallet;
	private String wallet_status;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	private String merchant_aggregator;
	private String pmt_claim_reqd;
	private String account_name;
	private String conv_fee_policy;
	private String emi_subvent;
	private String auto_reverse;
	private Character split_payout_allowed;
	private String bulk_tmplt_id;
	private String  business_contact_mobile2;
	private String  business_contact_email2;
	private String  documentation_status;
	private String  email_communication;
	private String  emp_id;
	private Character accts_payable_wallet;
	private String  callback_success_url;
	private String  callback_failure_url;
	private String  additional_detail1;
	private String  direct_sales_agent;
	private String  relationship_manager;
	private Character chrg_appl_mthd;
	private String  merchant_vpa;
	private String  email_grp1;
	private String  email_grp2;
	private String  email_grp3;
	private Character  confirm_id_reqd;
	private String tdr_comp_code;
	private Character abn_pmt_inst;
	private Character retry_neft_allowed;
	@Id
	@Column(name = "merchant_id")	
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Column(name = "legal_entity")	
	public String getLegal_entity() {
		return legal_entity;
	}
	public void setLegal_entity(String legal_entity) {
		this.legal_entity = legal_entity;
	}
	@Column(name = "name")	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Column(name = "address1")
	public String getAddress1() {
		return address1;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
	}
	@Column(name = "address2")
	public String getAddress2() {
		return address2;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
	}
	@Column(name = "city")
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	@Column(name = "state")
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	@Column(name = "country")
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	@Column(name = "pincode")
	public String getPincode() {
		return pincode;
	}
	public void setPincode(String pincode) {
		this.pincode = pincode;
	}
	@Column(name = "business_contact_first_name")
	public String getBusiness_contact_first_name() {
		return business_contact_first_name;
	}
	public void setBusiness_contact_first_name(String business_contact_first_name) {
		this.business_contact_first_name = business_contact_first_name;
	}
	@Column(name = "business_contact_last_name")
	public String getBusiness_contact_last_name() {
		return business_contact_last_name;
	}
	public void setBusiness_contact_last_name(String business_contact_last_name) {
		this.business_contact_last_name = business_contact_last_name;
	}
	@Column(name = "business_contact_mobile")
	public String getBusiness_contact_mobile() {
		return business_contact_mobile;
	}
	public void setBusiness_contact_mobile(String business_contact_mobile) {
		this.business_contact_mobile = business_contact_mobile;
	}
	@Column(name = "business_contact_landline")
	public String getBusiness_contact_landline() {
		return business_contact_landline;
	}
	public void setBusiness_contact_landline(String business_contact_landline) {
		this.business_contact_landline = business_contact_landline;
	}
	@Column(name = "business_contact_email")
	public String getBusiness_contact_email() {
		return business_contact_email;
	}
	public void setBusiness_contact_email(String business_contact_email) {
		this.business_contact_email = business_contact_email;
	}
	@Column(name = "technical_contact_first_name")
	public String getTechnical_contact_first_name() {
		return technical_contact_first_name;
	}
	public void setTechnical_contact_first_name(String technical_contact_first_name) {
		this.technical_contact_first_name = technical_contact_first_name;
	}
	@Column(name = "technical_contact_last_name")
	public String getTechnical_contact_last_name() {
		return technical_contact_last_name;
	}
	public void setTechnical_contact_last_name(String technical_contact_last_name) {
		this.technical_contact_last_name = technical_contact_last_name;
	}
	@Column(name = "technical_contact_mobile")
	public String getTechnical_contact_mobile() {
		return technical_contact_mobile;
	}
	public void setTechnical_contact_mobile(String technical_contact_mobile) {
		this.technical_contact_mobile = technical_contact_mobile;
	}
	@Column(name = "technical_contact_landline")
	public String getTechnical_contact_landline() {
		return technical_contact_landline;
	}
	public void setTechnical_contact_landline(String technical_contact_landline) {
		this.technical_contact_landline = technical_contact_landline;
	}
	@Column(name = "technical_contact_email")
	public String getTechnical_contact_email() {
		return technical_contact_email;
	}
	public void setTechnical_contact_email(String technical_contact_email) {
		this.technical_contact_email = technical_contact_email;
	}
	@Column(name = "security_deposit_currency")
	public String getSecurity_deposit_currency() {
		return security_deposit_currency;
	}
	public void setSecurity_deposit_currency(String security_deposit_currency) {
		this.security_deposit_currency = security_deposit_currency;
	}
	@Column(name = "security_deposit_with_mvp")
	public Double getSecurity_deposit_with_mvp() {
		return security_deposit_with_mvp;
	}
	public void setSecurity_deposit_with_mvp(Double security_deposit_with_mvp) {
		this.security_deposit_with_mvp = security_deposit_with_mvp;
	}
	@Column(name = "security_deposit_return_date")
	public Date getSecurity_deposit_return_date() {
		return security_deposit_return_date;
	}
	public void setSecurity_deposit_return_date(Date security_deposit_return_date) {
		this.security_deposit_return_date = security_deposit_return_date;
	}
	@Column(name = "merchant_category_code")
	public String getMerchant_category_code() {
		return merchant_category_code;
	}
	public void setMerchant_category_code(String merchant_category_code) {
		this.merchant_category_code = merchant_category_code;
	}
	@Column(name = "stmt_file_format")
	public String getStmt_file_format() {
		return stmt_file_format;
	}
	public void setStmt_file_format(String stmt_file_format) {
		this.stmt_file_format = stmt_file_format;
	}
	@Column(name = "stmt_upto_date")
	public Date getStmt_upto_date() {
		return stmt_upto_date;
	}
	public void setStmt_upto_date(Date stmt_upto_date) {
		this.stmt_upto_date = stmt_upto_date;
	}
	@Column(name = "stmt_freq")
	public String getStmt_freq() {
		return stmt_freq;
	}
	public void setStmt_freq(String stmt_freq) {
		this.stmt_freq = stmt_freq;
	}
	@Column(name = "bal_asof_stmt_date")
	public Double getBal_asof_stmt_date() {
		return bal_asof_stmt_date;
	}
	public void setBal_asof_stmt_date(Double bal_asof_stmt_date) {
		this.bal_asof_stmt_date = bal_asof_stmt_date;
	}
	@Column(name = "last_txn_purge_date")
	public Date getLast_txn_purge_date() {
		return last_txn_purge_date;
	}
	public void setLast_txn_purge_date(Date last_txn_purge_date) {
		this.last_txn_purge_date = last_txn_purge_date;
	}
	@Column(name = "recon_report_file_format")
	public String getRecon_report_file_format() {
		return recon_report_file_format;
	}
	public void setRecon_report_file_format(String recon_report_file_format) {
		this.recon_report_file_format = recon_report_file_format;
	}
	@Column(name = "owner_user_id")
	public String getOwner_user_id() {
		return owner_user_id;
	}
	public void setOwner_user_id(String owner_user_id) {
		this.owner_user_id = owner_user_id;
	}
	@Column(name = "pub_cert")
	public String getPub_cert() {
		return pub_cert;
	}
	public void setPub_cert(String pub_cert) {
		this.pub_cert = pub_cert;
	}
	@Column(name = "pub_key")
	public String getPub_key() {
		return pub_key;
	}
	public void setPub_key(String pub_key) {
		this.pub_key = pub_key;
	}
	@Column(name = "key_expiry_date")
	public Date getKey_expiry_date() {
		return key_expiry_date;
	}
	public void setKey_expiry_date(Date key_expiry_date) {
		this.key_expiry_date = key_expiry_date;
	}
	@Column(name = "last_pub_cert")
	public String getLast_pub_cert() {
		return last_pub_cert;
	}
	public void setLast_pub_cert(String last_pub_cert) {
		this.last_pub_cert = last_pub_cert;
	}
	@Column(name = "last_pub_key")
	public String getLast_pub_key() {
		return last_pub_key;
	}
	public void setLast_pub_key(String last_pub_key) {
		this.last_pub_key = last_pub_key;
	}
	@Column(name = "last_key_expiry_date")
	public Date getLast_key_expiry_date() {
		return last_key_expiry_date;
	}
	public void setLast_key_expiry_date(Date last_key_expiry_date) {
		this.last_key_expiry_date = last_key_expiry_date;
	}
	@Column(name = "hash_implemented")
	public String getHash_implemented() {
		return hash_implemented;
	}
	public void setHash_implemented(String hash_implemented) {
		this.hash_implemented = hash_implemented;
	}
	@Column(name = "pos_rental_charge")
	public Double getPos_rental_charge() {
		return pos_rental_charge;
	}
	public void setPos_rental_charge(Double pos_rental_charge) {
		this.pos_rental_charge = pos_rental_charge;
	}
	@Column(name = "pos_rental_appl_from")
	public Date getPos_rental_appl_from() {
		return pos_rental_appl_from;
	}
	public void setPos_rental_appl_from(Date pos_rental_appl_from) {
		this.pos_rental_appl_from = pos_rental_appl_from;
	}
	@Column(name = "pos_hw_amc_charge")
	public Double getPos_hw_amc_charge() {
		return pos_hw_amc_charge;
	}
	public void setPos_hw_amc_charge(Double pos_hw_amc_charge) {
		this.pos_hw_amc_charge = pos_hw_amc_charge;
	}
	@Column(name = "pos_hw_amc_appl_from")
	public Date getPos_hw_amc_appl_from() {
		return pos_hw_amc_appl_from;
	}
	public void setPos_hw_amc_appl_from(Date pos_hw_amc_appl_from) {
		this.pos_hw_amc_appl_from = pos_hw_amc_appl_from;
	}
	@Column(name = "pos_sw_amc_charge")
	public Double getPos_sw_amc_charge() {
		return pos_sw_amc_charge;
	}
	public void setPos_sw_amc_charge(Double pos_sw_amc_charge) {
		this.pos_sw_amc_charge = pos_sw_amc_charge;
	}
	@Column(name = "pos_sw_amc_appl_from")
	public Date getPos_sw_amc_appl_from() {
		return pos_sw_amc_appl_from;
	}
	public void setPos_sw_amc_appl_from(Date pos_sw_amc_appl_from) {
		this.pos_sw_amc_appl_from = pos_sw_amc_appl_from;
	}
	@Column(name = "no_of_postype1_lic_purchased")
	public Integer getNo_of_postype1_lic_purchased() {
		return no_of_postype1_lic_purchased;
	}
	public void setNo_of_postype1_lic_purchased(Integer no_of_postype1_lic_purchased) {
		this.no_of_postype1_lic_purchased = no_of_postype1_lic_purchased;
	}
	@Column(name = "no_of_postype2_lic_purchased")
	public Integer getNo_of_postype2_lic_purchased() {
		return no_of_postype2_lic_purchased;
	}
	public void setNo_of_postype2_lic_purchased(Integer no_of_postype2_lic_purchased) {
		this.no_of_postype2_lic_purchased = no_of_postype2_lic_purchased;
	}
	@Column(name = "no_of_postype3_lic_purchased")
	public Integer getNo_of_postype3_lic_purchased() {
		return no_of_postype3_lic_purchased;
	}
	public void setNo_of_postype3_lic_purchased(Integer no_of_postype3_lic_purchased) {
		this.no_of_postype3_lic_purchased = no_of_postype3_lic_purchased;
	}
	@Column(name = "no_of_postype1_lic_utilised")
	public Integer getNo_of_postype1_lic_utilised() {
		return no_of_postype1_lic_utilised;
	}
	public void setNo_of_postype1_lic_utilised(Integer no_of_postype1_lic_utilised) {
		this.no_of_postype1_lic_utilised = no_of_postype1_lic_utilised;
	}
	@Column(name = "no_of_postype2_lic_utilised")
	public Integer getNo_of_postype2_lic_utilised() {
		return no_of_postype2_lic_utilised;
	}
	public void setNo_of_postype2_lic_utilised(Integer no_of_postype2_lic_utilised) {
		this.no_of_postype2_lic_utilised = no_of_postype2_lic_utilised;
	}
	@Column(name = "no_of_postype3_lic_utilised")
	public Integer getNo_of_postype3_lic_utilised() {
		return no_of_postype3_lic_utilised;
	}
	public void setNo_of_postype3_lic_utilised(Integer no_of_postype3_lic_utilised) {
		this.no_of_postype3_lic_utilised = no_of_postype3_lic_utilised;
	}
	@Column(name = "bank_id")
	public String getBank_id() {
		return bank_id;
	}
	public void setBank_id(String bank_id) {
		this.bank_id = bank_id;
	}
	@Column(name = "bank_branch_name")
	public String getBank_branch_name() {
		return bank_branch_name;
	}
	public void setBank_branch_name(String bank_branch_name) {
		this.bank_branch_name = bank_branch_name;
	}
	@Column(name = "account_no")
	public String getAccount_no() {
		return account_no;
	}
	public void setAccount_no(String account_no) {
		this.account_no = account_no;
	}
	@Column(name = "bank_ifsc_code")
	public String getBank_ifsc_code() {
		return bank_ifsc_code;
	}
	public void setBank_ifsc_code(String bank_ifsc_code) {
		this.bank_ifsc_code = bank_ifsc_code;
	}
	@Column(name = "bank_rtgs_code")
	public String getBank_rtgs_code() {
		return bank_rtgs_code;
	}
	public void setBank_rtgs_code(String bank_rtgs_code) {
		this.bank_rtgs_code = bank_rtgs_code;
	}
	@Column(name = "custom_menu")
	public String getCustom_menu() {
		return custom_menu;
	}
	public void setCustom_menu(String custom_menu) {
		this.custom_menu = custom_menu;
	}
	@Column(name = "disable_flg")
	public String getDisable_flg() {
		return disable_flg;
	}
	public void setDisable_flg(String disable_flg) {
		this.disable_flg = disable_flg;
	}
	@Column(name = "active_from_date")
	public Date getActive_from_date() {
		return active_from_date;
	}
	public void setActive_from_date(Date active_from_date) {
		this.active_from_date = active_from_date;
	}
	@Column(name = "inactive_from_date")
	public Date getInactive_from_date() {
		return inactive_from_date;
	}
	public void setInactive_from_date(Date inactive_from_date) {
		this.inactive_from_date = inactive_from_date;
	}
	@Column(name = "settlement_term")
	public String getSettlement_term() {
		return settlement_term;
	}
	public void setSettlement_term(String settlement_term) {
		this.settlement_term = settlement_term;
	}
	@Column(name = "fp_wallet_exist")
	public String getFp_wallet_exist() {
		return fp_wallet_exist;
	}
	public void setFp_wallet_exist(String fp_wallet_exist) {
		this.fp_wallet_exist = fp_wallet_exist;
	}
	@Column(name = "type")
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	@Column(name = "notify_flg")
	public String getNotify_flg() {
		return notify_flg;
	}
	public void setNotify_flg(String notify_flg) {
		this.notify_flg = notify_flg;
	}
	@Column(name = "merchant_app_id")
	public String getMerchant_app_id() {
		return merchant_app_id;
	}
	public void setMerchant_app_id(String merchant_app_id) {
		this.merchant_app_id = merchant_app_id;
	}
	@Column(name = "LAST_PAYOUT_DATE")
	public Date getLastPayoutDate() {
		return lastPayoutDate;
	}
	public void setLastPayoutDate(Date lastPayoutDate) {
		this.lastPayoutDate = lastPayoutDate;
	}
	@Column(name = "LAST_PAYOUT_AMT")
	public BigDecimal getLastPayoutAmt() {
		return lastPayoutAmt;
	}
	public void setLastPayoutAmt(BigDecimal lastPayoutAmt) {
		this.lastPayoutAmt = lastPayoutAmt;
	}
	@Column(name = "last_wallet_payout_amt")
	public Double getLast_wallet_payout_amt() {
		return last_wallet_payout_amt;
	}
	public void setLast_wallet_payout_amt(Double last_wallet_payout_amt) {
		this.last_wallet_payout_amt = last_wallet_payout_amt;
	}
	@Column(name = "payout_bank_acct_id")
	public String getPayout_bank_acct_id() {
		return payout_bank_acct_id;
	}
	public void setPayout_bank_acct_id(String payout_bank_acct_id) {
		this.payout_bank_acct_id = payout_bank_acct_id;
	}
	@Column(name = "payout_freq_type")
	public String getPayout_freq_type() {
		return payout_freq_type;
	}
	public void setPayout_freq_type(String payout_freq_type) {
		this.payout_freq_type = payout_freq_type;
	}
	@Column(name = "payout_freq_day")
	public Integer getPayout_freq_day() {
		return payout_freq_day;
	}
	public void setPayout_freq_day(Integer payout_freq_day) {
		this.payout_freq_day = payout_freq_day;
	}
	@Column(name = "payout_freq_offset")
	public Integer getPayout_freq_offset() {
		return payout_freq_offset;
	}
	public void setPayout_freq_offset(Integer payout_freq_offset) {
		this.payout_freq_offset = payout_freq_offset;
	}
	@Column(name = "payout_to_wallet")
	public String getPayout_to_wallet() {
		return payout_to_wallet;
	}
	public void setPayout_to_wallet(String payout_to_wallet) {
		this.payout_to_wallet = payout_to_wallet;
	}
	@Column(name = "wallet_status")
	public String getWallet_status() {
		return wallet_status;
	}
	public void setWallet_status(String wallet_status) {
		this.wallet_status = wallet_status;
	}
	@Column(name = "mod_count")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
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
	@Column(name = "merchant_aggregator")
	public String getMerchant_aggregator() {
		return merchant_aggregator;
	}
	public void setMerchant_aggregator(String merchant_aggregator) {
		this.merchant_aggregator = merchant_aggregator;
	}
	@Column(name = "pmt_claim_reqd")
	public String getPmt_claim_reqd() {
		return pmt_claim_reqd;
	}
	public void setPmt_claim_reqd(String pmt_claim_reqd) {
		this.pmt_claim_reqd = pmt_claim_reqd;
	}
	@Column(name = "account_name")
	public String getAccount_name() {
		return account_name;
	}
	public void setAccount_name(String account_name) {
		this.account_name = account_name;
	}
	@Column(name = "conv_fee_policy")
	public String getConv_fee_policy() {
		return conv_fee_policy;
	}
	public void setConv_fee_policy(String conv_fee_policy) {
		this.conv_fee_policy = conv_fee_policy;
	}
	@Column(name = "emi_subvent")
	public String getEmi_subvent() {
		return emi_subvent;
	}
	public void setEmi_subvent(String emi_subvent) {
		this.emi_subvent = emi_subvent;
	}
	@Column(name = "auto_reverse")
	public String getAuto_reverse() {
		return auto_reverse;
	}
	public void setAuto_reverse(String auto_reverse) {
		this.auto_reverse = auto_reverse;
	}
	@Column(nullable=true,name = "split_payout_allowed")
	public Character getSplit_payout_allowed() {
		return split_payout_allowed;
	}
	public void setSplit_payout_allowed(Character split_payout_allowed) {
		this.split_payout_allowed = split_payout_allowed;
	}
	@Column(name = "business_contact_mobile2")
	public String getBusiness_contact_mobile2() {
		return business_contact_mobile2;
	}
	public void setBusiness_contact_mobile2(String business_contact_mobile2) {
		this.business_contact_mobile2 = business_contact_mobile2;
	}
	@Column(name = "bulk_tmplt_id")
    public String getBulk_tmplt_id() {
        return bulk_tmplt_id;
    }
	public void setBulk_tmplt_id(String bulk_tmplt_id) {
    this.bulk_tmplt_id = bulk_tmplt_id;
    }
	@Column(name = "business_contact_email2")
	public String getBusiness_contact_email2() {
		return business_contact_email2;
	}
	public void setBusiness_contact_email2(String business_contact_email2) {
		this.business_contact_email2 = business_contact_email2;
	}
	@Column(name = "documentation_status")
	public String getDocumentation_status() {
		return documentation_status;
	}
	public void setDocumentation_status(String documentation_status) {
		this.documentation_status = documentation_status;
	}
	@Column(name = "email_communication")
	public String getEmail_communication() {
		return email_communication;
	}
	public void setEmail_communication(String email_communication) {
		this.email_communication = email_communication;
	}
	@Column(name = "emp_id")
	public String getEmp_id() {
		return emp_id;
	}
	public void setEmp_id(String emp_id) {
		this.emp_id = emp_id;
	}
	@Column(name = "accts_payable_wallet")
	public Character getAccts_payable_wallet() {
		return accts_payable_wallet;
	}
	public void setAccts_payable_wallet(Character accts_payable_wallet) {
		this.accts_payable_wallet = accts_payable_wallet;
	}
	@Column(name = "callback_success_url")
	public String getCallback_success_url() {
		return callback_success_url;
	}
	public void setCallback_success_url(String callback_success_url) {
		this.callback_success_url = callback_success_url;
	}
	@Column(name = "callback_failure_url")
	public String getCallback_failure_url() {
		return callback_failure_url;
	}
	public void setCallback_failure_url(String callback_failure_url) {
		this.callback_failure_url = callback_failure_url;
	}
	@Column(name = "addnl_info1")
	public String getAdditional_detail1() {
		return additional_detail1;
	}
	public void setAdditional_detail1(String additional_detail1) {
		this.additional_detail1 = additional_detail1;
	}
	@Column(name = "direct_sales_agent")
	public String getDirect_sales_agent() {
		return direct_sales_agent;
	}
	public void setDirect_sales_agent(String direct_sales_agent) {
		this.direct_sales_agent = direct_sales_agent;
	}
	@Column(name = "relationship_manager")
	public String getRelationship_manager() {
		return relationship_manager;
	}
	public void setRelationship_manager(String relationship_manager) {
		this.relationship_manager = relationship_manager;
	}
	@Column(name = "chrg_appl_mthd")
	public Character getChrg_appl_mthd() {
		return chrg_appl_mthd;
	}
	public void setChrg_appl_mthd(Character chrg_appl_mthd) {
		this.chrg_appl_mthd = chrg_appl_mthd;
	}
	@Column(name = "merchant_vpa")
	public String getMerchant_vpa() {
		return merchant_vpa;
	}
	public void setMerchant_vpa(String merchant_vpa) {
		this.merchant_vpa = merchant_vpa;
	}
	@Column(name = "email_grp1")
	public String getEmail_grp1() {
		return email_grp1;
	}
	public void setEmail_grp1(String email_grp1) {
		this.email_grp1 = email_grp1;
	}
	@Column(name = "email_grp2")
	public String getEmail_grp2() {
		return email_grp2;
	}
	public void setEmail_grp2(String email_grp2) {
		this.email_grp2 = email_grp2;
	}
	@Column(name = "email_grp3")
	public String getEmail_grp3() {
		return email_grp3;
	}
	public void setEmail_grp3(String email_grp3) {
		this.email_grp3 = email_grp3;
	}
	@Column(name = "confirm_id_reqd")
	public Character getConfirm_id_reqd() {
		return confirm_id_reqd;
	}
	public void setConfirm_id_reqd(Character confirm_id_reqd) {
		this.confirm_id_reqd = confirm_id_reqd;
	}
	@Column(name = "tdr_comp_code")
	public String getTdr_comp_code() {
		return tdr_comp_code;
	}
	public void setTdr_comp_code(String tdr_comp_code) {
		this.tdr_comp_code = tdr_comp_code;
	}
	@Column(name = "abn_pmt_inst")
	public Character getAbn_pmt_inst() {
		return abn_pmt_inst;
	}
	public void setAbn_pmt_inst(Character abn_pmt_inst) {
		this.abn_pmt_inst = abn_pmt_inst;
	}
	@Column(name = "retry_neft_allowed")
	public Character getRetry_neft_allowed() {
		return retry_neft_allowed;
	}
	public void setRetry_neft_allowed(Character retry_neft_allowed) {
		this.retry_neft_allowed = retry_neft_allowed;
	}

	@Override
	public String toString() {
		return "Merchant_Master_Table [merchant_id=" + merchant_id + ", legal_entity=" + legal_entity + ", name=" + name
				+ ", address1=" + address1 + ", address2=" + address2 + ", city=" + city + ", state=" + state
				+ ", country=" + country + ", pincode=" + pincode + ", business_contact_first_name="
				+ business_contact_first_name + ", business_contact_last_name=" + business_contact_last_name
				+ ", business_contact_mobile=" + business_contact_mobile + ", business_contact_landline="
				+ business_contact_landline + ", business_contact_email=" + business_contact_email
				+ ", technical_contact_first_name=" + technical_contact_first_name + ", technical_contact_last_name="
				+ technical_contact_last_name + ", technical_contact_mobile=" + technical_contact_mobile
				+ ", technical_contact_landline=" + technical_contact_landline + ", technical_contact_email="
				+ technical_contact_email + ", security_deposit_currency=" + security_deposit_currency
				+ ", security_deposit_with_mvp=" + security_deposit_with_mvp + ", security_deposit_return_date="
				+ security_deposit_return_date + ", merchant_category_code=" + merchant_category_code
				+ ", stmt_file_format=" + stmt_file_format + ", stmt_upto_date=" + stmt_upto_date + ", stmt_freq="
				+ stmt_freq + ", bal_asof_stmt_date=" + bal_asof_stmt_date + ", last_txn_purge_date="
				+ last_txn_purge_date + ", recon_report_file_format=" + recon_report_file_format + ", owner_user_id="
				+ owner_user_id + ", pub_cert=" + pub_cert + ", pub_key=" + pub_key + ", key_expiry_date="
				+ key_expiry_date + ", last_pub_cert=" + last_pub_cert + ", last_pub_key=" + last_pub_key
				+ ", last_key_expiry_date=" + last_key_expiry_date + ", hash_implemented=" + hash_implemented
				+ ", pos_rental_charge=" + pos_rental_charge + ", pos_rental_appl_from=" + pos_rental_appl_from
				+ ", pos_hw_amc_charge=" + pos_hw_amc_charge + ", pos_hw_amc_appl_from=" + pos_hw_amc_appl_from
				+ ", pos_sw_amc_charge=" + pos_sw_amc_charge + ", pos_sw_amc_appl_from=" + pos_sw_amc_appl_from
				+ ", no_of_postype1_lic_purchased=" + no_of_postype1_lic_purchased + ", no_of_postype2_lic_purchased="
				+ no_of_postype2_lic_purchased + ", no_of_postype3_lic_purchased=" + no_of_postype3_lic_purchased
				+ ", no_of_postype1_lic_utilised=" + no_of_postype1_lic_utilised + ", no_of_postype2_lic_utilised="
				+ no_of_postype2_lic_utilised + ", no_of_postype3_lic_utilised=" + no_of_postype3_lic_utilised
				+ ", bank_id=" + bank_id + ", bank_branch_name=" + bank_branch_name + ", account_no=" + account_no
				+ ", bank_ifsc_code=" + bank_ifsc_code + ", bank_rtgs_code=" + bank_rtgs_code + ", custom_menu="
				+ custom_menu + ", disable_flg=" + disable_flg + ", active_from_date=" + active_from_date
				+ ", inactive_from_date=" + inactive_from_date + ", settlement_term=" + settlement_term
				+ ", fp_wallet_exist=" + fp_wallet_exist + ", type=" + type + ", notify_flg=" + notify_flg
				+ ", merchant_app_id=" + merchant_app_id + ", lastPayoutDate=" + lastPayoutDate + ", lastPayoutAmt="
				+ lastPayoutAmt + ", last_wallet_payout_amt=" + last_wallet_payout_amt + ", payout_bank_acct_id="
				+ payout_bank_acct_id + ", payout_freq_type=" + payout_freq_type + ", payout_freq_day="
				+ payout_freq_day + ", payout_freq_offset=" + payout_freq_offset + ", payout_to_wallet="
				+ payout_to_wallet + ", wallet_status=" + wallet_status + ", mod_count=" + mod_count + ", created_by="
				+ created_by + ", created_at=" + created_at + ", last_edited_by=" + last_edited_by + ", last_edited_at="
				+ last_edited_at + ", merchant_aggregator=" + merchant_aggregator + ", pmt_claim_reqd=" + pmt_claim_reqd
				+ ", account_name=" + account_name + ", conv_fee_policy=" + conv_fee_policy + ", emi_subvent="
				+ emi_subvent + ", auto_reverse=" + auto_reverse + ", split_payout_allowed=" + split_payout_allowed
				+ ", bulk_tmplt_id=" + bulk_tmplt_id + ", business_contact_mobile2=" + business_contact_mobile2
				+ ", business_contact_email2=" + business_contact_email2 + ", documentation_status="
				+ documentation_status + ", email_communication=" + email_communication + ", emp_id=" + emp_id
				+ ", accts_payable_wallet=" + accts_payable_wallet + ", callback_success_url=" + callback_success_url
				+ ", callback_failure_url=" + callback_failure_url + ", additional_detail1=" + additional_detail1
				+ ", direct_sales_agent=" + direct_sales_agent + ", relationship_manager=" + relationship_manager
				+ ", chrg_appl_mthd=" + chrg_appl_mthd + ", merchant_vpa=" + merchant_vpa + ", email_grp1=" + email_grp1
				+ ", email_grp2=" + email_grp2 + ", email_grp3=" + email_grp3 + ", confirm_id_reqd=" + confirm_id_reqd
				+ ", tdr_comp_code=" + tdr_comp_code + ", abn_pmt_inst=" + abn_pmt_inst + ", retry_neft_allowed="
				+ retry_neft_allowed + "]";
	}
	
}

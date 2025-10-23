package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="MERCHANT_ASSOCIATION_TABLE")
public class MAT implements Serializable {
	private static final long serialVersionUID = 237818612181115487L;
	
	private String instn_id;
    private String merchant_id;
    private char wallet_allwd;
    private char wallet_disable_flg;
    private Date wallet_disable_date;
    private Integer mod_count;
    private String created_by;
    private Date created_at;
    private String last_edited_by;
    private Date last_edited_at;
	
    @Id
    @Column(name="INSTN_ID")
    public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Id
    @Column(name="MERCHANT_ID")
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Column(name="WALLET_ALLWD")
	public char getWallet_allwd() {
		return wallet_allwd;
	}
	public void setWallet_allwd(char wallet_allwd) {
		this.wallet_allwd = wallet_allwd;
	}
	@Column(name="WALLET_DISABLE_FLG")
	public char getWallet_disable_flg() {
		return wallet_disable_flg;
	}
	public void setWallet_disable_flg(char wallet_disable_flg) {
		this.wallet_disable_flg = wallet_disable_flg;
	}
	@Column(name="WALLET_DISABLE_DATE")
	public Date getWallet_disable_date() {
		return wallet_disable_date;
	}
	public void setWallet_disable_date(Date wallet_disable_date) {
		this.wallet_disable_date = wallet_disable_date;
	}
	@Column(name="MOD_COUNT")
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	@Column(name="CREATED_BY")
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name="CREATED_AT")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name="LAST_EDITED_BY")
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	@Column(name="LAST_EDITED_AT")
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	
	

    
}

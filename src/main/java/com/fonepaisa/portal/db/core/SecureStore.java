package com.fonepaisa.portal.db.core;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "PORTAL_SECURE_STORE")
public class SecureStore {
	private String key;
	private String decryptingKey;
	private String signKey;
	
	@Id
	@Column(name = "KEY")	
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	@Column(name = "DECRYPTING_KEY")	
	public String getDecryptingKey() {
		return decryptingKey;
	}
	public void setDecryptingKey(String decryptingKey) {
		this.decryptingKey = decryptingKey;
	}
	@Column(name = "SIGN_KEY")
	public String getSignKey() {
		return signKey;
	}
	public void setSignKey(String signKey) {
		this.signKey = signKey;
	}
	
}

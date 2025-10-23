package com.fonepaisa.fpportal.entity;

import java.io.Serializable;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "INSTITUTION_INTERFACE_TABLE")
public class Institution_Interface_Table implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -98779891967823960L;
	private String instnId;
	private String instnProgId;
	private String interfacePubKey;
	private String interfacePubCert;
	private Date keyExpiryDate;
	private String lastInterfacePubKey;
	private String lastInterfacePubCert;
	private Date lastKeyExpiry;
	private String param1;
	private String param2;
	private String param3;
	private String param4;
	private String param5;
	@Id
	@Column(name = "INSTITUTION_ID")
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	@Id
	@Column(name = "INTERFACE_PROG_ID")
	public String getInstnProgId() {
		return instnProgId;
	}

	public void setInstnProgId(String instnProgId) {
		this.instnProgId = instnProgId;
	}
	@Column(name = "INTERFACE_PUBLIC_KEY")
	public String getInterfacePubKey() {
		return interfacePubKey;
	}
	public void setInterfacePubKey(String interfacePubKey) {
		this.interfacePubKey = interfacePubKey;
	}
	@Column(name = "INTERFACE_PUBLIC_CERT")
	public String getInterfacePubCert() {
		return interfacePubCert;
	}
	public void setInterfacePubCert(String interfacePubCert) {
		this.interfacePubCert = interfacePubCert;
	}
	@Column(name = "KEY_EXPIRY_DATE")
	public Date getKeyExpiryDate() {
		return keyExpiryDate;
	}
	public void setKeyExpiryDate(Date keyExpiryDate) {
		this.keyExpiryDate = keyExpiryDate;
	}
	@Column(name = "LAST_INTERFACE_PUBLIC_KEY")
	public String getLastInterfacePubKey() {
		return lastInterfacePubKey;
	}
	public void setLastInterfacePubKey(String lastInterfacePubKey) {
		this.lastInterfacePubKey = lastInterfacePubKey;
	}
	@Column(name = "LAST_INTERFACE_PUBLIC_CERT")
	public String getLastInterfacePubCert() {
		return lastInterfacePubCert;
	}
	public void setLastInterfacePubCert(String lastInterfacePubCert) {
		this.lastInterfacePubCert = lastInterfacePubCert;
	}
	@Column(name = "LAST_KEY_EXPIRY_DATE")
	public Date getLastKeyExpiry() {
		return lastKeyExpiry;
	}
	public void setLastKeyExpiry(Date lastKeyExpiry) {
		this.lastKeyExpiry = lastKeyExpiry;
	}
	@Column(name = "PARAM_1")
	public String getParam1() {
		return param1;
	}
	public void setParam1(String param1) {
		this.param1 = param1;
	}
	@Column(name = "PARAM_2")
	public String getParam2() {
		return param2;
	}
	public void setParam2(String param2) {
		this.param2 = param2;
	}
	@Column(name = "PARAM_3")
	public String getParam3() {
		return param3;
	}
	public void setParam3(String param3) {
		this.param3 = param3;
	}
	@Column(name = "PARAM_4")
	public String getParam4() {
		return param4;
	}
	public void setParam4(String param4) {
		this.param4 = param4;
	}
	@Column(name = "PARAM_5")
	public String getParam5() {
		return param5;
	}
	public void setParam5(String param5) {
		this.param5 = param5;
	}
}

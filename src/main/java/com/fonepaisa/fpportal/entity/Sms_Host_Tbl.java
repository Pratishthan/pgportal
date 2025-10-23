package com.fonepaisa.fpportal.entity;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "SMS_HOST_TBL")
public class Sms_Host_Tbl implements java.io.Serializable {
	private static final long serialVersionUID = 5562130663117998481L;
	
	private String subDomain;
	private String hostId;
	private String devId;
	private String dev_Type;
	private String dev_Priv_Key;

	
	@Id
	@Column(name = "SUB_DOMAIN")
	public String getSubDomain() {
		return subDomain;
	}
	public void setSubDomain(String subDomain) {
		this.subDomain = subDomain;
	}
	@Column(name = "HOST_ID")
	public String getHostId() {
		return hostId;
	}
	public void setHostId(String hostId) {
		this.hostId = hostId;
	}
	@Column(name = "DEV_ID")
	public String getDevId() {
		return devId;
	}
	public void setDevId(String devId) {
		this.devId = devId;
	}
	@Column(name = "DEV_TYPE")
	public String getDev_Type() {
		return dev_Type;
	}
	public void setDev_Type(String dev_Type) {
		this.dev_Type = dev_Type;
	}
	@Column(name = "DEV_PRIV_KEY")
	public String getDev_Priv_Key() {
		return dev_Priv_Key;
	}
	public void setDev_Priv_Key(String dev_Priv_Key) {
		this.dev_Priv_Key = dev_Priv_Key;
	}


}


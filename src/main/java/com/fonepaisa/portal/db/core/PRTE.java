package com.fonepaisa.portal.db.core;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import com.fonepaisa.portal.common.PortalSession;
@Entity
@Table(name = "PAYMENT_REQUESTS_TABLE_EXT")
public class PRTE extends TimestampFields  implements Serializable{
	
	private static final long serialVersionUID = 1L;
	private String	batch_id ;
	private String	serial_num ;
	private String	event_id ;
	private String	instn_id ;
	private String	addnl_info;
	 
	public PRTE() {
		 super();
		 batch_id = "";
		 serial_num = "";
		 event_id = "";
		 instn_id = "";
		 addnl_info = "";	 
	}
	
	@Id
	@Column(name = "batch_id")
	public String getBatch_id() {
		return batch_id;
	}
	
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	@Id
	@Column(name = "srl_num")
	//To keep in sync with PRT have named it serial_num and srl_num in column name
	public String getSerial_num() {
		return serial_num;
	}
	
	public void setSerial_num(String serial_num) {
		this.serial_num = serial_num;
	}
	@Id
	@Column(name = "event_id")
	public String getEvent_id() {
		return event_id;
	}
	
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	@Id
	@Column(name = "instn_id")
	public String getInstn_id() {
		return instn_id;
	}
	
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	@Lob
	@Column(name = "addnl_info")
	public String getAddnl_info() {
		return addnl_info;
	}
	
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	
	public static PRTE getPRTE(PortalSession portalSession,String batch_id , String serial_num ,
			String event_id ,String instn_id ) {
		Criteria criteria = portalSession.getCoreSession().createCriteria(PRTE.class);
		criteria.add(Restrictions.eq("batch_id", batch_id));
		criteria.add(Restrictions.eq("serial_num", serial_num));
		criteria.add(Restrictions.eq("event_id", event_id));
		criteria.add(Restrictions.eq("instn_id", instn_id));
		return (PRTE) criteria.uniqueResult();
	}
	
}

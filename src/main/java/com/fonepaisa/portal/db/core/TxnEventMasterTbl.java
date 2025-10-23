/**
 * 
 */
package com.fonepaisa.portal.db.core;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import com.fonepaisa.portal.common.PortalSession;

/**
 * @author shyam
 *
 */
@Entity
@Table(name = "TRAN_EVENT_MASTER_TBL")
public class TxnEventMasterTbl {
	private static final long serialVersionUID = 8858832923375517335L;
	private String tran_event_id;
	private String payer_chrg_event_id;
	private String payee_chrg_event_id;
	private String tparty_chrg_event_id;
	private String call_back_url;
	private Integer mod_count;
	private String created_by;
	private Date created_at;
	private String last_edited_by;
	private Date last_edited_at;
	
	@Id
	@Column(name = "tran_event_id")
	public String getTran_event_id() {
		return tran_event_id;
	}
	public void setTran_event_id(String tran_event_id) {
		this.tran_event_id = tran_event_id;
	}
	@Column(name = "payer_chrg_event_id")
	public String getPayer_chrg_event_id() {
		return payer_chrg_event_id;
	}
	public void setPayer_chrg_event_id(String payer_chrg_event_id) {
		this.payer_chrg_event_id = payer_chrg_event_id;
	}
	@Column(name = "payee_chrg_event_id")
	public String getPayee_chrg_event_id() {
		return payee_chrg_event_id;
	}
	public void setPayee_chrg_event_id(String payee_chrg_event_id) {
		this.payee_chrg_event_id = payee_chrg_event_id;
	}
	@Column(name = "tparty_chrg_event_id")
	public String getTparty_chrg_event_id() {
		return tparty_chrg_event_id;
	}
	public void setTparty_chrg_event_id(String tparty_chrg_event_id) {
		this.tparty_chrg_event_id = tparty_chrg_event_id;
	}
	@Column(name = "call_back_url")
	public String getCall_back_url() {
		return call_back_url;
	}
	public void setCall_back_url(String call_back_url) {
		this.call_back_url = call_back_url;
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
	public static TxnEventMasterTbl getTxnEventInformaion(PortalSession portalSession,String tran_event_id) {
		Criteria criteria = portalSession.getCoreSession().createCriteria(TxnEventMasterTbl.class);
		criteria.add(Restrictions.eq("tran_event_id", tran_event_id));
		TxnEventMasterTbl temt = (TxnEventMasterTbl) criteria.uniqueResult();
		return temt;
	}
}

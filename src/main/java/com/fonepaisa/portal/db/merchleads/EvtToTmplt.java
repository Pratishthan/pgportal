package com.fonepaisa.portal.db.merchleads;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name = "EVT_TO_TMPLT")
public class EvtToTmplt implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 2810477310735576213L;
	private String merchId;
	private String evtId;
	private String tmpltId;
	private String msgName;
	
	@Id
	@Column(name = "MERCH_ID")
	public String getMerchId() {
		return merchId;
	}
	public void setMerchId(String merchId) {
		this.merchId = merchId;
	}
	@Id
	@Column(name = "EVT_ID")
	public String getEvtId() {
		return evtId;
	}
	public void setEvtId(String evtId) {
		this.evtId = evtId;
	}
	@Column(name = "TMPLT_ID")
	public String getTmpltId() {
		return tmpltId;
	}
	public void setTmpltId(String tmpltId) {
		this.tmpltId = tmpltId;
	}
	@Column(name = "MSG_NAME")
	public String getMsgName() {
		return msgName;
	}
	public void setMsgName(String msgName) {
		this.msgName = msgName;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "EvtToTmplt [merchId=" + merchId + ", evtId=" + evtId
				+ ", tmpltId=" + tmpltId + ", msgName=" + msgName + "]";
	}
}

package com.fonepaisa.portal.dto.process;

import java.io.Serializable;

import com.fonepaisa.portal.dto.ProcessDTO;

public class PgAttemptReconcileDTO extends ProcessDTO implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1942388029126206028L;
	private String pgTxnId;

	public PgAttemptReconcileDTO(){
		super();
		pgTxnId="";
	}
	
	public String getPgTxnId() {
		return pgTxnId;
	}

	public void setPgTxnId(String pgTxnId) {
		this.pgTxnId = pgTxnId;
	}

}

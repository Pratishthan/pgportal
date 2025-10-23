package com.fonepaisa.portal.dto.process;

import com.fonepaisa.portal.dto.ProcessDTO;

public class InvoiceGenerateHashDTO extends ProcessDTO {
	private String instr_id;
	
	//Response parameters
	private String msg_hash;
	private String pg_url;
	private String callback_success;
	private String callback_failure;
	private String merchant_name;
	private String party_id;
	private String party_mobile;
	private String party_email;

	public InvoiceGenerateHashDTO() {
		super();
		instr_id = "";
		msg_hash = "";
		pg_url = "";
		callback_success = "";
		callback_failure = "";
		merchant_name = "";
		party_id = "";
		party_mobile = "";
		party_email = "";
	}

	public String getInstr_id() {
		return instr_id;
	}

	public void setInstr_id(String instr_id) {
		this.instr_id = instr_id;
	}

	public String getMsg_hash() {
		return msg_hash;
	}

	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}

	public String getCallback_success() {
		return callback_success;
	}

	public void setCallback_success(String callback_success) {
		this.callback_success = callback_success;
	}

	public String getCallback_failure() {
		return callback_failure;
	}

	public void setCallback_failure(String callback_failure) {
		this.callback_failure = callback_failure;
	}

	public String getMerchant_name() {
		return merchant_name;
	}

	public void setMerchant_name(String merchant_name) {
		this.merchant_name = merchant_name;
	}

	public String getParty_mobile() {
		return party_mobile;
	}

	public void setParty_mobile(String party_mobile) {
		this.party_mobile = party_mobile;
	}

	public String getParty_email() {
		return party_email;
	}

	public void setParty_email(String party_email) {
		this.party_email = party_email;
	}

	public String getPg_url() {
		return pg_url;
	}

	public void setPg_url(String pg_url) {
		this.pg_url = pg_url;
	}

	public String getParty_id() {
		return party_id;
	}

	public void setParty_id(String party_id) {
		this.party_id = party_id;
	}
}

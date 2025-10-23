package com.fonepaisa.portal.dto.process.invoice;

import java.io.Serializable;

import org.springframework.stereotype.Component;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;

@Component
public class PartyMaintainanceDTO extends FileMaintenanceDTO implements Serializable{
	
	private static final long serialVersionUID = 8224768650312513472L;
	private String merchant_id;
	private PartyVO party_dtls;
	
	public PartyMaintainanceDTO() {
		super();
		merchant_id="";
		party_dtls = new PartyVO();
	}

	public String getMerchant_id() {
		return merchant_id;
	}

	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}

	public PartyVO getParty_dtls() {
		return party_dtls;
	}

	public void setParty_dtls(PartyVO party_dtls) {
		this.party_dtls = party_dtls;
	}
	
}

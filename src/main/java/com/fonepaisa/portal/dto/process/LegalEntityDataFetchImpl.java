package com.fonepaisa.portal.dto.process;


import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.ProcessDTO;

@Component
public class LegalEntityDataFetchImpl extends ProcessDTO{
	private String legal_entity_id;
	private LegalEntityData legal_entity_data;
	public LegalEntityDataFetchImpl(){
		legal_entity_id="";	
		legal_entity_data = new LegalEntityData();
	}
	public String getLegal_entity_id() {
		return legal_entity_id;
	}
	public void setLegal_entity_id(String legal_entity_id) {
		this.legal_entity_id = legal_entity_id;
	}
	public LegalEntityData getLegal_entity_data() {
		return legal_entity_data;
	}
	public void setLegal_entity_data(LegalEntityData legal_entity_data) {
		this.legal_entity_data = legal_entity_data;
	}
	

}

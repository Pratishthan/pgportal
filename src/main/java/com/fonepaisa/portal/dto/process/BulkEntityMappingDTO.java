package com.fonepaisa.portal.dto.process;

import java.util.ArrayList;

import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.common.EntityMappingData;

public class BulkEntityMappingDTO extends BatchProcessDTO{
	
	private String module;
	private ArrayList<EntityMappingData> requests;

	public BulkEntityMappingDTO(){
		super();
		this.module = "";
		this.requests=new ArrayList<EntityMappingData>();
	}

	public String getModule() {
		return module;
	}

	public void setModule(String module) {
		this.module = module;
	}

	public ArrayList<EntityMappingData> getRequests() {
		return requests;
	}

	public void setRequests(ArrayList<EntityMappingData> requests) {
		this.requests = requests;
	}


	
}

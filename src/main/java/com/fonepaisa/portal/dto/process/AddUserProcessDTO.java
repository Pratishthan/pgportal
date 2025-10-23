package com.fonepaisa.portal.dto.process;


import com.fonepaisa.portal.dto.ProcessDTO;

public class AddUserProcessDTO extends ProcessDTO {
	private AddUserVO user_data;
	public AddUserProcessDTO(){
		user_data = new AddUserVO();	
	}

	public AddUserVO getUser_data() {
		return user_data;
	}
	public void setUser_data(AddUserVO user_data) {
		this.user_data = user_data;
	}

	
}

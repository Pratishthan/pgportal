package com.fonepaisa.fpportal.message;

import com.fonepaisa.fpportal.vo.ApiMessageVO;

public class ApiMessage {
	public ApiMessageVO getAPIJSONMessage(String name) {
		ApiMessageVO apiMessageVO = new ApiMessageVO();
		apiMessageVO.setInstn_id("TARNEA");
		apiMessageVO.setDevice_type("7");
		return apiMessageVO;
	}
}

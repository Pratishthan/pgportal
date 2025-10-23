package com.fonepaisa.portal.dto.common;

import java.math.BigDecimal;

import org.json.simple.JSONArray;

import com.fonepaisa.portal.common.CommonUtil;

public class Summary {

	private BigDecimal sum;
	private int        count;
	private JSONArray json_arr;
	public Summary() {
		sum  = CommonUtil.initAmount();
		count = 0;
		json_arr = new JSONArray();
	}

	public BigDecimal getSum() {
		return sum;
	}

	public void setSum(BigDecimal sum) {
		this.sum = sum;
	}

	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

	public JSONArray getJson_arr() {
		return json_arr;
	}

	public void setJson_arr(JSONArray json_arr) {
		this.json_arr = json_arr;
	}
	
	
	
	
}

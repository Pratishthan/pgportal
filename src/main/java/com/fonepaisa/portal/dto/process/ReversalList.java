package com.fonepaisa.portal.dto.process;


	public class ReversalList{
		
		private String rev_pay_ref;
		private String pay_ref;
		private String resp_code;
		private String resp_msg;
		private String action;
		public String getRev_pay_ref() {
			return rev_pay_ref;
		}
		public void setRev_pay_ref(String rev_pay_ref) {
			this.rev_pay_ref = rev_pay_ref;
		}
		public String getResp_code() {
			return resp_code;
		}
		public void setResp_code(String resp_code) {
			this.resp_code = resp_code;
		}
		public String getResp_msg() {
			return resp_msg;
		}
		public void setResp_msg(String resp_msg) {
			this.resp_msg = resp_msg;
		}
		public String getAction() {
			return action;
		}
		public void setAction(String action) {
			this.action = action;
		}
		public String getPay_ref() {
			return pay_ref;
		}
		public void setPay_ref(String pay_ref) {
			this.pay_ref = pay_ref;
		}
		
	}


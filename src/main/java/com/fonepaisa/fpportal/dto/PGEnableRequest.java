package com.fonepaisa.fpportal.dto;

public class PGEnableRequest {
		private String pg_id;
		private Integer priority;
		private String resp_code;
		private String resp_msg;
		private String merchant_id;
		public String getPg_id() {
			return pg_id;
		}
		public void setPg_id(String pg_id) {
			this.pg_id = pg_id;
		}
		public Integer getPriority() {
			return priority;
		}
		public void setPriority(Integer priority) {
			this.priority = priority;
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
		public String getMerchant_id() {
			return merchant_id;
		}
		public void setMerchant_id(String merchant_id) {
			this.merchant_id = merchant_id;
		}
		/* (non-Javadoc)
		 * @see java.lang.Object#toString()
		 */
		@Override
		public String toString() {
			return "PGEnableRequest [pg_id=" + pg_id + ", priority=" + priority
					+ ", resp_code=" + resp_code + ", resp_msg=" + resp_msg
					+ ", merchant_id=" + merchant_id + "]";
		}
		
}

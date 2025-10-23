package com.fonepaisa.fpportal.vo;

public class ASDConfirmPaymentVO {
		private String id;
		private String merchant_id;
		private String amount;
		private String merchant_display;
		private String invoice;
		private String payment_reference;
		private String status;
		private String addnl_detail;
		private String error;
		private String error_msg;
		private String payment_detail;
		private String payment_type;
		private String sign;
		public String getId() {
			return id;
		}
		public void setId(String id) {
			this.id = id;
		}
		public String getMerchant_id() {
			return merchant_id;
		}
		public void setMerchant_id(String merchant_id) {
			this.merchant_id = merchant_id;
		}
		public String getAmount() {
			return amount;
		}
		public void setAmount(String amount) {
			this.amount = amount;
		}
		public String getMerchant_display() {
			return merchant_display;
		}
		public void setMerchant_display(String merchant_display) {
			this.merchant_display = merchant_display;
		}
		public String getInvoice() {
			return invoice;
		}
		public void setInvoice(String invoice) {
			this.invoice = invoice;
		}
		public String getPayment_reference() {
			return payment_reference;
		}
		public void setPayment_reference(String payment_reference) {
			this.payment_reference = payment_reference;
		}
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public String getAddnl_detail() {
			return addnl_detail;
		}
		public void setAddnl_detail(String addnl_detail) {
			this.addnl_detail = addnl_detail;
		}
		public String getError() {
			return error;
		}
		public void setError(String error) {
			this.error = error;
		}
		public String getError_msg() {
			return error_msg;
		}
		public void setError_msg(String error_msg) {
			this.error_msg = error_msg;
		}
		public String getPayment_detail() {
			return payment_detail;
		}
		public void setPayment_detail(String payment_detail) {
			this.payment_detail = payment_detail;
		}
		public String getPayment_type() {
			return payment_type;
		}
		public void setPayment_type(String payment_type) {
			this.payment_type = payment_type;
		}
		public String getSign() {
			return sign;
		}
		public void setSign(String sign) {
			this.sign = sign;
		}
		
		@Override
		public String toString() {
			return "ASDConfirmPaymentVO [id=" + id + ", merchant_id=" + merchant_id
					+ ", amount=" + amount + ", merchant_display=" + merchant_display
					+ ", invoice=" + invoice + ", payment_reference="
					+ payment_reference + ", status=" + status + ", addnl_detail="
					+ addnl_detail + ", error=" + error + ", error_msg=" + error_msg
					+ ", sign=" + sign + "]";
		}
		

}

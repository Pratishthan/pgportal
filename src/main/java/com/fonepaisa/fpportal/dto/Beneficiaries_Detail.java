package com.fonepaisa.fpportal.dto;
	public class Beneficiaries_Detail{
		private String beneficiary_id;
		private String beneficiary_name;
		private String payment_reference;
		private String merchant_id;
		private Double amount;
		public String getBeneficiary_id() {
			return beneficiary_id;
		}
		public void setBeneficiary_id(String beneficiary_id) {
			this.beneficiary_id = beneficiary_id;
		}
		public String getBeneficiary_name() {
			return beneficiary_name;
		}
		public void setBeneficiary_name(String beneficiary_name) {
			this.beneficiary_name = beneficiary_name;
		}
		public Double getAmount() {
			return amount;
		}
		public void setAmount(Double amount) {
			this.amount = amount;
		}
		public String getPayment_reference() {
			return payment_reference;
		}
		public void setPayment_reference(String payment_reference) {
			this.payment_reference = payment_reference;
		}
		
		public String getMerchant_id() {
			return merchant_id;
		}
		public void setMerchant_id(String merchant_id) {
			this.merchant_id = merchant_id;
		}
		@Override
		public String toString() {
			return "Beneficiaries_Detail [beneficiary_id=" + beneficiary_id
					+ ", beneficiary_name=" + beneficiary_name
					+ ", payment_reference=" + payment_reference
					+ ", merchant_id=" + merchant_id + ", amount=" + amount
					+ "]";
		}
		
		
	}
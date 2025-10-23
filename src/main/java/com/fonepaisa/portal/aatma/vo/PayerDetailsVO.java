package com.fonepaisa.portal.aatma.vo;


public class PayerDetailsVO {
	private String instnId;
	private String virtualAddress;
	private String mobileNo;
	private String email;
	private String addressType;
	private String address;
	private String bankId;
	private String consumerId;
	private String fmtConsumerId;
	private String nickName;
	private String bankAcct;
	private String pgId;
	private String pgReference;
	private double amt;
	private double bal;
	private double revAmt;
	private double revdAmt;
	private double fee;
	private double tran_amt;
	private String crncy;
	private char status='\0';
	private String authType_1;
	private String authDetails_1;
	private String authType_2;
	private String authDetails_2;
	private String authType_3;
	private String authDetail_3;
	private String payment_date;
	private String notify;
	private String addnlInfo;
	
	public PayerDetailsVO(){
		instnId="";
		virtualAddress="";
		mobileNo="";
		email="";
		addressType="";
		address="";
		bankId="";
		consumerId="";
		fmtConsumerId="";
		nickName="";
		bankAcct="";
		pgId="";
		pgReference="";
		amt=0.0;
		bal=0.0;
		revAmt=0.0;
		revdAmt=0.0;
		fee=0.0;
		tran_amt=0.0;
		crncy="";
		status='\0';
		authType_1="";
		authDetails_1="";
		authType_2="";
		authDetails_2="";
		authType_3="";
		authDetail_3="";
		payment_date="";
		notify="";
		addnlInfo="";
	
	}
	public String getInstnId() {
		return instnId;
	}
	public void setInstnId(String instnId) {
		this.instnId = instnId;
	}
	public String getVirtualAddress() {
		return virtualAddress;
	}
	public void setVirtualAddress(String virtualAddress) {
		this.virtualAddress = virtualAddress;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getAddressType() {
		return addressType;
	}
	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getBankId() {
		return bankId;
	}
	public void setBankId(String bankId) {
		this.bankId = bankId;
	}
	public String getConsumerId() {
		return consumerId;
	}
	public void setConsumerId(String consumerId) {
		this.consumerId = consumerId;
	}
	public String getFmtConsumerId() {
		return fmtConsumerId;
	}
	public void setFmtConsumerId(String fmtConsumerId) {
		this.fmtConsumerId = fmtConsumerId;
	}
	public String getNickName() {
		return nickName;
	}
	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
	public String getBankAcct() {
		return bankAcct;
	}
	public void setBankAcct(String bankAcct) {
		this.bankAcct = bankAcct;
	}
	public String getPgId() {
		return pgId;
	}
	public void setPgId(String pgId) {
		this.pgId = pgId;
	}
	public String getPgReference() {
		return pgReference;
	}
	public void setPgReference(String pgReference) {
		this.pgReference = pgReference;
	}
	public double getAmt() {
		return amt;
	}
	public void setAmt(double amt) {
		this.amt = amt;
	}
	public double getBal() {
		return bal;
	}
	public void setBal(double bal) {
		this.bal = bal;
	}
	public String getCrncy() {
		return crncy;
	}
	public void setCrncy(String crncy) {
		this.crncy = crncy;
	}
	public char getStatus() {
		return status;
	}
	public void setStatus(char status) {
		this.status = status;
	}
	public String getAuthType_1() {
		return authType_1;
	}
	public void setAuthType_1(String authType_1) {
		this.authType_1 = authType_1;
	}
	
	public String getAuthDetails_1() {
		return authDetails_1;
	}
	public void setAuthDetails_1(String authDetails_1) {
		this.authDetails_1 = authDetails_1;
	}
	public String getAuthDetails_2() {
		return authDetails_2;
	}
	public void setAuthDetails_2(String authDetails_2) {
		this.authDetails_2 = authDetails_2;
	}
	public String getAuthType_2() {
		return authType_2;
	}
	public void setAuthType_2(String authType_2) {
		this.authType_2 = authType_2;
	}
	public String getAuthType_3() {
		return authType_3;
	}
	public void setAuthType_3(String authType_3) {
		this.authType_3 = authType_3;
	}
	public String getAuthDetail_3() {
		return authDetail_3;
	}
	public void setAuthDetail_3(String authDetail_3) {
		this.authDetail_3 = authDetail_3;
	}
	public double getRevAmt() {
		return revAmt;
	}
	public void setRevAmt(double revAmt) {
		this.revAmt = revAmt;
	}
	public double getRevdAmt() {
		return revdAmt;
	}
	public void setRevdAmt(double revdAmt) {
		this.revdAmt = revdAmt;
	}
	public String getPayment_date() {
		return payment_date;
	}
	public void setPayment_date(String payment_date) {
		this.payment_date = payment_date;
	}
	public String getNotify() {
		return notify;
	}
	public void setNotify(String notify) {
		this.notify = notify;
	}
	public String getAddnlInfo() {
		return addnlInfo;
	}
	public void setAddnlInfo(String addnlInfo) {
		this.addnlInfo = addnlInfo;
	}
	public double getFee() {
		return fee;
	}
	public void setFee(double fee) {
		this.fee = fee;
	}
	public double getTran_amt() {
		return tran_amt;
	}
	public void setTran_amt(double tran_amt) {
		this.tran_amt = tran_amt;
	}
	@Override
	public String toString() {
		return "PayerDetailsVO [instnId=" + instnId + ", virtualAddress="
				+ virtualAddress + ", mobileNo=" + mobileNo + ", email="
				+ email + ", addressType=" + addressType + ", address="
				+ address + ", bankId=" + bankId + ", consumerId=" + consumerId
				+ ", fmtConsumerId=" + fmtConsumerId + ", nickName=" + nickName
				+ ", bankAcct=" + bankAcct + ", pgId=" + pgId
				+ ", pgReference=" + pgReference + ", amt=" + amt + ", bal="
				+ bal + ", revAmt=" + revAmt + ", revdAmt=" + revdAmt
				+ ", fee=" + fee + ", tran_amt=" + tran_amt + ", crncy="
				+ crncy + ", status=" + status + ", authType_1=" + authType_1
				+ ", authDetails_1=" + authDetails_1 + ", authType_2="
				+ authType_2 + ", authDetails_2=" + authDetails_2
				+ ", authType_3=" + authType_3 + ", authDetail_3="
				+ authDetail_3 + ", payment_date=" + payment_date + ", notify="
				+ notify + ", addnlInfo=" + addnlInfo + "]";
	}
	
}

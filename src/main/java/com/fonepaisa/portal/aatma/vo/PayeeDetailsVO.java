package com.fonepaisa.portal.aatma.vo;

public class PayeeDetailsVO {
	private String instnId="";
	private String virtualAddress="";
	private String mobileNo="";
	private String email="";
	private String addressType="";
	private String address="";
	private String bankId="";
	private String consumerId="";
	private String fmtConsumerId="";
	private String nickName="";
	private String bankAcct="";
	private String pgId="";
	private String pgReference="";
	private double amt=0.0;
	private double revAmt=0.0;
	private double revdAmt=0.0;
	private double bal=0.0;
	private String crncy="";
	private char status='\0';
	private String notify;
	private String addnl_info;
	
	public PayeeDetailsVO(){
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
		revAmt=0.0;
		revdAmt=0.0;
		bal=0.0;
		crncy="";
		status='\0';
		notify="";
		addnl_info="";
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
	public String getAddressType() {
		return addressType;
	}
	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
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
	public String getNotify() {
		return notify;
	}
	public void setNotify(String notify) {
		this.notify = notify;
	}
	
	public String getAddnl_info() {
		return addnl_info;
	}
	public void setAddnl_info(String addnl_info) {
		this.addnl_info = addnl_info;
	}
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "PayeeDetailsVO [instnId=" + instnId + ", virtualAddress="
				+ virtualAddress + ", mobileNo=" + mobileNo + ", email="
				+ email + ", addressType=" + addressType + ", address="
				+ address + ", bankId=" + bankId + ", consumerId=" + consumerId
				+ ", fmtConsumerId=" + fmtConsumerId + ", nickName=" + nickName
				+ ", bankAcct=" + bankAcct + ", pgId=" + pgId
				+ ", pgReference=" + pgReference + ", amt=" + amt + ", revAmt="
				+ revAmt + ", revdAmt=" + revdAmt + ", bal=" + bal + ", crncy="
				+ crncy + ", status=" + status + ", notify=" + notify
				+ ", addnl_info=" + addnl_info + "]";
	}
	
	
}

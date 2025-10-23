package com.fonepaisa.fpportal.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Blob;

@Entity
@Table(name = "PAYMENT_MERCHANT_TABLE")
public class PMET {
	private String Payment_Reference;
	private String Payment_Date;
	private String  Original_Reference;
	private String  Merchant_Id;
	private String  User_Id;
	private String  Dev_Id;
	private String  Invoice_Id;
	private Character Dr_Cr_Ind;
	private double Invoice_Amt;
	private double Merchant_Payout_Amt;
	private String Instn_Id;
	private String Consumer_Id;
	private String Remarks;
	private String Tdr;
	private String Tax_amt;
	private Blob Addnl_Info;
	private String Escrow_Bank_Acct;
	private String Oper_Acct_Dtl;
	private Character Payout_Flg;
	private String Payout_Date;
	private String Payout_Done_Date;
	private String Payout_Reference;
	private String Store_Id;
	private int Mod_Count;
	private String  Created_By;
	private String Created_At;
	private String  Last_Edited_By;
	private String  Last_Edited_At;

	
	@Id
	@Column(name = "PAYMENT_REFERENCE")
	public String getPayment_Reference() {
		return Payment_Reference;
	}
	public void setPayment_Reference(String payment_Reference) {
		Payment_Reference = payment_Reference;
	}
	
	@Column(name = "PAYMENT_DATE")
	public String getPayment_Date() {
		return Payment_Date;
	}
	public void setPayment_Date(String payment_Date) {
		Payment_Date = payment_Date;
	}
	
	@Column(name = "ORIGINAL_REFERENCE")
	public String getOriginal_Reference() {
		return Original_Reference;
	}
	public void setOriginal_Reference(String original_Reference) {
		Original_Reference = original_Reference;
	}
	
	@Column(name = "MERCHANT_ID")
	public String getMerchant_Id() {
		return Merchant_Id;
	}
	public void setMerchant_Id(String merchant_Id) {
		Merchant_Id = merchant_Id;
	}
	
	@Column(name = "USER_ID")
	public String getUser_Id() {
		return User_Id;
	}
	public void setUser_Id(String user_Id) {
		User_Id = user_Id;
	}
	
	@Column(name = "DEV_ID")
	public String getDev_Id() {
		return Dev_Id;
	}
	public void setDev_Id(String dev_Id) {
		Dev_Id = dev_Id;
	}
	
	@Column(name = "INVOICE_ID")
	public String getInvoice_Id() {
		return Invoice_Id;
	}
	public void setInvoice_Id(String invoice_Id) {
		Invoice_Id = invoice_Id;
	}

	@Column(name = "DR_CR_IND")
	public Character getDr_Cr_Ind() {
		return Dr_Cr_Ind;
	}
	public void setDr_Cr_Ind(Character dr_Cr_Ind) {
		Dr_Cr_Ind = dr_Cr_Ind;
	}
	
	@Column(name = "INVOICE_AMT")
	public double getInvoice_Amt() {
		return Invoice_Amt;
	}
	public void setInvoice_Amt(double invoice_Amt) {
		Invoice_Amt = invoice_Amt;
	}
	
	@Column(name = "MERCHANT_PAYOUT_AMT")
	public double getMerchant_Payout_Amt() {
		return Merchant_Payout_Amt;
	}
	public void setMerchant_Payout_Amt(double merchant_Payout_Amt) {
		Merchant_Payout_Amt = merchant_Payout_Amt;
	}
	
	@Column(name = "INSTN_ID")
	public String getInstn_Id() {
		return Instn_Id;
	}
	public void setInstn_Id(String instn_Id) {
		Instn_Id = instn_Id;
	}
	
	@Column(name = "CONSUMER_ID")
	public String getConsumer_Id() {
		return Consumer_Id;
	}
	public void setConsumer_Id(String consumer_Id) {
		Consumer_Id = consumer_Id;
	}
	
	@Column(name = "REMARKS")
	public String getRemarks() {
		return Remarks;
	}
	public void setRemarks(String remarks) {
		Remarks = remarks;
	}
	
	public Blob getAddnl_Info() {
		return Addnl_Info;
	}
	public void setAddnl_Info(Blob addnl_Info) {
		Addnl_Info = addnl_Info;
	}

	
	/*@Column(name = "ADDNL_INFO")
	public String getAddnl_Info() {
		return Addnl_Info;
	}
	public void setAddnl_Info(String addnl_Info) {
		Addnl_Info = addnl_Info;
	}*/
	
	@Column(name = "TDR") 
	public String getTdr() {
		return Tdr;
	}
	public void setTdr(String tdr) {
		Tdr = tdr;
	}
	@Column(name = "TAX_AMT") 
	public String getTax_amt() {
		return Tax_amt;
	}
	public void setTax_amt(String tax_amt) {
		Tax_amt = tax_amt;
	}
	@Column(name = "ESCROW_BANK_ACCT")
	public String getEscrow_Bank_Acct() {
		return Escrow_Bank_Acct;
	}
	public void setEscrow_Bank_Acct(String escrow_Bank_Acct) {
		Escrow_Bank_Acct = escrow_Bank_Acct;
	}
	
	@Column(name = "OPER_ACCT_DTL")
	public String getOper_Acct_Dtl() {
		return Oper_Acct_Dtl;
	}
	public void setOper_Acct_Dtl(String oper_Acct_Dtl) {
		Oper_Acct_Dtl = oper_Acct_Dtl;
	}
	
	@Column(name = "PAYOUT_FLG")
	public Character getPayout_Flg() {
		return Payout_Flg;
	}
	public void setPayout_Flg(Character payout_Flg) {
		Payout_Flg = payout_Flg;
	}
	
	@Column(name = "PAYOUT_DATE")
	public String getPayout_Date() {
		return Payout_Date;
	}
	public void setPayout_Date(String payout_Date) {
		Payout_Date = payout_Date;
	}
	
	
	@Column(name = "PAYOUT_DONE_DATE")
	public String getPayout_Done_Date() {
		return Payout_Done_Date;
	}
	public void setPayout_Done_Date(String payout_Done_Date) {
		Payout_Done_Date = payout_Done_Date;
	}
	
	@Column(name = "PAYOUT_REFERENCE")
	public String getPayout_Reference() {
		return Payout_Reference;
	}
	public void setPayout_Reference(String payout_Reference) {
		Payout_Reference = payout_Reference;
	}
	
	@Column(name = "STORE_ID")
	public String getStore_Id() {
		return Store_Id;
	}
	public void setStore_Id(String store_Id) {
		Store_Id = store_Id;
	}
	
	@Column(name = "MOD_COUNT")
	public int getMod_Count() {
		return Mod_Count;
	}
	public void setMod_Count(int mod_Count) {
		Mod_Count = mod_Count;
	}

	@Column(name = "CREATED_BY")
	public String getCreated_By() {
		return Created_By;
	}
	public void setCreated_By(String created_By) {
		Created_By = created_By;
	}
	
	@Column(name = "CREATED_AT")
	public String getCreated_At() {
		return Created_At;
	}
	public void setCreated_At(String created_At) {
		Created_At = created_At;
	}
	
	@Column(name = "LAST_EDITED_BY")
	public String getLast_Edited_By() {
		return Last_Edited_By;
	}
	public void setLast_Edited_By(String last_Edited_By) {
		Last_Edited_By = last_Edited_By;
	}
	
	@Column(name = "LAST_EDITED_AT")
	public String getLast_Edited_At() {
		return Last_Edited_At;
	}
	public void setLast_Edited_At(String last_Edited_At) {
		Last_Edited_At = last_Edited_At;
	}
	@Override
	public String toString() {
		return "PMET [Payment_Reference=" + Payment_Reference
				+ ", Payment_Date=" + Payment_Date + ", Original_Reference="
				+ Original_Reference + ", Merchant_Id=" + Merchant_Id
				+ ", User_Id=" + User_Id + ", Dev_Id=" + Dev_Id
				+ ", Invoice_Id=" + Invoice_Id + ", Dr_Cr_Ind=" + Dr_Cr_Ind
				+ ", Invoice_Amt=" + Invoice_Amt + ", Merchant_Payout_Amt="
				+ Merchant_Payout_Amt + ", Instn_Id=" + Instn_Id
				+ ", Consumer_Id=" + Consumer_Id + ", Remarks=" + Remarks
				+ ", Tdr=" + Tdr + ", Tax_amt=" + Tax_amt + ", Addnl_Info="
				+ Addnl_Info + ", Escrow_Bank_Acct=" + Escrow_Bank_Acct
				+ ", Oper_Acct_Dtl=" + Oper_Acct_Dtl + ", Payout_Flg="
				+ Payout_Flg + ", Payout_Date=" + Payout_Date
				+ ", Payout_Done_Date=" + Payout_Done_Date
				+ ", Payout_Reference=" + Payout_Reference + ", Store_Id="
				+ Store_Id + ", Mod_Count=" + Mod_Count + ", Created_By="
				+ Created_By + ", Created_At=" + Created_At
				+ ", Last_Edited_By=" + Last_Edited_By + ", Last_Edited_At="
				+ Last_Edited_At + "]";
	}
	
}

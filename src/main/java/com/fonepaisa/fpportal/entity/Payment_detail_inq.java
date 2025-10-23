package com.fonepaisa.fpportal.entity;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name="PAYOUT_DTL_INQ")
public class Payment_detail_inq {
	private String PAYMENT_REFERENCE;
	private String MERCHANT_ID;
	private String NAME;
	private String INVOICE_ID;
	private String ORIGINAL_REFERENCE;
	private String ADDRESS_TYPE;
	private String PG_TXN_ID;
	private String PG_ID;
	private String PG_PAYMENT_REFERENCE;
	private String PAYOUT_DATE;
	private String SOF_DTLS;
	private String CONSUMER_ID;
	private String REMARKS;
	private String ESCROW_BANK_ACCT;
	private String PAYOUT_REFERENCE;
	private String STORE_ID;
	private String CREATED_BY;
	private String CREATED_AT;
	private String LAST_EDITED_BY;
	private String LAST_EDITED_AT;
	private String CALC_SRC;
	private Character DR_CR_IND;                 
	private Character TRANSACTION_STATUS;        
	private Character NODAL_OR_VIRTUAL;          
	private Character PAYOUT_FLG;    
	private double INVOICE_AMT;                     
	private double TDR;
	private double TAX_AMT;
	private double TOTAL_FEE_AMT;
	private double MERCHANT_PAYOUT_AMT;             
	private double SOF_COUNT;
	private Date PAYMENT_DATE;
	private Date PAYOUT_DONE_DATE;
	private String checksum;
	private String customer_ref;
	private String display_number;
	private String event_id;
	@Transient
	public String getChecksum() {
		return checksum;
	}
	public void setChecksum(String checksum) {
		this.checksum = checksum;
	}
    @Id
	@Column(name = "PAYMENT_REFERENCE")
	public String getPAYMENT_REFERENCE() {
		return PAYMENT_REFERENCE;
	}
	public void setPAYMENT_REFERENCE(String pAYMENT_REFERENCE) {
		PAYMENT_REFERENCE = pAYMENT_REFERENCE;
	}
	
	@Column(name = "MERCHANT_ID")
	public String getMERCHANT_ID() {
		return MERCHANT_ID;
	}
	public void setMERCHANT_ID(String mERCHANT_ID) {
		MERCHANT_ID = mERCHANT_ID;
	}
	
	@Column(name = "NAME")
	public String getNAME() {
		return NAME;
	}
	public void setNAME(String nAME) {
		NAME = nAME;
	}
	
	@Column(name = "PAYMENT_DATE")
	public Date getPAYMENT_DATE() {
		return PAYMENT_DATE;
	}
	public void setPAYMENT_DATE(Date pAYMENT_DATE) {
		PAYMENT_DATE = pAYMENT_DATE;
	}
	
	@Column(name = "INVOICE_ID")
	public String getINVOICE_ID() {
		return INVOICE_ID;
	}
	public void setINVOICE_ID(String iNVOICE_ID) {
		INVOICE_ID = iNVOICE_ID;
	}
	
	@Column(name = "ORIGINAL_REFERENCE")
	public String getORIGINAL_REFERENCE() {
		return ORIGINAL_REFERENCE;
	}
	public void setORIGINAL_REFERENCE(String oRIGINAL_REFERENCE) {
		ORIGINAL_REFERENCE = oRIGINAL_REFERENCE;
	}
	
	@Column(name = "ADDRESS_TYPE")
	public String getADDRESS_TYPE() {
		return ADDRESS_TYPE;
	}
	public void setADDRESS_TYPE(String aDDRESS_TYPE) {
		ADDRESS_TYPE = aDDRESS_TYPE;
	}
	
	@Column(name = "PG_TXN_ID")
	public String getPG_TXN_ID() {
		return PG_TXN_ID;
	}
	public void setPG_TXN_ID(String pG_TXN_ID) {
		PG_TXN_ID = pG_TXN_ID;
	}
	
	@Column(name = "PG_ID")
	public String getPG_ID() {
		return PG_ID;
	}
	public void setPG_ID(String pG_ID) {
		PG_ID = pG_ID;
	}
	
	@Column(name = "PG_PAYMENT_REFERENCE")
	public String getPG_PAYMENT_REFERENCE() {
		return PG_PAYMENT_REFERENCE;
	}
	public void setPG_PAYMENT_REFERENCE(String pG_PAYMENT_REFERENCE) {
		PG_PAYMENT_REFERENCE = pG_PAYMENT_REFERENCE;
	}
	
	@Column(name = "PAYOUT_DATE")
	public String getPAYOUT_DATE() {
		return PAYOUT_DATE;
	}
	public void setPAYOUT_DATE(String pAYOUT_DATE) {
		PAYOUT_DATE = pAYOUT_DATE;
	}
	
	@Column(name = "SOF_DTLS")
	public String getSOF_DTLS() {
		return SOF_DTLS;
	}
	public void setSOF_DTLS(String sOF_DTLS) {
		SOF_DTLS = sOF_DTLS;
	}
	
	@Column(name = "CONSUMER_ID")
	public String getCONSUMER_ID() {
		return CONSUMER_ID;
	}
	public void setCONSUMER_ID(String cONSUMER_ID) {
		CONSUMER_ID = cONSUMER_ID;
	}
	
	@Column(name = "REMARKS")
	public String getREMARKS() {
		return REMARKS;
	}
	public void setREMARKS(String rEMARKS) {
		REMARKS = rEMARKS;
	}
	
	@Column(name = "ESCROW_BANK_ACCT")
	public String getESCROW_BANK_ACCT() {
		return ESCROW_BANK_ACCT;
	}
	public void setESCROW_BANK_ACCT(String eSCROW_BANK_ACCT) {
		ESCROW_BANK_ACCT = eSCROW_BANK_ACCT;
	}
	
	@Column(name = "PAYOUT_DONE_DATE")
	public Date getPAYOUT_DONE_DATE() {
		return PAYOUT_DONE_DATE;
	}
	public void setPAYOUT_DONE_DATE(Date pAYOUT_DONE_DATE) {
		PAYOUT_DONE_DATE = pAYOUT_DONE_DATE;
	}
	
	@Column(name = "PAYOUT_REFERENCE")
	public String getPAYOUT_REFERENCE() {
		return PAYOUT_REFERENCE;
	}
	public void setPAYOUT_REFERENCE(String pAYOUT_REFERENCE) {
		PAYOUT_REFERENCE = pAYOUT_REFERENCE;
	}
	
	@Column(name = "STORE_ID")
	public String getSTORE_ID() {
		return STORE_ID;
	}
	public void setSTORE_ID(String sTORE_ID) {
		STORE_ID = sTORE_ID;
	}
	
	@Column(name = "CREATED_BY")
	public String getCREATED_BY() {
		return CREATED_BY;
	}
	public void setCREATED_BY(String cREATED_BY) {
		CREATED_BY = cREATED_BY;
	}
	
	@Column(name = "CREATED_AT")
	public String getCREATED_AT() {
		return CREATED_AT;
	}
	public void setCREATED_AT(String cREATED_AT) {
		CREATED_AT = cREATED_AT;
	}
	
	@Column(name = "LAST_EDITED_BY")
	public String getLAST_EDITED_BY() {
		return LAST_EDITED_BY;
	}
	public void setLAST_EDITED_BY(String lAST_EDITED_BY) {
		LAST_EDITED_BY = lAST_EDITED_BY;
	}
	
	@Column(name = "LAST_EDITED_AT")
	public String getLAST_EDITED_AT() {
		return LAST_EDITED_AT;
	}
	public void setLAST_EDITED_AT(String lAST_EDITED_AT) {
		LAST_EDITED_AT = lAST_EDITED_AT;
	}
	
	@Column(name = "DR_CR_IND")
	public Character getDR_CR_IND() {
		return DR_CR_IND;
	}
	public void setDR_CR_IND(Character dR_CR_IND) {
		DR_CR_IND = dR_CR_IND;
	}
	
	@Column(name = "TRANSACTION_STATUS")
	public Character getTRANSACTION_STATUS() {
		return TRANSACTION_STATUS;
	}
	public void setTRANSACTION_STATUS(Character tRANSACTION_STATUS) {
		TRANSACTION_STATUS = tRANSACTION_STATUS;
	}
	
	@Column(name = "NODAL_OR_VIRTUAL")
	public Character getNODAL_OR_VIRTUAL() {
		return NODAL_OR_VIRTUAL;
	}
	public void setNODAL_OR_VIRTUAL(Character nODAL_OR_VIRTUAL) {
		NODAL_OR_VIRTUAL = nODAL_OR_VIRTUAL;
	}
	
	@Column(name = "PAYOUT_FLG")
	public Character getPAYOUT_FLG() {
		return PAYOUT_FLG;
	}
	public void setPAYOUT_FLG(Character pAYOUT_FLG) {
		PAYOUT_FLG = pAYOUT_FLG;
	}
	
	@Column(name = "INVOICE_AMT")
	public double getINVOICE_AMT() {
		return INVOICE_AMT;
	}
	public void setINVOICE_AMT(double iNVOICE_AMT) {
		INVOICE_AMT = iNVOICE_AMT;
	}
	
	@Column(name = "TDR")
	public double getTDR() {
		return TDR;
	}
	public void setTDR(double tDR) {
		TDR = tDR;
	}
	
	@Column(name = "TAX_AMT")
	public double getTAX_AMT() {
		return TAX_AMT;
	}
	public void setTAX_AMT(double tAX_AMT) {
		TAX_AMT = tAX_AMT;
	}
	
	@Column(name = "TOTAL_FEE_AMT") 
	public double getTOTAL_FEE_AMT() {
		return TOTAL_FEE_AMT;
	}
	public void setTOTAL_FEE_AMT(double tOTAL_FEE_AMT) {
		TOTAL_FEE_AMT = tOTAL_FEE_AMT;
	}
	@Column(name = "MERCHANT_PAYOUT_AMT")
	public double getMERCHANT_PAYOUT_AMT() {
		return MERCHANT_PAYOUT_AMT;
	}
	public void setMERCHANT_PAYOUT_AMT(double mERCHANT_PAYOUT_AMT) {
		MERCHANT_PAYOUT_AMT = mERCHANT_PAYOUT_AMT;
	}
	
	@Column(name = "SOF_COUNT")
	public double getSOF_COUNT() {
		return SOF_COUNT;
	}
	public void setSOF_COUNT(double sOF_COUNT) {
		SOF_COUNT = sOF_COUNT;
	}
	
	@Column(name = "CALC_SRC")
	public String getCALC_SRC() {
		return CALC_SRC;
	}
	public void setCALC_SRC(String cALC_SRC) {
		CALC_SRC = cALC_SRC;
	}
	@Column(name = "CUSTOMER_REF")
	public String getCustomer_ref() {
		return customer_ref;
	}
	public void setCustomer_ref(String customer_ref) {
		this.customer_ref = customer_ref;
	}
	@Column(name = "EVENT_ID")
	public String getEvent_id() {
		return event_id;
	}
	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}
	@Column(name = "DISP_NAME")
	public String getDisplay_number() {
		return display_number;
	}
	public void setDisplay_number(String display_number) {
		this.display_number = display_number;
	}
	
}

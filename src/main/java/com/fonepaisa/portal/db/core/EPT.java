package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.core.EPT;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;

@Entity
@Table (name="EPG_PAYEMENT_TABLE")
public class EPT extends BatchProcessRecordDTO implements Serializable, UploadRequestHandlerInterface { 
	Logger logger = Logger.getLogger(EPT.class);

	private static final long serialVersionUID = 1L;
	private String  pg_txn_id;
	private String  epg_payment_reference;
	private Character dr_cr_ind;
	private String  request_id;
	private Date  transaction_date;
	private double transaction_amt;
	private double tdr_amt;
	private double service_tax_amt;
	private double settlement_amt;
	private Date settlement_date;
	private String transaction_status;
	private String epg_response;
	private Character fp_status;
	private String payment_type;
	private String address;
	private String issuing_bank;
	private String bin_country;
	private String epg_id;
	private double fp_tdr_amt;
	private double fp_service_tax_amt;
	private int Mod_Count;
	private String  Created_By;
	private Date Created_At;
	private String  Last_Edited_By;
	private Date  Last_Edited_At;
	private String  transaction_date_str;
	private String settlement_date_str;
	private String  addnl_info1;
	private String  addnl_info2;
	private String  addnl_info3;
	private String  batch_id;
	private String create_flag="false";
	
	@Id
	@Column(name = "pg_txn_id") 
	public String getPg_txn_id() {
		return pg_txn_id;
	}

	public void setPg_txn_id(String pg_txn_id) {
		this.pg_txn_id = pg_txn_id;
	}

	@Id
	@Column(name = "epg_payment_reference") 
	public String getEpg_payment_reference() {
		return epg_payment_reference;
	}

	public void setEpg_payment_reference(String epg_payment_reference) {
		this.epg_payment_reference = epg_payment_reference;
	}

	@Id
	@Column(name = "dr_cr_ind") 
	public Character getDr_cr_ind() {
		return dr_cr_ind;
	}

	public void setDr_cr_ind(Character dr_cr_ind) {
		this.dr_cr_ind = dr_cr_ind;
	}
	
	
	@Column(name = "request_id")
	public String getRequest_id() {
		return request_id;
	}

	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}
	
	@Column(name = "transaction_date") 
	public Date getTransaction_date() {
		return transaction_date;
	}


	public void setTransaction_date(Date transaction_date) {
		this.transaction_date = transaction_date;
	}


	@Column(name = "transaction_amt") 
	public double getTransaction_amt() {
		return transaction_amt;
	}


	public void setTransaction_amt(double transaction_amt) {
		this.transaction_amt = transaction_amt;
	}


	@Column(name = "tdr_amt") 
	public double getTdr_amt() {
		return tdr_amt;
	}

	public void setTdr_amt(double tdr_amt) {
		this.tdr_amt = tdr_amt;
	}

	@Column(name = "service_tax_amt") 
	public double getService_tax_amt() {
		return service_tax_amt;
	}


	public void setService_tax_amt(double service_tax_amt) {
		this.service_tax_amt = service_tax_amt;
	}


	@Column(name = "settlement_amt") 
	public double getSettlement_amt() {
		return settlement_amt;
	}


	public void setSettlement_amt(double settlement_amt) {
		this.settlement_amt = settlement_amt;
	}


	@Column(name = "settlement_date") 
	public Date getSettlement_date() {
		return settlement_date;
	}


	public void setSettlement_date(Date settlement_date) {
		this.settlement_date = settlement_date;
	}


	@Column(name = "transaction_status")
	public String getTransaction_status() {
		return transaction_status;
	}

	public void setTransaction_status(String transaction_status) {
		this.transaction_status = transaction_status;
	}
	
	@Column(name = "epg_response") 
	public String getEpg_response() {
		return epg_response;
	}


	public void setEpg_response(String epg_response) {
		this.epg_response = epg_response;
	}

	@Column(name = "fp_status") 
	public Character getFp_status() {
		return fp_status;
	}

	public void setFp_status(Character fp_status) {
		this.fp_status = fp_status;
	}

	@Column(name = "payment_type") 
	public String getPayment_type() {
		return payment_type;
	}


	public void setPayment_type(String payment_type) {
		this.payment_type = payment_type;
	}


	@Column(name = "address") 
	public String getAddress() {
		return address;
	}


	public void setAddress(String address) {
		this.address = address;
	}

	@Column(name = "issuing_bank")
	public String getIssuing_bank() {
		return issuing_bank;
	}

	public void setIssuing_bank(String issuing_bank) {
		this.issuing_bank = issuing_bank;
	}
	
	@Column(name = "bin_country")
	public String getBin_country() {
		return bin_country;
	}

	public void setBin_country(String bin_country) {
		this.bin_country = bin_country;
	}
	
	@Column(name = "epg_id") 
	public String getEpg_id() {
		return epg_id;
	}


	public void setEpg_id(String epg_id) {
		this.epg_id = epg_id;
	}

	@Column(name = "fp_tdr_amt")
	public double getFp_tdr_amt() {
		return fp_tdr_amt;
	}

	public void setFp_tdr_amt(double fp_tdr_amt) {
		this.fp_tdr_amt = fp_tdr_amt;
	}
	
	@Column(name = "fp_service_tax_amt")
	public double getFp_service_tax_amt() {
		return fp_service_tax_amt;
	}

	public void setFp_service_tax_amt(double fp_service_tax_amt) {
		this.fp_service_tax_amt = fp_service_tax_amt;
	}

	@Column(name = "Mod_Count") 
	public int getMod_Count() {
		return Mod_Count;
	}


	public void setMod_Count(int mod_Count) {
		Mod_Count = mod_Count;
	}
	
	@Column(name = "Created_By") 
	public String getCreated_By() {
		return Created_By;
	}


	public void setCreated_By(String created_By) {
		Created_By = created_By;
	}


	@Column(name = "Created_At") 
	public Date getCreated_At() {
		return Created_At;
	}


	public void setCreated_At(Date created_At) {
		Created_At = created_At;
	}


	@Column(name = "Last_Edited_By") 
	public String getLast_Edited_By() {
		return Last_Edited_By;
	}


	public void setLast_Edited_By(String last_Edited_By) {
		Last_Edited_By = last_Edited_By;
	}


	@Column(name = "Last_Edited_At") 
	public Date getLast_Edited_At() {
		return Last_Edited_At;
	}


	public void setLast_Edited_At(Date last_Edited_At) {
		Last_Edited_At = last_Edited_At;
	}
	
	@Column(name = "addnl_info1") 
	public String getAddnl_info1() {
		return addnl_info1;
	}

	public void setAddnl_info1(String addnl_info1) {
		this.addnl_info1 = addnl_info1;
	}
	@Column(name = "addnl_info2")
	public String getAddnl_info2() {
		return addnl_info2;
	}

	public void setAddnl_info2(String addnl_info2) {
		this.addnl_info2 = addnl_info2;
	}
	@Column(name = "addnl_info3")
	public String getAddnl_info3() {
		return addnl_info3;
	}

	public void setAddnl_info3(String addnl_info3) {
		this.addnl_info3 = addnl_info3;
	}
	
	@Column(name = "batch_id")
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}

	@Transient
	public String getTransaction_date_str() {
		return transaction_date_str;
	}

	public void setTransaction_date_str(String transaction_date_str) {
		this.transaction_date_str = transaction_date_str;
	}
	@Transient
	public String getSettlement_date_str() {
		return settlement_date_str;
	}

	public void setSettlement_date_str(String settlement_date_str) {
		this.settlement_date_str = settlement_date_str;
	}
	@Transient
	public String getCreate_flag() {
		return create_flag;
	}

	public void setCreate_flag(String create_flag) {
		this.create_flag = create_flag;
	}

	public boolean arrayToTable(String[] arr, String dateFormat,String user_id, String instn_id, 
			Long ser_num,String evt_id)
			throws PortalException {
			logger.info("Event Id is:"+evt_id);
			//this.epg_id = evt_id;
			try{
				
			/*	for(int i=0 ;i < arr.length ;i++) {
					logger.info("index= " + i +" String= " + arr[i] +" ");
				}*/
				DateFormat payu_df = new SimpleDateFormat(Constants.PAYU_PAYOUT_FORMAT);
				DateFormat df = new SimpleDateFormat(dateFormat);
				logger.info("\n\n" + dateFormat + "\n\n");
				
				if (arr[0]!=null && !arr[0].trim().isEmpty()){
					this.pg_txn_id = arr[0];
				}else{
					logger.error("pg_txn_id is primary key and received as null, It might me settlement record");
					return false;
				}
				if (arr[1]!=null && !arr[0].trim().isEmpty()){
					this.epg_payment_reference = arr[1];
				}else {
					this.epg_payment_reference = arr[0];
				}
				
				if (arr[2]!=null && !arr[2].trim().isEmpty()){
					this.request_id = arr[2];
				}
				
				if (arr[3]!=null && !arr[3].trim().isEmpty()){
					this.transaction_date = new Date(df.parse(arr[3]).getTime());
					//this.transaction_date = new Date(df.parse(arr[2].replace("-", "/")).getTime());
					logger.info("Payment date set as:"+this.transaction_date);
				}
				
				if(evt_id.equals(Constants.CCAVENUE_EVENT_ID) || evt_id.equals(Constants.CCAVENUE_EDU_EVENT_ID) ){
					if(arr[4].equals("CR")){
						this.dr_cr_ind = Constants.CR_IND;
						if (arr[8]!=null && !arr[8].trim().isEmpty()){
							this.settlement_amt = Double.parseDouble(arr[8]);
						}
					}else if (arr[4].equals("DR")){
						this.dr_cr_ind = Constants.DR_IND;
						if (arr[8]!=null && !arr[8].trim().isEmpty()){
							this.settlement_amt = -1 * Double.parseDouble(arr[8]);
						}
					}
					if(evt_id.equals(Constants.CCAVENUE_EVENT_ID)){
						this.epg_id = Constants.CCAVENUE;
					}else {
						this.epg_id = Constants.CCAVENUE_EDU;
					}
										
					switch(arr[13]){
						case "OPTCRDC" :
							this.payment_type = Constants.CREDIT_CARD;
							break;
						case "OPTDBCRD" :
							this.payment_type = Constants.DEBIT_CARD;
							break;
						case "OPTEMI" :
							this.payment_type = Constants.EMI;
							break;
						case "OPTNBK" :
							this.payment_type = Constants.NET_BANKING;
							break;
						case "OPTUPI" :
							this.payment_type = Constants.UPI;
							break;
						case "OPTWLT" :
							this.payment_type = Constants.WALLET;
							break;
						default :
							logger.info("New payment type Identified" + arr[13]);
							this.payment_type = arr[13];
					}
									
				}else if (evt_id.equals(Constants.PAYU_EVENT_ID)){
					if(arr[4].equals("capture")){
						this.dr_cr_ind = Constants.CR_IND;
						if (arr[8]!=null && !arr[8].trim().isEmpty()){
							this.settlement_amt = Double.parseDouble(arr[8]);
						}
						if (arr[9]!=null && !arr[9].trim().isEmpty()){
							this.settlement_date = new Date(payu_df.parse(arr[9]).getTime());
						}
					}else if (arr[4].equals("refund")){
						this.dr_cr_ind = Constants.DR_IND;
						if (arr[8]!=null && !arr[8].trim().isEmpty()){
							this.settlement_amt = -1 * Double.parseDouble(arr[8]);
						}
					}
					this.epg_id = Constants.PAYU;
					
				
					switch(arr[13]){
						case "Credit Card" :
							this.payment_type = Constants.CREDIT_CARD;
							break;
						case "Debit Card" :
							this.payment_type = Constants.DEBIT_CARD;
							break;
						case "Emi" :
							this.payment_type = Constants.EMI;
							break;
						case "Net Banking" :
							this.payment_type = Constants.NET_BANKING;
							break;
						case "Upi" :
							this.payment_type = Constants.UPI;
							break;
						case "CASH" :
							this.payment_type = Constants.WALLET;
							break;
						case "WALLET" :
							this.payment_type = Constants.WALLET;
							break;
						default :
							logger.info("New payment type Identified"+arr[13]);
							this.payment_type = arr[13];
				}
				}else if (evt_id.equals(Constants.RAZORPAY_EVENT_ID)){
					if(arr[4].equals("payment")){
						this.dr_cr_ind = Constants.CR_IND;
						if (arr[8]!=null && !arr[8].trim().isEmpty()){
							this.settlement_amt = Double.parseDouble(arr[8]);
						}
					}else if (arr[4].equals("refund")){
						this.dr_cr_ind = Constants.DR_IND;
						if (arr[17]!=null && !arr[17].trim().isEmpty()){
							this.settlement_amt = Double.parseDouble(arr[17]);
						}
					}else if (arr[4].equals("settlement")){
						this.pg_txn_id = arr[1];
						this.dr_cr_ind = Constants.STL_IND;
			//			if (arr[13]!="" && arr[13]!=null){
			//				this.settlement_amt = Double.parseDouble(arr[13]);
			//			}
					}
					this.epg_id = Constants.RAZORPAY;
					
					if (arr[9]!=null && !arr[9].trim().isEmpty()){
						this.settlement_date = new Date(df.parse(arr[9]).getTime());
					}
					
					if ((arr[13]!=null && !arr[13].trim().isEmpty()) || (arr[18]!=null && !arr[18].trim().isEmpty()) ){
						switch(arr[13]+arr[18]){
							case "creditcard" :
								this.payment_type = Constants.CREDIT_CARD;
								break;
							case "debitcard" :
								this.payment_type = Constants.DEBIT_CARD;
								break;
							case "creditemi" :
								this.payment_type = Constants.EMI;
								break;
							case "netbanking" :
								this.payment_type = Constants.NET_BANKING;
								break;
							case "upi" :
								this.payment_type = Constants.UPI;
								break;
							case "wallet" :
								this.payment_type = Constants.WALLET;
								break;
							default :
								logger.info("New payment type Identified"+arr[13]);
								this.payment_type = arr[13]+arr[18];
						}
					}
					
				}
				if (arr[5]!=null && !arr[5].trim().isEmpty()){
					this.transaction_amt = Double.parseDouble(arr[5]);
				}
				if (arr[6]!=null && !arr[6].trim().isEmpty()){
					this.tdr_amt = Double.parseDouble(arr[6]);
				}
				if (arr[7]!=null && !arr[7].trim().isEmpty()){
					this.service_tax_amt = Double.parseDouble(arr[7]);
				}
				if (arr[10]!=null && !arr[10].trim().isEmpty()){
					this.transaction_status = arr[10];
				}
				if (arr[11]!=null && !arr[11].trim().isEmpty()){
					this.epg_response = arr[11];
				}
		//		if (arr[12]!="" && arr[12]!=null){
		//			this.epg_status = arr[12];
		//		}
				
				if (arr[14]!=null && !arr[14].trim().isEmpty()){
					this.address = arr[14];
				}
				if (arr[13].equals("OPTNBK") || arr[13].equals("Net Banking") || arr[13].equals("netbanking")){
					if (arr[14]!=null && !arr[14].trim().isEmpty()){
						this.issuing_bank = arr[14];
					}
				}else {
					if (arr[15]!=null && !arr[15].trim().isEmpty()){
						this.issuing_bank = arr[15];
					}
				}
				if (arr[16]!=null && !arr[16].trim().isEmpty()){
					this.bin_country = arr[16];
				}
				
				this.Mod_Count = 0;
				this.Created_By = instn_id+"__"+user_id;
				java.util.Date java_date= new java.util.Date();
				Date date = new Date(java_date.getTime());
				this.Created_At = date;
			}catch(Exception e) {
				e.printStackTrace();
				return false;
			}
			return true;
	}

	
	

	@Override
	public String toString() {
		return "EPT [logger=" + logger + ", pg_txn_id=" + pg_txn_id + ", epg_payment_reference=" + epg_payment_reference
				+ ", dr_cr_ind=" + dr_cr_ind + ", request_id=" + request_id + ", transaction_date=" + transaction_date
				+ ", transaction_amt=" + transaction_amt + ", tdr_amt=" + tdr_amt + ", service_tax_amt="
				+ service_tax_amt + ", settlement_amt=" + settlement_amt + ", settlement_date=" + settlement_date
				+ ", transaction_status=" + transaction_status + ", epg_response=" + epg_response + ", fp_status="
				+ fp_status + ", payment_type=" + payment_type + ", address=" + address + ", issuing_bank="
				+ issuing_bank + ", bin_country=" + bin_country + ", epg_id=" + epg_id + ", fp_tdr_amt=" + fp_tdr_amt
				+ ", fp_service_tax_amt=" + fp_service_tax_amt + ", Mod_Count=" + Mod_Count + ", Created_By="
				+ Created_By + ", Created_At=" + Created_At + ", Last_Edited_By=" + Last_Edited_By + ", Last_Edited_At="
				+ Last_Edited_At + ", transaction_date_str=" + transaction_date_str + ", settlement_date_str="
				+ settlement_date_str + ", addnl_info1=" + addnl_info1 + ", addnl_info2=" + addnl_info2
				+ ", addnl_info3=" + addnl_info3 + "]";
	}

}
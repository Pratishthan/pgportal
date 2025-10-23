package com.fonepaisa.portal.db.merchleads;

import java.io.Serializable;
import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;

@Entity
@Table(name="school_bulk_collect")
public class School_bulk_Collect implements Serializable, UploadRequestHandlerInterface {
	Logger logger = Logger.getLogger(School_bulk_Collect.class);
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private long SER_NO;
	private String ADMISSION_NO;
	private String NAME;
	private String STANDARD;
	private String SECTION;
	private String GUARDIAN_NAME;
	private String GUARDIAN_PHONE_NO;
	private String GUARDIAN_EMAIL;
	private double FEES;
	private String REMARKS;
	private String YEAR_OF_ADMISSION;
	private Date DUE_DATE;
	private String INVOICE_ID;
	private String STATUS;
	private String FAILURE_REASON;
	private String PAYMENT_REFERENCE;
	private Date EXPIRY_DATE;
    private String created_by; 
    private Date created_at;
    private String Last_edited_by; 
    private Date Last_edited_at;

	
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="school_bulk_collect_seq")
	@SequenceGenerator(
		name="school_bulk_collect_seq",
		sequenceName="school_bulk_collect_seq",
		allocationSize = 1,
		initialValue= 1
	)
	
	@Column(name = "SER_NO") 
	public long getSER_NO() {
		return SER_NO;
	}
	public void setSER_NO(long sER_NO) {
		SER_NO = sER_NO;
	}
	@NotNull(message="Admission number can not be null")
	@Size(max=32, message="Invalid Admission No")
	@Column(name = "ADMISSION_NO") 
	public String getADMISSION_NO() {
		return ADMISSION_NO;
	}
	public void setADMISSION_NO(String aDMISSION_NO) {
		ADMISSION_NO = aDMISSION_NO;
	}
	@NotNull(message="Student Name cannot be null")
	@Size(max=64, message="Invalid Student Name")
	@Column(name = "NAME") 
	public String getNAME() {
		return NAME;
	}
	public void setNAME(String nAME) {
		NAME = nAME;
	}
	@NotNull(message="Standard  cannot be  null")
	@Size(max=6, message="Invalid Standard")
	@Column(name = "STANDARD") 
	public String getSTANDARD() {
		return STANDARD;
	}
	public void setSTANDARD(String sTANDARD) {
		STANDARD = sTANDARD;
	}
	@NotNull(message="Section cannot be  null")
	@Size(max=4, message="Invalid Section")
	@Column(name = "SECTION") 
	public String getSECTION() {
		return SECTION;
	}
	public void setSECTION(String sECTION) {
		SECTION = sECTION;
	}
	@NotNull(message="Guardian Name cannot be  null")
	@Size(max=64, message="Invalid Guardian Name")
	@Column(name = "GUARDIAN_NAME") 
	public String getGUARDIAN_NAME() {
		return GUARDIAN_NAME;
	}
	public void setGUARDIAN_NAME(String gUARDIAN_NAME) {
		GUARDIAN_NAME = gUARDIAN_NAME;
	}
	@NotNull(message="Mobile number can not be null")
	@Size(max=15, message="Invalid mobile number")
	@Column(name = "GUARDIAN_PHONE_NO") 
	public String getGUARDIAN_PHONE_NO() {
		return GUARDIAN_PHONE_NO;
	}
	public void setGUARDIAN_PHONE_NO(String gUARDIAN_PHONE_NO) {
		GUARDIAN_PHONE_NO = gUARDIAN_PHONE_NO;
	}
	@Size(max=64, message="Email id length can not exceed 50 characters")
	@Column(name = "GUARDIAN_EMAIL") 
	public String getGUARDIAN_EMAIL() {
		return GUARDIAN_EMAIL;
	}
	public void setGUARDIAN_EMAIL(String gUARDIAN_EMAIL) {
		GUARDIAN_EMAIL = gUARDIAN_EMAIL;
	}
	@NotNull(message="Fees can not be null")
	@Min(value=0, message="Fees can not be less than zero")
	@Max(value=999999999, message="Fees is crossing our db limit")
	@Column(name = "FEES") 
	public double getFEES() {
		return FEES;
	}
	public void setFEES(double fEES) {
		FEES = fEES;
	}
	@Column(name = "REMARKS") 
	public String getREMARKS() {
		return REMARKS;
	}
	public void setREMARKS(String rEMARKS) {
		REMARKS = rEMARKS;
	}
	@Column(name = "YEAR_OF_ADMISSION")
	public String getYEAR_OF_ADMISSION() {
		return YEAR_OF_ADMISSION;
	}
	public void setYEAR_OF_ADMISSION(String yEAR_OF_ADMISSION) {
		YEAR_OF_ADMISSION = yEAR_OF_ADMISSION;
	}
	@Column(name = "DUE_DATE") 
	public Date getDUE_DATE() {
		return DUE_DATE;
	}
	public void setDUE_DATE(Date dUE_DATE) {
		DUE_DATE = dUE_DATE;
	}
	@Column(name = "INVOICE_ID") 
	public String getINVOICE_ID() {
		return INVOICE_ID;
	}
	public void setINVOICE_ID(String iNVOICE_ID) {
		INVOICE_ID = iNVOICE_ID;
	}
	@Column(name = "STATUS") 
	public String getSTATUS() {
		return STATUS;
	}
	public void setSTATUS(String sTATUS) {
		STATUS = sTATUS;
	}
	@Column(name = "FAILURE_REASON")
	public String getFAILURE_REASON() {
		return FAILURE_REASON;
	}
	public void setFAILURE_REASON(String fAILURE_REASON) {
		FAILURE_REASON = fAILURE_REASON;
	}
	@Column(name = "PAYMENT_REFERENCE") 
	public String getPAYMENT_REFERENCE() {
		return PAYMENT_REFERENCE;
	}
	public void setPAYMENT_REFERENCE(String pAYMENT_REFERENCE) {
		PAYMENT_REFERENCE = pAYMENT_REFERENCE;
	}
	@Column(name = "EXPIRY_DATE") 
	public Date getEXPIRY_DATE() {
		return EXPIRY_DATE;
	}
	public void setEXPIRY_DATE(Date eXPIRY_DATE) {
		EXPIRY_DATE = eXPIRY_DATE;
	}
	@Column(name = "created_by") 
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "created_at")
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "Last_edited_by")
	public String getLast_edited_by() {
		return Last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		Last_edited_by = last_edited_by;
	}
	@Column(name = "Last_edited_at")
	public Date getLast_edited_at() {
		return Last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		Last_edited_at = last_edited_at;
	}
	public boolean arrayToTable(String[] arr, String dateFormat,
			String user_id, String instn_id, Long ser_num,String evt_id)
			throws PortalException {
			try{

			for(int i=0 ;i < arr.length ;i++) {
				logger.info("index= " + i +"String= " + arr[i] +" ");
			}
			logger.info("\n\n" + dateFormat + "\n\n");
			this.ADMISSION_NO = arr[0];
			this.NAME = arr[1];
			this.STANDARD = arr[2];
			this.SECTION = arr[3];
			this.GUARDIAN_NAME = arr[4];
			this.GUARDIAN_PHONE_NO = arr[5];
			this.GUARDIAN_EMAIL = arr[6];
			this.FEES = Double.parseDouble(arr[7]);
			this.REMARKS = arr[8];
			DateFormat df = new SimpleDateFormat(dateFormat);
			if(arr[9] != null && !arr[9].isEmpty()){
				this.DUE_DATE = new Date(df.parse(arr[9].replace("-", "/")).getTime());
				logger.info("due date "+this.DUE_DATE);
			} else {
				this.DUE_DATE = new Date(CommonUtil.getHighDate().getTime());
			}
			Calendar cal = Calendar.getInstance();
			cal.setTime(this.DUE_DATE);
			cal.add(Calendar.DAY_OF_WEEK, 7);
			this.EXPIRY_DATE = new Date(cal.getTime().getTime());
			logger.info("expiry "+this.EXPIRY_DATE);
			this.INVOICE_ID =arr[10] ;
			this.YEAR_OF_ADMISSION =arr[11] ;
			this.STATUS = "N";
			this.created_by = instn_id+"__"+user_id;
			java.util.Date java_date= new java.util.Date();
			Date date = new Date(java_date.getTime());
			this.created_at = date;
		}catch(Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	@Override
	public String toString() {
		return "School_bulk_Collect [logger=" + logger + ", SER_NO=" + SER_NO
				+ ", ADMISSION_NO=" + ADMISSION_NO + ", NAME=" + NAME
				+ ", STANDARD=" + STANDARD + ", SECTION=" + SECTION
				+ ", GUARDIAN_NAME=" + GUARDIAN_NAME + ", GUARDIAN_PHONE_NO="
				+ GUARDIAN_PHONE_NO + ", GUARDIAN_EMAIL=" + GUARDIAN_EMAIL
				+ ", FEES=" + FEES + ", REMARKS=" + REMARKS + ", DUE_DATE="
				+ DUE_DATE + ", INVOICE_ID=" + INVOICE_ID + ", STATUS="
				+ STATUS + ", PAYMENT_REFERENCE=" + PAYMENT_REFERENCE
				+ ", EXPIRY_DATE=" + EXPIRY_DATE + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", Last_edited_by="
				+ Last_edited_by + ", Last_edited_at=" + Last_edited_at + "]";
	}
	
	
	
}

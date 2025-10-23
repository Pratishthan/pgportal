package com.fonepaisa.portal.db.merchleads;

import java.io.Serializable;
import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.UploadRequestUpdateHandlerInterface;

@Entity
@Table(name="FEES_COMPONENT_TABLE")
public class FeesComponentTable implements  Serializable, UploadRequestUpdateHandlerInterface {
	
	Logger logger = Logger.getLogger(FeesComponentTable.class);
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private long ser_no;
	private long mser_no;
	private String admission_no;
	private String name;
	private double fees;
	private String fee_type;
	private String year_of_admission;
	private String status;
	private String failure_reason;
	private Date exp_date;
	private String expiry_date;
	private String school_id;
	private String standard;
	private String section;
	private Character late_fee_appl_flag;
	private Date over_due_date;
	private String created_by; 
    private Date created_at;
    private String Last_edited_by; 
    private Date Last_edited_at;
    
    @Id
	@Column(name = "ser_no") 
	public long getSer_no() {
		return ser_no;
	}
	public void setSer_no(long ser_no) {
		this.ser_no = ser_no;
	}
	@Column(name = "mser_no")
	public long getMser_no() {
		return mser_no;
	}
	public void setMser_no(long mser_no) {
		this.mser_no = mser_no;
	}
	@Column(name = "admission_no") 
	public String getAdmission_no() {
		return admission_no;
	}
	public void setAdmission_no(String admission_no) {
		this.admission_no = admission_no;
	}
	@Column(name = "name") 
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Column(name = "fees") 
	public double getFees() {
		return fees;
	}
	public void setFees(double fees) {
		this.fees = fees;
	}
	@Column(name = "fee_type") 
	public String getFee_type() {
		return fee_type;
	}
	public void setFee_type(String fee_type) {
		this.fee_type = fee_type;
	}
	@Column(name = "year_of_admission") 
	public String getYear_of_admission() {
		return year_of_admission;
	}
	public void setYear_of_admission(String year_of_admission) {
		this.year_of_admission = year_of_admission;
	}
	@Column(name = "status") 
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	@Column(name = "failure_reason") 
	public String getFailure_reason() {
		return failure_reason;
	}
	public void setFailure_reason(String failure_reason) {
		this.failure_reason = failure_reason;
	}
    @Column(name = "school_id") 
	public String getSchool_id() {
		return school_id;
	}
	public void setSchool_id(String school_id) {
		this.school_id = school_id;
	}
	
	@Column(name = "standard") 
	public String getStandard() {
		return standard;
	}
	public void setStandard(String standard) {
		this.standard = standard;
	}
	@Column(name = "section") 
	public String getSection() {
		return section;
	}
	public void setSection(String section) {
		this.section = section;
	}
	@Column(name = "expiry_date") 
	public Date getExp_date() {
		return exp_date;
	}
	public void setExp_date(Date exp_date) {
		this.exp_date = exp_date;
	}
	@Transient
	public String getExpiry_date() {
		return expiry_date;
	}
	public void setExpiry_date(String expiry_date) {
		this.expiry_date = expiry_date;
	}
	@Column(name = "late_fee_appl_flag") 
	public Character getLate_fee_appl_flag() {
		return late_fee_appl_flag;
	}
	public void setLate_fee_appl_flag(Character late_fee_appl_flag) {
		this.late_fee_appl_flag = late_fee_appl_flag;
	}
	@Column(name = "over_due_date") 
	public Date getOver_due_date() {
		return over_due_date;
	}
	public void setOver_due_date(Date over_due_date) {
		this.over_due_date = over_due_date;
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
	@Override
	public String toString() {
		return "FeesComponentTable [logger=" + logger + ", ser_no=" + ser_no
				+ ", mser_no=" + mser_no + ", admission_no=" + admission_no
				+ ", name=" + name + ", fees=" + fees + ", fee_type="
				+ fee_type + ", year_of_admission=" + year_of_admission
				+ ", status=" + status + ", failure_reason=" + failure_reason
				+ ", exp_date=" + exp_date + ", expiry_date=" + expiry_date
				+ ", school_id=" + school_id + ", created_by=" + created_by
				+ ", created_at=" + created_at + ", Last_edited_by="
				+ Last_edited_by + ", Last_edited_at=" + Last_edited_at + "]";
	}
	
	public boolean arrayToTable(String[] arr, String dateFormat, String user_id, String instn_id, Long ser_num)
			throws PortalException {
		try{
			for(int i=0 ;i < arr.length ;i++) {
				logger.info("index= " + i +"String= " + arr[i] +" ");
			}
			logger.info("\n\n" + dateFormat + "\n\n");
			this.ser_no = Long.parseLong(arr[0]);
			this.admission_no = arr[1];
			this.name = arr[2];
			this.fees = Double.parseDouble(arr[3]);
			this.fee_type = arr[4];
			DateFormat df = new SimpleDateFormat(dateFormat);
			if(arr[5] != null && !arr[5].isEmpty()){
				String expDateStr = arr[5].replace("-", "/");
				expDateStr = expDateStr.replace(".", "/");
				if(expDateStr.length() <10){
					DateFormat sdf = new SimpleDateFormat(dateFormat.substring(0,dateFormat.length()-3));
					this.exp_date = new Date(CommonUtil.setDateEnd(sdf.parse(expDateStr)).getTime());
				}else{
					this.exp_date = new Date(CommonUtil.setDateEnd(df.parse(expDateStr)).getTime());
				}
				logger.info("due date "+this.exp_date);
			} else {
				Date date = new Date(System.currentTimeMillis());
				Calendar cal = Calendar.getInstance();
				cal.setTime(date);
				cal.add(Calendar.DATE, 7);
				date = new Date(cal.getTime().getTime());
				this.exp_date = date;
			}
			this.year_of_admission =arr[6] ;
		}catch(Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	@Override
	public String getSelectQuery(Object entity) throws PortalException {
		FeesComponentTable feeComp =  (FeesComponentTable) entity;
		String query = "from FeesComponentTable  where ser_no = "
				+feeComp.getSer_no()+" and admission_no = '"+feeComp.getAdmission_no()+"' and status = 'N'";
		return query;
	}
	@Override
	public Object getUpdateObj(List<Object> fetchedList, Object upldObj,String user_id, String instn_id)
			throws PortalException {
		if (fetchedList == null || fetchedList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}else{
			FeesComponentTable dbObj   =  (FeesComponentTable) fetchedList.get(0);
			FeesComponentTable feeComp =  (FeesComponentTable) upldObj;
			//dbObj.setFee_type(feeComp.getFee_type()); to be included when needed later
			if(dbObj.getExp_date().compareTo(feeComp.getExp_date())!=0){
				if(dbObj.getOver_due_date() != null){
					long diffTime = dbObj.getOver_due_date().getTime() - dbObj.getExp_date().getTime();
					Date over_due_date_new = new Date(feeComp.getExp_date().getTime() + diffTime); 
					dbObj.setOver_due_date(over_due_date_new);
				}
			}
			dbObj.setFees(feeComp.getFees());  
			dbObj.setExp_date(feeComp.getExp_date());
			dbObj.setLast_edited_by(instn_id+"__"+user_id);
			java.util.Date java_date= new java.util.Date();
			Date date = new Date(java_date.getTime());
			dbObj.setLast_edited_at(date);
			return dbObj;
		}
	}

}

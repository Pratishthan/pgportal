package com.fonepaisa.portal.db.core;

import java.io.Serializable;
import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.apache.log4j.Logger;
import org.cloudinary.json.JSONObject;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;
@Entity
@Table(name = "TENDER_MASTER_TABLE")
public class MerchantTender implements Serializable, UploadRequestHandlerInterface{
	private static final long serialVersionUID = 1L;
	static Logger log = Logger.getLogger(MerchantTender.class.getName());
	private	Integer srl_num;
	private	String tender_id;
	private String merchant_id;
	private String name;
	private String description;
	private Date start_date;
	private	Date end_date;
	private Character is_verified;
	private String fees;
	private String adnl_info;
	private Integer mod_count;
	private Date verified_at;
	private String verified_by;
	private Date created_at;
	private String created_by;
	private Date last_edited_at;
	private String last_edited_by;
	private Date award_date;
	private Character award_status;
	@Id
	@Column(name = "srl_num")
	public Integer getSrl_num() {
		return srl_num;
	}
	public void setSrl_num(Integer srl_num) {
		this.srl_num = srl_num;
	}
	@Id
	@Column(name = "tender_id")
	public String getTender_id() {
		return tender_id;
	}
	public void setTender_id(String tender_id) {
		this.tender_id = tender_id;
	}
	@Id
	@Column(name = "merchant_id") 
	public String getMerchant_id() {
		return merchant_id;
	}
	public void setMerchant_id(String merchant_id) {
		this.merchant_id = merchant_id;
	}
	@Column(name = "name") 
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Column(name = "description") 
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	@Column(name = "start_date") 
	public Date getStart_date() {
		return start_date;
	}
	public void setStart_date(Date start_date) {
		this.start_date = start_date;
	}
	@Column(name = "end_date") 
	public Date getEnd_date() {
		return end_date;
	}
	public void setEnd_date(Date end_date) {
		this.end_date = end_date;
	}
	@Column(name = "is_verified") 
	public Character getIs_verified() {
		return is_verified;
	}
	public void setIs_verified(Character is_verified) {
		this.is_verified = is_verified;
	}
	@Column(name = "fees") 
	public String getFees() {
		return fees;
	}
	public void setFees(String fees) {
		this.fees = fees;
	}
	@Column(name = "adnl_info") 
	public String getAdnl_info() {
		return adnl_info;
	}
	public void setAdnl_info(String adnl_info) {
		this.adnl_info = adnl_info;
	}
	@Column(name = "mod_count") 
	public Integer getMod_count() {
		return mod_count;
	}
	public void setMod_count(Integer mod_count) {
		this.mod_count = mod_count;
	}
	@Column(name = "verified_at") 
	public Date getVerified_at() {
		return verified_at;
	}
	public void setVerified_at(Date verified_at) {
		this.verified_at = verified_at;
	}
	@Column(name = "verified_by") 
	public String getVerified_by() {
		return verified_by;
	}
	public void setVerified_by(String verified_by) {
		this.verified_by = verified_by;
	}
	@Column(name = "created_at") 
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	@Column(name = "created_by") 
	public String getCreated_by() {
		return created_by;
	}
	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}
	@Column(name = "last_edited_at") 
	public Date getLast_edited_at() {
		return last_edited_at;
	}
	public void setLast_edited_at(Date last_edited_at) {
		this.last_edited_at = last_edited_at;
	}
	@Column(name = "last_edited_by") 
	public String getLast_edited_by() {
		return last_edited_by;
	}
	public void setLast_edited_by(String last_edited_by) {
		this.last_edited_by = last_edited_by;
	}
	
	@Column(name = "award_date")
	public Date getAward_date() {
		return award_date;
	}
	public void setAward_date(Date award_date) {
		this.award_date = award_date;
	}
	@Column(name = "award_status")
	public Character getAward_status() {
		return award_status;
	}
	public void setAward_status(Character award_status) {
		this.award_status = award_status;
	}
	@Override
	public String toString(){
		return "MerchantTender [srl_num=" + srl_num + ", tender_id="
				+ tender_id + ", merchant_id=" + merchant_id + ", name=" + name
				+ ", description=" + description + ", start_date=" + start_date
				+ ", end_date=" + end_date + ", is_verified=" + is_verified
				+ ", fees=" + fees + ", adnl_info=" + adnl_info
				+ ", mod_count=" + mod_count + ", verified_at=" + verified_at
				+ ", verified_by=" + verified_by + ", created_at=" + created_at
				+ ", created_by=" + created_by + ", last_edited_at="
				+ last_edited_at + ", last_edited_by=" + last_edited_by + "]";
	}
	@Override
	public boolean arrayToTable(String[] arr, String dateFormat,
			String user_id, String instn_id, Long ser_num,String event_id)
			throws PortalException{
		SimpleDateFormat dateF = new SimpleDateFormat(dateFormat);
		dateF.setLenient(false);
		/*TENDER_ID-1,NAME-2,DESCRIPTION-3,START_DATE-4,START_TIME-5,END_DATE-6,END_TIME-7,
		 * TYPE1-8,NAME1-9,AMOUNT1-10,TYPE2-11,NAME2-12,AMOUNT2-13,TYPE3-14,NAME3-15,AMOUNT3-16,TYPE4-17,NAME4-18,AMOUNT4-19,
		 * TYPE5-20,NAME5-21,AMOUNT5-22
		 * 
		 */try{
				if(arr.length > 22){
					if(arr[0] == null || arr[0].trim().isEmpty()){
						log.info("tender id cannot be empty");
						return false;
					}
					if(arr[1] == null || arr[1].trim().isEmpty()){
						log.info("tender name cannot be empty");
						return false;
					}
					if(arr[2] == null || arr[2].trim().isEmpty()){
						log.info("tender description cannot be empty");
						return false;
					}
					this.tender_id 		= arr[0];
					this.name			= arr[1];
					this.description	= arr[2];
					this.merchant_id	= instn_id;
					if(arr[3] == null || arr[3].trim().isEmpty()){
						log.info("tender start date cannot be empty");
						return false;
					}
					if(arr[5] == null || arr[5].trim().isEmpty()){
						log.info("tender end date cannot be empty");
						return false;
					}
					if(arr[4] != null && arr[4].trim().isEmpty() == false){
						this.start_date		= dateF.parse(arr[3].trim().split(" ")[0]+" "+arr[4].trim().split(" ")[1]);
					}else{
						this.start_date		= dateF.parse(arr[3].trim().split(" ")[0]+" 00:00:00");
					}
					if(arr[6] != null && arr[6].trim().isEmpty() == false){
						this.end_date		= dateF.parse(arr[5].trim().split(" ")[0]+" "+arr[6].trim().split(" ")[1]);
					}else{
						this.end_date		= dateF.parse(arr[5].trim().split(" ")[0]+" 23:59:59");
					}
					
					if(this.start_date.compareTo(this.end_date) >= 0){
						log.info("Start Date cannot be After End Date!!!");
						return false;
					}
					if(this.start_date.compareTo(new Date()) < 0){
						log.info("Start Tender Date cannot be set before current timestamp!!!");
						return false;
					}
					JSONArray fee_list = new JSONArray();
					int start_index_fee = 7;
					int i = 0;
					while(arr[start_index_fee+1] != null && arr[start_index_fee+1] != ""){
						JSONObject fee = new JSONObject();
						fee.put("type", arr[start_index_fee]);
						fee.put("name", arr[start_index_fee+1]);
						if(arr[start_index_fee+2] != null){
							fee.put("amount", Double.valueOf((arr[start_index_fee+2])));
						}else{
							fee.put("amount", "0.00");
						}
						fee.put("code", String.format("%3s",(new Integer(i++))).replace(' ', '0'));
						fee_list.add(fee);
						start_index_fee += 3;
					}
					this.created_at = new Date(System.currentTimeMillis());
					this.is_verified = 'N';
					this.award_status = 'N';
					this.mod_count = 0;
					this.setCreated_by(user_id);
					this.srl_num =  (int) System.currentTimeMillis();
					if(fee_list.isEmpty()){
						log.info("Fee list not fetched");
						return false;
					}else{
						this.setFees(fee_list.toJSONString());
						return true;
					}
				}else{
					log.info("Less number of row fetched");
				}
		 }catch(Exception e){
			 e.printStackTrace();
			 log.info("Error has occured");
			 return false;
		 }
		return false;
	}
}

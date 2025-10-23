package com.fonepaisa.fpportal.entity1;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "merchant_leads")
public class Merchant_leads_details {
		private String msg_id;
		private String user_referred;
		private String mobile_number;
		private String Location;
		private String name_of_business;
		private String contact_person_name;
		private String src_type;
		private String src_ip_address;
		private Date date_time_stamp;
		
		@Id
		@Column(name = "MSG_ID")
		public String getmsg_id() {
			return msg_id;
		}
		public void setmsg_id(String msg_id) {
			this.msg_id = msg_id;
		}
	
		@Column(name = "USER_REFERRED")
		public String getuser_referred() {
			return user_referred;
		}
		public void setuser_referred(String user_referred) {
			this.user_referred = user_referred;
		}
		
		@Column(name = "MOBILE_NUMBER")
		public String getmobile_number() {
			return mobile_number;
		}
		public void setmobile_number(String mobile_number) {
			this.mobile_number = mobile_number;
		}
		
		@Column(name = "LOCATION")
		public String getLocation() {
			return Location;
		}
		public void setLocation(String Location) {
			this.Location =Location;
		}
		
		@Column(name = "NAME_OF_BUSINESS")
		public String getname_of_business() {
			return name_of_business;
		}
		public void setname_of_business(String name_of_business) {
			this.name_of_business = name_of_business;
		}
		
		@Column(name = "CONTACT_PERSON_NAME")
		public String getcontact_person_name() {
			return contact_person_name;
		}
		public void setcontact_person_name(String contact_person_name) {
			this.contact_person_name = contact_person_name;
		}
		
		@Column(name = "SRC_TYPE")
		public String getsrc_type() {
			return src_type;
		}
		public void setsrc_type(String src_type) {
			this.src_type = src_type;
		}

		@Column(name = "SRC_IP_ADDRESS")
		public String getsrc_ip_address() {
			return src_ip_address;
		}
		public void setsrc_ip_address(String src_ip_address) {
			this.src_ip_address = src_ip_address;
		}

		@Column(name = "DATE_TIME_STAMP")
		public Date getdate_time_stamp() {
			return date_time_stamp;
		}
		public void setdate_time_stamp(Date date_time_stamp) {
			this.date_time_stamp = date_time_stamp;
		}
	}


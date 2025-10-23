package com.fonepaisa.fpportal.entity;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "branch_records")
public class Branch_Records{
	private String portalUser;
	private String fileName;
	private String processedTime;
	private String recordsProcessed;
	private String recordsUnProcessed;
	private byte[] csvFile; 
		
		@Id
		@Column(name = "PORTAL_USER")
		public String getportalUser() {
			return portalUser;
		}
		public void setportalUser(String portalUser) {
			this.portalUser = portalUser;
		}
	
		@Column(name = "FILE_NAME")
		public String getfileName() {
			return fileName;
		}
		public void setfileName(String fileName) {
			this.fileName = fileName;
		}
	
		@Column(name = "PROCESSED_TIME")
		public String getprocessedTime() {
			return processedTime;
		}
		public void setprocessedTime(String processedTime) {
			this.processedTime = processedTime;
		}
		
		@Column(name = "RECORDS_PROCESSED")
		public String getrecordsProcessed() {
			return recordsProcessed;
		}
		public void setrecordsProcessed(String recordsProcessed) {
			this.recordsProcessed = recordsProcessed;
		}

		@Column(name = "RECORDS_UNPROCESSED")
		public String getrecordsUnProcessed() {
			return recordsUnProcessed;
		}
		public void setrecordsUnProcessed(String recordsUnProcessed) {
			this.recordsUnProcessed = recordsUnProcessed;
		}
		
		@Column(name = "CSV_FILE")
		public byte[] getcsvFile() {
			return csvFile;
		}
		public void setcsvFile(byte[] csvFile) {
			this.csvFile = csvFile;
		}
	}
package com.fonepaisa.fpportal.form;

import org.springframework.web.multipart.MultipartFile;

public class CsvFileForm {
	    MultipartFile multipartFile;
	    
		public MultipartFile getMultipartFile() {
			return multipartFile;
		}

		public void setMultipartFile(MultipartFile multipartFile) {
			this.multipartFile = multipartFile;
		}
		private String error;

		public String getError() {
			return error;
		}

		public void setError(String error) {
			this.error = error;
		}	
		
		public String success;
		public String getSuccess() {
			return success;
		}

		public void setSuccess(String success) {
			this.success = success;
		}
	
}

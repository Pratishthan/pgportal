package com.fonepaisa.fpportal.form;
import org.springframework.web.multipart.MultipartFile;
 
public class FileForm {
 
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
}
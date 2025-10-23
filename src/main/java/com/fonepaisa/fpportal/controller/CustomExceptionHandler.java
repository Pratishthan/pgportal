package com.fonepaisa.fpportal.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import com.fonepaisa.fpportal.dto.HTTPResponseErrorDTO;

@ControllerAdvice
public class CustomExceptionHandler  {
	 @SuppressWarnings("unchecked")
	
	 // @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class,
	   //   HttpRequestMethodNotSupportedException.class})
	 @ExceptionHandler(HttpMessageNotReadableException.class)
	 @ResponseStatus(value = HttpStatus.BAD_REQUEST)
	 public @ResponseBody HTTPResponseErrorDTO HandleError()  {
		HTTPResponseErrorDTO errResponseObj = new HTTPResponseErrorDTO();
		errResponseObj.setError_code("-1");
		errResponseObj.setError_description("Unable to read request due to the following: 1. The json/xml message has syntax errors 2. The type of the field and the format in which data is passed are of incompatible types. Example amount sent in quotes, string sent without quotes.");
		 return errResponseObj;
	 }
	 
}

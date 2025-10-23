package com.fonepaisa.portal.framework;

import org.apache.log4j.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;


public class CustomObjectMapper extends ObjectMapper {
	static Logger log = Logger.getLogger(CustomObjectMapper.class.getName());	
	/**
	 * 
	 */
	private static final long serialVersionUID = 7448551485936357695L;
	public CustomObjectMapper(){
		super();
		this.setSerializerProvider(new CustomSerializerProvider());
		
	}

}

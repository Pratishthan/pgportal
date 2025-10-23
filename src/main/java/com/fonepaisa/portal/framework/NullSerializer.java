package com.fonepaisa.portal.framework;

import java.io.IOException;

import org.apache.log4j.Logger;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

public class NullSerializer extends JsonSerializer<Object>
{
	static Logger log = Logger.getLogger(NullSerializer.class.getName());	
	
	public void serialize(Object value, JsonGenerator jgen,
			SerializerProvider provider)
					throws IOException, JsonProcessingException
	{
		if (value.getClass().equals(String.class) ){
			jgen.writeString("");	
		}		
	}
}

package com.fonepaisa.portal.framework;

import org.apache.log4j.Logger;

import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.ser.DefaultSerializerProvider;
import com.fasterxml.jackson.databind.ser.SerializerFactory;
public class CustomSerializerProvider extends DefaultSerializerProvider {
	static Logger log = Logger.getLogger(CustomSerializerProvider.class.getName());	
	
    /**
	 * 
	 */
	private static final long serialVersionUID = -58569318582178253L;

	public CustomSerializerProvider() {
        super();
        
	}

    public CustomSerializerProvider(CustomSerializerProvider provider, SerializationConfig config,
            SerializerFactory jsf) {
        super(provider, config, jsf);
    }

    @Override
    public CustomSerializerProvider createInstance(SerializationConfig config, SerializerFactory jsf) {
    	return new CustomSerializerProvider(this, config, jsf);
        
    }

    @Override
    public JsonSerializer<Object> findNullValueSerializer(BeanProperty property) throws JsonMappingException {
    	log.error("FINDNULLVALUESERIALIZER");
    	if (property.getType().getRawClass().equals(String.class))
            return Serializers.EMPTY_STRING_SERIALIZER_INSTANCE;
        else
            return super.findNullValueSerializer(property);
    }
}

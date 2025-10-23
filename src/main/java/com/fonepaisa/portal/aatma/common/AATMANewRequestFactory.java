package com.fonepaisa.portal.aatma.common;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

@Component
public class AATMANewRequestFactory {
	@Autowired
    private List<AATMARequestInterface> services;

    private static final Map<String, AATMARequestInterface> aatmaRequestCache = new HashMap<>();
    
    @PostConstruct
    public void initServiceCache() {
        for(AATMARequestInterface service : services) {
        	aatmaRequestCache.put(service.getType(), service);
        }
    }
	public AATMARequestInterface getAATMARequestHandler(String msgName) {
		AATMARequestInterface service = aatmaRequestCache.get(msgName);
        if(service == null) throw new RuntimeException("Unknown service type: " + msgName);
        return service;
	}

}

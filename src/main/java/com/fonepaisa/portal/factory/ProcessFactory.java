package com.fonepaisa.portal.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.interfaces.ProcessRequestInterface;


@Service
public class ProcessFactory {
	@Autowired
    private List<ProcessRequestInterface> services;

    private static final Map<String, ProcessRequestInterface> processCache = new HashMap<>();
    
    @PostConstruct
    public void initServiceCache() {
        for(ProcessRequestInterface service : services) {
            processCache.put(service.getType(), service);
        }
    }
	public ProcessRequestInterface getService(String msgName) {
		ProcessRequestInterface service = processCache.get(msgName);
        if(service == null) throw new RuntimeException("Unknown service type: " + msgName);
        return service;
	}

}

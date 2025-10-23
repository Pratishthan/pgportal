package com.fonepaisa.portal.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.interfaces.DaemonRequestInterface;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;


@Service
public class DaemonRequestFactory {
	@Autowired
    private List<DaemonRequestInterface> services;

    private static final Map<String, DaemonRequestInterface> daemonProcessCache = new HashMap<>();
    
    @PostConstruct
    public void initServiceCache() {
        for(DaemonRequestInterface service : services) {
        	daemonProcessCache.put(service.getType(), service);
        }
    }
	public DaemonRequestInterface getService(String msgName) {
		DaemonRequestInterface service = daemonProcessCache.get(msgName);
        return service;
	}

}

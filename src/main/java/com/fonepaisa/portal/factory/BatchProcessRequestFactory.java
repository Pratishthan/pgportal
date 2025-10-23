package com.fonepaisa.portal.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;


import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.handler.BaseBatchProcessHandler;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;


@Service
public class BatchProcessRequestFactory {
	@Autowired
    private List<BatchProcessRequestInterface> services;

	static Logger log = Logger.getLogger(BatchProcessRequestFactory.class);
	private static final Map<String, BatchProcessRequestInterface> batchProcessCache = new HashMap<>();
    
    @PostConstruct
    public void initServiceCache() {
        for(BatchProcessRequestInterface service : services) {
        	batchProcessCache.put(service.getType(), service);
        }
    }
	public BatchProcessRequestInterface getService(String msgName) {
		log.info("getting data "+msgName);
		BatchProcessRequestInterface service = batchProcessCache.get(msgName);
        return service;
	}

}

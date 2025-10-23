package com.fonepaisa.portal.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.interfaces.QryInterface;
import com.fonepaisa.portal.interfaces.ReportInterface;


@Service
public class ReportFactory {
	@Autowired
    private List<ReportInterface> services;

    private static final Map<String, ReportInterface> reportCache = new HashMap<>();
    
    @PostConstruct
    public void initServiceCache() {
        for(ReportInterface service : services) {
            reportCache.put(service.getType(), service);
        }
    }
	public ReportInterface getService(String msgName) {
		ReportInterface service = reportCache.get(msgName);
        if(service == null) throw new RuntimeException("Unknown service type: " + msgName);
        return service;
	}

}

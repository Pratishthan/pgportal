package com.fonepaisa.portal.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.interfaces.InquiryRequestInterface;


@Service
public class InquiryRequestFactory {
	@Autowired
    private List<InquiryRequestInterface> services;

    private static final Map<String, InquiryRequestInterface> inquiryCache = new HashMap<>();
    
    @PostConstruct
    public void initServiceCache() {
        for(InquiryRequestInterface service : services) {
            inquiryCache.put(service.getType(), service);
        }
    }
	public InquiryRequestInterface getService(String msgName) {
		InquiryRequestInterface service = inquiryCache.get(msgName);
        if(service == null) throw new RuntimeException("Unknown service type: " + msgName);
        return service;
	}

}

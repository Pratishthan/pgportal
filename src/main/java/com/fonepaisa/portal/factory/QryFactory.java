package com.fonepaisa.portal.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.interfaces.QryInterface;


@Service
public class QryFactory {
	@Autowired
    private List<QryInterface> services;

    private static final Map<String, QryInterface> queryCache = new HashMap<>();
    
    @PostConstruct
    public void initServiceCache() {
        for(QryInterface service : services) {
            queryCache.put(service.getType(), service);
        }
    }
	public QryInterface getService(String msgName) {
		QryInterface service = queryCache.get(msgName);
        if(service == null) throw new RuntimeException("Unknown service type: " + msgName);
        return service;
	}

}

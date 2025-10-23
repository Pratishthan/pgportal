package com.fonepaisa.portal.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;


@Service
public class FileMaintenanceFactory {
	@Autowired
    private List<FileMaintenanceInterface> services;

    private static final Map<String, FileMaintenanceInterface> fileMaintenanceCache = new HashMap<>();
    
    @PostConstruct
    public void initServiceCache() {
        for(FileMaintenanceInterface service : services) {
            fileMaintenanceCache.put(service.getType(), service);
        }
    }
	public FileMaintenanceInterface getService(String msgName) {
		FileMaintenanceInterface service = fileMaintenanceCache.get(msgName);
		
		return service;
	}

}

package com.fonepaisa.portal.handler;
import java.util.HashMap;

import jakarta.annotation.PostConstruct;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.controller.UIController;
import com.fonepaisa.fpportal.service.UIService;
@Component
public class Monitor {
	@Autowired
	UIService service;
    @PostConstruct
    public void init() {
    	// Create merchant id name Hashmap if this sturcture does not exiist
    	if(UIController.merchant_hashmap == null){
    		UIController.merchant_hashmap = new HashMap<String,Object>();
    		service.generateMerchantInfoHM();
    	}  		
    }
}
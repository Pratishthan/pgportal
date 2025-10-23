package com.fonepaisa.fpportal.util;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.fonepaisa.fpportal.handler.DashboardTxnHandler;
import com.fonepaisa.fpportal.service.UIService;

public class Luhn {
	static Logger log = Logger.getLogger(DashboardTxnHandler.class.getName());
	 @Autowired
	public static String generateLuhnValue(int serial_num) {
		DateFormat df = new SimpleDateFormat("ssdd");
		int lastMerchSerial =  0;
		lastMerchSerial=serial_num;
		//TODO write code to fetch last merchant serial id
		String currdate = df.format(new Date());
		currdate = currdate + String.valueOf(lastMerchSerial + 1);
		int sum = 0;
        boolean alternate = true;
		for(int i = currdate.length() - 1 ; i >= 0 ; i--) {
			int x = currdate.charAt(i) - '0';
			if (alternate) {
				x *= 2;
				if(x > 9) {
					x -= 9;
				}
			}
			sum += x;
            alternate = !alternate;
		}
		sum = sum % 10 == 0 ? 0 : 10 - (sum % 10);
		return currdate + String.valueOf(sum);
	}
	
	    public static boolean validateLuhnValue(String str) {
			int sum = 0;
	        boolean alternate = false;
	        for (int i = str.length() - 1; i >= 0; i--){
	        	char c = str.charAt(i);
	        	if(c > '9' || c < '0') {
	        		return false;
	        	}
	        	int n = c - '0';
	            if (alternate){
	            	 n *= 2;
	                 if (n > 9){
	                	 n = (n % 10) + 1;
	                 }
	            }
	            sum += n;
	            alternate = !alternate;
	        }
	        return (sum % 10 == 0);
		}
}
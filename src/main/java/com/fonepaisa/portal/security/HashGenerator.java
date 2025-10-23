package com.fonepaisa.portal.security;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


public class HashGenerator {
	
	static MessageDigest digest=null;

	
	public static byte[] generateHash(byte[] message,String hashalg) throws NoSuchAlgorithmException {
		if(digest==null){
		    try {
		    		digest = MessageDigest.getInstance(hashalg);      //setting the algorithm to be used and set only once using static variable because its ccostly to set it each time

		    	} catch (NoSuchAlgorithmException e1) {
		    		e1.printStackTrace();
		    		throw e1;
		    	}
    	}
       digest.reset();          // clear the message field so that its not set full object every time its called 
       return digest.digest(message);
	}
}

package com.fonepaisa.fpportal.common;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.fonepaisa.portal.common.Constants;

public class GenerateMsgId  {
        private static SecureRandom random = new SecureRandom();
        
        public static String generate() {
        	 	Date date= new Date();
             	SimpleDateFormat tf = new SimpleDateFormat(Constants.PREFIX_DATE_FORMAT);
                String addendum=new BigInteger(130,random).toString(8);
                String session=addendum.substring(0,4)+tf.format(date);
                return session;
        }

}

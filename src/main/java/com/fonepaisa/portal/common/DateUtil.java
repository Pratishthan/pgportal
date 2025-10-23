package com.fonepaisa.portal.common;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.exception.PortalException;

public class DateUtil {
	private static Logger log = Logger.getLogger(DateUtil.class);
	private static final Map<String, String> DATE_FORMAT_REGEXPS = new HashMap<String, String>() {/**
		 * 
		 */
		private static final long serialVersionUID = 6359805835237028087L;

	{
		put("^\\d{1,2}-\\d{1,2}-\\d{4}\\s\\d{1,2}:\\d{2}:\\d{2}$", "dd-MM-yyyy HH:mm:ss");
		put("^\\d{4}-\\d{1,2}-\\d{1,2}\\s\\d{1,2}:\\d{2}:\\d{2}$", "yyyy-MM-dd HH:mm:ss");
		put("^\\d{1,2}/\\d{1,2}/\\d{4}\\s\\d{1,2}:\\d{2}:\\d{2}$", "dd/MM/yyyy HH:mm:ss");	
		put("^\\d{4}/\\d{1,2}/\\d{1,2}\\s\\d{1,2}:\\d{2}:\\d{2}$", "yyyy/MM/dd HH:mm:ss");
		put("^\\d{1,2}\\s[a-z]{3}\\s\\d{4}\\s\\d{1,2}:\\d{2}:\\d{2}$", "dd MMM yyyy HH:mm:ss");
		put("^\\d{1,2}\\s[a-z]{4,}\\s\\d{4}\\s\\d{1,2}:\\d{2}:\\d{2}$", "dd MMMM yyyy HH:mm:ss");
		put("^\\d{1,2}-\\d{1,2}-\\d{2}\\s\\d{1,2}:\\d{2}:\\d{2}$", "dd-MM-yy HH:mm:ss");
		put("^\\d{1,2}/\\d{1,2}/\\d{2}\\s\\d{1,2}:\\d{2}:\\d{2}$", "dd/MM/yy HH:mm:ss");	
		put("^\\d{1,2}\\s[a-z]{3}\\s\\d{2}\\s\\d{1,2}:\\d{2}:\\d{2}$", "dd MMM yy HH:mm:ss");
		put("^\\d{1,2}\\s[a-z]{4,}\\s\\d{2}\\s\\d{1,2}:\\d{2}:\\d{2}$", "dd MMMM yy HH:mm:ss");
		
		put("^\\d{1,2}-\\d{1,2}-\\d{4}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "dd-MM-yyyy hh:mm:ss aa");
		put("^\\d{4}-\\d{1,2}-\\d{1,2}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "yyyy-MM-dd hh:mm:ss aa");
		put("^\\d{1,2}/\\d{1,2}/\\d{4}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "dd/MM/yyyy hh:mm:ss aa");	
		put("^\\d{4}/\\d{1,2}/\\d{1,2}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "yyyy/MM/dd hh:mm:ss aa");
		put("^\\d{1,2}\\s[a-z]{3}\\s\\d{4}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "dd MMM yyyy hh:mm:ss aa");
		put("^\\d{1,2}\\s[a-z]{4,}\\s\\d{4}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "dd MMMM yyyy hh:mm:ss aa");
		put("^\\d{1,2}-\\d{1,2}-\\d{2}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "dd-MM-yy hh:mm:ss aa");
		put("^\\d{1,2}/\\d{1,2}/\\d{2}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "dd/MM/yy hh:mm:ss aa");	
		put("^\\d{1,2}\\s[a-z]{3}\\s\\d{2}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "dd MMM yy hh:mm:ss aa");
		put("^\\d{1,2}\\s[a-z]{4,}\\s\\d{2}\\s\\d{1,2}:\\d{2}:\\d{2}\\s[a,A,p,P][m,M]$", "dd MMMM yy hh:mm:ss aa");
		
		put("^\\d{1,2}\\s[a-z]{3}\\s\\d{4}$", "dd MMM yyyy");
		put("^\\d{1,2}\\s[a-z]{4,}\\s\\d{4}$", "dd MMMM yyyy");
		put("^\\d{1,2}-\\d{1,2}-\\d{4}$", "dd-MM-yyyy");
		put("^\\d{4}-\\d{1,2}-\\d{1,2}$", "yyyy-MM-dd");
		put("^\\d{1,2}/\\d{1,2}/\\d{4}$", "dd/MM/yyyy");
		put("^\\d{4}/\\d{1,2}/\\d{1,2}$", "yyyy/MM/dd");
		put("^\\d{1,2}\\s[a-z]{3}\\s\\d{2}$", "dd MMM yy");
		put("^\\d{1,2}\\s[a-z]{4,}\\s\\d{2}$", "dd MMMM yy");
		put("^\\d{1,2}-\\d{1,2}-\\d{2}$", "dd-MM-yy");
		put("^\\d{1,2}/\\d{1,2}/\\d{2}$", "dd/MM/yy");
		put("^\\d{8}$", "yyyyMMdd");
		put("^\\d{14}$", "yyyyMMddHHmmss");
		put("^\\d{8}\\s\\d{6}$", "yyyyMMdd HHmmss");
		put("^\\d{12}$", "yyyyMMddHHmm");
		put("^\\d{8}\\s\\d{4}$", "yyyyMMdd HHmm");
		put("^\\d{1,2}-\\d{1,2}-\\d{4}\\s\\d{1,2}:\\d{2}$", "dd-MM-yyyy HH:mm");
		put("^\\d{4}-\\d{1,2}-\\d{1,2}\\s\\d{1,2}:\\d{2}$", "yyyy-MM-dd HH:mm");
		put("^\\d{1,2}/\\d{1,2}/\\d{4}\\s\\d{1,2}:\\d{2}$", "dd/MM/yyyy HH:mm");
		put("^\\d{4}/\\d{1,2}/\\d{1,2}\\s\\d{1,2}:\\d{2}$", "yyyy/MM/dd HH:mm");
		put("^\\d{1,2}\\s[a-z]{3}\\s\\d{4}\\s\\d{1,2}:\\d{2}$", "dd MMM yyyy HH:mm");
		put("^\\d{1,2}\\s[a-z]{4,}\\s\\d{4}\\s\\d{1,2}:\\d{2}$", "dd MMMM yyyy HH:mm");
		put("^\\d{1,2}-\\d{1,2}-\\d{2}\\s\\d{1,2}:\\d{2}$", "dd-MM-yy HH:mm");
		put("^\\d{1,2}/\\d{1,2}/\\d{2}\\s\\d{1,2}:\\d{2}$", "dd/MM/yy HH:mm");
	
	}};
	private static String getDateFormatFromString(String dateTimeStr){
		int i=0;
		
		for (String regexp : DATE_FORMAT_REGEXPS.keySet()) {
			i++;
			//log.info("test "+DATE_FORMAT_REGEXPS.get(regexp)+"-"+i);
			if (dateTimeStr.toLowerCase().matches(regexp)) {
				//log.info("RegExp "+DATE_FORMAT_REGEXPS.get(regexp)+"-"+i);
				return DATE_FORMAT_REGEXPS.get(regexp);
			}
		}
		return null;
	}
	public static Date getDateFromString(String dateTimeStr,String pattern ) throws ParseException {
		try {
			//log.info("TOREMOVED, Date :"+dateTimeStr+"pattern :"+pattern);
			return new SimpleDateFormat(pattern).parse(dateTimeStr);
		} catch (ParseException e) {
			//log.info("TOREMOVED, Alternative flow Date :"+dateTimeStr+"pattern :"+pattern);
			String format=getDateFormatFromString(dateTimeStr);
			
			if(format != null){
					return new SimpleDateFormat(format).parse(dateTimeStr);
				
			}
			//log.info("TOREMOVED, Alternative flow Date :"+dateTimeStr+"no pattern :");
			return null;
		}
	}
}

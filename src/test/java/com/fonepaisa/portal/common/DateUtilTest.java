package com.fonepaisa.portal.common;

import static org.junit.Assert.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.Test;

import com.fonepaisa.portal.exception.PortalException;

public class DateUtilTest {
	private void parseDate(String dateTimeStr,String pattern){
			Date date;
			try {
				date = DateUtil.getDateFromString(dateTimeStr,pattern);
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MMM/yyyy HH:mm:ss");
				System.out.println("Date "+dateTimeStr+ "pattern :"+pattern+ "formatted date"+formatter.format(date));
				System.out.println("----------------------------------");
			
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
		
		
	}
	@Test
	public void test() {
		parseDate("31/12/2018","dd/MM/yyyy");
		parseDate("31-12-2018","yyyy/dd/MM");
		parseDate("31/12/2018 12:45:01","dd/MM/yyyy HH:mm:ss");
		parseDate("31/12/2018","dd/MM/yyyy HH:mm:ss");
		parseDate("31/12/18 23:17","dd/MM/yyyy HH:mm:ss");
		parseDate("12/31/18","MM/dd/yy");
		parseDate("31/12/18 11:17:12 PM","dd-MM-yyyy HH:mm:ss");
		
	}

}

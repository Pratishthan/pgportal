package com.fonepaisa.portal.common;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class GenerateShortCode {
	private char[] allowed_chars = {'W','X','M','N','F','V','Y','G','H','B','C','D','J','K','L','P','Q','R','S','T','Z'};
	
	public int[] toBase21(long diff) {
		int []arr = new int[6];
		for(int i = 5; i >= 0; i--) {
			arr[i] = (int)diff % 21;
			diff /= 21;
		}
		return arr;
	}
	
	public Long stringToInt(String merch_id) {
		Long num = 0L;
		for(int i = merch_id.length() - 1; i >= 0; i--) {
			num += (merch_id.charAt(i) - '0')*100;
		}
		return num;
	}
	
	public String nextMerchantId(String curr) {
		char c = curr.charAt(0);
		int num = Integer.parseInt(curr.substring(1));
		int num1 = num + 1, count = 0;
		while (num1 > 9 && num1 % 10 == 0) {
			count++;
			num1 /= 10;
		}
		if(num1 == 1) {
			if(c == 'Z') {
				c = 'A';
				num += 1;
			} else {
				c = (char) (c + 1);
				num = (int) Math.pow(10, count-1);
			}
		} else {
			num += 1;
		}
		System.out.println("_____-: " + c + Integer.toString(num));
		return c + Integer.toString(num);
	}
	
	public String generateShortCode(String next) {
		SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");

	    //Setting dates
	    try {
			Date date1 = dates.parse("2016-12-29");
			Date todayDate = new Date();
			//Comparing dates
            long difference = Math.abs(date1.getTime() - todayDate.getTime());
            long differenceDates = difference / (24 * 60 * 60 * 1000);

            //Convert long to String
            String dayDifference = Long.toString(differenceDates);

            int []arr = this.toBase21(Integer.parseInt(next) + differenceDates*1000);
            String s = "";
            for(int i : arr) {
            	s += allowed_chars[i];
            	//System.out.print(i + " ");
            }
            System.out.println(s);
            return s;
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Date todayDate = new Date();
		return null;
	}
	/*public static void main(String []args) {
		GenerateShortCode gen = new GenerateShortCode();
		for(int i=0; i<5; i++) {
			gen.generateShortCode("M0001", i);
		}
	}*/
}
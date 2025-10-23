package com.fonepaisa.portal.common;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;

import org.apache.commons.io.IOUtils;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.junit.Test;

public class JSONUtilTest {

	@Test
	public void testReadJson() throws IOException, ParseException{
		long fileReadStart = Instant.now().toEpochMilli();
		InputStream is = new FileInputStream("/Users/pradoshnair/Downloads/MESSAGE_LOG");
        String jsonTxt = IOUtils.toString(is, "UTF-8");
        long fileReadEnd = Instant.now().toEpochMilli();
        System.out.println("TIME TAKEN to READ :"+(  fileReadEnd - fileReadStart));
        long start = Instant.now().toEpochMilli();
        org.json.JSONObject json = new org.json.JSONObject(jsonTxt); 
        long end = Instant.now().toEpochMilli();
        long timetaken=end - start;
        System.out.println("TIME TAKEN TO GET ORG.JSON"+ timetaken);
        long start1 = Instant.now().toEpochMilli();
        org.json.simple.JSONObject simplejson = (JSONObject) new JSONParser().parse(jsonTxt); 
        long end1 = Instant.now().toEpochMilli();
        long timetaken1=(end1 - start1);
        System.out.println("TIME TAKEN TO GET ORG.SIMPLE.JSON"+ timetaken1);
        if (timetaken > timetaken1){
        	System.out.println("ORG.SIMPLE.JSON less time by"+ (timetaken-timetaken1));
        }
        else {
        	System.out.println("ORG.JSON less time by"+ (timetaken1-timetaken));
        }
	}

}

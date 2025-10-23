package com.fonepaisa.portal.common;

import static org.junit.Assert.*;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.junit.Test;

import com.fonepaisa.portal.exception.PortalException;

public class FileHandlerUtilTest {

	public static JSONArray getJsonArrayFromFile(String resourceFile) throws Exception{
		InputStream inputStream = FileHandlerUtilTest.class.getClassLoader().getResourceAsStream(resourceFile);
		if (inputStream != null){
			BufferedReader bR = new BufferedReader(  new InputStreamReader(inputStream));
			String line = "";

			StringBuilder responseStrBuilder = new StringBuilder();
			try {
				while((line =  bR.readLine()) != null){
					responseStrBuilder.append(line);
				}
				inputStream.close();

				return (JSONArray) new JSONParser().parse((responseStrBuilder.toString()));
			} catch (Exception e) {
				throw e;
			}
		}
		return null;
	}
	public static JSONObject getJsonObjectFromFile(String resourceFile) throws Exception{
		System.out.println("File Name"+resourceFile);
		InputStream inputStream = FileHandlerUtilTest.class.getClassLoader().getResourceAsStream(resourceFile);
		if (inputStream != null){
			BufferedReader bR = new BufferedReader(  new InputStreamReader(inputStream));
			String line = "";

			StringBuilder responseStrBuilder = new StringBuilder();
			try {
				while((line =  bR.readLine()) != null){
					responseStrBuilder.append(line);
				}
				inputStream.close();

				return (JSONObject) new JSONParser().parse((responseStrBuilder.toString()));
			} catch (Exception e) {
				throw e;
			}
		}
		return null;

	}	

	@Test
	public void testGetRequests() {
		try {
			JSONObject requests=FileHandlerUtil.getRequests(FileHandlerUtilTest.getJsonObjectFromFile("msg.json"),"requests.requests",FileHandlerUtilTest.getJsonObjectFromFile("idxmap.json"));
			System.out.println(requests.toJSONString());
		} catch (PortalException e) {
			e.printStackTrace();
			fail("Unable to get header index");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	@Test
	public void testMergeFiles() {
		try {
			JSONArray requests=FileHandlerUtil.mergeFileRecords(FileHandlerUtilTest.getJsonArrayFromFile("filerec.json"),FileHandlerUtilTest.getJsonObjectFromFile("idxmap.json"),FileHandlerUtilTest.getJsonObjectFromFile("req.json"));
			System.out.println(requests.toJSONString());
		} catch (PortalException e) {
			e.printStackTrace();
			fail("Unable to get header index");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	@Test
	public void testGetFileNameObj() {
		JSONObject inputJson=new JSONObject();
		JSONObject val_1=new JSONObject();
		JSONObject val=new JSONObject();
		val_1.put("key1","test");
		val.put("key",val_1);
		inputJson.put("msg", val);
		String pattern="PayOut_|__CURRENT_DATE__||msg.key.key1|abcd|__RANDOM__|";
		String fileName=FileHandlerUtil.getFileName(pattern, inputJson);
		System.out.println(fileName);
	}
	
	@Test
	public void testGetFileNameArray() {
		JSONObject inputJson=new JSONObject();
		JSONObject val_1=new JSONObject();
		JSONObject val=new JSONObject();
		val_1.put("key1","test");
		val.put("key",val_1);
		
		inputJson.put("msg", val);
		String pattern="PayOut_|{CURRENT_DATE}||msg.key.key1|";
		String fileName=FileHandlerUtil.getFileName(pattern, inputJson);
		System.out.println(fileName);
	}
}

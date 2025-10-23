package com.fonepaisa.fpportal.branch;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.opencsv.CSVReader;
public class CsvFileCheck {
	static Logger logger = Logger.getLogger(CsvFileCheck.class);
	public static String isFileExists()
	{
		String flag="false"; 
		String csvFileUploadLocation;
		try {
			PropertyUtil propertyUtil = new PropertyUtil();
			csvFileUploadLocation = propertyUtil.getProperyValue(Constants.CSV_UPLOAD_LOCATION); 
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			Date date = new Date();
			String time = sdf.format(date);
			/* to check the file is already exists  */
			File folder = new File(csvFileUploadLocation);
			File[] listOfFiles = folder.listFiles();
			for (int i = 0; i < listOfFiles.length; i++) {
			      if (listOfFiles[i].isFile()) {
			    	  logger.info(listOfFiles[i].getName());
				    	String f=listOfFiles[i].getName().toString();
				    	if(f.equals(time+".csv"))
				    	{
				    		flag= "true";
				    		break;
				    	}
			      }
				}
			}
		catch(Exception e)
		{
		logger.info("error > "+e);	
		}
		return flag;
		}
	public static String hasRecords(String csvFile) throws IOException
	{
		CSVReader csvReader = new CSVReader(new FileReader(csvFile));
		List<?> content = csvReader.readAll();
		csvReader.close();
		if(content.size()> 1)
		{
			   return "true";
		}
		else
		{
			return "No records found in uploaded Credits CSV file";
		}
		
	}
}

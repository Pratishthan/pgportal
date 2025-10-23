package com.fonepaisa.portal.common;

import java.io.BufferedInputStream;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.OfficeXmlFileException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.plugins.PluginModule;
import com.fonepaisa.portal.plugins.UploadPluginInterface;
import com.opencsv.CSVReader;

public class FileHandlerUtil {
	private static Logger log = Logger.getLogger(FileHandlerUtil.class);
	private static String formatColumnHeader(String header){

		return header.trim().toUpperCase().replaceAll(" ","_");
	}
	private static void validateHeaders(JSONArray headers, JSONArray headersKeys) throws PortalException{
		if(headers == null){
			throw new PortalException(PortalException.INVALID_UPLOAD_FILE_FORMAT);
		}
		if (headers.size() != headersKeys.size()){
			throw new PortalException(PortalException.INVALID_UPLOAD_FILE_FORMAT);
		}
		for (int i=0;i < headers.size();i++){
			String tmp1=(String) headers.get(i);
			String tmp2=formatColumnHeader((String)headersKeys.get(i));
			if (tmp1.equalsIgnoreCase(tmp2)==false){
				log.info(tmp1+" order does not match with "+tmp2);
				throw new PortalException(PortalException.INVALID_UPLOAD_FILE_FORMAT);
			}
		}
	}
	@SuppressWarnings("unchecked")
	public static JSONObject getContent(PortalSession portalSession,
			MultipartHttpServletRequest multipartRequest, String event, String instn_id) throws PortalException {

		JSONObject content = new JSONObject();
		MultipartFile multipartFile = multipartRequest.getFile("file");
		JSONObject fileContent=null;
		log.debug("File Name:::"+multipartFile.getOriginalFilename()+ " Extension::::::"+FilenameUtils.getExtension(multipartFile.getOriginalFilename()));
		JSONObject templateObj=null;
		try{
			templateObj=fetchTemplateJSON(portalSession,event,instn_id);

			if (FilenameUtils.getExtension(multipartFile.getOriginalFilename()).equals("xlsx")) {
				fileContent= getContentFromXLSX(portalSession,multipartFile,getFileFormat(templateObj));

			} else if (FilenameUtils.getExtension(multipartFile.getOriginalFilename()).equals("xls")) {
				fileContent= getContentFromXLS(portalSession,multipartFile,getFileFormat(templateObj));
			} else {
				fileContent= getContentFromCSV(portalSession,multipartFile,getFileFormat(templateObj));
			}
		}
		catch(Exception e){
			log.info(LoggerUtil.getStackTrace(e));
			throw e;
		}
		content.put(UploadConstants.CONTENT_TYPE,multipartFile.getContentType());
		content.put(UploadConstants.FILE_NAME,multipartFile.getOriginalFilename());
		content.put(UploadConstants.SIZE,multipartFile.getSize());
		content.put(UploadConstants.NAME,multipartFile.getName());
		JSONArray headersKeys=null;
		JSONObject fileMeta = (JSONObject) fileContent.get(UploadConstants.FILEMETA);
		JSONArray records = (JSONArray) fileContent.get(UploadConstants.RECORDS);
		boolean multisheet =(boolean) fileMeta.get(UploadConstants.MULTISHEETS);
		JSONObject fileFormat=(JSONObject) templateObj.get(UploadConstants.FILE_FORMAT);
		if(multisheet==false){
			if (templateObj != null){
				if (fileFormat != null){
					headersKeys=fetchHeaderKeys(fileFormat,null);
				}
			}
			if (headersKeys != null){
				JSONArray headers=fetchHeaders(fileMeta,null);
				validateHeaders(headers,headersKeys);
			}
		}
		else {
			JSONArray sheets = (JSONArray) fileMeta.get(UploadConstants.SHEETS);
			if(sheets != null){
				for ( int j=0; j < sheets.size();j++){
					JSONObject sheetInfo=(JSONObject) sheets.get(j);

					headersKeys=fetchHeaderKeys(fileFormat,(String)sheetInfo.get(UploadConstants.SHEET_NAME));
					if (headersKeys != null){
						JSONArray headers= (JSONArray) sheetInfo.get(UploadConstants.HEADERS);	
						validateHeaders(headers,headersKeys);	
					}
				}
			}
		}
		content.put(UploadConstants.FILEMETA, fileMeta);
		content.put(UploadConstants.CONTENT, records);

		return content;
	}


	private static JSONArray fetchHeaders(JSONObject fileMeta, String  sheetName) {

		if(CommonUtil.isSet(sheetName)){
			JSONArray sheets = (JSONArray) fileMeta.get(UploadConstants.SHEETS);
			if(sheets != null){
				for ( int i=0; i < sheets.size();i++){
					JSONObject sheetInfo=(JSONObject) sheets.get(i);
					if(sheetName.equalsIgnoreCase((String) sheetInfo.get(UploadConstants.SHEET_NAME))){
						return (JSONArray) sheetInfo.get(UploadConstants.HEADERS);	
					}

				}
			}


		}
		else {
			JSONArray sheets = (JSONArray) fileMeta.get(UploadConstants.SHEETS);
			if(sheets != null){
				if ( sheets.size() > 0){
					JSONObject sheetInfo=(JSONObject) sheets.get(0);
					return (JSONArray) sheetInfo.get(UploadConstants.HEADERS);	

				}
			}
		}
		return (JSONArray) fileMeta.get(UploadConstants.HEADERS);	
	}
	private static JSONArray fetchHeaderKeys(JSONObject fileFormat,String sheetName) {
		if(sheetName==null){
			if (fileFormat.containsKey(UploadConstants.HEADER_KEYS)){
				return (JSONArray) fileFormat.get(UploadConstants.HEADER_KEYS);
			}
			JSONObject sheetInfo=getSheetInfo(fileFormat,sheetName);
			if(sheetInfo !=null){
				if (sheetInfo.containsKey(UploadConstants.HEADER_KEYS)){
					return (JSONArray) sheetInfo.get(UploadConstants.HEADER_KEYS);
				}	
			}
		}

		return null;
	}
	private static JSONObject getSheetInfo(JSONObject fileFormat,
			String sheetName) {
		JSONObject sheetsInfo=(JSONObject) fileFormat.get(UploadConstants.SHEETINFO);
		if(sheetsInfo==null){
			return null;

		}
		JSONObject sheetInfo=null;
		if(CommonUtil.isSet(sheetName)){	
			sheetInfo=(JSONObject) sheetsInfo.get(sheetName);
		}
		if(sheetInfo == null){
			return (JSONObject) sheetsInfo.get(UploadConstants.DEFAULT);
		}
		else {
			return sheetInfo;
		}
	}
	@SuppressWarnings("unchecked")
	private static JSONObject getFileFormat(JSONObject templateObj) {
		JSONObject fileFormat=(JSONObject) templateObj.get(UploadConstants.FILE_FORMAT);
		if(fileFormat != null){
			return fileFormat;
		}
		fileFormat=new JSONObject();
		fileFormat.put(UploadConstants.MULTISHEETS, Constants.NO);
		JSONObject dfltObject = new JSONObject();
		long i=1;
		dfltObject.put(UploadConstants.STARTS_AT,i);
		JSONObject sheetInfo = new JSONObject();
		sheetInfo.put(UploadConstants.DEFAULT, dfltObject);
		fileFormat.put(UploadConstants.SHEETINFO, sheetInfo);
		return fileFormat;
	}
	@SuppressWarnings("unchecked")
	private static JSONObject getContentFromCSV(PortalSession portalSession,
			MultipartFile multipartFile, JSONObject template) throws PortalException {
		JSONObject workBookMeta=new JSONObject();
		boolean multiSheets = doesMultiSheetExist(template);
		JSONArray sheetArray=new JSONArray();

		if (multiSheets){
			throw new PortalException(PortalException.INVALID_FILE);
		}
		try {
			CSVReader csvReader = new CSVReader(new InputStreamReader(multipartFile.getInputStream(), "UTF-8"));
			List<?> csvData = csvReader.readAll();
			csvReader.close();
			JSONObject fileContent=new JSONObject();
			
			JSONArray headerArray= getHeaders(template);
			int startnum=0;
			if(headerArray == null) {
				headerArray = new JSONArray();	
				String[] csvHeaderData = (String[])csvData.get(0);
				for(int i=0 ; i<csvHeaderData.length ; i++) {
					String columnHeader =  csvHeaderData[i].trim().toUpperCase();
					if (CommonUtil.isSet(columnHeader)){
						headerArray.add(formatColumnHeader(columnHeader));
					}
				}
				startnum++;
			}
			JSONArray content=new JSONArray();
			int rec_num=0;
			for(int i=startnum ; i<csvData.size() ; i++) {
				String [] rowData = (String[])csvData.get(i);
				String row = "";
				for (String s : rowData) {
					row += s + ",";
				}
				String tmprow = row.replaceAll(" ", "");
				if(!CommonUtil.regexValidation(tmprow, Constants.INVALID_BLANK_CSV_ROW)){
					continue;
				}
				JSONObject record = new JSONObject();
				try{
					for(int j=0;j< headerArray.size();j++) {
						String value=null;
						if (j >= rowData.length){
							value="";
						}
						else{
							value=rowData[j];
							if (value == null){
								value="";
							}
						}
						record.put(headerArray.get(j),value);	
					}
					content.add(rec_num,record);
					rec_num++;
				}catch(Exception e){
					log.info(LoggerUtil.getStackTrace(e, portalSession));
					throw new PortalException(PortalException.INVALID_COLUMNS);
				}
			}
			JSONObject sheetMetaInfo = new JSONObject();
			sheetMetaInfo.put(UploadConstants.HEADERS,headerArray);
			sheetMetaInfo.put(UploadConstants.SHEET_NAME,UploadConstants.CSV_SHEET);
			sheetMetaInfo.put(UploadConstants.START_NUM, 0);
			if(rec_num==0){
				sheetMetaInfo.put(UploadConstants.END_NUM, 0);
			}
			else {
				sheetMetaInfo.put(UploadConstants.END_NUM, rec_num -1);
			}
			sheetArray.add(sheetMetaInfo);

			workBookMeta.put(UploadConstants.MULTISHEETS,multiSheets);
			workBookMeta.put(UploadConstants.SHEETS,sheetArray);
			fileContent.put(UploadConstants.FILEMETA,workBookMeta);
			fileContent.put(UploadConstants.RECORDS,content);
			return fileContent;

		} 
		catch (PortalException e) {
			throw e;
		}
		catch (Exception e) {
			log.fatal(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.INVALID_FILE);
		}
	}

	@SuppressWarnings("unchecked")
	private static JSONObject getContentFromXLSX(PortalSession portalSession,
			MultipartFile multipartFile, JSONObject uploadContent) throws PortalException {
		JSONObject workBookMeta=new JSONObject();
		JSONArray sheetArray=new JSONArray();
		boolean multiSheets = doesMultiSheetExist(uploadContent);
		try {
			// Get the workbook instance for XLSX file

			@SuppressWarnings("resource")
			XSSFWorkbook wb = new XSSFWorkbook(new BufferedInputStream(multipartFile.getInputStream()));
			Iterator<XSSFSheet> sheetIterator = wb.iterator();
			JSONObject fileContent= new JSONObject();
			JSONArray content = new JSONArray();
			int i=0;

			while (sheetIterator.hasNext()) {
				JSONArray headerArray=getHeaders(uploadContent);
				boolean isHeader=true;
				boolean firstRec=true;
				if(headerArray== null) {
					headerArray= new JSONArray();
					if(multiSheets==false){
						if(sheetArray.size() > 1){
							break;
							}
					}
						
				}
				else {
					isHeader=false;
				}
				
				// Get first sheet from the workbook
				XSSFSheet sheet = sheetIterator.next();
				String sheetName = sheet.getSheetName();

				long startNum=getStartingNumber(uploadContent,sheet.getSheetName());
				Row row;
				Cell cell;
				// Iterate through each rows from first sheet
				long rownum=0;
				boolean read=false;
				Iterator<Row> rowIterator = sheet.iterator();
				while (rowIterator.hasNext()) {
					row = rowIterator.next();
					rownum++;
					if (rownum==startNum){
						read=true;
					}
					if(read==false){
						continue;
					}

					boolean isBlank=true;
					JSONObject record= new JSONObject();
					for (int cn = 0; cn < row.getLastCellNum(); cn++) {

						String header=null;
						if (isHeader==false){
							if(cn < headerArray.size()){
								header=(String) headerArray.get(cn);
								if (CommonUtil.isSet(header)==false){
									continue;
								}
							}
							else {
								continue;
							}
						}
						cell = row.getCell(cn);
						if (cell == null) {
							if (isHeader){
								break;
							}
							else {
								record.put(header, "");
							}
						} else {
							switch (cell.getCellType()) {
							case Cell.CELL_TYPE_FORMULA:
								if (isHeader){
									throw new PortalException(PortalException.INVALID_FILE);
								}
								switch (cell.getCachedFormulaResultType()) {
								case Cell.CELL_TYPE_NUMERIC:
									isBlank=false;
									record.put(header,cell.getNumericCellValue());
									break;
								case Cell.CELL_TYPE_STRING:
									isBlank=false;
									record.put(header,cell.getRichStringCellValue());
									break;
								}
								break;
							case Cell.CELL_TYPE_BOOLEAN:
								if (isHeader){
									throw new PortalException(PortalException.INVALID_FILE);
								}
								isBlank=false;
								record.put(header,cell.getBooleanCellValue());
								break;

							case Cell.CELL_TYPE_NUMERIC:
								if (isHeader){
									throw new PortalException(PortalException.INVALID_FILE);
								}
								if (HSSFDateUtil.isCellDateFormatted(cell)) {
									isBlank=false;
									record.put(header,cell.getDateCellValue());

								} else {
									cell.setCellType(Cell.CELL_TYPE_STRING);
									isBlank=false;
									record.put(header, cell.getStringCellValue());
								}
								break;
							case Cell.CELL_TYPE_STRING:
								if (isHeader){

									headerArray.add(formatColumnHeader(cell.getStringCellValue()));
								}
								else {
									if (CommonUtil.isSet(cell.getStringCellValue())){
										isBlank=false;
										record.put(header, cell.getStringCellValue());
									}
									else {
										record.put(header, "");
									}
								}
								break;

							case Cell.CELL_TYPE_BLANK:
								if (isHeader==false){
									record.put(header,"");
								}
								break;

							default:
								if (isHeader==false){
									record.put(header,cell);
								}
							}
						}

					}
					if (isHeader){
						isHeader=false;
					}
					else {
						if (isBlank ==false){
							content.add(i,record);
							i++;
						}
					}
					if(firstRec==true){
						firstRec=false;
						if(sheetArray.size()>0){
							JSONObject sheetMetaInfo=(JSONObject) sheetArray.get(sheetArray.size()-1);
							sheetMetaInfo.put(UploadConstants.END_NUM, i-1);
						}
						JSONObject sheetMetaInfo = new JSONObject();
						sheetMetaInfo.put(UploadConstants.HEADERS,headerArray);
						sheetMetaInfo.put(UploadConstants.SHEET_NAME,sheetName);
						sheetMetaInfo.put(UploadConstants.START_NUM, i);
						sheetArray.add(sheetMetaInfo);
					}
				}

			}
			if(sheetArray.size()>0){
				JSONObject sheetMetaInfo=(JSONObject) sheetArray.get(sheetArray.size()-1);
				sheetMetaInfo.put(UploadConstants.END_NUM, i-1);
			}

			workBookMeta.put(UploadConstants.MULTISHEETS,multiSheets);
			workBookMeta.put(UploadConstants.SHEETS,sheetArray);
			fileContent.put(UploadConstants.FILEMETA,workBookMeta);
			fileContent.put(UploadConstants.RECORDS,content);
			return fileContent;
		}
		catch (PortalException e) {
			throw e;
		}
		catch (Exception e) {
			log.fatal(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.INVALID_FILE);
		}
	}

	@SuppressWarnings("unchecked")
	private static JSONObject getContentFromXLS(PortalSession portalSession,
			MultipartFile multipartFile,JSONObject template) throws PortalException {
		JSONObject workBookMeta=new JSONObject();

		JSONArray sheetArray=new JSONArray();

		boolean multiSheets = doesMultiSheetExist(template);

		try {

			// Get the workbook instance for XLSX file

			@SuppressWarnings("resource")

			HSSFWorkbook wb = new HSSFWorkbook(new BufferedInputStream(multipartFile.getInputStream()));
			JSONArray content = new JSONArray();
			JSONObject fileContent = new JSONObject();
			int i=0;
			int numberOfSheets=wb.getNumberOfSheets();
			if(multiSheets==false){
				numberOfSheets=1;
			}
			for (int s = 0; s < numberOfSheets; s++) {

				HSSFSheet sheet = wb.getSheetAt(s);
				String sheetName=sheet.getSheetName();
				long startNum=getStartingNumber(template,sheetName);
				boolean isHeader=true;
				boolean firstRec=true;
				JSONArray headerArray=getHeaders(template);
				if(headerArray== null) {
					headerArray= new JSONArray();
					if(multiSheets==false){
						if(sheetArray.size() > 1){
							break;
							}
					}
						
				}
				else {
					isHeader=false;
				}
				Row row;
				Cell cell;
				// Iterate through each rows from first sheet
				Iterator<Row> rowIterator = sheet.iterator();
				long rownum=0;
				boolean read=false;
				while (rowIterator.hasNext()) {

					row = rowIterator.next();
					rownum++;
					if (rownum==startNum){
						read=true;
					}
					if(read==false){
						continue;
					}
					boolean isBlank=true;
					JSONObject record= new JSONObject();
					for (int cn = 0; cn < row.getLastCellNum(); cn++) {

						String header=null;
						if (isHeader==false){
							if(cn < headerArray.size()){
								header=(String) headerArray.get(cn);
								if (CommonUtil.isSet(header)==false){
									continue;
								}
							}
							else {
								continue;
							}
						}
						cell = row.getCell(cn);
						if (cell == null) {
							if (isHeader){
								break;
							}
							else {
								record.put(header, "");
							}
						} else {
							switch (cell.getCellType()) {
							case Cell.CELL_TYPE_FORMULA:
								if (isHeader){
									log.info("Issue in file :PROBLEM: CELL TYPE FORMAULA "+headerArray.toJSONString());
									throw new PortalException(PortalException.INVALID_FILE);
								}
								switch (cell.getCachedFormulaResultType()) {
								case Cell.CELL_TYPE_NUMERIC:
									isBlank=false;
									record.put(header,cell.getNumericCellValue());
									break;
								case Cell.CELL_TYPE_STRING:
									isBlank=false;
									record.put(header,cell.getRichStringCellValue());
									break;
								}
								break;
							case Cell.CELL_TYPE_BOOLEAN:
								if (isHeader){
									log.info("Issue in file :PROBLEM: CELL TYPE BOOLEAN"+headerArray.toJSONString());
									throw new PortalException(PortalException.INVALID_FILE);
								}
								isBlank=false;
								record.put(header,cell.getBooleanCellValue());
								break;

							case Cell.CELL_TYPE_NUMERIC:
								if (isHeader){
									log.info("Issue in file: CELL TYPE NUMERIC "+headerArray.toJSONString());
									throw new PortalException(PortalException.INVALID_FILE);
								}
								if (HSSFDateUtil.isCellDateFormatted(cell)) {
									isBlank=false;
									record.put(header,cell.getDateCellValue());

								} else {
									cell.setCellType(Cell.CELL_TYPE_STRING);
									isBlank=false;
									record.put(header, cell.getStringCellValue());
								}
								break;
							case Cell.CELL_TYPE_STRING:
								if (isHeader){

									headerArray.add(formatColumnHeader(cell.getStringCellValue()));
								}
								else {
									if (CommonUtil.isSet(cell.getStringCellValue())){
										isBlank=false;
										record.put(header, cell.getStringCellValue());
									}
									else {
										record.put(header, "");
									}
								}
								break;

							case Cell.CELL_TYPE_BLANK:
								if (isHeader==false){
									record.put(header,"");
								}
								break;

							default:
								if (isHeader==false){
									record.put(header,cell);
								}
							}
						}

					}
					if (isHeader){
						isHeader=false;

					}
					else {
						if (isBlank ==false){

							content.add(i,record);
							if(firstRec==true){
								firstRec=false;
								if(sheetArray.size()>0){
									JSONObject sheetMetaInfo=(JSONObject) sheetArray.get(sheetArray.size()-1);
									sheetMetaInfo.put("end", i-1);
								}
								JSONObject sheetMetaInfo = new JSONObject();
								sheetMetaInfo.put(UploadConstants.HEADERS,headerArray);
								sheetMetaInfo.put(UploadConstants.SHEET_NAME,sheetName);
								sheetMetaInfo.put(UploadConstants.START_NUM, i);
								sheetArray.add(sheetMetaInfo);
							}
							i++;
						}
					}
				}

			}
			fileContent.put(UploadConstants.RECORDS,content);
			if(sheetArray.size()>0){
				JSONObject sheetMetaInfo=(JSONObject) sheetArray.get(sheetArray.size()-1);
				sheetMetaInfo.put(UploadConstants.END_NUM, i-1);
			}
			workBookMeta.put(UploadConstants.MULTISHEETS,multiSheets);
			workBookMeta.put(UploadConstants.SHEETS,sheetArray);
			fileContent.put(UploadConstants.FILEMETA,workBookMeta);
			return fileContent;
		}
		catch (PortalException e) {
			throw e;
		}
		catch (OfficeXmlFileException e) {
			return getContentFromXLSX(portalSession,multipartFile, template);
		}
		catch (Exception e) {
			log.fatal(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.INVALID_FILE);
		}
	}

	private static boolean doesMultiSheetExist(JSONObject template) {
		String multisheet=(String) template.get("multisheet");
		if(CommonUtil.isSet(multisheet)&&multisheet.equalsIgnoreCase(Constants.YES)){
			return true;
		}
		return false;
	}
	private static JSONArray getHeaders(JSONObject template) {
		 JSONArray headerArray=(JSONArray) template.get("dflt_headers");
		 if(headerArray == null) {
			 return null;
		 }
		 JSONArray returnArray = new JSONArray();
		 for (int i=0; i < headerArray.size(); i++) {
			 returnArray.add(formatColumnHeader((String) headerArray.get(i)));
		 }
		 return returnArray;
	}
	private static long getStartingNumber(JSONObject template,
			String sheetName) throws PortalException {
		if(template !=null){
			JSONObject sheetinfo=(JSONObject) template.get(UploadConstants.SHEETINFO);
			if(sheetinfo != null){
				JSONObject sheetProperty=(JSONObject) sheetinfo.get(sheetName);
				if(sheetProperty == null){
					sheetProperty=(JSONObject) sheetinfo.get(UploadConstants.DEFAULT);	
				}
				if(sheetProperty == null){
					return 1;
				}
				return (long)sheetProperty.get(UploadConstants.STARTS_AT);
			}
		}
		return 1;
	}
	@SuppressWarnings("unchecked")
	public static JSONArray mapContentToMessage(PortalSession portalSession,
			JSONObject fileContents, String event, String instn_id) throws PortalException {
		/*Fetch JSON schema for event and institution*/
		JSONObject templateObj=fetchTemplateJSON(portalSession,event,instn_id);
		if (templateObj == null){
			return (JSONArray) fileContents.get(UploadConstants.CONTENT);
		}
		fileContents.put(UploadConstants.INDEX_MAP,templateObj.get(UploadConstants.INDEX_MAP));
		JSONArray returnArray= new JSONArray();
		JSONArray records= (JSONArray) fileContents.get(UploadConstants.CONTENT);
		JSONArray massagedRecords=new JSONArray();
		int rec_num=0;

		UploadPluginInterface executor = null;
		try {
			executor = PluginModule.getExecutorObject(event,instn_id.toUpperCase());
		} catch (ClassNotFoundException e) {
			log.info("Plugin functionality does not exist"+e);
		} catch (InstantiationException e) {
			log.info(e);
		} catch (IllegalAccessException e) {
			log.info(e);
		}
		JSONObject fileMeta=(JSONObject) fileContents.get(UploadConstants.FILEMETA);
		String fieldDfnKey=UploadConstants.FIELDS;
		String ignoreRulesKey=UploadConstants.IGNORE_RULES;		
		boolean multisheet=(boolean) fileMeta.get(UploadConstants.MULTISHEETS);
		int sheetRec=0;
		int endNum=-1;
		for (int i=0; i < records.size();i++){
			if(multisheet){
				if(i >endNum){
					JSONArray sheetArray=(JSONArray) fileMeta.get(UploadConstants.SHEETS);
					if(sheetArray != null){
						JSONObject sheetMeta=(JSONObject) sheetArray.get(sheetRec);
						sheetRec++;
						endNum= (int) sheetMeta.get(UploadConstants.END_NUM);
						String sheetName=(String) sheetMeta.get(UploadConstants.SHEET_NAME);
						JSONObject fileFormat=(JSONObject) templateObj.get(UploadConstants.FILE_FORMAT);

						if(fileFormat!= null){
							JSONObject sheetsInfo=(JSONObject) fileFormat.get(UploadConstants.SHEETINFO);
							if(sheetsInfo != null){
								JSONObject sheetInfo = (JSONObject) sheetsInfo.get(sheetName);
								if (sheetInfo == null){
									sheetInfo = (JSONObject) sheetsInfo.get(UploadConstants.DEFAULT);
								}
								if(sheetInfo != null){
									fieldDfnKey=(String) sheetInfo.get(UploadConstants.MAPPER);
									ignoreRulesKey=(String) sheetInfo.get(UploadConstants.IGNORE_RULES);
								}
								else {
									log.info("SheetsInfo is null");
								}
							}
							else {
								log.info("SheetsInfo is null");
							}
						}
						else {
							log.info("FileFormat is null");
						}
					}
					else {
						log.info("SheetsArray is null");
					}
					if(CommonUtil.isSet(fieldDfnKey)==false){
						fieldDfnKey=UploadConstants.FIELDS;
					}
					if(CommonUtil.isSet(ignoreRulesKey)==false){
						ignoreRulesKey=UploadConstants.IGNORE_RULES;
					}
				}
			}
			JSONObject file_rec=(JSONObject) records.get(i);

			JSONObject record = applyTemplateToRecord(templateObj,fieldDfnKey,ignoreRulesKey,file_rec);
			if(executor != null && record != null) {
				record=executor.manipulate(records, record);
			} 
			if(record!=null){
				file_rec.put(UploadConstants.RECORD_INDEX,String.valueOf(rec_num));
				returnArray.add(rec_num,record);
				JSONObject massageRec=jsonMassage(file_rec);
				massagedRecords.add(massageRec);
				rec_num++;
			} else {
				file_rec.put(UploadConstants.RECORD_INDEX,String.valueOf(UploadConstants.IGNORE_RECORD));
				JSONObject massageRec=jsonMassage(file_rec);
				massagedRecords.add(massageRec);

			}
		}
		fileContents.put(UploadConstants.RECORDS,massagedRecords);
		return returnArray;
	}
	@SuppressWarnings("unchecked")
	private static JSONObject jsonMassage(JSONObject file_rec) {
		JSONObject massageRec=new JSONObject();
		Iterator <String> keys=file_rec.keySet().iterator();
		while (keys.hasNext()){
			String key= keys.next();
			Object value= file_rec.get(key);
			if (value instanceof Date){
				SimpleDateFormat cdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
				String dateStr=cdf.format(value);
				massageRec.put(key, dateStr);
			}
			else {
				massageRec.put(key, value);
			}
		}
		return massageRec;
	}
	@SuppressWarnings("unchecked")
	private static JSONObject applyTemplateToRecord(JSONObject templateObj,String fieldDfnKey, String ignoreRulesKey,JSONObject input ) {
		JSONObject record= new JSONObject();
		JSONObject fieldsDefn=(JSONObject) templateObj.get(fieldDfnKey);
		Iterator <String>keysItr=fieldsDefn.keySet().iterator();
		while (keysItr.hasNext()){
			String key=keysItr.next();
			JSONObject defn=(JSONObject) fieldsDefn.get(key);
			String type=(String) defn.get(UploadConstants.TYPE);
			if (type.equalsIgnoreCase(UploadConstants.STRING)){
				String fieldName=(String) defn.get(UploadConstants.FIELD);
				String value=(String) input.get(formatColumnHeader(fieldName));
				if (value==null){
					value="";
				}
				record.put(key, value);
			}
			else if (type.equalsIgnoreCase(UploadConstants.MASSAGE)){
				
				String fieldName=(String) defn.get(UploadConstants.FIELD);
				String tmpVal=(String) input.get(formatColumnHeader(fieldName));
				String value="";
				if (CommonUtil.isSet(tmpVal)){
					JSONArray  rules=(JSONArray)defn.get(UploadConstants.RULES);
					if(rules != null) {
						for (int i =0; i < rules.size();i++) {
							JSONObject rule = (JSONObject) rules.get(i);
							String regex_operation=(String) rule.get(UploadConstants.REGEX_OPERATION);
							if(regex_operation !=null && 
									regex_operation.equals(UploadConstants.MATCH_REGEX)) {
								String regex=(String) rule.get(UploadConstants.REGEX);
								if(CommonUtil.isSet(regex)){
									Pattern pattern =  Pattern.compile(regex);
									Matcher m = pattern.matcher(tmpVal);
									if(m.find()) {
										value=m.group(1);
									} 
								}
								else {
									value=tmpVal;
								}
								tmpVal=value;
							}else {
								String regex=(String) rule.get(UploadConstants.REGEX);
								String replacement=(String) rule.get(UploadConstants.REPLACEMENT);
								if(CommonUtil.isSet(regex) && CommonUtil.isSet(replacement)){
									value=tmpVal.replaceAll(regex, replacement);
								}
								else {
									value=tmpVal;
								}
								tmpVal=value;
							}
						}
					}
					else {
						String regex_operation=(String) defn.get(UploadConstants.REGEX_OPERATION);
						if(regex_operation !=null && 
								regex_operation.equals(UploadConstants.MATCH_REGEX)) {
							String regex=(String) defn.get(UploadConstants.REGEX);
							if(CommonUtil.isSet(regex)){
								Pattern pattern =  Pattern.compile(regex);
								Matcher m = pattern.matcher(tmpVal);
								if(m.find()) {
									value=m.group(1);
								} 
							}
							else {
								value=tmpVal;
							}
							tmpVal=value;
						}else {
							String regex=(String) defn.get(UploadConstants.REGEX);
							String replacement=(String) defn.get(UploadConstants.REPLACEMENT);
							if(CommonUtil.isSet(regex) && CommonUtil.isSet(replacement)){
								value=tmpVal.replaceAll(regex, replacement);
							}
							else {
								value=tmpVal;
							}
							tmpVal=value;
						}
					}
					
				}
				record.put(key, value);
			}
			else if (type.equalsIgnoreCase(UploadConstants.DATEWITHTIME)){
				String fieldName=(String) defn.get(UploadConstants.FIELD);
				String value="";
				Object valueObj = input.get(formatColumnHeader(fieldName));
				if (valueObj==null){
					value="";
				}else if(valueObj instanceof String){
					try {
						Date date=DateUtil.getDateFromString((String) valueObj,(String) defn.get(UploadConstants.FORMAT));
						if(date != null){
							SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
							value=cdf.format(date);
						}
						else {
							value="";
						}
					} catch (ParseException e) {
						value="";
					}
					record.put(key, value);
				}else if(valueObj instanceof Date){
					SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
					value=cdf.format((Date)valueObj);
					record.put(key, value);
				}else{
					record.put(key, value);
				}
			}
			else if (type.equalsIgnoreCase(UploadConstants.DATE)){
				String fieldName=(String) defn.get(UploadConstants.FIELD);
				String value="";
				Object valueObj = input.get(formatColumnHeader(fieldName));
				if (valueObj==null){
					value="";
				}else if(valueObj instanceof String){
					try {
						Date date=DateUtil.getDateFromString((String) valueObj,(String) defn.get(UploadConstants.FORMAT));
						if(date != null){
							SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
							value=cdf.format(date);
						}
						else {
							value="";
						}
					} catch (ParseException e) {
						value="";
					}
					record.put(key, value);
				}else if(valueObj instanceof Date){
					SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
					value=cdf.format((Date)valueObj);
					record.put(key, value);
				}else{
					record.put(key, value);
				}
			}
			else if (type.equalsIgnoreCase(UploadConstants.AMOUNT)){
				String fieldName=(String) defn.get(UploadConstants.FIELD);
				String isNull= (String) defn.get(UploadConstants.ISNULL);
				Double defaultVal= 0.00;
				if(CommonUtil.isSet(isNull)) {
					if(isNull.equalsIgnoreCase("Y")){
						defaultVal=null;	
					}
				}
				Object value= input.get(formatColumnHeader(fieldName));
				if (value == null){
					value=defaultVal;
				}

				else if (value  instanceof Double){
					record.put(key, value);
				}
				else if (value instanceof Long){
					record.put(key, Double.valueOf((Long)value));
				}
				else if (value instanceof String){
					try{
						record.put(key, Double.valueOf((String)value));
					}
					catch(Exception e){
						record.put(key, defaultVal);
					}
				}
				else {
					try {
						record.put(key, Double.valueOf((String)value));	

					}
					catch(Exception e){
						record.put(key, defaultVal);

					}
				}

			}
			else if (type.equalsIgnoreCase(UploadConstants.COMPOSITE)){
				JSONArray fieldNames=(JSONArray) defn.get(UploadConstants.FIELDS);
				String value="";
				for (int i=0; i < fieldNames.size();i++){
					String fldValue= CommonUtil.getStringFromObj(input.get(formatColumnHeader((String) fieldNames.get(i))));
					if (fldValue==null){
						fldValue="";
					}
					value=value.concat(fldValue+Constants.HASH_DELIMITER);
				}
				record.put(key, value);
			}
			else if (type.equalsIgnoreCase(UploadConstants.JSON)){
				JSONObject valueObj= new JSONObject();
				JSONArray fieldNames=(JSONArray) defn.get(UploadConstants.FIELDS);
				for (int i=0; i < fieldNames.size();i++){
					String fldValue= CommonUtil.getStringFromObj(input.get(formatColumnHeader((String) fieldNames.get(i))));
					if (fldValue==null){
						fldValue="";
					}
					valueObj.put((String) fieldNames.get(i), fldValue);
				}
				record.put(key, valueObj.toJSONString());
			}
			else if (type.equalsIgnoreCase(UploadConstants.MAP)){
				String fieldName=(String) defn.get(UploadConstants.FIELD);
				String mapvalue=(String) input.get(formatColumnHeader(fieldName));
				String value="";
				if (mapvalue==null){
					value="";
				}
				else {
					JSONObject mapper=(JSONObject) defn.get(UploadConstants.MAP);
					value = (String) mapper.get(mapvalue.toUpperCase());
					if (value == null){
						value=(String) mapper.get(UploadConstants.DEFAULT);
					}
				}
				record.put(key, value);
			}else if(type.equalsIgnoreCase(UploadConstants.DEFAULT)){
				String value=(String) defn.get(UploadConstants.VALUE);
				if (value==null){
					value="";
				}
				record.put(key, value);
			}
		}
		JSONArray ignoreRules=(JSONArray) templateObj.get(ignoreRulesKey);

		if (ignoreRules != null && ignoreRecord(record,ignoreRules, fieldsDefn)){
			return null;
		}
		return record;
	}

	private static boolean ignoreRecord(JSONObject record, JSONArray ignoreRules, JSONObject fieldsDefn) {
		for (int i=0; i < ignoreRules.size();i++){

			JSONObject ruleObject=(JSONObject) ignoreRules.get(i);
			String key = (String) ruleObject.get(UploadConstants.FIELD);
			JSONObject defn=(JSONObject) fieldsDefn.get(key);
			String type = (String) defn.get(UploadConstants.TYPE);
			String rule = (String) ruleObject.get(UploadConstants.RULE);
			if (type.equalsIgnoreCase(UploadConstants.AMOUNT)){
				Double value=(Double) record.get(key);
				if (rule.equalsIgnoreCase(UploadConstants.BLANK)){
					if (value == null ){
						return true;
					}
				}
			}
			else{
				String value = (String) record.get(key);
				if (rule.equalsIgnoreCase(UploadConstants.BLANK)){
					if (value == null || value.trim().isEmpty()){
						return true;
					}	
				}
				else if (rule.equalsIgnoreCase(UploadConstants.NOT_EQUAL)){
					String compValue=(String)ruleObject.get(UploadConstants.VALUE);
					if (compValue != null && value.equalsIgnoreCase(compValue.trim())==false ){
						return true;
					}
				}
				else if (rule.equalsIgnoreCase(UploadConstants.EQUAL)){
					String compValue=(String)ruleObject.get(UploadConstants.VALUE);
					if (compValue != null && value.equalsIgnoreCase(compValue.trim()) ){
						return true;
					}
				}

			}

		}
		return false;
	}
	private static JSONObject fetchTemplateJSON(PortalSession portalSession,
			String event, String instn_id) throws PortalException {
		JSONObject programMeta=portalSession.getMetaData();
		if(programMeta == null){
			return null;
		}
		return (JSONObject) programMeta.get(BatchConstants.UPLOAD);

	}

	@SuppressWarnings("unchecked")
	public static JSONArray mergeFileRecords(JSONArray file_records,JSONObject indexMap,JSONObject resultSet) throws java.text.ParseException, ParseException{
		JSONArray fields = (JSONArray) indexMap.get("fields");
		JSONArray mergedRecords= new JSONArray();
		for (int i=0; i < file_records.size();i++){
			JSONObject record=(JSONObject) file_records.get(i);
			String indxStr=(String) record.get(UploadConstants.RECORD_INDEX);
			Integer indx=Integer.valueOf(indxStr);
			if (indx == UploadConstants.IGNORE_RECORD){
				record.put("response code","7999");
				record.put("response message","Record Ignored");
				record.put("group response code","");
				record.put("group response message","");
			}
			else {
				String key=getKeyFromRecord(record,fields,true);
				JSONObject respObject=(JSONObject) resultSet.get(key);
				if (respObject != null){
					record.put("response code",respObject.get("resp_code"));
					record.put("response message",respObject.get("resp_msg"));
					record.put("group response code",respObject.get("grp_resp_code"));
					record.put("group response message",respObject.get("grp_resp_msg"));
				}
				else {
					record.put("response code","");
					record.put("response message","");
					record.put("group response code","");
					record.put("group response message","");
				}
			}
			mergedRecords.add(record);
		}
		return mergedRecords;

	}
	private static String getKeyFromRecord(JSONObject record, JSONArray fields,boolean isFile) throws java.text.ParseException, ParseException {
		String key="|";
		for (int k=0;k < fields.size();k++){
			JSONObject map=(JSONObject) fields.get(k);
			String value=getValueOf(record,map,isFile);
			key=key+value+"|";

		}
		return key;
	}
	public static JSONObject getRequests(JSONObject request,String listName,JSONObject indexMap) throws PortalException, java.text.ParseException, ParseException{
		String[] names = listName.split("\\.");
		JSONObject requests = new JSONObject();
		int i=0;
		getNextLevel(requests,request,names,i,names.length,indexMap);
		return requests;
	}

	@SuppressWarnings("unchecked")
	private static void  getNextLevel(JSONObject requests,JSONObject request, String[] names,
			int i, int length,JSONObject indexMap) throws PortalException, java.text.ParseException, ParseException {

		Object valueObj=request.get(names[i]);
		if (valueObj instanceof JSONObject){
			i=i+1;
			getNextLevel(requests,(JSONObject)valueObj,names,i,length,indexMap);
			return;
		}
		else if (valueObj instanceof JSONArray){
			i=i+1;

			for (int j =0; j < ((JSONArray)valueObj).size();j++){
				JSONObject valueRec=(JSONObject)((JSONArray)valueObj).get(j);
				if (i == length){
					JSONArray fields=(JSONArray) indexMap.get("fields");
					String key=getKeyFromRecord(valueRec,fields,false);
					JSONObject resp_msg=new JSONObject();
					resp_msg.put("grp_resp_code",request.get("resp_code"));
					resp_msg.put("grp_resp_msg",request.get("resp_msg"));
					resp_msg.put("resp_code",valueRec.get("resp_code"));
					resp_msg.put("resp_msg",valueRec.get("resp_msg"));


					requests.put(key,resp_msg);
				}
				else {
					getNextLevel(requests,valueRec,names,i,length,indexMap);
				}
			}
			if (i==length){
				return;
			}
		}
		return;
	}

	private static String getValueOf(JSONObject valueRec, JSONObject map, boolean isFile) throws java.text.ParseException, ParseException {
		String key="";
		if (isFile){
			key=formatColumnHeader((String) map.get("file"));	
		}
		else {
			key=(String) map.get("record");	
		}

		String type=(String) map.get("type");
		if (type.equalsIgnoreCase(UploadConstants.STRING)){
			String value=(String) valueRec.get(key);
			if (value==null){
				value="";
			}
			return value;
		}
		else if (type.equalsIgnoreCase(UploadConstants.DATEWITHTIME)){
			String value="";
			Object valueObj = valueRec.get(key);
			if (valueObj==null){
				value="";
			}else if(valueObj instanceof String){
				String dateFormat="";
				if (isFile){
					dateFormat=(String) map.get("file_date");
				}
				else{
					dateFormat=(String) map.get("record_date");	
				}

				SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
				Date date=sdf.parse((String)valueObj);
				SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
				value=cdf.format(date);
				return value;
			}else if(valueObj instanceof Date){
				SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
				value=cdf.format((Date)valueObj);
				return value;
			}else{
				return value;
			}
		}
		else if (type.equalsIgnoreCase(UploadConstants.DATE)){
			String value="";
			Object valueObj = valueRec.get(key);
			if (valueObj==null){
				value="";
			}else if(valueObj instanceof String){
				String dateFormat="";
				if (isFile){
					dateFormat=(String) map.get("file_date");
				}
				else{
					dateFormat=(String) map.get("record_date");	
				}
				SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
				Date date=sdf.parse((String)valueObj);
				SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
				value=cdf.format(date);
				return value;
			}else if(valueObj instanceof Date){
				SimpleDateFormat cdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
				value=cdf.format((Date)valueObj);
				return value;
			}else{
				return value;
			}
		}
		else if (type.equalsIgnoreCase(UploadConstants.AMOUNT)){
			Object value= valueRec.get(key);
			//	log.info("value here:"+value.toString());
			try {
				if (value == null){
					log.info("value is null");
					value="";
				}
				else if (value  instanceof Double){
					log.info("value is double");
					return CommonUtil.decimalString((Double)value);
				}
				else if (value instanceof Long){
					log.info("value is long");
					return CommonUtil.decimalString((Double) value);
				}
				else if (value instanceof String){
					log.info("value is string");
					return CommonUtil.decimalString(Double.parseDouble((String) value));
				}
				else {
					log.info("inside else");
					return "";
				}
			}catch (Exception e) {
				return (String)value;     
			}
		}
		return "";
	}
	public static JSONObject getResultSet(JSONObject request, JSONObject indexMap) throws PortalException, java.text.ParseException, ParseException {
		if (request == null ){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if ( indexMap ==null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		String listName=(String) indexMap.get("list");
		JSONObject requests=getRequests(request,listName,indexMap);

		return requests;
	}
	@SuppressWarnings("unchecked")
	public static JSONArray getHeaderIndex(JSONArray headers, JSONObject indexMap) throws PortalException {
		JSONArray hdrIdx = new JSONArray();
		if (headers == null ){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if ( indexMap ==null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		JSONArray fields=(JSONArray) indexMap.get("fields");
		if (fields == null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		for (int i=0; i < fields.size();i++){
			for (int j=0;j < headers.size();j++){					
				JSONObject map=(JSONObject) fields.get(i);
				String fileHdr=(String) map.get("file");
				if (fileHdr.equalsIgnoreCase((String) headers.get(j))){
					hdrIdx.add(i);
					break;
				}
			}	
		}
		return hdrIdx;
	}
	public static String getFileName(String pattern,JSONObject msg){
		String name="";
		String[] patterns = pattern.split("\\|");
		boolean even=false;
		for (String segment : patterns ){

			if (even){
				name+=CommonUtil.resolveSpecialString(segment,msg);
				even=false;
			}
			else{
				name+=segment;
				even=true;
			}
		}
		return name;
	}
}

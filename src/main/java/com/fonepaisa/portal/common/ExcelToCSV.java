package com.fonepaisa.portal.common;

//This file is for changing file format to csv and/or formatting few data fields

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.regex.Pattern;

import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelToCSV {
	static Logger logger = Logger.getLogger(ExcelToCSV.class);
	
	static void convertXlsxToCSV(File inputFile, String location,
			String dateFormat) throws Exception {
		try {
			// For storing data into CSV files
			StringBuffer cellValue = new StringBuffer();
			File outputFile = new File(location + inputFile.getName().split(Pattern.quote("."))[0] + ".csv");
			FileOutputStream fos = new FileOutputStream(outputFile);


			// Get the workbook instance for XLSX file
			@SuppressWarnings("resource")
			XSSFWorkbook wb = new XSSFWorkbook(new FileInputStream(inputFile));
			int sheetNo = 0;
			Iterator<XSSFSheet> sheetIterator = wb.iterator();
			while (sheetIterator.hasNext()) {

				// Get first sheet from the workbook
				XSSFSheet sheet = sheetIterator.next();

				Row row;
				Cell cell;

				// Iterate through each rows from first sheet
				Iterator<Row> rowIterator = sheet.iterator();
				/*
				 * From here both xls to csv and xlsx to csv are same but are
				 * kept seperate to handle unexpected cases and add any generic
				 * functions later
				 */
				while (rowIterator.hasNext()) {
					row = rowIterator.next();
					// For each row, iterate through each column
					// //Iterator<Cell> cellIterator = row.cellIterator(); while
					// (cellIterator.hasNext()){ cell = cellIterator.next();
					logger.info("GOT data iterator" + row);
					for (int cn = 0; cn < row.getLastCellNum(); cn++) {
						cell = row.getCell(cn);
						if (cell == null) {
							cellValue.append("" + ",");
						} else {
							switch (cell.getCellType()) {
							case Cell.CELL_TYPE_FORMULA:
								switch (cell.getCachedFormulaResultType()) {
								case Cell.CELL_TYPE_NUMERIC:
									//logger.info("GOT data iterator"+cell);
									cellValue.append(cell.getNumericCellValue()
											+ ",");
									break;
								case Cell.CELL_TYPE_STRING:
									cellValue.append("\""
											+ cell.getRichStringCellValue()
											+ "\"" + ",");
									break;
								}
								break;
							case Cell.CELL_TYPE_BOOLEAN:
								cellValue.append(cell.getBooleanCellValue()
										+ ",");
								break;

							case Cell.CELL_TYPE_NUMERIC:
								if (HSSFDateUtil.isCellDateFormatted(cell)) {
									// If statementt to check if the cell is of
									// date type and then handle based on it
									Date dateFetched = cell.getDateCellValue();
									SimpleDateFormat sdf = new SimpleDateFormat(
											dateFormat);
									String dateString = sdf.format(dateFetched);
									cellValue.append(dateString + ",");

								} else {
									cell.setCellType(Cell.CELL_TYPE_STRING);
									cellValue.append(cell + ",");
									/*
									 * getting string value to handle genric
									 * scenariowhere string contains numbers .
									 * To avoid adding 0 inthe end for unwanted
									 * cases .Handle it in your CSV parsing.
									 */
								}
								break;
							case Cell.CELL_TYPE_STRING:
								cellValue.append("\""
										+ cell.getStringCellValue() + "\""
										+ ",");
								break;

							case Cell.CELL_TYPE_BLANK:
								cellValue.append("" + ",");
								break;

							default:
								cellValue.append("\"" + cell + "\"" + ",");

							}
							logger.info("Read cell value " + cell + " type "
									+ cell.getCellType());
						}
					}
					cellValue.append('\n');
					logger.info("Read data iterator" + cellValue.toString());
				}
				logger.info("Read data of sheet " + sheet.getSheetName()
						+ " data " + cellValue.toString());
				sheetNo++;
			}
			fos.write(cellValue.toString().getBytes());
			fos.close();
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	static void convertXlsToCSV(File inputFile, String location,
			String dateFormat) throws Exception {
		try {
			// For storing data into CSV files
			StringBuffer cellDData = new StringBuffer();
			File outputFile = new File(location + inputFile.getName().split(Pattern.quote("."))[0] + ".csv");
			FileOutputStream fos = new FileOutputStream(outputFile);
			// Get first sheet from the workbook
			int sheetNo = 0;
			// Get the workbook instance for XLS file
			@SuppressWarnings("resource")
			HSSFWorkbook workbook = new HSSFWorkbook(new FileInputStream(
					inputFile));
			for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
				HSSFSheet sheet = workbook.getSheetAt(i);
				Cell cell;
				Row row;
				// Iterate through each rows from first sheet
				Iterator<Row> rowIterator = sheet.iterator();
				while (rowIterator.hasNext()) {
					row = rowIterator.next();

					// For each row, iterate through each columns
					// //Iterator<Cell> cellIterator =
					// row.cellIterator();/*while (cellIterator.hasNext()){cell
					// = cellIterator.next();*/
					/*
					 * removed above line from orginal source to handle blank
					 * cells
					 */
					for (int cn = 0; cn < row.getLastCellNum(); cn++) {
						cell = row.getCell(cn);
						if (cell == null) {
							cellDData.append("" + ",");
						} else {
							switch (cell.getCellType()) {
							case Cell.CELL_TYPE_FORMULA:
								switch (cell.getCachedFormulaResultType()) {
								case Cell.CELL_TYPE_NUMERIC:
									cellDData.append(cell.getNumericCellValue()
											+ ",");
									break;
								case Cell.CELL_TYPE_STRING:
									cellDData.append("\""
											+ cell.getRichStringCellValue()
											+ "\"" + ",");
									break;
								}
								break;
							case Cell.CELL_TYPE_BOOLEAN:
								cellDData.append(cell.getBooleanCellValue()
										+ ",");
								break;
							case Cell.CELL_TYPE_NUMERIC:
								if (HSSFDateUtil.isCellDateFormatted(cell)) {
									Date dateFetched = cell.getDateCellValue();
									SimpleDateFormat sdf = new SimpleDateFormat(
											dateFormat);
									String dateString = sdf.format(dateFetched);
									cellDData.append(dateString + ",");
								} else {
									cell.setCellType(Cell.CELL_TYPE_STRING);
									cellDData.append(cell + ",");
									/*
									 * getting string value to handle genric
									 * scenariowhere string contains numbers .
									 * To avoid adding 0 inthe end for unwanted
									 * cases .Handle it in your CSV parsing.
									 */
								}
								break;

							case Cell.CELL_TYPE_STRING:
								cellDData.append("\""
										+ cell.getStringCellValue() + "\""
										+ ",");
								break;

							case Cell.CELL_TYPE_BLANK:
								cellDData.append("" + ",");
								break;

							default:
								cellDData.append("\"" + cell + "\"" + ",");
							}
							logger.info("Read cell value " + cell + " type "
									+ cell.getCellType());
						}

					}
					cellDData.append("\n");
					logger.info("Read data iterator" + cellDData.toString());
				}
				sheetNo++;
				logger.info("Read data of sheet " + sheet.getSheetName()
						+ " data " + cellDData.toString());
			}
			fos.write(cellDData.toString().getBytes());
			fos.close();
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	public void convert(File inputFile, String location, String dateFormat)
			throws Exception {
		logger.info("Chosen file format is "
				+ FilenameUtils.getExtension(inputFile.getName()));
		if (FilenameUtils.getExtension(inputFile.getName()).equals("xlsx")) {
			this.convertXlsxToCSV(inputFile, location, dateFormat);
		} else if (FilenameUtils.getExtension(inputFile.getName()).equals("xls")) {
			this.convertXlsToCSV(inputFile, location, dateFormat);
		} else {
			logger.info("Log: This is not xls or xlsx file");
		}
	}
}

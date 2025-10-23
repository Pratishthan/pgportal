package com.fonepaisa.fpportal.common;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;
import org.junit.Test;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.ibm.icu.text.NumberFormat;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

public class CommonUtilTest {
	
	@Test
	public void ifscTest() {
		String str  = "yesb00022";
		System.out.println(str.toUpperCase());
	}
	@Test
	public void validateName() {
		System.out.println(CommonUtil.regexValidation("Nischal()R",Constants.INVALID_ACC_NAME));
	}
	@Test
	public void genJSON() {
		JSONParser parser = new JSONParser();
		try {
			parser.parse("{\"test2\":\"hello\",\"test\":\"hello\",\"test1\":\"hello\"}");
		} catch (org.json.simple.parser.ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	@Test
	public void addSeconds() {
		java.util.Date currentTime  =  new java.util.Date();
		System.out.println(currentTime.toString());
		java.util.Date minRetryTime  =  CommonUtil.addSeconds(currentTime, 10000);
		System.out.println(minRetryTime);
		if(minRetryTime.compareTo(currentTime)>0) {
			System.out.println(minRetryTime);
		}else {
			System.out.println(currentTime);
		}
	}
	@Test
	public void compareDates() throws ParseException {
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_REQ_FORMAT);
		Date today  = new Date(sdf.parse("2018-07-17").getTime());
		Date created_at_date  = new Date(System.currentTimeMillis());
		System.out.println("today "+today+" created at "+created_at_date);
		System.out.println("today "+today.getTime()+" created at "+created_at_date.getTime());
		created_at_date = new Date(CommonUtil.setDateStart(new java.util.Date(created_at_date.getTime())).getTime());
		today = new Date(CommonUtil.setDateStart(new java.util.Date(today.getTime())).getTime());
		 System.out.println("today "+today.getTime()+" created at "+created_at_date.getTime());
		if(created_at_date.compareTo(today)==0){
			System.out.println("same");
		}else {
			System.out.println("not same");
		}
	}
	@Test
	public void getPeriodIds() throws ParseException {
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_REQ_FORMAT);
		Date dbDate  = new Date(sdf.parse("2018-09-01").getTime());
		Date curDate  = dbDate;
		System.out.println("start id "+CommonUtil.getPeriodId(curDate));
		Long endPeriodId = CommonUtil.getPeriodId(CommonUtil.getPrevDate(curDate));
		System.out.println("end period id "+endPeriodId);
		curDate  = dbDate;
		Long weekStartPeriodId = CommonUtil.getPeriodId(CommonUtil.getWeekStart(curDate));
		System.out.println("week start period id "+weekStartPeriodId);
		curDate  = dbDate;
		Long monthStartPeriodId = CommonUtil.getPeriodId(CommonUtil.getMonthStart(curDate));
		System.out.println("month start period id "+monthStartPeriodId);
	}
	/*
	 * @Test public void test() { String
	 * virtualAcct=CommonUtil.getVirtualAccount("ZTARNEADEALER01", "ZTARNEA");
	 * if (virtualAcct.equalsIgnoreCase("DEALER01")==false){
	 * fail("Virtual Account ["
	 * +virtualAcct+"] does not match ["+"DEALER01"+"]"); } }
	 */
	@Test
	public void testPdfApache() {
		// Creating PDF document object
		try {
			PDDocument document = new PDDocument();
			PDPage feeRecipt = new PDPage();
			document.addPage(feeRecipt);
			PDDocumentInformation pdd = document.getDocumentInformation();
			pdd.setAuthor("fonePaisa");
			pdd.setTitle("DOTS Kudlu");
			pdd.setSubject("Fee Receipt");
			pdd.setCreator("fonePaisa");
			Calendar cal = Calendar.getInstance();
			pdd.setCreationDate(cal);
			document.save("D:/feeReceipt001.pdf");
			System.out.println("PDF created");
			// Closing the document
			document.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Test
	public void testAmtFormat(){
		NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("en", "in"));
		String amt   = format.format(new BigDecimal("111121.50"));
		amt = amt.substring(2,amt.length());
		System.out.println("678 "+amt);
	}
	@Test
	public void exportToPdfBox() {
		OutputStream os = null;

		try {
			os = new FileOutputStream("D:/rec/feeReceipt121.pdf");

			try {
				// There are more options on the builder than shown below.
				PdfRendererBuilder builder = new PdfRendererBuilder();
				String html = "<html>";
				 html+="   <head>";
				 html+=" 	  <style type='text/csss'>";
				 html+=" 		@page {";
				 html+=" 		size: A4 portrait";
				 html+=" 			@top-center {";
				 html+=" 				content:'fonePaisa'";
				 html+=" 			}";
				 html+=" 			@bottom-center {";
				 html+=" 				content: 'Page ' counter(page) ' of ' counter(pages);";
				 html+=" 			}";
				 html+=" 		}";
				 html+=" 	  </style>";
				 html+="   </head>";
				 html+="   <body style='margin : 0 auto;font-family: Helvetica;'>";
				 html+="      <div style='margin-top:10px' id='header'>";
				 html+="   		<div style='text-align:center; width: 55%;height: 40px;margin: 0 auto;'>";
				 html+="   			<table style='border:none'>";
				 html+="   				<tbody>";
				 html+="   					<tr>";
				 html+="   						<td style='width:50%;height:100%'>";
				 html+="   								<img src='http://res.cloudinary.com/dffr0nets/image/upload/v1499252608/logo_hjesdh.png' style='width:160px'/>";
				 html+="   						</td>";
				 html+="   						<td style='width:50%;'>";
				 html+="   							<span style='font-size:20px;font-weight:800;'>Account Statement</span>";
				 html+="   						</td>";
				 html+="   					</tr>";
				 html+="   				</tbody>";
				 html+="   			</table>";
				 html+="   		</div>";
				 html+="   		<div style='text-align:center;font-size:15px'>";
				 html+="   			<span>dd.mm.yyyy</span>";
				 html+="   			<span style='font-weight:600'> to </span>";
				 html+="   			<span>dd.mm.yyyy  </span>";
				 html+="   		</div><br/>";
				 html+="   		<div style='text-align:center; width: 80%;height: 150px;margin: 0 auto;'>";
				 html+="   			<table style='border:none;width:100%;margin: 0 auto;'>";
				 html+="   				<tbody>";
				 html+="   					<tr>";
				 html+="   						<td style='width:48%;background-color:#ABE0F2;padding:3% 1%;height:100px;text-align:center'>";
				 html+="   								<span style='font-size:15px;font-weight:800;'>Amount Spent <br/><span style='font-size:30px;font-weight:100'> &#8377; <span> 25,000</span></span></span>";
				 html+="   						</td>";
				 html+="   						<td style='width:48%;background-color:#F9CCAD;;padding:3% 1%;height:100px;text-align:center'>";
				 html+="   							<span style='font-size:15px;font-weight:800;'>Transactions <br/><span style='font-size:30px;font-weight:100'><span> 24</span></span></span>";
				 html+="   						</td>";
				 html+="   					</tr>";
				 html+="   				</tbody>";
				 html+="   			</table>";
				 html+="   		</div>";
				 html+="   		<div style='text-align:center; width: 100%;margin: 0 auto;background-color:#ABE0F2' >";
				 html+="   			<div style='text-align:center;padding-top:10px'>";
				 html+="   				<span style='font-size:20px;font-weight:800'>Transactions Summary</span>";
				 html+="   			</div>";
				 html+="  			<table style='border:none;margin 0 auto;width:90%;border-spacing:0px 10px'>";
				 html+="   				<tbody>";
				 html+="   					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;border-spacing:10px' >";
				 html+="   						<th style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:15px;font-weight:800;'>Date</span>";
				 html+="  						</th>";
				 html+="  						<th style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:15px;font-weight:800;'>Amount</span>";
				 html+="  						</th>";
				 html+="						<th style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:15px;font-weight:800;'>Paymet Type</span>";
				 html+="  						</th>";
				 html+="  						<th style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:15px;font-weight:800;'>Merchant</span>";
				 html+="  						</th>";
				 html+="  					</tr>";
				 html+="  					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 html+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>dd/mm/yyyy</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> &#8377;  120.20</span>";
				 html+="  						</td>";
				 html+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Credit Card</span>";
				 html+="  						</td>";
				 html+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 html+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>Dummy Services Pvt Ltd.</span>";
				 html+="  						</td>";
				 html+="  					</tr>";
				 html+="  				</tbody>";
				 html+="  			</table>";
				 html+="   		</div><br/>";
				 html+="   		<div style=' width: 80%;height: 50px;margin: 0 auto;'>";
				 html+="   			<span style='font-size:12px;font-weight:100;'> Thank you for transacting with fonePaisa!</span>";
				 html+="   		</div>";
				 html+="   		<div style=' width: 80%;height: 50px;margin: 0 auto;'>";
				 html+="   			<span style='font-size:12px;font-weight:100;'>Lorem ipsum dolor sit amet, consectetuer adipiscing elit, sed diam nonummy nibh euismod tincidunt ut laoreet dolore magna aliquam erat volutpat. Ut wisi enim adminim veniam, quis nostrud exerci tation ullamcorper suscipit lobortis nisl ut aliquip </span>";
				 html+="   		</div><br/><br/>";
				 html+="   		<div style='width:100%;height:300px'>";
				 html+="   			<img src='http://res.cloudinary.com/dffr0nets/image/upload/v1499252608/btm_strip_ug4kfu.png' style='width:100%'/>";
				 html+="   		</div>";
				 html+="      </div>";
				 html+="   </body>";
				 html+="   </html>";
				builder.withHtmlContent(html, "");
				builder.toStream(os);
				builder.run();
			} catch (Exception e) {
				e.printStackTrace();
				// LOG exception
			} finally {
				try {
					os.close();
					System.out.print("successfully closed ");
				} catch (IOException e) {
					// swallow
				}
			}
		} catch (IOException e1) {
			e1.printStackTrace();
			// LOG exception.
		}
	}

	@Test
	public void exportToPdfMain() {
		OutputStream os = null;

		try {
			os = new FileOutputStream("D:/test/feeReceiptfinal.pdf");

			try {
				// There are more options on the builder than shown below.
				PdfRendererBuilder builder = new PdfRendererBuilder();
				String html = "<html>"
						+ "<head>"
						+ "</head>"
						+ "<body style='font-size : 16px'>"
						+ "        <div style='font-size: 1em;line-height: 1.3;margin: 0 auto ;font-family: sans-serif;width :650px; border:1px solid black;margin-top:20px;padding:15px '>"
						+ "        <div style='width:100%;margin-top:15px;' >"
						+ "                <div style='width:15%;height:30%;float:left;'>"
						+ "                    <img src='https://res.cloudinary.com/dffr0nets/image/upload/2341574.png' style='width: 100px;margin: 1% 0% 0% 0%;background-repeat: no-repeat; background-size: contain;'/>"
						+ "                </div>"
						+ "                <div style='text-align:center;width:60%;margin:0 auto;height:30%;float:left;'>"
						+ "                        <span style='font-size:1.3em;text-transform: uppercase;'>DOTS</span><br/>"
						+ "                        <span style='font-size:0.8em'>DOTS Academy</span><br/>"
						+ ""
						+ "                </div>"
						+ "                <div class='pay-data right right_text'>"
						+ "                        <span style='font-size:0.8em'>Ref :  </span><span>123456jsjc11</span><br/>"
						+ "                        <span style='font-size:0.8em'>Date : </span><span>06/06/2017     </span><br/>"
						+ "                </div>"
						+ "        </div>"
						+ "        <br/><br/><br/><br/><br/><br/>"
						+ "        <div style='text-transform: uppercase;text-decoration: underline;margin-top:6px;font-size:1.2em;width:100%;text-align:center'><span >Receipt</span></div>"
						+ "        <div style='margin-top:10px'>"
						+ "                <div class=''>"
						+ "                        <div style='float:left;width:35%;text-align:left'>"
						+ "                                <span>Student Name : </span>"
						+ "                                <span id='name'>Neha</span>"
						+ "                        </div>"
						+ "                        <div style='float:left;width:35%;text-align:center'>"
						+ "                                <span>Parent Name : </span>"
						+ "                                <span id='parent_name'>Nischal</span>"
						+ "                        </div>"
						+ "                        <div style='float:left;width:30%;text-align:right'>"
						+ "                                <span>Admission No : </span>"
						+ "                                <span id='adm_no'>A0003</span>"
						+ "                        </div>"
						+ "                </div><br/><br/>"
						+ "                <div class=''>"
						+ "                        <div style='float:left;width:35%;text-align:left'>"
						+ "                                <span>Standard : </span>"
						+ "                                <span id='std'>8</span>"
						+ "                        </div>"
						+ "                        <div style='float:left;width:35%;text-align:center'>"
						+ "                                <span>Section : </span>"
						+ "                                <span id='sect'>A</span>"
						+ "                        </div>"
						+ "                        <div style='float:left;width:30%;text-align:right'>"
						+ "                                <span>Year Of Admission : </span>"
						+ "                                <span id='parent_name'>2010</span>"
						+ "                        </div>"
						+ "                </div><br/>"
						+ "        </div>"
						+ "        <br/><br/><br/>"
						+ "        <div>"
						+ "                <table style='border-collapse: collapse;border: 1px solid black;width:100%;'>"
						+ "                        <tr>"
						+ "                                <th style='width:10%;text-align:center;border: 1px solid black;'>Sl. No.</th>"
						+ "                                <th style='width:60%;text-align:left;border: 1px solid black;'>Fee type</th>"
						+ "                                <th style='width:30%;text-align:right;border: 1px solid black;'>Amount (Rs.)</th>"
						+ "                        </tr>";
						for(int i=0;i<3;i++){
							html+= "						<tr>";
							html+=  "                                <td style='width:10%;text-align:center;border: 1px solid black;'>1</td>";
							html+=  "                                <td style='width:60%;text-align:left;border: 1px solid black;'>Tution Fee</td>";
							html+=  "                                <td style='width:30%;text-align:right;border: 1px solid black;'>110</td>";
							html+=  "                        </tr>";
						}
						html+=  "                        <tr>"
						+ "                                <td style='width:10%;text-align:center;border: 1px solid black;'></td>"
						+ "                                <td style='width:60%;text-align:left;border: 1px solid black;'>Total<br/> Payment Mode : Card</td>"
						+ "                                <td style='width:30%;text-align:right;border: 1px solid black;'>1360</td>"
						+ "                        </tr> dsknvlnkx.fv"
						+ "                </table>"
						+ "        </div><br/><br/>"
						+ "        <div>"
						+ "                <span class=''>In words :</span>"
						+ "                <span style='font-weight: 700;'>one thousand three hundred and sixty</span>"
						+ "        </div><br/>"
						+ "        <div style='text-align:center'>(N.B : Fees once paid will not be refunded under any circumstances)</div><br/>"
						+ "        <div style='text-align:right'>For : DOTS</div>"
						+ "        </div>" + "</body>" + "</html>";
				html ="<html><head></head><body style='font-size : 16px'>        <div style='font-size: 1em;line-height: 1.3;margin: 0 auto ;font-family: sans-serif;width :650px; border:1px solid black;margin-top:20px;padding:15px '>        <div style='width:100%;margin-top:15px;' >                <div style='width:15%;height:30%;float:left;'>                    <img src='https://res.cloudinary.com/dffr0nets/image/upload/2341574.png' style='width: 100px;margin: 1% 0% 0% 0%;background-repeat: no-repeat; background-size: contain;'/>                </div>                <div style='text-align:center;width:60%;margin:0 auto;height:30%;float:left;'>                        <span style='font-size:1.3em;text-transform: uppercase;'>fonePaisa</span><br/>                        <span style='font-size:0.8em'>JP Nagara Phase 1 Bangalore 560078</span><br/>                </div>                <div class='pay-data right right_text'>                        <span style='font-size:0.8em'>Ref :  </span><span>170606121151r4p</span><br/>                        <span style='font-size:0.8em'>Date : </span><span>07/06/2017</span><br/>                </div>        </div>        <br/><br/><br/><br/><br/><br/>        <div style='text-transform: uppercase;text-decoration: underline;margin-top:6px;font-size:1.2em;width:100%;text-align:center'><span >Receipt</span></div>        <div style='margin-top:10px'>                <div class=''>                        <div style='float:left;width:35%;text-align:left'>                                <span>Student Name : </span>                                <span id='name'>Lakshman</span>                        </div>                        <div style='float:left;width:35%;text-align:center'>                                <span>Parent Name : </span>                                <span id='parent_name'>Siddarth </span>                        </div>                        <div style='float:left;width:30%;text-align:right'>                                <span>Admission No : </span>                                <span id='adm_no'>A003</span>                        </div>                </div><br/><br/>                <div class=''>                        <div style='float:left;width:35%;text-align:left'>                                <span>Standard : </span>                                <span id='std'>5</span>                        </div>                        <div style='float:left;width:35%;text-align:center'>                                <span>Section : </span>                                <span id='sect'>A</span>                        </div>                        <div style='float:left;width:30%;text-align:right'>                                <span>Year Of Admission : </span>                                <span id='parent_name'>2003</span>                        </div>                </div><br/>        </div>        <br/><br/><br/>        <div>                <table style='border-collapse: collapse;border: 1px solid black;width:100%;'>                        <tr>                                <th style='width:10%;text-align:center;border: 1px solid black;'>Sl. No.</th>                                <th style='width:60%;text-align:left;border: 1px solid black;'>Fee type</th>                                <th style='width:30%;text-align:right;border: 1px solid black;'>Amount (Rs.)</th>                        </tr>                       <tr>                  <td style='width:10%;text-align:center;border: 1px solid black;'>1</td>                  <td style='width:60%;text-align:left;border: 1px solid black;'>1000.0</td>                  <td style='width:30%;text-align:right;border: 1px solid black;'>Stationery fee</td>           </tr>                      <td style='width:10%;text-align:center;border: 1px solid black;'></td>                                <td style='width:60%;text-align:left;border: 1px solid black;'>Total<br/> Payment Mode : Cash</td>                                <td style='width:30%;text-align:right;border: 1px solid black;'>1000.0</td>                        </tr>                </table>        </div><br/><br/>        <div>                <span class=''>In words :</span>                <span style='font-weight: 700;'>One thousand rupee(s) </span>        </div><br/>        <div style='text-align:center'>(N.B : Fees once paid will not be refunded under any circumstances)</div><br/>        <div style='text-align:right'>For : fonePaisa</div>        </div></body></html>";
				builder.withHtmlContent(html, "");
				builder.toStream(os);
				builder.run();
			} catch (Exception e) {
				e.printStackTrace();
				// LOG exception
			} finally {
				try {
					os.close();
					System.out.print("successfully closed ");
				} catch (IOException e) {
					// swallow
				}
			}
		} catch (IOException e1) {
			e1.printStackTrace();
			// LOG exception.
		}
	}
	@Test
	public void testRoundUp(){
		double input=192.132;
		Integer roundOff=2;
		double output =CommonUtil.roundUp(input,roundOff);
		System.out.println("roundUp: input"+input+",output"+output+",roundoff"+roundOff);
	}
	@Test
	public void testRoundDown(){
		double input=192.132;
		Integer roundOff=2;
		double output =CommonUtil.roundDown(input,roundOff);
		System.out.println("roundDown: input"+input+",output"+output+",roundoff"+roundOff);
	}
	@Test
	public void testRoundNearestDown(){
		double input=192.132;
		Integer roundOff=2;
		double output =CommonUtil.roundNearest(input,roundOff);
		System.out.println("roundNearest: input"+input+",output"+output+",roundoff"+roundOff);
	}
	@Test
	public void testRoundNearestUp(){
		double input=192.1349;
		Integer roundOff=2;
		double output =CommonUtil.roundNearest(input,roundOff);
		System.out.println("roundNearest: input"+input+",output"+output+",roundoff"+roundOff);
	}
	@Test
	public void testPaymentReference(){
		String reference =CommonUtil.getPaymentReference();
		System.out.println("reference: "+reference + "length:" + reference.length());
	}
}

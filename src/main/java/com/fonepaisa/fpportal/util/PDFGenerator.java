package com.fonepaisa.fpportal.util;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.ConsReportData;
import com.fonepaisa.fpportal.dto.GSTInvReportViewList;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.openhtmltopdf.log4j.Log4JXRLogger;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.util.XRLog;

public class PDFGenerator {
	
	private static Logger logger = Logger.getLogger(PDFGenerator.class);

	public static boolean generateConsReportFile(String filePath,String fromDate,String endDate,ArrayList<ConsReportData> consRepData,BigDecimal totAmount){
		OutputStream os = null;
		try {
			os = new FileOutputStream(filePath);
			XRLog.setLoggingEnabled(true);
			XRLog.setLoggerImpl(new Log4JXRLogger()); 
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
			PdfRendererBuilder builder = new PdfRendererBuilder();
			String consRepHTML = "<html>";
			 consRepHTML+="   <head>";
			 consRepHTML+=" 	  <style type='text/csss'>";
			 consRepHTML+=" 		@page {";
			 consRepHTML+=" 		size: A4 portrait";
			 consRepHTML+=" 			@top-center {";
			 consRepHTML+=" 				content:'fonePaisa'";
			 consRepHTML+=" 			}";
			 consRepHTML+=" 			@bottom-center {";
			 consRepHTML+=" 				content: 'Page ' counter(page) ' of ' counter(pages);";
			 consRepHTML+=" 			}";
			 consRepHTML+=" 		}";
			 consRepHTML+=" 	  </style>";
			 consRepHTML+="   </head>";
			 consRepHTML+="   <body style='margin : 0 auto;font-family: Helvetica;'>";
			 consRepHTML+="      <div style='margin-top:10px' id='header'>";
			 consRepHTML+="   		<div style='text-align:center; width: 55%;height: 40px;margin: 0 auto;'>";
			 consRepHTML+="   			<table style='border:none'>";
			 consRepHTML+="   				<tbody>";
			 consRepHTML+="   					<tr>";
			 consRepHTML+="   						<td style='width:50%;height:100%'>";
			 consRepHTML+="   								<img src='http://res.cloudinary.com/dffr0nets/image/upload/v1499252608/logo_hjesdh.png' style='width:160px'/>";
			 consRepHTML+="   						</td>";
			 consRepHTML+="   						<td style='width:50%;'>";
			 consRepHTML+="   							<span style='font-size:20px;font-weight:800;'>Account Statement</span>";
			 consRepHTML+="   						</td>";
			 consRepHTML+="   					</tr>";
			 consRepHTML+="   				</tbody>";
			 consRepHTML+="   			</table>";
			 consRepHTML+="   		</div>";
			 consRepHTML+="   		<div style='text-align:center;font-size:15px'>";
			 consRepHTML+="   			<span>"+fromDate+"</span>";
			 consRepHTML+="   			<span style='font-weight:600'> to </span>";
			 consRepHTML+="   			<span>"+endDate+"</span>";
			 consRepHTML+="   		</div><br/>";
			 consRepHTML+="   		<div style='text-align:center; width: 80%;height: 150px;margin: 0 auto;'>";
			 consRepHTML+="   			<table style='border:none;width:100%;margin: 0 auto;'>";
			 consRepHTML+="   				<tbody>";
			 consRepHTML+="   					<tr>";
			 consRepHTML+="   						<td style='width:48%;background-color:#ABE0F2;padding:3% 1%;height:100px;text-align:center'>";
			 consRepHTML+="   								<span style='font-size:15px;font-weight:800;'>Amount Spent <br/><span style='font-size:30px;font-weight:100'> Rs. <span> "+CommonUtil.formatNumberToIndianSystem(totAmount)+"</span></span></span>";
			 consRepHTML+="   						</td>";
			 consRepHTML+="   						<td style='width:48%;background-color:#F9CCAD;;padding:3% 1%;height:100px;text-align:center'>";
			 consRepHTML+="   							<span style='font-size:15px;font-weight:800;'>Transactions <br/><span style='font-size:30px;font-weight:100'><span>"+consRepData.size()+"</span></span></span>";
			 consRepHTML+="   						</td>";
			 consRepHTML+="   					</tr>";
			 consRepHTML+="   				</tbody>";
			 consRepHTML+="   			</table>";
			 consRepHTML+="   		</div>";
			 consRepHTML+="   		<div style='text-align:center; width: 100%;margin: 0 auto;background-color:#ABE0F2' >";
			 consRepHTML+="   			<div style='text-align:center;padding-top:10px'>";
			 consRepHTML+="   				<span style='font-size:20px;font-weight:800'>Transactions Summary</span>";
			 consRepHTML+="   			</div>";
			 consRepHTML+="  			<table style='border:none;margin 0 auto;width:90%;border-spacing:0px 10px'>";
			 consRepHTML+="   				<tbody>";
			 consRepHTML+="   					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;border-spacing:10px' >";
			 consRepHTML+="   						<th style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
			 consRepHTML+="  							<span style='text-align:center;font-size:15px;font-weight:800;'>Date</span>";
			 consRepHTML+="  						</th>";
			 consRepHTML+="  						<th style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
			 consRepHTML+="  							<span style='text-align:center;font-size:15px;font-weight:800;'>Amount</span>";
			 consRepHTML+="  						</th>";
			 consRepHTML+="						<th style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
			 consRepHTML+="  							<span style='text-align:center;font-size:15px;font-weight:800;'>Payment Type</span>";
			 consRepHTML+="  						</th>";
			 consRepHTML+="  						<th style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
			 consRepHTML+="  							<span style='text-align:center;font-size:15px;font-weight:800;'>Merchant</span>";
			 consRepHTML+="  						</th>";
			 consRepHTML+="  					</tr>";
			 
			 Iterator<ConsReportData> itr =  consRepData.iterator();
			 while(itr.hasNext()){
				 ConsReportData consData 		= itr.next();
				 consRepHTML+="  					<tr style='text-align:center; width: 90%;height: 45px;margin: 0 auto;' >";
				 consRepHTML+="  						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 consRepHTML+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>"+sdf.format(consData.getPayment_date())+"</span>";
				 consRepHTML+="  						</td>";
				 consRepHTML+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 consRepHTML+="  							<span style='text-align:center;font-size:12px;font-weight:100;'> Rs  "+CommonUtil.formatNumberToIndianSystem(consData.getAmount())+"</span>";
				 consRepHTML+="  						</td>";
				 consRepHTML+="						<td style='width:23%;background-color:#F9F9FA;padding:1% 1%;height:40px'>";
				 consRepHTML+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>"+CommonUtil.fetchPaymentMode(String.valueOf(consData.getAddr_type()))+"</span>";
				 consRepHTML+="  						</td>";
				 consRepHTML+="  						<td style='width:23%;background-color:#F2F2F3;padding:1% 1%;height:40px'>";
				 consRepHTML+="  							<span style='text-align:center;font-size:12px;font-weight:100;'>"+consData.getMerch_name()+"</span>";
				 consRepHTML+="  						</td>";
				 consRepHTML+="  					</tr>";
			 }
			 consRepHTML+="  				</tbody>";
			 consRepHTML+="  			</table>";
			 consRepHTML+="   		</div><br/>";
			 consRepHTML+="   		<div style=' width: 80%;height: 50px;margin: 0 auto;'>";
			 consRepHTML+="   			<span style='font-size:12px;font-weight:100;'> Thank you for transacting with fonePaisa!</span>";
			 consRepHTML+="   		</div>";
			 consRepHTML+="   		<div style=' width: 80%;height: 50px;margin: 0 auto;'>";
			 consRepHTML+="   			<span style='font-size:12px;font-weight:100;'>TIP: Quite a few merchant names do not appear as is in your statement. You can use the amount field to match them against your card statement to find out whom you paid to. </span>";
			 consRepHTML+="   		</div><br/><br/>";
			 consRepHTML+="   		<div style='width:100%;height:300px'>";
			 consRepHTML+="   			<img src='http://res.cloudinary.com/dffr0nets/image/upload/v1499252608/btm_strip_ug4kfu.png' style='width:100%'/>";
			 consRepHTML+="   		</div>";
			 consRepHTML+="      </div>";
			 consRepHTML+="   </body>";
			 consRepHTML+="   </html>";
			logger.info("cons Report \n"+consRepHTML);
			builder.withHtmlContent(consRepHTML, "");
			builder.toStream(os);
			builder.run();
			os.close();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			try {
				if (os != null) {
					os.close();
				}
			} catch (IOException e1) {
				e1.printStackTrace();
			}
			return false;
		}
	}
	
	public static boolean generateSchoolFeeReciptFile(String filePath, JSONObject feeData) {
		OutputStream os = null;
		try {
			os = new FileOutputStream(filePath);
			XRLog.setLoggingEnabled(true);
			XRLog.setLoggerImpl(new Log4JXRLogger()); 
			PdfRendererBuilder builder = new PdfRendererBuilder();
			logger.info("school logo "+(String) feeData.get("school_logo"));
			URL url  =  new URL((String) feeData.get("school_logo"));
			logger.info("school URL"+url.toString());
			logger.info("school URI"+url.toURI().toString());
			String feeRecipt = "<html>"
					+ "<head>"
					+ "</head>"
					+ "<body style='font-size : 16px'>"
					+ "        <div style='font-size: 1em;line-height: 1.3;margin: 0 auto ;font-family: sans-serif;width :650px; border:1px solid black;margin-top:20px;padding:15px '>"
					+ "        <div style='width:100%;margin-top:15px;' >"
					+ "                <div style='width:15%;height:30%;float:left;'>"
					+ "                    <img src='"+url.toURI()+"' style='width: 100px;margin: 1% 0% 0% 0%;background-repeat: no-repeat; background-size: contain;'/>"
					+ "                </div>"
					+ "                <div style='text-align:center;width:57%;margin:0 auto;height:30%;float:left'>"
					+ "                        <span style='font-size:1.3em;text-transform: uppercase;'>"+feeData.get("school_name")+"</span><br/>"
					+ "                        <span style='font-size:0.8em'>"+feeData.get("school_address")+"</span><br/>"
					+ "                </div>"
					+ "                <div style='float:right;width:28%;height:30%;' >"
					+ "                        <span style='font-size:0.8em'>Ref :  </span><span>"+feeData.get("pay_ref")+"</span><br/>"
					+ "                        <span style='font-size:0.8em'>Date : </span><span>"+feeData.get("date")+"</span><br/>"
					+ "                </div>"
					+ "        </div>"
					+ "        <br/><br/><br/>"
					+ "        <div style='text-transform: uppercase;text-decoration: underline;margin-top:6px;font-size:1.2em;width:100%;text-align:center'><span >Receipt</span></div>"
					+ "        <div style='margin-top:10px'>"
					+ "                <div class=''>"
					+ "                        <div style='float:left;width:35%;text-align:left'>"
					+ "                                <span>Student Name : </span>"
					+ "                                <span id='name'>"+feeData.get("std_name")+"</span>"
					+ "                        </div>"
					+ "                        <div style='float:left;width:35%;text-align:center'>"
					+ "                                <span>Parent Name : </span>"
					+ "                                <span id='parent_name'>"+feeData.get("g_name")+"</span>"
					+ "                        </div>"
					+ "                        <div style='float:left;width:30%;text-align:right'>"
					+ "                                <span>Admission No : </span>"
					+ "                                <span id='adm_no'>"+feeData.get("std_adm")+"</span>"
					+ "                        </div>"
					+ "                </div><br/><br/>"
					+ "                <div class=''>"
					+ "                        <div style='float:left;width:35%;text-align:left'>"
					+ "                                <span>Standard : </span>"
					+ "                                <span id='std'>"+feeData.get("std_std")+"</span>"
					+ "                        </div>"
					+ "                        <div style='float:left;width:35%;text-align:center'>"
					+ "                                <span>Section : </span>"
					+ "                                <span id='sect'>"+feeData.get("std_sect")+"</span>"
					+ "                        </div>"
					+ "                        <div style='float:left;width:30%;text-align:right'>"
					+ "                                <span>Year Of Admission : </span>"
					+ "                                <span id='parent_name'>"+feeData.get("year_of_adm")+"</span>"
					+ "                        </div>"
					+ "                </div><br/>"
					+ "        </div>"
					+ "        <br/><br/>"
					+ "        <div>"
					+ "                <table style='border-collapse: collapse;border: 1px solid black;width:100%;'>"
					+ "                        <tr>"
					+ "                                <th style='width:10%;text-align:center;border: 1px solid black;'>Sl. No.</th>"
					+ "                                <th style='width:60%;text-align:left;border: 1px solid black;'>Fee type</th>"
					+ "                                <th style='width:30%;text-align:right;border: 1px solid black;'>Amount (Rs.)</th>"
					+ "                        </tr>";
					JSONArray feeArr = (JSONArray) feeData.get("fee_array");
					for(int i=0; i<feeArr.size();i++){
						JSONObject feeObj  = (JSONObject) feeArr.get(i);  
						feeRecipt+= "			<tr>";
						feeRecipt+= "                  <td style='width:10%;text-align:center;border: 1px solid black;'>"+feeObj.get("slNo")+"</td>";
						feeRecipt+= "                  <td style='width:60%;text-align:left;border: 1px solid black;'>"+feeObj.get("fee_type")+"</td>";
						feeRecipt+= "                  <td style='width:30%;text-align:right;border: 1px solid black;'>"+feeObj.get("fee_amt")+"</td>";
						feeRecipt+= "           </tr>";
					}
					feeRecipt+= "  				<tr>"
					+ "			                       <td style='width:10%;text-align:center;border: 1px solid black;'></td>"
					+ "                                <td style='width:60%;text-align:left;border: 1px solid black;'>Total<br/> Payment Mode : "+feeData.get("pay_mode")+"</td>"
					+ "                                <td style='width:30%;text-align:right;border: 1px solid black;'>"+feeData.get("fees")+"</td>"
					+ "                        </tr>"
					+ "                </table>"
					+ "        </div><br/><br/>"
					+ "        <div>"
					+ "                <span class=''>In words :</span>"
					+ "                <span style='font-weight: 700;'>"+feeData.get("fees_words")+"</span>"
					+ "        </div><br/>"
					+ "        <div style='text-align:center'>(N.B : Fees once paid will not be refunded under any circumstances)</div><br/>"
					+ "        <div style='text-align:right'>For : "+feeData.get("school_name")+"</div>"
					+ "        </div>" + "</body>" + "</html>";
			logger.info("fee Data \n"+feeRecipt+"\n dkkbv");
			builder.withHtmlContent(feeRecipt, "");
			builder.toStream(os);
			builder.run();
			os.close();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			try {
				if (os != null) {
					os.close();
				}
			} catch (IOException e1) {
				e1.printStackTrace();
			}
			return false;
		}
	}
	public static boolean generateNonGSTInvoice(String filePath, GSTInvReportViewList ngstData, String invoiceDate, String dateOfSupply){
	    OutputStream os = null;
	    try{
	        os = new FileOutputStream(filePath);
            XRLog.setLoggingEnabled(true);
            XRLog.setLoggerImpl(new Log4JXRLogger()); 
            PdfRendererBuilder builder = new PdfRendererBuilder();
            String html=""
                    +"<html>"
                    +"  <head>"
                    +"    <style>"
                    +"    body{height:100%; width:98%;font-size: 12px;}"
                    +"    .clearfix:after{clear:both;content:'.';display:block;height: 0;line-height:0;visibility:hidden}"
                    +"    table,th,td{width:100%;border-top:none;}"
                    +"    th,td{border:1px solid #000; border-top:none;}"
                    +"    table{border-collapse: collapse;}"
                    +"    </style>"
                    +"  </head>"
                    +"  <body>"
                    + "<div style='width:25%;margin-top:0%;display:inline-block;float:right'>"
                    + "<img style='width:150px;margin:40px 10px' src='http://res.cloudinary.com/dffr0nets/image/upload/v1510050884/fp_letterhead_nw1j5j.png' />"
                    + "</div><br></br><br></br><br></br>"
                    +"    <table style='table-layout:fixed;border:1px solid #000;'>"
                    +"      <tr>"
                    +"        <td style='text-align:center'><strong>Invoice</strong></td>"
                    +"      </tr>"
                    +"    </table>"
                    +"    <table style='table-layout:fixed;'>"
                    +"      <tr>"
                    +"        <td colspan='2'><strong>fonePaisa Payment Solutions Pvt. Ltd.</strong></td>"
                    +"        <td><strong>Invoice No.</strong></td>"
                    +"        <td><strong>Dated</strong></td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td colspan='2'>1190,3rd Cross, 26th Main</td>"
                    +"        <td><strong>"+ngstData.getInvoice_num()+"</strong></td>"
                    +"        <td>"+dateOfSupply+"</td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td colspan='2'>J.P.Nagar Phase-1</td>"
                    +"        <td></td><td></td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td colspan='2'>Bangalore-560078</td>"
                    +"        <td></td><td></td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td colspan='2'><strong>Email: operations@fonepaisa.com</strong></td>"
                    +"        <td></td><td></td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td colspan='2'><strong>Merchant Name</strong></td>"
                    +"        <td></td><td></td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td colspan='2' style='border-bottom:none'><strong>"+ngstData.getEntity_name()+"<br></br>"+ngstData.getAddress1()+" "+ngstData.getAddress2()+"</strong></td>"
                    +"      </tr>"
                    +"    </table>"
                    +"    <table style='table-layout:fixed;border-top:1px solid #000'>"
                    +"      <tr>"
                    +"        <td><strong>Sl No</strong></td>"
                    +"        <td><strong>Particulars</strong></td>"
                    +"        <td><strong>Amount</strong></td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td>1</td>"
                    +"        <td><strong>Information Technology Service Fee</strong></td>"
                    +"        <td>"+ngstData.getTdr()+"</td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td></td>"
                    +"        <td><strong>Total Amount</strong></td>"
                    +"        <td><strong>"+ngstData.getTdr()+"</strong></td>"
                    +"      </tr>"
                    +"    </table>"
                    +"    <table style='table-layout:fixed'>"
                    +"      <tr>"
                    +"        <td>Amount Chargeable (in words)</td>"
                    +"        <td>E. and O.E.</td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td><strong>INR "+CommonUtil.getAmtInWords((ngstData.getTdr()).doubleValue())+"</strong></td>"
                    +"        <td><strong>for fonePaisa Payment Solutions Pvt. Ltd.</strong></td>"
                    +"      </tr>"
                    +"    </table>"
                    +"    <table style='table-layout:fixed'>"
                    +"      <tr>"
                    +"        <td>Company's PAN:</td>"
                    +"        <td>AACCF5043R</td>"
                    +"        <td colspan='2'></td>"
                    +"      </tr>"
                    +"      <tr>"
                    +"        <td></td><td></td>"
                    +"        <td colspan='2'><strong>Assistant Manager Finance and Accounts</strong></td>"
                    +"      </tr>"
                    +"    </table>"
                    +"  </body>"
                    +"</html>";
            
	        builder.withHtmlContent(html, "");
            builder.toStream(os);
            builder.run();
            os.close();
            return true;
	    }catch(Exception e){
	        e.printStackTrace();
            try {
                if (os != null) {
                    os.close();
                }
            } catch (IOException e1) {
                e1.printStackTrace();
            }
	    }
	    return false;
	}
	public static boolean generateGSTInvoice(String filePath, GSTInvReportViewList gstData, String invoiceDate, String dateOfSupply){
	    OutputStream os = null;
	    try{
            os = new FileOutputStream(filePath);
            XRLog.setLoggingEnabled(true);
            XRLog.setLoggerImpl(new Log4JXRLogger()); 
            PdfRendererBuilder builder = new PdfRendererBuilder();
            String html = ""
                    + "<html>";
                 html+="   <head>";
                 html+="      <style type='text/csss'>";
                 html+="        @page {";
                 html+="        size: A4 portrait";
                 html+="            @top-center {";
                 html+="            }";
                 html+="        }"
                         + "    table,th,td{width:100%;border-top:none;}"
                         + "    th,td{border:1px solid #000; border-top:none;}"
                         + "    table{border-collapse: collapse;}";
                 html+="      </style>";
                 html+="   </head>";
                 html+="   <body style='height:100%; width:98%; border:1px solid;font-size:12px;'>"
                        + "<div class='clearfix' style='height:50px;border:1px solid #000;border-bottom:none;'>"
                        + "<div style='width:25%;margin-top:0%;display:inline-block;float:left'>"
                        + "<img style='width:150px;margin:40px 10px' src='http://res.cloudinary.com/dffr0nets/image/upload/v1510050884/fp_letterhead_nw1j5j.png' />"
                        + "</div>"
                        + "<div style='width:70%;display:inline-block;float:right;margin-top:2%'>"
                        + "<span id='line_1' style='border-top:1px solid #e4dbdb;border-bottom:1px solid #e4dbdb'>1190, 3rd Cross, 26th Main, JP Nagar Phase 1, Bangalore-560078, Karnataka, India</span><br />"
                        + "<span id='line_2'>Phone : 080-40999698, Email : accounts@fonepaisa.com</span>"
                        + "</div>"
                        + "</div>"
                         + "<table style='width:100%;border:1px solid #000;'>"
                         + "  <tr>"
                         + "    <td style='width:20%'><strong>GSTIN</strong></td>"
                         + "    <td style='width:30%'>29AACCF5043R1Z3</td>"
                         + "    <td style='width:20%'><strong>INCOME TAX PAN</strong></td>"
                         + "     <td>AACCF5043R</td>"
                         + "  </tr>"
                         + "</table>"
                         + "<table>"
                         + "  <tr>"
                         + "    <td style='width:60%;padding:0 40px;text-align:right'><strong>TAX INVOICE</strong></td>"
                         + "    <td><table><tr>"
                         + "      <td style='border:none;border-bottom:1px solid #000;width:20%'>YES</td>"
                         + "      <td style='border:none;border-bottom:1px solid #000;border-left:1px solid #000'><strong>Original for Receipient</strong></td>"
                         + "    </tr><tr><td style='border:none;width:20%'>YES</td>"
                         + "    <td style='border:none;border-left:1px solid #000'><strong>Duplicate for Supplier</strong></td>"
                         + "    </tr></table></td>"
                         + "</tr>"
                         + "</table>"
                         + "<table style='table-layout:fixed'>"
                         + "  <tr><td><table style='table-layout:fixed'><tr>"
                         + "      <td style='border-left:none;width:50%;'><strong>Reverse Charge</strong></td>"
                         + "      <td style='width:4px'>:</td>"
                         + "      <td style='border-right:none;'><strong>NO</strong></td>"
                         + "  </tr><tr>"
                         + "       <td style='border-left:none;'><strong>Invoice No</strong></td>"
                         + "       <td>:</td>"
                         + "       <td style='border-right:none;'><strong>"+gstData.getInvoice_num()+"</strong></td>"
                         + "  </tr><tr>"
                         + "       <td style='border-left:none;'><strong>Invoice Date</strong></td>"
                         + "       <td>:</td>"
                         + "       <td style='border-right:none;'><strong>"+invoiceDate+"</strong></td>"
                         + "  </tr><tr>"
                         + "        <td style='border-left:none;'><strong>State</strong></td>"
                         + "        <td>:</td>"
                         + "        <td style='border-right:none;'><strong>Karnataka</strong></td>"
                         + "  </tr><tr>"
                         + "        <td style='border-left:none;border-bottom:none;'><strong>State Code</strong></td>"
                         + "        <td style='border-bottom:none;'>:</td>"
                         + "        <td style='border-bottom:none;border-right:none;'><strong>KA</strong></td>"
                         + "  </tr></table></td><td><table style='table-layout:fixed'><tr>"
                         + "        <td style='border:none;color:#fff;padding:2px;width:30%;'>1</td>"
                         + "        <td style='width:4px;border:none;color:#fff'>1</td>"
                         + "  </tr><tr>"
                         + "        <td style='border-left:none;border-right:none;color:#fff'>1</td>"
                         + "        <td style='border-left:none;border-right:none'></td>"
                         + "        <td style='border-left:none;border-right:none'></td>"
                         + "  </tr><tr>"
                         + "        <td style='border-left:none'><strong>Date of Supply</strong></td>"
                         + "        <td>:</td>"
                         + "        <td style='border-right:none'>"+dateOfSupply+"</td>"
                         + "  </tr><tr>"
                         + "        <td style='border-left:none'><strong>Place of Supply</strong></td>"
                         + "        <td>:</td>"
                         + "        <td style='border-right:none'>Bangalore</td>"
                         + "  </tr><tr>"
                         + "        <td style='border:none;color:#fff'>1</td>"
                         + "  </tr></table></td></tr>"
                         + "</table>"
                         + "<table style='table-layout:fixed'><tr>"
                         + "        <td style='text-align:center'><strong>Details of Receiver/Billed to</strong></td>"
                         + "        <td></td></tr>"
                         + "</table><table style='table-layout:fixed'><tr>"
                         + "        <td style='width:20%'><strong>Name</strong></td>"
                         + "        <td style='width:4px'>:</td>"
                         + "        <td><strong>"+gstData.getEntity_name()+"</strong></td>"
                         + "      </tr><tr><td><strong>Address</strong></td>"
                         + "        <td>:</td>"
                         + "        <td><strong>"+gstData.getAddress1()+"</strong></td>"
                         + "      </tr><tr><td></td><td></td>"
                         + "        <td><strong>"+gstData.getAddress2()+"</strong></td>"
                         + "      </tr><tr><td><strong>GSTIN</strong></td>"
                         + "        <td>:</td>"
                         + "        <td><strong>"+gstData.getGstin()+"</strong></td>"
                         + "      </tr><tr>"
                         + "        <td><strong>State</strong></td>"
                         + "        <td>:</td>"
                         + "        <td><strong>"+gstData.getState()+"</strong></td>"
                         + "      </tr><tr><td><strong>State Code</strong></td>"
                         + "        <td>:</td>"
                         + "        <td><strong>"+CommonUtil.getStateCodes(gstData.getState())+"</strong></td>"
                         + "      </tr>"
                         + "</table>";
                 
                 html+= "<table style='table-layout:fixed'>";
                 html+= "<tr>";
                   html+= "<td>";
                     html+= "<table style='table-layout:fixed'>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none;width:20%;'><strong>Sl. No.</strong></td>";
                         html+= "<td style='text-align:center;border-right:none;'><strong>Name/Description of Service</strong></td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none;'>1</td>";
                         html+= "<td style='border-right:none;'>Information Technologies Services</td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td colspan='2' style='border-right:none;border-left:none;border-bottom:none;text-align:center'><strong>Total Invoice Amount in Words : </strong></td>";
                       html+= "</tr>";
                       html+= "</table>";
                       html+= "</td>";
                   html+= "<td>";
                     html+= "<table style='table-layout:fixed'>";
                       html+= "<tr>";
                         html+= "<td style='text-align:center;border-left:none'><strong>SAC</strong></td>";
                         html+= "<td style='text-align:center'><strong>Qty</strong></td>";
                         html+= "<td style='text-align:center'><strong>Rate</strong></td>";
                         html+= "<td style='text-align:center;border-right:none;'><strong>Value</strong></td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td style='text-align:center;border-left:none'>998313</td>";
                         html+= "<td style='text-align:center'>-</td>";
                         html+= "<td></td>";
                         html+= "<td style='text-align:right;border-right:none;'>"+gstData.getTdr()+" </td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td colspan='3' style='border-left:none;border-bottom:none'><strong>Sub Total</strong></td>";
                         html+= "<td style='text-align:right;border-right:none;border-bottom:none'><strong>"+gstData.getTdr()+"</strong></td>";
                       html+= "</tr>";
                       html+= "</table>";
                     html+= "</td>";
                 html+= "</tr>";
                 html+= "</table>";
               html+= "<table style='table-layout:fixed'>";
                 html+= "<tr>";
                   html+= "<td><strong>Rupees : "+CommonUtil.getAmtInWords((gstData.getTdr().add(gstData.getTax())).doubleValue())+"</strong></td>";
                   html+= "<td>";
                     html+= "<table style='table-layout:fixed'>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none;border-right:none'>Less : Discount</td><td style='border-left:none'></td>";
                         html+= "<td style='text-align:center'>0%</td>";
                         html+= "<td style='text-align:right;border-right:none'>-</td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td colspan='2' style='border-left:none;border-right:none'>Taxable Value</td>";
                         html+= "<td></td>";
                         html+= "<td style='text-align:right;border-right:none'><strong>"+gstData.getTdr()+"</strong></td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td colspan='2' style='border-left:none;border-right:none;border-bottom:none;'>Add : CGST</td>";
                         html+= "<td style='border-bottom:none;text-align:center'>";
                         if((gstData.getGstin()!=null && gstData.getGstin().isEmpty()==false && gstData.getGstin().substring(0, 2).equals("29")) || 
                                 (gstData.getState()!= null && gstData.getState().isEmpty()==false && CommonUtil.getStateCodes(gstData.getState()).equalsIgnoreCase("KA"))){
                             html+= "9%</td>";
                             html+= "<td style='border:none;text-align:right'>"+(gstData.getTax().divide(new BigDecimal(2))).setScale(2, BigDecimal.ROUND_HALF_EVEN)+"</td>";
                         }else{
                             html+= "0%</td>";
                             html+= "<td style='border:none;text-align:right'>0</td>";
                         }
                       html+= "</tr>";
                       html+= "</table>";
                     html+= "</td>";
                 html+= "</tr>";
                 html+= "</table>";
               html+= "<table style='table-layout:fixed'>";
                 html+= "<tr>";
                   html+= "<td><strong>Bank A/c. details : </strong></td>";
                   html+= "<td>";
                     html+= "<table style='table-layout:fixed;'>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none;border-right:none;border-bottom:none'>Add : SGST</td><td style='border-left:none;border-bottom:none'></td>";
                         html+= "<td style='border-bottom:none;text-align:center'>";
                         if((gstData.getGstin()!=null && gstData.getGstin().isEmpty()==false && gstData.getGstin().substring(0, 2).equals("29")) || 
                                 (gstData.getState()!= null && gstData.getState().isEmpty()==false && CommonUtil.getStateCodes(gstData.getState()).equalsIgnoreCase("KA"))){
                             html+= "9%</td>";
                             html+= "<td style='border:none;text-align:right'>"+(gstData.getTax().divide(new BigDecimal(2))).setScale(2, BigDecimal.ROUND_HALF_EVEN)+"</td>";
                         }else{
                             html+= "0%</td>";
                             html+= "<td style='border:none;text-align:right'>0</td>";
                         }
                       html+= "</tr>";
                       html+= "</table>";
                       html+= "</td>";
                 html+= "</tr>";
                 html+= "</table>";
               html+= "<table style='table-layout:fixed'>";
                 html+= "<tr>";
                   html+= "<td>";
                     html+= "<table style='table-layout:fixed'>";
                       html+= "<tr>";
                         html+= "<td style='width:30%;border-left:none'>Bank Name</td>";
                         html+= "<td style='width:4px'>:</td>";
                         html+= "<td style='border-right:none'><strong>IndusInd Bank</strong></td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none'>Branch</td>";
                         html+= "<td>:</td>";
                         html+= "<td style='border-right:none'><strong>Basavanagudi Branch</strong></td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none'>Bank A/c. No</td>";
                         html+= "<td>:</td>";
                         html+= "<td style='border-right:none'><strong>2512345678</strong></td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none'>Type of A/c.</td>";
                         html+= "<td>:</td>";
                         html+= "<td style='border-right:none'><strong>Current Account</strong></td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none'>IFSC Code</td>";
                         html+= "<td>:</td>";
                         html+= "<td style='border-right:none'><strong>INDB000039</strong></td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none;border-bottom:none;'>Routing No.</td>";
                         html+= "<td style='border-bottom:none;'>:</td>";
                         html+= "<td style='border-right:none;border-bottom:none'><strong>N.A.</strong></td>";
                       html+= "</tr>";
                       html+= "</table>";
                     html+= "</td>";
                   html+= "<td>";
                     html+= "<table style='table-layout:fixed'>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none;border-right:none;'>Add : IGST</td><td style='border-right:none;border-left:none'></td>";
                         if((gstData.getGstin()!=null && gstData.getGstin().isEmpty()==false && gstData.getGstin().substring(0, 2).equals("29")) || 
                                 (gstData.getState()!= null && gstData.getState().isEmpty()==false && CommonUtil.getStateCodes(gstData.getState()).equalsIgnoreCase("KA"))){
                             html+= "<td style='text-align:center'>0%</td>";
                             html+= "<td style='text-align:right;border-right:none'>-</td>";
                         }else{
                             html+= "<td style='text-align:center'>18%</td>";
                             html+= "<td style='text-align:right;border-right:none'>"+gstData.getTax()+"</td>";
                         }
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td style='border-left:none;border-right:none;'>Add : UTGST</td><td style='border-right:none;border-left:none'></td>";
                         html+= "<td style='text-align:center'>0%</td>";
                         html+= "<td style='text-align:right;border-right:none'>-</td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td colspan='2' style='border-left:none;border-right:none;'>Total Tax : GST</td>";
                         html+= "<td style='text-align:center'></td>";
                         html+= "<td style='text-align:right;border-right:none'>"+gstData.getTax()+"</td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td colspan='2' style='border-left:none;border-right:none;'><strong>Total Amount After Tax</strong></td>";
                         html+= "<td style='text-align:center'></td>";
                         html+= "<td style='text-align:right;border-right:none'>"+(gstData.getTdr().add(gstData.getTax()))+"</td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td colspan='2' style='border-left:none;border-right:none;color:#fff'>1</td>";
                         html+= "<td style='text-align:center;;border-right:none;border-left:none'></td>";
                         html+= "<td style='text-align:right;border-left:none;border-right:none'></td>";
                       html+= "</tr>";
                       html+= "<tr>";
                         html+= "<td colspan='2' style='border-left:none;border-right:none;border-bottom:none'>GST Payable on Reverse Charge</td>";
                         html+= "<td style='text-align:center;border-bottom:none;'>-</td>";
                         html+= "<td style='text-align:right;border-right:none;border-bottom:none'>-</td>";
                       html+= "</tr>";
                     html+= "</table>";
                   html+= "</td>";
                 html+= "</tr>";
               html+="</table>";
               html+="<div style='text-align:center'><br />This is a computer generated document. No signature is required</div>";
               
                 html+="   </body>";
                 html+="   </html>";
            logger.info("gst invoice data \n"+html+"\n end");
            builder.withHtmlContent(html, "");
            builder.toStream(os);
            builder.run();
	        return true;   
	    }catch(Exception e){
	        e.printStackTrace();
            try {
                if (os != null) {
                    os.close();
                }
            } catch (IOException e1) {
                e1.printStackTrace();
            }
	        return false;    
	    }
	}
}

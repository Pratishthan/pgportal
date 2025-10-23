package com.fonepaisa.portal.common;

public class ReportConstants {

	public final static String REPORT_PATH = "REPORT_PATH";
	public static final String EXPIRY_TIME = "REPORT_EXPIRY_TIME";
	
	//PDT variable
	public final static String DOWNLOAD = "download";
	public final static String FILE_NAME_PATTERN = "file_name_pattern";
	public static final String KEYS = "keys";
	public static final String HEADERS = "headers";
	public static final String SUBJECT = "subject";
	public static final String EXPIRY = "expiry";
	
	//Status
	public final static Character START_STATUS = 'I';
	public static final Character FAILED_STATUS = 'F';
	public static final Character SUCCESS_STATUS = 'S';
	
	public static final String RPT_SEQUENCE = "RPT_SEQ";
	public static final Character DOWNLOAD_NOT_DONE_FLG = 'N';
	public static final Character DOWNLOAD_DONE_FLG = 'Y';
	public static final String INQUIRE_FALIED_MESSAGE = "Inquire Failed";
	
	public static final String MERCHANT_PEND_PMT_REQUESTS = "/rpt/merchant/pmt/req/pend";
	public static final String MERCHANT_ALL_PMT_REQUESTS = "/rpt/merchant/pmt/req/all";
	public static final String MERCHANT_EXPIRED_PMT_REQUESTS = "/rpt/merchant/pmt/req/expired";
	public static final String MERCHANT_REVERSED_PMT_REQUESTS = "/rpt/merchant/pmt/req/reversed";
	public static final String MERCHANT_SUCCESS_PMT_REQUESTS = "/rpt/merchant/pmt/req/success";
	public static final String MERCHANT_FAILED_PMT_REQUESTS = "/rpt/merchant/pmt/req/failed";
	
}

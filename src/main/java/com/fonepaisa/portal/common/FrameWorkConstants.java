package com.fonepaisa.portal.common;

import java.util.HashMap;

public class FrameWorkConstants {
	/*NAME in PORTAL SESSION*/
	public static final String CORE_SESSION_FACTORY = "core_db_sf";
	public static final String LEADS_SESSION_FACTORY = "leads_db_sf";
	public static final String DWH_SESSION_FACTORY = "dwh_db_sf";
	
	/*VALUE in PORTAL SESSION*/
	public static final String TOKEN_BASED = "token";
	public static final String SIGNATURE_BASED = "sign";
	public static final int DEVICE_LENGTH = 2;

	public static final String BATCH_REQUEST = "/batch/request/";
	public static final String PROCESS_REQUEST = "/process/request/";
	public static final String MAINTENANCE_REQUEST = "/maintenance/request/";
	public static final String BATCH_DETAIL = "/batch/detail/";
	public static final String REPORT_DOWNLOAD = "/report/download";
	
	public static final HashMap<String,Long> OPEN_API_HIT_MAPPER = new HashMap<String,Long>();
	
	public static final Long OPEN_API_HIT_TIME_LIMIT_IN_MILLIS = new Long(10000);
	
	public static final Long OPEN_API_THRESHOLD_TIME_LIMIT_IN_MILLIS = new Long(10000);
	
}

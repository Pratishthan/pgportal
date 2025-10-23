package com.fonepaisa.fpportal.util;
public class ToBeRemovedConstant {
	
	public static final String NAME = "name";
	public static final String LOGIN = "login"; // 1 
	public static final String LOGOUT = "logout"; // 1
	public static final String MERCHANT_INQUIRE_PAYMENTS  = "merchant_inquire_payments";
	public static final String VER = "ver"; // 1
	public static final Integer VER_ONE = 1; // 1
	public static final String TOKEN = "token";
	public static final String DEVICE_ID = "device_id"; // 1 
	public static final String DEVICE_TYPE = "device_type";
	public static final String OPERATOR_ID = "operator_id";
	public static final String DEVICE_ID_V = "7"; // 1 
	public static final String MSG_VER = "msg_ver"; 
	public static final String LOGIN_VER = "0.1"; // 2
	public static final String MERCHANT_INQUIRE_PAYMENTS_VER = "1.0";
	public static final String MSG_ORIGINATOR = "msg_originator";
	public static final String PORTAL_TEMP = "W"; // 3
	public static final String MTI = "MTI";
	public static final String CTRL_REQUEST_TYPE = "0800"; // 4	
	public static final String MSG_TYPE =  "msg_type"; 
	public static final String MSG_TYPE_REAL = "R"; // 5
	public static final String TXN_TYPE = "txn_type";
	public static final String LOGIN_TXN = "L"; // 6
	public static final String DATE = "date";
	public static final String TIME = "time";
	public static final String STAN = "stan"; // 9
	public static final String RRN = "RRN";
	public static final String SEARCH = "search";
	public static final String STATUS = "status";
	public static final String SUB_STATUS = "sub_status";
	public static final String FROM_DATE = "from_date";
	public static final String TO_DATE = "to_date";
	public static final String FROM_AMT = "from_amt";
	public static final String TO_AMT = "to_amt";
	public static final String INSTN_ID = "instn_id";
	public static final String FMT_USER_ID = "fmt_user_id";
	public static final String USER_ID = "user_id";
	public static final String PASSWORD = "password";
	public static final String SUCCESS_CODE = "0000";
	public static final String SUCCESS_MSG = "password";
	public static final String SUCCESS_STRING = "Success";
	public static final String MOBILE_NO = "mobile_no";
	public static final String STORE_NAME = "store_name";
    public static final String MERCHANT_ID = "merchant_id";
    public static final String STORE_ID = "store_id";
    public static final String HIGH_DATE_TIME ="31-DEC-99";
	// Login Request Message End 
    public static final String CREATE ="create";
    public static final String UPDATE ="update";
    public static final String VIEW ="view";
    public static final String LIST ="list";
	public static final String REQUEST_TYPE = "0200";
	public static final String MSG_HASH = "msg_hash";
	public static final String HASHDELIMITER = "#";
	public static final int MSG_INDEX = 1;
	public static final String UTF8 = "utf-8";
	public static final String DATE_FORMAT = "HHmm";
	public static final String TIME_FORMAT = "MMdd";
	
	public static final String Secret_key_google="6Lfs8xgTAAAAACjRBMt-8A0amRqrEgkYPBvP2nta";      //the secret key is got by registering our domain in google.com/recaptcha we have to change the site key if we do some and modification there and get a new key ;
	public static final String Google_recaptcha_website="https://www.google.com/recaptcha/api/siteverify";
	
	//public static final String AATMA_URL = "http://54.84.46.18:8888/mvk_ws";
	//public static final String AATMA_URL = "https://test.fonepaisa.com/mvk_ws";
	// Temp Variables 
	public static final String STAN_TEMP = "302239"; // 9
	public static final String INST_ID_TEMP = "M0001"; // 9   
	
	public static final String GENERATE_API_KEY= "generate_api_key";
	
	// sms constants
	public static final String SMS_URL="http://www.unicel.in/SendSMS/sendmsg.php?";
	public static final String SMS_CONSTANT="uname=fonePaisaTr&pass=z5G$N@V5&send=fPaisa&concat=1&prty=1";
	
	//regex expressions
	public static final String INVALID_NAME_REGEX 		= "[^A-z. ]";
	public static final String INVALID_NUMBER_REGEX 	= "[^0-9]";
	public static final String EMAIL_REGEX 				= "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
	public static final String INVALID_BLOOD_GROUP 		= "[^A-z+]";
	public static final String INVALID_ALPHA_NUMERIC 	= "[^A-z0-9]";
	public static final String INVALID_ACC_NAME 	 	= "[^A-z0-9 \\& \\.]";
	public static final String INVALID_ADMISSION_NO 	= "[^A-z0-9\\-_]";
	public static final String INVALID_TEXT_REGEX 		= "[^A-z0-9\\. ,]";
	public static final String INVALID_ALPHA 			= "[^A-z]";
	public static final String IFSC_CODE_FORMAT 		= "[A-Z]{4}[A-Z 0-9]{7}";
	public static final String INVALID_USER_NAME 		= "[^A-z0-9\\-_\\.]";
	//School constants
	public static final String SCHOOL_BULK_UPLOAD_DF 	= "dd/MM/yyyy";
	public static final String SCHOOL_BULK_REQ_DF 		= "dd/MM/yyyy HH24:MI:SS";
	public static final String SCHOOL_PRIMARY_CONTANCT 	= "Guardian1";
	public static final String SUCCESSFULLY_ADDED   	= "Successfully added ";
	public static final String SUCCESSFULLY_UPDATED	 	= "Successfully updated ";
	public static final String FAILED_TO_INSERT			= "Failed To insert Records from this";
	public static final String DUPLICATE_RECORD			= "There is a record already exists in with this admission no";
	public static final String FAILED_TO_UPDATE			= "Failed To Update records from this ";
	public static final String REMOVE_BULK_RECORD_MSG	= "User deleted this record ";
	public static final String RENTER_MSG				= ". Please re-enter.";
	public static final String FEE_REQ_NOTIF_ID			= "SEND_SCHOOL_FEE_REQ";
	public static final String FEE_RECIPT_NOTIF_ID		= "SEND_SCHOOL_FEE_RECIPT";
	public static final String SCHOOL_CHANNEL			= "SCHOOL";
	public static final Character DELETED_STUDENT		= 'D';
	public static final Character ACTIVE_STUDENT		= 'Y';
	
	//Bene Creation 
	public static final String BENE_CONFIRMATION		= "BENE_CONFIRMATION";
	public static final String BENE_APPROVAL_WEBHOOK	= "_BENEF";
	
	public static final String NOTIFICATION_ATTACHEMENT_STR = "Attachment";
	
	//DateFormat for Expected Recon View
	public static final String RECON_REQ_DF = "dd-MM-yyyy";
	public static final String CALC_TDR_DF = "yyyy-MM-dd";
	public static final String DATE_TIME_DF = "yyyy-MM-dd HH:MM:SS";
	public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
	
	//ROLES 
	public static final String SUPERVISIOR 				= "S";
	public static final String ADMIN 					= "A";
	public static final String OPERATOR 				= "O";
	public static final String CONSUMER 				= "C";
	public static final String SUPERVISIOR_ROLE 		= "002";
	public static final String ADMIN_ROLE 				= "004";
	public static final String OPERATOR_ROLE 			= "003";
	public static final String CONSUMER_ROLE 			= "014";
	
	
	//DCT constants 
	public static final String EQUI_COMPARE 			= "equals";
	public static final String RANGE_COMPARE 			= "range";
	public static final String CONSUMER_REPORT_HASH_CODE= "CRHC";
	
    //Consumer report constants
    public static final String CONSUMER_REPORT_DOWNLOAD_PAGE = "consRepDw";
    public static final String CONSUMER_REPORT_LOCATION = "cons_rep_loc";
    public static final String GST_INVOICE_LOCATION = "gst_invoice_loc";
    public static final String GST_OPS_EMAIL = "gst_ops_email";
	public static final String CONSUMER_REPORT_NOTIF_ID	 = "CONSUMER_REPORT_NOTIF_ID";
    public static final String GST_REPORT_NOTIF_ID  = "GST_REPORT_NOTIF_ID";
	public static final String CONSUMER_REPORT_MOBILE_EXCL_LIST		= "CR_MBL_EXCL_LIST";
	public static final String CONSUMER_REPORT_EMAIL_EXCL_LIST		= "CR_EM_EXCL_LIST";
	public static final String CONSUMER_REPORT_MER_EXCL_LIST		= "CR_MER_EXCL_LIST";
    public static final String FROM_DATE_R = "from_date";
    public static final String END_DATE = "end_date";
    public static final String TOTAL_AMOUNT = "total_amt";
    public static final String TOTAL_RECORDS = "total_rec";
    public static final String HASH_CODE = "hash_code";
    public static final String FILE_LOCATION = "fileLoc";
    public static final String REPORT_FOUND	 = "rep_found";
    
    //GEN epg constants
    public static final String GEN_EPG_URL_PMP_TAG		= "GEN_EPG_URL";
    public static final String GEN_EPG_SUCCESS			= "8000";
    public static final String GEN_EPG_FT_CHK_STATUS_SUB_URL = "/fundstransfer/chkStatus";
    public static final String GEN_EPG_GET_BAL_SUB_URL = "/getbalance";
	
    //merchant details hashmap tags
    public static final String MERCH_NAME_TAG	 		 = "_mn";
    
    //Funds transfer status 
    public static final String FUNDS_ADD_REQUEST	 = "I";
    public static final String FUNDS_ADD_APPROVED	 = "S";
	public static final String FUNDS_ADD_REQ_NOTIF   = "FUNDS_ADD_REQUEST";
	public static final String FUNDS_ADD_APPR_NOTIF  = "FUNDS_ADD_APPROVED";
	public static final String MOBILE_VALIDATION	 = "MV";
	public static final String FUNDS_ADD_APPR_WEBHOOK= "_FNDAD";
	public static final String ACCOUNTS_PAYABLE_REQUEST_TYPE	= "AP";
	public static final String FP_PAYABLE_MERCHANT_ID_KEY  = "FP_PAYABLE_MERCHANT_ID";
	public static final String ACCOUNTS_PAYABLE_MERCHANT = "05";
	
	//BULK Upload data 
	public static final String OLD_BULK_UPLOAD_DATA 	  = "O";
	public static final String NEW_BULK_UPLOAD_DATA 	  = "N";
	public static final String INSERT_INTO_TABLE	 	  = "Y";
	public static final String DONT_INSERT_INTO_TABLE	  = "N";	
	public static final String EXCEL_ARCHIVE_STAT_CREATED   = "C";
	public static final String EXCEL_ARCHIVE_STAT_SUC_INS   = "S";
	public static final String EXCEL_ARCHIVE_STAT_FAILED	= "F";
	public static final String EXCEL_ARCHIVE_STAT_PROCESSED = "P";
	public static final String EXCEL_ARCHIVE_STAT_REJECTED	= "R";
	public static final String INSERT_INTO_COREDB			= "C";
	public static final String INSERT_INTO_MERCHLEADS		= "M";
	
	public static final String DATE_TIME_RESP_FORMAT = "dd/MM/yyyy hh:mm:ss";
	public static final String GST_INV_DATE_FM = "MM/yyyy";
	public static final String BPI_PENDING_STATUSES		= "P,D,W";
	
	//PG contexts 
	public static final String PG_FP_CONTEXT			= "FP";
	public static final String PG_FPMERCH_CONTEXT		= "FPMERCH";
	public static final String CITY = "city";
	public static final String EMAIL = "email";
	public static final String TENDER_ID = "tender_id";
	public static final String COMPANY_NAME = "co_name";
	public static final Character SUCCESS_STATE		= 'S';
	public static final Object APP_NUMBER = "app_number";
	
	
}

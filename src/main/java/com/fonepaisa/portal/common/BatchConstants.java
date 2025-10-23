package com.fonepaisa.portal.common;

public class BatchConstants {
	public static final String TEMPLATE_DETAILS = "template_details";
	public static final String TEMPLATE_MASTER_DETAILS = "template_master_details";
	public static final String EVENT_DEFINITION = "event_definition";
	public static final String FILE_LOCATION = "file_location";
	public static final String REQUESTS = "requests";
	public static final String DOWNLOAD = "download";
	public static final String UPLOAD = "upload";
	public static final String ADDNL_HEADERS = "addnl_headers";
	public static final String VERIFY = "verify";
	public static final String MAKER = "maker";
	
	public static final String PAYMENT_REQUESTS="/payment/requests/";
	public static final String ACCOUNTS_CASHOUT="/accounts/cashout";
	public static final String FUNDS_TRANSFER="/funds/transfer";
	public static final String ACCOUNTS_CASHOUT_REVERSAL="/accounts/cashout/reverse";
	public static final String ACCOUNTS_CASHOUT_NOTIFY="/accounts/cashout/notify";
	public static final String REQUEST_TYPE = "request_type";
	public static final String POS_PAYMENTS = "/pos/payments";
	public static final String PAYMENTS_RECON = "/payments/recon";
	public static final String ACCOUNTS_VERIFY ="/accounts/verify";
	public static final String SUBSIDY_CREDITS ="/subsidy/credits";
	public static final String ACCOUNTS_PAYABLE_RECON = "/acctspayable/recon";
	public static final String FARMER_CREATION = "/farmer/create";
	public static final String FARMER_RESEND_SMS = "/farmer/sms/resend";
	public static final String FARMER_EDIT = "/farmer/edit";
    public static final String BANK_REFERENCE_UPDATE ="/bank/ref/update";
	public static final String MERCHANT_CREATION = "/merchant/create";
	public static final String SUBSIDY_LIMITS_RESET ="/subsidy/limits/reset";
	public static final String MERCHANT_EDIT = "/merchant/edit";
	public static final String CHARGES_BULK_EDIT="/merchant/bulk/charges/edit";
	public static final String BULK_USER_ACTVIATE = "/bulk/user/activate";
	public static final String BULK_USER_DEACTVIATE = "/bulk/user/deactivate";
	public static final String BULK_COLLECT_PAY = "/bulk/collect/pay";
	public static final String UPDATE_ERROR_MESSAGE="/update/epg/errormssg";
	public static final String BULK_INVOICE = "/bulk/invoice";
	public static final String BULK_ENTITY_MAPPING = "/bulk/entity/mapping";
	public static final String BULK_PARTY_ONBOARDING = "/bulk/party";
	public static final String BULK_ADD_USER = "/bulk/user/add";
	public static final String INV_INSTRUCTION_MATCH_BATCH = "/invoice/instruction/match/batch";
	public static final String INV_ACKNOWLEDGE_BATCH ="/invoice/acknowledge/batch";
	
	public static final Character STATUS_POST_FETCH = 'I';
	public static final Character STATUS_POST_VALIDATE = 'V';
	public static final Character STATUS_POST_EDIT = 'E';
	public static final Character STATUS_POST_PROCESS = 'P';
	public static final Character STATUS_POST_COMPLETE = 'C';
	
	public static final Character ACTION_MODIFY = 'M';
	public static final Character ACTION_PROCESS = 'P';
	public static final Character ACTION_EXECUTE = 'X';
	public static final Character ACTION_ADD = 'A';
	
	public static final String CALLBACK_ACTION_PRE_MODIFY = "SM";
	public static final String CALLBACK_ACTION_POST_MODIFY = "CM";
	public static final String CALLBACK_ACTION_PRE_ADD = "SA";
	public static final String CALLBACK_ACTION_POST_ADD = "CA";
	public static final String CALLBACK_ACTION_PRE_PROCESS = "SP";
	public static final String CALLBACK_ACTION_POST_PROCESS = "CP";
	public static final String BULK_CASHOUT_REVERSAL = "/bulk/cashout/reversal";
	public static final String BATCH_ID_PREFIX = "B";

}

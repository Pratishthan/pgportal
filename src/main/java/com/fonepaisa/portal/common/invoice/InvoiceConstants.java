package com.fonepaisa.portal.common.invoice;

public class InvoiceConstants {
	public static final String INVOICE_WALLET_TXN = "Payment Collection for ";
	
	public static final String BUYER_RELATION_CODE = "BUYER";
	public static final String SELLER_RELATION_CODE = "SELLER";
	public static final String SELLER_INSTN_CLASS = "13";
	public static final String SELLERS_BUYER_INSTN_CLASS  = "14";
	public static final String BUYER_INSTN_CLASS   = "15";
	public static final String BUYERS_SELLER_INSTN_CLASS  = "16";
	public static final String APPROVAL_PENDING_INVOICE = "I";
	public static final String APPROVED_INVOICE         = "A";
	public static final String REJECTED_INVOICE         = "R";
	public static final String BILL_ID_SEQ = "BILL_ID_SEQ";
	public static final String BANK_ACCT_ID_SEQ = "BANK_ACCT_ID_SEQ";
	public static final String PARTY_ID_SEQ = "PARTY_ID_SEQ";
	public static final String INV_INSTR_ID_SEQ = "INV_INSTR_ID_SEQ";
	public static final String INV_PYMT_INSTR_ID_SEQ = "INV_PYMT_INSTR_ID_SEQ";
	public static final String APPEND_STR_FOR_BILL_ID = "0";
	public static final String APPEND_ZERO = "0";
	public static final Character INVOICE_ACCT_TYPE='I';
	public static final String BUYER_NOTIF_TAG = "_BUYER";
	public static final String SELLER_NOTIF_TAG = "_SELLER";
	public static final String INV_PENDING_STATUSES_TO_NOTIFY = "I,A,P";
	public static final String BUYER_INV_REMIND = "BUYER_INV_REMIND";
	public static final Integer MAX_RECORDS_FOR_NOTIFY = 15;
	public static final String FP_INVOICE_MERCHANT_ID = "FP_INVOICE_MERCHANT_ID";
	public static final String FP_INVOICE_BANK_ID = "FP_INVOICE_BANK_ID";
	public static final String INVOICE_MERCHANT_PARTY_PARAMS = "merchant_params";
	public static final String INVOICE_PARTY_PARAMS = "party_params";
	public static final String PARTY_ID_ALREADY_PRESENT ="party id already present";
	public static final String BANK_ACCOUNT_DETAILS_REQUIRED_FLAG = "BR";  		//Store the value as "Y" or "N"
	public static final String VALID_RELN_TYPES_UNDER_THIS_RELN_TYPE = "VR";   	// Store the values in | separated and make sure it starts and ends with ||
	public static final String VIRTUAL_ACCOUNT_DETAILS_REQUIRED_FLAG = "BR";  	//Store the value as "Y" or "N"
	public static final String DEFAULT_PARTY_TYPE = "DT";  
	public static final String VALID_RELN_TYPES = "|SELLER|BUYER|";
    public static final Character ENABLED = 'Y';
	public static final String ACTIVE = "A";
	public static final String PARTY_INSTN_CLASS="PIC";
	public static final String INVOICE_TYPE = "I";
	public static final String PARTY_DUE_DATE_OFFSET_PROP = "INVOICE_PARTY_DUE_DATE_OFFSET";
	
	public static final String BUYER_INSTN_ID = "BUYER_INSTN_ID";
	public static final String SELLER_INSTN_ID = "SELLER_INSTN_ID";
	public static final String COUNTRY_CODE = "IND";
	public static final String INSTN_CL_PREFIX = "INSTN_CL_";
	
	public static final String SUNDRY_WALLET = "SUNDRY";
	public static final Character CONSUMER_WALLET = 'W';
	public static final String INVOICE_MERCHANT_WALLET = "invoice module wallet for the merchant";
	
	//Invoice Instruction status 
	public static final String INV_INSTR_STATUS_INITIATED_CODE = "I";
	public static final String INV_INSTR_STATUS_EXECUTED_CODE = "E";
	public static final String INV_INSTR_STATUS_CANCELLED_CODE = "X";
	public static final String INV_INSTR_STATUS_FORCE_CANCELLED_CODE = "F";
	
	public static final String INV_INSTR_STATUS_ALL_DESC = "all";
	public static final String INV_INSTR_STATUS_INITIATED_DESC = "initiated";
	public static final String INV_INSTR_STATUS_EXECUTED_DESC = "executed";
	public static final String INV_INSTR_STATUS_CANCELLED_DESC = "cancelled";
	public static final String INV_INSTR_STATUS_FORCE_CANCELLED_DESC = "force_cancelled";
	
	public static final String INV_INSTR_ID_PREFIX = "I";
	public static final String PYMT_INSTR_PREFIX = "P";
	
	//Payment Instruction - Instruction Type
	public static final String PYMT_INSTR_TYPE_OSS = "OSS";//outside system settlement 
	public static final String PYMT_INSTR_TYPE_TPF = "TPF";//Third party funding
	public static final String PYMT_INSTR_TYPE_FP = "FP"; //fonePaisa PG 
	
	//Payment Instruction - Payment Modes (For Out of System Settlement)
	public static final String PYMT_MODE_OSS_CASH = "S";
	public static final String PYMT_MODE_OSS_CHEQUE = "Q";
	public static final String PYMT_MODE_OSS_AC_TRFR = "N"; //NEFT/IMPS/RTGS
	public static final String PYMT_MODE_OSS_PG = "P"; //Payment via PG
	public static final String PYMT_MODE_OSS_VIRTUAL_AC = "Z"; //Payment via Virtual Account Push
	public static final String PYMT_MODE_FP_WALLET = "W"; //Payment via Virtual Account Push
	
	//Payment Instruction - Payment Modes (For Third Party Funding)
	public static final String PYMT_MODE_TPF_LENDING = "L";
	
	//Payment Instruction status
	public static final String PYMT_INSTR_STATUS_INITIATED_CODE = "I";
	public static final String PYMT_INSTR_STATUS_APPROVED_CODE = "A";
	public static final String PYMT_INSTR_STATUS_REJECTED_CODE = "R";
	public static final String PYMT_INSTR_STATUS_EXECUTED_CODE = "E";
	public static final String PYMT_INSTR_STATUS_CANCELLED_CODE = "X";
	public static final String PYMT_INSTR_STATUS_FAILED_CODE = "F";
	public static final String PYMT_INSTR_STATUS_SUBMITTED_CODE = "S"; //only for cheque after collection submission
	
	public static final String PYMT_MADE_TODAY_INSTR_STATUSES = "I,A,E";
	public static final String BUYER_OPR_PYMT_MADE_TODAY_INSTR_STATUSES = "A,E";
	public static final String PYMT_PND_APPROVAL_INSTR_STATUSES = "I";
	
	//Payment Instruction - verification request parameter
	public static final String PYMT_INSTR_REQ_ACTION_APPROVE = "approve";
	public static final String PYMT_INSTR_REQ_ACTION_REJECT = "reject";
	
	//Notification Events
	public static final String NOTIF_INVOICE_RAISED = "INVOICE_RAISED";
	public static final String NOTIF_INVOICE_MODIFIED = "INVOICE_MODIFIED";
	public static final String NOTIF_INVOICE_PARTIAL_MATCH = "INVOICE_PARTIAL_MATCH";
	public static final String NOTIF_INVOICE_COMPLETED = "INVOICE_COMPLETED";
	public static final String NOTIF_INV_PYMT_INSTR_CREATED = "INVOICE_PYMT_INSTR_CREATED";
	public static final String NOTIF_INV_PYMT_INSTR_REJECTED = "INVOICE_PYMT_INSTR_REJECTED";
	public static final String NOTIF_INV_PYMT_INSTR_APPROVED = "INVOICE_PYMT_INSTR_APPROVED";
	public static final String NOTIF_INVOICE_WALLET_CREDIT = "INVOICE_WALLET_CREDITED";
	public static final String NOTIF_INV_INSTR_CANCELLED = "INVOICE_INSTR_CANCELLED";
	public static final String NOTIF_USER_FAILURE = "INVOICE_USER_FAILURE";
	public static final String NOTIF_INV_ACK = "INVOICE_ACKNOWLEDGEMENT";
	
	//Events for email to be sent to Operations
	public static final String PYMT_INSTR_TPF_REQUESTED = "PYMT_INSTR_TPF_REQUESTED";
	public static final String PYMT_INSTR_TPF_REVIEWED = "PYMT_INSTR_TPF_REVIEWED";
	
	public static final String INVOICE_UPI_NOTE = "INVOICE_UPI_NOTE";

	public static final String HOLD_BALANCE_MSG = "holding balance against inv instr reference :";
	public static final String RELEASE_BALANCE_MSG = "relasing hold balance against inv instr reference :";

	//Collection status
	public static final Character COLL_STATUS_INITIATED = 'I';
	public static final Character COLL_STATUS_SUBMITTED = 'S';
	public static final Character COLL_STATUS_APPROVED  = 'A';
	public static final String AGENT_COLLECTION_SEQ = "AGENT_COLL_SEQ";
	
	public static final Integer DEFAULT_DATE_START_FOR_COLLECTION = 30;



}

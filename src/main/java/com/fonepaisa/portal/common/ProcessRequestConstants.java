package com.fonepaisa.portal.common;

public class ProcessRequestConstants {
	public static final String UPI_QR_CODE_GENERATOR = "upi/qrcode/generate/";
	public static final String BANK_ACCOUNT_VERIFY = "bank/account/verify/";
	public static final String BANK_ACCOUNT_DEBIT_CONFIRM = "bank/account/debit/confirm/";
	public static final String ADVICE_WALLET_DEBIT = "advice/wallet/debit";
	public static final String ADVICE_WALLET_CREDIT = "advice/wallet/credit";
	public static final String HOST_FILE_DOWNLOAD = "host/file/download";
	public static final String PROCESS_REQUEST = "process/request";
	public static final String MERCHANT_ACTIVATE="merchant/activate";
	public static final String MERCHANT_DEACTIVATE="merchant/deactivate";
	public static final String USER_ACTVIATE = "user/activate";
	public static final String USER_DEACTVIATE = "user/deactivate";
	public static final String REFUND_PAYMENTS="refund/payments";
	public static final String RESET_USER="reset/user";
	public static final String CASHOUT_REVERSE="cashout/reverse";
	public static final String SI_REQUEST_EXECUTE = "si/execute";
	public static final String GET_SUBSIDY_STATUS = "get/subsidy/status";
	public static final String VPA_DETAILS_FETCH = "vpa/fetch";
	public static final String MERCHANT_PAYOUT_BLOCK="merchant/payout/block";
	public static final String MERCHANT_PAYOUT_RELEASE="merchant/payout/release";
	public static final String LEGAL_ENTITY_DATA_FETCH="lemt/fetch";
	public static final String PG_ATTEMPT_RECONCILE="pg/attempt/reconcile";
	public static final String ACCOUNT_CASHOUT_CREATE="/account/cashout/create";
	public static final String OTP_REQUEST="/otp/request";
	public static final String ACCOUNT_CASHOUT_PROCESS="/account/cashout/process";
	public static final String REQUEST_RECONCILE = "request/reconcile";
	public static final String ADD_USER = "user/add";
	
	//Invoice module constants
	public static final String BUYER_INV_NOTIF_REMIND="buyer/remind";
	public static final String PG_INV_MOD_PAYMENT_CONFIRM="inv/mod/pmt/confirm";
	public static final String INV_INSTRUCTION_CREATE = "invoice/instruction/create";
	public static final String INV_INSTRUCTION_DELETE = "invoice/instruction/delete";
	public static final String INV_INSTRUCTION_MATCH = "invoice/instruction/match";
	public static final String INV_INSTRUCTION_CANCEL = "invoice/instruction/cancel";
	public static final String INV_PYMT_INSTRUCTION_CREATE = "invoice/pymt_instruction/create";
	public static final String INV_PYMT_INSTRUCTION_REVIEW = "invoice/pymt_instruction/review/";
	public static final String INV_INSTRUCTION_CREATE_AND_PYMNT_CREATE = "invoice/pymt/and/instr/create";
	public static final String INV_INSTRUCTION_CREATE_AND_MATCH = "invoice/instruction/create/match";
	//public static final String INV_PYMT_INSTRUCTION_APPROVE = "invoice/pymt_instruction/approve";
	//public static final String INV_PYMT_INSTRUCTION_REJECT = "invoice/pymt_instruction/reject";
	public static final String BUYER_VA_DATA_FETCH = "buyer/va/fetch";
	public static final String INVOICE_PAYMENT_INQUIRE = "invoice/payment/inquire";
	public static final String INV_AGENT_COLL_INSTR_CREATE = "invoice/agent/coll/instr/create";
	public static final String INV_AGENT_COLL_INSTR_REVIEW = "invoice/agent/coll/instr/review";
	
	public static final String CLIENT_CONFIG_GENERATE = "client/config/generate";
	public static final String REPLAY_PAYMENT = "payment/replay";
	public static final String HOLD_RELEASE_TRAN = "/hold/release/trans";
	public static final String INVOICE_GENERATE_HASH = "invoice/generate/hash";
	public static final String CASHOUT_NEFT_RETRY="cashout/neft/retry";
	public static final String REPEAT_CASHOUT = "/repeat/cashout";
	
	//Team Buy constants
	public static final String HOLD_AMOUNT = "/eaccount/hold";
	public static final String RELEASE_AMOUNT = "/eaccount/release";
	public static final String CREATE_USER = "/user/eaccount/create"; 

	public static final String E_ACCOUNT_MASTER_TRANSFER = "/eaccount/master/transfer";
	public static final String E_ACCOUNT_CASHOT = "/eaccount/cashout";

}


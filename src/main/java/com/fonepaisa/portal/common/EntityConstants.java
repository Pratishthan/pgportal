package com.fonepaisa.portal.common;

public class EntityConstants {
	/* Single Entity - Key in entity tables */
	public static final String ACCOUNT="account";
	public static final String REQUEST="request";
	public static final String POS = "pos";
	public static final String PG = "pg";
	public static final String MERCHANT = "merchant";
	public static final String BANK = "bank";
	public static final String BATCH = "batch";
	public static final String SESSION = "session";
	
	/*Composite Entities - Keys in entity table*/
	public static final String BANK_ACCOUNTS = "bank"+Constants.URL_SEPARATOR+EntityConstants.ACCOUNTS;

	/* Plural Entities - Used in Urls to indicate modification on multiple entities */
	public static final String ACCOUNTS="accounts";
	public static final String REQUESTS="requests";
	public static final String MERCHANTS = "merchants";
	public static final String SESSIONS = "sessions";
	
}
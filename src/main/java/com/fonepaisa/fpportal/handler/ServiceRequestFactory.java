package com.fonepaisa.fpportal.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("serviceRequestFactory")
public class ServiceRequestFactory {
	@Autowired
	FetchChargesFormIdHandler fetchChargesFormIdHandler;
	@Autowired
	UpdateMenuPermissionHandler updateMenuHandler;
	@Autowired
	AvailableEnabledHandler avialHandler;
	@Autowired
	UserInfoHandler userInfoHand;
	@Autowired
	AddDisclaimerHandler addDisclaimerHandler;
	@Autowired
	ChargesSwapCheckHandler checkChargesHandler;
	@Autowired
	FetchMenuHandler fetchMenuHand;
	@Autowired
	SwapChargesHandler swapChargesHandler;
	@Autowired
	GetEmpIdNameRecordHandler getEmpIdNameRecordHandler;
	@Autowired
	AATMARequestsUtil aatmaRequestsUtil;
	@Autowired
	WalletActivation walletActivation;
	@Autowired
	WalletFundsTransfer walletFundsTransfer;	
	@Autowired
	WalletCashOut walletCashOut;
	@Autowired
	WalletGetBalance walletGetBalance;
	@Autowired
	WalletTranInquiry walletTranInquiry;
	@Autowired
	TransactionReverse transactionReverse;
	@Autowired
	TransactionInquire transactionInquire;
	@Autowired
	PendingPaymentInquire pendingPaymentInquire;
	@Autowired
	VerifyEmailHandler verifyEmailHandler;
	@Autowired
	WalletPromoIn walletPromoIn;
	@Autowired
	CollectPayment collectPayment;
	@Autowired
	ActivateUserHandler activateUser;
	@Autowired
	BulkUploadHandler bulkUpload;
	@Autowired
	MerchantInquireHandler merchInquire;
	@Autowired
	BulkPromoIn bulkPromoIn;
	@Autowired
	BulkCollectPayment bulkCollect;
	@Autowired
	SchoolBulkPayHandler SchoolbulkCol;
	@Autowired
	MerchantDetailsHandler merchDetails;
	@Autowired
	ClaimPayment claimPayment;
	@Autowired
	CancelPayments cancelPayments;
	@Autowired
	ReversePaymentHandler reversePayment;
	@Autowired
	CancelPayment cancelPayment;
	@Autowired
	InquirePayment inquirePayment;
	@Autowired
	RefundPayment refundPayment;
	@Autowired
	InquiryPayment inquiryPayment;
	@Autowired
	ProcUserProfileHandler procUsrProfile;
	@Autowired
	ForgotPasswordHandler forgotPassword;
	@Autowired
	UserSetPreferenceHandler userSetPreferenceHandler;
	@Autowired
	UserGetPreferenceHandler userGetPreferenceHandler;
	@Autowired
	GenKeyPairHandler genKeyPair;
	@Autowired
	GenAPIKeyHandler genAPIKey;
	@Autowired
	GetAPIKeyHandler getAPIKey;
	@Autowired
	Get_PDI_download get_PDI_download;
    @Autowired
    UploadMerImgHandler uploadMerImg;
    @Autowired
    MerchantPayoutNotifHandler merchantPayoutNotifHandler;
	@Autowired
	MerchantPayoutInquireHandler merchantPayoutInquireHandler;
	@Autowired
	ConsumerRegistration Consumer_handler;
	@Autowired
	Walletdisablehandler wallet_disablehandler;
	@Autowired
	payout_ind_dtl_handler payout_ind_dtlhandler;
	@Autowired
	Student_data_upld_handler student_data_upld_handler;
	@Autowired
	FetchSchoolParmsHandler fetch_school_params;
	@Autowired
	DashHdrHandler dashboard;
	@Autowired
	TransHisHdrHandler transhis;
	@Autowired
	DashboardTxnHandler dashboardTxn;
	@Autowired
	SucessTxnHandler sucessTxn;
	@Autowired
	Fetch_walletList fetech_wallet_list;
	@Autowired
	GenerateHashHandler genHash;
	@Autowired
	SchoolBulkFeeReq schoolBulkRaise;
	@Autowired
	MerchantListHandler merchantListHandler;
	@Autowired
	EasyPayHandler easyPay;
	@Autowired
	SIRegisterHandler siRegister;
	@Autowired
	SIRegisterConfirmHandler siRegisterConfirm;
	@Autowired
	EasyPayFormHandler easyPayService;
	@Autowired
	HostFileGenerationHandler hostFile;
	@Autowired
	MerchantPayoutHandler merchantPayout;
	@Autowired
	ExternalPgHandler externalPgHandler;
	@Autowired
	ShortcodePaymentHandler shortcodePayment;
	@Autowired
	GetStoreDetailsHandler getStore;
	@Autowired
	ChangePasswordHandler changePassword;
	@Autowired
	CollectPayRequest collectPayRequestHandler;
	@Autowired
	MerchantInfoHandler merchInfo;
	@Autowired
	FetchLegalEntity fetchLegal;
	@Autowired
	UpsertFormHandler upsertForm;
	@Autowired
	LoadFormIdHandler loadFormIds;
	@Autowired
	CreateMerchantHandler createMerchant;
	@Autowired
	GenerateMerchId genMerchId;
	@Autowired
	MerchAvailHandler merchAvail;
	@Autowired
	UpdateTdrAndTax updateTDRTax;
	@Autowired
	FetchUsersForMerchController fetchUserController;
	@Autowired
	FetchSchoolBulkReqHandler fetchSchoolBulkPenReqHandler;
	@Autowired
	RemoveSchoolPendReq removeSchoolPendReq;
	@Autowired
	StudentDataUpdate studentDataUpdate;
	@Autowired
	ReversalRequestHandler reversalRequestHandler;
	@Autowired
	InquireReversalHandler inquireReversalHandler;
	@Autowired
	CreateSingleUserFMHandler createSingleUserFMHandler;
	@Autowired
	BulkCreateUsersHandler bulkCreateUsersHandler;
	@Autowired
	FetchBulkCreateUserListHandler fetchBulkCreateUserListHandler;
	@Autowired
	MerchantLogUploadHandler logUpload;
	@Autowired
	ExistingChargeCodeHandler existingChargeCodes;
	@Autowired
	FetchFormIdHandler fetchFormId;
	@Autowired
	ConvFeePolicyHandler convFee;
	@Autowired
	SetupChargesHandler setupCharges;
	@Autowired
	ApplyExistingCharge applyExisting;
	@Autowired
	UpdateSchoolDataHandler updateSchoolDataHandler;
	@Autowired
	UpdateEPIFReamarks updateEPIFReamarks;
	@Autowired
	OnboardingDashboardHandler onboardingDash;
	@Autowired
	FetchExistingMerHandler fetchExistingMerch;
	@Autowired
	FetchExistingChargeHandler fetchExistingCharge;
	@Autowired
	FetchEpgidHandler fetchEpgidHandler;
	@Autowired
	FetchEpgAggrSumHandler fetchEpgAggrSumHandler;
    @Autowired
	FetchEpgTrxnHandler fetchEpgTrxnHandler;
    @Autowired
	FetchAddressTypesReconHandler fetchAddressTypesReconHandler;
	@Autowired 
	FetchStudentData fetchStudentData;
	@Autowired
	SchoolCollectPayment schoolCollectPayment;
	@Autowired
	FetchSchoolFeeReqData  feSchoolFeeReqData;
	@Autowired
	CreateBeneIDHandler createBeneIDHandler;
    @Autowired
    SplitPayoutInstHandler splitPayoutInstHandler;
	@Autowired
	ResendFeeReq resendFeeReq;
	@Autowired
	AddOrUpdateTDRAndTAX addOrUpdateTDRAndTAX;
	@Autowired
	NotifyNewMerchHandler notifyMerch;
	@Autowired
	UpdateSchoolPendReq updateSchoolPendReq;
	@Autowired
	FetchBenefsHandler fetchBene;
	@Autowired
	PayoutInstrDetailHandler payoutInstrDetailHandler; 
	@Autowired
	FetchMerchantDetailedInfoHandler fetchMerchantDetailedInfoHandler;
	@Autowired
	FetchPendSchoolFeeReqURLS fetchPendingSchoolFeeRequests;
	@Autowired
	CalcTDRHandler calcTDRHandler;
	@Autowired
	CapturePayment settlePayment;
	@Autowired
	UpdateBenefsKYC updateBenefsKYC;
	@Autowired
	StoreDetailedInfoHandler storeDetailedInfoHandler;
	@Autowired
	FeedbackMessageHandler feedbackMessageHandler;
	@Autowired
	AttemptDetailHandler attemptDetailHandler;
	@Autowired
	FetchFeeReconcileDataHandler fetchFeeReconcileDataHandler; 
	@Autowired
	ModifySchoolPendReqHandler modifySchoolPendReqHandler;
	@Autowired
	FetchMerFailedBulkReqHandler fetchMerFailedBulkReqHandler;
	@Autowired
	FetchSavedChargesHandler checkSavedChargesHandler;
	@Autowired
	FetchAutoSuggestHandler fetchAutoSuggestHandler; 
	@Autowired
	SplitTranInquireHandler splitTranInquireHandler;
	@Autowired
	FetchBulkUpldTmpltIDHandler fetchBulkUpldTmpltIDHandler;
	@Autowired
	FetchPendingFeeRequestsHandler fetchPendingFeeRequestsHandler;
	@Autowired
	PayoutBankDetailHandler payoutBankDetailHandler;
	@Autowired
	SplitPayoutInquireDetailHandler splitPayoutInquireDetailHandler;
	@Autowired
	BinDetailHandler binDetailHandler;
	@Autowired
	FetchStrQRObj fetchStrQRObj;
	@Autowired
	FetchMerchPayoutRecs fetchMerchPayoutRecs;
	@Autowired
	FetchBankPayoutDtls fetchBankPayoutDtls;
	@Autowired
	FetchMerGSTInvHandler fetchMerGSTInvHandler;
	@Autowired
	PGEnableHandler pGEnableHandler;
	@Autowired
	FundTransferHandler fundTransferHandler;
	@Autowired
	InquireFundsHandler inquireFundsHandler;
	@Autowired
	AddWalletHandler addWalletHandler;
	@Autowired
	FundsAddHandler fundsAddHandler;
	@Autowired
	ProcessOTPHandler processOTPHandler;
	@Autowired
	FetchFrmExcelArchvTableHandler fetchFrmExcelArchvTableHandler;
	@Autowired
	BulkProcessReqsHandler bulkProcessReqsHandler;
	@Autowired
	UpdateExcelArchvTableStatHandler updateExcelArchvTableStatHandler;
	@Autowired
	GetBankBalanceHandler getBankBalanceHandler;
	@Autowired
	CreateTenderHandler createTenderHandler;
	@Autowired
	ModifyTenderHandler modifyTenderHandler;
	@Autowired
	InquireTenderHandler inquireTenderHandler;
	@Autowired
	UpdateStudentStatusHandler updateStudentStatusHandler;
	@Autowired
	TranUploadInfoHandler tranUploadInfoHand;
	@Autowired
	FundsTransferWalletBalance fundsTransferWalletBalance;
	@Autowired
	HolidayMaintainHandler holidayMaintainHandler;
	@Autowired
	ProcessBPIRecHandler processBPIRecHandler;
	
	public ServiceRequestHandlerInterface getServiceHandler(String msgName) throws PortalException {

		if (msgName.equals(MessageConstants.WALLET_ACTIVATE)){
			return walletActivation;
		}
		if (msgName.equals(MessageConstants.WALLET_TRANSFER)){
			return walletFundsTransfer;
		}
		if (msgName.equals(MessageConstants.WALLET_CASHOUT)){
			return walletCashOut;
		}
		if (msgName.equals(MessageConstants.WALLET_GET_BALANCE)){
			return walletGetBalance;
		}
		if (msgName.equals(MessageConstants.WALLET_TRAN_INQUIRY)){
			return walletTranInquiry;
		}
		if (msgName.equals(MessageConstants.TRANSACTION_REVERSE)){
			return transactionReverse;
		}
		if (msgName.equals(MessageConstants.TRANSACTION_INQUIRY)){
			return transactionInquire;
		}
		if (msgName.equals(MessageConstants.PENDING_PAYMENT_INQUIRY)){
			return pendingPaymentInquire;
		}
		if (msgName.equals(MessageConstants.VERIFY_CONSUMER_EMAIL)){
			return verifyEmailHandler;
		}
		if (msgName.equals(MessageConstants.WALLET_PROMOIN)){
			return walletPromoIn;
		}
		if (msgName.equals(MessageConstants.MERCHANT_COLLECT_PAYMENT)){
			return collectPayment;
		}
		if (msgName.equals(MessageConstants.MERCHANT_BULK_UPLOAD)){
			return bulkUpload;
		}
		if (msgName.equals(MessageConstants.ACTIVATE_USER)){
			return activateUser;
		}
		if (msgName.equals(MessageConstants.MERCHANT_INQUIRE_PAYMENTS)){
			return merchInquire;
		}
		if (msgName.equals(MessageConstants.BULK_PROMO_IN)){
			return bulkPromoIn;
		}
		if (msgName.equals(MessageConstants.BULK_COLLECT_PAY)){
			return bulkCollect;
		}
		if (msgName.equals(MessageConstants.SCHOOL_BULK_CPAY)){
			return SchoolbulkCol;
		}
		if (msgName.equals(MessageConstants.GET_MERCHANT_DETAIL)){
			return merchDetails;
		}
		if (msgName.equals(MessageConstants.GET_MERCHANT_INFO)){
			return merchInfo;
		}
		if (msgName.equals(MessageConstants.FETCH_LEGAL_ENTITY)){
			return fetchLegal;
		}
		if (msgName.equals(MessageConstants.MERCHANT_CLAIM_PAYMENT)){
			return claimPayment;
		}
		if (msgName.equals(MessageConstants.MERCHANT_CANCEL_PAYMENT)){
			return cancelPayments;
		}
		if (msgName.equals(MessageConstants.MERCHANT_REVERSE_PAYMENT)){
			return reversePayment;
		}
		if (msgName.equals(MessageConstants.PAYMENT_CANCEL)){
			return cancelPayment;
		}
		if (msgName.equals(MessageConstants.PAYMENT_INQUIRE)){
			return inquirePayment;
		}
		if (msgName.equals(MessageConstants.PAYMENT_INQUIRY)){
			return inquiryPayment;
		}
		if (msgName.equals(MessageConstants.PAYMENT_REFUND)){
			return refundPayment;
		}
		if (msgName.equals(MessageConstants.PROCESS_USER_PROFILE)){
			return procUsrProfile;
		}
		if (msgName.equals(MessageConstants.FORGOT_USER_PASSWORD)){
			return forgotPassword;
		}
		if (msgName.equals(MessageConstants.GENERATE_KEY_PAIR)){
			return genKeyPair;
		}
		if (msgName.equals(MessageConstants.SET_USER_PREFERENCE)){
			return userSetPreferenceHandler;
		}
		if (msgName.equals(MessageConstants.GET_USER_PREFERENCE)){
			return userGetPreferenceHandler;
		}
		if (msgName.equals(MessageConstants.GEN_API_KEY)){
			return genAPIKey;
		}
		if (msgName.equals(MessageConstants.PAYOUT_IND_DETAIL_INQ)){
			return payout_ind_dtlhandler;
		}
		if (msgName.equals(MessageConstants.GET_PAYOUT_DETAIL_INQ_DOWNLOAD)){
			return get_PDI_download;
		}
        if (msgName.equals(MessageConstants.GET_UPLOAD_MER_IMG_DOWNLOAD)){
            return uploadMerImg;
        }
        if(msgName.equals(MessageConstants.CHARGES_FORM_ID)){
			return fetchChargesFormIdHandler;
		}
        if (msgName.equals(MessageConstants.MERCHANT_PAYOUT_NOTIF)){
            return merchantPayoutNotifHandler;
        }
		if(msgName.equals(MessageConstants.STUDENT_DATA_UPLOAD)){
			return student_data_upld_handler;
		}
		if(msgName.equals(MessageConstants.FETCH_SCHOOL_PARAMS)){
			return fetch_school_params;
		}
		if (msgName.equals(MessageConstants.MERCHANT_PAYOUT_INQUIRE)){
			return merchantPayoutInquireHandler;
		}
		if (msgName.equals(MessageConstants.CONSUMER_REG)){
			return Consumer_handler;
		}
		if (msgName.equals(MessageConstants.WALLET_DISABLE)){
			return wallet_disablehandler;
		}
		if (msgName.equals(MessageConstants.GET_API_KEY)){
			return getAPIKey;
		}
		if (msgName.equals(MessageConstants.GET_DASH_HDR)){
			return dashboard;
		}
		if (msgName.equals(MessageConstants.GET_TRANS_HISTORY)){
			return transhis;
		}
		if (msgName.equals(MessageConstants.GET_DASH_TXNS)){
			return dashboardTxn;
		}
		if (msgName.equals(MessageConstants.GET_SUCESS_TXNS)){
			return sucessTxn;
		}
		if (msgName.equals(MessageConstants.FETCH_WALLET_LIST)){
			return fetech_wallet_list;
		}
		if (msgName.equals(MessageConstants.SI_REQUEST_REGISTER)){
		    return siRegister;
		}
		if (msgName.equals(MessageConstants.SI_REGISTER_CONFIRM)){
		    return siRegisterConfirm;
		}
		if (msgName.equals(MessageConstants.EASY_PAY)){
			return easyPay;
		}
		if (msgName.equals(MessageConstants.GENERATE_HASH)){
			return genHash;
		}
		if (msgName.equals(MessageConstants.SCHOOL_BULK_RAISE)){
			return schoolBulkRaise;
		}
		if(msgName.equals(MessageConstants.GET_MERCHANT_LIST)){
			return merchantListHandler;
		}
		if (msgName.equals(MessageConstants.EASY_PAY_SERVICE)){
			return easyPayService;
		}
		if (msgName.equals(MessageConstants.MERCHANT_PAYOUT)){
			return merchantPayout;
		}
		if (msgName.equals(MessageConstants.GENERATE_HOSTFILE)){
			return hostFile;
		}
		if (msgName.equals(MessageConstants.FETCH_EXTERNAL_PG_REFERENCE)){
			return externalPgHandler;
		}
		if (msgName.equals(MessageConstants.SHORT_URL_PAYMENT)){
			return shortcodePayment;
		}
		if (msgName.equals(MessageConstants.CHANGE_PASSWORD)){
			return changePassword;
		}
		if (msgName.equals(MessageConstants.GET_STORE_DETAILS)){
			return getStore;
		}
		if (msgName.equals(MessageConstants.COLLECT_PAY_REQUEST)){
			return collectPayRequestHandler;
		}
		if (msgName.equals(MessageConstants.UPSERT_FORM)){
			return upsertForm;
		}
		if (msgName.equals(MessageConstants.LOAD_FORM_IDS)){
			return loadFormIds;
		}
		if (msgName.equals(MessageConstants.CREATE_MERCHANT)){
			return createMerchant;
		}
		if (msgName.equals(MessageConstants.GEN_MERCH_ID)){
			return genMerchId;
		}
		if (msgName.equals(MessageConstants.MERCHANT_AVAILABILITY)){
			return merchAvail;
		}
		if (msgName.equals(MessageConstants.UPDATE_TDR_AND_TAX_AMOUNT)){
			return updateTDRTax;
		}
		if (msgName.equals(MessageConstants.FETCH_USERS_FOR_MERCHANT)){
			return fetchUserController;
		}
		if (msgName.equals(MessageConstants.FETCH_PENDING_SCHOOL_BULK)){
			return fetchSchoolBulkPenReqHandler;
		}
		if (msgName.equals(MessageConstants.REMOVE_PENDING_SCHOOL_BULK)){
			return removeSchoolPendReq;
		}
		if (msgName.equals(MessageConstants.STUDENT_DATA_UPDATE)){
			return studentDataUpdate;
		}
		if (msgName.equals(MessageConstants.PROCESS_REVERSAL_REQUEST)){
			return reversalRequestHandler;
		}
		if (msgName.equals(MessageConstants.INQUIRE_REVERSAL)){
			return inquireReversalHandler;
		}
		if(msgName.equals(MessageConstants.CREATE_SINGLE_USER_FOR_MERCHANT)){
			return createSingleUserFMHandler;
		}
		if(msgName.equals(MessageConstants.BULK_CREATE_USERS)){
			return bulkCreateUsersHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_BULK_CREATE_USER)){
			return fetchBulkCreateUserListHandler;
		}
		if (msgName.equals(MessageConstants.MERCHANT_LOG_UPLOAD)){
				return logUpload;
		}
		if (msgName.equals(MessageConstants.EXISTING_CHARGE_ID)){
			return existingChargeCodes;
		}
		if (msgName.equals(MessageConstants.FETCH_CONV_FEE_POLICY)){
			return convFee;
		}
		if (msgName.equals(MessageConstants.SETUP_CHARGES)){
			return setupCharges;
		}
		if (msgName.equals(MessageConstants.APPLY_EXISTING_CHARGE)){
			return applyExisting;
		}
		if(msgName.equals(MessageConstants.UPDATE_SCHOOL_PARAMS)){
			return updateSchoolDataHandler;
		}
		if (msgName.equals(MessageConstants.FETCH_FORM_ID)){
			return fetchFormId;
		}
		if(msgName.equals(MessageConstants.UPDATE_EPIF_REAMRKS)){
			return updateEPIFReamarks;
		}
		if(msgName.equals(MessageConstants.ONBOARDING_DASHBOARD)){
			return onboardingDash;
		}
		if(msgName.equals(MessageConstants.FETCH_EXISTING_MERCHANT)){
			return fetchExistingMerch;
		}
		if(msgName.equals(MessageConstants.FETCH_EXISTING_CHARGE)){
			return fetchExistingCharge;
		}
		if(msgName.equals(MessageConstants.GET_USER_INFO)){
			return userInfoHand;
		}
        if(msgName.equals(MessageConstants.FETCH_EPGID)){
			return fetchEpgidHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_AGGREPGSUM)){
			return fetchEpgAggrSumHandler;
		}
        if(msgName.equals(MessageConstants.FETCH_RECON_TRXN)){
			return fetchEpgTrxnHandler;
		}
        if(msgName.equals(MessageConstants.FETCH_RECON_AGGR_ADDRESS_TYPES)){
			return fetchAddressTypesReconHandler;
		}

        if(msgName.equals(MessageConstants.FETCH_MENU_LIST)){
			return fetchMenuHand;
		}
        
        if(msgName.equals(MessageConstants.FETCH_AVAILABLE_ENABLED_MENU)){
			return avialHandler;
		}
        if(msgName.equals(MessageConstants.UPDATE_MENU_PERMISSION)){
			return updateMenuHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_STUDENT_DATA)){
            return fetchStudentData;
        }
        if(msgName.equals(MessageConstants.SCHOOL_COLLECT_PAYMENT)){
            return schoolCollectPayment;
        }
        if(msgName.equals(MessageConstants.SCHOOL_FEE_DATA)){
            return feSchoolFeeReqData;
        }
        if(msgName.equals(MessageConstants.ADD_BENE_ID)){
            return createBeneIDHandler;
        }
        if(msgName.equals(MessageConstants.SPLIT_INSTRUCTION)){
            return splitPayoutInstHandler; 
		}
        if(msgName.equals(MessageConstants.RESEND_FEE_REQ)){
            return resendFeeReq; 
		}
		if(msgName.equals(MessageConstants.BULK_UPLOAD_TDR_TAX_ADD)){
			return addOrUpdateTDRAndTAX;
		}
		if(msgName.equals(MessageConstants.NOTIFY_NEW_MERCH)){
			return notifyMerch;
		}
		if(msgName.equals(MessageConstants.UPDATE_PENDING_FEE_REQ)){
			return updateSchoolPendReq;
		}
		if(msgName.equals(MessageConstants.FETCH_BENEFS)){
			return fetchBene;
		}
		if(msgName.equals(MessageConstants.BENEF_INSTR_DETAIL)){
			return payoutInstrDetailHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_MERCH_DETAIL_INFO)){
			return fetchMerchantDetailedInfoHandler;
		}
		if(msgName.equals(MessageConstants.SCHOOL_PENDING_FEE_FETCH)){
			return fetchPendingSchoolFeeRequests;
		}
		if(msgName.equals(MessageConstants.CALC_TDR)){
			return calcTDRHandler;
		}
		if(msgName.equals(MessageConstants.CAPTURE_PAYMENT_OUTSIDE_SYSTEM)){
			return settlePayment;
		}
		if(msgName.equals(MessageConstants.UPDATE_BENEF_KYC_STATUS)){
			return updateBenefsKYC;
		}
		if(msgName.equals(MessageConstants.FETCH_STORE_DETAIL_INFO)){
			return storeDetailedInfoHandler;
		}
		if(msgName.equals(MessageConstants.CONTACT_FEEDBACK_INFO)){
			return feedbackMessageHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_ATTEMPT_DETAIL)){
			return attemptDetailHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_FEE_RECONCILE_DATA)){
			return fetchFeeReconcileDataHandler;
		}
		if(msgName.equals(MessageConstants.MODIFY_PENDING_FEE_REQ)){
			return modifySchoolPendReqHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_FAILED_BULK_REQ)){
			return fetchMerFailedBulkReqHandler;
		}
		if(msgName.equals(MessageConstants.SWAP_CHARGES)){
			return swapChargesHandler;
		}
		if(msgName.equals(MessageConstants.CHECK_SAVED_CHARGES)){
			return checkSavedChargesHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_AUTO_SUGGEST_DETAIL)){
			return fetchAutoSuggestHandler;
		}
		if(msgName.equals(MessageConstants.SPLIT_TRAN_INQUIRE)){
			return splitTranInquireHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_BULK_UPLD_TMPLT_ID)){
			return fetchBulkUpldTmpltIDHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_PENDING_FEE_REQ)){
			return fetchPendingFeeRequestsHandler;
		}
		if(msgName.equals(MessageConstants.CHECK_CHARGE)){
			return checkChargesHandler;
		}
		if(msgName.equals(MessageConstants.EMP_ID)){
		    return getEmpIdNameRecordHandler;
		}
		if(msgName.equals(MessageConstants.ADD_DISCLAIMER)){
		    return addDisclaimerHandler;
		}
		if(msgName.equals(MessageConstants.SPLIT_PAYOUT_INQUIRE)){
			return payoutBankDetailHandler;
		}
		if(msgName.equals(MessageConstants.SPLIT_PAYOUT_INQUIRE_DETAIL)){
			return splitPayoutInquireDetailHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_BIN_DETAIL)){
			return binDetailHandler;
		}
		if(msgName.equals(MessageConstants.ENABLE_MERCHANT_PG)){
			return pGEnableHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_STR_QR_OBJ)){
			return fetchStrQRObj;
		}
		if(msgName.equals(MessageConstants.FETCH_MERCH_PAYOUT_RECS)){
			return fetchMerchPayoutRecs;
		}
		if(msgName.equals(MessageConstants.FETCH_BANK_PAYOUT_DTLS)){
			return fetchBankPayoutDtls;
		}
		if(msgName.equals(MessageConstants.MERCHANT_GST_INV_DWNLD)){
		    return fetchMerGSTInvHandler;
		}
		if(msgName.equals(MessageConstants.FUND_TRANSFER_PROCESS)){
			return fundTransferHandler;
		}
		if(msgName.equals(MessageConstants.FUNDS_INQUIRE)){
			return inquireFundsHandler;
		}
		if(msgName.equals(MessageConstants.ADD_WALLET)){
		    return addWalletHandler;
		}
		if(msgName.equals(MessageConstants.FUNDS_ADD_REQ)){
		    return fundsAddHandler;
		}
		if(msgName.equals(MessageConstants.PROCESS_OTP)){
		    return processOTPHandler;
		}
		if(msgName.equals(MessageConstants.FETCH_EXCL_ARCH_DATA)){
			return fetchFrmExcelArchvTableHandler;
		}
		if(msgName.equals(MessageConstants.BULK_PROCESS_REQS)){
			return bulkProcessReqsHandler;
		}
		if(msgName.equals(MessageConstants.UPDATE_EXCEL_ARCH_STAT)){
			return updateExcelArchvTableStatHandler;
		}
		if(msgName.equals(MessageConstants.GET_BANK_BALANCE)){
			return getBankBalanceHandler;
		}
		if(msgName.equals(MessageConstants.CREATE_TENDER)){
			return createTenderHandler;
		}
		if(msgName.equals(MessageConstants.VERIFY_TENDER)){
			return modifyTenderHandler;
		}
		if(msgName.equals(MessageConstants.ENQUIRE_TENDER)){
			return inquireTenderHandler;
		}
		if(msgName.equals(MessageConstants.UPDATE_STUDENT_STATUS)){
			return updateStudentStatusHandler;
		}
		if (msgName.equals(MessageConstants.GET_LAST_TRAN_UPLD_DATE)){
			return tranUploadInfoHand;
		}
		if (msgName.equals(MessageConstants.FUND_TRANSFER_WALLET_BALANCE)){
			return fundsTransferWalletBalance;
		}
		if (msgName.equals(MessageConstants.HOLIDAY_MAINTENANCE)){
			return holidayMaintainHandler;
		}
		if (msgName.equals(MessageConstants.PROCESS_BPI_REC)){
			return processBPIRecHandler;
		}
		throw new PortalException(PortalException.NOT_SETUP);
	}
}

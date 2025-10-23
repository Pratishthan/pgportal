package com.fonepaisa.fpportal.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dto.BeneCreateDTO;
import com.fonepaisa.fpportal.aatma.vo.ActivateUserVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dto.*;
import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.dto.common.AttemptDetailDTO;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.exception.PortalException;

@Service("headerFilterFactory")
public class HeaderFilterFactory {
	@Autowired
	ChargesFormIdDTO charges_form_id;
	@Autowired
	UpdateMenuPermissionDTO updateMenu;
	@Autowired
	AvailableEnabledMenusDTO avial;
	@Autowired
	UserInfoDTO userInfo;
	@Autowired
	SwapChargesDTO swapCharges;
	@Autowired
	GetEmpIdNameRecordDTO empIdDTO;
	@Autowired
	addDisclaimerDTO addDisc;
	@Autowired
	GetStoreDetails getStoreDetails;
	@Autowired
	ChargesSwapCheckDTO check_charges;
	@Autowired
	ProcessPaymentVO processPayment;
	@Autowired
	StoreIdDTO getStoreId;
	@Autowired
	StoreIdDTO setStoreId;
	@Autowired
	MerchantInquirePayments merchantInquire;
	@Autowired
	MerchantDetailsDTO merchantDetails;
	@Autowired
	PayUsingShortUrlDTO payUsingUrl;
	@Autowired
	ChangePasswordDTO changePassword;
	@Autowired
	ForgotPasswordDTO forgotPassword;
	@Autowired
	ExtPgRefDTO extPgReference;
	@Autowired
	MerchanListDTO merchantList;
	@Autowired
	GenerateHostfileDTO generateHostFile;
	@Autowired
	MerchantPayoutDTO merchantPayout;
	@Autowired
	SucessTransDTO successTrans;
	@Autowired
	DashboardTranDTO dashboardTxns;
	@Autowired
	DashOverviewDTO dashboardOverview;
	@Autowired
	TransactionHistoryDTO transactionHistory;
	@Autowired
	MenuListDTO menuListx;
	@Autowired
	APIKeyDTO genAPIKey;
	@Autowired
	KeyPairDTO generateKeyPair;
	@Autowired
	APIKeyDTO getAPIKey;
	@Autowired
	ProcUserProfileDTO processUserProfile;
	@Autowired
	PaymentInquiryDTO paymentInquiry;
	@Autowired
	ActivateUserVO activateUser;
	@Autowired
	ClaimPaymentsDTO claimPayment;
	@Autowired
	CancelPaymentsDTO cancelPayments;
	@Autowired
	ReversePaymentsDTO reversePayments;
	@Autowired
	BulkPromoInDTO bulkPromoIn;
	@Autowired
	BulkCollectPayDTO bulkCollectPay;
	@Autowired
	BulkUploadDTO bulkUpload;
	@Autowired
	PayoutReqDTO payoutReq;
	@Autowired
	Merchant_inquire_payout merchantInquirePayout;
	@Autowired
	Payout_indiv_detail payoutIndvDetails;
	@Autowired
	Student_Data_uploadDTO studentDataUpload;
	@Autowired
	FetchSchoolDataDTO fetchSchoolData;
	@Autowired
	SchoolBulkRaiseDTO schoolBulkdw;
	@Autowired
	SchoolBulkCollectPayDTO schoolBulkCollectPay;
	@Autowired
	GenerateHashDTO generateHash;
	@Autowired
	EasyPayAddDTO easyPayAdd;
	@Autowired
	UploadMerImgDTO uploadMerchImg;
    @Autowired
    MerchantPayoutNotifDTO merchantPayoutNotifDTO;
	@Autowired
	MerchantInfoDTO merchantInfoDto;
	@Autowired
	WalletActivateDTO walletActivateDTO;
	@Autowired
	UpsertFormDTO upsertForm;
	@Autowired
	LoadFormIdDTO loadFormIds;
	@Autowired
	CreateMerchantDTO createMerchant;
	@Autowired
	GenerateMerchIdDTO genMerchId;
	@Autowired
	MerchantAvailDTO merchAvail;
	@Autowired
	UpdateTDRandTaxDTO updateTDR;
	@Autowired
	FetchUsersForMerchDTO fetchUser;
	@Autowired
	CreateSingleUserForMerchDTO createSingleUser;
	@Autowired
	FetchBulkSchoolReq fetchBulkSchoolReq;
	@Autowired
	RemoveSchoolPBreq removeSchoolPBR;
	@Autowired
	StudentDataUpdateDTO studentDataUpdate;
	@Autowired
	InquireReversalDTO	inquireReversalDTO;
	@Autowired
	ProcessReversalRequestDTO processReversalRequestDTO;
	@Autowired
	BulkCreateUsersDTO bulkCreateUsersDTO;
	@Autowired
	FetchBulkCreateUserListDTO fetchBulkCreateUserListDTO;
	@Autowired
	MerchantLoggerDTO merchantLoggerDTO;
	@Autowired
	ExistingChargesDTO existingCharge;
	@Autowired
	ExistingChargesDTO fetchFromId;
	@Autowired
	FetchConvFeePolDTO fetchConvFee;
	@Autowired
	SetupChargesDTO setupCharges;
	@Autowired
	UpdateSchoolDataDTO updateSchoolDataDTO;
	@Autowired
	UpdateEPIFRecordDTO updateEPIFRecordDTO;
	@Autowired
	OnboardingDashDTO onboardingDash;
	@Autowired
	FetchEpgidDTO fetchEpgidDTO;
	@Autowired
	FetchEpgAggrSumDTO fetchEpgAggrSumDTO;
    @Autowired
	FetchReconTrxnListDTO fetchReconTrxnListDTO;
    @Autowired
	FetchAddressTypesReconDTO fetchAddressTypesReconDTO;
	@Autowired
	FetchStudentdataDTO fetchStudentdataDTO;
	@Autowired
	FetchSchoolFeeReqDTO fetchSchoolFeeReqDTO;
	@Autowired
	BeneCreateDTO beneCreateDTO;
	@Autowired
	SplitPayoutInstDTO splitPayoutInstDTO;
	@Autowired
	ResendFeeReqDTO resendFeeReqDTO;
	@Autowired
	BulkTDRCalcDTO bulkTDRCalcDTO;
	@Autowired
	NotifyNewMerchantDTO notifyMerch;
	@Autowired
	UpdatePendFeeReqdto updatePendFeeReqdto;
	@Autowired
	ManageBenefsDTO manageBenefs;
	@Autowired
	BeneInstrDTO beneInstDTO;
	@Autowired
	MerchantDetailedInfoDTO merchantDetailedInfoDTO;
	@Autowired
	FetchPendingSchoolReqDTO  fetchPendingSchoolReq;
	@Autowired
	CalcTdrDTO calcTdrDTO;
	@Autowired
	KYCStatusUpdateofBenefDTO kycStatusUpdateofBenefDTO;
	@Autowired
	StoreDetailedInfoDTO storeDetailedInfoDTO;
	@Autowired
	ContactFeedbackDTO contactFeedbackDTO;
	@Autowired
	AttemptDetailDTO attemptDetailDTO;
	@Autowired
	FetchFeeReconcileDataDTO fetchFeeReconcileDataDTO; 
	@Autowired
	ModifyPendFeeReqDTO modifyPendFeeReqDTO; 
	@Autowired
	FetchBulkFaileMerReq fetchBulkMerReq;
	@Autowired
	FetchAutoSuggestDTO 	fetchAutoSuggestDTO;
	@Autowired
	CheckSavedChargesDTO chkSavedCharges;
	@Autowired
	SplitTranInquireDTO splitTranInquireDTO;
	@Autowired
	FetchBulkUpldTmpltIdDTO fetchBulkUpldTmpltIdDTO;
	@Autowired
	FetchPendFeeReqAdmDTO fetchPendFeeReqAdmDTO;
	@Autowired
	PayoutBankDetailDTO payoutBankDetailDTO;
	@Autowired
	SplitInqireDetailDTO splitInqireDetailDTO;
	@Autowired
	BinDetailDTO binDetailDTO;
	@Autowired
	WalletBalInqDTO walletBalInqDTO;
	@Autowired
	StrQrObjFetchDTO strQrObjFetchDTO;
	@Autowired
	FetchMerchPayoutRecordsDTO fetchMerchPayoutRecordsDTO;
	@Autowired
	FetchBankPayoutDtlsDTO fetchBankPayoutDtlsDTO;
	@Autowired
	MerGSTInvDTO merGSTInvDTO;
	@Autowired
	PGEnableDTO pGEnableDT0;
	@Autowired
	FundTransferDTO fundTransferDTO;
	@Autowired
	InquireFundsDTO inquireFundsDTO;
	@Autowired
	ProcessOtpDTO processOtpDTO;
	@Autowired
	FundsAddDTO fundsAddDTO;
	@Autowired
	FetchfrmExclArchDTO fetchfrmExclArchDTO;
	@Autowired
	UpdateExclArchStatusDTO updateExclArchStatusDTO;
	@Autowired
	BulkProcessRequestsDTO bulkProcessRequestsDTO;
	@Autowired
	WalletTranInqDTO walletTranInqDTO;
	@Autowired
	GetBankBalanceDTO getBankBalanceDTO;
	@Autowired
	CreateTenderDTO createTenderDTO;
	@Autowired
	ModifyTenderDTO modifyTenderDTO;
	@Autowired
	InquireTenderDTO inquireTenderDTO;
	@Autowired
	UpdateStudentStatusDTO updateStudentStatusDTO;
	@Autowired
	LastUplodTranDateDTO lastUplodTranDateDTO;
	@Autowired
	FundsTranWalletBalanceDTO fundsTranWalletBalanceDTO;
	@Autowired
	HolidayMaintainDTO holidayMaintainDTO;
	@Autowired
	ProcessBPIRecDTO processBPIRecDTO;
	@Autowired
	WalletTransferDTO walletTransferDTO;
	
	public HeaderFilterInterface getServiceHandler(String msgName) throws PortalException {
		if(msgName.equals(MessageConstants.CHARGES_FORM_ID)){
			return charges_form_id;
		}
		if (msgName.equals(MessageConstants.GET_STORE_DETAILS)){
			return getStoreDetails;
		}
		if (msgName.equals(MessageConstants.MERCHANT_COLLECT_PAYMENT)){
			return processPayment;
		}
		if (msgName.equals(MessageConstants.GET_USER_PREFERENCE)){
			return getStoreId;
		}
		if (msgName.equals(MessageConstants.SET_USER_PREFERENCE)){
			return setStoreId;
		}
		if (msgName.equals(MessageConstants.MERCHANT_INQUIRE_PAYMENTS)){
			return merchantInquire;
		}
		if (msgName.equals(MessageConstants.GET_MERCHANT_DETAIL)){
			return merchantDetails;
		}
		if (msgName.equals(MessageConstants.SHORT_URL_PAYMENT)){
			return payUsingUrl;
		}
		if (msgName.equals(MessageConstants.CHANGE_PASSWORD)){
			return changePassword;
		}
		if (msgName.equals(MessageConstants.FORGOT_USER_PASSWORD)){
			return forgotPassword;
		}
		if (msgName.equals(MessageConstants.FETCH_EXTERNAL_PG_REFERENCE)){
			return extPgReference;
		}
		if (msgName.equals(MessageConstants.GET_MERCHANT_LIST)){
			return merchantList;
		}
		if (msgName.equals(MessageConstants.GENERATE_HOSTFILE)){
			return generateHostFile;
		}
		if (msgName.equals(MessageConstants.MERCHANT_PAYOUT)){
			return merchantPayout;
		}
		if (msgName.equals(MessageConstants.GET_SUCESS_TXNS)){
			return successTrans;
		}
		if (msgName.equals(MessageConstants.GET_DASH_TXNS)){
			return dashboardTxns;
		}
		if (msgName.equals(MessageConstants.GET_DASH_HDR)){
			return dashboardOverview;
		}
		if (msgName.equals(MessageConstants.GET_TRANS_HISTORY)){
			return transactionHistory;
		}
		if (msgName.equals(MessageConstants.GEN_API_KEY)){
			return genAPIKey;
		}
		if (msgName.equals(MessageConstants.GENERATE_KEY_PAIR)){
			return generateKeyPair;
		}
		if (msgName.equals(MessageConstants.GET_API_KEY)){
			return getAPIKey;
		}
		if (msgName.equals(MessageConstants.PROCESS_USER_PROFILE)){
			return processUserProfile;
		}
		if (msgName.equals(MessageConstants.PAYMENT_INQUIRY)){
			return paymentInquiry;
		}
		if (msgName.equals(MessageConstants.ACTIVATE_USER)){
			return activateUser;
		}
		if (msgName.equals(MessageConstants.MERCHANT_CLAIM_PAYMENT)){
			return claimPayment;
		}
		if (msgName.equals(MessageConstants.MERCHANT_CANCEL_PAYMENT)){
			return cancelPayments;
		}
		if (msgName.equals(MessageConstants.MERCHANT_REVERSE_PAYMENT)){
			return reversePayments;
		}
		if (msgName.equals(MessageConstants.BULK_PROMO_IN)){
			return bulkPromoIn;
		}
		if (msgName.equals(MessageConstants.BULK_COLLECT_PAY)){
			return bulkCollectPay;
		}
		if (msgName.equals(MessageConstants.MERCHANT_BULK_UPLOAD)){
			return bulkUpload;
		}
		if (msgName.equals(MessageConstants.GET_PAYOUT_DETAIL_INQ_DOWNLOAD)){
			return payoutReq;
		}
		if (msgName.equals(MessageConstants.MERCHANT_PAYOUT_INQUIRE)){
			return merchantInquirePayout;
		}
		if (msgName.equals(MessageConstants.PAYOUT_IND_DETAIL_INQ)){
			return payoutIndvDetails;
		}
		if (msgName.equals(MessageConstants.STUDENT_DATA_UPLOAD)){
			return studentDataUpload;
		}
		if (msgName.equals(MessageConstants.FETCH_SCHOOL_PARAMS)){
			return fetchSchoolData;
		}
		if (msgName.equals(MessageConstants.SCHOOL_BULK_RAISE)){
			return schoolBulkdw;
		}
		if (msgName.equals(MessageConstants.SCHOOL_BULK_CPAY)){
			return schoolBulkCollectPay;
		}
		if (msgName.equals(MessageConstants.GENERATE_HASH)){
			return generateHash;
		}
		if (msgName.equals(MessageConstants.EASY_PAY_SERVICE)){
			return easyPayAdd;
		}
		if (msgName.equals(MessageConstants.GET_UPLOAD_MER_IMG_DOWNLOAD)){
			return uploadMerchImg;
		}
        if (msgName.equals(MessageConstants.MERCHANT_PAYOUT_NOTIF)){
            return merchantPayoutNotifDTO;
        }
		if (msgName.equals(MessageConstants.GET_MERCHANT_INFO)){
			return merchantInfoDto;
		}
		if (msgName.equals(MessageConstants.FETCH_LEGAL_ENTITY)){
			return merchantInfoDto;
		}
		if (msgName.equals(MessageConstants.WALLET_ACTIVATE)){
			return walletActivateDTO;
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
		if(msgName.equals(MessageConstants.UPDATE_TDR_AND_TAX_AMOUNT)){
			return updateTDR;
		}
		if(msgName.equals(MessageConstants.FETCH_USERS_FOR_MERCHANT)){
			return fetchUser;
		}
		if(msgName.equals(MessageConstants.CREATE_SINGLE_USER_FOR_MERCHANT)){
			return createSingleUser;
		}
		if(msgName.equals(MessageConstants.FETCH_PENDING_SCHOOL_BULK)){
			return fetchBulkSchoolReq;
		}
		if(msgName.equals(MessageConstants.REMOVE_PENDING_SCHOOL_BULK)){
			return removeSchoolPBR;
		}
		if(msgName.equals(MessageConstants.STUDENT_DATA_UPDATE)){
			return studentDataUpdate;
		}
		if(msgName.equals(MessageConstants.INQUIRE_REVERSAL)){
			return inquireReversalDTO;
		}
		if(msgName.equals(MessageConstants.PROCESS_REVERSAL_REQUEST)){
			return processReversalRequestDTO;
		}
		if(msgName.equals(MessageConstants.BULK_CREATE_USERS)){
			return bulkCreateUsersDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_BULK_CREATE_USER)){
			return fetchBulkCreateUserListDTO;
		}
		if(msgName.equals(MessageConstants.MERCHANT_LOG_UPLOAD)){
			return merchantLoggerDTO;
		}
		if(msgName.equals(MessageConstants.EXISTING_CHARGE_ID)){
			return existingCharge;
		}
		if(msgName.equals(MessageConstants.FETCH_CONV_FEE_POLICY)){
			return fetchConvFee;
		}
		if(msgName.equals(MessageConstants.SETUP_CHARGES)){
			return setupCharges;
		}
		if(msgName.equals(MessageConstants.APPLY_EXISTING_CHARGE)){
			return existingCharge;
		}
		if(msgName.equals(MessageConstants.UPDATE_SCHOOL_PARAMS)){
			return updateSchoolDataDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_FORM_ID)){
			return fetchFromId;
		}
		if(msgName.equals(MessageConstants.UPDATE_EPIF_REAMRKS)){
			return updateEPIFRecordDTO;
		}
		if(msgName.equals(MessageConstants.ONBOARDING_DASHBOARD)){
			return onboardingDash;
		}
		if(msgName.equals(MessageConstants.FETCH_EXISTING_MERCHANT)){
			return upsertForm;
		}
		if(msgName.equals(MessageConstants.FETCH_EXISTING_CHARGE)){
			return upsertForm;
		}
		if(msgName.equals(MessageConstants.GET_USER_INFO)){
			return userInfo;
		}
        if(msgName.equals(MessageConstants.FETCH_EPGID)){
			return fetchEpgidDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_AGGREPGSUM)){
			return fetchEpgAggrSumDTO;
		}
        if(msgName.equals(MessageConstants.FETCH_RECON_TRXN)){
			return fetchReconTrxnListDTO;
		}
        if(msgName.equals(MessageConstants.FETCH_RECON_AGGR_ADDRESS_TYPES)){
			return fetchAddressTypesReconDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_STUDENT_DATA)){
			return fetchStudentdataDTO;
		}
		if (msgName.equals(MessageConstants.SCHOOL_COLLECT_PAYMENT)){
			return processPayment;
		}
		if (msgName.equals(MessageConstants.SCHOOL_FEE_DATA)){
			return fetchSchoolFeeReqDTO;
		}
		if (msgName.equals(MessageConstants.ADD_BENE_ID)){
			return beneCreateDTO;
		}
		if (msgName.equals(MessageConstants.SPLIT_INSTRUCTION)){
			return splitPayoutInstDTO;
		}
		if (msgName.equals(MessageConstants.RESEND_FEE_REQ)){
			return resendFeeReqDTO;
		}
		if (msgName.equals(MessageConstants.BULK_UPLOAD_TDR_TAX_ADD)){
			return bulkTDRCalcDTO;
		}
		if (msgName.equals(MessageConstants.NOTIFY_NEW_MERCH)) {
			return notifyMerch;
		}
		if(msgName.equals(MessageConstants.FETCH_MENU_LIST)){
			return menuListx;
		}
        if(msgName.equals(MessageConstants.FETCH_AVAILABLE_ENABLED_MENU)){
			return avial;
		}
        if(msgName.equals(MessageConstants.UPDATE_MENU_PERMISSION)){
			return updateMenu;
		}
		if (msgName.equals(MessageConstants.UPDATE_PENDING_FEE_REQ)){
			return updatePendFeeReqdto;
		}
		if (msgName.equals(MessageConstants.FETCH_BENEFS)){
			return manageBenefs;
		}
		if(msgName.equals(MessageConstants.BENEF_INSTR_DETAIL)){
			return beneInstDTO;
		}
		if (msgName.equals(MessageConstants.FETCH_MERCH_DETAIL_INFO)){
			return merchantDetailedInfoDTO;
		}
		if (msgName.equals(MessageConstants.SCHOOL_PENDING_FEE_FETCH)){
			return fetchPendingSchoolReq;
		}
		if (msgName.equals(MessageConstants.CALC_TDR)){
			return calcTdrDTO;
		}
		if(msgName.equals(MessageConstants.UPDATE_BENEF_KYC_STATUS)){
			return kycStatusUpdateofBenefDTO;
		}
		if (msgName.equals(MessageConstants.FETCH_STORE_DETAIL_INFO)){
			return storeDetailedInfoDTO;
		}
		if (msgName.equals(MessageConstants.CONTACT_FEEDBACK_INFO)){
			return contactFeedbackDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_FEE_RECONCILE_DATA)){
			return fetchFeeReconcileDataDTO;
		}
		if(msgName.equals(MessageConstants.MODIFY_PENDING_FEE_REQ)){
			return modifyPendFeeReqDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_FAILED_BULK_REQ)){
			return fetchBulkMerReq;
		}
		if(msgName.equals(MessageConstants.FETCH_AUTO_SUGGEST_DETAIL)){
			return fetchAutoSuggestDTO; 
		}
		if(msgName.equals(MessageConstants.CHECK_SAVED_CHARGES)){
			return chkSavedCharges;
		}
		if(msgName.equals(MessageConstants.SPLIT_TRAN_INQUIRE)){
			return splitTranInquireDTO;
		}
		if(msgName.equals(MessageConstants.CHECK_CHARGE)){
			return check_charges;
		}
		if(msgName.equals(MessageConstants.FETCH_BULK_UPLD_TMPLT_ID)){
			return fetchBulkUpldTmpltIdDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_PENDING_FEE_REQ)){
			return fetchPendFeeReqAdmDTO;
		}
		if(msgName.equals(MessageConstants.SWAP_CHARGES)){
			return swapCharges;
		}
		if(msgName.equals(MessageConstants.SPLIT_PAYOUT_INQUIRE)){
			return payoutBankDetailDTO;
		}
		if(msgName.equals(MessageConstants.SPLIT_PAYOUT_INQUIRE_DETAIL)){
			return splitInqireDetailDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_BIN_DETAIL)){
			return binDetailDTO;
		}
		if(msgName.equals(MessageConstants.WALLET_GET_BALANCE)){
			return walletBalInqDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_STR_QR_OBJ)){
			return strQrObjFetchDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_MERCH_PAYOUT_RECS)){
			return fetchMerchPayoutRecordsDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_BANK_PAYOUT_DTLS)){
			return fetchBankPayoutDtlsDTO;
		}
		if(msgName.equals(MessageConstants.MERCHANT_GST_INV_DWNLD)){
            return merGSTInvDTO;
        }
		if(msgName.equals(MessageConstants.EMP_ID)){
            return empIdDTO;
        }
		if(msgName.equals(MessageConstants.ADD_DISCLAIMER)){
            return addDisc;
        }
		if(msgName.equals(MessageConstants.ENABLE_MERCHANT_PG)){
			return pGEnableDT0;
		}
		if(msgName.equals(MessageConstants.FUND_TRANSFER_PROCESS)){
			return fundTransferDTO;
		}
		if(msgName.equals(MessageConstants.FUNDS_INQUIRE)){
			return inquireFundsDTO;
		}
		if(msgName.equals(MessageConstants.PROCESS_OTP)){
			return processOtpDTO;
		}
		if(msgName.equals(MessageConstants.FUNDS_ADD_REQ)){
			return fundsAddDTO;
		}
		if(msgName.equals(MessageConstants.FETCH_EXCL_ARCH_DATA)){
			return fetchfrmExclArchDTO;
		}
		if(msgName.equals(MessageConstants.UPDATE_EXCEL_ARCH_STAT)){
			return updateExclArchStatusDTO;
		}
		if(msgName.equals(MessageConstants.BULK_PROCESS_REQS)){
			return bulkProcessRequestsDTO;
		}
		if(msgName.equals(MessageConstants.WALLET_TRAN_INQUIRY)){
			return walletTranInqDTO;
		}
		if(msgName.equals(MessageConstants.GET_BANK_BALANCE)){
			return getBankBalanceDTO;
		}
		if(msgName.equals(MessageConstants.CREATE_TENDER)){
			return createTenderDTO;
		}
		if(msgName.equals(MessageConstants.VERIFY_TENDER)){
			return modifyTenderDTO;
		}
		if(msgName.equals(MessageConstants.ENQUIRE_TENDER)){
			return inquireTenderDTO;
		}
		if(msgName.equals(MessageConstants.UPDATE_STUDENT_STATUS)){
			return updateStudentStatusDTO;
		}
		if(msgName.equals(MessageConstants.GET_LAST_TRAN_UPLD_DATE)){
			return lastUplodTranDateDTO;
		}
		if(msgName.equals(MessageConstants.FUND_TRANSFER_WALLET_BALANCE)){
			return fundsTranWalletBalanceDTO;
		}
		if(msgName.equals(MessageConstants.HOLIDAY_MAINTENANCE)){
			return holidayMaintainDTO;
		}
		if(msgName.equals(MessageConstants.PROCESS_BPI_REC)){
			return processBPIRecDTO;
		}
		if(msgName.equals(MessageConstants.WALLET_TRANSFER)){
			return walletTransferDTO;
		}

		throw new PortalException(PortalException.NOT_SETUP);
	}
}

package com.fonepaisa.fpportal.aatma.handler;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class AATMARequestFactory {

	public static AATMARequestHandlerInterface getAATMARequestHandler(String msgName, Object msgObject) throws PortalException {
		
		if (msgName.equals(AATMAConstants.AUTH_MSG)){
			return new AuthMessage();
		}
		if (msgName.equals(AATMAConstants.PROCESS_PAYMENT)){
			return new ProcessPayment();
		}
		if (msgName.equals(AATMAConstants.GET_WALLET_DETAIL)){
			return new GetWalletDetail();
		}
		if (msgName.equals(AATMAConstants.GET_TRAN_INQ)){
			return new GetTranInq();
		}
        if (msgName.equals(AATMAConstants.VERIFY_EMAIL)){
            return new VerifyEmail();
        }
		if (msgName.equals(AATMAConstants.ACTIVATE_USER)){
			return new ActivateUser();
		}
		if (msgName.equals(AATMAConstants.MERCHANT_INQUIRE_PAYMENTS)){
			return new InquirePayments();
		}
		if (msgName.equals(AATMAConstants.MERCHANT_INQUIRE_PAYOUT)){
			return new PayoutInquireHandler();
		}
		if (msgName.equals(AATMAConstants.CONSUMER_REG)){
			return new ConsumerRegistrationHandler();
		}
		if (msgName.equals(AATMAConstants.WALLET_DISABLING)){
			return new Wallet_DisablingHandler();
		}
		if (msgName.equals(AATMAConstants.GET_MERCHANT_DETAIL)){
			return new GetMerchantDetails();
		}
		if (msgName.equals(AATMAConstants.PROCESS_MERCHANT_WALLET)){
			return new ActivateWallet();
		}
		if (msgName.equals(AATMAConstants.PROCESS_USER_PROFILE)){
			return new ProcessUserProfile();
		}
		if (msgName.equals(AATMAConstants.RESET_PASSWORD)){
			return new ProcessForgotPassword();
		}
		if (msgName.equals(AATMAConstants.SAVE_USER_PREFERNCES)){
			return new ProcessSaveUserPreferences();
		}
		if (msgName.equals(AATMAConstants.GET_USER_PREFERNCES)){
			return new ProcessGetUserPreferences();
		}
		if (msgName.equals(AATMAConstants.GENERATE_API_KEY)){
			return new GenerateAPIKey();
		}
		if (msgName.equals(AATMAConstants.GET_API_KEY)){
			return new GetAPIKey();
		}
		if (msgName.equals(AATMAConstants.MERCHANT_PAYOUT)){
			return new MerchantPayout();
		}
		if (msgName.equals(AATMAConstants.GENERATE_HOST)){
			return new GenerateHost();
		}
		if (msgName.equals(AATMAConstants.CHANGE_PWD)){
			return new ChangePassword();
		}
		if (msgName.equals(AATMAConstants.COLLECT_PAY_REQUEST)){
			return new ProcessCollectPayRequest();
		}
		if (msgName.equals(AATMAConstants.PROCESS_REVERSAL_REQUEST)){
			return new ProcessReversalRequest();
		}
		if (msgName.equals(AATMAConstants.ADD_USER)){
			return new CreateUserForMerch();
		}
		if (msgName.equals(AATMAConstants.CAL_TDR_SRC_REQUEST)){
			return new CalcTdrSrcHandler();
		}
		if (msgName.equals(AATMAConstants.UPDATE_TDR)){
			return new UpdateTDR();
		}
		if (msgName.equals(AATMAConstants.FETCH_CHARGE)){
			return new FetchChargesHandler();
		}
		if (msgName.equals(AATMAConstants.ADD_WALLET)){
			return new AddWallet();
		}
		if (msgName.equals(AATMAConstants.PROCESS_OTP)){
			return new ProcessOTP();
		}
		throw new PortalException(PortalException.NOT_SETUP);		
	}	
}

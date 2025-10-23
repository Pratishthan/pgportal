package com.fonepaisa.portal.impl.process;
import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.BankAccountUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FtrandUtil;
import com.fonepaisa.portal.common.PMETUtil;
import com.fonepaisa.portal.common.PayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.SubsidyStatusDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class SubsidyStatusImpl  extends ProcessImpl implements ProcessRequestInterface{


	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(SubsidyStatusImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.GET_SUBSIDY_STATUS;
	}
	@Override
	public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		return null;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		SubsidyStatusDTO request =  (SubsidyStatusDTO) ioMsg;
		
		CommonUtil.validateMandatoryInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		
		
		wallet_account_master wam = WalletUtil.fetchWallet(portalSession,request.getMerchant_id(),request.getMerchant_id());
		log.info("wallet ::"+wam);
		if(wam==null) {
			log.info("This merchant does not exists");
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		return;
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		log.info("subsidy status process");
		SubsidyStatusDTO request  =  (SubsidyStatusDTO) ioMsg;
		wallet_account_master wam = WalletUtil.fetchWallet(portalSession,request.getMerchant_id(),request.getMerchant_id());
		/*BigDecimal merch_wallet   = new BigDecimal(wam.getAcct_bal());
		BigDecimal unused_bal     = WalletUtil.fetchAllBalancesUnderInstn(portalSession, request.getMerchant_id());
		BigDecimal pending_bal    = PayoutUtil.getPendingPayoutsUnderMatInstn(portalSession, request.getMerchant_id());
		BigDecimal pending_bal_fu = PMETUtil.fetchPendingPaymentsUnderMerch(portalSession, request.getMerchant_id());
		
		merch_wallet 			  = merch_wallet.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		unused_bal 	 			  = unused_bal.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		pending_bal  			  = pending_bal.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		pending_bal_fu            = pending_bal_fu.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		BigDecimal sum		      = merch_wallet.add(unused_bal);
		sum            			  = sum.add(pending_bal);
		sum            			  = sum.add(pending_bal_fu);
		sum  			  		  = sum.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		request.setUnallocated_subsidy(merch_wallet.doubleValue());
		request.setUnutilized_subsidy(unused_bal.doubleValue());
		request.setPending_merchant_payout(pending_bal.doubleValue());
		request.setPending_merchant_payout_for_fu(pending_bal_fu.doubleValue());
		request.setTotal_amt(sum.doubleValue());*/

		BigDecimal walletTotalSum = FtrandUtil.MasterWalletTotalBalance(portalSession,wam.getWallet_acct_id());
		BigDecimal totalPaidOut   = PayoutUtil.getTotalSumOfSuccessPayoutsUnderMatInstnId(portalSession, request.getMerchant_id()) ;
		log.info("sum "+totalPaidOut.doubleValue());
		walletTotalSum 			  = walletTotalSum.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		totalPaidOut 	 		  = totalPaidOut.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		
		BigDecimal diff		      = walletTotalSum.subtract(totalPaidOut);
		diff  			  		  = diff.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		request.setWallet_tot_bal(walletTotalSum.doubleValue());
		request.setTotal_paid_out(totalPaidOut.doubleValue());
		request.setDiff(diff.doubleValue());
		request.setDate_time_of_status(new SimpleDateFormat(Constants.DATE_TIME_RESP_FORMAT).format(new Date()));
		BAM bam = BankAccountUtil.fetchBamForBankAcctId(portalSession, wam.getBank_acct_id());
		request.setAccount_num(bam.getBank_acct_number());
		request.setAccount_ifsc(request.getAccount_ifsc());
		return;
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(SubsidyStatusDTO.class);
		return processMetaVO;
	}
		
}

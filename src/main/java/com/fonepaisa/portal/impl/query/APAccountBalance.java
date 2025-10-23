package com.fonepaisa.portal.impl.query;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.QryConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.dto.inquiry.APAccountBalanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.QryImpl;
import com.fonepaisa.portal.interfaces.QryInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Component
public class APAccountBalance extends QryImpl implements QryInterface{
	static Logger log = Logger.getLogger(APAccountBalance.class.getName());

	@Override
	public String getType() {
		return QryConstants.AP_WALLET_BALANCE;
	}
	@Override
	public String getHash(PortalSession portalSession,
			QryDTO queryDto) throws PortalException {
		APAccountBalanceDTO request= (APAccountBalanceDTO)queryDto;
		return request.getId()+Constants.HASH_DELIMITER+request.getMerchant_id()+Constants.HASH_DELIMITER;
	}
	

	@Override
	public void validate(PortalSession portalSession, QryDTO ioMsg) throws PortalException {
		APAccountBalanceDTO request= (APAccountBalanceDTO)ioMsg;
		if(request.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)) {
			CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.MERCHANT_ID_INVALID);
			request.setInstn_id(request.getMerchant_id());
		}
		CommonUtil.commonValidation(portalSession, request);
		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
	}

	@Override
	public void fetch(PortalSession portalSession, QryDTO ioMsg) throws PortalException, NoSuchAlgorithmException {
		APAccountBalanceDTO request= (APAccountBalanceDTO)ioMsg;
		String acctsPayableMerchId = PropertyImpl.fetchAccountsPayableMerchant(portalSession);

		try {
			GetWalletDetailVO getWalletDetailVo = WalletUtil.getWalletBal(portalSession,request.getMerchant_id(),
					null,acctsPayableMerchId);
			request.setBalance(getWalletDetailVo.getAvail_bal());
		}catch(PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		if(request.getBalance()!=null) {
			request.setResp_code(AATMAConstants.RESPONSE_CODE_SUCCESS);
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}else {
			throw new PortalException(PortalException.NO_ENTRIES_FOR_DATE_RANGE);
		}

	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("wallet balance");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(APAccountBalanceDTO.class);
		return processMetaVO;
	}

}

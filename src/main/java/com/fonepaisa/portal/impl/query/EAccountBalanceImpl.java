package com.fonepaisa.portal.impl.query;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.portal.common.BAMUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.QryConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.dto.QryDTO;
import com.fonepaisa.portal.dto.inquiry.APAccountBalanceDTO;
import com.fonepaisa.portal.dto.inquiry.EAccountBalanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.QryImpl;
import com.fonepaisa.portal.interfaces.QryInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class EAccountBalanceImpl extends QryImpl implements QryInterface{
	static Logger log = Logger.getLogger(EAccountBalanceImpl.class.getName());

	@Override
	public String getType() {
		return QryConstants.E_ACCOUNT_BALANCE_INQUIRY;
	}
	@Override
	public String getHash(PortalSession portalSession,
			QryDTO queryDto) throws PortalException {
		EAccountBalanceDTO request= (EAccountBalanceDTO)queryDto;
		request.postConstruct();
		return request.getId()+Constants.HASH_DELIMITER+request.getMerchant_id()+Constants.HASH_DELIMITER+request.getE_account_id()+Constants.HASH_DELIMITER;
	}
	
	@Override
	public void validate(PortalSession portalSession, QryDTO ioMsg) throws PortalException {
		EAccountBalanceDTO request = (EAccountBalanceDTO)ioMsg;
		if(!CommonUtil.isSet(request.getInstn_id())) {
			CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.MERCHANT_ID_INVALID);
			request.setInstn_id(request.getMerchant_id());
		}
		CommonUtil.commonValidation(portalSession, request);
		CommonUtil.validateMandatoryInput(request.getE_account_id(),TypeConstants.ACCOUNT_ID_LENGTH, PortalException.INVALID_E_ACCOUNT_ID);
		if(MerchantUtil.fetchInstitution(portalSession,request.getMerchant_id())==null) {
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		if(MerchantUtil.fetchInstitution(portalSession,request.getId())==null) {
			throw new PortalException(PortalException.ID_INVALID);
		}
	   if(WalletUtil.validateEAccountId(portalSession,request.getMerchant_id(),request.getE_account_id())) {
		   throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID);
	   }
		
		
	}

	@Override
	public void fetch(PortalSession portalSession, QryDTO ioMsg) throws PortalException, NoSuchAlgorithmException {
		EAccountBalanceDTO request = (EAccountBalanceDTO)ioMsg;
		
		try {
			GetWalletDetailVO getWalletDetailVo = WalletUtil.getWalletBal(portalSession,request.getE_account_id(),
					null,request.getMerchant_id());
			request.setAvail_balance(getWalletDetailVo.getAvail_bal());
			request.setAcct_balance(getWalletDetailVo.getAcct_bal());
			request.setHold_balance(getWalletDetailVo.getHold_bal());
		}catch(PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw e;
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("e_account_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("balance");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(EAccountBalanceDTO.class);
		return processMetaVO;
	}

}

package com.fonepaisa.portal.impl.process;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantPayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.MPT;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.MerchantPayoutReleaseDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class MerchantPayoutReleaseImpl  extends ProcessImpl implements ProcessRequestInterface{


	@Autowired
	AATMAUtil aatmaUtil;

	static Logger log = Logger.getLogger(MerchantPayoutReleaseImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.MERCHANT_PAYOUT_RELEASE;
	}
	@Override
	public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
	/*	MerchantPayoutReleaseDTO request =  (MerchantPayoutReleaseDTO) ioMsg;
		return Constants.HASH_DELIMITER + request.getRequest_id() + Constants.HASH_DELIMITER; */
		return null;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		MerchantPayoutReleaseDTO request =  (MerchantPayoutReleaseDTO) ioMsg;
		
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			if(CommonUtil.isSet(request.getId())==false){
				request.setId(request.getInstn_id());
			}
			if(CommonUtil.isSet(request.getMerchant_id())==false){
				request.setMerchant_id(request.getInstn_id());
			}
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);

			if(CommonUtil.isSet(request.getMerchant_id())){
				if( ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
					throw new PortalException(PortalException.INVALID_MERCHANT_ID);
				}
			}
			
			if(!request.getId().equals(request.getMerchant_id())){
				log.info("Authorization of Institution");
				if (AuthUtil.doesInstnPermissionExist(portalSession,request.getId(),request.getMerchant_id())){
					throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
				}
			}
		}
		/*Merchant_Master_Table merchantData = MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
		if(merchantData==null) {
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}*/
		MPT merchPayoutTbl  = MerchantPayoutUtil.fetchMPT(portalSession, request.getMerchant_id());
		if(merchPayoutTbl.getBlock_payout_flg()==null) {
			throw new PortalException(PortalException.PAYOUT_ALREADY_RELEASED);
		}else if(merchPayoutTbl.getBlock_payout_flg().equals(Constants.N)) {
			throw new PortalException(PortalException.PAYOUT_ALREADY_RELEASED);
		}

		
		return;
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		MerchantPayoutReleaseDTO request =  (MerchantPayoutReleaseDTO) ioMsg;
		MPT merchPayoutTbl  = MerchantPayoutUtil.fetchMPT(portalSession, request.getMerchant_id());
		if(merchPayoutTbl.getBlock_payout_flg()==null) {
			throw new PortalException(PortalException.PAYOUT_ALREADY_RELEASED);
		}else if(merchPayoutTbl.getBlock_payout_flg().equals(Constants.N)) {
			throw new PortalException(PortalException.PAYOUT_ALREADY_RELEASED);
		}
		if(MerchantPayoutUtil.releaseMerchantPayout(portalSession, request.getMerchant_id(), request)) {
			try {
				JSONArray notifCoordinates = new JSONArray();
	            NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
		        coordinate1.setType(Constants.MERCHANT_NOTIF_TYPE);
		        coordinate1.setId_1(request.getMerchant_id());
		        notifCoordinates.add(coordinate1);
		        CommonUtil.asyncSendToNotificationServer(CommonUtil.createJsonObjFromObj(merchPayoutTbl)
		        		, notifCoordinates, Constants.MERCHANT_PAYOUT_BLOCK_NOTIF, request.getMerchant_id());
			} catch (Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
			}
		}else {
			throw new PortalException(PortalException.FAILED_TO_RELEASE_PAYOUT);
		}
		
	}
        
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(MerchantPayoutReleaseDTO.class);
		return processMetaVO;
	}

}

package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.BatchProcessPaymentsVO;
import com.fonepaisa.portal.aatma.vo.BulkWalletCreditVO;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.POSUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.EPGMT;
import com.fonepaisa.portal.db.core.EPT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.common.CDMT_POS;
import com.fonepaisa.portal.dto.process.ReplayPosPaymentDTO;
import com.fonepaisa.portal.dto.process.ReplayPosPaymentRecordDTO;
import com.fonepaisa.portal.dto.process.SubsidyCreditRecordDTO;
import com.fonepaisa.portal.dto.process.SubsidyCreditsBatchProcessDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.handler.BaseBatchProcessHandler;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class SubsidyCreditsImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(SubsidyCreditsImpl.class);

	@Override
	public String getType() {
		return BatchConstants.SUBSIDY_CREDITS;
	}

	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		SubsidyCreditsBatchProcessDTO request=(SubsidyCreditsBatchProcessDTO)ioMsg;
		log.info("Validate Request for Add");
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			CommonUtil.validateNonMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);
			if(CommonUtil.isSet(request.getId())==false){
				request.setId(request.getInstn_id());
			}
			if(CommonUtil.isSet(request.getMerchant_id())==false){
				request.setMerchant_id(request.getInstn_id());
			}
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
			CommonUtil.validateMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);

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
			if (PaymentRequestUtil.doesBatchExist(portalSession, request.getMerchant_id(),request.getRequest_id())){
				throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
			}
		}

		if (CommonUtil.isSet(request.getRequest_id())==false){
			if(request.getSign() == null || request.getSign().trim().isEmpty()){
				Calendar cal = Calendar.getInstance();
				request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
			}
		}
		Merchant_Master_Table memt=MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
		if(memt == null){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		CommonUtil.validateMandatoryInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,request.getMerchant_id(),request.getMerchant_id());
		if(walletDtl==null){
			throw new PortalException(PortalException.FEATURE_NOT_ENABLED_FOR_MERCHANT);
		}
		portalSession.setRemarks("Subsidy credit :"+memt.getName());
		log.info("Validate Request for Add completed");
		return;


	}

	@SuppressWarnings("unchecked")
	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
					throws PortalException {
		SubsidyCreditsBatchProcessDTO reqMsg=(SubsidyCreditsBatchProcessDTO)ioMsg;
		ArrayList<SubsidyCreditRecordDTO> requests = (ArrayList<SubsidyCreditRecordDTO>) CommonUtil.generateArrayListFromJsonArray(requestsArray, SubsidyCreditRecordDTO.class, portalSession);
		reqMsg.setRequests(requests);
		return ;
	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		SubsidyCreditRecordDTO rec= (SubsidyCreditRecordDTO) ioMsg;
		SubsidyCreditsBatchProcessDTO request=(SubsidyCreditsBatchProcessDTO) portalSession.getMesgData();
		/*
		private String account;
		private BigDecimal amount;
		private String purpose;
		private String remarks;
		@JsonIgnore
		private String srl_num;
		private String request_id;
		private Character status;
		 */
		//1- Account length validation
		CommonUtil.validateMandatoryInput(rec.getRegistration_no(),TypeConstants.AADHAR_LENGTH,PortalException.REGISTRATION_NO_INVALID);
		//2. Amount validation
		if (rec.getSubsidy_approved().compareTo(CommonUtil.initAmount())<=0){
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		//3. Purpose non mandatory
		CommonUtil.validateNonMandatoryInput(rec.getPurpose(),TypeConstants.EVENT_ID_LENGTH,PortalException.INVALID_PURPOSE);
		//4. Remarks non mandatory
		CommonUtil.validateNonMandatoryInput(rec.getRemarks(),TypeConstants.REMARKS_LENGTH,PortalException.REMARKS_LENGTH_INVALID);
		//5. Check Account exists
		wallet_account_master walletDtl=WalletUtil.fetchWallet(portalSession,request.getMerchant_id(),rec.getRegistration_no());
		if(walletDtl==null){
			throw new PortalException(PortalException.NO_FARMER_CREATED_WITH_REG_NO);
		}
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		SubsidyCreditsBatchProcessDTO reqMsg=(SubsidyCreditsBatchProcessDTO)batchIOMsg;
		for (int i =0; i < reqMsg.getRequests().size();i++){
			SubsidyCreditRecordDTO rec= reqMsg.getRequests().get(i);
			rec.setSrl_num(CommonUtil.getPaymentRequestSrlNum(i));
			if (CommonUtil.isSet(rec.getRequest_id())==false){
				rec.setRequest_id(reqMsg.getRequest_id()+rec.getSrl_num());
			}
		}	
		return;
	}

	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		log.debug("post process ");
		SubsidyCreditsBatchProcessDTO reqMsg=(SubsidyCreditsBatchProcessDTO)batchIOMsg;
		BulkWalletCreditVO bulkWalletCreditVo = new BulkWalletCreditVO();
		/*bulkWalletCreditVo.setInstn_id(reqMsg.getInstn_id());
		bulkWalletCreditVo.setFmt_user_id(reqMsg.getFmt_user_id());
		bulkWalletCreditVo.setUser_id(reqMsg.getUser_id());
		bulkWalletCreditVo.setToken(reqMsg.getToken());*/
		bulkWalletCreditVo.setBatch_id(reqMsg.getRequest_id());
		bulkWalletCreditVo.setEvent_id(AATMAConstants.SUBSIDY_CREDIT);
		aatmaUtil.processBulkWalletCreditVo(portalSession, bulkWalletCreditVo);
		log.debug("bulk credit request sent");
		return;

	}
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		SubsidyCreditRecordDTO rec= (SubsidyCreditRecordDTO) ioMsg;
		SubsidyCreditsBatchProcessDTO request=(SubsidyCreditsBatchProcessDTO) portalSession.getMesgData();
		PaymentRequestUtil.createSubsidyCreditPaymentRequest(portalSession, request, rec,AATMAConstants.SUBSIDY_CREDIT);
		return;
	}


	@Override
	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);		
	}

	@Override
	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {

		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}

	@Override
	public void validateRequestForProcess(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void validateRequestForExecute(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
	}



	@Override
	public void preModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void validateRecordForProcess(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	@Override
	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

	}

	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg){
		SubsidyCreditsBatchProcessDTO reqMsg=(SubsidyCreditsBatchProcessDTO) ioMsg;
		return reqMsg.getRequests();
	}

	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {

		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(SubsidyCreditsBatchProcessDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(SubsidyCreditRecordDTO.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		return batchProcessMetaVo;
	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((SubsidyCreditsBatchProcessDTO)batchIOMsg).getMerchant_id();
	}
}

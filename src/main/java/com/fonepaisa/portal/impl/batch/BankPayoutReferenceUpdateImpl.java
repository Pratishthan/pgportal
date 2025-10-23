package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.EXT_PAYMENT_INFO_FILE;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.common.Summary;
import com.fonepaisa.portal.dto.process.BankReferenceUpdateDTO;
import com.fonepaisa.portal.dto.process.BankReferenceDetailsObj;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Component
public class BankPayoutReferenceUpdateImpl extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	private static Logger log = Logger.getLogger(BankPayoutReferenceUpdateImpl.class);
	
	@Override
	public String getType() {
		return BatchConstants.BANK_REFERENCE_UPDATE;
	}

	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		BankReferenceUpdateDTO request=(BankReferenceUpdateDTO)ioMsg;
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
		}
		
		if (CommonUtil.isSet(request.getRequest_id())==false){
			if(request.getSign() == null || request.getSign().trim().isEmpty()){
				Calendar cal = Calendar.getInstance();
				request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
			}
		}
		
		CommonUtil.validateMandatoryInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		log.info("Validate Request for Add completed");
		return;
	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO ioMsg,JSONArray requestsArray)
			throws PortalException {
		log.debug("fetch result set");
		BankReferenceUpdateDTO reqMsg=(BankReferenceUpdateDTO)ioMsg;
		
		ArrayList<BankReferenceDetailsObj> requests = (ArrayList<BankReferenceDetailsObj>) CommonUtil.generateArrayListFromJsonArray(requestsArray, BankReferenceDetailsObj.class, portalSession);
		reqMsg.setRequests(requests);
		return;
	}

    
    public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
            PortalSession portalSession, BatchProcessDTO ioMsg){
    	BankReferenceUpdateDTO reqMsg=(BankReferenceUpdateDTO)ioMsg;
        return reqMsg.getRequests();
    }
    
	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		BankReferenceDetailsObj rec= (BankReferenceDetailsObj) ioMsg;
		//BankReferenceUpdateDTO request=(BankReferenceUpdateDTO) portalSession.getMesgData();
		log.debug("validate record add "+rec.toString());
		CommonUtil.validateMandatoryInput(rec.getFp_utr_num(), TypeConstants.URN_LENGTH, PortalException.INVALID_FP_UTR_NUMBER);
		if(rec.getTran_amt().compareTo(CommonUtil.initAmount())<=0){
			throw new PortalException(PortalException.AMOUNT_LESS_THAN_ZERO);
		}
		BPI bpi = PayoutUtil.fetchBPIRecOnBankUrn(rec.getFp_utr_num(), portalSession);
		if(bpi == null) {
			throw new PortalException(PortalException.INVALID_FP_UTR_NUMBER);
		}
		
		/*if(CommonUtil.isSet(bpi.getBank_reference())){
			throw new PortalException(PortalException.BANK_REF_ALREADY_UPDATE);
		}else*/ if(bpi.getStatus_flg()==null || bpi.getStatus_flg()==' '){
			throw new PortalException(PortalException.ALREADY_MARKED_FAILURE);
		}else{
			log.info("valid fp utr number");
		}
		BigDecimal actualPayout = CommonUtil.getActualPayout(bpi.getPayment_amt(),
				bpi.getPayment_amt_dr_cr_ind(),bpi.getAdj_amt_dr_cr_ind(), bpi.getAdj_amt());			
		log.debug("Comparing payout amount "+actualPayout+" and adjustment amount "+rec.getTran_amt());
		if(actualPayout.compareTo(rec.getTran_amt())==0){
			log.debug("valid tran amt");
		}else{
			log.error("amount mismatch so throwing error");
			rec.setResp_code(PortalException.getCode(PortalException.AMOUNT_MISMATCH));
			rec.setResp_msg(PortalException.getDescription((PortalException.AMOUNT_MISMATCH)));
			CommonUtil.sendOperationsEmail(CommonUtil.createJsonObjFromObj(rec), 
					Constants.BANK_PAYOUT_REF_UPDATE_FAIL);
			throw new PortalException(PortalException.AMOUNT_MISMATCH);
		}
		
		log.debug("validate record add done "+rec.toString());
		return;
	}

	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		return;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {
		
		BankReferenceUpdateDTO request = (BankReferenceUpdateDTO) batchIOMsg;
		//BigDecimal failureSum          = CommonUtil.initAmount();
		HashMap<String, Summary> bpiSumary = new HashMap<String, Summary>();
		//HashMap<String, JSONArray> bpiJsonData  = new HashMap<String, JSONArray>();
		for(int i=0;i<request.getRequests().size();i++) {
			log.debug("checking for "+request.getRequests().get(i).getFp_utr_num());
			if(request.getRequests().get(i).getFinal_status().equals(Constants.FAILED)) {
				log.debug("failure record is "+request.getRequests().get(i).getFp_utr_num()+" of"
						+ " amt "+request.getRequests().get(i).getTran_amt());				
				BPI bpiRec = new BPI();
				//try{
					bpiRec        = PayoutUtil.fetchBPIRec(request.getRequests().get(i).getOrig_urn(), portalSession);
					/*}catch(PortalException e){
				if(CommonUtil.isSet(request.getRequests().get(i).getUpdated_bank_urn())) {
					bpiRec        = PayoutUtil.fetchBPIRecOnBankUrn(request.getRequests().get(i).getUpdated_bank_urn(), portalSession);
				}else {
					bpiRec        = PayoutUtil.fetchBPIRecOnBankUrn(request.getRequests().get(i).getFp_utr_num(), portalSession);
				}
				//}*/
				JSONObject json = request.getRequests().get(i).getBpi_orig_rec();
				if(bpiSumary.containsKey(bpiRec.getBank_acct_id()+Constants.HASH_DELIMITER+bpiRec.getEvent_id())) {
					log.debug("hasmap already created");
					Summary summary = bpiSumary.get(bpiRec.getBank_acct_id()+Constants.HASH_DELIMITER+bpiRec.getEvent_id());
					summary.setSum(summary.getSum().add(request.getRequests().get(i).getTran_amt()));
					summary.setCount(summary.getCount()+1);
					summary.getJson_arr().add(json);
					bpiSumary.put(bpiRec.getBank_acct_id()+Constants.HASH_DELIMITER+bpiRec.getEvent_id(),summary);
				}else {
					Summary summary = new Summary();
					summary.setSum(request.getRequests().get(i).getTran_amt());
					summary.setCount(1);
					summary.getJson_arr().add(json);
					bpiSumary.put(bpiRec.getBank_acct_id()+Constants.HASH_DELIMITER+bpiRec.getEvent_id(),summary);
				}
			}
		}
		for (String key : bpiSumary.keySet()) {
			String[]  data = key.split(Constants.HASH_DELIMITER);
			try{
				log.info("inserting for "+key);
				log.info("key"+(String)portalSession.getObject(UploadConstants.FILE_NAME));
				CommonUtil.insertBPIHeaderRevRecord(portalSession,request,bpiSumary.get(key).getSum(),bpiSumary.get(key).getCount(),
					CommonUtil.createJsonStrFromObj(bpiSumary.get(key).getJson_arr()),data[0],(String)portalSession.getObject(UploadConstants.FILE_NAME),
					data[1]);
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
			}
		}
		return;
	}
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		try{
			BankReferenceDetailsObj rec   = (BankReferenceDetailsObj) ioMsg;
			BankReferenceUpdateDTO request=(BankReferenceUpdateDTO) portalSession.getMesgData();
			
			BPI bpiRec = PayoutUtil.fetchBPIRecOnBankUrn(rec.getFp_utr_num(), portalSession);
			if (bpiRec == null) {
				throw new PortalException(PortalException.INVALID_FP_UTR_NUMBER);
			}
			
			rec.setOrig_urn(bpiRec.getUrn());
			BigDecimal actualPayout = CommonUtil.getActualPayout(bpiRec.getPayment_amt(),bpiRec.getPayment_amt_dr_cr_ind(),bpiRec.getAdj_amt_dr_cr_ind(), bpiRec.getAdj_amt());			
			log.debug("Comparing payout amount "+actualPayout+" and adjustment amount "+rec.getTran_amt());
			if(actualPayout.compareTo(rec.getTran_amt())==0){
				/*if(CommonUtil.isSet(bpiRec.getBank_reference())){
					throw new PortalException(PortalException.BANK_REF_ALREADY_UPDATE);
				}else*/ 
				if(CommonUtil.isSet(rec.getBank_utr_num())
						&& (!CommonUtil.isSet(rec.getStatus()) || 
								rec.getStatus().equals(Constants.SUCCESS))){
					log.debug("bank ref is passed so considering success");
					bpiRec.setBank_reference(rec.getBank_utr_num());
					bpiRec.setBank_resp_msg("");
					bpiRec.setLast_edited_by(CommonUtil.getCurrentUser(request));
					bpiRec.setLast_edited_at(new Date(System.currentTimeMillis()));
					bpiRec.setMod_count(bpiRec.getMod_count()+1);
					DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
							bpiRec, Constants.MODIFY);
					if(bpiRec.getEvent_id().equals(Constants.MERCHANT_PAYOUT_EVT_ID)){
						PayoutUtil.sendMerchantNotif(bpiRec,portalSession);	
					}
					return;
				}else if(bpiRec.getStatus_flg()==null || bpiRec.getStatus_flg()==' '){
					throw new PortalException(PortalException.ALREADY_MARKED_FAILURE);
				}else{
					log.debug("bank ref is not passed or status is not success so considering failure");
					rec.setBpi_orig_rec(CommonUtil.createJsonObjFromObj(bpiRec));
					if(CommonUtil.isSet(rec.getBank_utr_num())) {
						bpiRec.setBank_reference(rec.getBank_utr_num());
					}
					bpiRec.setBank_urn(CommonUtil.generateBankUrn(bpiRec.getUrn(),bpiRec.getBank_urn()));
					bpiRec.setStatus_flg(null);
					bpiRec.setH2h_generation_ts(null);
					bpiRec.setFile_name(null);
					if(CommonUtil.isSet(rec.getErr_code())){
						bpiRec.setBank_resp_code(rec.getErr_code());
					}
					if(CommonUtil.isSet(rec.getErr_msg())){
						bpiRec.setBank_resp_msg(rec.getErr_msg());
					}else{
						bpiRec.setBank_resp_msg(Constants.FAILED_STR);
					}
					log.debug("fetch bank details of merchant");
					Merchant_Master_Table memt = MerchantUtil.fetchMerchant(portalSession, bpiRec.getInstn_id());
					if(memt!=null) {
						if(!bpiRec.getBen_bank_account_num().equals(memt.getAccount_no())) {
							log.debug("changing account number");
							bpiRec.setBen_bank_account_num(memt.getAccount_no());
						}
						if(!bpiRec.getIfsc_code().equals(memt.getBank_ifsc_code())) {
							log.debug("changing bank ifsc ");
							bpiRec.setIfsc_code(memt.getBank_ifsc_code());
						}
						if(CommonUtil.isSet(memt.getAccount_name())) {
							if(CommonUtil.isSet(bpiRec.getBeneficiary_name())) {
								if(!bpiRec.getBeneficiary_name().equals(memt.getAccount_name())) {
									log.debug("changing bene name");
									bpiRec.setBeneficiary_name(memt.getAccount_name());
								}
							}else {
								log.debug("setting bene name");
								bpiRec.setBeneficiary_name(memt.getAccount_name());
							}
						}
					}
					bpiRec.setLast_edited_by(CommonUtil.getCurrentUser(request));
					bpiRec.setLast_edited_at(new Date(System.currentTimeMillis()));
					bpiRec.setMod_count(bpiRec.getMod_count()+1);
					DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
							bpiRec, Constants.MODIFY);
					try {
						EXT_PAYMENT_INFO_FILE epif = PayoutUtil.fetchEPIFRec(bpiRec.getMerchant_payout_reference(), portalSession);
						rec.setEpif_orig_rec(CommonUtil.createJsonObjFromObj(epif));
						epif.setStatus_flg(null);
						epif.setH2h_generation_ts(null);
						log.debug("fetch bank details of merchant");
						if(memt!=null) {
							if(!epif.getBen_bank_account_num().equals(memt.getAccount_no())) {
								log.debug("changing account number");
								epif.setBen_bank_account_num(memt.getAccount_no());
							}
							if(!epif.getIfsc_code().equals(memt.getBank_ifsc_code())) {
								log.debug("changing bank ifsc ");
								epif.setIfsc_code(memt.getBank_ifsc_code());
							}
							if(!epif.getBeneficiary_name().equals(memt.getAccount_name())) {
								log.debug("changing bene name");
								epif.setBeneficiary_name(memt.getAccount_name());
							}
						}
						epif.setLast_edited_by(CommonUtil.getCurrentUser(request));
						epif.setLast_edited_at(new Date(System.currentTimeMillis()));
						epif.setMod_count(bpiRec.getMod_count()+1);
						log.debug("updating epif with "+epif.getAdj_amt());
						DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,
								epif, Constants.MODIFY);
					}catch(Exception e) {
						log.error(LoggerUtil.getStackTrace(e, portalSession));
					}
					
					rec.setFinal_status(Constants.FAILED);
					return;
				}
			}else{
				rec.setResp_code(PortalException.getCode(PortalException.AMOUNT_MISMATCH));
				rec.setResp_msg(PortalException.getDescription((PortalException.AMOUNT_MISMATCH)));
			     CommonUtil.sendOperationsEmail(CommonUtil.createJsonObjFromObj(rec), 
			    		 Constants.BANK_PAYOUT_REF_UPDATE_FAIL);
			     throw new PortalException(PortalException.AMOUNT_MISMATCH);
			}
		}catch(PortalException e ){
			throw e;
		}catch(Exception e ){
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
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
	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		
		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(BankReferenceUpdateDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(BankReferenceDetailsObj.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		return batchProcessMetaVo;
	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		return ((BankReferenceUpdateDTO) batchIOMsg).getMerchant_id();
        
	}
}

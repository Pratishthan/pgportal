package com.fonepaisa.fpportal.handler;

import java.sql.Date;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.BeanUtilsBean;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.MerchPayoutList;
import com.fonepaisa.fpportal.dto.ProcessBPIRecDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.EXT_PAYMENT_INFO_FILE;
import com.fonepaisa.portal.db.core.MPT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.exception.PortalException;

@Service("ProcessBPIRecHandler")
public class ProcessBPIRecHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	
	static Logger log = Logger.getLogger(ProcessBPIRecHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		
		log.info("ProcessBPIRecHandler : Create Auth Object");
		ProcessBPIRecDTO reqObj= (ProcessBPIRecDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		
		if(reqObj.getToken()==null || reqObj.getToken().trim().isEmpty()){
			authorizeMessageVO.setMsgHash(reqObj.getSign());
			String hashInput=reqObj.getId()+Constants.HASH_DELIMITER;
			hashInput+=reqObj.getMerchant_id()+Constants.HASH_DELIMITER;
			hashInput+=reqObj.getReq_type()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			authorizeMessageVO.setInstnId(reqObj.getId());
		}else{
			authorizeMessageVO.setUserId(reqObj.getUser_id());
			authorizeMessageVO.setDeviceType(reqObj.getDevice_type());
			authorizeMessageVO.setDeviceId(reqObj.getDevice_id());
			authorizeMessageVO.setToken(reqObj.getToken());
			authorizeMessageVO.setInstnId(reqObj.getInstn_id());
		}
		log.info("ProcessBPIRecHandler : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		ProcessBPIRecDTO reqObj= (ProcessBPIRecDTO)ioMessage;
		
		reqObj.setVer("1.0");
		if (reqObj.getToken() == null || reqObj.getToken().trim().isEmpty()){
			if (reqObj.getSign() == null || reqObj.getSign().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (reqObj.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (reqObj.getId() == null || reqObj.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (reqObj.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if(reqObj.getInstn_id()==null  || reqObj.getInstn_id().trim().isEmpty()){
				reqObj.setInstn_id(reqObj.getMerchant_id());
			}
		}else {
			if(reqObj.getInstn_id() == null || ! CommonUtil.validateInput(reqObj.getInstn_id(),TypeConstants.INSTITUTION_LENGTH )){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if(reqObj.getUser_id() == null || ! CommonUtil.validateInput(reqObj.getUser_id(),TypeConstants.USER_ID_LENGTH )){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if( reqObj.getFmt_user_id() == null || ! CommonUtil.validateInput(reqObj.getFmt_user_id(),TypeConstants.USER_ID_LENGTH )){
				throw new PortalException(PortalException.FMT_ID_MANDATORY);
			}
			if(reqObj.getToken() == null ||   reqObj.getToken().length() != TypeConstants.TOKEN_LENGTH ){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if(reqObj.getMerchant_id()==null  || reqObj.getMerchant_id().trim().isEmpty()){
				reqObj.setMerchant_id(reqObj.getInstn_id());
			}
		}
		if (reqObj.getMerchant_id() == null || reqObj.getMerchant_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (reqObj.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(!uautDAO.isOperations(reqObj.getInstn_id())){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (reqObj.getUser_id() == null ){
			reqObj.setUser_id("");
		}
		if (reqObj.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (reqObj.getDevice_type() == null ){
			reqObj.setDevice_type("");
		}
		if (reqObj.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (reqObj.getDevice_id() == null ){
			reqObj.setDevice_id("");
		}
		if (reqObj.getDevice_id().length()> TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
		if (reqObj.getReq_type() == null || reqObj.getReq_type() == ' '){
			throw new PortalException(PortalException.REQUES_TYPE_MANDATORY);
		}
		if(reqObj.getReq_type()==Constants.UPDATE_TYPE){
			if (reqObj.getUrn() == null || reqObj.getUrn().trim().isEmpty()){
				throw new PortalException(PortalException.URN_MANDATORY);
			}
			if (reqObj.getAdj_amount() == null || reqObj.getAdj_amount()<0.0){
				throw new PortalException(PortalException.ADJUSTMENT_AMOUNT_INVALID);
			}
			if (reqObj.getCr_dr() == null || reqObj.getCr_dr() == ' '){
				throw new PortalException(PortalException.CR_DR_MANDATORY);
			}
		}else{
			if (reqObj.getAmount() == null || reqObj.getAmount()<0.0){
				throw new PortalException(PortalException.AMOUNT_MANDATORY);
			}
		}
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("ProcessBPIRecHandler : start process");
		ProcessBPIRecDTO reqObjDTO= (ProcessBPIRecDTO)ioMessage;
		Date date = new Date(System.currentTimeMillis());

		if(reqObjDTO.getReq_type() == Constants.TRANSFER_TYPE){
			String epif_urn = String.valueOf(uautDAO.getSequenceNum(Constants.MERCHANT_PAYOUT_SEQ));
			String fp_merch = uautDAO.fetch_1(uautDAO, Constants.FONEPAISA_INTERNAL_MERCHANT).getValue();
			log.info("rpif urn "+epif_urn);
			EXT_PAYMENT_INFO_FILE epif = new EXT_PAYMENT_INFO_FILE();
			epif.setUrn(epif_urn);
			epif.setBank_acct_id(reqObjDTO.getBank_acct_id());
			epif.setIfsc_code(reqObjDTO.getBene_ifsc());
			epif.setBen_bank_account_num(reqObjDTO.getBene_no());
			epif.setBeneficiary_name(reqObjDTO.getBene_name());
			epif.setTransfer_type(reqObjDTO.getTran_type());
			epif.setDr_cr_ind(Constants.CR_IND);
			epif.setAmt(reqObjDTO.getAmount());
			epif.setEvent_id(Constants.MERCHANT_PAYOUT_EVT_ID);
			epif.setInstn_id(fp_merch);
			epif.setStatus_flg(null);
			epif.setOpening_bal(0.0);
			epif.setOpening_bal_dr_cr_ind(Constants.CR_IND);
			epif.setClosing_bal(0.0);
			epif.setClosing_bal_dr_cr_ind(Constants.CR_IND);
			epif.setRemarks(reqObjDTO.getRemarks());
			epif.setPayout_for_date(date);
			epif.setAdj_amt_dr_cr_ind(Constants.CR_IND);
			epif.setAdj_amt(0.0);
			epif.setMod_count(0);
			epif.setCreated_by(reqObjDTO.getInstn_id()+"__"+reqObjDTO.getUser_id());
			epif.setCreated_at(date);
			epif.setBene_code(reqObjDTO.getBene_code());
			try{
				log.info("epif to be inserted "+epif.toString());
				Boolean status = uautDAO.insertOrUpdateRecord(epif, "I");
				if(status){
					log.info("epif inserted "+epif.toString());
					String bpi_urn = String.valueOf(uautDAO.getSequenceNum(Constants.MERCHANT_PAYOUT_SEQ));
					BPI bpi = new BPI();
					bpi.setUrn(bpi_urn);
					//MPT bene code and 
					bpi.setBank_acct_id(reqObjDTO.getBank_acct_id());
					bpi.setIfsc_code(reqObjDTO.getBene_ifsc());
					bpi.setBen_bank_account_num(reqObjDTO.getBene_no());
					bpi.setBeneficiary_name(reqObjDTO.getBene_name());
					bpi.setTransfer_type(reqObjDTO.getTran_type());
					bpi.setPayment_amt_dr_cr_ind(Constants.CR_IND);
					bpi.setPayment_amt(reqObjDTO.getAmount());
					bpi.setEvent_id(Constants.MERCHANT_PAYOUT_EVT_ID);
					bpi.setInstn_id(fp_merch);
					bpi.setStatus_flg(null);
					bpi.setOpening_bal(0.0);
					bpi.setOpening_bal_dr_cr_ind(Constants.CR_IND);
					bpi.setClosing_bal(0.0);
					bpi.setClosing_bal_dr_cr_ind(Constants.CR_IND);
					bpi.setRemarks(reqObjDTO.getRemarks());
					bpi.setPayout_for_date(date);
					bpi.setAdj_amt_dr_cr_ind(Constants.CR_IND);
					bpi.setAdj_amt(0.0);
					bpi.setMerchant_payout_reference(epif_urn);
					bpi.setMod_count(0);
					bpi.setCreated_by(reqObjDTO.getInstn_id()+"__"+reqObjDTO.getUser_id());
					bpi.setCreated_at(date);
					bpi.setBene_code(reqObjDTO.getBene_code());
					try{
						log.info("bpi to be inserted "+bpi.toString());
						Boolean status2 = uautDAO.insertOrUpdateRecord(bpi, "I");
						if(status2){
							log.info("bpi inserted "+bpi.toString());
							MerchPayoutList payoutData = new MerchPayoutList();
							BeanUtilsBean.getInstance().getConvertUtils().register(false, false, 0);
							BeanUtils.copyProperties(payoutData,bpi);
							payoutData.setBeneName("");
							payoutData.setMerchName("");
							payoutData.setMerchId("");
							log.info("BPI data being returned "+payoutData.toString());
							reqObjDTO.setBpiRecAdded(payoutData);
							
							reqObjDTO.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
							reqObjDTO.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
							return reqObjDTO;
							
						}
					}catch(Exception e ){
						e.printStackTrace();
						throw new PortalException(PortalException.DB_INSERTIION_ERROR);
					}
				}else{
					throw new PortalException(PortalException.DB_INSERTIION_ERROR);
				}
			}catch(Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.DB_INSERTIION_ERROR);
			}
		}else{
			Merchant_Master_Table memt = uautDAO.fetchMerchantDetail(reqObjDTO.getMerchant_id());
			MPT mpt = uautDAO.fetchMPTDetail(reqObjDTO.getMerchant_id());
			if(memt!=null && mpt!=null){
				reqObjDTO.setMerch_name(memt.getName());
				/*Prepare Process Payment Message and make AATMA Request*/
				if(reqObjDTO.getReq_type() == Constants.INSERT){
					String epif_urn = String.valueOf(uautDAO.getSequenceNum(Constants.MERCHANT_PAYOUT_SEQ));
					log.info("rpif urn "+epif_urn);
					EXT_PAYMENT_INFO_FILE epif = new EXT_PAYMENT_INFO_FILE();
					epif.setUrn(epif_urn);
					epif.setBank_acct_id(reqObjDTO.getBank_acct_id());
					epif.setIfsc_code(memt.getBank_ifsc_code());
					epif.setBen_bank_account_num(memt.getAccount_no());
					epif.setBeneficiary_name(memt.getAccount_name());
					epif.setTransfer_type(reqObjDTO.getTran_type());
					epif.setDr_cr_ind(Constants.CR_IND);
					epif.setAmt(reqObjDTO.getAmount());
					epif.setEvent_id(Constants.MERCHANT_PAYOUT_EVT_ID);
					epif.setInstn_id(memt.getMerchant_id());
					epif.setStatus_flg(null);
					epif.setOpening_bal(0.0);
					epif.setOpening_bal_dr_cr_ind(Constants.CR_IND);
					epif.setClosing_bal(0.0);
					epif.setClosing_bal_dr_cr_ind(Constants.CR_IND);
					epif.setRemarks(reqObjDTO.getRemarks());
					epif.setPayout_for_date(date);
					epif.setAdj_amt_dr_cr_ind(Constants.CR_IND);
					epif.setAdj_amt(0.0);
					epif.setMod_count(0);
					epif.setCreated_by(reqObjDTO.getInstn_id()+"__"+reqObjDTO.getUser_id());
					epif.setCreated_at(date);
					epif.setBene_code(mpt.getBene_code());
					try{
						log.info("epif to be inserted "+epif.toString());
						Boolean status = uautDAO.insertOrUpdateRecord(epif, "I");
						if(status){
							log.info("epif inserted "+epif.toString());
							String bpi_urn = String.valueOf(uautDAO.getSequenceNum(Constants.MERCHANT_PAYOUT_SEQ));
							BPI bpi = new BPI();
							bpi.setUrn(bpi_urn);
							//MPT bene code and 
							bpi.setBank_acct_id(reqObjDTO.getBank_acct_id());
							bpi.setIfsc_code(memt.getBank_ifsc_code());
							bpi.setBen_bank_account_num(memt.getAccount_no());
							bpi.setBeneficiary_name(memt.getAccount_name());
							bpi.setTransfer_type(reqObjDTO.getTran_type());
							bpi.setPayment_amt_dr_cr_ind(Constants.CR_IND);
							bpi.setPayment_amt(reqObjDTO.getAmount());
							bpi.setEvent_id(Constants.MERCHANT_PAYOUT_EVT_ID);
							bpi.setInstn_id(memt.getMerchant_id());
							bpi.setStatus_flg(null);
							bpi.setOpening_bal(0.0);
							bpi.setOpening_bal_dr_cr_ind(Constants.CR_IND);
							bpi.setClosing_bal(0.0);
							bpi.setClosing_bal_dr_cr_ind(Constants.CR_IND);
							bpi.setRemarks(reqObjDTO.getRemarks());
							bpi.setPayout_for_date(date);
							bpi.setAdj_amt_dr_cr_ind(Constants.CR_IND);
							bpi.setAdj_amt(0.0);
							bpi.setMerchant_payout_reference(epif_urn);
							bpi.setMod_count(0);
							bpi.setCreated_by(reqObjDTO.getInstn_id()+"__"+reqObjDTO.getUser_id());
							bpi.setCreated_at(date);
							bpi.setBene_code(mpt.getBene_code());
							
							try{
								log.info("bpi to be inserted "+bpi.toString());
								Boolean status2 = uautDAO.insertOrUpdateRecord(bpi, "I");
								if(status2){
									log.info("bpi inserted "+bpi.toString());
									MerchPayoutList payoutData = new MerchPayoutList();
									BeanUtilsBean.getInstance().getConvertUtils().register(false, false, 0);
									BeanUtils.copyProperties(payoutData,bpi);
									payoutData.setBeneName(memt.getName());
									payoutData.setMerchName(memt.getName());
									payoutData.setMerchId(memt.getMerchant_id());
									log.info("BPI data being returned "+payoutData.toString());
									reqObjDTO.setBpiRecAdded(payoutData);
									
									reqObjDTO.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
									reqObjDTO.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
									return reqObjDTO;
									
								}
							}catch(Exception e ){
								e.printStackTrace();
								throw new PortalException(PortalException.DB_INSERTIION_ERROR);
							}
						}else{
							throw new PortalException(PortalException.DB_INSERTIION_ERROR);
						}
					}catch(Exception e){
						e.printStackTrace();
						throw new PortalException(PortalException.DB_INSERTIION_ERROR);
					}
					
				}else if(reqObjDTO.getReq_type()==Constants.UPDATE_TYPE){
					BPI bpi = uautDAO.fetchUnprocessedBPIrec(reqObjDTO.getUrn());
					if(bpi!=null){
						bpi.setAdj_amt(reqObjDTO.getAdj_amount());
						bpi.setAdj_amt_dr_cr_ind(reqObjDTO.getCr_dr());
						bpi.setLast_edited_at(date);
						bpi.setLast_edited_by(reqObjDTO.getInstn_id()+"__"+reqObjDTO.getUser_id());
						bpi.setRemarks(reqObjDTO.getRemarks());
						if(bpi.getMod_count()!=null){
							bpi.setMod_count(bpi.getMod_count()+1);
						}
						try{
							log.info("bpi to be inserted "+bpi.toString());
							Boolean status = uautDAO.insertOrUpdateRecord(bpi, "U");
							if(status){
								try{
									Boolean status2 = uautDAO.updateEPIFAdjustmentAmt(bpi.getMerchant_payout_reference(), date,
											reqObjDTO.getInstn_id()+"__"+reqObjDTO.getUser_id(),bpi.getRemarks());
									if(status2){
										reqObjDTO.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
										reqObjDTO.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
										return reqObjDTO;
									}else{
										throw new PortalException(PortalException.DB_INSERTIION_ERROR);
									}
								}catch(Exception e ){
									e.printStackTrace();
									throw new PortalException(PortalException.DB_INSERTIION_ERROR);
								}
							}
						}catch(Exception e ){
							e.printStackTrace();
							throw new PortalException(PortalException.DB_INSERTIION_ERROR);
						}
					}else{
						throw new PortalException(PortalException.INVALID_URN);	
					}
				}else{
					throw new PortalException(PortalException.REQUES_TYPE_INVALID);
				}
			}else{
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}
		log.info("ProcessBPIRecHandler : completed process");
		return reqObjDTO;
	}

}

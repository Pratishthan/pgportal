package com.fonepaisa.fpportal.handler;


import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.SplitInstructionsList;
import com.fonepaisa.fpportal.dto.SplitPayoutInstDTO;
import com.fonepaisa.fpportal.entity.SplitPayoutInst;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("SplitPayoutInstHandler")
public class SplitPayoutInstHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(SplitPayoutInstHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("SplitPayoutInstHandler : Create Auth Object");
		SplitPayoutInstDTO splitInstDTO=(SplitPayoutInstDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		/*
		 * Signature inputs. 
		 * id|merchant_id|pay_ref|
		 * 
		 * */
		authorizeMessageVO.setInstnId(splitInstDTO.getId());
		
		if(splitInstDTO.getSign_msg() == null ||splitInstDTO.getSign_msg().trim().isEmpty() ){
			authorizeMessageVO.setUserId(splitInstDTO.getUser_id());
			authorizeMessageVO.setToken(splitInstDTO.getToken());
			authorizeMessageVO.setDeviceId(splitInstDTO.getDevice_id());
		}else{
			String hashInput=splitInstDTO.getId()+Constants.HASH_DELIMITER;
			hashInput+=splitInstDTO.getMerchant_id()+Constants.HASH_DELIMITER;
			hashInput+=splitInstDTO.getPayment_ref()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setMsgHash(splitInstDTO.getSign_msg());
			authorizeMessageVO.setHashInput(hashInput);
		}
		log.info("SplitPayoutInstHandler : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("SplitPayoutInstHandler : start validation");
		SplitPayoutInstDTO splitInstDTO=(SplitPayoutInstDTO)ioMessage;
		
		if (splitInstDTO.getMerchant_id() == null || splitInstDTO.getMerchant_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (splitInstDTO.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH ||CommonUtil.regexValidation(splitInstDTO.getMerchant_id(),Constants.INVALID_ALPHA_NUMERIC)){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (splitInstDTO.getToken()== null || splitInstDTO.getToken().trim().isEmpty()){
			if (splitInstDTO.getSign_msg()== null || splitInstDTO.getSign_msg().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (splitInstDTO.getSign_msg().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (splitInstDTO.getId() == null || splitInstDTO.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (splitInstDTO.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}else{
			//user validation checks need to be added 
		}
		if(splitInstDTO.getInvoice_Id() == null || splitInstDTO.getInvoice_Id().trim().isEmpty()){
			if(splitInstDTO.getPayment_ref() == null || splitInstDTO.getPayment_ref().trim().isEmpty()){
				throw new PortalException(PortalException.PAYMENT_REFERENCE_MANDATORY);
			}
			if (splitInstDTO.getPayment_ref().length()>TypeConstants.PAYMENT_REF_LENGTH ||CommonUtil.regexValidation(splitInstDTO.getPayment_ref(),Constants.INVALID_ALPHA_NUMERIC)){
				throw new PortalException(PortalException.INVALID_PAYMENT_REFERENCE);
			}
		}else if(splitInstDTO.getInvoice_Id().length() > TypeConstants.REFNUM_LENGTH){
			throw new PortalException(PortalException.INVALID_INVOICE);
		}else if(Pattern.compile("[\"';,#]").matcher(splitInstDTO.getInvoice_Id()).find()){
			  throw new PortalException(PortalException.INVALID_INVOICE);
		}
		Iterator<SplitInstructionsList> instrIter = splitInstDTO.getInstr_list().iterator();
		while(instrIter.hasNext()){
			SplitInstructionsList benData = instrIter.next();
			if(benData.getBene_id() == null ||benData.getBene_id().trim().isEmpty()){
				throw new PortalException(PortalException.BENE_ID_MANDATORY);
			}
			if (benData.getBene_id().length()>TypeConstants.BENE_ID_LENGTH ||CommonUtil.regexValidation(benData.getBene_id(),Constants.INVALID_ALPHA_NUMERIC)){
				throw new PortalException(PortalException.BENE_ID_INVALID);
			}
			if(benData.getAmount()<0.0){
				
			}
		}
		log.info("SplitPayoutInstHandler : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("SplitPayoutInstHandler: start process");
		SplitPayoutInstDTO splitInstDTO=(SplitPayoutInstDTO)ioMessage;
		if(!splitInstDTO.getId().equals(splitInstDTO.getMerchant_id())){
			if(!uautDAO.checkMerchantBelongsToAgg(splitInstDTO.getId(), splitInstDTO.getMerchant_id())){
				throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
			}
		}
		if(uautDAO.check_allowed_split_payment(splitInstDTO.getMerchant_id())){
			if(splitInstDTO.getPayment_ref() == null || splitInstDTO.getPayment_ref().trim().isEmpty()){
				Object result = uautDAO.fetchPayRef(splitInstDTO.getInvoice_Id(), splitInstDTO.getMerchant_id());
				if(result== null){
					log.info("pay ref does not exist in PMET");
					throw new PortalException(PortalException.PAYMENT_NOT_DONE);
				}
				log.info("setting pay ref based on invoice");
				splitInstDTO.setPayment_ref((String) result);
		  }
			log.info("fetching payment detail in PMET");
			List<Object[]> result = uautDAO.fetchPaymentDetail(splitInstDTO.getPayment_ref(), splitInstDTO.getMerchant_id());
			log.info("fetched payment detail in PMET");
			if(result == null || result.isEmpty()){
				log.info("No data in PMET");
				throw new PortalException(PortalException.PAYMENT_NOT_DONE);
			}
			log.info("Data in PMET");
			for(Object[] row : result) {
				Character payout_flag = (Character) row[0];
				log.info("payout flag "+payout_flag);
				if(payout_flag.equals(Constants.PAID_OUT_FLAG)){
					log.info("Is already paid out");		
					throw new PortalException(PortalException.PAYOUT_DONE);
				}
				BigDecimal inv_amt = (BigDecimal) row[1];
				log.info("Inv Amount "+inv_amt.toString());
				Character cr_dr_flag = (Character) row[2];   //it might be allowed in future
				log.info("credit debit indicator "+cr_dr_flag);
				if(cr_dr_flag.equals(Constants.REVERSED_FLAG)){
					log.info("debit indicator so cannot have split "+cr_dr_flag);
					throw new PortalException(PortalException.REVERSED_TXN_SPLIT_NOT_ALLOWED);
				}
				Date payoutDate 			=	 (Date) row[3]; 
				java.sql.Date payoutDateSql = new java.sql.Date(payoutDate.getTime());
				Date paymentDate 			=	 (Date) row[4]; 
				java.sql.Date paymentDateSql = new java.sql.Date(paymentDate.getTime());
				BigDecimal ind_amts = new BigDecimal(0);
				Iterator<SplitInstructionsList> instrIter = splitInstDTO.getInstr_list().iterator();
				ArrayList<SplitPayoutInst> insertionList = new ArrayList<SplitPayoutInst>();
				String Upd_id = splitInstDTO.getMerchant_id();
				if(splitInstDTO.getUser_id() !=null){
					Upd_id += "__"+splitInstDTO.getUser_id();
				}
				Date date = new Date();
			    long t = date.getTime();
				java.sql.Date sqldate = new java.sql.Date(t);
				Boolean merchantIdInInstrList = false;
				while(instrIter.hasNext()){
					SplitPayoutInst spi = new SplitPayoutInst();
					SplitInstructionsList benData = instrIter.next();
					log.info("split data "+benData.toString());
					if(!benData.getBene_id().equals(splitInstDTO.getMerchant_id())){
						if(!uautDAO.checkBeneIdInMBT(benData.getBene_id(),splitInstDTO.getMerchant_id())){
							throw new PortalException(PortalException.BENE_ID_DOESNT_EXIST);
						}
					}else{
						merchantIdInInstrList = true;
					}
					BigDecimal splitAmt = new BigDecimal(benData.getAmount(), MathContext.DECIMAL64);
					log.info("split amt "+splitAmt.toString());
					ind_amts=ind_amts.add(splitAmt);
					log.info("amt calulcated  "+ind_amts.toString());
					spi.setMerchant_id(splitInstDTO.getMerchant_id());
					spi.setPayment_reference(splitInstDTO.getPayment_ref());
					spi.setPayout_date(payoutDateSql);
					spi.setPayment_date(paymentDateSql);
					spi.setBene_id(benData.getBene_id());
					spi.setSplit_invoice_amt(splitAmt.doubleValue());
					spi.setDr_cr_ind(cr_dr_flag);
					spi.setStatus_flg(Constants.NEW_SPI_FLAG);
					spi.setCreated_at(sqldate);
					spi.setCreated_by(Upd_id);
					spi.setMod_count(Constants.MOD_START_COUNT);
					log.info("SPI to be inserted "+spi.toString());
					insertionList.add(spi);
				}
				//ind_amts = ind_amts.setScale(Constants.decimalPlaces, BigDecimal.ROUND_UP);
				log.info("amounts being matched "+ind_amts+" and "+inv_amt);
				if(ind_amts.compareTo(inv_amt)==1){
					throw new PortalException(PortalException.BEN_AMOUNTS_MISTMATCH);
				}else if(ind_amts.compareTo(inv_amt)==-1){
					BigDecimal amtToBeAdded = inv_amt.subtract(ind_amts);
					if(merchantIdInInstrList){
						for(int i=0;i<insertionList.size();i++){
					        if(insertionList.get(i).getBene_id().equals(splitInstDTO.getMerchant_id())){
					        	log.info("Merchant ID is in bene instr existing so updating the record from "+insertionList.get(i).toString());
					        	BigDecimal existingAmt = new BigDecimal(insertionList.get(i).getSplit_invoice_amt()); 
					        	insertionList.get(i).setSplit_invoice_amt(existingAmt.add(amtToBeAdded).doubleValue());
					        	log.info("Merchant ID is in bene instr existing so updating it to "+insertionList.get(i).toString());
					            break;
					        }
						}
					}else{
						SplitPayoutInst spi = new SplitPayoutInst();
						spi.setMerchant_id(splitInstDTO.getMerchant_id());
						spi.setPayment_reference(splitInstDTO.getPayment_ref());
						spi.setBene_id(splitInstDTO.getMerchant_id());
						spi.setSplit_invoice_amt(amtToBeAdded.doubleValue());
						spi.setDr_cr_ind(cr_dr_flag);
						spi.setPayout_date(payoutDateSql);
						spi.setPayment_date(paymentDateSql);
						spi.setStatus_flg(Constants.NEW_SPI_FLAG);
						spi.setCreated_at(sqldate);
						spi.setCreated_by(Upd_id);
						spi.setMod_count(Constants.MOD_START_COUNT);
						log.info("SPI to be inserted "+spi.toString());
						insertionList.add(spi);
					}
				}else{
					log.info("total amounts match so no new entry is to be made");
				}
				
				//ind_amts = ind_amts.setScale(Constants.decimalPlaces, BigDecimal.ROUND_UP);
				log.info("test amounts being matched "+ind_amts+" and "+inv_amt);
				int pmetRes = uautDAO.updatePMETtoUncomputed(splitInstDTO.getPayment_ref(), splitInstDTO.getMerchant_id(), Constants.PAYOUT_UNCOMPUTED, Upd_id, sqldate);
				log.info("updated PMET records "+pmetRes);
				if(pmetRes !=1){
					throw new PortalException(PortalException.PAYOUT_DONE);
				}
				int res     = uautDAO.updateExistingSPItoHist(splitInstDTO.getPayment_ref(), splitInstDTO.getMerchant_id(), Constants.HISTORY_SPI_FLAG, Upd_id, sqldate);
				log.info("updated SPI records "+res);
				Iterator<SplitPayoutInst> splitIter = insertionList.iterator();
				while(splitIter.hasNext()){
					SplitPayoutInst spi = splitIter.next();
					int srl_no = ++res;
					String srlNoStr = String.valueOf(srl_no);
					if(srlNoStr.length()==1){
						srlNoStr = "00"+srlNoStr;
					}
					if(srlNoStr.length()==2){
						srlNoStr = "0"+srlNoStr;
					}
					spi.setSrl_num(srlNoStr);
					log.info("serial no being updated "+spi.getSrl_num());
					try{
						log.info("inserting into db "+spi.toString());
						uautDAO.insertOrUpdateRecord(spi, "I");
					}catch(Exception e){
						e.printStackTrace();
					}
				}
				log.info("Success");
				splitInstDTO.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				splitInstDTO.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}
		}else{
			throw new PortalException(PortalException.SPLIT_NOT_ALLOWED);
		}
		return splitInstDTO;
		
	}

}

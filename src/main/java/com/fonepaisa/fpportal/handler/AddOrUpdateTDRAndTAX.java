package com.fonepaisa.fpportal.handler;

import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkTDRCalcDTO;
import com.fonepaisa.fpportal.dto.payout_detail_inq_upload;
import com.fonepaisa.fpportal.entity.SplitPayoutInst;
import com.fonepaisa.portal.security.HashGenerator;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("AddOrUpdateTDRAndTAX")
public class AddOrUpdateTDRAndTAX implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(AddOrUpdateTDRAndTAX.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("update TDR and Tax : Create Auth Object");
		BulkTDRCalcDTO tdrCalcDTO= (BulkTDRCalcDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(tdrCalcDTO.getInstn_id());
		authorizeMessageVO.setUserId(tdrCalcDTO.getUser_id());
		authorizeMessageVO.setToken(tdrCalcDTO.getToken());
		authorizeMessageVO.setDeviceType(tdrCalcDTO.getDevice_type());

		String hashInput=tdrCalcDTO.getId()+Constants.HASH_DELIMITER;
		hashInput+=tdrCalcDTO.getInstn_id()+Constants.HASH_DELIMITER;

		authorizeMessageVO.setHashInput(hashInput);
		authorizeMessageVO.setMsgHash(tdrCalcDTO.getMsg_hash());
		log.info("update TDR and Tax : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("update TDR and Tax : start validation");

		BulkTDRCalcDTO tdrCalcDTO= (BulkTDRCalcDTO)ioMessage;
		log.info("update TDR and Tax : start validation__ " + tdrCalcDTO.toString());

		if (tdrCalcDTO.getToken() == null){
			tdrCalcDTO.setToken("");
		}
		if (tdrCalcDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (tdrCalcDTO.getInstn_id() == null || tdrCalcDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (tdrCalcDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (tdrCalcDTO.getUser_id() == null ){
			tdrCalcDTO.setUser_id("");
		}
		if (tdrCalcDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		log.info("update TDR and Tax : completed validation"+tdrCalcDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		BulkTDRCalcDTO tdrCalcDTO = (BulkTDRCalcDTO)ioMessage;
		try{
			Iterator<payout_detail_inq_upload> itr = tdrCalcDTO.getCalc_list().iterator(); 
		    while (itr.hasNext()){
		    	payout_detail_inq_upload payoutCalcDtl = itr.next();
		    	byte[] hashBytes;
		    	String hashmsgString = "|" + payoutCalcDtl.getPAYMENT_REFERENCE() + "|" + payoutCalcDtl.getMERCHANT_ID() ;
				hashBytes = HashGenerator.generateHash(hashmsgString.getBytes(), "md5");
				if(!payoutCalcDtl.getCHECKSUM().equals(CommonUtil.bytesToHexString(hashBytes))){
					log.debug("present checksum "+payoutCalcDtl.getCHECKSUM()+" hash string "+hashmsgString+" value "+ CommonUtil.bytesToHexString(hashBytes));
					tdrCalcDTO.setRespCode(PortalException.getCode(PortalException.CSV_FILE_MODIFED));
					tdrCalcDTO.setRespMsg("The file rows are modified and the update is blocked due to security reason . Download again update and upload");
					return tdrCalcDTO;
				};
				payoutCalcDtl.setPAYMENT_REFERENCE(payoutCalcDtl.getPAYMENT_REFERENCE().substring(1));
				Double inv_amt = Double.parseDouble(payoutCalcDtl.getINVOICE_AMT());
				BigDecimal inv_AMT_BD = BigDecimal.valueOf(inv_amt); 
				log.info("inv amt is "+inv_AMT_BD.doubleValue());
		    	Double TDR_amt =Double.parseDouble(payoutCalcDtl.getTDR());
		    	log.info("TDR amt is "+TDR_amt.doubleValue());
		    	if(inv_amt<TDR_amt){
		    		tdrCalcDTO.setRespCode(PortalException.getCode(PortalException.CSV_FILE_MODIFED));
					tdrCalcDTO.setRespMsg("The TDR calculated is more than the invoice amount for "+payoutCalcDtl.getPAYMENT_REFERENCE());
					return tdrCalcDTO;
		    	}
		    	BigDecimal TDR_BD = BigDecimal.valueOf(TDR_amt);
		    	BigDecimal TAX_BD= TDR_BD.multiply(Constants.TDR_TAX_RATE);
		    	log.info("Tax amt is "+TDR_amt.doubleValue());
		    	TAX_BD = TAX_BD.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		    	log.info("Tax amt rounded is "+TDR_amt.doubleValue());
		    	BigDecimal payout_amt = BigDecimal.valueOf(inv_amt);
		    	if(payoutCalcDtl.getDR_CR_IND().equalsIgnoreCase("C")){
		    		payout_amt = payout_amt.subtract(TDR_BD) ;
		    		payout_amt = payout_amt.subtract(TAX_BD);
		    	
		    	}else{
		    		payout_amt = payout_amt.add(TDR_BD) ;
		    		payout_amt  = payout_amt.add(TAX_BD);
		    	}
		    	
		    	payout_amt = payout_amt.setScale(Constants.decimalPlaces, BigDecimal.ROUND_DOWN);
		    	log.info("Payout amt is "+payout_amt.doubleValue());
		    	payoutCalcDtl.setMERCHANT_PAYOUT_AMT(payout_amt.toString());
		    	Double TAX_amt = TAX_BD.doubleValue();
		    	payoutCalcDtl.setTAX_AMT(TAX_amt.toString());
		    	payoutCalcDtl.setTDR(TDR_amt.toString());
				java.util.Date date = new java.util.Date();
				java.sql.Date sqlTimestamp = new java.sql.Date(date.getTime());
				int result = uautDAO.updateTDR_TAX(sqlTimestamp,
						payout_amt.toString()
		    			,tdrCalcDTO.getInstn_id()+"__"+tdrCalcDTO.getUser_id(),
		    			payoutCalcDtl.getPAYMENT_REFERENCE(),
		    			TDR_BD.toString(),
		    			TAX_BD.toString()); 
				if(result ==1){
					List<SplitPayoutInst> splitList = uautDAO.fetchSPIRecords(payoutCalcDtl.getPAYMENT_REFERENCE());
					log.info("size of data fetched"+splitList.size());
					if(splitList == null || splitList.isEmpty()){
						List<Object[]> resultList = uautDAO.fetchPaymentDetail(payoutCalcDtl.getPAYMENT_REFERENCE(), payoutCalcDtl.getMERCHANT_ID());
						log.info("fetched payment detail in PMET");
						Date payoutDate 			=	 (Date) resultList.get(0)[3]; 
						java.sql.Date payoutDateSql = new java.sql.Date(payoutDate.getTime());
						Date paymentDate 			=	 (Date) resultList.get(0)[4]; 
						java.sql.Date paymentDateSql = new java.sql.Date(paymentDate.getTime());

						SplitPayoutInst spi = new SplitPayoutInst();
						spi.setMerchant_id(payoutCalcDtl.getMERCHANT_ID());
						spi.setPayment_reference(payoutCalcDtl.getPAYMENT_REFERENCE());
						spi.setBene_id(payoutCalcDtl.getMERCHANT_ID());
						spi.setSplit_invoice_amt(inv_amt);
						spi.setDr_cr_ind(payoutCalcDtl.getDR_CR_IND().charAt(0));
						spi.setStatus_flg(Constants.NEW_SPI_FLAG);
						spi.setTdr(TDR_BD.doubleValue());
						spi.setTax_amt(TAX_BD.doubleValue());
						spi.setPayout_amt(payout_amt.doubleValue());
						spi.setPayout_date(payoutDateSql);
						spi.setPayment_date(paymentDateSql);
						spi.setCreated_at(sqlTimestamp);
						spi.setCreated_by(tdrCalcDTO.getInstn_id()+"__"+tdrCalcDTO.getUser_id());
						spi.setSrl_num("001");
						spi.setMod_count(Constants.MOD_START_COUNT);
						log.info("serial no being updated "+spi.getSrl_num());
						try{
							log.info("inserting into db "+spi.toString());
							uautDAO.insertOrUpdateRecord(spi, "I");
						}catch(Exception e){
							e.printStackTrace();
						}
					}else{
						Iterator<SplitPayoutInst> itr_spr = splitList.iterator();
						BigDecimal totalTDR = new BigDecimal(0);
						BigDecimal totalTAX = new BigDecimal(0);
						SplitPayoutInst spi_last  = new SplitPayoutInst();
						while(itr_spr.hasNext()){
							SplitPayoutInst spi  = itr_spr.next();
							BigDecimal split_amt = BigDecimal.valueOf(spi.getSplit_invoice_amt());
							log.info("inv amt is "+inv_AMT_BD.doubleValue());
							log.info("split amt is "+split_amt.doubleValue());
							BigDecimal ratio     = split_amt.divide(inv_AMT_BD,Constants.decimalPlaces, BigDecimal.ROUND_HALF_DOWN);
							log.info("ratio is "+ratio);
							BigDecimal split_tdr = ratio.multiply(TDR_BD);
							log.info("Split TDR is "+split_tdr);
							BigDecimal split_tax = ratio.multiply(TAX_BD);
							log.info("Split Tax is "+split_tax);
							BigDecimal split_pat = split_amt;
							log.info("Split Pat is "+split_pat);
							if(spi.getDr_cr_ind()=='C'){
								split_pat  = split_pat.subtract(split_tdr) ;
								split_pat  = split_pat.subtract(split_tax);
					    	}else{
					    		split_pat  = split_pat.add(split_tdr) ;
					    		split_pat  = split_pat.add(split_tax);
					    	}
							log.info("Split Pat after caluclation "+split_pat);
							split_pat = split_pat.setScale(Constants.decimalPlaces, BigDecimal.ROUND_HALF_DOWN);
							split_tdr = split_tdr.setScale(Constants.decimalPlaces, BigDecimal.ROUND_HALF_DOWN);
							split_tax = split_tax.setScale(Constants.decimalPlaces, BigDecimal.ROUND_HALF_DOWN);
							totalTDR  = totalTDR.add(split_tdr);
							log.info("TDR as of now  is "+totalTDR);
							totalTAX  = totalTAX.add(split_tax);
							log.info("Tax as of now  is "+totalTAX);
							spi.setTdr(split_tdr.doubleValue());
							spi.setTax_amt(split_tax.doubleValue());
							spi.setPayout_amt(split_pat.doubleValue());
							spi.setLast_edited_at(sqlTimestamp);
							spi.setLast_edited_by(tdrCalcDTO.getInstn_id()+"__"+tdrCalcDTO.getUser_id());
							spi.setMod_count(spi.getMod_count()+1);
							try{
								log.info("inserting into db "+spi.toString());
								uautDAO.insertOrUpdateRecord(spi, "U");
								spi_last = spi;  
							}catch(Exception e){
								e.printStackTrace();
							}
						}
						BigDecimal rem_TDR 			= TDR_BD.subtract(totalTDR);
						log.info("Rem  TDR is "+rem_TDR);
						BigDecimal rem_TAX 			= TAX_BD.subtract(totalTAX);
						log.info("Rem  Tax is "+rem_TAX);
						BigDecimal lastTDR 			= rem_TDR.add(BigDecimal.valueOf(spi_last.getTdr()));
						log.info("last  TDR is "+lastTDR);
						BigDecimal lastTAX		 	= rem_TAX.add(BigDecimal.valueOf(spi_last.getTax_amt()));
						log.info("last  Tax is "+lastTAX);
						BigDecimal payoutAmt        = BigDecimal.valueOf(spi_last.getSplit_invoice_amt());
						if(spi_last.getDr_cr_ind()=='C'){
							payoutAmt  = payoutAmt.subtract(lastTDR) ;
							payoutAmt  = payoutAmt.subtract(lastTAX);
				    	}else{
				    		payoutAmt  = payoutAmt.add(lastTDR) ;
				    		payoutAmt  = payoutAmt.add(lastTAX);
				    	}
						lastTDR = lastTDR.setScale(Constants.decimalPlaces, BigDecimal.ROUND_HALF_DOWN);
						lastTAX = lastTAX.setScale(Constants.decimalPlaces, BigDecimal.ROUND_HALF_DOWN);
						payoutAmt = payoutAmt.setScale(Constants.decimalPlaces, BigDecimal.ROUND_HALF_DOWN);
						spi_last.setTdr(lastTDR.doubleValue());
						spi_last.setTax_amt(lastTAX.doubleValue());
						spi_last.setPayout_amt(payoutAmt.doubleValue());
						
						try{
							log.info("reupdating last record "+spi_last.toString());
							uautDAO.insertOrUpdateRecord(spi_last, "U");
						}catch(Exception e){
							e.printStackTrace();
						}
					}
				}else{
			    	log.info("failed to update "+payoutCalcDtl.getPAYMENT_REFERENCE());
				}
			}
		    tdrCalcDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
			tdrCalcDTO.setRespMsg("successfully updated all the unpaid out transactions");
			return tdrCalcDTO;
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
			tdrCalcDTO.setRespCode("7999");
			tdrCalcDTO.setRespMsg("SYSTEM!!FAILURE");
			return tdrCalcDTO;

		}
	}
}

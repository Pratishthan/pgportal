package com.fonepaisa.fpportal.handler;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkPromoInDTO;
import com.fonepaisa.fpportal.dto.WalletPromoInDTO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.handler.ServiceRequestHandler;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.core.Consumer_Master_Table;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.db.merchleads.BranchCreditsDetails;
import com.fonepaisa.portal.exception.PortalException;

@Service("bulkProcessPromoIn")
public class BulkProcessPromoIn implements BulkProcessCSVInterface {
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	
	@Autowired
	private UautDAO uautDAO;
	
	@Autowired
	private WalletPromoIn walletPromoIn;
	
	static Logger log = Logger.getLogger(BulkProcessPromoIn.class.getName());
	
	public boolean validate(Object obj) {
		return true;
	}
	
	public List<?> fetch(Object obj, UautDAO uautDAO) throws ParseException {
		String query = "from BranchCreditsDetails as BC where", and="";
		BulkPromoInDTO bulkPr = (BulkPromoInDTO)obj;
		if(bulkPr.getEventKey() != "" && bulkPr.getEventKey() != null) {
			query += and + " BC.branchEventKey = \'" + bulkPr.getEventKey() + "\'";
			and = " and";
		}
		if(bulkPr.getEventId() != "" && bulkPr.getEventId() != null) {
			query += and + " BC.branchEventId = \'" + bulkPr.getEventId() + "\'";
			and = " and";
		}
		if(bulkPr.getEventType() != "" && bulkPr.getEventType() != null) {
			query += and + " BC.eventType = \'" + bulkPr.getEventType() + "\'";
			and = " and";
		}
		if(bulkPr.getDeveloperId() != "" && bulkPr.getDeveloperId() != null) {
			query += and + " BC.mobileNo = \'" + bulkPr.getDeveloperId() + "\'";
			and = " and";
		}
		if(bulkPr.getReferType() != "" && bulkPr.getReferType() != null) {
			query += and + " BC.referType = \'" + bulkPr.getReferType() + "\'";
			and = " and";
		}
		if(bulkPr.getTranDateLL() != "" && bulkPr.getTranDateLL() != null) {
			query += and + " BC.transactionDate >= to_timestamp(\'" + bulkPr.getTranDateLL() + "\',\'"+Constants.BULK_PROMO_DATE+"\')";
			and = " and";
		}
		if(bulkPr.getTranDateUL() != "" && bulkPr.getTranDateUL() != null) {
			query += and + " BC.transactionDate <= to_timestamp(\'" + bulkPr.getTranDateUL() + "\',\'"+Constants.BULK_PROMO_DATE+"\')";
			and = " and";
		}
		if(bulkPr.getUserCreditsLL() >= 0) {
			query += and + " BC.userCredits >= " + bulkPr.getUserCreditsLL();
			and = " and";
		}
		if(bulkPr.getUserCreditsUL() >=0) {
			query += and + " BC.userCredits <= " + bulkPr.getUserCreditsUL();
			and = " and";
		}
		query += " and BC.processedStatus = 'N'";
		log.info("__" + query);
		@SuppressWarnings("unchecked")
		List<BranchCreditsDetails> lst= (List<BranchCreditsDetails>) uautDAO.runBulkProcessQuery(query);
		return lst;
	}
	
	public void process(Object obj, List<?> lst, UautDAO uautDao) throws PortalException {
		@SuppressWarnings("unchecked")
		List<BranchCreditsDetails> list = (List<BranchCreditsDetails>) lst;
		if(list != null) {
			Iterator <BranchCreditsDetails> itr = list.iterator();
			while(itr.hasNext()) {
				BranchCreditsDetails bcd = new BranchCreditsDetails();
				bcd = itr.next();
				try{
					Merchant_Store_Table storeDetail = uautDao.fetchStoreDetail(Constants.MOBILE_NO, bcd.getMobileNo());
					if(storeDetail != null) { //The mobile number belongs to a merchant
						log.info("The mobile number belongs to a merchant__");
						uautDao.updateBranchCreditStatus(bcd.getbranchEventKey(), "M");
					} else { //Mobile number belong to a consumer
						Consumer_Master_Table consumerDetail = uautDao.fetchConsumerDetail(bcd.getMobileNo());
						if(consumerDetail != null) {
							WalletPromoInDTO walletDTO = (WalletPromoInDTO) createRequestObj(obj, bcd);
							log.info("User is consumer, walletPromoInDTO__" + walletDTO.toString());
							walletDTO = this.promoIn(walletDTO);
							if(walletDTO.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
								uautDao.updateBranchCreditStatus(bcd.getbranchEventKey(), "Y");
							}
						}else{
							throw new PortalException(PortalException.INVALID_CREDIT_IDS);
						}
					}
				}catch(Exception e) {
					e.printStackTrace();
				}
			}
		}
	}
	
	public Object createRequestObj(Object bulkPromoDTO, Object branchCredits) {
		BranchCreditsDetails bcd = (BranchCreditsDetails)branchCredits;
		WalletPromoInDTO wpi = new WalletPromoInDTO();
		wpi.setVer("1");
		wpi.setInstn_id(Constants.DEFAULT_OPERATIONS_ID);
		wpi.setPromoin_amt(bcd.getuserCredits());
		wpi.setRef_num(bcd.getbranchEventKey());
		wpi.setInitiator(AATMAConstants.BRANCHIO);
		wpi.setWallet_instn_id(bcd.getUserInstnId());
		wpi.setWallet(bcd.getMobileNo());
		return wpi;
	}
	
	public WalletPromoInDTO promoIn(WalletPromoInDTO ioMessage) {
		log.info("Promotion:Credit promotion to wallet__ " + ioMessage.toString());
		try {
			walletPromoIn.validate((Object)ioMessage);
			
			WalletPromoInDTO responseMsg=(WalletPromoInDTO)walletPromoIn.process(ioMessage);
			log.info("Promotion:Credit promotion to wallet successful");
			return responseMsg;
		}
		catch(PortalException e){
			ioMessage.setResp_code(PortalException.getCode(e.getMessage()));
			ioMessage.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Promotion:Credit promotion to wallet Failed ["+ioMessage.getResp_code()+"]["+ioMessage.getResp_msg()+"]");
			return ioMessage;
		}
	}
}
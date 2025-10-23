package com.fonepaisa.portal.impl.process;
import java.security.NoSuchAlgorithmException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.fpportal.entity.Mof;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.PaymentRequestUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.EPGMT;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.VFT;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.MerchantDeactivateDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class MerchantDeactivateImpl extends ProcessImpl implements ProcessRequestInterface {

	@Autowired
	AATMAUtil aatmaUtil;
	@Autowired
	UautDAO uautDAO;
	static Logger log = Logger.getLogger(MerchantDeactivateImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.MERCHANT_DEACTIVATE;
	}
	@Override
	public String getHash(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
	/*	MerchantDeactivateDTO request =  (MerchantDeactivateDTO) ioMsg;
		return Constants.HASH_DELIMITER + request.getRequest_id() + Constants.HASH_DELIMITER; */
		return null;
	}
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		MerchantDeactivateDTO request =  (MerchantDeactivateDTO) ioMsg;
		
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		
		boolean isExistingMerchant= uautDAO.isMerchantExisting(request.getMerchant_id());
		log.info("merchant flag::"+isExistingMerchant);
		if(!isExistingMerchant) {
			log.info("This merchant does not exists");
			throw new PortalException(PortalException.EXISTING_MERCH_ID);
		}
		
		try{
			List<Merchant_Master_Table> merchantData = fetchMerchantData(portalSession,request.getMerchant_id());
	         String activateFlag= merchantData.get(0).getDisable_flg();
	         log.info("disable flag::"+activateFlag);
	         request.setMerchantFlag(activateFlag);
	         if(activateFlag.equals("1")){
	        	 log.info("Merchant is already deactivated.");
	        	 throw new PortalException(PortalException.ALREADY_DEACTIVATED_MERCHANT);
	         }
		}catch(Exception e){
			e.printStackTrace();
		}

		return;
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		MerchantDeactivateDTO request =  (MerchantDeactivateDTO) ioMsg;
		
	//	try{
		  List<Merchant_Master_Table> merchantData = fetchMerchantData(portalSession,request.getMerchant_id());
		
			String activateFlag= merchantData.get(0).getDisable_flg();
	        request.setMerchantFlag(activateFlag);
	       if(activateFlag != null){ 
	         if(activateFlag.equals("1")){
	        	 log.info("Merchant is already deactivated.");
	        	 throw new PortalException(PortalException.ALREADY_DEACTIVATED_MERCHANT);
	         }
		}
		
		Query query = portalSession.getCoreSession().createQuery("update Merchant_Master_Table"
				+ " set disable_flg = :flag"
				+ " where merchant_id = :merch_id");
		query.setParameter("flag","1");
		query.setParameter("merch_id", request.getMerchant_id());
		int updated = query.executeUpdate();
		if (updated == 0) {
			log.info("flag not updated");
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}else{
			request.setMerchantFlag("1");
			//send notification
			
			try {
				JSONArray notifCoordinates = new JSONArray();
	    		
	    		if(CommonUtil.isSet(merchantData.get(0).getBusiness_contact_email())){
		            NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
			        coordinate1.setType("E");
			        coordinate1.setId_1(merchantData.get(0).getBusiness_contact_email());
			        notifCoordinates.add(coordinate1);
	    		}
	    		if(CommonUtil.isSet(merchantData.get(0).getBusiness_contact_mobile())){
		            NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
			        coordinate1.setType("M");
			        coordinate1.setId_1(merchantData.get(0).getBusiness_contact_mobile());
			        notifCoordinates.add(coordinate1);
	    		}
		        Boolean status = CommonUtil.sendToNotificationServer(CommonUtil.createJsonObjFromObj(merchantData.get(0))
		        		, notifCoordinates, Constants.MERCHANT_DEACTIVATE_NOTIF, merchantData.get(0).getMerchant_id());
		        if(status){
		        	log.debug("notification sent successfully");
		        }else{
		        	log.debug("notification sending failed");
		        }
			} catch (Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
			}
			return;
			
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
		processMetaVO.setMessageClass(MerchantDeactivateDTO.class);
		return processMetaVO;
	}
	
	public static List<Merchant_Master_Table> fetchMerchantData(PortalSession portalSession,String merch_id){
    	Query query1 = portalSession.getCoreSession().createQuery("from Merchant_Master_Table where merchant_id = :instn_id ")
    			.setParameter("instn_id", merch_id);
      	List<Merchant_Master_Table> memtList= query1.list();
	   
	   return memtList;
	}

	
}

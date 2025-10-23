package com.fonepaisa.portal.common;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.TokenInformation;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.process.ReplayPaymentDTO;
import com.fonepaisa.portal.exception.PortalException;

public class TokenUtil {
	static Logger log = Logger.getLogger(TokenUtil.class.getName());
	
	public static String getTokenForBankAccName(String bene_acc_no,
			String bene_ifsc) {
		return CommonUtil.encodeToken(bene_acc_no) + CommonUtil.encodeToken(bene_ifsc);
	}
	public static void splitAndStoreName(TokenInformation tif,String bene_name) {
		
		String[] bene_names = new String[bene_name.length()/TypeConstants.BENE_SPLIT_LENGTH+1];
		int n = 0;
		for (int i = 0; i < bene_name.length(); i += TypeConstants.BENE_SPLIT_LENGTH) {
			bene_names[n++] = bene_name.substring(i, Math.min(i + TypeConstants.BENE_SPLIT_LENGTH, bene_name.length()));
		}
		
		tif.setType(Constants.BANK_ACCOUNT);
		if(bene_names.length >= 1 ){
			tif.setAdditional_dtl_2(bene_names[0]);
		}
		if(bene_names.length >= 2 ){
			tif.setAdditional_dtl_3(bene_names[1]);
		}
		if(bene_names.length >= 3 ){
			tif.setAdditional_dtl_4(bene_names[2]);
		}
		if(bene_names.length >= 4 ){
			tif.setAdditional_dtl_5(bene_names[3]);
		}
	}
	public static TokenInformation createTokenInformation(String bene_acc_no,
			String bene_ifsc, String bene_name) {
		TokenInformation tif = new TokenInformation();
		String token = getTokenForBankAccName(bene_acc_no, bene_ifsc);
		tif.setToken(token);
		tif.setAdditional_dtl_1(bene_ifsc+Constants.HASH_DELIMITER+bene_acc_no);
		return tif;
	}
	
	public static void upsertTokenForUPI(PortalSession portalSession, CommonRequestDTO request, String vpa, String vpaName) {
		log.debug("upsertTokenForUPI, vpa : " + vpa + ", vpaName : " + vpaName);
		boolean newEntry = false;
		TokenInformation tif = TokenInformation.getTokenInformaion(portalSession, vpa);
		if(tif == null){
			tif = new TokenInformation();
			newEntry = true;
		}else if(tif.getAdditional_dtl_1().equals(vpaName)){
			log.debug("upsertTokenForUPI, The same VPA name already exists in the DB");
			return;
		}
		
		tif.setAdditional_dtl_1(vpaName);
		tif.setType(Constants.UPI);
		tif.setLast_edited_by(CommonUtil.getCurrentUser(request));
		tif.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		
		try {
			if(newEntry){
				tif.setToken(vpa);
				tif.setCreated_by(CommonUtil.getCurrentUser(request));
				tif.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,tif,Constants.INSERT);
			}else{
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,tif,Constants.MODIFY);
			}
		} catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
	}
	public static String saveTokenForReplay(PortalSession portalSession, ReplayPaymentDTO replayPaymentDTO) throws PortalException {
		StringBuilder builder = new StringBuilder();
		builder.append(AATMAConstants.PORTAL_DEVICE_TYPE);
		builder.append("#");
		builder.append(replayPaymentDTO.getPg_id());
		builder.append("#");
		builder.append(replayPaymentDTO.getAuth_reference());
		
		String token = builder.toString();
		log.debug("Token"+token);
		TokenInformation tif = TokenInformation.getTokenInformaion(portalSession, token);
		if(tif != null){
			log.debug("Tif is not null");
			
			throw new PortalException(PortalException.DUPLICATE_REQUEST_ID_EXISTS);
		}
		log.debug("Tif is null");
		
		tif= new TokenInformation();
		tif.setToken(token);
		tif.setDisp_name(replayPaymentDTO.getPayment_detail_1());
		tif.setType(replayPaymentDTO.getPayment_type());
		StringBuilder metaBuilder=new StringBuilder();
		metaBuilder.append(replayPaymentDTO.getPayment_detail_1().substring(0, 6));
		metaBuilder.append("-");
		metaBuilder.append(replayPaymentDTO.getPayment_type());
		metaBuilder.append("-");
		metaBuilder.append(replayPaymentDTO.getPayment_detail_3());
		tif.setAdditional_dtl_5(metaBuilder.toString());
		tif.setCreated_by(CommonUtil.getCurrentUser(replayPaymentDTO));
		tif.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
		tif.setLast_edited_by(CommonUtil.getCurrentUser(replayPaymentDTO));
		tif.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
		portalSession.getCoreSession().save(tif);
		return token;
	}
	public static Boolean storeBankAcctName(PortalSession portalSession,String nameFromBank
			,String accNo,String IFSCCode,String requestorData) {
		try{
			if(CommonUtil.isValidAccountName(nameFromBank)) {
				TokenInformation tif = TokenInformation.getTokenInformaion(portalSession, 
						getTokenForBankAccName(accNo, IFSCCode));
				if(tif == null){
					tif = createTokenInformation(accNo,IFSCCode,nameFromBank);
					tif.setCreated_by(requestorData);
					tif.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
					tif.setLast_edited_by(requestorData);
					tif.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
					DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, tif,Constants.INSERT);
				}else{
					if(nameFromBank.equals(CommonUtil.getaccountName(tif)) == false) {
						splitAndStoreName(tif, nameFromBank);
						tif.setLast_edited_by(requestorData);
						tif.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
						DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, tif,Constants.MODIFY);
					}
				}
				return true;
			}else {
				return false;
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			return false;
		}
	}
}

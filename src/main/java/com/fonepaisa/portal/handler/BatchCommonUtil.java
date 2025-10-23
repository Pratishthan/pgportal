package com.fonepaisa.portal.handler;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;

public class BatchCommonUtil {

	static Logger log = Logger.getLogger(BatchCommonUtil.class);
	public static boolean isVerificationRequired(PortalSession portalSession){
		JSONObject programMetaData=portalSession.getMetaData();
		if (programMetaData==null){
			return false;
		}
		if(!(boolean) portalSession.getAttributes().get(ActionConstants.UPLOAD)) {
			return false;
		}
		String verifyReqd=(String) programMetaData.get(BatchConstants.VERIFY);
		if(verifyReqd != null && verifyReqd.equals(Constants.YES)){
			return true;
		}
		return false;
	}
	
	public static void setErrorDetailsForBatchRecords(BatchProcessRecordDTO rec,String excp_code) {
		rec.setResp_code(PortalException.getCode(excp_code));
		rec.setResp_msg(PortalException.getDescription(excp_code));
	}

	public static boolean setMakerRequired(PortalSession portalSession) {
		JSONObject programMetaData=portalSession.getMetaData();
		if (programMetaData==null){
			log.debug("TOBEREMOVED: NO PROGRAM DATA");
			return false;
		}
		String verifyReqd=(String) programMetaData.get(BatchConstants.MAKER);
		log.debug("TOBEREMOVED: PROGRAM DATA MAKER VALUE:"+verifyReqd);
		
		portalSession.getAttributes().put(PortalSession.MAKER_REQUIRED,verifyReqd);
		if(verifyReqd != null && verifyReqd.equals(Constants.YES)){
			return true;
		}
		return false;
	}
}

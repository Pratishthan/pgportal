package com.fonepaisa.portal.aatma.service;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMARequestInterface;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Service
public class ProcessAcctTxn implements AATMARequestInterface {
	Logger log = Logger.getLogger(ProcessAcctTxn.class);
	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(PortalSession portalSession, Object inputObj)
			throws PortalException {
		ProcessAcctTxnVo tranObj = (ProcessAcctTxnVo)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		aatmaRequest.add(AATMAConstants.PROCESS_ACCT_TXN);
		JSONObject reqObj = new JSONObject();
		
		reqObj.put(AATMAConstants.NAME,AATMAConstants.PROCESS_ACCT_TXN);
		reqObj.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		
		if(tranObj.getMsg_hash()!= null){
			reqObj.put(AATMAConstants.MSG_HASH,tranObj.getMsg_hash());
		}
		if(tranObj.getTxn_type() !=null ){
			reqObj.put(AATMAConstants.TXN_TYPE,tranObj.getTxn_type().toString());
		}
		if(tranObj.getAcct_type() !=null ){
			reqObj.put(AATMAConstants.ACCT_TYPE,tranObj.getAcct_type().toString());
		}
		if(tranObj.getInstn_id() !=null ){
			reqObj.put(AATMAConstants.INSTN_ID,tranObj.getInstn_id());
		}
		if(tranObj.getUser_id() !=null ){
			reqObj.put(AATMAConstants.USER_ID,tranObj.getUser_id());
		}
		if(tranObj.getFmt_user_id() !=null ){
			reqObj.put(AATMAConstants.FMT_USER_ID,tranObj.getFmt_user_id());
		}
		if(tranObj.getAcct_id() !=null ){
			reqObj.put(AATMAConstants.ACCT_ID,tranObj.getAcct_id());
		}
		if(tranObj.getAcct_fmt_id() !=null ){
			reqObj.put(AATMAConstants.ACCT_FMT_ID,tranObj.getAcct_fmt_id());
		}
		if(tranObj.getEvent_id() !=null ){
			reqObj.put(AATMAConstants.EVENT_ID,tranObj.getEvent_id());
		}
		if(tranObj.getTran_amt() !=null ){
			reqObj.put(AATMAConstants.TRAN_AMT,tranObj.getTran_amt());
		}
		if(tranObj.getConsolidated_tran_amt() !=null ){
			reqObj.put(AATMAConstants.CONSOLIDATED_TRAN_AMT,tranObj.getConsolidated_tran_amt());
		}
		if(tranObj.getHold_id() !=null ){
			reqObj.put(AATMAConstants.HOLD_ID,tranObj.getHold_id());
		}
		if(tranObj.getAuth_type() !=null ){
			reqObj.put(AATMAConstants.AUTH_TYPE,tranObj.getAuth_type());
		}
		if(tranObj.getAuth_dtl() !=null ){
			reqObj.put(AATMAConstants.AUTH_DTL,tranObj.getAuth_dtl());
		}
		if(tranObj.getTrial_flg() !=null ){
			reqObj.put(AATMAConstants.TRIAL_FLG,tranObj.getTrial_flg().toString());
		}
		if(tranObj.getCredit_type() !=null ){
			reqObj.put(AATMAConstants.CREDIT_TYPE,tranObj.getCredit_type().toString());
		}
		if(tranObj.getConsolidate_flg() !=null ){
			reqObj.put(AATMAConstants.CONSOLIDATE_FLG,tranObj.getConsolidate_flg());
		}
		if(tranObj.getForce_flg() !=null ){
			reqObj.put(AATMAConstants.FORCE_FLG,tranObj.getForce_flg());
		}
		if(tranObj.getRemarks() !=null ){
			reqObj.put(AATMAConstants.REMARKS,tranObj.getRemarks());
		}
		if(tranObj.getTran_date() !=null ){
			reqObj.put(AATMAConstants.TRAN_DATE,tranObj.getTran_date());
		}
		if(tranObj.getPayment_reference() !=null ){
			reqObj.put(AATMAConstants.PAYMENT_REFERENCE,tranObj.getPayment_reference());
		}

		log.info("json being sent "+reqObj.toJSONString());
		aatmaRequest.add(reqObj);
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(PortalSession portalSession,
			Object inputObj, JSONArray msgArray) {
		return null;
	}

	@Override
	public boolean isHashImplemented(PortalSession portalSession,
			Object msgObject) {
		return false;
	}

	@Override
	public JSONArray setHashToMessage(PortalSession portalSession,
			String signData, JSONArray msgArray) {
		return null;
	}

	@Override
	public String getType() {
		return AATMAConstants.PROCESS_ACCT_TXN;
	}

}

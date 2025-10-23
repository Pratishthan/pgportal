package com.fonepaisa.fpportal.aatma.handler;

import java.util.Iterator;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.dto.TBUTDRList;
import com.fonepaisa.fpportal.dto.UpdateTDRandTaxDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

public class UpdateTDR implements AATMARequestHandlerInterface {

	@SuppressWarnings("unchecked")
	@Override
	public JSONArray prepareMessage(Object inputObj) throws PortalException {
		
		UpdateTDRandTaxDTO updateTandTDTO= (UpdateTDRandTaxDTO)inputObj;
		JSONArray aatmaRequest= new JSONArray();
		
		aatmaRequest.add(AATMAConstants.UPDATE_TDR);
		JSONObject updateTDR = new JSONObject();
		updateTDR.put(AATMAConstants.NAME,AATMAConstants.UPDATE_TDR);
		updateTDR.put(AATMAConstants.VER,AATMAConstants.MSG_INDEX);
		updateTDR.put(AATMAConstants.MSG_VER,AATMAConstants.BASE_VER);
		updateTDR.put(AATMAConstants.MTI,AATMAConstants.MTI_VAL);
		updateTDR.put(AATMAConstants.STAN,updateTandTDTO.getStan());
		updateTDR.put(AATMAConstants.RRN,updateTandTDTO.getRrn());
		updateTDR.put(AATMAConstants.INSTN_ID,updateTandTDTO.getInstn_id());
		updateTDR.put(AATMAConstants.FMT_USER_ID,updateTandTDTO.getFmt_user_id());
		updateTDR.put(AATMAConstants.USER_ID,updateTandTDTO.getUser_id());
		updateTDR.put(AATMAConstants.DEVICE_ID,updateTandTDTO.getDevice_id());
		updateTDR.put(AATMAConstants.DEVICE_TYPE,updateTandTDTO.getDevice_type());
		updateTDR.put(AATMAConstants.TOKEN,updateTandTDTO.getToken());
		JSONArray tranList      = new JSONArray();
		Iterator<TBUTDRList> itr = updateTandTDTO.getUpdList().iterator();
		while(itr.hasNext()){
			TBUTDRList toBeUpdTDRObj = itr.next();
			JSONObject toBeUpdObjJSON = new JSONObject();
			toBeUpdObjJSON.put(AATMAConstants.PAYMENT_REFERENCE, toBeUpdTDRObj.getPayment_reference());
			toBeUpdObjJSON.put(AATMAConstants.TDR,toBeUpdTDRObj.getTdr());
			toBeUpdObjJSON.put(AATMAConstants.TAX_APPLICABLE,toBeUpdTDRObj.getTax_applicable().toString());
			if(toBeUpdTDRObj.getTax_calc_source()!=null){
				toBeUpdObjJSON.put(AATMAConstants.TAX_CALC_SRC,toBeUpdTDRObj.getTax_calc_source());
			}
			tranList.add(toBeUpdObjJSON);
		}
		updateTDR.put(AATMAConstants.TRAN_LIST,tranList);
		aatmaRequest.add(updateTDR);
		return aatmaRequest;
	}

	@Override
	public String prepareHashMessage(Object inputObj, JSONArray msgArray) {
		return null;
	}

	@Override
	public boolean isHashImplemented(Object msgObject) {
		
		return false;
	}

	@Override
	public JSONArray setHashToMessage(String signData, JSONArray msgArray) {
		return null;
	}

}

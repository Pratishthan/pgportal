package com.fonepaisa.fpportal.aatma.handler;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.fonepaisa.fpportal.aatma.vo.VerifyEmailVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.exception.PortalException;

public class VerifyEmail implements AATMARequestHandlerInterface{

    @SuppressWarnings("unchecked")
    @Override
    public JSONArray prepareMessage(Object inputObj) throws PortalException {
        VerifyEmailVO verifyEmailVo = (VerifyEmailVO)inputObj;
        JSONArray aatmaRequest= new JSONArray();
        aatmaRequest.add(AATMAConstants.VERIFY_EMAIL);
        JSONObject verifyEmailMessage = new JSONObject();
        verifyEmailMessage.put(AATMAConstants.NAME,AATMAConstants.VERIFY_EMAIL);
        verifyEmailMessage.put(AATMAConstants.RRN,verifyEmailVo.getRRN());
        verifyEmailMessage.put(AATMAConstants.EMAIL_HASH,verifyEmailVo.getEmail_hash());
        verifyEmailMessage.put(AATMAConstants.MSG_VER,verifyEmailVo.getMsg_ver());
        verifyEmailMessage.put(AATMAConstants.MTI, AATMAConstants.MTI_VAL);
        aatmaRequest.add(verifyEmailMessage);
        return aatmaRequest;
    }

    @Override
    public String prepareHashMessage(Object inputObj, JSONArray msgArray) {
        VerifyEmailVO verifyEmail = (VerifyEmailVO)inputObj;
        String msgHash="";
        msgHash=CommonUtil.appendHash(msgHash,verifyEmail.getRRN());
        msgHash=CommonUtil.appendHash(msgHash,verifyEmail.getEmail_hash());
        
        return msgHash;
    }

    @Override
    public boolean isHashImplemented(Object msgObject) {
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public JSONArray setHashToMessage(String signData, JSONArray msgArray) {
        JSONObject msgObject= (JSONObject)msgArray.get(com.fonepaisa.portal.aatma.AATMAConstants.MSG_INDEX);
        msgObject.put(AATMAConstants.MSG_HASH,signData);
        return msgArray;
    }

}

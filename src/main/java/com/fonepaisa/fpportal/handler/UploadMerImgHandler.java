package com.fonepaisa.fpportal.handler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.UploadMerImgDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("uploadmerimg")
public class UploadMerImgHandler implements ServiceRequestHandlerInterface {
    @Autowired
    private UautDAO uautDAO;
    
    static Logger log = Logger.getLogger(UploadMerImgHandler.class.getName());
    @Override
    public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
        log.info("Upload Merchant Image : Create Auth Object");
        UploadMerImgDTO uploadMerImg= (UploadMerImgDTO)ioMessage;
        AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
        authorizeMessageVO.setInstnId(uploadMerImg.getInstn_id());
        authorizeMessageVO.setUserId(uploadMerImg.getUser_id());
        authorizeMessageVO.setToken(uploadMerImg.getToken());
        authorizeMessageVO.setDeviceType(uploadMerImg.getDevice_type());
        String hashInput=uploadMerImg.getToken()+Constants.HASH_DELIMITER;
        hashInput+=uploadMerImg.getInstn_id()+Constants.HASH_DELIMITER;
        hashInput+=uploadMerImg.getUser_id();
        MessageSignatory signatory = new MessageSignatory();
        try {
            authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
        }
        catch (Exception e){
            e.printStackTrace();
            throw new PortalException(PortalException.NOT_SETUP);
        }
        authorizeMessageVO.setHashInput(hashInput);
        log.info("Upload Merchant Image : Create Auth Object completed");
        return authorizeMessageVO;

    }

    @Override
    public void validate(Object ioMessage) throws PortalException {
        log.info("Upload Merchant Image : start validation");

        UploadMerImgDTO uploadMerImg= (UploadMerImgDTO)ioMessage;
        log.info("Upload Merchant Image : start validation__ " + uploadMerImg.toString());

        if (uploadMerImg.getToken() == null){
            uploadMerImg.setToken("");
        }
        if (uploadMerImg.getToken().length() > TypeConstants.TOKEN_LENGTH){
            throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
        }
        if (uploadMerImg.getInstn_id() == null || uploadMerImg.getInstn_id().trim().isEmpty()){
            throw new PortalException(PortalException.INSTN_ID_MANDATORY);
        }
        if (uploadMerImg.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
            throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
        }
        if (uploadMerImg.getUser_id() == null ){
            uploadMerImg.setUser_id("");
        }
        if (uploadMerImg.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
            throw new PortalException(PortalException.USER_ID_INVALID);
        }
        log.info("Upload Merchant Image : completed validation"+uploadMerImg);
    }
    @Override
    public Object process(Object ioMessage) throws PortalException {
        JSONObject jObj = new JSONObject();
        try {
            jObj.put("valid", new Boolean(true));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return jObj;
    }
}

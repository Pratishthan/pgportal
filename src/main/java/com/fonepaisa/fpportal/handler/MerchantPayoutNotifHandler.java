package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.MerchantPayoutNotifDTO;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("MerchantPayoutNotifHandler")
public class MerchantPayoutNotifHandler implements ServiceRequestHandlerInterface {
    @Autowired
    private UautDAO uautDAO;
    @Autowired
    UIService uiService;
    
    static Logger log = Logger.getLogger(MerchantPayoutNotifHandler.class.getName());
    @Override
    public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
        log.debug("Merchant Payout Notif : Create Auth Object");
        MerchantPayoutNotifDTO merchantPayoutNotif = (MerchantPayoutNotifDTO)ioMessage;
        AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
        authorizeMessageVO.setInstnId(merchantPayoutNotif.getInstn_id());
        authorizeMessageVO.setUserId(merchantPayoutNotif.getUser_id());
        authorizeMessageVO.setToken(merchantPayoutNotif.getToken());
        authorizeMessageVO.setDeviceType(merchantPayoutNotif.getDevice_type());
        String hashInput=merchantPayoutNotif.getToken()+Constants.HASH_DELIMITER;
        hashInput+=merchantPayoutNotif.getInstn_id()+Constants.HASH_DELIMITER;
        hashInput+=merchantPayoutNotif.getUser_id();
        MessageSignatory signatory = new MessageSignatory();
        try {
            authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
        }
        catch (Exception e){
            e.printStackTrace();
            throw new PortalException(PortalException.NOT_SETUP);
        }
        authorizeMessageVO.setHashInput(hashInput);
        log.debug("Merchant Payout Notif : Create Auth Object completed");
        return authorizeMessageVO;
    }

    @Override
    public void validate(Object ioMessage) throws PortalException {
        log.debug("Merchant Payout Notif : start validation");
        MerchantPayoutNotifDTO merchantPayoutNotif = (MerchantPayoutNotifDTO)ioMessage;
        if (merchantPayoutNotif.getToken() == null){
            merchantPayoutNotif.setToken("");
        }
        if (merchantPayoutNotif.getToken().length() > TypeConstants.TOKEN_LENGTH){
            throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
        }
        if (merchantPayoutNotif.getInstn_id() == null || merchantPayoutNotif.getInstn_id().trim().isEmpty()){
            throw new PortalException(PortalException.INSTN_ID_MANDATORY);
        }
        if (merchantPayoutNotif.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
            throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
        }
        if (merchantPayoutNotif.getUser_id() == null ){
            merchantPayoutNotif.setUser_id("");
        }
        if (merchantPayoutNotif.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
            throw new PortalException(PortalException.USER_ID_INVALID);
        }
        log.debug("Merchant Payout Notif : completed validation");
    }

    @Override
    public Object process(Object ioMessage) throws PortalException {
        log.debug("Merchant Payout Notif : start process");
        MerchantPayoutNotifDTO merchantPayoutNotif = (MerchantPayoutNotifDTO)ioMessage;
        int count = 0;
        try {
            count = uiService.fetchAndNotifyMerchantPayoutDetails(merchantPayoutNotif);
            if(count==0){
                merchantPayoutNotif.setRespCode(PortalException.getCode(PortalException.MERCH_PAYOUT_NOTIF_ERROR));
                merchantPayoutNotif.setRespMsg(PortalException.getDescription(PortalException.MERCH_PAYOUT_NOTIF_ERROR));
            }else{
                merchantPayoutNotif.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
                merchantPayoutNotif.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        log.info("Merchant Payout Inquire : completed process");
        return merchantPayoutNotif;
    }

}

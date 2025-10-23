package com.fonepaisa.fpportal.handler;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.GSTInvReportViewList;
import com.fonepaisa.fpportal.dto.MerGSTInvDTO;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.fpportal.util.PDFGenerator;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchMerGSTInvHandler")
public class FetchMerGSTInvHandler implements ServiceRequestHandlerInterface {
    @Autowired
    UIService uiservice;
    @Autowired
    private UautDAO uautDAO;
    @Autowired
    AsyncCallerService asyncCaller;
    static Logger log = Logger.getLogger(FetchMerGSTInvHandler.class.getName());
    @Override
    public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
        log.info(" fetch mer gst inv handler: Create Auth Object started");
        MerGSTInvDTO merGSTInvObj = (MerGSTInvDTO) ioMessage;
        AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
        authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
        authorizeMessageVO.setFmtUserId(merGSTInvObj.getFmt_user_id());
        authorizeMessageVO.setDeviceId(merGSTInvObj.getDevice_id());
        authorizeMessageVO.setInstnId(merGSTInvObj.getInstn_id());
        authorizeMessageVO.setToken(merGSTInvObj.getToken());
        authorizeMessageVO.setUserId(merGSTInvObj.getUser_id());
        log.info(" fetch mer gst inv handler: Create Auth Object completed");
        return authorizeMessageVO;
    }

    @Override
    public void validate(Object ioMessage) throws PortalException {
        MerGSTInvDTO merGSTInvObj = (MerGSTInvDTO) ioMessage;
        log.info(" fetch mer gst inv generate: start validation__ " + merGSTInvObj.toString());
        
        if (merGSTInvObj.getToken() == null){
            merGSTInvObj.setToken("");
        }
        if (merGSTInvObj.getToken().length() > TypeConstants.TOKEN_LENGTH){
            throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
        }
        if (merGSTInvObj.getInstn_id() == null || merGSTInvObj.getInstn_id().trim().isEmpty()){
            throw new PortalException(PortalException.INSTN_ID_MANDATORY);
        }
        if (merGSTInvObj.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
            throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
        }
        if (merGSTInvObj.getUser_id() == null ){
            merGSTInvObj.setUser_id("");
        }
        if (merGSTInvObj.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
            throw new PortalException(PortalException.USER_ID_INVALID);
        }
        if (merGSTInvObj.getMerchant_id() == null || merGSTInvObj.getMerchant_id().trim().isEmpty()){
            throw new PortalException(PortalException.INSTN_ID_MANDATORY);
        }
        if (merGSTInvObj.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH){
            throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
        }
        log.info(" fetch mer gst inv generate  : completed validation"+merGSTInvObj);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Object process(Object ioMessage) throws PortalException {
        MerGSTInvDTO merGSTInvObj = (MerGSTInvDTO) ioMessage;
        if(merGSTInvObj.getFilePath() !=null && merGSTInvObj.getFilePath().isEmpty() == false){
            if(merGSTInvObj.getSendFlg() != null && merGSTInvObj.getSendFlg().isEmpty()==false 
                    && merGSTInvObj.getSendFlg().equalsIgnoreCase(Constants.YES)){
                String filePath = merGSTInvObj.getFilePath();
                String period_id = filePath.substring(0,filePath.indexOf('/'));
                log.debug(period_id);
                if(filePath.contains("pdf")){
                    return merGSTInvObj;
                }else if(merGSTInvObj.getFilePath().contains("/*")){
                    String merchant_id = "";
                    if(!uautDAO.isOperations(merGSTInvObj.getMerchant_id())){
                        merchant_id = merGSTInvObj.getMerchant_id();
                    }
                    log.debug(merchant_id);
                    ArrayList<GSTInvReportViewList> grpdList = uautDAO.fetchGSTInvoiceReportList(period_id, merchant_id);
                    if(grpdList!=null && grpdList.isEmpty() == false){
                        asyncCaller.sendGSTInvReportNotif(grpdList, "", period_id);
                    }
                }
                return merGSTInvObj;
            }else{
                PropertyUtil prop = new PropertyUtil();
                String gstInvLoc = prop.getPortalProperty(Constants.GST_INVOICE_LOCATION);
                String dir = gstInvLoc+"/"+merGSTInvObj.getFilePath();
                System.out.println(dir);
                try{
                    File folder = new File(dir);
                    File[] listOfFiles = folder.listFiles();
                    JSONArray fileArr = new JSONArray();
                    for (int i = 0; i < listOfFiles.length; i++) {
                      if (listOfFiles[i].isFile()) {
                        System.out.println("File " + listOfFiles[i].getName());
                        fileArr.add(merGSTInvObj.getFilePath()+"/"+listOfFiles[i].getName());
                      }
                    }
                    merGSTInvObj.setFileArray(fileArr);
                    return merGSTInvObj;
                }catch(Exception e){
                    merGSTInvObj.setFileArray(new JSONArray());
                    return merGSTInvObj;
                }
            }   
        }else{
            return merGSTInvObj;
        }
    }

}

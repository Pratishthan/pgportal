package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.VerifyEmailVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.exception.PortalException;
@Service("verifyEmail")
public class VerifyEmailHandler implements ServiceRequestHandlerInterface {
    @Autowired
    private UautDAO uautDAO;
    @Autowired
    private ServiceRequestHandler serviceRequestHandler;
    @Autowired
    private AATMARequestsUtil aatmaRequestsUtil;
    
    static Logger log = Logger.getLogger(VerifyEmailHandler.class.getName());
    @Override
    public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
        return null;
    }

    @Override
    public void validate(Object ioMessage) throws PortalException {
        // TODO Auto-generated method stub
        VerifyEmailVO verifyEmailVo = (VerifyEmailVO)ioMessage;
        String emailHash = verifyEmailVo.getEmail_hash();
        
        return;
    }

    @Override
    public Object process(Object ioMessage) throws PortalException {
        log.info("VerifyEmail : start process");
        VerifyEmailVO verifyEmailVo= (VerifyEmailVO)ioMessage;
        
        /*Prepare Verify Email Message and make AATMA Request*/
        aatmaRequestsUtil.verifyEmail(verifyEmailVo, uautDAO);
        
        log.info("VerifyEmail : completed process");

        return verifyEmailVo;
    }

}

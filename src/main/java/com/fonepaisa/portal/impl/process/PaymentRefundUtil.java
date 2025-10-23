package com.fonepaisa.portal.impl.process;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.fpportal.dto.PaymentRefundDTO;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class PaymentRefundUtil {
    
    @Autowired
    AATMAUtil aatmaUtil;
    
    Logger log = Logger.getLogger(PaymentRefundUtil.class);
    
    public void refund(PortalSession portalSession,
            PaymentRefundDTO inputMsg) throws PortalException {
        
      //This is temporary solution.
        if(MerchantUtil.check_allowed_split_payment(portalSession, inputMsg.getId())){
            inputMsg.setError("7556");
            inputMsg.setError_msg("Refund cannot be performed on this transaction, please contact fonePaisa.");
            return;
        }
        
        aatmaUtil.refundPayment(portalSession, inputMsg);
        log.info("RefundPayment : completed process");
        return;
    }
}

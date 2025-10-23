package com.fonepaisa.portal.auth;

import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class AuthUtil {

	public static boolean doesInstnPermissionExist(PortalSession portalSession,
			String instnId, String merchantId) {
		if (PropertyImpl.isOperations(portalSession, instnId)){
			return true;
		}
		if (MerchantUtil.merchantBelongsToAggregator(portalSession,instnId,merchantId)){
			return true;
		}
		return false;
	}

	public static void authorizeInstn(PortalSession portalSession, String merchant_id, String id,
			String instn_id) throws PortalException {
		if(CommonUtil.isSet(merchant_id)){
			if(CommonUtil.isSet(instn_id)){
				if(merchant_id.equalsIgnoreCase(instn_id)==false){
					if (doesInstnPermissionExist(portalSession,instn_id,merchant_id) == false){
						throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
					}
				}
			} else if(CommonUtil.isSet(id)){
				if(merchant_id.equalsIgnoreCase(id)==false){
					if (doesInstnPermissionExist(portalSession,id,merchant_id) == false){
						throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
					}
				}
			} else {
				throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
			}
		}
	}

}

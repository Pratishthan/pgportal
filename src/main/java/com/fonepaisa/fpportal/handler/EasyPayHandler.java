package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.WalletPromoInDTO;
import com.fonepaisa.fpportal.vo.MerchantMapVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("easyPay")
public class EasyPayHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(EasyPayHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		return null;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("easyPay : start validation");

		MerchantMapVO merchMap= (MerchantMapVO)ioMessage;
		log.info("easyPay : start validation__ " + merchMap.toString());
		log.info("easyPay : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("easyPay : start process");
		MerchantMapVO merchMap= (MerchantMapVO)ioMessage;
		merchMap.setRespCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
		return merchMap;
	}

}

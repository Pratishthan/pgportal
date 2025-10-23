package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import com.fonepaisa.fpportal.dto.GenerateHashDTO;
import com.fonepaisa.fpportal.dto.PayUsingShortUrlDTO;
import com.fonepaisa.fpportal.dto.WalletPromoInDTO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.fpportal.persistence.SecureStoreHandler;
import com.fonepaisa.portal.security.MessageSignatory;
import com.fonepaisa.fpportal.vo.MerchantMapVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("shortCodeHandler")
public class ShortcodePaymentHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(ShortcodePaymentHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		return null;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("shortDTO : start validation ");

		PayUsingShortUrlDTO shortDTO= (PayUsingShortUrlDTO)ioMessage;
		if (shortDTO.getAmount() == null || CommonUtil.isInvalidPositiveAmount(shortDTO.getAmount())){
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		if (shortDTO.getShortURL().length() > TypeConstants.SHORT_URL_LENGTH){
			throw new PortalException(PortalException.INVALID_LENGTH);
		}
		if(shortDTO.getMobileNo() != null){
		if ((shortDTO.getMobileNo().length() != TypeConstants.MOBILE_NO_LENGTH)||(CommonUtil.containsProhibitedCharacters(shortDTO.getMobileNo()))){
			throw new PortalException(PortalException.MOBILENUMBER_INVALID);
		}
		}else{
			shortDTO.setMobileNo("");
		}
		log.info("shortDTO : completed validation");

	}

	@SuppressWarnings("unchecked")
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("shortDTO : start process");
		PayUsingShortUrlDTO req= (PayUsingShortUrlDTO)ioMessage;
		log.info("__ " + req.toString());
		ProcessPaymentVO processPaymentVo = new ProcessPaymentVO();
		ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
		ArrayList<PayerDetailsVO> payerList= new ArrayList<PayerDetailsVO>();
		processPaymentVo.setPayeeList(payeeList);
		processPaymentVo.setPayerList(payerList);
		PayeeDetailsVO payeeDet = new PayeeDetailsVO();
		PayerDetailsVO payerDet = new PayerDetailsVO();
		
		payeeDet.setAddressType("M");
		payeeDet.setAddress(req.getMerchId());
		payeeDet.setAmt(req.getAmount());
		
		payerDet.setMobileNo(req.getMobileNo());
		payerDet.setAmt(req.getAmount());
		processPaymentVo.getPayeeList().add(payeeDet);
		processPaymentVo.getPayerList().add(payerDet);
		processPaymentVo.setMsgType("O");
		processPaymentVo.setInstnId("FP");
		processPaymentVo.setTxnType(AATMAConstants.DIRECT_PAYMENT);;
		processPaymentVo.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
        processPaymentVo.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
        processPaymentVo.setTotal(req.getAmount());
        processPaymentVo.setInvoiceAmt(req.getAmount());
        processPaymentVo.setStore_id(req.getStoreId());
        JSONObject jobj = new JSONObject();
        jobj.put("store_name", req.getStoreName());
        jobj.put("store_id", req.getStoreId());
        processPaymentVo.setAddnlInfo(jobj.toString());
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		processPaymentVo.setDate(date);
		processPaymentVo.setTime(time);
		processPaymentVo.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
		processPaymentVo.setRRN(CommonUtil.getRRN(processPaymentVo.getDate(), processPaymentVo.getTime(), processPaymentVo.getStan()));
		
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
		log.info("___ " + processPaymentVo.toString());
		req.setShort_code(processPaymentVo.getShortPaymentReference());
		req.setPaymentReference(processPaymentVo.getPaymentReference());
		return req;
	}

}

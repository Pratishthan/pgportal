package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("cancelPayments")
public class CancelPayments implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(CancelPayments.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("CancelPayment : Create Auth Object");
		ProcessPaymentVO processPaymentVO= (ProcessPaymentVO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(processPaymentVO.getInstnId());
		authorizeMessageVO.setUserId(processPaymentVO.getUserId());
		authorizeMessageVO.setToken(processPaymentVO.getToken());
		if(processPaymentVO.getAcquiringDevice().equals("")){
			authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		}else {
			authorizeMessageVO.setDeviceType(processPaymentVO.getAcquiringDevice());
		}
		
		String hashInput=processPaymentVO.getDate()+Constants.HASH_DELIMITER;
		hashInput+=processPaymentVO.getUserId();
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("CancelPayment : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("CancelPayment : start validation");

		ProcessPaymentVO processPaymentVO= (ProcessPaymentVO)ioMessage;
		processPaymentVO.setMsgType(AATMAConstants.VALIDATE_MESSAGE);
		if(processPaymentVO.getAcquiringDevice().equals("")) {
			processPaymentVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
		}		
		if(processPaymentVO.getOrigDeviceType().equals("")) {
			processPaymentVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		}
		JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		if(processPaymentVO.getDate().equals("")) {
			processPaymentVO.setDate(date);
		}
		if(processPaymentVO.getTime().equals("")) {
			processPaymentVO.setTime(time);
		}
		if(processPaymentVO.getStan().equals("")) {
			processPaymentVO.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
		}
		processPaymentVO.setRRN(CommonUtil.getRRN(processPaymentVO.getDate(), processPaymentVO.getTime(), processPaymentVO.getStan()));
		processPaymentVO.setResponseCode("");
		processPaymentVO.setResponseMsg("");
		log.info("CancelPayment : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("CancelPayment: start process");
		
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = (ProcessPaymentVO)ioMessage;
		/*Copy from WalletTransfer to Process Payment */
		processPaymentVo.setTxnType(AATMAConstants.KOLLECT_PAYMENT);
		processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		log.info("__"+processPaymentVo.toString());
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
		if(processPaymentVo.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				String upd_id = processPaymentVo.getInstnId();
				if(processPaymentVo.getUserId() !=null){
					upd_id += "__"+processPaymentVo.getUserId();
				}
				Date date = new Date();
			    long t = date.getTime();
				java.sql.Date sqldate = new java.sql.Date(t);
				try{
					Boolean status = uautDAO.updateFeeAddnlData(processPaymentVo.getPaymentReference(),processPaymentVo.getInstnId(), "","", sqldate, upd_id,null,Constants.FEE_CANCELLED);
					if(status){
						log.info("school fee request updated");
					}else{
						log.info("No School fe request ");
					}
				}catch(Exception e){
					e.printStackTrace();
				}
		}
		log.info("CancelPayment : completed process");
		return processPaymentVo;

	}

}

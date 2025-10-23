package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.exception.PortalException;
@Service("CapturePayment")
public class CapturePayment implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
    @Autowired
    UIService uiService;
    @Autowired
    AsyncCallerService asyncCallerService;

	static Logger log = Logger.getLogger(CapturePayment.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("CapturePayment : Create Auth Object");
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
		if(processPaymentVO.getToken() == null || processPaymentVO.getToken().trim().isEmpty()){
			String hashInput=processPaymentVO.getDate()+Constants.HASH_DELIMITER;
			hashInput+=processPaymentVO.getTotal()+Constants.HASH_DELIMITER;
			hashInput+=processPaymentVO.getReference()+Constants.HASH_DELIMITER;
			hashInput+=processPaymentVO.getPayeeList().get(0).getMobileNo();
			authorizeMessageVO.setHashInput(hashInput);
			authorizeMessageVO.setMsgHash(processPaymentVO.getMsgHash());
		}
		log.info("CapturePayment : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("CapturePayment : start validation");
		ProcessPaymentVO processPaymentVO= (ProcessPaymentVO)ioMessage;
		processPaymentVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
		if(processPaymentVO.getAcquiringDevice().equals("")) {
			processPaymentVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
		}		
		if(processPaymentVO.getOrigDeviceType().equals("")) {
			processPaymentVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		}
		log.info(processPaymentVO.getMobileNum());
		if((processPaymentVO.getMobileNum() != null) && (processPaymentVO.getMobileNum().length()>TypeConstants.MOBILE_NO_LENGTH)){
			if (processPaymentVO.getMobileNum().contains("91")){
				processPaymentVO.setMobileNum(processPaymentVO.getMobileNum().substring(2));
			}
			else{
				throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			}
		}
		if(processPaymentVO.getDate().equals("")){
			JSONObject dateTime = CommonUtil.getDateTime();
			processPaymentVO.setDate(CommonUtil.getValueFromJSONObject(dateTime, Constants.DATE));
			if(processPaymentVO.getTime().equals("")){
				processPaymentVO.setTime(CommonUtil.getValueFromJSONObject(dateTime, Constants.TIME));  
			}
		}
		if(processPaymentVO.getStan().equals("")){
			processPaymentVO.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
		}
		if(processPaymentVO.getInstnId().equals("")){
		    String storeMobile = processPaymentVO.getMobileNum();
		    Merchant_Store_Table storeDetail = uautDAO.fetchStoreDetail(Constants.MOBILE_NO,storeMobile);
		    if(storeDetail != null){
		        processPaymentVO.setInstnId(storeDetail.getMerc_id());
		        List<PayeeDetailsVO> payeeDetails = processPaymentVO.getPayeeList();
		        payeeDetails.get(0).setInstnId(storeDetail.getMerc_id());
		    }
		    else{
		        throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		    }
		}
		if(processPaymentVO.getPayerList() != null){
		    List<PayerDetailsVO> payerDetails = processPaymentVO.getPayerList();
		    PayerDetailsVO payerDetailsVO = payerDetails.get(0);
		    if(payerDetailsVO.getMobileNo() != null && uiService.checkForCharacters(payerDetailsVO.getMobileNo())){
		        throw new PortalException(PortalException.MOBILENUMBER_INVALID);
		    }
		    if(payerDetailsVO.getMobileNo() != null && payerDetailsVO.getMobileNo().length()>TypeConstants.MOBILE_NO_LENGTH){
	            if (payerDetailsVO.getMobileNo().contains("91")){
	                payerDetailsVO.setMobileNo(payerDetailsVO.getMobileNo().substring(2));
	            }else if (payerDetailsVO.getMobileNo().contains("+91")){
	                payerDetailsVO.setMobileNo(payerDetailsVO.getMobileNo().substring(3));
	            }
	            else{
	                throw new PortalException(PortalException.MOBILENUMBER_INVALID);
	        }
		    }
		}
		if(processPaymentVO.getPayeeList() != null){
		    List<PayeeDetailsVO> payeeDetails = processPaymentVO.getPayeeList();
		    PayeeDetailsVO payeeDetailsVO = payeeDetails.get(0);
		    if((payeeDetailsVO.getAddress() == null || payeeDetailsVO.getAddress() == "")&& (payeeDetailsVO.getAddressType() != null && payeeDetailsVO.getAddressType().equals("M"))) {
		    	payeeDetailsVO.setAddress(processPaymentVO.getInstnId());
		    }
		}
		if(CommonUtil.isInvalidPositiveAmount(processPaymentVO.getInvoiceAmt())){
		    throw new PortalException(PortalException.INVALID_TOTAL_AMOUNT);
		}
		if(processPaymentVO.getReference() != null && processPaymentVO.getReference() != ""){
		    if(CommonUtil.containsProhibitedCharacters(processPaymentVO.getReference())){
		        throw new PortalException(PortalException.REF_NUM_INVALID);
		    }
		}
		if((processPaymentVO.getNote() != null) && (processPaymentVO.getNote().length()>TypeConstants.NOTE_LENGTH)){
			throw new PortalException(PortalException.REMARKS_LENGTH_INVALID);
		}
		processPaymentVO.setResponseCode("");
		processPaymentVO.setResponseMsg("");
		log.info("CapturePayment : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("CapturePayment: start process");
		
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = (ProcessPaymentVO)ioMessage;
		String paymentDate = processPaymentVo.getPayerList().get(0).getPayment_date();
		/*Copy from WalletTransfer to Process Payment */
		processPaymentVo.setTxnType(AATMAConstants.CAPTURE_PAYMENT);
		processPaymentVo.setRRN(CommonUtil.getRRN(processPaymentVo.getDate(),processPaymentVo.getTime(),processPaymentVo.getStan()));
		processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		log.info("__"+processPaymentVo.toString());
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
		log.info("CapturePayment : completed process");
		if(processPaymentVo.getResponseCode().equals(Constants.SUCCESS_CODE)){
			/*if(processPaymentVo.getChannel().equals(Constants.SCHOOL_CHANNEL)){
				String upd_id = processPaymentVo.getInstnId();
				if(processPaymentVo.getUserId() !=null){
					upd_id += "__"+processPaymentVo.getUserId();
				}
				Date date = new Date();
			    long t = date.getTime();
				java.sql.Date sqldate = new java.sql.Date(t);
				try{
					SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
					java.sql.Date paymentDateSql =  new java.sql.Date(sdf.parse(paymentDate).getTime());
					uautDAO.updateFeeAddnlData(processPaymentVo.getPaymentReference(),processPaymentVo.getInstnId(), processPaymentVo.getPayerList().get(0).getAddnlInfo(),processPaymentVo.getPayerList().get(0).getAddressType(), sqldate, upd_id,paymentDateSql,Constants.FEE_COMPLETED_OR_PAID);
					asyncCallerService.fetchFeeReqAndSendNotif(processPaymentVo.getPaymentReference(),processPaymentVo.getInstnId(), Constants.FEE_RECIPT_NOTIF_ID);
				}catch(Exception e){
					e.printStackTrace();
				}
			}*/
		}
		return processPaymentVo;

	}

}

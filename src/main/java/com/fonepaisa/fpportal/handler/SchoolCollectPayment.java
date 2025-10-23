package com.fonepaisa.fpportal.handler;

import java.sql.Date;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FeeTypesList;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("schoolCollectPayment")
public class SchoolCollectPayment implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
    @Autowired
    UIService uiService;
    @Autowired
    AsyncCallerService asyncCallerService;

	static Logger log = Logger.getLogger(SchoolCollectPayment.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("CollectPayment : Create Auth Object");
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
		hashInput+=processPaymentVO.getUserId()+Constants.HASH_DELIMITER;
		hashInput+=processPaymentVO.getMobileNum()+Constants.HASH_DELIMITER;
		hashInput+=processPaymentVO.getOrigDeviceType()+Constants.HASH_DELIMITER;
		hashInput+=processPaymentVO.getOrigDeviceId()+Constants.HASH_DELIMITER;
		hashInput+=processPaymentVO.getTotal()+Constants.HASH_DELIMITER;
		hashInput+=processPaymentVO.getReference()+Constants.HASH_DELIMITER;
		hashInput+=processPaymentVO.getPayeeList().get(0).getVirtualAddress() + Constants.HASH_DELIMITER;
		hashInput+=processPaymentVO.getPayeeList().get(0).getMobileNo();
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("TransactionInquire : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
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
		log.info("collectPayment : start validation");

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
		log.info("PendingPaymentInquire : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("Transaction Inquire : start process");
		
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = (ProcessPaymentVO)ioMessage;
		/*Copy from WalletTransfer to Process Payment */
		processPaymentVo.setTxnType(AATMAConstants.KOLLECT_PAYMENT);
		processPaymentVo.setRRN(CommonUtil.getRRN(processPaymentVo.getDate(),processPaymentVo.getTime(),processPaymentVo.getStan()));
		processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);
		ArrayList<PayerDetailsVO> payerList = (ArrayList<PayerDetailsVO>) processPaymentVo.getPayerList();
		Iterator<PayerDetailsVO> itr_payer = payerList.iterator();
		ArrayList<PayerDetailsVO> setPayerList = new ArrayList<PayerDetailsVO>(); 
		while(itr_payer.hasNext()){
			PayerDetailsVO payer_details = itr_payer.next();
			payer_details.setNotify(Constants.DONT_NOTIFY_PAYER);
			setPayerList.add(payer_details);
		}
		processPaymentVo.setPayerList(setPayerList);
		
		ArrayList<PayeeDetailsVO> payeeList = (ArrayList<PayeeDetailsVO>) processPaymentVo.getPayeeList();
		Iterator<PayeeDetailsVO> itr_payee = payeeList.iterator();
		ArrayList<PayeeDetailsVO> setPayeeList = new ArrayList<PayeeDetailsVO>(); 
		while(itr_payee.hasNext()){
			PayeeDetailsVO payee_details = itr_payee.next();
			payee_details.setNotify(Constants.SCHOOL_NOTIF_ID);
			setPayeeList.add(payee_details);
		}
		processPaymentVo.setPayeeList(setPayeeList);
		
		ArrayList<FeeTypesList> feeList = processPaymentVo.getFeeList();
		Iterator<FeeTypesList> itr  = feeList.iterator();
		Double amt = 0.0;
		while(itr.hasNext()){
			FeeTypesList fee = itr.next();
			amt+= fee.getFee_amt();
		}
		if(amt != processPaymentVo.getTotal()){
			throw new PortalException(PortalException.AMOUNT_MISMATCH);
		}
		log.info("__"+processPaymentVo.toString());
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
		
		/* Insert Into FCT and FMT on raising successfully */
		if(processPaymentVo.getResponseCode().equals((AATMAConstants.RESPONSE_CODE_9000)) ){
			try{
				Iterator<FeeTypesList> feeListIterator  = feeList.iterator();
				JSONParser parser= new JSONParser(); 
				JSONObject addnlInfo = (JSONObject) parser.parse(processPaymentVo.getAddnlInfo());
	        	String created_by = processPaymentVo.getInstnId()+"__"+processPaymentVo.getUserId();
				java.util.Date java_date= new java.util.Date();
				Date created_at = new Date(java_date.getTime());

	        	FeeMasterTable fmtInsertionRow = new FeeMasterTable();
	        	fmtInsertionRow.setAdmission_no(addnlInfo.get("Adm_no").toString());
	        	fmtInsertionRow.setName(addnlInfo.get("name").toString());
	        	fmtInsertionRow.setStandard(addnlInfo.get("std").toString());
	        	fmtInsertionRow.setSection(addnlInfo.get("sect").toString());
	        	fmtInsertionRow.setGuardian_name(addnlInfo.get("G_name").toString());
	        	if(processPaymentVo.getPayerList().size()>0){
		        	if(processPaymentVo.getPayerList().get(0).getMobileNo() == ""){
		        		fmtInsertionRow.setGuardian_phone_no("N/A");	
		        	}else{
		        		fmtInsertionRow.setGuardian_phone_no(processPaymentVo.getPayerList().get(0).getMobileNo());
		        	}
		        	if(processPaymentVo.getPayerList().get(0).getEmail() == ""){
			        	fmtInsertionRow.setGuardian_email("N/A");
		        	}else{
			        	fmtInsertionRow.setGuardian_email(processPaymentVo.getPayerList().get(0).getEmail());
		        	}
	        	}else{
	        		fmtInsertionRow.setGuardian_phone_no("N/A");
	        		fmtInsertionRow.setGuardian_email("N/A");
	        	}
	        	fmtInsertionRow.setFees(processPaymentVo.getTotal());
	        	fmtInsertionRow.setFee_list(processPaymentVo.getNote());
	        	fmtInsertionRow.setYear_of_admission(addnlInfo.get("YOA").toString());
	        	fmtInsertionRow.setInvoice_id(processPaymentVo.getReference());
	        	fmtInsertionRow.setStatus(Constants.RAISED_FEE);
	        	fmtInsertionRow.setPayment_reference(processPaymentVo.getPaymentReference());
	        	fmtInsertionRow.setShort_url(processPaymentVo.getShortPaymentReference());
	        	fmtInsertionRow.setExpiry_date(CommonUtil.getCustomSqlDate("yyyy-MM-dd HH:mm:SS",processPaymentVo.getInvoiceUptoDate()));
	        	fmtInsertionRow.setSchool_id(processPaymentVo.getInstnId());
	        	fmtInsertionRow.setCreated_at(created_at);
	        	fmtInsertionRow.setCreated_by(created_by);
	        	if(processPaymentVo.getLateFeeAppl().equals(Constants.NO_LATE_FEE_APPLICABLE)){
	        		fmtInsertionRow.setLate_fee_appl_flag(Constants.NO_LATE_FEE_APPLICABLE);
	        	}else{
	        		fmtInsertionRow.setLate_fee_appl_flag(Constants.LATE_FEE_APPLICABLE);
	        		fmtInsertionRow.setOver_due_date(CommonUtil.getCustomSqlDate("yyyy-MM-dd HH:mm:SS",processPaymentVo.getOverDueDate()));
	        	}
	        	fmtInsertionRow.setSer_no(uautDAO.getSequenceNum2(Constants.FMT_SEQ));
	        	uautDAO.insertOrUpdateRecordS2(fmtInsertionRow, "I");
	        	
	        	ArrayList<FeesComponentTable> feeTypeList = new ArrayList<FeesComponentTable>();
	        	while(feeListIterator.hasNext()){
	        		FeesComponentTable insertion_row = new FeesComponentTable();
		        	insertion_row.setAdmission_no(addnlInfo.get("Adm_no").toString());
		        	insertion_row.setName(addnlInfo.get("name").toString());
		        	insertion_row.setExp_date(CommonUtil.getCustomSqlDate("yyyy-MM-dd HH:mm:SS",processPaymentVo.getInvoiceUptoDate()));
		        	insertion_row.setYear_of_admission(addnlInfo.get("YOA").toString());
		        	insertion_row.setCreated_at(created_at);
		        	insertion_row.setCreated_by(created_by);
		        	insertion_row.setStatus(Constants.RAISED_FEE);
		        	insertion_row.setSchool_id(processPaymentVo.getInstnId());
		        	insertion_row.setMser_no(fmtInsertionRow.getSer_no());
	        		FeeTypesList feeTypes = feeListIterator.next();
	        		insertion_row.setFee_type(feeTypes.getFee());
	        		insertion_row.setFees(feeTypes.getFee_amt());
		        	if(processPaymentVo.getLateFeeAppl().equals(Constants.NO_LATE_FEE_APPLICABLE)){
		        		insertion_row.setLate_fee_appl_flag(Constants.NO_LATE_FEE_APPLICABLE);
		        	}else{
		        		fmtInsertionRow.setLate_fee_appl_flag(Constants.LATE_FEE_APPLICABLE);
		        		insertion_row.setOver_due_date(CommonUtil.getCustomSqlDate("yyyy-MM-dd HH:mm:SS",processPaymentVo.getOverDueDate()));
		        	}
	        		insertion_row.setSer_no(uautDAO.getSequenceNum2(Constants.FCT_SEQ));
	        		uautDAO.insertOrUpdateRecordS2(insertion_row, "I");
	        		feeTypeList.add(insertion_row);
	        		log.info("fee type added "+insertion_row.toString());
	        	}
	        	asyncCallerService.sendFeeNotificationInAsync(feeTypeList, fmtInsertionRow,Constants.FEE_REQ_NOTIF_ID);
			}catch(ParseException | org.json.simple.parser.ParseException  e){
				e.printStackTrace();
			}
		}
		log.info("Transaction Inquire : completed process");
		return processPaymentVo;
	}
}

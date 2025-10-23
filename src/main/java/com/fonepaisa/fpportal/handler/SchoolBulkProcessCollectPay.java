package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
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
import com.fonepaisa.fpportal.dto.FeeComponentListDTO;
import com.fonepaisa.fpportal.dto.SchoolBulkCollectPayDTO;
import com.fonepaisa.fpportal.entity.SchoolMasterData;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("SchoolBulkProcessCollectPay")
public class SchoolBulkProcessCollectPay implements BulkProcessCSVInterface {
		
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;
		@Autowired
		private AsyncCallerService asyncCallerService;
		
		static Logger log = Logger.getLogger(SchoolBulkProcessCollectPay.class.getName());
		
		@Override
		public boolean validate(Object obj) {
			return true;
		}
		@Override
		public List<?> fetch(Object obj, UautDAO uautDAO) throws ParseException {
			SchoolBulkCollectPayDTO bulkCollect = (SchoolBulkCollectPayDTO)obj;
			List<FeeComponentListDTO> fetchedList =  uautDAO.fetchGroupedReq(bulkCollect.getInstnId()+"__"+bulkCollect.getUser_id(), bulkCollect.getInstnId(), bulkCollect.getAmountLL(), bulkCollect.getAmountUL());
			log.info("fetched");
			List<FeeMasterTable> feeMasterList   = new ArrayList<FeeMasterTable>();  
			if(fetchedList== null || fetchedList.isEmpty()){
				return feeMasterList;
			}
			log.info("found pending requests so processing");
			Iterator<FeeComponentListDTO> itr = fetchedList.iterator();
			while(itr.hasNext()){
				FeeComponentListDTO feeReq = itr.next();
				if(feeReq.getTotalFeeAmt()<=0.0){
					log.info("ser list "+ feeReq.getFeeTypeList()+" has less than 0 amount so skipping the record ");
					continue;
				}
				log.info("processing requests "+feeReq.toString());
				FeeMasterTable fmtInsertionRow   = new FeeMasterTable();  
				List<SchoolMasterData> stdData =  uautDAO.fetchStudentData( feeReq.getAdmissionNo(),bulkCollect.getInstnId() );
				if(stdData== null || stdData.isEmpty()){
					break;
				}
				log.info("fetched std data "+stdData.get(0).toString());
				String created_by = bulkCollect.getInstnId()+"__"+bulkCollect.getUser_id();
				Date java_date= new java.util.Date();
				java.sql.Date created_at = new java.sql.Date(java_date.getTime());
				log.info("setting fmt data to insert");

	        	fmtInsertionRow.setAdmission_no(stdData.get(0).getAdmission_No());
	        	fmtInsertionRow.setName(stdData.get(0).getName());
	        	fmtInsertionRow.setStandard(stdData.get(0).getStandard());
	        	fmtInsertionRow.setSection(stdData.get(0).getSection());
	        	if(stdData.get(0).getPrimary_Contact().equals(Constants.SCHOOL_PRIMARY_CONTANCT)){
	            	fmtInsertionRow.setGuardian_name(stdData.get(0).getGuardian1_name());
		        	fmtInsertionRow.setGuardian_phone_no(stdData.get(0).getGuardian1_Phone_No());
			        fmtInsertionRow.setGuardian_email(stdData.get(0).getGuardian1_Email());
	        	}else{
	        		fmtInsertionRow.setGuardian_name(stdData.get(0).getGuardian2_name());
		        	fmtInsertionRow.setGuardian_phone_no(stdData.get(0).getGuardian2_Phone_No());
					fmtInsertionRow.setGuardian_email(stdData.get(0).getGuardian2_Email());
	        	}
	        	String gaurdian_email = null;
	        	if(CommonUtil.isSet(stdData.get(0).getGuardian1_Email())){
	        		gaurdian_email = stdData.get(0).getGuardian1_Email();
	        	}
	        	if(CommonUtil.isSet(stdData.get(0).getGuardian2_Email())){
	        		if(gaurdian_email == null){
	        			gaurdian_email = stdData.get(0).getGuardian2_Email();
	        		}else{
	        			gaurdian_email += ","+ stdData.get(0).getGuardian2_Email();
	        		}
	        	}
	        	if(gaurdian_email.length()<TypeConstants.EMAIL_LENGTH){
	        		fmtInsertionRow.setGuardian_email(gaurdian_email);
	        	}
	        	if(feeReq.getLateFeeApplFlag().equals(Constants.LATE_FEE_APPLICABLE)){
	        		fmtInsertionRow.setOver_due_date(feeReq.getOverDueDate());	
	        	}
	        	fmtInsertionRow.setLate_fee_appl_flag(feeReq.getLateFeeApplFlag());
	        	fmtInsertionRow.setFees(feeReq.getTotalFeeAmt());
	        	fmtInsertionRow.setFee_list("|"+feeReq.getFeeTypeList()+"|");
	        	fmtInsertionRow.setYear_of_admission(stdData.get(0).getYear_of_admission());
	        	fmtInsertionRow.setStatus(Constants.NOT_RAISED_FEE);
	        	fmtInsertionRow.setExpiry_date(feeReq.getExpiryDate());
	        	fmtInsertionRow.setSchool_id(bulkCollect.getInstnId());
	        	fmtInsertionRow.setCreated_at(created_at);
	        	fmtInsertionRow.setCreated_by(created_by);
	        	fmtInsertionRow.setSer_no(uautDAO.getSequenceNum2(Constants.FMT_SEQ));
	        	log.info("fmt data to insert "+fmtInsertionRow.toString());
	        	uautDAO.insertOrUpdateRecordS2(fmtInsertionRow, "I");
	        	log.info("fmt data inserted "+fmtInsertionRow.toString());
	        	log.info("setting FCT status ");
	        	Boolean status = uautDAO.SetFCTTableStatus(Constants.RAISED_FEE,fmtInsertionRow.getSer_no() , feeReq.getSerNoList(), created_at, created_by, "");
	        	if(status) {
	        		feeMasterList.add(fmtInsertionRow);
	        	}
	        	log.info("FCT status set");
			}
			return feeMasterList;
		}
		@Override
		public void process(Object obj, List<?> lst, UautDAO uautDao) {
			log.info("School Bulk Process Collect Pay process");
			@SuppressWarnings("unchecked")

			List<FeeMasterTable> list = (List<FeeMasterTable>) lst;
			SchoolBulkCollectPayDTO bulkDTO = (SchoolBulkCollectPayDTO)obj;
	   	    
    	    Date date = new Date();
    	    long t = date.getTime();
    		java.sql.Date sqldate = new java.sql.Date(t);
    	    String Update_id= bulkDTO.getInstnId()+"__"+bulkDTO.getUser_id();
 
			bulkDTO.setTotalRecords(list.size());
			if(list != null) {
				Iterator <FeeMasterTable> itr = list.iterator();
				while(itr.hasNext()) {
					FeeMasterTable fmt = new FeeMasterTable();
					fmt = itr.next();
					try{
						ProcessPaymentVO payVO = (ProcessPaymentVO) createRequestObj(bulkDTO, fmt);
						log.info("school BulkCollectPayDTO__" + payVO.toString());
						payVO = this.collectPayment(payVO);
						if(payVO.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_9000)) {
							bulkDTO.setSuccessRecords(bulkDTO.getSuccessRecords() + 1);
							uautDao.updateSchoolCollectPayStatus(fmt.getSer_no(), Constants.RAISED_FEE, payVO.getPaymentReference(),sqldate,Update_id,null,payVO.getReference(),payVO.getShortPaymentReference());
							fmt.setPayment_reference(payVO.getPaymentReference());
							fmt.setShort_url(payVO.getShortPaymentReference());
							uautDAO.SetFCTTableStatus(Constants.RAISED_FEE,fmt.getSer_no() , null, sqldate, Update_id, "");
							ArrayList<FeesComponentTable> feeList=(ArrayList<FeesComponentTable>) uautDao.fetchFeesData(fmt.getSer_no(), bulkDTO.getInstnId());
				        	asyncCallerService.sendFeeNotificationInAsync(feeList, fmt,Constants.FEE_REQ_NOTIF_ID);
						}else{
							bulkDTO.setInvalidInvoice(bulkDTO.getInvalidInvoice() + 1);
							uautDao.updateSchoolCollectPayStatus(fmt.getSer_no(), Constants.FAILED_FEE, payVO.getPaymentReference(),sqldate,Update_id,payVO.getResponseMsg(),payVO.getReference(),payVO.getShortPaymentReference());
							uautDAO.SetFCTTableStatus(Constants.FAILED_FEE,fmt.getSer_no() , null, sqldate, Update_id, payVO.getResponseMsg());
						}
					}catch(Exception e) {
						e.printStackTrace();
					}
				}
			}
			bulkDTO.setResponseCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
		}
		
		@Override
		public Object createRequestObj(Object bulkDTO, Object collectPay) {
			log.info("requesting proces");
			SchoolBulkCollectPayDTO bulkDTO1 = (SchoolBulkCollectPayDTO)bulkDTO;
			FeeMasterTable fmt = (FeeMasterTable)collectPay;
			ProcessPaymentVO processVO = new ProcessPaymentVO();
			ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
			ArrayList<PayerDetailsVO> payerList= new ArrayList<PayerDetailsVO>();
			processVO.setPayeeList(payeeList);
			processVO.setPayerList(payerList);
			PayeeDetailsVO payeeDet = new PayeeDetailsVO();
			PayerDetailsVO payerDet = new PayerDetailsVO();
			
			payeeDet.setAddressType("M");
			payeeDet.setAddress(bulkDTO1.getInstnId());
			payeeDet.setAmt(fmt.getFees());
			payeeDet.setNotify(Constants.SCHOOL_NOTIF_ID);
			
			payerDet.setMobileNo(fmt.getGuardian_phone_no());
			payerDet.setAmt(fmt.getFees());
			payerDet.setInstnId("FP");
			payerDet.setEmail(fmt.getGuardian_email());
			payerDet.setConsumerId(fmt.getAdmission_no());
			payerDet.setNotify(Constants.DONT_NOTIFY_PAYER);
			
			processVO.getPayeeList().add(payeeDet);
			processVO.getPayerList().add(payerDet);
			processVO.setMsgType("O");
			processVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
	        processVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
	        //processVO.setUserId(bulkDTO1.getUser_id());
	        processVO.setInstnId(bulkDTO1.getInstnId());
	        //processVO.setToken(bulkDTO1.getToken());
	        processVO.setMobileNum("");
	        processVO.setFmtUserId("");
	        processVO.setTotal(fmt.getFees());
	        processVO.setInvoiceAmt(fmt.getFees());
	        processVO.setNote(fmt.getFee_list());
	        processVO.setAddnlInfo(generateAddnlInfo(fmt,bulkDTO1.getAddnlInfo()));
	        Date exp_date = new Date(fmt.getExpiry_date().getTime());
	        Calendar cal = Calendar.getInstance();
		    cal.setTime(exp_date);
		    cal.set(Calendar.HOUR_OF_DAY, 23);  
	        cal.set(Calendar.MINUTE, 59);  
	        cal.set(Calendar.SECOND, 59); 
	        exp_date = cal.getTime();
	        processVO.setInvoiceUptoDate(new SimpleDateFormat(Constants.DB_DATE_FORMAT).format(exp_date));
			@SuppressWarnings("static-access")
			org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
			String date = (String) DateTime.get((String) Constants.DATE);
			String time = (String) DateTime.get((String) Constants.TIME);
			processVO.setDate(date);
			processVO.setTime(time);
			processVO.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
			processVO.setRRN(CommonUtil.getRRN(processVO.getDate(), processVO.getTime(), processVO.getStan()));
			
			return processVO;
		}
		public ProcessPaymentVO collectPayment(ProcessPaymentVO payVO) throws PortalException {
			log.info("request data__ " + payVO.toString());
			payVO.setTxnType(AATMAConstants.KOLLECT_PAYMENT);
			payVO.setRRN(CommonUtil.getRRN(payVO.getDate(),payVO.getTime(),payVO.getStan()));
			payVO.setCrncy(AATMAConstants.HOME_CRNCY);
			log.info("__"+payVO.toString());
			aatmaRequestsUtil.processPayment(payVO, uautDAO);
	        log.info("request completed__");
	        return payVO;
		}
   
		@SuppressWarnings("unchecked")
		private String generateAddnlInfo(FeeMasterTable fmt, String addnl_info){
			String output_json_string = null;
			JSONObject json = new JSONObject();
			json.put("name",fmt.getName());
			json.put("Adm_no",fmt.getAdmission_no());
			json.put("std",fmt.getStandard());
			json.put("sect",fmt.getSection());
			json.put("G_name",fmt.getGuardian_name());
			json.put("search",fmt.getAdmission_no()+"-"+fmt.getStandard()+"-"+fmt.getSection()+"-"+fmt.getFee_list());
			output_json_string = json.toJSONString();
			return output_json_string;
		} 
		
}

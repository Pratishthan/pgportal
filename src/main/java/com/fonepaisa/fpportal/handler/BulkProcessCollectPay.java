package com.fonepaisa.fpportal.handler;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkCollectPayDTO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.CollectPayTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("bulkProcessCollect")
public class BulkProcessCollectPay implements BulkProcessCSVInterface {
	
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(BulkProcessCollectPay.class.getName());
	
	@Override
	public boolean validate(Object obj) {
		return true;
	}
	@Override
	public List<?> fetch(Object obj, UautDAO uautDAO) throws ParseException {
		String query = "from CollectPayTable as CP where", and="";
		BulkCollectPayDTO bulkCollect = (BulkCollectPayDTO)obj;
		if(bulkCollect.getMobile() != "" && bulkCollect.getMobile() != null) {
			query += and + " CP.payerMobNo = \'" + bulkCollect.getMobile() + "\'";
			and = " and";
		}
		if(bulkCollect.getDueDateLL() != "" && bulkCollect.getDueDateLL() != null) {
			DateFormat df = new SimpleDateFormat(Constants.DB_DATE_FORMAT);
			Timestamp ts = new Timestamp(df.parse(bulkCollect.getDueDateLL()).getTime());
			query += and + " CP.dueDate >= \'" + ts + "\'";
			and = " and";
		}
		if(bulkCollect.getDueDateUL() != "" && bulkCollect.getDueDateUL() != null) {
			DateFormat df = new SimpleDateFormat(Constants.DB_DATE_FORMAT);
			Timestamp ts = new Timestamp(df.parse(bulkCollect.getDueDateUL()).getTime());
			query += and + " CP.dueDate <= \'" + ts + "\'";
			and = " and";
		}
		if(bulkCollect.getAmountLL() >= 0) {
			query += and + " CP.amount >= " + bulkCollect.getAmountLL();
			and = " and";
		}
		if(bulkCollect.getAmountUL() >= 0) {
			query += and + " CP.amount >= " + bulkCollect.getAmountUL();
			and = " and";
		}
		if(bulkCollect.getEmailId() != "" && bulkCollect.getEmailId() != null) {
			query += and + " CP.emailId = \'" + bulkCollect.getEmailId() + "\'";
		}
		//query += and + " CP.userId = \'" + bulkCollect.getUser_id() + "\'";
		query += and + " CP.merchantId = \'" + bulkCollect.getInstnId() + "\'";
		query += and + " CP.status = \'N\'";
		log.info(query);
		@SuppressWarnings("unchecked")
		List<CollectPayTable> lst= (List<CollectPayTable>) uautDAO.runBulkProcessQuery(query);
		return lst;
	}
	@Override
	public void process(Object obj, List<?> lst, UautDAO uautDao) {
		List<CollectPayTable> list = (List<CollectPayTable>) lst;
		BulkCollectPayDTO bulkDTO = (BulkCollectPayDTO)obj;
		Date editedAt  = new Date();
		String updId   = bulkDTO.getInstnId() + "__" + bulkDTO.getUser_id();
		bulkDTO.setTotalRecords(list.size());
		if(list != null) {
			Iterator <CollectPayTable> itr = list.iterator();
			while(itr.hasNext()) {
				CollectPayTable cpt = new CollectPayTable();
				cpt = itr.next();
				try{
					ProcessPaymentVO payVO = (ProcessPaymentVO) createRequestObj(bulkDTO, cpt);
					log.info("BulkCollectPayDTO__" + payVO.toString());
					payVO = this.collectPayment(payVO);
					if(payVO.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_9000)) {
						bulkDTO.setSuccessRecords(bulkDTO.getSuccessRecords() + 1);
						uautDao.updateCollectPayStatus(cpt.getFileSerNum(), "Y", payVO.getPaymentReference(),"",editedAt,updId,cpt.getSerNo());
					}else if(payVO.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_9033)) {
						bulkDTO.setInvalidInvoice(bulkDTO.getInvalidInvoice() + 1);
						uautDao.updateCollectPayStatus(cpt.getFileSerNum(), "F", payVO.getPaymentReference(),payVO.getResponseMsg(),editedAt,updId,cpt.getSerNo());
					}
				}catch(Exception e) {
					e.printStackTrace();
				}
			}
		}
		bulkDTO.setResponseCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Object createRequestObj(Object bulkDTO, Object collectPay) {
		BulkCollectPayDTO bulkDTO1 = (BulkCollectPayDTO)bulkDTO;
		CollectPayTable cpt = (CollectPayTable)collectPay;
		ProcessPaymentVO processVO = new ProcessPaymentVO();
		ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
		ArrayList<PayerDetailsVO> payerList= new ArrayList<PayerDetailsVO>();
		processVO.setPayeeList(payeeList);
		processVO.setPayerList(payerList);
		PayeeDetailsVO payeeDet = new PayeeDetailsVO();
		PayerDetailsVO payerDet = new PayerDetailsVO();
		
		payeeDet.setAddressType("M");
		payeeDet.setAddress(bulkDTO1.getInstnId());
		payeeDet.setAmt(cpt.getAmount());
		
		payerDet.setMobileNo(cpt.getPayerMobNo());
		payerDet.setAmt(cpt.getAmount());
		payerDet.setInstnId("FP");
		payerDet.setEmail(cpt.getEmailId());
		if(cpt.getConsumerReference() != null) {
			payerDet.setConsumerId(cpt.getConsumerReference().toUpperCase());
		}
		if(cpt.getPayerName() != null){
			if(cpt.getPayerName().length()>TypeConstants.USER_ID_LENGTH){
				String payerName = cpt.getPayerName().substring(0, TypeConstants.USER_ID_LENGTH);
				payerDet.setNickName(payerName);
			}else{
				payerDet.setNickName(cpt.getPayerName());
			}
		}
		
		processVO.getPayeeList().add(payeeDet);
		processVO.getPayerList().add(payerDet);
		processVO.setMsgType("O");
		processVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
        processVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
        processVO.setUserId(bulkDTO1.getUser_id());
        processVO.setInstnId(bulkDTO1.getInstnId());
        //processVO.setToken(bulkDTO1.getToken());
        processVO.setMobileNum(cpt.getAgentMobile());
        processVO.setFmtUserId("");
        if(cpt.getRemarks() != null){
        	processVO.setNote(cpt.getRemarks());
        }
        processVO.setTotal(cpt.getAmount());
        processVO.setInvoiceAmt(cpt.getAmount());
        processVO.setReference(cpt.getInvoiceID());
		try {
			JSONParser parser = new JSONParser();
			JSONObject addnlInfo = (JSONObject) parser.parse(bulkDTO1.getAddnlInfo());
			if(cpt.getAddnl_dtl1()!=null && !cpt.getAddnl_dtl1().trim().isEmpty()){
				addnlInfo.put(Constants.ADDNL_DTL_STR+"1", cpt.getAddnl_dtl1());	
			}
			if(cpt.getAddnl_dtl2()!=null && !cpt.getAddnl_dtl2().trim().isEmpty()){
				addnlInfo.put(Constants.ADDNL_DTL_STR+"2", cpt.getAddnl_dtl2());	
			}
			if(cpt.getAddnl_dtl3()!=null && !cpt.getAddnl_dtl3().trim().isEmpty()){
				addnlInfo.put(Constants.ADDNL_DTL_STR+"3", cpt.getAddnl_dtl3());	
			}
			processVO.setAddnlInfo(addnlInfo.toJSONString());	
		} catch (org.json.simple.parser.ParseException e) {
			e.printStackTrace();
			processVO.setAddnlInfo(bulkDTO1.getAddnlInfo());
		}
		if(cpt.getExpiryDate()!=null){
	        Date exp_date = new Date(cpt.getExpiryDate().getTime());
			Calendar cal = Calendar.getInstance();  
			cal.setTime(exp_date);
			cal.set(Calendar.HOUR_OF_DAY, 23); 
			cal.set(Calendar.MINUTE, 59); 
			cal.set(Calendar.SECOND, 59); 
	        exp_date = cal.getTime();
	        processVO.setInvoiceUptoDate(new SimpleDateFormat(Constants.DB_DATE_FORMAT).format(exp_date));
		}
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
}
package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkProcessRequestsDTO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.db.merchleads.BulkTranCreditTable;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.fpportal.handler.ServiceRequestHandler;

@Service("BulkTranCreditProcess")
public class BulkTranCreditProcess implements BulkProcessCSVInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(BulkTranCreditProcess.class.getName());
	
	@Override
	public boolean validate(Object obj) {
		return true;
	}
	@Override
	public List<?> fetch(Object obj, UautDAO uautDAO) throws ParseException {
		BulkProcessRequestsDTO bulkProcReq= (BulkProcessRequestsDTO)obj;
		List<BulkTranCreditTable> result_list = uautDAO.fetchPendBulkTranCreditReq(bulkProcReq.getInstnId(),
				Long.parseLong(bulkProcReq.getSerNo()),Constants.NOT_RAISED_FEE);
		log.info("result list size "+result_list.size());
		return result_list;
	}
	@Override
	public void process(Object obj, List<?> lst, UautDAO uautDao) {
		log.info("bulk funds Tran");
		@SuppressWarnings("unchecked")
		List<BulkTranCreditTable> list = (List<BulkTranCreditTable>) lst;
		BulkProcessRequestsDTO bulkReq = (BulkProcessRequestsDTO)obj;
	    bulkReq.setTotalRecords(list.size());
	    String Update_id = bulkReq.getInstnId()+"__"+bulkReq.getId();
		Date java_date= new java.util.Date();
		java.sql.Date sqldate = new java.sql.Date(java_date.getTime());
	    bulkReq.setSuccessRecords(0);
		if(list != null) {
			Iterator <BulkTranCreditTable> itr = list.iterator();
			while(itr.hasNext()) {
				BulkTranCreditTable btct = itr.next();
				try{
					ProcessPaymentVO payVO = (ProcessPaymentVO) createRequestObj(bulkReq, 
							btct);
					log.info("bulk process tran credit " + payVO.toString());
					payVO = this.collectPayment(payVO);
					if(payVO.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
						bulkReq.setSuccessRecords(bulkReq.getSuccessRecords() + 1);
						uautDao.updateBulkTranCreditReq(btct.getSer_no(),
								Constants.RAISED_FEE, payVO.getPaymentReference(),
								sqldate,Update_id,null,payVO.getReference()
								,payVO.getShortPaymentReference());
					}else{
						bulkReq.setInvalidInvoice(bulkReq.getInvalidInvoice() + 1);
						uautDao.updateBulkTranCreditReq(btct.getSer_no(),
								Constants.FAILED_FEE, 
								payVO.getPaymentReference(),
								sqldate,Update_id,payVO.getResponseMsg(),
								payVO.getReference(),payVO.getShortPaymentReference());
					}
				}catch(Exception e) {
					e.printStackTrace();
				}
			}
		}
		uautDao.updateExcelUploadStatus(Constants.EXCEL_ARCHIVE_STAT_PROCESSED, bulkReq.getInstnId(),
				bulkReq.getSerNo(), bulkReq.getEventId(), bulkReq.getSuccessRecords()
				,bulkReq.getTotalRecords() - bulkReq.getSuccessRecords(), bulkReq.getUserId());
		bulkReq.setResp_code("0000");
		bulkReq.setResp_code(PortalException.getDescription(PortalException.SUCCESSFUL));
	}
	
	@Override
	public Object createRequestObj(Object bulkDTO, Object collectPay) {
		log.info("requesting proces");
		BulkProcessRequestsDTO bulkReq = (BulkProcessRequestsDTO)bulkDTO;
		BulkTranCreditTable btct = (BulkTranCreditTable)collectPay;
		
		ProcessPaymentVO processVO = new ProcessPaymentVO();
		ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
		ArrayList<PayerDetailsVO> payerList= new ArrayList<PayerDetailsVO>();
		processVO.setPayeeList(payeeList);
		processVO.setPayerList(payerList);
		PayeeDetailsVO payeeDet = new PayeeDetailsVO();
		PayerDetailsVO payerDet = new PayerDetailsVO();
		
		payeeDet.setInstnId(bulkReq.getInstnId());
		payeeDet.setAddress(btct.getFarmer_id());
		payeeDet.setAddressType(AATMAConstants.WALLET);
		payeeDet.setAmt(btct.getAmount());
		
		Uaut_Table uaut = uautDAO.getUserDetailsfromFMTUserId(btct.getFarmer_id(), 
				bulkReq.getInstnId());
		if(uaut == null){
			log.info("uaut not found");
		}else{
			log.info("uaut found"+uaut.toString());
			payeeDet.setMobileNo(uaut.getMobile_num());
		}
		
		payerDet.setInstnId(bulkReq.getInstnId());
		payerDet.setAddress(bulkReq.getInstnId());
		payerDet.setAddressType(AATMAConstants.WALLET);
		payerDet.setAmt(btct.getAmount());
		payerDet.setAuthType_1("T");
		payerDet.setAuthDetails_1(bulkReq.getToken());

		processVO.getPayeeList().add(payeeDet);
		processVO.getPayerList().add(payerDet);
		
		
		processVO.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
		processVO.setTxnType(AATMAConstants.DIRECT_FUND);
		
		processVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
        processVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
		@SuppressWarnings("static-access")
		org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
		String date = (String) DateTime.get((String) Constants.DATE);
		String time = (String) DateTime.get((String) Constants.TIME);
		processVO.setDate(date);
		processVO.setTime(time);
		processVO.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
		processVO.setRRN(CommonUtil.getRRN(processVO.getDate(), processVO.getTime(), processVO.getStan()));

        
        //processVO.setUserId(bulkReq.getUser_id());
        processVO.setInstnId(bulkReq.getInstnId());
        //processVO.setToken(bulkReq.getToken());
        processVO.setMobileNum("");
        processVO.setFmtUserId("");
        processVO.setTotal(btct.getAmount());
        processVO.setTransferAmt(btct.getAmount());
        processVO.setNote(btct.getFarmer_id());
        processVO.setReference(System.currentTimeMillis()+CommonUtil.generateRandomString(3));
        
		return processVO;
	}
	public ProcessPaymentVO collectPayment(ProcessPaymentVO payVO) throws PortalException {
		payVO.setCrncy(AATMAConstants.HOME_CRNCY);
		log.info("__"+payVO.toString());
		aatmaRequestsUtil.processPayment(payVO, uautDAO);
        log.info("request completed__ "+payVO);
        return payVO;
	}
}

package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkProcessRequestsDTO;
import com.fonepaisa.fpportal.dto.FundTransferDTO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.handler.ServiceRequestHandler;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.db.merchleads.ExcelArchiveTable;
import com.fonepaisa.portal.dto.process.CashoutRequest;
import com.fonepaisa.portal.exception.PortalException;

@Service("BulkFundsTranReqHandler")
public class BulkFundsTranReqHandler implements BulkProcessCSVInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(BulkFundsTranReqHandler.class.getName());
	
	@Override
	public boolean validate(Object obj) {
		return true;
	}
	@Override
	public List<?> fetch(Object obj, UautDAO uautDAO) throws ParseException {
		try{
			BulkProcessRequestsDTO bulkReq = (BulkProcessRequestsDTO)obj;
			List<ExcelArchiveTable> resLst = uautDAO.fetchExcelArch(bulkReq.getSerNo(), 
					null, bulkReq.getEventId(), bulkReq.getInstnId(), Constants.EXCEL_ARCHIVE_STAT_SUC_INS);
			if(resLst!=null && !resLst.isEmpty()){
				String jsonObj = resLst.get(0).getCsv_values();
				log.info("json fetched"+jsonObj);
				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				//convert json string to object  array
				CashoutRequest[] cashOutData = objectMapper.readValue(jsonObj, CashoutRequest[].class);
				//convert array obj to list
				List<CashoutRequest> lst = Arrays.asList(cashOutData);
				log.info("array list fetched "+lst.toString());
				log.info("array list fetched 1 "+lst.get(0).toString());
				return lst;
			}else{
				return null;
			}
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	@Override
	public void process(Object obj, List<?> lst, UautDAO uautDao) {
		log.info("bulk funds Tran");
		@SuppressWarnings("unchecked")
		List<CashoutRequest> list = (List<CashoutRequest>) lst;
		BulkProcessRequestsDTO bulkReq = (BulkProcessRequestsDTO)obj;
	    bulkReq.setTotalRecords(list.size());
	    bulkReq.setSuccessRecords(0);
	    PropertyUtil prop  = new PropertyUtil();
	    Integer sleep_time = null;
	    try {
	    	sleep_time = Integer.parseInt(prop.getProperyValue("sleep_time"));
	    	log.info(" sleep time fetched "+sleep_time);
		} catch (PortalException e1) {
			e1.printStackTrace();
		}catch(Exception e){
			e.printStackTrace();
		}
	    if(sleep_time == null){
	    	sleep_time = 15000;
	    }
	    log.info(" sleep time being applied  "+sleep_time);
		if(list != null) {
			Iterator <CashoutRequest> itr = list.iterator();
			while(itr.hasNext()) {
				CashoutRequest bau = new CashoutRequest();
				bau = itr.next();
				try{
					FundTransferDTO req = (FundTransferDTO) createRequestObj(bulkReq, bau);
					log.info(" bulk funds Tran" + req.toString());
					req = this.createUser(req);
					if(req.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
						bulkReq.setSuccessRecords(bulkReq.getSuccessRecords() + 1);
					}else{
						log.info("failed due to"+req.toString());
					}
				}catch(Exception e) {
					e.printStackTrace();
				}
				try {
					log.info("Thread going to sleep");
					Thread.sleep(sleep_time);
					log.info("Thread got up from sleep");
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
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
	public Object createRequestObj(Object bulkDTO, Object CashoutRequest) {
		log.info("requesting proces");
		BulkProcessRequestsDTO bulkReq = (BulkProcessRequestsDTO)bulkDTO;
		
		CashoutRequest cashoutReq = (CashoutRequest)CashoutRequest;
		FundTransferDTO fundTranDTO = new  FundTransferDTO();
		
		fundTranDTO.setInstn_id(bulkReq.getInstnId());
		fundTranDTO.setUser_id(bulkReq.getUserId()); 
		fundTranDTO.setFmt_user_id(bulkReq.getFmtUserId());
		fundTranDTO.setDevice_id(bulkReq.getDeviceId());
		fundTranDTO.setToken(bulkReq.getToken());
		
		ArrayList<CashoutRequest> arrList = new ArrayList<CashoutRequest>();
		arrList.add(cashoutReq);
		fundTranDTO.setRequests(arrList);
		
		return fundTranDTO;
	}
	public FundTransferDTO createUser(FundTransferDTO req) throws PortalException {
		try{
			log.info("request data__ " + req.toString());
			req=(FundTransferDTO)serviceRequestHandler.process(MessageConstants.FUND_TRANSFER_PROCESS,req);
	        log.info("request completed__");
	        return req;
        }catch(PortalException e){
        	req.setResp_code(PortalException.getCode(e.getMessage()));
        	req.setResp_msg(PortalException.getDescription(e.getMessage()));
            log.info("funds transfer failed ["+req.getResp_code()+"]["+req.getResp_msg()+"]");
            return req;
        }
	}
	
}

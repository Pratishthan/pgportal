package com.fonepaisa.fpportal.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.GSTInvReportViewList;
import com.fonepaisa.fpportal.dto.GroupedPCETList;
import com.fonepaisa.fpportal.dto.PaymentInquiryDTO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.fpportal.vo.ConfirmPaymentVO;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.MerchantBeneTable;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@EnableAsync
@Service
public class AsyncCallerService {
	@Autowired
	UIService  uiService;
	//to process in background 
	@Async
    public void processBulkReqInAsync(BulkProcessCSVInterface bulkPrInterface,Object bulkCOllect,List<?> lst,UautDAO uautDAO) throws PortalException {
		bulkPrInterface.process(bulkCOllect, lst, uautDAO);
    }
	@Async
    public void sendFeeNotificationInAsync(ArrayList<FeesComponentTable> feeList,FeeMasterTable feeData,String notifId){
		uiService.sendFeeNotification( feeList,feeData,notifId);
    }
	@Async
    public void fetchFeeReqAndSendNotif(String payRef,String merchantId,String notifId){
		uiService.fetchFeeDataAndSendNotif(payRef, merchantId,notifId);
    }
	@Async
    public void applyLateFeeOrUpdateInBG(List<FeeMasterTable> feeList){
		uiService.applyLateFee(feeList);
    }
	@Async
    public void sendBulkMessage(PaymentInquiryDTO request) throws PortalException{
		uiService.sendBulkMessages(request);
    }	
	@Async
    public void sendConsRepNotif(ArrayList<GroupedPCETList> grpdList,Date fromDate,Date endDate,String[] merExclList,String[] merInclList){
		uiService.sendConsRepNotif(grpdList,fromDate,endDate,merExclList,merInclList);
    }
	@Async
    public void notifyOnMBTChange(MerchantBeneTable mbt,String notifId){
		uiService.notifyOnMBTChange(mbt,notifId);
    }
	@Async
    public void generateMerchantInfoHM(){
		uiService.generateMerchantInfoHM();
    }
		@Async
	public void generateGSTInvReportNotif(ArrayList<GSTInvReportViewList> grpdList, String merchant_id, String invoiceDate){
	    if(grpdList == null){
	        /*
	         * merchant front end request to fetch already generated pdf
	         * provide back a link to download the pdf
	         */
	    }else{
	        uiService.generateGSTInvPdf(grpdList, merchant_id, invoiceDate);    
	    }
	    /*
	     * if merchant id present 
	     * request came from user
	     * give a link to download
	     * 
	     * else
	     * request is from a batch process
	     * send the generated invoice pdfs
	     */
	    /*if(merchant_id != null && merchant_id.isEmpty() == false){
	        uiService.sendGSTInvReportNotif(grpdList, merchant_id);
	    }
	    else{
	        
	    }*/
	}
      @Async
      public void sendGSTInvReportNotif(ArrayList<GSTInvReportViewList> grpdList, String merchant_id, String invoiceDate){
          uiService.sendGSTInvReportWrapper(grpdList,merchant_id, invoiceDate);
      }
	@Async
	public void processFundTransfer(ArrayList<PRT> fund_transfer) {
		uiService.processFundTransfer(fund_transfer);
	}
	@Async
    public void sendNotifForPRT(PRT prt,String notif_id){
		uiService.sendNotifForPRT(prt,notif_id);
    }
	@Async
    public void checkBPIPendStatus(HashMap<String, BAM> bamRecs,ArrayList<BPI> bpiRecs){
		uiService.checkBPIPendStatus(bamRecs, bpiRecs);
    }
	@Async
    public void sendToNotifierService(JSONObject  jsonData,
			JSONArray notifCoordinates,String notifId , String ConextId){
		CommonUtil.sendToNotificationServer(jsonData,notifCoordinates,notifId ,ConextId);
    }
	@Async
    public void sendEasyPayNotif(ConfirmPaymentVO confVo,String email,String notifId){
		uiService.sendEasyPayNotif(confVo,email,notifId);
    }

}

package com.fonepaisa.portal.common;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.SIMT;
import com.fonepaisa.portal.db.core.SIRT;
import com.fonepaisa.portal.db.core.SITT;
import com.fonepaisa.portal.dto.common.InquirePaymentRequest;
import com.fonepaisa.portal.dto.inquiry.SITranDetail;
import com.fonepaisa.portal.dto.process.SIExecuteRequestDTO;
import com.fonepaisa.portal.exception.PortalException;

public class StandingInstructionUtil {
    static Logger log = Logger.getLogger(StandingInstructionUtil.class.getName());
    
    public static SIMT fetchSIForToken(PortalSession portalSession,String si_token){
        Query query = portalSession.getCoreSession().createQuery(
                "from SIMT where si_token = :si_token");
        query.setParameter("si_token", si_token);
        @SuppressWarnings("unchecked")
        List<SIMT>  resultList = query.list();
        if (resultList == null || resultList.isEmpty()) {
            return null;
        }
        Iterator<SIMT> itr = resultList.iterator();
        SIMT simtRec = null;
        if (itr.hasNext()) {
            simtRec = itr.next();
        }
        if (simtRec == null) {
            return null;
        }
        return simtRec;
    }
    public static SITT fetchSITranForInvoice(PortalSession portalSession,String invoice_id){
        Query query = portalSession.getCoreSession().createQuery(
                "from SITT where invoice_id = :invoice_id");
        query.setParameter("invoice_id", invoice_id);
        @SuppressWarnings("unchecked")
        List<SITT>  resultList = query.list();
        if (resultList == null || resultList.isEmpty()) {
            return null;
        }
        Iterator<SITT> itr = resultList.iterator();
        SITT sittRec = null;
        if (itr.hasNext()) {
            sittRec = itr.next();
        }
        if (sittRec == null) {
            return null;
        }
        return sittRec;
    }
    /*public static ArrayList<SITranDetail> fetchSITranForToken(PortalSession portalSession, String si_token){
        Query query = portalSession.getCoreSession().createQuery(
                "from SITT where si_token = :si_token order by last_edited_at");
        query.setParameter("si_token", si_token);
        @SuppressWarnings("unchecked")
        List<SITT> resultList = query.list();
        if(resultList == null || resultList.isEmpty()){
            return null;
        }
        Iterator<SITT> itr = resultList.iterator();
        ArrayList<SITranDetail> siTranDetailArray = new ArrayList<SITranDetail>();
        while(itr.hasNext()){
            SITT siTmpRec = itr.next();
            SITranDetail siTranDetail = new SITranDetail();
            
            siTranDetail.setStatus(siTmpRec.getStatus_flg());
            siTranDetail.setInvoice_id(siTmpRec.getInvoice_id());
            siTranDetail.setPayment_date(siTmpRec.getPayment_date());
            siTranDetail.setPayment_reference(siTmpRec.getPayment_reference());
            siTranDetail.setAmount(siTmpRec.getAmount());
            
            siTranDetailArray.add(siTranDetail);
        }
        return (ArrayList<SITranDetail>) siTranDetailArray;
    }*/
    public static void processSIExecuteRequest(PortalSession portalSession, SIExecuteRequestDTO siRec,
            SITT sitt, Character status) throws PortalException{
        SITT sittRec =  new SITT();
        if(status.equals(Constants.INSERT)){
            sittRec.setSession_id(String.valueOf(DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, Constants.SI_SUFFIX_SEQ)));
            sittRec.setSi_token(siRec.getSi_token());
            sittRec.setTxn_type(Constants.SI_EXECUTE_STR);
            sittRec.setInvoice_id(siRec.getInvoice_id());
            sittRec.setAmount(siRec.getAmount());
            sittRec.setCreatedBy(siRec.getMerchant_id());
            sittRec.setCreatedAt(Calendar.getInstance().getTime());
            
            sittRec.setAddnl_info(DBUtil.createMessageBlob(portalSession, siRec.getAddnl_info()));
            sittRec.setNote(siRec.getNote());
            sittRec.setPayment_reference(siRec.getPayment_reference());
            sittRec.setPayment_date(siRec.getPayment_date());
            sittRec.setPayment_method(siRec.getPayment_type());
            sittRec.setTxn_id(siRec.getTxn_id());
            sittRec.setMod_count(0);
            
            sittRec.setLastEditedBy(siRec.getMerchant_id());
            sittRec.setLastEditedAt(Calendar.getInstance().getTime());
        }else{
            sittRec = sitt;
            sittRec.setMod_count(sitt.getMod_count()+1);
            sittRec.setLastEditedBy(siRec.getMerchant_id());
            sittRec.setLastEditedAt(Calendar.getInstance().getTime());
            
        }
        if(sitt !=null && CommonUtil.isSet(sitt.getTxn_type()) && sitt.getTxn_type().equalsIgnoreCase(Constants.SI_REFUND_REQUEST_STR)){
            sittRec.setStatus_flg(Constants.REVERSED);
        }else if(siRec.getStatus().equalsIgnoreCase(Constants.SUCCESS)){
            sittRec.setStatus_flg(Constants.COMPLETED_SUCCESSFULLY);
        }else if(siRec.getStatus().equalsIgnoreCase(Constants.FAILED)){
            sittRec.setStatus_flg(Constants.PAYMENT_FAILED);
        }else {
            sittRec.setStatus_flg(Constants.INITIATED);    
        }
        
        try {
            if(status.equals(Constants.INSERT)){
                DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,sittRec,Constants.INSERT);
            }else{
                DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,sittRec,Constants.MODIFY);
            }
        }
        catch (PortalException e){
            siRec.setResp_code(PortalException.getCode(PortalException.PROCESS_FAILED));
            siRec.setResp_msg(PortalException.getDescription(PortalException.PROCESS_FAILED));
            throw e;
        }
        log.info("SI Execute Record Inserted/Updated Success");
        return;
    }
    
    public static void insertSIRefundRequest(PortalSession portalSession, SIExecuteRequestDTO siRec) throws PortalException{
        SIRT sirtRec = new SIRT();
        sirtRec.setRev_payment_reference(siRec.getPayment_rev_reference());
        sirtRec.setPayment_reference(siRec.getPayment_reference());
        sirtRec.setSi_token(siRec.getSi_token());
        sirtRec.setInvoice_id(siRec.getInvoice_id());
        sirtRec.setRev_reference(siRec.getReq_id());
        sirtRec.setAmount(siRec.getAmount());
        sirtRec.setRev_amount(siRec.getRevd_amt());
        sirtRec.setNote(siRec.getNote());
        sirtRec.setMod_count(0);
        sirtRec.setCreatedBy(siRec.getMerchant_id());
        sirtRec.setCreatedAt(Calendar.getInstance().getTime());
        sirtRec.setLastEditedBy(siRec.getMerchant_id());
        sirtRec.setLastEditedAt(Calendar.getInstance().getTime());
        
        try {
            DBUtil.processRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,sirtRec,Constants.INSERT);
        }
        catch (PortalException e){
            siRec.setResp_code(PortalException.getCode(PortalException.PROCESS_FAILED));
            siRec.setResp_msg(PortalException.getDescription(PortalException.PROCESS_FAILED));
            throw e;
        }
        log.info("SI Refund Record Inserted Success");
        return;
    }
    
    public static void commonValidations(SIExecuteRequestDTO siReq) throws PortalException {
        if(!CommonUtil.isSet((siReq.getId()).trim())){
            throw new PortalException(PortalException.ID_MANDATORY);
        }
        if(CommonUtil.regexValidation(siReq.getId(),Constants.INVALID_ALPHA_NUMERIC)){
            throw new PortalException(PortalException.ID_INVALID);
        }
        if(!CommonUtil.isSet((siReq.getMerchant_id()).trim())){
            throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
        }
        if(CommonUtil.regexValidation(siReq.getMerchant_id(),Constants.INVALID_ALPHA_NUMERIC)){
            throw new PortalException(PortalException.MERCHANT_ID_INVALID);
        }
        if(siReq.getAmount()==null || siReq.getAmount().isNaN()){
            throw new PortalException(PortalException.AMOUNT_MANDATORY);
        }
        if(CommonUtil.isInvalidPositiveAmount(siReq.getAmount())){
            throw new PortalException(PortalException.INVALID_TOTAL_AMOUNT);
        }
    }
    public static void validateSizes(SIExecuteRequestDTO siReq) throws PortalException {
        if (siReq.getId().length() > SizeConstants.ID_SIZE) {
            throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
        }
        if (siReq.getInvoice_id().length() > SizeConstants.INVOICE_SIZE) {
            throw new PortalException(PortalException.INVALID_INVOICE);
        }
        if (siReq.getMerchant_id().length() > SizeConstants.MERCHANT_SIZE) {
            throw new PortalException(PortalException.MERCHANT_ID_INVALID);
        }
        if (siReq.getSign().length() > SizeConstants.SIGN_SIZE) {
            throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
        }
        if (siReq.getNote().length() > SizeConstants.NOTE_SIZE) {
            throw new PortalException(PortalException.INVALID_NOTE);
        }
        if (siReq.getAddnl_info() != null
                && siReq.getAddnl_info().length() > SizeConstants.ADDITIONAL_DETAIL_SIZE) {
            throw new PortalException(
                    PortalException.INVALID_ADDNL_INFO);
        }
        return;

    }
    public static ArrayList<SITranDetail> mapSITranDetail(ArrayList<?> requestObj){
        int length = requestObj.size();
        ArrayList<SITranDetail> siTranDetailArray = new ArrayList<SITranDetail>();
        
        for(int i = 0; i<length; i++){
            SITranDetail siTranDetail = new SITranDetail();
            InquirePaymentRequest inquirePayReq = (InquirePaymentRequest) requestObj.get(i);
            siTranDetail.setPayment_reference(inquirePayReq.getPayment_reference());
            siTranDetail.setAmount(inquirePayReq.getInvoice_amt());
            siTranDetail.setInvoice_id(inquirePayReq.getInvoice_id());
            siTranDetail.setPayment_date(inquirePayReq.getPayment_date());
            
            if(inquirePayReq.getSub_status().equals(Constants.SI_PAY_INITIATED)){
                siTranDetail.setStatus(Constants.INITIATED);
            }else if(inquirePayReq.getSub_status().equals(Constants.SI_PAY_COMPLETED)){
                siTranDetail.setStatus(Constants.COMPLETED_SUCCESSFULLY);
            }else if(inquirePayReq.getSub_status().equals(Constants.FAILED)){
                siTranDetail.setStatus(Constants.PAYMENT_FAILED);
            }else if(inquirePayReq.getSub_status().equals(Constants.SI_PAY_REVERSED)){
                siTranDetail.setStatus(Constants.REVERSED);
            }else if(inquirePayReq.getSub_status().equals(Constants.SI_PAY_PARTIAL_REVERSED)){
                siTranDetail.setStatus(Constants.PARTIAL_REVERSED);
            }else if(inquirePayReq.getSub_status().equals(Constants.SI_PAY_EXPIRED)){
                siTranDetail.setStatus(Constants.EXPIRED);
            }
            
            siTranDetailArray.add(siTranDetail);
        }
        return siTranDetailArray;
    }
    
    public static boolean isValidDate(String inputDate) throws PortalException{
        try{
            String[] inputDateArray = inputDate.split("-");
            Integer year = Integer.parseInt(inputDateArray[2]);
            Integer month = Integer.parseInt(inputDateArray[1]);
            Integer day = Integer.parseInt(inputDateArray[0]);
            
            if(year<2000 || year >2099 || month ==0 || month >12){
                return false;
            }
            Integer[] monthLength = { 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31 };
            if(year%400 == 0 || (year % 100 != 0 && year % 4 == 0)){
                monthLength[1] = 29;
            }
            return (day>0 && day<= monthLength[month-1]);
        }catch(Exception e){
            throw new PortalException(PortalException.INVALID_DATE_FORMAT);
        }
    }
}

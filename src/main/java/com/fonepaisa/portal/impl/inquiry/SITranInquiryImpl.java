package com.fonepaisa.portal.impl.inquiry;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.StandingInstructionUtil;
import com.fonepaisa.portal.db.core.SIMT;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantsList;
import com.fonepaisa.portal.dto.inquiry.MerchantsListDTO;
import com.fonepaisa.portal.dto.inquiry.SITranDetail;
import com.fonepaisa.portal.dto.inquiry.SITranInquiryDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class SITranInquiryImpl extends InquiryImpl implements InquiryRequestInterface  {
    static Logger log = Logger.getLogger(SITranInquiryImpl.class.getName());
    
    @Autowired
    PaymentInquiryUtil paymentInquiryUtil;
    
    boolean aggregatorView;
    
    @Override
    public String getType() {
        return InquireConstants.SI_REQUEST_INQUIRE;
    }
    @Override
    public String getHash(PortalSession portalSession, InquiryRequestDTO inquireDto) throws PortalException {
        SITranInquiryDTO siTranDTO = (SITranInquiryDTO) inquireDto;
        String hashInput="";
        hashInput+=siTranDTO.getId()+Constants.HASH_DELIMITER;
        hashInput+=siTranDTO.getMerchant_id()+Constants.HASHDELIMITER;
        hashInput+=siTranDTO.getInvoice_id()+Constants.HASHDELIMITER;
        hashInput+=siTranDTO.getSi_token()+Constants.HASHDELIMITER;
        return hashInput;
    }
    @Override
    public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
        SITranInquiryDTO siTranDTO = (SITranInquiryDTO) ioMsg;
        if(!CommonUtil.isSet((siTranDTO.getId()).trim())){
            throw new PortalException(PortalException.ID_MANDATORY);
        }
        if(CommonUtil.regexValidation(siTranDTO.getId(),Constants.INVALID_ALPHA_NUMERIC)){
            throw new PortalException(PortalException.ID_INVALID);
        }
        if(!CommonUtil.isSet((siTranDTO.getMerchant_id()).trim())){
            throw new PortalException(PortalException.MERCHANT_ID_MANDATORY);
        }
        if(CommonUtil.regexValidation(siTranDTO.getMerchant_id(),Constants.INVALID_ALPHA_NUMERIC)){
            throw new PortalException(PortalException.MERCHANT_ID_INVALID);
        }
        if(!CommonUtil.isSet((siTranDTO.getSign()).trim())){
            throw new PortalException(PortalException.INVALID_SIGN);
        }
		if (siTranDTO.getFrom_date() != null && (siTranDTO.getFrom_date().trim().isEmpty() ==false )){
			Date from_date= CommonUtil.validateDateFormat(siTranDTO.getFrom_date(),Constants.DB_DATE_FORMAT,PortalException.START_DATE_FORMAT_IS_INVALID);
			siTranDTO.setFrom_date_id(CommonUtil.getPayRefDateFormat(from_date)+Constants.PAY_REF_RANGE_START_STRING);
		}
	
		if (siTranDTO.getTo_date() != null && (siTranDTO.getTo_date().trim().isEmpty() ==false )){
			Date to_date=  CommonUtil.validateDateFormat(siTranDTO.getTo_date(),Constants.DB_DATE_FORMAT,PortalException.END_DATE_FORMAT_IS_INVALID);
			siTranDTO.setTo_date_id(CommonUtil.getPayRefDateFormat(to_date)+Constants.PAY_REF_RANGE_END_STRING);
		}
    }

    @Override
    public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
        SITranInquiryDTO inquiryRequest = (SITranInquiryDTO) ioMsg;
        
        SIMT simtRec = StandingInstructionUtil.fetchSIForToken(portalSession, inquiryRequest.getSi_token());
        if(simtRec != null){
            inquiryRequest.setActive_flg(simtRec.getStatus_flg());
        }
        try{
            inquiryRequest.setInstn_id(inquiryRequest.getMerchant_id());
            if(!CommonUtil.isSet(inquiryRequest.getFrom_date())){
                inquiryRequest.setFrom_date("2001-01-01 00:00:00");
            }
            if(!CommonUtil.isSet(inquiryRequest.getTo_date())){
                inquiryRequest.setTo_date("2099-01-01 00:00:00");
            }
            /*String addnl_info = "";
            if(CommonUtil.isSet(inquiryRequest.getSi_token())){
                addnl_info = ".*"+Constants.SI_VALUE+".*"+inquiryRequest.getSi_token()+".*";
                inquiryRequest.setSearch(addnl_info);
            }*/
            aggregatorView = false;
            if(CommonUtil.isSet(inquiryRequest.getId())){
                if(MerchantUtil.isMerchantAggregator(portalSession, inquiryRequest.getId())){
                    aggregatorView = true;
                }else if(PropertyImpl.isOperations(portalSession, inquiryRequest.getId()) == false){
                    inquiryRequest.setMerchant_id(inquiryRequest.getId());
                }
            }
            
            /*do{ 
                inquiryRequest.setSiTranDetail(null);
                paymentInquiryUtil.inquireAllSITran(portalSession,inquiryRequest,aggregatorView);
                ArrayList<SITranDetail> resultSiTranDetail = (ArrayList<SITranDetail>) StandingInstructionUtil.mapSITranDetail(inquiryRequest.fetchResultSet());
                siTranDetail.addAll(resultSiTranDetail);
                
            }while(inquiryRequest.getMore_exists().equalsIgnoreCase(Constants.YES));*/
            
            inquiryRequest.setSiTranDetail(null);
            paymentInquiryUtil.inquireAllSITran(portalSession,inquiryRequest,aggregatorView);
            log.debug(inquiryRequest.getSiTranDetail().toString());
            log.debug(inquiryRequest.toString());
           
        }catch (Exception e) {
            log.error(LoggerUtil.getStackTrace(e, portalSession));
            throw new PortalException(PortalException.SYSTEM_ERROR);
        }
        /*}else{
            inquiryRequest.setError(PortalException.getCode(PortalException.SI_FOR_THIS_TOKEN_NOT_EXISTS));
            inquiryRequest.setError_msg(PortalException.getDescription(PortalException.SI_FOR_THIS_TOKEN_NOT_EXISTS));
        }*/
    }

    @Override
    public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
        SITranInquiryDTO siTranDTO = (SITranInquiryDTO) ioMsg;
        return siTranDTO.getSiTranDetail();
    }
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(SITranDetail.class);
		metaVo.setMessageClass(SITranInquiryDTO.class);
		metaVo.setResultSetField("siTranDetail");
		return metaVo;
	}

}

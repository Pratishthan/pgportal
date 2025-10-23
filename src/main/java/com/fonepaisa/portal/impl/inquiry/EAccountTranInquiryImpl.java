package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.vo.GetTranInqVO;
import com.fonepaisa.portal.aatma.vo.TranInfoVO;
import com.fonepaisa.portal.common.BAMUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.AccountTranInqDTO;
import com.fonepaisa.portal.dto.inquiry.EAccountTranInq;
import com.fonepaisa.portal.dto.inquiry.EAccountTranInquiryDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class EAccountTranInquiryImpl extends InquiryImpl implements InquiryRequestInterface{
	static Logger log = Logger.getLogger(EAccountTranInquiryImpl.class.getName());

	@Override
	public String getType() {
		return InquireConstants.EACCOUNT_FUNDS_TRAN_INQUIRY;
	}
	@Override
	public String getHash(PortalSession portalSession,
			InquiryRequestDTO inquireDto) throws PortalException {
		EAccountTranInquiryDTO request = (EAccountTranInquiryDTO)inquireDto;
		request.postConstruct();
		return request.getId()+Constants.HASH_DELIMITER+request.getMerchant_id()
				+Constants.HASH_DELIMITER+request.getE_account_id()+Constants.HASH_DELIMITER
				+request.getFrom_date()+Constants.HASH_DELIMITER+request.getTo_date()
				+Constants.HASH_DELIMITER+request.getOrig_tran_ref()+Constants.HASH_DELIMITER;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		EAccountTranInquiryDTO request = (EAccountTranInquiryDTO)ioMsg;
		if(!CommonUtil.isSet(request.getInstn_id())) {
			CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.MERCHANT_ID_INVALID);
			request.setInstn_id(request.getMerchant_id());
		}
		CommonUtil.commonValidation(portalSession,request);
		
		if(MerchantUtil.fetchInstitution(portalSession,request.getMerchant_id())==null) {
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		if(MerchantUtil.fetchInstitution(portalSession,request.getId())==null) {
			throw new PortalException(PortalException.ID_INVALID);
		}
		CommonUtil.validateMandatoryInput(request.getE_account_id(),TypeConstants.ACCOUNT_ID_LENGTH, PortalException.INVALID_E_ACCOUNT_ID);
		
		if(WalletUtil.validateEAccountId(portalSession,request.getMerchant_id(),request.getE_account_id())) {
			   throw new PortalException(PortalException.INVALID_E_ACCOUNT_ID);
		}
		if(CommonUtil.isSet(request.getOrig_tran_ref().trim())) {
			request.setFrom_date("");
			request.setTo_date("");
		}else {
		Date fromDate=CommonUtil.validateDateFormat(request.getFrom_date(), Constants.DATE_REQ_FORMAT, 
				PortalException.FROM_DATE_INVALID);
		Date endDate=CommonUtil.validateDateFormat(request.getTo_date(), Constants.DATE_REQ_FORMAT, 
				PortalException.TO_DATE_INVALID);
		if(CommonUtil.isSet(request.getFrom_date()) && CommonUtil.isSet(request.getTo_date())) {
			if (endDate.compareTo(fromDate) < 0) {
				throw new PortalException(PortalException.INVALID_DATE_RANGE);
			}
		}
	  }
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		EAccountTranInquiryDTO request = (EAccountTranInquiryDTO)ioMsg;
		GetTranInqVO getTranInqVo = new GetTranInqVO();
		try {
			getTranInqVo = WalletUtil.getTranInq(portalSession, request.getE_account_id(), null, request.getMerchant_id(),
					request.getFrom_date(), request.getTo_date(),request.getOrig_tran_ref(), null,null);
			if(getTranInqVo.getTran_list()!=null && !getTranInqVo.getTran_list().isEmpty()) {
				ArrayList<EAccountTranInq> tranList =new ArrayList<EAccountTranInq>();
			for(TranInfoVO record : getTranInqVo.getTran_list()) {
				EAccountTranInq tran = new EAccountTranInq();
				tran.setDr_cr_ind(record.getCr_dr_ind());
				tran.setPart_tran_id(record.getPart_tran_id());
				tran.setRemarks(record.getRemarks());
				tran.setTran_date(record.getTran_date());
				tran.setTran_id(record.getTran_id());
				tran.setTran_amt(record.getTran_amt().doubleValue());
				tranList.add(tran);
			}
			request.setTran_list(tranList);
			}else {
				throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
			}
		}catch(PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			if(e.getMessage().equals(PortalException.INVALID_WALLET_FMT_ID)) {
				throw new PortalException(PortalException.INVALID_INSTN_ID);
			}else {
				throw e;
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
	}

	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		EAccountTranInquiryDTO request = (EAccountTranInquiryDTO)ioMsg;
		return request.getTran_list();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(EAccountTranInq.class);
		metaVo.setMessageClass(EAccountTranInquiryDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
		}

}

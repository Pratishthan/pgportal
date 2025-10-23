package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.Date;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;
import com.fonepaisa.portal.aatma.vo.GetTranInqVO;
import com.fonepaisa.portal.aatma.vo.TranInfoVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.AccountTranInqDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class FundsTransferAcctStatement extends InquiryImpl implements InquiryRequestInterface{
	static Logger log = Logger.getLogger(FundsTransferAcctStatement.class.getName());

	@Override
	public String getType() {
		return InquireConstants.FUNDS_TRANSFER_ACCT_STATEMENT;
	}
	
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		AccountTranInqDTO request = (AccountTranInqDTO)ioMsg;
		if(request.getReq_type().equalsIgnoreCase(FrameWorkConstants.SIGNATURE_BASED)) {
			CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.MERCHANT_ID_INVALID);
			request.setInstn_id(request.getMerchant_id());
		}
		CommonUtil.commonValidation(portalSession, request);
		Date fromDate=CommonUtil.validateNonMandatoryDateFormat(request.getStart_date(), Constants.DATE_TIME_FORMAT, 
				PortalException.FROM_DATE_INVALID);
		Date endDate=CommonUtil.validateNonMandatoryDateFormat(request.getEnd_date(), Constants.DATE_TIME_FORMAT, 
				PortalException.FROM_DATE_INVALID);
		if(CommonUtil.isSet(request.getStart_date()) && CommonUtil.isSet(request.getEnd_date())) {
			if (endDate.compareTo(fromDate) < 0) {
				throw new PortalException(PortalException.INVALID_DATE_RANGE);
			}
		}
		if((CommonUtil.isSet(request.getTran_id())&&!CommonUtil.isSet(request.getTran_date()))||(!CommonUtil.
				isSet(request.getTran_id())&&CommonUtil.isSet(request.getTran_date()))) {
			throw new PortalException(PortalException.TRAN_ID_OR_DATE_IS_MANDATORY);
		}else {
			CommonUtil.validateNonMandatoryDateFormat(request.getTran_date(), Constants.DATE_TIME_FORMAT, PortalException.
					INVALID_TRAN_DATE);
		}
		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
		
	}

	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		AccountTranInqDTO request= (AccountTranInqDTO)ioMsg;	
		String acctsPayableMerchId = PropertyImpl.fetchAccountsPayableMerchant(portalSession);

		GetTranInqVO getTranInqVo = new GetTranInqVO();
		try {
			getTranInqVo = WalletUtil.getTranInq(portalSession, request.getMerchant_id(), null, acctsPayableMerchId,
					request.getStart_date(), request.getEnd_date(),null, request.getLast_index(),InquireConstants.MAX_RECORDS_FETCH);
			request.setAvail_bal(getTranInqVo.getAvail_bal());
			request.setDr_cr_ind(getTranInqVo.getDr_cr_ind());
			request.setLast_index(getTranInqVo.getLast_index());
			request.setMore_exists(getTranInqVo.getMore_exists());
			if(getTranInqVo.getTran_list()!=null && !getTranInqVo.getTran_list().isEmpty()) {
				request.setTran_list(getTranInqVo.getTran_list());
			}else if(CommonUtil.isSet(request.getLast_index())) {
				return;
			}else {
				throw new PortalException(PortalException.NO_ENTRIES_FOR_DATE_RANGE);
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
		AccountTranInqDTO request= (AccountTranInqDTO)ioMsg;	
		return request.getTran_list();
	}

	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(TranInfoVO.class);
		metaVo.setMessageClass(AccountTranInqDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}

}

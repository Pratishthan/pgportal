package com.fonepaisa.portal.impl.inquiry;

import java.math.BigDecimal;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.GetTranInqVO;
import com.fonepaisa.portal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.portal.aatma.vo.TranInfoVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.db.core.PartyMaster;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.PartyAccountDetailsInqDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class PartyAccountDetailsInqImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(PartyAccountDetailsInqImpl.class.getName());
	@Autowired
	AATMAUtil aatmaUtil;
	@Override
	public String getType() {
		return InquireConstants.PARTY_ACCOUNT_DETAILS;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		PartyAccountDetailsInqDTO request = (PartyAccountDetailsInqDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request,request.getMerchant_id()));
		
		PartyMaster pym = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getMerchant_id());
		if(pym==null) {
			throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
		}else {
			log.debug("pym "+CommonUtil.createJsonStrFromObj(pym));
			if(pym.getParty_instn_id().equals(pym.getReln_merchant_id())) {
				if (CommonUtil.isSet(request.getParty_instn_id())){
					PartyMaster subPym = PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getParty_instn_id());
					if(subPym==null) {
						throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
					}
					log.debug("subpym "+CommonUtil.createJsonStrFromObj(subPym));
					if(subPym.getParty_instn_id().equals(subPym.getReln_merchant_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_INSTN_ID);
					}
					if(CommonUtil.isSet(request.getParty_id()) && request.getParty_id().equals(subPym.getParty_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}else {
						request.setParty_id(subPym.getParty_id());
					}
					if(CommonUtil.isSet(request.getParty_code()) && request.getParty_code().equals(subPym.getExt_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}else {
						request.setParty_code(subPym.getExt_id());
					}
				}else if(CommonUtil.isSet(request.getParty_id())) {
					PartyMaster subPym = PartyMasterUtil.fetchPartyDetailsOnPartyId(portalSession, request.getParty_id());
					if(subPym==null) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}
					if(subPym.getParty_instn_id().equals(subPym.getReln_merchant_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}
					if(CommonUtil.isSet(request.getParty_instn_id()) && request.getParty_instn_id().equals(subPym.getParty_instn_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}else {
						request.setParty_instn_id(subPym.getParty_instn_id());
					}
					if(CommonUtil.isSet(request.getParty_code()) && request.getParty_code().equals(subPym.getExt_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}else {
						request.setParty_code(subPym.getExt_id());
					}
				}else if(CommonUtil.isSet(request.getParty_code())) {
					PartyMaster subPym = PartyMasterUtil.fetchPartyDetailsOnRelnInstnandExtID(portalSession, request.getMerchant_id(),
							request.getParty_code());
					if(subPym==null) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}
					if(subPym.getParty_instn_id().equals(subPym.getReln_merchant_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_CODE);
					}
					if(CommonUtil.isSet(request.getParty_instn_id()) && request.getParty_instn_id().equals(subPym.getParty_instn_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}else {
						request.setParty_instn_id(subPym.getParty_instn_id());
					}
					if(CommonUtil.isSet(request.getParty_id()) && request.getParty_id().equals(subPym.getParty_id())) {
						throw new PortalException(PortalException.INVALID_PARTY_ID);
					}else {
						request.setParty_id(subPym.getParty_id());
					}
				}else {
					throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
				}
			}else {
				request.setParty_instn_id(pym.getParty_instn_id());
				request.setParty_id(pym.getParty_id());
				request.setParty_code(pym.getExt_id());
				request.setMerchant_id(pym.getReln_merchant_id());
			}
		}
		if(!InvoiceUtil.validateIfUserAllowedForThisAccess(portalSession, request, 
				request.getParty_instn_id(), request.getParty_id(), null)) {
			throw new PortalException(PortalException.USER_NOT_ALLOWED_FOR_THIS_ACTION);
		}
		
		CommonUtil.validateNonMandatoryDateFormat(request.getFrom_date(), Constants.DATE_TIME_FORMAT,PortalException.FROM_DATE_INVALID);
		CommonUtil.validateNonMandatoryDateFormat(request.getEnd_date(), Constants.DATE_TIME_FORMAT,PortalException.END_DATE_INVALID);
		 
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		PartyAccountDetailsInqDTO request = (PartyAccountDetailsInqDTO)ioMsg;
		if(CommonUtil.isSet(request.getOnly_wallet_balance()) && request.getOnly_wallet_balance().equals(Constants.YES)){
			GetWalletDetailVO getWalletDetailVo = WalletUtil.getWalletBal(portalSession, request.getParty_instn_id(), null,
					request.getMerchant_id());
			request.setAvail_bal(getWalletDetailVo.getAvail_bal());
			request.setDr_cr_ind(getWalletDetailVo.getDr_cr_ind());
			return;
		}else {	
			GetTranInqVO getTranInqVo = WalletUtil.getTranInq(portalSession, request.getParty_instn_id(), null, request.getMerchant_id(),
					request.getFrom_date(), request.getEnd_date(),null, request.getLast_index(),InquireConstants.MAX_RECORDS_FETCH);
			request.setAvail_bal(getTranInqVo.getAvail_bal());
			request.setDr_cr_ind(getTranInqVo.getDr_cr_ind());
			request.setLast_index(getTranInqVo.getLast_index());
			request.setMore_exists(getTranInqVo.getMore_exists());
			if(getTranInqVo.getTran_list()!=null && !getTranInqVo.getTran_list().isEmpty()) {
				request.setRequests(getTranInqVo.getTran_list());
			}else if(CommonUtil.isSet(request.getLast_index())) {
				return;
			}else {
				throw new PortalException(PortalException.NO_ENTRIES_FOR_DATE_RANGE);
			}
		}
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		PartyAccountDetailsInqDTO request = (PartyAccountDetailsInqDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(TranInfoVO.class);
		metaVo.setMessageClass(PartyAccountDetailsInqDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
	
	
}

package com.fonepaisa.portal.impl.inquiry.invoice;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.invoice.InvoiceTableUtil;
import com.fonepaisa.portal.common.invoice.InvoiceUtil;
import com.fonepaisa.portal.common.invoice.PartyMasterUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.InvoiceTableData;
import com.fonepaisa.portal.dto.inquiry.InvoiceListDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class InvoiceListImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(InvoiceListImpl.class.getName());
	//Status constants which map to more than one internal invoice status - to be used in API call
	public static final String ALL       = "all";
	public static final String UNPAID    = "unpaid";
	public static final String PAID 	= "paid";
	
	//Status constants corresponding to individual invoice status - to be used in API call
	public static final String COMPLETED = "completed";
	public static final String CANCELLED = "cancelled";
	public static final String APPROVED  = "approved";
	public static final String PARTIALLY_PAID   = "partially_paid";
	public static final String PENDING_APPROVAL = "pending_approval";
	public static final String REJECTED  = "rejected";
	public static final String INITIATED  = "initiated";
	public static final String FORCE_CLOSED = "force_closed";
	
	//Constants for internal status mapping
	public static final String ALL_STATUSES     = "";
	public static final String UNPAID_STATUSES  = "A,P";
	public static final String PAID_STATUSES  = "C,F";
	
	public static final String COMPLETED_STATUSES = "C";
	public static final String CANCELLED_STATUSES = "X";
	public static final String APPROVED_STATUSES  = "A";
	public static final String PARTIALLY_PAID_STATUSES   = "P";
	public static final String PENDING_APPROVAL_STATUSES = "I";
	public static final String REJECTED_STATUSES  = "R";
	public static final String INITIATED_STATUSES  = "I";
	public static final String FORCE_CLOSED_STATUSES  = "F";
	
	@Override
	public String getType() {
		return InquireConstants.INVOICE;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InvoiceListDTO request = (InvoiceListDTO) ioMsg;
		CommonUtil.commonValidation(portalSession, request);

		if (!CommonUtil.isSet(request.getInv_state())) {
			request.setInv_state(ALL);
		} else {
			fetchStatusListOnInvState(request.getInv_state());
		}

		Date fromDate = CommonUtil.validateNonMandatoryDateFormat(request.getInv_from_date(),
				Constants.DATE_TIME_FORMAT, PortalException.FROM_DATE_INVALID);
		Date endDate = CommonUtil.validateNonMandatoryDateFormat(request.getInv_end_date(), Constants.DATE_TIME_FORMAT,
				PortalException.INVALID_END_DATE);
		if (CommonUtil.isSet(request.getInv_from_date()) && CommonUtil.isSet(request.getInv_end_date())
				&& endDate.compareTo(fromDate) < 0) {
			throw new PortalException(PortalException.FROM_DATE_GREATER_THAN_TO_DATE);
		}

		JSONObject json = InvoiceUtil.validateReqInstnAndAgentDetails(portalSession, request,
				request.getSeller_instn_id(), request.getBuyer_instn_id(), request.getAgent_id());

		if (!CommonUtil.isSet(request.getBuyer_instn_id())) {
			request.setBuyer_instn_id((String) json.get(InvoiceConstants.BUYER_INSTN_ID));
		}
		if (!CommonUtil.isSet(request.getSeller_instn_id())) {
			request.setSeller_instn_id((String) json.get(InvoiceConstants.SELLER_INSTN_ID));
		}

		if (!CommonUtil.isSet(request.getBuyer_instn_id()) && !CommonUtil.isSet(request.getAgent_id())
				&& !CommonUtil.isSet(request.getInv_id()) && !CommonUtil.isSet(request.getInv_ref())) {
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}

		/*PartyMaster reqPartyMasterData =  PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, request.getInstn_id());
		if(reqPartyMasterData == null) {
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		
		if(reqPartyMasterData.getParty_instn_id().equals(reqPartyMasterData.getReln_merchant_id())) {
			if(reqPartyMasterData.getReln_code().equals(InvoiceConstants.BUYER_RELATION_CODE)) {
				if(CommonUtil.isSet(request.getBuyer_instn_id())) {
					if(!request.getBuyer_instn_id().equals(reqPartyMasterData.getParty_instn_id())) {
						throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
					}
				}else {
					request.setBuyer_instn_id(reqPartyMasterData.getParty_instn_id());
				}
				if(CommonUtil.isSet(request.getSeller_instn_id())) {
					try {
						PartyMaster subPartyMasterData =  PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, 
								request.getSeller_instn_id());
						if(!subPartyMasterData.getReln_merchant_id().equals(reqPartyMasterData.getParty_instn_id())) {
							throw new PortalException(PortalException.INVALID_SELLER_INSTN_ID);
						}
					}catch(PortalException e) {
						if(e.getMessage().equals(PortalException.INVALID_PARTY_INSTN_ID)) {
							throw new PortalException(PortalException.INVALID_SELLER_INSTN_ID);
						}else {
							throw e;
						}
					}
				}
			}else if(reqPartyMasterData.getReln_code().equals(InvoiceConstants.SELLER_RELATION_CODE)) {
				if(CommonUtil.isSet(request.getSeller_instn_id())) {
					if(!request.getSeller_instn_id().equals(reqPartyMasterData.getParty_instn_id())) {
						throw new PortalException(PortalException.INVALID_SELLER_INSTN_ID);
					}
				}else {
					request.setSeller_instn_id(reqPartyMasterData.getParty_instn_id());
				}
				if(CommonUtil.isSet(request.getBuyer_instn_id())) {
					try {
						PartyMaster subPartyMasterData =  PartyMasterUtil.fetchPartyDetailsOnPartyInstn(portalSession, 
								request.getBuyer_instn_id());
						if(!subPartyMasterData.getReln_merchant_id().equals(reqPartyMasterData.getParty_instn_id())) {
							throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
						}
					}catch(PortalException e) {
						if(e.getMessage().equals(PortalException.INVALID_PARTY_INSTN_ID)) {
							throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
						}else {
							throw e;
						}
					}
				}
			}
		}else { //TODO: Re-check this code. It looks similar to above if block
			if(reqPartyMasterData.getReln_code().equals(InvoiceConstants.BUYER_RELATION_CODE)) {
				if(CommonUtil.isSet(request.getBuyer_instn_id())) {
					if(!request.getBuyer_instn_id().equals(reqPartyMasterData.getParty_instn_id())) {
						throw new PortalException(PortalException.INVALID_BUYER_INSTN_ID);
					}
				}else {
					request.setBuyer_instn_id(reqPartyMasterData.getParty_instn_id());
				}
				if(!CommonUtil.isSet(request.getSeller_instn_id())) {
					throw new PortalException(PortalException.SELLER_INSTN_ID_MADATORY);
				}else {
					if(!reqPartyMasterData.getReln_merchant_id().equals(request.getSeller_instn_id())) {
						throw new PortalException(PortalException.INVALID_SELLER_INSTN_ID);
					}
				}
			}else if(reqPartyMasterData.getReln_code().equals(InvoiceConstants.SELLER_RELATION_CODE)) {
				if(CommonUtil.isSet(request.getSeller_instn_id())) {
					if(!request.getSeller_instn_id().equals(reqPartyMasterData.getParty_instn_id())) {
						throw new PortalException(PortalException.INVALID_SELLER_INSTN_ID);
					}
				}else {
					request.setSeller_instn_id(reqPartyMasterData.getParty_instn_id());
				}
				if(!CommonUtil.isSet(request.getBuyer_instn_id())) {
					throw new PortalException(PortalException.BUYER_INSTN_ID_MADATORY);
				}else {
					if(!reqPartyMasterData.getReln_merchant_id().equals(request.getBuyer_instn_id())) {
						throw new PortalException(PortalException.INVALID_SELLER_INSTN_ID);
					}
				}
			}
		}*/
		
		InvoiceUtil.validateLastIndex(portalSession, request.getLast_index());
		/*if(CommonUtil.isSet(request.getLast_index())) {
			try {
				Integer.parseInt(request.getLast_index());
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				throw new PortalException(PortalException.INVALID_LAST_INDEX);
			}
		}*/
		CommonUtil.validateNonMandatoryInput(request.getInv_id(), TypeConstants.INVOICE_ID_LEN,PortalException.INVALID_INVOICE);
		CommonUtil.validateNonMandatoryInput(request.getInv_ref(), TypeConstants.INVOICE_ID_LEN,PortalException.INVALID_INVOICE);
		if(!CommonUtil.isSet(request.getInv_id()) && 
				!CommonUtil.isSet(request.getInv_ref()) && 
				!CommonUtil.isSet(request.getInv_from_date()) &&
				!CommonUtil.isSet(request.getInv_end_date())){
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}
				
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg) throws PortalException {
		InvoiceListDTO request = (InvoiceListDTO) ioMsg;
	
		Integer last_index = null;
		if (CommonUtil.isSet(request.getLast_index())) {
			try {
				last_index = Integer.parseInt(request.getLast_index());
			} catch (Exception e) {
				log.error(LoggerUtil.getStackTrace(e, portalSession));
				throw new PortalException(PortalException.INVALID_LAST_INDEX);
			}
		}
		ArrayList<InvoiceTableData> invTableDataArr = (ArrayList<InvoiceTableData>) InvoiceTableUtil.fetchInvoices(
				portalSession, request.getBuyer_instn_id(), request.getSeller_instn_id(), request.getAgent_id(),
				fetchStatusListOnInvState(request.getInv_state()), request.getInv_from_date(),
				request.getInv_end_date(), request.getInv_id(), request.getInv_ref(), request.getAck_flag(), last_index,
				InquireConstants.MAX_RECORDS_FETCH, Constants.DATE_REQ_FORMAT);
		request.setLast_index(portalSession.getObject(InquireConstants.LAST_INDEX).toString());
		request.setMore_exists(portalSession.getObject(InquireConstants.MORE_EXISTS_FLAG).toString());
		request.setRequests(invTableDataArr);
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		InvoiceListDTO request = (InvoiceListDTO)ioMsg;
		return request.getRequests();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(InvoiceTableData.class);
		metaVo.setMessageClass(InvoiceListDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
	
	public static String fetchStatusListOnInvState(String invStateType) throws PortalException {
		if(invStateType.equalsIgnoreCase(ALL)) {
			return ALL_STATUSES;
		}
		else if(invStateType.equalsIgnoreCase(UNPAID)) {
			return UNPAID_STATUSES;
		}
		else if(invStateType.equalsIgnoreCase(PAID)) {
			return PAID_STATUSES;
		}
		else if(invStateType.equalsIgnoreCase(COMPLETED)) {
			return COMPLETED_STATUSES;
		}else if(invStateType.equalsIgnoreCase(CANCELLED)) {
			return CANCELLED_STATUSES;
		}else if(invStateType.equalsIgnoreCase(APPROVED)) {
			return APPROVED_STATUSES;
		}else if(invStateType.equalsIgnoreCase(PARTIALLY_PAID)) {
			return PARTIALLY_PAID_STATUSES;
		}else if(invStateType.equalsIgnoreCase(PENDING_APPROVAL)) {
			return PENDING_APPROVAL_STATUSES;
		}else if(invStateType.equalsIgnoreCase(REJECTED)) {
			return REJECTED_STATUSES;
		}else if(invStateType.equalsIgnoreCase(FORCE_CLOSED)) {
			return FORCE_CLOSED_STATUSES;
		}else {
			throw new PortalException(PortalException.INVALID_INVOICE_STATE);
		}

	}
	
}

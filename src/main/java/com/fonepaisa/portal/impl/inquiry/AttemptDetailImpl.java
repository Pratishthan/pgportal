package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.AttemptUtil;
import com.fonepaisa.portal.common.BinUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.PSNH;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.AttemptData;
import com.fonepaisa.portal.dto.common.AttemptDetailDTO;
import com.fonepaisa.portal.dto.common.BinDetailDTO;
import com.fonepaisa.portal.dto.inquiry.AccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountTransfersDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;
@Service
public class AttemptDetailImpl extends InquiryImpl implements InquiryRequestInterface {
	Logger log = Logger.getLogger(AttemptDetailImpl.class);
	public static final String PSNH_SESSION="PSNH";
	public static final String PSN_SESSION="PSN";
	@Override
	public String getType() {
		return InquireConstants.ATTEMPT_DETAIL;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		log.info("AttemptDetailHandler: Create Auth Object"+ioMsg);
		AttemptDetailDTO request = (AttemptDetailDTO)ioMsg;
		if(request.getInstn_id() == null || ! CommonUtil.validateInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH )){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(request.getUser_id() == null || ! CommonUtil.validateInput(request.getUser_id(),TypeConstants.USER_ID_LENGTH )){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if( request.getFmt_user_id() == null || ! CommonUtil.validateInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH )){
			throw new PortalException(PortalException.FMT_ID_MANDATORY);
		}
		if(request.getToken() == null ||   request.getToken().length() != TypeConstants.TOKEN_LENGTH ){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(request.getReference() == null || ! CommonUtil.validateInput(request.getReference(),TypeConstants.PAYMENT_REF_LENGTH )){
			//throw new PortalException(PortalException.);
		}
		log.info("AttemptDetailHandler : Create Auth Object completed");	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		log.info("AttemptDetailHandler: process started"+ioMsg);
		AttemptDetailDTO request = (AttemptDetailDTO)ioMsg;
		portalSession.storeObject(PSNH_SESSION,PSNH.getPSNH(portalSession, request.getReference()));
		log.info(PSNH.getPSNH(portalSession, request.getReference()));
		if(((PSNH)portalSession.getObject(PSNH_SESSION)) != null){
			log.info(((PSNH)portalSession.getObject(PSNH_SESSION)).getCurrentTranType());
			if(((PSNH)portalSession.getObject(PSNH_SESSION)).getCurrentTranType() != null){
				String str = ((PSNH)portalSession.getObject(PSNH_SESSION)).getCurrentTranType() ;
				log.info(str);
				log.info(str.equalsIgnoreCase("RP"));
				log.info(str.equalsIgnoreCase("IE"));
				if(str.equalsIgnoreCase("RP")){
					request.setAttempts_data(AttemptUtil.fetchReplayPaymentAttempt(portalSession, request.getReference()));
				}
				else if(str.equalsIgnoreCase("IE")){
					request.setAttempts_data(AttemptUtil.fetchIntimationEscrowAttempt(portalSession, request.getReference()));
				}else{
					request.setAttempts_data(AttemptUtil.fetchAttemptDetail(portalSession,request.getReference()));
				}
			}
		}else{
			request.setAttempts_data(AttemptUtil.fetchAttemptDetail(portalSession,request.getReference()));
		}
		AttemptUtil.fetchReferenceOriginator(portalSession, request);
		if(request.getMerchant_id() != null){
			request.setMerchant_name(CommonUtil.getMerchant_Name(request.getMerchant_id()));
			request.setStore_name(MerchantUtil.getStoreName(portalSession, request.getMerchant_id(), request.getStore_id()));
		}
		if(request.getAttempts_data() != null){
			for(AttemptData attempt_data:request.getAttempts_data()){
				if(attempt_data.getInstrument_detail() != null && attempt_data.getPayment_type() != null)
				if(attempt_data.getPayment_type().matches("CC|DC|EM|AM") &&  attempt_data.getInstrument_detail().length() > 6){
					BinDetailDTO binDetailDTO = new BinDetailDTO();
					binDetailDTO.setBin(attempt_data.getInstrument_detail().substring(0,6));
					binDetailDTO = BinUtil.fetch_bin_detail(portalSession,binDetailDTO,request.getReference());//binDetailDTO
					attempt_data.setBank(binDetailDTO.getBank());
					attempt_data.setBrand(binDetailDTO.getBrand());
					attempt_data.setCard_type(binDetailDTO.getCard_type());
					attempt_data.setCard_holder_name(binDetailDTO.getCard_holder_name());
					attempt_data.setInternational(binDetailDTO.getInternational());
					attempt_data.setType(binDetailDTO.getType());
				}
			}
		}
		log.info("AttemptDetailHandler : process completed"+request);
		return;
		
	}
	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession,
			InquiryRequestDTO ioMsg) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(AttemptDetailDTO.class);
		metaVo.setMessageClass(null);
		metaVo.setResultSetField("");
		return metaVo;
	}
}

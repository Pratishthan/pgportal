package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.POSUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.common.CDMT_POS;
import com.fonepaisa.portal.dto.common.InquirePaymentRequest;
import com.fonepaisa.portal.dto.common.POSDTO;
import com.fonepaisa.portal.dto.inquiry.InquirePOSListDTO;
import com.fonepaisa.portal.dto.inquiry.MerchPgInquireDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;
@Service
public class InquirePOSListImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(InquirePOSListImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.POS;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		InquirePOSListDTO request = (InquirePOSListDTO)ioMsg;
		CommonUtil.validateNonMandatoryInput(request.getTerminal_id_number(), TypeConstants.TERMINAL_ID_LENGTH,PortalException.INVALID_TERMINAL_ID);
		CommonUtil.validateNonMandatoryInput(request.getPos_serial_number(), TypeConstants.DEVICE_SERIAL_NUMBER_LENGTH,PortalException.INVALID_DEVICE_SERIAL_NUMBER);
		CommonUtil.validateNonMandatoryInput(request.getPos_provider(), TypeConstants.POS_PROVIDER_LENGTH,PortalException.INVALID_POS_PROVIDER);
		CommonUtil.validateNonMandatoryInput(request.getSim_provider(), TypeConstants.SIM_PROVIDER_LENGTH,PortalException.INVALID_SIM_PROVIDER);
		CommonUtil.validateNonMandatoryInput(request.getSim_number(), TypeConstants.SIM_NUMBER_LENGTH,PortalException.INVALID_SIM_NUMBER);
		CommonUtil.validateNonMandatoryInput(request.getStore_id(), TypeConstants.STORE_ID_LENGTH,PortalException.STORE_ID_INVALID);
		CommonUtil.validateNonMandatoryInput(request.getPos_id(), TypeConstants.DEVICE_ID_LENGTH,PortalException.INVALID_DEVICE_ID);
		CommonUtil.validateMandatoryInput(request.getPos_instn_id(), TypeConstants.STORE_ID_LENGTH,PortalException.INVALID_MERCHANT_ID);
		
		if(request.getMobile_number() !=null && !request.getMobile_number().trim().isEmpty()){
			if( Pattern.compile(Constants.MOBILE_NO_REGEX).matcher(request.getMobile_number()).find() == false){
				throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			}
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		InquirePOSListDTO request = (InquirePOSListDTO)ioMsg;
		if(CommonUtil.isSet(request.getStore_id())){
			MerchantUtil.validateAndFetchStoreId(portalSession, request.getPos_instn_id(), request.getStore_id());
		}else{
			MerchantUtil.validateMerchantId(portalSession, request.getPos_instn_id());
		}
		MerchantUtil.validateMerchantId(portalSession, request.getPos_instn_id());
		ArrayList< CDMT_POS > pos_list = POSUtil.inquirePosDevice(portalSession, request.getPos_instn_id(),
				request.getStore_id(), request.getPos_id(),
				request.getPos_serial_number(), request.getTerminal_id_number(),
				request.getSim_provider(), request.getSim_number(),request.getMobile_number(),request.getPos_provider());
		log.info("Fetched pos list information are : "+pos_list);
		if(pos_list == null){
			log.info("device information for applied merchant id and store id is not available");
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}else if(pos_list.size() == 0){
			log.info("device information for applied merchant id and store id is not available");
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}else{
			request.setRequest_list(new ArrayList<POSDTO>());
			for(CDMT_POS device_table : pos_list){
				request.getRequest_list().add(POSUtil.convertInTonquirePOSDTO(device_table));
			}
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		InquirePOSListDTO request = (InquirePOSListDTO)ioMsg;
		return request.getRequest_list();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(POSDTO.class);
		metaVo.setMessageClass(InquirePOSListDTO.class);
		metaVo.setResultSetField("request_list");
		return metaVo;
	}
	
}

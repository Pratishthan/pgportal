package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.InactiveWalletData;
import com.fonepaisa.portal.dto.inquiry.InactiveWalletFetchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class InactiveWalletDetailsimpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(InactiveWalletDetailsimpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.INACTIVE_WALLET_DATA;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		InactiveWalletFetchDTO request = (InactiveWalletFetchDTO)ioMsg;
		if(!CommonUtil.isSet(request.getMerchant_id())){
			request.setMerchant_id(request.getInstn_id());
		}
		
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		InactiveWalletFetchDTO request = (InactiveWalletFetchDTO)ioMsg;
		
		ArrayList<InactiveWalletData> wtdReqs;
		try {
			wtdReqs = (ArrayList<InactiveWalletData>) WalletUtil.fetchInactiveWalletDtls(portalSession,
					request.getMerchant_id());
			request.setRequests(wtdReqs);
		} catch (Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
		
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		InactiveWalletFetchDTO request = (InactiveWalletFetchDTO)ioMsg;
		return request.getRequests();
	}
	
	@Override
	public String[] fetchResultSetKeysAndHeaders(PortalSession portalSession, InquiryRequestDTO ioMsg){
		InactiveWalletFetchDTO request = (InactiveWalletFetchDTO)ioMsg;
		if(request.getMerchant_id().equals(Constants.BAGRI)){
			String[] resultArr = {Constants.INACTIVE_FARMER_KEYS_FOR_DOWNLOAD,
					Constants.INACTIVE_FARMER_HEADERS_FOR_DOWNLOAD};
			return resultArr;
		}else{
			//TODO to be modified and reduce elements
			return null;
		}
		
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("merchant_id");
		metaVo.setResultSetClass(InactiveWalletFetchDTO.class);
		metaVo.setMessageClass(InactiveWalletData.class);
		metaVo.setRefType(Constants.INACTIVE_WALLET_DATA_DOWNLOAD_INQ_REF_TYPE);
		metaVo.setResultSetField("requests");
		return metaVo;

	}
}

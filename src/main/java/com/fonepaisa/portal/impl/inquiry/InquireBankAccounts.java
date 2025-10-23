package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.BankAccountUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.BankAccsListDTO;
import com.fonepaisa.portal.dto.inquiry.InactiveWalletData;
import com.fonepaisa.portal.dto.inquiry.InactiveWalletFetchDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class InquireBankAccounts extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(InquireBankAccounts.class.getName());
	@Override
	public String getType() {
		return InquireConstants.BANK_ACCOUNTS;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		BankAccsListDTO request = (BankAccsListDTO)ioMsg;

		ArrayList<BAM> bank_accts_list = BankAccountUtil.fetchBankAccounts(portalSession);
		log.info("Fetched pos list information are : "+bank_accts_list);
		if(bank_accts_list == null){
			log.info("no bank accts fetched ");
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}else if(bank_accts_list.size() == 0){
			log.info("no bank accts fetched ");
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}else{
			request.setAccts_list(bank_accts_list);
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		BankAccsListDTO request = (BankAccsListDTO)ioMsg;
		return request.getAccts_list();
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(BAM.class);
		metaVo.setMessageClass(BankAccsListDTO.class);
		metaVo.setResultSetField("accts_list");
		return metaVo;

	}
	
}

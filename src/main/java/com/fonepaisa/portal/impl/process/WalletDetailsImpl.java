package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;

import javax.sound.sampled.Port;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.WalletUtil;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.WalletUserDetails;
import com.fonepaisa.portal.dto.process.FetchWalletDetailsDTO;
import com.fonepaisa.portal.dto.process.ProcessPosDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class WalletDetailsImpl extends FileMaintenanceImpl implements FileMaintenanceInterface{
	private static final Logger log = Logger.getLogger(WalletDetailsImpl.class);
	
	@Override
	public String getType() {
		return FileMaintenanceConstants.WALLET_DETAILS;
	}

	private void validate(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		
		FetchWalletDetailsDTO request = (FetchWalletDetailsDTO)ioMsg;
		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, ioMsg, request.getMerchant_id()));
		return;
	}

	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		return;
	}

	@Override
	public void validateForAdd(PortalSession portalSession,FileMaintenanceDTO ioMsg) throws PortalException {
		this.validate(portalSession, ioMsg);
		return;
	}

	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		FetchWalletDetailsDTO request = (FetchWalletDetailsDTO)ioMsg;
		if(request.getWallet_fmt_id() == null || request.getWallet_fmt_id().trim().isEmpty()){
			if (request.getMobile_no() == null || request.getMobile_no().trim().isEmpty()){
				throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
			}
		}		
	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		return;
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		FetchWalletDetailsDTO request = (FetchWalletDetailsDTO)ioMsg;
		ArrayList<WalletUserDetails> resultList = WalletUtil.fetchWalletDetailsAndUserDetails(portalSession, request.getInstn_id(), request.getWallet_fmt_id(), request.getMobile_no(),request.getEmail());
		log.info("responded list" +resultList.toString());
		if(resultList!=null && resultList.size()==0){
			log.info("no results fetched");
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}else if(resultList.size()>1){
			String resultArr = "";
			log.info("more than one record fetched ");
			for(WalletUserDetails walletObj : resultList){
					resultArr+=walletObj.getWallet_fmt_id()+",";
			}
			 resultArr.substring(0, resultArr.length()-1);
			 request.setResp_code(PortalException.getCode(PortalException.MORE_THAN_ONE_RESULT_SET));
			 request.setResp_msg(resultArr);
		}else{
			log.info("one record fetched "+resultList.get(0));
			request.setWallet_acct_id(resultList.get(0).getWallet_acct_id());
			request.setWallet_fmt_id(resultList.get(0).getWallet_fmt_id());
			request.setWallet_acct_bal(resultList.get(0).getWallet_acct_bal());
			request.setWallet_user_id(resultList.get(0).getWallet_user_id());
			request.setWallet_cshout_allowed_flg(resultList.get(0).getWallet_cshout_allowed_flg());
			request.setMobile_no(resultList.get(0).getMobile_no());
			request.setStatus(resultList.get(0).getStatus());
			request.setInstn_id(resultList.get(0).getInstn_id());
			request.setEmail(resultList.get(0).getEmail());
			request.setFmt_user_id(resultList.get(0).getFmt_user_id());
			request.setUser_first_name(resultList.get(0).getUser_first_name());
			request.setLast_first_name(resultList.get(0).getLast_first_name());
			request.setMerchant_id(resultList.get(0).getInstn_id());
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));

		}
	
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("wallet_fmt_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(FetchWalletDetailsDTO.class);
		return processMetaVO;
	}
}

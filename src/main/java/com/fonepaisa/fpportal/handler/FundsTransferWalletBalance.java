package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FundsTranWalletBalanceDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("FundsTransferWalletBalance")
public class FundsTransferWalletBalance implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	
	static Logger log = Logger.getLogger(FundsTransferWalletBalance.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		
		log.info("WalletGetBalance : Create Auth Object");
		FundsTranWalletBalanceDTO FundsTranWalletBalanceDTO= (FundsTranWalletBalanceDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		
		
		if(FundsTranWalletBalanceDTO.getToken()==null || FundsTranWalletBalanceDTO.getToken().trim().isEmpty()){
			authorizeMessageVO.setMsgHash(FundsTranWalletBalanceDTO.getSign());
			String hashInput=FundsTranWalletBalanceDTO.getId()+Constants.HASH_DELIMITER;
			hashInput+=FundsTranWalletBalanceDTO.getMerchant_id()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			authorizeMessageVO.setInstnId(FundsTranWalletBalanceDTO.getId());
		}else{
			authorizeMessageVO.setUserId(FundsTranWalletBalanceDTO.getUser_id());
			authorizeMessageVO.setDeviceType(FundsTranWalletBalanceDTO.getDevice_type());
			authorizeMessageVO.setDeviceId(FundsTranWalletBalanceDTO.getDevice_id());
			authorizeMessageVO.setToken(FundsTranWalletBalanceDTO.getToken());
			authorizeMessageVO.setInstnId(FundsTranWalletBalanceDTO.getInstn_id());
		}
		log.info("WalletGetBalance : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		FundsTranWalletBalanceDTO fundsTranWalDTOObj= (FundsTranWalletBalanceDTO)ioMessage;
		
		fundsTranWalDTOObj.setVer("1.0");
		if (fundsTranWalDTOObj.getToken() == null || fundsTranWalDTOObj.getToken().trim().isEmpty()){
			if (fundsTranWalDTOObj.getSign() == null || fundsTranWalDTOObj.getSign().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (fundsTranWalDTOObj.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (fundsTranWalDTOObj.getId() == null || fundsTranWalDTOObj.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (fundsTranWalDTOObj.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}else {
			if(fundsTranWalDTOObj.getInstn_id() == null || ! CommonUtil.validateInput(fundsTranWalDTOObj.getInstn_id(),TypeConstants.INSTITUTION_LENGTH )){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if(fundsTranWalDTOObj.getUser_id() == null || ! CommonUtil.validateInput(fundsTranWalDTOObj.getUser_id(),TypeConstants.USER_ID_LENGTH )){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if( fundsTranWalDTOObj.getFmt_user_id() == null || ! CommonUtil.validateInput(fundsTranWalDTOObj.getFmt_user_id(),TypeConstants.USER_ID_LENGTH )){
				throw new PortalException(PortalException.FMT_ID_MANDATORY);
			}
			if(fundsTranWalDTOObj.getToken() == null ||   fundsTranWalDTOObj.getToken().length() != TypeConstants.TOKEN_LENGTH ){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if(fundsTranWalDTOObj.getMerchant_id()==null  || fundsTranWalDTOObj.getMerchant_id().trim().isEmpty()){
				fundsTranWalDTOObj.setMerchant_id(fundsTranWalDTOObj.getInstn_id());
			}
			
		}
		
		if (fundsTranWalDTOObj.getMerchant_id() == null || fundsTranWalDTOObj.getMerchant_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (fundsTranWalDTOObj.getMerchant_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (fundsTranWalDTOObj.getUser_id() == null ){
			fundsTranWalDTOObj.setUser_id("");
		}
		if (fundsTranWalDTOObj.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (fundsTranWalDTOObj.getDevice_type() == null ){
			fundsTranWalDTOObj.setDevice_type("");
		}
		if (fundsTranWalDTOObj.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (fundsTranWalDTOObj.getDevice_id() == null ){
			fundsTranWalDTOObj.setDevice_id("");
		}
		if (fundsTranWalDTOObj.getDevice_id().length()> TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("WalletFundsTransfer : start process");
		FundsTranWalletBalanceDTO FundsTranWalletBalanceDTO= (FundsTranWalletBalanceDTO)ioMessage;
		
		/*Prepare Process Payment Message and make AATMA Request*/
		GetWalletDetailVO getWalletDetailVo = new GetWalletDetailVO();
		String acctsPayableMerchId = uautDAO.fetch_1(uautDAO, Constants.FP_PAYABLE_MERCHANT_ID_KEY).getValue();
		/*Copy from WalletTransfer to Process Payment */
		getWalletDetailVo.setUser_id("");
		getWalletDetailVo.setFmt_user_id("");
		getWalletDetailVo.setInstn_id(acctsPayableMerchId);
		getWalletDetailVo.setWallet_fmt_id(FundsTranWalletBalanceDTO.getMerchant_id());
		getWalletDetailVo.setMsg_hash("");
		
		aatmaRequestsUtil.getWalletDetail(getWalletDetailVo, uautDAO);
		FundsTranWalletBalanceDTO.setBalance(getWalletDetailVo.getAvail_bal());
		if (getWalletDetailVo.getResponse_code() !=null){
			FundsTranWalletBalanceDTO.setResp_code(getWalletDetailVo.getResponse_code());
		}
		if (getWalletDetailVo.getResponse_display_message() != null) {
			FundsTranWalletBalanceDTO.setResp_msg(getWalletDetailVo.getResponse_display_message());
		}
		log.info("WalletGetBalance : completed process");
		return FundsTranWalletBalanceDTO;
	}

}

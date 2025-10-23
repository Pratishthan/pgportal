package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.GetTranInqVO;
import com.fonepaisa.fpportal.aatma.vo.TranInfoVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.TranDetailDTO;
import com.fonepaisa.fpportal.dto.WalletTranInqDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

public class WalletTranInquiry implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(WalletTranInquiry.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("Wallet tran inq  : Create Auth Object");
		WalletTranInqDTO walletTranInqDTO= (WalletTranInqDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		if(walletTranInqDTO.getToken()==null || walletTranInqDTO.getToken().trim().isEmpty()){
			authorizeMessageVO.setInstnId(walletTranInqDTO.getId());
			authorizeMessageVO.setMsgHash(walletTranInqDTO.getMsg_hash());
			String hashInput=walletTranInqDTO.getId()+Constants.HASH_DELIMITER;
			hashInput+=walletTranInqDTO.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=walletTranInqDTO.getAccount_id()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
		}else{
			authorizeMessageVO.setInstnId(walletTranInqDTO.getInstn_id());
			authorizeMessageVO.setUserId(walletTranInqDTO.getUser_id());
			authorizeMessageVO.setDeviceType(walletTranInqDTO.getDevice_type());
			authorizeMessageVO.setDeviceId(walletTranInqDTO.getDevice_id());
			authorizeMessageVO.setToken(walletTranInqDTO.getToken());
		}
		log.info("Wallet tran inq : Create Auth Object completed");
		return authorizeMessageVO;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {

		WalletTranInqDTO walletTranInqDTO= (WalletTranInqDTO)ioMessage;

		walletTranInqDTO.setVer("1.0");


		if(walletTranInqDTO.getToken()==null || walletTranInqDTO.getToken().trim().isEmpty()){
			if (walletTranInqDTO.getMsg_hash() == null || walletTranInqDTO.getMsg_hash().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (walletTranInqDTO.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (walletTranInqDTO.getId() == null || walletTranInqDTO.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (walletTranInqDTO.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}else if (walletTranInqDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (walletTranInqDTO.getInstn_id() == null || walletTranInqDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (walletTranInqDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (walletTranInqDTO.getUser_id() == null ){
			walletTranInqDTO.setUser_id("");
		}
		if (walletTranInqDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (walletTranInqDTO.getDevice_type() == null ){
			walletTranInqDTO.setDevice_type("");
		}
		if (walletTranInqDTO.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (walletTranInqDTO.getDevice_id() == null ){
			walletTranInqDTO.setDevice_id("");
		}
		if (walletTranInqDTO.getDevice_id().length()> TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
		if (walletTranInqDTO.getAccount_id() == null || walletTranInqDTO.getAccount_id().trim().isEmpty()){
			throw new PortalException(PortalException.ACCOUNT_MANDATORY);
		}
		if (walletTranInqDTO.getAccount_id().length()> TypeConstants.ACCOUNT_ID_LENGTH){
			throw new PortalException(PortalException.ACCOUNT_ID_INVALID);
		}
		if (walletTranInqDTO.getStart_date() != null && (walletTranInqDTO.getStart_date().trim().isEmpty() ==false )){
			try {
				CommonUtil.validateInputDateFormat(walletTranInqDTO.getStart_date());
			} catch (ParseException e) {
				throw new PortalException(PortalException.START_DATE_FORMAT_IS_INVALID);
			}
		}

		if (walletTranInqDTO.getEnd_date() != null && (walletTranInqDTO.getEnd_date().trim().isEmpty() ==false )){
			try {
				CommonUtil.validateInputDateFormat(walletTranInqDTO.getEnd_date());
			} catch (ParseException e) {
				throw new PortalException(PortalException.END_DATE_FORMAT_IS_INVALID);
			}
		}

		if (walletTranInqDTO.getTran_list() != null) {
			walletTranInqDTO.setTran_list(null);
		}
		walletTranInqDTO.setResp_code("");
		walletTranInqDTO.setResp_msg("");


	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("WalletTranInquiry : start process");
		WalletTranInqDTO walletTranInqDTO= (WalletTranInqDTO)ioMessage;

		String reqType = null;

		/*Prepare Process Payment Message and make AATMA Request*/
		GetTranInqVO getTranInqVo = new GetTranInqVO();
		AATMARequestsUtil aatmaRequestsUtil = new AATMARequestsUtil();

		/*Copy from WalletTransfer to GetTranInqVO */
		getTranInqVo.setFmt_user_id(walletTranInqDTO.getUser_id());
		getTranInqVo.setInstn_id(walletTranInqDTO.getInstn_id());
		getTranInqVo.setAcct_fmt_id(walletTranInqDTO.getAccount_id());
		if(walletTranInqDTO.getReq_type()!=null && !walletTranInqDTO.getReq_type().trim().isEmpty()){
			if(walletTranInqDTO.getReq_type().equals(Constants.ACCOUNTS_PAYABLE_REQUEST_TYPE)){
				String acctsPayableMerchId = uautDAO.fetch_1(uautDAO, Constants.FP_PAYABLE_MERCHANT_ID_KEY).getValue();
				getTranInqVo.setFmt_user_id("");
				getTranInqVo.setInstn_id(acctsPayableMerchId);
				if(CommonUtil.isSet(walletTranInqDTO.getReq_instn_id())){
					getTranInqVo.setAcct_fmt_id(walletTranInqDTO.getReq_instn_id());
				}else{
					getTranInqVo.setAcct_fmt_id(walletTranInqDTO.getInstn_id());
				}
				reqType = walletTranInqDTO.getReq_type();
			}
		}else if(CommonUtil.isSet(walletTranInqDTO.getReq_instn_id())){
			getTranInqVo.setFmt_user_id("");
			getTranInqVo.setInstn_id(walletTranInqDTO.getReq_instn_id());
		}
		getTranInqVo.setAcct_type(AATMAConstants.WALLET);
		getTranInqVo.setStart_num(walletTranInqDTO.getStart_list_num());
		getTranInqVo.setEnd_num(walletTranInqDTO.getEnd_list_num());

		log.debug("WalletTranInquiry : START DATE is "+walletTranInqDTO.getStart_date());
		if ((walletTranInqDTO.getStart_date() != null) && (walletTranInqDTO.getStart_date().isEmpty() ==false)){
			log.debug("WalletTranInquiry : START DATE is not Empty");
			String convDate=CommonUtil.convertDateFromInputToDbDateFormat(walletTranInqDTO.getStart_date());
			log.debug("WalletTranInquiry : Set START DATE"+convDate);
			getTranInqVo.setStart_date(convDate);
		}
		else {
			log.debug("WalletTranInquiry : START DATE is  Empty");
			getTranInqVo.setStart_date("");
		}



		log.debug("WalletTranInquiry : END DATE is "+walletTranInqDTO.getEnd_date());
		if ((walletTranInqDTO.getEnd_date() != null) && (walletTranInqDTO.getEnd_date().isEmpty() ==false)){
			log.debug("WalletTranInquiry : END DATE is not Empty");
			String convDate=CommonUtil.convertDateFromInputToDbDateFormat(walletTranInqDTO.getEnd_date());
			log.debug("WalletTranInquiry : Set END DATE"+convDate);
			getTranInqVo.setEnd_date(convDate);
		}
		else {
			log.debug("WalletTranInquiry : END DATE is  Empty");
			getTranInqVo.setEnd_date("");
		}


		getTranInqVo.setTran_date("");
		getTranInqVo.setTran_id("");

		aatmaRequestsUtil.getTranInq(getTranInqVo, uautDAO);

		ArrayList<TranDetailDTO> tranList = new ArrayList<TranDetailDTO>();
		if (getTranInqVo.getTran_list() != null){
			if(reqType!=null && reqType.equals(Constants.ACCOUNTS_PAYABLE_REQUEST_TYPE)){
				walletTranInqDTO.setTran_list(getTranInqVo.getTran_list());
			}else{
				Iterator<TranInfoVO> tItr = getTranInqVo.getTran_list().iterator();
				while (tItr.hasNext()){
					TranInfoVO tranInfoVo = tItr.next();
					TranDetailDTO tranDetailDto = new TranDetailDTO();
					if (tranInfoVo.getTran_id()!=null){
						tranDetailDto.setTran_ref(tranInfoVo.getTran_id()+"/"+tranInfoVo.getPart_tran_id());
					}
					if (tranInfoVo.getCr_dr_ind()!=null){
						tranDetailDto.setDr_cr_ind(tranInfoVo.getCr_dr_ind());
					}
					if (tranInfoVo.getTran_date() != null){
						try {

							String convDate=CommonUtil.convertDateFromDbToInputDateFormat(tranInfoVo.getTran_date());
							tranDetailDto.setTran_date(convDate);
						}
						catch(ParseException e){
							tranDetailDto.setTran_date("");
						}
					}

					tranDetailDto.setTran_amount(tranInfoVo.getTran_amt());
					if (tranInfoVo.getRemarks() != null){
						tranDetailDto.setTran_remark(tranInfoVo.getRemarks());
					}
					else{
						tranDetailDto.setTran_remark("");
					}
					tranList.add(tranDetailDto);
				}
				walletTranInqDTO.setTran_list(tranList);
			}
			walletTranInqDTO.setStart_list_num(getTranInqVo.getStart_num());
			walletTranInqDTO.setEnd_list_num(getTranInqVo.getEnd_num());
			walletTranInqDTO.setTotal_rec(getTranInqVo.getTotal_num_rec());
			walletTranInqDTO.setMore_exists(getTranInqVo.getMore_exists());
		}
		/*Copy from get tran inquiry to Wallet transaction inquiry*/
		if (getTranInqVo.getResponse_code() != null){
			walletTranInqDTO.setResp_code(getTranInqVo.getResponse_code());
		}
		if (getTranInqVo.getResponse_display_message() != null) {
			walletTranInqDTO.setResp_msg(getTranInqVo.getResponse_display_message());
		}
		log.info("WalletTranInquiry : completed process");

		return walletTranInqDTO;
	}

}

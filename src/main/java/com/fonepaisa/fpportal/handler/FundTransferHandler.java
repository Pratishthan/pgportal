package com.fonepaisa.fpportal.handler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FundTransferDTO;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.dto.process.CashoutRequest;
import com.fonepaisa.portal.exception.PortalException;
@Service("FundTransferHandler")
public class FundTransferHandler  implements ServiceRequestHandlerInterface {
	private static final String IFSC_CODE_FORMAT = "[A-Z]{4}[A-Z 0-9]{7}";
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
    @Autowired
	AsyncCallerService asyncCallerService;
	static Logger log = Logger.getLogger(FundTransferHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info(" fund transfer detail handler: Create Auth Object started");
		FundTransferDTO request = (FundTransferDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		if(request.getSign() == null || request.getSign().trim().isEmpty()){
			authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
			authorizeMessageVO.setFmtUserId(request.getFmt_user_id());
			authorizeMessageVO.setDeviceId(request.getDevice_id());
			authorizeMessageVO.setInstnId(request.getInstn_id());
			authorizeMessageVO.setToken(request.getToken());
			authorizeMessageVO.setUserId(request.getUser_id());
		}else{
			authorizeMessageVO.setInstnId(request.getId());
			authorizeMessageVO.setUserId("");
			authorizeMessageVO.setMsgHash(request.getSign());
			
			String hashInput = request.getId()+Constants.HASH_DELIMITER;
			hashInput += request.getMerchant_id()+Constants.HASH_DELIMITER;
			hashInput += request.getRequest_id()+Constants.HASH_DELIMITER;
			
			authorizeMessageVO.setHashInput(hashInput);
			log.info("MerchantPayoutInquire : Create Auth Object completed");
			return authorizeMessageVO;
		}
		log.info(" fund transfer detail handler: Create Auth Object completed");
		return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info(" fund transfer detail handler: Validation started");
		FundTransferDTO request = (FundTransferDTO)ioMessage;
		if(request.getSign() == null || request.getSign().trim().isEmpty()){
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
			if(request.getRequest_id()!=null){
				if(request.getRequest_id() == null || ! CommonUtil.validateInput(request.getRequest_id(),TypeConstants.BATCH_ID_LENGTH)){
					throw new PortalException(PortalException.REQEST_ID_INVALID);
				}
			}
			if(request.getMerchant_id()==null  || request.getMerchant_id().trim().isEmpty()){
				request.setMerchant_id(request.getInstn_id());
			}
		}else{
			if(request.getId() == null || ! CommonUtil.validateInput(request.getId(),TypeConstants.INSTITUTION_LENGTH )){
				throw new PortalException(PortalException.INVALID_PROG_ID);
			}
			if(request.getRequest_id() == null || ! CommonUtil.validateInput(request.getRequest_id(),TypeConstants.BATCH_ID_LENGTH)){
				throw new PortalException(PortalException.REQEST_ID_INVALID);
			}
			if(request.getMerchant_id() != null){
				if( ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
					throw new PortalException(PortalException.INVALID_MERCHANT_ID);
				}
			}
			if(!request.getId().equals(request.getMerchant_id())){
				if(!uautDAO.checkMerchantBelongsToAgg(request.getId(),request.getMerchant_id())){
					throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
				}
			}
		}
		if(request.getMerchant_id() == null || ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
			throw new PortalException(PortalException.INVALID_MERCHANT_ID);
		}
		boolean one_valid_request_found = false;
		if(request.getRequests() != null && request.getRequests().size() > 0){
			if(request.getRequests().size() > TypeConstants.BATCH_REQUEST_SIZE){
				throw new PortalException(PortalException.INVALID_REQUEST_ID_SIZE);
			}
			for(CashoutRequest indiv_request:request.getRequests()){
				indiv_request.setResp_code(null);
				indiv_request.setResp_msg(null);
				try{
					if(indiv_request.getIfsc_code() == null || indiv_request.getIfsc_code().trim().isEmpty()){
						throw new PortalException(PortalException.INVALID_IFSC_CODE);
					}
					indiv_request.setIfsc_code(indiv_request.getIfsc_code().toUpperCase());
					if(!indiv_request.getIfsc_code().matches(IFSC_CODE_FORMAT)) {
						throw new PortalException(PortalException.INVALID_IFSC_CODE);
					}
					if(!(indiv_request.getTransfer_type() == null || indiv_request.getTransfer_type().isEmpty())){
						if(!indiv_request.getTransfer_type().matches(Constants.NEFT+Constants.PIPE_DELIM+Constants.IMPS+Constants.PIPE_DELIM+Constants.RTGS+Constants.PIPE_DELIM)){
							throw new PortalException(PortalException.INVALID_TRANSFER_TYPE);
						}
					}else{
						indiv_request.setTransfer_type(AATMAConstants.TRANSFER_TYPE_IMPS.toString());
					}
					if(indiv_request.getAcct_number() == null || indiv_request.getAcct_number().trim().isEmpty() || !indiv_request.getAcct_number().matches("[A-Z 0-9]{1,24}")){
						throw new PortalException(PortalException.INVALID_ACCOUNT_NUMBER);
					}
					if(indiv_request.getAcct_name() == null || indiv_request.getAcct_name().trim().isEmpty() || CommonUtil.regexValidation(indiv_request.getAcct_name(),Constants.INVALID_ACC_NAME) ||indiv_request.getAcct_name().length()>TypeConstants.ACCOUNT_NAME_LENGTH){
						throw new PortalException(PortalException.INVALID_ACCOUNT_NAME);
					}
					if(indiv_request.getAmount()==null){
						throw new PortalException(PortalException.INVALID_AMOUNT);
					}
					if(indiv_request.getAmount().floatValue() < 0.0f){
						throw new PortalException(PortalException.NEGATIVE_AMMOUNT);
					}
					if(CommonUtil.getNumberOfDecimalPlaces(indiv_request.getAmount()) > 2){
						throw new PortalException(PortalException.ALLOWED_TWO_DECIMAL);
					}
					if(indiv_request.getAmount().longValue() > 9999999999999999l){
						throw new PortalException(PortalException.MAX_AMT);
					}
					if(indiv_request.getRequest_id() != null && !indiv_request.getRequest_id().isEmpty()){
						if(!CommonUtil.validateInput(indiv_request.getRequest_id(),TypeConstants.REQ_ID_LENGTH )){
							throw new PortalException(PortalException.REQEST_ID_INVALID);
						}
					}else{
						indiv_request.setRequest_id((new Long(System.currentTimeMillis())).toString()+new Integer(new Double(Math.random()*1000000).intValue()));
					}
					one_valid_request_found = true;
				}catch(PortalException e){
					e.printStackTrace();
					indiv_request.setResp_code(PortalException.getCode(e.getMessage()));
					indiv_request.setResp_msg(PortalException.getDescription(e.getMessage()));
				}
			}
		}else{
			throw new PortalException(PortalException.REQEST_EMPTY);
		}
		if(!one_valid_request_found){
			throw new PortalException(PortalException.NO_VALID_REQUEST_FOUND);
		}
		log.info(" fund transfer detail handler: Validation completed"+request);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info(" fund transfer detail handler: Process started");
		FundTransferDTO request = (FundTransferDTO)ioMessage;
		ArrayList<PRT> fund_transfer = this.getInsertObject(request);
		log.debug("request json for old framework"+CommonUtil.createJsonStrFromObj(fund_transfer));
		asyncCallerService.processFundTransfer(fund_transfer);
		log.debug("response json for old framework"+CommonUtil.createJsonStrFromObj(fund_transfer));
		request.setResp_code("0000");
		request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		log.info(" fund transfer detail handler: Process completed"+request);
		return request;
	}
	private ArrayList<PRT> getInsertObject(FundTransferDTO request) throws PortalException{
		String batch_id = null;
		String device_id = request.getDevice_id();
		if(request.getDevice_id()==null || request.getDevice_id().trim().isEmpty()){
			device_id =  AATMAConstants.PORTAL_DEVICE_TYPE;
		}
		String orignator_entity;
		if(request.getSign() == null || request.getSign().trim().isEmpty()){
			Calendar cal = Calendar.getInstance();
			orignator_entity = request.getInstn_id();
			batch_id = cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4);
			request.setRequest_id(batch_id);
		}else{
			orignator_entity = request.getId();
			batch_id = request.getRequest_id();
		}
		boolean one_valid_request_found = false;
		ArrayList<PRT> transfer_list = new ArrayList<PRT>();
		if(request.getRequests() != null){
			String acctsPayableMerchId = uautDAO.fetch_1(uautDAO, Constants.FP_PAYABLE_MERCHANT_ID_KEY).getValue();
			
			Character merchant_notif_flag = uautDAO.getInstnNotifFlag(request.getMerchant_id());
			for(int i=0;i<request.getRequests().size();i++){
				CashoutRequest fundRequest = request.getRequests().get(i);
				if(fundRequest.getResp_code() != null){
					log.info("Request validation are failed for : "+fundRequest);
				}
				else if(!uautDAO.check_request_id_exist(request.getMerchant_id(),fundRequest.getRequest_id(),AATMAConstants.CASH_OUT)){
					PRT indiv_transfer = new PRT();
					indiv_transfer.setTxn_type(AATMAConstants.DIRECT_FUND);
					indiv_transfer.setEvent_id(AATMAConstants.CASH_OUT);
					indiv_transfer.setOrig_device_type(AATMAConstants.PORTAL_DEVICE_TYPE);
					indiv_transfer.setAcquiring_device(AATMAConstants.PORTAL_DEVICE_TYPE);
					//new Date(System.currentTimeMillis());
					//indiv_transfer.setTxn_type(fundRequest.getTransfer_type());
					indiv_transfer.setInvoice_date(new java.sql.Date(System.currentTimeMillis()));
					indiv_transfer.setInvoice_amt(fundRequest.getAmount());
					indiv_transfer.setCreated_at(new java.sql.Date(System.currentTimeMillis()));
					indiv_transfer.setLast_edited_at(new java.sql.Date(System.currentTimeMillis()));
					indiv_transfer.setBatch_id(batch_id);
					indiv_transfer.setSerial_num(String.format("%3s", (new Integer(i)).toString()).replace(' ', '0'));
					indiv_transfer.setOrig_device_id(device_id);
					indiv_transfer.setInstn_id(request.getMerchant_id());
					indiv_transfer.setStore_id(request.getStore_id());
					indiv_transfer.setUser_id(request.getUser_id());
					indiv_transfer.setFmt_user_id(request.getFmt_user_id());
					indiv_transfer.setOriginator_entity(acctsPayableMerchId);
					indiv_transfer.setTransfer_amount(fundRequest.getAmount());
					indiv_transfer.setPayee_address_type(AATMAConstants.BANK_ACCOUNT);
					indiv_transfer.setPayee_address(fundRequest.getIfsc_code()+Constants.HASH_DELIMITER+fundRequest.getAcct_number());
					indiv_transfer.setPayee_addnl_info(fundRequest.getTransfer_type()+Constants.HASH_DELIMITER+fundRequest.getAcct_name());
					indiv_transfer.setPayee_amt(fundRequest.getAmount());
					indiv_transfer.setPayer_instn_id(acctsPayableMerchId);
					indiv_transfer.setPayer_address_type(AATMAConstants.MERCHANT_WALLET);
					indiv_transfer.setPayer_address(request.getMerchant_id());
					indiv_transfer.setReference(fundRequest.getRequest_id());
					indiv_transfer.setNote(fundRequest.getRequest_id());
					indiv_transfer.setFee(BigDecimal.ZERO);
					if(merchant_notif_flag == Constants.N){
						indiv_transfer.setNotify_flg(Constants.N);
					}else{
						indiv_transfer.setNotify_flg(Constants.Y);
					}
					indiv_transfer.setStatus(AATMAConstants.INITIATED);
					fundRequest.setStatus(AATMAConstants.INITIATED);
					try{
						uautDAO.insertOrUpdateRecord(indiv_transfer, AATMAConstants.INSERT);
					}catch(Exception e){
						throw new PortalException(PortalException.DUPLICATE_REQUEST_ID);
					}
					one_valid_request_found = true ;
					fundRequest.setResp_code("0000");
					fundRequest.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
					transfer_list.add(indiv_transfer);
					indiv_transfer.setInstn_id(acctsPayableMerchId);
				}else{
					fundRequest.setStatus(AATMAConstants.FAILED);
					fundRequest.setResp_code(PortalException.getCode(PortalException.DUPLICATE_REQUEST_ID));
					fundRequest.setResp_msg(PortalException.getDescription(PortalException.DUPLICATE_REQUEST_ID));
				}
			}
			if(!one_valid_request_found){
				throw new PortalException(PortalException.NO_VALID_REQUEST_FOUND);
			}
		}
		return transfer_list;
	}
}
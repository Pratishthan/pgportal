package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ResendFeeReqDTO;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("ResendFeeReq")
public class ResendFeeReq  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;
		@Autowired
		UIService uiService;
		static Logger log = Logger.getLogger(ResendFeeReq.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
			log.info("resend school fee req : Create Auth Object");
			ResendFeeReqDTO sch_DTO= (ResendFeeReqDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(sch_DTO.getInstnId());
			authorizeMessageVO.setUserId(sch_DTO.getUserId());
			authorizeMessageVO.setToken(sch_DTO.getToken());
			String hashInput=sch_DTO.getToken()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getInstnId()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getUserId();
			authorizeMessageVO.setHashInput(hashInput);
			log.info("resend school fee req : Create Auth Object completed");
			return authorizeMessageVO;

		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("resend school fee req : start validation");

			ResendFeeReqDTO sch_DTO= (ResendFeeReqDTO)ioMessage;
			log.info("resend school fee req: start validation__ " + sch_DTO.toString());

			if (sch_DTO.getToken() == null){
				sch_DTO.setToken("");
			}
			if (sch_DTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (sch_DTO.getInstnId() == null || sch_DTO.getInstnId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (sch_DTO.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (sch_DTO.getUserId() == null ){
				sch_DTO.setUserId("");
			}
			if (sch_DTO.getUserId().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if (sch_DTO.getPaymentReference() == null || sch_DTO.getPaymentReference().trim().isEmpty()){
				throw new PortalException(PortalException.PAYMENT_REFERENCE_MANDATORY);
			}
			if (sch_DTO.getReceiptResend() == null || sch_DTO.getReceiptResend().trim().isEmpty()){
				sch_DTO.setReceiptResend("N");
			}
			log.info("resend school fee req  : completed validation"+sch_DTO);
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			ResendFeeReqDTO sch_DTO= (ResendFeeReqDTO)ioMessage;
			ArrayList<FeeMasterTable> feeData = (ArrayList<FeeMasterTable>) uautDAO.fetchFeeData(sch_DTO.getPaymentReference(),sch_DTO.getInstnId());
			if(feeData == null || feeData.isEmpty()){
				throw new PortalException(PortalException.NO_FEE_DATA_PRESENT);
			}
			ArrayList<FeesComponentTable> feesData = (ArrayList<FeesComponentTable>) uautDAO.fetchFeesData(feeData.get(0).getSer_no(), sch_DTO.getInstnId());
			
			if(feeData.get(0).getGuardian_email() == null || feeData.get(0).getGuardian_email().trim().isEmpty()){
				throw new PortalException(PortalException.NO_GUARDIAN_EMAIL_PRESENT);
			}
			Boolean stat;
			if(sch_DTO.getReceiptResend().equals("Y")){
				stat = uiService.sendFeeNotification(feesData, feeData.get(0),Constants.FEE_RECIPT_NOTIF_ID);
			}else{
				stat = uiService.sendFeeNotification(feesData, feeData.get(0),Constants.FEE_REQ_NOTIF_ID);
			}
			if(stat){
				sch_DTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
				sch_DTO.setRespMsg("Email Resent to "+feeData.get(0).getGuardian_email());
			}else{
				sch_DTO.setRespCode(PortalException.getCode(PortalException.NOT_SETUP));
				sch_DTO.setRespMsg(PortalException.getDescription(PortalException.NOT_SETUP));
			}
			return sch_DTO;
			}
	}


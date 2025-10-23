package com.fonepaisa.fpportal.handler;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.InquireReversalDTO;
import com.fonepaisa.fpportal.dto.Payout_indiv_detail;
import com.fonepaisa.fpportal.dto.ProcessReversalRequestDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

@Service("InquireReversalHandler")
public class InquireReversalHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(InquireReversalHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("InquireReversal request : Create Auth Object");
		InquireReversalDTO inquire = (InquireReversalDTO) ioMessage;
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();  
		if(inquire.getSign() == null || inquire.getSign() == ""){
			authorizeMessageVO.setInstnId(inquire.getInstn_id());
			authorizeMessageVO.setUserId(inquire.getUser_id());
			authorizeMessageVO.setToken(inquire.getToken());
			String hashInput=inquire.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=inquire.getFmt_user_id();
			
			MessageSignatory signatory = new MessageSignatory();
			try {
				log.info("MerchantPayoutInquire :authorizing");
				authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
			}
			catch (Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
			authorizeMessageVO.setHashInput(hashInput);
			log.info("MerchantPayoutInquire : Create Auth Object completed");
			return authorizeMessageVO;
	}
	else{
			authorizeMessageVO.setInstnId(inquire.getId());
			authorizeMessageVO.setUserId("");
			authorizeMessageVO.setMsgHash(inquire.getSign());
			String hashInput=inquire.getId()+Constants.HASH_DELIMITER;
			authorizeMessageVO.setHashInput(hashInput);
			log.info("MerchantPayoutInquire : Create Auth Object completed");
			return authorizeMessageVO;				
		}
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("InquireReversal request : start validation");
		InquireReversalDTO request = (InquireReversalDTO) ioMessage;
		if(request.getSign() != null && request.getSign() != ""){
			if(!(!valid(request.getInvoice_id()) || !valid(request.getOrig_pay_ref()) || !valid(request.getRev_pay_ref()))){
				throw new PortalException(PortalException.REVERSAL_INQUIRE_INVALID);
			}
			if(request.getRev_pay_ref() != null && (request.getRev_pay_ref().trim().isEmpty() || Pattern.compile("[\"';,#]").matcher(request.getRev_pay_ref()).find())){
				throw new PortalException(PortalException.REV_PAY_REF_ID_INVALID);
			}
			if(request.getInvoice_id() != null && (request.getInvoice_id().trim().isEmpty() || Pattern.compile("[\"';,#]").matcher(request.getInvoice_id()).find())){
				throw new PortalException(PortalException.INVOICE_ID_INVALID);
			}
			if(request.getOrig_pay_ref() != null && (request.getOrig_pay_ref().trim().isEmpty() || Pattern.compile("[\"';,#]").matcher(request.getOrig_pay_ref()).find())){
				throw new PortalException(PortalException.ORIG_PAY_REF_ID_INVALID);
			}
			if (valid(request.getId())){
				throw new PortalException(PortalException.INVALID_PROG_ID);
			}
			return;
		}
		if(request.getMerchant_id() != null && request.getMerchant_id() != ""){
			if( valid(request.getMerchant_id())){
				throw new PortalException(PortalException.INVALID_MERCHANTID);
			}
		}else{
			request.setMerchant_id(request.getInstn_id());
		}
		if (request.getStart_date() > request.getEnd_date()) {
			throw new PortalException(PortalException.INVALID_DATE_RANGE);
		}
		log.info("InquireReversal request : end validation");
	}
	private boolean valid(String string) {
		return (string == "" || string == null || Pattern.compile("[\"';,#]").matcher(string).find());
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("InquireReversal request : start process");
		InquireReversalDTO request = (InquireReversalDTO) ioMessage;
		InquireReversalDTO response = uautDAO.fetchReversalList(request);
		log.info("InquireReversal request : end process");
		return response;
	}

}

package com.fonepaisa.fpportal.handler;

import java.util.Date;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ProcessReversalRequestDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.dto.process.ReversalList;
import com.fonepaisa.portal.exception.PortalException;

@Service("reversalRequest")
public class ReversalRequestHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	static Logger log = Logger.getLogger(ReversalRequestHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("ReversePayment : Create Auth Object");
		ProcessReversalRequestDTO processReversalRequestVO = (ProcessReversalRequestDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(processReversalRequestVO.getInstn_id());
		authorizeMessageVO.setUserId(processReversalRequestVO.getUser_id());
		authorizeMessageVO.setToken(processReversalRequestVO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		
		String hashInput= (new Date()).toString() + Constants.HASH_DELIMITER;
		hashInput += processReversalRequestVO.getUser_id();
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("ReversePayment : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("ReversePayment : start validation");
		ProcessReversalRequestDTO request = (ProcessReversalRequestDTO)ioMessage;
		for(int i=0;i<request.getRev_pro_list().size();i++){
			ReversalList revrese = request.getRev_pro_list().get(i);
			log.info(revrese.getRev_pay_ref());
			if(revrese.getRev_pay_ref() == null || revrese.getRev_pay_ref() == "" ){
				throw new PortalException(PortalException.INVALID_PAY_REF);
			}
			if(revrese.getAction() == null || revrese.getAction() == "" || revrese.getAction().length() != 1 ){
				throw new PortalException(PortalException.INVALID_ACTION);
			}
			//Approval action can only be done by operation team.
			if(revrese.getAction().contains("A")){
				if(!(revrese.getAction().contains("A") &&	uautDAO.isOperations(request.getInstn_id()))){
					throw new PortalException(PortalException.INVALID_ACTION);
				}
			}
		}
		if(request.getMerchant_id() == null || request.getMerchant_id() =="" || Pattern.compile("[\"';,#]").matcher(request.getMerchant_id()).find()){
			throw new PortalException(PortalException.INVALID_MERCHANTID);
		}
		log.info("ReversePayment : end validation");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("ReversePayment : start processing");
		ProcessReversalRequestDTO request = (ProcessReversalRequestDTO) ioMessage;
		ProcessReversalRequestDTO response = null;
		for(int i=0;i<request.getRev_pro_list().size();i++){
			ReversalList revrese = request.getRev_pro_list().get(i);
				request.setAction(revrese.getAction());
				request.setRev_pay_ref(revrese.getRev_pay_ref());
				response = aatmaRequestsUtil.processReversalRequest(request,uautDAO);
				revrese.setResp_code(response.getResp_code());
				revrese.setResp_msg(response.getResp_msg());
		}
		response.setRev_pay_ref("");
		response.setAction("");
		log.info("ReversePayment : end processing");
		return response;
	}

}

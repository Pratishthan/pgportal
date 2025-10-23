package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.SplitTranInquireDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

@Service("SplitTranInquireHandler")
public class SplitTranInquireHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(SplitTranInquireHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("SplitTranInquireHandler : Create Auth Object started");
		SplitTranInquireDTO splitTranInquire =(SplitTranInquireDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(splitTranInquire.getInstn_id());
		authorizeMessageVO.setUserId(splitTranInquire.getUser_id());
		authorizeMessageVO.setToken(splitTranInquire.getToken());
		String hashInput=splitTranInquire.getToken()+Constants.HASH_DELIMITER;
		hashInput+=splitTranInquire.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=splitTranInquire.getUser_id()+Constants.HASH_DELIMITER;
		hashInput+=splitTranInquire.getFmt_user_id();
		authorizeMessageVO.setHashInput(hashInput);
		log.info("SplitTranInquireHandler : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		// TODO Auto-generated method stub
		log.info("SplitTranInquireHandler : validation started");
		SplitTranInquireDTO splitTranInquire =(SplitTranInquireDTO)ioMessage;
		log.info("SplitTranInquireHandler : validation completed");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		// TODO Auto-generated method stub
		log.info("SplitTranInquireHandler : process started");
		SplitTranInquireDTO splitTranInquire =(SplitTranInquireDTO)ioMessage;
		splitTranInquire.setTran_list(uautDAO.splitTransInquiry(splitTranInquire));
		log.info("SplitTranInquireHandler : process completed");
		return splitTranInquire;
	}

}

package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchAutoSuggestDTO;
import com.fonepaisa.fpportal.dto.FetchSchoolDataDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("Fetch_autosuggest_handler")
public class FetchAutoSuggestHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(FetchAutoSuggestHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("fetch auto suggest  handler : Create Auth Object");
		FetchAutoSuggestDTO request = (FetchAutoSuggestDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(request.getInstn_id());
		authorizeMessageVO.setUserId(request.getUser_id());
		authorizeMessageVO.setToken(request.getToken());
		authorizeMessageVO.setFmtUserId(request.getFmt_user_id());
		String hashInput=request.getToken()+Constants.HASH_DELIMITER;
		hashInput+=request.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=request.getUser_id();
		authorizeMessageVO.setHashInput(hashInput);
		log.info("fetch auto suggest handler : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		// TODO Auto-generated method stub
		log.info("fetch auto suggest  handler : Start validation");
		FetchAutoSuggestDTO request = (FetchAutoSuggestDTO)ioMessage;
		log.info("fetch auto suggest  handler : end validation");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		// TODO Auto-generated method stub
		log.info("fetch auto suggest  handler : Start process");
		FetchAutoSuggestDTO request = (FetchAutoSuggestDTO)ioMessage;
		request = uautDAO.getAutoSuggestData(request);
		log.info("fetch auto suggest  handler : end process");
		return request;
	}

}

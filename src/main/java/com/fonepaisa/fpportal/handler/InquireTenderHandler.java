package com.fonepaisa.fpportal.handler;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.CreateTenderDTO;
import com.fonepaisa.fpportal.dto.InquireTenderDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service("InquireTenderHandler")
public class InquireTenderHandler implements ServiceRequestHandlerInterface {
    @Autowired
    private UautDAO uautDAO;
    @Autowired
    private DBHelperDAO dbHelperDAO;
    @Autowired
    private ServiceRequestHandler serviceRequestHandler;
    @Autowired
    private AATMARequestsUtil aatmaRequestsUtil;
    static Logger log = Logger.getLogger(CreateTenderHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("Inquire Tender Handler: Create Auth Object"+ioMessage);
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		InquireTenderDTO inquire = (InquireTenderDTO)ioMessage; 
		authorizeMessageVO.setInstnId(inquire.getInstn_id());
		authorizeMessageVO.setUserId(inquire.getUser_id());
		authorizeMessageVO.setFmtUserId(inquire.getFmt_user_id());
		authorizeMessageVO.setToken(inquire.getToken());
		log.info("Inquire Tender Handler : End Auth Object"+authorizeMessageVO);
		return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Inquire Tender Handler : start validation"+ioMessage);
		InquireTenderDTO request = (InquireTenderDTO)ioMessage;
		if(request.getInstn_id() == null || !CommonUtil.validateInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(request.getToken() == null || request.getToken().length() != TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(request.getUser_id() == null || !CommonUtil.validateInput(request.getUser_id(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if(request.getFmt_user_id() == null || !CommonUtil.validateInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.FMT_ID_MANDATORY);
		}
		if(request.getMerchant_id() != null){
			if( !CommonUtil.validateInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
				throw new PortalException(PortalException.INVALID_MERCHANT_ID);
			}
		}else{
			request.setMerchant_id(request.getInstn_id());
		}
		if(request.getPurpose() == null || !CommonUtil.validateInput(request.getPurpose().toString(),TypeConstants.STATUS_LENGTH)){
			throw new PortalException(PortalException.INVALID_STATUS);
		}
		log.info("Inquire Tender Handler : end validation"+request);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException{
		log.info("Inquire Tender Handler : start process "+ioMessage);
		InquireTenderDTO request = (InquireTenderDTO)ioMessage;
		if(request.getPurpose().equals(Constants.CLOSE)){
			request.setTender_list(dbHelperDAO.inquireTender(null,request.getMerchant_id(),Constants.CLOSE,null,Constants.NO));
		}else if(request.getPurpose().equals(Constants.VERIFY)){
			request.setTender_list(dbHelperDAO.inquireTender(null,request.getMerchant_id(),Constants.VERIFY,request.getUser_id(),Constants.NO));
		}else if(request.getPurpose().equals(Constants.CLOSED)){
			request.setTender_list(dbHelperDAO.inquireTender(null,request.getMerchant_id(),Constants.CLOSED,null,null));
		}else if(request.getPurpose().equals(Constants.AWARD)){
			//fetch all the tender which got closed and not got awarded
			request.setTender_list(dbHelperDAO.inquireTender(null,request.getMerchant_id(),Constants.CLOSED,null,Constants.NO));
		}else if(request.getPurpose().equals(Constants.AWARDED)){
			//fetch all the tender which got closed and got awarded
			request.setTender_list(dbHelperDAO.inquireTender(null,request.getMerchant_id(),Constants.CLOSED,null,Constants.YES));
		}
		if(request.getTender_list() != null){
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}else{
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}
		log.info("Inquire Tender Handler : end process "+request);
		return request;
	}
}

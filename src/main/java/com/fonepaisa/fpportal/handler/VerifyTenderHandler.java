package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.VerifyTenderDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.MerchantTender;
import com.fonepaisa.portal.exception.PortalException;
@Service("VerifyTenderHandler")
public class VerifyTenderHandler implements ServiceRequestHandlerInterface {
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
		log.info("Verify Tender Handler: Create Auth Object"+ioMessage);
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		VerifyTenderDTO inquire = (VerifyTenderDTO)ioMessage; 
		authorizeMessageVO.setInstnId(inquire.getInstn_id());
		authorizeMessageVO.setUserId(inquire.getUser_id());
		authorizeMessageVO.setFmtUserId(inquire.getFmt_user_id());
		authorizeMessageVO.setToken(inquire.getToken());
		log.info("Create Tender Handler : End Auth Object"+authorizeMessageVO);
		return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Create Tender Handler : start validation"+ioMessage);
		VerifyTenderDTO request = (VerifyTenderDTO)ioMessage;
		if(request.getInstn_id() == null || !CommonUtil.validateInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(request.getMerchant_id() == null){
			if(!CommonUtil.validateInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH)){
				throw new PortalException(PortalException.MERCHANT_ID_INVALID);
			}
		}else{
			request.setMerchant_id(request.getInstn_id());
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
		if(request.getStatus() == null || request.getStatus().trim().isEmpty()){
			throw new PortalException(PortalException.STATUS_MANDATORY);
		}
		log.info("Create Tender Handler : end validation"+request);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException{
		log.info("Create Tender Handler : start process "+ioMessage);
		VerifyTenderDTO request = (VerifyTenderDTO)ioMessage;
		
		ArrayList<MerchantTender> tender_list = dbHelperDAO.inquireTender(request.getTender_id(),request.getInstn_id(),null,null, null);
		if(tender_list == null){
			throw new PortalException(PortalException.NOT_EXIST_TENDER);
		}
		else if(tender_list.size() == 1){
			Date db_date = uautDAO.getDBDate();
			MerchantTender tender = tender_list.get(0);
			if(request.getStatus().equals(Constants.CLOSE)){
				tender.setEnd_date(db_date);
			}else if(request.getStatus().equals(Constants.VERIFY)){
				if(tender.getCreated_by().equals(request.getUser_id())){
					throw new PortalException(PortalException.INVALID_USER_VERIFY);
				}
				if(tender.getIs_verified() == 'Y'){
					throw new PortalException(PortalException.TENDER_ALREADY_VERIFY); 
				}
				tender.setIs_verified('Y');
			}
			tender.setMod_count(tender.getMod_count()+1);
			tender.setLast_edited_at(db_date);
			tender.setLast_edited_by(request.getInstn_id()+"-"+request.getUser_id());
			if(uautDAO.insertOrUpdateRecord(tender, AATMAConstants.UPDATE)){
				request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}else{
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}
		else if(tender_list.size() > 1){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		log.info("Create Tender Handler : end process "+request);
		return request;
	}
}

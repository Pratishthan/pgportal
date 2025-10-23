package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ModifyTenderDTO;
import com.fonepaisa.fpportal.entity.BidderMasterTable;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.MerchantTender;
import com.fonepaisa.portal.exception.PortalException;
@Service("ModifyTenderHandler")
public class ModifyTenderHandler implements ServiceRequestHandlerInterface {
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
		log.info("Modify Tender Handler: Create Auth Object"+ioMessage);
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		ModifyTenderDTO inquire = (ModifyTenderDTO)ioMessage; 
		authorizeMessageVO.setInstnId(inquire.getInstn_id());
		authorizeMessageVO.setUserId(inquire.getUser_id());
		authorizeMessageVO.setFmtUserId(inquire.getFmt_user_id());
		authorizeMessageVO.setToken(inquire.getToken());
		log.info("Modif Tender Handler : End Auth Object"+authorizeMessageVO);
		return authorizeMessageVO;
	}
	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Modify Tender Handler : start validation"+ioMessage);
		ModifyTenderDTO request = (ModifyTenderDTO)ioMessage;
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
		log.info("Modify Tender Handler : end validation"+request);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException{
		log.info("Modify Tender Handler : start process "+ioMessage);
		ModifyTenderDTO request = (ModifyTenderDTO)ioMessage;

		ArrayList<MerchantTender> tender_list = dbHelperDAO.inquireTender(request.getTender_id(),request.getInstn_id(),null,null,null);
		if(tender_list == null){
			throw new PortalException(PortalException.NOT_EXIST_TENDER);
		}
		else if(tender_list.size() == 1){
			Date db_date = uautDAO.getDBDate();
			MerchantTender tender = tender_list.get(0);
			if(request.getStatus().equals(Constants.CLOSE)){
				if(tender.getEnd_date().getTime() < db_date.getTime()){
					throw new PortalException(PortalException.TENDER_ALREADY_CLOSED);
				}
				tender.setEnd_date(db_date);
			}else if(request.getStatus().equals(Constants.AWARD)){
				log.info("Tender Award Status "+tender.getAward_status().equals(Constants.Y));
				if(tender.getAward_status().equals(Constants.Y)){
					throw new PortalException(PortalException.TENDER_ALREADY_AWARDED);
				}else{
					tender.setAdnl_info(store_bidder_information(tender.getAdnl_info(),request));
					tender.setAward_date(db_date);
					tender.setAward_status(Constants.Y);
				}
			}else if(request.getStatus().equals(Constants.VERIFY)){
				if(tender.getCreated_by().equals(request.getUser_id())){
					throw new PortalException(PortalException.INVALID_USER_VERIFY);
				}
				if(tender.getIs_verified().equals(Constants.Y)){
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
		log.info("Modify Tender Handler : end process "+request);
		return request;
	}
	private String store_bidder_information(String adnl_info, ModifyTenderDTO request)throws PortalException { 
		JSONParser json_parser = new JSONParser();
		JSONObject addnl_info_obj = new JSONObject();
		
		if(adnl_info != null){
			try{
				addnl_info_obj = (JSONObject)json_parser.parse(adnl_info);
			}catch(ParseException e){
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}
		if(request.getBidder_id_list() == null || request.getBidder_id_list().isEmpty()){
			throw new PortalException(PortalException.BIDDER_ID_MANDATORY);
		}else{
			JSONArray bidder_id_list = new JSONArray();
			for(String bidder_id:request.getBidder_id_list()){
				BidderMasterTable bmt=dbHelperDAO.getBidderInfo(bidder_id);
				if(bmt==null){
					throw new PortalException(PortalException.BIDDER_ID_NOT_FOUND);
				}else{
					JSONObject bidder_info = new JSONObject();
					bidder_info.put(Constants.ID,bidder_id);
					bidder_info.put(AATMAConstants.NAME,bmt.getName());
					bidder_id_list.add(bidder_info);
				}
			}
			addnl_info_obj.put(Constants.BIDDER_ID_LIST,bidder_id_list);
			return addnl_info_obj.toJSONString();
		}
	}
}

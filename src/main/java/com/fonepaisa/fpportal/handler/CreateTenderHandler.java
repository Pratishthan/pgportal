package com.fonepaisa.fpportal.handler;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.CreateTenderDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.MerchantTender;
import com.fonepaisa.portal.exception.PortalException;
@Service("CreateTenderHandler")
public class CreateTenderHandler implements ServiceRequestHandlerInterface{
    @Autowired
    private DBHelperDAO dbHelperDAO;
    @Autowired
    private UautDAO uautDAO;
    @Autowired
    private ServiceRequestHandler serviceRequestHandler;
    @Autowired
    private AATMARequestsUtil aatmaRequestsUtil;
    static SimpleDateFormat dateFormat = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
    static Logger log = Logger.getLogger(CreateTenderHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("Create Tender Handler: Create Auth Object"+ioMessage);
		AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
		CreateTenderDTO inquire = (CreateTenderDTO)ioMessage; 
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
		CreateTenderDTO request = (CreateTenderDTO)ioMessage;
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
		if(request.getTender_id() == null || !CommonUtil.validateInput(request.getTender_id(),TypeConstants.USER_ID_LENGTH)){
			throw new PortalException(PortalException.INVALID_TENDER_ID);
		}
		if(request.getMerchant_id() != null){
			if(!CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH)){
				throw new PortalException(PortalException.MERCHANT_ID_INVALID);
			}
		}else{
			request.setMerchant_id(request.getInstn_id());
		}
		Date startDateJava = null;
		Date endDateJava = null;
		dateFormat.setLenient(false);
		if(request.getStart_date() != null && !request.getStart_date().isEmpty()){
			if(request.getStart_date().length() != Constants.DATE_TIME_FORMAT.length()){
				throw new PortalException(PortalException.START_DATE_INVALID);
			}
			dateFormat.setLenient(false);
		    try{
		    	startDateJava = dateFormat.parse(request.getStart_date());
		    }
		    catch(Exception e){
		    	throw new PortalException(PortalException.START_DATE_INVALID);
		    }
		}
		if(request.getEnd_date() != null && !request.getEnd_date().isEmpty()){
			if(request.getEnd_date().length() != Constants.DATE_TIME_FORMAT.length()){
				throw new PortalException(PortalException.END_DATE_INVALID);
			}
		    try{
		    	endDateJava = dateFormat.parse(request.getEnd_date());
		    }
		    catch(Exception e){
		    	throw new PortalException(PortalException.END_DATE_INVALID);
		    }
		}
		if(startDateJava != null && endDateJava != null){
			    long diff = startDateJava.getTime() - endDateJava.getTime();
			    long x = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
			    log.info("Number of days"+x);
			    if(endDateJava.compareTo(startDateJava) == -1){
					throw new PortalException(PortalException.INVALID_DATE_RANGE);
				}
		} 
		if(startDateJava == null || endDateJava == null){
			throw new PortalException(PortalException.INVALID_DATE_RANGE);
		}
		if(request.getFee() == null || request.getFee().trim().isEmpty()){
		}else{
			JSONParser parser = new JSONParser();
			JSONArray arr = null;
			try {
				arr = (JSONArray)parser.parse(request.getFee());
				for(int i=0;i<arr.size();i++){
					JSONObject fee = (JSONObject)arr.get(i);
					System.out.println(fee);
					System.out.println(fee.get("amount"));
					Double amount = Double.valueOf((String)fee.get("amount")); 
					System.out.println(amount);
					System.out.println(fee.get("name"));
					log.info(fee.get("type"));
					fee.put("code", String.format("%3s",(new Integer(i))).replace(' ', '0'));
				}
			} catch (org.json.simple.parser.ParseException e) {
				e.printStackTrace();
				throw new PortalException(PortalException.INVALID_FEE_STRUCTURE);
			}
			catch (Exception e) {
				e.printStackTrace();
				throw new PortalException(PortalException.INVALID_FEE_STRUCTURE);
			}
			System.out.println(arr.toJSONString());
			request.setFee(arr.toJSONString());
		}
		log.info("Create Tender Handler : end validation"+request);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException{
		log.info("Create Tender Handler : start process "+ioMessage );
		CreateTenderDTO request = (CreateTenderDTO)ioMessage;
		dateFormat.setLenient(false);
		ArrayList<MerchantTender> tender_list = dbHelperDAO.inquireTender(request.getTender_id(), request.getMerchant_id(), null,null,null);
		log.info("List fetched from query "+tender_list);
		if(tender_list == null || tender_list.size() == 0){
			MerchantTender tender = new MerchantTender();
			tender.setTender_id(request.getTender_id());
			tender.setName(request.getName());
			tender.setDescription(request.getDescription());
			tender.setFees(request.getFee());
			tender.setCreated_at(uautDAO.getDBDate());
			tender.setCreated_by(request.getUser_id());
			tender.setMod_count(new Integer(0));
			tender.setIs_verified(Constants.N);
			tender.setAward_status(Constants.N);
			tender.setMerchant_id(request.getMerchant_id());
			try {
				tender.setStart_date(dateFormat.parse(request.getStart_date().trim()));
				tender.setEnd_date(dateFormat.parse(request.getEnd_date().trim()));
			} catch (ParseException e){
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
			tender.setSrl_num(new Integer(uautDAO.getSequenceNum(AATMAConstants.MERCHANT_TENDER_SEQUNCE)));
			if(uautDAO.insertOrUpdateRecord(tender, AATMAConstants.INSERT)){
				request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
				log.info("Tender has been saved");
			}else{
				log.info("Tender has not been saved");
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}else{
			log.info("Tender already exist");
			throw new PortalException(PortalException.TENDER_EXIST_ALREADY);
		}
		log.info("Create Tender Handler : end process "+request);
		return request;
	}
}

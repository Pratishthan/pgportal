package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.Date;

import org.apache.commons.lang3.math.NumberUtils;



import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cloudinary.utils.StringUtils;
import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.AggrSumEpgid;
import com.fonepaisa.fpportal.dto.FetchEpgAggrSumDTO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("fetchEpgAggrSumHandler")
public class FetchEpgAggrSumHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(ActivateUserHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("FetchEpgAggrSumHandler : Create Auth Object");
		FetchEpgAggrSumDTO activateDTO= (FetchEpgAggrSumDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(activateDTO.getInstn_id());
		authorizeMessageVO.setUserId(activateDTO.getUser_id());
		authorizeMessageVO.setToken(activateDTO.getToken());
		authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
		
		String hashInput=activateDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=activateDTO.getInstn_id()+Constants.HASH_DELIMITER;
		
		
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("Fetch EPG Aggr Sum : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Fetch EPGID : start validation");
		FetchEpgAggrSumDTO fetchEpgAggrSumDTO= (FetchEpgAggrSumDTO)ioMessage;
		if(fetchEpgAggrSumDTO.getInstn_id()==null || fetchEpgAggrSumDTO.getInstn_id().equals("")){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if(fetchEpgAggrSumDTO.getUser_id()==null || fetchEpgAggrSumDTO.getUser_id().equals("")){
			throw new PortalException(PortalException.USER_ID_MANDATORY);
		}
		if(fetchEpgAggrSumDTO.getToken()==null || fetchEpgAggrSumDTO.getToken().equals("")){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		Pattern pattern = Pattern.compile("[a-zA-Z0-9\\s]*");
		Matcher matcher;
		
		matcher = pattern.matcher(fetchEpgAggrSumDTO.getEpgid());
		if(!(fetchEpgAggrSumDTO.getEpgid()==null || fetchEpgAggrSumDTO.getEpgid().equals(""))){
			if(!matcher.matches() || fetchEpgAggrSumDTO.getEpgid().length() == 1 ||
			 NumberUtils.isNumber(fetchEpgAggrSumDTO.getEpgid()) || StringUtils.isBlank(fetchEpgAggrSumDTO.getEpgid())){
				throw new PortalException(PortalException.EPGID_INVALID);
			}
			
		}

		SimpleDateFormat epgaggr_fetch = new SimpleDateFormat(Constants.RECON_REQ_DF);
		epgaggr_fetch.setLenient(false);
		Date to;
		Date from;		
		if(fetchEpgAggrSumDTO.getFromDate()==null || fetchEpgAggrSumDTO.getFromDate().equals("")){
			throw new PortalException(PortalException.FROM_DATE_MANDATORY);
		}else{try{
			from = epgaggr_fetch.parse(fetchEpgAggrSumDTO.getFromDate());
		}catch(Exception e){
			throw new PortalException(PortalException.FROM_DATE_INVALID);
		}
		}
		SimpleDateFormat epgaggr_fetch_2 = new SimpleDateFormat(Constants.RECON_REQ_DF);
		epgaggr_fetch_2.setLenient(false);
		if(fetchEpgAggrSumDTO.getToDate()==null || fetchEpgAggrSumDTO.getToDate().equals("")){
			throw new PortalException(PortalException.TO_DATE_MANDATORY);
		}else{try{
			to= epgaggr_fetch_2.parse(fetchEpgAggrSumDTO.getToDate());
		}catch(Exception e){
			throw new PortalException(PortalException.TO_DATE_INVALID);
		}
		}
		if(from.compareTo(to) > 0){
			throw new PortalException(PortalException.INVALID_DATE_RANGE);
		}
		log.info("Fetch Epg Aggr Sum : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("FetchEpgidDTO : start process");
		  
		FetchEpgAggrSumDTO fetchEpgAggrSumDTO = (FetchEpgAggrSumDTO)ioMessage;
		try{
		ArrayList<AggrSumEpgid> arr = uautDAO.fetchEPGSum(fetchEpgAggrSumDTO.getFromDate() , fetchEpgAggrSumDTO.getToDate() ,fetchEpgAggrSumDTO.getEpgid() );
		log.debug("array size  "+arr.size());
		
		fetchEpgAggrSumDTO.setAggrSum(arr);
		
		return fetchEpgAggrSumDTO;

		}catch(ParseException e){
			throw new PortalException(PortalException.EPGM_ERROR);
		}

	}

}

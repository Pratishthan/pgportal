package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

import org.apache.commons.lang3.math.NumberUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cloudinary.utils.StringUtils;
import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchReconTrxnListDTO;
import com.fonepaisa.fpportal.dto.ReconTrnxnList;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;
@Service("fetchEpgTrxn")
public class FetchEpgTrxnHandler implements ServiceRequestHandlerInterface{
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
		log.info("FetchEpgTrxnHandler : Create Auth Object");
		FetchReconTrxnListDTO activateDTO= (FetchReconTrxnListDTO)ioMessage;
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
		log.info("Fetch EPGID : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("Fetch EPG Transactions : start validation");
		FetchReconTrxnListDTO fetchReconTrxnListDTO= (FetchReconTrxnListDTO)ioMessage;
		if(fetchReconTrxnListDTO.getInstn_id()==null || fetchReconTrxnListDTO.getInstn_id().equals("")){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if(fetchReconTrxnListDTO.getUser_id()==null || fetchReconTrxnListDTO.getUser_id().equals("")){
			throw new PortalException(PortalException.USER_ID_MANDATORY);
		}
		if(fetchReconTrxnListDTO.getToken()==null || fetchReconTrxnListDTO.getToken().equals("")){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		Pattern pattern = Pattern.compile("[a-zA-Z0-9\\s]*");
		Matcher matcher;
		
		matcher = pattern.matcher(fetchReconTrxnListDTO.getEpgid());
		if(!(fetchReconTrxnListDTO.getEpgid()==null || fetchReconTrxnListDTO.getEpgid().equals(""))){
			if(!matcher.matches() || fetchReconTrxnListDTO.getEpgid().length() == 1 ||
			 NumberUtils.isNumber(fetchReconTrxnListDTO.getEpgid()) || StringUtils.isBlank(fetchReconTrxnListDTO.getEpgid())){
				throw new PortalException(PortalException.EPGID_INVALID);
			}
			
		}
		SimpleDateFormat epgaggr_fetch = new SimpleDateFormat(Constants.RECON_REQ_DF);
		epgaggr_fetch.setLenient(false);
		
		if(fetchReconTrxnListDTO.getXfer_date()==null || fetchReconTrxnListDTO.getXfer_date().equals("")){
			throw new PortalException(PortalException.DATE_MANDATORY);
		}else{try{
			epgaggr_fetch.parse(fetchReconTrxnListDTO.getXfer_date());
		}catch(Exception e){
			throw new PortalException(PortalException.DATE_LENGTH_INVALID);
		}
		}
		if(fetchReconTrxnListDTO.getEpgid()==null || fetchReconTrxnListDTO.getEpgid().equals("")){
			throw new PortalException(PortalException.EPG_MANDATORY);
		}
		
		log.info("Fetch Epg Trxn : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("FetchReconTrxnListDTO : start process");
		  
		FetchReconTrxnListDTO fetchReconTrxnListDTO = (FetchReconTrxnListDTO)ioMessage;
		ArrayList<ReconTrnxnList> arr = uautDAO.fetchEPGTrxn(fetchReconTrxnListDTO.getXfer_date() , fetchReconTrxnListDTO.getEpgid());
		fetchReconTrxnListDTO.setTrxn(arr);
		
		return fetchReconTrxnListDTO;

	}

}

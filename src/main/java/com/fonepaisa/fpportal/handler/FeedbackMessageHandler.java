package com.fonepaisa.fpportal.handler;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.ContactFeedbackDTO;
import com.fonepaisa.fpportal.dto.ExtPgRefDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;
import com.microsoft.schemas.office.x2006.encryption.CTKeyEncryptor.Uri;
@Service("feedbackMessageHandler")
public class FeedbackMessageHandler  implements ServiceRequestHandlerInterface{
    @Autowired
    private UautDAO uautDAO;
    @Autowired
    private ServiceRequestHandler serviceRequestHandler;
    @Autowired
    private AATMARequestsUtil aatmaRequestsUtil;
    private final String USER_AGENT = "Mozilla/5.0";
    static Logger log = Logger.getLogger(FeedbackMessageHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		    log.info("FeedbackMessageHandler: Create Auth Object");
		    ContactFeedbackDTO request = (ContactFeedbackDTO)ioMessage;
            AuthorizeMessageVO authorizeMessageVO = new AuthorizeMessageVO();
            authorizeMessageVO.setInstnId(request.getInstn_id());
            authorizeMessageVO.setUserId(request.getUser_id());
            authorizeMessageVO.setToken(request.getToken());
            authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
            String hashInput=request.getToken()+Constants.HASH_DELIMITER;
            hashInput += request.getInstn_id()+Constants.HASH_DELIMITER;
            hashInput += request.getUser_id();
            MessageSignatory signatory = new MessageSignatory();
            try {
                    authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
            }
            catch (Exception e){
                    e.printStackTrace();
                    throw new PortalException(PortalException.NOT_SETUP);
            }
            authorizeMessageVO.setHashInput(hashInput);
            log.info("FeedbackMessageHandler : Create Auth Object completed");
            return authorizeMessageVO;}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("FeedbackMessageHandler : started validation");
		ContactFeedbackDTO request = (ContactFeedbackDTO)ioMessage;
		if(request.getInstn_id() == null || ! CommonUtil.validateInput(request.getInstn_id(),TypeConstants.INSTITUTION_LENGTH )){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(request.getMerchant_id() != null && ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(request.getUser_id() == null || ! CommonUtil.validateInput(request.getUser_id(),TypeConstants.USER_ID_LENGTH )){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if( request.getFmt_user_id() == null || ! CommonUtil.validateInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH )){
			throw new PortalException(PortalException.FMT_ID_MANDATORY);
		}
		if(request.getToken() == null ||   request.getToken().length() != TypeConstants.TOKEN_LENGTH ){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		/*
		if(request.getPrimary_extension() != null && ! CommonUtil.validateInput(request.getToken(),TypeConstants.TOKEN_LENGTH )){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if(request.getToken() != null && ! CommonUtil.validateInput(request.getToken(),TypeConstants.TOKEN_LENGTH )){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}*/
		log.info("FeedbackMessageHandler : Completed validation");
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("FeedbackMessageHandler : started processing");
		ContactFeedbackDTO request = (ContactFeedbackDTO)ioMessage;
		try {
			String url = (new PropertyUtil()).getGodaddyURL();
			if(request.getFile_path() != null){
				url += request.getFile_path();
			}
			if(request.getParameter() != null){
				url += request.getParameter(); 
			}
			String charset = "UTF-8";
			String query  = "";
			if(request.getFrom_date() != null && request.getTo_date()!= null){
				query = String.format("&from_date=%s&to_date=%s",
						URLEncoder.encode(request.getFrom_date(), charset),
					    URLEncoder.encode(request.getTo_date(), charset));
			}
			URL obj = new URL(url + query);
			HttpURLConnection con = (HttpURLConnection) obj.openConnection();
			con.setRequestMethod("GET");
			con.setRequestProperty("User-Agent", USER_AGENT);
			con.setRequestProperty("Password", "test@fonepaisa.com");
			
			int responseCode = con.getResponseCode();
			log.info("\nSending 'GET' request to URL : " + url);
			log.info("Response Code : " + responseCode);
			BufferedReader in = new BufferedReader(
			        new InputStreamReader(con.getInputStream()));
			String inputLine;
			StringBuffer response = new StringBuffer();
			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();
			//log.info(response);
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			request.setResponse_data(response.toString());	
		} catch (Exception e) {
			request.setResp_code(PortalException.getCode(PortalException.NOT_SETUP));
			request.setResp_msg(PortalException.getDescription(PortalException.NOT_SETUP));
			e.printStackTrace();
		}
		log.info("FeedbackMessageHandler : Completed Validation");
		return request;
	}
}

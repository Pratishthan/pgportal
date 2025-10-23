package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.simple.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.NotifyNewMerchantDTO;
import com.fonepaisa.fpportal.service.UIService;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("notifyNewMerch")
public class NotifyNewMerchHandler  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;
		@Autowired
		UIService uiService;
		static Logger log = Logger.getLogger(NotifyNewMerchHandler.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
			log.info("notify new merchant : Create Auth Object");
			NotifyNewMerchantDTO sch_DTO= (NotifyNewMerchantDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(sch_DTO.getInstnId());
			authorizeMessageVO.setUserId(sch_DTO.getUserId());
			authorizeMessageVO.setToken(sch_DTO.getToken());
			String hashInput=sch_DTO.getToken()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getInstnId()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getUserId();
			authorizeMessageVO.setHashInput(hashInput);
			log.info("notify new merchant : Create Auth Object completed");
			return authorizeMessageVO;

		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("notify new merchant : start validation");

			NotifyNewMerchantDTO sch_DTO= (NotifyNewMerchantDTO)ioMessage;
			log.info("notify new merchant: start validation__ " + sch_DTO.toString());

			if (sch_DTO.getToken() == null){
				sch_DTO.setToken("");
			}
			if (sch_DTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (sch_DTO.getInstnId() == null || sch_DTO.getInstnId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (sch_DTO.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (sch_DTO.getUserId() == null ){
				sch_DTO.setUserId("");
			}
			if (sch_DTO.getUserId().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			log.info("notify new merchant  : completed validation"+sch_DTO);
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			NotifyNewMerchantDTO notifMerch = (NotifyNewMerchantDTO)ioMessage;
			try {
				JSONArray jarr = uautDAO.fetchDetailsOfNewMerch(notifMerch);
				Boolean notiified = uiService.sendNotifToMerch(notifMerch, jarr);
				log.info("notify new merchant  : completed process");
				if(notiified){
					notifMerch.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
					notifMerch.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
				}
				else{
					notifMerch.setRespCode(PortalException.getCode(PortalException.NOT_SETUP));
					notifMerch.setRespMsg(PortalException.getDescription(PortalException.NOT_SETUP));
				}
			} catch (JSONException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				notifMerch.setRespCode(PortalException.getCode(PortalException.NOT_SETUP));
				notifMerch.setRespMsg(PortalException.getDescription(PortalException.NOT_SETUP));
			}
			return notifMerch;
		}
	}


package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkCreateUsersDTO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("BulkCreateUsersHandler")
public class BulkCreateUsersHandler implements ServiceRequestHandlerInterface{
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;
		@Autowired
		private BulkProcessCSVFactory bulkProcessCSV;
		@Autowired
	    AsyncCallerService asyncCaller;
		

		static Logger log = Logger.getLogger(BulkCreateUsersHandler.class.getName());

		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
				throws PortalException {
			log.info("bulk create users : Create Auth Object");
			BulkCreateUsersDTO bulkCreateUser= (BulkCreateUsersDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(bulkCreateUser.getInstnId());
			authorizeMessageVO.setUserId(bulkCreateUser.getUserId());
			authorizeMessageVO.setToken(bulkCreateUser.getToken());
			authorizeMessageVO.setDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
			
			String hashInput=bulkCreateUser.getInstnId()+Constants.HASH_DELIMITER;
			hashInput+=bulkCreateUser.getUserId();
			authorizeMessageVO.setHashInput(hashInput);
			log.info("Bulk create users  : Create Auth Object completed");
			return authorizeMessageVO;
		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("Bulk create users : start validation");

			BulkCreateUsersDTO bulkCreateUser= (BulkCreateUsersDTO)ioMessage;
			log.info("Bulk create users : start validation__ " + bulkCreateUser.toString());

			if (bulkCreateUser.getToken() == null){
				bulkCreateUser.setToken("");
			}
			if (bulkCreateUser.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (bulkCreateUser.getInstnId() == null || bulkCreateUser.getInstnId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (bulkCreateUser.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (bulkCreateUser.getUserId() == null ){
				bulkCreateUser.setUserId("");
			}
			if (bulkCreateUser.getUserId().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
		}

		@Override
		public Object process(Object ioMessage) throws PortalException {
			BulkCreateUsersDTO bulkCreateUser= (BulkCreateUsersDTO)ioMessage;
			log.info(bulkCreateUser.toString());
			BulkProcessCSVInterface bulkPrInterface = bulkProcessCSV.getServiceHandler(Constants.BULK_CREATE_USER);
			boolean validated = bulkPrInterface.validate(bulkCreateUser);
			try{
				List<?> lst = bulkPrInterface.fetch(bulkCreateUser, uautDAO);
				log.info("fetched");
				if(lst.size()>0){
					bulkCreateUser.setTotalRecords(lst.size());
					bulkCreateUser.setRespCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
					asyncCaller.processBulkReqInAsync(bulkPrInterface,bulkCreateUser, lst, uautDAO);
				}else{
					bulkCreateUser.setTotalRecords(0);
					bulkCreateUser.setRespCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
				}
			}catch(ParseException e){
				e.printStackTrace();
				bulkCreateUser.setRespCode("7999");
				bulkCreateUser.setRespMsg("SYSTEM!!FAILURE");
				return bulkCreateUser;
			}
			return bulkCreateUser;
		}


}

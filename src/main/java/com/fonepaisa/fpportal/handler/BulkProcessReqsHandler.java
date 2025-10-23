package com.fonepaisa.fpportal.handler;



import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkProcessRequestsDTO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.service.AsyncCallerService;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.ExcelArchiveTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("BulkProcessReqsHandler")
public class BulkProcessReqsHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;
	@Autowired
	private BulkProcessCSVFactory bulkProcessCSV;
	@Autowired
	AsyncCallerService asyncCallerService;

	static Logger log = Logger.getLogger(BulkProcessReqsHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("FetchFrmExcelArchvTableHandler bulkRequests : Create Auth Object");
		BulkProcessRequestsDTO bulkReq=(BulkProcessRequestsDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(bulkReq.getInstnId());
		authorizeMessageVO.setUserId(bulkReq.getUserId());
		authorizeMessageVO.setToken(bulkReq.getToken());
		authorizeMessageVO.setDeviceType(bulkReq.getDeviceType());
		String hashInput=bulkReq.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=bulkReq.getUserId()+Constants.HASH_DELIMITER;
		hashInput+=bulkReq.getEventId()+Constants.HASH_DELIMITER;
		hashInput+=bulkReq.getSerNo()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setMsgHash(bulkReq.getSign());
		authorizeMessageVO.setHashInput(hashInput);
		log.info("FetchFrmExcelArchvTableHandler bulkRequests : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("FetchFrmExcelArchvTableHandler bulkRequests : start validation");
		BulkProcessRequestsDTO bulkReq=(BulkProcessRequestsDTO)ioMessage;
		if (bulkReq.getToken()== null || bulkReq.getToken().trim().isEmpty()){
			if (bulkReq.getSign()== null || bulkReq.getSign().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (bulkReq.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (bulkReq.getId() == null || bulkReq.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (bulkReq.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}else{
			if (bulkReq.getToken() == null){
				bulkReq.setToken("");
			}
			if (bulkReq.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (bulkReq.getInstnId() == null || bulkReq.getInstnId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (bulkReq.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (bulkReq.getUserId() == null ){
				bulkReq.setUserId("");
			}
			if (bulkReq.getUserId().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
		}
		if(bulkReq.getId() == null || bulkReq.getId().trim().isEmpty()){
			bulkReq.setId(bulkReq.getInstnId());
		}
		if(bulkReq.getEventId() == null || bulkReq.getEventId().trim().isEmpty() ){
			throw new PortalException(PortalException.EVENT_ID_MANDATORY);
		}
		if(!bulkReq.getId().equals(bulkReq.getInstnId())){
			if(!uautDAO.checkMerchantBelongsToAgg(bulkReq.getId(),bulkReq.getInstnId())){
				throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
			}
		}
		if(bulkReq.getSerNo() == null || bulkReq.getSerNo().trim().isEmpty()){
			throw new PortalException(PortalException.SERIAL_NO_MANDATORY);
		}
		log.info("FetchFrmExcelArchvTableHandler bulkRequests : completed validation");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("FetchFrmExcelArchvTableHandler bulkRequests: start process");
		BulkProcessRequestsDTO bulkReq=(BulkProcessRequestsDTO)ioMessage;
		try{
			List<ExcelArchiveTable> tranList = uautDAO.fetchExcelArch(bulkReq.getSerNo(),null
					, bulkReq.getEventId(), bulkReq.getInstnId(),Constants.EXCEL_ARCHIVE_STAT_SUC_INS);
	        if(tranList ==null || tranList.isEmpty()){
	        	throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
	        }else{
	    		BulkProcessCSVInterface bulkPrInterface = bulkProcessCSV.getServiceHandler(bulkReq.getProc_id());
	    		boolean validated = bulkPrInterface.validate(bulkReq);
	    		List<?> lst = bulkPrInterface.fetch(bulkReq, uautDAO);
	    		if(lst.size()>0){
	    			bulkReq.setTotalRecords(lst.size());
	    			asyncCallerService.processBulkReqInAsync(bulkPrInterface,bulkReq, lst, uautDAO);
	    		}else{
	    			bulkReq.setTotalRecords(0);
	    		}
	        	bulkReq.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
	        	bulkReq.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
	        	return bulkReq;
	        }
		}catch(PortalException e){
			e.printStackTrace();
			throw e;
		}catch(Exception e){
			e.printStackTrace();
        	bulkReq.setResp_code("7999");
        	bulkReq.setResp_msg("SYSTEM ERROR!!");
        	return bulkReq;
		}
	}
}


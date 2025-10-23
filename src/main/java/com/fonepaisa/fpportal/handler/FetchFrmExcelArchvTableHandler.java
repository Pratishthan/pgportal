package com.fonepaisa.fpportal.handler;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchfrmExclArchDTO;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.merchleads.ExcelArchiveTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchFrmExcelArchvTableHandler")
public class FetchFrmExcelArchvTableHandler implements ServiceRequestHandlerInterface{
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(FetchFrmExcelArchvTableHandler.class.getName());

	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
			throws PortalException {
		log.info("FetchFrmExcelArchvTableHandler fetchFrmEatDtouests : Create Auth Object");
		FetchfrmExclArchDTO fetchFrmEatDto=(FetchfrmExclArchDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(fetchFrmEatDto.getInstnId());
		authorizeMessageVO.setUserId(fetchFrmEatDto.getUserId());
		authorizeMessageVO.setToken(fetchFrmEatDto.getToken());
		authorizeMessageVO.setDeviceType(fetchFrmEatDto.getDeviceType());
		String hashInput=fetchFrmEatDto.getInstnId()+Constants.HASH_DELIMITER;
		hashInput+=fetchFrmEatDto.getUserId()+Constants.HASH_DELIMITER;
		hashInput+=fetchFrmEatDto.getEventId()+Constants.HASH_DELIMITER;
		authorizeMessageVO.setMsgHash(fetchFrmEatDto.getSign());
		authorizeMessageVO.setHashInput(hashInput);
		log.info("FetchFrmExcelArchvTableHandler fetchFrmEatDtouests : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("FetchFrmExcelArchvTableHandler fetchFrmEatDtouests : start validation");
		FetchfrmExclArchDTO fetchFrmEatDto=(FetchfrmExclArchDTO)ioMessage;
		if (fetchFrmEatDto.getToken()== null || fetchFrmEatDto.getToken().trim().isEmpty()){
			if (fetchFrmEatDto.getSign()== null || fetchFrmEatDto.getSign().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (fetchFrmEatDto.getSign().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (fetchFrmEatDto.getId() == null || fetchFrmEatDto.getId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (fetchFrmEatDto.getId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
		}else{
			if (fetchFrmEatDto.getToken() == null){
				fetchFrmEatDto.setToken("");
			}
			if (fetchFrmEatDto.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (fetchFrmEatDto.getInstnId() == null || fetchFrmEatDto.getInstnId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (fetchFrmEatDto.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (fetchFrmEatDto.getUserId() == null ){
				fetchFrmEatDto.setUserId("");
			}
			if (fetchFrmEatDto.getUserId().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
		}
		if(fetchFrmEatDto.getId() == null || fetchFrmEatDto.getId().trim().isEmpty()){
			fetchFrmEatDto.setId(fetchFrmEatDto.getInstnId());
		}
		if(fetchFrmEatDto.getEventId() == null || fetchFrmEatDto.getEventId().trim().isEmpty() ){
			throw new PortalException(PortalException.EVENT_ID_MANDATORY);
		}
		if(!fetchFrmEatDto.getId().equals(fetchFrmEatDto.getInstnId())){
			if(!uautDAO.checkMerchantBelongsToAgg(fetchFrmEatDto.getId(),fetchFrmEatDto.getInstnId())){
				throw new PortalException(PortalException.MERCH_AND_AGG_DONT_MATCH);
			}
		}
		if(fetchFrmEatDto.getSerNo() == null || fetchFrmEatDto.getSerNo().trim().isEmpty()){
			fetchFrmEatDto.setSerNo(null);
		}
		if(fetchFrmEatDto.getFileName() == null || fetchFrmEatDto.getFileName().trim().isEmpty()){
			fetchFrmEatDto.setFileName(null);
		}
		if(fetchFrmEatDto.getStatus() == null || fetchFrmEatDto.getStatus().trim().isEmpty()){
			fetchFrmEatDto.setStatus(null);
		}
		if(fetchFrmEatDto.getSerNo() == null && fetchFrmEatDto.getFileName() == null && fetchFrmEatDto.getStatus() == null){
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		}
		log.info("FetchFrmExcelArchvTableHandler fetchFrmEatDtouests : completed validation");
	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("FetchFrmExcelArchvTableHandler fetchFrmEatDtouests: start process");
		FetchfrmExclArchDTO fetchFrmEatDto=(FetchfrmExclArchDTO)ioMessage;
		List<ExcelArchiveTable> tranList = uautDAO.fetchExcelArch(fetchFrmEatDto.getSerNo(),fetchFrmEatDto.getFileName()
				, fetchFrmEatDto.getEventId(), fetchFrmEatDto.getInstnId(), fetchFrmEatDto.getStatus());
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_RESP_FORMAT);
        if(tranList ==null || tranList.isEmpty()){
        	throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
        }else{
        	ArrayList<ExcelArchiveTable> procList = new ArrayList<ExcelArchiveTable>();
        	Iterator<ExcelArchiveTable> itr = tranList.iterator();
        	while(itr.hasNext()){
        		ExcelArchiveTable eat = itr.next();
        		eat.setErrorFile(null);
        		eat.setOrigExcelFile(null);
        		eat.setCreated_at_for(sdf.format(eat.getCreated_at()));
        		procList.add(eat);
        	}
        	fetchFrmEatDto.setFileList(procList);
        	fetchFrmEatDto.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
        	fetchFrmEatDto.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
        	return fetchFrmEatDto;
        }		
	}

}


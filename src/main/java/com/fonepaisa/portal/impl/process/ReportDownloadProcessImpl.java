package com.fonepaisa.portal.impl.process;


import java.sql.Date;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ReportConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserInboxConstants;
import com.fonepaisa.portal.common.UserInboxUtil;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.RPT;
import com.fonepaisa.portal.db.core.UIT;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.ReportDownloadDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Component
public class ReportDownloadProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(ReportDownloadProcessImpl.class.getName());
	@Override
	public String getType() {
		return FrameWorkConstants.REPORT_DOWNLOAD;
	}
	
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		ReportDownloadDTO request =  (ReportDownloadDTO) ioMsg;
		CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
		if(request.getUser_type()==null) {
			request.setUser_type(UserInboxConstants.INDIVIDUAL_USER_TYPE);
		}
		CommonUtil.validateMandatoryInput(request.getUser_ibx_seq(),TypeConstants.USER_IBX_LENGTH_SEQ,PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		try {
			request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
		}catch(PortalException e) {
			request.setMerchant_id(request.getMerchant_id());
		}

	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		try{
			ReportDownloadDTO request =  (ReportDownloadDTO) ioMsg;
			String user_id_for_fetch = "";
			if(request.getUser_type().equals(UserInboxConstants.INDIVIDUAL_USER_TYPE)) {
				if(CommonUtil.isSet(request.getFetch_user_id())) {
					user_id_for_fetch = UserUtil.getUserId(portalSession,  request.getMerchant_id(), request.getFetch_user_id()) ;
				}else {
					user_id_for_fetch = request.getUser_id();
				}
			}else {
				user_id_for_fetch = request.getGroup_id();
			}
			ArrayList<UIT> resList = UserInboxUtil.getReportData(portalSession, user_id_for_fetch, 
					 request.getMerchant_id(), request.getUser_type(),
					 "",null, request.getUser_ibx_seq(),"","");
			log.info("fetched data");
				if(resList.get(0).getReport_data()!=null) {
					log.info("found report data");
					RPT reportData= resList.get(0).getReport_data();
					request.setFile_path(reportData.getFile_path());
					request.setFile_type(reportData.getFile_type());
					reportData.setDownload_flg(ReportConstants.DOWNLOAD_DONE_FLG);
					reportData.setLast_edited_at(new Date(System.currentTimeMillis()));
					reportData.setLast_edited_by(CommonUtil.getCurrentUser(request));
					DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, reportData, Constants.MODIFY);
				}else {
					throw new PortalException(PortalException.NO_REPORT_TO_DOWNLOAD);
				}
		}catch(PortalException e) {
			throw e;
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("user_id");
		entityKeys.add("user_ibx_seq");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(ReportDownloadDTO.class);
		return processMetaVO;
	}
	
}

package com.fonepaisa.portal.impl.process;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PayoutUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.HostFileDownloadDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class HostFileDownload extends ProcessImpl implements ProcessRequestInterface{
	static Logger log = Logger.getLogger(HostFileDownload.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.HOST_FILE_DOWNLOAD;
	}
	
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		HostFileDownloadDTO request = (HostFileDownloadDTO)ioMsg;
		if(!CommonUtil.isSet(request.getUrn())){
			if(!CommonUtil.isSet(request.getFile_path())){
				throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
			}
		}
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		HostFileDownloadDTO request = (HostFileDownloadDTO)ioMsg;
		if(CommonUtil.isSet(request.getUrn())){
			BPI bpi = PayoutUtil.fetchBPIRec(request.getUrn()
					, portalSession);
				request.setFile_path(bpi.getFile_name());
		}
	}
	
	@Override
	public void fetchFileDownload(PortalSession portalSession, ProcessDTO ioMsg,ByteArrayOutputStream out
			,String format) throws PortalException{
		HostFileDownloadDTO request = (HostFileDownloadDTO)ioMsg;
		File file = new File(request.getFile_path());
		try {
			InputStream inputStream = new BufferedInputStream(new FileInputStream(file));
			FileCopyUtils.copy(inputStream, out);
			request.setFile_name(file.getName());
			return;
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("file_path");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(HostFileDownloadDTO.class);
		return processMetaVO;
	}
}

package com.fonepaisa.portal.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtils;
import org.apache.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.ReportHanderUtil;
import com.fonepaisa.portal.dto.BatchRequestLogDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessRequestDTO;
import com.fonepaisa.portal.dto.inquiry.BRLBlobDataFetchDTO;
import com.fonepaisa.portal.dto.process.HostFileDownloadDTO;
import com.fonepaisa.portal.dto.process.ReportDownloadDTO;
import com.fonepaisa.portal.handler.BatchProcessHandler;
import com.fonepaisa.portal.handler.FileMaintenanceHandler;
import com.fonepaisa.portal.handler.InquiryHandler;
import com.fonepaisa.portal.handler.ProcessRequestHandler;

@Controller
public class FrameworkController {
	Logger log = Logger.getLogger(BatchProcessController.class);
	@Autowired
	BatchProcessHandler batchProcessHandler;
	@Autowired
	ProcessRequestHandler processRequestHandler;
	@Autowired
	InquiryHandler inquiryRequestHandler;
	@Autowired
	FileMaintenanceHandler fileMaintenanceHandler;

	@RequestMapping(value = FrameWorkConstants.BATCH_REQUEST+"/"+ActionConstants.VERIFY, method = RequestMethod.POST)
	public void batchRequestVerify(@RequestBody BatchRequestLogDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.verify(ioMsg, request, response);
	}

	@RequestMapping(value = FrameWorkConstants.BATCH_REQUEST+"/"+ActionConstants.REJECT, method = RequestMethod.POST)
	public void batchRequestReject(@RequestBody BatchRequestLogDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		batchProcessHandler.reject(ioMsg, request, response);
	}

	@RequestMapping(value = FrameWorkConstants.PROCESS_REQUEST+"/"+ActionConstants.REJECT, method = RequestMethod.POST)
	public void processRequestReject(@RequestBody ProcessRequestDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		processRequestHandler.reject(ioMsg, request, response);
	}

	@RequestMapping(value = FrameWorkConstants.PROCESS_REQUEST+"/"+ActionConstants.VERIFY, method = RequestMethod.POST)
	public void processRequestVerify(@RequestBody ProcessRequestDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		if (ioMsg.getAction()==ActionConstants.ACTION_PROCESS){
			processRequestHandler.verify(ioMsg, request, response);
		}
		else {
			//TODO done in file maintenance
			processRequestHandler.verify(ioMsg, request, response);
		}
	}
	@RequestMapping(value = FrameWorkConstants.MAINTENANCE_REQUEST+"/"+ActionConstants.REJECT, method = RequestMethod.POST)
	public @ResponseBody CommonRequestDTO maintenanceRequestReject(@RequestBody ProcessRequestDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		return fileMaintenanceHandler.reject(ioMsg, request, response);
	}

	@RequestMapping(value = "/file/download", method = RequestMethod.POST)
	public void fileDownload(HostFileDownloadDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
		try {
			response.setContentType("application/ms-excel");

			// The browser will pass this information to Excel
			// which will consider this as the file name
			File file = new File(ioMsg.getFile_path());
			String headerValue = String.format("attachment; filename=\"%s\"",
					file.getName());
			response.setHeader("Content-Disposition", headerValue);
			FileInputStream inputStream = new FileInputStream(file);
			HSSFWorkbook wb = new HSSFWorkbook(inputStream);
			final java.io.OutputStream output = response.getOutputStream();
			wb.write(output);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@RequestMapping(value = FrameWorkConstants.REPORT_DOWNLOAD, method = RequestMethod.POST)
	public void reportDownload(ReportDownloadDTO ioMsg, HttpServletRequest request, HttpServletResponse response){
			ioMsg.setFile_path("");
			try{
				processRequestHandler.process(FrameWorkConstants.REPORT_DOWNLOAD,InquiryHandler.EXECUTE,null,ioMsg, request, null);
			}catch(NullPointerException e) {
				log.debug(LoggerUtil.getStackTrace(e));
			}catch(Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
			}
			log.info("process done "+ioMsg.toString());
			try{
				if(CommonUtil.isSet(ioMsg.getFile_path())) {
					log.info("got file path "+ioMsg.toString());
					response.setContentType(CommonUtil.getContentType(ioMsg.getFile_type()));
					File file = new File(ioMsg.getFile_path());
					FileInputStream inputStream = new FileInputStream(file);
					String headerValue = String.format("attachment; filename=\"%s\"",
							file.getName());
					response.setHeader("Content-Disposition", headerValue);
					IOUtils.copy(inputStream, response.getOutputStream());
					response.flushBuffer();
					return;
				}else {
					log.info("dint get  file path ");
					response.setContentType(CommonUtil.getContentType("txt"));
					File file = new File(ReportHanderUtil.getFilePath(null, null, null, null, "txt",null));
					try{
						FileWriter writer = new FileWriter(file);
						writer.write(ioMsg.getResp_msg());
						writer.close();
						String headerValue = String.format("attachment; filename=\"%s\"",
								file.getName());
						response.setHeader("Content-Disposition", headerValue);
					}catch(Exception e) {
						log.error(LoggerUtil.getStackTrace(e));
					}
					FileInputStream inputStream = new FileInputStream(file);
					IOUtils.copy(inputStream, response.getOutputStream());
					response.flushBuffer();
				}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
		}
				
	}

	@RequestMapping(value = FrameWorkConstants.MAINTENANCE_REQUEST+"/"+ActionConstants.VERIFY, method = RequestMethod.POST)
	public @ResponseBody CommonRequestDTO maintenanceRequestVerify(@RequestBody ProcessRequestDTO ioMsg,HttpServletRequest request, HttpServletResponse response){
		//TODO done in file maintenance
		return fileMaintenanceHandler.verify(ioMsg, request, response);

	}
	@RequestMapping(value = InquireConstants.BRL_BLOB_DATA+InquiryHandler.LIST, method = RequestMethod.POST)
	public void attempDetailInquire(BRLBlobDataFetchDTO inquiredData, @RequestParam(value = "format", required = false) String format,HttpServletRequest request,HttpServletResponse response){
		inquiryRequestHandler.fetchBatchDetails(FrameWorkConstants.BATCH_DETAIL,InquiryHandler.LIST,format,inquiredData,request,response);			
		return;
	}
	@SuppressWarnings("unchecked")
	@RequestMapping(value = FrameWorkConstants.BATCH_REQUEST+ActionConstants.PROCESS, method = RequestMethod.POST)
	public void continueBatchProcess(HttpServletRequest request,HttpServletResponse response){
		try {
			batchProcessHandler.continueBatchProcess(request, response);			
		}
		catch (Exception e){
			log.info(LoggerUtil.getStackTrace(e));
		}
		return;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value = FrameWorkConstants.BATCH_REQUEST+ActionConstants.CHECK, method = RequestMethod.POST)
	public @ResponseBody BatchRequestLogDTO updateChecker(@RequestBody BatchRequestLogDTO ioMsg, HttpServletRequest request,HttpServletResponse response ){
		return batchProcessHandler.updateChecker(ioMsg,request, response);			
		
	}
}

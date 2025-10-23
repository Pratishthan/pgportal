package com.fonepaisa.portal.impl.batch;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.PropertyFile;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.process.SubsidyCreditRecordDTO;
import com.fonepaisa.portal.dto.process.SubsidyCreditsBatchProcessDTO;
import com.fonepaisa.portal.dto.process.TestBatchProcessDTO;
import com.fonepaisa.portal.dto.process.TestBatchProcessRecordDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;

@Service
public class TestBatchProcessImpl extends BaseBatchProcessImpl   implements BatchProcessRequestInterface{
	private static final Logger log = Logger.getLogger(TestBatchProcessImpl.class);
	private void processRecord(BatchProcessRecordDTO ioMsg, String action){
		TestBatchProcessRecordDTO rec= (TestBatchProcessRecordDTO) ioMsg;
		log.info("DUMMY:  "+action+"--"+ rec.getRecord_num());
		try {
			Thread.sleep(1000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		
	}
	private void validateRecord(BatchProcessRecordDTO ioMsg, String action){
		TestBatchProcessRecordDTO rec= (TestBatchProcessRecordDTO) ioMsg;
		log.info("DUMMY:  "+action+"--"+ rec.getRecord_num());
		try {
			Thread.sleep(100);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	@Override
	public String getType() {
		return "/test/";
	}	 
	@Override
	public void validateRequestForAdd(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("DUMMY: Validate request for add");
	}
	@Override
	public void validateRequestForModify(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("DUMMY: Validate request for Modify");
		
	}
	@Override
	public void validateRequestForProcess(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("DUMMY: Validate request for Process");
		
	}
	@Override
	public void validateRequestForExecute(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		log.info("DUMMY: Validate request for Execute");
		
	}
	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request,PortalSession portalSession,
			BatchProcessDTO ioMsg,JSONArray requestsArray) {
		log.info("DUMMY: fetch Result Set");
		TestBatchProcessDTO dummyBatchProcessDTO =  (TestBatchProcessDTO)ioMsg;
		ArrayList<TestBatchProcessRecordDTO> reqList =  new ArrayList<TestBatchProcessRecordDTO>(); 
		for(int i = 0; i < 500; i++){
			TestBatchProcessRecordDTO rec= new TestBatchProcessRecordDTO(); 
			rec.setRecord_num(i);
			reqList.add(rec);
		}
		dummyBatchProcessDTO.setRecord_list(reqList);
		return ;
	}
	@Override
	public void validateRecordForAdd(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		this.validateRecord(ioMsg, "validate Add");
		
	}
	@Override
	public void addRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		//this.processRecord(ioMsg, "add");
		PropertyFile rec1=new PropertyFile();
		rec1.setKey("HIB3");
		rec1.setValue("TESTING-1");
		portalSession.getCoreSession().save(rec1);
		throw new PortalException(PortalException.SYSTEM_ERROR);
	
	}
	@Override
	public void validateRecordForModify(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		this.validateRecord(ioMsg, "validate modify");
		
	}

	@Override
	public void modifyRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		this.processRecord(ioMsg, "modify");
		
	}

	@Override
	public void validateRecordForProcess(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		this.validateRecord(ioMsg, "validate process");
		
	}

	@Override
	public void processRecord(PortalSession portalSession,
			BatchProcessRecordDTO ioMsg) throws PortalException {
		this.processRecord(ioMsg, "process");
		
	}

	
	public String getUploadEventId(PortalSession portalSession,
			BatchProcessDTO ioMsg) throws PortalException {
		return "dummy";
	}
	@Override
	public void preAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("DUMMY: Pre Add Request");
		
	}
	@Override
	public void postAddRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("DUMMY: Post Add Request");
		
	}
	@Override
	public void preModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("DUMMY: Pre Modify Request");
		
	}
	@Override
	public void postModifyRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("DUMMY: Post Modify Request");
		
	}
	@Override
	public void preProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("DUMMY: Pre Process Request");
		
	}
	@Override
	public void postProcessRequest(PortalSession portalSession,
			BatchProcessDTO batchIOMsg) {
		log.info("DUMMY: Post Process Request");
		
	}
	@Override
	public String getHash(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public void authorize(PortalSession portalSession,
			BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		
	}
	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		
		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(TestBatchProcessDTO.class);
		batchProcessMetaVo.setRequestField("record_list");
		batchProcessMetaVo.setResultSetClass(TestBatchProcessRecordDTO.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_COMPLETE);
		return batchProcessMetaVo;
	}
	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		log.info("DUMMY: fetch Result Set");
		TestBatchProcessDTO dummyBatchProcessDTO =  (TestBatchProcessDTO)batchIOMsg;
		ArrayList<TestBatchProcessRecordDTO> reqList =  new ArrayList<TestBatchProcessRecordDTO>(); 
		for(int i = 0; i < 1; i++){
			TestBatchProcessRecordDTO rec= new TestBatchProcessRecordDTO(); 
			rec.setRecord_num(i);
			reqList.add(rec);
		}
		dummyBatchProcessDTO.setRecord_list(reqList);
		return reqList;
	}
	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
			throws PortalException {
		return null;
	}
	
}

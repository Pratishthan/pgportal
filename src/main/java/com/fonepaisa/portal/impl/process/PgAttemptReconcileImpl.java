package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.AttemptUtil;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.common.AttemptData;
import com.fonepaisa.portal.dto.process.PgAttemptReconcileDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Service
public class PgAttemptReconcileImpl extends ProcessImpl implements ProcessRequestInterface{
	static Logger log = Logger.getLogger(PgAttemptReconcileImpl.class.getName());
	 
	@Override
	public String getType() {
		return ProcessRequestConstants.PG_ATTEMPT_RECONCILE;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		PgAttemptReconcileDTO reqMsg= (PgAttemptReconcileDTO) ioMsg;
		/*Institution should be FPOPER*/
		if (reqMsg.getPgTxnId() == null || reqMsg.getPgTxnId().isEmpty()){
			throw new PortalException(PortalException.ATTEMPT_REF_MANDATORY);
		}
		if (PropertyImpl.isOperations(portalSession, reqMsg.getInstn_id())==false){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		AttemptData attempt=AttemptUtil.fetchAttemptStateFromAttemptRef(portalSession, reqMsg.getPgTxnId());
		if(AttemptUtil.canReconcile(attempt)==false){
			throw new PortalException(PortalException.INVALID_STATE);
		}
		return;
		
	}
	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		PgAttemptReconcileDTO reqMsg= (PgAttemptReconcileDTO) ioMsg;
		PGUtil.invokePGReconService(portalSession,reqMsg.getPgTxnId());
			
		return;	
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		return processMetaVO;
	}

}

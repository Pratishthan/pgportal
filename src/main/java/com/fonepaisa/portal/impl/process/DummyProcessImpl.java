package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.AdviceDebitWalletDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class DummyProcessImpl extends ProcessImpl implements ProcessRequestInterface{

	@Override
	public String getType() {
		return "dummy";
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(false);
		return processMetaVO;
	
	}

}

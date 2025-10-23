package com.fonepaisa.portal.impl.process;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.process.HoldTransactionDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
import org.hibernate.Query;

@Service
public class HoldPayoutAmountImp extends ProcessImpl implements ProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	static Logger log = Logger.getLogger(HoldPayoutAmountImp.class.getName());
	
	@Override
	public String getType() {
		log.debug("get hold service");
		return ProcessRequestConstants.HOLD_RELEASE_TRAN;
	}

	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg) throws PortalException {
		
		HoldTransactionDTO request = (HoldTransactionDTO)ioMsg;
		CommonUtil.commonValidation(portalSession, request);
	       //validate size of request
		if(request.getPayment_list().size() >50){
			throw new PortalException(PortalException.PAYMENT_LIST_SIZE_EXCEEDS);
		}
		
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException, NoSuchAlgorithmException {
		HoldTransactionDTO request = (HoldTransactionDTO)ioMsg;		
		aatmaUtil.holdOrReleaseTrans(portalSession, request);
		
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("instn_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(HoldTransactionDTO.class);
		return processMetaVO;
	}

}

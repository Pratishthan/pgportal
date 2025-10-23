package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.PG_IIT_SYN;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.KeyEncryptionDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Service
public class KeyEncryptionMaintenanceImpl extends FileMaintenanceImpl implements FileMaintenanceInterface{
	private static Logger log = Logger.getLogger(KeyEncryptionMaintenanceImpl.class);
	private static String GENERATE="gen";
	private static String FETCH="fetch";

	@Override
	public String getType() {
		return FileMaintenanceConstants.KEY_ENCRYPTION;
	}
	private void validateInput(PortalSession portalSession, KeyEncryptionDTO keyEncryptionDTO) throws PortalException{
		if (!keyEncryptionDTO.getId().equalsIgnoreCase(keyEncryptionDTO.getInstn_id())){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		PG_IIT_SYN pgInstnInterface = PG_IIT_SYN.getPg_InstitutionInterface(portalSession, keyEncryptionDTO.getId());
		if (pgInstnInterface.getSeamless_allwd() != Constants.Y){
			throw new PortalException(PortalException.INSTITUTION_NOT_ENABLED_FOR_SEAMLESS);
		}
		return;
	}
	
	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		validateInput(portalSession,(KeyEncryptionDTO) ioMsg);
		return;

	}

	@Override
	public void validateForAdd(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		validateInput(portalSession,(KeyEncryptionDTO) ioMsg);
		return;

	}

	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		validateInput(portalSession,(KeyEncryptionDTO) ioMsg);
		return;

	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		KeyEncryptionDTO requestMsg=(KeyEncryptionDTO) ioMsg;
		requestMsg.setAction(GENERATE);
		PGUtil.invokePGKeyGenService(portalSession,  requestMsg);
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		KeyEncryptionDTO requestMsg=(KeyEncryptionDTO) ioMsg;
		requestMsg.setAction(GENERATE);
		PGUtil.invokePGKeyGenService(portalSession,  requestMsg);
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		KeyEncryptionDTO requestMsg=(KeyEncryptionDTO) ioMsg;
		requestMsg.setAction(FETCH);
		PGUtil.invokePGKeyGenService(portalSession,  requestMsg);
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(KeyEncryptionDTO.class);
		return processMetaVO;
	}

}

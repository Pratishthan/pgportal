package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.POSUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.CDMT;
import com.fonepaisa.portal.db.core.POS;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.common.CDMT_POS;
import com.fonepaisa.portal.dto.process.MerchantStoreMaintainanceDTO;
import com.fonepaisa.portal.dto.process.ProcessPosDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class PosMaintenanceImpl extends FileMaintenanceImpl implements FileMaintenanceInterface{
	private static final Logger log = Logger.getLogger(PosMaintenanceImpl.class);
	
	@Override
	public String getType() {
		return FileMaintenanceConstants.POS;
	}

	private void validate(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		ProcessPosDTO request = (ProcessPosDTO)ioMsg;
		CommonUtil.validateMandatoryInput(request.getPos_instn_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getStore_id(), TypeConstants.STORE_ID_LENGTH,PortalException.STORE_ID_MANDATORY);
		CommonUtil.validateMandatoryInput(request.getTerminal_id_number(), TypeConstants.TERMINAL_ID_LENGTH,PortalException.INVALID_TERMINAL_ID);
		CommonUtil.validateMandatoryInput(request.getPos_provider(), TypeConstants.POS_PROVIDER_LENGTH,PortalException.INVALID_POS_PROVIDER);
		CommonUtil.validateNonMandatoryInput(request.getPos_serial_number(), TypeConstants.DEVICE_SERIAL_NUMBER_LENGTH,PortalException.INVALID_DEVICE_SERIAL_NUMBER);
		CommonUtil.validateNonMandatoryInput(request.getSim_provider(), TypeConstants.SIM_PROVIDER_LENGTH,PortalException.INVALID_SIM_PROVIDER);
		CommonUtil.validateNonMandatoryInput(request.getSim_number(), TypeConstants.SIM_NUMBER_LENGTH,PortalException.INVALID_SIM_NUMBER);
		
		if(request.getTid_type() != null  ){
			if(! request.getTid_type().equals(Constants.DIGITAL)  && !request.getTid_type().equals(Constants.PAPER)){
				throw new PortalException(PortalException.INVALID_TID_TYPE);
			}
		}else{
			throw new PortalException(PortalException.INVALID_TID_TYPE);
		}
		if(CommonUtil.isSet(request.getMobile_number())){
			if(Pattern.compile(Constants.MOBILE_NO_REGEX).matcher(request.getMobile_number()).find() == false){
				throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			}
		}
		if(request.getDisable_flag() == null){
			request.setInternational_card_allowed(Constants.N);
		}
		if(request.getInternational_card_allowed() == null || request.getInternational_card_allowed() == Constants.SPACE){
			request.setInternational_card_allowed(Constants.N);
		}
		CommonUtil.validateYesNoInput(request.getDisable_flag(),PortalException.INVALID_DISABLE_FLAG);
		CommonUtil.validateYesNoInput(request.getInternational_card_allowed(),PortalException.INVALID_INTERNATIONAL_CARD_ALLOWED);
		MerchantUtil.validateMerchantId(portalSession, request.getPos_instn_id());
		MerchantUtil.validateAndFetchStoreId(portalSession, request.getPos_instn_id(), request.getStore_id());
	}

	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		ProcessPosDTO request = (ProcessPosDTO)ioMsg;
		this.validate(portalSession, ioMsg);
		CommonUtil.validateMandatoryInput(request.getPos_id(), TypeConstants.DEV_ID_LENGTH,PortalException.INVALID_DEVICE_ID);
		return;
	}

	@Override
	public void validateForAdd(PortalSession portalSession,FileMaintenanceDTO ioMsg) throws PortalException {
		this.validate(portalSession, ioMsg);
		return;
	}

	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		ProcessPosDTO request = (ProcessPosDTO)ioMsg;
		CommonUtil.validateMandatoryInput(request.getPos_instn_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getPos_id(), TypeConstants.DEVICE_ID_LENGTH,PortalException.INVALID_DEVICE_ID);
		MerchantUtil.validateMerchantId(portalSession, request.getPos_instn_id());
	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		ProcessPosDTO request = (ProcessPosDTO)ioMsg;
		POSUtil.processPos(portalSession, request, Constants.INSERT,null);
		return;
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		ProcessPosDTO request = (ProcessPosDTO)ioMsg;
		ArrayList< CDMT_POS > pos_list = POSUtil.inquirePosDevice(portalSession, request.getPos_instn_id(), null, request.getPos_id(), null, null, null, null,null,null);
		log.info("Fetched pos list information are : "+pos_list);
		if(pos_list == null){
			log.info("device information for applied merchant id and store id is not available");
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}else if(pos_list.size() == 0){
			log.info("device information for applied merchant id and store id is not available");
			throw new PortalException(PortalException.NO_ENTRIES_FOUND); 
		}else if(pos_list.size() > 1){
			log.info("Something wrong has happened");
			throw new PortalException(PortalException.SYSTEM_ERROR); 
		}else{
			log.info("Trying to modify the pos device information");
			POSUtil.processPos(portalSession, request, Constants.MODIFY,pos_list.get(0));
		}
		
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		ProcessPosDTO request = (ProcessPosDTO)ioMsg;
		
		ArrayList< CDMT_POS > pos_list = POSUtil.inquirePosDevice(portalSession, request.getPos_instn_id(), request.getStore_id(), request.getPos_id(), null, null, null, null,null,null);
		log.info("Fetched pos list information are : "+pos_list);
		if(pos_list == null){
			log.info("device information for applied merchant id and store id is not available");
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}else if(pos_list.size() == 0){
			log.info("device information for applied merchant id and store id is not available");
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}else if(pos_list.size() > 1){
			log.info("Something wrong has happened");
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}else{
			/*
			request.setDevice_information(POSUtil.convertInTonquirePOSDTO(pos_list.get(0)));
			*/
			POS pos_device_table = pos_list.get(0).getPOS_device_table();
			CDMT device_mgmt_table = pos_list.get(0).getDevice_mgmt_table();

			request.setDisable_flag(device_mgmt_table.getDev_disable_flg());
			request.setPos_instn_id(device_mgmt_table.getDev_owner_instn_id());
			request.setStore_id(device_mgmt_table.getStore_id());

			request.setAddnl_info(pos_device_table.getAddnl_info());
			request.setPos_serial_number(pos_device_table.getDevice_serial_number());
			request.setInternational_card_allowed(pos_device_table.getInternational_card_allowed());
			request.setMobile_number(pos_device_table.getTid_mobile_number());
			request.setPos_provider(pos_device_table.getPos_provider());
			request.setSim_number(pos_device_table.getTid_sim_number());
			request.setSim_provider(pos_device_table.getTid_sim_provider());
			request.setTerminal_id_number(pos_device_table.getTid_number());
			request.setTid_type(pos_device_table.getTid_type());
			request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
		}
		
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("pos_instn_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("pos_instn_id");
		entityKeys.add("pos_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(ProcessPosDTO.class);
		return processMetaVO;
	}
}

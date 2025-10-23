package com.fonepaisa.portal.impl.process;

import java.util.ArrayList;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.PGUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.EPGMT;
import com.fonepaisa.portal.db.core.PG_MPM;
import com.fonepaisa.portal.db.core.PG_MPT;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.FeeMasterDetailsMaintainanceDTO;
import com.fonepaisa.portal.dto.process.PGMerchantMaintainanceDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;
@Service
public class MerchantPGMaintainanceImpl extends FileMaintenanceImpl implements FileMaintenanceInterface {
	Logger log = Logger.getLogger(MerchantPGMaintainanceImpl.class);
	@Override
	public String getType() {
		return FileMaintenanceConstants.MERCHANT_PG;
	}
	private void validate(PortalSession portalSession,
			PGMerchantMaintainanceDTO request) throws PortalException {
		CommonUtil.validateMandatoryInput(request.getMerchant_id(), TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		CommonUtil.validateMandatoryInput(request.getPg_id(), TypeConstants.PG_ID_LENGTH,PortalException.INVALID_PG_ID);
	}
	@Override
	public void validateForModify(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		PGMerchantMaintainanceDTO request = (PGMerchantMaintainanceDTO)ioMsg;
		validate(portalSession,request);
		CommonUtil.validateNonMandatoryInput(request.getRelation_id(), TypeConstants.RELATION_ID_LENGTH,PortalException.INVALID_RELATION_ID);
		if(request.getPriority() == null ||request.getPriority() < 0 || request.getPriority() >11){
			throw new PortalException(PortalException.INVALID_PRIORITY);
		}
	}

	@Override
	public void validateForAdd(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		PGMerchantMaintainanceDTO request = (PGMerchantMaintainanceDTO)ioMsg;
		validate(portalSession,request);
		CommonUtil.validateNonMandatoryInput(request.getRelation_id(), TypeConstants.RELATION_ID_LENGTH,PortalException.INVALID_RELATION_ID);
		if(request.getPriority() == null ||request.getPriority() < 0 || request.getPriority() >11){
			throw new PortalException(PortalException.INVALID_PRIORITY);
		}
	}
	@Override
	public void validateForFetch(PortalSession portalSession,
			FileMaintenanceDTO ioMsg) throws PortalException {
		PGMerchantMaintainanceDTO request = (PGMerchantMaintainanceDTO)ioMsg;
		validate(portalSession,request);
	}

	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		PGMerchantMaintainanceDTO request = (PGMerchantMaintainanceDTO)ioMsg;
		ArrayList<PG_MPM> merchant_dimension_list = commonProcess(portalSession,request);
		Date date =  DBUtil.getSystemDate(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY);
			PG_MPM merchant_dimension = null;//TO DO
			if(merchant_dimension_list == null || merchant_dimension_list.isEmpty()){
				//Do Insert
				merchant_dimension = new PG_MPM();
				merchant_dimension.setMerchant_id(request.getMerchant_id());
				merchant_dimension.setSrl_num(PGUtil.getNextSrlNumOfPG_MPM(portalSession,request.getMerchant_id()));
				merchant_dimension.setPg_id(request.getPg_id());   
				merchant_dimension.setPriority(request.getPriority());
				merchant_dimension.setAddnl_params(request.getRelation_id());
				merchant_dimension.setMod_count(Constants.MOD_START_COUNT);
				merchant_dimension.setCreated_by(CommonUtil.getCurrentUser(request));
				merchant_dimension.setLast_edited_by(CommonUtil.getCurrentUser(request));
				merchant_dimension.setLast_edited_at(date);
				merchant_dimension.setCreated_at(date);
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, merchant_dimension, Constants.INSERT);
			}else if(merchant_dimension_list.size() == 1){
				throw new PortalException(PortalException.DUPLICATE_PG_ID_MERCHANT_ID);
			}else{
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}	
	}
	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		PGMerchantMaintainanceDTO request = (PGMerchantMaintainanceDTO)ioMsg;
		ArrayList<PG_MPM> merchant_dimension_list = commonProcess(portalSession,request);
		Date date =  DBUtil.getSystemDate(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY);
		if(merchant_dimension_list == null || merchant_dimension_list.isEmpty()){
			throw new PortalException(PortalException.INVALID_PG_ID_MERCHANT_ID);
		}else if(merchant_dimension_list.size() == 1){
			PG_MPM merchant_dimension = merchant_dimension_list.get(0);
			merchant_dimension.setPriority(request.getPriority());
			merchant_dimension.setAddnl_params(request.getRelation_id());
			if(merchant_dimension.getMod_count() == null){
				merchant_dimension.setMod_count(Constants.MOD_START_COUNT);
			}else{
				merchant_dimension.setMod_count(merchant_dimension.getMod_count()+1);
			}
			merchant_dimension.setLast_edited_by(CommonUtil.getCurrentUser(request));
			merchant_dimension.setLast_edited_at(date);
			DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, merchant_dimension, Constants.MODIFY);
		}else{
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}	
	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg)
			throws PortalException {
		PGMerchantMaintainanceDTO request = (PGMerchantMaintainanceDTO)ioMsg;
		ArrayList<PG_MPM> merchant_dimension_list = PGUtil.fetchMercahntPG(portalSession, request.getPg_id(), request.getMerchant_id(),null);
		if(merchant_dimension_list == null || merchant_dimension_list.size() == 0 ||merchant_dimension_list.size() >1){
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}else{
			PG_MPM merchant_pg = merchant_dimension_list.get(0);
			request.setPriority(merchant_pg.getPriority());
			request.setRelation_id(merchant_pg.getAddnl_params());
			request.setMerchant_id(merchant_pg.getMerchant_id());
			request.setPg_id(merchant_pg.getPg_id());
		}
	}

	
	private ArrayList<PG_MPM> commonProcess(PortalSession portalSession,PGMerchantMaintainanceDTO request) throws PortalException{
		EPGMT pg_information = PGUtil.fetchPGInfo(portalSession, request.getPg_id());
		if(pg_information == null){
			throw new PortalException(PortalException.INVALID_PG_ID);
		}
		PG_MPT merchant_property = PGUtil.fetchPGMerchantPropery(portalSession, request.getMerchant_id());
		if(merchant_property == null){
			throw new PortalException(PortalException.SPECIAL_MERCHID);
		}	
		//available institution classes for requested PG is
		log.debug(request.getMerchant_id()+" merchant has : "+pg_information.getInstn_classes()+" institution class");
		
		//Available institution class for merchant
		log.debug(request.getPg_id() +" is available for "+merchant_property.getInstn_class()+"institution classes");
		
		if(check_enablity(pg_information.getInstn_classes(), merchant_property.getInstn_class())){
			//String merchant_dimension = merhcant_instn_class.trim()+"-"+indiv_request.getMerchant_id().trim();
			return PGUtil.fetchMercahntPG(portalSession, request.getPg_id(), request.getMerchant_id(),null);
		}else{
			throw new PortalException(PortalException.PG_ID_SETUP_ERROR);
		}
	}
	private boolean check_enablity(String available_instn_class,String  merchant_instn_class) throws PortalException {
		if(CommonUtil.isSet(merchant_instn_class) == false){
			log.info("Request cannot be taken because merchant does't belongs to any instn class");
			throw new PortalException(PortalException.MERCHANT_INSTN_CLASS_ERROR);
		}
		
		if(CommonUtil.isSet(available_instn_class) == false){
			return true;
			/*
			if(merchant_instn_class.contains(AATMAConstants.INSTN_CLASS_FOR_ALL_INSTN)){
				return true;
			}
			log.info("Request cannot be taken because pg does't have any institution class");
			throw new PortalException(PortalException.AVAILABLE_INSTN_CLASS_ERROR);
			*/
		}
		if(available_instn_class.contains(merchant_instn_class) || available_instn_class.contains(AATMAConstants.INSTN_CLASS_FOR_ALL_INSTN)){
			log.info("Available instn class in PG and Merchant instn matches with each other.");
			return true;
		}
		log.info("Available instn class in PG and Merchant instn class does't matches with each other.");
		return false;
	}
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("merchant_id");
		entityKeys.add("pg_id");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(PGMerchantMaintainanceDTO.class);
		return processMetaVO;
	}
}

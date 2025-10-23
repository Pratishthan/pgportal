package com.fonepaisa.portal.common;



import java.text.SimpleDateFormat;
import java.util.ArrayList;

import org.hibernate.Query;

import com.fonepaisa.portal.db.core.LEMT;
import com.fonepaisa.portal.dto.process.LegalEntityData;
import com.fonepaisa.portal.exception.PortalException;

public class LEMTUtil {

	public static LEMT fetchLemtData(PortalSession portalSession, String legal_entity_id) throws PortalException {
	
		Query query = portalSession.getCoreSession().createQuery("from LEMT where legal_entity_id = :legal_entity_id ")
				.setParameter("legal_entity_id", legal_entity_id);
		@SuppressWarnings("unchecked")
		ArrayList<LEMT> resultList = (ArrayList<LEMT>) query.list();
		if(resultList==null || resultList.isEmpty()) {
			throw new PortalException(PortalException.INVALID_LEGAL_ENTITY_ID);
		}
		
		return resultList.get(0);
		
	}

	public static LegalEntityData mapData(PortalSession portalSession, LEMT lemt) {
		LegalEntityData  legalEntityData = new LegalEntityData();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_RESP_FORMAT);
		
		if(CommonUtil.isSet(lemt.getLegal_entity_id())){
			  legalEntityData.setLegal_entity_id(lemt.getLegal_entity_id());
			}
			if(CommonUtil.isSet(lemt.getAppl_num())){
			  legalEntityData.setAppl_num(lemt.getAppl_num());
			}
			if(CommonUtil.isSet(lemt.getType())){
			  legalEntityData.setType(lemt.getType());
			}
			if(CommonUtil.isSet(lemt.getName())){
			  legalEntityData.setName(lemt.getName());
			}
			if(CommonUtil.isSet(lemt.getRegd_address1())){
			  legalEntityData.setRegd_address1(lemt.getRegd_address1());
			}
			if(CommonUtil.isSet(lemt.getRegd_address2())){
			  legalEntityData.setRegd_address2(lemt.getRegd_address2());
			}
			if(CommonUtil.isSet(lemt.getRegd_city())){
			  legalEntityData.setRegd_city(lemt.getRegd_city());
			}
			if(CommonUtil.isSet(lemt.getRegd_state())){
			  legalEntityData.setRegd_state(lemt.getRegd_state());
			}
			if(CommonUtil.isSet(lemt.getRegd_country())){
			  legalEntityData.setRegd_country(lemt.getRegd_country());
			}
			if(CommonUtil.isSet(lemt.getRegd_pincode())){
			  legalEntityData.setRegd_pincode(lemt.getRegd_pincode());
			}
			if(CommonUtil.isSet(lemt.getBusiness_contact_first_name())){
			  legalEntityData.setBusiness_contact_first_name(lemt.getBusiness_contact_first_name());
			}
			if(CommonUtil.isSet(lemt.getBusiness_contact_last_name())){
			  legalEntityData.setBusiness_contact_last_name(lemt.getBusiness_contact_last_name());
			}
			if(CommonUtil.isSet(lemt.getBusiness_contact_mobile())){
			  legalEntityData.setBusiness_contact_mobile(lemt.getBusiness_contact_mobile());
			}
			if(CommonUtil.isSet(lemt.getBusiness_contact_landline())){
			  legalEntityData.setBusiness_contact_landline(lemt.getBusiness_contact_landline());
			}
			if(CommonUtil.isSet(lemt.getBusiness_contact_email())){
			  legalEntityData.setBusiness_contact_email(lemt.getBusiness_contact_email());
			}
			if(CommonUtil.isSet(lemt.getDir_1_first_name())){
			  legalEntityData.setDir_1_first_name(lemt.getDir_1_first_name());
			}
			if(CommonUtil.isSet(lemt.getDir_1_last_name())){
			  legalEntityData.setDir_1_last_name(lemt.getDir_1_last_name());
			}
			if(CommonUtil.isSet(lemt.getDir_1_res_address1())){
			  legalEntityData.setDir_1_res_address1(lemt.getDir_1_res_address1());
			}
			if(CommonUtil.isSet(lemt.getDir_1_res_address2())){
			  legalEntityData.setDir_1_res_address2(lemt.getDir_1_res_address2());
			}
			if(CommonUtil.isSet(lemt.getDir_1_res_city())){
			  legalEntityData.setDir_1_res_city(lemt.getDir_1_res_city());
			}
			if(CommonUtil.isSet(lemt.getDir_1_res_state())){
			  legalEntityData.setDir_1_res_state(lemt.getDir_1_res_state());
			}
			if(CommonUtil.isSet(lemt.getDir_1_res_country())){
			  legalEntityData.setDir_1_res_country(lemt.getDir_1_res_country());
			}
			if(CommonUtil.isSet(lemt.getDir_1_res_pincode())){
			  legalEntityData.setDir_1_res_pincode(lemt.getDir_1_res_pincode());
			}
			if(CommonUtil.isSet(lemt.getDir_1_mobile())){
			  legalEntityData.setDir_1_mobile(lemt.getDir_1_mobile());
			}
			if(CommonUtil.isSet(lemt.getDir_1_landline())){
			  legalEntityData.setDir_1_landline(lemt.getDir_1_landline());
			}
			if(CommonUtil.isSet(lemt.getDir_1_email())){
			  legalEntityData.setDir_1_email(lemt.getDir_1_email());
			}
			if(CommonUtil.isSet(lemt.getDir_1_id_proof())){
			  legalEntityData.setDir_1_id_proof(lemt.getDir_1_id_proof());
			}
			if(CommonUtil.isSet(lemt.getDir_1_id_proof_no())){
			  legalEntityData.setDir_1_id_proof_no(lemt.getDir_1_id_proof_no());
			}
			if(CommonUtil.isSet(lemt.getDir_2_first_name())){
			  legalEntityData.setDir_2_first_name(lemt.getDir_2_first_name());
			}
			if(CommonUtil.isSet(lemt.getDir_2_last_name())){
			  legalEntityData.setDir_2_last_name(lemt.getDir_2_last_name());
			}
			if(CommonUtil.isSet(lemt.getDir_2_res_address1())){
			  legalEntityData.setDir_2_res_address1(lemt.getDir_2_res_address1());
			}
			if(CommonUtil.isSet(lemt.getDir_2_res_address2())){
			  legalEntityData.setDir_2_res_address2(lemt.getDir_2_res_address2());
			}
			if(CommonUtil.isSet(lemt.getDir_2_res_city())){
			  legalEntityData.setDir_2_res_city(lemt.getDir_2_res_city());
			}
			if(CommonUtil.isSet(lemt.getDir_2_res_state())){
			  legalEntityData.setDir_2_res_state(lemt.getDir_2_res_state());
			}
			if(CommonUtil.isSet(lemt.getDir_2_res_country())){
			  legalEntityData.setDir_2_res_country(lemt.getDir_2_res_country());
			}
			if(CommonUtil.isSet(lemt.getDir_2_res_pincode())){
			  legalEntityData.setDir_2_res_pincode(lemt.getDir_2_res_pincode());
			}
			if(CommonUtil.isSet(lemt.getDir_2_mobile())){
			  legalEntityData.setDir_2_mobile(lemt.getDir_2_mobile());
			}
			if(CommonUtil.isSet(lemt.getDir_2_landline())){
			  legalEntityData.setDir_2_landline(lemt.getDir_2_landline());
			}
			if(CommonUtil.isSet(lemt.getDir_2_email())){
			  legalEntityData.setDir_2_email(lemt.getDir_2_email());
			}
			if(CommonUtil.isSet(lemt.getDir_2_id_proof())){
			  legalEntityData.setDir_2_id_proof(lemt.getDir_2_id_proof());
			}
			if(CommonUtil.isSet(lemt.getDir_2_id_proof_no())){
			  legalEntityData.setDir_2_id_proof_no(lemt.getDir_2_id_proof_no());
			}
			if(CommonUtil.isSet(lemt.getTin_bus_no())){
			  legalEntityData.setTin_bus_no(lemt.getTin_bus_no());
			}
			if(CommonUtil.isSet(lemt.getIt_regn_no())){
			  legalEntityData.setIt_regn_no(lemt.getIt_regn_no());
			}
			if(CommonUtil.isSet(lemt.getCreg_no())){
			  legalEntityData.setCreg_no(lemt.getCreg_no());
			}
			if(CommonUtil.isSet(lemt.getPan_no())){
			  legalEntityData.setPan_no(lemt.getPan_no());
			}
			if(CommonUtil.isSet(lemt.getReg_no())){
			  legalEntityData.setReg_no(lemt.getReg_no());
			}
			if(CommonUtil.isSet(lemt.getSt_no())){
			  legalEntityData.setSt_no(lemt.getSt_no());
			}
			if(CommonUtil.isSet(lemt.getVat_no())){
			  legalEntityData.setVat_no(lemt.getVat_no());
			}
			if(CommonUtil.isSet(lemt.getVerified_by())){
			  legalEntityData.setVerified_by(lemt.getVerified_by());
			}
			if(lemt.getVerified_date()!=null){
			  legalEntityData.setVerified_date(sdf.format(lemt.getVerified_date()));
			}
			if(CommonUtil.isSet(lemt.getWebsite())){
			  legalEntityData.setWebsite(lemt.getWebsite());
			}
			if(lemt.getMod_count()!=null){
			  legalEntityData.setMod_count(lemt.getMod_count());
			}
			if(CommonUtil.isSet(lemt.getCreated_by())){
			  legalEntityData.setCreated_by(lemt.getCreated_by());
			}
			if(lemt.getCreated_at()!=null){
			  legalEntityData.setCreated_at(sdf.format(lemt.getCreated_at()));
			}
			if(CommonUtil.isSet(lemt.getLast_edited_by())){
			  legalEntityData.setLast_edited_by(lemt.getLast_edited_by());
			}
			if(lemt.getLast_edited_at()!=null){
			  legalEntityData.setLast_edited_at(sdf.format(lemt.getLast_edited_at()));
			}
			if(CommonUtil.isSet(lemt.getOwnership())){
			  legalEntityData.setOwnership(lemt.getOwnership());
			}
			if(CommonUtil.isSet(lemt.getLicense_no())){
			  legalEntityData.setLicense_no(lemt.getLicense_no());
			}
			if(CommonUtil.isSet(lemt.getAadhaar_no())){
			  legalEntityData.setAadhaar_no(lemt.getAadhaar_no());
			}
			if(lemt.getLicense_validity()!=null){
			  legalEntityData.setLicense_validity(sdf.format(lemt.getLicense_validity()));
			}
		return legalEntityData;
	}
}

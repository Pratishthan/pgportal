package com.fonepaisa.fpportal.util;

import com.fonepaisa.fpportal.entity.SchoolMasterData;
import com.fonepaisa.fpportal.entity.SchoolMasterDataUpdate;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

public class SchoolCommonFunctions {
	
	
	public static Boolean checkStudentData(SchoolMasterData Obje_tobeUpd)
			throws PortalException {
		if (Obje_tobeUpd.getAdmission_No() == null) {
			throw new PortalException(
					PortalException.ADMISSION_NUMBER_MANDATORY);
		}
		if (Obje_tobeUpd.getAdmission_No().trim().isEmpty()) {
			throw new PortalException(
					PortalException.ADMISSION_NUMBER_MANDATORY);
		}
		if (Obje_tobeUpd.getAdmission_No().length() > 32) {
			throw new PortalException(PortalException.ADMISSION_NUMBER_INVALID);
		}
		if (CommonUtil.regexValidation(Obje_tobeUpd.getAdmission_No(),
				Constants.INVALID_ADMISSION_NO)) {
			throw new PortalException(PortalException.ADMISSION_NUMBER_INVALID);
		}
		if (Obje_tobeUpd.getYear_of_admission() == null) {
			throw new PortalException(
					PortalException.YEAR_OF_ADMISSION_MANDATORY);
		}
		if (Obje_tobeUpd.getYear_of_admission().trim().isEmpty()) {
			throw new PortalException(
					PortalException.YEAR_OF_ADMISSION_MANDATORY);
		}
		if (CommonUtil.regexValidation(Obje_tobeUpd.getYear_of_admission(),
				Constants.INVALID_NUMBER_REGEX)
				|| Obje_tobeUpd.getYear_of_admission().length() != 4) {
			throw new PortalException(PortalException.YEAR_OF_ADMISSION_INVALID);
		}
		if (Obje_tobeUpd.getStandard() == null) {
			throw new PortalException(
					PortalException.STUDENT_STANDARD_MANDATORY);
		}
		if (Obje_tobeUpd.getStandard().trim().isEmpty()) {
			throw new PortalException(
					PortalException.STUDENT_STANDARD_MANDATORY);
		}
		if (Obje_tobeUpd.getSection() == null) {
			throw new PortalException(PortalException.STUDENT_SECTION_MANDATORY);
		}
		if (Obje_tobeUpd.getSection().trim().isEmpty()) {
			throw new PortalException(PortalException.STUDENT_SECTION_MANDATORY);
		}
		if (Obje_tobeUpd.getName() == null) {
			throw new PortalException(PortalException.STUDENT_NAME_MANDATORY);
		}
		if (Obje_tobeUpd.getName().trim().isEmpty()) {
			throw new PortalException(PortalException.STUDENT_NAME_MANDATORY);
		}
		if (Obje_tobeUpd.getName().length() > 64
				|| CommonUtil.regexValidation(Obje_tobeUpd.getName(),
						Constants.INVALID_NAME_REGEX)) {
			throw new PortalException(PortalException.STUDENT_NAME_INVALID);
		}
		if (Obje_tobeUpd.getGuardian1_name() == null) {
			throw new PortalException(PortalException.GUARDIAN1_NAME_MANDATORY);
		}
		if (Obje_tobeUpd.getGuardian1_name().trim().isEmpty()) {
			throw new PortalException(PortalException.GUARDIAN1_NAME_MANDATORY);
		}
		if (Obje_tobeUpd.getGuardian1_name().length() > TypeConstants.GUARDIAN_NAME_MAX_LENGTH
				|| CommonUtil.regexValidation(Obje_tobeUpd.getGuardian1_name(),
						Constants.INVALID_NAME_REGEX)) {
			throw new PortalException(PortalException.INVALID_GUARDIAN1_NAME);
		}
		if (Obje_tobeUpd.getGuardian2_name() != null) {
			if (!Obje_tobeUpd.getGuardian2_name().trim().isEmpty()) {
				if (Obje_tobeUpd.getGuardian2_name().length() > TypeConstants.GUARDIAN_NAME_MAX_LENGTH
						|| CommonUtil.regexValidation(
								Obje_tobeUpd.getGuardian2_name(),
								Constants.INVALID_NAME_REGEX)) {
					throw new PortalException(
							PortalException.INVALID_GUARDIAN2_NAME);
				}
			}
		}
		if (Obje_tobeUpd.getGuardian1_Phone_No() == null) {
			throw new PortalException(PortalException.GUARDIAN1_PHONE_MANDATORY);
		}
		if (Obje_tobeUpd.getGuardian1_Phone_No().trim().isEmpty()) {
			throw new PortalException(PortalException.GUARDIAN1_PHONE_MANDATORY);
		}
		if ((Obje_tobeUpd.getGuardian1_Phone_No().length() != 10)
				|| CommonUtil.regexValidation(
						Obje_tobeUpd.getGuardian1_Phone_No(),
						Constants.INVALID_NUMBER_REGEX)) {
			throw new PortalException(PortalException.INVALID_GUARDIAN1_PHONE);
		}
		if (Obje_tobeUpd.getGuardian1_Email() == null) {
			throw new PortalException(PortalException.GUARDIAN1_EMAIL_MANDATORY);
		}
		if (Obje_tobeUpd.getGuardian1_Email().trim().isEmpty()) {
			throw new PortalException(PortalException.GUARDIAN1_EMAIL_MANDATORY);
		}
		if ((Obje_tobeUpd.getGuardian1_Email().length() > 64)
				|| !CommonUtil
						.regexValidation(Obje_tobeUpd.getGuardian1_Email(),
								Constants.EMAIL_REGEX)) {
			throw new PortalException(PortalException.INVALID_GUARDIAN1_EMAIL);
		}
		if (Obje_tobeUpd.getGuardian2_Phone_No() != null) {
			if (!Obje_tobeUpd.getGuardian2_Phone_No().trim().isEmpty()) {
				if ((Obje_tobeUpd.getGuardian2_Phone_No().length() != 10)
						|| CommonUtil.regexValidation(
								Obje_tobeUpd.getGuardian2_Phone_No(),
								Constants.INVALID_NUMBER_REGEX)) {
					throw new PortalException(
							PortalException.INVALID_GUARDIAN2_PHONE);
				}
			}
		}

		if (Obje_tobeUpd.getGuardian2_Email() != null) {
			if (!Obje_tobeUpd.getGuardian2_Email().trim().isEmpty()) {
				if ((Obje_tobeUpd.getGuardian2_Email().length() > 64)
						|| !CommonUtil.regexValidation(
								Obje_tobeUpd.getGuardian2_Email(),
								Constants.EMAIL_REGEX)) {
					throw new PortalException(
							PortalException.INVALID_GUARDIAN2_EMAIL);
				}
			}
		}
		if (Obje_tobeUpd.getBlood_group() != null) {
			if (!Obje_tobeUpd.getBlood_group().trim().isEmpty()) {
				if (Obje_tobeUpd.getBlood_group().length() > 5
						|| CommonUtil.regexValidation(
								Obje_tobeUpd.getBlood_group(),
								Constants.INVALID_BLOOD_GROUP)) {
					throw new PortalException(
							PortalException.BLOOD_GROUP_INVALID);
				}
			}
		}
		if (Obje_tobeUpd.getRoll_No() != null) {
			if (!Obje_tobeUpd.getRoll_No().trim().isEmpty()) {
				if (Obje_tobeUpd.getRoll_No().length() > 10
						|| CommonUtil.regexValidation(
								Obje_tobeUpd.getRoll_No(),
								Constants.INVALID_ALPHA_NUMERIC)) {
					throw new PortalException(
							PortalException.ROLL_NUMBER_INVALID);
				}
			}
		}
		return true;
	}

	public static SchoolMasterDataUpdate convertToUpdateObject(
			SchoolMasterData sch) {
		SchoolMasterDataUpdate schUpd = new SchoolMasterDataUpdate();

		if (sch.getSchool_id() != null) {
			schUpd.setSchool_id(sch.getSchool_id());
		}
		if (sch.getAdmission_No() != null) {
			schUpd.setAdmission_No(sch.getAdmission_No());
		}
		if (sch.getName() != null) {
			schUpd.setName(sch.getName());
		}
		if (sch.getRoll_No() != null) {
			schUpd.setRoll_No(sch.getRoll_No());
		}
		if (sch.getStudent_Date_of_birth() != null) {
			schUpd.setStudent_Date_of_birth(sch.getStudent_Date_of_birth());
		}
		if (sch.getYear_of_admission() != null) {
			schUpd.setYear_of_admission(sch.getYear_of_admission());
		}
		if (sch.getStandard() != null) {
			schUpd.setStandard(sch.getStandard());
		}
		if (sch.getSection() != null) {
			schUpd.setSection(sch.getSection());
		}
		if (sch.getTap_card_No() != null) {
			schUpd.setTap_card_No(sch.getTap_card_No());
		}
		if (sch.getGuardian1_name() != null) {
			schUpd.setGuardian1_name(sch.getGuardian1_name());
		}
		if (sch.getGuardian2_name() != null) {
			schUpd.setGuardian2_name(sch.getGuardian2_name());
		}
		if (sch.getGuardian1_Phone_No() != null) {
			schUpd.setGuardian1_Phone_No(sch.getGuardian1_Phone_No());
		}
		if (sch.getGuardian2_Phone_No() != null) {
			schUpd.setGuardian2_Phone_No(sch.getGuardian2_Phone_No());
		}
		if (sch.getGuardian1_Email() != null) {
			schUpd.setGuardian1_Email(sch.getGuardian1_Email());
		}
		if (sch.getGuardian2_Email() != null) {
			schUpd.setGuardian2_Email(sch.getGuardian2_Email());
		}
		if (sch.getPrimary_Contact() != null) {
			schUpd.setPrimary_Contact(sch.getPrimary_Contact());
		}
		if (sch.getBlood_group() != null) {
			schUpd.setBlood_group(sch.getBlood_group());
		}
		return schUpd;
	}

}

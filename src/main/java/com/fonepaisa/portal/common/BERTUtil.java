package com.fonepaisa.portal.common;

import java.sql.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;

import com.fonepaisa.portal.db.core.BERT;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.google.common.base.Splitter;

public class BERTUtil {
	
	private static Logger log = Logger.getLogger(BERTUtil.class);

	public static void createBERTRec(PortalSession portalSession, CommonRequestDTO req, String Batch_id, String Srl_num,
			String msg_type, String messageString) {
		String user = CommonUtil.getCurrentUser(req);
		BERT bertRec = new BERT();
		bertRec.setBatch_id(Batch_id);
		bertRec.setSrl_num(Srl_num);
		bertRec.setMsg_type(msg_type);
		String[] result = new String[10];
		int i = 0;
		for (String subString : Splitter.fixedLength(4000).split(messageString)) {
			result[i] = subString;
			i = i + 1;
		}
		if (CommonUtil.isSet(result[0])) {
			bertRec.setMsg_part_01(result[0]);
		}
		if (CommonUtil.isSet(result[1])) {
			bertRec.setMsg_part_02(result[1]);
		}
		if (CommonUtil.isSet(result[2])) {
			bertRec.setMsg_part_03(result[2]);
		}
		if (CommonUtil.isSet(result[3])) {
			bertRec.setMsg_part_04(result[3]);
		}
		if (CommonUtil.isSet(result[4])) {
			bertRec.setMsg_part_05(result[4]);
		}
		if (CommonUtil.isSet(result[5])) {
			bertRec.setMsg_part_06(result[5]);
		}
		if (CommonUtil.isSet(result[6])) {
			bertRec.setMsg_part_07(result[6]);
		}
		if (CommonUtil.isSet(result[7])) {
			bertRec.setMsg_part_08(result[7]);
		}
		if (CommonUtil.isSet(result[8])) {
			bertRec.setMsg_part_09(result[8]);
		}
		if (CommonUtil.isSet(result[9])) {
			bertRec.setMsg_part_10(result[9]);
		}
		bertRec.setMod_count(0);

		if (CommonUtil.isSet(user)) {
			bertRec.setCreated_by(user);
			bertRec.setLast_edited_by(user);
		}
		bertRec.setCreated_at(new Date(System.currentTimeMillis()));
		bertRec.setLast_edited_at(new Date(System.currentTimeMillis()));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, bertRec, Constants.INSERT);

	}

	public static BERT fetchBERTRec(PortalSession portalSession, String batch_id, String srl_num) {
		log.info("fetching bert record batch_id " + batch_id + " srl_num " + srl_num);
		Query query = portalSession.getCoreSession()
				.createQuery(" from BERT where batch_id = :batch_id and srl_num = :srl_num ")
				.setParameter("batch_id", batch_id).setParameter("srl_num", srl_num);
		@SuppressWarnings("unchecked")
		List<BERT> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			return resultList.get(0);
		}
	}

}

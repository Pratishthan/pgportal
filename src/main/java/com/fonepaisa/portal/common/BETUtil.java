package com.fonepaisa.portal.common;

import java.sql.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.BET;
import com.fonepaisa.portal.dto.CommonRequestDTO;

public class BETUtil {
	private static Logger log = Logger.getLogger(BETUtil.class);

	public static void createBETRec(PortalSession portalSession, CommonRequestDTO req, String batch_id, String prog_id,
			String event_id, String data_01, String data_02, String data_03, String data_04, String data_05,
			String data_06, String data_07, String data_08, String data_09, String data_10, String cb_url,
			String remarks, Integer tot_rec_cnt, Integer pending_processing, Integer succ_rec_cnt,
			Integer failed_rec_cnt, String session_id, String call_back_action) {
		BET betRec = new BET();
		//batch id should be unique and it is mandatory field
		betRec.setBatch_id(batch_id);
		betRec.setProg_id(prog_id);
		betRec.setEvent_id(event_id);
		betRec.setStatus_flg(Constants.PENDING);
		betRec.setReq_date(new Date(DBUtil.getDBDate(portalSession).getTime()));
		betRec.setReq_instn_id(req.getInstn_id());
		betRec.setReq_device_id(AATMAConstants.PORTAL_DEVICE_TYPE);
		betRec.setReq_user_id(req.getUser_id());
		betRec.setData_01(data_01);
		betRec.setData_02(data_02);
		betRec.setData_03(data_03);
		betRec.setData_04(data_04);
		betRec.setData_05(data_05);
		betRec.setData_06(data_06);
		betRec.setData_07(data_07);
		betRec.setData_08(data_08);
		betRec.setData_09(data_09);
		betRec.setData_10(data_10);
		betRec.setCb_url(cb_url);
		betRec.setRemarks(remarks);
		betRec.setTot_rec_cnt(tot_rec_cnt);
		betRec.setPending_processing(pending_processing);
		betRec.setSucc_rec_cnt(succ_rec_cnt);
		betRec.setFailed_rec_cnt(failed_rec_cnt);
		betRec.setSession_id(session_id);
		betRec.setCall_back_action(call_back_action);
		betRec.setCreated_at(new Date(System.currentTimeMillis()));
		betRec.setCreated_by(CommonUtil.getCurrentUser(req));
		betRec.setLast_edited_at(new Date(System.currentTimeMillis()));
		betRec.setLast_edited_by(CommonUtil.getCurrentUser(req));
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, betRec, Constants.INSERT);
	}

	public static BET fetchBETRec(PortalSession portalSession, String session_id) {
		log.info("fetching bet record session_id " + session_id );
		Query query = portalSession.getCoreSession()
				.createQuery(" from BET where session_id = :session_id ")
				.setParameter("session_id", session_id);
		@SuppressWarnings("unchecked")
		List<BET> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			return resultList.get(0);
		}
	}
}

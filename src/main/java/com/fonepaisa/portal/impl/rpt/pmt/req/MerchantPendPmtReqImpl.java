package com.fonepaisa.portal.impl.rpt.pmt.req;

import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.log4j.Logger;
import org.hibernate.Session;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ReportConstants;
import com.fonepaisa.portal.dto.InquireResultRecDTO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.rpt.RptPaymentRequestDTO;
import com.fonepaisa.portal.dto.rpt.RptPaymentRequestRecDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ReportImpl;
import com.fonepaisa.portal.interfaces.ReportInterface;
import com.fonepaisa.portal.vo.ReportMetaVO;

@Component
public class MerchantPendPmtReqImpl extends ReportImpl implements ReportInterface{
	static Logger log = Logger.getLogger(MerchantPendPmtReqImpl.class.getName());

	@Override
	public String getType() {
		return ReportConstants.MERCHANT_PEND_PMT_REQUESTS;
	}

	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		RptPaymentRequestDTO inputMsg=(RptPaymentRequestDTO) ioMsg;
		inputMsg.setMerchant_id(ioMsg.getInstn_id());
		/* Check date format */
		if (inputMsg.getFrom_date() != null && (inputMsg.getFrom_date().trim().isEmpty() ==false )){
			CommonUtil.validateDateFormat(inputMsg.getFrom_date(),Constants.INPUT_DATE_TIME_FORMAT,PortalException.START_DATE_FORMAT_IS_INVALID);
		}
		if (inputMsg.getTo_date() != null && (inputMsg.getTo_date().trim().isEmpty() ==false )){
			CommonUtil.validateDateFormat(inputMsg.getTo_date(),Constants.INPUT_DATE_TIME_FORMAT,PortalException.END_DATE_FORMAT_IS_INVALID);
		}


	}

	@Override
	public ReportMetaVO getMetaInfo(PortalSession portalSession) {
		ReportMetaVO rptMetaVO = new ReportMetaVO();
		rptMetaVO.setBusinessEntity("instn_id");
		rptMetaVO.setMessageClass(RptPaymentRequestDTO.class);
		return rptMetaVO;
	}

	@Override
	public Session getDBSession(PortalSession portalSession) {
		return portalSession.getCoreSession();
	}

	@Override
	public InquireResultRecDTO setResultSet(PortalSession portalSession,
			ResultSet rs) {
		RptPaymentRequestRecDTO rec= new RptPaymentRequestRecDTO();

		try {
			rec.setShort_session(rs.getString("short_session"));
			rec.setStatus_date(rs.getString("session_date"));
			rec.setInvoice_id(rs.getString("reference"));
			rec.setInvoice_date(rs.getString("session_date"));
			rec.setInvoice_amt(rs.getDouble("amt"));
			rec.setPayment_ref(rs.getString("session_id"));
			Blob tmpBlob=rs.getBlob("originating_message");
			rec.setOriginatingMsg(new String(tmpBlob.getBytes(1l, (int) tmpBlob.length())));
			return rec;

		} catch (SQLException e) {
			log.info(LoggerUtil.getStackTrace(e, portalSession));

		}

		return null;
	}

	@Override
	public PreparedStatement fetchPreparedStatment(Connection connection,
			InquiryRequestDTO fInqMsg) throws PortalException {
		RptPaymentRequestDTO inqMsg=(RptPaymentRequestDTO) fInqMsg;
		try {
			StringBuffer sqlBuf= new StringBuffer();
			sqlBuf.append("select session_id,short_session,instn_id,payee_instn_id,payee_id,payer_instn_id,");
			sqlBuf.append(" payer_id,reference,originating_message,to_char(session_date,'DD-MM-YYYY HH24:MI:SS') as session_date,amt");
			sqlBuf.append(" from PSN where session_date >= to_date(?,'DD-MM-YYYY HH24:MI:SS') ");
			sqlBuf.append(" and session_date <= to_date(?,'DD-MM-YYYY HH24:MI:SS') ");
			sqlBuf.append(" and payee_instn_id=? ");
			sqlBuf.append(" and sub_status= 'I' ");
			log.info("QUERY" +sqlBuf.toString());
			PreparedStatement stmt = connection.prepareStatement(sqlBuf.toString(), ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
			stmt.setString(1,inqMsg.getFrom_date());
			stmt.setString(2,inqMsg.getTo_date());
			stmt.setString(3,inqMsg.getMerchant_id());
			stmt.setFetchSize(1000);
			log.info("return statement"+stmt);
			
			return stmt;
		} catch (SQLException e) {
			log.info(LoggerUtil.getStackTrace(e));
		}
		throw new PortalException(PortalException.SYSTEM_ERROR);

	}

	@Override
	public String getEntityId(PortalSession fPortalSession,
			InquiryRequestDTO ioMsg) {
		return ioMsg.getInstn_id();
	}
	
	@Override
	public boolean prepareRecord(PortalSession portalSession,
			InquireResultRecDTO inqRec, InquiryRequestDTO fInqMsg) {
		RptPaymentRequestDTO inqMsg=(RptPaymentRequestDTO) fInqMsg;
		RptPaymentRequestRecDTO rec= (RptPaymentRequestRecDTO) inqRec;

		if (CommonUtil.isSet(rec.getOriginatingMsg())){
			try {
				JSONArray array=(JSONArray) (new JSONParser()).parse(rec.getOriginatingMsg());
				JSONObject message=(JSONObject) array.get(1);
				String note=(String) message.get("note");
				String addnl_info=(String) message.get("addnl_info");
				if (CommonUtil.isSet(inqMsg.getSearch())){
					if(false== RptMerchantPmtReqUtil.considerSearchCriteria(note,addnl_info,inqMsg.getSearch())){
						return false;
					}
				}
				rec.setAddnl_data(addnl_info);
				rec.setNotes(note);
				String store_id=(String) message.get("store_id");
				if(CommonUtil.isSet(store_id)){
					rec.setStore_id(store_id);
				}
				String fmt_user_id=(String) message.get("fmt_user_id");
				if(CommonUtil.isSet(fmt_user_id)){
					rec.setUser_id(fmt_user_id);
				}
			} catch (Exception e) {
				log.info(LoggerUtil.getStackTrace(e, portalSession));
				return false;
			}
		}
		return true;
		
	}


}

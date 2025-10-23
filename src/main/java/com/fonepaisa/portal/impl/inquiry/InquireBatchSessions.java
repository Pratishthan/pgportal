package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.BRL;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.dto.BatchSessionDTO;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.BankAccsListDTO;
import com.fonepaisa.portal.dto.inquiry.BatchSessionsDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;
@Service
public class InquireBatchSessions extends InquiryImpl implements InquiryRequestInterface{
	static Logger log = Logger.getLogger(InquireBatchSessions.class.getName());
	@Override
	public String getType() {
		return InquireConstants.BATCH_SESSIONS;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		BatchSessionsDTO request = (BatchSessionsDTO) ioMsg;
		CommonUtil.validateMandatoryInput(request.getBatch_id(), TypeConstants.BATCH_ID_LENGTH, PortalException.INVALID_BATCH_ID);
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		BatchSessionsDTO request = (BatchSessionsDTO) ioMsg;
		Query query =  (Query) portalSession.getCoreSession().createQuery("from BRL where "
				+ " batch_id = :batch_id")
				.setParameter("batch_id", request.getBatch_id());
		@SuppressWarnings("unchecked")
		ArrayList<BatchSessionDTO>resultSet=new ArrayList<BatchSessionDTO>();
		List<BRL> resultList = query.list();
		if (resultList != null){
			for(BRL brl : resultList){
				BatchSessionDTO rec = new BatchSessionDTO();
						rec.setSession_id(brl.getSession_id());
				rec.setBatch_id(brl.getBatch_id());
				rec.setEvent_id(brl.getEvent_id());
				rec.setId(brl.getId());
				rec.setInstn_id(brl.getInstn_id());
				rec.setDevice_id(brl.getDevice_id());
				rec.setNote(brl.getNote());
				rec.setStatus_flg(String.valueOf(brl.getStatus_flg()));
				rec.setAction_flg(String.valueOf(brl.getAction_flg()));
				rec.setUpload_flg(String.valueOf(brl.getUpload_flg()));
				if (CommonUtil.isSet(brl.getUser_id())){
					Uaut_Table userDtl=UserUtil.getUserDetails(portalSession,brl.getInstn_id(),brl.getUser_id());
					rec.setUser_id(userDtl.getFmt_user_id());
				}
				else {
					rec.setUser_id("");
				}
				
				rec.setStart_date(CommonUtil.convertDateToStringWithTime(brl.getCreated_at()));
				rec.setLast_update_date(CommonUtil.convertDateToStringWithTime(brl.getLast_edited_at()));
				String messageStr=CommonUtil.createMessageString(portalSession, brl.getMessage_log());
				rec.setMessage_log(messageStr);
				resultSet.add(rec);
			}
		}
		request.setRequests(resultSet);
		return;
	}
	@Override
	public ArrayList<?> fetchResultSet(PortalSession portalSession,
			InquiryRequestDTO ioMsg) {
		BatchSessionsDTO request = (BatchSessionsDTO) ioMsg;
		return request.getRequests();
	}
	@Override
	public void authorize(PortalSession portalSession, InquiryRequestDTO inquiryDto) throws PortalException {
		return; 
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("instn_id");
		metaVo.setResultSetClass(BatchSessionDTO.class);
		metaVo.setMessageClass(BatchSessionsDTO.class);
		metaVo.setResultSetField("requests");
		return metaVo;
	}
}

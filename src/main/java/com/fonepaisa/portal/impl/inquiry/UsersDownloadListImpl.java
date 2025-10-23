package com.fonepaisa.portal.impl.inquiry;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.InquireConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UserUtil;
import com.fonepaisa.portal.db.core.User_wallet_details;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.dto.inquiry.SITranDetail;
import com.fonepaisa.portal.dto.inquiry.SITranInquiryDTO;
import com.fonepaisa.portal.dto.inquiry.UsersListDTO;
import com.fonepaisa.portal.dto.process.UserDetailsObj;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.InquiryImpl;
import com.fonepaisa.portal.interfaces.InquiryRequestInterface;
import com.fonepaisa.portal.vo.InquireMetaVO;

@Service
public class UsersDownloadListImpl extends InquiryImpl implements InquiryRequestInterface {
	static Logger log = Logger.getLogger(UsersDownloadListImpl.class.getName());
	@Override
	public String getType() {
		return InquireConstants.USERS_DOWNLOAD;
	}
	@Override
	public void validate(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		UsersListDTO request = (UsersListDTO)ioMsg;
		if(!CommonUtil.isSet(request.getMobile_no())){
			if(!CommonUtil.isSet(request.getReq_fmt_user_id())){
				if((!CommonUtil.isSet(request.getFrom_date()) && !CommonUtil.isSet(request.getEnd_date())) || !CommonUtil.isSet(request.getRoles())){
					throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
				}
			} 
		}
		if(!CommonUtil.isSet(request.getReq_instn_id())){
			request.setReq_instn_id(request.getInstn_id());
		}
	}
	@Override
	public void inquire(PortalSession portalSession, InquiryRequestDTO ioMsg)
			throws PortalException {
		UsersListDTO request = (UsersListDTO)ioMsg;
		ArrayList<User_wallet_details> userList = new ArrayList<User_wallet_details>();
		if(CommonUtil.isSet(request.getReq_fmt_user_id())){
			User_wallet_details user_details        = UserUtil.getUserWalletDetailsOnFMTID(portalSession, request.getReq_instn_id(),request.getReq_fmt_user_id());
			userList.add(user_details);
		}else if(CommonUtil.isSet(request.getMobile_no())){
			userList = (ArrayList<User_wallet_details>) UserUtil.getUserWalletDetailsOnMobileNum(portalSession, request.getReq_instn_id(),request.getMobile_no());
		}else{
			userList = (ArrayList<User_wallet_details>) UserUtil.getUserWalletDetailsOnDateRange(portalSession, 
					request.getReq_instn_id(), request.getFrom_date(), 
					request.getEnd_date(), request.getRoles());
		}
		if(userList.size()>request.getMax_records() && request.getMax_records()>-1){
			throw new PortalException(PortalException.MORE_USERES_THAN_MAX_RECORDS);
		}
		request.setUsers(UserUtil.mapUserWalletData(portalSession, userList));
		request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
	}
	public ArrayList<?> fetchResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg){
		UsersListDTO request = (UsersListDTO)ioMsg;
		if(request.getReq_instn_id().equals(Constants.BAGRI)){
			return UserUtil.mapFarmerDataForDw(portalSession,request.getUsers());
		}else{
			//TODO to be modified and reduce elements
			return request.getUsers();
		}
	}
	@Override
	public String[] fetchResultSetKeysAndHeaders(PortalSession portalSession, InquiryRequestDTO ioMsg){
		UsersListDTO request = (UsersListDTO)ioMsg;
		if(request.getReq_instn_id().equals(Constants.BAGRI)){
			String[] resultArr = {Constants.FARMER_KEYS_FOR_DOWNLOAD,Constants.FARMER_HEADERS_FOR_DOWNLOAD};
			return resultArr;
		}else{
			//TODO to be modified and reduce elements
			return null;
		}
		
	}
	@Override
	public InquireMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		InquireMetaVO metaVo= new InquireMetaVO();
		metaVo.setBusinessEntity("req_instn_id");
		metaVo.setResultSetClass(UserDetailsObj.class);
		metaVo.setMessageClass(UsersListDTO.class);
		metaVo.setResultSetField("users");
		metaVo.setRefType(Constants.USER_DATA_DOWNLOAD_INQ_REF_TYPE);
		return metaVo;
	}

}

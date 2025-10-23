package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchSchoolFeeReqDTO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchSchoolFeeReqData")
public class FetchSchoolFeeReqData  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;

		static Logger log = Logger.getLogger(FetchSchoolFeeReqData.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
			log.info("school fee generate : Create Auth Object");
			FetchSchoolFeeReqDTO sch_DTO= (FetchSchoolFeeReqDTO)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(sch_DTO.getInstn_id());
			authorizeMessageVO.setUserId(sch_DTO.getUser_id());
			authorizeMessageVO.setToken(sch_DTO.getToken());
			authorizeMessageVO.setDeviceType(sch_DTO.getDevice_type());
			String hashInput=sch_DTO.getToken()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=sch_DTO.getUser_id();
			MessageSignatory signatory = new MessageSignatory();
			try {
				authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
			}
			catch (Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
			authorizeMessageVO.setHashInput(hashInput);
			log.info("school fee generate : Create Auth Object completed");
			return authorizeMessageVO;

		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			log.info("school fee generate : start validation");

			FetchSchoolFeeReqDTO sch_DTO= (FetchSchoolFeeReqDTO)ioMessage;
			log.info("school fee generate: start validation__ " + sch_DTO.toString());

			if (sch_DTO.getToken() == null){
				sch_DTO.setToken("");
			}
			if (sch_DTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (sch_DTO.getInstn_id() == null || sch_DTO.getInstn_id().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (sch_DTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (sch_DTO.getUser_id() == null ){
				sch_DTO.setUser_id("");
			}
			if (sch_DTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if (sch_DTO.getPay_ref() == null || sch_DTO.getPay_ref().trim().isEmpty()){
				throw new PortalException(PortalException.PAYMENT_REFERENCE_MANDATORY);
			}

			log.info("school fee generate  : completed validation"+sch_DTO);
		}
		@Override
		public Object process(Object ioMessage) throws PortalException {
			FetchSchoolFeeReqDTO sch_DTO= (FetchSchoolFeeReqDTO)ioMessage;
			ArrayList<FeeMasterTable> feeData = (ArrayList<FeeMasterTable>) uautDAO.fetchFeeData(sch_DTO.getPay_ref(),sch_DTO.getInstn_id());
			if(feeData == null || feeData.isEmpty()){
				throw new PortalException(PortalException.NO_FEE_DATA_PRESENT);
			}
			ArrayList<FeesComponentTable> feesData = (ArrayList<FeesComponentTable>) uautDAO.fetchFeesData(feeData.get(0).getSer_no(), sch_DTO.getInstn_id());
			sch_DTO.setFeeData(feeData);
			sch_DTO.setFeeList(feesData);
			String img_url= CommonUtil.fetchCloudinaryMerchImgURL(sch_DTO.getInstn_id());
			sch_DTO.setImg_url(img_url);
			Merchant_Master_Table merch_data =uautDAO.fetchMerchantDetail((String)sch_DTO.getInstn_id());
			String schoolName = merch_data.getName();
			String address 	  = merch_data.getAddress2()+" "+merch_data.getCity()+" "+merch_data.getPincode();
			sch_DTO.setMerch_Name(schoolName);
			sch_DTO.setMerch_address(address);
			sch_DTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
		    sch_DTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
			return sch_DTO;
			}
	}


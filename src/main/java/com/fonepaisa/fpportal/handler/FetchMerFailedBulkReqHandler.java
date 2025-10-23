package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchBulkFaileMerReq;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.merchleads.CollectPayTable;
import com.fonepaisa.portal.exception.PortalException;
@Service("FetchMerFailedBulkReqHandler")
public class FetchMerFailedBulkReqHandler implements ServiceRequestHandlerInterface {
			@Autowired
			private UautDAO uautDAO;
			@Autowired
			private ServiceRequestHandler serviceRequestHandler;
			@Autowired
			private AATMARequestsUtil aatmaRequestsUtil;

			static Logger log = Logger.getLogger(FetchMerFailedBulkReqHandler.class.getName());
			@Override
			public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
				log.info("FetchMerFailedBulkReqHandler handler : Create Auth Object");
			    FetchBulkFaileMerReq fetchFailedReqDTO= (FetchBulkFaileMerReq)ioMessage;
				AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
				authorizeMessageVO.setInstnId(fetchFailedReqDTO.getInstn_id());
				authorizeMessageVO.setUserId(fetchFailedReqDTO.getUser_id());
				authorizeMessageVO.setToken(fetchFailedReqDTO.getToken());
				authorizeMessageVO.setDeviceType(fetchFailedReqDTO.getDevice_type());
				String hashInput=fetchFailedReqDTO.getToken()+Constants.HASH_DELIMITER;
				hashInput+=fetchFailedReqDTO.getInstn_id()+Constants.HASH_DELIMITER;
				hashInput+=fetchFailedReqDTO.getUser_id();
				authorizeMessageVO.setHashInput(hashInput);
				log.info("FetchMerFailedBulkReqHandler : Create Auth Object completed");
				return authorizeMessageVO;
			}

			@Override
			public void validate(Object ioMessage) throws PortalException {
				log.info("FetchMerFailedBulkReqHandler : start validation");
				FetchBulkFaileMerReq fetchFailedReqDTO= (FetchBulkFaileMerReq)ioMessage;
				if (fetchFailedReqDTO.getToken() == null){
					fetchFailedReqDTO.setToken("");
				}
				if (fetchFailedReqDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
					throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
				}
				if (fetchFailedReqDTO.getInstn_id() == null || fetchFailedReqDTO.getInstn_id().trim().isEmpty()){
					throw new PortalException(PortalException.INSTN_ID_MANDATORY);
				}
				if (fetchFailedReqDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
				if (fetchFailedReqDTO.getUser_id() == null ){
					fetchFailedReqDTO.setUser_id("");
				}
				if (fetchFailedReqDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
					throw new PortalException(PortalException.USER_ID_INVALID);
				}
				if (fetchFailedReqDTO.getFrom_date() == null || fetchFailedReqDTO.getFrom_date().isEmpty()){
						throw new PortalException(PortalException.FROM_DATE_MANDATORY);
				}
				if (fetchFailedReqDTO.getTo_date() == null || fetchFailedReqDTO.getTo_date().isEmpty()){
						throw new PortalException(PortalException.FROM_DATE_MANDATORY);
				}
				log.info("FetchMerFailedBulkReqHandler : completed validation");
			}
			@Override
			public Object process(Object ioMessage) throws PortalException {
						FetchBulkFaileMerReq fetchFailedReqDTO	  = (FetchBulkFaileMerReq)ioMessage;
						Merchant_Master_Table memt = uautDAO.fetchMerchantDetail(fetchFailedReqDTO.getInstn_id());
						if(memt.getBulk_tmplt_id()==null || memt.getBulk_tmplt_id().trim().isEmpty()){
							fetchFailedReqDTO.setTmplt_id("CP");
						}else{
							fetchFailedReqDTO.setTmplt_id(memt.getBulk_tmplt_id());
						}
						 List<CollectPayTable> result_list = uautDAO.fetchfailedMerBR(fetchFailedReqDTO.getInstn_id(), "F",fetchFailedReqDTO.getFrom_date() , fetchFailedReqDTO.getTo_date());					
						 if (result_list == null || result_list.isEmpty()) {
							throw new PortalException(PortalException.NO_ENTRIES_FOR_DATE_RANGE);
						}else{
							ArrayList<CollectPayTable> arrList = new ArrayList<>();
							Iterator<CollectPayTable> itr = result_list.iterator();
							SimpleDateFormat sdf = new SimpleDateFormat(Constants.MER_EXP_DATE_FORMAT);
							
							while(itr.hasNext()){
								CollectPayTable cpt = itr.next();
								Date expDate = cpt.getExpiryDate();
								cpt.setExp_date(sdf.format(expDate));
								/*Date due_date = cpt.getDueDate();
								cpt.setDue_date(sdf.format(due_date));*/
								arrList.add(cpt);
							}
							fetchFailedReqDTO.setFailedList(arrList);
							fetchFailedReqDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
							fetchFailedReqDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
						}
			    return fetchFailedReqDTO;
			}
	}

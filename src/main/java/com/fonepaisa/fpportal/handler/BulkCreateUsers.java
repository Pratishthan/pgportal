package com.fonepaisa.fpportal.handler;

import java.text.ParseException;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BulkCreateUsersDTO;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.handler.ServiceRequestHandler;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.db.merchleads.BulkAddUser;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.exception.PortalException;

@Service("BulkCreateUsers")
public class BulkCreateUsers implements BulkProcessCSVInterface {
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	
	static Logger log = Logger.getLogger(SchoolBulkProcessCollectPay.class.getName());
	
	@Override
	public boolean validate(Object obj) {
		return true;
	}
	@Override
	public List<?> fetch(Object obj, UautDAO uautDAO) throws ParseException {
		BulkCreateUsersDTO bulkCreateUser= (BulkCreateUsersDTO)obj;
		String query = "from BulkAddUser  where "
				+ " created_by = '"+bulkCreateUser.getInstnId()+"__"+bulkCreateUser.getUserId()+"' "
				+ "and status = 'N' and  file_seq_no = "+bulkCreateUser.getFile_ser_no();
		log.info(query);
		@SuppressWarnings("unchecked")
		List<BulkAddUser> lst= (List<BulkAddUser>) uautDAO.runBulkProcessQuery(query);
		return lst;
	}
	@Override
	public void process(Object obj, List<?> lst, UautDAO uautDao) {
		log.info("bulk add user");
		@SuppressWarnings("unchecked")
		List<BulkAddUser> list = (List<BulkAddUser>) lst;
		BulkCreateUsersDTO bulkCreateUser= (BulkCreateUsersDTO)obj;
   	    
	    Date date = new Date();
	      long t = date.getTime();
			java.sql.Date sqldate = new java.sql.Date(t);
	   String Update_id= bulkCreateUser.getInstnId()+"__"+bulkCreateUser.getUserId();

	   bulkCreateUser.setTotalRecords(list.size());
		if(list != null) {
			Iterator <BulkAddUser> itr = list.iterator();
			while(itr.hasNext()) {
				BulkAddUser bau = new BulkAddUser();
				bau = itr.next();
				try{
					CreateSingleUserForMerchDTO req = (CreateSingleUserForMerchDTO) createRequestObj(bulkCreateUser, bau);
					log.info(" bulk add user" + req.toString());
					req = this.createUser(req);
					if(req.getRespCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
						bulkCreateUser.setSuccessRecords(bulkCreateUser.getSuccessRecords() + 1);
						uautDao.updateCreateUserStatus(bau.getSer_no(), "Y",sqldate,Update_id,null);
					}else{
						bulkCreateUser.setErrorRecords(bulkCreateUser.getErrorRecords() + 1);
						uautDao.updateCreateUserStatus(bau.getSer_no(), "F", sqldate,Update_id,req.getRespMsg());
					}
				}catch(Exception e) {
					e.printStackTrace();
				}
			}
		}
		bulkCreateUser.setRespCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
	}
	
	@Override
	public Object createRequestObj(Object bulkDTO, Object bulkAddUser) {
		log.info("requesting proces");
		BulkCreateUsersDTO bulkCreateUser= (BulkCreateUsersDTO)bulkDTO;
		
		BulkAddUser bau = (BulkAddUser)bulkAddUser;
		CreateSingleUserForMerchDTO csufm = new  CreateSingleUserForMerchDTO();
		csufm.setInstn_id(bulkCreateUser.getInstnId());
		csufm.setUser_id(bulkCreateUser.getUserId()); 
		csufm.setDevice_id(bulkCreateUser.getDeviceType()); 
		csufm.setToken(bulkCreateUser.getToken()); 
		csufm.setMerchantId_TBC(bau.getMerch_id());
		csufm.setUser_id_TBC(bau.getUser_id());
		csufm.setName_TBC(bau.getName());
		csufm.setRole_TBC(bau.getRole());
		csufm.setAct_usr(bulkCreateUser.getAct_usr());
		csufm.setAddWallet_TBC(bulkCreateUser.getAdd_wallet());
		csufm.setGenerate_otp_TBC(bulkCreateUser.getGenerate_otp_TBC());
		csufm.setMobileNo_TBC(bau.getMobile_no());
		csufm.setEmail_TBC(bau.getEmail());
		if(bau.getEmail()!=null){
			csufm.setEmail_TBC(bau.getEmail());
		}
		if(bau.getCashout_account_no()!=null){
			csufm.setCashout_account_no(bau.getCashout_account_no());
		}
		if(bau.getCashout_ifsc_code()!=null){
			csufm.setCashout_ifsc_code(bau.getCashout_ifsc_code());
		}
		if(bau.getUser_category()!=null){
			csufm.setUser_category(bau.getUser_category());
		}
		if(bau.getAadhaar_no()!=null){
			csufm.setAadhaar_no(bau.getAadhaar_no());;
		}
		csufm.setPassword_TBC(bau.getPassword());  
		return csufm;
	}
	public CreateSingleUserForMerchDTO createUser(CreateSingleUserForMerchDTO req) throws PortalException {
		try{
			log.info("request data__ " + req.toString());
			req=(CreateSingleUserForMerchDTO)serviceRequestHandler.process(MessageConstants.CREATE_SINGLE_USER_FOR_MERCHANT,req);
	        log.info("request completed__");
	        return req;
        }catch(PortalException e){
        	req.setRespCode(PortalException.getCode(e.getMessage()));
        	req.setRespMsg(PortalException.getDescription(e.getMessage()));
            log.info("create user failed ["+req.getRespCode()+"]["+req.getRespMsg()+"]");
            return req;
        }
	}
	
}

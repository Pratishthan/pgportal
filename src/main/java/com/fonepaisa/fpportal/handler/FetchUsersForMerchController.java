package com.fonepaisa.fpportal.handler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchUsersForMerchDTO;
import com.fonepaisa.fpportal.dto.UserDetailsFetch;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.exception.PortalException;

@Service("FetchUsersForMerchController")
public class FetchUsersForMerchController implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;


	static Logger log = Logger.getLogger(FetchUsersForMerchController.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		log.info("FetchUsersForMerchController : Create Auth Object");
		FetchUsersForMerchDTO fetchUFMDTO= (FetchUsersForMerchDTO)ioMessage;
		AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
		authorizeMessageVO.setInstnId(fetchUFMDTO.getInstn_id());
		authorizeMessageVO.setUserId(fetchUFMDTO.getUser_id());
		authorizeMessageVO.setToken(fetchUFMDTO.getToken());
		authorizeMessageVO.setDeviceType(fetchUFMDTO.getDevice_type());
		String hashInput=fetchUFMDTO.getToken()+Constants.HASH_DELIMITER;
		hashInput+=fetchUFMDTO.getInstn_id()+Constants.HASH_DELIMITER;
		hashInput+=fetchUFMDTO.getUser_id();
		MessageSignatory signatory = new MessageSignatory();
		try {
			authorizeMessageVO.setMsgHash(signatory.generateHashForMessage(hashInput,uautDAO));
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		authorizeMessageVO.setHashInput(hashInput);
		log.info("FetchUsersForMerchController : Create Auth Object completed");
		return authorizeMessageVO;
	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("FetchUsersForMerchController : start validation");

		FetchUsersForMerchDTO fetchUFMDTO= (FetchUsersForMerchDTO)ioMessage;
		log.info("FetchUsersForMerchController : start validation__ " + fetchUFMDTO.toString());

		if (fetchUFMDTO.getToken() == null){
			fetchUFMDTO.setToken("");
		}
		if (fetchUFMDTO.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (fetchUFMDTO.getInstn_id() == null || fetchUFMDTO.getInstn_id().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (fetchUFMDTO.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (fetchUFMDTO.getUser_id() == null){
			fetchUFMDTO.setUser_id("");
		}
		if (fetchUFMDTO.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if ((fetchUFMDTO.getMerchantId() == null||fetchUFMDTO.getMerchantId().trim().isEmpty())&& ! uautDAO.isOperations(fetchUFMDTO.getInstn_id())){
			fetchUFMDTO.setMerchantId(fetchUFMDTO.getInstn_id());
		}
		if (fetchUFMDTO.getMerchantId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.MERCHANT_ID_INVALID);
		}
		log.info("FetchUsersForMerchController : completed validation"+fetchUFMDTO);
	}
	@Override
	public Object process(Object ioMessage) throws PortalException {
		FetchUsersForMerchDTO fetchUFMDTO= (FetchUsersForMerchDTO)ioMessage;
		List<Uaut_Table> result_list = uautDAO.fetchUserForMerchant(fetchUFMDTO.getMerchantId(),
									fetchUFMDTO.getInclRoles().split(Pattern.quote(",")),
									fetchUFMDTO.getExclRoles().split(Pattern.quote(",")));
			if (result_list == null || result_list.isEmpty()) {
				throw new PortalException(PortalException.NO_USERS_FOR_MERCHANT);
			}else{
				ArrayList<UserDetailsFetch> resultSet1 = new ArrayList<UserDetailsFetch>();
			 	Iterator<Uaut_Table> iterator_resultList=result_list.iterator();
				while(iterator_resultList.hasNext()){
						Uaut_Table User_row = iterator_resultList.next();
						UserDetailsFetch UserFetch_row = new UserDetailsFetch();
						if(CommonUtil.isSet(User_row.getUser_instn_Id())) {
						    UserFetch_row.setUser_instn_Id(User_row.getUser_instn_Id());
						}
						if(CommonUtil.isSet(User_row.getUser_Id())) {
						    UserFetch_row.setUser_Id(User_row.getUser_Id());
						}
						if(CommonUtil.isSet(User_row.getFmt_user_id())) {
						    UserFetch_row.setFmt_user_id(User_row.getFmt_user_id());
						}
						if(CommonUtil.isSet(User_row.getDisable_flg())) {
						    UserFetch_row.setDisable_flg(User_row.getDisable_flg());
						}
						if(CommonUtil.isSet(User_row.getRoles())) {
						    UserFetch_row.setRole(User_row.getRoles());
						}
						if(CommonUtil.isSet(User_row.getUser_first_name())) {
						    UserFetch_row.setUser_first_name(User_row.getUser_first_name());
						}
						if(CommonUtil.isSet(User_row.getUser_last_name())) {
						    UserFetch_row.setUser_last_name(User_row.getUser_last_name());
						}
						if(CommonUtil.isSet(User_row.getUser_category())) {
						    UserFetch_row.setUser_category(User_row.getUser_category());
						}
						if(CommonUtil.isSet(User_row.getUser_category_desc())) {
						    UserFetch_row.setUser_category_desc(User_row.getUser_category_desc());
						}
						if(CommonUtil.isSet(User_row.getMobile_num())) {
						    UserFetch_row.setMobile_num(User_row.getMobile_num());
						}
						if(CommonUtil.isSet(User_row.getUdf_role())) {
						    UserFetch_row.setUdf_role(User_row.getUdf_role());
						}
						if(CommonUtil.isSet(User_row.getEmail_id())) {
						    UserFetch_row.setEmail(User_row.getEmail_id());
						}
						if(User_row.getActive_from_date() !=null){
							Date active_from_date = new Date(User_row.getActive_from_date().getTime()); 
							
							SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
							String active_date_str = sdf.format(active_from_date);
						    UserFetch_row.setActive_from_date(active_date_str);
						    Date current_date = new Date(); 
						    if(current_date.compareTo(active_from_date)>0){
						    	UserFetch_row.setStatus(Constants.ACTIVE_USER);
						    }else{
						    	UserFetch_row.setStatus(Constants.BLOCKED_USER);
						    }
						}else{
							UserFetch_row.setStatus(Constants.NOT_USED_USER);
						}
						UserFetch_row.setNo_of_invalid_attempts(User_row.getNo_of_invalid_attempts());
						resultSet1.add(UserFetch_row);
				}
				fetchUFMDTO.setUsers_list(resultSet1);
				fetchUFMDTO.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
				fetchUFMDTO.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
				return fetchUFMDTO;
			}
	}
}

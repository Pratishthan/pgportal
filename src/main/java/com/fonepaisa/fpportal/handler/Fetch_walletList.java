package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.FetchCard_ListonStatus;
import com.fonepaisa.fpportal.dto.Wallets_details;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.exception.PortalException;

@Service("Fetch_walletList")
public class Fetch_walletList  implements ServiceRequestHandlerInterface {
		@Autowired
		private UautDAO uautDAO;
		@Autowired
		private ServiceRequestHandler serviceRequestHandler;
		@Autowired
		private AATMARequestsUtil aatmaRequestsUtil;
		
		static Logger log = Logger.getLogger(WalletGetBalance.class.getName());
		@Override
		public AuthorizeMessageVO getAuthorizeObject(Object ioMessage)
				throws PortalException {
			
			log.info("WalletGetBalance : Create Auth Object");
			FetchCard_ListonStatus fetch_walletlistINQ= (FetchCard_ListonStatus)ioMessage;
			AuthorizeMessageVO authorizeMessageVO= new AuthorizeMessageVO();
			authorizeMessageVO.setInstnId(fetch_walletlistINQ.getInstn_id());
			authorizeMessageVO.setUserId(fetch_walletlistINQ.getUser_id());
			authorizeMessageVO.setDeviceType(fetch_walletlistINQ.getDevice_type());
			authorizeMessageVO.setDeviceId(fetch_walletlistINQ.getDevice_id());
			authorizeMessageVO.setToken(fetch_walletlistINQ.getToken());
			authorizeMessageVO.setMsgHash(fetch_walletlistINQ.getMsg_hash());
			
			String hashInput=fetch_walletlistINQ.getToken()+Constants.HASH_DELIMITER;
			hashInput+=fetch_walletlistINQ.getInstn_id()+Constants.HASH_DELIMITER;
			hashInput+=fetch_walletlistINQ.getUser_id()+Constants.HASH_DELIMITER;

			authorizeMessageVO.setHashInput(hashInput);
			log.info("WalletGetBalance : Create Auth Object completed");
			return authorizeMessageVO;

		}

		@Override
		public void validate(Object ioMessage) throws PortalException {
			FetchCard_ListonStatus fetch_walletlistINQ= (FetchCard_ListonStatus)ioMessage;
			
			fetch_walletlistINQ.setVer("1.0");
			if (fetch_walletlistINQ.getToken() == null){
				fetch_walletlistINQ.setToken("");
			}
			if (fetch_walletlistINQ.getToken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			} 
			if (fetch_walletlistINQ.getMsg_hash() == null || fetch_walletlistINQ.getMsg_hash().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (fetch_walletlistINQ.getMsg_hash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			log.info("WalletGetBalance : Institution check");
			if (fetch_walletlistINQ.getInstn_id() == null || fetch_walletlistINQ.getInstn_id().trim().isEmpty()){
				log.info("WalletGetBalance : Institution ID IS MANDATORY");
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (fetch_walletlistINQ.getInstn_id().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (fetch_walletlistINQ.getUser_id() == null ){
				fetch_walletlistINQ.setUser_id("");
			}
			if (fetch_walletlistINQ.getUser_id().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if (fetch_walletlistINQ.getDevice_type() == null ){
				fetch_walletlistINQ.setDevice_type("");
			}
			if (fetch_walletlistINQ.getDevice_type().length()>TypeConstants.DEVICE_TYPE_LENGTH){
				throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
			}
			if (fetch_walletlistINQ.getDevice_id() == null ){
				fetch_walletlistINQ.setDevice_id("");
			}
			if (fetch_walletlistINQ.getDevice_id().length()> TypeConstants.DEVICE_ID_LENGTH){
				throw new PortalException(PortalException.DEVICE_ID_INVALID);
			}

		}

		@Override
		public Object process(Object ioMessage) throws PortalException {
			log.info("WalletFundsTransfer : start process");
			FetchCard_ListonStatus fetch_walletlistINQ= (FetchCard_ListonStatus)ioMessage;
			
			List<wallet_account_master> result_list= uautDAO.fetch_wallet_status(fetch_walletlistINQ);
			ArrayList<Wallets_details> resultSet= new ArrayList<Wallets_details>(); 
			Iterator<wallet_account_master> iterator_resultList=result_list.iterator();
			  while(iterator_resultList.hasNext()){
				  wallet_account_master fetched_wallet_list=iterator_resultList.next();
				  Wallets_details wallet_details_row = new Wallets_details();
				  if(fetched_wallet_list.getInstn_id()!=null){
					  wallet_details_row.setInstn_id(fetched_wallet_list.getInstn_id());	
					  }
				  if(fetched_wallet_list.getAcct_status()!=null){
					  wallet_details_row.setStatus(fetched_wallet_list.getAcct_status().toString());	
					  }
				  if(fetched_wallet_list.getWallet_fmt_id()!=null){
					  wallet_details_row.setWallet_fmt_id(fetched_wallet_list.getWallet_fmt_id());	
					  }
				resultSet.add(wallet_details_row);  
		       }
			fetch_walletlistINQ.setWalletList(resultSet);
			fetch_walletlistINQ.setResponse_code("0000");
			fetch_walletlistINQ.setResponse_message("Success");
			log.info("WalletGetBalance : completed process");
			return fetch_walletlistINQ;
		}
}

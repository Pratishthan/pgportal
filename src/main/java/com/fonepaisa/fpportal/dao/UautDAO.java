package com.fonepaisa.fpportal.dao;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.Format;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletResponse;
import javax.sql.rowset.serial.SerialException;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.BeanUtilsBean;
import org.apache.log4j.Logger;
import org.bouncycastle.util.encoders.Hex;
import org.bouncycastle.util.io.pem.PemReader;
//import org.cloudinary.json.JSONArray;
import org.json.JSONArray;
import org.hibernate.Criteria;
import org.hibernate.Hibernate;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.StandardBasicTypes;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cloudinary.utils.StringUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.aatma.handler.GetWalletDetail;
import com.fonepaisa.fpportal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.fpportal.branch.ZipFileProcessing;
import com.fonepaisa.fpportal.common.GenerateMsgId;
import com.fonepaisa.fpportal.controller.UIController;
import com.fonepaisa.fpportal.dto.APIKeyDTO;
import com.fonepaisa.fpportal.dto.AddWalletDTO;
import com.fonepaisa.fpportal.dto.AggrSumEpgid;
import com.fonepaisa.fpportal.dto.AvailableEnabledMenusDTO;
import com.fonepaisa.fpportal.dto.AvailableHeadDTO;
import com.fonepaisa.fpportal.dto.BankDetailDTO;
import com.fonepaisa.fpportal.dto.BankPayoutDtlsList;
import com.fonepaisa.fpportal.dto.BeneInstrDTO;
import com.fonepaisa.fpportal.dto.BinDetailDTO;
import com.fonepaisa.fpportal.dto.BulkUploadDTO;
import com.fonepaisa.fpportal.dto.ConsReportData;
import com.fonepaisa.fpportal.dto.CreateMerchantDTO;
import com.fonepaisa.fpportal.dto.DashOverviewDTO;
import com.fonepaisa.fpportal.dto.DashboardHeadDTO;
import com.fonepaisa.fpportal.dto.DashboardTranDTO;
import com.fonepaisa.fpportal.dto.DashboardTxnDTO;
import com.fonepaisa.fpportal.dto.FetchAutoSuggestDTO;
import com.fonepaisa.fpportal.dto.FetchBulkCreateUserListDTO;
import com.fonepaisa.fpportal.dto.EPGM;
import com.fonepaisa.fpportal.dto.EmpIdFetchHead;
import com.fonepaisa.fpportal.dto.EnabledHeadDTO;
import com.fonepaisa.fpportal.dto.ExistingChargesDTO;
import com.fonepaisa.fpportal.dto.FetchCard_ListonStatus;
import com.fonepaisa.fpportal.dto.FetchBulkSchoolReq;
import com.fonepaisa.fpportal.dto.FetchConvFeePolDTO;
import com.fonepaisa.fpportal.dto.FundsTranWalletBalanceDTO;
import com.fonepaisa.fpportal.dto.GSTInvReportViewList;
import com.fonepaisa.fpportal.dto.GenerateMerchIdDTO;
import com.fonepaisa.fpportal.dto.GetEmpIdNameRecordDTO;
import com.fonepaisa.fpportal.dto.GetStoreDetails;
import com.fonepaisa.fpportal.dto.FeeComponentListDTO;
import com.fonepaisa.fpportal.dto.GroupedPCETList;
import com.fonepaisa.fpportal.dto.InquireFundsDTO;
import com.fonepaisa.fpportal.dto.InquireReversalDTO;
import com.fonepaisa.fpportal.dto.KeyPairDTO;
import com.fonepaisa.fpportal.dto.LastUplodTranDateDTO;
import com.fonepaisa.fpportal.dto.LeadsMerchantDTO;
import com.fonepaisa.fpportal.dto.LoadFormIdDTO;
import com.fonepaisa.fpportal.dto.MenuFetchHeadDTO;
import com.fonepaisa.fpportal.dto.MenuListDTO;
import com.fonepaisa.fpportal.dto.MerchPayoutList;
import com.fonepaisa.fpportal.dto.MerchanListDTO;
import com.fonepaisa.fpportal.dto.ExtPgRefDTO;
import com.fonepaisa.fpportal.dto.MerchantAvailDTO;
import com.fonepaisa.fpportal.dto.MerchantDetailedInfoDTO;
import com.fonepaisa.fpportal.dto.MerchantDetailsDTO;
import com.fonepaisa.fpportal.dto.MerchantInfoDTO;
import com.fonepaisa.fpportal.dto.MerchantInquirePayments;
import com.fonepaisa.fpportal.dto.MerchantStoreList;
import com.fonepaisa.fpportal.dto.NotifyNewMerchantDTO;
import com.fonepaisa.fpportal.dto.OnboardingDashDTO;
import com.fonepaisa.fpportal.dto.PGEnableDTO;
import com.fonepaisa.fpportal.dto.PGEnableRequest;
import com.fonepaisa.fpportal.dto.PayUsingShortUrlDTO;
import com.fonepaisa.fpportal.dto.PayoutBankDetailDTO;
import com.fonepaisa.fpportal.dto.PayoutReqDTO;
import com.fonepaisa.fpportal.dto.Payout_indiv_detail;
import com.fonepaisa.fpportal.dto.ReconAddressTypes;
import com.fonepaisa.fpportal.dto.ReferralEarningsDTO;
import com.fonepaisa.fpportal.dto.RevTranDTO;
import com.fonepaisa.fpportal.dto.SetupChargesDTO;
import com.fonepaisa.fpportal.dto.SplitInqireDetailDTO;
import com.fonepaisa.fpportal.dto.SplitTran;
import com.fonepaisa.fpportal.dto.SplitTranInquireDTO;
import com.fonepaisa.fpportal.dto.StoreDTO;
import com.fonepaisa.fpportal.dto.StoreDetailedInfoDTO;
import com.fonepaisa.fpportal.dto.SucessTransDTO;
import com.fonepaisa.fpportal.dto.SucessTxnDTO;
import com.fonepaisa.fpportal.dto.SwapChargesDTO;
import com.fonepaisa.fpportal.dto.TransactionHistoryDTO;
import com.fonepaisa.fpportal.dto.TransactionHistoryHeadDTO;
import com.fonepaisa.fpportal.dto.TxnData;
import com.fonepaisa.fpportal.dto.UpdateMenuPermissionDTO;
import com.fonepaisa.fpportal.dto.UpdateMenuPermissionHeadDTO;
import com.fonepaisa.fpportal.dto.KycDTO;
import com.fonepaisa.fpportal.dto.ChargesDTO;
import com.fonepaisa.fpportal.dto.ChargesFormIdDTO;
import com.fonepaisa.fpportal.dto.ChargesSwapCheckDTO;
import com.fonepaisa.fpportal.dto.CheckSavedChargesDTO;
import com.fonepaisa.fpportal.dto.SettlementDTO;
import com.fonepaisa.fpportal.dto.UpsertFormDTO;
import com.fonepaisa.fpportal.dto.UserInfoDTO;
import com.fonepaisa.fpportal.dto.Beneficiaries_Detail;
import com.fonepaisa.fpportal.dto.WalletBalInqDTO;
import com.fonepaisa.fpportal.entity.Branch_Records;
import com.fonepaisa.fpportal.entity.Institution_Interface_Table;
import com.fonepaisa.fpportal.entity.Intimation_Event_Mapper;
import com.fonepaisa.fpportal.dto.ReconTrnxnList;
import com.fonepaisa.fpportal.entity.DataCacheTable;
import com.fonepaisa.fpportal.entity.Message_log_table;
import com.fonepaisa.fpportal.entity.Mof;
import com.fonepaisa.fpportal.entity.PMET;
import com.fonepaisa.fpportal.entity.Payment_Merchant_Table;
import com.fonepaisa.fpportal.entity.Payment_detail_inq;
import com.fonepaisa.portal.db.core.Pg_Secure;
import com.fonepaisa.fpportal.entity.SPDI;
import com.fonepaisa.fpportal.entity.SPI_MBT_MEMT_PMET;
import com.fonepaisa.fpportal.entity.SchoolMasterData;
import com.fonepaisa.fpportal.entity.SplitPayoutInst;
import com.fonepaisa.fpportal.entity.Super_Merchant_Master;
import com.fonepaisa.fpportal.entity1.MerchantImageTable;
import com.fonepaisa.fpportal.entity1.Merchant_leads_details;
import com.fonepaisa.fpportal.entity1.Portal_MQP;
import com.fonepaisa.fpportal.entity.User_Role;
import com.fonepaisa.fpportal.entity.User_menu;
import com.fonepaisa.fpportal.handler.AddWalletHandler;
import com.fonepaisa.fpportal.handler.ServiceRequestHandler;
import com.fonepaisa.fpportal.handler.WalletGetBalance;
import com.fonepaisa.portal.common.GenerateShortCode;
import com.fonepaisa.fpportal.vo.BankIntimationVO;
import com.fonepaisa.fpportal.vo.MerchantMapVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ComputationUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.PdtUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProgramConstants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.invoice.InvoiceConstants;
import com.fonepaisa.portal.db.core.CCD;
import com.fonepaisa.portal.db.core.CCM;
import com.fonepaisa.portal.db.core.Consumer_Master_Table;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.EPGMT;
import com.fonepaisa.portal.db.core.EXT_PAYMENT_INFO_FILE;
import com.fonepaisa.portal.db.core.HolidayTable;
import com.fonepaisa.portal.db.core.IEC;
import com.fonepaisa.portal.db.core.IIT;
import com.fonepaisa.portal.db.core.INMT;
import com.fonepaisa.portal.db.core.LEMT;
import com.fonepaisa.portal.db.core.MAT;
import com.fonepaisa.portal.db.core.MPT;
import com.fonepaisa.portal.db.core.MerchantBeneTable;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.db.core.PDT;
import com.fonepaisa.portal.db.core.PG_BIN_CACHE_SYN;
import com.fonepaisa.portal.db.core.PG_IIT_SYN;
import com.fonepaisa.portal.db.core.PG_MPM;
import com.fonepaisa.portal.db.core.PG_MPT;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.PRTE;
import com.fonepaisa.portal.db.core.PropertyFile;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.db.core.ReversalRequestLog;
import com.fonepaisa.portal.db.core.SIMT;
import com.fonepaisa.portal.db.core.SITT;
import com.fonepaisa.portal.db.core.SYSDIM;
import com.fonepaisa.portal.db.core.SecureStore;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.db.merchleads.BranchCreditsDetails;
import com.fonepaisa.portal.db.merchleads.BulkAddUser;
import com.fonepaisa.portal.db.merchleads.BulkTranCreditTable;
import com.fonepaisa.portal.db.merchleads.CollectPayTable;
import com.fonepaisa.portal.db.merchleads.EventsDefinition;
import com.fonepaisa.portal.db.merchleads.EvtToTmplt;
import com.fonepaisa.portal.db.merchleads.ExcelArchiveTable;
import com.fonepaisa.portal.db.merchleads.FMTJoinFCT;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.db.merchleads.TemplateMasterTable;
import com.fonepaisa.portal.dto.SIRequestRegisterDTO;
import com.fonepaisa.portal.dto.common.AttemptData;
import com.fonepaisa.portal.dto.common.AttemptDetailDTO;
import com.fonepaisa.portal.dto.common.InquirePayList;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.factory.UploadRequestFactory;
import com.fonepaisa.portal.factory.UploadRequestUpdateFactory;
import com.fonepaisa.portal.impl.inquiry.invoice.InvoiceListImpl;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;
import com.fonepaisa.portal.interfaces.UploadRequestUpdateHandlerInterface;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

@Service("uautDAO")
@Transactional(rollbackFor = Exception.class)
public class UautDAO{

    @Autowired
    ServiceRequestHandler serviceRequestHandler;
    @Autowired
	@Qualifier("sessionFactory")
	private SessionFactory sessionFactory;
	static Logger log = Logger.getLogger(UautDAO.class.getName());
	public Session getCurrentSession() {
		log.info("OPENCONNECTIONS = " + sessionFactory.getStatistics().getConnectCount()
				+ " ," + sessionFactory.toString());
		return sessionFactory.getCurrentSession();
	}

	@Autowired
	@Qualifier("sessionFactory2")
	private SessionFactory sessionFactory2;
	public Session getCurrentSession2() {
		return sessionFactory2.getCurrentSession();
	}
	@Autowired
	@Qualifier("sessionFactory3")
	private SessionFactory sessionFactory3;
	public Session getCurrentSession3() {
		return sessionFactory3.getCurrentSession();
	}
	public List listP(String query) {
		List list = null;
		list = getCurrentSession().createQuery(query).list();
		return list;
	}
	public List<Uaut_Table> getUserDetails(String userName) {
		List<Uaut_Table> list = listJ("from Uaut_Table where user_Id='"+ userName + "'");
		return list;
	}
	public Uaut_Table getUserDetailsOnMerch(String fmt_user_id,String instn_id) {
		Query query = getCurrentSession().createQuery("from Uaut_Table where "
				+ " fmt_user_Id = :user_id and user_instn_id = :instn_id")
				.setParameter("user_id", fmt_user_id)
				.setParameter("instn_id", instn_id);
		Uaut_Table uaut = (Uaut_Table) query.uniqueResult();
		return uaut;
	}
	public Uaut_Table getUserDetailsOnUserIdForMerch(String user_id,String instn_id) {
		Query query = getCurrentSession().createQuery("from Uaut_Table where "
				+ " user_Id = :user_id and user_instn_id = :instn_id")
				.setParameter("user_id", user_id)
				.setParameter("instn_id", instn_id);
		Uaut_Table uaut = (Uaut_Table) query.uniqueResult();
		return uaut;
	}
	public Uaut_Table getUserDetailsfromFMTUserId(String fmt_id,String merchId) {
		Query query= getCurrentSession().createQuery("from Uaut_Table where fmt_user_id = :fmt_user_id"
				+ " and user_instn_Id = :merchid")
				.setParameter("fmt_user_id", fmt_id)
				.setParameter("merchid", merchId);
		Uaut_Table uaut = (Uaut_Table) query.uniqueResult();
		return uaut;
	}
	public String getFmtUserOnMerchUserId(String user_id,String instn_id) {
		Query query = getCurrentSession().createQuery("from Uaut_Table where "
				+ " user_Id = :user_id and user_instn_id = :instn_id")
				.setParameter("user_id", user_id)
				.setParameter("instn_id", instn_id);
		try{
			Uaut_Table uaut = (Uaut_Table) query.uniqueResult();
			return uaut.getFmt_user_id();
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			return "";
		}
	}
	public List listJ(String query) {
		List list = null;
		list = getCurrentSession().createQuery(query).list();
		return list;
	}

	public void closeCurrentSession() {
		sessionFactory.close();
	}

	public String getStan() {
		Query query = getCurrentSession().createSQLQuery(
				"select PORTAL_STAN.nextval as num from dual").addScalar("num",
						StandardBasicTypes.BIG_INTEGER);
		long nextVal = 0L;
		nextVal = ((BigInteger) query.uniqueResult()).longValue();
		// System.out.println(" next Val ::: "+nextVal);
		String nextValS = String.format("%06d", nextVal);
		// closeCurrentSession();
		return nextValS;
	}
	
	public int getSequenceNum(String sequence_name) {
		Query query = getCurrentSession().createSQLQuery(
				"select "+sequence_name+".nextval as num from dual").addScalar("num",
						StandardBasicTypes.BIG_INTEGER);
		BigInteger nextVal = (BigInteger) query.uniqueResult();
		log.info("seq_num fetched "+nextVal);
		return nextVal.intValue();
	}
	
	public int getSequenceNum2(String sequence_name) {
		Query query = getCurrentSession2().createSQLQuery(
				"select "+sequence_name+".nextval as num from dual").addScalar("num",
						StandardBasicTypes.BIG_INTEGER);
		BigInteger nextVal = (BigInteger) query.uniqueResult();
		log.info("seq_num fetched "+nextVal);
		return nextVal.intValue();
	}

	public SecureStore fetch(String key) throws PortalException {
		Query query = getCurrentSession().createQuery(
				"from SecureStore where key = :key ");
		query.setParameter("key", key);
		@SuppressWarnings("unchecked")
		List<SecureStore> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		Iterator<SecureStore> itr = resultList.iterator();
		SecureStore portal_secureStore = null;
		while (itr.hasNext()) {
			portal_secureStore = itr.next();

		}
		if (portal_secureStore == null) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			closeCurrentSession();
			throw e;
		}
		return portal_secureStore;
	}

	public PropertyFile fetch_1(UautDAO uautDAO, String key)
			throws PortalException {

		// Session session = HibernateUtil.getSessionFactory().openSession();
		Query query = getCurrentSession().createQuery(
				"from PropertyFile where key = :key ");
		query.setParameter("key", key);
		@SuppressWarnings("unchecked")
		List<PropertyFile> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		Iterator<PropertyFile> itr = resultList.iterator();
		PropertyFile propertyFile = null;
		while (itr.hasNext()) {
			propertyFile = itr.next();
		}
		if (propertyFile == null) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		return propertyFile;
	}

	public boolean isOperations(String instnId){
		String operations_list = Constants.DEFAULT_OPERATIONS_ID; 
		try{
			operations_list = fetch_1(null, Constants.OPERATIONS_ID).getValue();	
			log.debug("operations list fetched "+operations_list);
		}catch(Exception e){
			log.debug("No Operations id fetched");
		}
		if(operations_list.toUpperCase().contains(instnId.toUpperCase())){
			return true;
		}
		return false;
	}
	public void fetchDataFromEventMapper(BankIntimationVO bankIntimationVO)
			throws PortalException {
		boolean isVirtual=true;
		Query query = getCurrentSession()
				.createQuery(
						"from Intimation_Event_Mapper where bank_id = :bankId and bank_acct_number = :bankAcct and cr_dr_ind = :crDrInd and virtual_id = :virtualId order by srl_num");
		query.setParameter("bankId",bankIntimationVO.getBankId());
		query.setParameter("bankAcct",bankIntimationVO.getBankAcct());
		query.setParameter("crDrInd",bankIntimationVO.getCrDrInd());
		query.setParameter("virtualId",bankIntimationVO.getVirtualId());
		log.info("Get Event and Institution for ["+bankIntimationVO.getBankId()+"]["+bankIntimationVO.getBankAcct()+"]["+bankIntimationVO.getCrDrInd()+"]["+bankIntimationVO.getVirtualId()+"]");
		@SuppressWarnings("unchecked")
		List<Intimation_Event_Mapper> resultList = query.list();
		Intimation_Event_Mapper intimationEventMap = null;
		
		if (resultList == null || resultList.isEmpty()) {
			log.error("Unable to map event for the request, as result set is empty");
			
		}
		else {
			Iterator<Intimation_Event_Mapper> itr = resultList.iterator();
			
			while (itr.hasNext()) {
				Intimation_Event_Mapper locIntimationEventMap = itr.next();
				if ((locIntimationEventMap.getVirtual_str() == null) || (locIntimationEventMap.getVirtual_str().isEmpty() == true)){
					intimationEventMap=locIntimationEventMap;
					isVirtual=false;
					break;
				}
				if (bankIntimationVO.getBankMsgVirtualAcct().startsWith(Constants.VIRTUALACCT_PREFIX+locIntimationEventMap.getVirtual_str())){
					intimationEventMap=locIntimationEventMap;
					break;
				}

			}
		}
		
		if (intimationEventMap != null) {
			log.debug("Intimation Event["+intimationEventMap.getEvent_id()+"]["+intimationEventMap.getInstn_id()+"]");
			bankIntimationVO.setEventId(intimationEventMap.getEvent_id());
			bankIntimationVO.setInstnId(intimationEventMap.getInstn_id());

			if (isVirtual == true){
				bankIntimationVO.setVirtual_Acct(CommonUtil.getVirtualAccount(bankIntimationVO.getBankMsgVirtualAcct(),Constants.VIRTUALACCT_PREFIX+intimationEventMap.getVirtual_str()));
			}



		}
		else {
			//TODO : Changes to be done to mark it as FPOPER , mark it as COLLECT and set Virtual account as Payment invoice reference
			throw new PortalException(PortalException.NOT_SETUP);
		}
		
		
		return;
	}
	
	public Boolean merchantPresent(String merchId){
		if(merchId != null){
        Query query = getCurrentSession().createSQLQuery("select MERC_ID as merch_id"
                + " from MERCHANT_STORE_TABLE where MERC_ID = :merch_id ")
                .addScalar("merch_id",StandardBasicTypes.STRING)
                .setParameter("merch_id", merchId);
		List<Object[]> txns = null;
		try{
			txns = query.list();
			log.info("Below query.list");
			
			if(txns != null && txns.size() <= 0) {
				log.info("No merchant found");
				return false;
			} else {
				log.info("Merchant found");
				return true;
			}
		}
		catch(Exception e){
			
			log.info("Inside Catch");
			log.info(e);
			return false;
		}
		}
		
		return false;
	}
	
	public Boolean storePresent(String storeId){
		if(storeId != null){
        Query query = getCurrentSession().createSQLQuery("select STORE_ID as store_id"
                + " from MERCHANT_STORE_TABLE where STORE_ID = :store_id ")
                .addScalar("store_id",StandardBasicTypes.STRING)
                .setParameter("store_id", storeId);
		List<Object[]> txns = null;
		try{
			txns = query.list();
			log.info("Below query.list");
			
			if(txns != null && txns.size() <= 0) {
				log.info("No Store found");
				return false;
			} else {
				log.info("Store found");
				return true;
			}
		}
		catch(Exception e){
			
			log.info("Inside Catch");
			log.info(e);
			return false;
		}
		}
		
		return false;
	}

	@SuppressWarnings("unchecked")
    public List<EXT_PAYMENT_INFO_FILE> fetchEPIFDetails(String from_payout_for_date, String to_payout_for_date){
	    Query query = null;
        try {
            query = getCurrentSession().createQuery("from EXT_PAYMENT_INFO_FILE where payout_for_date"
                    + " >= :from_payout_for_date AND payout_for_date <= :to_payout_for_date")
                    .setParameter("from_payout_for_date", CommonUtil.getCustomSqlDate("yyyy-MM-dd HH:mm:SS",from_payout_for_date))
                    .setParameter("to_payout_for_date", CommonUtil.getCustomSqlDate("yyyy-MM-dd HH:mm:SS",to_payout_for_date));
        } catch (ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
	    List<EXT_PAYMENT_INFO_FILE> payoutDetails = null;
	    payoutDetails = query.list();
	    return payoutDetails;
	}
    public EXT_PAYMENT_INFO_FILE fetchEPIFRec(String urn){
        Query query = getCurrentSession().createQuery("from EXT_PAYMENT_INFO_FILE where urn = :urn")
                    .setParameter("urn", urn);
        EXT_PAYMENT_INFO_FILE epif   = (EXT_PAYMENT_INFO_FILE) query.uniqueResult();
	    return epif;
	}
    public Boolean updateEPIFAdjustmentAmt(String urn, Date upd_at, String upd_by,String remarks){
    	Query query = getCurrentSession().
    			createSQLQuery("update epif set "
    					+ "(adj_amt,adj_amt_dr_cr_ind)"
    					+ " = (select abs(temp.amt_cal), "
    					+ "(Case when temp.amt_cal>=0 then 'C' else 'D' end ) "
    					+ " from (select sum(CASE WHEN bpi.adj_Amt_DR_CR_IND = 'C' "
    					+ " THEN bpi.adj_amt*1 else bpi.adj_amt*-1 END) as amt_cal	"
    					+ " from bpi where bpi.adj_Amt_DR_CR_IND is not null"
    					+ " and bpi.merchant_payout_reference = :urn)as temp),"
    					+ " last_edited_at = :upd_at,last_edited_by = :upd_by,"
    					+ " mod_count = mod_count+1,remarks = :remarks "
    					+ " where epif.urn = :urn");
	    query.setParameter("urn", urn);
	    query.setDate("upd_at", upd_at);
	    query.setParameter("upd_by", upd_by);
	    query.setParameter("remarks", remarks);
	    int result = query.executeUpdate();
		if (result == 0) {
			return false;
		}else{
			return true;
		}
    }
	@SuppressWarnings("unchecked")
    public String fetchPayoutCountFromPMET(String payout_reference){
	    Query query = getCurrentSession().createQuery("select count(1) from Payment_Merchant_Table"
	            + " where PAYOUT_REFERENCE = :payout_ref")
	            .setParameter("payout_ref", payout_reference);
	    List<Long> pmetDet =  query.list();
	    Long count = null;
	    count = pmetDet.get(0);
	    return Long.toString(count);
	}
	
	public GetStoreDetails fetchMerchantByShortURL(GetStoreDetails shortDTO) throws PortalException {
		log.info(shortDTO.getMerchId());
		log.info(shortDTO.getShortURL());
		log.info(shortDTO.getStoreId());
        Query query = getCurrentSession().createSQLQuery("select MERC_ID as merch_id,STORE_ID as store_id, STORE_NAME as store_name ,SHORT_CODE as shortURL ,STORE_ADDR_LINE1 as store_addr_line1"
                + " from MERCHANT_STORE_TABLE where SHORT_CODE = :short_code OR ( MERC_ID = :merch_id AND STORE_ID = :store_id )")
                .addScalar("merch_id",StandardBasicTypes.STRING)
                .addScalar("store_id",StandardBasicTypes.STRING)
                .addScalar("store_name",StandardBasicTypes.STRING)
                .addScalar("shortURL",StandardBasicTypes.STRING)
                .addScalar("store_addr_line1",StandardBasicTypes.STRING)
                .setParameter("merch_id", shortDTO.getMerchId())
                .setParameter("store_id", shortDTO.getStoreId())
                .setParameter("short_code", shortDTO.getShortURL());
		List<Object[]> txns = null;
		try{int flag = 1;
			txns = query.list();
			log.info("Below query.list");
			
			if(txns != null && txns.size() <= 0) {
				log.info("No merchant found");
				if(!shortDTO.getShortURL().equals("")){
					shortDTO.setResponseMessage("Invalid Short code");
					shortDTO.setResponseCode("7166");
					return shortDTO;
				}else{
					shortDTO.setResponseMessage("Invalid Merchant Id and Store Id pair");
					shortDTO.setResponseCode("7175");
					return shortDTO;
				}
					
				
			} else {
				log.info("Atleast One merchant Found");
				for(Object[] row : txns) {
					
					if(!shortDTO.getMerchId().equals((String)row[0])&&!shortDTO.getMerchId().equals("")){
						flag =2;
						shortDTO.setResponseMessage("Invalid Short code and Merchant id pair");
						shortDTO.setResponseCode("7173");
						return shortDTO;
					}
					if(!shortDTO.getShortURL().equals((String)row[3])&&!(shortDTO.getShortURL()==null)&&!shortDTO.getShortURL().equals("")){
						flag =2;
						shortDTO.setResponseMessage("Invalid Short code and Store id pair");
						shortDTO.setResponseCode("7174");
						return shortDTO;
					}
					if(!shortDTO.getStoreId().equals((String)row[1])&&!shortDTO.getStoreId().equals("")){
						flag =2;
						shortDTO.setResponseMessage("Invalid Short code and Store id pair");
						shortDTO.setResponseCode("7174");
						return shortDTO;
					}
					
				}
				if(flag != 2){
				shortDTO.setResponseCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
				shortDTO.setResponseMessage("Request completed Successfully");
				}
			}
		}
		catch(Exception e){
			log.info("Inside Catch");
			log.info(e);
			return shortDTO; 
		}
		
		for(Object[] row : txns) {
			shortDTO.setMerchId((String)row[0]);
			shortDTO.setStoreId((String)row[1]);
			shortDTO.setStoreName((String)row[2]);
			shortDTO.setShortURL((String) row[3]);
			shortDTO.setStoreAddrLine1((String) row[4]);
			
		}
		return shortDTO;
	}
	
	public String storeOriginatingMessage(String origDevice,String respDevice,char status,String inputMsg){
		String message_str = inputMsg;
		log.debug("STRING TO DB :"+inputMsg);
		Blob message= Hibernate.getLobCreator(getCurrentSession()).createBlob(message_str.getBytes());
		Message_log_table message_log_table = new Message_log_table();
		message_log_table.setMsg_id(GenerateMsgId.generate());
		message_log_table.setOrig_device(origDevice);
		message_log_table.setResp_device(respDevice);
		message_log_table.setStatus_flg(status);
		message_log_table.setOrig_msg(message);
		
		message_log_table.setCreated_at(Calendar.getInstance().getTime());
		message_log_table.setLast_edited_at(Calendar.getInstance().getTime());
		
		getCurrentSession().save(message_log_table);
		return message_log_table.getMsg_id();
	}
	public void storeRespondingMessage(String msgId,char status,String outMsg){
		String message_str = outMsg;
		log.debug("STRING TO DB :"+outMsg);

		Message_log_table message_log_table = (Message_log_table)getCurrentSession().get(Message_log_table.class,msgId);
		if (message_log_table == null){
			return;
		}
		Blob message= Hibernate.getLobCreator(getCurrentSession()).createBlob(message_str.getBytes());
		message_log_table.setStatus_flg(status);
		message_log_table.setResp_msg(message);
		message_log_table.setLast_edited_at(Calendar.getInstance().getTime());
		getCurrentSession().save(message_log_table);
		return;

	}
	public List<Portal_MQP> fetchMQPFormsOnID(String MerchantId){
		Query query = getCurrentSession2().createQuery("from Portal_MQP where MERCHANT_ID = :Merch_id ");
		query.setParameter("Merch_id", MerchantId);
		@SuppressWarnings("unchecked")
		List<Portal_MQP> resultList = query.list();
		log.info("____" + resultList.size());
		return resultList;
	}
	public List<Portal_MQP> fetchMQPDetailsOnID(String number,String MerchantId){
		Query query = getCurrentSession2().createQuery("from Portal_MQP where MERCH_FORM_ID = :formId and MERCHANT_ID = :Merch_id ");
		query.setParameter("formId", number);
		query.setParameter("Merch_id", MerchantId);
		@SuppressWarnings("unchecked")
		List<Portal_MQP> resultList = query.list();
		log.info("____" + resultList.size());
		return resultList;
	}

	public List<Portal_MQP> fetchMQPDetails(String number){
		Query query = getCurrentSession2().createQuery("from Portal_MQP where MERCH_FORM_ID = :formId ");
		
		query.setParameter("formId", number);
		@SuppressWarnings("unchecked")
		List<Portal_MQP> resultList = query.list();
		log.info("____" + resultList.size());
		return resultList;
	}
	
	public void fetchMQPByFormId(MerchantMapVO merch, String number) throws PortalException, JSONException {
		log.info(merch.toString() + "\n ___ " + number);
		List<Portal_MQP> resultList = fetchMQPDetails(number);
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NO_ENTRIES_IN_DB_FOR_ID);
		} else {
			Portal_MQP zeroth = resultList.get(0);
			/*if((merch.getReferer() == null) || (!merch.getReferer().contains(zeroth.getReferer()))) {
				//TODO
			}*/
			
			merch.setInvoice_no(number+CommonUtil.generateRRN());
			merch.setMerch_id(zeroth.getMerchId());
			merch.setMerch_name(zeroth.getDisplay_name());
			merch.setOrig_entity(zeroth.getOrig_entity());
			
			merch.setImg_src(CommonUtil.fetchCloudinaryMerchImgURL(zeroth.getMerchId()));
			
			JSONObject addnl_info_json= new JSONObject();
			addnl_info_json.put("reference", number);
			merch.setAddnl_info(addnl_info_json.toString());
			log.info("__+_" + merch.getImg_src());
			
			byte[] bdata;
			try {
				bdata = zeroth.getForm_elements().getBytes(1, (int) zeroth.getForm_elements().length());
				merch.setForm_elements(new String(bdata));
				log.info("___" + merch.getForm_elements());
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	public Merchant_Master_Table fetchMerchantDetail(String merchantId){
		Query query = getCurrentSession().createQuery("from Merchant_Master_Table where merchant_id = :merchantId ");
		query.setParameter("merchantId",merchantId);
		Merchant_Master_Table resultList = (Merchant_Master_Table) query.uniqueResult();
		return resultList;
	}
	public MPT fetchMPTDetail(String merchantId){
		Query query = getCurrentSession().createQuery("from MPT where merchant_id = :merchantId ");
		query.setParameter("merchantId",merchantId);
		MPT resultList = (MPT) query.uniqueResult();
		return resultList;
	}
    
	//TODO fetch details from memt for static hashmap
	public void fetchAllMerchantsDtls(){
		Criteria cr = getCurrentSession().createCriteria(Merchant_Master_Table.class)
			    .setProjection(Projections.projectionList()
			      .add(Projections.property("merchant_id"), "merchant_id")
			      .add(Projections.property("name"), "name"));
		ArrayList<Object[]> merchList = (ArrayList<Object[]>) cr.list();
		for(Object[] indiv_row:merchList){
			UIController.merchant_hashmap.put((String)indiv_row[0]+Constants.MERCH_NAME_TAG, (String)indiv_row[1]);
		}
		log.info("merchant static hashmap "+UIController.merchant_hashmap.toString());
	}
	public String fetchUserMenu(String instn_id, String roles,HttpServletResponse response,String secure_flag) throws PortalException {
		
		log.info("__" + instn_id + " __" + roles);
		String Instn_class ="";
        Query query = getCurrentSession().createSQLQuery("select Instn_class as instn_class from INSTITUTION_MASTER_TABLE where institution_id = :inst_id")
                .addScalar("instn_class",StandardBasicTypes.STRING)
                .setParameter("inst_id",instn_id);
		List<String> txns = query.list();
		for(String row : txns) {
			if(row!=null){
				Instn_class= (String)row;
				log.info("instn_class =" + Instn_class);
			}
		}
		log.info(Instn_class.equals(Constants.AGGREGATOR_ID));
    	if(Instn_class.equals(Constants.AGGREGATOR_ID)){
    		response.addHeader("SET-COOKIE", "merchant_id_list=" + getMerchantOfAggregator(instn_id) + secure_flag);
    		log.info("aggregators merchant set successfully");
    	}else{
    		response.addHeader("SET-COOKIE", "merchant_id_list=" + "" + secure_flag);
    		log.info("aggregators merchant set successfully");
    	}
		if(Instn_class!=""){
			Query query1 = getCurrentSession().createQuery("FROM User_Role where INSTN_CLASS = :instn_class and USR_ROLE = :user_role ");
			query1.setParameter("instn_class", Instn_class);
			query1.setParameter("user_role", roles == null || roles == ""?"003":roles);
			@SuppressWarnings("unchecked")
			List<User_Role> resultList = query1.list();
			log.info("size__ = " + resultList.size());
			if(resultList == null || resultList.isEmpty()){
				PortalException e = new PortalException(PortalException.NOT_SETUP);
				throw e;
		    }
			return resultList.get(0).getMenu_items();
		}
		return null;
	}
	
	public Merchant_Store_Table fetchStoreDetail(String type, String queryParam) throws PortalException{
	    Query query = null;
	    if(type.equalsIgnoreCase(Constants.MOBILE_NO)){
	        query = getCurrentSession().createQuery("from Merchant_Store_Table where store_mobile = :queryParam");
	    }else if(type.equalsIgnoreCase(Constants.STORE_ID)){
	        query = getCurrentSession().createQuery("from Merchant_Store_Table where store_id = :queryParam");
	    }
	    query.setParameter("queryParam", queryParam);
	    @SuppressWarnings("unchecked")
        List<Merchant_Store_Table> resultList = query.list();
	    if(resultList == null || resultList.isEmpty()){
	        return null;
	    }
	    Iterator<Merchant_Store_Table> itr = resultList.iterator();
	    Merchant_Store_Table storeMaster = null;
	    while (itr.hasNext()){
	        storeMaster = itr.next();
	        break;
	    }
	    return storeMaster;
	}
	
	public Merchant_Store_Table fetchMerchantStoreDtls(String instnId, String storeId) throws PortalException{
	    try{
		    	Query query = getCurrentSession().createQuery("from Merchant_Store_Table where"
		    		+ " store_id = :st_id and merc_id = :inst_id");
		    query.setParameter("st_id", storeId);
		    query.setParameter("inst_id", instnId);
	        Merchant_Store_Table result = (Merchant_Store_Table) query.uniqueResult();
		    return result;
	    }catch(Exception e){
	    	e.printStackTrace();
	    	return null;
	    }
	}
    public Consumer_Master_Table fetchConsumerDetail(String phoneNo) throws PortalException{
        Query query = getCurrentSession().createQuery("from Consumer_Master_Table where mobile_no = :phoneNo");
        query.setParameter("phoneNo", phoneNo);
        @SuppressWarnings("unchecked")
        List<Consumer_Master_Table> resultList = query.list();
        if(resultList == null || resultList.isEmpty()){
            return null;
        }
        Iterator<Consumer_Master_Table> itr = resultList.iterator();
        Consumer_Master_Table consumerMaster = null;
        while (itr.hasNext()){
            consumerMaster = itr.next();
            break;
        }
        return consumerMaster;
    }
    @SuppressWarnings("unchecked")
    public org.json.simple.JSONArray fetchLastTran(Long totalRows, String type,String queryParam){
        Query query = null;
        String[] queryParams = null;
        if(type.equalsIgnoreCase(Constants.HELP_TYPE_CONSUMER)){
            query = getCurrentSession().createQuery("from Payment_Merchant_Table where rownum<= :number and consumer_id = :queryParam order by created_at desc");  
            query.setParameter("queryParam",queryParam);
        }
        else if(type.equalsIgnoreCase(Constants.HELP_TYPE_MERCHANT)){
            queryParams = queryParam.split("#");
            query = getCurrentSession().createQuery("from Payment_Merchant_Table where rownum<= :number and store_id = :queryParams1 and merchant_id = :queryParams2 order by created_at desc");
            query.setParameter("queryParams1", queryParams[0]);
            query.setParameter("queryParams2", queryParams[1]);
        }
        query.setParameter("number", totalRows);
        List<Payment_Merchant_Table> resultList = query.list();
        if(resultList == null || resultList.isEmpty()){
            return null;
        }
        Iterator<Payment_Merchant_Table> itr = resultList.iterator();
        Payment_Merchant_Table lastTran = null;
        org.json.simple.JSONArray lastTranArr = new org.json.simple.JSONArray();
        while (itr.hasNext()){
            lastTran = itr.next();
            lastTranArr.add(lastTran);
        }
        return lastTranArr;
    }
    public boolean checkFormIdForMerchType(String created_for,String form_id,String form_type){
    	Query query = getCurrentSession().createQuery("select count(*) from Mof where created_for = :created_for "
    			+ "and form_type = :form_type  and form_id = :form_id")
    			.setParameter("created_for", created_for)
    			.setParameter("form_type", form_id)
    			.setParameter("form_id", form_type);
    	Long count = (Long)query.uniqueResult();
    	if(count>0){
    		return true;
    	}else{
    		return false;
    	}
    }
    public boolean upsertMerchantForm(UpsertFormDTO upsertDTO) throws PortalException, SerialException, SQLException {
    	Mof merch_onb_form = new Mof();
    	merch_onb_form.setUser_id(upsertDTO.getUser_id());
    	merch_onb_form.setInstn_id(upsertDTO.getInstn_id());
    	merch_onb_form.setForm_id(upsertDTO.getForm_id());
    	merch_onb_form.setForm_data(upsertDTO.getMain_object().getBytes());
    	Date d = new Date(upsertDTO.getLast_edited_at());
    	merch_onb_form.setLast_edited_at(d);
    	log.info("_____" + upsertDTO.toString());
    	merch_onb_form.setCreated_for(upsertDTO.getCreated_for());
    	if(CommonUtil.isSet(upsertDTO.getCreated_for_name())) {
    		merch_onb_form.setCreated_for_name(upsertDTO.getCreated_for_name());
    	}else {
    		merch_onb_form.setCreated_for_name(CommonUtil.getMerchant_Name(upsertDTO.getCreated_for()));
    	}
    	merch_onb_form.setVerified_by(upsertDTO.getVerified_by());
    	merch_onb_form.setForm_type(upsertDTO.getForm_type());
    	merch_onb_form.setAction(upsertDTO.getAction());
    	Query query = getCurrentSession().createQuery("from Mof where created_for = :created_for and form_type = :form_type")
    			.setParameter("created_for", upsertDTO.getCreated_for())
    			.setParameter("form_type", upsertDTO.getForm_type());
    	List<Mof> result = null;
    	try{
    		result = query.list();
    	}catch(Exception e) {
    		result = null;
    		e.printStackTrace();
    	}
    	Boolean isVerified = false, mod_count_ok = true;
    	if(result != null && result.size() > 0) {
    		log.info("result != null");
    		if(result.get(0).getVerified_at() != null && result.get(0).getVerified_at().equals("V")) {
    			isVerified = true;
    		}
    		if((upsertDTO.getAction() != null && (!upsertDTO.getAction().equals("update"))) && 
    				(result.get(0).getMod_count() != upsertDTO.getMod_count())) {
    			mod_count_ok = false;
    			throw new PortalException(PortalException.FORM_MODIFIED);
    		} else {
    			merch_onb_form.setMod_count(result.get(0).getMod_count() + 1);
    		}
    	} else {
    		log.info("merch_onb_form.setMo");
    		merch_onb_form.setMod_count(0);
    		upsertDTO.setMod_count(merch_onb_form.getMod_count());
    	}
    	if((!isVerified) && mod_count_ok) {
    		log.info("!isVerified) && mod_count_ok");
        	if(upsertDTO.getVerified_flag() == null || upsertDTO.getVerified_flag() == "") {
        		merch_onb_form.setVerified_flag("N");
        	} else {
        		merch_onb_form.setVerified_flag(upsertDTO.getVerified_flag());
        	}
        	upsertDTO.setMod_count(merch_onb_form.getMod_count());
        	log.info("_____" + upsertDTO.toString());
        	log.info("_____" + merch_onb_form.toString());
        	try{
        		getCurrentSession().saveOrUpdate(merch_onb_form);
        	} catch(Exception e) {
        		log.info("could not update");
        	//	e.printStackTrace();
        		getCurrentSession().merge(merch_onb_form);
        	}
    	}
    	return true;
    }
    public LoadFormIdDTO loadFormIds(LoadFormIdDTO loadForm) throws PortalException, SerialException, SQLException {
    	log.info("_-_-_ " + loadForm.toString());
    	Query query = null;
    	if(loadForm.getType().equals("load_all")) {
    		log.info("_-_-_ Inside load_all");
    		String list_query	= "";
    		String[] incl_list =null;
    		String[] excl_list =null;
    		if(loadForm.getExcl_type_list()!=null && !loadForm.getExcl_type_list().trim().isEmpty()){
    			log.info("_-_-_ to be excluded  list");	
    			excl_list =  loadForm.getExcl_type_list().split(Pattern.quote(","));
    			list_query+=" and form_type not in excl_list ";
    		}
    		if(loadForm.getIncl_type_list()!=null && !loadForm.getIncl_type_list().trim().isEmpty()){
    			log.info("_-_-_ to be included  list");	
    			excl_list =  loadForm.getIncl_type_list().split(Pattern.quote(","));
    			list_query+=" and form_type in incl_list ";
    		}
    		if(loadForm.getFormStatus().equals("N")) {
    			log.info("_-_-_ Inside load_all N");
            	query= getCurrentSession()
        				.createQuery(
        						"from Mof where instn_id = :instnId  and user_id = :userId and (verified_flag = :flag1 or verified_flag = :flag2) "+list_query+" order by last_edited_at desc, created_for DESC");
        		query.setParameter("instnId",loadForm.getInstn_id());
        		query.setParameter("userId",loadForm.getUser_id());
        		query.setParameter("flag1","N");
        		query.setParameter("flag2","S");
    		} else if(loadForm.getFormStatus().equals("S")) {
    			log.info("_-_-_ Inside load_all S");
            	query= getCurrentSession()
        				.createQuery(
        						"from Mof where instn_id = :instnId  and user_id != :userId and verified_flag = :flag "
        						+ " and (action=:action1 or action=:action3 or (action=:action2 and form_type in ('REGULAR','SWAP_CHARGES'))) "+list_query+"  order by last_edited_at desc,created_for DESC");
        		query.setParameter("instnId",loadForm.getInstn_id());
        		query.setParameter("userId",loadForm.getUser_id());
        		query.setParameter("action1","update");
        		query.setParameter("action3","swapRequest");
        		query.setParameter("action2","insert");
        		//query.setParameter("formType","REGULAR");
        		query.setParameter("flag","S");
    		} else if(loadForm.getFormStatus().equals("V")) {
    			log.info("_-_-_ Inside load_all V");
            	query= getCurrentSession()
        				.createQuery(
        						"from Mof where instn_id = :instnId and form_type = :form_type and verified_by = :userId and verified_flag = :flag  "+list_query+"  order by last_edited_at desc");
        		query.setParameter("instnId",loadForm.getInstn_id());
        		query.setParameter("userId",loadForm.getUser_id());
        		query.setParameter("form_type",loadForm.getForm_type());
        		query.setParameter("flag","V");
    		}
    		
    		if(incl_list!=null){
    			query.setParameterList("incl_list", incl_list);
    		}
    		if(excl_list!=null){
    			query.setParameterList("excl_list", excl_list);
    		}
    	}else {
    		log.info("_-_-_ Inside load_one");
    		query = null;
    		log.info("_____ : " + loadForm.toString());
        	query= getCurrentSession()
    				.createQuery(
    						"from Mof where instn_id = :instnId and form_id = :formId");
    		query.setParameter("instnId",loadForm.getInstn_id());
    		query.setParameter("formId",loadForm.getForm_id());
    	}
		@SuppressWarnings("unchecked")
		List<Mof> resultList = query.list();
		log.info("_-_-size: " + resultList.size());
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		if(loadForm.getType().equals("load_all")) {
    		log.info("_-_-_ Inside load_all");
			for(int i = 0; i<resultList.size(); i++) {
				//resultList.get(i).setForm_data(Base64.getDecoder().decode(resultList.get(i).getForm_data()));
				log.info("___-- : " + resultList.get(i).getForm_data());
			}
		} else {
    		log.info("_-_-_ Inside load_one");
			for(int i = 0; i<resultList.size(); i++) {
				loadForm.setMain_object(Arrays.toString(resultList.get(i).getForm_data()));
				loadForm.setMod_count(resultList.get(i).getMod_count());
				loadForm.setOperation(resultList.get(i).getAction());
				//resultList.get(i).setForm_data(Base64.getDecoder().decode(resultList.get(i).getForm_data()));
				log.info("___-- : " + resultList.get(i).getForm_data().toString());
			}
		}
		loadForm.setIds(resultList);
    	return loadForm;
    }
	public Institution_Interface_Table fetchIntimationInterface(String instnId)
			throws PortalException {
		Query query = getCurrentSession()
				.createQuery(
						"from Institution_Interface_Table where institution_id = :instnId and interface_prog_id = :interfaceProgId");
		query.setParameter("instnId",instnId);
		query.setParameter("interfaceProgId",Constants.INTIMATION_PROG_ID );
		@SuppressWarnings("unchecked")
		List<Institution_Interface_Table> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		Iterator<Institution_Interface_Table> itr = resultList.iterator();
		Institution_Interface_Table instnInterface = null;
		while (itr.hasNext()) {
			instnInterface = itr.next();
		}
		if (instnInterface == null) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		return instnInterface;
	}
	public void fetchAttemptDetail(AttemptDetailDTO request) throws PortalException{
		if(request.getReference() != null){
			   Query query = getCurrentSession().createSQLQuery("select"
			   		+ " SESSION_ID as session_id,STATE as state,CREATED"
			   		+ "_AT as created_at,TOTAL as total,PG_ID as pg_id, "
			   		+ "MESSAGE as message,EPG_ADDITIONAL_DATA AS additi"
			   		+ "onal_data , meta_data as meta_info, REVD_AMT as "
			   		+ " reversed_amt from PG_PAYMENT_SESSION_TABLE_SYN where "
			   		+ " STATE NOT IN('E','A','T') AND PAYMENT_REFERENCE = :reference")
			   		 .addScalar("session_id",StandardBasicTypes.STRING)
	                 .addScalar("state",StandardBasicTypes.STRING)
	                 .addScalar("created_at",StandardBasicTypes.STRING)
	                 .addScalar("total",StandardBasicTypes.BIG_DECIMAL)
	                 .addScalar("pg_id",StandardBasicTypes.STRING)
	                 .addScalar("message",StandardBasicTypes.BLOB)
	                 .addScalar("additional_data",StandardBasicTypes.STRING)
	                 .addScalar("meta_info",StandardBasicTypes.BLOB)
	                 .addScalar("reversed_amt",StandardBasicTypes.BIG_DECIMAL)
	                 .setParameter("reference",request.getReference());
		         List<Object[]> txns = null;
		         try{
		         txns = query.list();
		         	 request.setAttempts_data(new ArrayList<AttemptData>());
			         for(Object[] row : txns) {
			        	    AttemptData attempt_data = new AttemptData();
			        	    attempt_data.setSession_id((String)row[0]);
			        	    attempt_data.setState((String)row[1]);
			        	    attempt_data.setAttempt_date((String)row[2]);
			        	    attempt_data.setTotal((BigDecimal)row[3]);
			        	    attempt_data.setPg_id((String)row[4]);
			        	    attempt_data.setAdditional_data((String)row[6]);
			        	    attempt_data.setRevd_amt((BigDecimal)row[8]);
							Blob blob_data;
							byte bMessage[];
							try{
								//Fetch ip address from meta data
								blob_data = (Blob)row[7];
								log.info(blob_data);
								if(blob_data != null){
									bMessage = blob_data.getBytes(1,(int)blob_data.length());
									log.info(bMessage);
									org.cloudinary.json.JSONArray json_array      = new org.cloudinary.json.JSONArray(new String(bMessage));
									log.info(json_array);
									org.cloudinary.json.JSONObject header_obj =(org.cloudinary.json.JSONObject)json_array.get(0);
									log.info(header_obj);
									org.cloudinary.json.JSONArray header_array = (org.cloudinary.json.JSONArray)header_obj.get(Constants.HEADER);
									log.info(header_array);
									for(int i=0;i<header_array.length();i++){
										org.cloudinary.json.JSONObject indiv_object = (org.cloudinary.json.JSONObject)header_array.getJSONObject(i);
										log.info(indiv_object);
										if(indiv_object.has(Constants.X_REAL_IP)){
											attempt_data.setIp_address(indiv_object.getString(Constants.X_REAL_IP));
											break;
										}
									}
								}
							}catch(Exception e){
								e.printStackTrace();
							}
							try {
								JSONObject obj = null;
								blob_data = (Blob)row[5];
								bMessage = blob_data.getBytes(1,(int)blob_data.length());
								log.info(bMessage);
								obj = new JSONObject(new String(bMessage));
			                    obj = (JSONObject) obj.get(AATMAConstants.PAYMENT_DETAIL);
			                    log.info(obj);
			                    String payment_type =  (String) obj.get(AATMAConstants.PAYMENT_TYPE);
			                    	if(payment_type.matches("NB|UP|TA|IP")){
			                    		attempt_data.setInstrument_detail((new PropertyUtil()).getDescription(Constants.BANKING_TYPE, obj.getString("payment_detail_1"), null));
			                    	}else if(payment_type.matches("WT|OW|MW")){
			                    		attempt_data.setInstrument_detail((new PropertyUtil()).getDescription(Constants.WALLET_TYPE, obj.getString("payment_detail_1"), null));
			                    	}else if(payment_type.matches("CC|DC|EM|AM")){
			                    		attempt_data.setInstrument_detail(obj.getString(AATMAConstants.DISPLAY));
			                    	}else{
			                    		attempt_data.setInstrument_detail("");
			                    	}
			                    	if(payment_type.matches("AM")){
			                    		attempt_data.setInstrument_type((new PropertyUtil()).getDescription(Constants.BANKING_TYPE,obj.getString("payment_detail_5"),null));
			                    	}
			                    	if(payment_type.matches("EM")){
			                    		String array_of_field[] = obj.getString(AATMAConstants.PAYMENT_DETAIL_5).split("#");
			                    		if(array_of_field != null && array_of_field.length != 0){
			                    			if(array_of_field.length == 6){
			                    				attempt_data.setInstrument_type((new PropertyUtil()).getDescription(Constants.BANKING_TYPE,array_of_field[array_of_field.length-2],null)); 
			                    			}
			                    			else{
			                    				attempt_data.setInstrument_type((new PropertyUtil()).getDescription(Constants.BANKING_TYPE,array_of_field[array_of_field.length-1],null));
			                    			}
			                    		}
			                    	}
			                    	//payment_detail_4
			                    	attempt_data.setCard_holder_name(new String(obj.getString("payment_detail_4")));
			                    	attempt_data.setPayment_type(payment_type);
			                    	log.info(attempt_data);
							} catch (JSONException e) {
								e.printStackTrace();
							} catch(NullPointerException e){
								e.printStackTrace();
			                }
	                    	request.getAttempts_data().add(attempt_data);
			         }
		         }
	         catch(Exception e){
	        	 e.printStackTrace();
	        	 throw new PortalException(PortalException.NOT_SETUP);
	         }
		}
	}
	public void fetchReferenceOriginator(AttemptDetailDTO request) throws PortalException{
		if(request.getReference() != null){
			Query query = getCurrentSession().createSQLQuery("select "
					+ "ORIGINATING_MESSAGE as originating_message,sub"
					+ "_status as status from ((select psnh.ORIGINATI"
					+ "NG_MESSAGE, psnh.sub_status from psnh where se"
					+ "ssion_id= :ref) union all  (select psn.ORIGINA"
					+ "TING_MESSAGE, psn.sub_status from psn where se"
					+ "ssion_id= :ref))")
					.addScalar("originating_message",StandardBasicTypes.BLOB)
					.addScalar("status",StandardBasicTypes.STRING)
					.setParameter("ref",request.getReference());
			List<Object[]> txns = null;
			Blob originating_msg = null;	
			try{
				txns = query.list();
				for(Object[] row : txns){
					originating_msg = (Blob)row[0];
					request.setTxns_status((String)row[1]);
			         byte[] bMessage = null;
			         bMessage = originating_msg.getBytes(1, (int)originating_msg.length());
			         if(bMessage != null){
				         org.cloudinary.json.JSONArray process_payment_arr = new org.cloudinary.json.JSONArray(new String(bMessage));
				         org.cloudinary.json.JSONObject process_payment = (org.cloudinary.json.JSONObject) process_payment_arr.get(1);
				      //   request.setMerchant_id((String)process_payment.get(AATMAConstants.PAYEE_INSTN_ID));
				         request.setMerchant_id((String)process_payment.getJSONArray("payee_list").getJSONObject(0).get(AATMAConstants.INSTN_ID));
				         request.setStore_id((String)process_payment.get(AATMAConstants.STORE_ID));
				         request.setRuser_id((String)process_payment.get(AATMAConstants.USER_ID));
			         }
				}
		     }catch(Exception e) {
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}
	}
	/*
	public void fetchAttemptDetailForMerchant(AttemptDetailDTO attemptDetailDTO)throws PortalException{
		if(attemptDetailDTO.getReference() != null)
		{
			Query query = getCurrentSession().createSQLQuery("SELECT"
					+ " STATE AS state,CREATED_AT AS created_at,  EP"
					+ "G_ADDITIONAL_DATA AS data1,SESSION_ID AS s_id"
					+ ",PAYMENT_REFERENCE AS reference from  PG_PAYM"
					+ "ENT_SESSION_TABLE_SYN where  PAYMENT_REFERENC"
					+ "E =:ref AND STATE NOT IN('R','V','E','A','T','P') ")
					.addScalar("state",StandardBasicTypes.STRING)
					.addScalar("created_at",StandardBasicTypes.STRING)
					.addScalar("data1",StandardBasicTypes.STRING)
					.addScalar("s_id",StandardBasicTypes.STRING)
					.addScalar("reference",StandardBasicTypes.STRING)
					.setParameter("ref",attemptDetailDTO.getReference());
			List<Object[]> txns = null;
			try{
		         txns = query.list();
		         attemptDetailDTO.setAttempts_data(new ArrayList<AttemptData>());
		         for(Object[] row : txns){
		        	    AttemptData attempt_data = new AttemptData();
						attempt_data.setAdditional_data((String)row[2]);
						attempt_data.setSession_id((String)row[3]);
						attempt_data.setState((String)row[0]);
						attempt_data.setAttempt_date((String)row[1]);
						attemptDetailDTO.getAttempts_data().add(attempt_data);
				}
		     }catch(Exception e) {
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}
	} 
	*/
	public ExtPgRefDTO fetchExternalPgRefDetail(ExtPgRefDTO extPgRefDTO)throws PortalException{
         Query query = getCurrentSession().createSQLQuery("select PAYMENT_REFERENCE as "+
         		 "reference,STATE as state,INSTN_ID as instn_id,CREATED_AT as "+
        		 "created_at,TOTAL as total,PG_ID as pg_id,MESSAGE as message "+
                         "from PG_PAYMENT_SESSION_TABLE_SYN where SESSION_ID = :sessionId")
                         .addScalar("reference",StandardBasicTypes.STRING)
                         .addScalar("state",StandardBasicTypes.STRING)
                         .addScalar("instn_id",StandardBasicTypes.STRING)
                         .addScalar("created_at",StandardBasicTypes.STRING)
                         .addScalar("total",StandardBasicTypes.BIG_DECIMAL)
                         .addScalar("pg_id",StandardBasicTypes.STRING)
                         .addScalar("message",StandardBasicTypes.BLOB)
                         .setParameter("sessionId", extPgRefDTO.getSessionId());
         List<Object[]> txns = null;
         HashMap<String,String> hm = new HashMap<String,String>();
         extPgRefDTO.setResponseData(hm);
         try{
         txns = query.list();
         }
         catch(Exception e){
        	 extPgRefDTO.setResponseCode("9999");
        	 extPgRefDTO.setResponseMsg(e.getMessage());
        	 return extPgRefDTO; 
         }
         String state = null;
         String payment_type  = null;
         byte[] bMessage = null;
         String payment_reference = null;
         Blob blob_data = null;
         for(Object[] row : txns) {
        	 	 payment_reference = (String)row[0];
                 hm.put("Reference",payment_reference);
                 state = (String)row[1];
                 hm.put("State",state);
                 hm.put("InstnId",(String)row[2]);
                 hm.put("CreatedAt",(String)row[3]);
                 extPgRefDTO.setTotal((BigDecimal)row[4]);
                 hm.put("PGID",(String)row[5]);
                 blob_data = (Blob)row[6];
                 try {
					bMessage = blob_data.getBytes(1, (int)blob_data.length());
				} catch (SQLException e) {
					e.printStackTrace();
				}
                 catch(NullPointerException e){
                	 hm.put("Sum","0.0");
                 }
                 JSONObject msgObj = null;
				try {
				 	log.debug("message"+ new String(bMessage));
			        msgObj = new JSONObject(new String(bMessage));
                    JSONObject obj = msgObj.getJSONObject(AATMAConstants.PAYMENT_DETAIL);
                    if (obj == null){
                    	log.debug("payment detail: obj is null");
                    } else {
                    log.debug("payment detail "+ obj.toString());
                    }
                    payment_type = new String(obj.getString(AATMAConstants.PAYMENT_TYPE));
                    	if(payment_type.matches("NB|UP|TA|IP")){
                    		extPgRefDTO.setInstrument_detail((new PropertyUtil()).getDescription(Constants.BANKING_TYPE, obj.getString("payment_detail_1"), null));
                    	}else if(payment_type.matches("WT|OW|MW")){
                    		extPgRefDTO.setInstrument_detail((new PropertyUtil()).getDescription(Constants.WALLET_TYPE, obj.getString("payment_detail_1"), null));
                    	}else if(payment_type.matches("CC|DC|EM|AM")){
                    		extPgRefDTO.setInstrument_detail(obj.getString(AATMAConstants.DISPLAY));
                    	}else{
                    		extPgRefDTO.setInstrument_detail("");
                    	}
                    	if(payment_type.matches("AM")){
                    		extPgRefDTO.setInstrument_type((new PropertyUtil()).getDescription(Constants.BANKING_TYPE,obj.getString("payment_detail_5"),null));
                    	}
                    	if(payment_type.matches("EM")){
                    		String array_of_field[] = obj.getString(AATMAConstants.PAYMENT_DETAIL_5).split("#");
                    		if(array_of_field != null && array_of_field.length != 0){
                    			if(array_of_field.length == 6){
                    				extPgRefDTO.setInstrument_type((new PropertyUtil()).getDescription(Constants.BANKING_TYPE,array_of_field[array_of_field.length-2],null)); 
                    			}
                    			else{
                    				extPgRefDTO.setInstrument_type((new PropertyUtil()).getDescription(Constants.BANKING_TYPE,array_of_field[array_of_field.length-1],null));
                    			}
                    		}
                    	}
                    hm.put("PaymentType",payment_type);
				} catch (JSONException e) {
					hm.put("PaymentType",null);
				} catch(NullPointerException e){
					hm.put("PaymentType",null);
                }
         }       
         query = getCurrentSession().createSQLQuery("select count(*) as count from PG_PAYMENT_SESSION_TABLE_SYN "
        		 +"where PAYMENT_REFERENCE = :payment_reference")
        		 .addScalar("count",StandardBasicTypes.STRING)
                 .setParameter("payment_reference", payment_reference);
         try{
        	  txns = query.list();
        	  hm.put("NumberOfAttempt",txns.toString());
         }
         catch(Exception e){
        	 e.getMessage();
         }
         extPgRefDTO.setResponseCode("0000");
         extPgRefDTO.setResponseMsg("External PG reference deatail fetched succussfully");
         return extPgRefDTO;
 }
public void fetchMerchantList(MerchanListDTO merchanListDTO)throws PortalException{
	try{
	Query query = getCurrentSession().createSQLQuery("select MERCHANT_ID as "
			+"merchant from MERCHANT_MASTER_TABLE where MERCHANT_ID  != :merchId")
			.addScalar("merchant",StandardBasicTypes.STRING)
			.setParameter("merchId", merchanListDTO.getInstn_id());
	List<Object[]> txns = query.list();
	ArrayList<String> merch = new ArrayList<String>();
	for(Object row:txns){
	merch.add(row.toString());
	}
	merchanListDTO.setMerchants(merch);
	}
	catch(Exception e){
		merchanListDTO.setResponseCode("9999");
		merchanListDTO.setResponseMessage("Cannot fetch the result");
		}
}
public void fetchSucessTxnsWrapper(SucessTransDTO suc) throws PortalException{
	java.util.Date today = new java.util.Date();
	java.util.Date tomorrow = new java.util.Date(today.getTime() + (1000 * 60 * 60 * 24));
	Format formatter = new SimpleDateFormat("dd-MM-yyyy");
    String todayDate = formatter.format(today);
    String tomDate = formatter.format(tomorrow);
	try{
		Query query = null;
		if(suc.getClass_type() != null && suc.getClass_type().contains("A")){
			query = getCurrentSession().createSQLQuery("select count(1) as count," 
					+ " nvl(sum(amt),0) as sum1, address_type as addres" 
					+ " from PAYMENT_CONSUMER_TABLE A,PAYMENT_MERCHANT_TABLE B "
					+ " where A.CREATED_AT >= to_date('" + todayDate + "','DD-MM-YYYY') "
					+ " AND A.CREATED_AT < to_date('" + tomDate + "','DD-MM-YYYY') and MERCHANT_ID "
							+ " IN(SELECT MERCHANT_ID FROM MEMT WHERE MERCHANT_AGGREGATOR =:merchId ) "
					+ " AND A.PAYMENT_REFERENCE=B.PAYMENT_REFERENCE AND A.DR_CR_IND='D'"
					+ " group by  address_type order by 3")
					.addScalar("count",StandardBasicTypes.INTEGER)
					.addScalar("sum1", StandardBasicTypes.BIG_DECIMAL)
					.addScalar("addres",StandardBasicTypes.STRING)
					.setParameter("merchId", suc.getInstnId());
		}
		else{
			query = getCurrentSession().createSQLQuery("select count(1) as count," 
					+ " nvl(sum(amt),0) as sum1, address_type as addres" 
					+ " from PAYMENT_CONSUMER_TABLE A,PAYMENT_MERCHANT_TABLE B "
					+ " where A.CREATED_AT >= to_date('" + todayDate + "','DD-MM-YYYY') "
					+ " AND A.CREATED_AT < to_date('" + tomDate + "','DD-MM-YYYY') and MERCHANT_ID = :merchId"
					+ " AND A.PAYMENT_REFERENCE=B.PAYMENT_REFERENCE AND A.DR_CR_IND='D'"
					+ " group by  address_type order by 3")
					.addScalar("count",StandardBasicTypes.INTEGER)
					.addScalar("sum1", StandardBasicTypes.BIG_DECIMAL)
					.addScalar("addres",StandardBasicTypes.STRING)
					.setParameter("merchId", suc.getInstnId());
		}
		List<Object[]> txns = query.list();
		ArrayList<SucessTxnDTO> sucTxn = new ArrayList<SucessTxnDTO>();
		ArrayList<ArrayList<SucessTxnDTO>> obj = new ArrayList<ArrayList<SucessTxnDTO>>();
		suc.setTrans(obj);
		for(Object[] row : txns) {
		    Integer number = (Integer) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			String sss = (String)row[2];
		    @SuppressWarnings("unchecked")
		    SucessTxnDTO sucTxnDTO = new SucessTxnDTO();
		    sucTxnDTO.setCount(number);
		    sucTxnDTO.setStatus(sss);
		    sucTxnDTO.setSum(sum);
		    sucTxn.add(sucTxnDTO);
		}
		suc.getTrans().add(sucTxn);
		suc.setRespCode("0000");
		suc.setRespMsg("Sucess result fetched successfully");
		
	}
	catch(Exception e){
		suc.setRespCode("9999");
		suc.setRespMsg("Cannot fetch the result");
		}
	}
	public void fetchDashTxnsWrapper(DashboardTranDTO dash) throws PortalException{
		java.util.Date today = new java.util.Date();
		java.util.Date tomorrow = new java.util.Date(today.getTime() + (1000 * 60 * 60 * 24));
		Format formatter = new SimpleDateFormat("dd-MM-yyyy");
	    String todayDate = formatter.format(today);
	    String tomDate = formatter.format(tomorrow);
	    
	    ArrayList<ArrayList<DashboardTxnDTO>> obj = new ArrayList<ArrayList<DashboardTxnDTO>>();
		dash.setTrans(obj);
		fetchDashTxns(dash, todayDate, tomDate, "PENDING", "('W','I')");
		fetchDashTxns(dash, todayDate, tomDate, "SUCCESS", "('S')");
		fetchDashTxns(dash, todayDate, tomDate, "FAILED", "('F','C')");
	}
	public void fetchDashSuccessTxnsfromdwh(DashboardTranDTO dash) throws PortalException{
	    //uautDAO.fetchDashSuccessTxns(apiDTO, till_last_week, to_date_f, "WTD", "('S')");
	    //uautDAO.fetchDashSuccessTxns(apiDTO, till_last_month, to_date_f, "MTD", "('S')");
	    //uautDAO.fetchDashSuccessTxns(apiDTO, till_last_year, to_date_f, "YTD", "('S')");
		java.util.Date to_date = new java.util.Date(new java.util.Date().getTime() + (1000 * 60 * 60 * 24));
		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
		Calendar calendar = new GregorianCalendar();
		long year = calendar.get(Calendar.YEAR);
		long month = calendar.get(Calendar.MONTH);
		String till_today = sdf.format(calendar.getTime());
		int i = calendar.get(Calendar.DAY_OF_WEEK) - calendar.getFirstDayOfWeek();
		if((-i+1) > 0){
			calendar.add(Calendar.DATE, -6);
		}
		else{
			calendar.add(Calendar.DATE, -(i-1));
		}
		String till_last_week = sdf.format(calendar.getTime());
		calendar = new GregorianCalendar();
		calendar.add(calendar.DATE, -calendar.get(calendar.DATE)+1);
		String from_month = sdf.format(calendar.getTime());
		long week_to = Long.valueOf(till_today.split("-")[2]+till_today.split("-")[1]+till_today.split("-")[0]);
		long week_from = Long.valueOf(till_last_week.split("-")[2]+till_last_week.split("-")[1]+till_last_week.split("-")[0]);
		long month_from = Long.valueOf(from_month.split("-")[2]+from_month.split("-")[1]+from_month.split("-")[0]);
		calendar = new GregorianCalendar();
		String year_period=null;
		if(calendar.get(Calendar.MONTH) >= 0 && calendar.get(Calendar.MONTH) <= 2 ){
			calendar.add(Calendar.YEAR, -1);
			year_period = calendar.get(Calendar.YEAR)+"-"+year;
		}else{
			calendar.add(Calendar.YEAR, 1);
			year_period =  year+"-"+calendar.get(Calendar.YEAR);
		}
	    List<Object[]> txns;
		Query query = null;
		try{
		//For a week
		query = getCurrentSession3().createSQLQuery("select period_id,fy,mth,"
				+ "sum(total_amt) as total_amount,sum(tran_count)"
				+ " as total_count from famp where product IN('AP-O','PG') "
				+ " and fy= :year_period and period_id between :week_from "
				+ " and :week_to group by (period_id,fy,mth)")
				.addScalar("period_id", StandardBasicTypes.INTEGER)
				.addScalar("fy", StandardBasicTypes.STRING)
				.addScalar("mth", StandardBasicTypes.INTEGER)
				.addScalar("total_amount", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("total_count",StandardBasicTypes.INTEGER)
				.setParameter("week_from",week_from)
				.setParameter("week_to",week_to)
				.setParameter("year_period",year_period);
		txns =  query.list();
		log.info("Output size__ = " + txns.size());
		for(Object[] row : txns) {
			TxnData txn_data = new TxnData();
			txn_data.setMerchant_id("WEEK");
			txn_data.setPeriod_id((Integer)row[0]);
			txn_data.setFy((String)row[1]);
			txn_data.setMth((Integer)row[2]);
			txn_data.setInvoice_amt((BigDecimal)row[3]);
			txn_data.setTran_count((Integer)row[4]);
			dash.getTxn_data().add(txn_data);
		}
		//For a month
		query = getCurrentSession3().createSQLQuery("select  period_id,fy,mth,"
				+ "sum(total_amt) as total_amount,sum(tran_count)"
				+ " as total_count from famp where product IN('AP-O','PG') "
				+ " and fy = :year_period and period_id between :month_from "
				+ " and :week_to  group by (period_id,fy,mth)")
				.addScalar("period_id", StandardBasicTypes.INTEGER)
				.addScalar("fy", StandardBasicTypes.STRING)
				.addScalar("mth", StandardBasicTypes.INTEGER)
				.addScalar("total_amount", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("total_count",StandardBasicTypes.INTEGER)
				.setParameter("month_from",month_from)
				.setParameter("week_to",week_to)
				.setParameter("year_period",year_period);
		log.info("From Month "+month_from);
		txns =  query.list();
		log.info("Output size__ = " + txns.size());
		for(Object[] row : txns) {
			TxnData txn_data = new TxnData();
			txn_data.setMerchant_id("MONTH");
			txn_data.setPeriod_id((Integer)row[0]);
			txn_data.setFy((String)row[1]);
			txn_data.setMth((Integer)row[2]);
			txn_data.setInvoice_amt((BigDecimal)row[3]);
			txn_data.setTran_count((Integer)row[4]);
			dash.getTxn_data().add(txn_data);
		}
		//For a year
		query = getCurrentSession3().createSQLQuery("select fy,mth,"
				+ "sum(total_amt) as total_amount,sum(tran_count)"
				+ " as total_count from famp where product IN('AP-O','PG') "
				+ " and fy= :year_period  group by (fy,mth) ")
				.addScalar("fy", StandardBasicTypes.STRING)
				.addScalar("mth", StandardBasicTypes.INTEGER)
				.addScalar("total_amount", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("total_count",StandardBasicTypes.INTEGER)
				.setParameter("year_period",year_period);
		txns =  query.list();
		log.info("Output size__ = " + txns.size());
		for(Object[] row : txns) {
			TxnData txn_data = new TxnData();
			txn_data.setMerchant_id("YEAR");
			txn_data.setPeriod_id(null);
			txn_data.setFy((String)row[0]);
			txn_data.setMth((Integer)row[1]);
			txn_data.setInvoice_amt((BigDecimal)row[2]);
			txn_data.setTran_count((Integer)row[3]);
			dash.getTxn_data().add(txn_data);
		}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	/*
     * Author : Shyamdew
     * DATE:May 08,2017
     * Description: This is to fetch FPOPER transactions (count and amount) which is in successful status.
     * */
	public void fetchDashSuccessTxns(DashboardTranDTO dash, String todayDate, String tomDate, String type, String states) throws PortalException{
		dash.setTxn_data(new ArrayList<TxnData>());
		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
		Calendar calendar = new GregorianCalendar();
		String for_today = sdf.format(calendar.getTime());
		Integer month = calendar.get(calendar.MONTH);
		long year = calendar.get(Calendar.YEAR);
		Integer period_id = Integer.valueOf(for_today.split("-")[2]+for_today.split("-")[1]+for_today.split("-")[0]);
		String year_period=null;
		if(calendar.get(Calendar.MONTH) >= 0 && calendar.get(Calendar.MONTH) <= 2 ){
			calendar.add(Calendar.YEAR, -1);
			year_period = calendar.get(Calendar.YEAR)+"-"+year;
		}else{
			calendar.add(Calendar.YEAR, 1);
			year_period =  year+"-"+calendar.get(Calendar.YEAR);
		}
		Query query = null;
		try{
			query = getCurrentSession().createSQLQuery("SELECT MERCHANT_ID, SUM(NUMBER_OF_TRANSACTION) AS "
					+ " NUMBER_OF_TRANSACTION,SUM(NVL(TOTAL_AMOUNT,0)) AS  TOTAL_AMOUNT FROM "
					+ " ( "
						+ " (SELECT PRT.PAYER_ADDRESS AS MERCHANT_ID,COUNT(1) AS NUMBER_OF_TRANSACTION, "
							+ " SUM(NVL(PRT.TOTAL,0)) AS TOTAL_AMOUNT FROM PRT INNER JOIN BPI ON BPI.URN=PRT.UTR_NUMBER "
							+ " WHERE PRT.STATE='S' AND PRT.EVENT_ID='CSHOT' AND BPI.STATUS_FLG='S' AND BPI.LAST_EDITED_AT "
							+ " BETWEEN TO_DATE(:from_date,'DD-MM-YYYY HH24:MI:SS') AND TO_DATE(:to_date,'DD-MM-YYYY HH24:MI:SS') "
							+ " GROUP BY PRT.PAYER_ADDRESS ) "
						+ " UNION ALL "
							+ " (SELECT MERCHANT_ID, COUNT(*) AS NUMBER_OF_TRANSACTION, "
							+ " NVL(SUM(CASE DR_CR_IND WHEN 'C' THEN PYHT.TOTAL_AMT WHEN 'D' "
							+ " THEN -PYHT.TOTAL_AMT END),0) AS TOTAL_AMOUNT FROM PMET INNER JOIN "
							+ " PYHT ON PMET.PAYMENT_REFERENCE = PYHT.PAYMENT_REFERENCE "
							+ " WHERE (PYHT.EVENT_ID != 'CSHIN' OR PYHT.EVENT_ID IS NULL) "
							+ " AND PYHT.PAYMENT_DATE BETWEEN TO_DATE(:from_date,'DD-MM-YYYY HH24:MI:SS') "
							+ " AND TO_DATE(:to_date,'DD-MM-YYYY HH24:MI:SS') GROUP BY MERCHANT_ID "
							+ " ) "
					+ " ) GROUP BY MERCHANT_ID ")
					.addScalar("MERCHANT_ID",StandardBasicTypes.STRING)
					.addScalar("NUMBER_OF_TRANSACTION",StandardBasicTypes.INTEGER)
					.addScalar("TOTAL_AMOUNT", StandardBasicTypes.BIG_DECIMAL)
					.setParameter("from_date", todayDate+" 00:00:00")
					.setParameter("to_date", todayDate+" 23:59:59");
			List<Object[]> txns =  query.list();
			log.info("Output size__ = " + txns.size());
			for(Object[] row : txns) {
				TxnData txn_data = new TxnData();
				txn_data.setMerchant_id((String)row[0]);
				txn_data.setPeriod_id(period_id);
				txn_data.setFy(year_period);
				txn_data.setMth(month);
				txn_data.setTran_count((Integer)row[1]);
				txn_data.setInvoice_amt((BigDecimal)row[2]);
				dash.getTxn_data().add(txn_data);
			}
		}
		catch(Exception e){
			e.printStackTrace();
			throw e;
		}
	}
	public void fetchDashTxns(DashboardTranDTO dash, String todayDate, String tomDate, String type, String states) throws PortalException{
		Query query = null;
		if(dash.getClass_type() != null && dash.getClass_type().contains("A")){
			query = getCurrentSession().createSQLQuery("select count(*) as count, nvl(sum(TOTAL),0) as sum1, to_char(created_at,'HH24') as time_filter"
					+ " from PG_PAYMENT_SESSION_TABLE_SYN where CREATED_AT >= to_date('" + todayDate + "','DD-MM-YYYY') and CREATED_AT < to_date('" + tomDate + "','DD-MM-YYYY') and STATE in "+ states +" and "
							+ " MERCHANT_ID IN( SELECT MERCHANT_ID FROM MERCHANT_MASTER_TABLE WHERE MERCHANT_AGGREGATOR =:merchId ) "
					+ " group by to_char(CREATED_AT,'HH24') order by 3")
					.addScalar("count",StandardBasicTypes.INTEGER)
					.addScalar("sum1", StandardBasicTypes.BIG_DECIMAL)
					.addScalar("time_filter", StandardBasicTypes.BIG_INTEGER)
					.setParameter("merchId", dash.getInstnId());
		}else{
			query = getCurrentSession().createSQLQuery("select count(*) as count, nvl(sum(TOTAL),0) as sum1, to_char(created_at,'HH24') as time_filter"
					+ " from PG_PAYMENT_SESSION_TABLE_SYN where CREATED_AT >= to_date('" + todayDate + "','DD-MM-YYYY') and CREATED_AT < to_date('" + tomDate + "','DD-MM-YYYY') and STATE in "+ states +" and MERCHANT_ID = :merchId"
					+ " group by to_char(CREATED_AT,'HH24') order by 3")
					.addScalar("count",StandardBasicTypes.INTEGER)
					.addScalar("sum1", StandardBasicTypes.BIG_DECIMAL)
					.addScalar("time_filter", StandardBasicTypes.BIG_INTEGER)
					.setParameter("merchId", dash.getInstnId());
		}
		List<Object[]> txns =  query.list();
		log.info("Output size__ = " + txns.size());
	    ArrayList<DashboardTxnDTO> dashHdr = new ArrayList<DashboardTxnDTO>();
		for(Object[] row : txns) {
			Integer number = (Integer) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			BigInteger timeFilter = (BigInteger) row[2];
			log.info(number + " - " + sum + " - " + timeFilter);
		    DashboardTxnDTO dashTxnDTO = new DashboardTxnDTO();
		    dashTxnDTO.setCount(number);
		    dashTxnDTO.setSum(sum);
		    dashTxnDTO.setStatus(type);
		    dashTxnDTO.setTimeFilter(timeFilter);
		    dashHdr.add(dashTxnDTO);
		}
		dash.getTrans().add(dashHdr);
	}
	
	public String getGSTPrefix(String prefixVal){
	    String gstPrefix = "";
	    Query query = null;
        query = getCurrentSession().createSQLQuery("SELECT VALUE FROM PORTAL_PMP WHERE KEY="
                + "'"+prefixVal+"'");   
        gstPrefix =  (String)query.uniqueResult();
        return gstPrefix;
	}
	public String getNextGSTInvoiceNum(String typeVal){
	    String nextVal = "";
	    Query query = null;
	    query = getCurrentSession().createSQLQuery("SELECT VALUE FROM PORTAL_PMP WHERE KEY="
	            + "'"+typeVal+"'");
        nextVal = (String)query.uniqueResult();
	    return nextVal;
	}
	public int updateGSTInvoiceSequence(String gstInvVal,String typeVal){
	    Query query = null;
	    query = getCurrentSession().createSQLQuery("update portal_pmp set value = :value where key = :key");
	    query.setParameter("value", gstInvVal);
	    query.setParameter("key", typeVal);
	    int result = query.executeUpdate();
        return result;
	}
	public int updateGSTInvoice(Character gstFlg,String merchant_id,String bene_id,BigDecimal period_id,String value){
	    Query query = null;
	    query = getCurrentSession3().createSQLQuery("update gamp set gst_invoice_num = :value,"
	            + " mod_count=mod_count+1 where"
	            + " GST_FLG = :flag AND"
	            + " MERCHANT_ID = :merchant_id AND"
	            + " BENE_ID = :bene_id AND"
	            + " PERIOD_ID = :period_id");
	    query.setParameter("value", value);
	    query.setParameter("flag", gstFlg);
	    query.setParameter("merchant_id", merchant_id);
	    query.setParameter("bene_id", bene_id);
	    query.setParameter("period_id", period_id.intValueExact());
	    int result = query.executeUpdate();
	    return result;
	}
	/**
	 * Author : Sumit
	 * DATE: August 21,2017
	 * Description: fetch gst invoice data from gst_invoice_report view
	 */
	public ArrayList<GSTInvReportViewList> fetchGSTInvoiceReportList(String invoiceGeneratedDate, 
	        String merchant_id){
	    
	    Query query = null;
	    if(merchant_id == null || merchant_id.isEmpty() == true){
	        query = getCurrentSession3().createSQLQuery("SELECT * FROM GST_INVOICE_REPORT WHERE"
                    + " PERIOD_ID='"+invoiceGeneratedDate+"'"); 
	    }else{
	        query = getCurrentSession3().createSQLQuery("SELECT * FROM GST_INVOICE_REPORT WHERE"
	                + " INSTITUTION_ID='"+merchant_id+"' AND PERIOD_ID='"+invoiceGeneratedDate+"'");
	    }
	    
	    List<Object[]> txns =  query.list();
        log.info("Output size__ = " + txns.size());
	    ArrayList<GSTInvReportViewList> grpdList = new ArrayList<GSTInvReportViewList>();
	    
	    for(Object[] row : txns){
	        String institution_id = (String)row[0];
            BigDecimal period_id = (BigDecimal)row[1];
            Character gst_flg = (Character)row[2];
            BigDecimal invoice_amt = (BigDecimal)row[3];
            BigDecimal tax_amt = (BigDecimal)row[4];
            BigDecimal tdr = (BigDecimal)row[5];
            String invoice_num = (String)row[6];
            String bene_id = (String)row[7];
            String entity_name = (String)row[8];
	        String address1 = (String)row[9];
	        String address2 = (String)row[10];
	        String city = (String)row[11];
	        String state = (String)row[12];
	        String country = (String)row[13];
	        String email = (String)row[14];
	        String pincode = (String)row[15];
	        String pan_no = (String)row[16];
	        String gstin = (String)row[17];
	        
	        GSTInvReportViewList gstInvReport = new GSTInvReportViewList();
	        gstInvReport.setInstitution_id(institution_id);
	        gstInvReport.setBene_id(bene_id);
	        gstInvReport.setPeriod_id(period_id);
	        gstInvReport.setGst_flag(gst_flg);
	        gstInvReport.setInvoice_amt(invoice_amt);
	        gstInvReport.setTax(tax_amt);
	        gstInvReport.setTdr(tdr);
	        gstInvReport.setInvoice_num(invoice_num);
	        
	        if(entity_name == null || entity_name.isEmpty()){gstInvReport.setEntity_name("");}else{gstInvReport.setEntity_name(entity_name);}
	        //gstInvReport.setEntity_name(entity_name);
	        if(address1 == null || address1.isEmpty()){gstInvReport.setAddress1("");}else{gstInvReport.setAddress1(address1);}
	        //gstInvReport.setAddress1(address1);
	        if(address2 == null || address2.isEmpty()){gstInvReport.setAddress2("");}else{gstInvReport.setAddress2(address2);}
	        //gstInvReport.setAddress2(address2);
	        if(city == null || city.isEmpty()){gstInvReport.setCity("");}else{gstInvReport.setCity(city);}
	        //gstInvReport.setCity(city);
	        if(state == null || state.isEmpty()){gstInvReport.setState("");}else{gstInvReport.setState(state);}
	        //gstInvReport.setState(state);
	        
	        gstInvReport.setCountry(country);
	        gstInvReport.setEmail(email);
	        gstInvReport.setPincode(pincode);
	        gstInvReport.setPan_no(pan_no);
	        
	        if(gstin == null || gstin.isEmpty()){gstInvReport.setGstin("");}else{gstInvReport.setGstin(gstin);}
	        //gstInvReport.setGstin(gstin);
	        
	        grpdList.add(gstInvReport);
	    }
	    return grpdList;
	}
	
	 /*
     * Author : Nischal
     * DATE:July 6,2017
     * Description: This is to fetchPCETgroupedList */
	public ArrayList<GroupedPCETList> fetchPCETgroupedList(String whereClause,
			String[] mobExclArr,String[] emExclArr ,String[] merExclArr,
			String[] mobInclArr,String[] emInclArr ,String[] merInclArr,
			java.util.Date payDateStart,java.util.Date payDateEnd){
		Query query = null;
			query = getCurrentSession().createSQLQuery("select count(*) as count,"
					+ "sum(AMT) as amount,mobile_no as mbl_num,email as email from "
					+ "Payment_Consumer_Table "+whereClause+" group by EMAIL,MOBILE_NO;")
					.addScalar("count",StandardBasicTypes.INTEGER)
					.addScalar("amount", StandardBasicTypes.BIG_DECIMAL)
					.addScalar("mbl_num", StandardBasicTypes.STRING)
					.addScalar("email", StandardBasicTypes.STRING);
					
				if(mobExclArr!=null){
					query.setParameterList("mobExclArr",mobExclArr);
				}
				if(emExclArr!=null){
					query.setParameterList("emExclArr",emExclArr);
				} 
				if(merExclArr!=null){
					query.setParameterList("merExclArr",merExclArr);
				}
				if(mobInclArr!=null){
					query.setParameterList("mobInclArr",mobInclArr);
				}
				if(emInclArr!=null){
					query.setParameterList("emInclArr",emInclArr);
				} 
				if(merInclArr!=null){
					query.setParameterList("merInclArr",merInclArr);
				}
				if(payDateStart!=null){
					query.setDate("payDateStart", payDateStart);
				}
				if(payDateEnd!=null){
					query.setDate("payDateEnd", payDateEnd);
				}
				
		List<Object[]> txns =  query.list();
		log.info("Output size__ = " + txns.size());
	    ArrayList<GroupedPCETList> grpdList = new ArrayList<GroupedPCETList>();
		for(Object[] row : txns) {
			Integer number = (Integer) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			String mbl_num = (String) row[2];
			String email = (String) row[3];
			log.info(number + " - " + sum + " - " + mbl_num + " - "+email);
			GroupedPCETList pcetData = new GroupedPCETList();
			pcetData.setCount(number);
			pcetData.setTotal_amount(sum);
			pcetData.setMbl_num(mbl_num);
			pcetData.setEmail(email);
			grpdList.add(pcetData);
		}
		return grpdList;
	}
	
	 /*
     * Author : Nischal
     * DATE:July 6,2017
     * Description: This is to fetchPCETgroupedList */
	public ArrayList<ConsReportData> fetchConsumerTxnsList(java.util.Date payDateStart,
			java.util.Date payDateEnd,String whereClause,String mblNum,String email,
			String[] merExclList,String[] merInclList ){
		Query query = null;
	    query = getCurrentSession().createSQLQuery("select PCET.instn_id as merch_id "
					+ ",MEMT.name as merch_name ,PCET.payment_date as pay_date ,PCET.amt as amount "
					+ ",PCET.address_type as addr_type from PAYMENT_CONSUMER_TABLE as PCET inner join "
					+ "MERCHANT_MASTER_TABLE as MEMT on PCET.instn_id  = MEMT.merchant_id where "
					+ " "+whereClause+" and payment_date >= "
					+ ":payDateStart and "
					+ "payment_date < :payDateEnd order by payment_date")
					.addScalar("merch_id", StandardBasicTypes.STRING)
					.addScalar("merch_name", StandardBasicTypes.STRING)
					.addScalar("pay_date", StandardBasicTypes.DATE)
					.addScalar("amount", StandardBasicTypes.BIG_DECIMAL)
					.addScalar("addr_type", StandardBasicTypes.CHARACTER)
					.setDate("payDateStart", payDateStart)
					.setDate("payDateEnd", payDateEnd);
				    if(mblNum!=null){
						query.setParameter("mbl",mblNum);
					}
				    if(email!=null){
						query.setParameter("email",email);
					}
				    if(merExclList!=null){
						query.setParameterList("merExclArr",merExclList);
					}
				    if(merInclList!=null){
						query.setParameterList("merInclArr",merInclList);
					}
				
		List<Object[]> txns =  query.list();
		log.info("Output size__ = " + txns.size());
	    ArrayList<ConsReportData> grpdList = new ArrayList<ConsReportData>();
		for(Object[] row : txns) {
			String merch_id	  = (String) row[0];
			String merch_name = (String) row[1];
			Date pay_date 	  = (Date) row[2];
			BigDecimal amount = (BigDecimal) row[3];
			Character addr_type = (Character) row[4];
			log.info(merch_name + " - " + merch_id + " - " + pay_date + " - "+amount+" - "+addr_type);
			ConsReportData consData = new ConsReportData();
			consData.setMerch_id(merch_id);
			consData.setMerch_name(merch_name);
			consData.setPayment_date(pay_date);
			consData.setAmount(amount);
			consData.setAddr_type(addr_type);
			grpdList.add(consData);
		}
		return grpdList;
	}
	 /*
     * Author : Nischal
     * DATE:June 27,2017
     * Description: This is to fetch IEMP record */
	@SuppressWarnings("unchecked")
	public List<Intimation_Event_Mapper> fetchIEMPRec(String merchantId,String bankId){
		Query query= getCurrentSession().createQuery("from Intimation_Event_Mapper where instn_id = :merch_id"
				+ " and bank_id = :bank_id");
		query.setParameter("merch_id", merchantId);
		query.setParameter("bank_id", bankId);
		List<Intimation_Event_Mapper> iemp =  query.list();
		return iemp;
	}
	 /*
     * Author : Nischal
     * DATE:June 27,2017
     * Description: This is to fetch BAM records */
	@SuppressWarnings("unchecked")
	public List<BAM> fetchBAMRecHierarchy(String bankIds){
		Query query;
		if(bankIds.contains(",")){
			String[] bankIdsArr = bankIds.split(Pattern.quote(","));
			query = getCurrentSession().createQuery("from BAM where bank_id in (:bank_ids) or parent_bank_acct_id is not null");
			query.setParameterList("bank_ids", bankIdsArr);
		}else{
			query = getCurrentSession().createQuery("from BAM where bank_id = :bank_id or parent_bank_acct_id is not null");
			query.setParameter("bank_id", bankIds);
		}
		List<BAM> bamRecs =  query.list();
		return bamRecs;
	}
	 /*
     * Author : Nischal
     * DATE:June 27,2017
     * Description: This is to fetch BAM records */
	public BAM fetchBAMRec(String bankAcctId){
		Query query;
			query = getCurrentSession().createQuery("from BAM where bank_acct_id = :bank_acct_id");
			query.setParameter("bank_acct_id", bankAcctId);
		BAM bamRecs =  (BAM) query.uniqueResult();
		return bamRecs;
	}

	 /*
     * Author : Nischal
     * DATE:June 27,2017
     * Description: This is to fetch pending BPI records  */
	@SuppressWarnings("unchecked")
	public List<BPI> fetchBPIrecs(String bankAcctId,Character[] status_pend_flags_chars,Date fromDate,Date endDate){
		String whereClause = "";
		if(endDate!=null){
			whereClause = " and created_at < :end_date";
		}
		Query query= getCurrentSession().createQuery("from BPI where bank_acct_id = :bank_acct_id"
				+ " and status_flg in (:status_list) "
				+ " and created_at >= :from_date "+whereClause);
		query.setParameter("bank_acct_id", bankAcctId);
		query.setParameterList("status_list", status_pend_flags_chars);
		query.setDate("from_date", fromDate);
		if(endDate!=null){
			query.setDate("end_date", endDate);
		}
		List<BPI> bpiRecs =  query.list();
		return bpiRecs;
	}
	 /*
     * Author : Nischal
     * DATE:November 24,2017
     * Description: This is to fetch BPI records  poending  */
	public BPI fetchUnprocessedBPIrec(String urn){
		Query query= getCurrentSession().createQuery("from BPI where urn = :urn and "
				+ " (status_flg is null or "
				+ " status_flg = :status_flg) ")
				.setParameter("status_flg", ' ')
				.setParameter("urn", urn);
		BPI bpi =   (BPI) query.uniqueResult();
		return bpi;
	}
	public BPI fetchBPIrec(String urn){
		Query query= getCurrentSession().createQuery("from BPI where urn = :urn ")
				.setParameter("urn", urn);
		BPI bpi =   (BPI) query.uniqueResult();
		return bpi;
	}
	public ArrayList<PRT> fetchPrtRecsForURN(String urn){
		Query query = getCurrentSession().createQuery("from PRT where utr_number =:urn");
		query.setParameter("urn", urn);
		return (ArrayList<PRT>) query.list();
	}

	 /*
     * Author : Nischal
     * DATE:June 6,2017
     * Description: This is to fetch failed bulk requests */	
	public List<CollectPayTable> fetchfailedMerBR(String merchId,String status,String from_date ,String to_date){ 
		Query query ;
		query= getCurrentSession2().createQuery("from CollectPayTable where STATUS = :status and merchantId = :merch_id and Last_edited_at >= to_date('" + from_date + "','"+Constants.SCHOOL_BULK_REQ_DF+"') AND Last_edited_at < to_date('" + to_date + "','"+Constants.SCHOOL_BULK_REQ_DF+"') order by serNo");
		query.setParameter("status", status);
		query.setParameter("merch_id", merchId);
		log.info("query  "+query.toString());
		@SuppressWarnings("unchecked")
		List<CollectPayTable> resultList =query.list();
		log.info("Success");
		return resultList;
	}
	 /*
     * Author : Nischal
     * DATE:October 15,2016
     * Description: This is to fetch students data of a particular std and sect*/	
	public List<SchoolMasterData> getschool_bulkDW(String std , String sect,String schoolId){
		Query query;
		if(sect==null || sect.trim().isEmpty()){
			query = getCurrentSession().createQuery("from SchoolMasterData where "
					+ " SCHOOL_ID = :school_id and Standard = :std and status_flg != :status");				
		}else{
			query = getCurrentSession().createQuery("from SchoolMasterData where "
					+ " SCHOOL_ID = :school_id and Standard = :std  and "
					+ " Section = :sect and  status_flg != :status");
			query.setParameter("sect",  sect);
		}
		query.setParameter("school_id", schoolId);
		query.setParameter("std", std);
		query.setParameter("status", Constants.DELETED_STUDENT);
		@SuppressWarnings("unchecked")
		List<SchoolMasterData> resultList =query.list();
		log.info("Success");
		return resultList;
	}
	 /*
     * Author : Nischal
     * DATE:October 15,2016
     * Description: This is to fetch Pending School bulk requests  */	
	public List<FeesComponentTable> fetchSchoolBR(String schoolId,String status,String whereClause){
		Query query ;
		query= getCurrentSession2().createQuery("from FeesComponentTable where  STATUS = :status and school_id = :sch_id "+whereClause+" order by ser_no");
		query.setParameter("status", status);
		query.setParameter("sch_id", schoolId);
		log.info("query  "+query.toString());
		log.info("query str "+query.getQueryString());
		
		@SuppressWarnings("unchecked")
		List<FeesComponentTable> resultList =query.list();
		log.info("Success");
		return resultList;
	}
	 /*
     * Author : Nischal
     * DATE:October 15,2016
     * Description: This is to fetch failed  School bulk requests  */	
	public List<FeeMasterTable> fetchSchoolBRF(FetchBulkSchoolReq req){
		Query query ;
		if(req.getFrom_date()==null && req.getTo_date() ==null){
			query= getCurrentSession2().createQuery("from FeeMasterTable where created_by = :created_by and STATUS = :status")
					.setParameter("status",req.getStatus());
		}else if (req.getStatus().equals("N")){
			query= getCurrentSession2().createQuery("from FeeMasterTable where created_by = :created_by and STATUS = :status and created_at >= to_date('" + req.getFrom_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') AND created_at < to_date('" + req.getTo_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') ")
					.setParameter("status",req.getStatus());
		}else {
			query= getCurrentSession2().createQuery("from FeeMasterTable where created_by = :created_by and STATUS = :status and Last_edited_at >= to_date('" + req.getFrom_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') AND Last_edited_at < to_date('" + req.getTo_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') ")
					.setParameter("status",req.getStatus());
		}
		log.info("query  "+query.toString());
		log.info("query str "+query.getQueryString());
		
		@SuppressWarnings("unchecked")
		List<FeeMasterTable> resultList =query.list();
		log.info("Success");
		return resultList;
	}

	
	 /*
     * Author : Nischal
     * DATE:October 15,2016
     * Description: This is to fetch Pending School bulk requests  */	
	public List<BulkAddUser> fetchBulkAddUsers(FetchBulkCreateUserListDTO req){
		Query query ;
		if(req.getFrom_date()==null && req.getTo_date() ==null){
			query= getCurrentSession2().createQuery("from BulkAddUser where created_by = :created_by and STATUS = :status")
					.setParameter("created_by", req.getInstn_id()+"__"+req.getUser_id())
					.setParameter("status",req.getStatus());
		}else if (req.getStatus().equals("N")){
			query= getCurrentSession2().createQuery("from BulkAddUser where created_by = :created_by and STATUS = :status and created_at >= to_date('" + req.getFrom_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') AND created_at < to_date('" + req.getTo_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') ")
					.setParameter("created_by", req.getInstn_id()+"__"+req.getUser_id())
					.setParameter("status",req.getStatus());
		}else {
			query= getCurrentSession2().createQuery("from BulkAddUser where created_by = :created_by and STATUS = :status and Last_edited_at >= to_date('" + req.getFrom_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') AND Last_edited_at < to_date('" + req.getTo_date() + "','"+Constants.SCHOOL_BULK_REQ_DF+"') ")
					.setParameter("created_by", req.getInstn_id()+"__"+req.getUser_id())
					.setParameter("status",req.getStatus());
		}
		log.info("query  "+query.toString());
		log.info("query str "+query.getQueryString());
		
		@SuppressWarnings("unchecked")
		List<BulkAddUser> resultList =query.list();
		log.info("Success");
		return resultList;
	}
	
	 /*
     * Author : Nischal
     * DATE:March 20,2017
     * Description: fecth student data*/	
	public int updateStudentStatus(String admNo,String school_id,Character status,
			String upd_id, java.sql.Date sqlTimestamp){
			
		Query query = getCurrentSession().createQuery("update SchoolMasterDataUpdate set"
				+ " status_flg = :status ,Last_edited_by = :editor , "
				+ " Last_edited_at = :edited_time where School_id = :sch_id "
				+ " and Admission_No = :adm_no ");
		query.setParameter("status", status);
		query.setParameter("editor",upd_id);
		query.setParameter("edited_time", sqlTimestamp);
		query.setParameter("sch_id", school_id);
		query.setParameter("adm_no", admNo);
		log.info("query "+query.toString());
		int result = query.executeUpdate();
		return result;
	}
	 /*
     * Author : Nischal
     * DATE:October 18,2016
     * Description: fecth student data*/	
	public List<SchoolMasterData> fetchStudentData(String admNo, String schoolId){
		Query query = getCurrentSession().createQuery("from SchoolMasterData where SCHOOL_ID = :school_id and Admission_No = :adm_no")
				.setParameter("school_id",schoolId)
				.setParameter("adm_no", admNo);
		@SuppressWarnings("unchecked")
		List<SchoolMasterData> resultList =query.list();
		log.info("Success");
		return resultList;
	}
	
	public Long fetchSchoolCustomParamCount(String school_id,String ColumnId){
		
		Query query = getCurrentSession().createQuery(
		        "select count(*) as count from SchoolParamTable where SCHOOL_ID = :school_id and COLUMN_ID = :column_name");
		query.setString("school_id", school_id);
		query.setString("column_name", ColumnId);
		Long count = (Long)query.uniqueResult();
		return count;

	}
	 /*
     * Author : Nischal
     * DATE:October 15,2016
     * Description:Fetch data from school parameters table  */
	public String fDFSchool_parms(String school_id,String ColumnId) throws PortalException, JSONException, SQLException{
		Long count = fetchSchoolCustomParamCount(school_id, ColumnId);
	    if(count>0){
	    	Query query1 = getCurrentSession().createSQLQuery("select COLUMN_ID,Column_values from SCHOOL_PARAMETER_TABLE where SCHOOL_ID = :school_id and COLUMN_ID = :column_name")
					.setParameter("school_id", school_id)
					.setParameter("column_name", ColumnId);
	    	@SuppressWarnings("unchecked")
			List<Object[]> txns1 =  query1.list();
			for(Object[] row : txns1) {
				Clob clob = (Clob) row[1];
				JSONObject json = new JSONObject(clob.getSubString(1, (int) clob.length()));
				return json.getString(Constants.SCHOOL_PARAM_VALUE);
			}
	    }else{
	    	Query query1 = getCurrentSession().createSQLQuery("select COLUMN_ID,Column_values from SCHOOL_PARAMETER_TABLE where SCHOOL_ID = :school_id and COLUMN_ID = :column_name")
					.setParameter("school_id", "ALL")
					.setParameter("column_name", ColumnId);
	    	@SuppressWarnings("unchecked")
			List<Object[]> txns1 =  query1.list();
			for(Object[] row : txns1) {
				Clob clob = (Clob) row[1];
				JSONObject json = new JSONObject(clob.getSubString(1, (int) clob.length()));
				return json.getString(Constants.SCHOOL_PARAM_VALUE);
			}
	    }
	    return null;
	}
	public JSONObject fetchLateFeeJSON(String schoolIdList) throws JSONException, SQLException{
		String [] schoolIdListArr =schoolIdList.split(Pattern.quote(",")); 
	    	Query query1 = getCurrentSession().createSQLQuery("select COLUMN_ID,Column_values,SCHOOL_ID from SCHOOL_PARAMETER_TABLE where SCHOOL_ID in (:school_list) and COLUMN_ID = :column_name")
					.setParameterList("school_list", schoolIdListArr)
					.setParameter("column_name", Constants.FEE_TYPES);
	    	@SuppressWarnings("unchecked")
			List<Object[]> txns1      		 =  query1.list();
			JSONObject lateFeeList	   		 = new JSONObject();
			for(Object[] row : txns1) {
				Clob clob 					 = (Clob) row[1];
				String  schoolId 			 = (String) row[2];
				JSONObject json       		 = new JSONObject(clob.getSubString(1, (int) clob.length()));
				org.json.JSONArray jsonarray = new org.json.JSONArray(json.getString(Constants.SCHOOL_PARAM_VALUE));
				for (int i = 0; i < jsonarray.length(); i++) {
					org.json.JSONObject jsonobject = jsonarray.getJSONObject(i);
					if(jsonobject.getString(Constants.SCHOOL_PARAM_VALUE_KEY).equals(Constants.LATE_FEE_VAL)){
						if(jsonobject.has(Constants.SCHOOL_FEE_AMOUNT_FROM_PARAM)){
							lateFeeList.put(schoolId+Constants.SCHOOL_FEE_AMOUNT_FROM_PARAM ,jsonobject.getDouble(Constants.SCHOOL_FEE_AMOUNT_FROM_PARAM));
							lateFeeList.put(schoolId+Constants.SCHOOL_LATE_FEE_FREQ ,jsonobject.getInt(Constants.SCHOOL_LATE_FEE_FREQ));
						}
					}
				}
			}
			return lateFeeList;
	    }
	 /*
     * Author : Nischal
     * DATE:March 20,2017
     * Description: fecth student data*/	
	public int updateEPIFRemarks(String remarks,String merch_id,String urn, String user_id, java.sql.Date sqlTimestamp){
			
		Query query = getCurrentSession().createQuery("update EXT_PAYMENT_INFO_FILE set remarks = :remarks "
				+ ",Last_edited_by = :editor , Last_edited_at = :edited_time "
				+ " where INSTN_ID = :merc_id and URN = :urn ");
		query.setParameter("remarks", remarks);
		query.setParameter("merc_id", merch_id);
		query.setParameter("urn", urn);
		query.setParameter("editor",user_id);
		query.setParameter("edited_time", sqlTimestamp);
		log.info("query "+query.toString());
		int result = query.executeUpdate();
		return result;
	}
	public void fetchAccsPayableMerchDashData(DashOverviewDTO dash) throws PortalException{
		java.util.Date date 	 = new java.util.Date();
		Date todayEndDate		 = new java.sql.Date(CommonUtil.setDateEnd(date).getTime());
		Calendar cal 			 = Calendar.getInstance();
		cal.setTime(date);
		int today 			 	 = cal.get(Calendar.DATE);
		cal.add(Calendar.DATE, -3);
		date = cal.getTime();
		Date prevDate	   		 = new java.sql.Date(CommonUtil.setDateStart(date).getTime());
		ArrayList<DashboardHeadDTO> dashHdr = new ArrayList<DashboardHeadDTO>();
		dash.setOverviewHead(dashHdr);
		log.info("start date "+todayEndDate+"end date "+prevDate);
		Query query = getCurrentSession().createSQLQuery("select sum(prt.transfer_amount) as tran_amt,"
				+ " count(*) as count, trunc(prt.created_at) as created_at from prt inner join bpi on bpi.urn=prt.utr_number"
				+ " where prt.instn_id =:instn_id and prt.created_at >= :start_date and "
				+ " prt.created_at <= :end_date and prt.state = 'S' and bpi.status_flg = 'S' and prt.event_id = :event_id"
				+ " group by trunc(prt.created_at)")
				.addScalar("tran_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("count",StandardBasicTypes.BIG_INTEGER)
				.addScalar("created_at",StandardBasicTypes.DATE)
				.setParameter("instn_id", dash.getInstnId())
				.setDate("start_date", prevDate)
				.setDate("end_date", todayEndDate)
				.setParameter("event_id", AATMAConstants.CASH_OUT);
		List<Object[]> initiated =  query.list();
		BigDecimal sum = new BigDecimal("0");
		BigInteger tot_num  = new BigInteger("0");
		DashboardHeadDTO ini = new DashboardHeadDTO();
		ini.setAmount(sum);
		ini.setNumber(tot_num);
		ini.setTitle("AMOUNT TRANSFERRED");
		ini.setId("amt_tran");
		ini.setDay("Today");
		for(Object[] row : initiated) {
			BigDecimal sum_single  = new BigDecimal("0");
			BigInteger number  	   = new BigInteger("0");
			if(row[0]!=null){
				sum_single 		   = (BigDecimal) row[0];
				sum 			   = sum.add(sum_single);	
			}
			if(row[1]!=null){
				number 			   = (BigInteger) row[1];
				tot_num 		   = tot_num.add(number);	
			}
			if(row[2]!=null){
				Date created_at_date = (Date) row[2];
				log.info(number + " - " + sum_single+ " - "+created_at_date);
				log.info(tot_num + " - " + sum+ " - "+created_at_date);
				java.util.Date fetchedDate = new java.util.Date(created_at_date.getTime());
				Calendar created_at_cal = Calendar.getInstance();
				created_at_cal.setTime(fetchedDate);
				int created_at_day = created_at_cal.get(Calendar.DATE);
				if(created_at_day == today){
					ini.setAmount(sum_single);
					ini.setNumber(number);
				}
			}
		}
		dash.getOverviewHead().add(ini);

		DashboardHeadDTO lastDays = new DashboardHeadDTO();
		lastDays.setAmount(sum);
		lastDays.setNumber(tot_num);
		lastDays.setTitle("AMOUNT TRANSFERRED ");
		lastDays.setId("amt_tran");
		lastDays.setDay("Last 3 Days");
		dash.getOverviewHead().add(lastDays);
		
		Query query1 = getCurrentSession().createSQLQuery(
				"select sum(bpi.PAYMENT_AMT) as total , count(*) as count  "
				+ " from bpi inner join prt on bpi.urn=prt.utr_number where "
				+ " bpi.status_flg in (:pend_statuses) and bpi.instn_id = :instn_id "
				+ " and bpi.created_at >= :start_date and bpi.created_at <= :end_date "
				+ " and bpi.event_id = :event_id")
				.addScalar("total", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("count",StandardBasicTypes.BIG_INTEGER)
				.setParameter("instn_id", dash.getInstnId())
				.setDate("start_date", prevDate)
				.setDate("end_date", todayEndDate)
				.setParameterList("pend_statuses", Constants.BPI_PENDING_STATUSES.split(Pattern.quote(",")))
				.setParameter("event_id", AATMAConstants.CASH_OUT);
		List<Object[]> success =  query1.list();
		for(Object[] row : success) {
			BigDecimal total = new BigDecimal(0);
			if(row[0]!=null){
				total = (BigDecimal) row[0];	
			}
			BigInteger number  = new BigInteger("0");
			if(row[1]!=null){
				number= (BigInteger) row[1];	
			}
			log.info(number + " - " + sum);
			DashboardHeadDTO succ = new DashboardHeadDTO();
			succ.setAmount(total);
			succ.setNumber(number);
			succ.setId("pend_tran");
			succ.setDay("Last 3 Days");
			succ.setTitle("PENDING WITH BANK");
			dash.getOverviewHead().add(succ);
		}
		FundsTranWalletBalanceDTO fundsTranBalance = new FundsTranWalletBalanceDTO();
		fundsTranBalance.setInstn_id(dash.getInstnId());
		fundsTranBalance.setUser_id(dash.getUserId());
		fundsTranBalance.setFmt_user_id(dash.getFmt_user_id());
		fundsTranBalance.setToken(dash.getToken());

		/*
		WalletBalInqDTO getWaletDetail = new WalletBalInqDTO();
		getWaletDetail.setInstn_id(dash.getInstnId());
		getWaletDetail.setAccount_id(dash.getInstnId());
		getWaletDetail.setToken(dash.getToken());
		getWaletDetail.setReq_type(Constants.ACCOUNTS_PAYABLE_REQUEST_TYPE);
		getWaletDetail.setUser_id(dash.getUserId());*/
		try {
        	log.info("____" + fundsTranBalance.toString());
        	fundsTranBalance =(FundsTranWalletBalanceDTO)serviceRequestHandler.process(MessageConstants.FUND_TRANSFER_WALLET_BALANCE,fundsTranBalance);
		}
		catch(PortalException e){
			fundsTranBalance.setResp_code(PortalException.getCode(e.getMessage()));
			fundsTranBalance.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Wallet:Inquire Balance Request Failed ["+fundsTranBalance.getResp_code()+"]["+fundsTranBalance.getResp_msg()+"]");
		}
		log.info("get wallet balance response "+fundsTranBalance.toString());
			BigInteger number = new BigInteger("0");
			BigDecimal balance = new BigDecimal("0");
			if(fundsTranBalance.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				balance = new BigDecimal(fundsTranBalance.getBalance());
			}			
			log.info(number + " - " + sum);
			DashboardHeadDTO fail = new DashboardHeadDTO();
			fail.setAmount(balance);
			fail.setNumber(null);
			fail.setId("avail_bal");
			fail.setDay("");
			fail.setTitle("AVAILABLE BALANCE");
			dash.getOverviewHead().add(fail);
		}
	//TODO Bihar agr Not used  
	public void fetchBiharAggrSuprMerchDash(DashOverviewDTO dash) throws PortalException{
		java.util.Date date 	 = new java.util.Date();
		Date todayDate		   	= new java.sql.Date(CommonUtil.setDateEnd(date).getTime());
		Date endDate			 = new java.sql.Date(CommonUtil.setDateStart(date).getTime());
		Calendar cal 			 = Calendar.getInstance();
		cal.setTime(date);
		int today 			 	 = cal.get(Calendar.DATE);
		cal.add(Calendar.DATE, -3);
		date = cal.getTime();
		Date prevDate	   		 = new java.sql.Date(CommonUtil.setDateStart(date).getTime());
		ArrayList<DashboardHeadDTO> dashHdr = new ArrayList<DashboardHeadDTO>();
		dash.setOverviewHead(dashHdr);
		log.info("start date "+todayDate+"end date "+prevDate+ " today day "+today);
		Query query = getCurrentSession().createSQLQuery(""
				+ "select case when substr(user_first_name,0,1) = 'M' "
				+ " THEN 'MERCHANTS' ELSE 'FARMERS' END  as user_type,count(1) as cnt "
				+ " from uaut where user_instn_id = :instn_id and roles = :role "
				+ " group by case when substr(user_first_name,0,1) = 'M' THEN "
				+ " 'MERCHANTS' ELSE 'FARMERS' END ")
				.addScalar("user_type", StandardBasicTypes.STRING)
				.addScalar("cnt",StandardBasicTypes.BIG_INTEGER)
				.setParameter("instn_id", dash.getInstnId())
				.setParameter("role", Constants.CONSUMER_ROLE);
		List<Object[]> initiated =  query.list();
		BigDecimal sum = new BigDecimal("0");
		BigInteger tot_num  = new BigInteger("0");
		for(Object[] col : initiated) {
			DashboardHeadDTO ini = new DashboardHeadDTO();
			if(col[0]!=null){
				ini.setTitle("ACTIVE "+((String) col[0]));
				ini.setId(((String) col[0]));
			}
			if(col[1]!=null){
				ini.setAmount(null);
				ini.setNumber((BigInteger) col[1]);
				ini.setDay(null);
			}
			dash.getOverviewHead().add(ini);	
		}
		

		Query query1 = getCurrentSession().createSQLQuery(
				"select sum(part_tran_amt) as total,count(*) as cnt  from "
				+ " ftrand , wam where wam.instn_id = :instn_id and wam.wallet_fmt_id = :instn_id "
				+ " and ftrand.account_id = wam.wallet_acct_id and cr_dr_ind = :debit_ind and"
				+ "  tran_date = trunc(sysdate)")
				.addScalar("total", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("cnt",StandardBasicTypes.BIG_INTEGER)
				.setParameter("instn_id", dash.getInstnId())
				.setParameter("debit_ind", Constants.DR_IND);
		List<Object[]> success =  query1.list();
		for(Object[] row : success) {
			BigDecimal total = new BigDecimal(0);
			if(row[0]!=null){
				total = (BigDecimal) row[0];	
			}
			BigInteger number  = new BigInteger("0");
			if(row[1]!=null){
				number= (BigInteger) row[1];	
			}
			log.info(number + " - " + sum);
			DashboardHeadDTO succ = new DashboardHeadDTO();
			succ.setAmount(total);
			succ.setNumber(number);
			succ.setId("subsid_alloc");
			succ.setDay("TODAY");
			succ.setTitle("SUBSIDY ALLOCATED");
			dash.getOverviewHead().add(succ);
		}
		WalletBalInqDTO getWaletDetail = new WalletBalInqDTO();
		getWaletDetail.setInstn_id(dash.getInstnId());
		getWaletDetail.setAccount_id(dash.getInstnId());
		getWaletDetail.setWallet_fmt_id(dash.getInstnId());
		getWaletDetail.setToken(dash.getToken());
		getWaletDetail.setUser_id(dash.getUserId());
		try {
        	log.info("____" + getWaletDetail.toString());
        	getWaletDetail =(WalletBalInqDTO)serviceRequestHandler.process(MessageConstants.WALLET_GET_BALANCE,getWaletDetail);
		}
		catch(PortalException e){
			getWaletDetail.setResp_code(PortalException.getCode(e.getMessage()));
			getWaletDetail.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Wallet:Inquire Balance Request Failed ["+getWaletDetail.getResp_code()+"]["+getWaletDetail.getResp_msg()+"]");
		}
		log.info("get wallet balance response "+getWaletDetail.toString());
			BigInteger number = new BigInteger("0");
			BigDecimal balance = new BigDecimal("0");
			if(getWaletDetail.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				balance = new BigDecimal(getWaletDetail.getAcct_bal());
			}			
			log.info(number + " - " + sum);
			DashboardHeadDTO fail = new DashboardHeadDTO();
			fail.setAmount(balance);
			fail.setNumber(null);
			fail.setId("avail_bal");
			fail.setDay("");
			fail.setTitle("AVAILABLE BALANCE");
			dash.getOverviewHead().add(fail);
		}
	
	
	
	//TODO Bihar agr merch  Not used
	
	public void fetchBiharAggrMerchDash(DashOverviewDTO dash) throws PortalException{
		java.util.Date date 	 = new java.util.Date();
		Date todayDate		   	= new java.sql.Date(CommonUtil.setDateEnd(date).getTime());
		Date endDate			 = new java.sql.Date(CommonUtil.setDateStart(date).getTime());
		Calendar cal 			 = Calendar.getInstance();
		cal.setTime(date);
		int today 			 	 = cal.get(Calendar.DATE);
		cal.add(Calendar.DATE, -3);
		date = cal.getTime();
		Date prevDate	   		 = new java.sql.Date(CommonUtil.setDateStart(date).getTime());
		ArrayList<DashboardHeadDTO> dashHdr = new ArrayList<DashboardHeadDTO>();
		dash.setOverviewHead(dashHdr);
		log.info("start date "+todayDate+"end date "+prevDate+ " today day "+today);		

		Query query1 = getCurrentSession().createSQLQuery(
				"select sum(part_tran_amt) as total,count(*) as cnt  from "
				+ " ftrand , wam where wam.instn_id = :instn_id and wam.wallet_fmt_id = :wallet_id "
				+ " and ftrand.account_id = wam.wallet_acct_id and cr_dr_ind = :crd_ind and"
				+ "  tran_date = trunc(sysdate)")
				.addScalar("total", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("cnt",StandardBasicTypes.BIG_INTEGER)
				.setParameter("instn_id", dash.getInstnId())
				.setParameter("wallet_id", dash.getFmt_user_id())
				.setParameter("crd_ind", Constants.DR_IND);
		List<Object[]> success =  query1.list();
		for(Object[] row : success) {
			BigDecimal total = new BigDecimal(0);
			if(row[0]!=null){
				total = (BigDecimal) row[0];	
			}
			BigInteger number  = new BigInteger("0");
			if(row[1]!=null){
				number= (BigInteger) row[1];	
			}
			DashboardHeadDTO succ = new DashboardHeadDTO();
			succ.setAmount(total);
			succ.setNumber(number);
			succ.setId("pay_tod");
			succ.setDay("TODAY");
			succ.setTitle("PAYMENTS TODAY");
			dash.getOverviewHead().add(succ);
		}
		

		DashboardHeadDTO lastDays = new DashboardHeadDTO();
		lastDays.setAmount(new BigDecimal(0));
		lastDays.setNumber(null);
		lastDays.setTitle("LAST PAYOUT DONE");
		lastDays.setId("last_payout");
		lastDays.setDay("");
		dash.getOverviewHead().add(lastDays);
		
		WalletBalInqDTO getWaletDetail = new WalletBalInqDTO();
		getWaletDetail.setInstn_id(dash.getInstnId());
		getWaletDetail.setAccount_id(dash.getFmt_user_id());
		getWaletDetail.setWallet_fmt_id(dash.getFmt_user_id());
		getWaletDetail.setToken(dash.getToken());
		getWaletDetail.setUser_id(dash.getUserId());
		try {
        	log.info("____" + getWaletDetail.toString());
        	getWaletDetail =(WalletBalInqDTO)serviceRequestHandler.process(MessageConstants.WALLET_GET_BALANCE,getWaletDetail);
		}
		catch(PortalException e){
			getWaletDetail.setResp_code(PortalException.getCode(e.getMessage()));
			getWaletDetail.setResp_msg(PortalException.getDescription(e.getMessage()));
			log.info("Wallet:Inquire Balance Request Failed ["+getWaletDetail.getResp_code()+"]["+getWaletDetail.getResp_msg()+"]");
		}
		log.info("get wallet balance response "+getWaletDetail.toString());
			BigInteger number = new BigInteger("0");
			BigDecimal balance = new BigDecimal("0");
			if(getWaletDetail.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
				balance = new BigDecimal(getWaletDetail.getAcct_bal());
			}			
			DashboardHeadDTO fail = new DashboardHeadDTO();
			fail.setAmount(balance);
			fail.setNumber(null);
			fail.setId("avail_bal");
			fail.setDay("");
			fail.setTitle("AVAILABLE BALANCE");
			dash.getOverviewHead().add(fail);
		}
	
		
	public void fetchAggrDashHdr(DashOverviewDTO dash) throws PortalException{
		java.util.Date Date = new java.util.Date();
		java.util.Date todaystart = new java.util.Date();
		java.util.Date todayend = new java.util.Date();
		Calendar cal = Calendar.getInstance();
	    cal.setTime(Date);
	    cal.set(Calendar.HOUR_OF_DAY, 0);  
        cal.set(Calendar.MINUTE, 0);  
        cal.set(Calendar.SECOND, 0); 
        cal.set(Calendar.MILLISECOND, 0);  
        todaystart = cal.getTime();
        cal.add(Calendar.DATE, 1); 
        todayend = cal.getTime();
	    Format formatter = new SimpleDateFormat("yyyy-MM-dd");
	    String todayDate = formatter.format(todaystart);
	    String tomDate = formatter.format(todayend);
		Query query = getCurrentSession().createSQLQuery("select count(1) as counts from memt "
				+ " where merchant_aggregator =:aggr_id ")
				.addScalar("counts",StandardBasicTypes.BIG_INTEGER)
				.setParameter("aggr_id", dash.getInstnId());
		List<Object> initiated =  query.list();
		ArrayList<DashboardHeadDTO> dash_header = new ArrayList<DashboardHeadDTO>(); 
		DashboardHeadDTO field = new DashboardHeadDTO();
		if(initiated.size()>0){
			try{
				for(Object row : initiated) {
					field.setNumber((BigInteger) row);
				}
				
			}catch(Exception e){
				e.printStackTrace();
			}
		}
		field.setTitle("NUMBER OF\nMERCHANT");
		field.setId("merchant_count");
		field.setDay("TILL NOW");
		if(field != null){
			dash_header.add(field);
		}
		Query query1 = getCurrentSession().createSQLQuery(
				"select count(1) as count1, nvl(sum(total),0) as total1 from PAYMENT_SESSION_HISTORY_TABLE where"
				+ " created_at >= TO_DATE('"+todayDate+"','YYYY-MM-DD')"
				+ " and created_at < TO_DATE('"+tomDate+"','YYYY-MM-DD') "
				+ " and payee_instn_id in (select merchant_id from "
				+ " memt where merchant_aggregator =:aggr_id ) and sub_status in ('C')")
				.addScalar("count1",StandardBasicTypes.BIG_INTEGER)
				.addScalar("total1", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("aggr_id", dash.getInstnId());
		List<Object[]> success =  query1.list();
		for(Object[] row : success) {
			BigInteger number = (BigInteger) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(number + " - " + sum);
			DashboardHeadDTO succ = new DashboardHeadDTO();
			succ.setAmount(sum);
			succ.setNumber(number);
			succ.setId("paid");
			succ.setDay("TODAY");
			succ.setTitle("PAYMENT SUCCESSFUL");
			dash_header.add(succ);
		}
		Query query3 = getCurrentSession().createSQLQuery(
				" select last_payout_date as date1, nvl(last_payout_amt,0) as amt from MERCHANT_MASTER_TABLE "
				+ " where merchant_aggregator =:merchId")
				.addScalar("date1",StandardBasicTypes.DATE)
				.addScalar("amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("merchId", dash.getInstnId());
		List<Object[]> payout = query3.list();
		DashboardHeadDTO pay = new DashboardHeadDTO();
		BigDecimal sum = new BigDecimal(0);
		for(Object[] row : payout) {
			Date date = (Date) row[0];
			sum.add((BigDecimal) row[1]);
			log.info(date + " - " + sum);
		}
		pay.setAmount(sum);
		pay.setNumber(null);
		pay.setId("done");
		pay.setDay("LAST DAY");
		pay.setTitle("PAYOUT AMOUNT");
		dash_header.add(pay);
		/*
		DashboardHeadDTO comm = new DashboardHeadDTO();
		comm.setId("commission");
		comm.setDay("TODAY");
		comm.setTitle("COMMISSION \n\n");
		comm.setAmount(new BigDecimal(0));
		comm.setNumber(null);
		dash_header.add(comm);
		*/
		dash.setOverviewHead(dash_header);
	}
	public void fetchSubsidyMerchantDashboard (DashOverviewDTO dash) throws PortalException{
		java.util.Date Date = new java.util.Date();
		java.util.Date todaystart = new java.util.Date();
		java.util.Date todayend = new java.util.Date();
		Calendar cal = Calendar.getInstance();
	    cal.setTime(Date);
	    cal.set(Calendar.HOUR_OF_DAY, 0);  
        cal.set(Calendar.MINUTE, 0);  
        cal.set(Calendar.SECOND, 0); 
        cal.set(Calendar.MILLISECOND, 0);  
        todaystart = cal.getTime();
	   cal.add(Calendar.DATE, 1); 
        todayend = cal.getTime();
	    Format formatter = new SimpleDateFormat("yyyy-MM-dd");
	    String todayDate = formatter.format(todaystart);
	    String tomDate = formatter.format(todayend);
	    ArrayList<DashboardHeadDTO> dashHdr = new ArrayList<DashboardHeadDTO>();
		dash.setOverviewHead(dashHdr);
		
		Query query1 = getCurrentSession().createSQLQuery(
				"select count(1) as count1, nvl(sum(total),0) as total1 from PAYMENT_SESSION_HISTORY_TABLE where"
				+ " created_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD')"
				+ " and created_date < TO_DATE('"+tomDate+"','YYYY-MM-DD') "
				+ "and payee_instn_id = :payee_id and sub_status in ('C','R','V')")
				.addScalar("count1",StandardBasicTypes.BIG_INTEGER)
				.addScalar("total1", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("payee_id", dash.getInstnId());
		List<Object[]> success =  query1.list();
		for(Object[] row : success) {
			BigInteger number = (BigInteger) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(number + " - " + sum);
			DashboardHeadDTO succ = new DashboardHeadDTO();
			succ.setAmount(sum);
			succ.setNumber(number);
			succ.setId("paid");
			succ.setDay("TODAY");
			succ.setTitle("SUCCESSFUL PAYMENT");
			dash.getOverviewHead().add(succ);
		}
		
		Query query4 = getCurrentSession().createSQLQuery(
				"select count(1) as count1, nvl(sum(total),0) as total1 from PAYMENT_SESSION_HISTORY_TABLE where"
				+ " created_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD')"
				+ " and created_date < TO_DATE('"+tomDate+"','YYYY-MM-DD') "
				+ "and payee_instn_id = :payee_id and sub_status in ('E')")
				.addScalar("count1",StandardBasicTypes.BIG_INTEGER)
				.addScalar("total1", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("payee_id", dash.getInstnId());
		List<Object[]> reversal =  query4.list();
		for(Object[] row : reversal) {
			BigInteger number = (BigInteger) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(number + " - " + sum);
			DashboardHeadDTO succ = new DashboardHeadDTO();
			succ.setAmount(sum);
			succ.setNumber(number);
			succ.setId("reversed");
			succ.setDay("TODAY");
			succ.setTitle("SUCCESSFUL REFUNDS");
			dash.getOverviewHead().add(succ);
		}		
		Query query3 = getCurrentSession().createSQLQuery(
				"select last_payout_date as date1, nvl(last_payout_amt,0) as amt from MERCHANT_MASTER_TABLE"
				+ " where MERCHANT_ID = :merchId")
				.addScalar("date1",StandardBasicTypes.DATE)
				.addScalar("amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("merchId", dash.getInstnId());
		List<Object[]> payout = query3.list();
		for(Object[] row : payout) {
			Date date = (Date) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(date + " - " + sum);
			DashboardHeadDTO pay = new DashboardHeadDTO();
			pay.setAmount(sum);
			pay.setNumber(null);
			pay.setId("done");
			pay.setDay("LAST DAY");
			pay.setTitle("PAYOUT AMOUNT");
			dash.getOverviewHead().add(pay);
		}
		return;
	}

	public void fetchInvoiceSellerFinanceDashboard (DashOverviewDTO dash) throws PortalException {
		java.util.Date Date = new java.util.Date();
		java.util.Date todaystart = new java.util.Date();
		java.util.Date todayend = new java.util.Date();
		java.util.Date weekStart = new java.util.Date();
		java.util.Date weekEnd = new java.util.Date();
		Calendar cal = Calendar.getInstance();
	    cal.setTime(Date);
	    cal.set(Calendar.HOUR_OF_DAY, 0);  
        cal.set(Calendar.MINUTE, 0);  
        cal.set(Calendar.SECOND, 0); 
        cal.set(Calendar.MILLISECOND, 0);  
        todaystart = cal.getTime();
        cal.add(Calendar.DATE, 1); 
        todayend = cal.getTime();
        weekStart = CommonUtil.getWeekStart(todaystart);
        weekEnd = CommonUtil.getWeekEnd(todaystart);
	    Format formatter = new SimpleDateFormat("yyyy-MM-dd");
	    String todayDate = formatter.format(todaystart);
	    String tomDate = formatter.format(todayend);
	    String weekStartDate = formatter.format(weekStart);
	    String weekEndDate = formatter.format(weekEnd);
		ArrayList<DashboardHeadDTO> dashHdr = new ArrayList<DashboardHeadDTO>();
		dash.setOverviewHead(dashHdr);
		log.info("start date "+todayDate+"end date "+tomDate);
		log.debug("Payments made today dashboard data fetching");
		String[] PMTstatusStrArr = InvoiceConstants.PYMT_MADE_TODAY_INSTR_STATUSES.split(Pattern.quote(","));
		Query query = getCurrentSession().createSQLQuery("select nvl(sum(ipi.orig_instr_amt),0) as instr_amt "
				+ "from inv_ipi ipi where ipi.seller_party_id in ( select pym.party_id "
				+ "from inv_prtym pym where pym.party_instn_id =:instn_id) and "
				+ "ipi.created_at >= TO_DATE('"+todayDate+"','YYYY-MM-DD') and "
				+ "ipi.created_at < TO_DATE('"+tomDate+"','YYYY-MM-DD') and "
				+ "ipi.status_flg in (:ipi.status_flg)")
				.addScalar("instr_amt",StandardBasicTypes.BIG_DECIMAL)
				.setParameter("instn_id", dash.getInstnId())
				.setParameterList("ipi.status_flg", PMTstatusStrArr);
		DashboardHeadDTO PMTDashData = new DashboardHeadDTO();
		List<Object> TodayPayments = query.list();
		for(Object row : TodayPayments) {
			PMTDashData.setAmount((BigDecimal) row);
			PMTDashData.setTitle("PAYMENTS MADE");
			PMTDashData.setId("instr_amt");
			PMTDashData.setDay("Today");
			dash.getOverviewHead().add(PMTDashData);
		}
		log.debug("Payments made today dashboard data fetching completed");
		
		log.debug("Payments due today dashboard data fetching");
		String[] statusStrArr = InvoiceListImpl.UNPAID_STATUSES.split(Pattern.quote(","));
		Query query2 = getCurrentSession().createSQLQuery("select nvl(sum(pend_amt),0) as pending_amt, nvl(sum(instr_amt),0) as instr_amt "
				+ "from ( "
				+ "select max(nvl(inv.pending_amt,0)) as pend_amt, sum(nvl(ini.instr_amt,0)) as instr_amt "
				+ "from inv_inv inv "
				+ "left outer join inv_ini ini " 
				+ "on inv.inv_reference = ini.inv_reference "
				+ "and ini.instr_date <= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and ini.status_flg = :ini.status_flg "
				+ "where inv.seller_party_id in (select pym.party_id "
				+ "from inv_prtym pym where pym.party_instn_id =:instn_id) "
				+ "and inv.status_flg in (:inv.status_flg) "
				+ "and inv.due_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and inv.due_date < TO_DATE('"+tomDate+"','YYYY-MM-DD') "
				+ "group by inv.inv_reference)")
				.addScalar("pending_amt", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("instr_amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("instn_id", dash.getInstnId())
				.setParameter("ini.status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE)
				.setParameterList("inv.status_flg", statusStrArr);
	
		DashboardHeadDTO PDTDashData = new DashboardHeadDTO();
		List<Object[]> PaymentsDueToday = query2.list();
		for(Object[] row : PaymentsDueToday) {
				BigDecimal pendSum = (BigDecimal) row[0];
				BigDecimal schedSum = (BigDecimal) row[1];
				BigDecimal dueSum = pendSum.subtract(schedSum) ;
				PDTDashData.setAmount(dueSum);
				PDTDashData.setTitle("PAYMENTS DUE");
				PDTDashData.setId("dueToday");
				PDTDashData.setDay("Today");
				dash.getOverviewHead().add(PDTDashData);
			}
		log.debug("Payments due today dashboard data fetching completed");
		
		log.debug("Payments due this week dashboard data fetching");
		Query query3 = getCurrentSession().createSQLQuery("select nvl(sum(pend_amt),0) as pending_amt, nvl(sum(instr_amt),0) as instr_amt "
				+ "from ( "
				+ "select max(nvl(inv.pending_amt,0)) as pend_amt, sum(nvl(ini.instr_amt,0)) as instr_amt "
				+ "from inv_inv inv "
				+ "left outer join inv_ini ini "
				+ "on inv.inv_reference = ini.inv_reference "
				+ "and ini.instr_date <= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and ini.status_flg = :ini.status_flg "
				+ "where inv.seller_party_id in (select pym.party_id "
				+ "from inv_prtym pym where pym.party_instn_id =:instn_id) "
				+ "and inv.status_flg in (:inv.status_flg) "
				+ "and inv.due_date <= TO_DATE('"+weekEndDate+"','YYYY-MM-DD') "
				+ "and inv.due_date >= TO_DATE('"+weekStartDate+"','YYYY-MM-DD') "
				+ "group by inv.inv_reference)")
				.addScalar("pending_amt", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("instr_amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("instn_id", dash.getInstnId())
				.setParameter("ini.status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE)
				.setParameterList("inv.status_flg", statusStrArr);
	
		DashboardHeadDTO PDTWDashData = new DashboardHeadDTO();
		List<Object[]> PaymentsDueWeek = query3.list();
		for(Object[] row : PaymentsDueWeek) {
				BigDecimal pendSum = (BigDecimal) row[0];
				BigDecimal schedSum = (BigDecimal) row[1];	
				BigDecimal dueSum = pendSum.subtract(schedSum) ;
				PDTWDashData.setAmount(dueSum);
				PDTWDashData.setTitle("PAYMENTS DUE");
				PDTWDashData.setId("dueWeek");
				PDTWDashData.setDay("This Week");
				dash.getOverviewHead().add(PDTWDashData);
			}
		log.debug("Payments due this week dashboard data fetching completed");
		
		log.debug("Payments scheduled till today dashboard data fetching");
		Query query4 = getCurrentSession().createSQLQuery("select nvl(sum(inih.total_instr_amt),0) as total_instr_amt "
				+ "from inv_inih inih where inih.instr_date <= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and inih.seller_party_id in (select pym.party_id "
				+ "from inv_prtym pym where pym.party_instn_id =:instn_id) "
				+ "and inih.status_flg = :status_flg")
				.addScalar("total_instr_amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("instn_id", dash.getInstnId())
				.setParameter("status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE);
	
		DashboardHeadDTO PSTTDashData = new DashboardHeadDTO();
		List<Object> PaySchedToday = query4.list();
		for(Object row : PaySchedToday) {
				BigDecimal  instrSum= (BigDecimal) row;
				PSTTDashData.setAmount(instrSum);
				PSTTDashData.setTitle("PAYMENTS SCHEDULED");
				PSTTDashData.setId("PaySchedTillToday");
				PSTTDashData.setDay("Till Date");
				dash.getOverviewHead().add(PSTTDashData);
			}
		log.debug("Payments scheduled till today dashboard data fetching completed");
	}
	
	public void fetchInvoiceSellerAgentDashboard (DashOverviewDTO dash) throws PortalException {
		java.util.Date Date = new java.util.Date();
		java.util.Date todaystart = new java.util.Date();
		java.util.Date todayend = new java.util.Date();
		java.util.Date weekStart = new java.util.Date();
		java.util.Date weekEnd = new java.util.Date();
		Calendar cal = Calendar.getInstance();
	    cal.setTime(Date);
	    cal.set(Calendar.HOUR_OF_DAY, 0);  
        cal.set(Calendar.MINUTE, 0);  
        cal.set(Calendar.SECOND, 0); 
        cal.set(Calendar.MILLISECOND, 0);  
        todaystart = cal.getTime();
	   cal.add(Calendar.DATE, 1); 
        todayend = cal.getTime();
        weekStart = CommonUtil.getWeekStart(todaystart);
        weekEnd = CommonUtil.getWeekEnd(todaystart);
	    Format formatter = new SimpleDateFormat("yyyy-MM-dd");
	    String todayDate = formatter.format(todaystart);
	    String tomDate = formatter.format(todayend);
	    String weekStartDate = formatter.format(weekStart);
	    String weekEndDate = formatter.format(weekEnd);
		ArrayList<DashboardHeadDTO> dashHdr = new ArrayList<DashboardHeadDTO>();
		dash.setOverviewHead(dashHdr);
		log.info("start date "+todayDate+"end date "+tomDate);
		log.debug("Payments made today dashboard data fetching");
		String agent_id = dash.getInstnId()+Constants.HYPHEN+dash.getUserId();
		log.info("agent_id "+agent_id);
		String[] PMTstatusStrArr = InvoiceConstants.PYMT_MADE_TODAY_INSTR_STATUSES.split(Pattern.quote(","));
		Query query = getCurrentSession().createSQLQuery("select nvl(sum(ipi.orig_instr_amt),0) as instr_amt "
				+ "from inv_ipi ipi where ipi.buyer_party_id in (select eat.to_entity_id from eat "
				+ "where eat.from_entity_id =:eat.user_id and eat.from_instn_id =:eat.instn_id) "
				+ "and ipi.agent_id =:ipi.agent_id "
				+ "and ipi.created_at >= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and ipi.created_at < TO_DATE('"+tomDate+"','YYYY-MM-DD') "
				+ "and ipi.status_flg in (:ipi.status_flg)")
				.addScalar("instr_amt",StandardBasicTypes.BIG_DECIMAL)
				.setParameter("eat.instn_id", dash.getInstnId())
				.setParameter("eat.user_id", dash.getUserId())
				.setParameter("ipi.agent_id", agent_id)
				.setParameterList("ipi.status_flg", PMTstatusStrArr);
		DashboardHeadDTO PMTDashData = new DashboardHeadDTO();
		List<Object> TodayPayments = query.list();
		for(Object row : TodayPayments) {
			PMTDashData.setAmount((BigDecimal) row);
			PMTDashData.setTitle("PAYMENTS RECEIVED");
			PMTDashData.setId("instr_amt");
			PMTDashData.setDay("Today");
			dash.getOverviewHead().add(PMTDashData);
		}
		log.debug("Payments made today dashboard data fetching completed");
		
		log.debug("Payments due today dashboard data fetching");
		String[] statusStrArr = InvoiceListImpl.UNPAID_STATUSES.split(Pattern.quote(","));
		Query query2 = getCurrentSession().createSQLQuery("select nvl(sum(pend_amt),0) as pending_amt, nvl(sum(instr_amt),0) as instr_amt "
				+ "from ( "
				+ "select max(nvl(inv.pending_amt,0)) as pend_amt, sum(nvl(ini.instr_amt,0)) as instr_amt "
				+ "from inv_inv inv "
				+ "left outer join inv_ini ini "
				+ "on inv.inv_reference = ini.inv_reference "
				+ "and ini.instr_date <= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and ini.status_flg = :ini.status_flg "
				+ "where inv.buyer_party_id in (select eat.to_entity_id from eat where "
				+ "eat.from_entity_id =:eat.user_id and eat.from_instn_id =:eat.instn_id) "
				+ "and inv.status_flg in (:inv.status_flg) "
				+ "and inv.due_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and inv.due_date < TO_DATE('"+tomDate+"','YYYY-MM-DD') "
				+ "group by inv.inv_reference)")
				.addScalar("pending_amt", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("instr_amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("eat.user_id", dash.getUserId())
				.setParameter("eat.instn_id", dash.getInstnId())
				.setParameter("ini.status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE)
				.setParameterList("inv.status_flg", statusStrArr);
	
		DashboardHeadDTO duePay = new DashboardHeadDTO();
		List<Object[]> PaymentsDueToday = query2.list();
		for(Object[] row : PaymentsDueToday) {
				BigDecimal pendSum = (BigDecimal) row[0];
				BigDecimal schedSum = (BigDecimal) row[1];
				log.info("entering dashboard details -"+ pendSum +"2 "+schedSum);	
				BigDecimal dueSum = pendSum.subtract(schedSum) ;
				duePay.setAmount(dueSum);
				duePay.setTitle("PAYMENTS DUE");
				duePay.setId("dueToday");
				duePay.setDay("Today");
				dash.getOverviewHead().add(duePay);
			}
		log.debug("Payments due today dashboard data fetching completed");
		
		log.debug("Payments due this week dashboard data fetching");
		Query query3 = getCurrentSession().createSQLQuery("select nvl(sum(pend_amt),0) as pending_amt, nvl(sum(instr_amt),0) as instr_amt "
				+ "from ( "
				+ "select max(nvl(inv.pending_amt,0)) as pend_amt, sum(nvl(ini.instr_amt,0)) as instr_amt "
				+ "from inv_inv inv "
				+ "left outer join inv_ini ini "
				+ "on inv.inv_reference = ini.inv_reference "
				+ "and ini.instr_date <= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and ini.status_flg = :ini.status_flg "
				+ "where inv.buyer_party_id in (select eat.to_entity_id from eat "
				+ "where eat.from_entity_id =:eat.user_id and eat.from_instn_id =:eat.instn_id) "
				+ "and inv.status_flg in (:inv.status_flg) "
				+ "and inv.due_date <= TO_DATE('"+weekEndDate+"','YYYY-MM-DD') "
				+ "and inv.due_date >= TO_DATE('"+weekStartDate+"','YYYY-MM-DD') "
				+ "group by inv.inv_reference)")
				.addScalar("pending_amt", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("instr_amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("eat.user_id", dash.getUserId())
				.setParameter("eat.instn_id", dash.getInstnId())
				.setParameter("ini.status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE)
				.setParameterList("inv.status_flg", statusStrArr);
	
		DashboardHeadDTO dueWeekPay = new DashboardHeadDTO();
		List<Object[]> PaymentsDueWeek = query3.list();
		for(Object[] row : PaymentsDueWeek) {
				BigDecimal pendSum = (BigDecimal) row[0];
				BigDecimal schedSum = (BigDecimal) row[1];
				BigDecimal dueSum = pendSum.subtract(schedSum) ;
				dueWeekPay.setAmount(dueSum);
				dueWeekPay.setTitle("PAYMENTS DUE");
				dueWeekPay.setId("dueWeek");
				dueWeekPay.setDay("This Week");
				dash.getOverviewHead().add(dueWeekPay);
			}
		log.debug("Payments due this week dashboard data fetching completed");
		
		log.debug("Payments scheduled till today dashboard data fetching");
		Query query4 = getCurrentSession().createSQLQuery("select nvl(sum(total_instr_amt),0) as total_instr_amt "
				+ "from inv_inih where instr_date <= TO_DATE('"+todayDate+"','YYYY-MM-DD') and status_flg = :status_flg "
				+ "and buyer_party_id in (select to_entity_id from EAT "
				+ "where from_entity_id =:user_id and from_instn_id =:instn_id)")
				.addScalar("total_instr_amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("user_id", dash.getUserId())
				.setParameter("instn_id", dash.getInstnId())
				.setParameter("status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE);
	
		DashboardHeadDTO PSTTDashData = new DashboardHeadDTO();
		List<Object> PaySchedToday = query4.list();
		for(Object row : PaySchedToday) {
				BigDecimal  instrSum= (BigDecimal) row;
				PSTTDashData.setAmount(instrSum);
				PSTTDashData.setTitle("PAYMENTS SCHEDULED");
				PSTTDashData.setId("PaySchedTillToday");
				PSTTDashData.setDay("Till Date");
				dash.getOverviewHead().add(PSTTDashData);
			}
		log.debug("Payments scheduled till today dashboard data fetching completed");
	}
	
	public void fetchInvoiceBuyerOperatorDashboard (DashOverviewDTO dash) throws PortalException {
		java.util.Date Date = new java.util.Date();
		java.util.Date todaystart = new java.util.Date();
		java.util.Date todayend = new java.util.Date();
		java.util.Date weekStart = new java.util.Date();
		java.util.Date weekEnd = new java.util.Date();
		Calendar cal = Calendar.getInstance();
	    cal.setTime(Date);
	    cal.set(Calendar.HOUR_OF_DAY, 0);  
        cal.set(Calendar.MINUTE, 0);  
        cal.set(Calendar.SECOND, 0); 
        cal.set(Calendar.MILLISECOND, 0);  
        todaystart = cal.getTime();
	    cal.add(Calendar.DATE, 1); 
        todayend = cal.getTime();
        weekStart = CommonUtil.getWeekStart(todaystart);
        weekEnd = CommonUtil.getWeekEnd(todaystart);
	    Format formatter = new SimpleDateFormat("yyyy-MM-dd");
	    String todayDate = formatter.format(todaystart);
	    String tomDate = formatter.format(todayend);
	    String weekStartDate = formatter.format(weekStart);
	    String weekEndDate = formatter.format(weekEnd);
		ArrayList<DashboardHeadDTO> dashHdr = new ArrayList<DashboardHeadDTO>();
		dash.setOverviewHead(dashHdr);
		log.info("start date "+todayDate+"tommorow date "+tomDate);
		log.debug("Payments made today dashboard data fetching");
		String[] PMTstatusStrArr = InvoiceConstants.BUYER_OPR_PYMT_MADE_TODAY_INSTR_STATUSES.split(Pattern.quote(","));
		Query query = getCurrentSession().createSQLQuery("select nvl(sum(ipi.orig_instr_amt),0) as instr_amt "
				+ "from inv_ipi ipi where ipi.buyer_party_id in ( select pym.party_id "
				+ "from inv_prtym pym where pym.party_instn_id =:instn_id) and "
				+ "ipi.created_at >= TO_DATE('"+todayDate+"','YYYY-MM-DD') and "
				+ "ipi.created_at < TO_DATE('"+tomDate+"','YYYY-MM-DD') and "
				+ "ipi.status_flg in (:ipi.status_flg) ")
				.addScalar("instr_amt",StandardBasicTypes.BIG_DECIMAL)
				.setParameter("instn_id", dash.getInstnId())
				.setParameterList("ipi.status_flg", PMTstatusStrArr);
		DashboardHeadDTO PMTDashData = new DashboardHeadDTO();
		List<Object> TodayPayments = query.list();
		for(Object row : TodayPayments) {
			PMTDashData.setAmount((BigDecimal) row);
			PMTDashData.setTitle("PAYMENTS MADE");
			PMTDashData.setId("instr_amt");
			PMTDashData.setDay("Today");
			dash.getOverviewHead().add(PMTDashData);
		}
		log.debug("Payments made today dashboard data fetching completed");
		
		log.debug("Payments Pending Approval dashboard data fetching");
		String[] PPAstatusStrArr = InvoiceConstants.PYMT_PND_APPROVAL_INSTR_STATUSES.split(Pattern.quote(","));
		Query query2 = getCurrentSession().createSQLQuery("select nvl(sum(ipi.orig_instr_amt),0) as instr_amt "
				+ "from inv_ipi ipi where ipi.buyer_party_id in ( select pym.party_id "
				+ "from inv_prtym pym where pym.party_instn_id =:instn_id) and "
				+ "ipi.created_at >= TO_DATE('"+todayDate+"','YYYY-MM-DD') and "
				+ "ipi.created_at < TO_DATE('"+tomDate+"','YYYY-MM-DD') and "
				+ "ipi.status_flg in (:ipi.status_flg) ")
				.addScalar("instr_amt",StandardBasicTypes.BIG_DECIMAL)
				.setParameter("instn_id", dash.getInstnId())
				.setParameterList("ipi.status_flg", PPAstatusStrArr);
		DashboardHeadDTO PPADashData = new DashboardHeadDTO();
		List<Object> TodayPndPayments = query2.list();
		for(Object row : TodayPndPayments) {
			PPADashData.setAmount((BigDecimal) row);
			PPADashData.setTitle("PAYMENTS PENDING APPROVAL");
			PPADashData.setId("instr_amt");
			PPADashData.setDay("Today");
			dash.getOverviewHead().add(PPADashData);
		}
		log.debug("Payments Pending Approval dashboard data fetching completed");
		
		log.debug("Payments due today dashboard data fetching");
		String[] statusStrArr = InvoiceListImpl.UNPAID_STATUSES.split(Pattern.quote(","));
		Query query3 = getCurrentSession().createSQLQuery("select nvl(sum(pend_amt),0) as pending_amt, nvl(sum(instr_amt),0) as instr_amt "
				+ "from ( "
				+ "select max(nvl(inv.pending_amt,0)) as pend_amt, sum(nvl(ini.instr_amt,0)) as instr_amt "
				+ "from inv_inv inv "
				+ "left outer join inv_ini ini "
				+ "on inv.inv_reference = ini.inv_reference "
				+ "and ini.instr_date <= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and ini.status_flg = :ini.status_flg "
				+ "where inv.buyer_party_id in (select pym.party_id "
				+ "from inv_prtym pym where pym.party_instn_id =:instn_id) "
				+ "and inv.status_flg in (:inv.status_flg) "
				+ "and inv.due_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and inv.due_date < TO_DATE('"+tomDate+"','YYYY-MM-DD') "
				+ "group by inv.inv_reference)")
				.addScalar("pending_amt", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("instr_amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("instn_id", dash.getInstnId())
				.setParameter("ini.status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE)
				.setParameterList("inv.status_flg", statusStrArr);
	
		DashboardHeadDTO PDTDashData = new DashboardHeadDTO();
		List<Object[]> PaymentsDueToday = query3.list();
		for(Object[] row : PaymentsDueToday) {
				BigDecimal pendSum = (BigDecimal) row[0];
				BigDecimal schedSum = (BigDecimal) row[1];
				BigDecimal dueSum = pendSum.subtract(schedSum) ;
				PDTDashData.setAmount(dueSum);
				PDTDashData.setTitle("PAYMENTS DUE");
				PDTDashData.setId("dueToday");
				PDTDashData.setDay("Today");
				dash.getOverviewHead().add(PDTDashData);
			}
		log.debug("Payments due today dashboard data fetching completed");
		
		log.debug("Payments due this week dashboard data fetching");
		Query query4 = getCurrentSession().createSQLQuery("select nvl(sum(pend_amt),0) as pending_amt, nvl(sum(instr_amt),0) as instr_amt "
				+ "from ( "
				+ "select max(nvl(inv.pending_amt,0)) as pend_amt, sum(nvl(ini.instr_amt,0)) as instr_amt "
				+ "from inv_inv inv "
				+ "left outer join inv_ini ini "
				+ "on inv.inv_reference = ini.inv_reference "
				+ "and ini.instr_date <= TO_DATE('"+todayDate+"','YYYY-MM-DD') "
				+ "and ini.status_flg = :ini.status_flg "
				+ "where inv.buyer_party_id in (select pym.party_id "
				+ "from inv_prtym pym where pym.party_instn_id =:instn_id) "
				+ "and inv.status_flg in (:inv.status_flg) "
				+ "and inv.due_date <= TO_DATE('"+weekEndDate+"','YYYY-MM-DD') "
				+ "and inv.due_date >= TO_DATE('"+weekStartDate+"','YYYY-MM-DD') "
				+ "group by inv.inv_reference)")
				.addScalar("pending_amt", StandardBasicTypes.BIG_DECIMAL)
				.addScalar("instr_amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("instn_id", dash.getInstnId())
				.setParameter("ini.status_flg", InvoiceConstants.INV_INSTR_STATUS_INITIATED_CODE)
				.setParameterList("inv.status_flg", statusStrArr);
	
		DashboardHeadDTO PDTWDashData = new DashboardHeadDTO();
		List<Object[]> PaymentsDueWeek = query4.list();
		for(Object[] row : PaymentsDueWeek) {
				BigDecimal pendSum = (BigDecimal) row[0];
				BigDecimal schedSum = (BigDecimal) row[1];	
				BigDecimal dueSum = pendSum.subtract(schedSum) ;
				PDTWDashData.setAmount(dueSum);
				PDTWDashData.setTitle("PAYMENTS DUE");
				PDTWDashData.setId("dueWeek");
				PDTWDashData.setDay("This Week");
				dash.getOverviewHead().add(PDTWDashData);
			}
		log.debug("Payments due this week dashboard data fetching complered");
		
	}
	
	public void fetchDashboardHdr(DashOverviewDTO dash) throws PortalException{
		if(dash.getInstn_class() != null && !dash.getInstn_class().trim().isEmpty() ){
			Uaut_Table uaut = getUserDetailsOnUserIdForMerch(dash.getUserId(),dash.getInstnId());
			if(dash.getInstn_class().equals(Constants.ACCOUNTS_PAYABLE_MERCHANT )){
				fetchAccsPayableMerchDashData(dash);
				return;
			}/*else if(dash.getInstn_class().equals(Constants.SUBSIDY_AGGR_INSTN_CLASS) &&
					dash.getU_role().equals(Constants.CONSUMER_ROLE)){
				fetchBiharAggrMerchDash(dash);
				return;
			}else if(dash.getInstn_class().equals(Constants.SUBSIDY_AGGR_INSTN_CLASS)){
				fetchBiharAggrSuprMerchDash(dash);
				return;
			}*/else if(dash.getInstn_class().contains("A")){
				fetchAggrDashHdr(dash);
				return;
			}else if(dash.getInstn_class().equals(Constants.SUBSIDY_MERCHANT_INSTN_CLASS)){
				fetchSubsidyMerchantDashboard(dash);
				return;
			} else if(dash.getInstn_class().equals(InvoiceConstants.SELLER_INSTN_CLASS )){
				log.info("seller login with role : "+uaut.getUdf_role());
				if(uaut.getRoles().equals(Constants.SUPERVISIOR_ROLE)) {
					log.info("seller finance login");
					fetchInvoiceSellerFinanceDashboard(dash);
					return;
				} else if(uaut.getRoles().equals(Constants.OPERATOR_ROLE)) {
					log.info("seller agent or operator login");
					fetchInvoiceSellerAgentDashboard(dash);
					return;
				}	
			} else if(dash.getInstn_class().equals(InvoiceConstants.SELLERS_BUYER_INSTN_CLASS )){
				log.info("Buyer login with role : "+uaut.getUdf_role());
				if(uaut.getRoles().equals(Constants.OPERATOR_ROLE)) {
					log.info("Buyer operator login");
					fetchInvoiceBuyerOperatorDashboard(dash);
					return;
				}
			}
			else {
				fetchMerchantDashboardData(dash);
				return;
			}
		}
		/*java.util.Date Date = new java.util.Date();
		java.util.Date todaystart = new java.util.Date();
		java.util.Date todayend = new java.util.Date();
		Calendar cal = Calendar.getInstance();
	    cal.setTime(Date);
	    cal.set(Calendar.HOUR_OF_DAY, 0);  
        cal.set(Calendar.MINUTE, 0);  
        cal.set(Calendar.SECOND, 0); 
        cal.set(Calendar.MILLISECOND, 0);  
        todaystart = cal.getTime();
	   cal.add(Calendar.DATE, 1); 
        todayend = cal.getTime();
	    Format formatter = new SimpleDateFormat("yyyy-MM-dd");
	    String todayDate = formatter.format(todaystart);
	    String tomDate = formatter.format(todayend);

		ArrayList<DashboardHeadDTO> dashHdr = new ArrayList<DashboardHeadDTO>();
		dash.setOverviewHead(dashHdr);
		
		Query query = getCurrentSession().createSQLQuery("select count(1) as counts , nvl(sum(total),0) "
				+ "as totals from psn where"
				+ " session_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD HH24:MI:SS') "
				+ "and session_date < TO_DATE('"+tomDate+"','YYYY-MM-DD HH24:MI:SS') "
				+ "and payee_instn_id = :payee_id union all select count(1) as counts, nvl(sum(total),0) "
				+ "as totals from psnh where "
				+ "session_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD HH24:MI:SS') "
				+ "and session_date < TO_DATE('"+tomDate+"','YYYY-MM-DD HH24:MI:SS')"
				+ " and payee_instn_id = :payee_id and sub_status not in ('E','L')")
				.addScalar("counts",StandardBasicTypes.BIG_INTEGER)
				.addScalar("totals", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("payee_id", dash.getInstnId());
		
		long i=0;
		BigInteger tot_numbers = BigInteger.valueOf(i); 
		BigDecimal tot_sum =BigDecimal.valueOf(i);
        int count=0;
		List<Object[]> initiated =  query.list();
		for(Object[] row : initiated) {
			BigInteger number = (BigInteger) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(number + " - " + sum);
			tot_numbers = tot_numbers.add(number);
			tot_sum =tot_sum.add(sum);
			count++;
		}
		if(count>0){
			DashboardHeadDTO ini = new DashboardHeadDTO();
			ini.setAmount(tot_sum);
			ini.setNumber(tot_numbers);
			ini.setId("raised");
			ini.setDay("TODAY");
			ini.setTitle("INVOICES RAISED");
			dash.getOverviewHead().add(ini);
		}
		Query query1 = getCurrentSession().createSQLQuery(
				"select count(1) as count1, nvl(sum(total),0) as total1 from PAYMENT_SESSION_HISTORY_TABLE where"
				+ " created_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD')"
				+ " and created_date < TO_DATE('"+tomDate+"','YYYY-MM-DD') "
				+ "and payee_instn_id = :payee_id and sub_status in ('C')")
				.addScalar("count1",StandardBasicTypes.BIG_INTEGER)
				.addScalar("total1", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("payee_id", dash.getInstnId());
		List<Object[]> success =  query1.list();
		for(Object[] row : success) {
			BigInteger number = (BigInteger) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(number + " - " + sum);
			DashboardHeadDTO succ = new DashboardHeadDTO();
			succ.setAmount(sum);
			succ.setNumber(number);
			succ.setId("paid");
			succ.setDay("TODAY");
			succ.setTitle("SUCCESSFUL PAYMENT");
			dash.getOverviewHead().add(succ);
		}
		
		Query query2 = getCurrentSession().createSQLQuery(
				"select count(1) as count1, nvl(sum(total),0) as total1"
				+ " from PAYMENT_SESSION_TABLE where payee_instn_id= :payee_id")
				.addScalar("count1",StandardBasicTypes.BIG_INTEGER)
				.addScalar("total1", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("payee_id", dash.getInstnId());
		List<Object[]> failed = query2.list();
		for(Object[] row : failed) {
			BigInteger number = (BigInteger) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(number + " - " + sum);
			DashboardHeadDTO fail = new DashboardHeadDTO();
			fail.setAmount(sum);
			fail.setNumber(number);
			fail.setId("PENDING");
			fail.setDay("TILL DATE");
			fail.setTitle("PENDING PAYMENTS");
			dash.getOverviewHead().add(fail);
		}
		Query query4 = getCurrentSession().createSQLQuery(
				"select count(1) as count1, nvl(sum(total),0) as total1 from PAYMENT_SESSION_HISTORY_TABLE where"
				+ " created_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD')"
				+ " and created_date < TO_DATE('"+tomDate+"','YYYY-MM-DD') "
				+ "and payee_instn_id = :payee_id and sub_status in ('E')")
				.addScalar("count1",StandardBasicTypes.BIG_INTEGER)
				.addScalar("total1", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("payee_id", dash.getInstnId());
		List<Object[]> reversal =  query4.list();
		for(Object[] row : reversal) {
			BigInteger number = (BigInteger) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(number + " - " + sum);
			DashboardHeadDTO succ = new DashboardHeadDTO();
			succ.setAmount(sum);
			succ.setNumber(number);
			succ.setId("reversed");
			succ.setDay("TODAY");
			succ.setTitle("SUCCESSFUL REFUNDS");
			dash.getOverviewHead().add(succ);
		}		
		Query query3 = getCurrentSession().createSQLQuery(
				"select last_payout_date as date1, nvl(last_payout_amt,0) as amt from MERCHANT_MASTER_TABLE"
				+ " where MERCHANT_ID = :merchId")
				.addScalar("date1",StandardBasicTypes.DATE)
				.addScalar("amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("merchId", dash.getInstnId());
		List<Object[]> payout = query3.list();
		for(Object[] row : payout) {
			Date date = (Date) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(date + " - " + sum);
			DashboardHeadDTO pay = new DashboardHeadDTO();
			pay.setAmount(sum);
			pay.setNumber(null);
			pay.setId("done");
			pay.setDay("LAST DAY");
			pay.setTitle("PAYOUT AMOUNT");
			dash.getOverviewHead().add(pay);
		}
		
		*/
	}
	
	private void fetchMerchantDashboardData(DashOverviewDTO dash) {
		
		//TODO merchant Dashboard 
		java.util.Date dbDate          = getDBDate(); 
		SQLQuery query = (SQLQuery) getCurrentSession().createSQLQuery(" select  count(*) as number_of_transaction, "
				+ " sum(case dr_cr_ind when 'C' then pmet.invoice_amt when 'D' "
				+ " then -pmet.invoice_amt end) as total_amount from pmet inner join "
				+ " pyht on pmet.payment_reference = pyht.payment_reference "
				+ " where (pyht.event_id != 'CSHIN' or pyht.event_id is NULL) and  "
				+ " pyht.payment_date = :today and pmet.merchant_id = :instn_id")
				.addScalar("number_of_transaction",StandardBasicTypes.BIG_INTEGER)
				.addScalar("total_amount", StandardBasicTypes.BIG_DECIMAL)
				.setDate("today", new Date(CommonUtil.setDateStart(dbDate).getTime()))
				.setParameter("instn_id", dash.getInstnId());
		Object[] todaysTxns =  (Object[]) query.uniqueResult();
		BigInteger todaysCount = new BigInteger("0");
		BigDecimal todaySum = CommonUtil.initAmount();
		if(todaysTxns!=null) {
			if(todaysTxns[0]!=null) {
				todaysCount = (BigInteger) todaysTxns[0];
			}
			if(todaysTxns[1]!=null) {
				todaySum = (BigDecimal) todaysTxns[1];
			}
			log.debug(" todays txns "+todaysCount+" totalsum "+todaySum);
		}
		DashboardHeadDTO txn_data = new DashboardHeadDTO();
		txn_data.setNumber(todaysCount);
		txn_data.setAmount(todaySum);
		txn_data.setId("MTS3");
		txn_data.setDay("");
		txn_data.setTitle("TODAY");
		dash.getOverviewHead().add(txn_data);
		SQLQuery dwhQuery = (SQLQuery) getCurrentSession3().createSQLQuery("select sum(tran_count) as total_count ,"
				+ " sum(invoice_amt) as total_amount from famp where "
			    + " period_id >= :start_period "
			    + " and period_id <= :end_period "
			    + " and product IN (:prod_ids) "
			    + " and merchant_id = :merch_id")
				.addScalar("total_count",StandardBasicTypes.BIG_INTEGER)
			    .addScalar("total_amount", StandardBasicTypes.BIG_DECIMAL)
			    .setParameter("merch_id", dash.getInstnId())
				.setParameterList("prod_ids", Constants.PG_PRODUCT_ID.split(Pattern.quote(",")));
		//Weeks date
		
		java.util.Date curDate  	   = dbDate;
		Long endPeriodId = CommonUtil.getPeriodId(CommonUtil.getPrevDate(curDate));
		dwhQuery.setParameter("end_period", endPeriodId);
		log.debug("end period id "+endPeriodId);
		curDate          = dbDate;
		Long weekStartPeriodId = CommonUtil.getPeriodId(CommonUtil.getWeekStart(curDate));
		log.debug("week start period id "+weekStartPeriodId);
		curDate          = dbDate;
		Long monthStartPeriodId = CommonUtil.getPeriodId(CommonUtil.getMonthStart(curDate));
		log.debug("month start period id "+monthStartPeriodId);

		

		//Week Data
		dwhQuery.setParameter("start_period", weekStartPeriodId);
		Object[] weekData = (Object[]) dwhQuery.uniqueResult();
		BigInteger weeksCount = todaysCount;
		BigDecimal weeksTodaySum = todaySum;
		if(weekData!=null) {
			if( weekData[0]!=null) {
				BigInteger weeksCountTillYesterday = (BigInteger) weekData[0];
				weeksCount = weeksCount.add(weeksCountTillYesterday);
			}
			if(weekData[1]!=null) {
				BigDecimal weeksTodaySumTillYesterday = (BigDecimal) weekData[1];
				weeksTodaySum = weeksTodaySum.add(weeksTodaySumTillYesterday);
			}
			log.debug(" week txns "+weeksCount+" totalsum "+weeksTodaySum);
			
		}

		DashboardHeadDTO weekDataResp = new DashboardHeadDTO();
		weekDataResp.setNumber(weeksCount);
		weekDataResp.setAmount(weeksTodaySum);
		weekDataResp.setId("MWTD3");
		weekDataResp.setDay("");
		weekDataResp.setTitle("WTD");
		dash.getOverviewHead().add(weekDataResp);
		
		
		//Month Data
		dwhQuery.setParameter("start_period", monthStartPeriodId);
		Object[] monthData = (Object[]) dwhQuery.uniqueResult();
		BigInteger monthCount = todaysCount;
		BigDecimal monthTodaySum = todaySum;
		if(monthData!=null) {
			if(monthData[0] !=null){
				BigInteger monthCountTillYesterday = (BigInteger) monthData[0];
				monthCount = monthCount.add(monthCountTillYesterday);
			}
			if( monthData[1]!=null) {
				BigDecimal monthTodaySumTillYesterday = (BigDecimal) monthData[1];
				monthTodaySum = monthTodaySum.add(monthTodaySumTillYesterday);
			}
			log.debug(" month txns "+monthCount+" totalsum "+monthTodaySum);
			
			
		}

		DashboardHeadDTO monthDataResp = new DashboardHeadDTO();
		monthDataResp.setNumber(monthCount);
		monthDataResp.setAmount(monthTodaySum);
		monthDataResp.setId("MMTD3");
		monthDataResp.setDay("");
		monthDataResp.setTitle("MTD");
		dash.getOverviewHead().add(monthDataResp);
		
		Query query3 = getCurrentSession().createSQLQuery(
				"select last_payout_date as date1, nvl(last_payout_amt,0) as amt from MERCHANT_MASTER_TABLE"
				+ " where MERCHANT_ID = :merchId")
				.addScalar("date1",StandardBasicTypes.DATE)
				.addScalar("amt", StandardBasicTypes.BIG_DECIMAL)
				.setParameter("merchId", dash.getInstnId());
		List<Object[]> payout = query3.list();
		for(Object[] row : payout) {
			Date date = (Date) row[0];
			BigDecimal sum = (BigDecimal) row[1];
			log.info(date + " - " + sum);
			DashboardHeadDTO pay = new DashboardHeadDTO();
			pay.setAmount(sum);
			pay.setNumber(null);
			pay.setId("done");
			pay.setDay("");
			pay.setTitle("LAST PAYOUT");
			dash.getOverviewHead().add(pay);
		}
	}
	public void fetchTransactionHistory(TransactionHistoryDTO trans) throws PortalException{
	java.util.Date Date = new java.util.Date();
	java.util.Date todaystart = new java.util.Date();
	java.util.Date todayend = new java.util.Date();
	Calendar cal = Calendar.getInstance();
    cal.setTime(Date);
    cal.set(Calendar.HOUR_OF_DAY, 0);  
    cal.set(Calendar.MINUTE, 0);  
    cal.set(Calendar.SECOND, 0); 
    cal.set(Calendar.MILLISECOND, 0);  
    todaystart = cal.getTime();
   cal.add(Calendar.DATE, 1); 
    todayend = cal.getTime();
    Format formatter = new SimpleDateFormat("yyyy-MM-dd");
    String todayDate = formatter.format(todaystart);
    String tomDate = formatter.format(todayend);
	ArrayList<TransactionHistoryHeadDTO> transHistory = new ArrayList<TransactionHistoryHeadDTO>();
	trans.setTransactionHistoryHead(transHistory);
	Query query1 = getCurrentSession().createSQLQuery(
			"select count(1) as count1, nvl(sum(total),0) as total1 from PAYMENT_SESSION_HISTORY_TABLE where"
			+ " created_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD')"
			+ "and payee_instn_id = :payeeInstnId and payee_id = :payeeId  and sub_status in ('C','V')")
			.addScalar("count1",StandardBasicTypes.BIG_INTEGER)
			.addScalar("total1", StandardBasicTypes.BIG_DECIMAL)
			.setParameter("payeeInstnId", trans.getInstnId())
			.setParameter("payeeId", trans.getUserId());
	List<Object[]> success =  query1.list();
	for(Object[] row : success) {
		BigInteger number = (BigInteger) row[0];
		BigDecimal sum = (BigDecimal) row[1];
		log.info(number + " - " + sum);
		TransactionHistoryHeadDTO succ = new TransactionHistoryHeadDTO();
		succ.setAmount(sum);
		succ.setNumber(number);
		succ.setId("paid");
		succ.setDay("TODAY");
		succ.setTitle("PAYMENT SUCCESSFUL");
		trans.getTransactionHistoryHead().add(succ);
	}
	Query query2 = getCurrentSession().createSQLQuery(
			"select count(1) as count1, nvl(sum(total),0) as total1 from PAYMENT_SESSION_TABLE where"
					+ " created_at >= TO_DATE('"+todayDate+"','YYYY-MM-DD')"
					+ "and payee_instn_id = :payeeInstnId and payee_id = :payeeId  and sub_status in ('I')")
					.addScalar("count1",StandardBasicTypes.BIG_INTEGER)
					.addScalar("total1", StandardBasicTypes.BIG_DECIMAL)
					.setParameter("payeeInstnId", trans.getInstnId())
					.setParameter("payeeId", trans.getUserId());
	List<Object[]> pending = query2.list();
	for(Object[] row : pending) {
		BigInteger number = (BigInteger) row[0];
		BigDecimal sum = (BigDecimal) row[1];
		log.info(number + " - " + sum);
		TransactionHistoryHeadDTO pend = new TransactionHistoryHeadDTO();
		pend.setAmount(sum);
		pend.setNumber(number);
		pend.setId("PENDING");
		pend.setDay("TODAY");
		pend.setTitle("PAYMENTS PENDING");
		trans.getTransactionHistoryHead().add(pend);
	} 
	Query query3 = getCurrentSession().createSQLQuery(
			"select count(1) as count1, nvl(sum(total),0) as total1 from PAYMENT_SESSION_HISTORY_TABLE where"
					+ " created_date >= TO_DATE('"+todayDate+"','YYYY-MM-DD')"
					+ "and payee_instn_id = :payeeInstnId and payee_id = :payeeId  and sub_status in ('F','X')")
					.addScalar("count1",StandardBasicTypes.BIG_INTEGER)
					.addScalar("total1", StandardBasicTypes.BIG_DECIMAL)
					.setParameter("payeeInstnId", trans.getInstnId())
					.setParameter("payeeId", trans.getUserId());
	List<Object[]> failed = query3.list();
	for(Object[] row : failed) {
		BigInteger number = (BigInteger) row[0];
		BigDecimal sum = (BigDecimal) row[1];
		log.info(number + " - " + sum);
		TransactionHistoryHeadDTO fail = new TransactionHistoryHeadDTO();
		fail.setAmount(sum);
		fail.setNumber(number);
		fail.setId("CANCELLED");
		fail.setDay("TODAY");
		fail.setTitle("PAYMENTS CANCELLED");
		trans.getTransactionHistoryHead().add(fail);
	}
	}
	public boolean insertPubKey(File pubKey, KeyPairDTO kp) throws PortalException, IOException {
		FileInputStream fis = new FileInputStream(pubKey);
		BufferedReader br = new BufferedReader(new InputStreamReader(fis));
		StringBuilder sb = new StringBuilder();
		String line = br.readLine();
	    while (line != null) {
	    	sb.append(line);
	    	sb.append(System.lineSeparator());
	        line = br.readLine();
	    }
	    br.close();
	    //for web services
	    IIT iit = fetchIIT(kp.getInstn_id(), Constants.WEB_SERVICE_INTERFACE_PROG_ID);
	    if(iit==null) {
	    	iit = new IIT();
	    	iit.setCreated_by(kp.getInstn_id()+Constants.HYPHEN+kp.getFmt_user_id());
		    iit.setCreated_at(new Date(System.currentTimeMillis()));
	    }
	    iit.setInstn_id(kp.getInstn_id());
	    iit.setInterface_prog_id(Constants.WEB_SERVICE_INTERFACE_PROG_ID);
	    iit.setInterface_public_key(sb.toString());
	    iit.setKey_expiry_date(new Date(CommonUtil.getHighDate().getTime()));
	    iit.setLast_edited_by(kp.getInstn_id()+Constants.HYPHEN+kp.getFmt_user_id());
	    iit.setLast_edited_at(new Date(System.currentTimeMillis()));
	    if(iit.getMod_count()==null) {
	    	iit.setMod_count(0);
	    }else {
	    	iit.setMod_count(iit.getMod_count()+1);
	    }
	    try{
	    	getCurrentSession().saveOrUpdate(iit);
	    }catch(Exception e){
	    	log.error(LoggerUtil.getStackTrace(e));
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
	    //for pg integration
	    PG_IIT_SYN pg_iit_syn = fetchPG_IIT(kp.getInstn_id());
	    if(pg_iit_syn==null) {
	    	pg_iit_syn = new PG_IIT_SYN();
	    	pg_iit_syn.setCreated_by(kp.getInstn_id()+Constants.HYPHEN+kp.getFmt_user_id());
	    	pg_iit_syn.setCreated_at(new Date(System.currentTimeMillis()));
	    }
	    pg_iit_syn.setInstn_id(kp.getInstn_id());
	    //pg_iit_syn.setPermitted_msg("|request_payment|confirm_payment|");
	    pg_iit_syn.setPermitted_msg((this.fetch_1(this, "permitted_msg")).getValue());
	    pg_iit_syn.setLast_edited_by(kp.getInstn_id()+Constants.HYPHEN+kp.getFmt_user_id());
	    pg_iit_syn.setLast_edited_at(new Date(System.currentTimeMillis()));
	    //pg_iit_syn.setPrtmitted_payment_types("|CC|DC|NB|OW|WT|EM|");
	    PG_MPT pg_mpt = fetchPG_MPT(kp.getInstn_id());
	    if(pg_mpt!=null){
	    	log.info("pg mpt record found so inserting that data "+pg_mpt.getPayment_types());
	    	pg_iit_syn.setPrtmitted_payment_types(pg_mpt.getPayment_types());
	    }else{
	    	log.info("no pg mpt record so inserting the data from Portal PMP");
	    	pg_iit_syn.setPrtmitted_payment_types((this.fetch_1(this, Constants.PAYMENT_TYPES)).getValue());
	    }
	    try{
	    	getCurrentSession().saveOrUpdate(pg_iit_syn);
	    }catch(Exception e){
	    	log.error(LoggerUtil.getStackTrace(e));
	    	throw new PortalException(PortalException.NOT_SETUP);
	    }
		log.info("Inserted successfully__");
		return true;
	}
	
	public String getFonepaisaDecrKey(KeyPairDTO kpdto) throws PortalException {
		Query query = getCurrentSession().createQuery("from Pg_Secure"
				+ " where key = :keyId");
		query.setParameter("keyId", "FPEXTERNAL");
		@SuppressWarnings("unchecked")
		List<Pg_Secure> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		return resultList.get(0).getDecrKey();
	}
	
	public List<?> runBulkProcessQuery(String queryStr) {
		log.info("__runBulkProcessQuery");
		Query query = getCurrentSession2().createQuery(queryStr);
		List<?> resultList = query.list();
		return resultList;
	}
	public void insertMerImgToDB(MerchantImageTable miTable) {
        getCurrentSession2().save(miTable);
    }
	
	public void insertExcelToDB(ExcelArchiveTable eaTable, BulkUploadDTO bulk) {
		getCurrentSession2().save(eaTable);
		bulk.setSequence(eaTable.getSerNo());
	}
	
	public void updateExcelUploadCounts(BulkUploadDTO bulk,ArrayList<Object> urhi) throws PortalException {
			String jsonArr = "";
			jsonArr =  CommonUtil.createJsonStrFromObj(urhi);
			log.info("json array being updated is "+jsonArr);
			Date date = new Date(System.currentTimeMillis());
			Query query = getCurrentSession2().createQuery("update ExcelArchiveTable"
					+ " set SUCCESS_CNT = :successCnt,"
					+ " FAILURE_CNT = :failureCnt,"
					+ " RECORD_CNT = :recordCnt,"
					+ " csv_values = :json_data,"
					+ " last_edited_by = :upd_by,"
					+ " last_edited_at = :upd_at,"
					+ " mod_count = mod_count+1,"
					+ " status = :status"
					+ " where SER_NO = :ser_no"
					+ " and evt_id = :evt_id");
			query.setParameter("successCnt", bulk.getSuccessCnt());
			query.setParameter("failureCnt", bulk.getErrorCnt());
			query.setParameter("recordCnt", bulk.getRecordCnt());
			query.setParameter("json_data", jsonArr);
			query.setParameter("upd_by", bulk.getInstnId()+"__"+bulk.getUserId());
			query.setDate("upd_at", date);
			query.setParameter("status", bulk.getStatus());
			query.setParameter("ser_no", bulk.getSequence());
			query.setParameter("evt_id", bulk.getEventId());
			
			int updated = query.executeUpdate();
			if (updated == 0) {
				PortalException e = new PortalException(PortalException.NOT_SETUP);
				e.printStackTrace();
			}else{
				log.info("updated excel archive data successfully ");
			} 
	}
	public Boolean updateExcelUploadStatus(String status,String merchId,
				String serNo,String evtId,int procSucRecs,int procFailRecs,String user_id){
			try{
				Date date = new Date(System.currentTimeMillis());
				Query query = getCurrentSession2().createQuery("update ExcelArchiveTable"
						+ " set process_suc_cnt = :proc_suc_recs,"
						+ " process_fail_cnt = :proc_fail_recs,"
						+ " last_edited_by = :upd_by,"
						+ " last_edited_at = :upd_at,"
						+ " mod_count = mod_count+1,"
						+ " status = :status"
						+ " where SER_NO = :ser_no"
						+ " and evt_id = :evt_id"
						+ " and INSTN_ID = :instn_id");
				query.setParameter("proc_suc_recs", procSucRecs);
				query.setParameter("proc_fail_recs", procFailRecs);
				query.setParameter("upd_by", merchId+"__"+user_id);
				query.setDate("upd_at", date);
				query.setParameter("status", status);
				query.setParameter("ser_no", Long.parseLong(serNo));
				query.setParameter("evt_id", evtId);
				query.setParameter("instn_id", merchId);
				int updated = query.executeUpdate();
				if (updated == 0) {
					return false;
				}else{
					return true;
				}
			}catch(Exception e){
				e.printStackTrace();
				return false;
			}
		} 
	public List<ExcelArchiveTable> fetchExcelArch(String srlNo, String fileName,String evtId,
			String instnId,String status) throws PortalException {
		try{
			Query query;
			String whereClause = "";
			if(srlNo != null){
				whereClause += " and SER_NO = :ser_no ";
			}
			if(fileName!=null){
				whereClause += " and FILE_NAME = :file_name ";
			}
			if(status!=null){
				whereClause += " and status = :status ";
			}
			query = getCurrentSession2().createQuery("from ExcelArchiveTable"
					+ " where evt_id = :evt_id"
					+ " and INSTN_ID = :instn_id "+whereClause+"order by created_at")
					.setParameter("evt_id",evtId)
					.setParameter("instn_id",instnId);
			if(srlNo != null){
				query.setParameter("ser_no", srlNo);
			}
			if(fileName!=null){
				query.setParameter("file_name", fileName);
			}
			if(status!=null){
				query.setParameter("status", status);
			}
			List<ExcelArchiveTable> resList = query.list();
			return resList;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	public void processAndInsert(List<?> csvData, String msgName,String dateFormat,
			String tableOrder,String incomingCsvOrder, BulkUploadDTO bulk) throws PortalException {
		
		String dbArr[] = tableOrder.split(",");
		for(int i=0 ; i<dbArr.length ; i++){
		//	log.info("table Order is : "+dbArr[i]);
		}
		int recordCount = csvData.size() - 1;
		int errorCount = csvData.size() - 1;
		
		
		String incomingArr[] = incomingCsvOrder.split(",");
		HashMap<String, Integer> hm = new HashMap<String, Integer>();

		if(bulk.getReqType().equals(Constants.NEW_BULK_UPLOAD_DATA)){
			String[] csvHeaderData = (String[])csvData.get(0);
			for(int i=0 ; i<csvHeaderData.length ; i++) {
				String columnHeader =  csvHeaderData[i].toUpperCase();
				columnHeader 		=  columnHeader.replaceAll(" ", "_"); 
				hm.put(columnHeader, i);
			}
		}else {
			for(int i=0 ; i<incomingArr.length ; i++) {
				hm.put(incomingArr[i], i);
			}
		}
		ArrayList<Object> resList = new ArrayList<Object>();
		String arr[] = new String[50];
		String rowData[] = new String[50];
		for(int i=1 ; i<csvData.size() ; i++) {
			UploadRequestHandlerInterface urhi = UploadRequestFactory.getUploadRequestHandler(msgName);
			log.info("message name: "+msgName);
			rowData = (String[])csvData.get(i);
			String row = "";
			for (String s : rowData) {
				log.info( s + ",");
				row += s + ",";
			}
			log.info("row data "+row);
			row = row.replaceAll(" ", "");
			log.info("row data "+row);
			if(!CommonUtil.regexValidation(row, Constants.INVALID_BLANK_CSV_ROW)){
				log.error("blank row data "+row+" on line "+i+" so ignoring it");
				recordCount--;
				errorCount--;
				continue;
			}
			try{
				//	log.info("Going to print dbArr");
					for(int j=0; j<dbArr.length ; j++) {
					if(hm.get(dbArr[j]) != null) {
						try{
							arr[j] = rowData[hm.get(dbArr[j])];
				//			log.info(arr[j] + "index of rowData array = " + hm.get(dbArr[j]));
						}catch(ArrayIndexOutOfBoundsException e){
							arr[j] = null;
							log.info("Considered this cell has no value");
						}
					}
				}
			}catch(Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.INVALID_COLUMNS);
			}
			
			boolean conversible = urhi.arrayToTable(arr, dateFormat, bulk.getUserId(),
					bulk.getInstnId(), bulk.getSequence(),bulk.getEventId());
					log.info("Row updation flag : "+ conversible);
			log.info(urhi.toString());
			try{
				if(conversible) {
					errorCount--;
					resList.add(urhi);
					if(bulk.getInsertType().equals(Constants.DONT_INSERT_INTO_TABLE)){
						log.info("Non insertion mode so  not inserting the data "+urhi.toString());
					}else{
						if(bulk.getSchemaName().equals(Constants.INSERT_INTO_COREDB)){
							getCurrentSession().save(urhi);	
						}else{
							getCurrentSession2().save(urhi);
						}
					}
				}
			}catch(Exception e){
				log.info(e);
				errorCount++;
			}
		}
		bulk.setRecordCnt(recordCount);
		bulk.setSuccessCnt( recordCount - errorCount);
		bulk.setErrorCnt(errorCount);
		if(bulk.getSuccessCnt()>0){
			bulk.setStatus(Constants.EXCEL_ARCHIVE_STAT_SUC_INS);
		}else{
			bulk.setStatus(Constants.EXCEL_ARCHIVE_STAT_FAILED);
		}
		updateExcelUploadCounts(bulk,resList);
	}
	public void processAndUpdate(List<?> csvData, String msgName,String dateFormat, String tableOrder,String incomingCsvOrder, BulkUploadDTO bulk) throws PortalException {
		String dbArr[] = tableOrder.split(",");
		int recordCount = csvData.size() - 1, errorCount = csvData.size() - 1;
		String incomingArr[] = incomingCsvOrder.split(",");
		HashMap<String, Integer> hm = new HashMap<String, Integer>();
		for(int i=0 ; i<incomingArr.length ; i++) {
			hm.put(incomingArr[i], i);
		}
		ArrayList<Object> resList = new ArrayList<Object>();
		String arr[] = new String[20], rowData[] = new String[20];
		for(int i=1 ; i<csvData.size() ; i++) {
			UploadRequestUpdateHandlerInterface urhi = UploadRequestUpdateFactory.getUploadRequestHandler(msgName);
			rowData = (String[])csvData.get(i);
			for (String s : rowData) {
				log.info( s + ",");
			}
			for(int j=0; j<dbArr.length ; j++) {
				if(hm.get(dbArr[j]) != null) {
					arr[j] = rowData[hm.get(dbArr[j])];
					log.info(arr[j] + "index of rowData array = " + hm.get(dbArr[j]));
				}
			}
			boolean conversible = urhi.arrayToTable(arr, dateFormat, bulk.getUserId(), bulk.getInstnId(), bulk.getSequence());
			try{
				if(conversible) {
					resList.add(urhi);
					String Query = urhi.getSelectQuery(urhi);
					Query query = getCurrentSession2().createQuery(Query);
					List<Object> resultList = query.list();
					log.info("size "+resultList.size());
					Object obj = urhi.getUpdateObj(resultList, urhi,bulk.getUserId(), bulk.getInstnId());
					log.info("obj to be update "+urhi.toString());
					getCurrentSession2().update(obj);
					errorCount--;
				}
			}catch(Exception e){
				e.printStackTrace();
				errorCount++;
			}
		}
		bulk.setRecordCnt(recordCount);
		bulk.setSuccessCnt( recordCount - errorCount);
		bulk.setErrorCnt(errorCount);
		if(bulk.getSuccessCnt()>0){
			bulk.setStatus(Constants.EXCEL_ARCHIVE_STAT_SUC_INS);
		}else{
			bulk.setStatus(Constants.EXCEL_ARCHIVE_STAT_FAILED);
		}
		updateExcelUploadCounts(bulk,resList);
	}
	/*public JSONObject insertToTable(String fileLoc,String msgName, String tableOrder, String incomingOrder) throws PortalException {
		JSONObject jObj = new JSONObject();
		UploadRequestHandlerInterface urhi = UploadRequestFactory.getUploadRequestHandler(msgName);
		jObj = urhi.prepareMessage(fileLoc, tableOrder, incomingOrder);
		return jObj;
	}*/
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: fetch users for merchant*/	
	public List<Uaut_Table> fetchUserForMerchant(String merch_id,
			String[] incl_roles ,String[] excl_roles){
		String whereClause = "";
		if(incl_roles!=null){
			if(incl_roles.length>1){
				whereClause += " and roles in (:incl_roles)";
			}else if(!incl_roles[0].trim().isEmpty()){
				whereClause += " and roles = :incl_role";
			}
		}
		if(excl_roles!=null){
			if(excl_roles.length>1){
				whereClause += " and roles not in (:excl_roles)";
			}else if(!excl_roles[0].trim().isEmpty()){
				whereClause += " and roles != :excl_role";
			}
		}
		log.info("where clause "+whereClause);
		Query query = getCurrentSession().createQuery("from Uaut_Table "
				+ "where user_instn_Id = :merch_id "+whereClause);
		log.info("query "+query.toString());
		query.setParameter("merch_id",merch_id);
		
		if(incl_roles!=null){
			if(incl_roles.length>1){
				query.setParameterList("incl_roles",incl_roles);
			}else if(!incl_roles[0].trim().isEmpty()){
				query.setParameter("incl_role",incl_roles[0]);
			}
		}
		if(excl_roles!=null){
			if(excl_roles.length>1){
				query.setParameterList("excl_roles",excl_roles);
			}else if(!excl_roles[0].trim().isEmpty()){
				query.setParameter("excl_role",excl_roles[0]);
			}
		}

		List<Uaut_Table> resultList =query.list();
		log.info("Success");
		return resultList;
	}

	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: get  Payout detail based on merchant id or already payout calculated or payout date range */	
	public List<Payment_detail_inq> getPayment_detail_inq(PayoutReqDTO req){
		Date startDate =null;
		Date stopDate =null;
		Query query;
		String payout_flag_str;
		if(req.getFrom_date()!="" && req.getTo_date()!=""){
			try {
				 
		   		startDate = CommonUtil.getSqlDate(req.getFrom_date());
		   		stopDate  = CommonUtil.getSqlDate(req.getTo_date());
		   		log.info("start"+startDate.toString()+"end"+stopDate.toString());
		   	} catch (ParseException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		}
		if(req.getMdr_calculated()==null){
			payout_flag_str =" PAYOUT_FLG <> 'P' and  PAYOUT_FLG <> 'C'";
		}else{
			payout_flag_str =" PAYOUT_FLG <> 'P'";
		}
		if(req.getMerchantId()== "" && req.getFrom_date()=="" && req.getTo_date()==""){
			query = getCurrentSession().createQuery("from Payment_detail_inq where"+payout_flag_str);
		}else if(req.getMerchantId()!= "" && req.getFrom_date()=="" && req.getTo_date()==""){
			query = getCurrentSession().createQuery("from Payment_detail_inq where merchant_id = :merch_id and "+payout_flag_str);
			query.setParameter("merch_id", req.getMerchantId());
		}else if(req.getMerchantId()== "" && req.getFrom_date()!="" && req.getTo_date()!=""){
			query = getCurrentSession().createQuery("from Payment_detail_inq where Payout_date between :startdate and :enddate and "+payout_flag_str);
			query.setParameter("startdate",startDate);
			query.setParameter("enddate",stopDate);
		}else{
			query = getCurrentSession().createQuery("from Payment_detail_inq where merchant_id = :merch_id and  Payout_date between :startdate and :enddate and "+payout_flag_str);
			query.setParameter("merch_id", req.getMerchantId());
			query.setParameter("startdate",startDate);
			query.setParameter("enddate",stopDate);
		}
		@SuppressWarnings("unchecked")
		List<Payment_detail_inq> resultList =query.list();
		log.info("Success");
		return resultList;
	}
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: get all the transactions in a particular date range  
     * */	
	public List<Payment_detail_inq> getindPayoutdetail(Payout_indiv_detail req)throws PortalException {
		// log.info(req.getm);
		Query query = null;
		PropertyFile pmp = fetch_1(this,AATMAConstants.WALLET_EVENTS);
		String event_ids[] = pmp.getValue().split(",");
		String query_str = " from Payment_detail_inq where (event_id is null or event_id not in(:event_ids)) and payout_reference is not null ";
		// If request comes internally TO_DATE('"+todayDate+"','YYYY-MM-DD')
		try{
			if(isOperations(req.getInstn_id())&&(req.getMerchant_id()==null||req.getMerchant_id()=="")) {
				query_str += " and 1=1 ";
			} else {
				query_str += " and (MERCHANT_ID = :merchant_id OR MERCHANT_AGGREGATOR = :merchant_id) ";			
			}
		}
		catch(Exception e){
			query_str += " and (MERCHANT_ID = :merchant_id OR MERCHANT_AGGREGATOR = :merchant_id) ";
		}
		if (req.getUtr_num() != null && req.getUtr_num() != "") {
			query_str += " AND payout_reference = :payout_ref ";
		}
		if (req.getMerchant_list() != null && req.getMerchant_list().size() > 0) {
			query_str += " AND MERCHANT_ID IN (:merchant_list) ";
		}
		if (req.getPayout_end_date() != null && req.getPayout_end_date() != "" && req.getPayout_start_date() != null && req.getPayout_start_date() != ""){
			String start_date = req.getPayout_start_date().substring(0,10);
			String end_date = req.getPayout_end_date().substring(0,10);
			query_str += "  AND PAYOUT_DATE between TO_DATE('"+start_date+"','YYYY-MM-DD') AND TO_DATE('"+end_date+"','YYYY-MM-DD') ";
		}
		query = getCurrentSession().createQuery(query_str);
		query.setParameterList("event_ids", Arrays.asList(event_ids));
		if (req.getUtr_num() != 
				null && req.getUtr_num() != "")
			query.setParameter("payout_ref", req.getUtr_num());
		if (req.getMerchant_list() != null && req.getMerchant_list().size() > 0)
			query.setParameterList("merchant_list", (Arrays.asList(req.getMerchant_list().toArray())));
		
		try{
			if((isOperations(req.getInstn_id()) && (req.getMerchant_id()==null||req.getMerchant_id()==""))){
			}				
			else{
				if(req.getSign()== null||req.getSign() == ""){
					if(req.getMerchant_id()!=null&&req.getMerchant_id()!="")
						query.setParameter("merchant_id", req.getMerchant_id());
					else
						query.setParameter("merchant_id", req.getInstn_id());
				}
				else{
					query.setParameter("merchant_id", req.getId());
				}
			}
		}
		catch(Exception e){

			if(req.getSign()== null||req.getSign() == ""){
				if(req.getMerchant_id()!=null&&req.getMerchant_id()!="")
					query.setParameter("merchant_id", req.getMerchant_id());
				else
					query.setParameter("merchant_id", req.getInstn_id());
			}
			else{
				query.setParameter("merchant_id", req.getId());
			}
		}
		log.info(query.toString());
		@SuppressWarnings("unchecked")
		List<Payment_detail_inq> resultList = query.list();
		log.info("Success");
		return resultList;
	}
/*	 
     * Author : Nischal
     * DATE:September 16,2016
     * Description: get all the transactions in a particular date range  
     * 
	public boolean updatePayment_detail_inqRecords(List<payout_detail_inq_upload> list,PayoutReqDTO req) {
	    Iterator<payout_detail_inq_upload> pmetIter = list.iterator(); 
	    java.util.Date date = new java.util.Date();
		long t = date.getTime();
		java.sql.Date sqlTimestamp = new java.sql.Date(t);
	    while (pmetIter.hasNext()){
	    	payout_detail_inq_upload payoutRow= pmetIter.next();
	    	log.info("data"+payoutRow.getPAYMENT_REFERENCE());
			int result = updateTDR_TAX(sqlTimestamp,payoutRow.getMERCHANT_PAYOUT_AMT(),req.getUser_id(),payoutRow.getPAYMENT_REFERENCE(),payoutRow.getTDR(), payoutRow.getTAX_AMT()); 
			if(result ==1){
            	log.info("success");
            	continue;
            }else{
            	log.info("failure");
            	getCurrentSession().flush();
            	return false;
            }
         }
		return true;
	}*/
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: get all the transactions in a particular date range  
     * */
	public int updateTDR_TAX(java.sql.Date sqlTimestamp,String payout_amt,String user_id,
			String pay_ref,String TDR,String Tax) {
		Query query = getCurrentSession().createQuery("update PMET set MERCHANT_PAYOUT_AMT = :merch_payout_amt ,Tdr = :TDR_amt ,Tax_amt = :TAX_amt, PAYOUT_FLG = :payout_flg , LAST_EDITED_BY = :editor , LAST_EDITED_AT = :edited_time where Payment_Reference = :pay_ref and PAYOUT_FLG <> :payout_check_flg");
			query.setParameter("merch_payout_amt", payout_amt);
			query.setParameter("payout_flg", "C");
			query.setParameter("payout_check_flg", "P");
			query.setParameter("editor",user_id);
			query.setParameter("edited_time", sqlTimestamp);
			query.setParameter("pay_ref", pay_ref);
			query.setParameter("TDR_amt", TDR);
			query.setParameter("TAX_amt", Tax);
			log.info("query "+query.toString());
			int result = query.executeUpdate();
            return result;
	}
	
	/*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: Fetch SPI record for merchant
     * */
	public List<SplitPayoutInst>  fetchSPIRecords(String payRef) {
		Query query = getCurrentSession().createQuery("from SplitPayoutInst where payment_reference = :payRef and status_flg = :staus");
		query.setParameter("payRef", payRef);
		query.setParameter("staus", Constants.NEW_SPI_FLAG);
		List<SplitPayoutInst> splitList =  query.list();
		return splitList;
	}
	 /*
     * Author : Nischal
     * DATE:APril 13,2017
     * Description: get payment refernce from inv id   
     * */
	public Object fetchPayRef(String invId,String instnId) {
		Query query = getCurrentSession().createSQLQuery("select Payment_Reference as pay_ref from PMET"
				+ " where Invoice_Id  = :invId and Merchant_Id = :instn_id")
				.addScalar("pay_ref",StandardBasicTypes.STRING)
				.setParameter("invId", invId)
				.setParameter("instn_id", instnId);
			log.info("query "+query.toString());
			Object return_result = query.uniqueResult();
			return return_result;
	}
	 /*
     * Author : Nischal
     * DATE:APril 13,2017
     * Description: written payout flag inv amt and cr_dr_ind from payref    
     * */
	public List<Object[]> fetchPaymentDetail(String pay_ref,String instnId) {
		Query query = getCurrentSession().createSQLQuery("select Payout_Flg as pay_flag"
				+ " ,Invoice_Amt as inv_amt ,Dr_Cr_Ind as cr_dr , payout_date as payout_date ,"
				+ " payment_date as payment_date from PMET where "
				+ "Payment_Reference  = :pay_ref and Merchant_Id = :instn_id")
				.addScalar("pay_flag",StandardBasicTypes.CHARACTER)
				.addScalar("inv_amt",StandardBasicTypes.BIG_DECIMAL)
				.addScalar("cr_dr",StandardBasicTypes.CHARACTER)
				.addScalar("payout_date",StandardBasicTypes.DATE)
				.addScalar("payment_date",StandardBasicTypes.DATE)
				.setParameter("pay_ref", pay_ref)
				.setParameter("instn_id", instnId);
			log.info("query "+query.toString());
			List<Object[]> fetchList = query.list();
			return fetchList;
	}
	 /*
     * Author : Nischal
     * DATE:APril 13,2017
     * Description: update exiting SPI records    
     * */
	public int updateExistingSPItoHist(String pay_ref,String instnId,Character status,String upd_id ,java.sql.Date date) {
		Query query = getCurrentSession().createQuery("update SplitPayoutInst set status_flg = :pStatus,"
				+ "last_edited_by = :upd_id, last_edited_at = :upd_at where"
				+ " payment_reference = :pay_ref and merchant_id = :instn_id");
		query.setParameter("pStatus", status);
		query.setParameter("pay_ref", pay_ref);
		query.setParameter("upd_at", date);
		query.setParameter("upd_id", upd_id);
		query.setParameter("instn_id", instnId);
		int result = query.executeUpdate();
		return result; 
	}
	 /*
     * Author : Nischal
     * DATE:APril 13,2017
     * Description: update exiting SPI records    
     * */
	public int updatePMETtoUncomputed(String pay_ref,String instnId,Character status,String upd_id ,java.sql.Date date) {
		Query query = getCurrentSession().createQuery("update PMET set Payout_Flg = :pStatus"
				+ ",last_edited_by = :upd_id, last_edited_at = :upd_at "
				+ "where payment_reference = :pay_ref and Merchant_Id = :instn_id and Payout_Flg <> 'P'");
		query.setParameter("pStatus", status);
		query.setParameter("pay_ref", pay_ref);
		query.setParameter("upd_at", date);
		query.setParameter("upd_id", upd_id);
		query.setParameter("instn_id", instnId);
		int result = query.executeUpdate();
		return result; 
	}
	 /*
     * Author : Nischal
     * DATE:APril 13,2017
     * Description: check if bene belong to merchant    
     * */
	public Boolean checkBeneIdInMBT(String beneId,String instId) {
		Query query = getCurrentSession().createQuery("from MerchantBeneTable where bene_id= :bene_id and merchant_id = :merc_id and kyc_done = 'Y' ");
		query.setParameter("bene_id", beneId);
		query.setParameter("merc_id", instId);
		List<MerchantBeneTable> beneList =  query.list();
		if(beneList == null || beneList.isEmpty()){
			return false ;
		}else{
			return true;
		}
	}
	  /*
     * Author : Nischal
     * DATE:May 12,2017
     * Description: check if bene belong to merchant    
     * */
	public Boolean updateKYCInMBT(String beneId,String instId,String kycDone,int mod_count) {
		Query query = getCurrentSession().createQuery("update MerchantBeneTable set kyc_done = :kyc_done, mod_count =  :mod_count_updated where bene_id= :bene_id and merchant_id = :merc_id and mod_count =  :mod_count");
		query.setParameter("kyc_done",		kycDone.charAt(0));
		query.setParameter("bene_id", 		beneId);
		query.setParameter("merc_id", 		instId);
		query.setParameter("mod_count",		mod_count);
		query.setParameter("mod_count_updated", mod_count+1);
		int result = query.executeUpdate();
		return result == 1 ? true : false;
	}
	
	 /*
     * Author : Nischal
     * DATE:APril 13,2017
     * Description: check if merchant belongs to aggregator     
     * */
	public Boolean checkMerchantBelongsToAgg(String id,String instId) {
		Query query = getCurrentSession().createQuery("from Merchant_Master_Table where merchant_aggregator=:aggr_id and merchant_id = :merc_id");
		query.setParameter("merc_id", instId);
		query.setParameter("aggr_id", instId);
		List<Merchant_Master_Table> merchList =  query.list();
		if(merchList == null || merchList.isEmpty()){
			return false ;
		}else{
			return true;
		}
	}
	@SuppressWarnings("unchecked")
	public ArrayList<MerchantBeneTable> fetchBeneficiariesHQL(String inclVerified,String merchantID) {
		Query query;
		String whereClause = "";
		if( merchantID == null || merchantID.trim().isEmpty()){
		}else{
			whereClause += "merchant_id  = '"+merchantID+"'";
		}
		if( inclVerified.equals("Y")){
			query  = getCurrentSession().createQuery("from MerchantBeneTable "+whereClause);
		}else{
			if(whereClause != ""){
				whereClause = "and " + whereClause;
			}
			query  = getCurrentSession().createQuery("from MerchantBeneTable where kyc_done = :kyc_done "+ whereClause)
					.setParameter("kyc_done", Constants.KYC_NOT_DONE.charAt(0));
		}
		ArrayList<MerchantBeneTable> bene_list =  (ArrayList<MerchantBeneTable>) query.list();
		return bene_list;
	}
	
	@SuppressWarnings("unchecked")
	public MerchantBeneTable fetchBeneficiariy(String merchant_id,String bene_id) {
		Query query;
		String whereClause = "";
		
		query  = getCurrentSession().createQuery("from MerchantBeneTable where merchant_id= :merch_id "
				+ " and bene_id= :bene_id ")
					.setParameter("merch_id", merchant_id)
					.setParameter("bene_id" , bene_id);
		MerchantBeneTable bene_dtls =   (MerchantBeneTable) query.uniqueResult();
		return bene_dtls;
	}
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: Genric function to insert or update into the session 1
     * pass only the object created with the object in entity and status I or U
     * I for insert and U for update  
     * This function raises an exception if we try to insert the record with already existing primary key value */
	public Boolean insertOrUpdateRecord(Object obj,String status) {
		if(status.equals("I")){
			getCurrentSession().save(obj);
			return true;
		}else if(status.equals("U")){
			getCurrentSession().update(obj);
			return true;
		}else{
			return false;
		}
	}
	 /*
     * Author : Shyamdew
     * DATE:November 01,2016
     * Description: Genric function to insert or update into the session 1
     * pass only the object created with the object in entity and status I or U
     * I for insert and U for update  
     * This function raises an exception if we try to insert the record with already existing primary key value 
     * This will update the record and never keep copy of object in session
     * */
	public Boolean insertOrUpdateRecordOnStateLess(Object obj,String status) {
		if(status.equals("I")){
			getCurrentSession().save(obj);
			return true;
		}else if(status.equals("U")){
			sessionFactory.openStatelessSession().update(obj);
			return true;
		}else{
			return false;
		}
	}
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: Genric function to insert or update into the session 2
     * pass only the object created with the object in entity and status I or U
     * I for insert and U for update  
     * This function raises an exception if we try to insert the record with already existing primary key value */
	public Boolean insertOrUpdateRecordS2(Object obj,String status) {
		if(status.equals("I")){
			getCurrentSession2().save(obj);
			return true;
		}else if(status.equals("U")){
			getCurrentSession2().update(obj);
			return true;
		}else{
			return false;
		}
	}
	public List<TemplateMasterTable> getTemplateMasterData(String tmpltId) throws PortalException, IOException, JSONException {
		Query query = getCurrentSession2().createQuery("from TemplateMasterTable where TMPLT_ID = :tmpltId");
		query.setParameter("tmpltId", tmpltId);
		@SuppressWarnings("unchecked")
		List<TemplateMasterTable> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		return resultList;
	}
	
	public List<EvtToTmplt> getTemplateId(BulkUploadDTO bulk) throws JSONException, PortalException {
		log.info("__ " + bulk.getMerchId() + " " +  bulk.getEventId());
		
		Query query = getCurrentSession2().createQuery("from EvtToTmplt where MERCH_ID in ('ALL','"+bulk.getMerchId()+"') and EVT_ID = :evtId");
		query.setParameter("evtId", bulk.getEventId());
		@SuppressWarnings("unchecked")
		List<EvtToTmplt> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if(resultList.size() == 1) {
			log.info("No custom template so considering ALL ");
			return resultList;	
		} else {
			List<EvtToTmplt> returnList = new ArrayList<EvtToTmplt>();
		  	Iterator<EvtToTmplt> itr = resultList.iterator();
		  	while (itr.hasNext()) {
		  		EvtToTmplt evtToTmplt = itr.next();
		  		if (evtToTmplt.getMerchId().equals(bulk.getMerchId())) {
		  			returnList.add(evtToTmplt);
		  			return returnList;
		  		}
		  	}
		}
		throw new PortalException(PortalException.NOT_SETUP);		
	}
	
	public List<EventsDefinition> getEventDefinition(String evtId) throws PortalException {
		log.info("__ " + evtId);
		Query query = getCurrentSession2().createQuery("from EventsDefinition where EVT_ID = :evtId");
		query.setParameter("evtId", evtId);
		@SuppressWarnings("unchecked")
		List<EventsDefinition> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		return resultList;
	}
	
	public String getFileLocation(String key){
		PropertyFile propertyFile = null;
		Query query = getCurrentSession().createQuery("from PropertyFile where key = :key ");
		query.setParameter("key", key);
		List<PropertyFile> resultList = query.list();
		Iterator <PropertyFile> propItr =  resultList.iterator();
		while(propItr.hasNext()){
			propertyFile = propItr.next();
		}
		return propertyFile.getValue();
	}
	public void insertBranchCredits(String key,JSONObject jo) throws PortalException {
		try{
			BranchCreditsDetails branch_credits_details= new BranchCreditsDetails();
			branch_credits_details.setbranchEventKey(key);
			branch_credits_details.setbranchEventId(jo.get("branch_event_id").toString());
			SimpleDateFormat sdf =new SimpleDateFormat(Constants.BRANCH_DATE_FORMAT);
			Timestamp tran_time= new Timestamp(sdf.parse(jo.get("branch_transaction_date").toString()).getTime());
			branch_credits_details.settransactionDate(tran_time);
			branch_credits_details.seteventType(jo.get("branch_event").toString());
			branch_credits_details.seteventMetadata(jo.get("branch_event_metadata").toString());
			branch_credits_details.setMobileNo(jo.get("branch_user_id").toString());
			branch_credits_details.setuserCredits(Double.parseDouble(jo.get("branch_credits").toString()));
			branch_credits_details.setreferType(jo.get("branch_refer_type").toString());
			branch_credits_details.setextraInfo(jo.get("extra_info").toString());
			getCurrentSession2().save(branch_credits_details);
		}
		catch(Exception e){
			throw new PortalException(PortalException.DB_INSERTIION_ERROR);
		}
	}

	public void insertRcecordsDb(String fileName,String time,String location) throws PortalException {
		/* convert .csv into .zip */
		ZipFileProcessing.CsvToZip(location, fileName);
		try{
			Branch_Records branch_records= new Branch_Records();
			branch_records.setportalUser("sunil");
			branch_records.setfileName(fileName);
			branch_records.setprocessedTime(time);
			branch_records.setrecordsProcessed("");
			branch_records.setrecordsUnProcessed("");
			branch_records.setcsvFile(ZipFileProcessing.zipToByteArray(location+"\\"+fileName+".csv"));
			getCurrentSession().saveOrUpdate(branch_records);
		}catch(Exception e){
			throw new PortalException(PortalException.DB_INSERTIION_ERROR);
		}
	}
	public List<BranchCreditsDetails> getBranchTableData() {
		// TODO Auto-generated method stub
		Query query = getCurrentSession().createQuery("from Branch_Credits_Details where processedStatus is null");
		@SuppressWarnings("unchecked")
		List<BranchCreditsDetails> resultList = query.list();
		return resultList;
	}

	public boolean updateBranchCreditStatus(String id, String flag) {
		Query query = getCurrentSession2().createQuery("update BranchCreditsDetails set processedStatus = :pStatus" + " where branchEventKey = :branchEvtKey");
		query.setParameter("pStatus", flag);
		query.setParameter("branchEvtKey", id);
		int result = query.executeUpdate();
		return result == 1 ? true : false;
	}
	
	public boolean updateCollectPayStatus(Long id, String flag, String pRef,String failure_reason,java.util.Date updAt , String updId,Long serNo) {
		if(flag.equals("Y")) {
			try{
				Query query = getCurrentSession2().createQuery("update ExcelArchiveTable e set e.processSucCnt = e.processSucCnt + 1 where e.serNo = " + id);
				int result = query.executeUpdate();
			}catch(Exception e) {
				e.printStackTrace();
			}
		} else {
			try{
				Query query = getCurrentSession2().createQuery("update ExcelArchiveTable e set e.processFailCnt = e.processFailCnt + 1 where e.serNo = " + id);
				int result = query.executeUpdate();
			}catch(Exception e) {
				e.printStackTrace();
			}
		}
		Query query = getCurrentSession2().createQuery("update CollectPayTable set status = :pStatus, paymentReference = :pRef,failure_reason = :failure_reason,Last_edited_by = :upd_id  , Last_edited_at = :upd_at where serNo = :ser_no and  fileSerNum = " + id)
		.setParameter("pStatus", flag)
		.setParameter("pRef", pRef)
		.setParameter("failure_reason",failure_reason)
		.setParameter("upd_id", updId)
		.setDate("upd_at", updAt)
		.setParameter("ser_no", serNo);
		int result = query.executeUpdate();
		return result == 1 ? true : false;
	}
	//TODO
	public List<BulkTranCreditTable> fetchPendBulkTranCreditReq(String instn_id 
			,Long ser_no,String status){
		Query query = getCurrentSession2().createQuery("from BulkTranCreditTable where "
				+ " status = :status and  file_ser_no = :ser_no and merchant_id = :merch_id ")
				.setParameter("status", status)
				.setParameter("ser_no", ser_no)
				.setParameter("merch_id", instn_id);
		List<BulkTranCreditTable> resultList = query.list();
		return resultList;
	}
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description:update school bulk collect table after raising the request to pg  
     * */
	public boolean updateBulkTranCreditReq(Long id, String flag, String pRef,java.sql.Date date, String upd_id,String Failure_reason, String invId,String short_url) {
		Query query = getCurrentSession2().createQuery("update BulkTranCreditTable set status = :pStatus, payment_reference = :pRef ,"
				+ " invoice_id = :inv_id ,last_edited_by = :upd_id, last_edited_at = :upd_at,FAILURE_REASON = :fail_reason ,"
				+ "short_url = :short_url where SER_NO = " + id);
		query.setParameter("pStatus", flag);
		query.setParameter("pRef", pRef);
		query.setParameter("upd_at", date);
		query.setParameter("upd_id", upd_id);
		query.setParameter("fail_reason", Failure_reason);
		query.setParameter("inv_id",  invId);
		query.setParameter("short_url",  short_url);
		int result = query.executeUpdate();
		return result == 1 ? true : false;
	}

	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description:update school bulk collect table after raising the request to pg  
     * */
	public boolean updateSchoolCollectPayStatus(Long id, String flag, String pRef,java.sql.Date date, String upd_id,String Failure_reason, String invId,String short_url) {
		Query query = getCurrentSession2().createQuery("update FeeMasterTable set status = :pStatus, payment_reference = :pRef , invoice_id = :inv_id ,last_edited_by = :upd_id, last_edited_at = :upd_at,FAILURE_REASON = :fail_reason ,short_url = :short_url where SER_NO = " + id);
		query.setParameter("pStatus", flag);
		query.setParameter("pRef", pRef);
		query.setParameter("upd_at", date);
		query.setParameter("upd_id", upd_id);
		query.setParameter("fail_reason", Failure_reason);
		query.setParameter("inv_id",  invId);
		query.setParameter("short_url",  short_url);
		int result = query.executeUpdate();
		return result == 1 ? true : false;
	}
	 /**
     * @Author : Shyamdew k
     * @since :October 09,2017
     * Description:update fee master table when recieved status from pg  
     * */
	 public boolean updateFeeStatusOnPGResponse(String flag, String pRef,java.sql.Date date, String updId,String merchantId,String payMode) {
		Query query = getCurrentSession2().createQuery("update FeeMasterTable set STATUS = :pStatus,last_edited_by = :upd_id, last_edited_at = :upd_at, pay_mode = :pay_mode,payment_date = :payment_date  where  payment_reference = :pRef and instn_id = :merch_id ");
		query.setParameter("pStatus", flag);
		query.setParameter("pRef", pRef);
		query.setParameter("upd_at", date);
		query.setParameter("upd_id", updId);
		query.setParameter("pay_mode", payMode);
		query.setParameter("merch_id", merchantId);
		query.setParameter("payment_date", date);
		int result = query.executeUpdate();
		return result == 1 ? true : false;
	}
	 /**
     * @Author : Nischal
     * @since :April 12,2017
     * Description:update school bulk collect table when recived status from pg  
     * */
	 public boolean updateFeeMasterTableOnPGResponse(String flag, String pRef,java.sql.Date date, String updId,String merchantId,String payMode) {
		Query query = getCurrentSession2().createQuery("update FeeMasterTable set STATUS = :pStatus,last_edited_by = :upd_id, last_edited_at = :upd_at, pay_mode = :pay_mode,payment_date = :payment_date  where  payment_reference = :pRef and school_id = :merch_id ");
		query.setParameter("pStatus", flag);
		query.setParameter("pRef", pRef);
		query.setParameter("upd_at", date);
		query.setParameter("upd_id", updId);
		query.setParameter("pay_mode", payMode);
		query.setParameter("merch_id", merchantId);
		query.setParameter("payment_date", date);
		int result = query.executeUpdate();
		return result == 1 ? true : false;
	}
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description:update create user record 
     * */
	public boolean updateCreateUserStatus(Long id, String flag,java.sql.Date date, String upd_id,String Failure_reason) {
		Query query = getCurrentSession2().createQuery("update BulkAddUser set STATUS = :pStatus,last_edited_by = :upd_id, last_edited_at = :upd_at,FAILURE_REASON = :fail_reason  where SER_NO = " + id);
		query.setParameter("pStatus", flag);
		query.setParameter("upd_at", date);
		query.setParameter("upd_id", upd_id);
		query.setParameter("fail_reason", Failure_reason);
		int result = query.executeUpdate();
		return result == 1 ? true : false;
	}
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description:update school bulk collect table after raising the request to pg  
     * */
	public boolean SetDSchoolCollectPayReq(String flag,java.sql.Date date, String upd_id,String Failure_reason ,String serNoList,String SchoolId) {
		String[] strListArray   = 	serNoList.split(Pattern.quote(","));
		Long[] serListArray   =  new Long[strListArray.length];
		for(int i=0;i<strListArray.length;i++){
			serListArray[i] =  Long.parseLong(strListArray[i]);
			log.info("ser no found "+serListArray[i]);
		}
		try{
			Query query = getCurrentSession2().createQuery("update FeesComponentTable set STATUS = :pStatus,last_edited_by = :upd_id, last_edited_at = :upd_at,FAILURE_REASON = :fail_reason  where STATUS = 'N' and school_id = :sch_id and ser_no in (:ser_list) ")
				.setParameter("pStatus", flag)
				.setParameter("upd_at", date)
				.setParameter("upd_id", upd_id)
				.setParameter("fail_reason", Failure_reason)
				.setParameter("sch_id", SchoolId)
				.setParameterList("ser_list", serListArray);
		int result = query.executeUpdate();
		return result > 0 ? true : false;
		}catch(Exception e ){
			e.printStackTrace();
			return false;
		}
	}
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description:update school bulk collect table after raising the request to pg  
     * */
	public boolean updatePendFeeData(java.sql.Date updDate, String upd_id ,String serNo,String SchoolId,Double fees , java.sql.Date exp_date, Date sql_over_due) {
		try{
			Query query = getCurrentSession2().createQuery("update "
					+ "FeesComponentTable set last_edited_by = :upd_id,"
					+ " last_edited_at = :upd_at,fees = :fee , exp_date = :exp_date ,"
					+ " over_due_date = :over_due_date where STATUS = 'N'"
					+ " and school_id = :sch_id and ser_no = :ser_no ")
				.setParameter("upd_at", updDate)
				.setParameter("upd_id", upd_id)
				.setParameter("fee", fees)
				.setParameter("exp_date", exp_date)
				.setParameter("over_due_date",sql_over_due )
				.setParameter("ser_no",Long.parseLong(serNo))
				.setParameter("sch_id", SchoolId);
		int result = query.executeUpdate();
		return result > 0 ? true : false;
		}catch(Exception e ){
			e.printStackTrace();
			return false;
		}
	}
	
	/*
     * Author : Nischal
     * DATE:September 16,2016
     * Description:update school bulk collect table after raising the request to pg  
     * */
	public boolean SetFCTTableStatus(String flag,
			long mSerNo,String serList,java.sql.Date date, String upd_id,String Failure_reason) {
		try{
			Query query;

			if(serList == null){
				query = getCurrentSession2().createQuery("update FeesComponentTable set STATUS = :pStatus,"
						+ " last_edited_by = :upd_id, last_edited_at = :upd_at,FAILURE_REASON = :fail_reason "
						+ " where STATUS = :raised_fee and mser_no = :mserNo")
						.setParameter("pStatus", flag)
						.setParameter("upd_at", date)
						.setParameter("upd_id", upd_id)
						.setParameter("fail_reason", Failure_reason)
						.setParameter("mserNo", mSerNo)
						.setParameter("raised_fee", Constants.RAISED_FEE);
			}else{
				String[] strListArray   = 	serList.split(Pattern.quote("|"));
				Long[] serListArray   =  new Long[strListArray.length];
				for(int i=0;i<strListArray.length;i++){
					serListArray[i] =  Long.parseLong(strListArray[i]);
				}
				query = getCurrentSession2().createQuery("update FeesComponentTable set mser_no = :mserNo,"
						+ " STATUS = :pStatus,"
						+ "last_edited_by = :upd_id, last_edited_at = :upd_at "
						+ " where STATUS = 'N' and ser_no in (:ser_list) ")
						.setParameter("pStatus", flag)
						.setParameter("upd_at", date)
						.setParameter("upd_id", upd_id)
						.setParameter("mserNo", mSerNo)
						.setParameterList("ser_list", serListArray);

			}
			int result = query.executeUpdate();
			log.debug("updated result"+result);
			return result > 0 ? true : false;
		}catch(Exception e){
			e.printStackTrace();
			return false;
		}

	}

	
	public ArrayList<FeeComponentListDTO> fetchGroupedReq(String created_by,String sch_id,double lowerLimt,double upperLimt){
		try{
				Query query = getCurrentSession2().createSQLQuery("SELECT admission_No as adm_no,"
					+ " Expiry_date as exp_date, SUM(Fees) AS Invoice_amt,"
					+ "LISTAGG(ser_no, '|') within group (order by ser_no) as ser_no_list,"
					+ "LISTAGG(Fee_type, '|') within group (order by Fee_type) as fee_type_list ,"
					+ " over_due_date as over_due_date,late_fee_appl_flag as late_fee_flag FROM FCT	WHERE Status= 'N' and "
					+ "school_id = :sch_id and Fees >="+lowerLimt+"  and Fees <"+upperLimt
					+ " GROUP BY  admission_No,Expiry_date,over_due_date,late_fee_appl_flag")
					.addScalar("adm_no",StandardBasicTypes.STRING)
					.addScalar("exp_date",StandardBasicTypes.DATE)
					.addScalar("Invoice_amt",StandardBasicTypes.BIG_DECIMAL)
					.addScalar("ser_no_list",StandardBasicTypes.STRING)
					.addScalar("fee_type_list",StandardBasicTypes.STRING)
					.addScalar("over_due_date",StandardBasicTypes.DATE)
					.addScalar("late_fee_flag",StandardBasicTypes.CHARACTER)
					.setParameter("sch_id", sch_id);
			List<Object[]> fetchList = query.list();
			ArrayList<FeeComponentListDTO> fetchedList =  new ArrayList<FeeComponentListDTO>() ; 
			for(Object[] row : fetchList) {
				FeeComponentListDTO feeList = new FeeComponentListDTO();
				feeList.setAdmissionNo(row[0].toString());
				feeList.setExpiryDate((Date) row[1]);
				BigDecimal sum = (BigDecimal) row[2];
				feeList.setTotalFeeAmt(sum.doubleValue());
				feeList.setSerNoList(row[3].toString());
				feeList.setFeeTypeList(row[4].toString());
				feeList.setOverDueDate((Date) row[5]);
				feeList.setLateFeeApplFlag((Character)row[6]);
				log.info("fee list created "+ feeList.toString());
				fetchedList.add(feeList);
			}
			return fetchedList;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	//TODO
	public List<FMTJoinFCT> fetchAllCompletedFees(java.sql.Date fromDate ,java.sql.Date toDate,String schId,String status){
		String[] strListArray   = 	status.split(Pattern.quote(","));
		Query query = getCurrentSession2().createQuery("from FMTJoinFCT where status in (:status) and  payment_date >= :from_date and payment_date <  :to_date and school_id = :sch_id order by payment_date")
				.setDate("from_date", fromDate)
				.setDate("to_date", toDate)
				.setParameter("sch_id", schId)
				.setParameterList("status", strListArray);
		List<FMTJoinFCT> resultList = query.list();
		return resultList;
	}
	
	public List<FMTJoinFCT> fetchAllPendingFees(String schId,String admNo){
		Query query	 = getCurrentSession2().createQuery("from FMTJoinFCT where status='Y' and  admission_no = :admNo  and school_id = :sch_id and expiry_date > sysdate")
				.setParameter("sch_id", schId)
				.setParameter("admNo", admNo);
		List<FMTJoinFCT> resultList = query.list();
		return resultList;
	}
	public List<FeeMasterTable> fetchFeeData(String payRef,String instnId){
		Query query = getCurrentSession2().createQuery("from FeeMasterTable where payment_reference = :pay_ref and school_id  = :sch_id")
				.setParameter("pay_ref", payRef)
				.setParameter("sch_id", instnId);
		List<FeeMasterTable> resultList = query.list();
		return resultList;
	}
	public Boolean updateFeeAddnlData(String payRef,String instnId,String addnl_info,String payMode,java.sql.Date date, String upd_id,java.sql.Date payment_date,String status){
		Query query = getCurrentSession2().createQuery("update FeeMasterTable set status = :status, addnl_info = :addnl_info,pay_mode = :pay_mode ,last_edited_by = :upd_id, last_edited_at = :upd_at,payment_date = :payment_date where payment_reference = :pay_ref and school_id  = :sch_id ")
				.setParameter("pay_ref", payRef)
				.setParameter("sch_id", instnId)
				.setParameter("upd_at", date)
				.setParameter("upd_id", upd_id)
				.setParameter("addnl_info", addnl_info)
				.setParameter("pay_mode", payMode)
				.setParameter("status", status)
				.setParameter("payment_date",payment_date);
		int result = query.executeUpdate();
		return result > 0 ? true : false;
	}
	public Boolean modifyFeesData(String status,Double fee,
			String fee_types,java.sql.Date exp_date,java.sql.Date over_due_date,
			String payRef,java.sql.Date date, String upd_id,String instnId,Long serNo){
		Query query = getCurrentSession2().createQuery("update FeeMasterTable set "
				+ "status = :status,fees = :fee,fee_list = :fee_types , "
				+ "expiry_date = :exp_date,over_due_date = :over_due_date,"
				+ "payment_reference = :payRef ,last_edited_by = :upd_id, "
				+ "last_edited_at = :upd_at where "
				+ "school_id  = :sch_id and ser_no = :ser_no")
				.setParameter("status", status)
				.setParameter("fee", fee)
				.setParameter("fee_types", fee_types)
				.setDate("exp_date", exp_date)
				.setDate("over_due_date", over_due_date)
				.setParameter("payRef", payRef)
				.setParameter("upd_id", upd_id)
				.setParameter("upd_at", date)
				.setParameter("sch_id", instnId)
				.setParameter("ser_no",serNo);
		int result = query.executeUpdate();
		return result > 0 ? true : false;
	}
	public Boolean modifyFeeData(String status,Double fee,
			java.sql.Date exp_date,java.sql.Date over_due_date,java.sql.Date date,
			String upd_id,String instnId,Long serNo){
		Query query = getCurrentSession2().createQuery("update FeesComponentTable set "
				+ "status = :status,fees = :fee, "
				+ "expiry_date = :exp_date,over_due_date = :over_due_date,"
				+ "last_edited_by = :upd_id, "
				+ "last_edited_at = :upd_at where "
				+ "school_id  = :sch_id and ser_no = :ser_no")
				.setParameter("status", status)
				.setParameter("fee", fee)
				.setDate("exp_date", exp_date)
				.setDate("over_due_date", over_due_date)
				.setParameter("upd_id", upd_id)
				.setParameter("upd_at", date)
				.setParameter("sch_id", instnId)
				.setParameter("ser_no",serNo);
		int result = query.executeUpdate();
		return result > 0 ? true : false;
	}

	public List<FeeMasterTable> fetchExpFees(String expDateStr,String inclList,String exclList,String payRef) throws ParseException{
		java.sql.Date expDate = null;
		if(expDateStr == null|| expDateStr == ""  || expDateStr.trim().isEmpty()){
			expDate = new java.sql.Date(System.currentTimeMillis());
		}else{
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.LATE_FEE_EXP_DATE_FORMAT);
			expDate = new java.sql.Date(sdf.parse(expDateStr).getTime());
		}
		Query query;
		if(payRef != null && !payRef.trim().isEmpty()){
			query = getCurrentSession2().createQuery("from FeeMasterTable where "
					+ "expiry_date < :exp_date and expiry_date < over_due_date and status = 'Y' and payment_reference = :pay_ref and late_fee_appl_flag = 'Y'")
					.setDate("exp_date", expDate)
					.setParameter("pay_ref", payRef);
		}else {
			String[] inclListArray;
			String[] exclListArray;
			if(inclList != null && !inclList.trim().isEmpty()){
				inclListArray   = 	inclList.split(Pattern.quote("|"));
			}else{
				inclListArray   = null;
			}
			if(exclList != null && !exclList.trim().isEmpty()){
				exclListArray   = 	exclList.split(Pattern.quote("|"));
			}else{
				exclListArray   = null;
			}
			if(inclListArray !=null && exclListArray!= null){
				query = getCurrentSession2().createQuery("from FeeMasterTable where "
					+ "expiry_date < :exp_date and expiry_date < over_due_date and status = 'Y' and "
					+ " school_id in (:incl_list) and school_id not in (:excl_list) and late_fee_appl_flag = 'Y' ")
					.setDate("exp_date", expDate)
					.setParameterList("incl_list", inclListArray)
					.setParameterList("excl_list", exclListArray);
			}else if(inclListArray !=null){
				query = getCurrentSession2().createQuery("from FeeMasterTable where "
						+ "expiry_date < :exp_date and expiry_date < over_due_date and status = 'Y' and "
						+ " school_id in (:incl_list) and late_fee_appl_flag = 'Y'")
						.setDate("exp_date", expDate)
						.setParameterList("incl_list", inclListArray);
			}else if (exclList != null){
				query = getCurrentSession2().createQuery("from FeeMasterTable where "
						+ "expiry_date < :exp_date and expiry_date < over_due_date and status = 'Y' and "
						+ " school_id not in (:excl_list) and late_fee_appl_flag = 'Y'")
						.setDate("exp_date", expDate)
						.setParameterList("excl_list", exclListArray);
			}else {
				query = getCurrentSession2().createQuery("from FeeMasterTable where "
						+ "expiry_date < :exp_date and expiry_date < over_due_date and status = 'Y' and late_fee_appl_flag = 'Y'")
						.setDate("exp_date", expDate);
			}
		}
		log.info("query "+query.toString());
		@SuppressWarnings("unchecked")
		List<FeeMasterTable> resultList = query.list();
		return resultList;
	}
	
	public FeesComponentTable fetchLateFeeData(Long mSerNo,String feeType){
		Query query = getCurrentSession2().createQuery("from FeesComponentTable where mser_no = :mser_no and fee_type = :fee_type")
				.setParameter("mser_no", mSerNo)
				.setParameter("fee_type", feeType);
		FeesComponentTable subFeeData = (FeesComponentTable) query.uniqueResult();
		return subFeeData;
	}
	public List<FeeMasterTable> fetchPendFeeData(String admNo,String merchantId,String name,String gPhoneNo){
		Query query;
		    java.util.Date expDate = new java.util.Date(System.currentTimeMillis());
	        SimpleDateFormat sdf = new SimpleDateFormat(Constants.SQL_DATE_FORMAT_J);
	        String expDateStr =  sdf.format(expDate);
	   if(gPhoneNo !=null && !gPhoneNo.trim().isEmpty()){
				query = getCurrentSession2().createQuery("from FeeMasterTable where status = 'Y' and  school_id  = :sch_id and guardian_phone_no = :g_phone_no and expiry_date > to_date ( ' "+expDateStr+"','"+Constants.SQL_DATE_FORMAT+"')")
						.setParameter("sch_id", merchantId)
						.setParameter("g_phone_no",gPhoneNo);
	   }else if(admNo !=null && !admNo.trim().isEmpty()){
			query = getCurrentSession2().createQuery("from FeeMasterTable where status = 'Y' and  school_id  = :sch_id and admission_no = :admNo  and expiry_date > to_date ( ' "+expDateStr+"','"+Constants.SQL_DATE_FORMAT+"')")
					.setParameter("sch_id", merchantId)
					.setParameter("admNo", admNo);
		}else{
			query = getCurrentSession2().createQuery("from FeeMasterTable where status = 'Y' and  school_id  = :sch_id and UPPER(name) like :name and expiry_date > to_date ( ' "+expDateStr+"','"+Constants.SQL_DATE_FORMAT+"')")
					.setParameter("sch_id", merchantId)
					.setParameter("name","%"+name.toUpperCase()+"%");
		}
		List<FeeMasterTable> resultList = query.list();
		return resultList;
	}
	
	public List<FeesComponentTable> fetchFeesData(Long mSerNo,String instnId){
		Query query = getCurrentSession2().createQuery("from FeesComponentTable where mser_no = :mser_no and school_id  = :sch_id")
				.setParameter("mser_no", mSerNo)
				.setParameter("sch_id", instnId);
		List<FeesComponentTable> resultList = query.list();
		return resultList;
	}
	
	public ArrayList<MerchPayoutList> fetchPendMercPayoutRecs(Date payoutDateStart,Date payoutDateEnd,String bankAcctId){
		String whereClause = "";
		Query query = null;
		if(payoutDateStart != null){
			whereClause += " and BPI.payout_for_date >= :payout_for_date_start";
		}
		if(payoutDateEnd != null){
			whereClause += " and BPI.payout_for_date < :payout_for_date_end";
		}
		if(bankAcctId != null){
			whereClause += " and BPI.bank_acct_id = :bank_acct_id";
		}
		query = getCurrentSession().createSQLQuery("select bpi.*,MEMT.name as merch_name, "
				+ " MBT.BENE_NAME as bene_name,MEMT.MERCHANT_ID AS merch_id from BPI bpi "
				+ " inner join EXT_PAYMENT_INFO_FILE EPIF on EPIF.urn = BPI.MERCHANT_PAYOUT_REFERENCE "
				+ " inner join MPT on EPIF.instn_id = mpt.merchant_id "
				+ " inner join Merchant_Master_Table MEMT on MEMT.merchant_id = EPIF.instn_id "
				+ " left outer join MERCHANT_BENE_TABLE MBT on MBT.bene_id = BPI.instn_id "
				+ " and MBT.merchant_id = EPIF.instn_id "
				+ " where (BPI.status_flg is null or "
				+ "BPI.status_flg = :status_flg)  and nvl(mpt.block_payout_flg,' ') !='Y' "+whereClause)
				.addEntity("bpi", BPI.class)
				.addScalar("merch_name",StandardBasicTypes.STRING)
				.addScalar("bene_name",StandardBasicTypes.STRING)
				.addScalar("merch_id",StandardBasicTypes.STRING)
				.setParameter("status_flg", " ");
		if(payoutDateStart != null){
			query.setDate("payout_for_date_start", payoutDateStart);
		}
		if(payoutDateEnd != null){
			query.setDate("payout_for_date_end", payoutDateEnd);
		}
		if(bankAcctId != null){
			query.setParameter("bank_acct_id", bankAcctId);
		}
		try{
			List<Object[]> txns = query.list();
			ArrayList<MerchPayoutList> merchPayoutList = new ArrayList<MerchPayoutList>();
			BeanUtilsBean.getInstance().getConvertUtils().register(false, false, 0);
			for(Object[] row : txns){
				MerchPayoutList merchDtls = new MerchPayoutList();
				BPI bpi = (BPI) row[0];
				log.info("BPI data "+bpi.toString());
				BeanUtils.copyProperties(merchDtls,bpi);
				log.info("copied merchDtls"+merchDtls.toString());
				String merchName = (String) row[1];
				String beneName = (String) row[2];
				merchDtls.setMerchId((String) row[3]);
				if(merchDtls.getMerchId().equals(bpi.getInstn_id())){
					merchDtls.setBeneName(merchName);
				}else{
					if(beneName!=null && !beneName.trim().isEmpty()){
						merchDtls.setBeneName(beneName);
					}else{
						merchDtls.setBeneName(merchDtls.getMerchId()+"__"+bpi.getInstn_id());
					}
				}
				merchDtls.setMerchName(merchName);
				log.info("fetched merchDtls"+merchDtls.toString());
				merchPayoutList.add(merchDtls);
			}
			return merchPayoutList;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	public ArrayList<BankPayoutDtlsList> fetchBankPayoutDtls(Date payoutDateStart,Date payoutDateEnd){
		String whereClause = "";
		Query query = null;
		if(payoutDateStart != null){
			whereClause += " and bpi.payout_for_date >= :payout_for_date_start";
		}
		if(payoutDateEnd != null){
			whereClause += " and bpi.payout_for_date < :payout_for_date_end";
		}
		query = getCurrentSession().createSQLQuery("select BAM.BANK_ACCT_ID as bank_acct_id, "
				+ " sum(BPI.PAYMENT_AMT*CASE WHEN BPI.PAYMENT_AMT_DR_CR_IND = 'D' THEN -1 ELSE 1 END) AS tot_amt, "
				+ " sum(BPI.ADJ_AMT*CASE WHEN BPI.ADJ_AMT_DR_CR_IND = 'D' THEN -1 ELSE 1 END) AS adj_amt, "
				+ " count(BPI.PAYMENT_AMT) as count, BAM.BANK_ID as bank_id,BAM.ACCT_TYPE as acct_type, "
				+ " BAM.BANK_ACCT_NUMBER as acct_no, BAM.chk_bal_enabled as chk_bal_enabled "
				+ " from BPI inner join BAM on BPI.BANK_ACCT_ID = BAM.BANK_ACCT_ID "
				+ " inner join EPIF on EPIF.urn = BPI.MERCHANT_PAYOUT_REFERENCE "
				+ " inner join MPT on EPIF.instn_id = mpt.merchant_id where "
				+ " (bpi.status_flg is null or bpi.status_flg = :status_flg) and nvl(mpt.block_payout_flg,' ') !='Y' "+whereClause
				+ " group by BAM.BANK_ACCT_ID,"
				+ " BAM.BANK_ACCT_NUMBER,BAM.BANK_ID,BAM.ACCT_TYPE,BAM.chk_bal_enabled ")
				  .addScalar("bank_acct_id",StandardBasicTypes.STRING)
				  .addScalar("tot_amt",StandardBasicTypes.DOUBLE)
				  .addScalar("adj_amt",StandardBasicTypes.DOUBLE)
				  .addScalar("count",StandardBasicTypes.INTEGER)
				  .addScalar("bank_id",StandardBasicTypes.STRING)
				  .addScalar("acct_type",StandardBasicTypes.CHARACTER)
				  .addScalar("acct_no",StandardBasicTypes.STRING)
				  .addScalar("chk_bal_enabled",StandardBasicTypes.CHARACTER)
				  .setParameter("status_flg", " ");
		if(payoutDateStart != null){
			query.setDate("payout_for_date_start", payoutDateStart);
		}
		if(payoutDateEnd != null){
			query.setDate("payout_for_date_end", payoutDateEnd);
		}
		try{
			List<Object[]> txns = query.list();
			ArrayList<BankPayoutDtlsList> bankList = new ArrayList<BankPayoutDtlsList>();
			for(Object[] row : txns){
				BankPayoutDtlsList bankDtls = new BankPayoutDtlsList();
				bankDtls.setBankAcctId((String) row[0]);
				bankDtls.setTxnAmt((Double)row[1]);
				bankDtls.setAdjAmt((Double)row[2]);
				bankDtls.setNoOfTxns((Integer)row[3]);
				bankDtls.setBankId((String) row[4]);
				bankDtls.setBankAcctType(String.valueOf((Character) row[5]));
				bankDtls.setBankAcctNum((String) row[6]);
				bankDtls.setChkBalanceEnabled((Character) row[7]);
				bankDtls.setTotAmt(bankDtls.getTxnAmt()+bankDtls.getAdjAmt());
				log.debug("A row fetched "+bankDtls.toString());
				bankList.add(bankDtls);
			}
			return bankList;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	public Boolean updateBranchCred(String branchKey){

		Query query1 = getCurrentSession().createQuery("update Branch_Credits_Details set processedStatus = :pStatus" + " where branchEventKey = :branchEvtKey");
		query1.setParameter("pStatus", "Y");
		query1.setParameter("branchEvtKey", branchKey);
		int result = query1.executeUpdate();
		if(result==1){
			return true;
		}else{
			return  false;
		}
	}
	public Boolean updateDCTRecord(String type,
			String key1,String key2,String key3,Integer keyn1,Integer keyn2,
			java.util.Date expDate, String data,Integer modCount, String updId,
			java.util.Date updAt) throws PortalException{
		String whereClause = "";
		if(key1 == null){
			whereClause +=" key1 is null and ";
		}else{
			whereClause +=" key1 = :key1 and ";
		}
		if(key2 == null){
			whereClause +=" key2 is null and ";
		}else{
			whereClause +=" key2 = :key2 and ";
		}
		if(key3 == null){
			whereClause +=" key3 is null and ";
		}else{
			whereClause +=" key3 = :key3 and ";
		}
		if(keyn1 == null){
			whereClause +=" keyn1 is null and ";
		}else{
			whereClause +=" keyn1 = :keyn1 and ";
		}
		if(keyn2 == null){
			whereClause +=" keyn2 is null and ";
		}else{
			whereClause +=" keyn2 = :keyn2 and ";
		}
		Query query = getCurrentSession().createQuery("update DataCacheTable set data = :data,"
				+ "mod_count = :mod_count,expiry_date = :exp_date,"
				+ "Last_edited_by = :updId,Last_edited_at = :updAt"
				+ " where "+whereClause+" type = :type and mod_count = :ex_mod_count")
				.setParameter("data", data)
				.setParameter("mod_count", modCount+1)
				.setDate("exp_date", expDate)
				.setParameter("updId", updId)
				.setDate("updAt", updAt)
				.setParameter("type", type)
				.setParameter("ex_mod_count", modCount);
		if(key1!=null){
			query.setParameter("key1",key1);
		}
		if(key2!=null){
			query.setParameter("key2",key2);
		}
		if(key3!=null){
			query.setParameter("key3",key3);
		} 
		if(keyn1!=null){
			query.setParameter("keyn1",keyn1);
		} 
		if(keyn2!=null){
			query.setParameter("keyn2",keyn2);
		}
		log.info("updating DCT "+query.toString());
	    int result =  query.executeUpdate();
		return result == 1 ? true : false;
	}

	public List<DataCacheTable> fetchFromDCT(String type,
			String key1,String key2,String key3,Integer keyn1,Integer keyn2,
			String numericCriteria) throws PortalException{
		String whereClause = "";
		Query query ;
		if(key1 != null){
			whereClause +=" key1 =:key1 and ";
		}
		if(key2 != null){
			whereClause +=" key2 =:key2 and ";
		}
		if(key3 != null){
			whereClause +=" key3 =:key3 and ";
		}
		if(keyn1!=null){
			if(numericCriteria.equals(Constants.EQUI_COMPARE)){
				whereClause +=" keyn1 = :keyn1  and ";
			}else if(numericCriteria.equals(Constants.RANGE_COMPARE)){
				whereClause +=" keyn1 >= :keyn1  and ";
			}else{
				throw new  PortalException(PortalException.NOT_SETUP);
			}
		}
		if(keyn2!=null){
			if(numericCriteria.equals(Constants.EQUI_COMPARE)){
				whereClause +=" keyn2 = :keyn2  and ";
			}else if(numericCriteria.equals(Constants.RANGE_COMPARE)){
				whereClause +=" keyn2 < :keyn2  and ";
			}else{
				throw new  PortalException(PortalException.NOT_SETUP);
			}
		}
		
		java.util.Date date = new Date(System.currentTimeMillis());
		query = getCurrentSession().createQuery("from DataCacheTable where type = :type and "+whereClause+" expiry_date > :exp_date")
				.setParameter("type", type)
				.setDate("exp_date", date);
		if(key1!=null){
			query.setParameter("key1",key1);
		}
		if(key2!=null){
			query.setParameter("key2",key2);
		}
		if(key3!=null){
			query.setParameter("key3",key3);
		} 
		if(keyn1!=null){
			query.setParameter("keyn1",keyn1);
		} 
		if(keyn2!=null){
			query.setParameter("keyn2",keyn2);
		}
		log.info("fetching DCT data from this query "+query.toString());
		List<DataCacheTable> resultList = query.list();
		return resultList;
	}

	public List<String> getAllBranchTableKeys()
	{
		Criteria  criteria  =getCurrentSession().createCriteria(BranchCreditsDetails.class);
		criteria.setProjection(Projections.property("branchEventKey")); //Projections.property is used to retrieve specific columns
		List<String> list = criteria.list();
		return list;
	}
	public String insertMerchantLeads(LeadsMerchantDTO leads) throws PortalException {
		Merchant_leads_details merchant_leads_details= new Merchant_leads_details();
		merchant_leads_details.setmsg_id(GenerateMsgId.generate());
		merchant_leads_details.setuser_referred(leads.getuser_referred());
		merchant_leads_details.setcontact_person_name(leads.getcontact_person_name());
		merchant_leads_details.setname_of_business(leads.getname_of_business());
		merchant_leads_details.setmobile_number(leads.getmobile_number());
		merchant_leads_details.setsrc_type(leads.getsrc_type());
		merchant_leads_details.setsrc_ip_address(leads.getsrc_ip_address());
		merchant_leads_details.setLocation(leads.getlocation());
		merchant_leads_details.setdate_time_stamp(leads.getdate_time_stamp());
		try{
			getCurrentSession2().save(merchant_leads_details);
			return merchant_leads_details.getmsg_id();
		}catch(Exception e){
			throw new PortalException(PortalException.DB_INSERTIION_ERROR);
		}
	}
	
	public List<BranchCreditsDetails> getReferralDetails(ReferralEarningsDTO referralEarnings) throws PortalException{
		Query query = getCurrentSession2().createQuery(
				"from Branch_Credits_Details where EVENT_TYPE= :evt_type and MOBILE_NO= :MOBILE_NO and processedStatus = 'Y'");
		query.setParameter("evt_type", "CREDIT_CONVERSION");
		query.setParameter("MOBILE_NO", referralEarnings.getUserId());
		@SuppressWarnings("unchecked")
		List<BranchCreditsDetails> resultList = query.list();
		return resultList;
	}
	
	public List<wallet_account_master>	fetch_wallet_status(FetchCard_ListonStatus ioMessage){
	    if(ioMessage.getReq_wallet_list()==null || ioMessage.getReq_wallet_list()=="" || ioMessage.getReq_wallet_list().trim().isEmpty() ){
			Query query = getCurrentSession().createQuery(
					"from wallet_account_master where INSTN_ID= :instn_id and ACCT_STATUS= :status ");
			query.setParameter("instn_id",ioMessage.getInstn_id());
			query.setParameter("status", ioMessage.getWallet_Status());
			@SuppressWarnings("unchecked")
			List<wallet_account_master> resultList = query.list();
			return resultList;
	    }else{
	    	List<String> Str_list = Arrays.asList(ioMessage.getReq_wallet_list().split(Pattern.quote(",")));
	    		Query query = getCurrentSession().createQuery(
	    				"from wallet_account_master where INSTN_ID= :instn_id and WALLET_FMT_ID in (:wallet_ids)");
	    		query.setParameter("instn_id",ioMessage.getInstn_id());
	    		query.setParameterList("wallet_ids", Str_list);
	    		@SuppressWarnings("unchecked")
	    		List<wallet_account_master> resultList = query.list();
	    	return resultList;
	    }
    }
	public String getStoreName(String store_id,String merch_id) {
		if(store_id != null){
	         Query query = getCurrentSession().createSQLQuery("select STORE_NAME as storeName"+
	         		 " from MERCHANT_STORE_TABLE where STORE_ID = :storeID and merc_id = :mercID")
	                         .addScalar("storeName",StandardBasicTypes.STRING)
	                         .setParameter("mercID", merch_id)
	         				 .setParameter("storeID", store_id);
	         String store_name = null;
	         try{
	        	 store_name = (String)query.uniqueResult();
	        	 return store_name; 
	         }
	         catch(Exception e){
	        	 e.printStackTrace();
	        	 return null;
	         }
		}
		return null;
	}
	public String getInstnName(String instnID) {
		if(instnID != null){
		Query query = getCurrentSession().createSQLQuery("select NAME as instnName"+
										" from MERCHANT_MASTER_TABLE where MERCHANT_ID = :merchantID")
										.addScalar("instnName",StandardBasicTypes.STRING)
										.setParameter("merchantID", instnID);
		String merchant_name = null;
		try{
			merchant_name = (String)query.uniqueResult();
			if(!CommonUtil.isSet(merchant_name))
			{
				Query inmtquery = getCurrentSession().createSQLQuery("select NAME as name"+
						" from INMT where institution_id = :merchantID")
						.addScalar("name",StandardBasicTypes.STRING)
						.setParameter("merchantID", instnID);
				merchant_name = (String)inmtquery.uniqueResult();
			}
			return merchant_name;
    	}
		catch(Exception e){
			return null;
    	}
		}
		return null;
	}
	public Character getInstnNotifFlag(String instnID) {
		if(instnID != null){
		Query query = getCurrentSession().createSQLQuery("select NOTIFY_FLG as flag"+
										" from MERCHANT_MASTER_TABLE where MERCHANT_ID = :merchantID")
										.addScalar("flag",StandardBasicTypes.CHARACTER)
										.setParameter("merchantID", instnID);
		Character flag = null;
		try{
			flag = (Character)query.uniqueResult();
			log.info("FETCHED"+flag);
			return flag;
    	}
		catch(Exception e){
			return null;
    		}
		}
		return null;
	}
	public boolean check_allowed_split_payment(String merchant_id){
		Query query; 
		query = getCurrentSession().createSQLQuery("select split_payout_allowed as split_pay_flag from Merchant_Master_Table"
				+ " where merchant_id=:merch_id")
				.addScalar("split_pay_flag",StandardBasicTypes.CHARACTER)
				.setParameter("merch_id", merchant_id);
		
		Character ch = null;
		try{
			ch = (Character) query.uniqueResult();
		if(ch != null && ch == 'Y'){
			return true;
		}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return false;
		
	}
	public ArrayList<String> getInstnId(String loggedInInstnID,String instnName) {
		if (instnName != null) {
			Query query = null;
			if(isOperations(loggedInInstnID)){
				query = getCurrentSession()
						.createSQLQuery(
								"select MERCHANT_ID as instnId,NAME as name "
										+ " from MERCHANT_MASTER_TABLE where UPPER(NAME) LIKE :merchantName or UPPER(MERCHANT_ID) LIKE :merchantId")
						.addScalar("instnId", StandardBasicTypes.STRING)
						.addScalar("name", StandardBasicTypes.STRING)
						.setParameter("merchantName", "%" + instnName + "%")
						.setParameter("merchantId", instnName + "%");
			}
			else{
				query = getCurrentSession()
						.createSQLQuery(
								"select MERCHANT_ID as instnId,NAME as name "
										+ " from MERCHANT_MASTER_TABLE where (UPPER(NAME) LIKE :merchantName or UPPER(MERCHANT_ID) LIKE :merchantId) "
										+ " and MERCHANT_AGGREGATOR =:loggedId ")
						.addScalar("instnId", StandardBasicTypes.STRING)
						.addScalar("name", StandardBasicTypes.STRING)
						.setParameter("merchantName", "%" + instnName + "%")
						.setParameter("merchantId", instnName + "%")
						.setParameter("loggedId", loggedInInstnID);
			}
			List<Object[]> txns = null;
			ArrayList<String> arrL = new ArrayList<String>();
			try {
				txns = query.list();

				for (Object[] row : txns) {
					if(row[1] == null){
						arrL.add(row[0].toString() + "," + row[0].toString());
					}
					else{
						arrL.add(row[0].toString() + "," + row[1].toString());
					}
				}
				return arrL;
			} catch (Exception e) {
				e.printStackTrace();
				return null;
			}
		}
		return null;
	}
	
	public ArrayList<String> getLegalIdAndName(String instnName) {
		if (instnName != null) {
			Query query = getCurrentSession()
					.createSQLQuery(
							"select LEGAL_ENTITY_ID as instnId,NAME as name "
									+ " from LEGAL_ENTITY_MASTER_TABLE where UPPER(NAME) LIKE :merchantName or UPPER(LEGAL_ENTITY_ID) LIKE :merchantId")
					.addScalar("instnId", StandardBasicTypes.STRING)
					.addScalar("name", StandardBasicTypes.STRING)
					.setParameter("merchantName", "%" + instnName + "%")
					.setParameter("merchantId",  "%" + instnName + "%");
			List<Object[]> txns = null;
			ArrayList<String> arrL = new ArrayList<String>();
			try {
				txns = query.list();

				for (Object[] row : txns) {
					arrL.add(row[0].toString() + "," + row[1].toString());
				}
				return arrL;
			} catch (Exception e) {
				return null;
			}
		}
		return null;
	}
	
	public MerchantInfoDTO processMerchantInfo(MerchantInfoDTO merch, UautDAO uautDAO) {
		if(merch.getSearchType() == 'N') {
			merch.setMerchantName(uautDAO.getInstnName(merch.getMerchantId()));
		}
		else if(merch.getSearchType() == 'I'){
			merch.setId_and_name(uautDAO.getInstnId(merch.getInstnId(),merch.getMerchantName()));
		}//fetch sub-merchant
		else if(!isOperations(merch.getInstnId()) && merch.getSearchType() == 'A'){
			merch.setId_and_name(uautDAO.getSubmerchant(merch.getInstnId()));
		}
		return merch;
	}
	private ArrayList<String> getSubmerchant(String instnId) {
		if(instnId != null && instnId.trim().isEmpty()== false){
			Query query = getCurrentSession()
					.createSQLQuery("select MERCHANT_ID as instnId,NAME as name from "
							+ "MERCHANT_MASTER_TABLE where MERCHANT_AGGREGATOR =:loggedInId ")
					.addScalar("instnId", StandardBasicTypes.STRING)
					.addScalar("name", StandardBasicTypes.STRING)
					.setParameter("loggedInId",instnId);
			List<Object[]> txns = null;
			ArrayList<String> arrL = new ArrayList<String>();
			try {
				txns = query.list();
				for (Object[] row : txns) {
					if(row[1] == null){
						arrL.add(row[0].toString() + "," + row[0].toString());
					}
					else{
						arrL.add(row[0].toString() + "," + row[1].toString());
					}
				}
				return arrL;
			}catch (Exception e) {
				e.printStackTrace();
				return null;
			}
		}
		return null;
	}
	public MerchantInfoDTO fetchLegalEntity(MerchantInfoDTO merch, UautDAO uautDAO) {
		merch.setId_and_name(uautDAO.getLegalIdAndName(merch.getMerchantName()));
		return merch;
		
	}
	
	public OnboardingDashDTO fetchOnboardingDash(OnboardingDashDTO setup) {
		Query query = getCurrentSession().createSQLQuery("select (select count(distinct(created_for)) from Mof where instn_id = :instn_id "
				+ "and user_id = :user_id and verified_flag in ('N', 'S') ) as merch_in_progress_cnt "
				+ ", (select count(distinct(created_for)) from Mof where instn_id = :instn_id and (user_id != :user_id) and verified_flag = :verified and "
				+ " (action=:action1 or (action=:action2 and form_type=:regular) ) ) as merch_verify_cnt, "
				+ "(select count(*) from Mof where instn_id = :instn_id and user_id = :user_id and verified_flag in ('N', 'S') and form_type = :charges) "
				+ "as charge_in_progress_cnt, "
				+ "(select count(*) from Mof where instn_id = :instn_id and (user_id != :user_id) and verified_flag = :verified "
				+ "and form_type = :charges) as charge_verify_cnt from dual")
				.addScalar("merch_in_progress_cnt", StandardBasicTypes.INTEGER)
				.addScalar("merch_verify_cnt", StandardBasicTypes.INTEGER)
				.addScalar("charge_in_progress_cnt", StandardBasicTypes.INTEGER)
				.addScalar("charge_verify_cnt", StandardBasicTypes.INTEGER)
				.setParameter("instn_id", setup.getInstn_id())
				.setParameter("user_id", setup.getUser_id())
				.setParameter("regular", "REGULAR")
				.setParameter("charges", "CHARGES")
				.setParameter("action1","update")
				.setParameter("action2", "insert")
				.setParameter("verified", "S");
		List<Object[]> txns = null;
		try {
			txns = query.list();
			JSONObject jobj = new JSONObject();
			for(Object[] row : txns) {
				jobj.put("merch_in_progress_cnt", (int)row[0]);
				jobj.put("merch_verify_cnt", (int)row[1]);
				jobj.put("charge_in_progress_cnt", (int)row[2]);
				jobj.put("charge_verify_cnt", (int)row[3]);
				System.out.println((int)row[0] + " " + (int)row[1] + " " + (int)row[2] + " " + (int)row[3]);
			}
			setup.setDash_data(jobj.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return setup;
	}
	
	public ExistingChargesDTO applyExistingChargeCode(ExistingChargesDTO existing, UautDAO uautDAO) throws PortalException {
		String apply_conv_fee = "", conv_fee_policy = "";
		if(existing.getApplyConvFee()) {
			apply_conv_fee = "Y";
		} else {
			apply_conv_fee = "N";
		}
		if(existing.getSearchType() == 'C') {
			conv_fee_policy = "C";
		} else {
			conv_fee_policy = "M";
		}

		Query query1 = getCurrentSession().createQuery("update PG_MPT set apply_conv_fee = :apply_conv where id = :instn_id");
		query1.setParameter("apply_conv", apply_conv_fee);
		query1.setParameter("instn_id", existing.getMerchantId());
		int updated1 = query1.executeUpdate();
		if (updated1 == 0) {
			existing.setRespMsg("Please verify this merchant before this action.");
			return existing;
		}
		Query query2 = getCurrentSession().createQuery("update Merchant_Master_Table set conv_fee_policy = :policy where merchant_id = :instn_id");
		query2.setParameter("policy", conv_fee_policy);
		query2.setParameter("instn_id", existing.getMerchantId());
		int updated2 = query2.executeUpdate();
		if (updated2 == 0) {
			existing.setRespMsg("Please verify this merchant before this action.");
			return existing;
		}
		
		IEC iec = new IEC();
		iec.setChrg_code(existing.getChargeCode());
		iec.setInstn_id(existing.getMerchantId());
		if(existing.getSearchType() == 'C') {
			iec.setEvent_id("CONVFEE");
			iec.setRound_off(2);
			iec.setRound_off_ind("L");
		} else {
			iec.setEvent_id("TDR");
			iec.setRound_off(1);
			iec.setRound_off_ind("H");
		}
		iec.setMod_count(1);
		try{
			getCurrentSession().save(iec);
			existing.setRespMsg("Charge code has been successfully applied for " + existing.getMerchantId());
			existing.setRespCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
			getCurrentSession().flush();
		} catch(Exception e) {
			existing.setRespMsg("Failed to update charge code for " + existing.getMerchantId());
			e.printStackTrace();
			return existing;
		}
		
		Query query3 = getCurrentSession().createQuery("update Mof"
				+ " set verified_by = :verBY"
				+ " ,verified_flag = :verFlg"
				+ " ,verified_at = :verAt"
				+ " where created_for = :created_for and form_type = :form_type");
		query3.setParameter("verBY", existing.getUserId());
		query3.setParameter("verFlg", "V");
		query3.setParameter("verAt", new Date(System.currentTimeMillis()));
		query3.setParameter("created_for", existing.getMerchantId());
		query3.setParameter("form_type", "CHARGES");
		int updated = query3.executeUpdate();
		if (updated == 0) {
			log.info("Nothing to update");
		}
		
		return existing;
	}
	
	public ExistingChargesDTO fetchFormId(ExistingChargesDTO existing, UautDAO uautDAO) {
		Query query = getCurrentSession().createQuery("from Mof where created_for = :created_for and form_type = :form_type")
				.setParameter("created_for", existing.getMerchantId())
				.setParameter("form_type", "CHARGES");
		List<Mof> txns = null;
		try {
			txns = query.list();
			existing.setForm_id(txns.get(0).getForm_id());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return existing;
	}
	
	public ExistingChargesDTO fetchExistingChargeCodes(ExistingChargesDTO existing, UautDAO uautDAO) {
		Query query = getCurrentSession().createSQLQuery("select I.chrg_code as code, M.NAME as mer_name from IEC I, Merchant_Master_Table M where"
				+ " (UPPER(I.chrg_code) like :pat or UPPER(M.NAME) like :pat) and I.instn_id = M.merchant_id")
				.addScalar("code", StandardBasicTypes.STRING)
				.addScalar("mer_name", StandardBasicTypes.STRING)
				.setParameter("pat", "%" + existing.getMerchantName() + "%");
		List<Object[]> txns = null;
		ArrayList<String> arrL = new ArrayList<String>();
		existing.setId_and_name(arrL);
		try {
			txns = query.list();

			for (Object[] row : txns) {
				existing.getId_and_name().add(row[0].toString() + "," + row[1].toString());
			}
		} catch (Exception e) {
			return existing;
		}
		log.info("----" + ((txns != null)?txns.size():"0"));
		return existing;
	}
	
	public FetchConvFeePolDTO fetchConvFeePolicy(FetchConvFeePolDTO fetchConvFee, UautDAO uautDAO) {
		Query query = getCurrentSession().createSQLQuery("select P.apply_conv_fee as flag, M.conv_fee_policy as policy, P.payment_types as payment_types from PG_MERCHANT_PROPERTY_SYN P, "
				+ " Merchant_Master_Table M where P.id = M.merchant_id and M.merchant_id = :instn_id")
				.addScalar("flag", StandardBasicTypes.STRING)
				.addScalar("policy", StandardBasicTypes.STRING)
				.addScalar("payment_types", StandardBasicTypes.STRING)
				.setParameter("instn_id", fetchConvFee.getMerchantId());
		List<Object[]> txns = null;
		try {
			txns = query.list();

			for (Object[] row : txns) {
				fetchConvFee.setApplyConvFee(row[0].toString());
				fetchConvFee.setConvFeePolicy(row[1].toString());
				fetchConvFee.setPaymentTypes(row[2].toString());
			}
		} catch (Exception e) {
			e.printStackTrace();
			return fetchConvFee;
		}
		log.info("----" + ((txns != null)?txns.size():"0"));
		return fetchConvFee;
	}
	
	public MerchantAvailDTO checkavailability(MerchantAvailDTO merchAvail, UautDAO uautDAO) {
		
		 Query query = getCurrentSession().createSQLQuery("select (select count(*) from INSTITUTION_MASTER_TABLE where institution_id = :merch_id) as inmt_count, (select count(*) from MERCHANT_ONBOARDING_FORM where created_for = :merch_id and form_type = :form_type) as mof_count from dual")
	                .addScalar("inmt_count",StandardBasicTypes.LONG)
	                .addScalar("mof_count",StandardBasicTypes.LONG)
	                .setParameter("merch_id", merchAvail.getMerch_id())
	                .setParameter("form_type", "REGULAR");
		 List<Object[]> txns = null;
			try {
				txns = query.list();
				log.info("size = " + txns.size());
				for (Object[] row : txns) {
					log.info("inmt count = " + (Long) row[0] + "  mof count = " + (Long) row[1]);
					merchAvail.setInmt_count((Long) row[0]);
					merchAvail.setMof_count((Long) row[1]);
				}
				return merchAvail;
			} catch (Exception e) {
				e.printStackTrace();
				return merchAvail;
			}
	}
	
	public GenerateMerchIdDTO generateMerchantId(GenerateMerchIdDTO gen, UautDAO uautDAO) throws PortalException {
		log.info("creating merchant");
		String merch_id;
		char nextChar;
    	int num=uautDAO.fetchSequence("next_merchant_id");
    	merch_id=CommonUtil.generateMerchSequenceId(num);
    	gen.setMerch_id(merch_id);
		return gen;
	}
	
	public  int fetchSequence(String sequence){
	    int next_merch_id;
		Query query = getCurrentSession().createSQLQuery("select next_merchant_id.NEXTVAL as seq_no from DUAL")
				.addScalar("seq_no", StandardBasicTypes.INTEGER);
		next_merch_id = (int) ((Integer) query.uniqueResult());
		return next_merch_id;
	}
	
	
	public int getPrevVersion(String code) {
		Query query = getCurrentSession().createSQLQuery("SELECT max(to_number(ver)) as num FROM ccd WHERE code = :code")
				.addScalar("num", StandardBasicTypes.INTEGER)
				.setParameter("code", code);
		int ver = 0;
		try {
			ver = (int) ((Integer) query.uniqueResult());
			return ver;
		} catch (Exception e) {
			return 0;
		}
	}
	
	public Date getPrevEndDate() {
		Calendar cal = Calendar.getInstance();      
		cal.add(Calendar.DAY_OF_MONTH, 0); 
		cal.set(Calendar.HOUR_OF_DAY, 23); 
		cal.set(Calendar.MINUTE, 59); 
		cal.set(Calendar.SECOND, 59); 
		cal.set(Calendar.MILLISECOND, 999); 
		long millis = cal.getTimeInMillis();
		return new Date(millis);
	}
	
	public Date getCurrStartDate() {
		Calendar cal = Calendar.getInstance();      
		cal.add(Calendar.DAY_OF_MONTH, 1); 
		cal.set(Calendar.HOUR_OF_DAY, 0); 
		cal.set(Calendar.MINUTE, 0); 
		cal.set(Calendar.SECOND, 0); 
		cal.set(Calendar.MILLISECOND, 0); 
		long millis = cal.getTimeInMillis();
		return new Date(millis);
	}
	//TODO
	/*public java.util.Date getDBDate(){
		java.util.Date util_date = null;
		try {
			String date_str = (new PropertyUtil()).getPortalProperty(Constants.SYSDATE);
			util_date = (java.util.Date)new SimpleDateFormat("dd-MM-yyyy").parse(date_str);
			log.info("date from propery :"+util_date);
		} catch (PortalException | ParseException e) {
			log.info(LoggerUtil.getStackTrace(e));
			Query query = getCurrentSession().createSQLQuery("select sysdate from dual");
			java.sql.Timestamp date = (java.sql.Timestamp)query.uniqueResult();
			util_date = new java.util.Date(date.getTime()); 
			log.info("date from DB server "+util_date);
		}
		return util_date;
	}*/
	public  Boolean isTestSuiteOn() {
		try {
			Query query = getCurrentSession().createQuery("from SYSDIM where dim_name = :dim_name")
					.setParameter("dim_name", Constants.TEST_SUITE_RUNNING);
			List<SYSDIM> resList =  query.list();
			if(resList==null || resList.isEmpty()) {
				log.debug("no record in sysdim");
				return false;
			}else {
				log.debug(" record in sysdim "+resList.size());
				SYSDIM prop = resList.get(0);
				log.debug(" record being used "+prop.getDim_value());
				if(prop.getDim_value().equals(Constants.YES)) {
					log.info("test suite on");
					return true;
				}else {
					log.debug("test suite off");
					return false;
				}
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			return false;
		}
		
	}
	public  java.util.Date getDBDate(){
		java.util.Date util_date = null;
		try {
			Query query;
			if(isTestSuiteOn()) {
				log.debug("test suite on");
				query = getCurrentSession().createSQLQuery("SELECT "
						+ " CASE WHEN MIN(DIM_VALUE) IS NULL THEN TO_CHAR(SYSDATE,'YYYY-MM-DD HH24:MI:SS') "
						+ " ELSE MIN(DIM_VALUE)||' '||TO_CHAR(SYSDATE,'HH24:MI:SS') END AS SYSTEM_DATE "
						+ " FROM SYSDIM WHERE DIM_NAME = 'SYS_DATE'");
	        }else{
	        	log.debug("test suite off");
	        	query = getCurrentSession().createSQLQuery("SELECT TO_CHAR(SYSDATE,'YYYY-MM-DD HH24:MI:SS')"
	        			+ " FROM DUAL" );
	        }
			String res_date = (String) query.uniqueResult();
			log.debug(" formed date string "+res_date);
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
			util_date = sdf.parse(res_date);
		}catch(Exception e) {
			log.debug(LoggerUtil.getStackTrace(e));
			util_date = new java.util.Date();
			log.info("date from java util"+util_date);
		}
		return util_date;
	}
	public boolean isMerchantExisting(String merch_id) {
		Query query = getCurrentSession().createSQLQuery("select count(*) as cnt from Merchant_Master_Table where merchant_id = :merch_id")
				.addScalar("cnt", StandardBasicTypes.INTEGER)
				.setParameter("merch_id", merch_id);
		int cnt = (Integer) query.uniqueResult();
		return cnt == 0? false: true;
	}
	
	//TODO payment types fetch 
	public PG_MPT fetchPG_MPT(String merchId){
		try{
			Query query = getCurrentSession().createQuery("from PG_MPT where id = :id")
					.setParameter("id", merchId);
			PG_MPT pg_mpt = (PG_MPT) query.uniqueResult();
			return pg_mpt;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	
	public PG_IIT_SYN fetchPG_IIT(String merchId){
		try{
			Query query = getCurrentSession().createQuery("from PG_IIT_SYN where id = :id")
					.setParameter("id", merchId);
			PG_IIT_SYN pg_iit = (PG_IIT_SYN) query.uniqueResult();
			return pg_iit;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	
	public IIT fetchIIT(String merchId,String progId){
		try{
			Query query = getCurrentSession().createQuery("from IIT where instn_id = :id and"
					+ " interface_prog_id = :prog_id")
					.setParameter("id", merchId)
					.setParameter("prog_id", progId);;
			IIT iit = (IIT) query.uniqueResult();
			return iit;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}

	public SetupChargesDTO setupChargesUtil(SetupChargesDTO setup) throws JSONException, PortalException {
		JSONObject main_object = new JSONObject(setup.getMain_object().toString());
		String conv_fee_policy = main_object.getJSONObject("conv_fee_policy").getJSONObject("SelectedOption").getString("ID");
		String code = "";
		boolean isExistingMerchant = isMerchantExisting(main_object.getString("instn_id"));
		if(!isExistingMerchant) {
			throw new PortalException(PortalException.NON_EXISTING_MERCH_CHRG);
		}
		if(main_object.getBoolean("apply_conv_fee")) {
			code = main_object.getString("instn_id") + "CONVFEE";
		} else {
			code = "TDR-" + main_object.getString("instn_id");
		}
		
		/*Insertion logic for CCM table*/
		CCM ccm = new CCM();
		if(main_object.getBoolean("apply_conv_fee")) {
			ccm.setCode(code);
			ccm.setCode_desc("Convenience fee for " + main_object.getString("instn_id"));
		} else {
			ccm.setCode(code);
			ccm.setCode_desc("TDR setup for " + main_object.getString("instn_id"));
		}
		ccm.setMod_count(1);
		ccm.setLast_edited_at(new Date(System.currentTimeMillis()));
		ccm.setCreated_at(new Date(System.currentTimeMillis()));
		ccm.setCreated_by(setup.getUser_id());
		ccm.setLast_edited_by(setup.getUser_id());
		try{
			if(setup.getOperation() == null || (setup.getOperation() != null && (!setup.getOperation().equals("update")))) {
				getCurrentSession().save(ccm);
			}
			getCurrentSession().flush();
		} catch(Exception e) {
			e.printStackTrace();
		}
		
		/*Insertion logic for IEC table*/
		IEC iec = new IEC();
		iec.setInstn_id(main_object.getString("instn_id"));
		if(main_object.getBoolean("apply_conv_fee")) {
			iec.setEvent_id("CONVFEE");
			iec.setRound_off(2); // TODO may change in future
			iec.setRound_off_ind("L"); //TODO may change in future
		} else {
			iec.setEvent_id("TDR");
			iec.setRound_off(1); // TODO may change in future
			iec.setRound_off_ind("H"); //TODO may change in future
		}
		iec.setChrg_code(ccm.getCode());
		iec.setMod_count(1);
		iec.setLast_edited_at(new Date(System.currentTimeMillis()));
		iec.setCreated_at(new Date(System.currentTimeMillis()));
		iec.setCreated_by(setup.getUser_id());
		iec.setLast_edited_by(setup.getUser_id());
		try{
			if(setup.getOperation() == null || (setup.getOperation() != null && (!setup.getOperation().equals("update")))) {
				getCurrentSession().save(iec);
			}
			getCurrentSession().flush();
		} catch(Exception e) {
			e.printStackTrace();
		}
		
		/*Insertion logic for CCD table*/
		int pre_version = getPrevVersion(code);
		String pre_ver_str = String.format("%03d", pre_version);
		String curr_ver_str = String.format("%03d", pre_version + 1);
		Date curr_start_date = getCurrStartDate();
		if(setup.getOperation() == null || (setup.getOperation() != null && (!setup.getOperation().equals("update")))) {
			java.util.Date today_start_date  = CommonUtil.setDateStart(new java.util.Date()); 
			curr_start_date = new Date(today_start_date.getTime());
		}
		Date prev_end_date = getPrevEndDate();
		if(pre_version != 0) {
			Query query1 = getCurrentSession().createQuery("delete from CCD where code = :code and start_date > :start_date")
					.setParameter("code", code)
					.setParameter("start_date", new Date(System.currentTimeMillis()));
			int deleted = query1.executeUpdate();
			log.info("deleted: " + deleted);
		}
		org.json.JSONArray keys =  main_object.getJSONArray("keys");
		for(int i = 0; i < keys.length(); i++) {
			String first_level_key = keys.getString(i);
			JSONObject first_level_json = main_object.getJSONObject(first_level_key);
			String second_level_key = first_level_json.getJSONArray("keys").getString(0);
			JSONObject second_level_json = first_level_json.getJSONObject(second_level_key);
			org.json.JSONArray jarr = second_level_json.getJSONArray("charge");
			for(int j = 0; j < jarr.length(); j++) {
				JSONObject third_level_json = jarr.getJSONObject(j);
				CCD ccd = new CCD();
				ccd.setCode(ccm.getCode());
				ccd.setCalc_src(third_level_json.getJSONObject("Selected").getString("value"));
				if(third_level_json.getString("calc_type").equals("FIXED")) {
					ccd.setFix_val(third_level_json.getDouble("fix_value"));
					ccd.setCalc_type("F");
				} else if(third_level_json.getString("calc_type").equals("PERCENTAGE")) {
					Double percentage = third_level_json.getDouble("pct_value");
					if(main_object.getBoolean("apply_conv_fee")) {
						percentage = (100 * percentage)/(100 - percentage);
					}
					ccd.setPct_val(percentage);
					ccd.setCalc_type("P");
				} else {
					Double percentage = third_level_json.getDouble("pct_value");
					if(main_object.getBoolean("apply_conv_fee")) {
						percentage = (100 * percentage)/(100 - percentage);
					}
					ccd.setPct_val(percentage);
					ccd.setFix_val(third_level_json.getDouble("fix_value"));
					ccd.setCalc_type("B");
				}
				ccd.setStart_date(curr_start_date);
				ccd.setEnd_date(new Date(4101388200000L));
				if(third_level_json.has("fixed_diff_flag")) {
					ccd.setFixed_diff_flag(third_level_json.getString("fixed_diff_flag"));
				}
				if(third_level_json.has("max_amt")) {
					ccd.setMax_amt(third_level_json.getDouble("max_amt"));
				}
				if(third_level_json.has("min_amt")) {
					ccd.setMin_amt(third_level_json.getDouble("min_amt"));
				}
				ccd.setMod_count(1);
				if(third_level_json.has("range_start_value")) {
					ccd.setRange_start_value(third_level_json.getDouble("range_start_value"));
				}
				if(third_level_json.has("range_end_value")) {
					ccd.setRange_end_value(third_level_json.getDouble("range_end_value"));
				}
				ccd.setVer(curr_ver_str);
				if(third_level_json.has("srl_num")) {
					ccd.setSrl_num(third_level_json.getString("srl_num"));
				}
				ccd.setLast_edited_at(new Date(System.currentTimeMillis()));
				ccd.setCreated_at(new Date(System.currentTimeMillis()));
				try{
					getCurrentSession().save(ccd);
					getCurrentSession().flush();
					setup.setRespMsg("Charges setup done.");
					setup.setRespCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
				} catch(Exception e) {
					e.printStackTrace();
				}
			}
		}
		if(pre_version != 0) {
			Query query2 = getCurrentSession().createQuery("update CCD set end_date = :end_date where code = :code and ver = :ver")
					.setParameter("end_date", prev_end_date)
					.setParameter("code", code)
					.setParameter("ver", pre_ver_str);
			int updated = query2.executeUpdate();
			System.out.println("updated = " + updated);
		}
		Query query = getCurrentSession().createQuery("update Mof"
				+ " set verified_by = :verBY"
				+ " ,verified_flag = :verFlg"
				+ " ,verified_at = :verAt"
				+ " where form_id = :formId");
		query.setParameter("verBY", setup.getUser_id());
		query.setParameter("verFlg", "V");
		query.setParameter("verAt", new Date(System.currentTimeMillis()));
		query.setParameter("formId", setup.getForm_id());
		int updated = query.executeUpdate();
		if (updated == 0) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		String apply_conv_fee = "";
		if(main_object.has("apply_conv_fee")) {
			if(main_object.getBoolean("apply_conv_fee")) {
				apply_conv_fee = "Y";
			} else {
				apply_conv_fee = "N";
			}
		}
		if(apply_conv_fee.equals("Y")) {
			Query query1 = getCurrentSession().createQuery("update PG_MPT set apply_conv_fee = :apply_conv where id = :instn_id");
			query1.setParameter("apply_conv", apply_conv_fee);
			query1.setParameter("instn_id", main_object.getString("instn_id"));
			int updated1 = query1.executeUpdate();
			if (updated1 == 0) {
				PortalException e = new PortalException(PortalException.NOT_SETUP);
				throw e;
			}
			Query query2 = getCurrentSession().createQuery("update Merchant_Master_Table set conv_fee_policy = :policy where merchant_id = :instn_id");
			query2.setParameter("policy", conv_fee_policy);
			query2.setParameter("instn_id", main_object.getString("instn_id"));
			int updated2 = query2.executeUpdate();
			if (updated2 == 0) {
				PortalException e = new PortalException(PortalException.NOT_SETUP);
				throw e;
			}
		}
		try{
			if(main_object.has("applPaySources")){
				log.info("apply pay sources found ");
				PG_MPT pg_mpt = fetchPG_MPT(main_object.getString("instn_id"));
				if(pg_mpt!=null){
					log.info("existing payment sources "+pg_mpt.getPayment_types());
					String paySources = ""; 
					org.json.JSONArray applPaySources = main_object.getJSONArray("applPaySources");
					log.info("appl pay sources object "+applPaySources.toString());
					for(int i=0;i<applPaySources.length();i++){
						JSONObject source              = applPaySources.getJSONObject(i);
						log.info("pay sources object "+source.toString());
						if(source.getBoolean("selected")){
							paySources += "|"+source.getString("value")+"|";
							log.info("updated pay types option "+paySources);
						}else{
							log.info("skipped pay source "+source.getString("value"));
						}
					}
					pg_mpt.setPayment_types(paySources);
					insertOrUpdateRecord(pg_mpt, "U");
				}else{
					log.info("failed to fetch PG_mpt data so skipping ");
				}
			}else{
				log.info("applypaysources object not available so skipping");
			}
		}catch(Exception e ){
			e.printStackTrace();
			log.info("failed to update pg_mpt");
		}
		log.info("Inserted successfully__");
		if(setup.getOperation() == null || (setup.getOperation() != null && (!setup.getOperation().equals("update")))) {
			NotifyNewMerchantDTO ioMessage = new NotifyNewMerchantDTO();
			ioMessage.setInstnId(setup.getInstn_id());
			ioMessage.setUserId(setup.getUser_id());
			ioMessage.setToken(setup.getToken());
			ioMessage.setMerchantId(main_object.getString("instn_id"));
			ioMessage = (NotifyNewMerchantDTO)serviceRequestHandler.process(MessageConstants.NOTIFY_NEW_MERCH, ioMessage);
		}
		return setup;
	}

	public UpsertFormDTO fetchExistingCharge(UpsertFormDTO existing) throws PortalException {
		JSONObject jobj = new JSONObject();
		CCD ccd = new CCD();
		IEC iec = new IEC();
		CCM ccm = new CCM();
		 Query query = getCurrentSession().createSQLQuery("SELECT iec.event_id as eventId,ccd.code as chargeCode "
				+ " FROM ccd, iec,(SELECT max(ccd.ver) AS ver_num, iec.chrg_code FROM ccd, iec WHERE"
				+ " ccd.code = iec.chrg_code AND iec.instn_id=:merchID GROUP BY iec.chrg_code )"
				+ " max_ver WHERE ccd.code = iec.chrg_code AND iec.instn_id=:merchID AND ccd.code = max_ver.chrg_code"
				+ " AND ccd.ver = max_ver.ver_num AND trunc(ccd.end_date) > trunc(sysdate) GROUP BY  iec.event_id,ccd.code")
				   .addScalar("eventId", StandardBasicTypes.STRING)
				   .addScalar("chargeCode",StandardBasicTypes.STRING)
				   .setParameter("merchID", existing.getCreated_for());
		try {
			List<Object[]> res1 = query.list();
			if(res1 == null || res1.size() <= 0) {
				throw new PortalException(PortalException.CHARGES_NOT_AVAILABLE);
			}
		/*	if(res1 !=null && res1.size()>1 ){
				throw new PortalException(PortalException.CHARGES_NOT_AVAILABLE);
			} */
			if(res1 != null && res1.size() >= 1) {
				for(int i=0 ;i<res1.size();i++){
				String charge_code = (String) res1.get(i)[1];
				log.info("counter:"+i+"charge_code:"+charge_code);
		/*		List count =chkLinkedMerchantToChargeCode(res1.get(0).getChrg_code());
				int c= (int) count.get(0);
				if(c >1){
					existing.setMul_linked_merchant_flag(true);
				}else{
				    existing.setMul_linked_merchant_flag(false);
				} */
				//String charge_code = res1.get(0).getChrg_code();
				int pre_version = getPrevVersion(charge_code);
				log.info("prev_ver::"+pre_version);
				String pre_ver_str = String.format("%03d", pre_version);
				if(pre_version != 0) {
					log.info("about to execute query:"+i);
					Query query2 = getCurrentSession().createQuery("from CCD where code = :charge_code and ver = :ver")
							.setParameter("charge_code", charge_code)
							.setParameter("ver", pre_ver_str);
					List<CCD> res2 = query2.list();
					if(charge_code.contains("CASHOUT")){
						jobj.put("CASHOUT", res2);
					}else if(charge_code.contains("POSTDR")){
						jobj.put("POSTDR", res2);
					}else if(charge_code.contains("TDR")){
						jobj.put("TDR", res2);
					}else{
						jobj.put("CONVFEE", res2);
					}
				}
			  }	
				Query query3 = getCurrentSession().createQuery("from PG_MPT where id = :instn_id")
						.setParameter("instn_id", existing.getCreated_for());
				try {
					List<PG_MPT> res3 = query3.list();
					if(res3 != null && res3.size() > 0) {
						jobj.put("apply_conv_fee", res3.get(0).getApply_conv_fee());
						jobj.put("enabled_pmt_types", res3.get(0).getPayment_types());
					}
				} catch(Exception e) {
					e.printStackTrace();
				}
				Query query4 = getCurrentSession().createQuery("from Merchant_Master_Table where merchant_id = :instn_id")
						.setParameter("instn_id", existing.getCreated_for());
				try {
					List<Merchant_Master_Table> res4 = query4.list();
					if(res4 != null && res4.size() > 0) {
						jobj.put("conv_fee_policy", res4.get(0).getConv_fee_policy());
					}
				} catch(Exception e) {
					e.printStackTrace();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		Gson gson = new Gson();
    	String main_obj = gson.toJson(jobj);
    	existing.setMain_object(main_obj);
		return existing;
	}
	
	public org.json.simple.JSONArray fetchDetailsOfNewMerch(NotifyNewMerchantDTO notif) throws PortalException, JSONException {
		org.json.simple.JSONObject notif_obj = new org.json.simple.JSONObject();
		INMT inmt = new INMT();
		Query inmt_old = getCurrentSession().createQuery("from INMT where institution_id = :created_for")
				.setParameter("created_for", notif.getMerchantId());
		List<INMT> inmtList = inmt_old.list();
		if(inmtList != null && inmtList.size() > 0) {
			inmt = inmtList.get(0);
		}
		LEMT lemt = new LEMT();
		Query lemt_old = getCurrentSession().createQuery("from LEMT where legal_entity_id = :created_for")
				.setParameter("created_for", notif.getMerchantId());
		List<LEMT> lemtList = lemt_old.list();
		if(lemtList != null && lemtList.size() > 0) {
			lemt = lemtList.get(0);
		}
		Merchant_Master_Table memt = new Merchant_Master_Table();
		Query memt_old = getCurrentSession().createQuery("from Merchant_Master_Table where merchant_id = :created_for")
				.setParameter("created_for", notif.getMerchantId());
		List<Merchant_Master_Table> memttList = memt_old.list();
		if(memttList != null && memttList.size() > 0) {
			memt = memttList.get(0);
			notif_obj.put("merchant_id", memt.getMerchant_id());
			notif_obj.put("merchant_name", memt.getName());
			notif_obj.put("regst_mob_num", memt.getBusiness_contact_mobile());
		}
		Merchant_Store_Table mest = new Merchant_Store_Table();
		Query mest_old = getCurrentSession().createQuery("from Merchant_Store_Table where merc_id = :created_for")
				.setParameter("created_for", notif.getMerchantId());
		List<Merchant_Store_Table> mestList = mest_old.list();
		if(mestList != null && mestList.size() > 0) {
			org.json.simple.JSONArray arr = new org.json.simple.JSONArray();
			for(Merchant_Store_Table row : mestList) {
				org.json.simple.JSONObject stores = new org.json.simple.JSONObject();
				stores.put("store_id", row.getStore_id());
				if(row.getStore_addr_line1() == null){
					stores.put("address", "");
				}else{
					stores.put("address", row.getStore_addr_line1());
				}
				arr.add(stores);
			}
			notif_obj.put("stores", arr);
		}
		Uaut_Table uaut = new Uaut_Table();
		Query uaut_old = getCurrentSession().createQuery("from Uaut_Table where user_instn_Id = :created_for")
				.setParameter("created_for", notif.getMerchantId());
		List<Uaut_Table> uautList = uaut_old.list();
		if(uautList != null && uautList.size() > 0) {
			notif_obj.put("merch_password", Constants.MERCHANT_USER_DEF_PASS);
			notif_obj.put("user_id", uautList.get(0).getUser_Id());
			org.json.simple.JSONArray arr = new org.json.simple.JSONArray();
			HashMap<String, String> hm = new HashMap<>();
			hm.put("002", "SUPERVISOR");
			hm.put("003", "OPERATOR");
			hm.put("004", "ADMIN");
			for(Uaut_Table row : uautList) {
				if(row.getUser_Id().equals("ADMIN") || row.getUser_Id().equals("INSTALL")) {
					continue;
				}
				org.json.simple.JSONObject users = new org.json.simple.JSONObject();
				users.put("uid", row.getUser_Id());
				users.put("password", Constants.MERCHANT_USER_DEF_PASS);
				String user_role = row.getRoles() == null || row.getRoles() == ""? "undefined": hm.get(row.getRoles());
				if(user_role == null){
					users.put("role","");
				}
				else{
					users.put("role", user_role);
				}
				arr.add(users);
			}
			notif_obj.put("users", arr);
		}
		org.json.simple.JSONArray jarr = new org.json.simple.JSONArray();
		jarr.add(notif_obj);
		return jarr;
	}
	
    public UpsertFormDTO fetchExistingMerchant(UpsertFormDTO existing) {
    	JSONObject jobj = new JSONObject();
    	Query query1 = getCurrentSession().createQuery("from INMT where institution_id = :created_for")
    			.setParameter("created_for", existing.getCreated_for());
    	try {
    		List<INMT> res1 = query1.list();
    		jobj.put("INMT", res1);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query2 = getCurrentSession().createQuery("from Merchant_Master_Table where merchant_id = :created_for")
    			.setParameter("created_for", existing.getCreated_for());
    	try {
    		List<Merchant_Master_Table> res2 = query2.list();
    		jobj.put("MEMT", res2);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Merchant_Master_Table memt = fetchMerchantDetail(existing.getCreated_for());
    	Query query3 ;
    	if(memt.getMerchant_id().equals(memt.getLegal_entity())) {
    		query3 = getCurrentSession().createQuery("from LEMT where legal_entity_id = :created_for")
    			.setParameter("created_for", existing.getCreated_for());
    		jobj.put("existing_legal_entity", "N");
    	}else {
    		query3 = getCurrentSession().createQuery("from LEMT where legal_entity_id = :legal_entity")
        			.setParameter("legal_entity", memt.getLegal_entity());
    		jobj.put("existing_legal_entity", "Y");
    	}
    	try {
    		List<LEMT> res3 = query3.list();
    		jobj.put("LEMT", res3);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query4 = getCurrentSession().createQuery("from Merchant_Store_Table where merc_id = :created_for")
    			.setParameter("created_for", existing.getCreated_for());
    	try {
    		List<Merchant_Store_Table> res4 = query4.list();
    		jobj.put("MEST", res4);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query5 = getCurrentSession().createQuery("from Uaut_Table where user_instn_Id = :created_for")
    			.setParameter("created_for", existing.getCreated_for());
    	try {
    		List<Uaut_Table> res5 = query5.list();
    		jobj.put("UAUT", res5);
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    	Query query6 = getCurrentSession().createQuery("from Mof where created_for = :created_for and form_type = :form_type and action = :action and user_id != :user_id and verified_flag != :flag")
    			.setParameter("created_for", existing.getCreated_for())
    			.setParameter("form_type", "REGULAR")
    			.setParameter("action", "update")
    			.setParameter("user_id", existing.getUser_id())
    			.setParameter("flag", "V");
    	try {
        	List<Mof> res6 = query6.list();
			jobj.put("MOF", res6);
		} catch (Exception e) {
			e.printStackTrace();
		}
        Query query7 = getCurrentSession().createQuery("from Intimation_Event_Mapper where instn_id= :created_for")
    			.setParameter("created_for", existing.getCreated_for());
    	try {
    		List<Intimation_Event_Mapper> res7 = query7.list();
    		jobj.put("IEMP", res7);
    	} catch(Exception e) {
    		e.printStackTrace();
    	} 
    	Query query8 = getCurrentSession().createQuery("from MPT  where MERCHANT_ID= :created_for")
    			.setParameter("created_for", existing.getCreated_for());
    	try{
    		List<MPT> res8 = query8.list();
    		jobj.put("MPT",res8);
    	}catch(Exception e){
    		e.printStackTrace();
    	}
    	Query query9 = getCurrentSession().createQuery("from PG_MPT  where id= :created_for")
    			.setParameter("created_for", existing.getCreated_for());
    	try{
    		List<PG_MPT> res9 = query9.list();
    		jobj.put("PG_MPT",res9);
    	}catch(Exception e){
    		e.printStackTrace();
    	}
    	Query query10 = getCurrentSession().createQuery("from PG_IIT_SYN  where id= :created_for")
    			.setParameter("created_for", existing.getCreated_for());
    	try{
    		List<PG_IIT_SYN> res10 = query10.list();
    		jobj.put("PG_IIT_SYN",res10);
    	}catch(Exception e){
    		e.printStackTrace();
    	}
    	log.info("json data:"+jobj.toString());
    	//Gson gson = new Gson();
    	Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").create();
    	String main_obj = gson.toJson(jobj);
    	existing.setMain_object(main_obj);
    	return existing;
    }
   public String  fetchMaxSerialNumberIEMP(String bankId,String bankAccNo,String CR_DR_IND, String virtualId   ){
	   Query menuData=getCurrentSession().createSQLQuery("select max(srl_num) as maxSrlNo from iemp where bank_id= :bankId"
	   		+ " and bank_acct_number=:bank_acct_num and virtual_id=:virtualId"
	   		+ "  and cr_dr_ind=:crDrInd")
			   .addScalar("maxSrlNo",StandardBasicTypes.STRING)
				.setParameter("bankId",bankId)
			    .setParameter("bank_acct_num",bankAccNo)
                 .setParameter("virtualId",virtualId)
                 .setParameter("crDrInd",CR_DR_IND);
	   return (String) menuData.uniqueResult();
    }
    
	public CreateMerchantDTO createMerchant(CreateMerchantDTO createMerch, UautDAO uautDAO) throws JSONException, PortalException {
		 log.info("in method createMerchant");
		if(createMerch.getMain_object()!=null){
			log.info("data is there");
		JSONObject main_object = new JSONObject(createMerch.getMain_object().toString());
		Query query1 = getCurrentSession().createQuery("from Mof where created_for = :created_for and form_type = :form_type")
    			.setParameter("created_for", main_object.getString("instn_id"))
    			.setParameter("form_type", createMerch.getForm_type());
    	List<Mof> result = null;
    	try{
    		result = query1.list();
    	}catch(Exception e) {
    		e.printStackTrace();
    	}
    	log.info("here2");
    	log.info("mod1:"+result.get(0).getMod_count());
    	log.info("mod2:"+createMerch.getMod_count());
    	if(result != null) {
    		log.info("here3");
    		if(result.get(0).getMod_count() != createMerch.getMod_count()) {
    			log.info("here4");
    			List<String> successData = new ArrayList<String>();
    			successData.add("Someone has modified the form. Please refresh the form.");
    			createMerch.setSuccess_data(successData);
    			return createMerch;
    		}
    	}
    	
		log.info("Inserting into INMT...\n");
		String temp = "";
		List<String> successData = new ArrayList<String>();
		successData.add("SUCCESS DATA");
		successData.add("1. INSTITUTION");
		
		//To insert into INMT
		INMT inmt = new INMT();
		Query inmt_old = getCurrentSession().createQuery("from INMT where institution_id = :created_for")
				.setParameter("created_for", main_object.getString("instn_id"));
		List<INMT> inmtList = inmt_old.list();
		if(inmtList != null && inmtList.size() > 0) {
			inmt = inmtList.get(0);
		}
		if(main_object.has("instn_id")) {
			inmt.setInstitution_id((String)main_object.get("instn_id"));
			temp = "INSTITUTION ID : " + (String)main_object.get("instn_id");
		}
		if(main_object.has("app_number")) {
			inmt.setAppl_num((String)main_object.get("app_number"));	
		}
        if(main_object.has("b_entity_type")){
			String businessType=main_object.getString("b_entity_type");
			if(businessType != null && !businessType.trim().isEmpty()){
				inmt.setType(businessType);
			}
		}
		if(main_object.has("legal_entity_name")) {
			inmt.setName((String)main_object.get("legal_entity_name"));	
		}
		if(main_object.has("le__addr_line1")) {
			inmt.setRegd_address1((String)main_object.get("le__addr_line1"));	
		}
		if(main_object.has("le_addr_line2")) {
			inmt.setRegd_address2((String)main_object.get("le_addr_line2"));
		}
		if(main_object.has("le_city_val") && main_object.getString("le_city_val") != null) {
			inmt.setRegd_city(main_object.getString("le_city_val"));
		}
		if(main_object.has("le_state_val") && main_object.getString("le_state_val") != null) {
			inmt.setRegd_state(main_object.getString("le_state_val"));
		}
	    if(main_object.has("le_country")){
			String leCountry= main_object.getString("le_country");
			if(leCountry != null &&  !leCountry.trim().isEmpty()){
				inmt.setRegd_country(leCountry);
			}
		}
		if(main_object.has("le_pin")) {
			inmt.setRegd_pincode((String)main_object.get("le_pin"));	
		}
		if(main_object.has("bc_first_name")) {
			inmt.setBusiness_contact_first_name((String)main_object.get("bc_first_name"));	
		}
		if(main_object.has("bc_last_name")) {
			inmt.setBusiness_contact_last_name((String)main_object.get("bc_last_name"));	
		}
		if(main_object.has("bc_mobile_number")) {
			inmt.setBusiness_contact_mobile((String)main_object.get("bc_mobile_number"));	
		}
		if(main_object.has("bc_landline_number")) {
			inmt.setBusiness_contact_landline((String)main_object.get("bc_landline_number"));	
		}
		if(main_object.has("bc_email")) {
			inmt.setBusiness_contact_email((String)main_object.get("bc_email"));	
		}
		if(main_object.has("dir_first_name")) {
			inmt.setDir_1_first_name((String)main_object.get("dir_first_name"));	
		}
		if(main_object.has("dir_last_name")) {
			inmt.setDir_1_last_name((String)main_object.get("dir_last_name"));	
		}
		if(main_object.has("dir_addr_1")) {
			inmt.setDir_1_res_address1((String)main_object.get("dir_addr_1"));	
		}
		if(main_object.has("dir_addr_2")) {
			inmt.setDir_1_res_address2((String)main_object.get("dir_addr_2"));	
		}
		if(main_object.has("dir_city_val") && main_object.getString("dir_city_val") != null) {
			inmt.setDir_1_res_city(main_object.getString("dir_city_val"));
		}
		if(main_object.has("dir_state_val") && main_object.getString("dir_state_val") != null) {
			inmt.setDir_1_res_state(main_object.getString("dir_state_val"));
		}
	    if(main_object.has("dir_country")){
			String dirCountry= main_object.getString("dir_country");
			if(dirCountry != null && !dirCountry.trim().isEmpty()){
				inmt.setDir_1_res_country(dirCountry);
			}
		}
		if(main_object.has("dir_pin_code")) {
			inmt.setDir_1_res_pincode((String)main_object.get("dir_pin_code"));	
		}
		if(main_object.has("dir_mobile_number")) {
			inmt.setDir_1_mobile((String)main_object.get("dir_mobile_number"));
		}
		if(main_object.has("dir_landline_number")){
			inmt.setDir_1_landline((String)main_object.get("dir_landline_number"));
		}
		if(main_object.has("dir_email")) {
			inmt.setDir_1_email((String)main_object.get("dir_email"));	
		}
		if(!(createMerch.getOperation() != null && createMerch.getOperation().equals("update")))
		inmt.setDir_1_id_proof("PAN");
		if(main_object.has("dir_pan")) {
			inmt.setDir_1_id_proof_no((String)main_object.get("dir_pan"));	
		}
		
		
		if(main_object.has("kyc_tin")) {
			inmt.setTin_bus_no(main_object.getString("kyc_tin"));
		}
		
		if(main_object.has("kyc_crn")){
			inmt.setCreg_no((String)main_object.get("kyc_crn"));
		}
		if(main_object.has("kyc_pan")){
			inmt.setPan_no((String)main_object.get("kyc_pan"));
		}
		
		if(main_object.has("kyc_stn")) {
			inmt.setSt_no((String)main_object.get("kyc_stn"));
		}
		inmt.setVerified_by(createMerch.getUser_id());
		inmt.setVerified_date(new Date(System.currentTimeMillis()));
		if(main_object.has("le_website")) {
			inmt.setWebsite((String)main_object.get("le_website"));
		}
		inmt.setMod_count(0);
		/*if(main_object.has("entered_by")) {
			inmt.setCreated_by((String)main_object.get("entered_by"));	
		} */
		
		if(main_object.has("instn_class")) {
			inmt.setInstn_class((String)main_object.get("instn_class"));	
		}
		try{
			if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
				inmt.setLast_edited_by(createMerch.getUser_id());
				inmt.setLast_edited_at(new Date(System.currentTimeMillis()));
				getCurrentSession().update(inmt);
			} else {
				inmt.setCreated_at(new Date(System.currentTimeMillis()));
				inmt.setCreated_by(createMerch.getUser_id());
				getCurrentSession().save(inmt);
			}
			getCurrentSession().flush();
			temp += " SUCCESS"; 
		} catch(Exception e) {
			temp += " FAILED"; 
			e.printStackTrace();
		}
		successData.add(temp);
		successData.add("");
		//To insert into LEMT
		temp = "LEGAL ENTITY: ";
		successData.add("2. LEGAL ENTITY");
		if(main_object.has("use_older_le") && main_object.getBoolean("use_older_le")) {
			//TODO
			temp += Arrays.asList(main_object.getString("older_le_id").split(",")).get(0) + "Existing one, SUCCESS";
			successData.add(temp);
			successData.add("");
		} else {
			LEMT lemt = new LEMT();
			Query lemt_old = getCurrentSession().createQuery("from LEMT where legal_entity_id = :created_for")
					.setParameter("created_for", main_object.getString("instn_id"));
			List<LEMT> lemtList = lemt_old.list();
			if(lemtList != null && lemtList.size() > 0) {
				lemt = lemtList.get(0);
			}
			if(main_object.has("instn_id")) {
				temp += (String)main_object.get("instn_id");
				lemt.setLegal_entity_id((String)main_object.get("instn_id"));	
			}
			if(main_object.has("app_number")) {
				lemt.setAppl_num((String)main_object.get("app_number"));	
			}
		   if(main_object.has("b_entity_type")){
				 String bType=main_object.getString("b_entity_type");
				 if(bType != null && !bType.trim().isEmpty()){
					 lemt.setType(bType);
				 }
			 }
			if(main_object.has("legal_entity_name")) {
				lemt.setName((String)main_object.get("legal_entity_name"));	
			}
			if(main_object.has("le__addr_line1")) {

				lemt.setRegd_address1((String)main_object.get("le__addr_line1"));	
			}
			if(main_object.has("le_addr_line2")) {

				lemt.setRegd_address2((String)main_object.get("le_addr_line2"));	
			}
			if(main_object.has("le_city_val") && main_object.getString("le_city_val") != null) {
				lemt.setRegd_city(main_object.getString("le_city_val"));
			}
			if(main_object.has("le_state_val") && main_object.getString("le_state_val") != null) {
				lemt.setRegd_state(main_object.getString("le_state_val"));
			}
		    if(main_object.has("le_country")){
				String leCountry=main_object.getString("le_country");
				if(leCountry != null && !leCountry.trim().isEmpty()){
					lemt.setRegd_country(leCountry);
				}
			}
			if(main_object.has("le_pin")) {
				lemt.setRegd_pincode((String)main_object.get("le_pin"));	
			}
			if(main_object.has("bc_first_name")) {
				lemt.setBusiness_contact_first_name((String)main_object.get("bc_first_name"));	
			}
			if(main_object.has("bc_last_name")) {
				lemt.setBusiness_contact_last_name((String)main_object.get("bc_last_name"));	
			}
			if(main_object.has("bc_mobile_number")) {

				lemt.setBusiness_contact_mobile((String)main_object.get("bc_mobile_number"));	
			}
			if(main_object.has("bc_landline_number")) {
				lemt.setBusiness_contact_landline((String)main_object.get("bc_landline_number"));	
			}
			if(main_object.has("bc_email")) {
				lemt.setBusiness_contact_email((String)main_object.get("bc_email"));	
			}
			if(main_object.has("dir_first_name")) {
				lemt.setDir_1_first_name((String)main_object.get("dir_first_name"));	
			}
			if(main_object.has("dir_last_name")) {
				lemt.setDir_1_last_name((String)main_object.get("dir_last_name"));	
			}
			if(main_object.has("dir_addr_1")) {
				lemt.setDir_1_res_address1((String)main_object.get("dir_addr_1"));	
			}
			if(main_object.has("dir_addr_2")) {
				lemt.setDir_1_res_address2((String)main_object.get("dir_addr_2"));	
			}
			if(main_object.has("dir_city_val") && main_object.getString("dir_city_val") != null) {
				lemt.setDir_1_res_city(main_object.getString("dir_city_val"));
			}
			if(main_object.has("dir_state_val") && main_object.getString("dir_state_val") != null) {
				lemt.setDir_1_res_state(main_object.getString("dir_state_val"));
			}
		    if(main_object.has("dir_country")){
				String dirCountry= main_object.getString("dir_country");
				if(dirCountry != null && !dirCountry.trim().isEmpty()){
					lemt.setDir_1_res_country(dirCountry);
				}
			}
			if(main_object.has("dir_pin_code")) {

				lemt.setDir_1_res_pincode((String)main_object.get("dir_pin_code"));	
			}
			if(main_object.has("dir_mobile")) {
				lemt.setDir_1_mobile((String)main_object.get("dir_mobile"));
			}
			if(main_object.has("dir_landline_number")){
				lemt.setDir_1_landline((String)main_object.get("dir_landline_number"));
			}
			if(main_object.has("dir_email")) {

				lemt.setDir_1_email((String)main_object.get("dir_email"));	
			}
			if(!(createMerch.getOperation() != null && createMerch.getOperation().equals("update")))
			lemt.setDir_1_id_proof("PAN");
			if(main_object.has("dir_pan")) {
				lemt.setDir_1_id_proof_no((String)main_object.get("dir_pan"));	
			}
		
			if(main_object.has("kyc_tin")) {
				inmt.setTin_bus_no(main_object.getString("kyc_tin"));
			}
			if(main_object.has("kyc_crn")){
				inmt.setCreg_no((String)main_object.get("kyc_crn"));
			}
			if(main_object.has("kyc_pan")){
				inmt.setPan_no((String)main_object.get("kyc_pan"));
			}
			if(main_object.has("kyc_stn")) {
				inmt.setSt_no((String)main_object.get("kyc_stn"));
			}
			if(main_object.has("gst_no")) {
				inmt.setGst_no((String)main_object.get("gst_no"));
			}
			lemt.setVerified_by(createMerch.getUser_id());
			lemt.setVerified_date(new Date(System.currentTimeMillis()));
			if(main_object.has("le_website")) {
				lemt.setWebsite((String)main_object.get("le_website"));
			}
			if(main_object.has("ownership")){
				lemt.setOwnership(main_object.getString("ownership"));
			}
			lemt.setMod_count(0);
		/*	if(main_object.has("entered_by")) {
				lemt.setCreated_by((String)main_object.get("entered_by"));	
			} */
			if(main_object.has("kyc_pan")) {
				lemt.setPan_no(main_object.getString("kyc_pan"));	
			}
			if(main_object.has("license_no")){
               lemt.setLicense_no(main_object.getString("license_no"));
			}
			if(main_object.has("aadhaar_no")){
				lemt.setAadhaar_no(main_object.getString("aadhaar_no"));
			}
			if(main_object.has("license_validity")){
				log.info("date is :"+main_object.getString("license_validity"));
				SimpleDateFormat simpleDateFormat = new SimpleDateFormat(Constants.DATE_TIME_FORMAT);
				try {
					log.info("date:::"+main_object.getString("license_validity"));
					Date date = new Date(simpleDateFormat.parse(main_object.getString("license_validity")).getTime());
					lemt.setLicense_validity(date);
				} catch (ParseException e1) {
					e1.printStackTrace();
				}
			}
			
		/*	lemt.setLast_edited_by(createMerch.getUser_id());
			lemt.setLast_edited_at(new Date(System.currentTimeMillis())); */
			try{
				if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
					lemt.setLast_edited_at(new Date(System.currentTimeMillis()));
					lemt.setLast_edited_by(createMerch.getUser_id());
					getCurrentSession().update(lemt);
				} else {
					lemt.setCreated_at(new Date(System.currentTimeMillis()));
					lemt.setCreated_by(createMerch.getUser_id());
					getCurrentSession().save(lemt);
				}
				getCurrentSession().flush();
				temp += " SUCCESS";
				successData.add(temp);
				successData.add("");
			} catch(Exception e) {
				temp += " FAILED";
				successData.add(temp);
				successData.add("");
				e.printStackTrace();
			}
		}
		if(main_object.has("virtualAccount_details")){
			JSONArray virtualData =main_object.getJSONArray("virtualAccount_details");
			for(int i=0;i<virtualData.length();i++){
				int sz=  virtualData.length();
				log.info("size"+sz);
				JSONObject ithVirtualData= virtualData.getJSONObject(i);
				String virtualStr= "";
				String   bank_id_plus_bank_acc_no = ithVirtualData.getString("bank_id");
				String   virtualId                = ithVirtualData.getString("virtual_id");
				if(ithVirtualData.has("virtual_string") && (  ithVirtualData.getString("virtual_string") == null || ithVirtualData.getString("virtual_string").isEmpty() ) ){
					virtualStr=virtualId;
				}else if(!ithVirtualData.has("virtual_string")){
					virtualStr=virtualId;
				}else{
					virtualStr               = virtualId.concat(ithVirtualData.getString("virtual_string"));
				}
				String   eventId                  = ithVirtualData.getString("event_id");
				String   cr_dr_ind                = "C";
				log.info("bank_id"+bank_id_plus_bank_acc_no);
				log.info("virtualId"+virtualId);
				log.info("virtualStr"+virtualStr);
				log.info("eventId"+eventId);
				if( (sz == 1) && ( (bank_id_plus_bank_acc_no.isEmpty() || bank_id_plus_bank_acc_no == null ) && (virtualId.isEmpty() || virtualId == null ) && (eventId.isEmpty() || eventId == null ) && (virtualStr.isEmpty() || virtualStr == null )     ) ){
					break;
				}
				String[] parts                    = bank_id_plus_bank_acc_no.split("-");
				String   bankId                   = parts[0];
				String   bankAccNo                = parts[1];
				Query iemp_old= getCurrentSession().createQuery("from Intimation_Event_Mapper where bank_id= :bankId"
						+ " and bank_acct_number= :bankAccNo and virtual_id= :virtualId and cr_dr_ind= :cr_dr_ind  and instn_id=:instnId ")
						.setParameter("bankId", bankId)
						.setParameter("bankAccNo", bankAccNo)
						.setParameter("virtualId", virtualId)
						.setParameter("cr_dr_ind", cr_dr_ind)
						.setParameter("instnId", main_object.getString("instn_id"));
				List<Intimation_Event_Mapper> iempList = iemp_old.list();
				Intimation_Event_Mapper iemp= new Intimation_Event_Mapper();
				Boolean update_flag_iemp = true;
				if( iempList!=null && iempList.size()>0){
					iemp=iempList.get(0);	
				}
				else{
					update_flag_iemp=false;
				}
				//log.info("bank id:"+main_object.getString("bank_id"));
				if(bank_id_plus_bank_acc_no != null && !bank_id_plus_bank_acc_no.trim().isEmpty()){
					iemp.setBank_id(bankId);
					iemp.setBank_acct_number(bankAccNo);
					iemp.setCr_dr_ind(cr_dr_ind);
					if(!update_flag_iemp){
						String maxSrl= fetchMaxSerialNumberIEMP(bankId,bankAccNo,cr_dr_ind,virtualId);
						if(maxSrl != null && !maxSrl.trim().isEmpty()){
							log.info("max srl no"+maxSrl);
							int x=  Integer.parseInt(maxSrl);
							String nextVer= String.format("%02d", x + 1);
							log.info("next vers:"+nextVer);
							iemp.setSrl_num(nextVer);
						}else{
							iemp.setSrl_num("01");
						}
					}else {
						iemp.setCreated_by((String)main_object.get("entered_by"));
						iemp.setCreated_at(new Date(System.currentTimeMillis()));
					}
					iemp.setLast_edited_by((String)main_object.get("entered_by"));
					iemp.setLast_edited_at(new Date(System.currentTimeMillis()));
					iemp.setInstn_id(main_object.getString("instn_id"));
				}
				if(eventId != null &&  !eventId.trim().isEmpty()){
					iemp.setEvent_id(eventId);
				}
				if(virtualId != null && !virtualId.trim().isEmpty()){
					iemp.setVirtual_id(virtualId);
				}
				if(virtualStr != null && !virtualStr.trim().isEmpty()){
					iemp.setVirtual_str(virtualStr);
				}
				//TODO comment to be removed 
				//iemp.setConsumer_lookup("C");
				try{
					if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
						if(update_flag_iemp){
							getCurrentSession().update(iemp);
						}
						else{
							if( (bankId != null && !bankId.trim().isEmpty()) && (virtualId != null && !virtualId.trim().isEmpty()) )
								getCurrentSession().save(iemp);
						}
					} else {
						if((bank_id_plus_bank_acc_no != null && !bank_id_plus_bank_acc_no.trim().isEmpty()) && (virtualId != null && !virtualId.trim().isEmpty()) )
							getCurrentSession().save(iemp);
					}
					getCurrentSession().flush();
				} catch(Exception e) {
					e.printStackTrace();
				}
			}	
		}
	  if(createMerch.getOperation()!= null & createMerch.getOperation().equals("insert")){
		PropertyUtil obj = new PropertyUtil();
		String mat_flag=obj.getProperyValue(Constants.MAT_INSERT_FLAG);
	     if(mat_flag.equals("Y")){
	    	 if(main_object.has("context_id")) {
		    	 MAT mat = new MAT();
	    		 mat.setInstn_id(main_object.getString("context_id"));
	    	 mat.setMerchant_id(main_object.getString("instn_id"));
	    	 mat.setWallet_allwd('Y');
	    	 mat.setWallet_disable_flg('N');
	    	 mat.setMod_count(0);
	    	 mat.setCreated_by((String)main_object.get("entered_by"));
	    	 mat.setCreated_at(new Date(System.currentTimeMillis()));
	    	 log.info("saving mat record");
	    	 getCurrentSession().save(mat);
	    	}	 
	     }
	     }
		//to insert into MEMT
		successData.add("3. MERCHANT");
		Merchant_Master_Table memt = new Merchant_Master_Table();
		Query memt_old = getCurrentSession().createQuery("from Merchant_Master_Table where merchant_id = :created_for")
				.setParameter("created_for", main_object.getString("instn_id"));
		List<Merchant_Master_Table> memttList = memt_old.list();
		if(memttList != null && memttList.size() > 0) {
			memt = memttList.get(0);
		}
		if(main_object.has("instn_id")) {
			temp = "MERCHANT ID: " + main_object.getString("instn_id");
			memt.setMerchant_id(main_object.getString("instn_id"));	
		}
		
		if(main_object.has("use_older_le") && main_object.getBoolean("use_older_le")) {
			memt.setLegal_entity(Arrays.asList(main_object.getString("older_le_id").split(",")).get(0));
		} else {
			if(main_object.has("instn_id")) {
				memt.setLegal_entity(main_object.getString("instn_id"));
			}
		}
		if(main_object.has("trading_name")) {
			memt.setName((String)main_object.get("trading_name"));	
		}
		if(main_object.has("le__addr_line1")) {
			memt.setAddress1((String)main_object.get("le__addr_line1"));	
		}
		if(main_object.has("le_addr_line2")) {

			memt.setAddress2((String)main_object.get("le_addr_line2"));	
		}
		if(main_object.has("le_city_val") && main_object.getString("le_city_val") != null) {
			memt.setCity(main_object.getString("le_city_val"));
		}
		if(main_object.has("le_state_val") && main_object.getString("le_state_val") != null) {
			memt.setState(main_object.getString("le_state_val"));
		}
		if(main_object.has("le_country")){
			String leCountry = main_object.getString("le_country");
			if(leCountry != null && !leCountry.trim().isEmpty() ){
				memt.setCountry(leCountry);
			}
		}
		if(main_object.has("b_entity_type")){
			 String bType=main_object.getString("b_entity_type");
			 if(bType != null && !bType.trim().isEmpty()){
				 memt.setType(bType);
			 }
		 }
		if(main_object.has("le_pin")) {
			memt.setPincode((String)main_object.get("le_pin"));	
		}
		if(main_object.has("bc_first_name")) {
			memt.setBusiness_contact_first_name((String)main_object.get("bc_first_name"));	
		}
		if(main_object.has("bc_last_name")) {
			memt.setBusiness_contact_last_name((String)main_object.get("bc_last_name"));	
		}
		if(main_object.has("bc_mobile_number")) {
			memt.setBusiness_contact_mobile((String)main_object.get("bc_mobile_number"));	
		}
		if(main_object.has("bc_mobile_number2")) {
			memt.setBusiness_contact_mobile2((String)main_object.get("bc_mobile_number2"));
		}
		if(main_object.has("bc_landline_number")) {
			memt.setBusiness_contact_landline((String)main_object.get("bc_landline_number"));	
		}
		if(main_object.has("bc_email")) {
			memt.setBusiness_contact_email((String)main_object.get("bc_email"));	
		}
		if(main_object.has("bc_email2")) {
			memt.setBusiness_contact_email2((String)main_object.getString("bc_email2"));
		}
		if(main_object.has("ec_email")) {
			memt.setEmail_communication((String)main_object.getString("ec_email"));
		}
		if(main_object.has("report_email")){
			memt.setEmail_grp1((String)main_object.getString("report_email"));
		}
		if(main_object.has("merchant_class")) {
			memt.setMerchant_category_code((String)main_object.get("merchant_class"));	
		}
		if(main_object.has("abn_pmt_inst_flag") && CommonUtil.isSet((String)main_object.get("abn_pmt_inst_flag"))) {
			memt.setAbn_pmt_inst(((String)main_object.get("abn_pmt_inst_flag")).charAt(0));
		}else {
			memt.setAbn_pmt_inst('M');
		}
	   if(main_object.has("documentaion_status")){	
		   String docStatus = main_object.getString("documentaion_status");
		   if(docStatus !=null && !docStatus.trim().isEmpty()){
			   memt.setDocumentation_status(docStatus);
		   }
		}
		if(main_object.has("num_pos")) {
			memt.setNo_of_postype3_lic_purchased(Integer.parseInt(main_object.getString("num_pos")));	
		}
		
		if(main_object.has("bank_names")){
			if(((JSONObject)main_object.get("bank_names")).has("Name")){
				String bankName=   (String)((JSONObject)main_object.get("bank_names")).get("Name") ;
				log.info("Bank name is:"+bankName);
				if(bankName != null  && !bankName.trim().isEmpty() ){
			     memt.setBank_branch_name(bankName);
				}
			}
		}
		if(main_object.has("bd_ian")) {
			memt.setAccount_no((String)main_object.get("bd_ian"));
		}
		if(main_object.has("bd_ifsc")) {
			memt.setBank_ifsc_code((String)main_object.get("bd_ifsc"));
		}
		if(main_object.has("settlement_term")){
			String settlementTerm= main_object.getString("settlement_term");
		    Character c= settlementTerm.charAt(0);
           	memt.setChrg_appl_mthd(c);
		}
		memt.setFp_wallet_exist("0");
		//memt.setType(123);
		memt.setNotify_flg("Y");
		if(main_object.has("instn_class")) {
			String instn_class = main_object.getString("instn_class");
			if(instn_class.equals(Constants.SCHOOL_INSTN_CLASS)) {
				memt.setMerchant_app_id("SCHOOL");
			}else if(Constants.INV_MASTER_PARTY_INSTN_CLASSES.contains(instn_class)) {
				memt.setMerchant_app_id(Constants.INVOICE_APP_ID);
			}
			
		}
		if(main_object.has("split_payout")) {
			if(main_object.getBoolean("split_payout")) {
				memt.setPayout_bank_acct_id("00000004");
			} else {
		memt.setPayout_bank_acct_id("00000002");
			}
		}
	
		if(main_object.has("settlement_freq")){
		  String settlementFreq=  main_object.getString("settlement_freq");
		  if (settlementFreq != null &&  !settlementFreq.trim().isEmpty()){
		     memt.setPayout_freq_type(settlementFreq);
		  }
			  if( settlementFreq.equals("D") && main_object.has("settlement_days")){
				   int settlementDays = main_object.getInt("settlement_days");
					memt.setPayout_freq_day(settlementDays);
		} 
			  if( settlementFreq.equals("M") && main_object.has("monthly")){
				   int settlementDays = main_object.getInt("monthly");
					memt.setPayout_freq_day(settlementDays);
		      }
			  if( settlementFreq.equals("F") && main_object.has("fort_days")){
				   int settlementDays = main_object.getInt("fort_days");
			memt.setPayout_freq_day(settlementDays);
		}
		} 
		if(main_object.has("offset")) {
			memt.setPayout_freq_offset(main_object.getInt("offset"));
		}
		org.json.JSONArray merchant_developer_detail= new org.json.JSONArray();
		
		if(main_object.has("developer_detail1")){
			merchant_developer_detail.put(main_object.get("developer_detail1"));
		}
		if(main_object.has("direct_sales_agent")){
		 memt.setDirect_sales_agent(main_object.getString("direct_sales_agent"));
		}
		if(main_object.has("developer_detail2")){
			merchant_developer_detail.put(main_object.get("developer_detail2"));
		}
		memt.setAdditional_detail1(merchant_developer_detail.toString());
		if(main_object.has("relationship_manager")){
			memt.setRelationship_manager(main_object.getString("relationship_manager"));
		}
		memt.setMod_count(0);
		/*if(main_object.has("entered_by")) {
			memt.setCreated_by((String)main_object.get("entered_by"));	
		} */
		
		/*memt.setLast_edited_by(createMerch.getUser_id());
		memt.setLast_edited_at(new Date(System.currentTimeMillis())); */
		if(main_object.has("agg_merch_id")) {
			memt.setMerchant_aggregator((String)main_object.get("agg_merch_id"));
		}
		if(main_object.has("claim_required")) {
			if(main_object.getBoolean("claim_required")) {
				memt.setPmt_claim_reqd("Y");
			} else {
				memt.setPmt_claim_reqd("N");
			}
		}
		if(main_object.has("emi_subvent")) {
			if(main_object.getBoolean("emi_subvent")) {
				memt.setEmi_subvent("Y");
			} else {
				memt.setEmi_subvent("N");
			}
		}
		if(main_object.has("split_payout")) {
			if(main_object.getBoolean("split_payout")) {
				memt.setSplit_payout_allowed('Y');
			} else {
				memt.setSplit_payout_allowed('N');
			}
		}
		if(main_object.has("auto_reverse")) {
			if(main_object.getBoolean("auto_reverse")) {
				memt.setAuto_reverse("Y");
			} else {
				memt.setAuto_reverse("N");
			}
		}
		//TODO
		if(inmt.getInstn_class().equals(Constants.ACCOUNTS_PAYABLE_MERCHANT)){
			if(main_object.has("accts_pay_wallet")) {
				if(main_object.getBoolean("accts_pay_wallet")) {
					memt.setAccts_payable_wallet('Y');
					if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
						log.info("its a update process no need to create wallet");
					} else {
						try{
							String acctsPayableMerchId = uautDAO.fetch_1(uautDAO, Constants.FP_PAYABLE_MERCHANT_ID_KEY).getValue();
							AddWalletDTO addWalDTO = new AddWalletDTO();
							addWalDTO.setInstn_id(createMerch.getInstn_id());
							addWalDTO.setUser_id(createMerch.getUser_id());
							addWalDTO.setToken(createMerch.getToken());
							addWalDTO.setWallet_inst_id(acctsPayableMerchId);
							addWalDTO.setWallet_fmt_id(memt.getMerchant_id());
							serviceRequestHandler.process(MessageConstants.ADD_WALLET, addWalDTO);
							if(addWalDTO.getResp_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
								temp	+= "\n wallet created for this merchant\n";
							}else{
								temp	+= "\n wallet creation failed due to "+addWalDTO.getResp_msg()+"\n";
							}
						}catch(PortalException e){
							e.printStackTrace();
							temp	+= "\n wallet creation failed due to "+PortalException.getDescription(e.getMessage())+"\n";
						}catch(Exception e){
							e.printStackTrace();
							temp	+= "\n wallet creation failed with system error \n";
						} 
					}
				} else {
					memt.setAccts_payable_wallet('N');
				}
			}
		}
		if(main_object.has("empl_id")) {
			memt.setEmp_id((String)main_object.get("empl_id"));
		}
		if(main_object.has("bd_ban")) {
			memt.setAccount_name((String)main_object.get("bd_ban"));
		}
		//memt.setConv_fee_policy(123);
		if(!(createMerch.getOperation() != null && createMerch.getOperation().equals("update"))){
	           memt.setBulk_tmplt_id("ECP");
	       }
		
		try{
			if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
				memt.setLast_edited_at(new Date(System.currentTimeMillis()));
				memt.setLast_edited_by(createMerch.getUser_id());
				getCurrentSession().update(memt);
			} else {
				if(main_object.has("context_id")){
					String ContextId=main_object.getString("context_id");
					if(ContextId.equals(Constants.BAGRI))
					 memt.setTdr_comp_code(Constants.TDR_COMP_CODE);	
				}
				memt.setActive_from_date(new Date(System.currentTimeMillis()));
				memt.setCreated_at(new Date(System.currentTimeMillis()));
				memt.setCreated_by(createMerch.getUser_id());
				getCurrentSession().save(memt);
			}
			getCurrentSession().flush();
			temp += " SUCCESS";
			successData.add(temp);
			successData.add("");
		} catch(Exception e) {
			temp += " FAILED";
			successData.add(temp);
			successData.add("");
			e.printStackTrace();
		}
	 if(main_object.has("bd_ian") && main_object.has("bd_ifsc")){	
		if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")){
			Query query = getCurrentSession().createQuery("UPDATE BPI SET ben_bank_account_num = :bankAccNum,"
					+ " beneficiary_name = :benName,ifsc_code = :ifsc,"
					+ " last_edited_at =:dd,last_edited_by = :editedBy WHERE trim(status_flg)"
					+ " IS NULL AND bene_code = :merch_id");
			query.setParameter("bankAccNum", (String)main_object.get("bd_ian"));
			query.setParameter("benName", (String)main_object.get("legal_entity_name"));
			query.setParameter("ifsc", (String)main_object.get("bd_ifsc"));
			query.setParameter("dd", new Date(System.currentTimeMillis()));
			query.setParameter("editedBy", main_object.getString("entered_by"));
			query.setParameter("merch_id",(String)main_object.get("instn_id"));
			int updated = query.executeUpdate();
			if (updated == 0) {
				log.info("BPI not updated");
			}	
		}
	 }	
		successData.add("4. STORE LIST");
		//to insert into MEST
 if(main_object.has("store_details")) {
		GenerateShortCode gsc = new GenerateShortCode();
		org.json.JSONArray store_data = main_object.getJSONArray("store_details");
		log.info("store tabs length"+store_data.length());
		 for(int i=0; i< store_data.length();i++){
			 log.info("counter:"+i);
			 JSONObject ithStoreData=store_data.getJSONObject(i);
			 log.info("store id is:"+ithStoreData.getString("store_id"));
			Merchant_Store_Table mest = new Merchant_Store_Table();
			Query mest_old = getCurrentSession().createQuery("from Merchant_Store_Table where merc_id = :created_for and store_id = :store_id")
					.setParameter("created_for", main_object.getString("instn_id"))
						.setParameter("store_id",ithStoreData.getString("store_id"));
			List<Merchant_Store_Table> mestList = mest_old.list();
			Boolean update_flag = true;
			if(mestList != null && mestList.size() > 0) {
				mest = mestList.get(0);
			} else {
				update_flag = false;
			}
				if(ithStoreData.has("store_id")){
					String storeId= ithStoreData.getString("store_id");
						temp = "STORE ID: " + storeId ;
						mest.setStore_id(storeId);
			}
			if(main_object.has("instn_id")) {
				mest.setMerc_id(main_object.getString("instn_id"));
			}
				if(ithStoreData.has("store_name")){
					String storeName= ithStoreData.getString("store_name");
					 mest.setStore_name(storeName);
			}
				if(ithStoreData.has("store_locator")){
					String storeadd1= ithStoreData.getString("store_locator");
					mest.setStore_addr_line2(storeadd1);
			}
				if(ithStoreData.has("store_address")){
					String storeadd2= ithStoreData.getString("store_address");
					mest.setStore_addr_line1(storeadd2);
			}
			//mest.setStore_addr_line2(123);
				if(ithStoreData.has("store_telephone")){
					String storeTelephone= ithStoreData.getString("store_telephone");
					  mest.setStore_phone(storeTelephone);
			}
				if(ithStoreData.has("store_mobile")){
					String storeMobile= ithStoreData.getString("store_mobile");
					  mest.setStore_mobile(storeMobile);
			}
				if(ithStoreData.has("store_contact_name")){
					String storeContactName= ithStoreData.getString("store_contact_name");
			          mest.setStore_contact_name(storeContactName);
			}
				if(ithStoreData.has("store_country")){
					String storeCountry= ithStoreData.getString("store_country");
				    mest.setStore_country(storeCountry); 
			}
				if(ithStoreData.has("store_state")){
					String storeState= ithStoreData.getString("store_state");
				      mest.setStore_state(storeState);
			}
				if(ithStoreData.has("store_city")){
					String storeCity= ithStoreData.getString("store_city");
				      mest.setStore_city(storeCity);
			}
				if(ithStoreData.has("store_email")){
					String storeEmail= ithStoreData.getString("store_email");
				      mest.setStore_email(storeEmail); 
			}
				if(ithStoreData.has("store_pin")){
					String storePin= ithStoreData.getString("store_pin");
				     mest.setStore_pin(storePin);
			}
			mest.setMod_count(0);
		/*	if(main_object.has("entered_by")) {
				mest.setCreated_by((String)main_object.get("entered_by"));
			}
			mest.setLast_edited_by(createMerch.getUser_id());
			mest.setLast_edited_at(new Date(System.currentTimeMillis())); */
			if(update_flag == false) {
				try{
					/*	mest.setCreated_at(new Date(System.currentTimeMillis()));
						mest.setActive_from_date(new Date(System.currentTimeMillis())); */
					PropertyFile property= this.fetch_1(this, Constants.NEXT_SHORT_CODE);
					mest.setShort_code(gsc.generateShortCode(property.getValue()));
					temp += ", SHORT CODE: " + mest.getShort_code();
					PropertyFile pr = new PropertyFile();
					pr.setKey(Constants.NEXT_SHORT_CODE);
					pr.setValue(Integer.toString((Integer.parseInt(property.getValue()) + 1)));
					try{
						getCurrentSession().merge(pr);
						getCurrentSession().flush();
					} catch(Exception e) {
						e.printStackTrace();
					}
				} catch(PortalException e) {
					e.printStackTrace();
				}
			}
			try{
				if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
					if(update_flag) {
						mest.setLast_edited_by(createMerch.getUser_id());
						mest.setLast_edited_at(new Date(System.currentTimeMillis()));
						getCurrentSession().update(mest);
					} else {
						mest.setCreated_by(createMerch.getUser_id());
						mest.setCreated_at(new Date(System.currentTimeMillis()));
						mest.setActive_from_date(new Date(System.currentTimeMillis()));
						getCurrentSession().save(mest);
					}
				} else {
					mest.setCreated_by(createMerch.getUser_id());
					mest.setCreated_at(new Date(System.currentTimeMillis()));
					mest.setActive_from_date(new Date(System.currentTimeMillis()));
					getCurrentSession().save(mest);
				}
				temp += ", SUCCESS";
				successData.add(temp);
			} catch(Exception e) {
				temp += ", FAILED";
				successData.add(temp);
				e.printStackTrace();
			}
		}
	}	 
		successData.add("");
		successData.add("5. USERS LIST");
		//to insert into UAUT
	
		if(!(createMerch.getOperation() != null && createMerch.getOperation().equals("update"))){	
			log.info("user Creation");
			if(main_object.has("Users")) {	
				org.json.JSONArray jarr = (org.json.JSONArray)main_object.get("Users");
				String users_to_activate = new String();
				for(int i = 0; i < jarr.length(); i++) {
					JSONObject jobj = (JSONObject)jarr.get(i);
					Uaut_Table uaut = new Uaut_Table();
					Query uaut_old = getCurrentSession().createQuery("from Uaut_Table where user_instn_Id = :created_for and user_Id = :user_id")
							.setParameter("created_for", main_object.getString("instn_id"))
							.setParameter("user_id", jobj.getString("user_id"));
					List<Uaut_Table> uautList = uaut_old.list();
					Boolean update_flag = true;
					if(uautList != null && uautList.size() > 0) {
						uaut = uautList.get(0);
						users_to_activate += uaut.getFmt_user_id() + ",";
					} else {
						users_to_activate +=  jobj.getString("user_id") + ",";
						update_flag = false;
					}
					uaut.setUser_instn_Id((String)main_object.get("instn_id"));
					temp = "USER ID: " + jobj.getString("user_id");
					uaut.setUser_Id(jobj.getString("user_id"));
					uaut.setFmt_user_id(jobj.getString("user_id"));
					uaut.setRoles(((JSONObject)jobj.get("user_role")).getString("ID"));
					uaut.setUdf_role(((JSONObject)jobj.get("user_role")).getString("ID"));
					uaut.setLast_edited_by(createMerch.getUser_id());
					uaut.setLast_edited_at(new Date(System.currentTimeMillis()));
					if(!(createMerch.getOperation() != null && createMerch.getOperation().equals("update"))) {
						uaut.setU_passwd(Constants.MERCHANT_USER_DEF_PASS);
						temp += ", PASSWORD: " + uaut.getU_passwd();
						uaut.setActive_from_date(new Date(System.currentTimeMillis()));
						uaut.setNew_user_flag("0");
						uaut.setForce_passwd_change_flag("0");
						uaut.setUser_first_name(jobj.getString("user_id"));
						uaut.setUser_last_name(jobj.getString("user_id"));
						String raw = "{}";
						uaut.setPreferences(raw.getBytes());
						uaut.setMod_count(0);
					}
					try{
						if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
							/*	if(update_flag) {
						uaut.setLast_edited_at(new Date(System.currentTimeMillis()));
						uaut.setLast_edited_by(createMerch.getUser_id());
                         getCurrentSession().update(uaut);
					} else {
						uaut.setCreated_at(new Date(System.currentTimeMillis()));
						uaut.setCreated_by(createMerch.getUser_id());
						getCurrentSession().save(uaut);
					}  */
						} else {
							uaut.setCreated_at(new Date(System.currentTimeMillis()));
							uaut.setCreated_by(createMerch.getUser_id());
							getCurrentSession().save(uaut);
						}
						getCurrentSession().flush();
						temp += ", SUCCESS";
						successData.add(temp);
					} catch(Exception e) {
						temp += ", FAILED";
						successData.add(temp);
						e.printStackTrace();
					}
				}
				createMerch.setUsersToActivate(users_to_activate);

			}	

		}	

		successData.add("");
		successData.add("6. PAYOUTS");	
		MPT mpt = new MPT();
		Query mpt_old = getCurrentSession().createQuery("from MPT where merchant_id = :merch_id")
				.setParameter("merch_id", main_object.getString("instn_id"));
		List<MPT> mptList = mpt_old.list();
		if(mptList != null && mptList.size()>0)
			mpt=mptList.get(0);	
		if(main_object.has("settlement_type")){
			String settlementType= main_object.getString("settlement_type");
		    Character c= settlementType.charAt(0);
	        mpt.setPayout_transfer_type(c);
		}
		if(main_object.has("instn_id")){
			mpt.setMerchant_id(main_object.getString("instn_id"));
		}
		
		if(main_object.has("settlement_freq")){
		   String setFreq= main_object.getString("settlement_freq");
		   if(setFreq != null && !setFreq.trim().isEmpty()){
		      mpt.setPayout_freq_type(setFreq);
		   }
		     if( setFreq.equals("D") && main_object.has("settlement_days")){
				   int settlementDays = main_object.getInt("settlement_days");
				   mpt.setPayout_freq_day(settlementDays);
		}
			  if( setFreq.equals("M") && main_object.has("monthly")){
				   int settlementDays = main_object.getInt("monthly");
			mpt.setPayout_freq_day(settlementDays);
		      }
			  if( setFreq.equals("F") && main_object.has("fort_days")){
				   int settlementDays = main_object.getInt("fort_days");
				   mpt.setPayout_freq_day(settlementDays);
		      }
		}
		mpt.setPayout_bank_acct_id("00000002");
		
		mpt.setMod_count(0);
		if(main_object.has("offset")) {
			mpt.setPayout_freq_offset(Integer.parseInt(main_object.getString("offset")));
		}
		try{
			if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
				mpt.setLast_edited_at(new Date(System.currentTimeMillis()));
				mpt.setLast_edited_by(createMerch.getUser_id());
				getCurrentSession().update(mpt);
			} else {
				if(main_object.has("instn_id")) {
					mpt.setBene_code(main_object.getString("instn_id"));
				}
				mpt.setCreated_at(new Date(System.currentTimeMillis()));
				mpt.setCreated_by(createMerch.getUser_id());
                 getCurrentSession().save(mpt);
			}
			getCurrentSession().flush();
			successData.add("SUCCESS");
			successData.add("");
		} catch(Exception e) {
			successData.add("FAILED");
			successData.add("");
			e.printStackTrace();
		}
		
		successData.add("7. PAYMENT GATEWAY DETAILS");
		//to insert into PG_MPT
		PG_MPT pg_mpt = new PG_MPT();
		Query pg_mpt_old = getCurrentSession().createQuery("from PG_MPT where id = :created_for")
				.setParameter("created_for", main_object.getString("instn_id"));
		List<PG_MPT> pgMptList = pg_mpt_old.list();
		if(pgMptList != null && pgMptList.size() > 0) {
			pg_mpt = pgMptList.get(0);
		}	
		if(main_object.has("legal_entity_name")) {
			pg_mpt.setDisplay_name((String)main_object.get("legal_entity_name"));	
		}
		pg_mpt.setCss("");
		pg_mpt.setImage("");
 
		if(createMerch.getMain_object_c()!=null){	
			String merch_id="";
		    JSONObject main_object_c_tmp = new JSONObject(createMerch.getMain_object_c().toString());
			JSONArray selectedProductsWithEvents = new JSONArray();
			for (Object key1 : ( main_object_c_tmp).keySet()) {
			    String keyStr = (String)key1;
			    log.info("keys:"+keyStr);
			    JSONObject keyvalue = (JSONObject) main_object_c_tmp.get(keyStr);
			    for(Object key2 : ( keyvalue).keySet()){
			    	String keyStr1 = (String)key2;
			    	JSONObject val = (JSONObject) keyvalue.get(keyStr1);
			    	if(val.toString().equals("{}") ){
				 	}else{
				 		merch_id=val.getString("instn_id");
			        	JSONObject j = new JSONObject();
					 	j.put("key", keyStr);
					 	j.put("value", keyStr1);
					 	selectedProductsWithEvents.put(j);
			        }
				}
			}	
		String apply_conv_fee = "";
			for(int counter=0;counter<selectedProductsWithEvents.length();counter++){	
			    JSONObject productEventValue = selectedProductsWithEvents.getJSONObject(counter);
			    String product = productEventValue.getString("key");
			    String event   = productEventValue.getString("value");
			    JSONObject product_event_data=new JSONObject(createMerch.getMain_object_c()).getJSONObject(product).getJSONObject(event);
			       if(product.equals("PG")){
			         if(event.equals("CONVFEE")){	   
				            if(product_event_data.has("apply_conv_fee")) {
								if(product_event_data.getBoolean("apply_conv_fee")) {
				apply_conv_fee = "Y";
				pg_mpt.setApply_conv_fee(apply_conv_fee);
									if(apply_conv_fee.equals("Y"))
									break;	
			} else {
				apply_conv_fee = "N";
				pg_mpt.setApply_conv_fee(apply_conv_fee);
			}
		 }
			         }else{
			        	 apply_conv_fee = "N";
					     pg_mpt.setApply_conv_fee(apply_conv_fee);
			        }
			       }	   
		    }
		}
			if(main_object.has("pg_instn_class")){
			 pg_mpt.setInstn_class(main_object.getString("pg_instn_class"));	
		}
		try{
			if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
			log.info("inside pg_mpt update");
			    pg_mpt.setLast_edited_at(new Date(System.currentTimeMillis()));
			    pg_mpt.setLast_edited_by(main_object.getString("entered_by"));
			    getCurrentSession().update(pg_mpt);
			} else {
			 log.info("pg_mpt insert");
				pg_mpt.setId((String)main_object.get("instn_id"));
				try{
					PropertyFile property = uautDAO.fetch_1(uautDAO, Constants.PAYMENT_TYPES);
					if(property != null) {
						pg_mpt.setPayment_types(property.getValue());
					}
				} catch(Exception e) {
					e.printStackTrace();
				}
			    pg_mpt.setCreated_at(new Date(System.currentTimeMillis()));
			    pg_mpt.setCreated_by(main_object.getString("entered_by"));
				getCurrentSession().save(pg_mpt);
			}
			getCurrentSession().flush();
			successData.add("SUCCESS");
			successData.add("");
		} catch(Exception e) {
			successData.add("FAILED");
			successData.add("");
			e.printStackTrace();
		}
		PG_IIT_SYN pg_iit_syn = fetchPG_IIT((String)main_object.get("instn_id"));
		if(main_object.has("seamless_allwd_flag") && main_object.getBoolean("seamless_allwd_flag")) {
			if(pg_iit_syn==null) {
				pg_iit_syn = new PG_IIT_SYN();
				pg_iit_syn.setInstn_id((String)main_object.get("instn_id"));
		    	pg_iit_syn.setCreated_by(createMerch.getInstn_id()+Constants.HYPHEN+createMerch.getUser_id());
		    	pg_iit_syn.setCreated_at(new Date(System.currentTimeMillis()));
			}
			pg_iit_syn.setLast_edited_by(createMerch.getInstn_id()+Constants.HYPHEN+createMerch.getUser_id());
	    	pg_iit_syn.setLast_edited_at(new Date(System.currentTimeMillis()));
		    pg_iit_syn.setSeamless_allwd(Constants.Y);
		    try {
		    	getCurrentSession().saveOrUpdate(pg_iit_syn);
		    	successData.add(" PG_IIT_Record inserted or updated ");
		    }catch(Exception e) {
		    	log.error(LoggerUtil.getStackTrace(e));
		    	successData.add(" PG_IIT_Record insertion failed");
		    	throw e;
		    }
		}else {
			if(pg_iit_syn==null) {
				log.debug("no pg_iit_syn record so proceeding ");
			}else {
				pg_iit_syn.setLast_edited_by(createMerch.getInstn_id()+Constants.HYPHEN+createMerch.getUser_id());
		    	pg_iit_syn.setLast_edited_at(new Date(System.currentTimeMillis()));
			    pg_iit_syn.setSeamless_allwd(Constants.N);
			    try {
			    	getCurrentSession().saveOrUpdate(pg_iit_syn);
			    	successData.add(" PG_IIT_Record inserted or updated ");
			    }catch(Exception e) {
			    	log.error(LoggerUtil.getStackTrace(e));
			    	successData.add(" PG_IIT_Record insertion failed");
			    	throw e;
			    }
			}
		    
		}
		
		//to insert into EVT_TO_TMPLT
		successData.add("8. EVENT TO TEMPLATE MAPPING");
		EvtToTmplt evt_to_tmplt = new EvtToTmplt();
		evt_to_tmplt.setEvtId("CP");
		evt_to_tmplt.setMerchId((String)main_object.get("instn_id"));
		evt_to_tmplt.setMsgName("collect_pay_upload");
		evt_to_tmplt.setTmpltId("TMPL001");
		log.info("reached till evt_to_tmplt: " + evt_to_tmplt.toString());
		try{
			if(createMerch.getOperation() != null && createMerch.getOperation().equals("update")) {
			} else {
				getCurrentSession2().save(evt_to_tmplt);
			}
			getCurrentSession2().flush();
			successData.add("SUCCESS");
		} catch(Exception e) {
			e.printStackTrace();
			successData.add("FAILED");
		}
		createMerch.setSuccess_data(successData);
		Query query = getCurrentSession().createQuery("update Mof"
				+ " set verified_by = :verBY"
				+ " ,verified_flag = :verFlg"
				+ " ,verified_at = :verAt"
				+ " where form_id = :formId");
		query.setParameter("verBY", createMerch.getUser_id());
		query.setParameter("verFlg", "V");
		query.setParameter("verAt", new Date(System.currentTimeMillis()));
		query.setParameter("formId", createMerch.getForm_id());
		int updated = query.executeUpdate();
		if (updated == 0) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		
		UIController.merchant_hashmap.put(memt.getMerchant_id()+Constants.MERCH_NAME_TAG, memt.getName());
		log.info("Inserted successfully__");
		
     }
		if(createMerch.getMain_object_c()!=null){	
     		String merch_id="";
			log.info("charges main object"+createMerch.getMain_object_c().toString());
			JSONObject main_object_c_tmp = new JSONObject(createMerch.getMain_object_c().toString());
			JSONArray selectedProductsWithEvents = new JSONArray();
			for (Object key1 : ( main_object_c_tmp).keySet()) {
			    String keyStr = (String)key1;
			    log.info("keys:"+keyStr);
			    JSONObject keyvalue = (JSONObject) main_object_c_tmp.get(keyStr);
			    for(Object key2 : ( keyvalue).keySet()){
			    	String keyStr1 = (String)key2;
			    	JSONObject val = (JSONObject) keyvalue.get(keyStr1);
			    	if(val.toString().equals("{}") ){
				 	}else{
				 		merch_id=val.getString("instn_id");
			        	JSONObject j = new JSONObject();
					 	j.put("key", keyStr);
					 	j.put("value", keyStr1);
					 	selectedProductsWithEvents.put(j);
			        }
				}
			} 
			log.info("merchant_id:"+merch_id);
			log.info("selected product json"+selectedProductsWithEvents.toString());
	for(int counter=0;counter<selectedProductsWithEvents.length();counter++){	
		    JSONObject productEventValue = selectedProductsWithEvents.getJSONObject(counter);
		    String product = productEventValue.getString("key");
		    String event   = productEventValue.getString("value");
		   JSONObject main_object_c=new JSONObject(createMerch.getMain_object_c()).getJSONObject(product).getJSONObject(event);
			String conv_fee_policy = main_object_c.getJSONObject("conv_fee_policy").getJSONObject("SelectedOption").getString("ID");
			String code = "";
			boolean isExistingMerchant = isMerchantExisting(main_object_c.getString("instn_id"));
			if(!isExistingMerchant) {
				throw new PortalException(PortalException.NON_EXISTING_MERCH_CHRG);
			}
			if(product.equals("PG") && event.equals("TDR")){
				if(!main_object_c.getBoolean("apply_conv_fee")) {
					code = "TDR-" + main_object_c.getString("instn_id");
				}
			}else if(product.equals("PG") && event.equals("CONVFEE")){
			if(main_object_c.getBoolean("apply_conv_fee")) {
				code = main_object_c.getString("instn_id") + "CONVFEE";
				}
			}else if(product.equals("AP") && event.equals("TDR")){
				code=main_object_c.getString("instn_id")+"CASHOUT";
			} else {
				code=main_object_c.getString("instn_id")+"POSTDR";
			}
			CCM ccm = new CCM();
			if(product.equals("PG") && event.equals("TDR")){
				if(!main_object_c.getBoolean("apply_conv_fee")) {
				    ccm.setCode(code);
					ccm.setCode_desc("TDR createMerch for " + main_object_c.getString("instn_id"));
				}
			}else if(product.equals("PG") && event.equals("CONVFEE")){
			if(main_object_c.getBoolean("apply_conv_fee")) {
				ccm.setCode(code);
				ccm.setCode_desc("Convenience fee for " + main_object_c.getString("instn_id"));
				}
			}else if(product.equals("AP") && event.equals("TDR")){
			    ccm.setCode(code);
				ccm.setCode_desc("Account Payable TDR fee for " + main_object_c.getString("instn_id"));
			} else {
				ccm.setCode(code);
				ccm.setCode_desc("POS TDR  fee for " + main_object_c.getString("instn_id"));
			}
			ccm.setMod_count(1);
			ccm.setLast_edited_at(new Date(System.currentTimeMillis()));
			ccm.setCreated_at(new Date(System.currentTimeMillis()));
			ccm.setCreated_by(createMerch.getUser_id());
			ccm.setLast_edited_by(createMerch.getUser_id());
			try{
				if(createMerch.getOperation_c() == null || (createMerch.getOperation_c() != null && (!createMerch.getOperation_c().equals("update")))) {
					getCurrentSession().save(ccm);
				}
				getCurrentSession().flush();
			} catch(Exception e) {
				e.printStackTrace();
			}
			IEC iec = new IEC();
			iec.setInstn_id(main_object_c.getString("instn_id"));
			if(product.equals("PG") && event.equals("TDR")){
				if(!main_object_c.getBoolean("apply_conv_fee")) {
			    	iec.setEvent_id("TDR");
					iec.setRound_off(1); 
					iec.setRound_off_ind("H");
				}
			}else if(product.equals("PG") && event.equals("CONVFEE")){
			if(main_object_c.getBoolean("apply_conv_fee")) {
				iec.setEvent_id("CONVFEE");
				iec.setRound_off(2); // TODO may change in future
				iec.setRound_off_ind("L"); //TODO may change in future
				}
			}else if(product.equals("AP") && event.equals("TDR")){
				iec.setEvent_id("CASHOUT");
				iec.setRound_off(1); 
				iec.setRound_off_ind("H"); 
			} else {
			    iec.setEvent_id("POSTDR");
				iec.setRound_off(1); // TODO may change in future
				iec.setRound_off_ind("H"); //TODO may change in future
			}
			iec.setChrg_code(ccm.getCode());
			iec.setMod_count(1);
			iec.setLast_edited_at(new Date(System.currentTimeMillis()));
			iec.setCreated_at(new Date(System.currentTimeMillis()));
			iec.setCreated_by(createMerch.getUser_id());
			iec.setLast_edited_by(createMerch.getUser_id());
			try{
				if(createMerch.getOperation_c() == null || (createMerch.getOperation_c() != null && (!createMerch.getOperation_c().equals("update")))) {
					getCurrentSession().save(iec);
				}
				getCurrentSession().flush();
			} catch(Exception e) {
				e.printStackTrace();
			}
			int pre_version = getPrevVersion(code);
			String pre_ver_str = String.format("%03d", pre_version);
			String curr_ver_str = String.format("%03d", pre_version + 1);
			log.info("pre_ver_str is::"+pre_ver_str);
			log.info("curr_ver_str is::"+curr_ver_str);
			Date curr_start_date = getCurrStartDate();
			if(createMerch.getOperation_c() == null || (createMerch.getOperation_c() != null && (!createMerch.getOperation_c().equals("update")))) {
				java.util.Date today_start_date  = CommonUtil.setDateStart(new java.util.Date()); 
				curr_start_date = new Date(today_start_date.getTime());
			}
			Date prev_end_date = getPrevEndDate();
			if(pre_version != 0) {
				Query query1 = getCurrentSession().createQuery("delete from CCD where code = :code and start_date > :start_date")
						.setParameter("code", code)
						.setParameter("start_date", new Date(System.currentTimeMillis()));
				int deleted = query1.executeUpdate();
				log.info("deleted: " + deleted);
			}
			org.json.JSONArray keys =  main_object_c.getJSONArray("keys");
			for(int i = 0; i < keys.length(); i++) {
				String first_level_key = keys.getString(i);
				JSONObject first_level_json = main_object_c.getJSONObject(first_level_key);
				String second_level_key = first_level_json.getJSONArray("keys").getString(0);
				JSONObject second_level_json = first_level_json.getJSONObject(second_level_key);
				org.json.JSONArray jarr = second_level_json.getJSONArray("charge");
				for(int j = 0; j < jarr.length(); j++) {
					JSONObject third_level_json = jarr.getJSONObject(j);
					CCD ccd = new CCD();
					ccd.setCode(ccm.getCode());
					ccd.setCalc_src(third_level_json.getJSONObject("Selected").getString("value"));
					if(third_level_json.getString("calc_type").equals("FIXED")) {
						ccd.setFix_val(third_level_json.getDouble("fix_value"));
						ccd.setCalc_type("F");
					} else if(third_level_json.getString("calc_type").equals("PERCENTAGE")) {
						Double percentage = third_level_json.getDouble("pct_value");
						if(main_object_c.getBoolean("apply_conv_fee")) {
							percentage = (100 * percentage)/(100 - percentage);
						}
						log.info("percentage is::"+percentage);
						ccd.setPct_val(percentage);
						ccd.setCalc_type("P");
					} else {
						Double percentage = third_level_json.getDouble("pct_value");
						if(main_object_c.getBoolean("apply_conv_fee")) {
							percentage = (100 * percentage)/(100 - percentage);
						}
						ccd.setPct_val(percentage);
						ccd.setFix_val(third_level_json.getDouble("fix_value"));
						ccd.setCalc_type("B");
					}
					ccd.setStart_date(curr_start_date);
					ccd.setEnd_date(new Date(4101388200000L));
					if(third_level_json.has("fixed_diff_flag")) {
						ccd.setFixed_diff_flag(third_level_json.getString("fixed_diff_flag"));
					}
					if(third_level_json.has("max_amt")) {
						ccd.setMax_amt(third_level_json.getDouble("max_amt"));
					}
					if(third_level_json.has("min_amt")) {
						ccd.setMin_amt(third_level_json.getDouble("min_amt"));
					}
					ccd.setMod_count(1);
					if(third_level_json.has("range_start_value")) {
						ccd.setRange_start_value(third_level_json.getDouble("range_start_value"));
					}
					if(third_level_json.has("range_end_value")) {
						ccd.setRange_end_value(third_level_json.getDouble("range_end_value"));
					}
					ccd.setVer(curr_ver_str);
					if(third_level_json.has("srl_num")) {
						ccd.setSrl_num(third_level_json.getString("srl_num"));
					}
					ccd.setLast_edited_at(new Date(System.currentTimeMillis()));
					ccd.setCreated_at(new Date(System.currentTimeMillis()));
					try{
						log.info("about to save");
				        getCurrentSession().save(ccd);
						getCurrentSession().flush();
					    log.info("data saved");
					} catch(Exception e) {
						e.printStackTrace();
					}
				}
			}
			if(pre_version != 0) {
				Query query2 = getCurrentSession().createQuery("update CCD set end_date = :end_date where code = :code and ver = :ver")
						.setParameter("end_date", prev_end_date)
						.setParameter("code", code)
						.setParameter("ver", pre_ver_str);
				int updated = query2.executeUpdate();
				System.out.println("updated = " + updated);
			}
		  
		if(product.equals("PG")){
			
			String apply_conv_fee = "";
			if(main_object_c.has("apply_conv_fee")) {
				if(main_object_c.getBoolean("apply_conv_fee")) {
					apply_conv_fee = "Y";
				} else {
					apply_conv_fee = "N";
				}
			}
			if(apply_conv_fee.equals("Y")) {
				Query query1 = getCurrentSession().createQuery("update PG_MPT set apply_conv_fee = :apply_conv where id = :instn_id");
				query1.setParameter("apply_conv", apply_conv_fee);
				query1.setParameter("instn_id", main_object_c.getString("instn_id"));
				int updated1 = query1.executeUpdate();
				if (updated1 == 0) {
					PortalException e = new PortalException(PortalException.NOT_SETUP);
					throw e;
				}
				Query query2 = getCurrentSession().createQuery("update Merchant_Master_Table set conv_fee_policy = :policy where merchant_id = :instn_id");
				query2.setParameter("policy", conv_fee_policy);
				query2.setParameter("instn_id", main_object_c.getString("instn_id"));
				int updated2 = query2.executeUpdate();
				if (updated2 == 0) {
					PortalException e = new PortalException(PortalException.NOT_SETUP);
					throw e;
				}
			}
			try{
				if(main_object_c.has("applPaySources")){
					log.info("apply pay sources found ");
					PG_MPT pg_mpt = fetchPG_MPT(main_object_c.getString("instn_id"));
					if(pg_mpt!=null){
						log.info("existing payment sources "+pg_mpt.getPayment_types());
						String paySources = "|"; 
						org.json.JSONArray applPaySources = main_object_c.getJSONArray("applPaySources");
						log.info("appl pay sources object "+applPaySources.toString());
						for(int i=0;i<applPaySources.length();i++){
							JSONObject source              = applPaySources.getJSONObject(i);
							log.info("pay sources object "+source.toString());
							if(source.getBoolean("selected")){
								paySources += source.getString("value")+"|";
								log.info("updated pay types option "+paySources);
							}else{
								log.info("skipped pay source "+source.getString("value"));
							}
						}
						pg_mpt.setPayment_types(paySources);
						pg_mpt.setLast_edited_at(new Date(System.currentTimeMillis()));
						pg_mpt.setLast_edited_by(createMerch.getInstn_id()+Constants.HYPHEN+createMerch.getUser_id());
						insertOrUpdateRecord(pg_mpt, "U");
						log.info("updated pg mpt record");
						PG_IIT_SYN pg_iit = fetchPG_IIT(main_object_c.getString("instn_id"));
						if(pg_iit!=null){
							log.info("existing payment sources for iit "+pg_iit.getPrtmitted_payment_types());
							pg_iit.setPrtmitted_payment_types(paySources);
							pg_iit.setLast_edited_at(new Date(System.currentTimeMillis()));
							pg_iit.setLast_edited_by(createMerch.getInstn_id()+Constants.HYPHEN+createMerch.getUser_id());
							try{
								insertOrUpdateRecord(pg_iit, "U");
								log.info("updated pg iit record");
							}catch(Exception e){
								e.printStackTrace();
								log.info("failed to update pg_iit");				
							}
						}else{
							log.info("No PG iit record found so notinh to update");
						}
					}else{
						log.info("failed to fetch PG_mpt data so skipping ");
					}
					
				}else{
					log.info("applypaysources object not available so skipping");
				}
			}catch(Exception e ){
				e.printStackTrace();
				log.info("failed to update pg_mpt");
				} 		
	   }
	}
			Query query = getCurrentSession().createQuery("update Mof"
					+ " set verified_by = :verBY"
					+ " ,verified_flag = :verFlg"
					+ " ,verified_at = :verAt"
					+ " where form_id = :formId");
			query.setParameter("verBY", createMerch.getUser_id());
			query.setParameter("verFlg", "V");
			query.setParameter("verAt", new Date(System.currentTimeMillis()));
			query.setParameter("formId", createMerch.getForm_id_c());
			int updated = query.executeUpdate();
			if (updated == 0) {
				PortalException e = new PortalException(PortalException.NOT_SETUP);
				throw e;
			}
			log.info("Charges Inserted successfully__");
		/*	if(createMerch.getOperation_c() == null || (createMerch.getOperation_c() != null && (!createMerch.getOperation_c().equals("update")))) {
				NotifyNewMerchantDTO ioMessage = new NotifyNewMerchantDTO();
				ioMessage.setInstnId(createMerch.getInstn_id());
				ioMessage.setUserId(createMerch.getUser_id());
				ioMessage.setToken(createMerch.getToken());
				ioMessage.setMerchantId(merch_id);
				ioMessage = (NotifyNewMerchantDTO)serviceRequestHandler.process(MessageConstants.NOTIFY_NEW_MERCH, ioMessage);
			} */
		}
		log.info("Reached end");
		return createMerch;
	}
	public boolean check_eligible(APIKeyDTO apiDTO) throws PortalException{
		
		
		Super_Merchant_Master smmt = new Super_Merchant_Master();
		smmt.setInstn_id(apiDTO.getInstn_id());
		PropertyFile allowed_address_type = this.fetch_1(this,"ALLWD_ADDRESS_TYPES");
		PropertyFile allowed_txns_type = this.fetch_1(this,"ALLWD_TXN_TYPES");
		smmt.setAllwd_addr_type(allowed_address_type.getValue());
		smmt.setAllwd_txn_type(allowed_txns_type.getValue());
		smmt.setMod_count("0");
		smmt.setTran_auth("Y");
		smmt.setApi_key("");
		smmt.setCreate_by(apiDTO.getInstn_id()+Constants.HYPHEN+apiDTO.getUser_id());
		Date d = new Date(System.currentTimeMillis());
		smmt.setCreated_at(d);
		smmt.setLast_edited_at(d);
		smmt.setLast_edited_by(apiDTO.getInstn_id()+Constants.HYPHEN+apiDTO.getUser_id());//instn_id
		Query query = getCurrentSession().createQuery(" FROM Super_Merchant_Master WHERE INSTITUTION_ID = :instn_id ");
		query.setParameter("instn_id", apiDTO.getInstn_id());
		log.info(apiDTO.getInstn_id());
		List list = null;
		try{
			list = (List)query.list();
		}
		catch(Exception e){
			log.info(e);
		}
		try{
			if(list == null || list.size() == 0 ){
				getCurrentSession().save(smmt);
			}
		}
	    catch(Exception e){
	    	log.info(e);
	    	return false;
	    }
		return true;
	}
	private ArrayList<RevTranDTO> fetch_rrl_for_api(InquireReversalDTO request) {
		// Aggregator needs the service for someone else hence, he has to
		// provide merchant id that must belongs under aggregator. else 
		// service given for the signed merchant. 
		
		Query query = null;
		if((request.getMerchant_id() != null && request.getMerchant_id() != "") && !request.getId().equals(request.getMerchant_id())){
			if(request.getRev_pay_ref() != null && request.getRev_pay_ref() != "" ){
				query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE"
		                + " (INSTN_ID =:merchant_id and INSTN_ID in(select merchant_id from Merchant_Master_Table where merchant_aggregator=:aggr_id)) and "
		                + " rev_pay_ref =:rev_ref ")
		               .setParameter("aggr_id",request.getId())
		               .setParameter("merchant_id",request.getMerchant_id())
		               .setParameter("rev_ref",request.getRev_pay_ref());
			}
			else if(request.getInvoice_id() != null && request.getInvoice_id() != "" ){
				query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE"
		                + " (INSTN_ID =:merchant_id and INSTN_ID in(select merchant_id from Merchant_Master_Table where merchant_aggregator=:aggr_id)) and "
		                + "  reference =:invoice_id")
		               .setParameter("invoice_id",request.getInvoice_id())
		               .setParameter("aggr_id",request.getId())
		               .setParameter("merchant_id",request.getMerchant_id());
			}
			else if(request.getOrig_pay_ref() != null && request.getOrig_pay_ref() != ""){
				query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE"
		                + " (INSTN_ID =:merchant_id and INSTN_ID in(select merchant_id from Merchant_Master_Table where merchant_aggregator=:aggr_id)) and "
		                + " orig_pay_ref =:ref ")
		               .setParameter("ref",request.getOrig_pay_ref())
		               .setParameter("aggr_id",request.getId())
		               .setParameter("merchant_id",request.getMerchant_id());
			}
		}
		else{
			if(request.getRev_pay_ref() != null && request.getRev_pay_ref() != "" ){
				query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE"
		                + " INSTN_ID =:merchant_id and "
		                + " rev_pay_ref =:rev_ref ")
		               .setParameter("merchant_id",request.getId())
		               .setParameter("rev_ref",request.getRev_pay_ref());
			}
			else if(request.getInvoice_id() != null && request.getInvoice_id() != "" ){
				query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE"
		                + " INSTN_ID =:merchant_id and "
		                + " reference =:invoice_id ")
		               .setParameter("invoice_id",request.getInvoice_id())
		               .setParameter("merchant_id",request.getId());
			}
			else if(request.getOrig_pay_ref() != null && request.getOrig_pay_ref() != "" ){
				query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE"
		                + " INSTN_ID =:merchant_id and "
		                + " orig_pay_ref =:ref ")
		               .setParameter("ref",request.getOrig_pay_ref())
		               .setParameter("merchant_id",request.getId());
			}
		}
		List rev_list = null;
		 ArrayList<RevTranDTO> arev_list = new ArrayList<RevTranDTO>();
		 try{
			 rev_list = query.list();
			 for(Object indiv:rev_list ){
				 log.info(indiv.toString());
				 ReversalRequestLog rrl = (ReversalRequestLog)indiv;
				 RevTranDTO rev_tran = new RevTranDTO();
				 rev_tran.setOrig_pay_ref(rrl.getOrig_pay_ref());
				 rev_tran.setRev_pay_ref(rrl.getRev_pay_ref());
				 rev_tran.setStatus(rrl.getState());
				 rev_tran.setRev_amt(rrl.getReverse_amt());
				 rev_tran.setInvoice_id(rrl.getReference());
			 	 arev_list.add(rev_tran);
			 }
		 }catch(Exception e){
			 log.error(e.getMessage());
			 throw e;
		 }
		return arev_list;
	}
	public InquireReversalDTO fetchReversalList(InquireReversalDTO request)throws PortalException{
		 Query query = null;
		 if(request.getSign() != null && request.getSign() != ""){
			 //This request will served for external merchant aggregator.
			 ArrayList<RevTranDTO> arev_list = fetch_rrl_for_api(request);
			 if(arev_list != null && arev_list.size() > 0){
				 request.setRev_tran_list(arev_list);
				 request.setResp_code(AATMAConstants.RESPONSE_CODE_SUCCESS);
				 request.setResp_msg("Reversal details fetched successfully.");
			 }
			 else{
				 request.setResp_code("7144");
				 request.setResp_msg("No entries found for the applied criteria.");
			 }
			 return request; 
		 }//These query will run for portal UI requirement.
		 else if(request.getOrig_pay_ref() != null && request.getOrig_pay_ref().trim().isEmpty() == false && request.getStatus() != null && request.getStatus().trim().isEmpty()==false){
			 //This piece of information was given during reversal process.
             query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE orig_pay_ref =:ref "
                         + " and INSTN_ID =:merchant_id and state =:req_state ")
                        .setParameter("ref",request.getOrig_pay_ref())
                         .setParameter("merchant_id",request.getMerchant_id())
                         .setParameter("req_state",request.getStatus().charAt(0));
         }
		 else if(request.getOrig_pay_ref() != null && request.getOrig_pay_ref().trim().isEmpty() == false){
			 //This piece of information was given on click of revd_amt.
             query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE orig_pay_ref =:ref "
                         + " and INSTN_ID =:merchant_id and state not in('O') ")
                        .setParameter("ref",request.getOrig_pay_ref())
                         .setParameter("merchant_id",request.getMerchant_id());
         }
         else if(request.getStatus() == null || request.getStatus().trim().isEmpty() == true){
        	//This piece of information was given if status is not coming.
			 query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE CREATED_AT BETWEEN "
				 		+ " :start_date and :end_date and INSTN_ID =:merchant_id and state not in('O') ")
		                .setParameter("start_date",new java.sql.Date(request.getStart_date()))
				 		.setParameter("end_date",new java.sql.Date(request.getEnd_date()))
				 		.setParameter("merchant_id",request.getMerchant_id());
		 }
		 else{
			 //This piece of information was given if status is not coming.
			 query = getCurrentSession().createQuery(" FROM ReversalRequestLog WHERE CREATED_AT BETWEEN "
				 		+ " :start_date and :end_date and INSTN_ID =:merchant_id and state in(:req_state) ")
		                .setParameter("start_date",new java.sql.Date(request.getStart_date()))
				 		.setParameter("end_date",new java.sql.Date(request.getEnd_date()))
				 		.setParameter("merchant_id",request.getMerchant_id())
			 			.setParameter("req_state",request.getStatus().charAt(0));
		 }
		 List rev_list = null;
		 ArrayList<ReversalRequestLog> arev_list = new ArrayList<ReversalRequestLog>();
		 try{
			 rev_list = query.list();
			 for(Object indiv:rev_list){
				 ReversalRequestLog rrl = (ReversalRequestLog)indiv;
				 if(CommonUtil.isSet(rrl.getModifier_id())) {
					 rrl.setModifier_fmt_id(getFmtUserOnMerchUserId(rrl.getModifier_id(), rrl.getModifier_instn_id()));
				 }else {
					 rrl.setModifier_fmt_id("");
				 }
				 arev_list.add(rrl);
			 }
		 }catch(Exception e){
			 log.error(e.getMessage());
			 throw e;
		 }
		 request.setRev_list(arev_list);
		 if(request.getRev_list()  != null && request.getRev_list().size() > 0 ){
			 request.setResp_code(AATMAConstants.RESPONSE_CODE_SUCCESS);
			 request.setResp_msg("Reversal details fetched successfully.");
		 }
		 else{
			 request.setResp_code("7144");
			 request.setResp_msg("No entries found for the applied criteria.");
		 }
		return request;
	}
	public void fetchUserInfo(UserInfoDTO apiDTO) throws PortalException {
		log.info("lets do something now");		
		ArrayList<String> user = new ArrayList<String>();
		apiDTO.setUsers(user);
		Query query1 = getCurrentSession().createSQLQuery("SELECT fmt_user_id FROM Uaut  WHERE user_instn_id = :instn_id")
				.setParameter("instn_id", apiDTO.getInstnId());
		List<String> success =  query1.list();
		for(String row : success) {
			log.info("user is :"+row);
			String x=(String)row;
			apiDTO.getUsers().add(x);
		   } 
		}
	public void fetchLastTarnInfo(LastUplodTranDateDTO apiDTO) throws PortalException {
		log.info("lets get last Transaction upload date");
		
		Query tarnquery = getCurrentSession().createSQLQuery("SELECT max(TRANSACTION_DATE) as tran_date FROM EPT  WHERE epg_id = :event_id")
				.addScalar("tran_date",StandardBasicTypes.STRING)
				.setParameter("event_id", apiDTO.getEvent_id());
		log.info("Last Transaction upload Date is:" + tarnquery.uniqueResult());
		String Queryresult=(String) tarnquery.uniqueResult();
		if(Queryresult !=null && !Queryresult.trim().isEmpty()){
			apiDTO.setLast_tran_upload_date(Queryresult);
			apiDTO.setResp_code("0000");
			apiDTO.setResp_msg("Data fetched successfully");
		}else{
			log.info("No data fetched for this event id: " + apiDTO.getEvent_id() );
			apiDTO.setResp_code("09");
			apiDTO.setResp_msg("No data fetched for this event id");
		}
		
	}
		
	public String checkInstnClass(String instn_id) {
		String instnClass="";
		try{
			Query getinstnclass = getCurrentSession().createSQLQuery("SELECT INSTN_CLASS as instn_class FROM INMT WHERE institution_id = :instn_id")
					.addScalar("instn_class",StandardBasicTypes.STRING)
					.setParameter("instn_id", instn_id);
			 instnClass=(String) getinstnclass.uniqueResult();
			log.info("institution class :"+instnClass);
			}
			catch(Exception e){
				e.printStackTrace();
			}
       return instnClass;
	}
	
	
	public ArrayList<EPGM> fetchEPGID() throws PortalException {
		Query query = getCurrentSession().createSQLQuery("select EPG_ID as epg_id,"
				+ " EPG_NAME as epg_name,MERCH_ONB_REQD as merch_onb_reqd,PG_ID as pg_id "
                + " from EPGM group by epg_id , epg_name,merch_onb_reqd,pg_id")
                .addScalar("epg_id",StandardBasicTypes.STRING)
                .addScalar("epg_name",StandardBasicTypes.STRING)
                .addScalar("merch_onb_reqd",StandardBasicTypes.CHARACTER)
                .addScalar("pg_id",StandardBasicTypes.STRING);
		List<Object[]> txns = null;
		ArrayList<EPGM> epgmArray = new ArrayList<EPGM>();
		try{
			txns = query.list();
			for(Object[] row : txns){
				EPGM epgm = new EPGM();
				epgm.setEpgid((String)row[0]);
				epgm.setEpgname((String)row[1]);
				epgm.setMerchOnbReqd((Character)row[2]);
				epgm.setPgid((String)row[3]);
				epgmArray.add(epgm);
			}
			return epgmArray;
		}catch(Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.EPGM_ERROR);
		}
		
	} 
	
	public ArrayList<AggrSumEpgid> fetchEPGSum(String FDate , String TDate , String epgid) throws PortalException, ParseException {
		Query query; 
		String whereClause = "";
		if(epgid == null || epgid.trim().isEmpty()){
			log.info("epg id is not given ");
		}else{
			log.info("epg id is  given ");
			whereClause = " and epg_id = :epg_id ";
		}
		query = getCurrentSession().createSQLQuery("select EPG_ID as epg_id, EPG_NAME as epg_name "
				+ " , PAYMENT_DATE as payment_date , sum(case dr_cr_ind when 'D' then amt when "
				+ " 'C' then amt * -1 end) as amt ,XFER_DATE as xfer_date"
                + " from ERT "
                + " where xfer_date >= to_date(:Fdate,'DD-MM-YYYY') "
                + " and xfer_date <= to_date(:Tdate,'DD-MM-YYYY') "
                + whereClause
                + " group by epg_id ,epg_name,payment_date,xfer_date ")
                .addScalar("epg_id",StandardBasicTypes.STRING)
                .addScalar("epg_name",StandardBasicTypes.STRING)
                .addScalar("payment_date",StandardBasicTypes.STRING)
                .addScalar("amt",StandardBasicTypes.STRING)
                .addScalar("xfer_date",StandardBasicTypes.STRING)
				.setParameter("Fdate", FDate)
				.setParameter("Tdate", TDate);
		if(epgid == null || epgid.trim().isEmpty()){
			log.info("epg id is not given ");
		}else{
			log.info("epg id is  given ");
			query.setParameter("epg_id", epgid);
		}	
		
		List<Object[]> txns = null;
		ArrayList<AggrSumEpgid> epgmArray = new ArrayList<AggrSumEpgid>();
		try{
			//select EPG_ID as epg_id, EPG_NAME as epg_name , PAYMENT_DATE as payment_date ,
			//sum(case dr_cr_ind when 'D' then amt when 'C' then amt * -1 end) as amt from ERT where payment_date <= to_date('04-10-2016','dd-MM-YYYY')
			//and payment_date >= to_date('24-10-2016','dd-MM-YYYY') group by epg_id ,epg_name,payment_date;
			txns = query.list();
			for(Object[] row : txns){
				AggrSumEpgid epgm = new AggrSumEpgid();
				epgm.setEpgid((String)row[0]);
				epgm.setEpgname((String)row[1]);
				epgm.setDate((String)row[2]);
				epgm.setAmt((String)row[3]);
				epgm.setXfer_date((String)row[4]);
				epgmArray.add(epgm);
				log.debug("A row fetched. "+epgm.toString());
			}
			return epgmArray;
		}catch(Exception e){
			throw new PortalException(PortalException.EPGM_ERROR);
		}
	}
	public ArrayList<ReconTrnxnList> fetchEPGTrxn(String xfer_date , String epg_id) throws PortalException{
		ArrayList<ReconTrnxnList> arr = new ArrayList<ReconTrnxnList>();
		List<Object[]> txns = null;
		Query query; 
		query = getCurrentSession().createSQLQuery("select PG_ID as pg_id, "
				+ " CREATED_AT as payment_date , AMT as amt , "
				+ " PAYMENT_REFERENCE as payment_reference , "
				+ " PG_PAYMENT_REFERENCE as pg_payment_reference ,"
				+ " INSTN_ID as instn_id , ADDRESS_TYPE as address_type , "
				+ " DR_CR_IND as dr_cr_ind , PG_TXN_ID as pg_txn_id ,XFER_DATE as xfer_date "
                + " from ERT where xfer_date = to_date(:xfer_date,'DD-MM-YYYY') "
                + " and epg_id = :epg_id")
                .addScalar("pg_id",StandardBasicTypes.STRING)
                .addScalar("payment_date",StandardBasicTypes.STRING)
                .addScalar("amt",StandardBasicTypes.STRING)
                .addScalar("payment_reference",StandardBasicTypes.STRING)
                .addScalar("pg_payment_reference",StandardBasicTypes.STRING)
                .addScalar("instn_id",StandardBasicTypes.STRING)
                .addScalar("address_type",StandardBasicTypes.STRING)
                .addScalar("dr_cr_ind",StandardBasicTypes.STRING)
                .addScalar("pg_txn_id",StandardBasicTypes.STRING)
                .addScalar("xfer_date",StandardBasicTypes.STRING)
                .setParameter("xfer_date", xfer_date)
                .setParameter("epg_id", epg_id);
		try{
			//select EPG_ID as epg_id, EPG_NAME as epg_name , PAYMENT_DATE as payment_date ,
			//sum(case dr_cr_ind when 'D' then amt when 'C' then amt * -1 end) as amt from ERT where payment_date <= to_date('04-10-2016','dd-MM-YYYY')
			//and payment_date >= to_date('24-10-2016','dd-MM-YYYY') group by epg_id ,epg_name,payment_date;
			txns = query.list();
			for(Object[] row : txns){
				ReconTrnxnList rtl = new ReconTrnxnList();
				rtl.setPg_id((String)row[0]);
				rtl.setPayment_date((String)row[1]);
				rtl.setAmt((String)row[2]);
				rtl.setPayment_reference((String)row[3]);
				rtl.setPg_payment_reference((String)row[4]);
				rtl.setPay_instn_id((String)row[5]);
				rtl.setAddress_type((String)row[6]);
				rtl.setDr_cr_ind((String)row[7]);
				rtl.setPg_txn_id((String)row[8]);
				rtl.setXfer_date((String)row[9]);
				arr.add(rtl);
				log.debug("A row fetched. "+rtl.toString());
					
			}
			return arr;
		}catch(Exception e){
			throw new PortalException(PortalException.EPGM_ERROR);
		}
		
		
	}
	public ArrayList<ReconAddressTypes> fetchAggrSumBOSOF(String xfer_date , String epg_id) throws PortalException{
		ArrayList<ReconAddressTypes> arr = new ArrayList<ReconAddressTypes>();
		List<Object[]> txns = null; 
		Query query; 
		query = getCurrentSession().createSQLQuery("select  ADDRESS_TYPE as address_type ,"
				+ " PG_ID as pg_id, PAYMENT_DATE as payment_date , "
				+ " sum(case dr_cr_ind when 'D' then amt when 'C' then amt * -1 end) as amt "
				+ " ,XFER_DATE as xfer_date from ERT "
                + " where xfer_date = to_date(:xfer_date,'DD-MM-YYYY') "
                + " and epg_id = :epg_id group by address_type,pg_id ,payment_date,xfer_date")
				.addScalar("address_type",StandardBasicTypes.STRING)
                .addScalar("pg_id",StandardBasicTypes.STRING)
                .addScalar("payment_date",StandardBasicTypes.STRING)
                .addScalar("amt",StandardBasicTypes.STRING)
                .addScalar("xfer_date",StandardBasicTypes.STRING)
				.setParameter("xfer_date", xfer_date)
				.setParameter("epg_id", epg_id);
		try{
			txns = query.list();
			for(Object[] row : txns){
				ReconAddressTypes rtl = new ReconAddressTypes();
				rtl.setAddress_type((String)row[0]);
				rtl.setPgid((String)row[1]);
				rtl.setDate((String)row[2]);
				rtl.setAmt((String)row[3]);
				rtl.setXfer_date((String)row[4]);
				arr.add(rtl);
				log.debug("A row fetched. "+rtl.toString());
			}
			return arr;
		}catch(Exception e){
			throw new PortalException(PortalException.EPGM_ERROR);
		}
	}
	public void fetchCustomMenuList(MenuListDTO apiDTO) {
	    Query query = getCurrentSession().createSQLQuery(" select MERCHANT_CUSTOM_MENU.DFLT_MENU AS DFLT_MENU, "
	    		+ " MENU_OPTION.MENU_ID AS MENU_ID,MENU_OPTION.MENU_NAME AS MENU_NAME,"
	    		+ " MENU_OPTION.MENU_URL AS MENU_URL FROM "  
	    		+" MERCHANT_CUSTOM_MENU "
	    		+" INNER JOIN"  
	    		+"	MENU_OPTION"  
	    		+" ON MERCHANT_CUSTOM_MENU.CUSTOM_MENU = MENU_OPTION.MENU_ID "  
	    		+" where MERCHANT_CUSTOM_MENU.MERCHANT_ID = :INSTN_ID AND MENU_OPTION.MENU_STATUS = 'Y' ")
				 .addScalar("DFLT_MENU", StandardBasicTypes.STRING)
				 .addScalar("MENU_ID", StandardBasicTypes.STRING)                               
				 .addScalar("MENU_NAME", StandardBasicTypes.STRING)                               
				 .addScalar("MENU_URL", StandardBasicTypes.STRING)                               
				 .setParameter("INSTN_ID",apiDTO.getInstnId());
	    	List<Object[]> custom=query.list();
	    	ArrayList<MenuFetchHeadDTO> menu_list = apiDTO.getMenus();
	    	for(Object[] row : custom) {
	    		String old_menu = (String)row[0];
	    		for(MenuFetchHeadDTO indiv:menu_list) {
	    			log.info(old_menu+" Matching "+indiv.getMenuId());
	    			if(indiv.getMenuId().equalsIgnoreCase(old_menu)) {
	    				indiv.setMenuId((String)row[1]);
	    				indiv.setMenuName((String)row[2]);
	    				indiv.setMenuUrl((String)row[3]);
	    			}
	    		}
	    	}
		}
		public void fetchMenuList(MenuListDTO apiDTO) throws PortalException {
			//TODO Nischal has to refactored
			log.info("lets do something now");
			String user_role = null;
			String inst_cls = null;
			log.info("instn id is "+apiDTO.getInstnId());
			log.info("user id is "+apiDTO.getUserId());
			Query instnClass = getCurrentSession().createSQLQuery("SELECT Instn_class as instn_c  from INSTITUTION_MASTER_TABLE where institution_id = :instn_id")
					.addScalar("instn_c", StandardBasicTypes.STRING)                               
					.setParameter("instn_id",apiDTO.getInstnId());
			log.info("after query of INMT");
			List<String> success1=instnClass.list();
			for(String row : success1) {
				inst_cls=row;
			}
			log.info("instn class is "+inst_cls);
			
			Uaut_Table uaut = getUserDetailsOnUserIdForMerch(apiDTO.getUserId(), apiDTO.getInstnId());
			/*Query role=getCurrentSession().createSQLQuery("select udf_role FROM uaut where  USER_INSTN_ID=:instnId and USER_ID=:userId")
					.addScalar("udf_role",StandardBasicTypes.STRING)
					.setParameter("instnId", apiDTO.getInstnId())
					.setParameter("userId",apiDTO.getUserId());
			List<String> success2=role.list();
			for(String row : success2) {
				user_role=row;
			}*/
			
			if(uaut!=null) {
				user_role = uaut.getUdf_role();
				apiDTO.setUdf_role(user_role);
				apiDTO.setRole(uaut.getRoles());
			}else {
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
			apiDTO.setInstnClass(inst_cls);
			
			log.info("role is  "+user_role); 
			Query checkUserMenuTable=getCurrentSession().createSQLQuery("select * from user_menu where INSTN_ID = :instn_id and USER_ID = :user_id ")
					.setParameter("instn_id",apiDTO.getInstnId())
					.setParameter("user_id",apiDTO.getUserId());
			List<Object[]> abc=checkUserMenuTable.list();
			log.info("value of object abc ::"+abc);
			log.info("size of list abc is::"+abc.size());
			if(abc.size() == 0)
			{    
				Query menuData=getCurrentSession().createSQLQuery("SELECT MO.PANEL_ID AS panelId,RM.SEQ_ID as seqId,MO.MENU_ID as"
						+ " menuId,MO.MENU_NAME as menuName,MO.MENU_URL as menuUrl,MO.PID as pid,MO.ICONCLASS as icon FROM "
						+ " MENU_OPTION MO INNER  JOIN ROLE_MENU RM ON MO.MENU_ID=RM.MENU_ID where RM.INSTN_CLASS= :instn_cls and "
						+ " RM.ROLE= :role and RM.DEF_FLG='Y' and MO.MENU_STATUS='Y' order by RM.SEQ_ID")
						.addScalar("menuId",StandardBasicTypes.STRING)
						.addScalar("menuName",StandardBasicTypes.STRING)
						.addScalar("menuUrl",StandardBasicTypes.STRING)
						.addScalar("pid",StandardBasicTypes.STRING)
						.addScalar("icon",StandardBasicTypes.STRING)
						.addScalar("seqId",StandardBasicTypes.INTEGER)
						.addScalar("panelId",StandardBasicTypes.STRING)
						.setParameter("instn_cls",inst_cls)
						.setParameter("role",user_role);
				List<Object[]> success3=menuData.list();
				ArrayList<MenuFetchHeadDTO> menu_list = new ArrayList<MenuFetchHeadDTO>();
				apiDTO.setMenus(menu_list);
				for(Object[] row : success3) {
					MenuFetchHeadDTO succ = new MenuFetchHeadDTO();
					succ.setMenuId((String)row[0]);
					succ.setMenuName((String)row[1]);
					succ.setMenuUrl((String)row[2]);
					succ.setPid((String)row[3]);
					succ.setIcon((String)row[4]);
					succ.setSeqId((Integer)row[5]);
					succ.setPanelId((String)row[6]);
					apiDTO.getMenus().add(succ);
				}
			}
			else
			{
		
				Query getCount=getCurrentSession().createSQLQuery("select (select count(*) from user_menu UM "
						+ " INNER JOIN menu_option MO ON UM.menu_id=MO.menu_id" 
						+" where UM.instn_id=:instn_id and UM.user_id=:user_id and MO.panel_id=:panel1) as A,"
						+" (select count(*) from user_menu UM INNER JOIN menu_option MO ON UM.menu_id=MO.menu_id "
						+" where UM.instn_id=:instn_id and UM.user_id=:user_id and MO.panel_id=:panel2)as B,"
						+" (select count(*) from user_menu UM INNER JOIN menu_option MO ON UM.menu_id=MO.menu_id" 
						+" where UM.instn_id=:instn_id and UM.user_id=:user_id and MO.panel_id=:panel3) as C from dual")
						.addScalar("A",StandardBasicTypes.STRING)
						.addScalar("B",StandardBasicTypes.STRING)
						.addScalar("C",StandardBasicTypes.STRING)
						.setParameter("instn_id",apiDTO.getInstnId())
						.setParameter("user_id",apiDTO.getUserId())
						.setParameter("panel1",1)
						.setParameter("panel2",2)
						.setParameter("panel3",3);
				List<Object[]> panelCount = null;
				String panelCountArray[]= new String[5];	
				panelCount = getCount.list();
				log.info("size = " + panelCount.size());
				for (Object[] row : panelCount) {
					log.info("panel1 count = " +  row[0] + "  panel2 count = " +  row[1]+ "panel3 count = "+ row[2]);
					panelCountArray[1]=  (String) row[0];
					panelCountArray[2]=  (String) row[1];
					panelCountArray[3]=  (String) row[2];
				}
				ArrayList<MenuFetchHeadDTO> menu_list = new ArrayList<MenuFetchHeadDTO>();
				apiDTO.setMenus(menu_list);
				for(int i=1 ;i<=3 ;i++){
					if(!(panelCountArray[i].equals("0")) ){
						log.info("inside loop for panel::"+i+" whose count is "+panelCountArray[i]);
						Query menuData=getCurrentSession().createSQLQuery("SELECT MO.PANEL_ID AS panelId,UM.SEQ_ID as seqId,MO.MENU_ID "
								+ " as menuId,MO.MENU_NAME as menuName,MO.MENU_URL as menuUrl ,MO.PID as pid,MO.ICONCLASS"
								+ " as icon FROM MENU_OPTION MO INNER  JOIN user_menu UM ON MO.MENU_ID=UM.MENU_ID"
								+ " where UM.INSTN_ID= :instn_id and UM.USER_ID= :user_id and MO.MENU_STATUS='Y' and MO.panel_id=:panel_id order by UM.SEQ_ID")
								.addScalar("menuId",StandardBasicTypes.STRING)
								.addScalar("menuName",StandardBasicTypes.STRING)
								.addScalar("menuUrl",StandardBasicTypes.STRING)
								.addScalar("pid",StandardBasicTypes.STRING)
								.addScalar("icon",StandardBasicTypes.STRING)
								.addScalar("seqId",StandardBasicTypes.INTEGER)
								.addScalar("panelId",StandardBasicTypes.STRING)
								.setParameter("instn_id",apiDTO.getInstnId())
								.setParameter("user_id",apiDTO.getUserId())
								.setParameter("panel_id",i);  
						List<Object[]> success_user_menu=menuData.list();
		
						for(Object[] row : success_user_menu) {
							MenuFetchHeadDTO succ = new MenuFetchHeadDTO();
							succ.setMenuId((String)row[0]);
							succ.setMenuName((String)row[1]);
							succ.setMenuUrl((String)row[2]);
							succ.setPid((String)row[3]);
							succ.setIcon((String)row[4]);
							succ.setSeqId((Integer)row[5]);
							succ.setPanelId((String)row[6]);
							apiDTO.getMenus().add(succ);
						} 	   
					}	
				}
				for(int i=1 ;i<=3 ;i++){
					if((panelCountArray[i].equals("0")) ){
						log.info("inside loop for panel::"+i+" whose count is "+panelCountArray[i]);
						Query menuData=getCurrentSession().createSQLQuery("SELECT MO.PANEL_ID AS panelId,RM.SEQ_ID as seqId,MO.MENU_ID as"
								+ " menuId,MO.MENU_NAME as menuName,MO.MENU_URL as menuUrl,MO.PID as pid,MO.ICONCLASS as icon "
								+ " FROM MENU_OPTION MO INNER  JOIN ROLE_MENU RM ON MO.MENU_ID=RM.MENU_ID " 
								+ " where RM.INSTN_CLASS=:instn_cls and RM.ROLE=:role and RM.DEF_FLG='Y' " 
								+ " and MO.MENU_STATUS='Y' and MO.panel_id=:panel_id order by RM.SEQ_ID")
								.addScalar("menuId",StandardBasicTypes.STRING)
								.addScalar("menuName",StandardBasicTypes.STRING)
								.addScalar("menuUrl",StandardBasicTypes.STRING)
								.addScalar("pid",StandardBasicTypes.STRING)
								.addScalar("icon",StandardBasicTypes.STRING)
								.addScalar("seqId",StandardBasicTypes.INTEGER)
								.addScalar("panelId",StandardBasicTypes.STRING)
								.setParameter("instn_cls",inst_cls)
								.setParameter("role",user_role)
								.setParameter("panel_id",i);  
						List<Object[]> success_user_menu=menuData.list();
						for(Object[] row : success_user_menu) {
							MenuFetchHeadDTO succ = new MenuFetchHeadDTO();
							succ.setMenuId((String)row[0]);
							succ.setMenuName((String)row[1]);
							succ.setMenuUrl((String)row[2]);
							succ.setPid((String)row[3]);
							succ.setIcon((String)row[4]);
							succ.setSeqId((Integer)row[5]);
							succ.setPanelId((String)row[6]);
							apiDTO.getMenus().add(succ);
						} 	
					}	
				}
			}
		}
	public void fetchAvailableEnabledMenus(AvailableEnabledMenusDTO apiDTO) throws PortalException, JSONException {
		String user_role = null;
		String inst_cls = null;
		log.debug("instn id is "+apiDTO.getInstnId()+", user id updating "+apiDTO.getUserId()+" , user id to be searched is: "+apiDTO.getUserToBeSearched());
		Uaut_Table uaut = getUserDetailsOnMerch(apiDTO.getUserToBeSearched(), apiDTO.getInstnId());
		if(uaut==null) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		String user_id_to_be_searched  = uaut.getUser_Id(); 

		Query instnClass = getCurrentSession().createSQLQuery("SELECT Instn_class as instn_c "
				+ " from INSTITUTION_MASTER_TABLE where institution_id = :instn_id")
				.addScalar("instn_c", StandardBasicTypes.STRING)                               
				.setParameter("instn_id",apiDTO.getInstnId());
		log.info("after query of INMT");
		List<String> success1=instnClass.list();
		for(String row : success1) {
			inst_cls=row;
		} 
		log.info("instn class is "+inst_cls);
		/*Query role=getCurrentSession().createSQLQuery("select ROLES FROM uaut where USER_INSTN_ID=:instnId and USER_ID=:userId")
				.addScalar("ROLES",StandardBasicTypes.STRING)
				.setParameter("instnId", apiDTO.getInstnId())
				.setParameter("userId",user_id_to_be_updated);
		List<String> success2=role.list();
		for(String row : success2) {
			user_role=row;
		} */
		user_role =uaut.getRoles();
		log.info("role is  "+user_role); 
		Query checkUserMenuTable=getCurrentSession().createSQLQuery("select * from user_menu where INSTN_ID = :instn_id and USER_ID = :user_id")
				.setParameter("instn_id",apiDTO.getInstnId())
				.setParameter("user_id", user_id_to_be_searched);
		List<Object[]> abc=checkUserMenuTable.list();
		log.info("value of object abc ::"+abc);
		log.info("size of list abc is::"+abc.size());
		if(abc.size() == 0){
			//TODO a single query can be added instead of two for available and disabled menus
			Query enabledData=getCurrentSession().createSQLQuery("SELECT MO.PANEL_ID AS panelId, RM.SEQ_ID as seqId,MO.MENU_ID as menuId,"
					+ " MO.MENU_NAME as menuName,MO.MENU_URL as menuUrl,MO.PID as pid,MO.ICONCLASS as icon FROM MENU_OPTION MO"
					+ " INNER  JOIN ROLE_MENU RM ON MO.MENU_ID=RM.MENU_ID "
					+ " where RM.INSTN_CLASS=:instn_cls and RM.ROLE=:role and RM.DEF_FLG='Y' and MO.MENU_STATUS='Y' order by RM.SEQ_ID")
					.addScalar("menuId",StandardBasicTypes.STRING)
					.addScalar("menuName",StandardBasicTypes.STRING)
					.addScalar("menuUrl",StandardBasicTypes.STRING)
					.addScalar("pid",StandardBasicTypes.STRING)
					.addScalar("icon",StandardBasicTypes.STRING)
					.addScalar("seqId",StandardBasicTypes.INTEGER)
					.addScalar("panelId",StandardBasicTypes.STRING)
					.setParameter("instn_cls",inst_cls)
					.setParameter("role",user_role);
			List<Object[]> success3=enabledData.list();
			ArrayList<EnabledHeadDTO> enabled_list = new ArrayList<EnabledHeadDTO>();
			apiDTO.setEnabled(enabled_list);
			apiDTO.setInstnClass(inst_cls);
			apiDTO.setRole(user_role);
			for(Object[] row : success3) {
				EnabledHeadDTO succ = new EnabledHeadDTO();
				succ.setMenuId((String)row[0]);
				succ.setMenuName((String)row[1]);
				succ.setMenuUrl((String)row[2]);
				succ.setPid((String)row[3]);
				succ.setIcon((String)row[4]);
				succ.setSeqId((Integer)row[5]);
				succ.setPanelId((String)row[6]);
				apiDTO.getEnabled().add(succ);
			}
			Query avialableData=getCurrentSession().createSQLQuery("SELECT MO.PANEL_ID AS panelId,RM.SEQ_ID as seqId,MO.MENU_ID as menuId,MO.MENU_NAME as menuName,"
					+ " MO.MENU_URL as menuUrl,MO.PID as pid,MO.ICONCLASS as icon FROM MENU_OPTION MO"
							+ " INNER  JOIN ROLE_MENU RM ON MO.MENU_ID=RM.MENU_ID where"
							+ " RM.INSTN_CLASS=:instn_cls and RM.ROLE=:role and RM.DEF_FLG='Y' and MO.MENU_STATUS='N' order by RM.SEQ_ID")
					.addScalar("menuId",StandardBasicTypes.STRING)
					.addScalar("menuName",StandardBasicTypes.STRING)
					.addScalar("menuUrl",StandardBasicTypes.STRING)
					.addScalar("pid",StandardBasicTypes.STRING)
					.addScalar("icon",StandardBasicTypes.STRING)
					.addScalar("seqId",StandardBasicTypes.INTEGER)
					.addScalar("panelId",StandardBasicTypes.STRING)
					.setParameter("instn_cls",inst_cls)
					.setParameter("role",user_role);
			List<Object[]> success4=avialableData.list();
			ArrayList<AvailableHeadDTO> avialable_list = new ArrayList<AvailableHeadDTO>();
			apiDTO.setAvailable(avialable_list);
			apiDTO.setInstnClass(inst_cls);
			apiDTO.setRole(user_role);
			for(Object[] row : success4) {
				AvailableHeadDTO succ1 = new AvailableHeadDTO();
				succ1.setMenuId((String)row[0]);
				succ1.setMenuName((String)row[1]);
				succ1.setMenuUrl((String)row[2]);
				succ1.setPid((String)row[3]);
				succ1.setIcon((String)row[4]);
				succ1.setSeqId((Integer)row[5]);
				succ1.setPanelId((String)row[6]);
				apiDTO.getAvailable().add(succ1);
			}
		}   
		else{
			Query getCount=getCurrentSession().createSQLQuery("select (select count(*) from user_menu UM "
					+ " INNER JOIN menu_option MO ON UM.menu_id=MO.menu_id" 
					+" where UM.instn_id=:instn_id and UM.user_id=:user_id and MO.panel_id=:panel1) as A,"
					+" (select count(*) from user_menu UM INNER JOIN menu_option MO ON UM.menu_id=MO.menu_id "
					+" where UM.instn_id=:instn_id and UM.user_id=:user_id and MO.panel_id=:panel2)as B,"
					+" (select count(*) from user_menu UM INNER JOIN menu_option MO ON UM.menu_id=MO.menu_id" 
					+" where UM.instn_id=:instn_id and UM.user_id=:user_id and MO.panel_id=:panel3) as C from dual")
					.addScalar("A",StandardBasicTypes.STRING)
					.addScalar("B",StandardBasicTypes.STRING)
					.addScalar("C",StandardBasicTypes.STRING)
					.setParameter("instn_id",apiDTO.getInstnId())
					.setParameter("user_id",user_id_to_be_searched)
					.setParameter("panel1",1)
					.setParameter("panel2",2)
					.setParameter("panel3",3);
			List<Object[]> panelCount = null;
			String panelCountArray[]= new String[5];	
			panelCount = getCount.list();
			log.info("size = " + panelCount.size());
			for (Object[] row : panelCount) {
				log.info("panel1 count = " +  row[0] + "  panel2 count = " +  row[1]+ "panel3 count = "+ row[2]);
				panelCountArray[1]=  (String) row[0];
				panelCountArray[2]=  (String) row[1];
				panelCountArray[3]=  (String) row[2];
			}
			apiDTO.setInstnClass(inst_cls);
			apiDTO.setRole(user_role);
			ArrayList<EnabledHeadDTO> enable_list = new ArrayList<EnabledHeadDTO>();
			apiDTO.setEnabled(enable_list);
			//TODO please modify the entire query need not run thrice
			for(int i=1 ;i<=3 ;i++){
				if(!(panelCountArray[i].equals("0")) ){
					log.info("inside loop for panel::"+i+" whose count is "+panelCountArray[i]);
					Query menuData=getCurrentSession().createSQLQuery("SELECT MO.PANEL_ID AS panelId,UM.SEQ_ID as seqId,MO.MENU_ID "
							+ " as menuId,MO.MENU_NAME as menuName,MO.MENU_URL as menuUrl ,MO.PID as pid,MO.ICONCLASS"
							+ " as icon FROM MENU_OPTION MO INNER  JOIN user_menu UM ON MO.MENU_ID=UM.MENU_ID"
							+ " where UM.INSTN_ID= :instn_id and UM.USER_ID= :user_id and MO.MENU_STATUS='Y' and MO.panel_id=:panel_id order by UM.SEQ_ID")
							.addScalar("menuId",StandardBasicTypes.STRING)
							.addScalar("menuName",StandardBasicTypes.STRING)
							.addScalar("menuUrl",StandardBasicTypes.STRING)
							.addScalar("pid",StandardBasicTypes.STRING)
							.addScalar("icon",StandardBasicTypes.STRING)
							.addScalar("seqId",StandardBasicTypes.INTEGER)
							.addScalar("panelId",StandardBasicTypes.STRING)
							.setParameter("instn_id",apiDTO.getInstnId())
							.setParameter("user_id",user_id_to_be_searched)
							.setParameter("panel_id",i);  
					List<Object[]> success_user_menu=menuData.list();
					for(Object[] row : success_user_menu) {
						EnabledHeadDTO succ = new EnabledHeadDTO();
						succ.setMenuId((String)row[0]);
						succ.setMenuName((String)row[1]);
						succ.setMenuUrl((String)row[2]);
						succ.setPid((String)row[3]);
						succ.setIcon((String)row[4]);
						succ.setSeqId((Integer)row[5]);
						succ.setPanelId((String)row[6]);
						apiDTO.getEnabled().add(succ);	
					} 	
				}	
			}
			for(int i=1 ;i<=3 ;i++){
				if((panelCountArray[i].equals("0")) ){
					log.info("inside loop for panel::"+i+" whose count is "+panelCountArray[i]);
					Query menuData=getCurrentSession().createSQLQuery("SELECT MO.PANEL_ID AS panelId,RM.SEQ_ID as seqId,MO.MENU_ID as"
							+ " menuId,MO.MENU_NAME as menuName,MO.MENU_URL as menuUrl,MO.PID as pid,MO.ICONCLASS as icon "
							+ " FROM MENU_OPTION MO INNER  JOIN ROLE_MENU RM ON MO.MENU_ID=RM.MENU_ID " 
							+ " where RM.INSTN_CLASS=:instn_cls and RM.ROLE=:role and RM.DEF_FLG='Y' " 
							+ " and MO.MENU_STATUS='Y' and MO.panel_id=:panel_id order by RM.SEQ_ID")
							.addScalar("menuId",StandardBasicTypes.STRING)
							.addScalar("menuName",StandardBasicTypes.STRING)
							.addScalar("menuUrl",StandardBasicTypes.STRING)
							.addScalar("pid",StandardBasicTypes.STRING)
							.addScalar("icon",StandardBasicTypes.STRING)
							.addScalar("seqId",StandardBasicTypes.INTEGER)
							.addScalar("panelId",StandardBasicTypes.STRING)
							.setParameter("instn_cls",inst_cls)
							.setParameter("role",user_role)
							.setParameter("panel_id",i);  
					List<Object[]> success_user_menu=menuData.list();
					for(Object[] row : success_user_menu) {
						EnabledHeadDTO succ = new EnabledHeadDTO();
						succ.setMenuId((String)row[0]);
						succ.setMenuName((String)row[1]);
						succ.setMenuUrl((String)row[2]);
						succ.setPid((String)row[3]);
						succ.setIcon((String)row[4]);
						succ.setSeqId((Integer)row[5]);
						succ.setPanelId((String)row[6]);
						apiDTO.getEnabled().add(succ);
					} 	   
				}	
			}
			ArrayList<AvailableHeadDTO> avail_list = new ArrayList<AvailableHeadDTO>();
			apiDTO.setAvailable(avail_list);
			for(int i=1;i<=3 ;i++){
				if(!(panelCountArray[i].equals("0")) ){
					Query avialableData=getCurrentSession().createSQLQuery("select MO.PANEL_ID as panelId,MO.MENU_ID as menuId,MO.MENU_NAME as menuName"
							+ " ,MO.MENU_URL as menuUrl"
							+ " ,MO.PID as pid,RM.SEQ_ID as seqId,MO.ICONCLASS as icon from MENU_OPTION MO"
							+ " INNER JOIN ROLE_MENU RM ON MO.MENU_ID=RM.MENU_ID WHERE RM.INSTN_CLASS=:instn_cls AND RM.ROLE=:role AND MO.MENU_STATUS='Y' " 
							+ " AND RM.DEF_FLG='Y' AND MO.PANEL_ID=:panel_id  AND RM.MENU_ID NOT IN( SELECT MO.MENU_ID FROM MENU_OPTION MO INNER JOIN "
							+ " USER_MENU UM ON MO.MENU_ID=UM.MENU_ID WHERE UM.INSTN_ID=:instn_id AND UM.USER_ID=:user_id AND MO.PANEL_ID=:panel_id ) ORDER BY RM.SEQ_ID")
							.addScalar("menuId",StandardBasicTypes.STRING)
							.addScalar("menuName",StandardBasicTypes.STRING)
							.addScalar("menuUrl",StandardBasicTypes.STRING)
							.addScalar("pid",StandardBasicTypes.STRING)
							.addScalar("icon",StandardBasicTypes.STRING)
							.addScalar("seqId",StandardBasicTypes.INTEGER)
							.addScalar("panelId",StandardBasicTypes.STRING)
							.setParameter("instn_cls",inst_cls )
							.setParameter("role",user_role )
							.setParameter("instn_id",apiDTO.getInstnId())
							.setParameter("user_id",user_id_to_be_searched)
							.setParameter("panel_id",i);  
					List<Object[]> success_avialable=avialableData.list();

					for(Object[] row : success_avialable) {
						AvailableHeadDTO succ = new AvailableHeadDTO();
						succ.setMenuId((String)row[0]);
						succ.setMenuName((String)row[1]);
						succ.setMenuUrl((String)row[2]);
						succ.setPid((String)row[3]);
						succ.setIcon((String)row[4]);
						succ.setSeqId((Integer)row[5]);
						succ.setPanelId((String)row[6]);
						apiDTO.getAvailable().add(succ);	
					} 	   
				}
			}	
		}
	}
	public void updateMenuPermission(UpdateMenuPermissionDTO apiDTO) throws PortalException, JSONException {
		String user_role = null;
		String inst_cls = null;
		java.util.Date Date = new java.util.Date();
		java.util.Date todaystart = new java.util.Date();
		Format formatter = new SimpleDateFormat("dd/MM/yyyy");
		String todayDate = formatter.format(todaystart);
		Uaut_Table uaut = getUserDetailsOnMerch(apiDTO.getUser_id_to_be_updated(), apiDTO.getInstnId());
		if(uaut==null) {
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		String user_id_for_update  = uaut.getUser_Id(); 
		user_role = uaut.getRoles();
		log.debug("role is  "+user_role);
		Query instnClass = getCurrentSession().createSQLQuery("SELECT Instn_class as instn_c "
				+ " from INSTITUTION_MASTER_TABLE where institution_id = :instn_id")
				.addScalar("instn_c", StandardBasicTypes.STRING)                               
				.setParameter("instn_id",apiDTO.getInstnId());
		log.info("after query of INMT");
		List<String> success1=instnClass.list();
		for(String row : success1) {
			inst_cls=row;
		} 
		 
		apiDTO.setInstnClass(inst_cls);
		apiDTO.setRole(user_role);
		List<UpdateMenuPermissionHeadDTO> menuListForUpdate =new ArrayList<>(apiDTO.getMenus());
		log.debug("size of menu list ::"+ menuListForUpdate.size());
		int panel1=0,panel2=0,panel3=0;
		int[] panelCountArray =new int[5];
		for(UpdateMenuPermissionHeadDTO row : menuListForUpdate) {
			String a=row.getPanelId();
			if(a.equals("1"))
				panel1++;
			else if(a.equals("2"))
				panel2++;
			else
				panel3++;
		}
		panelCountArray[1]=panel1;
		panelCountArray[2]=panel2;
		panelCountArray[3]=panel3;
		if(menuListForUpdate.size()!=0){
			for(int i=1;i<=3;i++){
				if(panelCountArray[i]!=0){ 
					Query query = getCurrentSession().createSQLQuery("DELETE (SELECT * FROM USER_MENU UM INNER JOIN MENU_OPTION MO"
							+ " ON UM.MENU_ID=MO.MENU_ID WHERE UM.INSTN_ID=:instn_id AND UM.USER_ID=:user_id AND MO.PANEL_ID=:panel_id)")
							.setParameter("instn_id",apiDTO.getInstnId())
							.setParameter("user_id",user_id_for_update)
							.setParameter("panel_id",i);
					int result = query.executeUpdate();
				}
			}	
			//log.info("delete print"+result);	
			for(UpdateMenuPermissionHeadDTO row : menuListForUpdate) {
				log.info("menu id is::"+row.getMenuId());
				log.info("seq id is::"+row.getSeqId());
				log.info("one row completed");
				User_menu um = new User_menu();
				um.setInstnId(apiDTO.getInstnId());
				um.setUserId(user_id_for_update);
				um.setMenuId(row.getMenuId());
				um.setGivenBy(apiDTO.getUserId());
				um.setStatusDate(todayDate);
				um.setSeqId(row.getSeqId());
				getCurrentSession().save(um);
			} 	
		}  
	}
	public BeneInstrDTO getBeneInstrOnRefernce(BeneInstrDTO bene_instr_dto)throws PortalException {
		// TODO Auto-generated method stub
		if(bene_instr_dto.getPayment_reference() == null){
			return bene_instr_dto; 
		}
		//List policy = session.createQuery("select from Customer c.customerId left join Policy p.policyId  
		//on c.customerId=p.policyId").list();"from Company as comp left outer join comp.employees as emp"; 
		/*Query query = getCurrentSession()
				.createQuery(" from SplitPayoutInst as SPI left outer join SPI.mbt "
						+ " as MBT "
						+ " where SPI.payment_reference = :pay_ref and SPI.status_flg = 'N' ")
						.setParameter("pay_ref",bene_instr_dto.getPayment_reference());
		*/
		Query query = getCurrentSession()
				.createSQLQuery(" select spi.payment_reference as payment_reference, "
						+ " spi.bene_id as bene_id,spi.merchant_id as merchant_id, "
						+ " nvl(spi.split_invoice_amt,0) as amount, mbt.account_name as bene_name "
						+ " from spi left outer join mbt on spi.bene_id = mbt.bene_id and spi.merchant_id = mbt.merchant_id where "
						+ " spi.payment_reference =:pay_ref and "
						+ " spi.status_flg = 'N' ")
						.addScalar("payment_reference",StandardBasicTypes.STRING)
						.addScalar("bene_id",StandardBasicTypes.STRING)
						.addScalar("merchant_id",StandardBasicTypes.STRING)
						.addScalar("amount",StandardBasicTypes.DOUBLE)
						.addScalar("bene_name",StandardBasicTypes.STRING)
						.setParameter("pay_ref",bene_instr_dto.getPayment_reference());
		List<Object[]> txns = null;
		ArrayList<Beneficiaries_Detail> benef_details = new ArrayList<Beneficiaries_Detail>();
		String merchant_name = null;
		try{
			txns = query.list();
			for(int i=0;i<txns.size();i++){
				Object[] row = txns.get(i);
				if(i == 0){
					merchant_name = (getInstnName((String)row[2]));
				}
				Beneficiaries_Detail benef_detail = new Beneficiaries_Detail();
				benef_detail.setPayment_reference((String)row[0]);
				benef_detail.setBeneficiary_id((String)row[1]);
				benef_detail.setMerchant_id((String)row[2]);
				benef_detail.setAmount((Double)row[3]);
				if((String)row[4] == null){
					benef_detail.setBeneficiary_name(merchant_name);
				}
				else{
					benef_detail.setBeneficiary_name((String)row[4]);
				}
				log.debug(row[0]+"A row fetched."+row[1]);
				benef_details.add(benef_detail);
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		if(benef_details != null && benef_details.size() == 0){
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
		}
		else{
			bene_instr_dto.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
			bene_instr_dto.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
			bene_instr_dto.setResp_msg("Beneficiary fetched detail successfully.");
			bene_instr_dto.setBene_details(benef_details);
		}
		return bene_instr_dto;
	}
		public MerchantDetailedInfoDTO fetchMerchantDetailedInfo(MerchantDetailedInfoDTO obj) throws PortalException{
		Query query1;
		Query query2;
		Query query3;
		List<Object[]> txns1 = null; 
		List<Object[]> txns2 = null; 
		List<Object[]> txns22 = null; 
		List<Object[]> txns3 = null;
		ArrayList<ChargesDTO> arr = new ArrayList<ChargesDTO>();
		ArrayList<ChargesDTO> arr2 = new ArrayList<ChargesDTO>();
		SettlementDTO settlementDTO = new SettlementDTO();
		KycDTO kycDTO = new KycDTO();
		BankDetailDTO bank = new BankDetailDTO();
		int flag = 0;
		try{
			log.info("IIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIII");
		query1 = getCurrentSession().createSQLQuery("Select t.merchant_id,t.name, t.legal_entity , a.name , "
				+ "t.ADDRESS1,t.ADDRESS2,t.CITY,t.STATE,t.COUNTRY,t.PINCODE,t.PAYOUT_FREQ_TYPE,t.PAYOUT_FREQ_DAY,"
				+ "t.PAYOUT_FREQ_OFFSET,t.SETTLEMENT_TERM,"
				+ "c.PAN_NO,c.TIN_BUS_NO,c.CREG_NO,c.VAT_NO,c.ST_NO ,t.MERCHANT_AGGREGATOR ,"
				+ " t.BUSINESS_CONTACT_MOBILE , t.BUSINESS_CONTACT_EMAIL , p.APPLY_CONV_FEE ,"
				+ " t.BANK_BRANCH_NAME , t.ACCOUNT_NO , t.BANK_IFSC_CODE "
				+ " from memt t, lemt a, inmt c , pg_merchant_property_syn p"
				+ " where t.merchant_id LIKE :merch_id and t.legal_entity = a.legal_entity_id "
				+ "and t.merchant_id = c.institution_id and t.merchant_id = p.id ")
                .addScalar("merchant_id",StandardBasicTypes.STRING)
                .addScalar("name",StandardBasicTypes.STRING)
                .addScalar("legal_entity",StandardBasicTypes.STRING)
                .addScalar("name",StandardBasicTypes.STRING)
                .addScalar("address1",StandardBasicTypes.STRING)
                .addScalar("address2",StandardBasicTypes.STRING)
                .addScalar("city",StandardBasicTypes.STRING)
                .addScalar("state",StandardBasicTypes.STRING)
                .addScalar("country",StandardBasicTypes.STRING)
                .addScalar("pincode",StandardBasicTypes.STRING)
                .addScalar("payout_freq_type",StandardBasicTypes.STRING)
                .addScalar("payout_freq_day",StandardBasicTypes.STRING)
                .addScalar("payout_freq_offset",StandardBasicTypes.STRING)
                .addScalar("settlement_term",StandardBasicTypes.STRING)
                .addScalar("pan_no",StandardBasicTypes.STRING)
                .addScalar("tin_bus_no",StandardBasicTypes.STRING)
                .addScalar("creg_no",StandardBasicTypes.STRING)
                .addScalar("vat_no",StandardBasicTypes.STRING)
                .addScalar("st_no",StandardBasicTypes.STRING)
                .addScalar("merchant_aggregator",StandardBasicTypes.STRING)
                .addScalar("business_contact_mobile",StandardBasicTypes.STRING)
                .addScalar("business_contact_email",StandardBasicTypes.STRING)
                .addScalar("apply_conv_fee",StandardBasicTypes.STRING)
                .addScalar("bank_branch_name",StandardBasicTypes.STRING)
                .addScalar("account_no",StandardBasicTypes.STRING)
                .addScalar("bank_ifsc_code",StandardBasicTypes.STRING)
                
                .setParameter("merch_id", obj.getMerch_id());
		
		
		
		query3 = getCurrentSession().createSQLQuery("select g.name , h.merchant_aggregator   "
				+ "from memt h , memt g  "
				+ "where h.MERCHANT_ID like :merch_id and g.merchant_id = h.merchant_aggregator")
                .addScalar("name",StandardBasicTypes.STRING)
                .addScalar("merchant_aggregator",StandardBasicTypes.STRING)
                .setParameter("merch_id",obj.getMerch_id());
        			
		/*
		 * select h.merchant_id , h.merchant_aggregator , g.name from dev_coredb.memt h ,
dev_coredb.memt g  where h.MERCHANT_ID like 'A048' and g.merchant_id = h.merchant_aggregator;
		 *
		 */
		

				txns1 = query1.list();
				
				for(Object[] row : txns1){
					//Merchant Info Fetch
					obj.setMerchName((String)row[1]);
					obj.setLegalEntityId((String)row[2]);
					obj.setLegalEntityName((String)row[3]);
					obj.setAddress1((String)row[4]);
					obj.setAddress2((String)row[5]);
					obj.setCity((String)row[6]);
					obj.setState((String)row[7]);
					obj.setCountry((String)row[8]);
					obj.setPincode((String)row[9]);
					//Settlement Info Fetch
					settlementDTO.setFrequency((String)row[10]);
					settlementDTO.setDow((String)row[11]);
					settlementDTO.setOffset((String)row[12]);
					settlementDTO.setTerm((String)row[13]);
					settlementDTO.setConv((String)row[22]);
					//KYC Fetch
					kycDTO.setPan((String)row[14]);
					kycDTO.setTin((String)row[15]);
					kycDTO.setCompanyRegisNo((String)row[16]);
					kycDTO.setVatNo((String)row[17]);
					kycDTO.setSalesTaxNo((String)row[18]);
					obj.setReferredBy((String)row[19]);
					obj.setPhone((String)row[20]);
					obj.setEmail((String)row[21]);
					bank.setName((String)row[23]);
					bank.setAccount((String)row[24]);
					bank.setIfsc((String)row[25]);
					
					obj.setKycInfo(kycDTO);
					obj.setSettlementInfo(settlementDTO);
					obj.setBank(bank);
					log.debug("A row fetched.");
					if(row[19] == null || ((String)row[19]).equals("") ){
						flag = 1;
						log.info("INSIDE INSIDE 1111");
						
					}else{

						log.info("INSIDE INSIDE 2222");
						flag = 2;
						
					}
				}
				
				
				if(flag == 2){

					txns3 = query3.list();
					for(Object[] row : txns3){
						obj.setReferredBy((String)row[0]);
						break;
					}	
					
				}
				
				
             
				org.json.simple.JSONObject jobj = new org.json.simple.JSONObject();
				CCD ccd = new CCD();
				IEC iec = new IEC();
				CCM ccm = new CCM();
				Query query = getCurrentSession().createSQLQuery("select i.event_id as eventId,i.chrg_code as "
						+ " chargeCode ,c.ver as version from iec i inner join ccd c  on i.chrg_code=c.code "
						+ " where i.instn_id=:merchID and trunc(sysdate) >= trunc(c.start_date)AND "
						+ " trunc(sysdate) <=  trunc(c.end_date)  group by i.event_id,i.chrg_code,c.ver")
						   .addScalar("eventId", StandardBasicTypes.STRING)
						   .addScalar("chargeCode",StandardBasicTypes.STRING)
						   .addScalar("version", StandardBasicTypes.STRING)
						   .setParameter("merchID", obj.getMerch_id());
				try {
					List<Object[]> res1 = query.list();
					if(res1 == null || res1.size() <= 0) {
						throw new PortalException(PortalException.CHARGES_NOT_AVAILABLE);
					}
				   if(res1 != null && res1.size() >= 1) {
						for(int i=0 ;i<res1.size();i++){
						String charge_code = (String) res1.get(i)[1];
						log.info("counter:"+i+"charge_code:"+charge_code);
					    String  vers=  (String) res1.get(i)[2];
						log.info("version:"+vers);
							log.info("about to execute query:"+i);
							Query query_ccd = getCurrentSession().createQuery("from CCD where code = :charge_code and ver = :ver")
									.setParameter("charge_code", charge_code)
									.setParameter("ver", vers);
							List<CCD> res2 = query_ccd.list();
							if(charge_code.contains("CASHOUT")){
								jobj.put("CASHOUT", res2);
							}else if(charge_code.contains("POSTDR")){
								jobj.put("POSTDR", res2);
							}else if(charge_code.contains("TDR")){
								jobj.put("TDR", res2);
							}else{
								jobj.put("CONVFEE", res2);
					}
					
				}
				
				
					//Merchant Info Fetch
					
					
					}
				} catch (Exception e) {
					e.printStackTrace();
					throw new PortalException(PortalException.NOT_SETUP);
					}
				Gson gson = new Gson();
		    	String main_obj = gson.toJson(jobj);
		    	obj.setCharges_object(main_obj);
					
				
		}catch(Exception e){
			log.debug("Exception log:  " + e.toString());
			throw new PortalException(PortalException.INTERNAL_SERVER_ERROR);
			
		}
				log.debug("For "+obj.getMerch_id());


				
				
				
				return obj;
	}
		public void fetchChargesFormIdMethod(ChargesFormIdDTO apiDTO) {
		    String merch_id=null;
		    String formId=null;
			Query getMerch_id=getCurrentSession().createSQLQuery("select created_for as cf from mof where form_id=:formId and form_type=:formType")
	 				.addScalar("cf",StandardBasicTypes.STRING)
	 				.setParameter("formId",apiDTO.getRegularFormId())
	 				.setParameter("formType","REGULAR");
			         List<String> success=getMerch_id.list();
	                for(String row : success) {
	                	merch_id=row;
	                 }
	           log.info("merchant id is::"+merch_id);
	        Query getChargesFormId=getCurrentSession().createSQLQuery("select FORM_ID as fi from mof where created_for=:merchId and form_type=:formType")
	    				.addScalar("fi",StandardBasicTypes.STRING)
	    				.setParameter("merchId",merch_id)
	    				.setParameter("formType","CHARGES");
	   		         List<String> success1=getChargesFormId.list();
	                   for(String row1 : success1) {
	                	   formId=row1;
	                    }
	              log.info("charges form id is ::"+ formId);
			      apiDTO.setChargesFormId(formId);
		}	
	public void fetchStores(MerchantDetailsDTO merchDet,UautDAO uautDAO) {
	Query query = getCurrentSession().createSQLQuery("select"
			+ " listagg(store_name||'|'||store_id, ',') within"
			+ " group (order by store_id) as store_list from"
			+ " ( select store_name, store_id from mest where"
			+ " merc_id =:merc_id order by store_name||'|'||store_id)"
			+ " where rownum <= 100")
					.setParameter("merc_id",merchDet.getInstnId());
	ArrayList<MerchantStoreList> al = new ArrayList<MerchantStoreList>();
	List list = null;
	String store_name_id_list = null;
	do{
		try{
			if(list == null){
				list = query.list();
			}
			store_name_id_list = (String)list.get(0);
			log.info(store_name_id_list);
			if(store_name_id_list == null){
				break;
			}
			String[] store_name_id_array = store_name_id_list.split(",");
			int j;
			String store_name_id[];
			log.info("ENTERING");
			for(j=0;j<store_name_id_array.length;j++){
				MerchantStoreList merch_store_name_id = new MerchantStoreList("id_name_pairs",1);
				store_name_id = store_name_id_array[j].split("\\|");
				merch_store_name_id.setStore_id(store_name_id[1]);
				merch_store_name_id.setStore_name(store_name_id[0]);
				log.info(merch_store_name_id);
				al.add(merch_store_name_id);
			}
			log.info("EXITING");
			query = getCurrentSession().createSQLQuery("select"
					+ " listagg(store_name||'|'||store_id, ',') within"
					+ " group (order by store_id) as store_list from"
					+ " ( select store_name, store_id from mest where"
					+ " merc_id =:merc_id and store_name||'|'||store_id >"
					+ " :row_id order by store_name||'|'||store_id)"
					+ " where rownum <= 100")
						.setParameter("merc_id",merchDet.getInstnId())
						.setParameter("row_id",store_name_id_array[j-1].toString());
			list = query.list();
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}while(list.get(0) != null);
	merchDet.setStoreList(al);
	}
	public void fetchMerchantDetails(MerchantDetailsDTO merchDet,UautDAO uautDAO) {
		Query query = getCurrentSession().createQuery("from "
				+ "Merchant_Master_Table where merchant_id=:merch_id")
				.setParameter("merch_id",merchDet.getInstnId());
		Merchant_Master_Table memt = null;
		List<Merchant_Master_Table> txns = null;
		try{
			txns = query.list();
			if(txns != null){
				for(int i=0;i<txns.size();i++){
					memt = (Merchant_Master_Table)txns.get(i);
				}
			}
			if(memt != null){
				merchDet.setAddress1(memt.getAddress1());
				merchDet.setAddress2(memt.getAddress2());
				merchDet.setCity(memt.getCity());
				merchDet.setCountry(memt.getCountry());
				merchDet.setPinCode(memt.getPincode());
				merchDet.setMerchantName(memt.getName());
				merchDet.setSplit_instr_enabled(memt.getSplit_payout_allowed());
				if(CommonUtil.isNull(memt.getConfirm_id_reqd())) {
					merchDet.setConfirm_id_reqd(Constants.NO.charAt(0));
				}else{
					merchDet.setConfirm_id_reqd(memt.getConfirm_id_reqd());
				}
				if(memt.getEmi_subvent() != null && memt.getEmi_subvent().equalsIgnoreCase(Constants.YES)){
					merchDet.setSubVent(Constants.YES);	
				}
				else{
					merchDet.setSubVent(Constants.NO);	
				}
				if(memt.getConv_fee_policy() != null && (memt.getConv_fee_policy().equalsIgnoreCase(Constants.REV_MERCHANT_PAYABLE)||memt.getConv_fee_policy().equalsIgnoreCase(Constants.REV_CONSUMER_PAYABLE))){
					merchDet.setConvFee(Constants.YES);
				}
				else {
					merchDet.setConvFee(Constants.NO);	
				}
				if(memt.getDisable_flg()!=null){
					if(memt.getDisable_flg().equals(Constants.MERCHANT_DISABLED_FLAG)){
						merchDet.setDisabled(true);
					}
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	
	public ArrayList<StoreDTO> fetchStoresDetailed(StoreDetailedInfoDTO obj) throws PortalException{
		ArrayList<StoreDTO> stores = new ArrayList<StoreDTO>();
		List<Object[]> txns = null; 
		
		Query query = getCurrentSession().createSQLQuery("SELECT STORE_ID ,"
				+ " STORE_NAME , STORE_ADDR_LINE1 , STORE_ADDR_LINE2 , STOR"
				+ "E_CITY , STORE_MOBILE,SHORT_CODE from MEST "
				+ "where MERC_ID = :merch_id")
		.addScalar("store_id",StandardBasicTypes.STRING)
		.addScalar("store_name",StandardBasicTypes.STRING)
		.addScalar("store_addr_line1",StandardBasicTypes.STRING)
		.addScalar("store_addr_line2",StandardBasicTypes.STRING)
		.addScalar("store_city",StandardBasicTypes.STRING)
		.addScalar("store_mobile",StandardBasicTypes.STRING)
		.addScalar("short_code",StandardBasicTypes.STRING)
		.setParameter("merch_id", obj.getMerchId());
		try{
			txns = query.list();
			if(txns.size() == 0){
				throw new PortalException(PortalException.NO_STORES);
			}
			for(Object[] row : txns){
				//Merchant Info Fetch
				StoreDTO store = new StoreDTO();
				store.setStoreId((String)row[0]);
				store.setStoreName((String)row[1]);
				store.setStoreLocation((String)row[2]);
				store.setStoreAddress((String)row[3]);
				store.setStoreCity((String)row[4]);
				store.setStorePhone((String)row[5]);
				store.setShort_code((String)row[6]);
				stores.add(store);
			}
		}catch(Exception e){
			throw new PortalException(PortalException.INTERNAL_SERVER_ERROR);
		}
		
		return stores;
	}
	
	public void fetchSavedChargesMethod(CheckSavedChargesDTO apiDTO) {
		String x=null;
		String merch_id=null;
		Query getMerchId=getCurrentSession().createSQLQuery("select created_for as cf from mof where form_id=:formId ")
 				.addScalar("cf",StandardBasicTypes.STRING)
 				.setParameter("formId",apiDTO.getFormId());
		         List<String> success1=getMerchId.list();
                for(String row1 : success1) {
                	merch_id=row1;
                 }
           log.info("merchant id is::"+merch_id);
		   apiDTO.setMerch_id(merch_id);
		   log.info("reached here");
		Query getData=getCurrentSession().createSQLQuery("select created_for as createdFor,verified_flag as verFlag,action as action from mof "
				+ " where created_for=:merchId and "
				+ " form_type=:formType and action=:action")
 				.addScalar("createdFor",StandardBasicTypes.STRING)
 				.addScalar("verFlag",StandardBasicTypes.STRING)
 				.addScalar("action",StandardBasicTypes.STRING)
 				.setParameter("merchId",merch_id)
                .setParameter("formType",apiDTO.getFormType())
                .setParameter("action",apiDTO.getAction());
                List<Object[]> success=getData.list();
                for(Object[] row : success) {
                  x=(String) row[1];
                 }
                apiDTO.setChargesSavedFlag(x);
    }
	public  ArrayList<Reference_Data_Table> getReferenceData(String entity_id, String reference_type) {
		if(entity_id != null ){
			String query_str = "from Reference_Data_Table where entity_id = :fetch_for ";
			if(reference_type != null){
				query_str += " and reference_type = :reference_type";
			}
			Query query = getCurrentSession().createQuery(query_str);
			query.setParameter("fetch_for",entity_id);
			if(reference_type != null){
				query.setParameter("reference_type",reference_type);
			}
			return ((ArrayList<Reference_Data_Table>) query.list());
		}else{
			log.info("Please provide entity id");
			return null;
		}
	}
	public FetchAutoSuggestDTO getAutoSuggestData(FetchAutoSuggestDTO request) throws PortalException{
		Query query = getCurrentSession().createQuery("from Reference_Data_Table"
				+ " where entity_id = :fetch_for and reference_type = :reference_code");
		
		if(request.getFetch_for() != null && request.getFetch_for().trim() != ""){
			query.setParameter("fetch_for", request.getFetch_for());
		}else{
			query.setParameter("fetch_for", "ALL");
		}
		if(request.getRefercence_code() != null && request.getRefercence_code() .trim()!= ""){
			query.setParameter("reference_code", request.getRefercence_code());
		}
		else{
			throw new PortalException(PortalException.NOT_SETUP);
		}
		List<Reference_Data_Table> txns = null; 
		try{
			txns = query.list();
			for(Reference_Data_Table ret:txns){
			Clob clob = ret.getReference_value();
			request.setRefercence_value(clob.getSubString(1, (int) clob.length()));
			}
		}
		catch(Exception e){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		return request;
	}
	public ArrayList<SplitTran> splitTransInquiry(SplitTranInquireDTO splitTranInquireDTO) throws PortalException{
		String str = "from  SPI_MBT_MEMT_PMET smmp "
				+ "where smmp.status_flg = :status and"
				+ " smmp.merchant_master_table.split_payout_allowed = :split_payout_allowed ";
		
		if(splitTranInquireDTO.getPayment_reference() != null && splitTranInquireDTO.getPayment_reference().trim().isEmpty()==false){
			str += " and smmp.payment_reference = :pay_ref ";
		}
		if(splitTranInquireDTO.getExclude_merchant()){
			str += " and smmp.bene_id <> smmp.merchant_id ";
		}
		if(isOperations(splitTranInquireDTO.getInstn_id())){
			if(splitTranInquireDTO.getMerchant_id() != null && splitTranInquireDTO.getMerchant_id().trim().isEmpty()==false){
				str += " and (smmp.merchant_master_table.merchant_id =:merchant_id  or smmp.merchant_master_table.merchant_aggregator =:merchant_id) ";
			}
		}
		else{
				str += " and (smmp.merchant_master_table.merchant_id =:merchant_id  or smmp.merchant_master_table.merchant_aggregator =:merchant_id) ";
		}
		if(splitTranInquireDTO.getMerchant_id_list() != null && splitTranInquireDTO.getMerchant_id_list().size() >0){
			str += " and smmp.merchant_master_table.merchant_id in (:merchant_list) ";
		}
		if(splitTranInquireDTO.getStart_date() != null && splitTranInquireDTO.getEnd_date() != null &&
				   splitTranInquireDTO.getStart_date().trim().isEmpty()==false && splitTranInquireDTO.getEnd_date().trim().isEmpty()==false){
					str +=  " and smmp.payment_date between to_date(:from_date,'"+AATMAConstants.DATE_FORMAT+"') and "
							+ "to_date(:to_date,'"+AATMAConstants.DATE_FORMAT+"') ";
		}
		Query query = getCurrentSession().createQuery(str)
				     .setParameter("status", 'N')
				     .setParameter("split_payout_allowed", 'Y');
		
		if(splitTranInquireDTO.getPayment_reference() != null && splitTranInquireDTO.getPayment_reference().trim().isEmpty()==false){
			query.setParameter("pay_ref", splitTranInquireDTO.getPayment_reference());
		}
		if(splitTranInquireDTO.getStart_date() != null && splitTranInquireDTO.getEnd_date() != null &&
				   splitTranInquireDTO.getStart_date().trim().isEmpty()==false && splitTranInquireDTO.getEnd_date().trim().isEmpty()==false){
			query.setParameter("from_date",splitTranInquireDTO.getStart_date()+AATMAConstants.DATE_00_00_00);
			query.setParameter("to_date",splitTranInquireDTO.getEnd_date()+AATMAConstants.DATE_23_59_59);
		}
		if(isOperations(splitTranInquireDTO.getInstn_id())){
			if(splitTranInquireDTO.getMerchant_id() != null && splitTranInquireDTO.getMerchant_id().trim().isEmpty()==false){
				query.setParameter("merchant_id", splitTranInquireDTO.getMerchant_id());
			}
		}
		else{
			query.setParameter("merchant_id", splitTranInquireDTO.getInstn_id());
		}
		if(splitTranInquireDTO.getMerchant_id_list() != null && splitTranInquireDTO.getMerchant_id_list().size() > 0){
			query.setParameterList("merchant_list", (Arrays.asList(splitTranInquireDTO.getMerchant_id_list().toArray())));
		}
		List<SPI_MBT_MEMT_PMET> txns = null;
		ArrayList<SplitTran> split_txn_list = new ArrayList<SplitTran>();
		try{
			txns = query.list();
			for(SPI_MBT_MEMT_PMET smmp:txns){ 
				SplitTran split_tran = new SplitTran();
				//SPI
				split_tran.setBene_id(smmp.getBene_id());
				split_tran.setPayment_reference(smmp.getPayment_reference());
				split_tran.setPayout_amt(smmp.getPayout_amt());
				split_tran.setPayout_date(smmp.getPayout_date());
				split_tran.setSplit_invoice_amount(smmp.getSplit_invoice_amt());
				split_tran.setSplit_payout_reference(smmp.getSplit_payout_reference());
				split_tran.setTax_amt(smmp.getTax_amt());
				split_tran.setTdr_amt(smmp.getTdr());
				split_tran.setInstruction_date(smmp.getCreated_at());
				split_tran.setCr_dr_ind(smmp.getDr_cr_ind());
				//PMET
				PMET pmet = smmp.getPayment_merchant_table();
				split_tran.setPayment_date(pmet.getPayment_Date());
				split_tran.setOrig_invoice_amt(pmet.getInvoice_Amt());
				split_tran.setPayout_reference(pmet.getPayout_Reference());
				split_tran.setTotal_tax_amt(pmet.getTax_amt());
				split_tran.setTotal_tdr_amt(pmet.getTdr());
				split_tran.setInvoice_id(pmet.getInvoice_Id());
				//MEMT
				Merchant_Master_Table memt = smmp.getMerchant_master_table();
				split_tran.setMerchant_id(memt.getMerchant_id());
				split_tran.setMerchant_name(memt.getName());
				//MBT
				MerchantBeneTable mbt = smmp.getMbt();
				if(mbt != null){
					split_tran.setBene_name(mbt.getAccount_name());
				}
				else{
					split_tran.setBene_name(memt.getName());
				}
				split_txn_list.add(split_tran);
			}
		}catch(Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if(txns != null)
			return split_txn_list;
		else 
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
	}
	public void fetchFailDetail(MerchantInquirePayments inquiredDTO) {
	        HashMap<String,ArrayList<AttemptData>> hm = new HashMap<>();
	        ArrayList<InquirePayList> payList = inquiredDTO.getPay_list();
	        if(payList != null && payList.size() > 0){
	            ArrayList<String> al =  new ArrayList<String>();
	            for(int i=0;i<payList.size();i++){
	                al.add(payList.get(i).getPayment_reference());
	                hm.put(payList.get(i).getPayment_reference(), new ArrayList<AttemptData>());
	            }
	            Query query = getCurrentSession().createSQLQuery(" SELECT STATE AS state,CREATED_AT AS created_at, "
	                    + " EPG_ADDITIONAL_DATA AS data1,SESSION_ID AS s_id,PAYMENT_REFERENCE AS reference from "
	                    + " PG_PAYMENT_SESSION_TABLE_SYN where "
	                    + " PAYMENT_REFERENCE IN (:ref) AND STATE NOT IN('R','V','E','A','T','P') ")
	                    .addScalar("state",StandardBasicTypes.STRING)
	                    .addScalar("created_at",StandardBasicTypes.STRING)
	                    .addScalar("data1",StandardBasicTypes.STRING)
	                    .addScalar("s_id",StandardBasicTypes.STRING)
	                    .addScalar("reference",StandardBasicTypes.STRING)
	                    .setParameterList("ref",Arrays.asList(al.toArray()));//(Arrays.asList(req.getMerchant_list().toArray()))
	            List<Object[]> txns = null;
	            try{
	                 txns = query.list();
	                 for(Object[] row : txns){
	                	 AttemptData attempt_data = new AttemptData();
	                        attempt_data.setAdditional_data((String)row[2]);
	                        attempt_data.setPg_id((String)row[3]);
	                        attempt_data.setState((String)row[0]);
	                        attempt_data.setAttempt_date((String)row[1]);
	                        hm.get((String) row[4]).add(attempt_data);
	                }
	                for(int i=0;i<payList.size();i++){
	                        payList.get(i).setAttempt_details(hm.get(payList.get(i).getPayment_reference()));
	                }
	             }catch(Exception e) {
	                e.printStackTrace();
	                throw e;
	             }
	        }
	}
	public void getPayoutBankDetail(PayoutBankDetailDTO bene_instr_dto){
		String str = "IXFR";
		String merchant_list[] = null;
		try{
				if(bene_instr_dto.getHas_merchant() != null && bene_instr_dto.getHas_merchant().trim().isEmpty() == false){
					merchant_list  = bene_instr_dto.getHas_merchant().split(Pattern.quote("|"));
				} 
				String query_string = null;
				if(bene_instr_dto.isIs_explode()){
					query_string = "select {bpi.*} from BPI {bpi} INNER JOIN EXT_PAYMENT_INFO_FILE epif"
							+ " on bpi.merchant_payout_reference = epif.URN  INNER JOIN Merchant_Master_Table"
							+ " memt on epif.INSTN_ID = memt.merchant_id where bpi.event_id <> :transfer_type";
				}else{
					query_string = "select {bpi.*} from BPI {bpi} INNER JOIN EXT_PAYMENT_INFO_FILE epif on "
							+ " bpi.merchant_payout_reference = epif.URN INNER JOIN Merchant_Master_Table"
							+ " memt on epif.INSTN_ID = memt.merchant_id and "
							+ " memt.split_payout_allowed = :split_payout_allowed where bpi.event_id "
							+ " <> :transfer_type ";
				}
				if(!isOperations(bene_instr_dto.getInstn_id())){
					//must be the aggregator
					if(merchant_list != null){
						query_string += " and epif.INSTN_ID in(:has_merchant) ";
					}else{
					//must be the normal merchant
						query_string += " and epif.INSTN_ID =:logged_in_institution ";
					}
				}else{
					if(bene_instr_dto.getMerchant_id() != null && bene_instr_dto.getMerchant_id().trim().isEmpty() == false){
						query_string += " and  ( epif.INSTN_ID =:merchant_id or memt.merchant_aggregator =:merchant_id)";
					}
				}
				if(bene_instr_dto.getMerchant_id_list() != null && bene_instr_dto.getMerchant_id_list().size() >0){
					query_string += " and epif.INSTN_ID in(:merchant_id_list) ";
				}
				if(bene_instr_dto.getUtr_number() != null && bene_instr_dto.getUtr_number().trim().isEmpty() == false){
					query_string += " and bpi.merchant_payout_reference =:utr_number ";
				}
				if(bene_instr_dto.getStart_date() != null && bene_instr_dto.getStart_date().trim().isEmpty() == false && (bene_instr_dto.getEnd_date() == null || bene_instr_dto.getEnd_date().trim().isEmpty() == true)){
					query_string += " and bpi.payout_for_date between TO_DATE(:from_date,'"+AATMAConstants.DATE_FORMAT+"') and TO_DATE(:to_date,'"+AATMAConstants.DATE_FORMAT+"') ";
				}
				else if(bene_instr_dto.getStart_date() != null && bene_instr_dto.getEnd_date() != null && bene_instr_dto.getStart_date().trim().isEmpty()== false && bene_instr_dto.getEnd_date().trim().isEmpty()== false){
					query_string += " and bpi.payout_for_date between TO_DATE(:from_date,'"+AATMAConstants.DATE_FORMAT+"') and TO_DATE(:to_date,'"+AATMAConstants.DATE_FORMAT+"') ";
				}
				if(bene_instr_dto.isExclude_merchant()){
					query_string += " and bpi.instn_id <> epif.INSTN_ID ";
				}
				log.info(query_string);
				org.hibernate.SQLQuery query = getCurrentSession().createSQLQuery(query_string).addEntity("bpi",BPI.class);
				query.setParameter("transfer_type",str);
				if(!bene_instr_dto.isIs_explode()){
					query.setParameter("split_payout_allowed", 'Y');
				}
				if(!isOperations(bene_instr_dto.getInstn_id())){
					if(merchant_list != null){
						query.setParameterList("has_merchant",(Arrays.asList(merchant_list)));
					}else{
						query.setParameter("logged_in_institution", bene_instr_dto.getInstn_id());
					}
				}else{
					if(bene_instr_dto.getMerchant_id() != null && bene_instr_dto.getMerchant_id().trim().isEmpty() == false){
						query.setParameter("merchant_id", bene_instr_dto.getMerchant_id());
					}
				}
				if(bene_instr_dto.getMerchant_id_list() != null && bene_instr_dto.getMerchant_id_list().size() >0){
					query.setParameterList("merchant_id_list", (Arrays.asList(bene_instr_dto.getMerchant_id_list().toArray())));
				}
				if(bene_instr_dto.getUtr_number() != null && bene_instr_dto.getUtr_number().trim().isEmpty() == false){
					query_string += " and bpi.merchant_payout_reference =:utr_number ";
					query.setParameter("utr_number", bene_instr_dto.getUtr_number());
				}
				if(bene_instr_dto.getStart_date() != null && bene_instr_dto.getStart_date().trim().isEmpty() == false && (bene_instr_dto.getEnd_date() == null || bene_instr_dto.getEnd_date().trim().isEmpty() == true)){
					query.setParameter("from_date", bene_instr_dto.getStart_date()+AATMAConstants.DATE_00_00_00);
					query.setParameter("to_date", bene_instr_dto.getStart_date()+AATMAConstants.DATE_23_59_59);
				}
				else if(bene_instr_dto.getStart_date() != null && bene_instr_dto.getEnd_date() != null && bene_instr_dto.getStart_date().trim().isEmpty()== false && bene_instr_dto.getEnd_date().trim().isEmpty()== false){
					query.setParameter("from_date", bene_instr_dto.getStart_date()+AATMAConstants.DATE_00_00_00);
					query.setParameter("to_date", bene_instr_dto.getEnd_date()+AATMAConstants.DATE_23_59_59);
				}
			bene_instr_dto.setTran_list((ArrayList<BPI>)query.list());
		}
		catch(Exception e){
			e.printStackTrace();
			throw e;
		}
	}
	public void swapChargesMethod(SwapChargesDTO apiDTO ,UautDAO uautDAO) throws PortalException, JSONException {
		org.json.simple.JSONObject jobj = new org.json.simple.JSONObject();
		CCD ccd = new CCD();
		IEC iec = new IEC();
		CCM ccm = new CCM();
		 Query query = getCurrentSession().createSQLQuery("select i.event_id as eventId,i.chrg_code as chargeCode from "
			   		+ " iec i inner join ccd c "
			   		+ " on i.chrg_code=c.code where i.instn_id=:merchID  and trunc(c.end_date) > trunc(sysdate) group by i.event_id,i.chrg_code")
				   .addScalar("eventId", StandardBasicTypes.STRING)
				   .addScalar("chargeCode",StandardBasicTypes.STRING)
				   .setParameter("merchID", apiDTO.getMerch_id());
		try {
			List<Object[]> res1 =  query.list();
			if(res1 == null || res1.size() <= 0) {
				throw new PortalException(PortalException.CHARGES_NOT_AVAILABLE);
			}
			if(res1 != null && res1.size() > 0) {
				String charge_code = (String) res1.get(0)[1];
				int pre_version = getPrevVersion(charge_code);
				String pre_ver_str = String.format("%03d", pre_version);
				if(pre_version != 0) {
					Query query2 = getCurrentSession().createQuery("from CCD where code = :charge_code and ver = :ver")
							.setParameter("charge_code", charge_code)
							.setParameter("ver", pre_ver_str);
					List<CCD> res2 = query2.list();
					jobj.put("CCD", res2);
				}
				Query query3 = getCurrentSession().createQuery("from PG_MPT where id = :instn_id")
						.setParameter("instn_id", apiDTO.getMerch_id());
				try {
					List<PG_MPT> res3 = query3.list();
					if(res3 != null && res3.size() > 0) {
						jobj.put("apply_conv_fee", res3.get(0).getApply_conv_fee());
					}
				} catch(Exception e) {
					e.printStackTrace();
				}
				Query query4 = getCurrentSession().createQuery("from Merchant_Master_Table where merchant_id = :instn_id")
						.setParameter("instn_id", apiDTO.getMerch_id());
				try {
					List<Merchant_Master_Table> res4 = query4.list();
					if(res4 != null && res4.size() > 0) {
						jobj.put("conv_fee_policy", res4.get(0).getConv_fee_policy());
					}
				} catch(Exception e) {
					e.printStackTrace();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
		   Gson gson = new Gson();
		   String main_obj = gson.toJson(jobj);
	       log.info("main object before:"+main_obj.toString());
	       HashMap<String,String> fund_sources_value_parent = new HashMap<String,String>();
	       fund_sources_value_parent.put("AA", "AA");
	       fund_sources_value_parent.put("CC", "CC");
	       fund_sources_value_parent.put("CC-AMEX", "CC");
	       fund_sources_value_parent.put("CC-DCLUB", "CC");
	       fund_sources_value_parent.put("CC-JCB", "CC");
	       fund_sources_value_parent.put("CC-DISCOVER", "CC");
	       fund_sources_value_parent.put("CC-MAESTRO", "CC");
	       fund_sources_value_parent.put("CC-VISA", "CC");
	       fund_sources_value_parent.put("CC-MASTER", "CC");
	       fund_sources_value_parent.put("CI", "CC");
	       fund_sources_value_parent.put("DC", "DC");
	       fund_sources_value_parent.put("DC-VISA", "DC");
	       fund_sources_value_parent.put("DC-MASTER", "DC");
	       fund_sources_value_parent.put("DC-RUPAY", "DC");
	       fund_sources_value_parent.put("DC-MAESTRO", "DC");
	       fund_sources_value_parent.put("UP", "UP");
	       fund_sources_value_parent.put("NB", "NB");
	       fund_sources_value_parent.put("NB-HDFC","NB");
	       fund_sources_value_parent.put("NB-ICICI","NB");
	       fund_sources_value_parent.put("NB-CITI","NB");
	       fund_sources_value_parent.put("NB-SBI","NB");
	       fund_sources_value_parent.put("NB-AXIS","NB");
	       fund_sources_value_parent.put("NB-SCB","NB");
	       fund_sources_value_parent.put("NB-YES","NB");
	       fund_sources_value_parent.put("NB-KOTMB","NB");
	       fund_sources_value_parent.put("EM", "EM");
	       fund_sources_value_parent.put("OW", "OW");
	       fund_sources_value_parent.put("VA", "VA");
	       ArrayList<String> keys =  new ArrayList<String>();
		   JSONObject obj=new JSONObject(main_obj);
	       org.json.JSONArray  ccdData=obj.getJSONArray("CCD"); 
	       String convFeePolicy=obj.getString("apply_conv_fee");
		   for(int i=0;i<ccdData.length();i++){
	    	   JSONObject x = (JSONObject) ccdData.get(i);
	    	   if(apiDTO.getToTypeCharge().equals("CONVFEE")){
	    		   x.put("code",(apiDTO.getMerch_id()+"CONVFEE"));
	    	   }else if(apiDTO.getToTypeCharge().equals("TDR")){
	    		   x.put("code",("TRD-"+apiDTO.getMerch_id()));
	    	   }
	    	  String calcSource=x.getString("calc_src");
	    	   for (Map.Entry<String, String> entry : fund_sources_value_parent.entrySet()) {
	    		  if(entry.getKey().equals(calcSource)  ){
	    			 String tmp= calcSource.substring(0,2);
	    			  log.info("**"+tmp);
	    			  if( !(keys.contains(tmp)) )
	           	    	keys.add(tmp);  	
	           	    }
	            }
	    	   ccdData.put(i,x);
	       }
		   if(apiDTO.getToTypeCharge().equals("CONVFEE")){
	       obj.put("apply_conv_fee", "Y");
		   }else if(apiDTO.getToTypeCharge().equals("TDR")){
			 obj.put("apply_conv_fee", "N");  
		   } 
	       log.info("main object after:"+obj.toString());
	       for(String xy:keys){  
	   	    log.info("key is :"+xy);  
	   	   } 
	      JSONObject json_to_send_create_service = new JSONObject(); 
	      JSONObject main_object_swap =  new JSONObject();
	      main_object_swap.put("label", "CHARGES SETUP");
	      main_object_swap.put("instn_id",apiDTO.getMerch_id());
	      main_object_swap.put("hasCharges", "false");
	      main_object_swap.put("hasKeys", "true");
	      main_object_swap.put("keys", keys);
	      JSONArray fundSources = new JSONArray();
	      for(String xy:keys){  
	      JSONObject keyObject=new JSONObject();
	      ArrayList<String> particularKey =  new ArrayList<String>();
	      particularKey.add(xy);
	      keyObject.put("keys",particularKey );
	      JSONObject selected=new JSONObject();
	      selected.put("value", xy);
	      keyObject.put("Selected", selected);
	      JSONObject insideChargesObject=new JSONObject();
	      org.json.simple.JSONArray chargesArray = new org.json.simple.JSONArray();
	      insideChargesObject.put("charge",chargesArray );
	      keyObject.put(xy,insideChargesObject );
	      main_object_swap.put(xy, keyObject);
	      }
	      org.json.JSONArray objCharges=obj.getJSONArray("CCD");
	      for(int i=0;i<objCharges.length();i++){
	    	  JSONObject ithChargesObject=(JSONObject) objCharges.get(i);
	    	  String calType=(String)ithChargesObject.get("calc_type");
	    	  String cal_src=(String)ithChargesObject.get("calc_src");
	    	  if(calType.equals("P"))
	    		  ithChargesObject.put("calc_type","PERCENTAGE" );
	    	  else if(calType.equals("F")){
	    		  ithChargesObject.put("calc_type","FIXED" );
	    	  }else{
	    		  ithChargesObject.put("calc_type","BOTH" );
	    	  }
	    	  if(ithChargesObject.has("pct_val")){
	    	  if(!(ithChargesObject.get("pct_val") == null || ithChargesObject.get("pct_val") =="")){
	    		  ithChargesObject.put("pct_value",ithChargesObject.get("pct_val"));
	    	      }
	    	  }
	    	  else{
	    		  ithChargesObject.put("pct_value",0.0);
	    	  }
	    	  if(ithChargesObject.has("fix_val")){
	    		  if(!(ithChargesObject.get("fix_val") == null || ithChargesObject.get("fix_val") =="")){
	    			  ithChargesObject.put("fix_value",String.format("%.2f", ithChargesObject.get("fix_val")));
	    		  }
	    	  }
	    	  else{
	    		  ithChargesObject.put("fix_value",0.0);
	    	  }
	    	 
	    	  if(apiDTO.getConvRatioIndicator().equals("C")){
	    		  Double db=(Double) ithChargesObject.get("pct_value");
	    		  ithChargesObject.put("pct_value", String.format("%.2f", db));
	    	  }
	    	  else if(apiDTO.getConvRatioIndicator().equals("R")){
	    		  Double pctVal= (Double) ithChargesObject.get("pct_value");
	    		  Double pctConvertedVal=(pctVal*100)/(100+pctVal);
	    		  ithChargesObject.put("pct_value", String.format("%.2f", pctConvertedVal));
	    	  }
	    	  JSONObject selectedObject= new JSONObject();
	    	  selectedObject.put("value",cal_src);
	    	  ithChargesObject.put("Selected", selectedObject);
	    	  String calcSource=ithChargesObject.getString("calc_src");
	    	  String parent="";
	    	  for (Map.Entry<String, String> entry : fund_sources_value_parent.entrySet()) {
	        	if(entry.getKey().equals(calcSource)){
	        	parent=entry.getValue();	
	        	}
	          }
	    	  JSONObject xx=main_object_swap.getJSONObject(parent).getJSONObject(parent);
	    	  org.json.JSONArray xy = (org.json.JSONArray) xx.get("charge");
	    	  xy.put(ithChargesObject );  
	      }
	      log.info("json ob main:"+main_object_swap.toString());
	      main_object_swap.put("action", "update");
	      JSONObject ConvFeePolicyid       = new JSONObject();
	      if(apiDTO.getToTypeCharge().equals("CONVFEE"))
	    	  ConvFeePolicyid.put("ID", "C");
	      else{
	    	  ConvFeePolicyid.put("ID", "M");
	      }
	      JSONObject convFeeSelectedOption       = new JSONObject();
	      convFeeSelectedOption.put("SelectedOption", ConvFeePolicyid);
	      main_object_swap.put("conv_fee_policy", convFeeSelectedOption);
	      if(apiDTO.getToTypeCharge().equals("CONVFEE")){
	      main_object_swap.put("apply_conv_fee", "true");
	      }else if(apiDTO.getToTypeCharge().equals("TDR")) {
	    	  main_object_swap.put("apply_conv_fee", "false");
	      }
	      CreateMerchantDTO createMerchantDTO = new CreateMerchantDTO();
	      json_to_send_create_service.put("main_object_c", main_object_swap);
	      json_to_send_create_service.put("form_id_c", apiDTO.getForm_id());
	      json_to_send_create_service.put("form_type", "REGULAR");
	      json_to_send_create_service.put("operation_c", "insert");
	      log.info("final json is:"+json_to_send_create_service.toString());
	      createMerchantDTO.setForm_id_c(apiDTO.getForm_id());
	      createMerchantDTO.setForm_type("REGULAR");
	      createMerchantDTO.setOperation_c("insert");
	      createMerchantDTO.setUser_id(apiDTO.getUserId());
	      log.info("object being passed"+createMerchantDTO.toString());
	      insertFreshChargeCode(createMerchantDTO,apiDTO,json_to_send_create_service);
	}
	public void insertFreshChargeCode(CreateMerchantDTO createMerch,SwapChargesDTO apiDTO,JSONObject jobj) throws JSONException, PortalException {
		log.info("charges main object"+jobj.toString());
		JSONObject main_object_c = new JSONObject(jobj.getJSONObject("main_object_c").toString());
		String conv_fee_policy = main_object_c.getJSONObject("conv_fee_policy").getJSONObject("SelectedOption").getString("ID");
		String code = "";
		String previousCode="";
		boolean isExistingMerchant = isMerchantExisting(main_object_c.getString("instn_id"));
		if(!isExistingMerchant) {
			throw new PortalException(PortalException.NON_EXISTING_MERCH_CHRG);
		}
		if(apiDTO.getFromTypeCharge().equals("CONVFEE")){
			previousCode=main_object_c.getString("instn_id")+"CONVFEE";
		}else{
			previousCode="TDR-"+main_object_c.getString("instn_id");
		}
		log.info("from type"+apiDTO.getFromTypeCharge());
		log.info("message"+apiDTO.getToTypeCharge());
		if(apiDTO.getToTypeCharge().equals("CONVFEE")) {
			code = main_object_c.getString("instn_id") + "CONVFEE";
		} else {
			code = "TDR-" + main_object_c.getString("instn_id");
		}
		CCM ccm = new CCM();
		if(apiDTO.getToTypeCharge().equals("CONVFEE")) {
			ccm.setCode(code);
			ccm.setCode_desc("Convenience fee for " + main_object_c.getString("instn_id"));
		} else {
			ccm.setCode(code);
			ccm.setCode_desc("TDR createMerch for " + main_object_c.getString("instn_id"));
		}
		ccm.setMod_count(1);
		ccm.setLast_edited_at(new Date(System.currentTimeMillis()));
		ccm.setCreated_at(new Date(System.currentTimeMillis()));
		ccm.setCreated_by(createMerch.getUser_id());
		ccm.setLast_edited_by(createMerch.getUser_id());
		try{
				//getCurrentSession().save(ccm);
				getCurrentSession().saveOrUpdate(ccm);
			
			getCurrentSession().flush();
		} catch(Exception e) {
			e.printStackTrace();
		}
		IEC iec = new IEC();
		iec.setInstn_id(main_object_c.getString("instn_id"));
		if(apiDTO.getToTypeCharge().equals("CONVFEE")) {
			iec.setEvent_id("CONVFEE");
			iec.setRound_off(2); 
			iec.setRound_off_ind("L"); 
		} else {
			iec.setEvent_id("TDR");
			iec.setRound_off(1); 
			iec.setRound_off_ind("H"); 
		}
		iec.setChrg_code(ccm.getCode());
		iec.setMod_count(1);
		iec.setLast_edited_at(new Date(System.currentTimeMillis()));
		iec.setCreated_at(new Date(System.currentTimeMillis()));
		iec.setCreated_by(createMerch.getUser_id());
		iec.setLast_edited_by(createMerch.getUser_id());
		try{
			getCurrentSession().saveOrUpdate(iec);
			getCurrentSession().flush();
		} catch(Exception e) {
			e.printStackTrace();
		}
		int pre_version = getPrevVersion(code);
		String pre_ver_str = String.format("%03d", pre_version);
		String curr_ver_str = String.format("%03d", pre_version + 1);
		log.info("pre_ver_str is::"+pre_ver_str);
		log.info("curr_ver_str is::"+curr_ver_str);
		Date curr_start_date = getCurrStartDate();
		/*if(createMerch.getOperation_c() == null || (createMerch.getOperation_c() != null && (!createMerch.getOperation_c().equals("update")))) {
			curr_start_date = new Date(System.currentTimeMillis());
		} */
		Date prev_end_date = getPrevEndDate();
		if(pre_version != 0) {
			Query query1 = getCurrentSession().createQuery("delete from CCD where code = :code and start_date > :start_date")
					.setParameter("code", code)
					.setParameter("start_date", new Date(System.currentTimeMillis()));
			int deleted = query1.executeUpdate();
			log.info("deleted: " + deleted);
		}
		org.json.JSONArray keys =  main_object_c.getJSONArray("keys");
		for(int i = 0; i < keys.length(); i++) {
			String first_level_key = keys.getString(i);
			JSONObject first_level_json = main_object_c.getJSONObject(first_level_key);
			String second_level_key = first_level_json.getJSONArray("keys").getString(0);
			JSONObject second_level_json = first_level_json.getJSONObject(second_level_key);
			org.json.JSONArray jarr = second_level_json.getJSONArray("charge");
			for(int j = 0; j < jarr.length(); j++) {
				JSONObject third_level_json = jarr.getJSONObject(j);
				CCD ccd = new CCD();
				ccd.setCode(ccm.getCode());
				ccd.setCalc_src(third_level_json.getJSONObject("Selected").getString("value"));
				if(third_level_json.getString("calc_type").equals("FIXED")) {
					ccd.setFix_val(third_level_json.getDouble("fix_value"));
					ccd.setCalc_type("F");
				} else if(third_level_json.getString("calc_type").equals("PERCENTAGE")) {
					Double percentage = third_level_json.getDouble("pct_value");
					if(main_object_c.getBoolean("apply_conv_fee")) {
						percentage = (100 * percentage)/(100 - percentage);
					}
					log.info("percentage is::"+percentage);
					ccd.setPct_val(percentage);
					ccd.setCalc_type("P");
				} else {
					Double percentage = third_level_json.getDouble("pct_value");
					if(main_object_c.getBoolean("apply_conv_fee")) {
						percentage = (100 * percentage)/(100 - percentage);
					}
					ccd.setPct_val(percentage);
					ccd.setFix_val(third_level_json.getDouble("fix_value"));
					ccd.setCalc_type("B");
				}
				ccd.setStart_date(curr_start_date);
				ccd.setEnd_date(new Date(4101388200000L));
				if(third_level_json.has("fixed_diff_flag")) {
					ccd.setFixed_diff_flag(third_level_json.getString("fixed_diff_flag"));
				}
				if(third_level_json.has("max_amt")) {
					ccd.setMax_amt(third_level_json.getDouble("max_amt"));
				}
				if(third_level_json.has("min_amt")) {
					ccd.setMin_amt(third_level_json.getDouble("min_amt"));
				}
				ccd.setMod_count(1);
				if(third_level_json.has("range_start_value")) {
					ccd.setRange_start_value(third_level_json.getDouble("range_start_value"));
				}
				if(third_level_json.has("range_end_value")) {
					ccd.setRange_end_value(third_level_json.getDouble("range_end_value"));
				}
				ccd.setVer(curr_ver_str);
				if(third_level_json.has("srl_num")) {
					ccd.setSrl_num(third_level_json.getString("srl_num"));
				}
				ccd.setLast_edited_at(new Date(System.currentTimeMillis()));
				ccd.setCreated_at(new Date(System.currentTimeMillis()));
				try{
					log.info("about to save");
			        getCurrentSession().save(ccd);
					getCurrentSession().flush();
				    log.info("data saved");
				} catch(Exception e) {
					e.printStackTrace();
				}
			}
		}
		if(pre_version != 0) {
			Query query2 = getCurrentSession().createQuery("update CCD set end_date = :end_date where code = :code and ver = :ver")
					.setParameter("end_date", prev_end_date)
					.setParameter("code", code)
					.setParameter("ver", pre_ver_str);
			int updated = query2.executeUpdate();
			System.out.println("updated = " + updated);
		}
		Query query = getCurrentSession().createQuery("update Mof"
				+ " set verified_by = :verBY"
				+ " ,verified_flag = :verFlg"
				+ " ,verified_at = :verAt"
				+ " where form_id = :formId");
		query.setParameter("verBY", createMerch.getUser_id());
		query.setParameter("verFlg", "V");
		query.setParameter("verAt", new Date(System.currentTimeMillis()));
		query.setParameter("formId", createMerch.getForm_id_c());
		int updated = query.executeUpdate();
		if (updated == 0) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		String apply_conv_fee = "";
		if(main_object_c.has("apply_conv_fee")) {
			if(main_object_c.getBoolean("apply_conv_fee")) {
				apply_conv_fee = "Y";
			} else {
				apply_conv_fee = "N";
			}
		}
			Query query1 = getCurrentSession().createQuery("update PG_MPT set apply_conv_fee = :apply_conv where id = :instn_id");
			query1.setParameter("apply_conv", "Y");
			query1.setParameter("instn_id", main_object_c.getString("instn_id"));
			int updated1 = query1.executeUpdate();
			if (updated1 == 0) {
				PortalException e = new PortalException(PortalException.NOT_SETUP);
				throw e;
			}
			Query query2 = getCurrentSession().createQuery("update Merchant_Master_Table set conv_fee_policy = :policy where merchant_id = :instn_id");
			query2.setParameter("policy", conv_fee_policy);
			query2.setParameter("instn_id", main_object_c.getString("instn_id"));
			int updated2 = query2.executeUpdate();
			if (updated2 == 0) {
				PortalException e = new PortalException(PortalException.NOT_SETUP);
				throw e;
			}
		try{
			if(main_object_c.has("applPaySources")){
				log.info("apply pay sources found ");
				PG_MPT pg_mpt = fetchPG_MPT(main_object_c.getString("instn_id"));
				if(pg_mpt!=null){
					log.info("existing payment sources "+pg_mpt.getPayment_types());
					String paySources = "|"; 
					org.json.JSONArray applPaySources = main_object_c.getJSONArray("applPaySources");
					log.info("appl pay sources object "+applPaySources.toString());
					for(int i=0;i<applPaySources.length();i++){
						JSONObject source              = applPaySources.getJSONObject(i);
						log.info("pay sources object "+source.toString());
						if(source.getBoolean("selected")){
							paySources += source.getString("value")+"|";
							log.info("updated pay types option "+paySources);
						}else{
							log.info("skipped pay source "+source.getString("value"));
						}
					}
					pg_mpt.setPayment_types(paySources);
					pg_mpt.setLast_edited_at(new Date(System.currentTimeMillis()));
					pg_mpt.setLast_edited_by(createMerch.getUser_id());
					insertOrUpdateRecord(pg_mpt, "U");
					log.info("updated pg mpt record");
					PG_IIT_SYN pg_iit = fetchPG_IIT(main_object_c.getString("instn_id"));
					if(pg_iit!=null){
						log.info("existing payment sources for iit "+pg_iit.getPrtmitted_payment_types());
						pg_iit.setPrtmitted_payment_types(paySources);
						pg_iit.setLast_edited_at(new Date(System.currentTimeMillis()));
						pg_iit.setLast_edited_by(createMerch.getInstn_id()+Constants.HYPHEN+createMerch.getUser_id());

						try{
							insertOrUpdateRecord(pg_iit, "U");
							log.info("updated pg iit record");
						}catch(Exception e){
							e.printStackTrace();
							log.info("failed to update pg_iit");				
						}
					}else{
						log.info("No PG iit record found so noting to update");
					}
				}else{
					log.info("failed to fetch PG_mpt data so skipping ");
				}
			}else{
				log.info("applypaysources object not available so skipping");
			}
		}catch(Exception e ){
			e.printStackTrace();
			log.info("failed to update pg_mpt");
		}
		int pre_version_of_previous_code = getPrevVersion(previousCode);
		String pre_ver_str_code = String.format("%03d", pre_version_of_previous_code);
		//Date curr_start_date1 = new Date(System.currentTimeMillis());
		java.util.Date today_start_date1  = CommonUtil.setDateEnd(new java.util.Date()); 
		Date curr_start_date1 = new Date(today_start_date1.getTime());
		log.info("previous charge code"+previousCode);
		log.info("previous version of swapped charges"+pre_version_of_previous_code);
		Query update_previous_code = getCurrentSession().createQuery("update CCD set end_date = :end_date where code = :code and ver = :ver")
				.setParameter("end_date", curr_start_date1)
				.setParameter("code", previousCode)
				.setParameter("ver", pre_ver_str_code);
		int updateStatus = update_previous_code.executeUpdate();
		log.info("end date of previous charge code done"+updateStatus);
		log.info("Charges Inserted successfully__");
	  log.info("charges insert completed");
	}
	public List chkLinkedMerchantToChargeCode(String chrgCode){
	   Query query = getCurrentSession().createSQLQuery("select count(*) as cnt from iec where chrg_code=:chrg_code")
			   .addScalar("cnt",StandardBasicTypes.INTEGER)
		   .setParameter("chrg_code",chrgCode);
		List x=query.list();  
	    return x;
	}
	public List<Mof> getFormIdAndModCount(String merch_id ) {
		Query query = getCurrentSession().createQuery("from Mof where created_for=:instn and form_type=:type")
				.setParameter("instn",merch_id)
			   .setParameter("type","SWAP_CHARGES");
			List<Mof> x=query.list();
		   return x;
	}
	public void getSplitInquireDetail(SplitInqireDetailDTO bene_instr_dto) throws PortalException{
		
		String merchant_list[] = null;
		if(bene_instr_dto.getHas_merchants() != null && bene_instr_dto.getHas_merchants().trim().isEmpty() == false){
			merchant_list  = bene_instr_dto.getHas_merchants().split(Pattern.quote("|"));
		}
		//fetch the event id which is not allowed for the external world
		PropertyFile pmp = fetch_1(this,AATMAConstants.WALLET_EVENTS);
		String event_ids[] = pmp.getValue().split(",");
		String query_string = " from SPDI spdi where (spdi.event_id is null or spdi.event_id not in (:event_ids)) and spdi.merchant_master_table.split_payout_all"
						+ "owed = :split_payout_allowed ";
		if(isOperations(bene_instr_dto.getInstn_id())){
			if(bene_instr_dto.getMerchant_id() != null && bene_instr_dto.getMerchant_id().trim().isEmpty() == false){
				query_string += " and (spdi.merchant_id =:merchant_id or spdi.merchant_aggregator =:merchant_id) ";
			}
		}
		else{
			if(merchant_list != null){
				query_string += " and spdi.merchant_id in(:has_merchant) ";
			}
			else{
				query_string += " and (spdi.merchant_id =:logged_in_merchant or spdi.merchant_aggregator =:logged_in_merchant) ";
			}
		}
		if(bene_instr_dto.getSplit_payout_reference() != null && bene_instr_dto.getSplit_payout_reference().trim().isEmpty() == false){
			query_string += " and spdi.split_payout_reference =:split_payout_ref ";
		}
		if(bene_instr_dto.getMerchant_id_list() != null && bene_instr_dto.getMerchant_id_list().size() >0){
			query_string += " and spdi.merchant_id in(:merchant_id_list) ";
		}
		if(bene_instr_dto.getStart_date() != null && bene_instr_dto.getStart_date().trim().isEmpty() == false && (bene_instr_dto.getEnd_date() == null || bene_instr_dto.getEnd_date().trim().isEmpty() == true)){
			query_string += " and spdi.payout_date between TO_DATE(:from_date,'"+AATMAConstants.DATE_FORMAT+"') and TO_DATE(:to_date,'"+AATMAConstants.DATE_FORMAT+"') ";
		}
		else if(bene_instr_dto.getStart_date() != null && bene_instr_dto.getEnd_date() != null && bene_instr_dto.getStart_date().trim().isEmpty()== false && bene_instr_dto.getEnd_date().trim().isEmpty()== false){
			query_string += " and spdi.payout_date between TO_DATE(:from_date,'"+AATMAConstants.DATE_FORMAT+"') and TO_DATE(:to_date,'"+AATMAConstants.DATE_FORMAT+"') ";
		}
		if(bene_instr_dto.isExclude_merchant()){
			query_string += "and spdi.bene_id != merchant_id";
		}
		Query query = getCurrentSession().createQuery(query_string);
		query.setParameterList("event_ids", Arrays.asList(event_ids));
		query.setParameter("split_payout_allowed", 'Y');
		if(!isOperations(bene_instr_dto.getInstn_id())){
			if(merchant_list != null){
				query.setParameterList("has_merchant",(Arrays.asList(merchant_list)));
			}else{
				query.setParameter("logged_in_merchant", bene_instr_dto.getInstn_id());
			}
		}
		else{
			if(bene_instr_dto.getMerchant_id() != null && bene_instr_dto.getMerchant_id().trim().isEmpty() == false){
				query.setParameter("merchant_id", bene_instr_dto.getMerchant_id());
			}
		}
		if(bene_instr_dto.getMerchant_id_list() != null && bene_instr_dto.getMerchant_id_list().size() >0){
			query.setParameterList("merchant_id_list", (Arrays.asList(bene_instr_dto.getMerchant_id_list().toArray())));
		}
		if(bene_instr_dto.getSplit_payout_reference() != null && bene_instr_dto.getSplit_payout_reference().trim().isEmpty() == false){
			query.setParameter("split_payout_ref", bene_instr_dto.getSplit_payout_reference());
		}
		if(bene_instr_dto.getStart_date() != null && bene_instr_dto.getStart_date().trim().isEmpty() == false && (bene_instr_dto.getEnd_date() == null || bene_instr_dto.getEnd_date().trim().isEmpty() == true)){
			query.setParameter("from_date", bene_instr_dto.getStart_date()+AATMAConstants.DATE_00_00_00);
			query.setParameter("to_date", bene_instr_dto.getStart_date()+AATMAConstants.DATE_23_59_59);
		}
		else if(bene_instr_dto.getStart_date() != null && bene_instr_dto.getEnd_date() != null && bene_instr_dto.getStart_date().trim().isEmpty()== false && bene_instr_dto.getEnd_date().trim().isEmpty()== false){
			query.setParameter("from_date", bene_instr_dto.getStart_date()+AATMAConstants.DATE_00_00_00);
			query.setParameter("to_date", bene_instr_dto.getEnd_date()+AATMAConstants.DATE_23_59_59);
		}
		try{
			bene_instr_dto.setTran_list((ArrayList<SPDI>) query.list());
		}
		catch(Exception e){
			e.printStackTrace();
			throw e;
		}
	}
public String getMerchantOfAggregator(String aggr_id){
		String str = null;
		Query query = getCurrentSession().createSQLQuery("SELECT "
				+ "LISTAGG(merchant_id, '|') WITHIN GROUP (ORDER "
				+ "BY merchant_id) merchant_list FROM Merchant_Master_"
				+ "Table where merchant_aggregator =:merchant_aggregators")
				.addScalar("merchant_list",StandardBasicTypes.STRING)
				.setParameter("merchant_aggregators",aggr_id);
		try{
			str = (String)query.uniqueResult();
			log.info("TEST"+str);
		}
		catch(Exception e){
			e.printStackTrace();
			throw e;
		}
		return str;
	}
public BinDetailDTO fetch_bin_detail(BinDetailDTO binDetailDTO,String payment_reference){
	try{
		Query query = getCurrentSession().createQuery("from PG_BIN_CACHE_SYN where bin =:bin_id");
		query.setParameter("bin_id", binDetailDTO.getBin());
		PG_BIN_CACHE_SYN bin_detail = (PG_BIN_CACHE_SYN)query.uniqueResult();
		log.info("BIN_DETAIL_CACHE"+bin_detail);
		if(bin_detail != null){
			binDetailDTO.setBank(bin_detail.getBank_desc());
			binDetailDTO.setBrand(bin_detail.getCard_brand());
			binDetailDTO.setType(bin_detail.getType());
			binDetailDTO.setCard_type(bin_detail.getCard_desc());
			binDetailDTO.setInternational(bin_detail.getInternational());
		}
		log.info("BIN_DETAIL_DTO1"+binDetailDTO);
		if(payment_reference != null){
			query = getCurrentSession().createSQLQuery("select additional_dtl_3 from"
					+ " tif inner join pcet on tif.token = pcet.address  where payme"
					+ "nt_reference =:payment_reference");
			query.setParameter("payment_reference", payment_reference);
			binDetailDTO.setCard_holder_name((String)query.uniqueResult());
			log.info("BIN_DETAIL_DTO2"+binDetailDTO);
		}
		log.info("BIN_DETAIL_DTO3"+binDetailDTO);
		return binDetailDTO;
	}catch(Exception e){
		e.printStackTrace();
		throw e;
	}
}
public void fetchCardHolderName(MerchantInquirePayments inquiredDTO) {
	HashMap<String,String> hm = new HashMap<>();
    ArrayList<InquirePayList> payList = inquiredDTO.getPay_list();
    if(payList != null && payList.size() > 0){
        	ArrayList<String> al =  new ArrayList<String>();
	        for(int i=0;i<payList.size();i++){
	            al.add(payList.get(i).getPayment_reference());
	        }
        	Query query = getCurrentSession().createSQLQuery("select additional_dtl_3 as card_holder_name,"
        			+ "payment_reference  from tif inner join pcet on tif.token = pcet.address "
        			+ " where  payment_reference in(:payment_ref)")
        		.addScalar("card_holder_name",StandardBasicTypes.STRING)
        		.addScalar("payment_reference",StandardBasicTypes.STRING)
        		.setParameterList("payment_ref",Arrays.asList(al.toArray()));
        	List<Object[]> list = query.list();
        	for(Object obj[]:list){
        		hm.put((String)obj[1], (String)obj[0]);
        	}
        	for(int i=0;i<payList.size();i++){
        		if(hm.containsKey(payList.get(i).getPayment_reference())){
        			payList.get(i).setCard_holder_name(hm.get(payList.get(i).getPayment_reference()));
        		}
        	}
    	}
	}
	public List<IEC> fetchIEC(String merchID) {
		Query query = getCurrentSession().createSQLQuery("select i.event_id as eventId,i.chrg_code as chargeCode"
				+ " from iec i inner join ccd c on i.chrg_code=c.code where i.instn_id=:merchID "
				+ " and trunc(c.end_date) = trunc(sysdate) group by i.event_id,i.chrg_code")
				   .addScalar("eventId", StandardBasicTypes.STRING)
				   .addScalar("chargeCode",StandardBasicTypes.STRING)
				   .setParameter("merchID", merchID);
		List<IEC> resultList =  query.list();
		return resultList;
	}
	public List<Object[]> fetchActiveChargeCode(String merchID) {
		Query query = getCurrentSession().createSQLQuery("SELECT iec.event_id as eventId,ccd.code as chargeCode "
				+ " FROM ccd, iec,(SELECT max(ccd.ver) AS ver_num, iec.chrg_code FROM ccd, iec WHERE"
				+ " ccd.code = iec.chrg_code AND iec.instn_id=:merchID GROUP BY iec.chrg_code )"
				+ " max_ver WHERE ccd.code = iec.chrg_code AND iec.instn_id=:merchID AND ccd.code = max_ver.chrg_code"
				+ " AND ccd.ver = max_ver.ver_num AND trunc(ccd.end_date) > trunc(sysdate) GROUP BY  iec.event_id,ccd.code")
				   .addScalar("eventId", StandardBasicTypes.STRING)
				   .addScalar("chargeCode",StandardBasicTypes.STRING)
				   .setParameter("merchID", merchID);
		   List<Object[]> resultList =  query.list();
		   return 	resultList;
		}
	public String fetch_instn_class(String merchant_id){
		if(merchant_id != null){
			try{
				SQLQuery query = (SQLQuery) getCurrentSession().
						createSQLQuery("select instn_class from inmt where institution_id =:merchant_id")
						.setParameter("merchant_id", merchant_id);
				return (String)query.uniqueResult();
			}catch(Exception e){
				e.printStackTrace();
				return null;
			}
		}else{
			return null;
		}
	}
	public String fetch_instn_class_from_pg_mpt(String merchant_id){
		if(merchant_id != null){
			try{
				SQLQuery query = (SQLQuery) getCurrentSession().
						createSQLQuery("select instn_class from pg_merchant_property_syn where id =:merchant_id")
						.setParameter("merchant_id", merchant_id);
				return (String)query.uniqueResult();
			}catch(Exception e){
				e.printStackTrace();
				return null;
			}
		}else{
			return null;
		}
	}
	public String fetch_available_pg_classes(String pg_id) throws PortalException {
		if(pg_id != null && pg_id.trim().isEmpty() == false){
			try{
				SQLQuery query = (SQLQuery) getCurrentSession().
						createSQLQuery("select {EPGM.*} from EPGM where pg_id =:PG_ID ")
						.setParameter("PG_ID", pg_id);
				query.addEntity("EPGM",EPGMT.class);
				EPGMT epgmt = (EPGMT) query.uniqueResult();
				return epgmt.getInstn_classes();
			}catch(Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.NOT_SETUP);
			}
		}
		return null;
	}
	public String getNextSrlNumOfPG_MPM(String merch_dimension){
		if(merch_dimension != null){
			try{
				SQLQuery query = (SQLQuery) getCurrentSession().
						createSQLQuery("select max(srl_num) as next_srl_num  from PG_MPM where merch_dmn =:mer_dmn")
						.addScalar("next_srl_num",StandardBasicTypes.STRING)
						.setParameter("mer_dmn", merch_dimension);
				String str  =(String)query.uniqueResult();
				log.info("DB RETURNS"+str);
				str = String.valueOf(Integer.parseInt(str) + 1);
				log.info("After increaments"+str);
				str = String.format("%3s", str).replace(' ', '0');
				log.info("After padding"+str);
				return str;
			}catch(Exception e){
				e.printStackTrace();
				return new String("000");
			}
		}else{
			return null;
		}
	}
	public void update_merchant_dimension_for_epg(String merch_dmn, String user_id, String pg_id,Integer priority) throws ParseException, JSONException, PortalException{
		if(check_pg_request_for_merchant(merch_dmn,pg_id)){
			throw new PortalException(PortalException.PG_ALREADY_ENABALED);
		}
		try{
			PG_MPM pg_mpm = new PG_MPM();
			pg_mpm.setMerchant_id(merch_dmn);
			String srl_num = getNextSrlNumOfPG_MPM(merch_dmn);
			log.info("Next Serial numer fetched for "+ merch_dmn +" is "+srl_num);
			pg_mpm.setSrl_num(srl_num);
			pg_mpm.setPg_id(pg_id);   
			pg_mpm.setPriority(priority);
			Date today_date = new Date(System.currentTimeMillis());
			pg_mpm.setCreated_by(user_id);
			pg_mpm.setLast_edited_by(user_id);
			pg_mpm.setCreated_at(today_date);
			pg_mpm.setLast_edited_at(today_date);
			getCurrentSession().save(pg_mpm);
		}catch(Exception e){
				e.printStackTrace();
				log.info("Not Updated PG MPM record1");
				throw new PortalException(PortalException.NOT_SETUP);
		}
		log.info("Not Updated PG MPM record2");
	}
	private boolean check_pg_request_for_merchant(String merch_dmn, String pg_id){
		try{
			SQLQuery query = (SQLQuery) getCurrentSession().
					createSQLQuery("select count(1) as total from PG_MPM where merch_dmn =:mer_dmn and pgid=:pg_id")
					.addScalar("total",StandardBasicTypes.INTEGER)
					.setParameter("pg_id", pg_id)
					.setParameter("mer_dmn",  merch_dmn);
			if((Integer)query.uniqueResult() == 1){
				return true;
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		return false;
	}
	public boolean isPgAvailable(String pg_id){
		if(pg_id != null){
			try{
					SQLQuery query = (SQLQuery) getCurrentSession().
						createSQLQuery("select count(1) as total from EXT_PG_MASTER where pg_id=:pgid")
						.addScalar("total",StandardBasicTypes.INTEGER)
						.setParameter("pgid", pg_id);
					Integer count = (Integer)query.uniqueResult();
					log.info("EXT_PG_MASTER"+count);
					if(count >= 1){
						return true;
					}
					return false;
				}catch(Exception e){
				e.printStackTrace();
				return false;
			}
		}
		return false;
	}
	public boolean isMerchantAvailable(String merchant_id){
		if(merchant_id != null){
			try{
					SQLQuery query = (SQLQuery) getCurrentSession().
						createSQLQuery("select count(1) as total from pg_merchant_property_syn where id =:merchant_id")
						.addScalar("total",StandardBasicTypes.INTEGER)
						.setParameter("merchant_id", merchant_id);
					Integer count = (Integer)query.uniqueResult();
					log.info("PG_MPT"+count);
					log.info(count >= 1);
					if(count >= 1){
						return true;
					}
				}catch(Exception e){
				e.printStackTrace();
				return false;
			}
		}
		return false;
	}
	public List<PRT> inquireOnPRT(Date startDate,Date endDate,
			String[] inclList,String[] exclList,String eventId,String status,
			String merch_id,String request_id,String batch_id)
			throws PortalException {
		String whereClause = "";
		if(startDate!=null){
			whereClause += " and prt.created_at >= :start_date ";
		}
		if(endDate!=null){
			whereClause += " and prt.created_at < :end_date ";
		}
		if(inclList!=null){
			whereClause += " and prt.state in (:incl_list) ";
		}
		if(exclList!=null){
			whereClause += " and prt.state not in (:excl_list) ";
		}
		if(status!=null){
			whereClause += " and prt.state = :status ";
		}
		if(merch_id!=null){
			whereClause += " and prt.instn_id = :instn_id ";
		}
		if(request_id!=null){
			whereClause += " and prt.reference = :req_id ";
		}
		if(batch_id != null){
			whereClause += " and prt.batch_id = :batch_id ";
		}
		org.hibernate.SQLQuery query;
		if(eventId.equals(AATMAConstants.CASH_OUT)){
		query = (SQLQuery)getCurrentSession().createSQLQuery("select prt.*,bpi.status_flg as status_flg"
				+ ",bpi.bank_reference as bank_reference,bpi.bank_resp_msg as bank_resp_msg "
				+ " from PRT as prt "
				+ " left outer join BPI as bpi on "
				+ " prt.utr_number = bpi.urn where prt.event_id = :events_id "
				+whereClause + " order by prt.created_at desc")
				.addEntity("prt",PRT.class)
				.addScalar("status_flg",StandardBasicTypes.CHARACTER)
				.addScalar("bank_reference",StandardBasicTypes.STRING)
				.addScalar("bank_resp_msg",StandardBasicTypes.STRING)
				.setParameter("events_id", eventId);
		}else{
			query = (SQLQuery)getCurrentSession().createSQLQuery("select prt.* from PRT as prt "
					+ " where prt.event_id = :events_id "
					+whereClause + " order by prt.created_at desc")
					.addEntity("prt",PRT.class)
					.setParameter("events_id", eventId);
		}
		log.info("Query String"+query.getQueryString());
		if(startDate!=null){
			query.setDate("start_date", startDate);
		}
		if(endDate!=null){
			query.setDate("end_date", endDate);
		}
		if(inclList!=null){
			query.setParameterList("incl_list", inclList);
		}
		if(exclList!=null){
			query.setParameterList("excl_list", exclList);
		}
		if(status!=null){
			query.setParameter("status", status);
		}
		if(merch_id!=null){
			query.setParameter("instn_id", merch_id);
		}
		if(request_id!=null){
			query.setParameter("req_id", request_id);
		}
		if(batch_id != null){
			query.setParameter("batch_id", batch_id);
		}
		if(eventId.equals(AATMAConstants.CASH_OUT)){
			log.info("cashout request so custom handling");
			List<PRT> resList = new ArrayList<PRT>();
			List<Object[]> resultList = query.list();
			for(Object row[]:resultList){
				PRT prt = (PRT)row[0];
				log.info("PRT data found "+prt.toString());
				Character BPI_status = (Character)row[1];
				log.info("BPI status "+BPI_status);
				String bank_reference = (String)row[2];
				log.info("bank reference "+bank_reference);
				String bank_resp_msg = (String)row[3];
				log.info("bank response Message "+bank_resp_msg);
				if(prt.getStatus().toString().equals(Constants.SUCCESS)){
					log.info("setting BPI status");
					prt.setBpi_status(BPI_status);
					log.info("setting bank_reference in UTR");
					prt.setBank_reference(bank_reference);
					log.info("setting response message");
					prt.setBpi_bank_resp_msg(bank_resp_msg);
				}else{
					prt.setBpi_status(null);
				}
				resList.add(prt);
			}
			return resList;
		}else{
			return query.list();
		}
	}
	public boolean check_request_id_exist(String merchant_id, String request_id,String event_id){
	  try{
			SQLQuery query = (SQLQuery) getCurrentSession().
					createSQLQuery("select count(1) as total from PRT where reference =:reference "
							+ " and instn_id=:merchant_id and event_id = :event_id")
						.addScalar("total",StandardBasicTypes.INTEGER)
						.setParameter("event_id", event_id)
						.setParameter("merchant_id", merchant_id)
						.setParameter("reference", request_id);
			
			Integer count = (Integer)query.uniqueResult();
			log.info("PG_MPT"+count);
			if(count > 0){
				return true;
			}else{
				return false;
			}
		}catch(Exception e){
			e.printStackTrace();
			return false;
		}
	}
	
	public String getRegisterSISuffix()  {
        String suffix="";
        try{
            SQLQuery query = (SQLQuery) getCurrentSession().
                    createSQLQuery("select SI_SUFFIX_SEQ.nextval as num from dual").addScalar("num",StandardBasicTypes.BIG_INTEGER);
            BigInteger nextVal = (BigInteger) query.uniqueResult();
            suffix=String.format("%03d", nextVal.intValue());
            
            log.debug("addendum from sequence :"+ suffix);
        }
        catch(Exception e){
            SecureRandom random = new SecureRandom();
            suffix=new BigInteger(130,random).toString(8).substring(0,3);
            log.debug("addendum from random generator :"+ suffix);
        }
        return suffix;
    }
	private Blob createMessageBlob(String dataString) {
        String message_str = dataString;
        log.debug("STRING TO DB :"+message_str);
        Blob message= Hibernate.getLobCreator(getCurrentSession()).createBlob(message_str.getBytes());
        return message;
    }
	public String createMessageString(Blob messageBlob) throws PortalException  {

        byte[] bdata=null;
        try {
            bdata = messageBlob.getBytes(1, (int) messageBlob.length());
        } catch (SQLException e) {
            log.error("Unable to read the message"+e.getMessage());
            throw new PortalException(PortalException.SYSTEM_ERROR);
        } catch (NullPointerException e){
            log.debug("STRING FROM DB :"+null);
            return "";
        }
        String message = new String(bdata);
        log.debug("STRING FROM DB :"+message);
        return message;
    }
    public boolean doesExistsSIForInvoice(String merchant_id, String invoice_id){
        try{
            Query query = (Query) getCurrentSession().
                    createQuery("from SIMT where reg_invoice_id =:invoice_id"
                    + " and merchant_id =:merchant_id")
                    .setParameter("invoice_id", invoice_id)
                    .setParameter("merchant_id", merchant_id);
            
            List<SIMT> resultList = query.list();
            if (resultList == null || resultList.isEmpty()) {
                return true;
            }
            Iterator<SIMT> itr=resultList.iterator();  
            if(itr.hasNext()==false){  
                return true;
            }
            return false;
        }catch(Exception e){
           log.info(LoggerUtil.getStackTrace(e));
            return false;
        }
    }
    public SIMT fetchSIForInvoice(String merchant_id, String invoice_id){
        try{
            Query query = (Query) getCurrentSession().
                    createQuery("from SIMT where reg_invoice_id =:invoice_id"
                    + " and merchant_id =:merchant_id")
                    .setParameter("invoice_id", invoice_id)
                    .setParameter("merchant_id", merchant_id);
            
            List<SIMT> resultList = query.list();
            if (resultList == null || resultList.isEmpty()) {
                return null;
            }
            return resultList.get(0);
        }catch(Exception e){
           log.info(LoggerUtil.getStackTrace(e));
            return null;
        }
    }
    public SITT fetchSITranForInvoice(String invoice_id){
        try{
            Query query = (Query) getCurrentSession().
                    createQuery("from SITT where invoice_id =:invoice_id")
                    .setParameter("invoice_id", invoice_id);
            
            List<SITT> resultList = query.list();
            if (resultList == null || resultList.isEmpty()) {
                return null;
            }
            return resultList.get(0);
        }catch(Exception e){
           log.info(LoggerUtil.getStackTrace(e));
            return null;
        }
    }
	public String registerSIRequest(SIRequestRegisterDTO siReq, SIMT simt, boolean insert) throws PortalException{
	    
	    SIMT simtRec = new SIMT();
	    if(insert){
	        simtRec.setSi_token(getRegisterSISuffix());
            simtRec.setId(siReq.getId());
	        simtRec.setMerchant_id(siReq.getMerchant_id());
	        simtRec.setMerchant_display(siReq.getMerchant_display());
	        simtRec.setInvoice_id(siReq.getInvoice_id());
	        simtRec.setAmount(siReq.getAmount());
	        simtRec.setMobile_no(siReq.getMobile_no());
	        simtRec.setEmail(siReq.getEmail());
	        simtRec.setSi_enable_flg(Constants.SI_RECORD_DISABLE);
	        simtRec.setConsumer_reference(siReq.getConsumer_reference());
	        simtRec.setCallback_failure_url(siReq.getCallback_failure_url());
	        simtRec.setCallback_url(siReq.getCallback_url());
	        simtRec.setAddnl_info(createMessageBlob(siReq.getAddnl_info()));
	        
	        simtRec.setMod_count(0);
	        simtRec.setCreatedBy(siReq.getMerchant_id());
	        simtRec.setCreatedAt(Calendar.getInstance().getTime());
        }else{
            simtRec.setSi_token(simt.getSi_token());
            simtRec.setId(simt.getId());
            simtRec.setMerchant_id(simt.getMerchant_id());
            simtRec.setMerchant_display(simt.getMerchant_display());
            simtRec.setInvoice_id(simt.getInvoice_id());
            simtRec.setAmount(simt.getAmount());
            simtRec.setMobile_no(simt.getMobile_no());
            simtRec.setEmail(simt.getEmail());
            simtRec.setConsumer_reference(simt.getConsumer_reference());
            simtRec.setCallback_failure_url(simt.getCallback_failure_url());
            simtRec.setCallback_url(simt.getCallback_url());
            simtRec.setAddnl_info(simt.getAddnl_info());
            simtRec.setStatus_flg(new Character(siReq.getStatus().charAt(0)));
            simtRec.setSi_enable_flg(Constants.SI_RECORD_ENABLE);
            simtRec.setTxn_id(siReq.getTxn_id());
            simtRec.setCard_display(siReq.getCard_display());
            simtRec.setCard_addnl_detail(siReq.getCard_addnl_detail());
            
            simtRec.setMod_count(simt.getMod_count()+1);
            simtRec.setCreatedBy(simt.getCreatedBy());
            simtRec.setCreatedAt(simt.getCreatedAt());
            simtRec.setLastEditedBy(siReq.getMerchant_id());
            simtRec.setLastEditedAt(Calendar.getInstance().getTime());
        }
	    
	    try{
            getCurrentSession().saveOrUpdate(simtRec);
        }catch(Exception e){
            log.info(e);
            throw new PortalException(PortalException.NOT_SETUP);
        }
        log.info("Inserted successfully__");
        return simtRec.getSi_token();
	}
	public boolean registerSITranRequest(SIRequestRegisterDTO siReq, SITT sitt, boolean insert) throws PortalException{
	    
	    SITT sittRec =  new SITT();
	    if(insert){
	        sittRec.setSession_id(getRegisterSISuffix());
	        sittRec.setSi_token(siReq.getSi_token());
	        sittRec.setTxn_type(Constants.SI_REGISTER_STR);
	        sittRec.setInvoice_id(siReq.getInvoice_id());
	        sittRec.setStatus_flg(Constants.INITIATED);
	        sittRec.setNote(siReq.getNote());
	        sittRec.setAmount(siReq.getAmount());
	        sittRec.setMod_count(0);
	        sittRec.setCreatedBy(siReq.getMerchant_id());
	        sittRec.setCreatedAt(Calendar.getInstance().getTime());
	    }else{
	        sittRec.setSession_id(sitt.getSession_id());
	        sittRec.setSi_token(sitt.getSi_token());
            sittRec.setTxn_type(Constants.SI_REGISTER_STR);
            sittRec.setInvoice_id(sitt.getInvoice_id());
            sittRec.setCreatedBy(sitt.getCreatedBy());
            sittRec.setCreatedAt(sitt.getCreatedAt());
            sittRec.setMod_count(sitt.getMod_count()+1);
            sittRec.setAddnl_info(createMessageBlob(siReq.getAddnl_info()));
	        sittRec.setNote(siReq.getNote());
	        sittRec.setAmount(siReq.getAmount());
	        sittRec.setPayment_reference(siReq.getPayment_reference());
	        sittRec.setPayment_date(siReq.getPayment_date());
	        sittRec.setPayment_method(siReq.getPayment_type());
	        sittRec.setTxn_id(siReq.getTxn_id()); 
	        
	        if(siReq.getStatus().equalsIgnoreCase(Constants.SUCCESS)){
	            sittRec.setStatus_flg(Constants.COMPLETED_SUCCESSFULLY);
	        }else if(siReq.getStatus().equalsIgnoreCase(Constants.FAILED)){
	            sittRec.setStatus_flg(Constants.PAYMENT_FAILED);
	        }else {
	            sittRec.setStatus_flg(Constants.PAYMENT_FAILED);    
	        }
	        sittRec.setLastEditedBy(siReq.getMerchant_id());
	        sittRec.setLastEditedAt(Calendar.getInstance().getTime());
	    }
	    
        try{
            getCurrentSession().saveOrUpdate(sittRec);
        }catch(Exception e){
            log.info(e);
            throw new PortalException(PortalException.NOT_SETUP);
        }
        log.info("Inserted successfully__");
        return true;
	}
	
	public boolean verifySign( String signature, String hashinput) throws NoSuchAlgorithmException, IOException, InvalidKeySpecException, InvalidKeyException, SignatureException{
	    KeyFactory keyFactory = KeyFactory.getInstance("RSA" );
	    String pgSecKey = "";
	    Criteria criteria = getCurrentSession().createCriteria(Pg_Secure.class);
	    criteria.add(Restrictions.eq("key", Constants.FONEPAISA_EXTERNAL));
	    Pg_Secure pg_secure = (Pg_Secure) criteria.uniqueResult();
	    if(pg_secure != null){
	        pgSecKey = pg_secure.getDecrKey();
        }
	    PemReader reader = new PemReader(new StringReader(pgSecKey));
	    byte[] pubKey = reader.readPemObject().getContent(  );
	    X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec( pubKey );
        PublicKey publicKey= keyFactory.generatePublic(publicKeySpec);
        Signature sig = Signature.getInstance("SHA512withRSA" );
        sig.initVerify( publicKey );
        final byte[] bytes = Hex.decode(signature);
        sig.update(hashinput.getBytes());
        return sig.verify(bytes);
	}
	public HolidayTable fetchHolidayStr(String entity_type,String entity_id,Integer year) throws PortalException {
		Query query = (Query) getCurrentSession().
                createQuery("from HolidayTable where entity_id =:entity_id"
                + " and entity_type =:entity_type and year = :year")
                .setParameter("entity_id", entity_id)
                .setParameter("entity_type", entity_type)
                .setParameter("year", year.toString());
		 List<HolidayTable> resultList = query.list();
         if (resultList == null || resultList.isEmpty()) {
            throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
         }
         return resultList.get(0);
     	
	}
	
	public PDT getViewMetadataForCollect(String instn_id) throws PortalException {
		return PdtUtil.getViewMetadataByMerch(getCurrentSession(), instn_id, ProgramConstants.P_URL);
	}
	public String fetchMaterPartyInstn(String instn_id) {
		String masterPartyId=instn_id;
		try{
				Query getinstnclass = getCurrentSession().createSQLQuery("SELECT reln_merchant_id as reln_merchant_id"
						+ " FROM INVOICE_PARTY_MASTER WHERE party_instn_id = :instn_id")
						.addScalar("reln_merchant_id",StandardBasicTypes.STRING)
						.setParameter("instn_id", instn_id);
				 masterPartyId=(String) getinstnclass.uniqueResult();
				 log.debug("institution class :"+masterPartyId);
			}
			catch(Exception e){
				log.error(LoggerUtil.getStackTrace(e));
			}
       return masterPartyId;
	}
	
	public String fetchAddnlInfo(PRT prt) {
		try{
			Criteria criteria = getCurrentSession().createCriteria(PRTE.class);
			criteria.add(Restrictions.eq("batch_id", prt.getBatch_id()));
			criteria.add(Restrictions.eq("serial_num", prt.getSerial_num()));
			criteria.add(Restrictions.eq("event_id", prt.getEvent_id()));
			criteria.add(Restrictions.eq("instn_id", prt.getInstn_id()));
			PRTE prte = (PRTE) criteria.uniqueResult();
			if(prte==null) {
				return "";	
			}else {
				return prte.getAddnl_info();
			}
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
			return "";
		}		
	}
}

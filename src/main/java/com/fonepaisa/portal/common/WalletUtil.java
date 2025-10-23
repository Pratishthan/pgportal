package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import org.apache.log4j.Logger;
import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.StandardBasicTypes;
import com.fonepaisa.portal.aatma.vo.TranInfoVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.aatma.vo.GetTranInqVO;
import com.fonepaisa.portal.aatma.vo.GetWalletDetailVO;
import com.fonepaisa.portal.aatma.vo.ProcessAcctTxnVo;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.BRL;
import com.fonepaisa.portal.db.core.FTRAND;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.db.core.WAMD;
import com.fonepaisa.portal.db.core.wallet_account_master;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.WalletUserDetails;
import com.fonepaisa.portal.dto.inquiry.InactiveWalletData;
import com.fonepaisa.portal.dto.process.CreateSingleUserForMerchDTO;
import com.fonepaisa.portal.dto.process.CreateWalletUserDTO;
import com.fonepaisa.portal.dto.process.HoldAmountDTO;
import com.fonepaisa.portal.dto.process.ProcessAcctHoldDTO;
import com.fonepaisa.portal.exception.PortalException;

public class WalletUtil {
	static Logger log = Logger.getLogger(WalletUtil.class.getName());
	public static ArrayList<WalletUserDetails> fetchWalletDetailsAndUserDetails(PortalSession portalSession,
			String instnId,String walletFmtId,String mobileNo,String emailId){
		
		String whereClause = "";
		if(walletFmtId !=null && !walletFmtId.trim().isEmpty()){
			whereClause = " wam.wallet_fmt_id = :wallet_fmt_id";
		}else if(walletFmtId !=null && !walletFmtId.trim().isEmpty()){
			whereClause = " uaut.mobile_num = :mobile_num";
		}else if(walletFmtId !=null && !walletFmtId.trim().isEmpty()){
			whereClause = " uaut.email_id = :email_id";
		}
		Query query =  (Query) portalSession.getCoreSession().createSQLQuery("select "
				+ " wam.wallet_acct_id,wam.wallet_fmt_id, "
				+ " wam.acct_bal,wam.user_id,wam.instn_id, "
				+ " wam.acct_status,wam.cshout_allowed_flg, "
				+ " uaut.fmt_user_id,uaut.user_first_name,"
				+ " uaut.user_last_name,uaut.mobile_num,uaut.email_id "
				+ " from wam as wam inner join uaut as uaut on "
				+ " wam.user_id=uaut.user_id where wam.instn_id = :instn_id and "+whereClause)
				.setParameter("blank", "");
		query.setParameter("instn_id", instnId);
		if(walletFmtId !=null && !walletFmtId.trim().isEmpty()){
			query.setParameter("wallet_fmt_id", walletFmtId);
		}else if(walletFmtId !=null && !walletFmtId.trim().isEmpty()){
			query.setParameter("mobile_num", mobileNo);
		}else if(walletFmtId !=null && !walletFmtId.trim().isEmpty()){
			query.setParameter("email_id", emailId);
		}
		@SuppressWarnings("unchecked")
		List<Object[]>  resultSet = query.list();
		ArrayList<WalletUserDetails> walletUserDtls = new ArrayList<WalletUserDetails>();
        for(Object[] row : resultSet) {
        	 WalletUserDetails walletDetail = new WalletUserDetails();
        	 walletDetail.setWallet_acct_id((String) row[0]);
        	 walletDetail.setWallet_fmt_id((String) row[1]);
        	 walletDetail.setWallet_acct_bal((Double) row[2]);
        	 walletDetail.setWallet_user_id((String) row[3]);
        	 walletDetail.setInstn_id((String) row[4]);
        	 walletDetail.setStatus((String) row[5]);
        	 walletDetail.setWallet_cshout_allowed_flg((String) row[6]);
        	 walletDetail.setFmt_user_id((String) row[7]);
        	 walletDetail.setUser_first_name((String) row[8]);
        	 walletDetail.setMobile_no((String) row[9]);
        	 walletDetail.setEmail((String) row[10]);
        	 walletUserDtls.add(walletDetail);
        }
		return walletUserDtls;
	}
	public static wallet_account_master fetchWallet(PortalSession portalSession,String instnId,String walletFmtId){
		Criteria criteria = portalSession.getCoreSession().createCriteria(wallet_account_master.class);
        criteria.add(Restrictions.eq("instn_id",instnId));
        criteria.add(Restrictions.eq("wallet_fmt_id",walletFmtId));
        wallet_account_master rec= (wallet_account_master) criteria.uniqueResult();
        return rec;
		
	}
	public static BRL fetchBRLData(PortalSession portalSession, String request_id) {
		Query query = portalSession.getCoreSession().createQuery(
				"from BRL where batch_id = :batchId");
		query.setParameter("batchId", request_id);
		@SuppressWarnings("unchecked")
		List<BRL> resultList = query.list();
		return  resultList.get(0);
	}
	public static BigDecimal fetchAllBalancesUnderInstn(PortalSession portalSession,
			String instnId){
		Query query =  (Query) portalSession.getCoreSession().createSQLQuery(" "
				+" select nvl(sum(acct_bal),0) as rem_bal from wam where instn_id = :instn_id and wallet_fmt_id != :instn_id")
				.addScalar("rem_bal",StandardBasicTypes.BIG_DECIMAL);
		query.setParameter("instn_id", instnId);
		BigDecimal remainingBalance = (BigDecimal) query.uniqueResult();
		return remainingBalance;
	}
	
	public static List<InactiveWalletData> fetchInactiveWalletDtls(PortalSession portalSession,
			String instn_id) throws PortalException{
		Query query =  (Query) portalSession.getCoreSession().createSQLQuery("select "
				+ " wam.wallet_fmt_id,wam.wallet_acct_id, "
				+ " wam.acct_bal,wam.user_id,wam.instn_id, "
				+ " wam.acct_status,wam.cshout_allowed_flg, wam.limit_amt,"
				+ " uaut.fmt_user_id,uaut.user_first_name,"
				+ " uaut.user_last_name,"
				+ " uaut.user_address1,uaut.user_address2,"
				+ " uaut.user_city,uaut.user_district,"
				+ " uaut.user_state,uaut.user_country,"
				+ " uaut.user_pincode,"
				+ " uaut.mobile_num,uaut.email_id, "
				+ " uaut.enroll_date,uaut.user_category, "
				+ " uaut.user_category_desc,uaut.aadhaar_no, "
				+ " uaut.block_name,uaut.active_from_date, "
				+ " uaut.inactive_from_date,wam.created_at, "
				+ " uaut.created_by,wam.last_edited_at, "
				+ " uaut.last_edited_by,wam.mod_count,wam.last_tran_date "
				+ " from wam as wam inner join uaut as uaut on "
				+ " wam.user_id=uaut.user_id where wam.instn_id = :instn_id and wam.last_tran_date is null"
				+ " order by enroll_date desc ");
		query.setParameter("instn_id", instn_id);
		log.info("query "+query.getQueryString());
		@SuppressWarnings("unchecked")
		List<Object[]>  resultSet = query.list();
		if (resultSet == null || resultSet.isEmpty()) {
			throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
		}
		List<InactiveWalletData> inavtiveWalletArr = new ArrayList<InactiveWalletData>();
		SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_RESP_FORMAT);
		Integer sr_no          = 1;
        for(Object[] row : resultSet) {
        	InactiveWalletData inactiveData = new InactiveWalletData();
        	inactiveData.setSr_no(sr_no++);
    		if(row[0]!=null){
      		  inactiveData.setWallet_fmt_id((String)row[0]);
      		}
      		if(row[1]!=null){
      		  inactiveData.setWallet_acct_id((String)row[1]);
      		}
      		if(row[2]!=null){
      		  inactiveData.setCurrent_acct_bal((BigDecimal)row[2]);
      		}
      		if(row[3]!=null){
      		  inactiveData.setWallet_user_id((String)row[3]);
      		}
      		if(row[4]!=null){
      		  inactiveData.setWallet_instn_id((String)row[4]);
      		}
      		if(row[5]!=null){
      		  inactiveData.setWallet_acct_status((Character)row[5]);
      		}
      		if(row[6]!=null){
      		  inactiveData.setWallet_cshout_allowed((Character)row[6]);
      		}
      		if(row[7]!=null){
      		  inactiveData.setWallet_limit_amt((BigDecimal)row[7]);
      		}
      		if(row[8]!=null){
      		  inactiveData.setFmt_user_id((String)row[8]);
      		}
      		if(row[9]!=null){
      		  inactiveData.setUser_first_name((String)row[9]);
      		}
      		if(row[10]!=null){
      		  inactiveData.setUser_last_name((String)row[10]);
      		}
      		if(row[11]!=null){
      		  inactiveData.setUser_address1((String)row[11]);
      		}
      		if(row[12]!=null){
      		  inactiveData.setUser_address2((String)row[12]);
      		}
      		if(row[13]!=null){
      		  inactiveData.setUser_city((String)row[13]);
      		}
      		if(row[14]!=null){
      		  inactiveData.setUser_district((String)row[14]);
      		}
      		if(row[15]!=null){
      		  inactiveData.setUser_state((String)row[15]);
      		}
      		if(row[16]!=null){
      		  inactiveData.setUser_country((String)row[16]);
      		}
      		if(row[17]!=null){
      		  inactiveData.setUser_pincode((String)row[17]);
      		}
      		if(row[18]!=null){
      		  inactiveData.setMobile_num((String)row[18]);
      		}
      		if(row[19]!=null){
      		  inactiveData.setEmail_id((String)row[19]);
      		}
      		if(row[20]!=null){
      		  inactiveData.setEnroll_date(sdf.format(new Date(((Timestamp) row[20]).getTime())));
      		}
      		if(row[21]!=null){
      		  inactiveData.setUser_category((String)row[21]);
      		}
      		if(row[22]!=null){
      		  inactiveData.setUser_category_desc((String)row[22]);
      		}
      		if(row[23]!=null){
      		  inactiveData.setAadhaar_no((String)row[23]);
      		}
      		if(row[24]!=null){
      		  inactiveData.setBlock_name((String)row[24]);
      		}
      		if(row[25]!=null){
      			
      			Date activeDate = new Date(((Timestamp) row[25]).getTime());
      			inactiveData.setActive_from_date(sdf.format(activeDate));
				    Date current_date = new Date(System.currentTimeMillis()); 
				    if(current_date.compareTo(activeDate)>0){
				    	if(row[32]!=null){
				    		inactiveData.setUser_status(Constants.ACTIVE_USER);
				    	}else{
				    		inactiveData.setUser_status(Constants.INACTIVE_USER);
				    	}
				    }else{
				    	inactiveData.setUser_status(Constants.DEACTIVATED_USER);
				    }
      		}else{
      			inactiveData.setUser_status(Constants.DEACTIVATED_USER);
				}
      		if(row[26]!=null){
      		  inactiveData.setInactive_from_date(sdf.format(new Date(((Timestamp) row[26]).getTime())));
      		}
      		if(row[27]!=null){
      		  inactiveData.setCreated_at(sdf.format(new Date(((Timestamp) row[27]).getTime())));
      		}
      		if(row[28]!=null){
      		  inactiveData.setCreated_by((String)row[28]);
      		}
      		if(row[29]!=null){
      		  inactiveData.setLast_edited_at(sdf.format(new Date(((Timestamp) row[29]).getTime())));
      		}
      		if(row[30]!=null){
      		  inactiveData.setLast_edited_by((String)row[30]);
      		}
      		if(row[31]!=null){
      		  inactiveData.setMod_count(((BigDecimal)row[31]).intValue());
      		}
        		inavtiveWalletArr.add(inactiveData);
        }
        return inavtiveWalletArr; 
	}
	public static Boolean activateWallet(PortalSession portalSession, String instnId, String fmtUserId,
			CommonRequestDTO req) {
		Query query = portalSession.getCoreSession().
    			createSQLQuery("update wallet_account_master set dormant_flg = :dormant_flg,"
    					+ " dormant_date = null,"
    					+ " last_edited_at = :upd_at,last_edited_by = :upd_by,"
    					+ " mod_count = mod_count+1"
    					+ " where wallet_fmt_id =  :fmt_id "
    					+ " and instn_id = :instn_id");
		query.setParameter("dormant_flg", Constants.WALLET_ACTIVE_FLAG);
	    query.setParameter("fmt_id", fmtUserId);
	    query.setParameter("instn_id", instnId);
	    query.setDate("upd_at", new Date(System.currentTimeMillis()));
	    query.setParameter("upd_by",CommonUtil.getCurrentUser(req));
	    int result = query.executeUpdate();
		if (result == 0) {
			return false;
		}else{
			return true;
		}		
	}

	public static Boolean deactivaeWallet(PortalSession portalSession, String instnId, String fmtUserId,
			CommonRequestDTO req) {
		Query query = portalSession.getCoreSession().
    			createSQLQuery("update wallet_account_master set dormant_flg = :dormant_flg,"
    					+ " dormant_date = :dormant_date ,"
    					+ " last_edited_at = :upd_at,last_edited_by = :upd_by,"
    					+ " mod_count = mod_count+1"
    					+ " where wallet_fmt_id =  :fmt_id "
    					+ " and instn_id = :instn_id");
		query.setParameter("dormant_flg", Constants.WALLET_DORMANT_FLAG);
		query.setDate("dormant_date", new Date(System.currentTimeMillis()));
	    query.setParameter("fmt_id", fmtUserId);
	    query.setParameter("instn_id", instnId);
	    query.setDate("upd_at", new Date(System.currentTimeMillis()));
	    query.setParameter("upd_by",CommonUtil.getCurrentUser(req));
	    int result = query.executeUpdate();
		if (result == 0) {
			return false;
		}else{
			return true;
		}		
	}

	public static GetTranInqVO getTranInq(PortalSession portalSession, String walletFmtID,
			String walletAcctID,String instnId,String from_date,String end_date,String orig_tran_ref,
			String last_index,Integer max) throws PortalException {
		
		GetTranInqVO getTranInqVo = new GetTranInqVO();
		getTranInqVo.setInstn_id(instnId);
		getTranInqVo.setAcct_fmt_id(walletFmtID);
		getTranInqVo.setAcct_id(walletAcctID);
		
		if(CommonUtil.isSet(last_index)) {
			getTranInqVo.setLast_index(last_index);
		}
		if (CommonUtil.isSet(from_date)){
			getTranInqVo.setStart_date(from_date);
		}else {
			getTranInqVo.setStart_date("");
		}
		if (CommonUtil.isSet(end_date)){
			getTranInqVo.setEnd_date(end_date);
		}else {
			getTranInqVo.setEnd_date("");
		}
		if(CommonUtil.isSet(orig_tran_ref)) {
			getTranInqVo.setOrig_tran_ref(orig_tran_ref);
		}
		getTranInq(portalSession, getTranInqVo, max);
		log.debug("data returned "+CommonUtil.createJsonStrFromObj(getTranInqVo));
				
		return getTranInqVo;		
		
	
	}
	
	public static GetWalletDetailVO getWalletBal(PortalSession portalSession, String walletFmtID,
			String walletAcctID,String instnId) throws PortalException {
		GetWalletDetailVO getWalletDetailVo = new GetWalletDetailVO();
		getWalletDetailVo.setInstn_id(instnId);
		getWalletDetailVo.setWallet_acct_id(walletAcctID);
		getWalletDetailVo.setWallet_fmt_id(walletFmtID);
		//get wallet detail
		getWalletDetail(portalSession, getWalletDetailVo);
		return getWalletDetailVo;
			
		
	}
	
	public static void getTranInq(PortalSession portalSession,GetTranInqVO getTranInqVo,Integer max) throws PortalException{
		
		GetWalletDetailVO getWalletDetailVo = new GetWalletDetailVO();
		getWalletDetailVo.setInstn_id(getTranInqVo.getInstn_id());
		getWalletDetailVo.setWallet_acct_id(getTranInqVo.getAcct_id());
		getWalletDetailVo.setWallet_fmt_id(getTranInqVo.getAcct_fmt_id());
		//get wallet detail
		getWalletDetail(portalSession, getWalletDetailVo);
		getTranInqVo.setAvail_bal(getWalletDetailVo.getAvail_bal());
		getTranInqVo.setAcct_id(getWalletDetailVo.getWallet_acct_id());
		getTranInqVo.setDr_cr_ind(getWalletDetailVo.getDr_cr_ind());
		String concat_coloumn = " TO_CHAR(tran_date,'YYYYMMDD')||tran_id||part_tran_id";
		StringBuffer sqlQuery = new StringBuffer(" Select * from (Select ftrand.*, "+ concat_coloumn +" AS filter_idx  from FTRAND where "
				+ " account_type = :account_type and account_id = :account_id ");
		if(CommonUtil.isSet(getTranInqVo.getTran_id()) && CommonUtil.isSet(getTranInqVo.getTran_date())) {
			sqlQuery.append( " and tran_id = :tran_id and tran_date = :tran_date ");
		}
		if(CommonUtil.isSet(getTranInqVo.getOrig_tran_ref())) {
			sqlQuery.append( " and payment_reference = :orig_tran_ref" );
		}
		if(CommonUtil.isSet(getTranInqVo.getStart_date())) {
			sqlQuery.append(" and tran_date >= TO_DATE(:start_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(getTranInqVo.getEnd_date())) {
			sqlQuery.append( " and tran_date <= TO_DATE(:end_date,'YYYY-MM-DD HH24:MI:SS') ");
		}
		if(CommonUtil.isSet(getTranInqVo.getLast_index())) {
			sqlQuery.append(" and " +concat_coloumn+ " < :last_index ");
		}
		
		sqlQuery.append(" order by tran_date desc,tran_id desc,part_tran_id desc ) ");
		if(max!=null) {
			sqlQuery.append(" where ROWNUM<= :number_of_record ");	 
		}
		
		
		log.debug(sqlQuery.toString());
			
		Query query = portalSession.getCoreSession().createSQLQuery(sqlQuery.toString())
				.addEntity("ftrand",FTRAND.class)
				.addScalar("filter_idx",StandardBasicTypes.STRING)
				.setParameter("account_type",AATMAConstants.WALLET.charAt(0))
				.setParameter("account_id",getTranInqVo.getAcct_id());
		if(CommonUtil.isSet(getTranInqVo.getTran_id()) && CommonUtil.isSet(getTranInqVo.getTran_date())) {
			query.setParameter("tran_id",getTranInqVo.getTran_id());
			query.setParameter("tran_date", getTranInqVo.getTran_date());
		}
		if(CommonUtil.isSet(getTranInqVo.getOrig_tran_ref())) {
			query.setParameter("orig_tran_ref", getTranInqVo.getOrig_tran_ref());
		}
		if(CommonUtil.isSet(getTranInqVo.getStart_date())) {
			query.setParameter("start_date", getTranInqVo.getStart_date());
		}
		if(CommonUtil.isSet(getTranInqVo.getEnd_date())) {
			query.setParameter("end_date", getTranInqVo.getEnd_date());
		}
		if(CommonUtil.isSet(getTranInqVo.getLast_index())) {
			query.setParameter("last_index", getTranInqVo.getLast_index());
		}
		if(max!=null) {
			query.setParameter("number_of_record",max);
		}
		log.debug("query built"+query.toString());

		ArrayList<TranInfoVO> tranlist = new ArrayList<TranInfoVO>();
		@SuppressWarnings("unchecked")
		List<Object[]> resultList = query.list();
		for(Object row[]:resultList){
			FTRAND ftrand = (FTRAND)row[0];
			TranInfoVO tranInfoVo = new TranInfoVO();
			log.info("FTRAND data found "+CommonUtil.createJsonStrFromObj(ftrand));
			String filter_idx = (String)row[1];
			tranInfoVo.setBank_acct_id(ftrand.getBank_acct_id());
			tranInfoVo.setCreated_at(CommonUtil.convertDateToStringWithTime(ftrand.getCreated_at()));
			tranInfoVo.setCr_dr_ind(ftrand.getCr_dr_ind());
			tranInfoVo.setEvent_id(ftrand.getEvent_id());
			tranInfoVo.setTran_id(ftrand.getTran_id());
			tranInfoVo.setTran_date(CommonUtil.convertDateToStringWithTime(ftrand.getTran_date()));
			tranInfoVo.setPart_tran_id(ftrand.getPart_tran_id());
			tranInfoVo.setRemarks(ftrand.getRemarks());
			tranInfoVo.setStatus_flg(ftrand.getStatus_flg());
			tranInfoVo.setPayment_reference(ftrand.getPayment_reference());
			tranInfoVo.setFilter_idx(filter_idx);
			tranInfoVo.setTran_amt(ftrand.getPart_tran_amt());
			tranlist.add(tranInfoVo);
		}
		getTranInqVo.setMore_exists(Constants.NO);
		if (tranlist.size() == InquireConstants.MAX_RECORDS_FETCH){
			getTranInqVo.setMore_exists(Constants.YES);	
			getTranInqVo.setLast_index(tranlist.get(InquireConstants.MAX_RECORDS_FETCH-1).getFilter_idx());
		}
		getTranInqVo.setTran_list(tranlist);
	}
	private static void getWalletDetail(PortalSession portalSession, GetWalletDetailVO getWalletDetailVo) throws PortalException{
		log.debug("wallet util"+getWalletDetailVo.getInstn_id());
		WAMD wamd;
		if(!CommonUtil.isSet(getWalletDetailVo.getWallet_acct_id())) {
			if(!CommonUtil.isSet(getWalletDetailVo.getBank_acct_id())) {
				BAM bam = BAMUtil.fetchBankAcctId(portalSession, AATMAConstants.WALLET,
						getWalletDetailVo.getInstn_id());
				if(bam!=null) {
					getWalletDetailVo.setBank_acct_id(bam.getBank_acct_id()); 
					log.debug("bank account id"+getWalletDetailVo.getBank_acct_id());
				}else {
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
			}
			if(CommonUtil.isSet(getWalletDetailVo.getWallet_fmt_id())) {
		        wamd =fetchWalletAcctId(portalSession,getWalletDetailVo.getWallet_fmt_id(),getWalletDetailVo.getBank_acct_id());
				if(wamd!=null) {
					getWalletDetailVo.setWallet_acct_id(wamd.getWallet_acct_id());
					//double avail_bal = wamd.getEff_acct_bal().doubleValue(); 
					getWalletDetailVo.setAvail_bal(wamd.getEff_acct_bal());
				}else {
					// wallet fmt id invalid
					throw new PortalException(PortalException.INVALID_WALLET_FMT_ID);
				}
			}else {
				throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
			}
		}
		else {
			 wamd = fetchWAMRecord(portalSession,getWalletDetailVo.getWallet_acct_id());
			if(wamd!=null) {
				if(!wamd.getInstn_id().equals(getWalletDetailVo.getInstn_id())) {
					throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
				}
				if(wamd.getEff_acct_bal()!=null) {
					getWalletDetailVo.setAvail_bal(wamd.getEff_acct_bal());

				}else {
					getWalletDetailVo.setAvail_bal(CommonUtil.initAmount());
				}
			}else {
				throw new PortalException(PortalException.ACCOUNT_ID_INVALID);
			}
		}
		if(getWalletDetailVo.getAvail_bal().compareTo(CommonUtil.initAmount())<0) {
			getWalletDetailVo.setDr_cr_ind(Constants.DR_IND.toString());
		}
		else {
			getWalletDetailVo.setDr_cr_ind(Constants.CR_IND.toString());
		}
		getWalletDetailVo.setAcct_status(wamd.getAcct_status());
		getWalletDetailVo.setHold_bal(wamd.getHold_bal());
		getWalletDetailVo.setAdditional_dtl(wamd.getAdditional_dtl());
		getWalletDetailVo.setBank_acct_id(wamd.getBank_acct_id());
		getWalletDetailVo.setDormant_flg(wamd.getDormant_flg());
		getWalletDetailVo.setWallet_acct_id(wamd.getWallet_acct_id());
		getWalletDetailVo.setAcct_bal(wamd.getAcct_bal());
		

	}

	
	public static WAMD fetchWalletAcctId(PortalSession portalSession,String wallet_fmt_id, String bank_acct_id) {
		String hbmQuery = " from WAMD WHERE wallet_fmt_id = :wallet_fmt_id and bank_acct_id = :bank_acct_id";
		Query query = portalSession.getCoreSession().createQuery(hbmQuery)
				.setParameter("wallet_fmt_id",wallet_fmt_id)
				.setParameter("bank_acct_id", bank_acct_id);
		WAMD wam = (WAMD)query.uniqueResult();
		return wam;

	}
	public static wallet_account_master fetchWalletOnBankAcctId(PortalSession portalSession,
			String wallet_fmt_id, String bank_acct_id) {
		Criteria criteria = portalSession.getCoreSession().createCriteria(wallet_account_master.class);
        criteria.add(Restrictions.eq("bank_acct_id",bank_acct_id));
        criteria.add(Restrictions.eq("wallet_fmt_id",wallet_fmt_id));
        wallet_account_master rec= (wallet_account_master) criteria.uniqueResult();
		return rec;
	}

   public static WAMD fetchWAMRecord(PortalSession portalSession,String wallet_acct_id) {
	   String hbmQuery = " from WAMD WHERE wallet_acct_id = :wallet_acct_id";
		Query query = portalSession.getCoreSession().createQuery(hbmQuery)
				.setParameter("wallet_acct_id", wallet_acct_id);
		WAMD wam = (WAMD)query.uniqueResult();
		return wam;
   }
   public static Boolean validateEAccountId(PortalSession portalSession, String merchant_id, String e_account_id) throws PortalException {
	   BAM bam = BAMUtil.fetchBankAcctId(portalSession,AATMAConstants.WALLET,merchant_id);
		if(bam!=null) {
		if(WalletUtil.fetchWalletAcctId(portalSession,e_account_id,bam.getBank_acct_id())==null) {
			return true;
		}
		else {
			return false;
		}
		}else {
			log.debug("invalid bam record");
			return true;
		}
   }
   public static void validateAddUserWithWallet(PortalSession portalSession, CreateWalletUserDTO request) throws PortalException {
	   CommonUtil.validateMandatoryInput(request.getConsumer_id(), TypeConstants.USER_ID_LENGTH, PortalException.CONSUMER_ID_INVALID);
		request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, request, request.getMerchant_id()));
		try{
			UserUtil.getUserDetailsOnFMTID(portalSession, request.getMerchant_id(),request.getConsumer_id());
			throw new PortalException(PortalException.DUPLICATE_CONSUMER_ID);
		}catch(PortalException e) {
			if(e.getMessage().equals(PortalException.USER_ID_INVALID)) {
				log.debug("user id available to create");
			}else {
				throw e;
			}
		}
		CommonUtil.validateNonMandatoryInput(request.getFirst_name(), TypeConstants.NAME_MAX_LENGTH, PortalException.NAME_INVALID);
		if(CommonUtil.isSet(request.getMobile_no()) && !CommonUtil.validateMobile(request.getMobile_no())) {
			throw new PortalException(PortalException.MOBILENUMBER_INVALID);
		}
		if(CommonUtil.isSet(request.getEmail_id()) && !(CommonUtil.validateEmail(request.getEmail_id(), TypeConstants.EMAIL_LENGTH))){
			throw new PortalException(PortalException.EMAIL_INVALID);
		}
		if(!CommonUtil.isSet(request.getEmail_id()) && !CommonUtil.isSet(request.getMobile_no())) {
			throw new PortalException(PortalException.MOBILE_NO_OR_EMAIL_MANDATORY);
		}
		request.setSys_role(RMPUtil.fetchSysRoleFromUdfRole(portalSession, request.getRole()));
		if(!CommonUtil.isSet(request.getSys_role())) {
			throw new PortalException(PortalException.INVALID_ROLE);
		}
		if(CommonUtil.isSet(request.getBank_ifsc_code().trim())||CommonUtil.isSet(request.getAccount_no().trim())||CommonUtil.isSet(request.getBank_acct_name().trim())) {
			CommonUtil.validateMandatoryInput(request.getBank_acct_name(), TypeConstants.ACC_NAME_LENGTH, PortalException.INVALID_ACC_NAME);
			CommonUtil.validateMandatoryInput(request.getAccount_no(), TypeConstants.ACC_NO_LENGTH, PortalException.INVALID_ACC_NO);
			CommonUtil.validateMandatoryBankIfsc(portalSession, request.getBank_ifsc_code(),PortalException.INVALID_IFSC_CODE);
			CommonUtil.validateBankAcctNumber(request.getAccount_no());
			if(!CommonUtil.regexValidation(request.getBank_acct_name(),Constants.ATLEAST_ONE_ALPHA)) {
				throw new PortalException(PortalException.INVALID_ACC_NAME);
			}
		}
		if(CommonUtil.isSet(request.getPassword())) {
			Boolean pass_validated = false;
			try{
				String password_policy_key = PropertyImpl.fetchProperty(portalSession, Constants.PASSWORD_POLICY); 
				ArrayList<Reference_Data_Table> rdt_data = ConfigUtil.getReferenceData(portalSession,
						Constants.PASSWORD_POLICY, password_policy_key); 
				String[] policyDetails = CommonUtil.getPasswordPolicyDetails(rdt_data);
				if(policyDetails!=null && policyDetails.length==2){
					if(CommonUtil.regexValidationCaseSensitive(request.getPassword(), policyDetails[0])){
						log.debug("password valid");
						pass_validated =true;
					}else{
						log.debug("password invalid");
						throw new PortalException(PortalException.INVLID_PASSWORD);
					}
				}else{
					log.debug("No data setup");
				}
			}catch(PortalException e) {
				log.debug(LoggerUtil.getStackTrace(e));
				log.error("exception in fetching password policy from db");
			}catch(Exception e){
				log.error("exception in fetching password policy from db");
				log.debug(LoggerUtil.getStackTrace(e));
			}
			if(!pass_validated){
				if(CommonUtil.validatePassword(request.getPassword())==false){
					throw new PortalException(PortalException.INVLID_PASSWORD);
				}
			}
			try{
				byte byt[] = request.getPassword().getBytes();
	            MessageDigest mdigest;
				mdigest = MessageDigest.getInstance("SHA-1");
				for (int i = 0; i < 3; i++) {
		             byt = mdigest.digest(byt);
				}
		        String str = CommonUtil.bytesToHexString(byt);
				request.setPassword(str);
			}catch(Exception e ) {
				log.error(LoggerUtil.getStackTrace(e));
				throw new PortalException(PortalException.SYSTEM_ERROR);
			}
		}
     if(!CommonUtil.isSet(request.getAdd_wallet())) {
    	 request.setAdd_wallet(Constants.YES);
     }
	if(CommonUtil.isSet(request.getE_account_id())) {
		if(!validateEAccountId(portalSession,request.getMerchant_id(),request.getE_account_id())) {
			throw new PortalException(PortalException.WALLET_ALREADY_EXISTING);
			
		}
	}else {
			throw new PortalException(PortalException.E_ACCOUNT_ID_MANDATORY);
	}
   }
public static void addUserWithWallet(PortalSession portalSession, CreateWalletUserDTO request, AATMAUtil aatmaUtil) throws PortalException {
	CreateSingleUserForMerchDTO csufm= new CreateSingleUserForMerchDTO();
	csufm.setWallet_fmt_id_TBC(request.getE_account_id());
	csufm.setUser_id_TBC(request.getConsumer_id());
	csufm.setMerchantId_TBC(request.getMerchant_id());
	csufm.setEmail_TBC(request.getEmail_id());
	csufm.setMobileNo_TBC(request.getMobile_no());
	csufm.setRole_TBC(request.getRole());
	csufm.setUdf_role_TBC(request.getSys_role());
	csufm.setAddWallet_TBC(request.getAdd_wallet());
	csufm.setCashout_bank_ifsc_code_TBC(request.getBank_ifsc_code());
	csufm.setCashout_account_no_TBC(request.getAccount_no());
	csufm.setCashout_acct_name_TBC(request.getBank_acct_name());
	csufm.setPassword_TBC(request.getPassword());
	csufm.setName_TBC(request.getFirst_name());
	log.debug("creating user for data "+csufm.toString());
	aatmaUtil.createUserForMerch(portalSession, csufm);
	if(!csufm.getRespCode().equals(Constants.SUCCESS_CODE)) {
		request.setResp_code(csufm.getRespCode());	
		request.setResp_msg(csufm.getRespMsg());
	}
	
}


   public static ProcessAcctTxnVo debitWallet(PortalSession portalSession,String wallet_fmt_id,String wallet_acct_id,
		   String hold_id,String pay_ref,Double tran_amount,String instn_id,String remarks,String event_id
		   ,AATMAUtil aatmaUtil) throws PortalException{
	   return processWalletAct(portalSession, wallet_fmt_id, wallet_acct_id, hold_id, pay_ref, tran_amount, instn_id, 
				remarks,event_id, aatmaUtil, Constants.DR_IND);
   }

   public static ProcessAcctTxnVo creditWallet(PortalSession portalSession,String wallet_fmt_id,String wallet_acct_id,
		   String pay_ref,Double tran_amount,String instn_id,String remarks,String event_id,
		   AATMAUtil aatmaUtil) throws PortalException{
		return processWalletAct(portalSession, wallet_fmt_id, wallet_acct_id, null, pay_ref,
				tran_amount, instn_id, remarks,event_id, aatmaUtil, Constants.CR_IND);
   }
   public static ProcessAcctTxnVo processWalletAct(PortalSession portalSession,String wallet_fmt_id,
		   String wallet_acct_id,String hold_id,String pay_ref,Double tran_amount,String instn_id,String remarks,
		   String event_id,AATMAUtil aatmaUtil,Character txn_type)throws PortalException{
		ProcessAcctTxnVo processWalletTxn = new ProcessAcctTxnVo();
		processWalletTxn.setAcct_fmt_id(wallet_fmt_id);
		processWalletTxn.setAcct_id(wallet_acct_id);
		processWalletTxn.setHold_id(hold_id);
		processWalletTxn.setPayment_reference(pay_ref);
		processWalletTxn.setTran_amt(tran_amount);
		processWalletTxn.setTxn_type(txn_type);
		processWalletTxn.setAcct_type(AATMAConstants.WALLET.charAt(0));
		processWalletTxn.setInstn_id(instn_id);
		processWalletTxn.setRemarks(remarks);
		processWalletTxn.setEvent_id(event_id);
		aatmaUtil.processAcctTrxn(portalSession, processWalletTxn);
		return processWalletTxn;
   }
   public static ProcessAcctHoldDTO holdReleaseWalletBalance(PortalSession portalSession,String acct_fmt_id,
		BigDecimal hold_amt, String instn_id,String hold_reason,String hold_id,String txn_type,
		Character acct_type,AATMAUtil aatmaUtil) throws PortalException {
	ProcessAcctHoldDTO request = new ProcessAcctHoldDTO();
	request.setHold_amt(hold_amt.doubleValue());
	request.setHold_reason(hold_reason);
	request.setHold_id(hold_id);
	request.setAcct_fmt_id(acct_fmt_id);
	request.setInstn_id(instn_id);
	request.setTxn_type(txn_type);
	request.setAcct_type(acct_type);
	log.debug("holding or realeasing amt"+CommonUtil.createJsonStrFromObj(request));
	try{
		aatmaUtil.holdOrReleaseWalletBalance(portalSession, request);		
	}catch(PortalException e) {
		log.error(LoggerUtil.getStackTrace(e));
		throw new PortalException(PortalException.SYSTEM_ERROR);
	}
	return request;
	
   }
}

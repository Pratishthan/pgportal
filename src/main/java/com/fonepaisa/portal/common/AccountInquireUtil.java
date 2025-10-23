package com.fonepaisa.portal.common;

import java.util.ArrayList;
import java.util.List;


import org.hibernate.SQLQuery;
import org.hibernate.transform.ResultTransformer;
import org.hibernate.type.StandardBasicTypes;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.EXT_PAYMENT_INFO_FILE;
import com.fonepaisa.portal.dto.inquiry.AccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.InquireAccountTransfersDTO;
import com.fonepaisa.portal.dto.inquiry.TransferDTO;
import com.fonepaisa.portal.exception.PortalException;

public class AccountInquireUtil {
	static int MAX_REC = CommonUtil.getNumberOfRecord();
 public static void inquirePayout(PortalSession portalSession,InquireAccountTransfersDTO request) throws PortalException{
	 String aggregator_id = null;
	 String[] event_ids = PropertyImpl.getIgnoreEvents(portalSession, AATMAConstants.WALLET_EVENTS);
		if(!PropertyImpl.isOperations(portalSession, request.getInstn_id())){
			if(CommonUtil.isSet(request.getInstn_id())){
				aggregator_id = request.getInstn_id();
			}
			if(CommonUtil.isSet(request.getId())){
				aggregator_id = request.getId();
			}
		}else{
			//Setting aggregator id for operation
				aggregator_id = request.getAggregator_id();
		}
	 String query_string = " Select temp_table.*, temp_table.temp1_name as name ,"
	 		+ " temp_table.temp1_fp_ref as fp_ref,"
	 		+ " temp_table.temp1_bank_utr as bank_utr,"
	 		+ " temp_table.temp_payout_status as payout_status from "
	 		+ " (SELECT  EPIF.*  ,MEMT.name as temp1_name, "
	 		+ " temp.bpi_list as temp1_fp_ref, "
	 		+ " temp.bank_ref_list as temp1_bank_utr, "
	 		+ " (CASE WHEN nvl(mpt.block_payout_flg,' ') ='Y' AND nvl(temp.bpi_status,' ')!='G' THEN 'B' ELSE temp.bpi_status end) AS  temp_payout_status"
	 		+ " FROM EPIF,MEMT,MPT,  "
	 		+ " ( select "
	 		+ " listagg(bpi.bank_urn,',') within group(order by bpi.created_at,bpi.bank_urn) as bpi_list, "
	 		+ " listagg(bpi.bank_reference,',') within group(order by bpi.created_at,bpi.bank_reference) as bank_ref_list "
	 		+ " ,bpi.merchant_payout_reference as utr,max(bpi.status_flg) AS bpi_status "
	 		+ " from BPI where bpi.event_id not in (:event_ids) "
	 		+ "	group by  bpi.merchant_payout_reference) as temp"
	 		+ " where  EPIF.INSTN_ID=MEMT.MERCHANT_ID AND MEMT.MERCHANT_ID=MPT.merchant_id "
	 		+ " and temp.utr = EPIF.urn ";
	 if(CommonUtil.isSet(request.getUrn())){
		 query_string += " and EPIF.URN =:urn";
	 }
	 if(CommonUtil.isSet(aggregator_id)){
		 query_string += " AND (MEMT.MERCHANT_AGGREGATOR =:aggregator_id or MEMT.MERCHANT_ID =:aggregator_id)";
	 }
	 if(request.getMerchant_id_list() != null && request.getMerchant_id_list().size() > 0 ){
		 query_string += " AND MEMT.MERCHANT_ID IN (:merchant_id_list)";
	 }
	 if(CommonUtil.isSet(request.getPayout_start_date())){
		 query_string += " AND EPIF.PAYOUT_FOR_DATE >= TO_DATE(:payout_for_from_date,'YYYY-MM-DD HH24:MI:SS')";
	 }
	 if(CommonUtil.isSet(request.getPayout_end_date())){
		 query_string += " AND EPIF.PAYOUT_FOR_DATE <= TO_DATE(:payout_for_to_date,'YYYY-MM-DD HH24:MI:SS')";
	 }
	 query_string+=" and EPIF.event_id not in(:event_ids) ";
	if (CommonUtil.isSet(request.getLast_index())){
		query_string+=" and EPIF.URN < :last_index ";
	}
	query_string+=" order by EPIF.URN desc) as temp_table";
	query_string += " where ROWNUM <= :number_of_record";
	 final boolean flag = CommonUtil.isSet(request.getSign());
	 SQLQuery query = (SQLQuery) portalSession.getCoreSession().createSQLQuery(query_string)
			 .addEntity("EPIF", EXT_PAYMENT_INFO_FILE.class)
			 .addScalar("name",StandardBasicTypes.STRING)
			 .addScalar("fp_ref",StandardBasicTypes.STRING)
			 .addScalar("bank_utr",StandardBasicTypes.STRING)
			 .addScalar("payout_status",StandardBasicTypes.CHARACTER)
			.setResultTransformer(new ResultTransformer(){
					private static final long serialVersionUID = 1L;
					@Override
					public Object transformTuple(Object[] tuple,String[] aliases){
						EXT_PAYMENT_INFO_FILE epif = (EXT_PAYMENT_INFO_FILE)tuple[0];
						String fp_ref = (String)tuple[2];
						String bank_utr = (String)tuple[3];
						Character payout_status = (Character)tuple[4];
						String merchant_name = CommonUtil.getMerchant_Name(epif.getInstn_id());
						if(flag){
							TransferDTO transferDTO = new TransferDTO();							
							transferDTO.setMerchant_id(epif.getInstn_id());
							transferDTO.setUtr_no(fp_ref);
							transferDTO.setPayout_amt(epif.getAmt().toString());
							transferDTO.setPayout_amt_dr_cr_ind(epif.getDr_cr_ind());
							transferDTO.setAdjustment_amt(epif.getAdj_amt());
							transferDTO.setAdjustment_amt_dr_cr_ind(epif.getAdj_amt_dr_cr_ind());
							transferDTO.setPayout_date(CommonUtil.convertDateToStringWithTime(epif.getH2h_generation_ts()));
							transferDTO.setSettlement_date(CommonUtil.convertDateToStringWithTime(epif.getPayout_for_date()));
							transferDTO.setMerchant_name(merchant_name);
							return transferDTO;
						}else{
							AccountTransfersDTO accountTransfersDTO = new AccountTransfersDTO();
							accountTransfersDTO.setUrn(epif.getUrn());
							accountTransfersDTO.setTran_amt(epif.getAmt());
							accountTransfersDTO.setEvent_id(epif.getEvent_id());
							accountTransfersDTO.setCr_dr_ind(epif.getDr_cr_ind());
							accountTransfersDTO.setMerchant_id(epif.getInstn_id());
							accountTransfersDTO.setOpening_bal(epif.getOpening_bal());
							accountTransfersDTO.setClosing_bal(epif.getClosing_bal());
							accountTransfersDTO.setPayment_reference(epif.getPayment_reference());
							accountTransfersDTO.setBank_acct_id(epif.getBank_acct_id());
							accountTransfersDTO.setBeneficiary_name(epif.getBeneficiary_name());
							accountTransfersDTO.setBen_bank_account_num(epif.getBen_bank_account_num());
							accountTransfersDTO.setOpening_bal_dr_cr_ind(epif.getOpening_bal_dr_cr_ind());
							accountTransfersDTO.setClosing_bal_dr_cr_ind(epif.getClosing_bal_dr_cr_ind());
							accountTransfersDTO.setCreated_at(CommonUtil.convertDateToStringWithTime(epif.getCreated_at()));
							accountTransfersDTO.setRemarks(epif.getRemarks());
							accountTransfersDTO.setStatus_flg(epif.getStatus_flg());
							accountTransfersDTO.setPayout_for_date(CommonUtil.convertDateToStringWithTime(epif.getPayout_for_date()));
							accountTransfersDTO.setTran_date(CommonUtil.convertDateToStringWithTime(epif.getH2h_generation_ts()));
							accountTransfersDTO.setMerchant_name(merchant_name);
							accountTransfersDTO.setFp_ref(fp_ref);
							accountTransfersDTO.setBank_utr(bank_utr);
							if(epif.getAdj_amt()!=null){
								accountTransfersDTO.setAdj_amount(epif.getAdj_amt());
							}
							accountTransfersDTO.setAdj_amount_dr_cr_ind(epif.getAdj_amt_dr_cr_ind());
							accountTransfersDTO.setPayout_status(payout_status);
							return accountTransfersDTO;
						}
					}
					@Override
					public List transformList(List collection){
						return collection;
					}
				});
	 query.setParameterList("event_ids", event_ids);
	 if(CommonUtil.isSet(request.getUrn())){
		 query.setParameter("urn", request.getUrn());
	 }
	 if(CommonUtil.isSet(aggregator_id)){
		 query.setParameter("aggregator_id", aggregator_id);
	 }
	 if(request.getMerchant_id_list() != null && request.getMerchant_id_list().size() > 0 ){
		 query.setParameterList("merchant_id_list", request.getMerchant_id_list());
	 }
	 if(CommonUtil.isSet(request.getPayout_start_date())){
		 query.setParameter("payout_for_from_date", request.getPayout_start_date()+AATMAConstants.DATE_00_00_00);
	 }
	 if(CommonUtil.isSet(request.getPayout_end_date())){
		 query.setParameter("payout_for_to_date", request.getPayout_end_date()+AATMAConstants.DATE_23_59_59);
	 }
	 if (CommonUtil.isSet(request.getLast_index())){
			 query.setParameter("last_index", request.getLast_index());
	  }
	 query.setParameter("number_of_record", MAX_REC);
	 ArrayList<? extends Object> payout_list = (ArrayList<? extends Object>)query.list();
	 if(payout_list.size() == MAX_REC){
		 request.setMore_exists(Constants.YES);
		 if(flag){
			 request.setLast_index(((TransferDTO)payout_list.get(0)).getUtr_no());
		 }else{
			 request.setLast_index(((AccountTransfersDTO)payout_list.get(0)).getUrn());
		 }
	 }
	 request.setTransaction_list(payout_list);
 }
 public static String getBankPayoutStatus(PortalSession portalSession, String utr_number) {
	if(CommonUtil.isSet(utr_number)){
		SQLQuery query = (SQLQuery) portalSession.getCoreSession()
				.createSQLQuery("select status_flg from bpi where urn =:urn");
		query.setParameter("urn", utr_number);
		query.addScalar("status_flg",StandardBasicTypes.STRING);
		return (String) query.setReadOnly(true).uniqueResult();
	}
	return null;
 }

}
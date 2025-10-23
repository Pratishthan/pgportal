
package com.fonepaisa.portal.common;

import org.apache.log4j.Logger;
import org.hibernate.Query;

import com.fonepaisa.portal.db.core.PG_BIN_CACHE_SYN;
import com.fonepaisa.portal.dto.common.BinDetailDTO;

public class BinUtil {
	static Logger log = Logger.getLogger(BinUtil.class);
	public static BinDetailDTO fetch_bin_detail(PortalSession portalsession,BinDetailDTO binDetailDTO,String payment_reference){
		try{
			Query query = portalsession.getCoreSession().createQuery("from PG_BIN_CACHE_SYN where bin =:bin_id");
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
				query = portalsession.getCoreSession().createSQLQuery("select additional_dtl_3 from"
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
}

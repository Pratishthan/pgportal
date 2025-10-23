package com.fonepaisa.portal.common.invoice;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.ConfigUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.dto.RefCodeDTO;

public class RefTypeUtil {
	static Logger log = Logger.getLogger(RefTypeUtil.class.getName());
	public static ArrayList<RefCodeDTO> stateCode(PortalSession portalSession) {
		ArrayList<RefCodeDTO> refcode= new ArrayList<RefCodeDTO>();
		String country_code="IND";
		ArrayList<Reference_Data_Table> referenceDataList = ConfigUtil.getReferenceData(portalSession,country_code+Constants.STATE_CODE, null);
		if(referenceDataList!=null && !referenceDataList.isEmpty()) {
		  JSONObject json = CommonUtil.clobToJson(referenceDataList.get(0).getReference_value());
		  Set s=json.keySet();
		  Iterator<?> itr = s.iterator();
		  while (itr.hasNext()){
			  String k = itr.next().toString();
			  RefCodeDTO ref=new RefCodeDTO();
			  ref.setCode(k);
			  ref.setName((String) json.get(k));
			  refcode.add(ref);
		  }
		}
		log.info("return refcode"+refcode);
	 return refcode;
		
	}

}

package com.fonepaisa.portal.impl.process;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.entity.EDT;
import com.fonepaisa.portal.common.FileMaintenanceConstants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.FeeMasterDetailsMaintainanceDTO;
import com.fonepaisa.portal.dto.process.FetchNotifTemplateDetailsDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.FileMaintenanceImpl;
import com.fonepaisa.portal.interfaces.FileMaintenanceInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class FetchNotificationTemplateDetailsImpl extends FileMaintenanceImpl implements FileMaintenanceInterface {
	private static final Logger log = Logger.getLogger(FetchNotificationTemplateDetailsImpl.class);

	@Override
	public String getType() {
		// TODO Auto-generated method stub
		return FileMaintenanceConstants.NOTIF_TEMPLATE_DETAILS;
	}

	@Override
	public void validateForModify(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void validateForAdd(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		FetchNotifTemplateDetailsDTO request = (FetchNotifTemplateDetailsDTO)ioMsg;
	    if(request.getMerch_id() == null || request.getMerch_id().trim().isEmpty()){
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
	    }
	    if(request.getNotif_data() == null || request.getNotif_data().trim().isEmpty()){
			throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
	    }
	}

	@Override
	public void validateForFetch(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		FetchNotifTemplateDetailsDTO request = (FetchNotifTemplateDetailsDTO)ioMsg;
		if(request.getMerch_id() == null || request.getMerch_id().trim().isEmpty()){
				throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		} 
	}

	
	@Override
	public void add(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		FetchNotifTemplateDetailsDTO request = (FetchNotifTemplateDetailsDTO)ioMsg;
		EDT edtObj= new EDT();
		edtObj.setEntity_id(request.getMerch_id());
		edtObj.setEntity_type("Notif");
		edtObj.setData(request.getNotif_data());
		try{
			log.info("about to save");
			portalSession.getCoreSession().save(edtObj);
			log.info("data saved");
		 }catch(Exception e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void modify(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
	
	}

	@Override
	public void fetch(PortalSession portalSession, FileMaintenanceDTO ioMsg) throws PortalException {
		log.info("Fetching Merchant's Notification Template Master Data");
		FetchNotifTemplateDetailsDTO request = (FetchNotifTemplateDetailsDTO)ioMsg;
		List<EDT> resultList = fetchNotifTemplate(portalSession,request.getMerch_id());
	    if(resultList.size() == 0){
	    	log.info("No Results Fetched");
			throw new PortalException(PortalException.NO_ENTRIES_FOUND);
	    }else{
	    request.setNotif_data(resultList.get(0).getData());  
	    request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
	    request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
	    }
			
	}

	public static List<EDT> fetchNotifTemplate(PortalSession portalSession,String merch_id){
		Query query1 = portalSession.getCoreSession().createQuery("from EDT where ENTITY_ID = :instn_id")
    			.setParameter("instn_id", merch_id);
      	List<EDT> edtList= query1.list();
    	return  edtList;
	} 
	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession)
			throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merch_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("ser_no");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(FetchNotifTemplateDetailsDTO.class);
		return processMetaVO;
	}
	

}

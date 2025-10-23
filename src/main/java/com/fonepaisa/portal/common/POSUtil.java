package com.fonepaisa.portal.common;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.SQLQuery;
import org.hibernate.transform.ResultTransformer;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.db.core.CDMT;
import com.fonepaisa.portal.db.core.POS;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.common.CDMT_POS;
import com.fonepaisa.portal.dto.common.POSDTO;
import com.fonepaisa.portal.dto.process.ProcessPosDTO;
import com.fonepaisa.portal.exception.PortalException;
@Transactional
@Component
public class POSUtil {
	static Logger log = Logger.getLogger(POSUtil.class);
	@SuppressWarnings("unchecked")
	public static ArrayList<CDMT_POS> inquirePosDevice(PortalSession portalSession,String dev_owner_instn_id,
			String store_id, String device_id, String device_serial_number, String tid_number,String tid_sim_provider,
			String tid_sim_number, String tid_mobile_number,String pos_provider) {
		String query_string = null;
		query_string = "select {pos.*},{cdmt.*} from POS_DEVICE_TABLE {pos} INNER JOIN DEVICE_MANAGEMENT_TABLE {cdmt} "
				+ " on pos.dev_id = cdmt.dev_id and pos.dev_owner_instn_id = cdmt.dev_owner_instn_id"
				+ "  where 1 = 1 ";
		if(CommonUtil.isSet(dev_owner_instn_id)) {
			query_string += " and pos.dev_owner_instn_id =:dev_owner_instn_id ";
		}
		if (CommonUtil.isSet(store_id)) {
			query_string += " and cdmt.store_id =:store_id ";
		}
		if (CommonUtil.isSet(device_id)) {
			query_string += " and pos.dev_id =:device_id ";
		}
		if (CommonUtil.isSet(device_serial_number)) {
			query_string += " and pos.device_serial_number =:device_serial_number ";
		}
		if (CommonUtil.isSet(tid_number)) {
			query_string += " and pos.tid_number =:tid_number ";
		}
		if (CommonUtil.isSet(tid_sim_number)) {
			query_string += " and pos.tid_sim_number =:tid_sim_number ";
		}
		if (CommonUtil.isSet(tid_mobile_number)) {
			query_string += " and pos.tid_mobile_number =:tid_mobile_number ";
		}
		if(CommonUtil.isSet(tid_sim_provider)){
			query_string += " and pos.tid_sim_provider =:tid_sim_provider ";
		}
		if(CommonUtil.isSet(pos_provider)){
			query_string += " and pos.pos_provider =:pos_provider ";
		}
		//query_string += " order by cdmt.store_id asc";
		//TO DO isSet() from common util
		// order by :- for the record
		SQLQuery query =  (SQLQuery) portalSession.getCoreSession()
				.createSQLQuery(query_string)
				.addEntity("pos", POS.class)
				.addEntity("cdmt", CDMT.class)
				.setResultTransformer(new ResultTransformer(){
					private static final long serialVersionUID = 1L;
					@Override
					public Object transformTuple(Object[] tuple,String[] aliases){
						return new CDMT_POS((POS) tuple[0],(CDMT) tuple[1]);
					}
					@Override
					public List transformList(List collection){
						return collection;
					}
				});
		if (CommonUtil.isSet(dev_owner_instn_id)) {
			query.setParameter("dev_owner_instn_id", dev_owner_instn_id);
		}
		if (CommonUtil.isSet(store_id)) {
			query.setParameter("store_id", store_id);
		}
		if (CommonUtil.isSet(device_id)) {
			query.setParameter("device_id", device_id);
		}
		if (CommonUtil.isSet(device_serial_number)) {
			query.setParameter("device_serial_number", device_serial_number);
		}
		if (CommonUtil.isSet(tid_number)) {
			query.setParameter("tid_number", tid_number);
		}
		if (CommonUtil.isSet(tid_sim_number)) {
			query.setParameter("tid_sim_number", tid_sim_number);
		}
		if (CommonUtil.isSet(tid_mobile_number)) {
			query.setParameter("tid_mobile_number", tid_mobile_number);
		}
		if(CommonUtil.isSet(tid_sim_provider)){
			query.setParameter("tid_sim_provider", tid_sim_provider);
		}
		if(CommonUtil.isSet(pos_provider)){
			query.setParameter("pos_provider", pos_provider);
		}
		return (ArrayList<CDMT_POS>)query.list();
	}
	public static Boolean canProcessPOS(PortalSession portalSession,String dev_id,String tid_number,String pos_provider,String tid_sim_number,String tid_mobile_number,String device_serial_number,String dev_instn_id,Character operation){
		
		
		String query_string = "select count(1) as total from POS where "
		 +" (tid_sim_number =:tid_sim_number or tid_mobile_number =:tid_mobile_number"
		 +" or (device_serial_number =:device_serial_number and pos_provider =:pos_provider) "
		 +" or (pos_provider =:pos_provider and tid_number =:tid_number))";
	
		if(operation == Constants.MODIFY){
			query_string += " and concat(dev_owner_instn_id,dev_id) !=:dev_owner_instn_id_dev_id";
		}
		SQLQuery query =  (SQLQuery) portalSession.getCoreSession()
				.createSQLQuery(query_string);
		
		query.setParameter("tid_sim_number", tid_sim_number);
		query.setParameter("tid_mobile_number", tid_mobile_number);
		query.setParameter("device_serial_number", device_serial_number);
		query.setParameter("pos_provider", pos_provider);
		query.setParameter("tid_number", tid_number);
		query.addScalar("total",StandardBasicTypes.INTEGER);
		if(operation == Constants.MODIFY){
			query.setParameter("dev_owner_instn_id_dev_id", dev_instn_id+dev_id);
		}
		Integer count = (Integer) query.uniqueResult();
		if(count == 0){
			return true;
		}
		return false;
	}
	public static POSDTO convertInTonquirePOSDTO(CDMT_POS device_table) {
		POSDTO pos_information = new POSDTO(); 
		POS pos_device_table = device_table.getPOS_device_table();
		CDMT device_mgmt_table = device_table.getDevice_mgmt_table();

		pos_information.setDisable_flag(device_mgmt_table.getDev_disable_flg());
		pos_information.setPos_instn_id(device_mgmt_table.getDev_owner_instn_id());
		pos_information.setPos_id(device_mgmt_table.getDev_id());
		pos_information.setStore_id(device_mgmt_table.getStore_id());
		pos_information.setDevice_type(device_mgmt_table.getDev_type());

		pos_information.setAddnl_info(pos_device_table.getAddnl_info());
		pos_information.setPos_serial_number(pos_device_table.getDevice_serial_number());
		pos_information.setInternational_card_allowed(pos_device_table.getInternational_card_allowed());
		pos_information.setMobile_number(pos_device_table.getTid_mobile_number());
		pos_information.setPos_provider(pos_device_table.getPos_provider());
		pos_information.setSim_number(pos_device_table.getTid_sim_number());
		pos_information.setSim_provider(pos_device_table.getTid_sim_provider());
		pos_information.setTerminal_id_number(pos_device_table.getTid_number());
		pos_information.setTid_type(pos_device_table.getTid_type());
		return pos_information;
	}
	private static void insertOrUpdate(PortalSession portalSession, CDMT device_mgmt_table, POS pos_device_table, Character insert_or_update) throws PortalException  {
		log.info("Insert or update : "+insert_or_update);
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,device_mgmt_table,insert_or_update);
		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY,  pos_device_table, insert_or_update);
		log.info("Process pos device information"+pos_device_table);
	}
	public static void processPos(PortalSession portalSession,FileMaintenanceDTO ioMsg, Character operation,CDMT_POS cdmt_pos) throws PortalException{
		ProcessPosDTO request = (ProcessPosDTO)ioMsg;
		if(!POSUtil.canProcessPOS(portalSession, request.getPos_id(), request.getTerminal_id_number(), request.getPos_provider(), request.getSim_number(), request.getMobile_number(), request.getPos_serial_number(),request.getPos_instn_id(),operation)){
			throw new PortalException(PortalException.DUPLICATE_DEVICE_INFO);
		}
		POS pos_device_table = null;
		CDMT device_mgmt_table = null;
		Date date = DBUtil.getSystemDate(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY);
		
		if(operation.equals(Constants.INSERT)){
			pos_device_table = new POS();
			device_mgmt_table = new CDMT();
			Integer sequence_number = DBUtil.getSequenceNum(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, AATMAConstants.POS_DEVICE_SEQUENCE);
			pos_device_table.setDev_id(Constants.POS_DEVICE_TYPE+sequence_number.toString());
			pos_device_table.setDev_owner_instn_id(request.getPos_instn_id());
			pos_device_table.setMod_count(Constants.MOD_START_COUNT);
			pos_device_table.setCreated_at(date);
			pos_device_table.setCreated_by(CommonUtil.getCurrentUser(request));
			
			device_mgmt_table.setDev_type(Constants.POS_DEVICE_TYPE);
			device_mgmt_table.setDev_id(Constants.POS_DEVICE_TYPE+sequence_number.toString());
			device_mgmt_table.setDev_owner_instn_id(request.getPos_instn_id());
			device_mgmt_table.setMod_count(Constants.MOD_START_COUNT);
			device_mgmt_table.setCreated_at(date);
			device_mgmt_table.setCreated_by(CommonUtil.getCurrentUser(request));
			request.setPos_id(pos_device_table.getDev_id());
		}
		if(operation.equals(Constants.MODIFY)){
			pos_device_table = cdmt_pos.getPOS_device_table();
			device_mgmt_table = cdmt_pos.getDevice_mgmt_table() ;
			pos_device_table.setDev_id(request.getPos_id());
			pos_device_table.setMod_count(pos_device_table.getMod_count()+1);	
			pos_device_table.setLast_edited_at(date);
			device_mgmt_table.setDev_type(Constants.POS_DEVICE_TYPE);
			pos_device_table.setLast_edited_by(CommonUtil.getCurrentUser(request));
			device_mgmt_table.setMod_count(device_mgmt_table.getMod_count()+1);
			device_mgmt_table.setLast_edited_at(date);
			device_mgmt_table.setLast_edited_by(CommonUtil.getCurrentUser(request));
			request.setPos_id(pos_device_table.getDev_id());
		}
		
		pos_device_table.setPos_provider(request.getPos_provider());
		pos_device_table.setTid_type(request.getTid_type());
		pos_device_table.setDevice_serial_number(request.getPos_serial_number());
		pos_device_table.setTid_number(request.getTerminal_id_number());
		pos_device_table.setInternational_card_allowed(request.getInternational_card_allowed());
		pos_device_table.setTid_sim_provider(request.getSim_provider());
		pos_device_table.setTid_sim_number(request.getSim_number());
		pos_device_table.setTid_mobile_number(request.getMobile_number());
		pos_device_table.setAddnl_info(request.getAddnl_info());
		pos_device_table.setCreated_by(CommonUtil.getCurrentUser(request));

		device_mgmt_table.setStore_id(request.getStore_id());
		device_mgmt_table.setDev_type(Constants.POS_DEVICE_TYPE);
		device_mgmt_table.setDev_disable_flg(request.getDisable_flag());

		insertOrUpdate(portalSession,device_mgmt_table,pos_device_table,operation);
	}
	
}

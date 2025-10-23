package com.fonepaisa.portal.impl.batch;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.simple.parser.ParseException;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.json.JSONObject;
import org.json.simple.JSONArray;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.CreateMerchantDTO;
import com.fonepaisa.fpportal.dto.UpsertFormDTO;
import com.fonepaisa.fpportal.entity.Mof;
import com.fonepaisa.fpportal.handler.CreateMerchantHandler;
import com.fonepaisa.fpportal.handler.UpsertFormHandler;
import com.fonepaisa.portal.aatma.common.AATMAUtil;
import com.fonepaisa.portal.auth.AuthUtil;
import com.fonepaisa.portal.common.ActionConstants;
import com.fonepaisa.portal.common.BatchConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.common.UploadUtil;
import com.fonepaisa.portal.db.core.CCD;
import com.fonepaisa.portal.dto.BatchProcessDTO;
import com.fonepaisa.portal.dto.BatchProcessRecordDTO;
import com.fonepaisa.portal.dto.inquiry.MerchantChargesList;
import com.fonepaisa.portal.dto.inquiry.MerchantChargesMasterDTO;
import com.fonepaisa.portal.dto.process.ChargesBulkEditDTO;
import com.fonepaisa.portal.dto.process.MerchantCreationDTO;
import com.fonepaisa.portal.dto.process.MerchantData;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.BaseBatchProcessImpl;
import com.fonepaisa.portal.interfaces.BatchProcessRequestInterface;
import com.fonepaisa.portal.vo.BatchProcessMetaVO;


@Component
public class ChargesBulkEditImp extends BaseBatchProcessImpl implements BatchProcessRequestInterface{
	@Autowired
	AATMAUtil aatmaUtil;
	@Autowired
	UautDAO uautDAO;
	@Autowired
	UpsertFormHandler upsertFormHandler;
	@Autowired
	CreateMerchantHandler createMerchantHandler;

	private static Logger log = Logger.getLogger(ChargesBulkEditImp.class);


	@Override
	public String getType() {
		return BatchConstants.CHARGES_BULK_EDIT;
	}

	@Override
	public String getHash(PortalSession portalSession, BatchProcessDTO BatchProcessDTO) throws PortalException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void validateRequestForAdd(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);


	}

	@Override
	public void validateRequestForModify(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {

		ChargesBulkEditDTO request=(ChargesBulkEditDTO)ioMsg;
		log.info("Validate Request for Modify:editBulkCharges");
		if(CommonUtil.isSet(request.getSign())==false){
			CommonUtil.validateMandatoryInput(request.getInstn_id(), TypeConstants.INSTITUTION_LENGTH, PortalException.INSTITUTION_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getUser_id(), TypeConstants.USER_ID_LENGTH , PortalException.USER_ID_INVALID);
			CommonUtil.validateMandatoryInput(request.getFmt_user_id(),TypeConstants.USER_ID_LENGTH,PortalException.FMT_ID_MANDATORY);
			CommonUtil.validateMandatoryInput(request.getToken(),TypeConstants.TOKEN_LENGTH,PortalException.TOKEN_LENGTH_INVALID);
			CommonUtil.validateNonMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);
			if(CommonUtil.isSet(request.getId())==false){
				request.setId(request.getInstn_id());
			}
			if(CommonUtil.isSet(request.getMerchant_id())==false){
				request.setMerchant_id(request.getInstn_id());
			}
		}else{
			CommonUtil.validateMandatoryInput(request.getId(), TypeConstants.INSTITUTION_LENGTH, PortalException.INVALID_PROG_ID);
			CommonUtil.validateMandatoryInput(request.getRequest_id(), TypeConstants.BATCH_ID_LENGTH,PortalException.REQEST_ID_INVALID);

			if(CommonUtil.isSet(request.getMerchant_id())){
				if( ! CommonUtil.validateInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH )){
					throw new PortalException(PortalException.INVALID_MERCHANT_ID);
				}
			}

			if(!request.getId().equals(request.getMerchant_id())){
				log.info("Authorization of Institution");
				if (AuthUtil.doesInstnPermissionExist(portalSession,request.getId(),request.getMerchant_id())){
					throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
				}
			}
		}

		if (CommonUtil.isSet(request.getRequest_id())==false){
			if(request.getSign() == null || request.getSign().trim().isEmpty()){
				Calendar cal = Calendar.getInstance();
				request.setRequest_id(cal.get(Calendar.YEAR)+cal.get(Calendar.MONTH)+cal.get(Calendar.DATE)+cal.get(Calendar.HOUR)+CommonUtil.generateRandomString(4));
			}
		}

		CommonUtil.validateMandatoryInput(request.getMerchant_id(),TypeConstants.INSTITUTION_LENGTH,PortalException.INSTITUTION_ID_INVALID);
		log.info("Validate Request for Modify completed");
		return;


	}

	@Override
	public void validateRequestForProcess(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);


	}

	@Override
	public void validateRequestForExecute(PortalSession portalSession, BatchProcessDTO ioMsg) throws PortalException {
		throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);


	}

	@Override
	public void preAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void postAddRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void preModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void postModifyRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void preProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void postProcessRequest(PortalSession portalSession, BatchProcessDTO batchIOMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void setResultSetFromArrayToMsg(HttpServletRequest request, PortalSession portalSession, BatchProcessDTO ioMsg, JSONArray requestsArray)
			throws PortalException {
		ChargesBulkEditDTO reqMsg=(ChargesBulkEditDTO)ioMsg;
		log.debug("fetch result upload request");
		ArrayList<MerchantChargesList> requests = (ArrayList<MerchantChargesList>) CommonUtil.generateArrayListFromJsonArray(requestsArray, MerchantChargesList.class, portalSession);
		HashMap<String, ArrayList<MerchantChargesList>> requestDataMap= new HashMap<String, ArrayList<MerchantChargesList>>();	
		for(int i=0;i<requests.size();i++){
			String event= requests.get(i).getEvent().trim();
			String product = requests.get(i).getProduct().trim(); 
			String code= requests.get(i).getCode();
			if(requestDataMap.containsKey(code)){
				ArrayList<MerchantChargesList>  tmp = requestDataMap.get(code);
				tmp.add(requests.get(i));
				requestDataMap.put(code,tmp);
			}else{
				ArrayList<MerchantChargesList>  tmp = new ArrayList<MerchantChargesList>();
				if(CommonUtil.isSet(code) && CommonUtil.isSet(product) && CommonUtil.isSet(event) )	{
					if(checkValidEventAndProduct(requests.get(i).getEvent(),requests.get(i).getProduct())  ){
						if(MerchantUtil.isExistingChargeCode(portalSession, code)){
							//check here if it is valid charge code or not
							tmp.add(requests.get(i));
							requestDataMap.put(code,tmp);
						}else{
							throw new PortalException(PortalException.INVALID_CHARGE_CODE);
						}
					}else{
						throw new PortalException(PortalException.INVALID_CHARGE_PRODUCT_EVENT);
					}
				}else{
					log.info("Not added");
					throw new PortalException(PortalException.CHARGES_KEY_EMPTY);
				} 
			}


		}  
		ArrayList<MerchantChargesMasterDTO> tmpData= new ArrayList<MerchantChargesMasterDTO>(); 
		for(Map.Entry<String,ArrayList<MerchantChargesList>> mp :requestDataMap.entrySet()){
			log.info("key:"+mp.getKey());
			log.info("value"+mp.getValue());
			MerchantChargesMasterDTO merchMasterObj = new MerchantChargesMasterDTO();

			merchMasterObj.setRequests(mp.getValue());
			tmpData.add(merchMasterObj);
		}
		reqMsg.setRequests(tmpData); 
		return;
	}

	private boolean checkValidEventAndProduct(String event, String product) {
		ArrayList<String> setOfEvents= getAllEvents();
		ArrayList<String> setofProducts = getAllProducts();

		if(!setOfEvents.contains(event) || !setofProducts.contains(product)){
			return false;
		}else{
			return true;
		}


	}

	@Override
	public void validateRecordForAdd(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void addRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void validateRecordForModify(PortalSession portalSession, BatchProcessRecordDTO ioMsg)
			throws PortalException {



		ChargesBulkEditDTO request=(ChargesBulkEditDTO) portalSession.getMesgData();
		MerchantChargesMasterDTO rec= (MerchantChargesMasterDTO) ioMsg;
		//log.info("merch_id:"+rec.getMerch_id());
		log.info("data:"+rec.getRequests().toString());
		int flag=0;
		for(int i=0;i<rec.getRequests().size();i++){

			try{
				log.info(i+1+"th data:"+rec.getRequests().get(i));
				String fund_source_name= rec.getRequests().get(i).getFund_source_name().trim();
				String start_date= rec.getRequests().get(i).getStart_date().trim();
				String end_date= rec.getRequests().get(i).getEnd_date().trim();
				String product= rec.getRequests().get(i).getProduct().trim();
				String event= rec.getRequests().get(i).getEvent().trim();
				String calc_type= rec.getRequests().get(i).getCalculation_type().trim();
				String calc_src= rec.getRequests().get(i).getCalc_src().trim();

				Double per_val=rec.getRequests().get(i).getPercentage_value();
				Double fix_val= rec.getRequests().get(i).getFix_value();
				Double range_stat_val= rec.getRequests().get(i).getRange_start_value();
				Double range_end_val = rec.getRequests().get(i).getRange_end_value();
				String next_calc_src = null,next_event=null,next_product=null;
				Double next_range_start_value = null;
				if(i < rec.getRequests().size()-1){
					next_calc_src= rec.getRequests().get(i+1).getCalc_src();
					next_range_start_value= rec.getRequests().get(i+1).getRange_start_value();
					next_event= rec.getRequests().get(i+1).getEvent();
					next_product= rec.getRequests().get(i+1).getProduct();
				}	 

				if(calc_src.equals("AA"))
					flag=1;

				if(range_stat_val  instanceof Double){
					log.info("range start is double");
				}else{
					throw new PortalException(PortalException.INVALID_RANGE_START_VALUE);

				}

				if(range_end_val  instanceof Double){
					log.info("range end is double");

				}else{
					throw new PortalException(PortalException.INVALID_RANGE_END_VALUE);

				}


				log.info("fund_source_name:"+fund_source_name);
				log.info("start_date:"+start_date);
				log.info("end_date:"+end_date);
				log.info("product:"+product);
				log.info("event:"+event);


				log.info("calc_type:"+calc_type);
				log.info("calc_src:"+calc_src);

				log.info("per_val:"+per_val);
				log.info("fix_val:"+fix_val);
				log.info("range_stat_val:"+range_stat_val);
				log.info("range_end_val:"+range_end_val);
				log.info("max_range_val:"+TypeConstants.RANGE_MAX_VALUE);
				log.info("\n");

				if(   !CommonUtil.isSet(fund_source_name)  || !CommonUtil.isSet(product) || !CommonUtil.isSet(event)  
						|| !CommonUtil.isSet(calc_type) || !CommonUtil.isSet(calc_src)  ){
					throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
				}
				if(range_end_val == null || range_stat_val == null || per_val == null || fix_val == null ){
					throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);

				}

				if(range_end_val<0 || range_stat_val<0 || per_val <0 || fix_val<0)
					throw new PortalException(PortalException.NEGATIVE_AMMOUNT);


				if(!checkValidFundSource(calc_src))
					throw new PortalException(PortalException.INVALID_FUND_SOURCE);

				if(checkCalcType(calc_type)){		
					if(calc_type.equals("Percentage")){
						if( per_val<0 || (calc_src.equals("AA") && per_val<0 ) )  {
							throw new PortalException(PortalException.EMPTY_FILEDS);  	
						}
					}else if(calc_type.equals("Fixed")){
						if( fix_val<0 || (calc_src.equals("AA") && fix_val<0 ) )  {
							throw new PortalException(PortalException.EMPTY_FILEDS);
						}

					}else if(calc_type.equals("Both")){
						if( per_val<0 || (calc_src.equals("AA") && per_val<0 ) || fix_val<0 || (calc_src.equals("AA") && fix_val<0 )   )  {
							throw new PortalException(PortalException.EMPTY_FILEDS); 	
						}
					}
				}else{
					throw new PortalException(PortalException.INVALID_CALC_SRC); 	
				} 



				if(i < rec.getRequests().size() - 1){  
					if(calc_src.equals(next_calc_src) && (  event.equals(next_event)) && product.equals(next_product) ){

						int xx1=Double.compare(range_end_val, next_range_start_value);
						if(xx1!=0)
							throw new PortalException(PortalException.RANGE_MISMATCH);

					}else{

						int xx= Double.compare(range_end_val, TypeConstants.RANGE_MAX_VALUE);
						if(xx == 1)
							log.info("Invalid max range value");	
						else if(xx == -1)
							throw new PortalException(PortalException.INVALID_MAX_RANGE);	

					}



				} 

				int check = range_stat_val.compareTo(range_end_val);
				if(check == 1)
					throw new PortalException(PortalException.INVALID_RANGE);

			}catch(PortalException e){
				rec.getRequests().get(i).setResp_msg(PortalException.getDescription(e.getMessage()));
				rec.getRequests().get(i).setResp_code(PortalException.getCode(e.getMessage()));;

				log.info("Exception thrown:"+e.getMessage());
				throw e;   
			}

		}
		if(flag == 0)
			throw new PortalException(PortalException.EMPTY_BLEND_RATE);	

		log.info("validation done");
	}

	private boolean checkValidFundSource(String calc_src) {
		HashMap<String,String> fundS= fundSourcesChildParentMapping();

		if(fundS.containsKey(calc_src))
			return true;
		else
			return false;

	}

	private boolean checkCalcType(String calc_type) {
		ArrayList<String> calcType= getAllCalcType();
		if(calcType.contains(calc_type))
			return true;
		else
			return false;

	}

	private ArrayList<String> getAllEvents() {
		ArrayList<String> event= new ArrayList<String>();
		event.add("TDR");
		event.add("CONVFEE");
		return event;
	}

	private ArrayList<String> getAllProducts() {
		ArrayList<String> product= new ArrayList<String>();
		product.add("PG");
		product.add("AP");
		product.add("POS");
		return product;
	}

	private ArrayList<String> getAllCalcType(){
		ArrayList<String > calcSrc=  new ArrayList<>();
		calcSrc.add("Percentage");
		calcSrc.add("Fixed");
		calcSrc.add("Both");
		return calcSrc;
	}

	public static List<Mof> fetchMofDataForCharges(PortalSession portalSession,String merch_id){
		Query query1 = portalSession.getCoreSession().createQuery("from Mof where created_for = :instn_id and form_type = :formType")
				.setParameter("instn_id", merch_id)
				.setParameter("formType", "CHARGES");
		List<Mof> mofList= query1.list();

		return mofList;
	}


	private String prepareMainObject(ArrayList<MerchantChargesList> arrayList,String user_id,String chargesFormId) {
		// org.json.simple.JSONArray ccdData= new org.json.simple.JSONArray(arrayList);

		HashMap<String,String> fund_sources_value_parent =   fundSourcesChildParentMapping();
		ArrayList<String> keys =  new ArrayList<String>();
		JSONObject obj  = new JSONObject();
		//	String merchant_id= arrayList.get(0).getMerch_id();
		for(int i=0;i<arrayList.size();i++){
			String calcSource=arrayList.get(i).getCalc_src(); 
			String evt= arrayList.get(i).getEvent();
			for (Map.Entry<String, String> entry : fund_sources_value_parent.entrySet()) {
				if(entry.getKey().equals(calcSource) ){
					if(calcSource.equals("CASH-POS"))
						keys.add(calcSource);
					else if( ( calcSource.equals("CC-DE") || calcSource.equals("CC-PR") || calcSource.equals("CC-SP") || calcSource.equals("CC-CI") || calcSource.equals("CC-AMEX") ) && entry.getValue().equals("CC-DE")){
						if( !(keys.contains("CC-DE")) )
							keys.add("CC-DE");
					}
					else{
						String tmp= calcSource.substring(0,2);
						log.info("**"+tmp);
						if( !(keys.contains(tmp)) )
							keys.add(tmp); 
					}

				}
			}
		}
		String evt= arrayList.get(0).getEvent();
		if(evt.equals("CONVFEE")){
			obj.put("apply_conv_fee", "Y");
		}else{
			obj.put("apply_conv_fee", "N");  
		} 
		log.info("main object after:"+obj.toString());
		for(String xy:keys){  
			log.info("key is :"+xy);  
		}

		org.json.simple.JSONObject json_to_send_create_service = new org.json.simple.JSONObject(); 
		JSONObject main_object_edit =  new JSONObject();
		main_object_edit.put("label", "CHARGES SETUP");
		//	main_object_edit.put("instn_id",merchant_id);
		main_object_edit.put("hasCharges", "false");
		main_object_edit.put("hasKeys", "true");
		main_object_edit.put("keys", keys);

		org.json.JSONArray fundSources = new org.json.JSONArray();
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
			main_object_edit.put(xy, keyObject);
		}
		int srlFixedNumber=1;
		for(int i=0;i<arrayList.size();i++){

			JSONObject ithChargesObject= new JSONObject(CommonUtil.createJsonStrFromObj(arrayList.get(i)));
			JSONObject preChargesObject = null;
			String prev_calc_src = null,prev_srl_num=null;
			String calType=(String)ithChargesObject.get("calculation_type");
			String cal_src=(String)ithChargesObject.get("calc_src");

			if(i==0){
				log.info("1st record");
				log.info("fund Source:"+cal_src);
				//put srl num as 001
				String newSrl= String.format("%03d", srlFixedNumber);
				ithChargesObject.put("srl_num", newSrl);
			}
			else{
				log.info("nth record");
				log.info("fund Source:"+cal_src);
				//check previous calc src and make it accordingly 
				preChargesObject = new JSONObject(CommonUtil.createJsonStrFromObj(arrayList.get(i-1)));
				prev_calc_src =  preChargesObject.getString("calc_src");
				if(cal_src.equals(prev_calc_src)){
					srlFixedNumber= srlFixedNumber+1;
					//fetch previous one , increement it by one and put into json
					String newSrl= String.format("%03d", srlFixedNumber);
					ithChargesObject.put("srl_num", newSrl);
				}else{
					//start with 001	
					srlFixedNumber=1;
					String newSrl= String.format("%03d", srlFixedNumber);
					ithChargesObject.put("srl_num", newSrl);
				}

			}



			//check if end value is more than max range. If its so push max range in end value else push whatever comes in
			Double range_end= ithChargesObject.getDouble("range_end_value");
			log.info("range_end:"+range_end);
			int xx1= Double.compare(range_end, TypeConstants.RANGE_MAX_VALUE);
			if(xx1 == 1)
				ithChargesObject.put("range_end_value", TypeConstants.RANGE_MAX_VALUE);



			if(calType.equals("Percentage"))
				ithChargesObject.put("calc_type","PERCENTAGE");
			else if(calType.equals("Fixed"))
				ithChargesObject.put("calc_type","FIXED");
			else
				ithChargesObject.put("calc_type","BOTH");


			if(ithChargesObject.has("percentage_value")){
				if(!(ithChargesObject.get("percentage_value") == null || ithChargesObject.get("percentage_value") =="")){
					ithChargesObject.put("pct_value",ithChargesObject.get("percentage_value"));
				}
			}
			else{
				ithChargesObject.put("pct_value",0.0);
			}
			if(ithChargesObject.has("fix_value")){
				if(!(ithChargesObject.get("fix_value") == null || ithChargesObject.get("fix_value") =="")){
					ithChargesObject.put("fix_value",String.format("%.2f", ithChargesObject.get("fix_value")));
				}
			}
			else{
				ithChargesObject.put("fix_value",0.0);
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
			JSONObject xx=main_object_edit.getJSONObject(parent).getJSONObject(parent);
			org.json.JSONArray xy = (org.json.JSONArray) xx.get("charge");
			xy.put(ithChargesObject );  
		}
		log.info("json ob main:"+main_object_edit.toString());
		main_object_edit.put("action", "update");
		JSONObject ConvFeePolicyid       = new JSONObject();
		if(evt.equals("CONVFEE"))
			ConvFeePolicyid.put("ID", "C");
		else{
			ConvFeePolicyid.put("ID", "M");
		}
		JSONObject convFeeSelectedOption       = new JSONObject();
		convFeeSelectedOption.put("SelectedOption", ConvFeePolicyid);
		main_object_edit.put("conv_fee_policy", convFeeSelectedOption);
		if(evt.equals("CONVFEE")){
			main_object_edit.put("apply_conv_fee", "true");
		}else {
			main_object_edit.put("apply_conv_fee", "false");
		}

		json_to_send_create_service.put("main_object_c", main_object_edit);
		log.info("final json is:"+json_to_send_create_service.toString()); 


		return json_to_send_create_service.toJSONString();
	}

	private org.json.simple.JSONObject prepareMainObject() {
		org.json.simple.JSONObject charges_data = new org.json.simple.JSONObject();
		org.json.simple.JSONObject ap = new org.json.simple.JSONObject();
		org.json.simple.JSONObject pg = new org.json.simple.JSONObject();
		org.json.simple.JSONObject pos = new org.json.simple.JSONObject();

		ap.put("TDR",new org.json.simple.JSONObject());
		pg.put("TDR",new org.json.simple.JSONObject());
		pg.put("CONVFEE",new org.json.simple.JSONObject());
		pos.put("TDR",new org.json.simple.JSONObject());

		charges_data.put("AP",ap);
		charges_data.put("PG", pg);
		charges_data.put("POS", pos);
		return charges_data;
	}

	private HashMap<String, String> fundSourcesChildParentMapping() {
		HashMap<String, String>  mp= new HashMap<String, String>();
		mp.put("AA", "AA");
		mp.put("CC", "CC");
		mp.put("CC-AMEX", "CC");
		mp.put("CC-DCLUB", "CC");
		mp.put("CC-JCB", "CC");
		mp.put("CC-DISCOVER", "CC");
		mp.put("CC-MAESTRO", "CC");
		mp.put("CC-VISA", "CC");
		mp.put("CC-MASTER", "CC");
		mp.put("CI", "CC");
		mp.put("DC", "DC");
		mp.put("DC-VISA", "DC");
		mp.put("DC-MASTER", "DC");
		mp.put("DC-RUPAY", "DC");
		mp.put("DC-MAESTRO", "DC");
		mp.put("UP", "UP");
		mp.put("NB", "NB");
		mp.put("NB-HDFC","NB");
		mp.put("NB-ICICI","NB");
		mp.put("NB-CITI","NB");
		mp.put("NB-SBI","NB");
		mp.put("NB-AXIS","NB");
		mp.put("NB-SCB","NB");
		mp.put("NB-YES","NB");
		mp.put("NB-KOTMB","NB");
		mp.put("EM", "EM");
		mp.put("OW", "OW");
		mp.put("VA", "VA");
		mp.put("CC-DE", "CC-DE");
		mp.put("CC-PR", "CC-DE");
		mp.put("CC-SP", "CC-DE");
		mp.put("CC-CI", "CC-DE");
		mp.put("CC-AMEX", "CC-DE");
		mp.put("CASH-POS","CASH-POS" );
		mp.put("SC", "SC");
		mp.put("SC-AMEX", "SC");
		mp.put("SC-DCLUB", "SC");
		mp.put("SC-JCB", "SC");
		mp.put("SC-DISCOVER", "SC");
		mp.put("SC-MAESTRO", "SC");
		mp.put("SC-VISA", "SC");
		mp.put("SC-MASTER","SC");
		mp.put("SI", "SC");
		mp.put("SD", "SD");
		mp.put("SD-VISA","SD");
		mp.put("SD-MASTER", "SD");
		mp.put("SD-RUPAY", "SD");
		mp.put("SD-MAESTRO", "SD");

		return mp;
	}

	@Override
	public void modifyRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {

		log.info("lets get going");

		ChargesBulkEditDTO request=(ChargesBulkEditDTO) portalSession.getMesgData();
		MerchantChargesMasterDTO rec= (MerchantChargesMasterDTO) ioMsg;
		log.info("data:"+rec.getRequests().toString());

		String chrg_code=rec.getRequests().get(0).getCode();
		updatecharges(chrg_code,rec.getRequests(),portalSession,request); 
		log.info("Reached end"); 


	}

	private void updatecharges(String chrg_code, ArrayList<MerchantChargesList> chargeData,PortalSession portalSession,ChargesBulkEditDTO request) {


		log.info("Going to update charge");
		int pre_version = uautDAO.getPrevVersion(chrg_code);
		String pre_ver_str = String.format("%03d", pre_version);
		String curr_ver_str = String.format("%03d", pre_version + 1);
		log.info("pre_ver_str is::"+pre_ver_str);
		log.info("curr_ver_str is::"+curr_ver_str);
		Date curr_start_date = uautDAO.getCurrStartDate();
		/*java.util.Date today_start_date  = CommonUtil.setDateStart(new java.util.Date()); 
		curr_start_date = new Date(today_start_date.getTime()); */
		Date prev_end_date = uautDAO.getPrevEndDate();
		if(pre_version != 0) {
			Query query1 = portalSession.getCoreSession().createQuery("delete from CCD where code = :code and start_date > :start_date")
					.setParameter("code", chrg_code)
					.setParameter("start_date", new Date(System.currentTimeMillis()));
			int deleted = query1.executeUpdate();
			log.info("deleted: " + deleted);
		}

		int srlFixedNumber=1;
		for(int i=0;i<chargeData.size();i++){
			CCD ccd = new CCD();

			String prev_calc_src = null,prev_srl_num=null,newSrl=null;
			String calType= (String)chargeData.get(i).getCalculation_type();
			String cal_src= (String)chargeData.get(i).getCalc_src();

			if(i==0){
				log.info("1st record");
				log.info("fund Source:"+cal_src);
				//put srl num as 001
				newSrl= String.format("%03d", srlFixedNumber);
			}
			else{
				log.info("nth record");
				log.info("fund Source:"+cal_src);
				//check previous calc src and make it accordingly 
				prev_calc_src = (String)chargeData.get(i-1).getCalc_src();
				if(cal_src.equals(prev_calc_src)){
					srlFixedNumber= srlFixedNumber+1;
					//fetch previous one , increement it by one and put into json
					newSrl= String.format("%03d", srlFixedNumber);
				}else{
					//start with 001	
					srlFixedNumber=1;
					newSrl= String.format("%03d", srlFixedNumber);
				}

			}
			ccd.setSrl_num(newSrl);
			Double range_end_value ;
			//Double range_end= ithChargesObject.getDouble("range_end_value");
			Double range_end = chargeData.get(i).getRange_end_value();
			log.info("range_end:"+range_end);
			int xx1= Double.compare(range_end, TypeConstants.RANGE_MAX_VALUE);
			if(xx1 == 1){
				range_end_value= 	TypeConstants.RANGE_MAX_VALUE;
				ccd.setRange_end_value(range_end_value);
			}else{
				ccd.setRange_end_value(chargeData.get(i).getRange_end_value());	
			}
			ccd.setRange_start_value(chargeData.get(i).getRange_start_value());


			if(calType.equals("Fixed")) {
				ccd.setFix_val(chargeData.get(i).getFix_value());
				ccd.setCalc_type("F");
			} else if(calType.equals("Percentage")) {
				Double percentage =chargeData.get(i).getPercentage_value() ;
				if(chargeData.get(i).getEvent().equals("CONVFEE")) {
					percentage = (100 * percentage)/(100 - percentage);
				}
				log.info("percentage is::"+percentage);
				ccd.setPct_val(percentage);
				ccd.setCalc_type("P");
			} else {
				Double percentage =chargeData.get(i).getPercentage_value() ;
				if(chargeData.get(i).getEvent().equals("CONVFEE")) {
					percentage = (100 * percentage)/(100 - percentage);
				}
				ccd.setPct_val(percentage);
				ccd.setFix_val(chargeData.get(i).getFix_value());
				ccd.setCalc_type("B");
			}
			ccd.setCode(chrg_code);
			ccd.setCalc_src(chargeData.get(i).getCalc_src());
			ccd.setStart_date(curr_start_date);
			ccd.setEnd_date(new Date(4101388200000L));
			ccd.setFixed_diff_flag("F");
			ccd.setMod_count(1);
			ccd.setVer(curr_ver_str);
			ccd.setLast_edited_at(new Date(System.currentTimeMillis()));
			ccd.setCreated_at(new Date(System.currentTimeMillis()));
			ccd.setLast_edited_by(request.getUser_id());

			try{
				log.info("about to save");
				portalSession.getCoreSession().save(ccd);
				portalSession.getCoreSession().flush();
				log.info("data saved");
			} catch(Exception e) {
				e.printStackTrace();
			}


			if(pre_version != 0) {
				Query query2 = portalSession.getCoreSession().createQuery("update CCD set end_date = :end_date where code = :code and ver = :ver")
						.setParameter("end_date", prev_end_date)
						.setParameter("code", chrg_code)
						.setParameter("ver", pre_ver_str);
				int updated = query2.executeUpdate();
				System.out.println("updated = " + updated);
			}

			log.info("completed");


		}

	}

	@Override
	public void validateRecordForProcess(PortalSession portalSession, BatchProcessRecordDTO ioMsg)
			throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public void processRecord(PortalSession portalSession, BatchProcessRecordDTO ioMsg) throws PortalException {
		// TODO Auto-generated method stub

	}

	@Override
	public BatchProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {

		BatchProcessMetaVO batchProcessMetaVo=new BatchProcessMetaVO();
		batchProcessMetaVo.setMessageClass(ChargesBulkEditDTO.class);
		batchProcessMetaVo.setRequestField("requests");
		batchProcessMetaVo.setResultSetClass(MerchantChargesMasterDTO.class);
		batchProcessMetaVo.setFinalStatus(BatchConstants.STATUS_POST_EDIT);
		batchProcessMetaVo.setSequential(true);
		return batchProcessMetaVo;
	}

	@Override
	public ArrayList<?> fetchResultSetFromMsg(HttpServletRequest request, PortalSession portalSession,
			BatchProcessDTO batchIOMsg) throws PortalException {

		ChargesBulkEditDTO reqMsg=(ChargesBulkEditDTO)batchIOMsg;
		return reqMsg.getRequests();

	}

	@Override
	public String fetchEntityFromMsg(HttpServletRequest request,
			PortalSession portalSession, BatchProcessDTO batchIOMsg)
					throws PortalException {
		return ((ChargesBulkEditDTO)batchIOMsg).getMerchant_id();
	}


}

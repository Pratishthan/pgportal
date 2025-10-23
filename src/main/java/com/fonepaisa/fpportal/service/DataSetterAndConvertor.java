package com.fonepaisa.fpportal.service;

import java.sql.Blob;
import java.sql.SQLException;
import java.text.DateFormat;

import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.sql.rowset.serial.SerialException;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.dto.OfferLocation;
import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.fpportal.entity1.Offer_Location;
import com.fonepaisa.fpportal.entity1.Offer_Master_table;
import com.fonepaisa.fpportal.util.OfferConstants;
import com.fonepaisa.portal.exception.PortalException;
@Service
@Configurable
public class DataSetterAndConvertor {
	
	protected static Logger log = Logger.getLogger(DataSetterAndConvertor.class);
	public void toDateFormat(OffersCrudDTO offersCrudDTO,Offer_Master_table offerMaster) throws Exception
	{
		log.debug("inside set to date format");
		
		
		DateFormat formatter =  new SimpleDateFormat(OfferConstants.DATE_FORMAT);
		
		long start_timeStamp=0,end_timestamp=0;
		try {
			start_timeStamp = formatter.parse(offersCrudDTO.getStart_date()).getTime();
			end_timestamp 	= formatter.parse(offersCrudDTO.getEnd_date()).getTime(); 
			Date start_date = new java.sql.Timestamp(start_timeStamp);
			Date end_date = new java.sql.Timestamp(end_timestamp);
			if(start_date.compareTo(end_date)>0)
			{
				throw new PortalException(PortalException.EXPIRY_DATE_INVALID);
			}
			log.debug("the start date::::"+start_date+":::the end date:::"+end_date);
			offerMaster.setStart_date(start_date);
			offerMaster.setEnd_date(end_date);
			log.debug("the start date::::"+offerMaster.getStart_date()+":::the end date:::"+offerMaster.getEnd_date());
		} catch (ParseException e) {
			offersCrudDTO.setResp_code("");
			offersCrudDTO.setResp_msg("Please Insert the correct date");
			throw e;
		}	
		catch (Exception ex) {
			offersCrudDTO.setResp_code("");
			offersCrudDTO.setResp_msg("Error");
			throw ex;
		}
	}
	
	public void toStringFormat(Offer_Master_table offerMaster,OffersCrudDTO offerCrudDto) throws Exception
	{
		 
		DateFormat formatter =new SimpleDateFormat(OfferConstants.DATE_FORMAT);
		if(offerMaster!=null)
		{
			offerCrudDto.setStart_date(formatter.format(offerMaster.getStart_date()));
			offerCrudDto.setEnd_date(formatter.format(offerMaster.getEnd_date()));
			offerCrudDto.setCreated_date(offerMaster.getOffer_created_date().toString());
			offerCrudDto.setModified_date(offerMaster.getLast_update_date().toString());
			log.debug("the value of created date in string format:::::"+offerCrudDto.getCreated_date());
			log.debug("the value inside this field:::::"+offerMaster.getOffer_verified_date());
			if(offerMaster.getOffer_verified_date()!=null)
			{
				offerCrudDto.setVerified_date(offerMaster.getOffer_verified_date().toString());
			}
		} else {
			throw new PortalException(PortalException.OFFER_ID_INVALID);
		}
	}
	
	public void setToCrudDB(OffersCrudDTO offersCrudDTO,Offer_Master_table offerMaster) throws Exception {
		
		log.debug("inside set to CRUD DB SO NO ERROR TILL HERE");
		Date date = new Date();
		long timeStamp = date.getTime();
		Date sqlTimestamp = new java.sql.Timestamp(timeStamp);
		
		DataSetterAndConvertor dataSetterAndConvertor=new DataSetterAndConvertor();
		
		
		offerMaster.setDiscount(offersCrudDTO.getDiscount());
		
		dataSetterAndConvertor.setToBlob(offersCrudDTO, offerMaster);
		
		offerMaster.setOffer_category(offersCrudDTO.getOffer_category());
		offerMaster.setMerchant_id(offersCrudDTO.getMerchant_id());
		offerMaster.setMerchant_name(offersCrudDTO.getMerchant_name());
		offerMaster.setOffer_category(offersCrudDTO.getOffer_category());
		offerMaster.setOffer_created_by(offersCrudDTO.getUser_id());	
		offerMaster.setOffer_desc(offersCrudDTO.getOffer_desc());
		offerMaster.setOffer_details(offersCrudDTO.getOffer_details());
		offerMaster.setOffer_status(offersCrudDTO.getOffer_status());
		offerMaster.setOffer_terms(offersCrudDTO.getTerms_cond());
		offerMaster.setRemarks(offersCrudDTO.getRemarks());
		offerMaster.setShare_link(offersCrudDTO.getShare_link());
		offerMaster.setLast_update_by(offersCrudDTO.getUser_id());
		offerMaster.setLast_update_date(sqlTimestamp);
		offerMaster.setLast_update_instn(offersCrudDTO.getInstn_id());
		dataSetterAndConvertor.toDateFormat(offersCrudDTO,offerMaster);
		log.debug("the start date::::::::::"+offerMaster.getStart_date()+":::the end date is:::"+offerMaster.getEnd_date());
	}
	
	public void setToCrudDto(Offer_Master_table offerMaster,OffersCrudDTO offersCrudDTO) throws Exception {
		
		try
		{
			DataSetterAndConvertor dataSetterAndConvertor=new DataSetterAndConvertor();
			dataSetterAndConvertor.toStringFormat(offerMaster,offersCrudDTO);//to covert the date from date to string format
			
			offersCrudDTO.setOffer_id(offerMaster.getOffer_id());
			offersCrudDTO.setOffer_category(offerMaster.getOffer_category());
			offersCrudDTO.setOffer_status(offerMaster.getOffer_status());
			offersCrudDTO.setMerchant_id(offerMaster.getMerchant_id());
			offersCrudDTO.setMerchant_name(offerMaster.getMerchant_name());
			offersCrudDTO.setDiscount(offerMaster.getDiscount());
			offersCrudDTO.setOffer_desc(offerMaster.getOffer_desc());
			offersCrudDTO.setOffer_details(offerMaster.getOffer_details());
			offersCrudDTO.setTerms_cond(offerMaster.getOffer_terms());
			offersCrudDTO.setCall_details(offerMaster.getCall_number());
			offersCrudDTO.setRemarks(offerMaster.getRemarks());
			offersCrudDTO.setShare_link(offerMaster.getShare_link());
			dataSetterAndConvertor.setToBase64(offersCrudDTO, offerMaster);
			offersCrudDTO.setCreated_by(offerMaster.getOffer_created_by());
			offersCrudDTO.setCreated_instn(offerMaster.getCreator_instn());		
			
				offersCrudDTO.setModified_by(offerMaster.getLast_update_by());
				offersCrudDTO.setModified_instn(offerMaster.getLast_update_instn());
				offersCrudDTO.setVerified_by(offerMaster.getVerified_by());
				offersCrudDTO.setVerified_instn(offerMaster.getVerifier_instn());
			offersCrudDTO.setResp_code("00");
			offersCrudDTO.setResp_msg("Success");
		}
		catch(PortalException px)
		{
			throw px;
		}
		
	}
	public void setToBlob(OffersCrudDTO offersCrudDTO,Offer_Master_table offerMaster) throws SerialException, SQLException
	{
		log.debug("inside the set to blob ");
		byte[] decodedByte_l = Base64.decodeBase64(offersCrudDTO.getImage_l());
		Blob blob_l = new javax.sql.rowset.serial.SerialBlob(decodedByte_l);
		byte[] decodedByte_m = Base64.decodeBase64(offersCrudDTO.getImage_l());
		Blob blob_m = new javax.sql.rowset.serial.SerialBlob(decodedByte_m);
		byte[] decodedByte_s = Base64.decodeBase64(offersCrudDTO.getImage_l());
		Blob blob_s = new javax.sql.rowset.serial.SerialBlob(decodedByte_s);
		
		offerMaster.setImage_l(blob_l);		
		offerMaster.setImage_m(blob_m);
		offerMaster.setImage_s(blob_s);
	}
	
	public void setToBase64(OffersCrudDTO offersCrudDTO,Offer_Master_table offerMaster) throws SerialException, SQLException
	{
		byte[] byte_s = offerMaster.getImage_s().getBytes(1, (int)offerMaster.getImage_s().length());
		byte[] byte_m = offerMaster.getImage_m().getBytes(1, (int)offerMaster.getImage_m().length());
		byte[] byte_l = offerMaster.getImage_l().getBytes(1, (int)offerMaster.getImage_l().length());
		offersCrudDTO.setImage_l(Base64.encodeBase64String(byte_l));
		offersCrudDTO.setImage_s(Base64.encodeBase64String(byte_s));
		offersCrudDTO.setImage_m(Base64.encodeBase64String(byte_m));
	}
	public void setToOfferLocation(List<Offer_Location> locationList,ArrayList<OfferLocation> resultSet)
	{
		log.debug("coming inside set to location function");
		resultSet.remove(0);
		//ArrayList<OfferLocation> resultSet =new ArrayList<OfferLocation>();
	    if( locationList!=null)
	    {
		  Iterator<Offer_Location> iterator_locationList=locationList.iterator();
		 
		  while(iterator_locationList.hasNext())
		  { OfferLocation offerLocation =new OfferLocation();
			  Offer_Location offer_location_row=iterator_locationList.next();
			 
			  	log.debug("the value inserted are :::"+offer_location_row.getLoc_id()+"::::the type is:::"+offer_location_row.getLoc_type());
				  offerLocation.setLoc_id(offer_location_row.getLoc_id());
				  offerLocation.setLoc_type(offer_location_row.getLoc_type());
			 
			  resultSet.add(offerLocation);
		  }
		  //log.debug("the value of array location 0 index:::"+);
	    }
	}
	
}

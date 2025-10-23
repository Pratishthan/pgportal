package com.fonepaisa.fpportal.dao;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

import javax.sql.rowset.serial.SerialException;

import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.fpportal.dto.OfferLocation;
import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.fpportal.common.GenerateMsgId;
import com.fonepaisa.fpportal.entity1.Offer_Location;
import com.fonepaisa.fpportal.entity1.Offer_Master_table;
import com.fonepaisa.fpportal.service.DataSetterAndConvertor;
import com.fonepaisa.portal.exception.PortalException;


@Service
@Configurable
public class OfferDAO {
	

	DataSetterAndConvertor dataSetterAndConvertor =new DataSetterAndConvertor();
	
	
	protected static Logger log = Logger.getLogger(OfferDAO.class);
		

	@Autowired
	private SessionFactory sessionFactory2;
	public Session getCurrentSession() {
		return sessionFactory2.getCurrentSession();
	}
	
	
	@SuppressWarnings("deprecation")
	public String createOffer(OffersCrudDTO offersCrudDTO) throws Exception
	{
		log.debug("coming inside create offer in the database ");
		Date date = new Date();
		long timeStamp = date.getTime();
		Date sqlTimestamp = new java.sql.Timestamp(timeStamp);
		
		Offer_Master_table offerMaster = new  Offer_Master_table();
		
		try
		{
		dataSetterAndConvertor.setToCrudDB(offersCrudDTO,offerMaster);
		offerMaster.setOffer_id(GenerateMsgId.generate());
		offerMaster.setVerified_by("");
		offerMaster.setVerifier_instn("");
		offerMaster.setOffer_verified_date(null);
		offerMaster.setCreator_instn(offersCrudDTO.getInstn_id());
		offerMaster.setMod_count(1);
		offerMaster.setOffer_created_date(sqlTimestamp);
		getCurrentSession().save(offerMaster);
	
		}
		catch(SerialException ex)
		{
			log.error("serial in database");
			throw ex;
			
		}
		catch (SQLException sqle) {
			log.error("sql in database");
			throw sqle;
		}
		catch (ParseException pe) {
			log.error("parse in database");
			throw pe;
		}
		catch (Exception e) {
			log.error("error in database");
			e.printStackTrace();
			throw e;
		}
		return offerMaster.getOffer_id();
	}
	
	public void createOfferLocation(OfferLocation offerLoc,String OfferId) throws Exception
	{
		Offer_Location offerLocation =new Offer_Location();
		log.debug("coming inside create offer");
			offerLocation.setLoc_id(offerLoc.getLoc_id());
			offerLocation.setLoc_type(offerLoc.getLoc_type());
			offerLocation.setOffer_id(OfferId);
			
			getCurrentSession().save(offerLocation);
			
	}
	
	
	public Offer_Master_table retrieveOffer(String Offer_id)
	{
		
		

		Offer_Master_table offerMaster = new  Offer_Master_table();
		
		try
		{
			Query query = getCurrentSession().createQuery("from Offer_Master_table where OFFER_ID= :offer_id");	
			query.setParameter("offer_id", Offer_id);
			offerMaster=(Offer_Master_table) query.uniqueResult();
		}
		catch(NullPointerException nex)
		{
			//throw new PortalException(PortalException.OFFER_STATUS_INVALID);
		}
		catch(Exception ex)
		{
			log.error("error in database");
			throw ex;
			
		}
		
		return offerMaster;
		
	}
	
	@SuppressWarnings("unchecked")
	public List<Offer_Location> retrieveOfferLocation(String Offer_id)
	{
		
		Query query = getCurrentSession().createQuery("from Offer_Location where OFFER_ID= :offer_id");	
		query.setParameter("offer_id", Offer_id);
	
		List<Offer_Location> resultList =query.list();
		return resultList;
	}
	
	public void deleteOffer(OffersCrudDTO offersCrudDTO)
	{
		Date currentDate=new Date();
		Query query = getCurrentSession().createSQLQuery("UPDATE OFFER_MASTER set OFFER_STATUS=:offer_status,LAST_UPDATE_DATE=:last_updated_date where OFFER_ID=:offer_id");
		query.setParameter("offer_status", offersCrudDTO.getOffer_status());
		query.setParameter("offer_id", offersCrudDTO.getOffer_id());
		query.setParameter("last_updated_date",currentDate);
		query.executeUpdate();
	}
	
	public void modifyOffer(OffersCrudDTO offersCrudDTO) throws Exception
	{ 
		Offer_Master_table offerMaster = new Offer_Master_table();
		dataSetterAndConvertor.setToCrudDB(offersCrudDTO,offerMaster);
		offerMaster.setVerified_by("");
		offerMaster.setVerifier_instn("");
		offerMaster.setOffer_verified_date(null);
		offerMaster.setMod_count(1);
//		getCurrentSession().update(offerMaster);
		
	}
	
	public void modifyOfferExpireDate(OffersCrudDTO offersCrudDTO) throws Exception
	{
		Offer_Master_table offerMaster = new Offer_Master_table();
		dataSetterAndConvertor.toDateFormat(offersCrudDTO,offerMaster);
		offerMaster.setMod_count(1);
		
//		Query query =getCurrentSession().createSQLQuery("UPDATE Offer_Master_table set END_DATE:= end_date where OFFER_ID:=offer_id");
//		query.setParameter("offer_id", offersCrudDTO.getOffer_id());
//		query.setParameter("end_date",offerMaster.getEnd_date());
	}
	
	public void verifyOffer(OffersCrudDTO offersCrudDTO,Offer_Master_table offerMaster,OfferDAO offerDao) throws Exception
	{
		
		Date date = new Date();
		long timeStamp = date.getTime();
		Date sqlTimestamp = new java.sql.Timestamp(timeStamp);	
		log.debug("inside::::::::::::::::::::::::::::::::::::::::::");
		dataSetterAndConvertor.setToCrudDB(offersCrudDTO, offerMaster);
		offerDao.verifyOfferLocation(offersCrudDTO,offerMaster.getOffer_id(),offerDao);
		offerMaster.setVerified_by(offersCrudDTO.getUser_id());
		offerMaster.setVerifier_instn(offersCrudDTO.getInstn_id());
		offerMaster.setOffer_verified_date(sqlTimestamp);
		
		getCurrentSession().update(offerMaster);
		
		//Query query =getCurrentSession().createSQLQuery("UPDATE Offer_Master_table set where OFFER_ID:=offer_id");
		//query.setParameter("offer_id", offersCrudDTO.getOffer_id());
	}
	
	public void verifyOfferLocation(OffersCrudDTO offersCrudDTO,String Offer_id,OfferDAO offerDao){
		
		log.debug("cming here::::::::::::::::::::::::::::::::::::");
		List<Offer_Location> offerLocationList = offerDao.retrieveOfferLocation(Offer_id);
		int locationIndex=0;
		for(Offer_Location offerLocation:offerLocationList)
        {
            offerLocation.setLoc_type(offersCrudDTO.getOffer_geo().get(locationIndex).getLoc_type());
            offerLocation.setOffer_id(Offer_id);
            getCurrentSession().update(offerLocation);
            locationIndex=+1;
        } 
	}
}

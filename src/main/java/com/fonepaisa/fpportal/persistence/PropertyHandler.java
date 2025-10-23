package com.fonepaisa.fpportal.persistence;

import org.apache.log4j.Logger;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.db.core.PropertyFile;
import com.fonepaisa.portal.exception.PortalException;

public class PropertyHandler {
	static Logger log = Logger.getLogger(PropertyHandler.class.getName());

	public static String fetchAATMAURL(UautDAO uautDAO) throws PortalException {
		PropertyFile property= uautDAO.fetch_1(uautDAO, Constants.AATMA_URL);

		if (property == null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if (property.getValue().isEmpty()==true){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		return property.getValue();

		
	}
	public static String fetchPGURL(UautDAO uautDAO) throws PortalException {
		PropertyFile property= uautDAO.fetch_1(uautDAO, Constants.PG_URL);

		if (property == null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if (property.getValue().isEmpty()==true){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		return property.getValue();
	}
	public static String fetchCallBackURL(UautDAO uautDAO) throws PortalException {
		PropertyFile property= uautDAO.fetch_1(uautDAO, Constants.CALLBACK_URL);

		if (property == null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if (property.getValue().isEmpty()==true){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		return property.getValue();
	}
	public static String fetchCallBackFailureURL(UautDAO uautDAO) throws PortalException {
		PropertyFile property= uautDAO.fetch_1(uautDAO, Constants.DB_CALLBACK_FAILURE_URL);

		if (property == null){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		if (property.getValue().isEmpty()==true){
			throw new PortalException(PortalException.NOT_SETUP);
		}
		return property.getValue();
	}
	public static String fetchSIURL(UautDAO uautDAO) throws PortalException{
        PropertyFile property= uautDAO.fetch_1(uautDAO, Constants.SI_URL);

        if (property == null){
            throw new PortalException(PortalException.NOT_SETUP);
        }
        if (property.getValue().isEmpty()==true){
            throw new PortalException(PortalException.NOT_SETUP);
        }
        return property.getValue();
    }
    public static String fetchSICallBackURL(UautDAO uautDAO) throws PortalException {
        PropertyFile property= uautDAO.fetch_1(uautDAO, Constants.SI_CALLBACK_SUCCESS_URL);

        if (property == null){
            throw new PortalException(PortalException.NOT_SETUP);
        }
        if (property.getValue().isEmpty()==true){
            throw new PortalException(PortalException.NOT_SETUP);
        }
        return property.getValue();
    }
    public static String fetchSICallBackFailureURL(UautDAO uautDAO) throws PortalException {
        PropertyFile property= uautDAO.fetch_1(uautDAO, Constants.SI_CALLBACK_FAILURE_URL);

        if (property == null){
            throw new PortalException(PortalException.NOT_SETUP);
        }
        if (property.getValue().isEmpty()==true){
            throw new PortalException(PortalException.NOT_SETUP);
        }
        return property.getValue();
    }
}

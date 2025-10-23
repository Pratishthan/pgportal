package com.fonepaisa.portal.db.core;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;

@Entity
@Table(name = "PG_SEC_SYN")
public class  Pg_Secure implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5265125470761442068L;
	private String key;
	private String decrKey;
	private String signKey;
	
	@Id
	@Column(name = "KEY")
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	@Id
	@Column(name = "DECRYPTING_KEY")
	public String getDecrKey() {
		return decrKey;
	}
	public void setDecrKey(String decrKey) {
		this.decrKey = decrKey;
	}
	@Id
	@Column(name = "SIGN_KEY")
	public String getSignKey() {
		return signKey;
	}
	public void setSignKey(String signKey) {
		this.signKey = signKey;
	}
	public static Pg_Secure getPg_Secure(PortalSession portalSession,String key) {
		Criteria criteria = portalSession.getCoreSession().createCriteria(Pg_Secure.class);
		criteria.add(Restrictions.eq("key", key));
		return (Pg_Secure) criteria.uniqueResult();
	}
	public static String getSelfSignKey(PortalSession portalSession){
		Pg_Secure pg_secure = Pg_Secure.getPg_Secure(portalSession, Constants.fonePaisa);
		if(pg_secure != null){
			return pg_secure.getSignKey();
		}
		return null;
	}
	public static String getSelfPublicKey(PortalSession portalSession) {
		Pg_Secure pg_secure = Pg_Secure.getPg_Secure(portalSession, Constants.fonePaisa);
		if(pg_secure != null){
			return pg_secure.getDecrKey();
		}
		return null;
	}
}
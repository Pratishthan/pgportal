package com.fonepaisa.portal.sign;

import java.io.IOException;
import java.io.StringReader;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.security.Signature;
import java.security.SignatureException;
import java.util.Formatter;
import java.util.Iterator;
import java.util.List;

import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.hibernate.Query;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.SecureStore;
import com.fonepaisa.portal.exception.PortalException;

@Component
public class Signatory {
	
	private String fetchKey(PortalSession portalSession, String key) throws PortalException{
		Query query = portalSession.getCoreSession().createQuery(
				"from SecureStore where key = :key ");
		query.setParameter("key", key);
		@SuppressWarnings("unchecked")
		List<SecureStore> resultList = query.list();
		if (resultList == null || resultList.isEmpty()) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		Iterator<SecureStore> itr = resultList.iterator();
		SecureStore portal_secureStore = null;
		while (itr.hasNext()) {
			portal_secureStore = itr.next();

		}
		if (portal_secureStore == null) {
			PortalException e = new PortalException(PortalException.NOT_SETUP);
			throw e;
		}
		return portal_secureStore.getSignKey();
	}
	
	
	private String bytesToHexString(byte[] bytes) {
	     StringBuilder sb = new StringBuilder(bytes.length * 2);

	        Formatter formatter = new Formatter(sb);
	        for (byte b : bytes) {
	                formatter.format("%02x", b);
	        }
	        formatter.close();
	        return sb.toString();
	}
	
	private String generateHashForMessage(PortalSession portalSession,
			String message, String key) throws PortalException, IOException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
		Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        @SuppressWarnings("resource")
		PEMParser parser = new PEMParser(new StringReader(fetchKey(portalSession,key)));
        PEMKeyPair pemPair = (PEMKeyPair)parser.readObject();
        KeyPair keyPair = new JcaPEMKeyConverter().setProvider("BC").getKeyPair(pemPair);
        Signature sign = Signature.getInstance("SHA512withRSA");
        sign.initSign(keyPair.getPrivate());
        sign.update(message.getBytes());
        byte[] signatureBytes = sign.sign();
        return bytesToHexString(signatureBytes);
	}
	
	public String generateHashForMessage(PortalSession portalSession,
			String message) throws InvalidKeyException, NoSuchAlgorithmException, SignatureException, PortalException, IOException {
		return generateHashForMessage(portalSession,message,Constants.FONEPAISAWEB);
	}

}

package com.fonepaisa.portal.security;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;

import org.apache.log4j.Logger;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;
import org.springframework.beans.factory.annotation.Autowired;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.KeyPairDTO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.exception.PortalException;

/**
 *
 * @author satin_000
 *
 */
public class KeyPairStore {
	Logger logger = Logger.getLogger(KeyPairStore.class);
	public static File openstreamDir ;
 	public static File keyPublicPEM ;
 	public static File keyPrivatePEM ;
 	public static boolean keyPairGenerated = false; 
 	String publicKey = "";
 	String privateKey = "";
 	
 	public KeyPairStore() throws PortalException {
 		PropertyUtil propertyUtil = new PropertyUtil();
 		String fileDirectory = propertyUtil.getProperyValue(Constants.KEY_PAIR_LOCATION);
	    openstreamDir = new File(fileDirectory);
	    try {
			openstreamDir.mkdir();
		} catch (Exception e) {
			e.printStackTrace();
		}
	    keyPublicPEM = new File(openstreamDir + File.separator + "myPublickey.pem");
	    keyPrivatePEM = new File(openstreamDir + File.separator + "myPrivateKey.pem");
	  }
 	public KeyPairStore(String fileDirectory) {
	    openstreamDir = new File(fileDirectory);
	    try {
			openstreamDir.mkdir();
		} catch (Exception e) {
			e.printStackTrace();
		}
	    keyPublicPEM = new File(openstreamDir + File.separator + "myPublickey.pem");
	    keyPrivatePEM = new File(openstreamDir + File.separator + "myPrivateKey.pem");
	  }
 	
	@SuppressWarnings("resource")
	public String generateKeyPair(int keysize,String algorithm) throws Exception
	{
		keyPairGenerated = true;
		try {
			KeyPairGenerator generator = KeyPairGenerator.getInstance(algorithm); 

			generator.initialize(keysize);

			KeyPair pair = generator.genKeyPair();
			PublicKey pubKey = pair.getPublic();
			PrivateKey privKey = pair.getPrivate();
			
			StringWriter strWriter = new StringWriter();
	        JcaPEMWriter pemWriter = new JcaPEMWriter(strWriter);
	  	    pemWriter.writeObject(privKey);
	        pemWriter.close();
	        privateKey = new String(strWriter.getBuffer());
	        
	        strWriter = new StringWriter();
	        pemWriter = new JcaPEMWriter(strWriter);
	  	    pemWriter.writeObject(pubKey);
	        pemWriter.close();
	        
	        publicKey = new String(strWriter.getBuffer());
			pemWriter = new JcaPEMWriter(new PrintWriter(keyPrivatePEM));
			pemWriter.writeObject(privKey);
			pemWriter.flush();
			pemWriter = new JcaPEMWriter(new PrintWriter(keyPublicPEM));
			pemWriter.writeObject(pubKey);
			pemWriter.flush();
			pemWriter.close();
			BufferedReader brPriv = new BufferedReader(new FileReader(keyPrivatePEM));
			StringBuilder sbPriv = new StringBuilder();
		    String line = brPriv.readLine();
		    while (line != null) {
		    	sbPriv.append(line);
		    	sbPriv.append(System.lineSeparator());
		        line = brPriv.readLine();
		    }
		    logger.info(sbPriv.toString());
		    BufferedReader brPub = new BufferedReader(new FileReader(keyPublicPEM));
		    StringBuilder sbPub = new StringBuilder();
			line = brPub.readLine();
		    while (line != null) {
		    	sbPub.append(line);
		    	sbPub.append(System.lineSeparator());
		        line = brPub.readLine();
		    }
		    brPub.close();
		    brPriv.close();
		    logger.info(sbPub.toString());
		    return sbPriv.toString();
		} catch (Exception e) {
			keyPairGenerated = false;
			logger.info(e);
			throw e;
		}
	}
	public boolean insertPubKey(KeyPairDTO kpDTO, UautDAO uautDAO) throws PortalException, IOException {
		logger.info("insertPubKey started__");
		uautDAO.insertPubKey(keyPublicPEM, kpDTO);
		logger.info("insertPubKey finished__");
		return true;
	}
	public String getPublicKey() throws Exception{
		
		if(keyPairGenerated){
			FileInputStream fis = new FileInputStream(keyPublicPEM);
			byte[] publickeyArray = new byte[fis.available()];
			fis.read(publickeyArray);
			fis.close();
			return new String(publickeyArray);
		}
		return null;
	}
	/*public static void main(String []args) throws Exception {
		KeyPairStore kp = new KeyPairStore();
		kp.generateKeyPair(2048, "RSA");
	}*/
}
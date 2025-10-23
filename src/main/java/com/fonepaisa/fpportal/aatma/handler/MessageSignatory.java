package com.fonepaisa.fpportal.aatma.handler;

import java.io.IOException;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.Signature;
import java.security.SignatureException;
import java.util.Formatter;

import org.apache.log4j.Logger;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.persistence.SecureStoreHandler;
import com.fonepaisa.portal.exception.PortalException;



public class MessageSignatory {
	static Logger log = Logger.getLogger(MessageSignatory.class.getName());
	private PrivateKey privateKey;
     private String bytesToHexString(byte[] bytes) {
     StringBuilder sb = new StringBuilder(bytes.length * 2);

        Formatter formatter = new Formatter(sb);
        for (byte b : bytes) {
                formatter.format("%02x", b);
        }
        formatter.close();
        return sb.toString();
    }
     private byte[] signUsingPrivateKey(String message) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException  {
        //returns byte array encrypted with key

        Signature sign = Signature.getInstance("SHA512withRSA");
        sign.initSign(privateKey);
        sign.update(message.getBytes());
        byte[] signatureBytes = sign.sign();
        return signatureBytes;
    }

    public String generateHashForMessage(String message, UautDAO uautDAO) throws GeneralSecurityException, IOException, PortalException {
    	SecureStoreHandler secureStoreHandler = new SecureStoreHandler();
        loadPrivatePublicKeys(secureStoreHandler.fetchSignKey(uautDAO));
        byte[] hashBytes=signUsingPrivateKey(message);
        return bytesToHexString(hashBytes);
    }
    
    public String generateHashForMessage(String message,String privKey) throws GeneralSecurityException, IOException, PortalException {
    	   
        loadPrivatePublicKeys(privKey);
        byte[] hashBytes=signUsingPrivateKey(message);
        return bytesToHexString(hashBytes);
    }
    private void loadPrivatePublicKeys(String inpPrivateKey) throws IOException {
    	String privateKeyStr=inpPrivateKey;
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        @SuppressWarnings("resource")
		PEMParser parser = new PEMParser(new StringReader(privateKeyStr));
        PEMKeyPair pemPair = (PEMKeyPair)parser.readObject();
        KeyPair keyPair = new JcaPEMKeyConverter().setProvider("BC").getKeyPair(pemPair);
        privateKey = keyPair.getPrivate();
   }
    
    public static String custom_hasher(String data , String secret ) throws NoSuchAlgorithmException, UnsupportedEncodingException{

        /*Msg Hash Logic 
    	*
    	*                    hash loop 1                          loop 2                              loop 3
    	*rrn+merchId+fileName+(secret/3)--toHexaDecimal-->o/p + (secret/3) --toHexaDecimal--> o/p + (secret/3) --toHexaDecimal--> Msg_Hash 
    	*					   1st part                          2nd Part			                  3rd Part
    	*/
    	
    	int strLen = secret.length();
    	for(int i =0 ; i < 2 ; i++){
    log.info(data);
    	if(strLen == (i+1)*(strLen/3)){
    			data = data+data+secret.substring(i*(strLen/3));
    		}else{
    			data = data+data+secret.substring(i*(strLen/3) , (i+1)*(strLen/3)); 
    		    
    		}
    	}
    	
    	log.info(data);
    	byte arr[] =generateHash(data.getBytes("UTF-8") , "SHA-1");
    	return bytesToHexString1(arr);
    }
    
	private static String bytesToHexString1(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        log.info(sb);
           Formatter formatter = new Formatter(sb);
           for (byte b : bytes) {
                   formatter.format("%02x", b);
           }
           formatter.close();
           log.info(sb);
           return sb.toString();
       }
	public static byte[] generateHash(byte[] message, String hashalg) throws NoSuchAlgorithmException {
		try{MessageDigest md = MessageDigest.getInstance(hashalg);

		message = md.digest(message);
		return message;
		}catch(Exception e){} return "".getBytes();
    }
}


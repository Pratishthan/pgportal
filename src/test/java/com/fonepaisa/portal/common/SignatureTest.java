package com.fonepaisa.portal.common;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.X509EncodedKeySpec;

import org.junit.Test;
class SignatureTest{
@Test
	public static void main(String args[]) {
    	PublicKey public_key = null;
		try {
			public_key = PublicKeyReader.get("D:/Downloads/fonepaisa_public_key (3).pem");
			System.out.println(public_key.getAlgorithm());
	    	System.out.println(public_key.getFormat());
	    	System.out.println(public_key.getEncoded());
	    	System.out.println(public_key.toString());
		} catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} 
    	
    	try {
			Signature sig = Signature.getInstance("RSA");
			sig.initVerify(public_key);
			
	        sig.update("9c77344a901ca236f18ce0e6e5a91ee0f8438133355c4b2a1a602d8d32eb9c706c49b217cee38d2757b7db44049f18d9af06af0a26bfb6455317f30bde4bd98ae1d5a3db6f2140546c5f1453220e7317ce4aa48ec50658b3e416242118a5356dc03186a86373bdd5d1b3c398658597abc01cca7550df1a8a8a3a9a90fc4d2730".getBytes());
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SignatureException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InvalidKeyException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
	}
	public static PublicKey getKey(String key){
	    try{
	    	byte publicKeyBytes[] = key.getBytes(); 
	    	KeyFactory keyFactory = KeyFactory.getInstance("RSA"); 
	    	X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(publicKeyBytes); 
	    	PublicKey publicKey = keyFactory.generatePublic(publicKeySpec);
	    }
	    catch(Exception e){
	        e.printStackTrace();
	    }
	
	    return null;
	}
}
package com.fonepaisa.portal.security;
import java.io.IOException;
import java.io.StringReader;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Security;
import java.security.spec.X509EncodedKeySpec;
import java.util.Formatter;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.util.io.pem.PemReader;




public class Encryptor {
	static MessageDigest digest=null;   
	protected final static Log logger = LogFactory.getLog(Encryptor.class);

	
	private static String encodeBASE64(byte[] bytes)
	{
		// BASE64Encoder b64 = new BASE64Encoder();
		// return b64.encode(bytes, false);
		return Base64.encodeBase64String(bytes);
	}
	public static String encrypt(String text, PublicKey key) throws Exception
	{
		String encryptedText;

		byte[] cipherText = encrypt(text.getBytes("UTF8"),key);
		encryptedText = encodeBASE64(cipherText);
		return encryptedText;
	}
	public static byte[] encrypt(byte[] text, PublicKey key) throws Exception
	{
		byte[] cipherText = null;
		//
		// get an RSA cipher object and print the provider
		Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
		// encrypt the plaintext using the public key
		cipher.init(Cipher.ENCRYPT_MODE, key);
		cipherText = cipher.doFinal(text);
		return cipherText;
	}

	public static String getEncryptedData(String input,String publicKey) {
		try {
			String  cipherText = "";
			try {
				KeyFactory keyFactory = KeyFactory.getInstance("RSA" );

				PemReader reader = new PemReader(new StringReader(publicKey));
				byte[] pubKey = reader.readPemObject().getContent();
				X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec( pubKey );
				PublicKey key= keyFactory.generatePublic(publicKeySpec);
				cipherText = encrypt(input,(PublicKey)key);
			} catch (Exception e) {
				e.printStackTrace();
			}
			return cipherText;
		}
		catch (Exception e){
			e.printStackTrace();
		}
		return null;
	}
	private static String bytesToHexString(byte[] bytes) {
		StringBuilder sb = new StringBuilder(bytes.length * 2);

		Formatter formatter = new Formatter(sb);
		for (byte b : bytes) {
			formatter.format("%02x", b);
		}
		formatter.close();
		return sb.toString();
	}
	private static byte[] generateSHA256Hash(byte[] message) {
		if(digest==null){
			try {
				digest = MessageDigest.getInstance("SHA-256");
			} catch (NoSuchAlgorithmException e1) {
				e1.printStackTrace();
			}
		}
		digest.reset();
		return digest.digest(message);
	}
	public static String passwordHash(String password){

		byte[] tmp=generateSHA256Hash(password.getBytes());
		return bytesToHexString(tmp);
	}

	private static String getfinalphrase(String phrase) {
		String temp="__"+phrase+"__";

		return passwordHash(temp);
	}
	public static String encryptKey(String input,String phrase) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, IOException{
		//Decrypt key...  
		//  1. Get final phrase
		//salt="5c84781d7fdfe633f2b8b0214b29e4343d60545e";
		String spassphrase=getfinalphrase(phrase);
		Cipher aesEAB = Cipher.getInstance("AES/ECB/PKCS5Padding");
		MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
		final byte[][] keyAndIV = OpenSSLDecryptor.EVP_BytesToKey(256/Byte.SIZE,0, sha1, null, spassphrase.getBytes(),1);

		SecretKeySpec key = new SecretKeySpec(keyAndIV[0], "AES");
		aesEAB.init(Cipher.ENCRYPT_MODE,key);
		byte[] privateKeyStr = aesEAB.doFinal(input.getBytes());
		return Base64.encodeBase64String(privateKeyStr);
	}
	
	public static String decryptKey(String phrase,String encryptedText) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, IOException{
		//Decrypt key...  
		//  1. Get final phrase
		//salt="5c84781d7fdfe633f2b8b0214b29e4343d60545e";
		String spassphrase=getfinalphrase(phrase);
		
		Cipher aesEAB = Cipher.getInstance("AES/ECB/PKCS5Padding");
		MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
		final byte[][] keyAndIV = OpenSSLDecryptor.EVP_BytesToKey(256/Byte.SIZE,0, sha1, null, spassphrase.getBytes(),1);

		SecretKeySpec key = new SecretKeySpec(keyAndIV[0], "AES");
		aesEAB.init(Cipher.DECRYPT_MODE,key);
		byte[] privateKeyBytes=aesEAB.doFinal(Base64.decodeBase64(encryptedText));
		return new String(privateKeyBytes);
	}
	private static String decryptData(String input,String spassphrase,String encryptedText) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, IOException{
		//Decrypt key...  
		//  1. Get final phrase
		//salt="5c84781d7fdfe633f2b8b0214b29e4343d60545e";

		Cipher aesEAB = Cipher.getInstance("AES/ECB/PKCS5Padding");
		MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
		final byte[][] keyAndIV = OpenSSLDecryptor.EVP_BytesToKey(256/Byte.SIZE,0, sha1, null, spassphrase.getBytes(),1);

		SecretKeySpec key = new SecretKeySpec(keyAndIV[0], "AES");
		aesEAB.init(Cipher.DECRYPT_MODE,key);
		byte[] privateKeyBytes=aesEAB.doFinal(Base64.decodeBase64(encryptedText));
		String privateKeyStr = new String(privateKeyBytes);

		Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
		@SuppressWarnings("resource")
		PEMParser parser = new PEMParser(new StringReader(privateKeyStr));
		PEMKeyPair pemPair = (PEMKeyPair)parser.readObject();
		KeyPair keyPair = new JcaPEMKeyConverter().setProvider("BC").getKeyPair(pemPair);
		PrivateKey privateKey = keyPair.getPrivate();
		Cipher rsa = Cipher.getInstance("RSA/ECB/PKCS1Padding");
		rsa.init(Cipher.DECRYPT_MODE, privateKey);
		return new String(rsa.doFinal(Base64.decodeBase64(input.getBytes())));

	}
	/*
	public static String decryptData(String input) throws FileNotFoundException, IOException, ParseException, NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
		
		String phrase = (String) decryptParams.get("phrase");
		String encryptedText = (String) decryptParams.get("privkey");
		String spassphrase=getfinalphrase(phrase);
		return decryptData(input,spassphrase,encryptedText);
		
	}
	*/

}



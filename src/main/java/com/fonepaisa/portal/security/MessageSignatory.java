package com.fonepaisa.portal.security;

import java.io.IOException;
import java.io.StringReader;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Security;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Formatter;

import org.bouncycastle.util.encoders.Hex;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.util.io.pem.PemReader;

import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.db.core.Pg_Secure;


public class MessageSignatory {
	//static Logger log = Logger.getLogger(MessageSignatory.class.getName());
	private PrivateKey privateKey;
	private PublicKey publicKey;
     private String bytesToHexString(byte[] bytes) {
     StringBuilder sb = new StringBuilder(bytes.length * 2);

        Formatter formatter = new Formatter(sb);
        for (byte b : bytes) {
                formatter.format("%02x", b);
        }
        formatter.close();
        return sb.toString();
    }
     private byte[] signUsingPrivateKey(String algorithm,String message) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException  {
        //returns byte array encrypted with key

        Signature sign = Signature.getInstance(algorithm);
        sign.initSign(privateKey);
        sign.update(message.getBytes());
        byte[] signatureBytes = sign.sign();
        return signatureBytes;
    }
    public String generateHashForMessage(String message,String privKey) throws GeneralSecurityException, IOException {
    	   
        loadPrivatePublicKeys(privKey);
        byte[] hashBytes=signUsingPrivateKey("SHA1withRSA",message);
        return bytesToHexString(hashBytes);
    }
    public String generateSha2HashForMessage(String message,String privKey) throws GeneralSecurityException, IOException {
 	   
        loadPrivatePublicKeys(privKey);
        byte[] hashBytes=signUsingPrivateKey("SHA512withRSA",message);
        return bytesToHexString(hashBytes);
    }
    private void loadPrivatePublicKeys(String inpPrivateKey) throws IOException {
    	String privateKeyStr = inpPrivateKey;
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        @SuppressWarnings("resource")
		PEMParser parser = new PEMParser(new StringReader(privateKeyStr));
        PEMKeyPair pemPair = (PEMKeyPair)parser.readObject();
        KeyPair keyPair = new JcaPEMKeyConverter().setProvider("BC").getKeyPair(pemPair);
        privateKey = keyPair.getPrivate();
   }
    public String generateHashForMessage(PortalSession portalSession,String message)
			throws GeneralSecurityException, IOException{
		loadPrivatePublicKeys(Pg_Secure.getSelfSignKey(portalSession));
		byte[] hashBytes = signUsingPrivateKey(message);
		return bytesToHexString(hashBytes);
	}
    private byte[] signUsingPrivateKey(String message) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException  {
        Signature sign = Signature.getInstance("SHA512withRSA");
        sign.initSign(privateKey);
        sign.update(message.getBytes());
        byte[] signatureBytes = sign.sign();
        return signatureBytes;
    }
	public static boolean verify(PortalSession portalSession, String signature, String hashinput) throws NoSuchAlgorithmException, IOException, InvalidKeySpecException, InvalidKeyException, SignatureException{
		KeyFactory keyFactory = KeyFactory.getInstance("RSA" );
        PemReader reader = new PemReader(new StringReader( Pg_Secure.getSelfPublicKey(portalSession) ) );
        byte[] pubKey = reader.readPemObject().getContent(  );
        X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec( pubKey );
        PublicKey publicKey= keyFactory.generatePublic(publicKeySpec);
        Signature sig = Signature.getInstance("SHA512withRSA" );
        sig.initVerify( publicKey );
        final byte[] bytes = Hex.decode(signature);
        sig.update(hashinput.getBytes());
        return sig.verify(bytes);
    }
}

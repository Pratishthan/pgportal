package com.fonepaisa.portal.security;

import java.io.IOException;
import java.io.StringWriter;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.sql.Date;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import org.apache.log4j.Logger;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.DBUtil;
import com.fonepaisa.portal.common.FrameWorkConstants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.UploadConstants;
import com.fonepaisa.portal.db.core.IIT;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.exception.PortalException;

public class KeyGenerator {
	static Logger logger = Logger.getLogger(KeyGenerator.class);
	private static String getEncryptedPrivPemKey(String instnId,PrivateKey privKey) throws IOException, InvalidKeyException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException{
		StringWriter strWriter = new StringWriter();
		JcaPEMWriter pemWriter = new JcaPEMWriter(strWriter);
		pemWriter.writeObject(privKey);
		pemWriter.close();
		return Encryptor.encryptKey(new String(strWriter.getBuffer()), instnId);

	}
	private static String getPubPemKey(PublicKey pubKey) throws IOException, InvalidKeyException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException{
		StringWriter strWriter = new StringWriter();
		JcaPEMWriter pemWriter = new JcaPEMWriter(strWriter);
		pemWriter.writeObject(pubKey);
		pemWriter.close();
		return new String(strWriter.getBuffer());

	}
	public static JSONObject generateKeyPair(PortalSession portalSession,String progId,CommonRequestDTO request)throws PortalException{
		KeyPairGenerator generator;

		try {
			JSONObject setupJson = new JSONObject();
			generator = KeyPairGenerator.getInstance("RSA");
			generator.initialize(2048);
			KeyPair pair = generator.genKeyPair();
			PublicKey pubKey = pair.getPublic();
			PrivateKey privKey = pair.getPrivate();
			setupJson.put("key", getEncryptedPrivPemKey(request.getInstn_id(),privKey));
			String pubKeyStr=getPubPemKey(pubKey);
			boolean newRec=false;
			IIT iit= IIT.fetchRec(portalSession, request.getInstn_id(),progId);
			if (iit == null){
				newRec=true;
				iit = new IIT();
				iit.setCreated_by(CommonUtil.getCurrentUser(request));
				iit.setCreated_at(new Date(System.currentTimeMillis()));
				iit.setMod_count(0);		
			}
			iit.setInstn_id(request.getInstn_id());
			iit.setInterface_prog_id(UploadConstants.UPLOAD_CLIENT);
			iit.setInterface_public_key(pubKeyStr);
			iit.setMod_count(iit.getMod_count()+1);
			iit.setKey_expiry_date(new Date(CommonUtil.getHighDate().getTime()));
			iit.setLast_edited_by(CommonUtil.getCurrentUser(request));
			iit.setLast_edited_at(new Date(System.currentTimeMillis()));
			if (newRec){
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, iit,Constants.INSERT);

			}
			else {
				DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, iit,Constants.MODIFY);
			}
			return setupJson;
		}
		catch (NoSuchAlgorithmException | IOException | InvalidKeyException | NoSuchPaddingException | IllegalBlockSizeException | BadPaddingException e) {
			logger.info(LoggerUtil.getStackTrace(e, portalSession));
			throw new PortalException(PortalException.UNABLE_TO_GENERATE_KEY);
		}

	}
}

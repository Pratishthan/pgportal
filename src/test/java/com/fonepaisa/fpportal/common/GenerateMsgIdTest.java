package com.fonepaisa.fpportal.common;

import static org.junit.Assert.*;
import java.math.BigDecimal;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.junit.Test;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.TypeConstants;


public class GenerateMsgIdTest {

	@Test
	public void testBigDecimalSum() {
		BigDecimal a = new BigDecimal(1);
		BigDecimal b = new BigDecimal(10.192);
		BigDecimal c = new BigDecimal(1);
		System.out.println(a.add(b).add(c).doubleValue());
	}
	
	@Test
	public void intimationSimulate() {
		String xmlMsgReq = "<IECRequest> <Transaction> <Request_ID>524875</Request_ID> <CHALLAN_CODE>MDOCK</CHALLAN_CODE> <CHALLAN_NO>9869018733</CHALLAN_NO> <Client_AccountNo>251235251235</Client_AccountNo> <Client_Name>MAZGAON DOCK LIMITED</Client_Name> <Amount>5000.00</Amount> <Remitter_Name>MAHFUJ ENTERPRISES</Remitter_Name> <Remitter_AccountNo>01122700000824</Remitter_AccountNo> <Remitter_IFSC>DCBL0000011</Remitter_IFSC> <Remitter_Bank>DEVELOPMENT CREDIT BANK LIMITED</Remitter_Bank> <Remitter_Branch /> <Remitter_UTR>SDC10629791</Remitter_UTR> <Pay_Method>NEFT</Pay_Method> <Credit_AccountNo>ZMDOCK9869018733</Credit_AccountNo> <Inward_Ref_Num>000137706679</Inward_Ref_Num> <Credit_Time>29-06-2018 11:07:00</Credit_Time> <Reserve1 /> <Reserve2 /> <Reserve3 /> <Reserve4 /> <IEC_Status>N </IEC_Status> <VIRTUAL_ACNO>ZMDOCK9869018733</VIRTUAL_ACNO> </Transaction> </IECRequest>";
		System.out.println("XML Request "+xmlMsgReq);
    	String finalStr = "<InputRequest><EncTran>";
    	String genString = "4d89g13j4j91j27c582ji693";
    	String constants = "IBLROCKS";
    	String encMsg	 = "";
    	byte[] plainMessage =  xmlMsgReq.getBytes();
		byte[] tdesKeyData = genString.getBytes();
		byte[] tempIv = constants.getBytes();
		try{
			Cipher c3des = Cipher.getInstance("DESede/CBC/PKCS5Padding");
			SecretKeySpec    myKey = new SecretKeySpec(tdesKeyData, "DESede");
			IvParameterSpec ivspec = new IvParameterSpec(tempIv);
			c3des.init(Cipher.ENCRYPT_MODE, myKey, ivspec);
			byte[] cipherText = c3des.doFinal(plainMessage);
			encMsg = Base64.encodeBase64String(cipherText);
			System.out.println("enc Msg "+encMsg);
			finalStr += encMsg+"</EncTran><MsgHash>";
			String strSecretKey  = "IBL_$123";
			Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
			SecretKeySpec secret_key = new SecretKeySpec(strSecretKey.getBytes(), "HmacSHA256");
			sha256_HMAC.init(secret_key);
			String hash = Base64.encodeBase64String(sha256_HMAC.doFinal(xmlMsgReq.getBytes()));
			System.out.println("hash Msg "+hash);
			finalStr += hash+"</MsgHash></InputRequest>";
			System.out.println("req XML "+finalStr);
			/*String responseFromInt  = intimationController.intimate(finalStr, "IBL");
			System.out.println("resp XML "+responseFromInt);
			Pattern EncResp = Pattern.compile("<EncResp>(\\S+)</EncResp>");
	        Matcher ERm = EncResp.matcher(responseFromInt);
	        if (ERm.find()){
	        		System.out.println("found parttern to decompile");
	                String fin_out = ERm.group(1);
	                byte[] encData = Base64.decodeBase64(fin_out.getBytes());
	        		Cipher decipher = Cipher.getInstance("DESede/CBC/PKCS5Padding");
	        		decipher.init(Cipher.DECRYPT_MODE, myKey, ivspec);
	        		byte[] plainText = decipher.doFinal(encData);
	        		String decryptedResp = new String(plainText);
	        		System.out.println("decrypted text "+decryptedResp);
	        		req.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
	        		req.setResp_msg(decryptedResp);
	        }else{
	        		System.out.println("failed to find parttern to decompile");
	            	 req.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		        	 req.setResp_msg("failed to find enc msg from the following "+responseFromInt);
	        }*/
		}
		catch(Throwable e){
			e.printStackTrace();
			//req.setResp_code("7999");
    		//req.setResp_msg("SYSTEM ERROR!!!!!");
		}
    	
	}
	public void testGenerate() {
		
		String msgId=GenerateMsgId.generate();
		System.out.println("Msg Id"+msgId);
	}
}

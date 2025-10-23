package com.fonepaisa.fpportal.plugin.IBL.util;

import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.Assert;
import org.junit.Test;

public class IBLUtilTest {
	@Test
	public void encryptTest() {
//		String message = "<IECRequest><Transaction><Request_ID>1001</Request ID><CHALLAN_CODE> DDAUT </CHALLAN_CODE><CHALLAN_NO> 90055445 </CHALLAN_NO><Client_AccountNo> 200999777895 </Client_AccountNo><Client_ Name>DELHI DEVELOPMENT AUTHORITY</Client_ Name><Amount >100</Amount ><Remitter_Name>Ashok Jain</Remitter_Name><Remitter_AccountNo>211201601000471</Remitter_AccountNo><Remitter_IFSC>CORP0000920</Remitter_IFSC><Remitter_Bank>CORPORATION BANK</Remitter_Bank><Remitter_Branch>Mumbai</Remitter_Branch><Remitter_UTR >CORPR92015061921120002</Remitter_UTR ><Pay_Method>NEFT</Pay_Method><Credit_AccountNo>ZDDAUT90055445</Credit_AccountNo><Inward_Ref_Num>000031877408</Inward_Ref_Num><Credit_Time>19-06-2015 15:18:16</Credit_Time><Reserve1></Reserve1><reserve2></reserve2><reserve3></reserve3><reserve4></reserve4></Transaction><Transaction><Request_ID>1002</Request ID><CHALLAN_CODE> DDAUT </CHALLAN_CODE><CHALLAN_NO> 90055446</CHALLAN_NO><Client_AccountNo> 200999777895 </Client_AccountNo><Client_ Name>DELHI DEVELOPMENT AUTHORITY</Client_ Name><Amount >100</Amount ><Remitter_Name>Vishal Malhotra</Remitter_Name><Remitter_AccountNo>211201601000471</Remitter_AccountNo><Remitter_IFSC>CORP0000920</Remitter_IFSC><Remitter_Bank>CORPORATION BANK</Remitter_Bank><Remitter_Branch>Mumbai</Remitter_Branch><Remitter_UTR >CORPR92015061921120004</Remitter_UTR ><Pay_Method>NEFT</Pay_Method><Credit_AccountNo>ZDDAUT90055446</Credit_AccountNo><Inward_Ref_Num>000031877409</Inward_Ref_Num><Credit_Time>19-06-2015 15:20:16</Credit_Time><Reserve1></Reserve1><reserve2></reserve2><reserve3></reserve3><reserve4></reserve4></Transaction> </IECRequest >";
		String message = "<IECRequest> <Transaction> <Request_ID>1002</Request_ID> <CHALLAN_CODE>TRNEA</CHALLAN_CODE> <CHALLAN_NO>DEALER01</CHALLAN_NO> <Client_AccountNo>1234567890123457</Client_AccountNo> <Client_Name>Dealer Name</Client_Name> <Amount>100</Amount> <Remitter_Name>Ashok Jain</Remitter_Name> <Remitter_AccountNo>211201601000471</Remitter_AccountNo> <Remitter_IFSC>CORP0000920</Remitter_IFSC> <Remitter_Bank>CORPORATION BANK</Remitter_Bank> <Remitter_Branch>Mumbai</Remitter_Branch> <Remitter_UTR >CORPR92015061921120002</Remitter_UTR > <Pay_Method>NEFT</Pay_Method> <Credit_AccountNo>ZTRNEADEALER01</Credit_AccountNo> <Inward_Ref_Num>000031877408</Inward_Ref_Num> <Credit_Time>19-06-2015 15:18:16</Credit_Time> <Reserve1></Reserve1> <reserve2></reserve2> <reserve3></reserve3> <reserve4></reserve4> </Transaction> <Transaction> <Request_ID>1003</Request_ID> <CHALLAN_CODE>TRNEA</CHALLAN_CODE> <CHALLAN_NO>DEALER01</CHALLAN_NO> <Client_AccountNo>1234567890123457</Client_AccountNo> <Client_Name>Dealer Name</Client_Name> <Amount>100</Amount> <Remitter_Name>Ashok Jain</Remitter_Name> <Remitter_AccountNo>211201601000471</Remitter_AccountNo> <Remitter_IFSC>CORP0000920</Remitter_IFSC> <Remitter_Bank>CORPORATION BANK</Remitter_Bank> <Remitter_Branch>Mumbai</Remitter_Branch> <Remitter_UTR >CORPR92015061921120002</Remitter_UTR > <Pay_Method>NEFT</Pay_Method> <Credit_AccountNo>ZTRNEADEALER01</Credit_AccountNo> <Inward_Ref_Num>000031877408</Inward_Ref_Num> <Credit_Time>19-06-2015 15:18:16</Credit_Time> <Reserve1></Reserve1> <reserve2></reserve2> <reserve3></reserve3> <reserve4></reserve4> </Transaction> </IECRequest >";
		String encMessage=IBLUtil.encryptMessage(message,"4d89g13j4j91j27c582ji693","IBLROCKS");
		System.out.println("ENCRYPTED MESSAGE"+encMessage);
	}
	
	@Test
	public void decryptTest() {
		String encMessage = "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";
		String message=IBLUtil.getDecryptMessage(encMessage,"4d89g13j4j91j27c582ji693","IBLROCKS");
		System.out.println("DECRYPTED_MESSAGE"+message);
	}
	
	
	@Test
	public void hashString() {
	
		String message = "<IECRequest> <Transaction> <Request_ID>1002</Request_ID> <CHALLAN_CODE>TRNEA</CHALLAN_CODE> <CHALLAN_NO>DEALER01</CHALLAN_NO> <Client_AccountNo>1234567890123457</Client_AccountNo> <Client_Name>Dealer Name</Client_Name> <Amount>100</Amount> <Remitter_Name>Ashok Jain</Remitter_Name> <Remitter_AccountNo>211201601000471</Remitter_AccountNo> <Remitter_IFSC>CORP0000920</Remitter_IFSC> <Remitter_Bank>CORPORATION BANK</Remitter_Bank> <Remitter_Branch>Mumbai</Remitter_Branch> <Remitter_UTR >CORPR92015061921120002</Remitter_UTR > <Pay_Method>NEFT</Pay_Method> <Credit_AccountNo>ZTRNEADEALER01</Credit_AccountNo> <Inward_Ref_Num>000031877408</Inward_Ref_Num> <Credit_Time>19-06-2015 15:18:16</Credit_Time> <Reserve1></Reserve1> <reserve2></reserve2> <reserve3></reserve3> <reserve4></reserve4> </Transaction> <Transaction> <Request_ID>1003</Request_ID> <CHALLAN_CODE>TRNEA</CHALLAN_CODE> <CHALLAN_NO>DEALER01</CHALLAN_NO> <Client_AccountNo>1234567890123457</Client_AccountNo> <Client_Name>Dealer Name</Client_Name> <Amount>100</Amount> <Remitter_Name>Ashok Jain</Remitter_Name> <Remitter_AccountNo>211201601000471</Remitter_AccountNo> <Remitter_IFSC>CORP0000920</Remitter_IFSC> <Remitter_Bank>CORPORATION BANK</Remitter_Bank> <Remitter_Branch>Mumbai</Remitter_Branch> <Remitter_UTR >CORPR92015061921120002</Remitter_UTR > <Pay_Method>NEFT</Pay_Method> <Credit_AccountNo>ZTRNEADEALER01</Credit_AccountNo> <Inward_Ref_Num>000031877408</Inward_Ref_Num> <Credit_Time>19-06-2015 15:18:16</Credit_Time> <Reserve1></Reserve1> <reserve2></reserve2> <reserve3></reserve3> <reserve4></reserve4> </Transaction> </IECRequest >";
		String hashMessage=IBLUtil.getHashedSecretKey(message,"IBL_$123");
		if (hashMessage.equalsIgnoreCase("iPjQ5Kkls6QivrsjLLXPs1m+ebbrJ6/XgUsPHFZ77qo=") ==true){
			System.out.println("HASH_MESSAGE"+hashMessage);
		}
		else{
			System.out.println("HASH_MESSAGE"+hashMessage);
			Assert.fail("Invalid Hash Message ["+hashMessage+"]");
		}
	}
	
	@Test
	public void decryptResponse() {
		String encMessage = "rlvhmwXb4qjmMS0l9lGTBISzjwSzGs+SRUUDNEgOJ5UE+odkNTF/1vywtJx2S7CyOCMbHVcwwzc9M+0qIECRuh8htcYRqGGbcSzwtbG+OCk7aevQtwSLoacEmUQJdW0z6KaeIa/uz8/5Z4xdDIVuSkxpWmB5IqpUgCK9eM+wC3HroI9UNSAO6g54ivJPX/qtlRWYa2W8hNXLKrunxFe8oDFe33g8MHiIYIEsLTt86bzPAIU+BHvu3lK+O0n3qKx7DZI6gK/ob5H50/iZeEmKMnZJFZLHHwU9UwxBb7Ez86tEQHeZuOgYy46IPj9Jd114ZJV+kpysPRHAxvpog73pM27Tt4gfktgre+Ia85P6GAdqQ/fbUhIVDO0odYEag0R12aW2kfnZ6pdxdZa78AxoowdnBd5+cLPTgwPlgVtaXCvod2l5rfR9qh+DrHgjNBPYtlIHbY9SjhqYYPCmf96AtLvki56cNe7Ke/LLHHH+fKWB7ZR0YGmZoEZI+ycMAtTA";
		String message=IBLUtil.getDecryptMessage(encMessage,"4d89g13j4j91j27c582ji693","IBLROCKS");
		System.out.println("DECRYPTED RESPONSE MESSAGE"+message);
		String hashMessage=IBLUtil.getHashedSecretKey(message,"IBL_$123");
		if (hashMessage.equalsIgnoreCase("zn6CV0kGnVJM79pVmDJS5qTBdlrhUjlyBZFMR7WfgoE=") ==true){
			System.out.println("HASH MESSAGE MATCHES");
		}
		else{
			Assert.fail("Invalid Hash Message");
		}
	}
	
	

}

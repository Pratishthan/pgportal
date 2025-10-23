package com.fonepaisa.fpportal.plugin.IBL.util;

import java.io.StringReader;
import java.io.StringWriter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.commons.codec.binary.Base64;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dto.PaymentIntimationDTO;
import com.fonepaisa.fpportal.vo.BankIntimationVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.exception.PortalException;

@SuppressWarnings("unused")
public class IBLUtil {

	private static final String IECResponse = "IECResponse";
	private static final String RequestId = "RequestId";
	private static final String ResponseCode = "ResponseCode";
	private static final String ResponseDesc = "ResponseDesc";
	private static final String ResponseId = "ResponseId";
	private static final String IECREQUEST = "IECREQUEST";
	private static final String TRANSACTION = "Transaction";
	private static final String Request_ID = "Request_ID";
	private static final String CHALLAN_CODE = "CHALLAN_CODE";
	private static final String CHALLAN_NO = "CHALLAN_NO";
	private static final String Client_AccountNo = "Client_AccountNo";
	private static final String Client_Name = "Client_Name";
	private static final String Amount = "Amount";
	private static final String Remitter_Name = "Remitter_Name";
	private static final String Remitter_AccountNo = "Remitter_AccountNo";
	private static final String Remitter_IFSC = "Remitter_IFSC";
	private static final String Remitter_Bank = "Remitter_Bank";
	private static final String Remitter_Branch = "Remitter_Branch";
	private static final String Remitter_UTR = "Remitter_UTR";
	private static final String Pay_Method = "Pay_Method";
	private static final String Credit_AccountNo = "Credit_AccountNo";
	private static final String Inward_Ref_Num = "Inward_Ref_Num";
	private static final String Credit_Time = "Credit_Time";
	private static final String Reserve1 = "Reserve1";
	private static final String reserve2 = "reserve2";
	private static final String reserve3 = "reserve3";
	private static final String reserve4 = "reserve4";
	private static final String bankId = "IBL";
	private static final String CREDIT = "C";
	private static final String RESPONSE_SUCC = "000";
	private static final String RESPONSE_FAIL = "001";
	private static final String SUCCESS = "Success";

	private static final String INPUTREQUEST = "InputRequest";
	private static final String ENCTRAN = "EncTran";
	private static final String MSGHASH = "MsgHash";
	private static final String RESPONSE = "Response";
	private static final String ENCRESP = "EncResp";


	private static String getValue(String tag, Element element) {
		NodeList nodes = element.getElementsByTagName(tag).item(0)
				.getChildNodes();
		if (nodes == null){
			return "";
		}
		Node node = (Node) nodes.item(0);
		if ((node == null) || (node.getNodeValue() == null)) {
			return "";
		}
		return node.getNodeValue().trim();
	}

	public static void setDateTime(ProcessPaymentVO processPaymentVO,
			String dateTime) {
		if (dateTime == null || dateTime.isEmpty() == true) {
			processPaymentVO.setTime("");
			processPaymentVO.setDate("");
			return;
		}
		SimpleDateFormat sdfSource = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
		// parse the string into Date object
		Date date;
		try {
			date = sdfSource.parse(dateTime);
		} catch (ParseException e) {
			e.printStackTrace();
			date= new Date();
		}
		SimpleDateFormat sdfDate = new SimpleDateFormat("MMdd");
		SimpleDateFormat sdfTime = new SimpleDateFormat("HHmmss");
		processPaymentVO.setDate(sdfDate.format(date));
		processPaymentVO.setTime(sdfTime.format(date));

		return;
	}

	public static void convertRequestMsgToPaymentIntimationDTO(
			PaymentIntimationDTO paymentIntimationDTO, String inputMsg) throws Exception {

		DocumentBuilder db;
		try {
			db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
			Document doc;
			doc = db.parse(new InputSource(new StringReader(inputMsg)));
			doc.getDocumentElement().normalize();
			ArrayList<BankIntimationVO> bankIntimationList = new<BankIntimationVO> ArrayList();

			NodeList nodes = doc.getElementsByTagName(IBLUtil.TRANSACTION);
			for (int i = 0; i < nodes.getLength(); i++) {
				Node node = nodes.item(i);

				if (node.getNodeType() == Node.ELEMENT_NODE) {
					Element elem = (Element) node;
					BankIntimationVO bankIntimationVO = new BankIntimationVO();
					bankIntimationVO.setBankAcct(IBLUtil.getValue(IBLUtil.Client_AccountNo, elem));
					bankIntimationVO.setBankId(IBLUtil.bankId);
					bankIntimationVO.setVirtualId(IBLUtil.getValue(IBLUtil.CHALLAN_CODE, elem));
					bankIntimationVO.setBankMsgVirtualAcct(IBLUtil.getValue(IBLUtil.Credit_AccountNo, elem));
					bankIntimationVO.setVirtual_Acct(IBLUtil.getValue(IBLUtil.CHALLAN_NO, elem));
					ProcessPaymentVO processPaymentVo = new ProcessPaymentVO();
					
					processPaymentVo.setMsgType(AATMAConstants.ORIGINATING_MESSAGE);
				
					processPaymentVo.setInstnId(IBLUtil.bankId);
					try {
						processPaymentVo.setTotal(Double.valueOf(IBLUtil.getValue(IBLUtil.Amount, elem)));
					}
					catch(Exception e){
						e.printStackTrace();
						processPaymentVo.setTotal(0.0);
					}
					String dateTime = IBLUtil.getValue(IBLUtil.Credit_Time,elem);
					IBLUtil.setDateTime(processPaymentVo, dateTime);
					processPaymentVo.setCrncy(AATMAConstants.HOME_CRNCY);

					ArrayList<PayerDetailsVO> payerList = new ArrayList<PayerDetailsVO>();
					PayerDetailsVO payerDetail = new PayerDetailsVO();
					payerDetail.setAddressType(AATMAConstants.BANK_ACCOUNT);
					payerDetail
					.setAddress(IBLUtil.getValue(IBLUtil.Remitter_IFSC,elem)
							+ "#"
							+ IBLUtil.getValue(
									IBLUtil.Remitter_AccountNo, elem));
					payerDetail.setCrncy(AATMAConstants.HOME_CRNCY);
					payerDetail.setBankId(IBLUtil.getValue(
							IBLUtil.Remitter_IFSC, elem));
					String payerNickName=IBLUtil.getValue(IBLUtil.Remitter_Name, elem);
					payerDetail.setNickName(payerNickName.substring(0,Math.min(payerNickName.length(),30)));
					payerDetail.setAmt(processPaymentVo.getTotal());
					payerDetail.setPgId(IBLUtil.bankId);
					payerDetail.setPgReference(IBLUtil.getValue(
							IBLUtil.Pay_Method, elem)
							+ "/"
							+ IBLUtil.getValue(IBLUtil.Request_ID, elem));
					payerList.add(payerDetail);
					if (bankIntimationVO.getVirtualId().isEmpty() == true) {
						bankIntimationVO.setVirtualId(payerDetail.getAddress());
					}
					processPaymentVo.setPayerList(payerList);
					processPaymentVo.setReference(IBLUtil.getValue(
							IBLUtil.Request_ID, elem));
					bankIntimationVO.setProcessPaymentVO(processPaymentVo);
					bankIntimationList.add(bankIntimationVO);
				}
			}
			paymentIntimationDTO.setBankIntimationList(bankIntimationList);
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}

		return;

	}
	public static void convertRequestMsgToPaymentIntimationDTO(
			PaymentIntimationDTO paymentIntimationDTO) throws Exception {
		if (paymentIntimationDTO.isAuthorize()==false){
			IBLUtil.convertRequestMsgToPaymentIntimationDTO(paymentIntimationDTO, paymentIntimationDTO.getInputMsg());
		}
		else {
			DocumentBuilder db;
			try {
				db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
				Document doc;
				doc = db.parse(new InputSource(new StringReader(paymentIntimationDTO.getInputMsg())));
				doc.getDocumentElement().normalize();	
				/*Encrypted Message*/
				NodeList nodes = doc.getElementsByTagName(IBLUtil.INPUTREQUEST);
				Node node = nodes.item(0);
				if (node.getNodeType() == Node.ELEMENT_NODE) {
					Element elem = (Element) node;
					String encMsg=IBLUtil.getValue(IBLUtil.ENCTRAN, elem);
					String msgHash=IBLUtil.getValue(IBLUtil.MSGHASH,elem);
					String inputMsg="";
					try {
						inputMsg=IBLUtil.getDecryptMessage(encMsg,paymentIntimationDTO.getInstnInterface().getParam1(),paymentIntimationDTO.getInstnInterface().getParam2());
						String inputHash=IBLUtil.getHashedSecretKey(inputMsg,paymentIntimationDTO.getInstnInterface().getParam3());
						if (msgHash.equals(inputHash) != true){
							throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
						}
						IBLUtil.convertRequestMsgToPaymentIntimationDTO(paymentIntimationDTO,inputMsg);						
					}
					catch(Exception e){
						e.printStackTrace();
						throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);

					}
				}

			} catch (Exception e) {
				e.printStackTrace();
				throw e;
			}	
		}
		return;
	}
	public static String prepareResponseMsg(
			PaymentIntimationDTO paymentIntimationDTO) throws TransformerException, ParserConfigurationException {
		DocumentBuilderFactory docFactory = DocumentBuilderFactory
				.newInstance();
		DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
		Document doc = docBuilder.newDocument();
		Element rootElement = doc.createElement(IBLUtil.IECResponse);
		doc.appendChild(rootElement);
		Iterator<BankIntimationVO> itr = paymentIntimationDTO
				.getBankIntimationList().iterator();
		while (itr.hasNext()) {
			BankIntimationVO bankIntimationVO = itr.next();
			Element transaction = doc.createElement(IBLUtil.TRANSACTION);
			Element requestId = doc.createElement(IBLUtil.RequestId);
			requestId.appendChild(doc.createTextNode(bankIntimationVO
					.getProcessPaymentVO().getReference()));
			transaction.appendChild(requestId);
			
			if (bankIntimationVO.getResponseCode() != null
					&& bankIntimationVO.getResponseCode().isEmpty() == false) {
				Element responseId = doc.createElement(IBLUtil.ResponseId);
				responseId.appendChild(doc.createTextNode("ERROR"));
				transaction.appendChild(responseId);
				Element responseCode = doc.createElement(IBLUtil.ResponseCode);
				responseCode.appendChild(doc.createTextNode(bankIntimationVO
						.getResponseCode()));
				transaction.appendChild(responseCode);
				Element responseDesc = doc.createElement(IBLUtil.ResponseDesc);
				responseDesc.appendChild(doc.createTextNode(bankIntimationVO
						.getResponseDesc()));
				transaction.appendChild(responseDesc);
			} else {
				if (bankIntimationVO.getProcessPaymentVO().getResponseCode()
						.equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
					Element responseId = doc.createElement(IBLUtil.ResponseId);
					responseId.appendChild(doc.createTextNode(bankIntimationVO
							.getProcessPaymentVO().getPaymentReference()));
					transaction.appendChild(responseId);
					Element responseCode = doc
							.createElement(IBLUtil.ResponseCode);
					responseCode.appendChild(doc
							.createTextNode(IBLUtil.RESPONSE_SUCC));
					transaction.appendChild(responseCode);
					Element responseDesc = doc
							.createElement(IBLUtil.ResponseDesc);
					responseDesc.appendChild(doc
							.createTextNode(IBLUtil.SUCCESS));
					transaction.appendChild(responseDesc);
				} else {
					Element responseId = doc.createElement(IBLUtil.ResponseId);
					responseId.appendChild(doc.createTextNode("ERROR"));
					transaction.appendChild(responseId);
					Element responseCode = doc
							.createElement(IBLUtil.ResponseCode);
					responseCode.appendChild(doc
							.createTextNode(IBLUtil.RESPONSE_FAIL));
					transaction.appendChild(responseCode);
					Element responseDesc = doc
							.createElement(IBLUtil.ResponseDesc);
					responseDesc.appendChild(doc
							.createTextNode(bankIntimationVO
									.getProcessPaymentVO().getResponseMsg()));
					transaction.appendChild(responseDesc);
				}
			}
			rootElement.appendChild(transaction);
		}
		TransformerFactory tFact = TransformerFactory.newInstance();
		Transformer trans = tFact.newTransformer();

		StringWriter writer = new StringWriter();
		StreamResult result = new StreamResult(writer);
		DOMSource source = new DOMSource(doc);
		trans.transform(source, result);
		
		return writer.toString();

	}
	public static void convertPaymentIntimationDTOToResponseMsg(
			PaymentIntimationDTO paymentIntimationDTO) throws Exception {
		String respMsg=IBLUtil.prepareResponseMsg(paymentIntimationDTO);
		if (paymentIntimationDTO.isAuthorize()==true){
			DocumentBuilderFactory docFactory = DocumentBuilderFactory
					.newInstance();
			DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
			Document doc = docBuilder.newDocument();
			Element rootElement = doc.createElement(IBLUtil.RESPONSE);
			doc.appendChild(rootElement);
			Element response = doc
					.createElement(IBLUtil.ENCRESP);
			response.appendChild(doc
					.createTextNode(IBLUtil.encryptMessage(respMsg, paymentIntimationDTO.getInstnInterface().getParam1(), paymentIntimationDTO.getInstnInterface().getParam2())));
			Element responseHash = doc
					.createElement(IBLUtil.MSGHASH);
			responseHash.appendChild(doc
					.createTextNode(IBLUtil.getHashedSecretKey(respMsg,paymentIntimationDTO.getInstnInterface().getParam3())));
			rootElement.appendChild(response);
			rootElement.appendChild(responseHash);
			TransformerFactory tFact = TransformerFactory.newInstance();
			Transformer trans = tFact.newTransformer();

			StringWriter writer = new StringWriter();
			StreamResult result = new StreamResult(writer);
			DOMSource source = new DOMSource(doc);
			trans.transform(source, result);

			paymentIntimationDTO.setOutputMsg( writer.toString());
		}
		else {
			paymentIntimationDTO.setOutputMsg(respMsg);
		}
		return;
	}
	//For Decrypting String
	public static String getDecryptMessage(String message,String genString,String constants)
	{

		//final String METHOD_NAME = CLASS_NAME+" : getDeSerializedMessage : ";
		byte[] encData = Base64.decodeBase64(message.getBytes());
		byte[] tdesKeyData = genString.getBytes();
		byte[] tempIv = constants.getBytes();
		try{
			Cipher decipher = Cipher.getInstance("DESede/CBC/PKCS5Padding");
			SecretKeySpec myKey = new SecretKeySpec(tdesKeyData, "DESede");
			IvParameterSpec ivspec = new IvParameterSpec(tempIv);
			decipher.init(Cipher.DECRYPT_MODE, myKey, ivspec);
			byte[] plainText = decipher.doFinal(encData);
			return new String(plainText);
		}catch(Throwable e){
			e.printStackTrace();
		}
		return "false";
	}


	//For creating Hash key
	public static String getHashedSecretKey(String message,String secretKey){

		String strSecretKey  = secretKey;
		String processee = message;
		try{
			Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
			SecretKeySpec secret_key = new SecretKeySpec(strSecretKey.getBytes(), "HmacSHA256");
			sha256_HMAC.init(secret_key);
			String hash = Base64.encodeBase64String(sha256_HMAC.doFinal(processee.getBytes()));
			return hash;
		}
		catch(Throwable e){
			e.printStackTrace();
		}
		return "false";

	}

	public static String encryptMessage(String message,String genString, String constants){
		//final String METHOD_NAME = CLASS_NAME+" : getSerializedMessage : ";
		byte[] plainMessage =  message.getBytes();
		byte[] tdesKeyData = genString.getBytes();
		byte[] tempIv = constants.getBytes();
		try{
			Cipher c3des = Cipher.getInstance("DESede/CBC/PKCS5Padding");
			SecretKeySpec    myKey = new SecretKeySpec(tdesKeyData, "DESede");
			IvParameterSpec ivspec = new IvParameterSpec(tempIv);
			c3des.init(Cipher.ENCRYPT_MODE, myKey, ivspec);
			byte[] cipherText = c3des.doFinal(plainMessage);
			return Base64.encodeBase64String(cipherText);
		}
		catch(Throwable e){
			e.printStackTrace();
		}
		return "false";
	}

}

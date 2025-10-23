package com.fonepaisa.fpportal.adaptor.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.Charset;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.methods.RequestBuilder;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;

import com.fonepaisa.fpportal.adaptor.LoginAdaptor;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.persistence.PropertyHandler;
import com.fonepaisa.portal.security.MessageSignatory;
import com.fonepaisa.fpportal.vo.ApiMessageVO;
import com.fonepaisa.fpportal.vo.LoginMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.exception.PortalException;

public class LoginAdaptorImpl implements LoginAdaptor {
	MessageSignatory signatory = new MessageSignatory();
	Logger logger = Logger.getLogger(LoginAdaptorImpl.class);
	@SuppressWarnings("unchecked")
	public JSONArray sendLoginRequest(LoginMessageVO loginMessageVO) throws ParseException, PortalException {
		JSONArray loginArray = new JSONArray();
		loginArray.add(Constants.LOGIN);
		JSONObject loginMessage = new JSONObject();
		loginMessage.put(Constants.NAME, loginMessageVO.getName()); // P - login
		loginMessage.put(Constants.VER,  loginMessageVO.getVer());
		loginMessage.put(Constants.DEVICE_ID, loginMessageVO.getDevice_id());		
		loginMessage.put(Constants.MSG_VER, loginMessageVO.getMsg_ver()); // P -
		loginMessage.put(Constants.MSG_ORIGINATOR, loginMessageVO.getMsg_originator()); // P - W
		loginMessage.put(Constants.MTI, loginMessageVO.getMti()); // P - 0800
		loginMessage.put(Constants.MSG_TYPE, loginMessageVO.getMsg_type()); // P
		loginMessage.put(Constants.TXN_TYPE, loginMessageVO.getTxn_type()); // P
		loginMessage.put(Constants.DATE, loginMessageVO.getDate()); //
		loginMessage.put(Constants.TIME, loginMessageVO.getTime()); //
		loginMessage.put(Constants.STAN, loginMessageVO.getStan()); //
		loginMessage.put(Constants.RRN, loginMessageVO.getRrn()); //
		loginMessage.put(Constants.INSTN_ID, loginMessageVO.getInstn_Id()); // --
		loginMessage.put(Constants.FMT_USER_ID, loginMessageVO.getFmt_user_id()); //
		loginMessage.put(Constants.PASSWORD, loginMessageVO.getPassword()); //
		loginArray.add(loginMessage);
		String messageString = loginArray.toString();
		JSONArray response = sendHttpRequest(messageString);
		return response;
	}

	private JSONArray sendHttpRequest(String messageString)	throws ParseException, PortalException {
		final HttpClientBuilder hcBuilder = HttpClientBuilder.create();
		final RequestBuilder reqBuilder = RequestBuilder.post();
		final RequestConfig.Builder rcBuilder = RequestConfig.custom();
		JSONArray responseArray = new JSONArray();
		PropertyUtil property = new PropertyUtil();
		String configUrl = property.getProperyValue(Constants.AATMA_URL);
		logger.info(configUrl);
		try {
			URL url = new URL(configUrl);
			reqBuilder.setUri(url.toURI());
			HttpClientContext hccContext = HttpClientContext.create();
			// // System.out.println(" Message String before hitting C Layer ::: messageString -- "+ messageString);
			HttpEntity entity = new StringEntity(messageString,	ContentType.APPLICATION_JSON.withCharset(Charset.forName(Constants.UTF8)));
			reqBuilder.setEntity(entity);
			RequestConfig rc = rcBuilder.build();
			reqBuilder.setConfig(rc);
			HttpClient hc = hcBuilder.build();
			HttpUriRequest req = reqBuilder.build();
			HttpResponse response = hc.execute(req, hccContext);
			if (response.getStatusLine().toString().contains("OK") != true) {
			}
			HttpEntity body = response.getEntity();
			InputStream is = body.getContent();
			BufferedReader br = new BufferedReader(new InputStreamReader(is, Charset.forName(Constants.UTF8)));
			String line;
			StringBuilder sb = new StringBuilder();
			while ((line = br.readLine()) != null) {
				sb.append(line);
			}
			// // System.out.println(" Response from  C Layer :: " + sb.toString());
			responseArray = readJsonArrayString(sb.toString());
		} catch (URISyntaxException e) {
			e.printStackTrace();
		} catch (ClientProtocolException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return responseArray;
	}

	public static JSONArray readJsonArrayString(String jsonString) throws ParseException {
		JSONParser parser = new JSONParser();
		JSONArray outJson = new JSONArray();
		Object obj = parser.parse(jsonString);
		outJson = (JSONArray) obj;
		return outJson;
	}

	@SuppressWarnings("unchecked")
	public JSONArray sendLogoutRequest(LoginMessageVO loginMessageVO) throws ParseException, PortalException {
		JSONArray loginArray = new JSONArray();
		loginArray.add(Constants.LOGOUT);
		JSONObject loginMessage = new JSONObject();
		loginMessage.put(Constants.NAME, loginMessageVO.getName()); // P - login
		loginMessage.put(Constants.VER,  loginMessageVO.getVer());
		loginMessage.put(Constants.DEVICE_ID, loginMessageVO.getDevice_id());
		loginMessage.put(Constants.MSG_VER, loginMessageVO.getMsg_ver());
		loginMessage.put(Constants.MSG_ORIGINATOR, loginMessageVO.getMsg_originator()); // P - W
		loginMessage.put(Constants.MTI, loginMessageVO.getMti()); // P - 0800
		loginMessage.put(Constants.MSG_TYPE, loginMessageVO.getMsg_type());
		loginMessage.put(Constants.TXN_TYPE, loginMessageVO.getTxn_type());
		loginMessage.put(Constants.DATE, loginMessageVO.getDate()); //
		loginMessage.put(Constants.TIME, loginMessageVO.getTime()); //
		loginMessage.put(Constants.STAN, loginMessageVO.getStan()); //
		loginMessage.put(Constants.RRN, loginMessageVO.getRrn()); //
		loginMessage.put(Constants.INSTN_ID, loginMessageVO.getInstn_Id()); // --
		loginMessage.put(Constants.FMT_USER_ID, loginMessageVO.getFmt_user_id()); //
		loginMessage.put(Constants.PASSWORD, loginMessageVO.getPassword()); //
		loginMessage.put("token", loginMessageVO.getToken()); //
		loginArray.add(loginMessage);
		String messageString = loginArray.toString();
		// System.out.println(" ------- Login Messaage : messageString : "	+ messageString);
		JSONArray response = sendHttpRequest(messageString);
		return response;
	}

	@SuppressWarnings("unchecked")
	public JSONArray sendAPIMessage(ApiMessageVO apiMessageVO) throws ParseException, PortalException {
		JSONArray apiMessageArray = new JSONArray();
		apiMessageArray.add(Constants.GENERATE_API_KEY);
		JSONObject apiMessage = new JSONObject();
		apiMessage.put("instn_id", apiMessageVO.getInstn_id());
		apiMessage.put("device_type", apiMessageVO.getDevice_type());
		apiMessageArray.add(apiMessage);
		String messageString = apiMessageArray.toString();
		// System.out.println(" ------- apiMessageArray  Messaage : messageString : " + messageString);
		JSONArray response = sendHttpRequest(messageString);
		return response;
	}
}

/*
private String prepareHashMessage(LoginMessageVO loginMessageVO) {
	LoginMessageVO loginMessageVO_1 = new LoginMessageVO();
	String msgHash = "";
	msgHash = CommonUtil.appendHash(msgHash, loginMessageVO.getRrn());
	msgHash = CommonUtil.appendHash(msgHash, loginMessageVO.getTime().toString());
	msgHash = CommonUtil.appendHash(msgHash, loginMessageVO.getFmt_user_id());
	msgHash = CommonUtil.appendHash(msgHash, loginMessageVO.getInstn_Id());
	msgHash = CommonUtil.appendHash(msgHash, loginMessageVO.getPassword());
	return msgHash;
}

@SuppressWarnings("unchecked")
public JSONArray setHashToMessage(String signData, JSONArray msgArray) {
	JSONObject msgObject = (JSONObject) msgArray.get(Constant.MSG_INDEX);
	msgObject.put(Constant.MSG_HASH, signData);
	return msgArray;
}
*/

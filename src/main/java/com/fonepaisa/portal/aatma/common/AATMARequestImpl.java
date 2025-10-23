package com.fonepaisa.portal.aatma.common;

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
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.sign.Signatory;

@Component
public class AATMARequestImpl {
	@Autowired
	AATMANewRequestFactory aatmaRequestFactory;
	@Autowired
	Signatory signatory;
	
	private static Logger log = Logger.getLogger(AATMARequestImpl.class);
	
	private static JSONArray sendHttpRequest(PortalSession portalSession,String messageString) throws PortalException {
		
		final HttpClientBuilder hcBuilder = HttpClientBuilder.create();
        final RequestBuilder reqBuilder = RequestBuilder.post();
        final RequestConfig.Builder rcBuilder = RequestConfig.custom();
        String configUrl = PropertyImpl.fetchAATMAURL(portalSession);
        try {
        	URL url = new URL(configUrl);
        	reqBuilder.setUri(url.toURI());
        	HttpClientContext hccContext = HttpClientContext.create();
        	HttpEntity entity = new StringEntity(messageString,ContentType.APPLICATION_JSON.withCharset(Charset.forName(Constants.UTF8)));
        	reqBuilder.setEntity(entity);
        	// Execute:
        	RequestConfig rc = rcBuilder.build();
        	reqBuilder.setConfig(rc);
        	HttpClient hc = hcBuilder.build();
        	HttpUriRequest req = reqBuilder.build();
        	HttpResponse response = hc.execute(req, hccContext);
        	if (response.getStatusLine().toString().contains("OK") != true) {
        		throw new PortalException(PortalException.UNABLE_TO_REQUEST_AATMA_SERVER);
        	}

        	HttpEntity body = response.getEntity();
        	InputStream is = body.getContent();
        	BufferedReader br = new BufferedReader(new InputStreamReader(is,Charset.forName(Constants.UTF8)));
        	String line;
        	StringBuilder sb = new StringBuilder();
        	while ((line = br.readLine()) != null) {
        			sb.append(line);
        	}
        	JSONArray responseArray=null;
        	try {
        		responseArray = CommonUtil.readJsonArrayString(sb.toString()); 
        	}
        	catch (ParseException p){
        		p.printStackTrace();
        		throw new PortalException(PortalException.INVALID_RESPONSE);
        	}
        	return responseArray;
        }
        catch( URISyntaxException e){
        	e.printStackTrace();
        	throw new PortalException(PortalException.INVALID_URL_CONFIGURATION);
        }
        catch(ClientProtocolException e){
        	e.printStackTrace();
        	throw new PortalException(PortalException.INVALID_URL_CONFIGURATION);
        }
        catch (IOException e) {
        	e.printStackTrace();	
        	throw new PortalException(PortalException.UNABLE_TO_REQUEST_AATMA_SERVER);
        }
	}
	public JSONArray processRequest(PortalSession portalSession, String msgName,
			Object msgObject) throws PortalException {
		AATMARequestInterface aatmaRequestInterface = aatmaRequestFactory.getAATMARequestHandler(msgName);
		
		JSONArray msgArray=aatmaRequestInterface.prepareMessage(portalSession,msgObject);
		boolean isHashNeeded=aatmaRequestInterface.isHashImplemented(portalSession,msgObject);
		if (isHashNeeded == true){
			String hashInputString=aatmaRequestInterface.prepareHashMessage(portalSession,msgObject,msgArray);

			String signData="";
			try {
				signData = signatory.generateHashForMessage(portalSession,hashInputString);
				msgArray=aatmaRequestInterface.setHashToMessage(portalSession,signData,msgArray);
			}
			catch(Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.UNABLE_TO_SIGN_MESSAGE);
			}
		}
		String messageString=msgArray.toString();
		JSONArray response=sendHttpRequest(portalSession,messageString);
		if (response == null) {
			throw new PortalException(PortalException.UNABLE_TO_READ_AATMA_RESPONSE);
		}
		if (response.size() ==0){
			throw new PortalException(PortalException.UNABLE_TO_READ_AATMA_RESPONSE);
		}
		Object responseString=response.get(0);
		if (responseString instanceof String ){
			if (((String)responseString).equalsIgnoreCase("mvk_err")){
				throw new PortalException(PortalException.UNABLE_TO_READ_AATMA_RESPONSE);
			}
		}
		else {
			throw new PortalException(PortalException.UNABLE_TO_READ_AATMA_RESPONSE);
		}
		return response;
	}
	
	public String getCStructMessage(PortalSession portalSession, String msgName, Object msgObject)
			throws PortalException {
		AATMARequestInterface aatmaRequestInterface = aatmaRequestFactory.getAATMARequestHandler(msgName);

		JSONArray msgArray = aatmaRequestInterface.prepareMessage(portalSession, msgObject);
		boolean isHashNeeded = aatmaRequestInterface.isHashImplemented(portalSession, msgObject);
		if (isHashNeeded == true) {
			String hashInputString = aatmaRequestInterface.prepareHashMessage(portalSession, msgObject, msgArray);

			String signData = "";
			try {
				signData = signatory.generateHashForMessage(portalSession, hashInputString);
				msgArray = aatmaRequestInterface.setHashToMessage(portalSession, signData, msgArray);
			} catch (Exception e) {
				log.error(LoggerUtil.getStackTrace(e));
				throw new PortalException(PortalException.UNABLE_TO_SIGN_MESSAGE);
			}
		}
		return msgArray.toString();
	}
}

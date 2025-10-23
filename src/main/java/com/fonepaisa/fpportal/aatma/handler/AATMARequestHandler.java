package com.fonepaisa.fpportal.aatma.handler;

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

import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.persistence.PropertyHandler;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.exception.PortalException;

public class AATMARequestHandler {
	static Logger log = Logger.getLogger(AATMARequestHandler.class.getName());
	
	public static JSONArray processRequest(String msgName,Object msgObject,UautDAO uautDAO ) throws PortalException {

		AATMARequestHandlerInterface aatmaRequestHandlerInterface = AATMARequestFactory.getAATMARequestHandler(msgName,msgObject);
		
		JSONArray msgArray=aatmaRequestHandlerInterface.prepareMessage(msgObject);
		boolean isHashNeeded=aatmaRequestHandlerInterface.isHashImplemented(msgObject);
		if (isHashNeeded == true){
			String hashInputString=aatmaRequestHandlerInterface.prepareHashMessage(msgObject,msgArray);

			MessageSignatory signatory= new MessageSignatory();
			String signData="";
			try {
				signData = signatory.generateHashForMessage(hashInputString,uautDAO);
				msgArray=aatmaRequestHandlerInterface.setHashToMessage(signData,msgArray);
			}
			catch(Exception e){
				e.printStackTrace();
				throw new PortalException(PortalException.UNABLE_TO_SIGN_MESSAGE);
			}
		}
		String messageString=msgArray.toString();
		log.debug("MESSAGE SENT TO NMEGS"+messageString);
		JSONArray response=AATMARequestHandler.sendHttpRequest(messageString, uautDAO);
		if (response == null) {
			throw new PortalException(PortalException.UNABLE_TO_READ_AATMA_RESPONSE);
		}
		
		return response;
	}

	private static JSONArray sendHttpRequest(String messageString, UautDAO uautDAO) throws PortalException {
		
		final HttpClientBuilder hcBuilder = HttpClientBuilder.create();
        final RequestBuilder reqBuilder = RequestBuilder.post();
        final RequestConfig.Builder rcBuilder = RequestConfig.custom();
        String configUrl = PropertyHandler.fetchAATMAURL(uautDAO);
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
        	log.debug("Response "+sb.toString() );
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
	
}


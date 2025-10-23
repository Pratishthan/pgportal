package com.fonepaisa.portal.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Iterator;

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
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.exception.PortalException;


@Component
public class HttpRequestHandler {
	
	static Logger log = Logger.getLogger(HttpRequestHandler.class.getName());
	
	@Async("NotifierExecutor")
	public static void sendAsyncHttpReq(String messageString,
			String url,HashMap<String, String> header,PortalSession portalSession,CommonRequestDTO reqMsg) {
		try {
			log.debug("sending data "+messageString+" to "+url+" in async mode");
			String response = HttpRequestHandler.sendHttpPOSTRequest(messageString,url,header);
			log.debug("got data "+response+" for sending"+messageString+" to "+url+" in async mode");
		} catch (PortalException e) {
			log.error(LoggerUtil.getStackTrace(e));
			ExceptionHandlerTableUtil.createExceptionRequest(ProcessRequestConstants.BANK_ACCOUNT_DEBIT_CONFIRM,
					null,CommonUtil.createJsonObjFromObj(messageString),"Failed in making a HTTP call in async mode", null,
					null, null, null, 
					null, CommonUtil.getCurrentUser(reqMsg), Constants.MAX_SEVERITY, 
					Constants.DEVELOPER_CATEGORY, null, portalSession);
		}
	}

	public static String sendHttpPOSTRequest(String messageString,
			String Url,HashMap<String, String> header) throws PortalException {
		
		final HttpClientBuilder hcBuilder = HttpClientBuilder.create();
        final RequestBuilder reqBuilder = RequestBuilder.post();
        final RequestConfig.Builder rcBuilder = RequestConfig.custom();
        try {
        	URL url = new URL(Url);
        	reqBuilder.setUri(url.toURI());
        	HttpClientContext hccContext = HttpClientContext.create();
        	HttpEntity entity = new StringEntity(messageString,ContentType.APPLICATION_JSON.withCharset(Charset.forName(Constants.UTF8)));
        	reqBuilder.setEntity(entity);
        	
        	// Execute:
        	RequestConfig rc = rcBuilder.build();
        	reqBuilder.setConfig(rc);
        	HttpClient hc = hcBuilder.build();
        	HttpUriRequest req = reqBuilder.build();

        	if(header != null && !header.isEmpty()){
        	  Iterator<String> itr =  header.keySet().iterator();
        	  while(itr.hasNext()){
        		 String name = itr.next();
        		 String val  = header.get(name);
        		 req.addHeader(name, val);
        	  }
        	}

        	HttpResponse response = hc.execute(req, hccContext);
        	if (!response.getStatusLine().toString().contains("OK")  && 
        			!response.getStatusLine().toString().contains("200")) {
            	log.debug("response status "+response.getStatusLine().toString());        	
        		throw new PortalException(PortalException.HTTP_REQUEST_FAILURE);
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
        	String responseString=sb.toString();
        	return responseString;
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

	public static String sendHttpPOSTRequest(String messageString,
			String Url,HashMap<String, String> header, ContentType contentType) throws PortalException {
		final HttpClientBuilder hcBuilder = HttpClientBuilder.create();
        final RequestBuilder reqBuilder = RequestBuilder.post();
        final RequestConfig.Builder rcBuilder = RequestConfig.custom();
        try {
        	URL url = new URL(Url);
        	reqBuilder.setUri(url.toURI());
        	HttpClientContext hccContext = HttpClientContext.create();
        	HttpEntity entity = new StringEntity(messageString,contentType.withCharset(Charset.forName(Constants.UTF8)));
        	reqBuilder.setEntity(entity);
        	
        	// Execute:
        	RequestConfig rc = rcBuilder.build();
        	reqBuilder.setConfig(rc);
        	HttpClient hc = hcBuilder.build();
        	HttpUriRequest req = reqBuilder.build();

        	if(header != null && !header.isEmpty()){
        	  Iterator<String> itr =  header.keySet().iterator();
        	  while(itr.hasNext()){
        		 String name = itr.next();
        		 String val  = header.get(name);
        		 req.addHeader(name, val);
        	  }
        	}

        	HttpResponse response = hc.execute(req, hccContext);
        	if (response.getStatusLine().toString().contains("OK") != true) {
        		throw new PortalException(PortalException.HTTP_REQUEST_FAILURE);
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
        	String responseString=sb.toString();
        	return responseString;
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

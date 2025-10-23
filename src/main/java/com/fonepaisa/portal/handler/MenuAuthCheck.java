package com.fonepaisa.portal.handler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.framework.AuthCheckHandler;

public class MenuAuthCheck extends HandlerInterceptorAdapter{

	@Autowired
	AuthCheckHandler authCheckHandler;
	public static Logger log = Logger.getLogger(MenuAuthCheck.class);
	@Override
	public boolean preHandle(HttpServletRequest request,
			HttpServletResponse response, Object handler) throws Exception {
		log.debug("Request URL::"+request.getRequestURL().toString());
		if( request.getRequestURL().toString().contains("/app/views/")
				&& !request.getRequestURL().toString().contains(Constants.LOGOUT_HTML)) {
			if(!authCheckHandler.check(request.getRequestURI(), request, response)) {
				if(request.getRequestURL().toString().contains(Constants.FONEPAISA_URL_STR)) {
					response.sendRedirect(request.getRequestURL().toString().replaceAll("\\w+.html",Constants.LOGOUT_HTML)
							.replaceAll("http:", "https:"));
				}else {
					response.sendRedirect(request.getRequestURL().toString().replaceAll("\\w+.html",Constants.LOGOUT_HTML));
				}
				return false;
			}else{
				log.debug("auth check passed");
			}
		}else{
			log.debug("returning true");
		}
		return true;
	}
	
}


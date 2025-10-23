package com.fonepaisa.portal.handler;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import org.apache.log4j.Logger;
import org.hibernate.SQLQuery;
import org.hibernate.transform.AliasToEntityMapResultTransformer;
import org.hibernate.type.Type;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fonepaisa.portal.common.LoggerUtil;
import com.fonepaisa.portal.common.PortalSession;

@Configuration
@EnableAsync
@Component
@Transactional
public class AsyncQueryHandler {
	Logger log = Logger.getLogger(AsyncInquiryHandler.class);
	
	@SuppressWarnings("unchecked")
	@Async("AsyncInqureExecutor")
	public Future<Boolean>  fetchQueryResultinAsync(PortalSession portalSession,String query,String sessionName,
			JSONArray resultData,JSONObject resultParams,JSONObject queryParams) {
		try{
			SQLQuery sqlQuery =  (portalSession.getSession(sessionName)).createSQLQuery(query);
			Iterator<String> resultParamsItr = resultParams.keySet().iterator();
			while(resultParamsItr.hasNext()) {
				String resultParam = resultParamsItr.next();
				log.debug(" result param "+resultParam);
				sqlQuery.addScalar(resultParam, (Type) resultParams.get(resultParam));
			}
			Iterator<String> queryParamsItr = queryParams.keySet().iterator();
			while(queryParamsItr.hasNext()) {
				String queryParam = queryParamsItr.next();
				log.debug(" query param "+queryParam);
				sqlQuery.setParameter(queryParam, queryParams.get(queryParam));
			}
			sqlQuery.setResultTransformer(AliasToEntityMapResultTransformer.INSTANCE); 
			List<Map<String,Object>> resultMap = sqlQuery.list();
			Iterator<Map<String,Object>> resultSetItr =  resultMap.iterator();
			while(resultSetItr.hasNext()) {
				JSONObject columnData = new JSONObject();
				Map<String,Object> columnMap =  resultSetItr.next();
				Iterator<String> itr = columnMap.keySet().iterator();
				while(itr.hasNext()) {
					String column = itr.next(); 
					columnData.put(column, columnMap.get(column));
				}
				log.debug("result column "+columnData.toJSONString());
				resultData.add(columnData);
 			}
			log.debug("final Data  "+resultData.toJSONString());
		}catch(Exception e) {
			log.error(LoggerUtil.getStackTrace(e));
		}
		return new AsyncResult<Boolean>(true);
	}
	
}

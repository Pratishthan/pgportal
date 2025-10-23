package com.fonepaisa.portal.controller;


import org.apache.log4j.Logger;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import com.fonepaisa.portal.common.FrameWorkConstants;

@Configuration
@EnableScheduling
public class SchedulerController {
	private static Logger log = Logger.getLogger(SchedulerController.class);
	/*@Scheduled(fixedRate = 1000)
	public void scheduleFixedRateTask() {
		log.info(
	      "Fixed rate task - " + System.currentTimeMillis() / 1000);
	}*/
	
	/* TODO
	 * this is commented because we are not using this mechanism to handle
	 *  open API's. If enabled anyday in future please uncomment this*/   
	/*@Scheduled(fixedRate = 20000)
	public void openHitHashmapCleaner() {
		log.debug("hashmap cleaner");
		for (String key : FrameWorkConstants.OPEN_API_HIT_MAPPER.keySet()) {
			Long apiCallTime    = FrameWorkConstants.OPEN_API_HIT_MAPPER.get(key);
			log.debug("api call time "+apiCallTime);
			Long maxLiveTime    = apiCallTime + FrameWorkConstants.OPEN_API_HIT_TIME_LIMIT_IN_MILLIS +  FrameWorkConstants.OPEN_API_THRESHOLD_TIME_LIMIT_IN_MILLIS;
			log.debug("max time "+maxLiveTime);
			log.debug("cur time "+System.currentTimeMillis());
			if(maxLiveTime<System.currentTimeMillis()){
				FrameWorkConstants.OPEN_API_HIT_MAPPER.remove(key);
			}
		}
	}*/
}

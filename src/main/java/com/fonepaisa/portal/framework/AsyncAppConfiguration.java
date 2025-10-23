package com.fonepaisa.portal.framework;

import java.util.concurrent.Executor;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import com.fonepaisa.portal.handler.AsyncProcessRecordHandler;

@Configuration
@EnableAsync
public class AsyncAppConfiguration {
	static Logger log = Logger.getLogger(AsyncAppConfiguration.class);
	
	@Autowired
	AsyncProcessRecordHandler asyncProcessHandler;
	
	@Bean(name="AsyncBatchProcessTaskExecutor")
	public Executor threadPoolBatchProcessExeutor() {
	    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(3);
            executor.setMaxPoolSize(5);
            executor.initialize();
            return executor;
	}
	@Bean(name="AsyncBatchEditTaskExecutor")
	public Executor threadPoolBatchEditExeutor() {
	    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(30);
            executor.setMaxPoolSize(30);
            executor.initialize();
            return executor;
	}
	@Bean(name="AsyncBatchValidateTaskExecutor")
	public Executor threadPoolBatchValidateExeutor() {
	    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(30);
            executor.setMaxPoolSize(30);
            executor.initialize();
            return executor;
	}
	@Bean(name="AsyncLogExecutor")
	public Executor threadPoolBatchLogExeutor() {
	    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(3);
            executor.setMaxPoolSize(3);
            executor.initialize();
            return executor;
	}
	@Bean(name="SyncTaskExecutor")
	public Executor threadPoolBatchExeutor() {
	    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(15);
            executor.setMaxPoolSize(15);
            executor.initialize();
            return executor;
	}
	
	@Bean(name="NotifierExecutor")
	public Executor threadPoolNotifierExeutor() {
	    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(20);
            executor.setMaxPoolSize(20);
            executor.initialize();
            return executor;
	}
	@Bean(name="AsyncInqureExecutor")
	public Executor threadPoolInquireExeutor() {
	    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(5);
            executor.setMaxPoolSize(10);
            executor.initialize();
            return executor;
	}
}

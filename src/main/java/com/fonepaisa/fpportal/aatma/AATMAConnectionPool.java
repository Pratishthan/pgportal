package com.fonepaisa.fpportal.aatma;

import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;

public class AATMAConnectionPool {
	private static PoolingHttpClientConnectionManager connectionManager;
	private static AATMAConnectionPool instance;
    private AATMAConnectionPool(){}
     
    public static  AATMAConnectionPool getInstance(){
    	if(instance == null){
            synchronized (AATMAConnectionPool.class) {
                if(instance == null){
                    instance = new AATMAConnectionPool();
                    AATMAConnectionPool.connectionManager= new PoolingHttpClientConnectionManager();
                    AATMAConnectionPool.connectionManager.setDefaultMaxPerRoute(5);
                    AATMAConnectionPool.connectionManager.setMaxTotal(500);            
                }
            }
        }
        return instance;
    }
}

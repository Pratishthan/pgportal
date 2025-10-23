package com.fonepaisa.portal.common;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.Future;

public class BatchUtil {

	public static void waitForParallelExecution(
			ArrayList<Future<Boolean>> validResult) {
		while(true){
			try {
				Thread.sleep(100);
			} 
			catch (InterruptedException e) {
				return;
			}
			boolean pendingRequests=false;
			Iterator<Future<Boolean>>itr=validResult.iterator();
			while(itr.hasNext()){
				Future<Boolean>ret=itr.next();
				if (ret.isDone()==false){
					pendingRequests=true;
					break;
				}
			}
			if (pendingRequests ==false){
				return;
			}
			
		}
	}
	public static void getFieldInfo(Object obj, String fieldName) throws IllegalArgumentException, IllegalAccessException{
			try {
				Field field = obj.getClass().getField(fieldName);
				System.out.println("Field"+field.get(obj).toString());
			} catch (NoSuchFieldException | SecurityException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	}

}

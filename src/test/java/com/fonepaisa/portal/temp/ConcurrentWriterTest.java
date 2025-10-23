package com.fonepaisa.portal.temp;

import java.io.IOException;

import org.junit.Test;

import com.fonepaisa.portal.common.FileManager;

public class ConcurrentWriterTest {

	@Test
	public void test() throws IOException, InterruptedException {
		FileManager fileManager = new FileManager("/tmp/commonlogger.txt");
		  for (int i = 0; i < 1000; i++) {
		         ConcurrentWriter concurrentWriter  = new ConcurrentWriter("-Thread" + i + "-", fileManager);
		         concurrentWriter.start();
		         System.out.println("Started Thread:-Thread" + i + "-");
		     }
		  
		  Thread.sleep(100000);
		  fileManager.flush();
	}

}

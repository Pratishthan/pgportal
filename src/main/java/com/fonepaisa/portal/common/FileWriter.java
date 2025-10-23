package com.fonepaisa.portal.common;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.concurrent.atomic.AtomicLong;


public class FileWriter {
	private FileChannel channel;
	 private AtomicLong taskCount;
	 
	 @SuppressWarnings("resource")
	 public FileWriter(String fileNameWithPath) throws IOException {
	        final String path = fileNameWithPath;
	        final File file = new File(path);
	        if(!file.exists()) {
	         file.createNewFile();
	        }
	        this.channel = new FileOutputStream(path, false).getChannel();
	        this.taskCount = new AtomicLong(0);
	 }
	 
	 public void write(long position, String log) throws IOException {
	  taskCount.incrementAndGet();
	  ByteBuffer buf = ByteBuffer.allocate(log.getBytes().length);
	  buf.clear();
	  buf.put(log.getBytes());
	  buf.flip();
	  
	  while(buf.hasRemaining()) {
	      channel.write(buf, position);
	      channel.force(true);
	  }
	  taskCount.decrementAndGet();
	 }

	 public AtomicLong getTaskCount() {
	  return taskCount;
	 }

	 public FileChannel getChannel() {
	  return channel;
	 }
}

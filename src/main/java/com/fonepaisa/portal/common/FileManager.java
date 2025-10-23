package com.fonepaisa.portal.common;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicLong;

public class FileManager {
	
	private AtomicLong position;
	private String fileNameWithPath;
	private FileWriter fileWriter;
	
	public FileManager(String fileNameWithPath) throws IOException {
		this.position = new AtomicLong(0);
		this.fileNameWithPath = fileNameWithPath;
		setNewFileWriter();
	}

	public void push(String log) throws IOException {
		fileWriter.write(position.getAndAdd(log.getBytes().length), log);  
	}

	private void setNewFileWriter() throws IOException {
		this.position = new AtomicLong(0);
		this.fileWriter = new FileWriter(fileNameWithPath);
	}

	public void flush() throws IOException {
				
	}
}
